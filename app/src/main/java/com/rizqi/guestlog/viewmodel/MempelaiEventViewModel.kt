package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.repositori.AttendanceRepository
import com.rizqi.guestlog.repositori.AuthRepository
import com.rizqi.guestlog.repositori.EventRepository
import com.rizqi.guestlog.repositori.GreetingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MempelaiHomeUiState(
    val userName: String = "",
    val events: List<EventDto> = emptyList(),
    val pendingCount: Int = 0,
    val greetingCount: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class MempelaiEventViewModel(
    private val authRepository: AuthRepository,
    private val eventRepository: EventRepository,
    private val attendanceRepository: AttendanceRepository,
    private val greetingRepository: GreetingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MempelaiHomeUiState())
    val uiState: StateFlow<MempelaiHomeUiState> = _uiState.asStateFlow()

    init {
        loadMyEvents()
    }

    fun loadMyEvents() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val session = authRepository.getCurrentSession()
            when (val res = eventRepository.getMempelaiEvents()) {
                is ApiResult.Success -> {
                    val primary = res.data.firstOrNull { it.status == "AKTIF" } ?: res.data.firstOrNull()
                    var pending = 0
                    var greetings = 0
                    if (primary != null) {
                        val attRes = attendanceRepository.getMempelaiAttendances(primary.id)
                        if (attRes is ApiResult.Success) {
                            pending = attRes.data.count { it.statusVerifikasi == "MENUNGGU" }
                        }
                        val greetRes = greetingRepository.getMempelaiGreetings(primary.id)
                        if (greetRes is ApiResult.Success) {
                            greetings = greetRes.data.size
                        }
                    }
                    _uiState.update {
                        it.copy(
                            userName = session?.name.orEmpty(),
                            events = res.data,
                            pendingCount = pending,
                            greetingCount = greetings,
                            isLoading = false
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            userName = session?.name.orEmpty(),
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
