package com.chalco.jose.berea.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class BereaExtendedColors(
    val primaryDeep: Color,
    val surfaceContainer: Color,
    val textMuted: Color,
    val coral: Color,
    val onCoral: Color,
    val coralContainer: Color,
    val onCoralContainer: Color,
    val turquoise: Color,
    val onTurquoise: Color,
    val turquoiseContainer: Color,
    val onTurquoiseContainer: Color,
    val sun: Color,
    val onSun: Color,
    val sunContainer: Color,
    val onSunContainer: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val errorContainer: Color,
    val onErrorContainer: Color
)

private val LightBereaColors = BereaExtendedColors(
    primaryDeep = BereaLightPrimaryDeep,
    surfaceContainer = BereaLightSurfaceContainer,
    textMuted = BereaLightTextMuted,
    coral = BereaLightCoral,
    onCoral = Color.White,
    coralContainer = BereaLightCoralContainer,
    onCoralContainer = BereaLightOnCoralContainer,
    turquoise = BereaLightTurquoise,
    onTurquoise = Color.White,
    turquoiseContainer = BereaLightTurquoiseContainer,
    onTurquoiseContainer = BereaLightOnTurquoiseContainer,
    sun = BereaLightSun,
    onSun = Color(0xFF181C32),
    sunContainer = BereaLightSunContainer,
    onSunContainer = BereaLightOnSunContainer,
    success = BereaLightSuccess,
    onSuccess = Color.White,
    successContainer = BereaLightSuccessContainer,
    onSuccessContainer = BereaLightOnSuccessContainer,
    errorContainer = BereaLightErrorContainer,
    onErrorContainer = BereaLightOnErrorContainer
)

private val DarkBereaColors = BereaExtendedColors(
    primaryDeep = BereaDarkPrimaryDeep,
    surfaceContainer = BereaDarkSurfaceContainer,
    textMuted = BereaDarkTextMuted,
    coral = BereaDarkCoral,
    onCoral = Color(0xFF111427),
    coralContainer = BereaDarkCoralContainer,
    onCoralContainer = BereaDarkOnCoralContainer,
    turquoise = BereaDarkTurquoise,
    onTurquoise = Color(0xFF111427),
    turquoiseContainer = BereaDarkTurquoiseContainer,
    onTurquoiseContainer = BereaDarkOnTurquoiseContainer,
    sun = BereaDarkSun,
    onSun = Color(0xFF111427),
    sunContainer = BereaDarkSunContainer,
    onSunContainer = BereaDarkOnSunContainer,
    success = BereaDarkSuccess,
    onSuccess = Color(0xFF111427),
    successContainer = BereaDarkSuccessContainer,
    onSuccessContainer = BereaDarkOnSuccessContainer,
    errorContainer = BereaDarkErrorContainer,
    onErrorContainer = BereaDarkOnErrorContainer
)

val LocalBereaColors = staticCompositionLocalOf { LightBereaColors }

private val DarkColorScheme = darkColorScheme(
    primary = BereaDarkPrimary,
    onPrimary = Color(0xFF111427),
    primaryContainer = BereaDarkPrimaryContainer,
    onPrimaryContainer = BereaDarkOnPrimaryContainer,
    secondary = BereaDarkSun,
    onSecondary = Color(0xFF111427),
    secondaryContainer = BereaDarkSunContainer,
    onSecondaryContainer = BereaDarkOnSunContainer,
    tertiary = BereaDarkTurquoise,
    onTertiary = Color(0xFF111427),
    tertiaryContainer = BereaDarkTurquoiseContainer,
    onTertiaryContainer = BereaDarkOnTurquoiseContainer,
    background = BereaDarkBackground,
    onBackground = BereaDarkTextPrimary,
    surface = BereaDarkSurface,
    onSurface = BereaDarkTextPrimary,
    surfaceVariant = BereaDarkSurfaceContainer,
    onSurfaceVariant = BereaDarkTextMuted,
    outline = BereaDarkOutline,
    outlineVariant = BereaDarkOutline,
    error = BereaDarkError,
    onError = Color(0xFF111427),
    errorContainer = BereaDarkErrorContainer,
    onErrorContainer = BereaDarkOnErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = BereaLightPrimary,
    onPrimary = Color.White,
    primaryContainer = BereaLightPrimaryContainer,
    onPrimaryContainer = BereaLightOnPrimaryContainer,
    secondary = BereaLightSun,
    onSecondary = Color(0xFF181C32),
    secondaryContainer = BereaLightSunContainer,
    onSecondaryContainer = BereaLightOnSunContainer,
    tertiary = BereaLightTurquoise,
    onTertiary = Color.White,
    tertiaryContainer = BereaLightTurquoiseContainer,
    onTertiaryContainer = BereaLightOnTurquoiseContainer,
    background = BereaLightBackground,
    onBackground = BereaLightTextPrimary,
    surface = BereaLightSurface,
    onSurface = BereaLightTextPrimary,
    surfaceVariant = BereaLightSurfaceContainer,
    onSurfaceVariant = BereaLightTextMuted,
    outline = BereaLightOutline,
    outlineVariant = BereaLightOutline,
    error = BereaLightError,
    onError = Color.White,
    errorContainer = BereaLightErrorContainer,
    onErrorContainer = BereaLightOnErrorContainer
)

object BereaTheme {
    val colors: BereaExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBereaColors.current
}

@Composable
fun BereaAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkBereaColors else LightBereaColors

    CompositionLocalProvider(LocalBereaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
