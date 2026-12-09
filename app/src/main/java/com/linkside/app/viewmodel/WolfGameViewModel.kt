package com.linkside.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.linkside.app.data.model.WolfGame
import com.linkside.app.data.model.WolfPlayer
import com.linkside.app.data.repository.LinksideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WolfGameUiState(
    val game: WolfGame? = null,
    val candidates: List<WolfPlayer> = emptyList(),
    val canManage: Boolean = false,
    val isBusy: Boolean = false,
    val hasLoaded: Boolean = false,
    val errorMessage: String? = null,
)

class WolfGameViewModel(
    private val repository: LinksideRepository,
    private val teeTimeId: String,
) : ViewModel() {
    private val _uiState = MutableStateFlow(WolfGameUiState())
    val uiState: StateFlow<WolfGameUiState> = _uiState.asStateFlow()

    fun load() {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            try {
                val response = repository.fetchWolfGame(teeTimeId)
                _uiState.update {
                    it.copy(
                        game = response.game,
                        canManage = response.canManage == true,
                        candidates = response.candidates.orEmpty(),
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

    fun create(playerIds: List<String>, holeCount: Int, startHole: Int = 1) {
        val state = _uiState.value
        if (state.isBusy || !state.canManage || state.game != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            try {
                val response = repository.createWolfGame(teeTimeId, playerIds, holeCount, startHole)
                _uiState.update {
                    it.copy(game = response.game, isBusy = false, errorMessage = null)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isBusy = false, errorMessage = e.message) }
            }
        }
    }

    fun setChoice(hole: Int, mode: String?, partnerId: String?) {
        val state = _uiState.value
        val revision = state.game?.revision ?: return
        if (state.isBusy || !state.canManage) return
        write {
            repository.saveWolfHole(teeTimeId, hole, revision, mode, partnerId)
        }
    }

    fun link(playerId: String, scorecardName: String?) {
        val state = _uiState.value
        val revision = state.game?.revision ?: return
        if (state.isBusy || !state.canManage) return
        write {
            repository.linkWolfPlayer(teeTimeId, playerId, revision, scorecardName)
        }
    }

    private fun write(block: suspend () -> com.linkside.app.data.model.WolfGameResponse) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            try {
                val response = block()
                val saved = response.game
                    ?: throw IllegalStateException("Wolf could not be saved.")
                _uiState.update { it.copy(game = saved, isBusy = false) }
            } catch (e: Exception) {
                // 409 stale revision: show message and reload — never retry the write with a new revision.
                val message = e.message
                try {
                    val response = repository.fetchWolfGame(teeTimeId)
                    _uiState.update {
                        it.copy(
                            game = response.game ?: it.game,
                            canManage = response.canManage == true,
                            candidates = response.candidates.orEmpty(),
                            isBusy = false,
                            errorMessage = message,
                        )
                    }
                } catch (_: Exception) {
                    _uiState.update { it.copy(isBusy = false, errorMessage = message) }
                }
            }
        }
    }

    class Factory(
        private val repository: LinksideRepository,
        private val teeTimeId: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WolfGameViewModel(repository, teeTimeId) as T
        }
    }
}
