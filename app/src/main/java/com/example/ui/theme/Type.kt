package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val HindSiliguriFontFamily = FontFamily(
    Font(R.font.hind_siliguri, FontWeight.Normal),
    Font(R.font.hind_siliguri, FontWeight.Medium),
    Font(R.font.hind_siliguri, FontWeight.SemiBold),
    Font(R.font.hind_siliguri, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

fun buildKhorochTypography(lang: String, baseSizeSp: Int, bold: Boolean): Typography {
    val bodyFont = if (lang == "bn") HindSiliguriFontFamily else PlusJakartaSansFontFamily
    val scale = baseSizeSp / 15f
    val wRegular = if (bold) FontWeight.SemiBold else FontWeight.Normal
    val wMedium = if (bold) FontWeight.Bold else FontWeight.Medium
    val wSemi = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold
    val wBold = FontWeight.Bold
    return Typography(
        displayLarge = TextStyle(fontFamily = bodyFont, fontWeight = wBold, fontSize = (34 * scale).sp, lineHeight = (40 * scale).sp, letterSpacing = (-0.8).sp),
        displayMedium = TextStyle(fontFamily = bodyFont, fontWeight = wBold, fontSize = (28 * scale).sp, lineHeight = (34 * scale).sp, letterSpacing = (-0.5).sp),
        headlineLarge = TextStyle(fontFamily = bodyFont, fontWeight = wBold, fontSize = (24 * scale).sp, lineHeight = (30 * scale).sp, letterSpacing = (-0.4).sp),
        headlineMedium = TextStyle(fontFamily = bodyFont, fontWeight = wBold, fontSize = (20 * scale).sp, lineHeight = (26 * scale).sp, letterSpacing = (-0.2).sp),
        titleLarge = TextStyle(fontFamily = bodyFont, fontWeight = wBold, fontSize = (18 * scale).sp, lineHeight = (24 * scale).sp),
        titleMedium = TextStyle(fontFamily = bodyFont, fontWeight = wSemi, fontSize = (16 * scale).sp, lineHeight = (22 * scale).sp),
        titleSmall = TextStyle(fontFamily = bodyFont, fontWeight = wSemi, fontSize = (14 * scale).sp, lineHeight = (19 * scale).sp),
        bodyLarge = TextStyle(fontFamily = bodyFont, fontWeight = wRegular, fontSize = (15 * scale).sp, lineHeight = (21 * scale).sp),
        bodyMedium = TextStyle(fontFamily = bodyFont, fontWeight = wRegular, fontSize = (13.5f * scale).sp, lineHeight = (19 * scale).sp),
        bodySmall = TextStyle(fontFamily = bodyFont, fontWeight = wMedium, fontSize = (12 * scale).sp, lineHeight = (16 * scale).sp),
        labelLarge = TextStyle(fontFamily = bodyFont, fontWeight = wSemi, fontSize = (14 * scale).sp, lineHeight = (18 * scale).sp),
        labelMedium = TextStyle(fontFamily = bodyFont, fontWeight = wSemi, fontSize = (12 * scale).sp, lineHeight = (15 * scale).sp),
        labelSmall = TextStyle(fontFamily = bodyFont, fontWeight = wSemi, fontSize = (10.5f * scale).sp, lineHeight = (13 * scale).sp)
    )
}
