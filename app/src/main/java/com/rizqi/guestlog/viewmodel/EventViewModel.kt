package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.CategoryDto
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.modeldata.EventFormState
import com.rizqi.guestlog.modeldata.IndonesiaRegions
import com.rizqi.guestlog.modeldata.InputValidators
import com.rizqi.guestlog.modeldata.RegionItem
import com.rizqi.guestlog.modeldata.UserDto
import com.rizqi.guestlog.modeldata.composeEventAddress
import com.rizqi.guestlog.modeldata.parseStructuredAddress
import com.rizqi.guestlog.modeldata.toCreateRequest
import com.rizqi.guestlog.modeldata.toFormState
import com.rizqi.guestlog.modeldata.toUpdateRequest
import com.rizqi.guestlog.repositori.CategoryRepository
import com.rizqi.guestlog.repositori.EventRepository
import com.rizqi.guestlog.repositori.RegionRepository
import com.rizqi.guestlog.repositori.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EventListUiState(
    val events: List<EventDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String? = "AKTIF",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

data class EventFormUiState(
    val form: EventFormState = EventFormState(),
    val categories: List<CategoryDto> = emptyList(),
    val mempelaiUsers: List<UserDto> = emptyList(),
    val regions: IndonesiaRegions = IndonesiaRegions(),
    val selectedProvince: RegionItem? = null,
    val selectedRegency: RegionItem? = null,
    val selectedDistrict: RegionItem? = null,
    val selectedVillage: RegionItem? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isLoadingOptions: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val savedSuccess: Boolean = false
)

class EventViewModel(
    private val eventRepository: EventRepository,
    private val categoryRepository: CategoryRepository,
    private val userRepository: UserRepository,
    private val regionRepository: RegionRepository
) : ViewModel() {

    private val _listState = MutableStateFlow(EventListUiState())
    val listState: StateFlow<EventListUiState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow(EventFormUiState())
    val formState: StateFlow<EventFormUiState> = _formState.asStateFlow()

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
            val regions = regionRepository.getIndonesiaRegions()
            val categories = (categoriesRes as? ApiResult.Success)?.data ?: emptyList()
            val mempelaiList = ((usersRes as? ApiResult.Success)?.data ?: emptyList())
                .filter { it.role == "MEMPELAI" }

            var initialForm = EventFormState()
            var loadError: String? = null
            var effectiveMempelaiList = mempelaiList
            var province: RegionItem? = null
            var regency: RegionItem? = null
            var district: RegionItem? = null
            var village: RegionItem? = null
            if (eventId != null && eventId > 0) {
                when (val detailRes = eventRepository.getEventDetail(eventId)) {
                    is ApiResult.Success -> {
                        val detail = detailRes.data
                        initialForm = detail.toFormState()
                        val parsedAddress = parseStructuredAddress(
                            alamat = initialForm.alamat,
                            regions = regions
                        )
                        province = parsedAddress.province
                        regency = parsedAddress.regency
                        district = parsedAddress.district
                        if (district != null) {
                            val loadedVillages = regionRepository.getVillages(district.code)
                            val villageName = parsedAddress.villageName
                            if (!villageName.isNullOrBlank()) {
                                village = loadedVillages.firstOrNull {
                                    it.name.equals(villageName, ignoreCase = true)
                                }
                            }
                        }
                        val ownerId = detail.mempelaiId
                        if (ownerId != null && effectiveMempelaiList.none { it.id == ownerId }) {
                            effectiveMempelaiList = effectiveMempelaiList + UserDto(
                                id = ownerId,
                                nama = detail.namaAkunMempelai ?: "Akun Mempelai #$ownerId",
                                email = "Akun nonaktif/belum aktif",
                                role = "MEMPELAI",
                                status = "NONAKTIF"
                            )
                        }
                    }
                    is ApiResult.Error -> loadError = detailRes.message
                }
            }

            _formState.value = EventFormUiState(
                form = initialForm,
                categories = categories,
                mempelaiUsers = effectiveMempelaiList,
                regions = regions,
                selectedProvince = province,
                selectedRegency = regency,
                selectedDistrict = district,
                selectedVillage = village,
                isLoadingOptions = false,
                errorMessage = loadError
            )
        }
    }

    suspend fun loadVillages(districtCode: String): List<RegionItem> =
        regionRepository.getVillages(districtCode)

    fun selectAddress(
        province: RegionItem,
        regency: RegionItem,
        district: RegionItem,
        village: RegionItem
    ) {
        _formState.update { state ->
            state.copy(
                form = state.form.copy(
                    alamat = composeEventAddress(
                        villageName = village.name,
                        districtName = district.name,
                        regencyName = regency.name,
                        provinceName = province.name
                    )
                ),
                selectedProvince = province,
                selectedRegency = regency,
                selectedDistrict = district,
                selectedVillage = village,
                fieldErrors = state.fieldErrors - "alamat",
                errorMessage = null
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

        InputValidators.validateStructuredTitle(
            value = form.namaAcara,
            minLen = 3,
            maxLen = 80,
            label = "Nama acara"
        )?.let { errors["namaAcara"] = it }
        InputValidators.validatePersonName(
            value = form.namaMempelai,
            minLen = 3,
            maxLen = 100,
            label = "Nama mempelai"
        )?.let { errors["namaMempelai"] = it }
        if (form.kategoriId == null) errors["kategoriId"] = "Kategori wajib dipilih"
        if (form.mempelaiId == null) errors["mempelaiId"] = "Akun Mempelai wajib dipilih"
        InputValidators.validateStructuredTitle(
            value = form.lokasi,
            minLen = 3,
            maxLen = 100,
            label = "Lokasi"
        )?.let { errors["lokasi"] = it }
        InputValidators.validateAddress(
            value = form.alamat,
            maxLen = 200,
            required = true
        )?.let { errors["alamat"] = it }
        InputValidators.validateMeaningfulText(
            value = form.deskripsi,
            minLen = 0,
            maxLen = 250,
            required = false,
            label = "Deskripsi"
        )?.let { errors["deskripsi"] = it }

        val allowPastDate = form.id != null && form.tanggal.trim() == form.originalTanggal
        val allowPastTime = allowPastDate && form.waktu.trim().take(5) == form.originalWaktu
        InputValidators.validateIsoDate(form.tanggal, allowPast = allowPastDate)
            ?.let { errors["tanggal"] = it }
        InputValidators.validateTime24h(
            value = form.waktu,
            eventDateIso = form.tanggal.trim(),
            allowPastTime = allowPastTime
        )?.let { errors["waktu"] = it }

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
