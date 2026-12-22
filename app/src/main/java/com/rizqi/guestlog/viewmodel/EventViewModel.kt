package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.CategoryDto
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.modeldata.EventFormState
import com.rizqi.guestlog.modeldata.UserDto
import com.rizqi.guestlog.modeldata.toCreateRequest
import com.rizqi.guestlog.modeldata.toFormState
import com.rizqi.guestlog.modeldata.toUpdateRequest
import com.rizqi.guestlog.repositori.CategoryRepository
import com.rizqi.guestlog.repositori.EventRepository
import com.rizqi.guestlog.repositori.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EventListUiState(
    val events: List<EventDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

data class EventFormUiState(
    val form: EventFormState = EventFormState(),
    val categories: List<CategoryDto> = emptyList(),
    val mempelaiUsers: List<UserDto> = emptyList(),
    val fieldErrors: Map<String, String> = emptyMap(),
    val isLoadingOptions: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val savedSuccess: Boolean = false
)

class EventViewModel(
    private val eventRepository: EventRepository,
    private val categoryRepository: CategoryRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _listState = MutableStateFlow(EventListUiState())
    val listState: StateFlow<EventListUiState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow(EventFormUiState())
    val formState: StateFlow<EventFormUiState> = _formState.asStateFlow()

    init {
        loadEvents()
    }

    fun onSearchChange(query: String) {
        _listState.update { it.copy(searchQuery = query) }
        loadEvents()
    }

    fun onStatusFilterChange(status: String?) {
        _listState.update { it.copy(selectedStatus = status) }
        loadEvents()
    }

    fun loadEvents() {
        val current = _listState.value
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val res = eventRepository.getPanitiaEvents(
                    status = current.selectedStatus,
                    query = current.searchQuery
                )
            ) {
                is ApiResult.Success -> {
                    _listState.update { it.copy(events = res.data, isLoading = false) }
                }
                is ApiResult.Error -> {
                    _listState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteOrArchiveEvent(eventId: Int) {
        viewModelScope.launch {
            when (val res = eventRepository.deleteOrArchiveEvent(eventId)) {
                is ApiResult.Success -> {
                    val msg = if (res.data.action == "ARCHIVED") {
                        "Acara memiliki data kehadiran sehingga diarsipkan."
                    } else {
                        "Acara berhasil dihapus permanen."
                    }
                    _listState.update { it.copy(feedbackMessage = msg) }
                    loadEvents()
                }
                is ApiResult.Error -> {
                    _listState.update { it.copy(feedbackMessage = res.message) }
                }
            }
        }
    }

    fun clearFeedback() {
        _listState.update { it.copy(feedbackMessage = null) }
    }

    fun initForm(eventId: Int?) {
        viewModelScope.launch {
            _formState.value = EventFormUiState(isLoadingOptions = true)
            val categoriesRes = categoryRepository.getCategories()
            val usersRes = userRepository.getUsers(status = "AKTIF")
            val categories = (categoriesRes as? ApiResult.Success)?.data ?: emptyList()
            val mempelaiList = ((usersRes as? ApiResult.Success)?.data ?: emptyList())
                .filter { it.role == "MEMPELAI" }

            var initialForm = EventFormState()
            var loadError: String? = null
            if (eventId != null && eventId > 0) {
                when (val detailRes = eventRepository.getEventDetail(eventId)) {
                    is ApiResult.Success -> initialForm = detailRes.data.toFormState()
                    is ApiResult.Error -> loadError = detailRes.message
                }
            }

            _formState.value = EventFormUiState(
                form = initialForm,
                categories = categories,
                mempelaiUsers = mempelaiList,
                isLoadingOptions = false,
                errorMessage = loadError
            )
        }
    }

    fun updateForm(transform: (EventFormState) -> EventFormState) {
        _formState.update {
            it.copy(form = transform(it.form), fieldErrors = emptyMap(), errorMessage = null)
        }
    }

    fun saveEvent() {
        val current = _formState.value
        val form = current.form
        val errors = mutableMapOf<String, String>()

        if (form.namaAcara.trim().isEmpty()) errors["namaAcara"] = "Nama acara wajib diisi"
        if (form.namaMempelai.trim().isEmpty()) errors["namaMempelai"] = "Nama mempelai wajib diisi"
        if (form.kategoriId == null) errors["kategoriId"] = "Kategori wajib dipilih"
        if (form.mempelaiId == null) errors["mempelaiId"] = "Akun Mempelai wajib dipilih"
        if (form.lokasi.trim().isEmpty()) errors["lokasi"] = "Lokasi wajib diisi"

        val parsedDate = runCatching { LocalDate.parse(form.tanggal.trim()) }.getOrNull()
        if (parsedDate == null) {
            errors["tanggal"] = "Format tanggal harus YYYY-MM-DD"
        } else if (parsedDate.isBefore(LocalDate.now())) {
            errors["tanggal"] = "Tanggal tidak boleh sebelum hari ini"
        }

        if (!Regex("""^\d{2}:\d{2}(:\d{2})?$""").matches(form.waktu.trim())) {
            errors["waktu"] = "Format waktu harus HH:mm"
        }

        if (errors.isNotEmpty()) {
            _formState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (form.id == null) {
                eventRepository.createEvent(form.toCreateRequest())
            } else {
                eventRepository.updateEvent(form.id, form.toUpdateRequest())
            }
            when (result) {
                is ApiResult.Success -> {
                    _formState.update { it.copy(isSaving = false, savedSuccess = true) }
                    loadEvents()
                }
                is ApiResult.Error -> {
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            fieldErrors = result.fields,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }
}
