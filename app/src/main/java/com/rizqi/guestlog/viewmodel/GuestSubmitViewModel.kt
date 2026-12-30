package com.rizqi.guestlog.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.InputValidators
import com.rizqi.guestlog.modeldata.SubmitAttendanceResponseDto
import com.rizqi.guestlog.repositori.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GuestSubmitUiState(
    val acaraId: Int = 0,
    val acaraTitle: String = "",
    val namaTamu: String = "",
    val statusHadir: String = "HADIR",
    val jumlahOrang: String = "1",
    val proofUri: Uri? = null,
    val proofLabel: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val submittedResult: SubmitAttendanceResponseDto? = null
)

class GuestSubmitViewModel(
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GuestSubmitUiState())
    val uiState: StateFlow<GuestSubmitUiState> = _uiState.asStateFlow()

    fun initEvent(eventId: Int, eventTitle: String) {
        if (_uiState.value.acaraId != eventId) {
            _uiState.value = GuestSubmitUiState(acaraId = eventId, acaraTitle = eventTitle)
        }
    }

    fun onNameChange(value: String) {
        _uiState.update {
            it.copy(namaTamu = value, fieldErrors = it.fieldErrors - "namaTamu", errorMessage = null)
        }
    }

    fun onStatusHadirChange(value: String) {
        _uiState.update {
            it.copy(
                statusHadir = value,
                jumlahOrang = if (value == "TIDAK_HADIR") "1" else it.jumlahOrang,
                fieldErrors = it.fieldErrors - "jumlahOrang",
                errorMessage = null
            )
        }
    }

    fun onJumlahOrangChange(value: String) {
        _uiState.update {
            it.copy(jumlahOrang = value, fieldErrors = it.fieldErrors - "jumlahOrang", errorMessage = null)
        }
    }

    fun onProofSelected(uri: Uri?, label: String) {
        _uiState.update {
            it.copy(
                proofUri = uri,
                proofLabel = label,
                fieldErrors = it.fieldErrors - "bukti",
                errorMessage = null
            )
        }
    }

    fun submit() {
        val cur = _uiState.value
        val errors = mutableMapOf<String, String>()
        val trimmedName = InputValidators.normalizeSpaces(cur.namaTamu)
        val count = cur.jumlahOrang.toIntOrNull()

        InputValidators.validatePersonName(cur.namaTamu, 3, 60, "Nama tamu")?.let {
            errors["namaTamu"] = it
        }
        if (count == null || count !in 1..10) {
            errors["jumlahOrang"] = "Jumlah orang harus 1–10"
        }
        if (cur.proofUri == null) {
            errors["bukti"] = "Bukti undangan (JPG/PNG/PDF maks 2 MB) wajib dipilih"
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, fieldErrors = emptyMap()) }
            val res = attendanceRepository.submitAttendance(
                acaraId = cur.acaraId,
                namaTamu = trimmedName,
                statusHadir = cur.statusHadir,
                jumlahOrang = count!!,
                proofUri = cur.proofUri!!
            )
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, submittedResult = res.data)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            fieldErrors = res.fields,
                            errorMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun reset() {
        _uiState.value = GuestSubmitUiState()
    }
}
