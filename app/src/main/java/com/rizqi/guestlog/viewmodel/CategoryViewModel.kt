package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.CategoryDto
import com.rizqi.guestlog.modeldata.InputValidators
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
        val errors = mutableMapOf<String, String>()
        InputValidators.validateCategoryName(name)?.let { errors["namaKategori"] = it }
        InputValidators.validateMeaningfulText(
            value = description,
            minLen = 0,
            maxLen = 150,
            required = false,
            label = "Deskripsi"
        )?.let { errors["deskripsi"] = it }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }
        val trimmed = InputValidators.normalizeSpaces(name)
        val trimmedDesc = description.trim()

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, dialogError = null, fieldErrors = emptyMap(), dialogSuccess = false)
            }
            val res = if (editingId == null) {
                categoryRepository.createCategory(trimmed, trimmedDesc)
            } else {
                categoryRepository.updateCategory(editingId, trimmed, trimmedDesc)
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

    fun clearFieldError(field: String) {
        _uiState.update { it.copy(fieldErrors = it.fieldErrors - field, dialogError = null) }
    }

    fun clearDialogState() {
        _uiState.update { it.copy(dialogError = null, fieldErrors = emptyMap(), dialogSuccess = false) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
