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

val AstraLime = Color(0xFFB7F36B)
val AstraLimeLightMode = Color(0xFF578D28)
val AstraDarkBackground = Color(0xFF10120F)
val AstraDarkCard = Color(0xFF1C201A)
val AstraDarkHighlightCard = Color(0xFF293522)
val AstraLightBackground = Color(0xFFF5F7F2)
val AstraLightCard = Color.White
val AstraLightHighlightCard = Color(0xFFE6F2D9)
val AstraDarkSecondaryText = Color(0xFF9BA294)
val AstraLightSecondaryText = Color(0xFF73796D)
val AstraLightPrimaryText = Color(0xFF171A15)

val SpaceGroteskFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val PlusJakartaFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val AstraFitTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelSmall = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.5.sp
    )
)

private val DarkPalette = darkColorScheme(
    primary = AstraLime,
    onPrimary = Color.Black,
    primaryContainer = AstraDarkHighlightCard,
    onPrimaryContainer = Color.White,
    background = AstraDarkBackground,
    onBackground = Color.White,
    surface = AstraDarkCard,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF262B23),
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
    surfaceVariant = Color(0xFFE9EFE4),
    onSurfaceVariant = AstraLightSecondaryText,
    secondary = AstraLimeLightMode,
    error = Color(0xFFD32F2F)
)

@Composable
fun AstraFitTheme(
    isDark: Boolean = true,
    content: @Composable () -> Unit
) {
    val scheme = if (isDark) DarkPalette else LightPalette
    MaterialTheme(
        colorScheme = scheme,
        typography = AstraFitTypography,
        content = content
    )
}
