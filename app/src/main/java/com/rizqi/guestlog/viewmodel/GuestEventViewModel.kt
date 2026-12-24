package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.PublicEventDto
import com.rizqi.guestlog.repositori.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GuestEventsUiState(
    val events: List<PublicEventDto> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class GuestEventViewModel(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GuestEventsUiState())
    val uiState: StateFlow<GuestEventsUiState> = _uiState.asStateFlow()

    init {
        loadPublicEvents()
    }

    fun loadPublicEvents() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = eventRepository.getPublicEvents()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(events = res.data, isLoading = false) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }
}
