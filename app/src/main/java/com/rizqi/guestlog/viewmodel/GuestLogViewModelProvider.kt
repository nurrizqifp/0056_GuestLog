package com.rizqi.guestlog.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rizqi.guestlog.repositori.GuestLogApplication

fun CreationExtras.guestLogApplication(): GuestLogApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GuestLogApplication)

object GuestLogViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            SplashViewModel(guestLogApplication().container.authRepository)
        }
        initializer {
            AuthViewModel(guestLogApplication().container.authRepository)
        }
        initializer {
            PanitiaHomeViewModel(
                authRepository = guestLogApplication().container.authRepository,
                eventRepository = guestLogApplication().container.eventRepository,
                attendanceRepository = guestLogApplication().container.attendanceRepository
            )
        }
        initializer {
            EventViewModel(
                eventRepository = guestLogApplication().container.eventRepository,
                categoryRepository = guestLogApplication().container.categoryRepository,
                userRepository = guestLogApplication().container.userRepository
            )
        }
        initializer {
            EventDetailViewModel(guestLogApplication().container.eventRepository)
        }
        initializer {
            CategoryViewModel(guestLogApplication().container.categoryRepository)
        }
        initializer {
            UserViewModel(guestLogApplication().container.userRepository)
        }
        initializer {
            VerificationViewModel(
                attendanceRepository = guestLogApplication().container.attendanceRepository,
                eventRepository = guestLogApplication().container.eventRepository,
                localFileRepository = guestLogApplication().container.localFileRepository
            )
        }
        initializer {
            GuestEventViewModel(guestLogApplication().container.eventRepository)
        }
        initializer {
            GuestSubmitViewModel(guestLogApplication().container.attendanceRepository)
        }
        initializer {
            GuestCodeViewModel(
                attendanceRepository = guestLogApplication().container.attendanceRepository,
                greetingRepository = guestLogApplication().container.greetingRepository
            )
        }
        initializer {
            MempelaiEventViewModel(
                authRepository = guestLogApplication().container.authRepository,
                eventRepository = guestLogApplication().container.eventRepository,
                attendanceRepository = guestLogApplication().container.attendanceRepository,
                greetingRepository = guestLogApplication().container.greetingRepository
            )
        }
        initializer {
            MempelaiAttendanceViewModel(
                attendanceRepository = guestLogApplication().container.attendanceRepository,
                eventRepository = guestLogApplication().container.eventRepository,
                localFileRepository = guestLogApplication().container.localFileRepository
            )
        }
        initializer {
            MempelaiGreetingViewModel(
                greetingRepository = guestLogApplication().container.greetingRepository,
                eventRepository = guestLogApplication().container.eventRepository
            )
        }
        initializer {
            LocalFilesViewModel(guestLogApplication().container.localFileRepository)
        }
    }
}
