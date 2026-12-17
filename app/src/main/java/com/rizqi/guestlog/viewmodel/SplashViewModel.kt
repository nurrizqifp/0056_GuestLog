package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rizqi.guestlog.repositori.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SplashDestination {
    data object Loading : SplashDestination
    data object ModeSelect : SplashDestination
    data object PanitiaHome : SplashDestination
    data object MempelaiHome : SplashDestination
}

class SplashViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination>(SplashDestination.Loading)
    val destination: StateFlow<SplashDestination> = _destination.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val session = authRepository.getCurrentSession()
            _destination.value = when (session?.role) {
                "PANITIA" -> SplashDestination.PanitiaHome
                "MEMPELAI" -> SplashDestination.MempelaiHome
                else -> SplashDestination.ModeSelect
            }
        }
    }
}
