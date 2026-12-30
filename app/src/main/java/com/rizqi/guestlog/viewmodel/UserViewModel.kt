package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.InputValidators
import com.rizqi.guestlog.modeldata.UserDto
import com.rizqi.guestlog.repositori.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserUiState(
    val users: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String? = "MENUNGGU_AKTIVASI",
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val dialogError: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val feedbackMessage: String? = null,
    val dialogSuccess: Boolean = false
)

class UserViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadUsers()
    }

    fun onStatusFilterChange(status: String?) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadUsers()
    }

    fun loadUsers() {
        val cur = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = userRepository.getUsers(status = cur.selectedStatus, query = cur.searchQuery)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            users = res.data.filter { user -> user.role == "MEMPELAI" },
                            isLoading = false
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun createMempelaiUser(name: String, email: String, password: String) {
        val errors = mutableMapOf<String, String>()
        InputValidators.validatePersonName(name, 2, 60, "Nama")?.let { errors["nama"] = it }
        InputValidators.validateEmail(email)?.let { errors["email"] = it }
        InputValidators.validatePassword(password, 8, 72)?.let { errors["password"] = it }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, dialogError = null, fieldErrors = emptyMap(), dialogSuccess = false)
            }
            when (
                val res = userRepository.createMempelaiUser(
                    InputValidators.normalizeSpaces(name),
                    email.trim().lowercase(),
                    password
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            dialogSuccess = true,
                            feedbackMessage = "Akun Mempelai dibuat dengan status AKTIF."
                        )
                    }
                    loadUsers()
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

    fun updateUser(id: Int, name: String, email: String, status: String) {
        val errors = mutableMapOf<String, String>()
        InputValidators.validatePersonName(name, 2, 60, "Nama")?.let { errors["nama"] = it }
        InputValidators.validateEmail(email)?.let { errors["email"] = it }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, dialogError = null, fieldErrors = emptyMap(), dialogSuccess = false)
            }
            when (
                val res = userRepository.updateUser(
                    id,
                    name = InputValidators.normalizeSpaces(name),
                    email = email.trim().lowercase(),
                    status = status
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            dialogSuccess = true,
                            feedbackMessage = "Data pengguna diperbarui."
                        )
                    }
                    loadUsers()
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

    fun quickUpdateStatus(id: Int, status: String) {
        viewModelScope.launch {
            when (val res = userRepository.updateUser(id, status = status)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(feedbackMessage = "Status pengguna diubah menjadi $status.") }
                    loadUsers()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(feedbackMessage = res.message) }
                }
            }
        }
    }

    fun deleteUser(id: Int) {
        viewModelScope.launch {
            when (val res = userRepository.deleteUser(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(feedbackMessage = "Pengguna berhasil dihapus.") }
                    loadUsers()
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
