package com.meyastra.astrafit.ui.theme

import android.content.Context
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

// Bundled local Google Font families for each Animal Style
val FrauncesFontFamily = FontFamily(
    Font(R.font.fraunces, FontWeight.Normal),
    Font(R.font.fraunces, FontWeight.Medium),
    Font(R.font.fraunces, FontWeight.SemiBold),
    Font(R.font.fraunces, FontWeight.Bold)
)

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold)
)

val NunitoFontFamily = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold)
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val BarlowCondensedFontFamily = FontFamily(
    Font(R.font.barlow_condensed, FontWeight.Normal),
    Font(R.font.barlow_condensed, FontWeight.Medium),
    Font(R.font.barlow_condensed, FontWeight.SemiBold),
    Font(R.font.barlow_condensed, FontWeight.Bold)
)

val ArchivoBlackFontFamily = FontFamily(
    Font(R.font.archivo_black, FontWeight.Normal),
    Font(R.font.archivo_black, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

enum class AnimalBannerType {
    BUBBLE,
    BUBBLE_GLASS,
    FLAT,
    HERO
}

enum class AnimalShadowType {
    NONE,
    SOFT_GLOW,
    HARD_OFFSET,
    STICKER_BOTTOM
}

enum class AnimalPageEntranceType {
    FADE_UP_14,        // Panda: fade up 14dp, 600ms
    SLIDE_RIGHT_BLUR,  // Cat: slide from right 36dp + blur-fade, 500ms
    POP_SCALE,         // Bunny: scale 0.85 -> 1.04 -> 1, 550ms
    STEPPED_SNAP,      // Shiba: translateX -24dp -> 0 in 4 steps, 400ms
    FAST_DASH_SKEW,    // Fox: translateX -50dp + skew, 350ms
    TOP_DOWN_REVEAL,   // Koala: clip-path top-down reveal, 700ms
    RISE_TILT,         // Penguin: rise 40dp + 2deg tilt, 600ms
    SLAM_SCALE,        // Tiger: scale 1.18 -> 0.97 -> 1, 400ms
    BOUNCING_DROP,     // Frog: -40 -> +8 -> -4 -> 0, 600ms
    SWIRL_IN           // Piggy: rotate -4deg & scale 0.88 -> normal, 550ms
}

enum class AnimalTapFeedbackType {
    SCALE_97,          // Panda, Cat, Penguin
    SCALE_93,          // Bunny
    PRESS_SHADOW_3,    // Shiba: translate(3dp, 3dp)
    SCALE_96,          // Fox
    SCALE_99,          // Koala
    PRESS_SHADOW_4,    // Tiger: translate(4dp, 4dp)
    DROP_Y_4,          // Frog: translateY(4dp)
    SCALE_94           // Piggy
}

@Immutable
data class GoalCardFill(
    val startColor: Color,
    val endColor: Color = startColor,
    val textColor: Color,
    val trackColor: Color
)

@Immutable
data class AnimalStyleTokens(
    val id: AnimalStyleId,
    val styleName: String,
    val shortName: String,
    val traitLine: String,
    val homeSpeechLine: String,
    val isDark: Boolean,
    val bgColors: List<Color>,
    val bgAngleDegrees: Float,
    val cardColor: Color,
    val cardUsesGlassSheen: Boolean,
    val textColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val onAccentColor: Color,
    val tintColor: Color,
    val cardRadius: Dp,
    val buttonRadius: Dp,
    val iconBoxRadius: Dp,
    val mascotFrameRadius: Dp,
    val borderWidth: Dp,
    val borderColor: Color,
    val shadowType: AnimalShadowType,
    val shadowColor: Color,
    val shadowOffsetX: Dp,
    val shadowOffsetY: Dp,
    val shadowBlurRadius: Dp,
    val headingFont: FontFamily,
    val bodyFont: FontFamily,
    val headingWeight: FontWeight,
    val uppercaseHeadings: Boolean,
    val bannerType: AnimalBannerType,
    val entranceType: AnimalPageEntranceType,
    val tapFeedbackType: AnimalTapFeedbackType,
    val goalFills: List<GoalCardFill>,
    val navPillRadius: Dp,
    val chipTagLabel: String
) {
    fun toAstraPalette(): AstraPalette {
        val surfaceVar = if (isDark) {
            Color(0xFF3A281E)
        } else {
            tintColor.copy(alpha = 0.72f)
        }
        return AstraPalette(
            isDark = isDark,
            background = bgColors.first(),
            card = if (cardUsesGlassSheen) cardColor.copy(alpha = 0.86f) else cardColor,
            highlightCard = tintColor,
            surfaceVariant = surfaceVar,
            text = textColor,
            secondary = secondaryColor,
            accent = accentColor,
            onAccent = onAccentColor,
            accentText = accentColor,
            capsuleBg = if (isDark) Color(0xFF2B1D16) else Color(0xFF1C1824),
            capsuleUnselectedIcon = if (isDark) Color(0xFFC9A58F) else Color(0xFFA098AD),
            selectedTileBg = accentColor,
            selectedTileIcon = onAccentColor,
            selectedTileLabel = onAccentColor
        )
    }

    fun toTypography(): Typography {
        return Typography(
            displayLarge = TextStyle(
                fontFamily = headingFont,
                fontWeight = headingWeight,
                fontSize = 34.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.5).sp,
                fontFeatureSettings = "tnum"
            ),
            headlineLarge = TextStyle(
                fontFamily = headingFont,
                fontWeight = headingWeight,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.3).sp
            ),
            headlineMedium = TextStyle(
                fontFamily = headingFont,
                fontWeight = headingWeight,
                fontSize = 20.sp,
                lineHeight = 26.sp
            ),
            titleLarge = TextStyle(
                fontFamily = headingFont,
                fontWeight = headingWeight,
                fontSize = 18.sp,
                lineHeight = 24.sp
            ),
            titleMedium = TextStyle(
                fontFamily = headingFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 21.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = bodyFont,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontFeatureSettings = "tnum"
            ),
            bodyMedium = TextStyle(
                fontFamily = bodyFont,
                fontWeight = FontWeight.Normal,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                fontFeatureSettings = "tnum"
            ),
            labelLarge = TextStyle(
                fontFamily = bodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                fontFeatureSettings = "tnum"
            ),
            labelMedium = TextStyle(
                fontFamily = bodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontFeatureSettings = "tnum"
            ),
            labelSmall = TextStyle(
                fontFamily = bodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.6.sp
            )
        )
    }

    /**
     * Deliverable #1: Export this animal's complete design tokens as clean CSS custom properties.
     */
    fun exportCssVariables(): String {
        fun Color.toCssHex(): String {
            val r = (red * 255).toInt().coerceIn(0, 255)
            val g = (green * 255).toInt().coerceIn(0, 255)
            val b = (blue * 255).toInt().coerceIn(0, 255)
            return if (alpha < 0.99f) {
                "rgba($r, $g, $b, ${"%.2f".format(alpha)})"
            } else {
                String.format("#%02X%02X%02X", r, g, b)
            }
        }
        return buildString {
            appendLine("/* AstraFit Animal Style: ${id.displayName} — $styleName */")
            appendLine(":root[data-animal=\"${id.id}\"] {")
            appendLine("  --af-bg: ${bgColors.first().toCssHex()};")
            appendLine("  --af-card: ${cardColor.toCssHex()};")
            appendLine("  --af-text: ${textColor.toCssHex()};")
            appendLine("  --af-sub: ${secondaryColor.toCssHex()};")
            appendLine("  --af-accent: ${accentColor.toCssHex()};")
            appendLine("  --af-tint: ${tintColor.toCssHex()};")
            appendLine("  --af-radius-card: ${cardRadius.value.toInt()}px;")
            appendLine("  --af-radius-btn: ${buttonRadius.value.toInt()}px;")
            appendLine("  --af-border: ${borderWidth.value}px solid ${borderColor.toCssHex()};")
            appendLine("  --af-banner: ${bannerType.name.lowercase()};")
            appendLine("  --af-entrance: ${entranceType.name.lowercase()};")
            appendLine("}")
        }
    }
}

enum class AnimalStyleId(
    val id: String,
    val displayName: String,
    val styleTitle: String
) {
    PANDA("panda", "Panda", "Zen Mint"),
    CAT("cat", "Calico Cat", "Lavender Glass"),
    BUNNY("bunny", "Cloud Bunny", "Pillow Cloud"),
    SHIBA("shiba", "Happy Shiba", "Paper Pop"),
    FOX("fox", "Swift Fox", "Ember Dark"),
    KOALA("koala", "Sleepy Koala", "Slate Mono"),
    PENGUIN("penguin", "Polar Penguin", "Ice Gradient"),
    TIGER("tiger", "Little Tiger", "Bold Stripe"),
    FROG("frog", "Lucky Frog", "Fresh Sticker"),
    PIGGY("piggy", "Rosy Piggy", "Candy Pop");

    val tokens: AnimalStyleTokens
        get() = when (this) {
            PANDA -> AnimalStyleTokens(
                id = PANDA,
                styleName = "Zen Mint",
                shortName = "Panda",
                traitLine = "Calm editorial mint with crisp ink lines and serene sway motion.",
                homeSpeechLine = "Bamboo break? Let us walk it out today!",
                isDark = false,
                bgColors = listOf(Color(0xFFEEF5EE), Color(0xFFEEF5EE)),
                bgAngleDegrees = 180f,
                cardColor = Color(0xFFFFFFFF),
                cardUsesGlassSheen = false,
                textColor = Color(0xFF1D1630),
                secondaryColor = Color(0xFF545A58),
                accentColor = Color(0xFF2F9E6B),
                onAccentColor = Color(0xFFFFFFFF),
                tintColor = Color(0xFFD8F0E0),
                cardRadius = 22.dp,
                buttonRadius = 26.dp,
                iconBoxRadius = 16.dp,
                mascotFrameRadius = 18.dp,
                borderWidth = 1.dp,
                borderColor = Color(0xFF2A2233).copy(alpha = 0.14f),
                shadowType = AnimalShadowType.SOFT_GLOW,
                shadowColor = Color(0xFF2F9E6B).copy(alpha = 0.08f),
                shadowOffsetX = 0.dp,
                shadowOffsetY = 4.dp,
                shadowBlurRadius = 14.dp,
                headingFont = FrauncesFontFamily,
                bodyFont = OutfitFontFamily,
                headingWeight = FontWeight.SemiBold,
                uppercaseHeadings = false,
                bannerType = AnimalBannerType.BUBBLE,
                entranceType = AnimalPageEntranceType.FADE_UP_14,
                tapFeedbackType = AnimalTapFeedbackType.SCALE_97,
                goalFills = listOf(
                    GoalCardFill(Color(0xFFD8F0E0), textColor = Color(0xFF1D1630), trackColor = Color(0xFF2F9E6B).copy(alpha = 0.18f)),
                    GoalCardFill(Color(0xFFFFFFFF), textColor = Color(0xFF1D1630), trackColor = Color(0xFF2F9E6B).copy(alpha = 0.18f)),
                    GoalCardFill(Color(0xFFFFFFFF), textColor = Color(0xFF1D1630), trackColor = Color(0xFF2F9E6B).copy(alpha = 0.18f)),
                    GoalCardFill(Color(0xFFD8F0E0), textColor = Color(0xFF1D1630), trackColor = Color(0xFF2F9E6B).copy(alpha = 0.18f))
                ),
                navPillRadius = 30.dp,
                chipTagLabel = "Zen Serif"
            )

            CAT -> AnimalStyleTokens(
                id = CAT,
                styleName = "Lavender Glass",
                shortName = "Cat",
                traitLine = "Translucent violet frosted glass with springy sliding indicator.",
                homeSpeechLine = "Zoom zoom! Ready for a sprint?",
                isDark = false,
                bgColors = listOf(Color(0xFFE4D6FF), Color(0xFFFDE1EE), Color(0xFFDBE6FF)),
                bgAngleDegrees = 160f,
                cardColor = Color(0xFFFFFFFF).copy(alpha = 0.62f),
                cardUsesGlassSheen = true,
                textColor = Color(0xFF1F1638),
                secondaryColor = Color(0xFF5C4E7A),
                accentColor = Color(0xFF7C3AED),
                onAccentColor = Color(0xFFFFFFFF),
                tintColor = Color(0xFFFDE0D8),
                cardRadius = 28.dp,
                buttonRadius = 22.dp,
                iconBoxRadius = 50.dp,
                mascotFrameRadius = 28.dp,
                borderWidth = 1.dp,
                borderColor = Color(0xFFFFFFFF).copy(alpha = 0.78f),
                shadowType = AnimalShadowType.SOFT_GLOW,
                shadowColor = Color(0xFF7C3AED).copy(alpha = 0.16f),
                shadowOffsetX = 0.dp,
                shadowOffsetY = 8.dp,
                shadowBlurRadius = 24.dp,
                headingFont = OutfitFontFamily,
                bodyFont = OutfitFontFamily,
                headingWeight = FontWeight.Bold,
                uppercaseHeadings = false,
                bannerType = AnimalBannerType.BUBBLE_GLASS,
                entranceType = AnimalPageEntranceType.SLIDE_RIGHT_BLUR,
                tapFeedbackType = AnimalTapFeedbackType.SCALE_97,
                goalFills = listOf(
                    GoalCardFill(Color(0xFF7C3AED).copy(alpha = 0.15f), textColor = Color(0xFF1F1638), trackColor = Color(0xFF7C3AED).copy(alpha = 0.22f)),
                    GoalCardFill(Color(0xFFF0883E).copy(alpha = 0.16f), textColor = Color(0xFF1F1638), trackColor = Color(0xFFF0883E).copy(alpha = 0.24f)),
                    GoalCardFill(Color(0xFF3A86FF).copy(alpha = 0.15f), textColor = Color(0xFF1F1638), trackColor = Color(0xFF3A86FF).copy(alpha = 0.22f)),
                    GoalCardFill(Color(0xFFE0507A).copy(alpha = 0.15f), textColor = Color(0xFF1F1638), trackColor = Color(0xFFE0507A).copy(alpha = 0.22f))
                ),
                navPillRadius = 32.dp,
                chipTagLabel = "Glass UI"
            )

            BUNNY -> AnimalStyleTokens(
                id = BUNNY,
                styleName = "Pillow Cloud",
                shortName = "Bunny",
                traitLine = "Ultra-soft 44px pillow cards with buoyant floating orb navigation.",
                homeSpeechLine = "Hop, hop! Easy pace, big smile.",
                isDark = false,
                bgColors = listOf(Color(0xFFF2EBFF), Color(0xFFF2EBFF)),
                bgAngleDegrees = 180f,
                cardColor = Color(0xFFFFFFFF),
                cardUsesGlassSheen = false,
                textColor = Color(0xFF211738),
                secondaryColor = Color(0xFF665A85),
                accentColor = Color(0xFF9061F9),
                onAccentColor = Color(0xFFFFFFFF),
                tintColor = Color(0xFFE6DCF5),
                cardRadius = 36.dp,
                buttonRadius = 36.dp,
                iconBoxRadius = 50.dp,
                mascotFrameRadius = 32.dp,
                borderWidth = 0.dp,
                borderColor = Color.Transparent,
                shadowType = AnimalShadowType.SOFT_GLOW,
                shadowColor = Color(0xFF9061F9).copy(alpha = 0.20f),
                shadowOffsetX = 0.dp,
                shadowOffsetY = 12.dp,
                shadowBlurRadius = 26.dp,
                headingFont = NunitoFontFamily,
                bodyFont = NunitoFontFamily,
                headingWeight = FontWeight.Bold,
                uppercaseHeadings = false,
                bannerType = AnimalBannerType.BUBBLE,
                entranceType = AnimalPageEntranceType.POP_SCALE,
                tapFeedbackType = AnimalTapFeedbackType.SCALE_93,
                goalFills = listOf(
                    GoalCardFill(Color(0xFFE3D8FA), textColor = Color(0xFF211738), trackColor = Color(0xFF9061F9).copy(alpha = 0.22f)),
                    GoalCardFill(Color(0xFFFFE0EA), textColor = Color(0xFF211738), trackColor = Color(0xFF9061F9).copy(alpha = 0.22f)),
                    GoalCardFill(Color(0xFFD9EFFF), textColor = Color(0xFF211738), trackColor = Color(0xFF9061F9).copy(alpha = 0.22f)),
                    GoalCardFill(Color(0xFFFFF1C9), textColor = Color(0xFF211738), trackColor = Color(0xFF9061F9).copy(alpha = 0.22f))
                ),
                navPillRadius = 34.dp,
                chipTagLabel = "Pillow Soft"
            )

            SHIBA -> AnimalStyleTokens(
                id = SHIBA,
                styleName = "Paper Pop",
                shortName = "Shiba",
                traitLine = "Tactile neo-brutalist paper cards that press physically into hard ink shadows.",
                homeSpeechLine = "Woof! Daily streak, let us keep it up!",
                isDark = false,
                bgColors = listOf(Color(0xFFFFF4DF), Color(0xFFFFF4DF)),
                bgAngleDegrees = 180f,
                cardColor = Color(0xFFFFFDF8),
                cardUsesGlassSheen = false,
                textColor = Color(0xFF1D1630),
                secondaryColor = Color(0xFF5D4C3D),
                accentColor = Color(0xFFE07B1A),
                onAccentColor = Color(0xFFFFFFFF),
                tintColor = Color(0xFFFDEBD0),
                cardRadius = 18.dp,
                buttonRadius = 14.dp,
                iconBoxRadius = 12.dp,
                mascotFrameRadius = 16.dp,
                borderWidth = 1.5.dp,
                borderColor = Color(0xFF2B2118).copy(alpha = 0.72f),
                shadowType = AnimalShadowType.HARD_OFFSET,
                shadowColor = Color(0xFF2B2118).copy(alpha = 0.22f),
                shadowOffsetX = 2.dp,
                shadowOffsetY = 3.dp,
                shadowBlurRadius = 0.dp,
                headingFont = SpaceGroteskFontFamily,
                bodyFont = OutfitFontFamily,
                headingWeight = FontWeight.Bold,
                uppercaseHeadings = false,
                bannerType = AnimalBannerType.FLAT,
                entranceType = AnimalPageEntranceType.STEPPED_SNAP,
                tapFeedbackType = AnimalTapFeedbackType.PRESS_SHADOW_3,
                goalFills = listOf(
                    GoalCardFill(Color(0xFFFFD9A0), textColor = Color(0xFF1D1630), trackColor = Color(0xFF2B2118).copy(alpha = 0.16f)),
                    GoalCardFill(Color(0xFFFFBF9B), textColor = Color(0xFF1D1630), trackColor = Color(0xFF2B2118).copy(alpha = 0.16f)),
                    GoalCardFill(Color(0xFFFFE9B0), textColor = Color(0xFF1D1630), trackColor = Color(0xFF2B2118).copy(alpha = 0.16f)),
                    GoalCardFill(Color(0xFFF6D3A2), textColor = Color(0xFF1D1630), trackColor = Color(0xFF2B2118).copy(alpha = 0.16f))
                ),
                navPillRadius = 20.dp,
                chipTagLabel = "Paper Ink"
            )

            FOX -> AnimalStyleTokens(
                id = FOX,
                styleName = "Ember Dark",
                shortName = "Fox",
                traitLine = "High-velocity ember night mode with glowing neon dock and dash entrances.",
                homeSpeechLine = "Quick as a fox. Intervals time!",
                isDark = true,
                bgColors = listOf(Color(0xFF2A1A12), Color(0xFF150E0B)),
                bgAngleDegrees = 180f,
                cardColor = Color(0xFF2B1D16),
                cardUsesGlassSheen = false,
                textColor = Color(0xFFFFF1E6),
                secondaryColor = Color(0xFFC9A58F),
                accentColor = Color(0xFFE8590C),
                onAccentColor = Color(0xFFFFFFFF),
                tintColor = Color(0xFF3D2A1E),
                cardRadius = 18.dp,
                buttonRadius = 14.dp,
                iconBoxRadius = 14.dp,
                mascotFrameRadius = 20.dp,
                borderWidth = 1.dp,
                borderColor = Color(0xFFE8590C).copy(alpha = 0.42f),
                shadowType = AnimalShadowType.SOFT_GLOW,
                shadowColor = Color(0xFFE8590C).copy(alpha = 0.20f),
                shadowOffsetX = 0.dp,
                shadowOffsetY = 0.dp,
                shadowBlurRadius = 22.dp,
                headingFont = BarlowCondensedFontFamily,
                bodyFont = OutfitFontFamily,
                headingWeight = FontWeight.SemiBold,
                uppercaseHeadings = true,
                bannerType = AnimalBannerType.HERO,
                entranceType = AnimalPageEntranceType.FAST_DASH_SKEW,
                tapFeedbackType = AnimalTapFeedbackType.SCALE_96,
                goalFills = listOf(
                    GoalCardFill(Color(0xFFE8590C), Color(0xFFFF9F43), Color(0xFFFFFFFF), Color(0xFFFFFFFF).copy(alpha = 0.28f)),
                    GoalCardFill(Color(0xFFC2410C), Color(0xFFF97316), Color(0xFFFFFFFF), Color(0xFFFFFFFF).copy(alpha = 0.28f)),
                    GoalCardFill(Color(0xFF9A3412), Color(0xFFEA580C), Color(0xFFFFFFFF), Color(0xFFFFFFFF).copy(alpha = 0.28f)),
                    GoalCardFill(Color(0xFFB45309), Color(0xFFF59E0B), Color(0xFFFFFFFF), Color(0xFFFFFFFF).copy(alpha = 0.28f))
                ),
                navPillRadius = 22.dp,
                chipTagLabel = "Ember Night"
            )

            KOALA -> AnimalStyleTokens(
                id = KOALA,
                styleName = "Slate Mono",
                shortName = "Koala",
                traitLine = "Minimalist Swiss-monospace precision with hairline borders and [ TAB ] brackets.",
                homeSpeechLine = "Slow and steady up the trail.",
                isDark = false,
                bgColors = listOf(Color(0xFFEDF0F5), Color(0xFFEDF0F5)),
                bgAngleDegrees = 180f,
                cardColor = Color(0xFFFFFFFF),
                cardUsesGlassSheen = false,
                textColor = Color(0xFF1A2233),
                secondaryColor = Color(0xFF56627A),
                accentColor = Color(0xFF4C6FBF),
                onAccentColor = Color(0xFFFFFFFF),
                tintColor = Color(0xFFDFE6EF),
                cardRadius = 16.dp,
                buttonRadius = 14.dp,
                iconBoxRadius = 12.dp,
                mascotFrameRadius = 14.dp,
                borderWidth = 1.dp,
                borderColor = Color(0xFFD3DAE5),
                shadowType = AnimalShadowType.NONE,
                shadowColor = Color.Transparent,
                shadowOffsetX = 0.dp,
                shadowOffsetY = 0.dp,
                shadowBlurRadius = 0.dp,
                headingFont = JetBrainsMonoFontFamily,
                bodyFont = OutfitFontFamily,
                headingWeight = FontWeight.Bold,
                uppercaseHeadings = false,
                bannerType = AnimalBannerType.FLAT,
                entranceType = AnimalPageEntranceType.TOP_DOWN_REVEAL,
                tapFeedbackType = AnimalTapFeedbackType.SCALE_99,
                goalFills = listOf(
                    GoalCardFill(Color(0xFFDDE5F1), textColor = Color(0xFF1A2233), trackColor = Color(0xFF4C6FBF).copy(alpha = 0.20f)),
                    GoalCardFill(Color(0xFFEEF2F8), textColor = Color(0xFF1A2233), trackColor = Color(0xFF4C6FBF).copy(alpha = 0.20f)),
                    GoalCardFill(Color(0xFFDDE5F1), textColor = Color(0xFF1A2233), trackColor = Color(0xFF4C6FBF).copy(alpha = 0.20f)),
                    GoalCardFill(Color(0xFFEEF2F8), textColor = Color(0xFF1A2233), trackColor = Color(0xFF4C6FBF).copy(alpha = 0.20f))
                ),
                navPillRadius = 18.dp,
                chipTagLabel = "Mono Spec"
            )

            PENGUIN -> AnimalStyleTokens(
                id = PENGUIN,
                styleName = "Ice Gradient",
                shortName = "Penguin",
                traitLine = "Glacial frost surfaces with elastic flex-expanding active pill navigation.",
                homeSpeechLine = "Brrr! A cold ride is a fun ride.",
                isDark = false,
                bgColors = listOf(Color(0xFFD6EFFF), Color(0xFFF5FBFF)),
                bgAngleDegrees = 180f,
                cardColor = Color(0xFFFFFFFF).copy(alpha = 0.84f),
                cardUsesGlassSheen = true,
                textColor = Color(0xFF0F2537),
                secondaryColor = Color(0xFF486882),
                accentColor = Color(0xFF0B84C6),
                onAccentColor = Color(0xFFFFFFFF),
                tintColor = Color(0xFFD6EAF8),
                cardRadius = 26.dp,
                buttonRadius = 22.dp,
                iconBoxRadius = 50.dp,
                mascotFrameRadius = 26.dp,
                borderWidth = 1.dp,
                borderColor = Color(0xFFFFFFFF),
                shadowType = AnimalShadowType.SOFT_GLOW,
                shadowColor = Color(0xFF0B84C6).copy(alpha = 0.14f),
                shadowOffsetX = 0.dp,
                shadowOffsetY = 8.dp,
                shadowBlurRadius = 24.dp,
                headingFont = SpaceGroteskFontFamily,
                bodyFont = SpaceGroteskFontFamily,
                headingWeight = FontWeight.Bold,
                uppercaseHeadings = false,
                bannerType = AnimalBannerType.HERO,
                entranceType = AnimalPageEntranceType.RISE_TILT,
                tapFeedbackType = AnimalTapFeedbackType.SCALE_97,
                goalFills = listOf(
                    GoalCardFill(Color(0xFF0B84C6), Color(0xFF5EC8F2), Color(0xFFFFFFFF), Color(0xFFFFFFFF).copy(alpha = 0.28f)),
                    GoalCardFill(Color(0xFF1D4ED8), Color(0xFF60A5FA), Color(0xFFFFFFFF), Color(0xFFFFFFFF).copy(alpha = 0.28f)),
                    GoalCardFill(Color(0xFF0E7490), Color(0xFF22D3EE), Color(0xFFFFFFFF), Color(0xFFFFFFFF).copy(alpha = 0.28f)),
                    GoalCardFill(Color(0xFF312E81), Color(0xFF818CF8), Color(0xFFFFFFFF), Color(0xFFFFFFFF).copy(alpha = 0.28f))
                ),
                navPillRadius = 32.dp,
                chipTagLabel = "Ice Frost"
            )

            TIGER -> AnimalStyleTokens(
                id = TIGER,
                styleName = "Bold Stripe",
                shortName = "Tiger",
                traitLine = "Heavyweight poster typography, 3px dark borders, and slanted racing nav bar.",
                homeSpeechLine = "Roar! Time to lift something heavy.",
                isDark = false,
                bgColors = listOf(Color(0xFFFFF2BF), Color(0xFFFFF2BF)),
                bgAngleDegrees = 180f,
                cardColor = Color(0xFFFFFFFF),
                cardUsesGlassSheen = false,
                textColor = Color(0xFF1C1408),
                secondaryColor = Color(0xFF5E4A24),
                accentColor = Color(0xFFD98200),
                onAccentColor = Color(0xFF1C1408),
                tintColor = Color(0xFFFFF0C2),
                cardRadius = 16.dp,
                buttonRadius = 14.dp,
                iconBoxRadius = 12.dp,
                mascotFrameRadius = 14.dp,
                borderWidth = 1.5.dp,
                borderColor = Color(0xFF1C1408).copy(alpha = 0.85f),
                shadowType = AnimalShadowType.HARD_OFFSET,
                shadowColor = Color(0xFF1C1408).copy(alpha = 0.22f),
                shadowOffsetX = 2.dp,
                shadowOffsetY = 3.dp,
                shadowBlurRadius = 0.dp,
                headingFont = SpaceGroteskFontFamily,
                bodyFont = OutfitFontFamily,
                headingWeight = FontWeight.ExtraBold,
                uppercaseHeadings = false,
                bannerType = AnimalBannerType.FLAT,
                entranceType = AnimalPageEntranceType.SLAM_SCALE,
                tapFeedbackType = AnimalTapFeedbackType.PRESS_SHADOW_4,
                goalFills = listOf(
                    GoalCardFill(Color(0xFFFFD166), textColor = Color(0xFF1C1408), trackColor = Color(0xFF1C1408).copy(alpha = 0.16f)),
                    GoalCardFill(Color(0xFFFFFFFF), textColor = Color(0xFF1C1408), trackColor = Color(0xFF1C1408).copy(alpha = 0.16f)),
                    GoalCardFill(Color(0xFFFFE29A), textColor = Color(0xFF1C1408), trackColor = Color(0xFF1C1408).copy(alpha = 0.16f)),
                    GoalCardFill(Color(0xFFFFFFFF), textColor = Color(0xFF1C1408), trackColor = Color(0xFF1C1408).copy(alpha = 0.16f))
                ),
                navPillRadius = 18.dp,
                chipTagLabel = "Bold Stripe"
            )

            FROG -> AnimalStyleTokens(
                id = FROG,
                styleName = "Fresh Sticker",
                shortName = "Frog",
                traitLine = "Crisp botanical green cards with subtle tactile rim and bright metric rings.",
                homeSpeechLine = "Ribbit! Jump into your workout.",
                isDark = false,
                bgColors = listOf(Color(0xFFE8F8E2), Color(0xFFF3FBF0)),
                bgAngleDegrees = 180f,
                cardColor = Color(0xFFFFFFFF),
                cardUsesGlassSheen = false,
                textColor = Color(0xFF16321C),
                secondaryColor = Color(0xFF426A49),
                accentColor = Color(0xFF2E9E44),
                onAccentColor = Color(0xFFFFFFFF),
                tintColor = Color(0xFFDFF5DC),
                cardRadius = 24.dp,
                buttonRadius = 24.dp,
                iconBoxRadius = 16.dp,
                mascotFrameRadius = 20.dp,
                borderWidth = 1.5.dp,
                borderColor = Color(0xFF2E9E44).copy(alpha = 0.55f),
                shadowType = AnimalShadowType.STICKER_BOTTOM,
                shadowColor = Color(0xFF2E9E44).copy(alpha = 0.28f),
                shadowOffsetX = 0.dp,
                shadowOffsetY = 3.dp,
                shadowBlurRadius = 0.dp,
                headingFont = NunitoFontFamily,
                bodyFont = OutfitFontFamily,
                headingWeight = FontWeight.Bold,
                uppercaseHeadings = false,
                bannerType = AnimalBannerType.BUBBLE,
                entranceType = AnimalPageEntranceType.BOUNCING_DROP,
                tapFeedbackType = AnimalTapFeedbackType.DROP_Y_4,
                goalFills = listOf(
                    GoalCardFill(Color(0xFFB8EBB0), textColor = Color(0xFF16321C), trackColor = Color(0xFF2E9E44).copy(alpha = 0.22f)),
                    GoalCardFill(Color(0xFFFFE6A0), textColor = Color(0xFF16321C), trackColor = Color(0xFF2E9E44).copy(alpha = 0.22f)),
                    GoalCardFill(Color(0xFFBFE9FF), textColor = Color(0xFF16321C), trackColor = Color(0xFF2E9E44).copy(alpha = 0.22f)),
                    GoalCardFill(Color(0xFFFFC9D9), textColor = Color(0xFF16321C), trackColor = Color(0xFF2E9E44).copy(alpha = 0.22f))
                ),
                navPillRadius = 30.dp,
                chipTagLabel = "Fresh Leaf"
            )

            PIGGY -> AnimalStyleTokens(
                id = PIGGY,
                styleName = "Candy Pop",
                shortName = "Piggy",
                traitLine = "Rosy pastel gradients with smooth ergonomic 1-tap gradient pill navigation.",
                homeSpeechLine = "Oink! Gentle walk and happy steps.",
                isDark = false,
                bgColors = listOf(Color(0xFFFFDCEB), Color(0xFFFFF5F9)),
                bgAngleDegrees = 180f,
                cardColor = Color(0xFFFFFFFF),
                cardUsesGlassSheen = false,
                textColor = Color(0xFF331424),
                secondaryColor = Color(0xFF7B4A62),
                accentColor = Color(0xFFD6336C),
                onAccentColor = Color(0xFFFFFFFF),
                tintColor = Color(0xFFFDE3EA),
                cardRadius = 26.dp,
                buttonRadius = 26.dp,
                iconBoxRadius = 16.dp,
                mascotFrameRadius = 20.dp,
                borderWidth = 1.dp,
                borderColor = Color(0xFFD6336C).copy(alpha = 0.14f),
                shadowType = AnimalShadowType.SOFT_GLOW,
                shadowColor = Color(0xFFD6336C).copy(alpha = 0.12f),
                shadowOffsetX = 0.dp,
                shadowOffsetY = 6.dp,
                shadowBlurRadius = 18.dp,
                headingFont = NunitoFontFamily,
                bodyFont = OutfitFontFamily,
                headingWeight = FontWeight.Bold,
                uppercaseHeadings = false,
                bannerType = AnimalBannerType.BUBBLE,
                entranceType = AnimalPageEntranceType.SWIRL_IN,
                tapFeedbackType = AnimalTapFeedbackType.SCALE_94,
                goalFills = listOf(
                    GoalCardFill(Color(0xFFFFB3CC), Color(0xFFFFD6E6), Color(0xFF331424), Color(0xFFD6336C).copy(alpha = 0.20f)),
                    GoalCardFill(Color(0xFFFFC8A8), Color(0xFFFFE1CF), Color(0xFF331424), Color(0xFFD6336C).copy(alpha = 0.20f)),
                    GoalCardFill(Color(0xFFE6C3FF), Color(0xFFF3E2FF), Color(0xFF331424), Color(0xFFD6336C).copy(alpha = 0.20f)),
                    GoalCardFill(Color(0xFFFFD0E8), Color(0xFFFFE9F4), Color(0xFF331424), Color(0xFFD6336C).copy(alpha = 0.20f))
                ),
                navPillRadius = 30.dp,
                chipTagLabel = "Candy Rose"
            )
        }

    companion object {
        fun fromId(id: String?): AnimalStyleId {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: PANDA
        }

        fun fromLegacyMascot(sticker: AstraMascotSticker): AnimalStyleId {
            return when (sticker) {
                AstraMascotSticker.PANDA -> PANDA
                AstraMascotSticker.CAT -> CAT
                AstraMascotSticker.BUNNY -> BUNNY
                AstraMascotSticker.SHIBA -> SHIBA
                AstraMascotSticker.FOX -> FOX
                AstraMascotSticker.NONE -> KOALA
            }
        }
    }
}

object AnimalStylePrefs {
    private const val PREFS_NAME = "astrafit_appearance_prefs"
    private const val KEY_ANIMAL_STYLE_ID = "selected_animal_style_id_v305"
    private const val KEY_ANIMAL_STYLE_MODE_ACTIVE = "animal_style_mode_active_v305"

    fun loadAnimalStyle(context: Context): AnimalStyleId {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = prefs.getString(KEY_ANIMAL_STYLE_ID, null)
        return if (stored != null) {
            AnimalStyleId.fromId(stored)
        } else {
            AnimalStyleId.fromLegacyMascot(AstraAppearancePrefs.loadMascotSticker(context))
        }
    }

    fun saveAnimalStyle(context: Context, animal: AnimalStyleId) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_ANIMAL_STYLE_ID, animal.id)
            .putBoolean(KEY_ANIMAL_STYLE_MODE_ACTIVE, true)
            .apply()
    }

    fun isAnimalStyleActive(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ANIMAL_STYLE_MODE_ACTIVE, true)
    }

    fun setAnimalStyleActive(context: Context, active: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ANIMAL_STYLE_MODE_ACTIVE, active).apply()
    }
}

val LocalAnimalStyle = staticCompositionLocalOf { AnimalStyleId.PANDA.tokens }
val LocalAnimalReplayTrigger = staticCompositionLocalOf { 0 }
