package com.ariftxn.wetime.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object WetimeColors {
    val BackgroundDeep = Color(0xFF070411)
    val BackgroundMid = Color(0xFF0E091E)
    val SurfaceGlass = Color(0x1EFFFFFF)
    val SurfaceGlassStrong = Color(0x2BFFFFFF)
    val SurfaceCard = Color(0xCC161126)

    val PinkGlow = Color(0xFFFF4FA3)
    val PinkBright = Color(0xFFFF66B8)
    val Magenta = Color(0xFFD946EF)
    val PurpleAura = Color(0xFF9333EA)
    val VioletDeep = Color(0xFF6D28D9)
    val IndigoSoft = Color(0xFF4F46E5)

    val CyanAccent = Color(0xFF38BDF8)
    val MintGood = Color(0xFF34D399)
    val AmberWarn = Color(0xFFFBBF24)
    val RoseAlert = Color(0xFFFF3B6B)

    val TextPrimary = Color(0xFFF8F6FF)
    val TextSecondary = Color(0xFFB7AECB)
    val TextMuted = Color(0xFF7D7496)

    val BorderTop = Color(0x40FFFFFF)
    val BorderBottom = Color(0x12FFFFFF)
    val NavBg = Color(0xD8110C1F)
}

private val WetimeDarkScheme = darkColorScheme(
    primary = WetimeColors.PinkGlow,
    secondary = WetimeColors.PurpleAura,
    tertiary = WetimeColors.CyanAccent,
    background = WetimeColors.BackgroundDeep,
    surface = WetimeColors.SurfaceCard,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = WetimeColors.TextPrimary,
    onSurface = WetimeColors.TextPrimary,
    error = WetimeColors.RoseAlert
)

private val WetimeTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 54.sp,
        lineHeight = 58.sp,
        letterSpacing = (-1.2).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun WetimeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WetimeDarkScheme,
        typography = WetimeTypography,
        content = content
    )
}
