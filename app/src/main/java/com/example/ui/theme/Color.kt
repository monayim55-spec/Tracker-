package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

val LightBg = Color(0xFFEEF3FB)
val LightText = Color(0xFF0E1626)
val LightMuted = Color(0xFF5B6B82)
val LightFaint = Color(0xFF8A99AE)
val LightGlass = Color(0xB8FFFFFF)
val LightGlass2 = Color(0x88FFFFFF)
val LightSolid = Color(0xFFFFFFFF)
val LightBorder = Color(0xD8FFFFFF)
val LightHair = Color(0x18142850)
val LightGreen = Color(0xFF0A9D58)
val LightRed = Color(0xFFE5484D)
val LightAmber = Color(0xFFD97706)

val DarkBg = Color(0xFF070B16)
val DarkText = Color(0xFFF4F7FF)
val DarkMuted = Color(0xFFA7B4C9)
val DarkFaint = Color(0xFF71809A)
val DarkGlass = Color(0xBA182136)
val DarkGlass2 = Color(0x8F182136)
val DarkSolid = Color(0xFF141D31)
val DarkBorder = Color(0x2EFFFFFF)
val DarkHair = Color(0x1FFFFFFF)
val DarkGreen = Color(0xFF34D399)
val DarkRed = Color(0xFFFB7185)
val DarkAmber = Color(0xFFFBBF24)

@Immutable
data class KhorochPalette(
    val isDark: Boolean,
    val accent: Color,
    val accent2: Color,
    val blob1: Color,
    val blob2: Color,
    val blob3: Color,
    val bg: Color,
    val text: Color,
    val muted: Color,
    val faint: Color,
    val glass: Color,
    val glass2: Color,
    val solid: Color,
    val border: Color,
    val hair: Color,
    val green: Color,
    val red: Color,
    val amber: Color,
    val cardStyle: String,
    val radiusDp: Int
)

fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        val clean = hex.trim().removePrefix("#")
        if (clean.length == 6) Color(("FF$clean").toLong(16))
        else if (clean.length == 8) Color(clean.toLong(16))
        else fallback
    } catch (_: Exception) {
        fallback
    }
}
