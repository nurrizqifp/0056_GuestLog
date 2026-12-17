package com.rizqi.guestlog.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.repositori.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loggedInRole: String? = null
)

data class RegisterUiState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val namaError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    fun onLoginEmailChange(value: String) {
        _loginState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onLoginPasswordChange(value: String) {
        _loginState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun submitLogin() {
        val current = _loginState.value
        val email = current.email.trim()
        val emailErr = when {
            email.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            else -> null
        }
        val passErr = if (current.password.isEmpty()) "Kata sandi wajib diisi" else null

        if (emailErr != null || passErr != null) {
            _loginState.update { it.copy(emailError = emailErr, passwordError = passErr) }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = authRepository.login(email, current.password)) {
                is ApiResult.Success -> {
                    _loginState.update {
                        it.copy(isLoading = false, loggedInRole = res.data.user.role)
                    }
                }
                is ApiResult.Error -> {
                    _loginState.update {
                        it.copy(
                            isLoading = false,
                            emailError = res.fields["email"],
                            passwordError = res.fields["password"],
                            errorMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun consumeLoginNavigation() {
        _loginState.update { it.copy(loggedInRole = null, password = "") }
    }

    fun onRegisterNameChange(value: String) {
        _registerState.update { it.copy(nama = value, namaError = null, errorMessage = null) }
    }

    fun onRegisterEmailChange(value: String) {
        _registerState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onRegisterPasswordChange(value: String) {
        _registerState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun onRegisterConfirmPasswordChange(value: String) {
        _registerState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, errorMessage = null)
        }
    }

    fun submitRegister() {
        val cur = _registerState.value
        val nama = cur.nama.trim()
        val email = cur.email.trim()
        val namaErr = when {
            nama.isEmpty() -> "Nama lengkap wajib diisi"
            nama.length > 60 -> "Nama maksimal 60 karakter"
            else -> null
        }
        val emailErr = when {
            email.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            else -> null
        }
        val passErr = when {
            cur.password.length < 8 -> "Kata sandi minimal 8 karakter"
            cur.password.length > 72 -> "Kata sandi maksimal 72 karakter"
            else -> null
        }
        val confirmErr = if (cur.confirmPassword != cur.password) {
            "Konfirmasi kata sandi tidak cocok"
        } else {
            null
        }

        if (namaErr != null || emailErr != null || passErr != null || confirmErr != null) {
            _registerState.update {
                it.copy(
                    namaError = namaErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    confirmPasswordError = confirmErr
                )
            }
            return
        }

        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = authRepository.registerMempelai(nama, email, cur.password)) {
                is ApiResult.Success -> {
                    _registerState.update {
                        RegisterUiState(isSuccess = true)
                    }
                }
                is ApiResult.Error -> {
                    _registerState.update {
                        it.copy(
                            isLoading = false,
                            namaError = res.fields["nama"],
                            emailError = res.fields["email"],
                            passwordError = res.fields["password"],
                            errorMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun resetRegisterState() {
        _registerState.value = RegisterUiState()
    }
}
