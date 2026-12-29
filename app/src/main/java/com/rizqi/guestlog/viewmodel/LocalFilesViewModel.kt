package com.rizqi.guestlog.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.DownloadedCsvFile
import com.rizqi.guestlog.repositori.LocalFileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LocalFilesUiState(
    val files: List<DownloadedCsvFile> = emptyList(),
    val isLoading: Boolean = true,
    val feedbackMessage: String? = null
)

class LocalFilesViewModel(
    private val localFileRepository: LocalFileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocalFilesUiState())
    val uiState: StateFlow<LocalFilesUiState> = _uiState.asStateFlow()

    init {
        loadFiles()
    }

    fun loadFiles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val files = localFileRepository.listDownloadedCsvFiles()
            _uiState.update { it.copy(files = files, isLoading = false) }
        }
    }

    fun getViewableUri(file: DownloadedCsvFile): Uri = localFileRepository.getViewableUri(file)

    fun deleteFile(file: DownloadedCsvFile) {
        viewModelScope.launch {
            val deleted = localFileRepository.deleteDownloadedCsvFile(file)
            _uiState.update {
                it.copy(
                    feedbackMessage = if (deleted) {
                        "Berkas ${file.displayName} dihapus."
                    } else {
                        "Gagal menghapus berkas."
                    }
                )
            }
            loadFiles()
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
