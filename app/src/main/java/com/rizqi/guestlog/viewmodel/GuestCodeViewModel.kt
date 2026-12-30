package com.rizqi.guestlog.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.GuestAttendanceStatusDto
import com.rizqi.guestlog.modeldata.InputValidators
import com.rizqi.guestlog.repositori.AttendanceRepository
import com.rizqi.guestlog.repositori.GreetingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GuestCodeUiState(
    val codeInput: String = "",
    val activeCode: String = "",
    val attendance: GuestAttendanceStatusDto? = null,
    val editName: String = "",
    val editStatusHadir: String = "HADIR",
    val editJumlahOrang: String = "1",
    val editProofUri: Uri? = null,
    val editProofLabel: String = "",
    val greetingText: String = "",
    val hasExistingGreeting: Boolean = false,
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val isGreetingLoading: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class GuestCodeViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val greetingRepository: GreetingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GuestCodeUiState())
    val uiState: StateFlow<GuestCodeUiState> = _uiState.asStateFlow()

    fun onCodeInputChange(value: String) {
        _uiState.update {
            it.copy(
                codeInput = InputValidators.sanitizeConfirmationCode(value),
                errorMessage = null,
                fieldErrors = emptyMap()
            )
        }
    }

    fun checkCode(overrideCode: String? = null) {
        val code = InputValidators.sanitizeConfirmationCode(overrideCode ?: _uiState.value.codeInput)
        if (code.length != 8) {
            _uiState.update {
                it.copy(fieldErrors = mapOf("kode" to "Kode konfirmasi harus 8 karakter"))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap(), feedbackMessage = null)
            }
            when (val res = attendanceRepository.getAttendanceByCode(code)) {
                is ApiResult.Success -> {
                    val data = res.data
                    _uiState.update {
                        it.copy(
                            codeInput = code,
                            activeCode = code,
                            attendance = data,
                            editName = data.nama,
                            editStatusHadir = data.statusHadir,
                            editJumlahOrang = data.jumlahOrang.toString(),
                            editProofUri = null,
                            editProofLabel = "",
                            isLoading = false
                        )
                    }
                    if (data.statusVerifikasi == "TERVERIFIKASI") {
                        loadGreeting(code)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, attendance = null, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun onEditNameChange(value: String) {
        _uiState.update { it.copy(editName = value, fieldErrors = it.fieldErrors - "namaTamu") }
    }

    fun onEditStatusHadirChange(value: String) {
        _uiState.update {
            it.copy(
                editStatusHadir = value,
                editJumlahOrang = if (value == "TIDAK_HADIR") "1" else it.editJumlahOrang,
                fieldErrors = it.fieldErrors - "jumlahOrang"
            )
        }
    }

    fun onEditJumlahOrangChange(value: String) {
        _uiState.update { it.copy(editJumlahOrang = value, fieldErrors = it.fieldErrors - "jumlahOrang") }
    }

    fun onEditProofSelected(uri: Uri?, label: String) {
        _uiState.update {
            it.copy(editProofUri = uri, editProofLabel = label, fieldErrors = it.fieldErrors - "bukti")
        }
    }

    fun updateAttendance() {
        val cur = _uiState.value
        val code = cur.activeCode
        if (code.isBlank()) return

        val errors = mutableMapOf<String, String>()
        val trimmedName = InputValidators.normalizeSpaces(cur.editName)
        val count = cur.editJumlahOrang.toIntOrNull()
        InputValidators.validatePersonName(cur.editName, 3, 60, "Nama tamu")?.let {
            errors["namaTamu"] = it
        }
        if (count == null || count !in 1..10) errors["jumlahOrang"] = "Jumlah orang harus 1–10"

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdating = true, feedbackMessage = null, fieldErrors = emptyMap()) }
            when (
                val res = attendanceRepository.updateAttendanceByCode(
                    code = code,
                    namaTamu = trimmedName,
                    statusHadir = cur.editStatusHadir,
                    jumlahOrang = count,
                    proofUri = cur.editProofUri
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isUpdating = false,
                            attendance = res.data,
                            editProofUri = null,
                            editProofLabel = "",
                            feedbackMessage = "Pengajuan diperbarui dan kembali berstatus MENUNGGU."
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isUpdating = false,
                            fieldErrors = res.fields,
                            feedbackMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun cancelAttendance() {
        val code = _uiState.value.activeCode
        if (code.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdating = true, feedbackMessage = null) }
            when (val res = attendanceRepository.deleteAttendanceByCode(code)) {
                is ApiResult.Success -> {
                    _uiState.value = GuestCodeUiState(
                        feedbackMessage = "Pengajuan kehadiran berhasil dibatalkan."
                    )
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isUpdating = false, feedbackMessage = res.message) }
                }
            }
        }
    }

    fun loadGreeting(code: String = _uiState.value.activeCode) {
        if (code.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGreetingLoading = true) }
            when (val res = greetingRepository.getGuestGreeting(code)) {
                is ApiResult.Success -> {
                    val text = res.data.ucapan.orEmpty()
                    _uiState.update {
                        it.copy(
                            isGreetingLoading = false,
                            greetingText = text,
                            hasExistingGreeting = !res.data.ucapan.isNullOrBlank()
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isGreetingLoading = false, feedbackMessage = res.message) }
                }
            }
        }
    }

    fun onGreetingChange(value: String) {
        _uiState.update { it.copy(greetingText = value, fieldErrors = it.fieldErrors - "ucapan") }
    }

    fun saveGreeting() {
        val cur = _uiState.value
        val code = cur.activeCode
        if (code.isBlank()) return
        val trimmed = cur.greetingText.trim()
        val greetingErr = InputValidators.validateMeaningfulText(
            value = cur.greetingText,
            minLen = 1,
            maxLen = 500,
            required = true,
            label = "Ucapan",
            minLetters = 1
        )
        if (greetingErr != null) {
            _uiState.update { it.copy(fieldErrors = mapOf("ucapan" to greetingErr)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isGreetingLoading = true, feedbackMessage = null) }
            when (val res = greetingRepository.upsertGuestGreeting(code, trimmed)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isGreetingLoading = false,
                            greetingText = res.data.ucapan.orEmpty(),
                            hasExistingGreeting = true,
                            feedbackMessage = "Ucapan berhasil disimpan."
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isGreetingLoading = false,
                            fieldErrors = res.fields,
                            feedbackMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun deleteGreeting() {
        val code = _uiState.value.activeCode
        if (code.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGreetingLoading = true, feedbackMessage = null) }
            when (val res = greetingRepository.deleteGuestGreeting(code)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isGreetingLoading = false,
                            greetingText = "",
                            hasExistingGreeting = false,
                            feedbackMessage = "Ucapan berhasil dihapus."
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isGreetingLoading = false, feedbackMessage = res.message) }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
