package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SchoolPrimary,
    secondary = SchoolSecondary,
    tertiary = SchoolTertiary,
    background = DarkBg,
    surface = DarkSurface,
    onPrimary = SoftSurface,
    onSecondary = SoftSurface,
    onBackground = LightBg,
    onSurface = LightBg,
    primaryContainer = Color(0xFF004A7D),
    onPrimaryContainer = PrimaryBlueContainer,
    secondaryContainer = Color(0xFF33353A),
    onSecondaryContainer = Color(0xFFE1E3E8),
    outline = BadgeGrayBorder,
    outlineVariant = BorderLight
)

private val LightColorScheme = lightColorScheme(
    primary = SchoolPrimary,
    secondary = SchoolSecondary,
    tertiary = SchoolTertiary,
    background = LightBg,
    surface = SoftSurface,
    onPrimary = SoftSurface,
    onSecondary = SoftSurface,
    onBackground = DarkBg,
    onSurface = DarkBg,
    primaryContainer = PrimaryBlueContainer,
    onPrimaryContainer = PrimaryBlueOnContainer,
    secondaryContainer = BadgeGrayBg,
    onSecondaryContainer = SecondaryGrayOnContainer,
    outline = BadgeGrayBorder,
    outlineVariant = BorderLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set false to respect our custom beautiful Educational colors consistently!
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
