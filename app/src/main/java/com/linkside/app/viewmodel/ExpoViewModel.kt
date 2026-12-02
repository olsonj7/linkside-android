package com.linkside.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.linkside.app.data.model.ExpoStatus
import com.linkside.app.data.repository.LinksideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExpoUiState(
    val status: ExpoStatus? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class ExpoViewModel(
    private val repository: LinksideRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExpoUiState())
    val uiState: StateFlow<ExpoUiState> = _uiState.asStateFlow()

    private var eventId: String = ""

    fun join(eventId: String) {
        val trimmed = eventId.trim()
        if (trimmed.isEmpty()) return
        this.eventId = trimmed
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val status = repository.joinExpo(trimmed)
                _uiState.update { it.copy(status = status, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun claimSpinToken() {
        val id = eventId
        if (id.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val token = repository.claimExpoSpinToken(id)
                val current = _uiState.value.status
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        status = ExpoStatus(
                            joined = true,
                            qualified = true,
                            inviteCount = current?.inviteCount ?: 3,
                            spinToken = token,
                            spinUsed = false,
                        ),
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    class Factory(
        private val repository: LinksideRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ExpoViewModel(repository) as T
    }
}
