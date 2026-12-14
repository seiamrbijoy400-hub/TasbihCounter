package bd.orgs.tasbihonline.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import bd.orgs.tasbihonline.app.domain.model.ThemeMode

@Immutable
data class SanctuaryExtraColors(
    val gold: Color,
    val ringTrack: Color,
    val lapColors: List<Color>,
    val isDark: Boolean,
)

val LocalSanctuaryColors = staticCompositionLocalOf {
    SanctuaryExtraColors(
        gold = SanctuaryColors.DarkGold,
        ringTrack = SanctuaryColors.DarkAccent,
        lapColors = SanctuaryColors.DarkLapColors,
        isDark = true,
    )
}

@Composable
fun TasbihOnlineTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = if (highContrast) Color(0xFF34F5BE) else SanctuaryColors.DarkPrimary,
            onPrimary = SanctuaryColors.DarkOnPrimary,
            primaryContainer = SanctuaryColors.DarkAccent,
            onPrimaryContainer = SanctuaryColors.DarkForeground,
            secondary = SanctuaryColors.DarkGold,
            onSecondary = SanctuaryColors.DarkOnPrimary,
            secondaryContainer = SanctuaryColors.DarkSecondary,
            onSecondaryContainer = SanctuaryColors.DarkForeground,
            background = if (highContrast) Color(0xFF000A07) else SanctuaryColors.DarkBackground,
            onBackground = if (highContrast) Color.White else SanctuaryColors.DarkForeground,
            surface = if (highContrast) Color(0xFF03140E) else SanctuaryColors.DarkCard,
            onSurface = if (highContrast) Color.White else SanctuaryColors.DarkForeground,
            surfaceVariant = SanctuaryColors.DarkSecondary,
            onSurfaceVariant = if (highContrast) Color(0xFFD9E6DD) else SanctuaryColors.DarkMuted,
            outline = if (highContrast) Color(0xFF477862) else SanctuaryColors.DarkBorder,
            error = SanctuaryColors.DarkDestructive,
            onError = SanctuaryColors.DarkBackground,
        )
    } else {
        lightColorScheme(
            primary = if (highContrast) Color(0xFF04593F) else SanctuaryColors.LightPrimary,
            onPrimary = SanctuaryColors.LightOnPrimary,
            primaryContainer = SanctuaryColors.LightAccent,
            onPrimaryContainer = SanctuaryColors.LightForeground,
            secondary = SanctuaryColors.LightGold,
            onSecondary = Color.White,
            secondaryContainer = SanctuaryColors.LightSecondary,
            onSecondaryContainer = SanctuaryColors.LightForeground,
            background = if (highContrast) Color(0xFFFCFDF9) else SanctuaryColors.LightBackground,
            onBackground = if (highContrast) Color.Black else SanctuaryColors.LightForeground,
            surface = SanctuaryColors.LightCard,
            onSurface = if (highContrast) Color.Black else SanctuaryColors.LightForeground,
            surfaceVariant = SanctuaryColors.LightSecondary,
            onSurfaceVariant = if (highContrast) Color(0xFF28372E) else SanctuaryColors.LightMuted,
            outline = if (highContrast) Color(0xFF6B7F71) else SanctuaryColors.LightBorder,
            error = SanctuaryColors.LightDestructive,
            onError = Color.White,
        )
    }

    val extra = SanctuaryExtraColors(
        gold = if (useDark) SanctuaryColors.DarkGold else SanctuaryColors.LightGold,
        ringTrack = if (useDark) SanctuaryColors.DarkAccent else SanctuaryColors.LightBorder,
        lapColors = if (useDark) SanctuaryColors.DarkLapColors else SanctuaryColors.LightLapColors,
        isDark = useDark,
    )

    CompositionLocalProvider(LocalSanctuaryColors provides extra) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SanctuaryTypography,
            content = content,
        )
    }
}
