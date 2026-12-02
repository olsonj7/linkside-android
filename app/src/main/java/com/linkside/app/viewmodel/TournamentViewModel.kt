package com.linkside.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.linkside.app.data.model.CreateTournamentRequest
import com.linkside.app.data.model.GolfCourse
import com.linkside.app.data.model.MyTeamResponse
import com.linkside.app.data.model.PendingTournamentPayment
import com.linkside.app.data.model.SendTournamentInvitesResponse
import com.linkside.app.data.model.TeamInvitePayload
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentAnnouncement
import com.linkside.app.data.model.TournamentInvitePayload
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.TournamentPrizeHole
import com.linkside.app.data.model.TournamentProduct
import com.linkside.app.data.model.TournamentSponsor
import com.linkside.app.data.model.UpdateTournamentRequest
import com.linkside.app.data.model.paymentIntentIdFromClientSecret
import com.linkside.app.data.repository.LinksideRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TournamentUiState(
    val tournaments: List<Tournament> = emptyList(),
    val selected: Tournament? = null,
    val participants: List<TournamentParticipant> = emptyList(),
    val products: List<TournamentProduct> = emptyList(),
    val groupParticipants: List<TournamentParticipant> = emptyList(),
    val sponsors: List<TournamentSponsor> = emptyList(),
    val prizeHoles: List<TournamentPrizeHole> = emptyList(),
    val announcements: List<TournamentAnnouncement> = emptyList(),
    val myParticipant: TournamentParticipant? = null,
    val myTeam: MyTeamResponse? = null,
    val pendingPayment: PendingTournamentPayment? = null,
    val isLoading: Boolean = false,
    val isRegistering: Boolean = false,
    val isWithdrawing: Boolean = false,
    val isInvitingTeam: Boolean = false,
    val isSaving: Boolean = false,
    val isOnboarding: Boolean = false,
    val stripeConnected: Boolean? = null,
    val courseSearchResults: List<GolfCourse> = emptyList(),
    val isSearchingCourses: Boolean = false,
    val errorMessage: String? = null,
)

class TournamentViewModel(
    private val repository: LinksideRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TournamentUiState())
    val uiState: StateFlow<TournamentUiState> = _uiState.asStateFlow()

    fun loadTournaments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val list = repository.fetchTournaments()
                    .sortedBy { it.date ?: Long.MAX_VALUE }
                _uiState.update { it.copy(tournaments = list, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun loadTournament(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                coroutineScope {
                    val detail = async { repository.fetchTournament(id) }
                    val products = async { runCatching { repository.fetchTournamentProducts(id) }.getOrDefault(emptyList()) }
                    val sponsors = async { repository.fetchTournamentSponsors(id) }
                    val prizeHoles = async { repository.fetchTournamentPrizeHoles(id) }
                    val announcements = async { repository.fetchTournamentAnnouncements(id) }
                    val myParticipant = async { repository.fetchMyParticipant(id) }
                    val groups = async { repository.fetchTournamentGroups(id) }
                    val (tournament, participants) = detail.await()
                    _uiState.update {
                        it.copy(
                            selected = tournament,
                            participants = participants,
                            products = products.await(),
                            sponsors = sponsors.await(),
                            prizeHoles = prizeHoles.await(),
                            announcements = announcements.await(),
                            myParticipant = myParticipant.await(),
                            groupParticipants = groups.await().ifEmpty { participants },
                            isLoading = false,
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun registerJoin(
        id: String,
        productIds: List<String>,
        teammates: List<TeamInvitePayload> = emptyList(),
        groupName: String? = null,
        teamName: String? = null,
        paymentIntentId: String? = null,
        onSuccess: (waitlisted: Boolean, participant: TournamentParticipant?) -> Unit = { _, _ -> },
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRegistering = true, errorMessage = null) }
            try {
                val response = repository.registerForTournament(
                    id,
                    productIds = productIds,
                    teammates = teammates,
                    groupName = groupName,
                    teamName = teamName,
                    paymentIntentId = paymentIntentId,
                )
                val participant = response.participant ?: repository.fetchMyParticipant(id)
                _uiState.update {
                    it.copy(
                        isRegistering = false,
                        myParticipant = participant,
                        pendingPayment = null,
                    )
                }
                loadTournament(id)
                loadTournaments()
                onSuccess(response.waitlisted || participant?.status == "waitlist", participant)
            } catch (e: Exception) {
                _uiState.update { it.copy(isRegistering = false, errorMessage = e.message) }
            }
        }
    }

    fun startPayment(
        id: String,
        productIds: List<String>,
        groupName: String?,
        teamName: String?,
        teammates: List<TeamInvitePayload>,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRegistering = true, errorMessage = null) }
            try {
                val intent = repository.createTournamentPaymentIntent(id, productIds)
                _uiState.update {
                    it.copy(
                        pendingPayment = PendingTournamentPayment(
                            tournamentId = id,
                            clientSecret = intent.clientSecret!!,
                            publishableKey = intent.publishableKey!!,
                            productIds = productIds,
                            groupName = groupName,
                            teamName = teamName,
                            teammates = teammates,
                        ),
                        myParticipant = it.myParticipant?.let { me ->
                            me.copy(teamId = intent.teamId ?: me.teamId)
                        },
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isRegistering = false, errorMessage = e.message) }
            }
        }
    }

    fun confirmPaidRegistration(onSuccess: (waitlisted: Boolean, participant: TournamentParticipant?) -> Unit) {
        val pending = _uiState.value.pendingPayment ?: return
        registerJoin(
            id = pending.tournamentId,
            productIds = pending.productIds,
            teammates = pending.teammates,
            groupName = pending.groupName,
            teamName = pending.teamName,
            paymentIntentId = paymentIntentIdFromClientSecret(pending.clientSecret),
            onSuccess = onSuccess,
        )
    }

    fun cancelPayment() {
        _uiState.update { it.copy(pendingPayment = null, isRegistering = false) }
    }

    fun paymentFailed(message: String) {
        _uiState.update { it.copy(pendingPayment = null, isRegistering = false, errorMessage = message) }
    }

    fun withdraw(id: String, ref: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isWithdrawing = true, errorMessage = null) }
            try {
                repository.withdrawFromTournament(id, ref)
                loadTournament(id)
                loadTournaments()
                _uiState.update { it.copy(isWithdrawing = false) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isWithdrawing = false, errorMessage = e.message) }
            }
        }
    }

    fun loadMyTeam(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val team = repository.fetchMyTeam(id)
                _uiState.update { it.copy(myTeam = team, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun inviteTeammates(
        id: String,
        teamId: String,
        teammates: List<TeamInvitePayload>,
        onInvited: (List<TournamentParticipant>) -> Unit = {},
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isInvitingTeam = true, errorMessage = null) }
            try {
                val invited = repository.sendTeamInvites(id, teamId, teammates)
                val team = repository.fetchMyTeam(id)
                _uiState.update { it.copy(myTeam = team, isInvitingTeam = false) }
                onInvited(invited)
            } catch (e: Exception) {
                _uiState.update { it.copy(isInvitingTeam = false, errorMessage = e.message) }
            }
        }
    }

    fun updateTeamName(id: String, teamName: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.updateTeamName(id, teamName)
                val me = repository.fetchMyParticipant(id)
                _uiState.update { it.copy(myParticipant = me) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun refreshGroups(id: String) {
        viewModelScope.launch {
            val groups = repository.fetchTournamentGroups(id)
            _uiState.update { it.copy(groupParticipants = groups) }
        }
    }

    fun searchCourses(query: String, lat: Double? = null, lng: Double? = null) {
        viewModelScope.launch {
            val trimmed = query.trim()
            if (trimmed.length < 2) {
                _uiState.update { it.copy(courseSearchResults = emptyList(), isSearchingCourses = false) }
                return@launch
            }
            _uiState.update { it.copy(isSearchingCourses = true) }
            try {
                val results = repository.searchCourses(trimmed, lat, lng)
                _uiState.update { it.copy(courseSearchResults = results, isSearchingCourses = false) }
            } catch (_: Exception) {
                _uiState.update { it.copy(courseSearchResults = emptyList(), isSearchingCourses = false) }
            }
        }
    }

    fun clearCourseSearch() {
        _uiState.update { it.copy(courseSearchResults = emptyList(), isSearchingCourses = false) }
    }

    fun createTournament(body: CreateTournamentRequest, onSuccess: (Tournament) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val created = repository.createTournament(body)
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        tournaments = listOf(created) + it.tournaments.filter { t -> t.id != created.id },
                        selected = created,
                    )
                }
                onSuccess(created)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }

    fun updateTournament(id: String, body: UpdateTournamentRequest, onSuccess: (Tournament) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val updated = repository.updateTournament(id, body)
                _uiState.update { state ->
                    state.copy(
                        isSaving = false,
                        selected = if (state.selected?.id == id) updated else state.selected,
                        tournaments = state.tournaments.map { if (it.id == id) updated else it },
                    )
                }
                onSuccess(updated)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }

    fun deleteTournament(id: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                repository.deleteTournament(id)
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        tournaments = it.tournaments.filter { t -> t.id != id },
                        selected = if (it.selected?.id == id) null else it.selected,
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }

    fun addProduct(id: String, name: String, priceCents: Int, description: String?, isAddon: Boolean, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val product = repository.createTournamentProduct(id, name, priceCents, description, isAddon)
                _uiState.update { it.copy(isSaving = false, products = it.products + product) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }

    fun deleteProduct(id: String, productId: String) {
        viewModelScope.launch {
            try {
                repository.deleteTournamentProduct(id, productId)
                _uiState.update { it.copy(products = it.products.filter { p -> p.id != productId }) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun addParticipants(id: String, invites: List<TournamentInvitePayload>, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                repository.addTournamentParticipants(id, invites)
                loadTournament(id)
                _uiState.update { it.copy(isSaving = false) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }

    fun removeParticipant(id: String, phone: String) {
        viewModelScope.launch {
            try {
                repository.removeTournamentParticipant(id, phone)
                loadTournament(id)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun hostRegisterParticipant(id: String, participantId: String) {
        viewModelScope.launch {
            try {
                repository.hostRegisterParticipant(id, participantId)
                loadTournament(id)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun setParticipantPayment(id: String, participantId: String, paid: Boolean) {
        viewModelScope.launch {
            try {
                repository.setParticipantPayment(id, participantId, paid)
                loadTournament(id)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun refundParticipant(id: String, participantId: String) {
        viewModelScope.launch {
            try {
                repository.refundParticipant(id, participantId)
                loadTournament(id)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun sendInvites(id: String, phones: List<String>, onResult: (SendTournamentInvitesResponse) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val result = repository.sendTournamentInvites(id, phones)
                _uiState.update { it.copy(isSaving = false) }
                loadTournament(id)
                onResult(result)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }

    fun loadStripeStatus() {
        viewModelScope.launch {
            val connected = runCatching { repository.stripeConnectStatus() }.getOrNull()
            _uiState.update { it.copy(stripeConnected = connected) }
        }
    }

    fun startStripeOnboard(onUrl: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isOnboarding = true, errorMessage = null) }
            try {
                val url = repository.stripeConnectOnboardUrl()
                _uiState.update { it.copy(isOnboarding = false) }
                onUrl(url)
            } catch (e: Exception) {
                _uiState.update { it.copy(isOnboarding = false, errorMessage = e.message) }
            }
        }
    }

    fun upcomingTournaments(): List<Tournament> {
        val todayStart = java.time.LocalDate.now()
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        return _uiState.value.tournaments
            .filter { !it.isWithdrawn }
            .filter { it.date == null || it.date >= todayStart }
            .sortedBy { it.date ?: Long.MAX_VALUE }
    }

    fun recentTournaments(): List<Tournament> {
        val todayStart = java.time.LocalDate.now()
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val weekAgo = todayStart - 7L * 24 * 3600 * 1000
        return _uiState.value.tournaments
            .filter { !it.isWithdrawn }
            .filter { it.date != null && it.date < todayStart && it.date >= weekAgo }
            .sortedByDescending { it.date ?: 0L }
    }

    /** Upcoming tournaments the current user withdrew from (can re-register). */
    fun withdrawnTournaments(): List<Tournament> {
        val todayStart = java.time.LocalDate.now()
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        return _uiState.value.tournaments
            .filter { it.isWithdrawn && (it.date == null || it.date >= todayStart) }
            .sortedBy { it.date ?: Long.MAX_VALUE }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(
        private val repository: LinksideRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TournamentViewModel(repository) as T
    }
}
