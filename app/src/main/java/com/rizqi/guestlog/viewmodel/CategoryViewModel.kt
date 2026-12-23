package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.CategoryDto
import com.rizqi.guestlog.repositori.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryUiState(
    val categories: List<CategoryDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val dialogError: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val feedbackMessage: String? = null,
    val dialogSuccess: Boolean = false
)

class CategoryViewModel(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadCategories()
    }

    fun loadCategories() {
        val q = _uiState.value.searchQuery
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = categoryRepository.getCategories(q)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(categories = res.data, isLoading = false) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun saveCategory(editingId: Int?, name: String, description: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(fieldErrors = mapOf("namaKategori" to "Nama kategori wajib diisi")) }
            return
        }
        if (trimmed.length > 30) {
            _uiState.update { it.copy(fieldErrors = mapOf("namaKategori" to "Maksimal 30 karakter")) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, dialogError = null, fieldErrors = emptyMap(), dialogSuccess = false)
            }
            val res = if (editingId == null) {
                categoryRepository.createCategory(trimmed, description)
            } else {
                categoryRepository.updateCategory(editingId, trimmed, description)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            dialogSuccess = true,
                            feedbackMessage = if (editingId == null) "Kategori ditambahkan." else "Kategori diperbarui."
                        )
                    }
                    loadCategories()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            dialogError = res.message,
                            fieldErrors = res.fields
                        )
                    }
                }
            }
        }
    }

    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            when (val res = categoryRepository.deleteCategory(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(feedbackMessage = "Kategori berhasil dihapus.") }
                    loadCategories()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(feedbackMessage = res.message) }
                }
            }
        }
    }

    fun clearDialogState() {
        _uiState.update { it.copy(dialogError = null, fieldErrors = emptyMap(), dialogSuccess = false) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
