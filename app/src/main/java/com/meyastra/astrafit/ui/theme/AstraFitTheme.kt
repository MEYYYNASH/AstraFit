package com.meyastra.astrafit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Brand lime accent (#C6F24E) & soft minimalist light/dark surfaces
val AstraLime = Color(0xFFC6F24E)
val AstraLimeLightMode = Color(0xFF4F7313)

val AstraLightBackground = Color(0xFFF6F7F3)
val AstraLightCard = Color(0xFFFFFFFF)
val AstraLightHighlightCard = Color(0xFFECF6D4)
val AstraLightPrimaryText = Color(0xFF121411)
val AstraLightSecondaryText = Color(0xFF6B7066)

val AstraDarkBackground = Color(0xFF0E100D)
val AstraDarkCard = Color(0xFF171A15)
val AstraDarkHighlightCard = Color(0xFF232B1B)
val AstraDarkSecondaryText = Color(0xFF969D90)

// Pastel Stat Tiles (Mint, Peach, Lilac, Rose) with calibrated Dark Mode counterparts
val PastelMintLight = Color(0xFFCDEEDB)
val PastelMintDark = Color(0xFF1B2E24)
val PastelMintInkLight = Color(0xFF12271C)
val PastelMintInkDark = Color(0xFFC4F2D9)

val PastelPeachLight = Color(0xFFFBD7C0)
val PastelPeachDark = Color(0xFF332219)
val PastelPeachInkLight = Color(0xFF2C170B)
val PastelPeachInkDark = Color(0xFFFFD1B5)

val PastelLilacLight = Color(0xFFDDD4F9)
val PastelLilacDark = Color(0xFF262038)
val PastelLilacInkLight = Color(0xFF1E1633)
val PastelLilacInkDark = Color(0xFFE0D7FF)

val PastelRoseLight = Color(0xFFF9CDD8)
val PastelRoseDark = Color(0xFF351E26)
val PastelRoseInkLight = Color(0xFF2E121A)
val PastelRoseInkDark = Color(0xFFFFC9D6)

// Single clean geometric humanist font family across the entire app
val AstraFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val AstraFitTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.4.sp
    )
)

private val DarkPalette = darkColorScheme(
    primary = AstraLime,
    onPrimary = Color(0xFF10120E),
    primaryContainer = AstraDarkHighlightCard,
    onPrimaryContainer = Color.White,
    background = AstraDarkBackground,
    onBackground = Color(0xFFF7F9F5),
    surface = AstraDarkCard,
    onSurface = Color(0xFFF7F9F5),
    surfaceVariant = Color(0xFF232820),
    onSurfaceVariant = AstraDarkSecondaryText,
    secondary = AstraLime,
    error = Color(0xFFFF6B6B)
)

private val LightPalette = lightColorScheme(
    primary = AstraLimeLightMode,
    onPrimary = Color.White,
    primaryContainer = AstraLightHighlightCard,
    onPrimaryContainer = AstraLightPrimaryText,
    background = AstraLightBackground,
    onBackground = AstraLightPrimaryText,
    surface = AstraLightCard,
    onSurface = AstraLightPrimaryText,
    surfaceVariant = Color(0xFFECEFE8),
    onSurfaceVariant = AstraLightSecondaryText,
    secondary = AstraLimeLightMode,
    error = Color(0xFFD32F2F)
)

@Composable
fun AstraFitTheme(
    isDark: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = if (isDark) DarkPalette else LightPalette
    MaterialTheme(
        colorScheme = scheme,
        typography = AstraFitTypography,
        content = content
    )
}
