package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AppSettings
import com.example.data.BuiltInData

val LocalKhorochPalette = staticCompositionLocalOf {
    KhorochPalette(
        isDark = false,
        accent = Color(0xFF0A84FF),
        accent2 = Color(0xFFBF5AF2),
        blob1 = Color(0xFF7DD3FC),
        blob2 = Color(0xFFC4B5FD),
        blob3 = Color(0xFFFBCFE8),
        bg = LightBg,
        text = LightText,
        muted = LightMuted,
        faint = LightFaint,
        glass = LightGlass,
        glass2 = LightGlass2,
        solid = LightSolid,
        border = LightBorder,
        hair = LightHair,
        green = LightGreen,
        red = LightRed,
        amber = LightAmber,
        cardStyle = "glass",
        radiusDp = 24
    )
}

object KhorochTheme {
    val palette: KhorochPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalKhorochPalette.current
}

@Composable
fun KhorochTrackerTheme(
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (settings.mode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    val preset = BuiltInData.THEMES.firstOrNull { it.id == settings.theme } ?: BuiltInData.THEMES.first()
    val baseAccent = Color(preset.accent)
    val accent = if (settings.accentOverride.isNotBlank()) parseHexColor(settings.accentOverride, baseAccent) else baseAccent
    val accent2 = Color(preset.accent2)

    val palette = KhorochPalette(
        isDark = darkTheme,
        accent = accent,
        accent2 = accent2,
        blob1 = Color(preset.blob1),
        blob2 = Color(preset.blob2),
        blob3 = Color(preset.blob3),
        bg = if (darkTheme) DarkBg else LightBg,
        text = if (darkTheme) DarkText else LightText,
        muted = if (darkTheme) DarkMuted else LightMuted,
        faint = if (darkTheme) DarkFaint else LightFaint,
        glass = if (darkTheme) DarkGlass else LightGlass,
        glass2 = if (darkTheme) DarkGlass2 else LightGlass2,
        solid = if (darkTheme) DarkSolid else LightSolid,
        border = if (darkTheme) DarkBorder else LightBorder,
        hair = if (darkTheme) DarkHair else LightHair,
        green = if (darkTheme) DarkGreen else LightGreen,
        red = if (darkTheme) DarkRed else LightRed,
        amber = if (darkTheme) DarkAmber else LightAmber,
        cardStyle = settings.cardStyle,
        radiusDp = settings.radius.coerceIn(10, 36)
    )

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = accent2,
            onSecondary = Color.White,
            background = palette.bg,
            onBackground = palette.text,
            surface = palette.solid,
            onSurface = palette.text,
            surfaceVariant = Color(0xFF1F2A44),
            onSurfaceVariant = palette.muted,
            error = palette.red,
            outline = palette.hair
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = accent2,
            onSecondary = Color.White,
            background = palette.bg,
            onBackground = palette.text,
            surface = palette.solid,
            onSurface = palette.text,
            surfaceVariant = Color(0xFFE6EDF8),
            onSurfaceVariant = palette.muted,
            error = palette.red,
            outline = palette.hair
        )
    }

    val shapes = Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape((palette.radiusDp - 4).coerceAtLeast(8).dp),
        large = RoundedCornerShape(palette.radiusDp.dp),
        extraLarge = RoundedCornerShape((palette.radiusDp + 6).dp)
    )

    val typography = buildKhorochTypography(
        lang = settings.lang,
        baseSizeSp = settings.fontSize,
        bold = settings.bold
    )

    CompositionLocalProvider(LocalKhorochPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
