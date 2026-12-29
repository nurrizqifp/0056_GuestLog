package com.rizqi.guestlog.uicontroller.route

import android.net.Uri
import androidx.annotation.StringRes
import com.rizqi.guestlog.R

interface NavDestination {
    val route: String
    @get:StringRes
    val titleRes: Int
}

object SplashDestination : NavDestination {
    override val route = "splash"
    override val titleRes = R.string.app_name
}

object ModeSelectDestination : NavDestination {
    override val route = "mode_select"
    override val titleRes = R.string.title_mode_select
}

object GuideDestination : NavDestination {
    override val route = "guide"
    override val titleRes = R.string.app_name
    const val roleArg = "role"
    val routeWithArg = "$route/{$roleArg}"

    fun createRoute(role: String): String = "$route/${role.uppercase()}"
}

object LoginDestination : NavDestination {
    override val route = "login"
    override val titleRes = R.string.title_login
    const val roleArg = "role"
    val routePattern = "$route?$roleArg={$roleArg}"

    fun createRoute(role: String = "MEMPELAI"): String = "$route?$roleArg=${role.uppercase()}"
}

object RegisterDestination : NavDestination {
    override val route = "register"
    override val titleRes = R.string.title_register
}

// Panitia Routes
object PanitiaHomeDestination : NavDestination {
    override val route = "panitia_home"
    override val titleRes = R.string.title_panitia_home
}

object EventListDestination : NavDestination {
    override val route = "panitia_events"
    override val titleRes = R.string.title_events
}

object EventDetailDestination : NavDestination {
    override val route = "panitia_event_detail"
    override val titleRes = R.string.title_events
    const val eventIdArg = "eventId"
    val routeWithArg = "$route/{$eventIdArg}"
}

object EventFormDestination : NavDestination {
    override val route = "panitia_event_form"
    override val titleRes = R.string.title_event_form_create
    const val eventIdArg = "eventId"
    val routeWithArg = "$route/{$eventIdArg}"
}

object CategoryListDestination : NavDestination {
    override val route = "panitia_categories"
    override val titleRes = R.string.title_categories
}

object UserListDestination : NavDestination {
    override val route = "panitia_users"
    override val titleRes = R.string.title_users
}

object VerificationListDestination : NavDestination {
    override val route = "panitia_verification"
    override val titleRes = R.string.title_verification_list
    const val eventIdArg = "eventId"
    val routePattern = "$route?$eventIdArg={$eventIdArg}"

    fun createRoute(eventId: Int = 0): String = "$route?$eventIdArg=$eventId"
}

object VerificationDetailDestination : NavDestination {
    override val route = "panitia_verification_detail"
    override val titleRes = R.string.title_verification_detail
    const val attendanceIdArg = "attendanceId"
    val routeWithArg = "$route/{$attendanceIdArg}"
}

// Mempelai Routes
object MempelaiHomeDestination : NavDestination {
    override val route = "mempelai_home"
    override val titleRes = R.string.title_mempelai_home
}

object MempelaiAttendanceDestination : NavDestination {
    override val route = "mempelai_attendance"
    override val titleRes = R.string.title_mempelai_attendance
    const val eventIdArg = "eventId"
    val routePattern = "$route?$eventIdArg={$eventIdArg}"

    fun createRoute(eventId: Int = 0): String = "$route?$eventIdArg=$eventId"
}

object MempelaiGreetingDestination : NavDestination {
    override val route = "mempelai_greetings"
    override val titleRes = R.string.title_mempelai_greetings
    const val eventIdArg = "eventId"
    val routePattern = "$route?$eventIdArg={$eventIdArg}"

    fun createRoute(eventId: Int = 0): String = "$route?$eventIdArg=$eventId"
}

object LocalFilesDestination : NavDestination {
    override val route = "mempelai_files"
    override val titleRes = R.string.title_local_files
}

// Tamu Routes
object GuestEventListDestination : NavDestination {
    override val route = "guest_events"
    override val titleRes = R.string.title_guest_events
}

object GuestSubmitDestination : NavDestination {
    override val route = "guest_submit"
    override val titleRes = R.string.title_guest_submit
    const val eventIdArg = "eventId"
    const val eventTitleArg = "eventTitle"
    val routeWithArgs = "$route/{$eventIdArg}/{$eventTitleArg}"
}

object GuestCheckCodeDestination : NavDestination {
    override val route = "guest_check_code"
    override val titleRes = R.string.title_guest_check_code
    const val codeArg = "code"
    val routePattern = "$route?$codeArg={$codeArg}"

    fun createRoute(code: String? = null): String {
        val clean = code?.trim()?.uppercase()
        return if (clean.isNullOrBlank()) {
            route
        } else {
            "$route?$codeArg=${Uri.encode(clean)}"
        }
    }
}

object GuestGreetingDestination : NavDestination {
    override val route = "guest_greeting"
    override val titleRes = R.string.title_guest_greeting
    const val codeArg = "code"
    val routeWithArg = "$route/{$codeArg}"
}
