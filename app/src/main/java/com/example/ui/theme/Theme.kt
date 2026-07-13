package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppTheme {
    DEFAULT,
    TURQUOISE,
    POMEGRANATE,
    SAFFRON
}

private val DefaultDarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val DefaultLightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

private val TurquoiseLightColorScheme = lightColorScheme(
    primary = TurquoiseLightPrimary,
    secondary = TurquoiseLightSecondary,
    background = TurquoiseLightBackground,
    surface = TurquoiseLightSurface,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color(0xFF0F1E22),
    onSurface = Color(0xFF0F1E22)
)

private val TurquoiseDarkColorScheme = darkColorScheme(
    primary = TurquoiseDarkPrimary,
    secondary = TurquoiseDarkSecondary,
    background = TurquoiseDarkBackground,
    surface = TurquoiseDarkSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color(0xFFECEFF1),
    onSurface = Color(0xFFECEFF1)
)

private val PomegranateLightColorScheme = lightColorScheme(
    primary = PomegranateLightPrimary,
    secondary = PomegranateLightSecondary,
    background = PomegranateLightBackground,
    surface = PomegranateLightSurface,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color(0xFF220A0A),
    onSurface = Color(0xFF220A0A)
)

private val PomegranateDarkColorScheme = darkColorScheme(
    primary = PomegranateDarkPrimary,
    secondary = PomegranateDarkSecondary,
    background = PomegranateDarkBackground,
    surface = PomegranateDarkSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color(0xFFFEECEE),
    onSurface = Color(0xFFFEECEE)
)

private val SaffronLightColorScheme = lightColorScheme(
    primary = SaffronLightPrimary,
    secondary = SaffronLightSecondary,
    background = SaffronLightBackground,
    surface = SaffronLightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF211D12),
    onSurface = Color(0xFF211D12)
)

private val SaffronDarkColorScheme = darkColorScheme(
    primary = SaffronDarkPrimary,
    secondary = SaffronDarkSecondary,
    background = SaffronDarkBackground,
    surface = SaffronDarkSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color(0xFFFEFAF2),
    onSurface = Color(0xFFFEFAF2)
)

@Composable
fun MyApplicationTheme(
    theme: AppTheme = AppTheme.TURQUOISE,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when (theme) {
        AppTheme.DEFAULT -> if (darkTheme) DefaultDarkColorScheme else DefaultLightColorScheme
        AppTheme.TURQUOISE -> if (darkTheme) TurquoiseDarkColorScheme else TurquoiseLightColorScheme
        AppTheme.POMEGRANATE -> if (darkTheme) PomegranateDarkColorScheme else PomegranateLightColorScheme
        AppTheme.SAFFRON -> if (darkTheme) SaffronDarkColorScheme else SaffronLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
