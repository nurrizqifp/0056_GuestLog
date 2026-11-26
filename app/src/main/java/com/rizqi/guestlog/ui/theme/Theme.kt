package com.rizqi.guestlog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val GuestLogColorScheme = lightColorScheme(
    primary = VioletPrimary,
    onPrimary = OnVioletPrimary,
    primaryContainer = LavenderSoft,
    onPrimaryContainer = VioletPrimary,
    secondary = LavenderMuted,
    onSecondary = InkPrimary,
    secondaryContainer = LavenderSoft,
    onSecondaryContainer = InkPrimary,
    tertiary = PastelYellow,
    onTertiary = InkPrimary,
    tertiaryContainer = PastelYellowSoft,
    onTertiaryContainer = InkPrimary,
    background = BgLavenderWhite,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = LavenderSoft,
    onSurfaceVariant = InkMuted,
    outline = BorderSoft,
    outlineVariant = BorderSoft,
    error = CrimsonError,
    onError = OnVioletPrimary,
    errorContainer = SoftRoseBg,
    onErrorContainer = CrimsonError
)

@Composable
fun GuestLogTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GuestLogColorScheme,
        typography = Typography,
        content = content
    )
}
