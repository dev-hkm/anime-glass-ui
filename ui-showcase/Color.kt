package com.hkm.glassui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceMuted: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val border: Color,
    val borderSubtle: Color,
    val accent: Color,
    val onAccent: Color,
    val glassFill: Color,
    val glassRimTop: Color,
    val glassRimBottom: Color,
    val glassSheen: Color,
    val scrim: Color,
    val statusSuccess: Color,
    val statusWarning: Color,
    val statusError: Color,
    val statusNeutral: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color
)

val LightAppColors = AppColors(
    isDark = false,
    background = Color(0xFFF7F7F9),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFFFF),
    surfaceMuted = Color(0xFFEEEEF2),
    ink = Color(0xFF0A0A0C),
    inkSecondary = Color(0xFF56565F),
    inkTertiary = Color(0xFF83838E),
    border = Color(0xFFE1E1E7),
    borderSubtle = Color(0xFFECECF1),
    accent = Color(0xFF0A0A0C),
    onAccent = Color(0xFFFFFFFF),
    glassFill = Color(0xE8FFFFFF),
    glassRimTop = Color(0xD8FFFFFF),
    glassRimBottom = Color(0x28000000),
    glassSheen = Color(0x52FFFFFF),
    scrim = Color(0x73000000),
    statusSuccess = Color(0xFF15803D),
    statusWarning = Color(0xFFB45309),
    statusError = Color(0xFFDC2626),
    statusNeutral = Color(0xFF6B6B76),
    shimmerBase = Color(0xFFE7E7EC),
    shimmerHighlight = Color(0xFFF4F4F7)
)

val DarkAppColors = AppColors(
    isDark = true,
    background = Color(0xFF0B0B0D),
    surface = Color(0xFF141418),
    surfaceElevated = Color(0xFF1C1C22),
    surfaceMuted = Color(0xFF212128),
    ink = Color(0xFFF7F7FA),
    inkSecondary = Color(0xFFA0A0AC),
    inkTertiary = Color(0xFF6F6F7B),
    border = Color(0xFF2A2A32),
    borderSubtle = Color(0xFF1F1F26),
    accent = Color(0xFFF7F7FA),
    onAccent = Color(0xFF0B0B0D),
    glassFill = Color(0xB817171C),
    glassRimTop = Color(0x52FFFFFF),
    glassRimBottom = Color(0x24FFFFFF),
    glassSheen = Color(0x18FFFFFF),
    scrim = Color(0x99000000),
    statusSuccess = Color(0xFF22C55E),
    statusWarning = Color(0xFFF59E0B),
    statusError = Color(0xFFEF4444),
    statusNeutral = Color(0xFF8A8A96),
    shimmerBase = Color(0xFF1A1A20),
    shimmerHighlight = Color(0xFF282832)
)

val OledAppColors = DarkAppColors.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF0D0D10),
    surfaceElevated = Color(0xFF16161B),
    surfaceMuted = Color(0xFF1B1B22),
    border = Color(0xFF23232A),
    borderSubtle = Color(0xFF17171D),
    glassFill = Color(0xB80A0A0D),
    shimmerBase = Color(0xFF121216),
    shimmerHighlight = Color(0xFF202028)
)

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }
