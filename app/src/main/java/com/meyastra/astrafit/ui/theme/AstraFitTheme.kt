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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.i18n.stringsForLanguage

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
 * Cute decoupled mascot sticker companions that can pair with ANY theme or Custom Studio.
 * Each sticker uses a pre-bundled die-cut 3D vinyl illustration in res/drawable/.
 */
enum class AstraMascotSticker(
    val id: String,
    val labelEn: String,
    val labelKm: String,
    val taglineEn: String,
    val taglineKm: String,
    val drawableRes: Int?,
    val tintAccent: Color
) {
    PANDA(
        id = "panda",
        labelEn = "Bamboo Panda",
        labelKm = "ខ្លាឃ្មុំផេនដា",
        taglineEn = "Calm pace & fresh bamboo energy",
        taglineKm = "ថាមពលស្ងប់ស្ងាត់ និងរឹងមាំ",
        drawableRes = R.drawable.img_sticker_panda_1796607319093,
        tintAccent = Color(0xFF4CAF50)
    ),
    CAT(
        id = "cat",
        labelEn = "Calico Cat",
        labelKm = "ឆ្មា Calico",
        taglineEn = "Agile sprinter with playful energy",
        taglineKm = "រហ័សរហួន និងរីករាយរាល់ជំហាន",
        drawableRes = R.drawable.img_sticker_cat_1796607317869,
        tintAccent = Color(0xFFFF7A6B)
    ),
    BUNNY(
        id = "bunny",
        labelEn = "Cloud Bunny",
        labelKm = "ទន្សាយគួរឱ្យស្រលាញ់",
        taglineEn = "Light bouncy cadence all week",
        taglineKm = "លោតរត់ស្រាលខ្លួនប្រចាំថ្ងៃ",
        drawableRes = R.drawable.img_sticker_bunny_1796607318177,
        tintAccent = Color(0xFFA78BFA)
    ),
    SHIBA(
        id = "shiba",
        labelEn = "Happy Shiba",
        labelKm = "ឆ្កែ Shiba រីករាយ",
        taglineEn = "Loyal buddy for daily streaks",
        taglineKm = "មិត្តស្មោះត្រង់សម្រាប់ការហាត់ប្រចាំថ្ងៃ",
        drawableRes = R.drawable.img_sticker_shiba_1796607318402,
        tintAccent = Color(0xFFF59E0B)
    ),
    FOX(
        id = "fox",
        labelEn = "Swift Fox",
        labelKm = "កញ្ជ្រោងរត់លឿន",
        taglineEn = "Fast trail runner & PR chaser",
        taglineKm = "រត់លឿនដូចខ្យល់ និងបំបែកកំណត់ត្រា",
        drawableRes = R.drawable.img_sticker_fox_1796607316981,
        tintAccent = Color(0xFF38BDF8)
    ),
    NONE(
        id = "none",
        labelEn = "Minimal",
        labelKm = "គ្មានស្ទីគ័រ",
        taglineEn = "Pure distraction-free telemetry",
        taglineKm = "រចនាប័ទ្មស្អាតសាមញ្ញ",
        drawableRes = null,
        tintAccent = Color(0xFF94A3B8)
    );

    companion object {
        fun fromId(id: String?): AstraMascotSticker {
            return entries.firstOrNull { it.id == id } ?: PANDA
        }
    }
}

/**
 * Custom user-created theme config. Automatically computes WCAG-compliant contrast tokens
 * for any user-selected accent hex color and surface style.
 */
@Immutable
data class CustomAstraThemeConfig(
    val name: String = "My Astra Studio",
    val accentHex: Long = 0xFF2563EB,
    val isDark: Boolean = true,
    val isPureOled: Boolean = false,
    val tintedGlass: Boolean = true
) {
    fun toPalette(): AstraPalette {
        val rawAccent = Color(accentHex.toInt() or (0xFF shl 24))
        val brightAccent = rawAccent.luminance() > 0.42f
        val computedOnAccent = if (brightAccent) Color(0xFF10120F) else Color(0xFFFFFFFF)

        fun blend(base: Color, tint: Color, ratio: Float): Color {
            val inv = 1f - ratio
            return Color(
                red = (base.red * inv + tint.red * ratio).coerceIn(0f, 1f),
                green = (base.green * inv + tint.green * ratio).coerceIn(0f, 1f),
                blue = (base.blue * inv + tint.blue * ratio).coerceIn(0f, 1f),
                alpha = 1f
            )
        }

        return if (isDark) {
            val baseBg = if (isPureOled) Color(0xFF000000) else Color(0xFF0C0F14)
            val baseCard = if (isPureOled) Color(0xFF111316) else Color(0xFF151A22)
            val baseSurf = if (isPureOled) Color(0xFF1B1E23) else Color(0xFF202733)
            val bg = if (tintedGlass && !isPureOled) blend(baseBg, rawAccent, 0.08f) else baseBg
            val cardCol = if (tintedGlass) blend(baseCard, rawAccent, if (isPureOled) 0.06f else 0.10f) else baseCard
            val surfVar = if (tintedGlass) blend(baseSurf, rawAccent, 0.14f) else baseSurf
            val hiCard = blend(baseSurf, rawAccent, 0.22f)
            AstraPalette(
                isDark = true,
                background = bg,
                card = cardCol,
                highlightCard = hiCard,
                surfaceVariant = surfVar,
                text = Color(0xFFF6F8FA),
                secondary = Color(0xFF9AA8BC),
                accent = rawAccent,
                onAccent = computedOnAccent,
                accentText = if (rawAccent.luminance() < 0.15f) Color(0xFF60A5FA) else rawAccent,
                capsuleBg = cardCol,
                capsuleUnselectedIcon = Color(0xFFA8B3C4),
                selectedTileBg = rawAccent,
                selectedTileIcon = computedOnAccent,
                selectedTileLabel = computedOnAccent
            )
        } else {
            val bg = if (tintedGlass) blend(Color(0xFFF6F8FB), rawAccent, 0.07f) else Color(0xFFF5F7FA)
            val cardCol = Color(0xFFFFFFFF)
            val surfVar = if (tintedGlass) blend(Color(0xFFEAEFF6), rawAccent, 0.11f) else Color(0xFFE8ECF2)
            val hiCard = blend(Color(0xFFF0F4FA), rawAccent, 0.18f)
            AstraPalette(
                isDark = false,
                background = bg,
                card = cardCol,
                highlightCard = hiCard,
                surfaceVariant = surfVar,
                text = Color(0xFF11161F),
                secondary = Color(0xFF5D6A79),
                accent = rawAccent,
                onAccent = computedOnAccent,
                accentText = if (rawAccent.luminance() > 0.65f) Color(0xFF1E293B) else rawAccent,
                capsuleBg = Color(0xFF12161F),
                capsuleUnselectedIcon = Color(0xFFCBD5E1),
                selectedTileBg = Color(0xFF12161F),
                selectedTileIcon = rawAccent,
                selectedTileLabel = Color(0xFFFFFFFF)
            )
        }
    }
}

/**
 * 27 curated AstraFit themes (Light, Dark, Panda, Cat, Shiba Dog, Swift Fox, Cloud Bunny,
 * Polar Penguin, Lucky Frog) plus CUSTOM_STUDIO (user-customized Liquid Glass palette).
 */
enum class AstraThemePreset(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isDark: Boolean,
    val palette: AstraPalette
) {
    // --- ORIGINAL 8 THEMES ---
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
    ),

    // --- 10 NEW ATHLETIC THEMES (5 LIGHT + 5 DARK) ---
    ANGKOR_GOLD(
        id = "angkor_gold",
        displayName = "Angkor Gold",
        subtitle = "Sandstone ivory & royal gold",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFFAF7F0),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFF9ECCF),
            surfaceVariant = Color(0xFFF0E9DB),
            text = Color(0xFF211A10),
            secondary = Color(0xFF756752),
            accent = Color(0xFFEAB308),
            onAccent = Color(0xFF1E1503),
            accentText = Color(0xFFA16207),
            capsuleBg = Color(0xFF1E180F),
            capsuleUnselectedIcon = Color(0xFFDAD0BE),
            selectedTileBg = Color(0xFF1E180F),
            selectedTileIcon = Color(0xFFFACC15),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    VELOCITY_COBALT(
        id = "velocity_cobalt",
        displayName = "Velocity Cobalt",
        subtitle = "Crisp ice & pro racing blue",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFF3F6FC),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFDBEAFE),
            surfaceVariant = Color(0xFFE5ECF8),
            text = Color(0xFF0F172A),
            secondary = Color(0xFF5B6B86),
            accent = Color(0xFF2563EB),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFF1D4ED8),
            capsuleBg = Color(0xFF0F172A),
            capsuleUnselectedIcon = Color(0xFFCBD5E1),
            selectedTileBg = Color(0xFF2563EB),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    SAKURA_SPRINT(
        id = "sakura_sprint",
        displayName = "Sakura Sprint",
        subtitle = "Blossom pearl & electric rose",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFFBF4F7),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFFCE7F3),
            surfaceVariant = Color(0xFFF3E6EC),
            text = Color(0xFF24121B),
            secondary = Color(0xFF7A5C6B),
            accent = Color(0xFFF43F5E),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFFBE123C),
            capsuleBg = Color(0xFF23111A),
            capsuleUnselectedIcon = Color(0xFFE2C9D5),
            selectedTileBg = Color(0xFFF43F5E),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    SOLAR_CITRUS(
        id = "solar_citrus",
        displayName = "Solar Citrus",
        subtitle = "Warm alabaster & track orange",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFFAF6F2),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFFFEDD5),
            surfaceVariant = Color(0xFFF2EAE1),
            text = Color(0xFF23160D),
            secondary = Color(0xFF786354),
            accent = Color(0xFFF97316),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFFC2410C),
            capsuleBg = Color(0xFF21140B),
            capsuleUnselectedIcon = Color(0xFFDCCBC0),
            selectedTileBg = Color(0xFFF97316),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    LAVENDER_PULSE(
        id = "lavender_pulse",
        displayName = "Lavender Pulse",
        subtitle = "Soft iris & kinetic indigo",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFF5F4FB),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFEDE9FE),
            surfaceVariant = Color(0xFFE9E6F5),
            text = Color(0xFF171329),
            secondary = Color(0xFF655E80),
            accent = Color(0xFF7C3AED),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFF6D28D9),
            capsuleBg = Color(0xFF18132B),
            capsuleUnselectedIcon = Color(0xFFD0CAE6),
            selectedTileBg = Color(0xFF7C3AED),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    KHMER_EMERALD_NIGHT(
        id = "khmer_emerald_night",
        displayName = "Khmer Emerald",
        subtitle = "Deep temple slate & jade glow",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF071310),
            card = Color(0xFF10211C),
            highlightCard = Color(0xFF16332B),
            surfaceVariant = Color(0xFF182D26),
            text = Color(0xFFF1FAF7),
            secondary = Color(0xFF88A89D),
            accent = Color(0xFF10B981),
            onAccent = Color(0xFF041E15),
            accentText = Color(0xFF34D399),
            capsuleBg = Color(0xFF0E1F1A),
            capsuleUnselectedIcon = Color(0xFF9EBDB2),
            selectedTileBg = Color(0xFF10B981),
            selectedTileIcon = Color(0xFF041E15),
            selectedTileLabel = Color(0xFF041E15)
        )
    ),
    CRIMSON_NITRO(
        id = "crimson_nitro",
        displayName = "Crimson Nitro",
        subtitle = "Carbon black & redline crimson",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF110A0C),
            card = Color(0xFF1C1115),
            highlightCard = Color(0xFF331820),
            surfaceVariant = Color(0xFF28181D),
            text = Color(0xFFFAF2F4),
            secondary = Color(0xFFA88E95),
            accent = Color(0xFFFF3B5C),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFFFF6B84),
            capsuleBg = Color(0xFF1B1014),
            capsuleUnselectedIcon = Color(0xFFBCA2A9),
            selectedTileBg = Color(0xFFFF3B5C),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    CYBER_GOLD_OLED(
        id = "cyber_gold_oled",
        displayName = "Cyber Gold OLED",
        subtitle = "True pitch black & trophy gold",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF000000),
            card = Color(0xFF121210),
            highlightCard = Color(0xFF262212),
            surfaceVariant = Color(0xFF1D1C16),
            text = Color(0xFFFAF8F0),
            secondary = Color(0xFFA39E8B),
            accent = Color(0xFFFACC15),
            onAccent = Color(0xFF141103),
            accentText = Color(0xFFFDE047),
            capsuleBg = Color(0xFF141411),
            capsuleUnselectedIcon = Color(0xFFB8B3A0),
            selectedTileBg = Color(0xFFFACC15),
            selectedTileIcon = Color(0xFF141103),
            selectedTileLabel = Color(0xFF141103)
        )
    ),
    TITANIUM_BLUE(
        id = "titanium_blue",
        displayName = "Titanium Blue",
        subtitle = "Gunmetal alloy & electric cobalt",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF0A0E17),
            card = Color(0xFF131B2B),
            highlightCard = Color(0xFF1D2B45),
            surfaceVariant = Color(0xFF1C263B),
            text = Color(0xFFF3F6FC),
            secondary = Color(0xFF8E9DB8),
            accent = Color(0xFF3B82F6),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFF60A5FA),
            capsuleBg = Color(0xFF121A2A),
            capsuleUnselectedIcon = Color(0xFFA3B1CA),
            selectedTileBg = Color(0xFF3B82F6),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    NEON_MAGENTA(
        id = "neon_magenta",
        displayName = "Neon Magenta",
        subtitle = "Synth night & laser pink",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF110914),
            card = Color(0xFF1D1122),
            highlightCard = Color(0xFF32183D),
            surfaceVariant = Color(0xFF281830),
            text = Color(0xFFFAF2FC),
            secondary = Color(0xFFA88FB0),
            accent = Color(0xFFEC4899),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFFF472B6),
            capsuleBg = Color(0xFF1C1021),
            capsuleUnselectedIcon = Color(0xFFBDA3C4),
            selectedTileBg = Color(0xFFEC4899),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),

    PANDA_BAMBOO(
        id = "panda_bamboo",
        displayName = "Panda Bamboo",
        subtitle = "Cute ink & fresh bamboo mint",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFF3F8F5),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFD9F3E4),
            surfaceVariant = Color(0xFFE4EFE8),
            text = Color(0xFF141917),
            secondary = Color(0xFF5D6B64),
            accent = Color(0xFF22A06B),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFF157A50),
            capsuleBg = Color(0xFF141A17),
            capsuleUnselectedIcon = Color(0xFFA7B8B0),
            selectedTileBg = Color(0xFF161C19),
            selectedTileIcon = Color(0xFF6EE7B7),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    CALICO_CAT(
        id = "calico_cat",
        displayName = "Calico Cat",
        subtitle = "Warm cream & playful coral paw",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFFFF7F4),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFFFE4DC),
            surfaceVariant = Color(0xFFF8EAE4),
            text = Color(0xFF241714),
            secondary = Color(0xFF7D655F),
            accent = Color(0xFFFF6B57),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFFD94835),
            capsuleBg = Color(0xFF261917),
            capsuleUnselectedIcon = Color(0xFFCBB5AF),
            selectedTileBg = Color(0xFFFF6B57),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    MIDNIGHT_NEKO(
        id = "midnight_neko",
        displayName = "Midnight Neko",
        subtitle = "Velvet night & neon cat blush",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF0E0B14),
            card = Color(0xFF181322),
            highlightCard = Color(0xFF2B1F3A),
            surfaceVariant = Color(0xFF231B30),
            text = Color(0xFFFDF6FA),
            secondary = Color(0xFFB1A2BE),
            accent = Color(0xFFFF7AA2),
            onAccent = Color(0xFF190B12),
            accentText = Color(0xFFFF98B8),
            capsuleBg = Color(0xFF171221),
            capsuleUnselectedIcon = Color(0xFFC0B1CD),
            selectedTileBg = Color(0xFFFF7AA2),
            selectedTileIcon = Color(0xFF190B12),
            selectedTileLabel = Color(0xFF190B12)
        )
    ),

    BAMBOO_PANDA_NIGHT(
        id = "bamboo_panda_night",
        displayName = "Night Panda",
        subtitle = "Bamboo charcoal & mint glass",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF0A120E),
            card = Color(0xFF121E18),
            highlightCard = Color(0xFF1A3327),
            surfaceVariant = Color(0xFF192921),
            text = Color(0xFFF2FAF5),
            secondary = Color(0xFF8CA89A),
            accent = Color(0xFF34D399),
            onAccent = Color(0xFF062016),
            accentText = Color(0xFF6EE7B7),
            capsuleBg = Color(0xFF111D17),
            capsuleUnselectedIcon = Color(0xFF9EB9AB),
            selectedTileBg = Color(0xFF34D399),
            selectedTileIcon = Color(0xFF062016),
            selectedTileLabel = Color(0xFF062016)
        )
    ),
    SHIBA_SUNSET(
        id = "shiba_sunset",
        displayName = "Shiba Dog",
        subtitle = "Honey cream & happy Shiba gold",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFFFF9F0),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFFFE9C7),
            surfaceVariant = Color(0xFFF6ECDD),
            text = Color(0xFF261A10),
            secondary = Color(0xFF7D6550),
            accent = Color(0xFFEA7C24),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFFC25B0A),
            capsuleBg = Color(0xFF261A10),
            capsuleUnselectedIcon = Color(0xFFD6C2AE),
            selectedTileBg = Color(0xFFEA7C24),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    SWIFT_FOX_EMBER(
        id = "swift_fox_ember",
        displayName = "Swift Fox",
        subtitle = "Obsidian trail & fox ember glow",
        isDark = true,
        palette = AstraPalette(
            isDark = true,
            background = Color(0xFF140D0A),
            card = Color(0xFF211611),
            highlightCard = Color(0xFF382217),
            surfaceVariant = Color(0xFF2D1E17),
            text = Color(0xFFFFF5EE),
            secondary = Color(0xFFB89B8B),
            accent = Color(0xFFFF6D28),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFFFF9159),
            capsuleBg = Color(0xFF1F140F),
            capsuleUnselectedIcon = Color(0xFFC9ADA0),
            selectedTileBg = Color(0xFFFF6D28),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    CLOUD_BUNNY_PASTEL(
        id = "cloud_bunny_pastel",
        displayName = "Cloud Bunny",
        subtitle = "Airy pearl & soft lavender rose",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFFBF6FC),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFF3E2FA),
            surfaceVariant = Color(0xFFF1E7F6),
            text = Color(0xFF251A2E),
            secondary = Color(0xFF7B698A),
            accent = Color(0xFFD96BC6),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFFA83E97),
            capsuleBg = Color(0xFF24182D),
            capsuleUnselectedIcon = Color(0xFFD7C6E3),
            selectedTileBg = Color(0xFFD96BC6),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    POLAR_PENGUIN_FROST(
        id = "polar_penguin_frost",
        displayName = "Polar Penguin",
        subtitle = "Glacial ice glass & arctic blue",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFEDF7FC),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFD2EEFC),
            surfaceVariant = Color(0xFFE0EFF8),
            text = Color(0xFF0E2233),
            secondary = Color(0xFF53708A),
            accent = Color(0xFF0284C7),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFF0369A1),
            capsuleBg = Color(0xFF0E2233),
            capsuleUnselectedIcon = Color(0xFFBBD3E6),
            selectedTileBg = Color(0xFF0284C7),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),
    LUCKY_FROG_GARDEN(
        id = "lucky_frog_garden",
        displayName = "Lucky Frog",
        subtitle = "Fresh leaf glass & botanical green",
        isDark = false,
        palette = AstraPalette(
            isDark = false,
            background = Color(0xFFEEFAF0),
            card = Color(0xFFFFFFFF),
            highlightCard = Color(0xFFD0F3D8),
            surfaceVariant = Color(0xFFE1F3E5),
            text = Color(0xFF102816),
            secondary = Color(0xFF4C7255),
            accent = Color(0xFF16A34A),
            onAccent = Color(0xFFFFFFFF),
            accentText = Color(0xFF15803D),
            capsuleBg = Color(0xFF102816),
            capsuleUnselectedIcon = Color(0xFFB7D6BE),
            selectedTileBg = Color(0xFF16A34A),
            selectedTileIcon = Color(0xFFFFFFFF),
            selectedTileLabel = Color(0xFFFFFFFF)
        )
    ),

    // --- USER-CUSTOMIZABLE THEME ---
    CUSTOM_STUDIO(
        id = "custom_studio",
        displayName = "Custom Studio",
        subtitle = "Your personalized glass theme",
        isDark = true,
        palette = CustomAstraThemeConfig().toPalette()
    );

    val suggestedSticker: AstraMascotSticker?
        get() = when (this) {
            PANDA_BAMBOO, BAMBOO_PANDA_NIGHT, MATCHA_CALM, LUCKY_FROG_GARDEN -> AstraMascotSticker.PANDA
            CALICO_CAT, MIDNIGHT_NEKO, SAKURA_SPRINT -> AstraMascotSticker.CAT
            CLOUD_BUNNY_PASTEL, LAVENDER_PULSE, ULTRAVIOLET -> AstraMascotSticker.BUNNY
            SHIBA_SUNSET, ANGKOR_GOLD, SOLAR_CITRUS -> AstraMascotSticker.SHIBA
            SWIFT_FOX_EMBER, ARCTIC_SKY, MIDNIGHT_CYAN, POLAR_PENGUIN_FROST -> AstraMascotSticker.FOX
            else -> null
        }

    val isCuteNatureTheme: Boolean
        get() = this in setOf(
            PANDA_BAMBOO,
            BAMBOO_PANDA_NIGHT,
            SHIBA_SUNSET,
            SWIFT_FOX_EMBER,
            CALICO_CAT,
            MIDNIGHT_NEKO,
            CLOUD_BUNNY_PASTEL,
            POLAR_PENGUIN_FROST,
            LUCKY_FROG_GARDEN,
            MATCHA_CALM,
            SAKURA_SPRINT
        )

    companion object {
        val curatedEntries: List<AstraThemePreset>
            get() = entries.filter { it != CUSTOM_STUDIO }

        fun fromId(id: String?): AstraThemePreset {
            return entries.firstOrNull { it.id == id } ?: LIME_STUDIO
        }

        fun toggledDarkVariant(current: AstraThemePreset, wantDark: Boolean): AstraThemePreset {
            if (current == CUSTOM_STUDIO) return CUSTOM_STUDIO
            if (current.isDark == wantDark) return current
            return when (current) {
                LIME_STUDIO -> OBSIDIAN_LIME
                OBSIDIAN_LIME -> LIME_STUDIO
                ARCTIC_SKY -> MIDNIGHT_CYAN
                MIDNIGHT_CYAN -> ARCTIC_SKY
                MATCHA_CALM -> KHMER_EMERALD_NIGHT
                KHMER_EMERALD_NIGHT -> MATCHA_CALM
                STOIC_MONO -> ULTRAVIOLET
                ULTRAVIOLET -> STOIC_MONO
                EMBER_CARBON -> SOLAR_CITRUS
                SOLAR_CITRUS -> EMBER_CARBON
                ANGKOR_GOLD -> CYBER_GOLD_OLED
                CYBER_GOLD_OLED -> ANGKOR_GOLD
                VELOCITY_COBALT -> TITANIUM_BLUE
                TITANIUM_BLUE -> VELOCITY_COBALT
                SAKURA_SPRINT -> NEON_MAGENTA
                NEON_MAGENTA -> SAKURA_SPRINT
                LAVENDER_PULSE -> ULTRAVIOLET
                CRIMSON_NITRO -> SAKURA_SPRINT
                PANDA_BAMBOO -> BAMBOO_PANDA_NIGHT
                BAMBOO_PANDA_NIGHT -> PANDA_BAMBOO
                CALICO_CAT -> MIDNIGHT_NEKO
                MIDNIGHT_NEKO -> CALICO_CAT
                SHIBA_SUNSET -> SWIFT_FOX_EMBER
                SWIFT_FOX_EMBER -> SHIBA_SUNSET
                CLOUD_BUNNY_PASTEL -> MIDNIGHT_NEKO
                POLAR_PENGUIN_FROST -> MIDNIGHT_CYAN
                LUCKY_FROG_GARDEN -> KHMER_EMERALD_NIGHT
                CUSTOM_STUDIO -> CUSTOM_STUDIO
            }
        }
    }
}

object AstraAppearancePrefs {
    private const val PREFS_NAME = "astrafit_appearance_prefs"
    private const val KEY_THEME_ID = "selected_theme_preset_id"
    private const val KEY_ONBOARDING_DONE = "first_time_onboarding_done_v1"
    private const val KEY_LANGUAGE_CODE = "selected_app_language_code"
    private const val KEY_CUSTOM_NAME = "custom_theme_name"
    private const val KEY_CUSTOM_ACCENT_HEX = "custom_theme_accent_hex"
    private const val KEY_CUSTOM_IS_DARK = "custom_theme_is_dark"
    private const val KEY_CUSTOM_IS_OLED = "custom_theme_is_oled"
    private const val KEY_CUSTOM_TINTED_GLASS = "custom_theme_tinted_glass"
    private const val KEY_MASCOT_STICKER_ID = "selected_mascot_sticker_id_v3"
    private const val KEY_GLASS_UI_ENABLED = "liquid_glass_ui_enabled_v3"
    private const val KEY_CUSTOM_NICKNAME = "custom_athlete_nickname_v3"

    fun loadTheme(context: Context): AstraThemePreset {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AstraThemePreset.fromId(prefs.getString(KEY_THEME_ID, AstraThemePreset.LIME_STUDIO.id))
    }

    fun saveTheme(context: Context, preset: AstraThemePreset) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME_ID, preset.id).apply()
    }

    fun loadCustomThemeConfig(context: Context): CustomAstraThemeConfig {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return CustomAstraThemeConfig(
            name = prefs.getString(KEY_CUSTOM_NAME, "My Astra Studio").orEmpty().ifBlank { "My Astra Studio" },
            accentHex = prefs.getLong(KEY_CUSTOM_ACCENT_HEX, 0xFF2563EB),
            isDark = prefs.getBoolean(KEY_CUSTOM_IS_DARK, true),
            isPureOled = prefs.getBoolean(KEY_CUSTOM_IS_OLED, false),
            tintedGlass = prefs.getBoolean(KEY_CUSTOM_TINTED_GLASS, true)
        )
    }

    fun saveCustomThemeConfig(context: Context, config: CustomAstraThemeConfig) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_CUSTOM_NAME, config.name.ifBlank { "My Astra Studio" })
            .putLong(KEY_CUSTOM_ACCENT_HEX, config.accentHex)
            .putBoolean(KEY_CUSTOM_IS_DARK, config.isDark)
            .putBoolean(KEY_CUSTOM_IS_OLED, config.isPureOled)
            .putBoolean(KEY_CUSTOM_TINTED_GLASS, config.tintedGlass)
            .apply()
    }

    fun loadLanguage(context: Context): AstraLanguage {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AstraLanguage.fromCode(prefs.getString(KEY_LANGUAGE_CODE, AstraLanguage.ENGLISH.code))
    }

    fun saveLanguage(context: Context, language: AstraLanguage) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE_CODE, language.code).apply()
    }

    fun loadMascotSticker(context: Context): AstraMascotSticker {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AstraMascotSticker.fromId(prefs.getString(KEY_MASCOT_STICKER_ID, AstraMascotSticker.PANDA.id))
    }

    fun saveMascotSticker(context: Context, sticker: AstraMascotSticker) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_MASCOT_STICKER_ID, sticker.id).apply()
    }

    fun loadGlassUiEnabled(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_GLASS_UI_ENABLED, true)
    }

    fun saveGlassUiEnabled(context: Context, enabled: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_GLASS_UI_ENABLED, enabled).apply()
    }

    fun loadCustomNickname(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CUSTOM_NICKNAME, "").orEmpty().trim()
    }

    fun saveCustomNickname(context: Context, nickname: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CUSTOM_NICKNAME, nickname.trim()).apply()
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
val LocalAstraMascot = staticCompositionLocalOf { AstraMascotSticker.PANDA }
val LocalAstraGlassEnabled = staticCompositionLocalOf { true }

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
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineLarge = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontFeatureSettings = "tnum"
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
        lineHeight = 22.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyMedium = TextStyle(
        fontFamily = AstraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        fontFeatureSettings = "tnum"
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
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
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
    customConfig: CustomAstraThemeConfig = CustomAstraThemeConfig(),
    language: AstraLanguage = AstraLanguage.ENGLISH,
    mascotSticker: AstraMascotSticker = AstraMascotSticker.PANDA,
    isGlassUiEnabled: Boolean = true,
    isDark: Boolean = if (preset == AstraThemePreset.CUSTOM_STUDIO) {
        customConfig.isDark
    } else {
        preset.isDark
    },
    content: @Composable () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val raw = if (preset == AstraThemePreset.CUSTOM_STUDIO) {
        customConfig.copy(isDark = isDark).toPalette()
    } else {
        val effectivePreset = if (preset.isDark == isDark) {
            preset
        } else {
            AstraThemePreset.toggledDarkVariant(preset, isDark)
        }
        effectivePreset.palette
    }
    // Crisp 320ms smooth color cross-fade across all 27+ themes & Custom Studio
    val spec = if (reducedMotion) tween<Color>(durationMillis = 150) else tween(durationMillis = 320, easing = FastOutSlowInEasing)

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

    val localizedStrings = stringsForLanguage(language)

    CompositionLocalProvider(
        LocalAstraPalette provides animatedPalette,
        LocalAstraStrings provides localizedStrings,
        LocalAstraMascot provides mascotSticker,
        LocalAstraGlassEnabled provides isGlassUiEnabled
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AstraFitTypography,
            content = content
        )
    }
}
