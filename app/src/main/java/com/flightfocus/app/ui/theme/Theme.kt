package com.flightfocus.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.flightfocus.app.data.UserThemeConfig

val NavyDeep = Color(0xFF070D1F)
val NavyCard = Color(0xFF131D38)
val NavyElevated = Color(0xFF1E2B4D)
val EmeraldLanded = Color(0xFF10B981)
val CoralAlert = Color(0xFFEF4444)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

data class AviationThemePreset(
    val name: String,
    val primary: Color,
    val secondary: Color
)

val ThemePresets = listOf(
    AviationThemePreset("极夜航线", Color(0xFF38BDF8), Color(0xFFF59E0B)),
    AviationThemePreset("日落余晖", Color(0xFFFB923C), Color(0xFFFACC15)),
    AviationThemePreset("极光翡翠", Color(0xFF34D399), Color(0xFF38BDF8)),
    AviationThemePreset("樱花云端", Color(0xFFF472B6), Color(0xFFFBBF24)),
    AviationThemePreset("星际紫罗兰", Color(0xFFA78BFA), Color(0xFF38BDF8))
)

data class AppAccentColors(
    val primary: Color = Color(0xFF38BDF8),
    val secondary: Color = Color(0xFFF59E0B)
)

val LocalAppAccent = staticCompositionLocalOf { AppAccentColors() }

fun resolveAccentColors(config: UserThemeConfig): AppAccentColors {
    return if (config.useCustomHue) {
        val primary = Color.hsl(config.customHue.coerceIn(0f, 360f), 0.85f, 0.62f)
        val secondary = Color.hsl(((config.customHue + 42f) % 360f), 0.90f, 0.62f)
        AppAccentColors(primary = primary, secondary = secondary)
    } else {
        val preset = ThemePresets.getOrElse(config.presetIndex) { ThemePresets[0] }
        AppAccentColors(primary = preset.primary, secondary = preset.secondary)
    }
}

@Composable
fun FlightFocusTheme(
    themeConfig: UserThemeConfig,
    content: @Composable () -> Unit
) {
    val accent = resolveAccentColors(themeConfig)
    val palette = darkColorScheme(
        primary = accent.primary,
        secondary = accent.secondary,
        tertiary = EmeraldLanded,
        background = NavyDeep,
        surface = NavyCard,
        surfaceVariant = NavyElevated,
        onPrimary = NavyDeep,
        onSecondary = NavyDeep,
        onBackground = TextPrimary,
        onSurface = TextPrimary,
        onSurfaceVariant = TextSecondary
    )

    CompositionLocalProvider(LocalAppAccent provides accent) {
        MaterialTheme(
            colorScheme = palette,
            content = content
        )
    }
}
