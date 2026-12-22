package com.linkside.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.linkside.app.data.model.SKINS_SIDE_GAME_FORMATS
import com.linkside.app.data.model.SkinsGame
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.UpdateTournamentRequest
import com.linkside.app.data.model.skinsCentsFromDollars
import com.linkside.app.data.model.skinsDollarsText
import com.linkside.app.data.model.skinsReminderNotice
import com.linkside.app.data.model.skinsVenmoPayUrl
import com.linkside.app.data.repository.LinksideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TournamentSkinsUiState(
    val tournament: Tournament? = null,
    val game: SkinsGame? = null,
    val enabled: Boolean = false,
    val holes: Int = 18,
    val buyInDollars: String = "",
    val venmoHandle: String = "",
    val isBusy: Boolean = false,
    val hasLoaded: Boolean = false,
    val errorMessage: String? = null,
    val notice: String? = null,
    val pendingPayment: PendingSkinsPayment? = null,
)

data class PendingSkinsPayment(
    val entryId: String,
    val paymentIntentId: String,
    val clientSecret: String,
    val publishableKey: String,
)

class TournamentSkinsViewModel(
    private val repository: LinksideRepository,
    private val tournamentId: String,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TournamentSkinsUiState())
    val uiState: StateFlow<TournamentSkinsUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            try {
                val (tournament, _) = repository.fetchTournament(tournamentId)
                val buyIn = tournament.skinsBuyInCents ?: 0
                val game = if (tournament.hasSkins) {
                    runCatching { repository.fetchSkinsGame(tournamentId) }.getOrNull()
                } else {
                    null
                }
                _uiState.update {
                    it.copy(
                        tournament = tournament,
                        game = game,
                        enabled = tournament.hasSkins,
                        holes = tournament.skinsHoles ?: 18,
                        buyInDollars = if (buyIn > 0) skinsDollarsText(buyIn) else "",
                        venmoHandle = tournament.skinsVenmoHandle.orEmpty(),
                        isBusy = false,
                        hasLoaded = true,
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isBusy = false, hasLoaded = true, errorMessage = e.message)
                }
            }
        }
    }

    fun setEnabled(value: Boolean) = _uiState.update { it.copy(enabled = value) }
    fun setHoles(value: Int) = _uiState.update { it.copy(holes = value) }
    fun setBuyInDollars(value: String) = _uiState.update { it.copy(buyInDollars = value) }
    fun setVenmoHandle(value: String) = _uiState.update { it.copy(venmoHandle = value) }

    fun saveSettings(canToggle: Boolean) {
        val state = _uiState.value
        val cents = skinsCentsFromDollars(state.buyInDollars)
        if (cents == null) {
            _uiState.update { it.copy(errorMessage = "Enter a buy-in between $0 and $1,000.") }
            return
        }
        val handle = state.venmoHandle.trim().removePrefix("@").ifEmpty { null }
        runAction {
            repository.updateTournament(
                tournamentId,
                UpdateTournamentRequest(
                    skinsEnabled = if (canToggle) state.enabled else null,
                    skinsHoles = state.holes,
                    skinsBuyInCents = cents,
                    skinsVenmoHandle = handle,
                ),
            )
        }
    }

    fun join(entrantId: String? = null) {
        runAction { repository.joinSkinsGame(tournamentId, entrantId) }
    }

    fun remove(entryId: String) {
        runAction {
            if (repository.removeSkinsEntry(tournamentId, entryId)) {
                _uiState.update { it.copy(notice = "Removed. The card payment was refunded.") }
            }
        }
    }

    fun markPaid(entryId: String, paid: Boolean, method: String = "venmo") {
        runAction { repository.markSkinsEntryPaid(tournamentId, entryId, paid, method) }
    }

    fun claimPaid(entryId: String, claimed: Boolean, method: String = "venmo") {
        runAction {
            repository.claimSkinsPaid(tournamentId, entryId, claimed, method)
            if (claimed) {
                _uiState.update { it.copy(notice = "Sent. The organizer will confirm your payment.") }
            }
        }
    }

    fun remindUnpaid() {
        runAction {
            val result = repository.remindUnpaidSkins(tournamentId)
            _uiState.update {
                it.copy(
                    notice = skinsReminderNotice(result.reminded, result.skippedRecently, result.noAccount),
                )
            }
        }
    }

    fun venmoUrl(note: String): String? {
        val state = _uiState.value
        val handle = state.game?.settings?.venmoHandle ?: state.venmoHandle
        if (handle.isNullOrBlank()) return null
        val buyIn = state.game?.settings?.buyInCents
            ?: state.tournament?.skinsBuyInCents
            ?: 0
        if (buyIn <= 0) return null
        return skinsVenmoPayUrl(handle, buyIn, note)
    }

    fun startPayment(entryId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            try {
                val intent = repository.createSkinsPaymentIntent(tournamentId, entryId)
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        pendingPayment = PendingSkinsPayment(
                            entryId = entryId,
                            paymentIntentId = intent.paymentIntentId!!,
                            clientSecret = intent.clientSecret!!,
                            publishableKey = intent.publishableKey.orEmpty(),
                        ),
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isBusy = false, errorMessage = e.message) }
            }
        }
    }

    fun clearPendingPayment() = _uiState.update { it.copy(pendingPayment = null) }

    fun paymentFailed(message: String) {
        _uiState.update { it.copy(pendingPayment = null, errorMessage = message) }
    }

    fun confirmPayment() {
        val pending = _uiState.value.pendingPayment ?: return
        _uiState.update { it.copy(pendingPayment = null) }
        runAction {
            repository.confirmSkinsPayment(tournamentId, pending.entryId, pending.paymentIntentId)
            _uiState.update { it.copy(notice = "Buy-in paid. You're in the skins game.") }
        }
    }

    fun canToggleSideGame(format: String?): Boolean =
        format != null && format in SKINS_SIDE_GAME_FORMATS

    private fun runAction(block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null, notice = null) }
            try {
                block()
                _uiState.update { it.copy(isBusy = false) }
                load()
            } catch (e: Exception) {
                _uiState.update { it.copy(isBusy = false, errorMessage = e.message) }
            }
        }
    }

    class Factory(
        private val repository: LinksideRepository,
        private val tournamentId: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TournamentSkinsViewModel(repository, tournamentId) as T
        }
    }
}
