package com.linkside.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.linkside.app.data.model.CreateGolfTripResult
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.GolfCourse
import com.linkside.app.data.model.GolfTrip
import com.linkside.app.data.model.InviteStatus
import com.linkside.app.data.model.ManualInvite
import com.linkside.app.data.model.PendingTripPayment
import com.linkside.app.data.model.Photo
import com.linkside.app.data.model.TeeTime
import com.linkside.app.data.model.TripChatMessage
import com.linkside.app.data.model.TripListFilter
import com.linkside.app.data.model.User
import com.linkside.app.data.repository.LinksideRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant

data class TripUiState(
    val trips: List<GolfTrip> = emptyList(),
    val tripTeeTimes: Map<String, List<TeeTime>> = emptyMap(),
    val tripPhotos: Map<String, List<Photo>> = emptyMap(),
    val tripMessages: Map<String, List<TripChatMessage>> = emptyMap(),
    val tripAnnouncements: Map<String, List<com.linkside.app.data.model.TripAnnouncement>> = emptyMap(),
    val placeSearchResults: List<GolfCourse> = emptyList(),
    val isSearchingPlaces: Boolean = false,
    val isSavingTrip: Boolean = false,
    val collectEnabled: Boolean = false,
    val pendingPayment: PendingTripPayment? = null,
    val payingKind: String? = null,
    val isOnboarding: Boolean = false,
    val paymentError: String? = null,
    val isLoading: Boolean = false,
    val isSendingMessage: Boolean = false,
    val isCreatingPoll: Boolean = false,
    val isPostingAnnouncement: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val errorMessage: String? = null,
)

class TripViewModel(
    private val repository: LinksideRepository,
) : ViewModel() {
    var currentUser: User? = null

    private val _uiState = MutableStateFlow(TripUiState())
    val uiState: StateFlow<TripUiState> = _uiState.asStateFlow()

    private var chatPollJob: Job? = null

    fun loadTrips() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val all = repository.fetchGolfTrips()
                _uiState.update { it.copy(trips = all, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun refreshTrip(id: String) {
        viewModelScope.launch {
            try {
                val trip = repository.fetchGolfTrip(id)
                upsertTrip(trip)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun loadTripDetail(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val trip = repository.fetchGolfTrip(id)
                val teeTimes = repository.fetchTripTeeTimes(id)
                val photos = repository.fetchTripPhotos(id)
                val announcements = repository.fetchTripAnnouncements(id)
                upsertTrip(trip)
                _uiState.update { state ->
                    state.copy(
                        tripTeeTimes = state.tripTeeTimes + (id to teeTimes),
                        tripPhotos = state.tripPhotos + (id to photos),
                        tripAnnouncements = state.tripAnnouncements + (id to announcements),
                        isLoading = false,
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun postAnnouncement(tripId: String, message: String, onSuccess: () -> Unit = {}) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isPostingAnnouncement = true, errorMessage = null) }
            try {
                val announcement = repository.postTripAnnouncement(tripId, trimmed)
                _uiState.update { state ->
                    val existing = state.tripAnnouncements[tripId].orEmpty()
                    state.copy(
                        tripAnnouncements = state.tripAnnouncements + (tripId to (listOf(announcement) + existing)),
                        isPostingAnnouncement = false,
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isPostingAnnouncement = false, errorMessage = e.message) }
            }
        }
    }

    fun updateAnnouncement(tripId: String, announcementId: String, message: String, onSuccess: () -> Unit = {}) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isPostingAnnouncement = true, errorMessage = null) }
            try {
                val updated = repository.updateTripAnnouncement(tripId, announcementId, trimmed)
                _uiState.update { state ->
                    val existing = state.tripAnnouncements[tripId].orEmpty()
                    state.copy(
                        tripAnnouncements = state.tripAnnouncements +
                            (tripId to existing.map { if (it.id == updated.id) updated else it }),
                        isPostingAnnouncement = false,
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isPostingAnnouncement = false, errorMessage = e.message) }
            }
        }
    }

    fun deleteAnnouncement(tripId: String, announcementId: String) {
        val previous = _uiState.value.tripAnnouncements[tripId].orEmpty()
        _uiState.update { state ->
            state.copy(
                tripAnnouncements = state.tripAnnouncements +
                    (tripId to previous.filter { it.id != announcementId }),
            )
        }
        viewModelScope.launch {
            try {
                repository.deleteTripAnnouncement(tripId, announcementId)
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        tripAnnouncements = state.tripAnnouncements + (tripId to previous),
                        errorMessage = e.message,
                    )
                }
            }
        }
    }

    fun setNotifyOnYes(tripId: String, enabled: Boolean) {
        viewModelScope.launch {
            try {
                val updated = repository.setTripNotifyOnYes(tripId, enabled)
                upsertTrip(updated)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun toggleInviteAccess(tripId: String, userId: String) {
        viewModelScope.launch {
            try {
                val updated = repository.toggleTripInviteAccess(tripId, userId)
                upsertTrip(updated)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun rsvpTrip(tripId: String, status: InviteStatus, note: String? = null) {
        val user = currentUser
        // Optimistic update so Home hides and Profile declined list updates immediately.
        _uiState.update { state ->
            state.copy(
                trips = state.trips.map { trip ->
                    if (trip.id != tripId) trip
                    else trip.withInviteStatusFor(user, status)
                },
            )
        }
        viewModelScope.launch {
            try {
                val updated = repository.rsvpGolfTrip(tripId, status.raw, note)
                upsertTrip(updated)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
                loadTrips()
            }
        }
    }

    fun setDepositPaid(tripId: String, phone: String?, userId: String?, paid: Boolean) {
        viewModelScope.launch {
            try {
                val updated = repository.setTripDepositPaid(tripId, phone, userId, paid)
                upsertTrip(updated)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun setBalancePaid(tripId: String, phone: String?, userId: String?, paid: Boolean) {
        viewModelScope.launch {
            try {
                val updated = repository.setTripBalancePaid(tripId, phone, userId, paid)
                upsertTrip(updated)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun loadMessages(tripId: String) {
        viewModelScope.launch {
            try {
                val messages = repository.fetchTripMessages(tripId)
                _uiState.update { state ->
                    state.copy(tripMessages = state.tripMessages + (tripId to messages))
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun startChatPolling(tripId: String) {
        chatPollJob?.cancel()
        chatPollJob = viewModelScope.launch {
            while (isActive) {
                loadMessages(tripId)
                delay(5_000)
            }
        }
    }

    fun stopChatPolling() {
        chatPollJob?.cancel()
        chatPollJob = null
    }

    fun sendMessage(tripId: String, text: String, mentions: List<String> = emptyList(), onSent: () -> Unit = {}) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingMessage = true, errorMessage = null) }
            try {
                val message = repository.sendTripMessage(tripId, trimmed, mentions)
                _uiState.update { state ->
                    val existing = state.tripMessages[tripId].orEmpty()
                    state.copy(
                        tripMessages = state.tripMessages + (tripId to (existing + message)),
                        isSendingMessage = false,
                    )
                }
                onSent()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSendingMessage = false, errorMessage = e.message) }
            }
        }
    }

    /** Toggle the current user's emoji reaction on a trip chat message. */
    fun toggleReaction(tripId: String, messageId: String, emoji: String) {
        viewModelScope.launch {
            try {
                val updated = repository.toggleTripReaction(tripId, messageId, emoji)
                _uiState.update { state ->
                    val existing = state.tripMessages[tripId].orEmpty()
                    state.copy(
                        tripMessages = state.tripMessages +
                            (tripId to existing.map { if (it.id == updated.id) updated else it }),
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun createPoll(
        tripId: String,
        question: String,
        options: List<String>,
        allowMultiple: Boolean,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingPoll = true, errorMessage = null) }
            try {
                val message = repository.createTripPoll(tripId, question, options, allowMultiple)
                _uiState.update { state ->
                    val existing = state.tripMessages[tripId].orEmpty()
                    state.copy(
                        tripMessages = state.tripMessages + (tripId to (existing + message)),
                        isCreatingPoll = false,
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isCreatingPoll = false, errorMessage = e.message) }
            }
        }
    }

    fun votePoll(tripId: String, pollId: String, optionIds: List<String>) {
        viewModelScope.launch {
            try {
                val poll = repository.votePoll(pollId, optionIds)
                updatePoll(tripId, poll)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun closePoll(tripId: String, pollId: String) {
        viewModelScope.launch {
            try {
                val poll = repository.closePoll(pollId)
                updatePoll(tripId, poll)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun deletePoll(tripId: String, pollId: String) {
        viewModelScope.launch {
            try {
                repository.deletePoll(pollId)
                _uiState.update { state ->
                    val existing = state.tripMessages[tripId].orEmpty()
                    state.copy(
                        tripMessages = state.tripMessages +
                            (tripId to existing.filterNot { it.poll?.id == pollId }),
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    private fun updatePoll(tripId: String, poll: com.linkside.app.data.model.Poll) {
        _uiState.update { state ->
            val existing = state.tripMessages[tripId].orEmpty()
            state.copy(
                tripMessages = state.tripMessages + (tripId to existing.map { msg ->
                    if (msg.poll?.id == poll.id) msg.copy(poll = poll) else msg
                }),
            )
        }
    }

    fun uploadPhoto(tripId: String, imageBytes: ByteArray, mimeType: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingPhoto = true, errorMessage = null) }
            try {
                val photo = repository.uploadTripPhoto(tripId, imageBytes, mimeType)
                _uiState.update { state ->
                    val existing = state.tripPhotos[tripId].orEmpty()
                    state.copy(
                        tripPhotos = state.tripPhotos + (tripId to (existing + photo)),
                        isUploadingPhoto = false,
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isUploadingPhoto = false, errorMessage = e.message) }
            }
        }
    }

    fun deletePhoto(tripId: String, photoId: String) {
        viewModelScope.launch {
            try {
                repository.deleteTripPhoto(tripId, photoId)
                _uiState.update { state ->
                    val existing = state.tripPhotos[tripId].orEmpty()
                    state.copy(tripPhotos = state.tripPhotos + (tripId to existing.filter { it.id != photoId }))
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    private var placeSearchJob: Job? = null

    fun searchPlaces(query: String) {
        placeSearchJob?.cancel()
        if (query.length < 2) {
            clearPlaceSearch()
            return
        }
        placeSearchJob = viewModelScope.launch {
            delay(400)
            _uiState.update { it.copy(isSearchingPlaces = true) }
            try {
                val results = repository.searchPlaces(query)
                _uiState.update { it.copy(placeSearchResults = results, isSearchingPlaces = false) }
            } catch (_: Exception) {
                _uiState.update { it.copy(placeSearchResults = emptyList(), isSearchingPlaces = false) }
            }
        }
    }

    fun clearPlaceSearch() {
        _uiState.update { it.copy(placeSearchResults = emptyList(), isSearchingPlaces = false) }
    }

    fun createTrip(
        name: String,
        location: String,
        startDate: Instant,
        endDate: Instant,
        golfersNeeded: Int,
        invites: List<Friend>,
        costPerPerson: Double?,
        deposit: Double?,
        notes: String?,
        resortPlaceId: String?,
        paymentLink: String?,
        venmoHandle: String?,
        onSuccess: (CreateGolfTripResult) -> Unit,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTrip = true, errorMessage = null) }
            try {
                val result = repository.createGolfTrip(
                    name = name,
                    location = location,
                    startDate = startDate,
                    endDate = endDate,
                    golfersNeeded = golfersNeeded,
                    invites = invites,
                    costPerPerson = costPerPerson,
                    deposit = deposit,
                    notes = notes,
                    resortPlaceId = resortPlaceId,
                    paymentLink = paymentLink,
                    venmoHandle = venmoHandle,
                )
                upsertTrip(result.trip)
                _uiState.update { it.copy(isSavingTrip = false) }
                onSuccess(result)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSavingTrip = false, errorMessage = e.message) }
            }
        }
    }

    fun updateTrip(
        id: String,
        name: String,
        location: String,
        startDate: Instant,
        endDate: Instant,
        golfersNeeded: Int,
        costPerPerson: Double?,
        deposit: Double?,
        notes: String?,
        resortPlaceId: String?,
        paymentLink: String?,
        venmoHandle: String?,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTrip = true, errorMessage = null) }
            try {
                val updated = repository.updateGolfTrip(
                    id = id,
                    name = name,
                    location = location,
                    startDate = startDate,
                    endDate = endDate,
                    golfersNeeded = golfersNeeded,
                    costPerPerson = costPerPerson,
                    deposit = deposit,
                    notes = notes,
                    resortPlaceId = resortPlaceId,
                    paymentLink = paymentLink,
                    venmoHandle = venmoHandle,
                )
                upsertTrip(updated)
                _uiState.update { it.copy(isSavingTrip = false) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSavingTrip = false, errorMessage = e.message) }
            }
        }
    }

    fun deleteTrip(id: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTrip = true, errorMessage = null) }
            try {
                repository.deleteGolfTrip(id)
                _uiState.update { state ->
                    state.copy(
                        trips = state.trips.filterNot { it.id == id },
                        isSavingTrip = false,
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSavingTrip = false, errorMessage = e.message) }
            }
        }
    }

    fun addInvites(tripId: String, invites: List<Friend>, onSuccess: (List<ManualInvite>) -> Unit) {
        if (invites.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTrip = true, errorMessage = null) }
            try {
                val result = repository.addGolfTripInvites(tripId, invites)
                upsertTrip(result.trip)
                _uiState.update { it.copy(isSavingTrip = false) }
                onSuccess(result.manualInvites)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSavingTrip = false, errorMessage = e.message) }
            }
        }
    }

    fun removeInvite(tripId: String, phone: String) {
        viewModelScope.launch {
            try {
                upsertTrip(repository.removeGolfTripInvite(tripId, phone))
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun updateInviteStatus(tripId: String, phone: String?, userId: String?, status: String) {
        viewModelScope.launch {
            try {
                upsertTrip(repository.updateGolfTripInviteStatus(tripId, status, phone, userId))
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun loadPaymentInfo(tripId: String) {
        viewModelScope.launch {
            try {
                val enabled = repository.tripPaymentsEnabled(tripId)
                _uiState.update { it.copy(collectEnabled = enabled, paymentError = null) }
            } catch (_: Exception) {
                _uiState.update { it.copy(collectEnabled = false) }
            }
        }
    }

    fun startTripPayment(tripId: String, kind: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(payingKind = kind, paymentError = null, pendingPayment = null) }
            try {
                val intent = repository.createTripPaymentIntent(tripId, kind)
                _uiState.update {
                    it.copy(
                        pendingPayment = PendingTripPayment(
                            tripId = tripId,
                            kind = kind,
                            clientSecret = intent.clientSecret.orEmpty(),
                            publishableKey = intent.publishableKey.orEmpty(),
                        ),
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(payingKind = null, paymentError = e.message) }
            }
        }
    }

    fun onTripPaymentPresented() {
        _uiState.update { it.copy(pendingPayment = null) }
    }

    fun onTripPaymentCompleted(tripId: String) {
        _uiState.update { it.copy(payingKind = null, pendingPayment = null, paymentError = null) }
        refreshTrip(tripId)
        loadPaymentInfo(tripId)
    }

    fun onTripPaymentCanceled() {
        _uiState.update { it.copy(payingKind = null, pendingPayment = null) }
    }

    fun onTripPaymentFailed(message: String) {
        _uiState.update { it.copy(payingKind = null, pendingPayment = null, paymentError = message) }
    }

    fun startHostOnboarding(onUrl: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isOnboarding = true, paymentError = null) }
            try {
                val url = repository.stripeConnectOnboardUrl()
                _uiState.update { it.copy(isOnboarding = false) }
                onUrl(url)
            } catch (e: Exception) {
                _uiState.update { it.copy(isOnboarding = false, paymentError = e.message) }
            }
        }
    }

    fun trip(id: String): GolfTrip? = _uiState.value.trips.firstOrNull { it.id == id }

    fun tripsForFilter(filter: TripListFilter, user: User?): List<GolfTrip> {
        val filtered = _uiState.value.trips.filter { it.matchesListFilter(filter, user) }
        return if (filter == TripListFilter.Upcoming) {
            filtered.sortedBy { it.parsedStart() ?: Instant.EPOCH }
        } else {
            filtered.sortedByDescending { it.parsedStart() ?: Instant.EPOCH }
        }
    }

    fun upcomingTrips(user: User?): List<GolfTrip> {
        val now = Instant.now()
        return _uiState.value.trips.filter { trip ->
            val end = trip.parsedEnd() ?: trip.parsedStart()
            end == null || end.isAfter(now.minusSeconds(24 * 3600))
        }.filter { !it.isDeclinedBy(user) }
    }

    fun declinedTrips(user: User?): List<GolfTrip> {
        return _uiState.value.trips
            .filter { it.isActiveDeclined(user) }
            .sortedByDescending { it.parsedStart() ?: Instant.EPOCH }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        stopChatPolling()
        super.onCleared()
    }

    private fun upsertTrip(trip: GolfTrip) {
        _uiState.update { state ->
            val exists = state.trips.any { it.id == trip.id }
            val trips = if (exists) {
                state.trips.map { if (it.id == trip.id) trip else it }
            } else {
                listOf(trip) + state.trips
            }
            state.copy(trips = trips.sortedBy { it.parsedStart() ?: Instant.EPOCH })
        }
    }

    class Factory(
        private val repository: LinksideRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TripViewModel(repository) as T
    }
}
