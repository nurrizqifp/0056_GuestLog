package com.rizqi.guestlog.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.modeldata.InputValidators
import com.rizqi.guestlog.modeldata.ManualAttendanceRequest
import com.rizqi.guestlog.modeldata.PanitiaAttendanceDto
import com.rizqi.guestlog.modeldata.resolveTargetEvent
import com.rizqi.guestlog.repositori.AttendanceRepository
import com.rizqi.guestlog.repositori.EventRepository
import com.rizqi.guestlog.repositori.LocalFileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class VerificationListUiState(
    val events: List<EventDto> = emptyList(),
    val selectedEvent: EventDto? = null,
    val eventId: Int = 0,
    val attendances: List<PanitiaAttendanceDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String? = "MENUNGGU",
    val isLoading: Boolean = true,
    val isSubmittingManual: Boolean = false,
    val errorMessage: String? = null,
    val manualDialogError: String? = null,
    val manualFieldErrors: Map<String, String> = emptyMap(),
    val manualDialogSuccess: Boolean = false,
    val feedbackMessage: String? = null
)

data class VerificationDetailUiState(
    val attendance: PanitiaAttendanceDto? = null,
    val proofBitmap: Bitmap? = null,
    val isProofPdf: Boolean = false,
    val pdfShareUri: Uri? = null,
    val isLoading: Boolean = true,
    val isLoadingProof: Boolean = false,
    val proofError: String? = null,
    val isSubmittingAction: Boolean = false,
    val rejectReasonError: String? = null,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null,
    val deletedSuccess: Boolean = false,
    val actionCompletedTick: Int = 0
)

class VerificationViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val eventRepository: EventRepository,
    private val localFileRepository: LocalFileRepository
) : ViewModel() {

    private val _listState = MutableStateFlow(VerificationListUiState())
    val listState: StateFlow<VerificationListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(VerificationDetailUiState())
    val detailState: StateFlow<VerificationDetailUiState> = _detailState.asStateFlow()

    fun initWithOptionalEvent(eventId: Int?) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val evRes = eventRepository.getPanitiaEvents()) {
                is ApiResult.Success -> {
                    val list = evRes.data
                    val target = resolveTargetEvent(
                        events = list,
                        requestedId = eventId,
                        currentId = _listState.value.eventId
                    )
                    _listState.update {
                        it.copy(
                            events = list,
                            selectedEvent = target,
                            eventId = target?.id ?: 0
                        )
                    }
                    if (target != null) {
                        refreshAttendances()
                    } else {
                        _listState.update { it.copy(isLoading = false, attendances = emptyList()) }
                    }
                }
                is ApiResult.Error -> {
                    _listState.update { it.copy(isLoading = false, errorMessage = evRes.message) }
                }
            }
        }
    }

    fun selectEvent(event: EventDto) {
        _listState.update { it.copy(selectedEvent = event, eventId = event.id) }
        refreshAttendances()
    }

    fun loadAttendances(eventId: Int) {
        initWithOptionalEvent(eventId)
    }

    fun onSearchChange(query: String) {
        _listState.update { it.copy(searchQuery = query) }
        refreshAttendances()
    }

    fun onStatusFilterChange(status: String?) {
        _listState.update { it.copy(selectedStatus = status) }
        refreshAttendances()
    }

    fun refreshAttendances() {
        val cur = _listState.value
        if (cur.eventId <= 0) return
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val res = attendanceRepository.getPanitiaAttendances(
                    eventId = cur.eventId,
                    status = cur.selectedStatus,
                    query = cur.searchQuery
                )
            ) {
                is ApiResult.Success -> {
                    _listState.update { it.copy(attendances = res.data, isLoading = false) }
                }
                is ApiResult.Error -> {
                    _listState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun submitManualAttendance(
        namaTamu: String,
        statusHadir: String,
        jumlahOrangText: String,
        alasan: String
    ) {
        val errors = mutableMapOf<String, String>()
        val trimmedName = InputValidators.normalizeSpaces(namaTamu)
        val count = jumlahOrangText.toIntOrNull()
        val trimmedNote = alasan.trim()

        InputValidators.validatePersonName(namaTamu, 3, 60, "Nama tamu")?.let {
            errors["namaTamu"] = it
        }
        if (count == null || count !in 1..10) errors["jumlahOrang"] = "Jumlah orang harus 1–10"
        InputValidators.validateMeaningfulText(
            value = alasan,
            minLen = 3,
            maxLen = 200,
            required = true,
            label = "Catatan input manual"
        )?.let { errors["alasan"] = it }

        if (errors.isNotEmpty()) {
            _listState.update { it.copy(manualFieldErrors = errors) }
            return
        }

        val eventId = _listState.value.eventId
        viewModelScope.launch {
            _listState.update {
                it.copy(
                    isSubmittingManual = true,
                    manualDialogError = null,
                    manualFieldErrors = emptyMap(),
                    manualDialogSuccess = false
                )
            }
            val res = attendanceRepository.createManualAttendance(
                eventId,
                ManualAttendanceRequest(
                    namaTamu = trimmedName,
                    statusHadir = statusHadir,
                    jumlahOrang = count!!,
                    alasan = trimmedNote
                )
            )
            when (res) {
                is ApiResult.Success -> {
                    _listState.update {
                        it.copy(
                            isSubmittingManual = false,
                            manualDialogSuccess = true,
                            feedbackMessage = "Kehadiran manual ditambahkan (Terverifikasi)."
                        )
                    }
                    refreshAttendances()
                }
                is ApiResult.Error -> {
                    _listState.update {
                        it.copy(
                            isSubmittingManual = false,
                            manualDialogError = res.message,
                            manualFieldErrors = res.fields
                        )
                    }
                }
            }
        }
    }

    fun clearManualFieldError(field: String) {
        _listState.update {
            it.copy(manualFieldErrors = it.manualFieldErrors - field, manualDialogError = null)
        }
    }

    fun clearManualDialog() {
        _listState.update {
            it.copy(manualDialogError = null, manualFieldErrors = emptyMap(), manualDialogSuccess = false)
        }
    }

    fun clearListFeedback() {
        _listState.update { it.copy(feedbackMessage = null) }
    }

    fun loadDetail(attendanceId: Int) {
        viewModelScope.launch {
            _detailState.value = VerificationDetailUiState(isLoading = true)
            when (val res = attendanceRepository.getPanitiaAttendanceDetail(attendanceId)) {
                is ApiResult.Success -> {
                    val item = res.data
                    _detailState.update { it.copy(attendance = item, isLoading = false) }
                    if (item.hasBukti) {
                        loadProof(attendanceId)
                    }
                }
                is ApiResult.Error -> {
                    _detailState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    private fun loadProof(attendanceId: Int) {
        viewModelScope.launch {
            _detailState.update { it.copy(isLoadingProof = true, proofError = null) }
            when (val res = attendanceRepository.downloadProof(attendanceId)) {
                is ApiResult.Success -> {
                    val data = res.data
                    val isPdf = data.contentType.contains("pdf", ignoreCase = true) ||
                        (data.bytes.size >= 4 && String(data.bytes.copyOfRange(0, 4)) == "%PDF")

                    if (isPdf) {
                        val fileName = "bukti_$attendanceId.pdf"
                        val pdfUri = localFileRepository.saveTempProofPdf(fileName, data.bytes)
                        val pageBitmap = renderFirstPdfPage(data.bytes)
                        _detailState.update {
                            it.copy(
                                isLoadingProof = false,
                                isProofPdf = true,
                                pdfShareUri = pdfUri,
                                proofBitmap = pageBitmap
                            )
                        }
                    } else {
                        val bitmap = withContext(Dispatchers.Default) {
                            BitmapFactory.decodeByteArray(data.bytes, 0, data.bytes.size)
                        }
                        if (bitmap != null) {
                            _detailState.update {
                                it.copy(
                                    isLoadingProof = false,
                                    isProofPdf = false,
                                    proofBitmap = bitmap
                                )
                            }
                        } else {
                            _detailState.update {
                                it.copy(isLoadingProof = false, proofError = "Gagal mendekode gambar bukti.")
                            }
                        }
                    }
                }
                is ApiResult.Error -> {
                    _detailState.update { it.copy(isLoadingProof = false, proofError = res.message) }
                }
            }
        }
    }

    private suspend fun renderFirstPdfPage(bytes: ByteArray): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val tempFile = File.createTempFile("preview_", ".pdf")
            tempFile.writeBytes(bytes)
            ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (renderer.pageCount > 0) {
                        renderer.openPage(0).use { page ->
                            val bitmap = Bitmap.createBitmap(
                                page.width * 2,
                                page.height * 2,
                                Bitmap.Config.ARGB_8888
                            )
                            bitmap.eraseColor(android.graphics.Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bitmap
                        }
                    } else {
                        null
                    }
                }
            }.also { tempFile.delete() }
        }.getOrNull()
    }

    fun verify(attendanceId: Int, statusVerifikasi: String, alasan: String?) {
        if (statusVerifikasi == "DITOLAK") {
            val reasonErr = InputValidators.validateMeaningfulText(
                value = alasan.orEmpty(),
                minLen = 3,
                maxLen = 200,
                required = true,
                label = "Alasan penolakan"
            )
            if (reasonErr != null) {
                _detailState.update { it.copy(rejectReasonError = reasonErr) }
                return
            }
        }

        viewModelScope.launch {
            _detailState.update {
                it.copy(isSubmittingAction = true, rejectReasonError = null, feedbackMessage = null)
            }
            when (val res = attendanceRepository.verifyAttendance(attendanceId, statusVerifikasi, alasan)) {
                is ApiResult.Success -> {
                    _detailState.update {
                        it.copy(
                            attendance = res.data,
                            isSubmittingAction = false,
                            feedbackMessage = "Status berhasil diubah menjadi ${res.data.statusVerifikasi}.",
                            actionCompletedTick = it.actionCompletedTick + 1
                        )
                    }
                    refreshAttendances()
                }
                is ApiResult.Error -> {
                    _detailState.update {
                        it.copy(
                            isSubmittingAction = false,
                            rejectReasonError = res.fields["alasan"],
                            feedbackMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun deleteAttendance(attendanceId: Int) {
        viewModelScope.launch {
            _detailState.update { it.copy(isSubmittingAction = true) }
            when (val res = attendanceRepository.deletePanitiaAttendance(attendanceId)) {
                is ApiResult.Success -> {
                    _detailState.update {
                        it.copy(isSubmittingAction = false, deletedSuccess = true)
                    }
                    refreshAttendances()
                }
                is ApiResult.Error -> {
                    _detailState.update {
                        it.copy(isSubmittingAction = false, feedbackMessage = res.message)
                    }
                }
            }
        }
    }

    fun clearRejectReasonError() {
        _detailState.update { it.copy(rejectReasonError = null) }
    }

    fun clearDetailFeedback() {
        _detailState.update { it.copy(feedbackMessage = null, rejectReasonError = null) }
    }
}
