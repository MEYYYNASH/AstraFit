package com.meyastra.astrafit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.AnimalStyleId
import com.meyastra.astrafit.ui.theme.AnimalStyleTokens
import com.meyastra.astrafit.ui.theme.JetBrainsMonoFontFamily
import com.meyastra.astrafit.ui.theme.LocalAnimalStyle

private enum class NavIndicatorVariant {
    TINTED_CAPSULE_WITH_DOT,
    SOLID_ACCENT_CAPSULE,
    CANDY_GRADIENT_CAPSULE,
    TOP_BAR_WITH_WASH,
    OUTLINED_TINT_CAPSULE
}

private data class NavSurfaceSpec(
    val containerBg: Color,
    val containerBorder: Color,
    val borderWidth: Dp,
    val cornerRadius: Dp,
    val shadowElevation: Dp,
    val shadowTint: Color,
    val inactiveIconTint: Color,
    val activeIconTint: Color,
    val showMicroLabels: Boolean,
    val labelFont: FontFamily,
    val indicatorVariant: NavIndicatorVariant
)

private fun navSpecFor(tokens: AnimalStyleTokens): NavSurfaceSpec = when (tokens.id) {
    AnimalStyleId.PANDA -> NavSurfaceSpec(
        containerBg = Color.White,
        containerBorder = Color(0xFF2A2233).copy(alpha = 0.85f),
        borderWidth = 1.25.dp,
        cornerRadius = 30.dp,
        shadowElevation = 4.dp,
        shadowTint = Color(0x181D1630),
        inactiveIconTint = Color(0xFF1D1630).copy(alpha = 0.48f),
        activeIconTint = tokens.accentColor,
        showMicroLabels = false,
        labelFont = tokens.bodyFont,
        indicatorVariant = NavIndicatorVariant.TINTED_CAPSULE_WITH_DOT
    )
    AnimalStyleId.CAT -> NavSurfaceSpec(
        containerBg = Color.White.copy(alpha = 0.72f),
        containerBorder = Color.White.copy(alpha = 0.92f),
        borderWidth = 1.2.dp,
        cornerRadius = 30.dp,
        shadowElevation = 10.dp,
        shadowTint = tokens.accentColor.copy(alpha = 0.22f),
        inactiveIconTint = tokens.textColor.copy(alpha = 0.56f),
        activeIconTint = tokens.accentColor,
        showMicroLabels = false,
        labelFont = tokens.bodyFont,
        indicatorVariant = NavIndicatorVariant.TINTED_CAPSULE_WITH_DOT
    )
    AnimalStyleId.BUNNY -> NavSurfaceSpec(
        containerBg = Color.White,
        containerBorder = tokens.accentColor.copy(alpha = 0.16f),
        borderWidth = 1.dp,
        cornerRadius = 30.dp,
        shadowElevation = 10.dp,
        shadowTint = tokens.accentColor.copy(alpha = 0.20f),
        inactiveIconTint = tokens.secondaryColor,
        activeIconTint = Color.White,
        showMicroLabels = false,
        labelFont = tokens.bodyFont,
        indicatorVariant = NavIndicatorVariant.SOLID_ACCENT_CAPSULE
    )
    AnimalStyleId.SHIBA -> NavSurfaceSpec(
        containerBg = Color(0xFFFFFDF8),
        containerBorder = Color(0xFF2B2118).copy(alpha = 0.72f),
        borderWidth = 1.25.dp,
        cornerRadius = 22.dp,
        shadowElevation = 4.dp,
        shadowTint = Color(0x1F2B2118),
        inactiveIconTint = Color(0xFF5A4B3E),
        activeIconTint = tokens.accentColor,
        showMicroLabels = true,
        labelFont = tokens.bodyFont,
        indicatorVariant = NavIndicatorVariant.OUTLINED_TINT_CAPSULE
    )
    AnimalStyleId.FOX -> NavSurfaceSpec(
        containerBg = Color(0xFF231711),
        containerBorder = tokens.accentColor.copy(alpha = 0.36f),
        borderWidth = 1.dp,
        cornerRadius = 24.dp,
        shadowElevation = 12.dp,
        shadowTint = tokens.accentColor.copy(alpha = 0.28f),
        inactiveIconTint = Color(0xFFC9A58F),
        activeIconTint = tokens.accentColor,
        showMicroLabels = true,
        labelFont = tokens.bodyFont,
        indicatorVariant = NavIndicatorVariant.TOP_BAR_WITH_WASH
    )
    AnimalStyleId.KOALA -> NavSurfaceSpec(
        containerBg = Color.White,
        containerBorder = Color(0xFFCBD5E1),
        borderWidth = 1.dp,
        cornerRadius = 20.dp,
        shadowElevation = 3.dp,
        shadowTint = Color(0x142A3342),
        inactiveIconTint = tokens.secondaryColor,
        activeIconTint = tokens.accentColor,
        showMicroLabels = true,
        labelFont = JetBrainsMonoFontFamily,
        indicatorVariant = NavIndicatorVariant.OUTLINED_TINT_CAPSULE
    )
    AnimalStyleId.PENGUIN -> NavSurfaceSpec(
        containerBg = Color.White.copy(alpha = 0.90f),
        containerBorder = Color.White,
        borderWidth = 1.2.dp,
        cornerRadius = 30.dp,
        shadowElevation = 10.dp,
        shadowTint = tokens.accentColor.copy(alpha = 0.20f),
        inactiveIconTint = tokens.secondaryColor,
        activeIconTint = Color.White,
        showMicroLabels = false,
        labelFont = tokens.bodyFont,
        indicatorVariant = NavIndicatorVariant.SOLID_ACCENT_CAPSULE
    )
    AnimalStyleId.TIGER -> NavSurfaceSpec(
        containerBg = Color(0xFF18120B),
        containerBorder = Color(0xFFF5A623).copy(alpha = 0.42f),
        borderWidth = 1.dp,
        cornerRadius = 22.dp,
        shadowElevation = 10.dp,
        shadowTint = Color(0x2E18120B),
        inactiveIconTint = Color(0xFFE7D3A3).copy(alpha = 0.72f),
        activeIconTint = Color(0xFFF5A623),
        showMicroLabels = true,
        labelFont = tokens.bodyFont,
        indicatorVariant = NavIndicatorVariant.TOP_BAR_WITH_WASH
    )
    AnimalStyleId.FROG -> NavSurfaceSpec(
        containerBg = Color.White,
        containerBorder = Color(0xFF2E9E44).copy(alpha = 0.55f),
        borderWidth = 1.25.dp,
        cornerRadius = 28.dp,
        shadowElevation = 5.dp,
        shadowTint = Color(0x242E9E44),
        inactiveIconTint = Color(0xFF3E6B47),
        activeIconTint = tokens.accentColor,
        showMicroLabels = true,
        labelFont = tokens.bodyFont,
        indicatorVariant = NavIndicatorVariant.OUTLINED_TINT_CAPSULE
    )
    AnimalStyleId.PIGGY -> NavSurfaceSpec(
        containerBg = Color.White.copy(alpha = 0.94f),
        containerBorder = Color(0xFFD6336C).copy(alpha = 0.22f),
        borderWidth = 1.dp,
        cornerRadius = 30.dp,
        shadowElevation = 10.dp,
        shadowTint = Color(0x28D6336C),
        inactiveIconTint = Color(0xFF8A4F66),
        activeIconTint = Color.White,
        showMicroLabels = false,
        labelFont = tokens.bodyFont,
        indicatorVariant = NavIndicatorVariant.CANDY_GRADIENT_CAPSULE
    )
}

/**
 * Unified 1-tap ergonomic floating bottom navigation bar for all 10 Animal Styles.
 * Preserves fixed 5-slot thumb muscle memory, 48dp+ touch targets, Material ripple,
 * and distinct surface/indicator styling per animal companion.
 */
@Composable
fun AnimalBottomNavigation(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)? = null
) {
    val tokens = LocalAnimalStyle.current
    val reducedMotion = rememberReducedMotion()
    val strings = LocalAstraStrings.current
    val spec = remember(tokens.id) { navSpecFor(tokens) }
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    val animBg by animateColorAsState(
        targetValue = spec.containerBg,
        animationSpec = tween(if (reducedMotion) 140 else 260),
        label = "navSurfaceBg"
    )
    val animBorder by animateColorAsState(
        targetValue = spec.containerBorder,
        animationSpec = tween(if (reducedMotion) 140 else 260),
        label = "navSurfaceBorder"
    )
    val dockShape = RoundedCornerShape(spec.cornerRadius)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .testTag("animal_nav_${tokens.id.id}"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
                    .shadow(
                        elevation = spec.shadowElevation,
                        shape = dockShape,
                        ambientColor = spec.shadowTint,
                        spotColor = spec.shadowTint
                    )
                    .clip(dockShape)
                    .background(animBg)
                    .border(spec.borderWidth, animBorder, dockShape)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                val slotW = maxWidth / tabs.size
                val indicatorW = (slotW - 6.dp).coerceAtLeast(42.dp)
                val targetX = slotW * selectedIndex + (slotW - indicatorW) / 2f
                val animX by animateDpAsState(
                    targetValue = targetX,
                    animationSpec = if (reducedMotion) {
                        snap()
                    } else {
                        tween(durationMillis = 230, easing = FastOutSlowInEasing)
                    },
                    label = "navIndicatorX"
                )

                // Sliding active indicator (smooth <240ms, fixed tab geometry)
                when (spec.indicatorVariant) {
                    NavIndicatorVariant.TINTED_CAPSULE_WITH_DOT -> {
                        Box(
                            modifier = Modifier
                                .offset(x = animX)
                                .width(indicatorW)
                                .height(46.dp)
                                .clip(RoundedCornerShape(23.dp))
                                .background(tokens.accentColor.copy(alpha = 0.16f))
                        )
                    }
                    NavIndicatorVariant.SOLID_ACCENT_CAPSULE -> {
                        Box(
                            modifier = Modifier
                                .offset(x = animX)
                                .width(indicatorW)
                                .height(46.dp)
                                .clip(RoundedCornerShape(23.dp))
                                .background(tokens.accentColor)
                        )
                    }
                    NavIndicatorVariant.CANDY_GRADIENT_CAPSULE -> {
                        Box(
                            modifier = Modifier
                                .offset(x = animX)
                                .width(indicatorW)
                                .height(46.dp)
                                .clip(RoundedCornerShape(23.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFD6336C), Color(0xFFFF7AA8))
                                    )
                                )
                        )
                    }
                    NavIndicatorVariant.TOP_BAR_WITH_WASH -> {
                        val barW = (indicatorW * 0.62f).coerceAtLeast(24.dp)
                        val barX = animX + (indicatorW - barW) / 2f
                        Box(
                            modifier = Modifier
                                .offset(x = animX)
                                .width(indicatorW)
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(tokens.accentColor.copy(alpha = 0.14f))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(x = barX)
                                .width(barW)
                                .height(3.dp)
                                .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                                .background(tokens.accentColor)
                        )
                    }
                    NavIndicatorVariant.OUTLINED_TINT_CAPSULE -> {
                        Box(
                            modifier = Modifier
                                .offset(x = animX)
                                .width(indicatorW)
                                .height(46.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(tokens.accentColor.copy(alpha = 0.14f))
                                .border(
                                    width = 1.dp,
                                    color = tokens.accentColor.copy(alpha = 0.38f),
                                    shape = RoundedCornerShape(15.dp)
                                )
                        )
                    }
                }

                // 5 equal-width 1-tap tab slots
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val isSelected = tab == selectedTab
                        val tint by animateColorAsState(
                            targetValue = if (isSelected) spec.activeIconTint else spec.inactiveIconTint,
                            animationSpec = tween(if (reducedMotion) 120 else 200),
                            label = "navTabTint_${tab.name}"
                        )
                        val interactionSource = remember { MutableInteractionSource() }
                        val shortLabel = when (tab) {
                            AppTab.HOME -> "Home"
                            AppTab.ACTIVITY -> "Train"
                            AppTab.MAP -> "Map"
                            AppTab.PROGRESS -> "Stats"
                            AppTab.PROFILE -> "You"
                        }

                        Box(
                            modifier = Modifier
                                .width(slotW)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(20.dp))
                                .semantics {
                                    contentDescription = tab.localizedLabel(strings)
                                    role = Role.Tab
                                    selected = isSelected
                                }
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = ripple(bounded = true, color = tokens.accentColor),
                                    onClick = { onSelectTab(tab) }
                                )
                                .testTag(tab.tag),
                            contentAlignment = Alignment.Center
                        ) {
                            if (spec.showMicroLabels) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    AstraLineIcon(
                                        icon = tab.toAstraIconType(),
                                        tint = tint,
                                        size = 19.dp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (tokens.id == AnimalStyleId.KOALA) shortLabel.uppercase() else shortLabel,
                                        color = tint,
                                        fontSize = 9.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontFamily = spec.labelFont,
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip
                                    )
                                }
                            } else {
                                AstraLineIcon(
                                    icon = tab.toAstraIconType(),
                                    tint = tint,
                                    size = 22.dp
                                )
                                if (isSelected && spec.indicatorVariant == NavIndicatorVariant.TINTED_CAPSULE_WITH_DOT) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 8.dp)
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(tokens.accentColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (onQuickActionClick != null) {
                QuickLogMiniButton(
                    tokens = tokens,
                    cornerRadius = spec.cornerRadius.coerceAtMost(26.dp),
                    onClick = onQuickActionClick
                )
            }
        }
    }
}

@Composable
private fun QuickLogMiniButton(
    tokens: AnimalStyleTokens,
    cornerRadius: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    val isPiggy = tokens.id == AnimalStyleId.PIGGY
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = tokens.accentColor.copy(alpha = 0.28f),
                spotColor = tokens.accentColor.copy(alpha = 0.28f)
            )
            .clip(shape)
            .then(
                if (isPiggy) {
                    Modifier.background(
                        Brush.linearGradient(listOf(Color(0xFFD6336C), Color(0xFFFF7AA8)))
                    )
                } else {
                    Modifier.background(tokens.accentColor)
                }
            )
            .border(1.dp, Color.White.copy(alpha = 0.26f), shape)
            .semantics {
                contentDescription = "Quick Log Activity"
                role = Role.Button
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White),
                onClick = onClick
            )
            .testTag("homebar_quick_start_fab"),
        contentAlignment = Alignment.Center
    ) {
        AstraLineIcon(
            icon = AstraIconType.PLUS,
            tint = if (isPiggy) Color.White else tokens.onAccentColor,
            size = 22.dp,
            strokeWidth = 2.2.dp
        )
    }
}
