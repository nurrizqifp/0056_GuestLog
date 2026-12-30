package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.repositori.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EventDetailUiState(
    val event: EventDto? = null,
    val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null,
    val deletedSuccess: Boolean = false
)

class EventDetailViewModel(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventDetailUiState())
    val uiState: StateFlow<EventDetailUiState> = _uiState.asStateFlow()

    fun loadDetail(eventId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = eventRepository.getEventDetail(eventId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(event = res.data, isLoading = false) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteOrArchive(eventId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            when (val res = eventRepository.deleteOrArchiveEvent(eventId)) {
                is ApiResult.Success -> {
                    if (res.data.action == "ARCHIVED") {
                        _uiState.update {
                            it.copy(
                                isDeleting = false,
                                feedbackMessage = "Acara memiliki data kehadiran sehingga diarsipkan."
                            )
                        }
                        loadDetail(eventId)
                    } else {
                        _uiState.update { it.copy(isDeleting = false, deletedSuccess = true) }
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isDeleting = false, feedbackMessage = res.message) }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
