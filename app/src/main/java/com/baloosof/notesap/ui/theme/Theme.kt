package com.baloosof.notesap.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.baloosof.notesap.data.model.AppTheme

private val DayColorScheme = lightColorScheme(
    primary = SkyBlueDark,
    secondary = BalloonYellow,
    tertiary = CloudWhite,
    background = SkyBlueLight,
    surface = DaySurface,
    surfaceVariant = Color(0xFFFFFFFF),
    onPrimary = TextLight,
    onSecondary = TextDark,
    onTertiary = TextDark,
    onBackground = TextDark,
    onSurface = TextDark,
    onSurfaceVariant = TextDark,
    outline = TextDarkSecondary,
    outlineVariant = Color(0xFFBDBDBD)
)

private val SunsetColorScheme = lightColorScheme(
    primary = SunsetPurple,
    secondary = BalloonYellow,
    tertiary = SunsetOrange,
    background = SunsetPurple.copy(alpha = 0.3f),
    surface = SunsetSurface,
    surfaceVariant = Color(0xFFFFE5CC),
    onPrimary = TextLight,
    onSecondary = TextDark,
    onTertiary = TextDark,
    onBackground = TextDark,
    onSurface = TextOnSunset,
    onSurfaceVariant = TextDark,
    outline = TextDarkSecondary,
    outlineVariant = SunsetOrange.copy(alpha = 0.5f)
)

private val NightColorScheme = lightColorScheme(
    primary = NightLight,
    secondary = BalloonYellow,
    tertiary = NightLight,
    background = NightDark,
    surface = NightSurface,
    surfaceVariant = NightBlue,
    onPrimary = TextLight,
    onSecondary = TextDark,
    onTertiary = TextLight,
    onBackground = TextLight,
    onSurface = TextOnNight,
    onSurfaceVariant = TextLight,
    outline = TextLightSecondary,
    outlineVariant = NightLight.copy(alpha = 0.5f)
)

@Composable
fun BalloonNotesTheme(
    appTheme: AppTheme = AppTheme.DAY,
    content: @Composable () -> Unit
) {
    val colorScheme = when (appTheme) {
        AppTheme.DAY -> DayColorScheme
        AppTheme.SUNSET -> SunsetColorScheme
        AppTheme.NIGHT -> NightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
