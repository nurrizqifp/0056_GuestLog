package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.modeldata.MempelaiAttendanceDto
import com.rizqi.guestlog.repositori.AttendanceRepository
import com.rizqi.guestlog.repositori.EventRepository
import com.rizqi.guestlog.repositori.LocalFileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MempelaiAttendanceUiState(
    val events: List<EventDto> = emptyList(),
    val selectedEvent: EventDto? = null,
    val eventId: Int = 0,
    val attendances: List<MempelaiAttendanceDto> = emptyList(),
    val isLoading: Boolean = true,
    val isExporting: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class MempelaiAttendanceViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val eventRepository: EventRepository,
    private val localFileRepository: LocalFileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MempelaiAttendanceUiState())
    val uiState: StateFlow<MempelaiAttendanceUiState> = _uiState.asStateFlow()

    fun initWithOptionalEvent(eventId: Int?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val evRes = eventRepository.getMempelaiEvents()) {
                is ApiResult.Success -> {
                    val list = evRes.data
                    val target = when {
                        eventId != null && eventId > 0 -> list.firstOrNull { it.id == eventId }
                            ?: list.firstOrNull { it.status == "AKTIF" }
                            ?: list.firstOrNull()
                        _uiState.value.eventId > 0 -> list.firstOrNull { it.id == _uiState.value.eventId }
                            ?: list.firstOrNull { it.status == "AKTIF" }
                            ?: list.firstOrNull()
                        else -> list.firstOrNull { it.status == "AKTIF" } ?: list.firstOrNull()
                    }
                    _uiState.update {
                        it.copy(
                            events = list,
                            selectedEvent = target,
                            eventId = target?.id ?: 0
                        )
                    }
                    if (target != null) {
                        refresh()
                    } else {
                        _uiState.update { it.copy(isLoading = false, attendances = emptyList()) }
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = evRes.message) }
                }
            }
        }
    }

    fun selectEvent(event: EventDto) {
        _uiState.update { it.copy(selectedEvent = event, eventId = event.id) }
        refresh()
    }

    fun loadAttendances(eventId: Int) {
        initWithOptionalEvent(eventId)
    }

    fun refresh() {
        val eventId = _uiState.value.eventId
        if (eventId <= 0) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = attendanceRepository.getMempelaiAttendances(eventId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(attendances = res.data, isLoading = false) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun exportCsv() {
        val eventId = _uiState.value.eventId
        val coupleSlug = _uiState.value.selectedEvent?.namaMempelai
            ?.replace(Regex("[^A-Za-z0-9]+"), "_")
            ?.trim('_')
            ?.take(24)
            .orEmpty()
        if (eventId <= 0) return
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, feedbackMessage = null) }
            when (val res = attendanceRepository.downloadAttendanceCsv(eventId)) {
                is ApiResult.Success -> {
                    val fileName = if (coupleSlug.isNotBlank()) {
                        "Kehadiran_${coupleSlug}.csv"
                    } else {
                        "kehadiran-acara-$eventId.csv"
                    }
                    val saved = localFileRepository.saveCsvToDownloads(fileName, res.data)
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            feedbackMessage = saved.fold(
                                onSuccess = { f -> "Berhasil disimpan ke Download: ${f.displayName}" },
                                onFailure = { e -> e.message ?: "Gagal menyimpan berkas CSV." }
                            )
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isExporting = false, feedbackMessage = res.message) }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
