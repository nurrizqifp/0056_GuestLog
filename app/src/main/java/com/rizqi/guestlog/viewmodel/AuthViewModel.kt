package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.InputValidators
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

    fun submitLogin(expectedRole: String? = null) {
        val current = _loginState.value
        val email = current.email.trim().lowercase()
        val emailErr = InputValidators.validateEmail(email)
        val passErr = InputValidators.validateLoginPassword(current.password)

        if (emailErr != null || passErr != null) {
            _loginState.update { it.copy(emailError = emailErr, passwordError = passErr) }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = authRepository.login(email, current.password)) {
                is ApiResult.Success -> {
                    val actualRole = res.data.user.role
                    if (!expectedRole.isNullOrBlank() && !actualRole.equals(expectedRole, ignoreCase = true)) {
                        authRepository.logout()
                        val msg = if (actualRole.equals("PANITIA", ignoreCase = true)) {
                            "Akun ini terdaftar sebagai Panitia. Silakan masuk melalui menu Panitia."
                        } else {
                            "Akun ini terdaftar sebagai Mempelai. Silakan masuk melalui menu Mempelai."
                        }
                        _loginState.update { it.copy(isLoading = false, errorMessage = msg) }
                        return@launch
                    }
                    _loginState.update {
                        it.copy(isLoading = false, loggedInRole = actualRole)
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

    fun clearLoginErrors() {
        _loginState.update {
            it.copy(emailError = null, passwordError = null, errorMessage = null)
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
        val nama = InputValidators.normalizeSpaces(cur.nama)
        val email = cur.email.trim().lowercase()
        val namaErr = InputValidators.validatePersonName(nama, 2, 60, "Nama lengkap")
        val emailErr = InputValidators.validateEmail(email)
        val passErr = InputValidators.validatePassword(cur.password, 8, 72)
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

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onComplete()
        }
    }
}
