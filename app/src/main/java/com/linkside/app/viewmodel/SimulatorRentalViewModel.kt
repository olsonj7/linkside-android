package com.linkside.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.linkside.app.data.model.SimulatorBooking
import com.linkside.app.data.model.SimulatorCatalog
import com.linkside.app.data.repository.LinksideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SimulatorRentalUiState(
    val catalog: SimulatorCatalog? = null,
    val myBookings: List<SimulatorBooking> = emptyList(),
    val isLoadingCatalog: Boolean = false,
    val isLoadingBookings: Boolean = false,
    val errorMessage: String? = null,
)

class SimulatorRentalViewModel(
    private val repository: LinksideRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SimulatorRentalUiState())
    val uiState: StateFlow<SimulatorRentalUiState> = _uiState.asStateFlow()

    fun loadCatalog(force: Boolean = false) {
        if (_uiState.value.catalog != null && !force) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCatalog = true, errorMessage = null) }
            try {
                val catalog = repository.fetchSimulatorCatalog()
                _uiState.update { it.copy(catalog = catalog, isLoadingCatalog = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingCatalog = false, errorMessage = e.message) }
            }
        }
    }

    fun loadMyBookings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingBookings = true, errorMessage = null) }
            try {
                val bookings = repository.fetchMySimulatorBookings()
                _uiState.update { it.copy(myBookings = bookings, isLoadingBookings = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingBookings = false, errorMessage = e.message) }
            }
        }
    }

    class Factory(
        private val repository: LinksideRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SimulatorRentalViewModel(repository) as T
    }
}
