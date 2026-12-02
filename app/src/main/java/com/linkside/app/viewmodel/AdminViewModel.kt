package com.linkside.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.linkside.app.data.model.SimulatorBooking
import com.linkside.app.data.repository.LinksideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val bookings: List<SimulatorBooking> = emptyList(),
    val selectedBooking: SimulatorBooking? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
)

class AdminViewModel(
    private val repository: LinksideRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun loadBookings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val bookings = repository.adminFetchSimulatorBookings()
                _uiState.update { it.copy(bookings = bookings, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun loadBooking(id: String, initial: SimulatorBooking? = null) {
        if (initial != null) {
            _uiState.update { it.copy(selectedBooking = initial) }
        }
        viewModelScope.launch {
            try {
                val booking = repository.adminFetchSimulatorBooking(id)
                _uiState.update { state ->
                    state.copy(
                        selectedBooking = booking,
                        bookings = state.bookings.map { if (it.id == booking.id) booking else it },
                    )
                }
            } catch (e: Exception) {
                if (_uiState.value.selectedBooking == null) {
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
            }
        }
    }

    fun submitDeliverySignature(
        bookingId: String,
        signatureDataUrl: String,
        signedName: String,
        onSuccess: (SimulatorBooking) -> Unit,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            try {
                val updated = repository.adminSubmitDeliverySignature(bookingId, signatureDataUrl, signedName)
                _uiState.update { state ->
                    state.copy(
                        isSubmitting = false,
                        selectedBooking = updated,
                        bookings = state.bookings.map { if (it.id == updated.id) updated else it },
                    )
                }
                onSuccess(updated)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(
        private val repository: LinksideRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AdminViewModel(repository) as T
    }
}
