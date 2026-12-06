package com.meyastra.astrafit.ui.theme

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.meyastra.astrafit.ui.components.rememberReducedMotion

// Default brand lime constants retained for backwards compatibility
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

@Immutable
data class AstraPalette(
    val isDark: Boolean,
    val background: Color,
    val card: Color,
    val highlightCard: Color,
    val surfaceVariant: Color,
    val text: Color,
    val secondary: Color,
    val accent: Color,
    val onAccent: Color,
    val accentText: Color,
    val capsuleBg: Color,
    val capsuleUnselectedIcon: Color,
    val selectedTileBg: Color,
    val selectedTileIcon: Color,
    val selectedTileLabel: Color
)

/**
 * 8 curated AstraFit themes (4 minimalist editorial Light themes + 4 sleek luxury Dark themes).
 */
enum class AstraThemePreset(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isDark: Boolean,
    val palette: AstraPalette
) {
    LIME_STUDIO(
        id = "lime_studio",
        displayName = "Lime Studio",
        subtitle = "Off-white & electric lime",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFF6F7F3),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFECF6D4),
            surfaceVariant = Color(0xFFECEFE8),
            text = Color(0xFF121411),
            secondary = Color(0xFF6B7066),
            accent = Color(0xFFC6F24E),
            onAccent = Color(0xFF121411),
            accentText = Color(0xFF4F7313),
            capsuleBg = Color(0xFF141613),
            capsuleUnselectedIcon = Color(0xFFD5DBD0),
            selectedTileBg = Color(0xFF141613),
            selectedTileIcon = Color(0xFFC6F24E),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    STOIC_MONO(
        id = "stoic_mono",
        displayName = "Stoic Mono",
        subtitle = "Pure gallery monochrome",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFF5F5F5),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFEBEBEB),
            surfaceVariant = Color(0xFFEDEDED),
            text = Color(0xFF111111),
            secondary = Color(0xFF6E6E73),
            accent = Color(0xFF151515),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFF151515),
            capsuleBg = Color(0xFF121212),
            capsuleUnselectedIcon = Color(0xFF9C9CA3),
            selectedTileBg = Color(0xFF141414),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    MATCHA_CALM(
        id = "matcha_calm",
        displayName = "Matcha Calm",
        subtitle = "Botanical sage & mint",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFF1F6F2),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFDDF3E4),
            surfaceVariant = Color(0xFFE5EFE8),
            text = Color(0xFF132219),
            secondary = Color(0xFF5D7164),
            accent = Color(0xFF4CD98B),
            onAccent = Color(0xFF0E2116),
            accentText = Color(0xFF1E7B48),
            capsuleBg = Color(0xFF12231A),
            capsuleUnselectedIcon = Color(0xFFC3D7C9),
            selectedTileBg = Color(0xFF14281D),
            selectedTileIcon = Color(0xFF6AE8A1),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    ARCTIC_SKY(
        id = "arctic_sky",
        displayName = "Arctic Sky",
        subtitle = "Glacial white & electric sky",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFF2F6FA),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFDCF0FF),
            surfaceVariant = Color(0xFFE6EEF6),
            text = Color(0xFF101C2A),
            secondary = Color(0xFF5E6F82),
            accent = Color(0xFF38BDF8),
            onAccent = Color(0xFF081A29),
            accentText = Color(0xFF0277BD),
            capsuleBg = Color(0xFF101B29),
            capsuleUnselectedIcon = Color(0xFFC5D5E4),
            selectedTileBg = Color(0xFF101C2A),
            selectedTileIcon = Color(0xFF5AD0FF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    OBSIDIAN_LIME(
        id = "obsidian_lime",
        displayName = "Obsidian Lime",
        subtitle = "Stealth dark & lime neon",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF0E100D),
            card = Color(0xFF171A15),
            highlightCard = Color(0xFF232B1B),
            surfaceVariant = Color(0xFF232820),
            text = Color(0xFFF7F9F5),
            secondary = Color(0xFF969D90),
            accent = Color(0xFFC6F24E),
            onAccent = Color(0xFF10120E),
            accentText = Color(0xFFC6F24E),
            capsuleBg = Color(0xFF171A15),
            capsuleUnselectedIcon = Color(0xFFABB3A6),
            selectedTileBg = Color(0xFFC6F24E),
            selectedTileIcon = Color(0xFF10120E),
            selectedTileLabel = Color(0xFF10120E)
        )
    ),
    MIDNIGHT_CYAN(
        id = "midnight_cyan",
        displayName = "Midnight Cyan",
        subtitle = "Deep ocean & aqua glow",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF091018),
            card = Color(0xFF121C27),
            highlightCard = Color(0xFF162C38),
            surfaceVariant = Color(0xFF1C2937),
            text = Color(0xFFF2F8FC),
            secondary = Color(0xFF8CA1B5),
            accent = Color(0xFF38E8D0),
            onAccent = Color(0xFF061B1A),
            accentText = Color(0xFF38E8D0),
            capsuleBg = Color(0xFF111C28),
            capsuleUnselectedIcon = Color(0xFFA0B6C9),
            selectedTileBg = Color(0xFF38E8D0),
            selectedTileIcon = Color(0xFF061B1A),
            selectedTileLabel = Color(0xFF061B1A)
        )
    ),
    EMBER_CARBON(
        id = "ember_carbon",
        displayName = "Ember Carbon",
        subtitle = "Warm carbon & solar coral",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF120E0D),
            card = Color(0xFF1C1614),
            highlightCard = Color(0xFF31201A),
            surfaceVariant = Color(0xFF2A211E),
            text = Color(0xFFFAF5F2),
            secondary = Color(0xFFA8968E),
            accent = Color(0xFFFF7A45),
            onAccent = Color(0xFF1F0C05),
            accentText = Color(0xFFFF8F63),
            capsuleBg = Color(0xFF1D1614),
            capsuleUnselectedIcon = Color(0xFFBBA89F),
            selectedTileBg = Color(0xFFFF7A45),
            selectedTileIcon = Color(0xFF1F0C05),
            selectedTileLabel = Color(0xFF1F0C05)
        )
    ),
    ULTRAVIOLET(
        id = "ultraviolet",
        displayName = "Ultraviolet",
        subtitle = "Velvet night & soft violet",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF0F0D18),
            card = Color(0xFF191627),
            highlightCard = Color(0xFF282140),
            surfaceVariant = Color(0xFF252038),
            text = Color(0xFFF6F4FC),
            secondary = Color(0xFF9C95B3),
            accent = Color(0xFFA78BFA),
            onAccent = Color(0xFF160E2B),
            accentText = Color(0xFFC4B5FD),
            capsuleBg = Color(0xFF191529),
            capsuleUnselectedIcon = Color(0xFFB3ABC9),
            selectedTileBg = Color(0xFFA78BFA),
            selectedTileIcon = Color(0xFF160E2B),
            selectedTileLabel = Color(0xFF160E2B)
        )
    );

    companion object {
        fun fromId(id: String?): AstraThemePreset {
            return entries.firstOrNull { it.id == id } ?: LIME_STUDIO
        }

        fun toggledDarkVariant(current: AstraThemePreset, wantDark: Boolean): AstraThemePreset {
            if (current.isDark == wantDark) return current
            return when (current) {
                LIME_STUDIO -> OBSIDIAN_LIME
                OBSIDIAN_LIME -> LIME_STUDIO
                ARCTIC_SKY -> MIDNIGHT_CYAN
                MIDNIGHT_CYAN -> ARCTIC_SKY
                MATCHA_CALM -> OBSIDIAN_LIME
                STOIC_MONO -> ULTRAVIOLET
                EMBER_CARBON -> LIME_STUDIO
                ULTRAVIOLET -> STOIC_MONO
            }
        }
    }
}

object AstraAppearancePrefs {
    private const val PREFS_NAME = "astrafit_appearance_prefs"
    private const val KEY_THEME_ID = "selected_theme_preset_id"
    private const val KEY_ONBOARDING_DONE = "first_time_onboarding_done_v1"

    fun loadTheme(context: Context): AstraThemePreset {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AstraThemePreset.fromId(prefs.getString(KEY_THEME_ID, AstraThemePreset.LIME_STUDIO.id))
    }

    fun saveTheme(context: Context, preset: AstraThemePreset) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME_ID, preset.id).apply()
    }

    fun isOnboardingCompleted(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ONBOARDING_DONE, false)
    }

    fun setOnboardingCompleted(context: Context, completed: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, completed).apply()
    }
}

val LocalAstraPalette = staticCompositionLocalOf { AstraThemePreset.LIME_STUDIO.palette }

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

@Composable
fun AstraFitTheme(
    preset: AstraThemePreset = AstraThemePreset.LIME_STUDIO,
    isDark: Boolean = preset.isDark,
    content: @Composable () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val effectivePreset = if (preset.isDark == isDark) {
        preset
    } else {
        AstraThemePreset.toggledDarkVariant(preset, isDark)
    }
    val raw = effectivePreset.palette
    val spec = if (reducedMotion) snap<Color>() else tween(durationMillis = 340, easing = FastOutSlowInEasing)

    val animatedPalette = AstraPalette(
        isDark = raw.isDark,
        background = animateColorAsState(raw.background, spec, label = "tBg").value,
        card = animateColorAsState(raw.card, spec, label = "tCard").value,
        highlightCard = animateColorAsState(raw.highlightCard, spec, label = "tHiCard").value,
        surfaceVariant = animateColorAsState(raw.surfaceVariant, spec, label = "tSurfVar").value,
        text = animateColorAsState(raw.text, spec, label = "tText").value,
        secondary = animateColorAsState(raw.secondary, spec, label = "tSec").value,
        accent = animateColorAsState(raw.accent, spec, label = "tAccent").value,
        onAccent = animateColorAsState(raw.onAccent, spec, label = "tOnAccent").value,
        accentText = animateColorAsState(raw.accentText, spec, label = "tAccentText").value,
        capsuleBg = animateColorAsState(raw.capsuleBg, spec, label = "tCapsule").value,
        capsuleUnselectedIcon = animateColorAsState(raw.capsuleUnselectedIcon, spec, label = "tCapIcon").value,
        selectedTileBg = animateColorAsState(raw.selectedTileBg, spec, label = "tTileBg").value,
        selectedTileIcon = animateColorAsState(raw.selectedTileIcon, spec, label = "tTileIcon").value,
        selectedTileLabel = animateColorAsState(raw.selectedTileLabel, spec, label = "tTileLbl").value
    )

    val scheme = if (animatedPalette.isDark) {
        darkColorScheme(
            primary = animatedPalette.accent,
            onPrimary = animatedPalette.onAccent,
            primaryContainer = animatedPalette.highlightCard,
            onPrimaryContainer = animatedPalette.text,
            background = animatedPalette.background,
            onBackground = animatedPalette.text,
            surface = animatedPalette.card,
            onSurface = animatedPalette.text,
            surfaceVariant = animatedPalette.surfaceVariant,
            onSurfaceVariant = animatedPalette.secondary,
            secondary = animatedPalette.accent,
            error = Color(0xFFFF6B6B)
        )
    } else {
        lightColorScheme(
            primary = animatedPalette.accentText,
            onPrimary = Color.White,
            primaryContainer = animatedPalette.highlightCard,
            onPrimaryContainer = animatedPalette.text,
            background = animatedPalette.background,
            onBackground = animatedPalette.text,
            surface = animatedPalette.card,
            onSurface = animatedPalette.text,
            surfaceVariant = animatedPalette.surfaceVariant,
            onSurfaceVariant = animatedPalette.secondary,
            secondary = animatedPalette.accentText,
            error = Color(0xFFD32F2F)
        )
    }

    CompositionLocalProvider(LocalAstraPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AstraFitTypography,
            content = content
        )
    }
}
