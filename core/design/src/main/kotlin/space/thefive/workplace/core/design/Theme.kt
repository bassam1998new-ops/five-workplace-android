package space.thefive.workplace.core.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration

@Composable
fun WorkplaceTheme(
    night: Boolean = isSystemInDarkTheme(),
    calmMotion: Boolean = rememberCalmMotion(),
    content: @Composable () -> Unit
) {
    val colours = if (night) NightColours else DayColours
    val arabic = LocalConfiguration.current.locales[0].language == "ar"
    CompositionLocalProvider(LocalWorkplaceColours provides colours, LocalCalmMotion provides calmMotion) {
        MaterialExpressiveTheme(
            colorScheme = colours.toColorScheme(),
            motionScheme = if (calmMotion) MotionScheme.standard() else MotionScheme.expressive(),
            shapes = WorkplaceShapes,
            typography = if (arabic) JoinedTypography else WorkplaceTypography,
            content = content
        )
    }
}

object WorkplaceTheme {
    val colours: WorkplaceColours
        @Composable get() = LocalWorkplaceColours.current

    /** Endless and decorative movement stops while this is true. */
    val calmMotion: Boolean
        @Composable get() = LocalCalmMotion.current
}

private fun WorkplaceColours.toColorScheme(): ColorScheme {
    val base = if (isNight) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = action,
        onPrimary = onAction,
        primaryContainer = lilac,
        onPrimaryContainer = onSoft,
        inversePrimary = snackAction,
        secondary = text,
        onSecondary = page,
        secondaryContainer = lilac,
        onSecondaryContainer = onSoft,
        tertiary = text,
        onTertiary = page,
        tertiaryContainer = butter,
        onTertiaryContainer = onSoft,
        background = page,
        onBackground = text,
        surface = page,
        onSurface = text,
        surfaceVariant = field,
        onSurfaceVariant = textQuiet,
        surfaceTint = text,
        inverseSurface = action,
        inverseOnSurface = onAction,
        error = urgent,
        onError = onUrgent,
        errorContainer = urgentSoft,
        onErrorContainer = onUrgentSoft,
        outline = textQuiet,
        outlineVariant = line,
        scrim = scrim,
        surfaceBright = raised,
        surfaceDim = fieldStrong,
        surfaceContainerLowest = raised,
        surfaceContainerLow = sheet,
        surfaceContainer = bar,
        surfaceContainerHigh = field,
        surfaceContainerHighest = fieldStrong
    )
}
