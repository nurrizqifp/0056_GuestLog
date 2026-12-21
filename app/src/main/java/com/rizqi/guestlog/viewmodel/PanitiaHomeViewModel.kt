package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.repositori.AttendanceRepository
import com.rizqi.guestlog.repositori.AuthRepository
import com.rizqi.guestlog.repositori.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PanitiaHomeUiState(
    val staffName: String = "",
    val activeEvents: List<EventDto> = emptyList(),
    val archivedCount: Int = 0,
    val pendingCount: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class PanitiaHomeViewModel(
    private val authRepository: AuthRepository,
    private val eventRepository: EventRepository,
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PanitiaHomeUiState())
    val uiState: StateFlow<PanitiaHomeUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val session = authRepository.getCurrentSession()
            when (val res = eventRepository.getPanitiaEvents()) {
                is ApiResult.Success -> {
                    val active = res.data.filter { it.status == "AKTIF" }
                    val archived = res.data.count { it.status == "ARSIP" }
                    var totalPending = 0
                    for (ev in active) {
                        val attRes = attendanceRepository.getPanitiaAttendances(
                            eventId = ev.id,
                            status = "MENUNGGU"
                        )
                        if (attRes is ApiResult.Success) {
                            totalPending += attRes.data.size
                        }
                    }
                    _uiState.update {
                        it.copy(
                            staffName = session?.name.orEmpty(),
                            activeEvents = active,
                            archivedCount = archived,
                            pendingCount = totalPending,
                            isLoading = false
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            staffName = session?.name.orEmpty(),
                            isLoading = false,
                            errorMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onComplete()
        }
    }
}
