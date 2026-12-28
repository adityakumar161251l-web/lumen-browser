package com.smartbrowser.glass.ui.theme

import androidx.compose.ui.graphics.Color

enum class AmbientTint(val label: String) {
    SKY("Sky"),
    SUNSET("Sunset"),
    MINT("Mint")
}

data class GlassPalette(
    val isDark: Boolean,
    val bgBase: Color,
    val orb1: Color,
    val orb2: Color,
    val orb3: Color,
    val cardTint: Color,
    val pillTint: Color,
    val dockTint: Color,
    val sheetTint: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val shadowColor: Color,
    val labelPrimary: Color,
    val labelSecondary: Color,
    val iosBlue: Color,
    val iosPurple: Color,
    val iosGreen: Color,
    val iosOrange: Color,
    val segTrack: Color,
    val segThumb: Color,
    val bottomVeilTop: Color,
    val bottomVeilBottom: Color
)

fun glassPaletteFor(isDark: Boolean, tint: AmbientTint): GlassPalette {
    val (orb1, orb2, orb3) = when (tint) {
        AmbientTint.SKY -> if (isDark) {
            Triple(Color(0xFF1D4ED8), Color(0xFF7C3AED), Color(0xFF0EA5E9))
        } else {
            Triple(Color(0xFFBFDBFE), Color(0xFFDDD6FE), Color(0xFFBAE6FD))
        }
        AmbientTint.SUNSET -> if (isDark) {
            Triple(Color(0xFFBE185D), Color(0xFFD97706), Color(0xFF7C3AED))
        } else {
            Triple(Color(0xFFFECDD3), Color(0xFFFDE68A), Color(0xFFE9D5FF))
        }
        AmbientTint.MINT -> if (isDark) {
            Triple(Color(0xFF0F766E), Color(0xFF0284C7), Color(0xFF15803D))
        } else {
            Triple(Color(0xFFA7F3D0), Color(0xFFBAE6FD), Color(0xFFCCFBF1))
        }
    }

    return if (isDark) {
        GlassPalette(
            isDark = true,
            bgBase = Color(0xFF0B0F1A),
            orb1 = orb1.copy(alpha = 0.42f),
            orb2 = orb2.copy(alpha = 0.36f),
            orb3 = orb3.copy(alpha = 0.30f),
            cardTint = Color(0xFF182032).copy(alpha = 0.62f),
            pillTint = Color(0xFF1E293B).copy(alpha = 0.66f),
            dockTint = Color(0xFF161E2E).copy(alpha = 0.72f),
            sheetTint = Color(0xFF141B2B).copy(alpha = 0.84f),
            borderTop = Color.White.copy(alpha = 0.24f),
            borderBottom = Color.White.copy(alpha = 0.06f),
            shadowColor = Color.Black.copy(alpha = 0.45f),
            labelPrimary = Color(0xFFF8FAFC),
            labelSecondary = Color(0xFF94A3B8),
            iosBlue = Color(0xFF0A84FF),
            iosPurple = Color(0xFFBF5AF2),
            iosGreen = Color(0xFF30D158),
            iosOrange = Color(0xFFFF9F0A),
            segTrack = Color.White.copy(alpha = 0.09f),
            segThumb = Color(0xFF2C364A),
            bottomVeilTop = Color(0xFF0B0F1A).copy(alpha = 0.0f),
            bottomVeilBottom = Color(0xFF0B0F1A).copy(alpha = 0.94f)
        )
    } else {
        GlassPalette(
            isDark = false,
            bgBase = Color(0xFFEAF0FA),
            orb1 = orb1.copy(alpha = 0.85f),
            orb2 = orb2.copy(alpha = 0.78f),
            orb3 = orb3.copy(alpha = 0.72f),
            cardTint = Color.White.copy(alpha = 0.74f),
            pillTint = Color.White.copy(alpha = 0.78f),
            dockTint = Color.White.copy(alpha = 0.78f),
            sheetTint = Color(0xFFF8FAFF).copy(alpha = 0.86f),
            borderTop = Color.White.copy(alpha = 0.95f),
            borderBottom = Color.White.copy(alpha = 0.45f),
            shadowColor = Color(0xFF1E293B).copy(alpha = 0.14f),
            labelPrimary = Color(0xFF0F172A),
            labelSecondary = Color(0xFF64748B),
            iosBlue = Color(0xFF007AFF),
            iosPurple = Color(0xFFAF52DE),
            iosGreen = Color(0xFF28CD41),
            iosOrange = Color(0xFFFF9500),
            segTrack = Color(0xFF0F172A).copy(alpha = 0.06f),
            segThumb = Color.White,
            bottomVeilTop = Color(0xFFEAF0FA).copy(alpha = 0.0f),
            bottomVeilBottom = Color(0xFFEAF0FA).copy(alpha = 0.96f)
        )
    }
}
