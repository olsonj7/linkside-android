package com.linkside.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.linkside.app.data.model.CreateOutingResult
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.Outing
import com.linkside.app.data.model.OutingRosterEntry
import com.linkside.app.data.model.TeeTime
import com.linkside.app.data.model.User
import com.linkside.app.data.repository.LinksideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

data class OutingUiState(
    val outings: List<Outing> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val weatherTeeTime: TeeTime? = null,
)

class OutingViewModel(
    private val repository: LinksideRepository,
) : ViewModel() {
    var currentUser: User? = null

    private val _uiState = MutableStateFlow(OutingUiState())
    val uiState: StateFlow<OutingUiState> = _uiState.asStateFlow()

    fun loadOutings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val all = repository.fetchOutings()
                _uiState.update { it.copy(outings = all, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun outing(id: String): Outing? = _uiState.value.outings.firstOrNull { it.id == id }

    fun upcomingOutings(): List<Outing> = _uiState.value.outings.filter { !it.isPast() }

    fun pastOutings(user: User?): List<Outing> {
        if (user == null) return emptyList()
        return _uiState.value.outings.filter { outing ->
            if (!outing.isPast()) return@filter false
            if (outing.creatorId == user.id) return@filter true
            outing.roster.any { entry ->
                entry.status == "yes" &&
                    ((!entry.userId.isNullOrBlank() && entry.userId == user.id) ||
                        (!entry.phone.isNullOrBlank() && !user.phone.isNullOrBlank() &&
                            entry.phone == user.phone))
            }
        }
    }

    fun createOuting(
        courseName: String,
        courseId: String?,
        date: Instant,
        name: String?,
        slotTimes: List<Instant>,
        invites: List<Friend>,
        onSuccess: (CreateOutingResult) -> Unit,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = repository.createOuting(
                    courseName = courseName,
                    courseId = courseId,
                    date = date,
                    name = name,
                    slotTimes = slotTimes,
                    invites = invites,
                )
                _uiState.update {
                    it.copy(outings = listOf(result.outing) + it.outings, isLoading = false)
                }
                onSuccess(result)
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun refreshOuting(id: String) {
        viewModelScope.launch {
            try {
                val fresh = repository.fetchOuting(id)
                upsert(fresh)
                loadWeather(fresh)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun loadWeather(outing: Outing) {
        val slotId = outing.slots.firstOrNull()?.id ?: return
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(weatherTeeTime = repository.fetchTeeTime(slotId)) }
            } catch (_: Exception) {
                _uiState.update { it.copy(weatherTeeTime = null) }
            }
        }
    }

    fun reassign(outingId: String, golfer: OutingRosterEntry, slotId: String) {
        viewModelScope.launch {
            try {
                upsert(repository.reassignOutingGolfer(outingId, golfer.phone, golfer.userId, slotId))
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun setStatus(outingId: String, golfer: OutingRosterEntry?, status: String) {
        viewModelScope.launch {
            try {
                upsert(
                    repository.setOutingRsvp(
                        outingId = outingId,
                        status = status,
                        phone = golfer?.phone,
                        userId = golfer?.userId,
                    ),
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun removeGolfer(outingId: String, golfer: OutingRosterEntry) {
        viewModelScope.launch {
            try {
                upsert(repository.removeOutingInvite(outingId, golfer.phone, golfer.userId))
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun addGolfers(outingId: String, invites: List<Friend>) {
        viewModelScope.launch {
            try {
                upsert(repository.addOutingInvites(outingId, invites))
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun updateOuting(
        outingId: String,
        name: String?,
        date: Instant,
        slotTimes: List<Instant>,
        onSuccess: (Outing) -> Unit,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val updated = repository.updateOuting(outingId, name, date, slotTimes)
                upsert(updated)
                _uiState.update { it.copy(isLoading = false) }
                onSuccess(updated)
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun cancel(outingId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                repository.cancelOuting(outingId)
                _uiState.update {
                    it.copy(
                        outings = it.outings.filterNot { outing -> outing.id == outingId },
                        isLoading = false,
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun upsert(outing: Outing) {
        _uiState.update { state ->
            val exists = state.outings.any { it.id == outing.id }
            val outings = if (exists) {
                state.outings.map { if (it.id == outing.id) outing else it }
            } else {
                listOf(outing) + state.outings
            }
            state.copy(outings = outings)
        }
    }

    class Factory(
        private val repository: LinksideRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            OutingViewModel(repository) as T
    }
}
