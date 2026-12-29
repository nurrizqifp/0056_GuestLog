package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.modeldata.MempelaiGreetingDto
import com.rizqi.guestlog.repositori.EventRepository
import com.rizqi.guestlog.repositori.GreetingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MempelaiGreetingUiState(
    val events: List<EventDto> = emptyList(),
    val selectedEvent: EventDto? = null,
    val eventId: Int = 0,
    val greetings: List<MempelaiGreetingDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class MempelaiGreetingViewModel(
    private val greetingRepository: GreetingRepository,
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MempelaiGreetingUiState())
    val uiState: StateFlow<MempelaiGreetingUiState> = _uiState.asStateFlow()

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
                        _uiState.update { it.copy(isLoading = false, greetings = emptyList()) }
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

    fun loadGreetings(eventId: Int) {
        initWithOptionalEvent(eventId)
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        refresh()
    }

    fun refresh() {
        val cur = _uiState.value
        if (cur.eventId <= 0) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = greetingRepository.getMempelaiGreetings(cur.eventId, cur.searchQuery)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(greetings = res.data, isLoading = false) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteGreeting(id: Int) {
        viewModelScope.launch {
            when (val res = greetingRepository.deleteMempelaiGreeting(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(feedbackMessage = "Ucapan berhasil dihapus.") }
                    refresh()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(feedbackMessage = res.message) }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
