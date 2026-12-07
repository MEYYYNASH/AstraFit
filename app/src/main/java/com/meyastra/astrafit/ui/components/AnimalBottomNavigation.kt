package com.meyastra.astrafit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.AnimalStyleId
import com.meyastra.astrafit.ui.theme.AnimalStyleTokens
import com.meyastra.astrafit.ui.theme.JetBrainsMonoFontFamily
import com.meyastra.astrafit.ui.theme.LocalAnimalStyle
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Dispatcher for all 10 completely distinct Animal Style bottom navigations.
 * Every style preserves all 5 tab testTags (`nav_tab_home`..`nav_tab_profile`),
 * 48dp+ tap targets, accessibility semantics, and the quick-action `+` button
 * (`homebar_quick_start_fab`).
 */
@Composable
fun AnimalBottomNavigation(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)? = null
) {
    val tokens = LocalAnimalStyle.current
    val reducedMotion = rememberReducedMotion()

    when (tokens.id) {
        AnimalStyleId.PANDA -> PandaZenPillNav(selectedTab, tokens, reducedMotion, onSelectTab, onQuickActionClick)
        AnimalStyleId.CAT -> CatLavenderGlassNav(selectedTab, tokens, reducedMotion, onSelectTab, onQuickActionClick)
        AnimalStyleId.BUNNY -> BunnyFloatingOrbNav(selectedTab, tokens, reducedMotion, onSelectTab, onQuickActionClick)
        AnimalStyleId.SHIBA -> ShibaPaperPopNav(selectedTab, tokens, reducedMotion, onSelectTab, onQuickActionClick)
        AnimalStyleId.FOX -> FoxEmberDockNav(selectedTab, tokens, reducedMotion, onSelectTab, onQuickActionClick)
        AnimalStyleId.KOALA -> KoalaSlateMonoNav(selectedTab, tokens, reducedMotion, onSelectTab, onQuickActionClick)
        AnimalStyleId.PENGUIN -> PenguinFlexExpandNav(selectedTab, tokens, reducedMotion, onSelectTab, onQuickActionClick)
        AnimalStyleId.TIGER -> TigerBoldStripeNav(selectedTab, tokens, reducedMotion, onSelectTab, onQuickActionClick)
        AnimalStyleId.FROG -> FrogFreshStickerNav(selectedTab, tokens, reducedMotion, onSelectTab, onQuickActionClick)
        AnimalStyleId.PIGGY -> PiggyRadialFanNav(selectedTab, tokens, reducedMotion, onSelectTab, onQuickActionClick)
    }
}

@Composable
private fun QuickLogMiniButton(
    tokens: AnimalStyleTokens,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp
) {
    val shape = RoundedCornerShape(tokens.buttonRadius.coerceAtMost(size / 2))
    val borderW = if (tokens.borderWidth > 0.dp) tokens.borderWidth else 1.dp
    val borderC = if (tokens.borderWidth > 0.dp) tokens.borderColor else tokens.accentColor.copy(alpha = 0.25f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(tokens.accentColor)
            .border(borderW, borderC, shape)
            .semantics {
                contentDescription = "Quick Log Activity"
                role = Role.Button
            }
            .clickable(onClick = onClick)
            .testTag("homebar_quick_start_fab"),
        contentAlignment = Alignment.Center
    ) {
        AstraLineIcon(
            icon = AstraIconType.PLUS,
            tint = tokens.onAccentColor,
            size = 22.dp,
            strokeWidth = 2.2.dp
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5.1 PANDA: Zen Mint — White floating pill, 1.5dp dark border, no shadow,
// icon-only (inactive 45%, active 100% + 5dp dot 3dp above bottom). No slider.
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun PandaZenPillNav(
    selectedTab: AppTab,
    tokens: AnimalStyleTokens,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
            .testTag("animal_nav_panda"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 400.dp)
                .height(60.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White)
                .border(1.5.dp, Color(0xFF2A2233), RoundedCornerShape(30.dp))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val alpha by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0.45f,
                    animationSpec = if (reducedMotion) snap() else tween(220),
                    label = "pandaAlpha_${tab.name}"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics {
                            contentDescription = tab.localizedLabel(strings)
                            role = Role.Tab
                            selected = isSelected
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelectTab(tab) }
                        )
                        .testTag(tab.tag),
                    contentAlignment = Alignment.Center
                ) {
                    AstraLineIcon(
                        icon = tab.toAstraIconType(),
                        tint = Color(0xFF1D1630).copy(alpha = alpha),
                        size = 22.dp
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 5.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(tokens.accentColor)
                        )
                    }
                }
            }
        }
        if (onQuickActionClick != null) {
            Spacer(modifier = Modifier.width(10.dp))
            QuickLogMiniButton(tokens = tokens, onClick = onQuickActionClick, size = 56.dp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5.2 CAT: Lavender Glass — Glass pill (white 50%, white border), springy
// sliding 20%-accent rounded blob behind active icon (450ms overshoot).
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun CatLavenderGlassNav(
    selectedTab: AppTab,
    tokens: AnimalStyleTokens,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
            .testTag("animal_nav_cat"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 400.dp)
                .height(62.dp)
                .shadow(14.dp, RoundedCornerShape(31.dp), ambientColor = tokens.accentColor.copy(alpha = 0.22f), spotColor = tokens.accentColor.copy(alpha = 0.22f))
                .clip(RoundedCornerShape(31.dp))
                .background(Color.White.copy(alpha = 0.56f))
                .border(1.2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(31.dp))
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            val slotW = maxWidth / tabs.size
            val blobW = (slotW - 6.dp).coerceAtLeast(44.dp)
            val targetX = slotW * selectedIndex + (slotW - blobW) / 2f
            val animX by animateDpAsState(
                targetValue = targetX,
                animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.64f, stiffness = 240f),
                label = "catGlassBlobX"
            )

            // Sliding 20%-accent glass blob
            Box(
                modifier = Modifier
                    .offset(x = animX)
                    .width(blobW)
                    .height(46.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(tokens.accentColor.copy(alpha = 0.20f))
                    .border(1.dp, tokens.accentColor.copy(alpha = 0.30f), RoundedCornerShape(23.dp))
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) tokens.accentColor else tokens.textColor.copy(alpha = 0.65f),
                        animationSpec = tween(220),
                        label = "catTint_${tab.name}"
                    )
                    Box(
                        modifier = Modifier
                            .width(slotW)
                            .fillMaxHeight()
                            .semantics {
                                contentDescription = tab.localizedLabel(strings)
                                role = Role.Tab
                                selected = isSelected
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag(tab.tag),
                        contentAlignment = Alignment.Center
                    ) {
                        AstraLineIcon(icon = tab.toAstraIconType(), tint = tint, size = 23.dp)
                    }
                }
            }
        }
        if (onQuickActionClick != null) {
            Spacer(modifier = Modifier.width(10.dp))
            QuickLogMiniButton(tokens = tokens, onClick = onQuickActionClick, size = 56.dp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5.3 BUNNY: Pillow Cloud — White pill + elevated 58dp accent circle 24dp above
// bar top sliding horizontally with spring; active icon rises into circle white.
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun BunnyFloatingOrbNav(
    selectedTab: AppTab,
    tokens: AnimalStyleTokens,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .testTag("animal_nav_bunny"),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 400.dp)
                .height(84.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            val pillInnerPad = 6.dp
            val slotW = (maxWidth - pillInnerPad * 2) / tabs.size
            val orbSize = 56.dp
            val targetX = pillInnerPad + slotW * selectedIndex + (slotW - orbSize) / 2f
            val animX by animateDpAsState(
                targetValue = targetX,
                animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.66f, stiffness = 230f),
                label = "bunnyOrbX"
            )

            // Base white pillow pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
                    .shadow(16.dp, RoundedCornerShape(30.dp), ambientColor = tokens.accentColor.copy(alpha = 0.22f), spotColor = tokens.accentColor.copy(alpha = 0.22f))
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White)
            )

            // Sliding elevated 56dp accent orb
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = animX, y = 2.dp)
                    .size(orbSize)
                    .shadow(12.dp, CircleShape, ambientColor = tokens.accentColor.copy(alpha = 0.40f), spotColor = tokens.accentColor.copy(alpha = 0.40f))
                    .clip(CircleShape)
                    .background(tokens.accentColor)
                    .border(3.dp, Color.White, CircleShape)
            )

            // Tabs row (active icon rises 22dp into orb in white)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = pillInnerPad),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val liftY by animateDpAsState(
                        targetValue = if (isSelected) (-24).dp else 0.dp,
                        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.65f, stiffness = 260f),
                        label = "bunnyIconLift_${tab.name}"
                    )
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) Color.White else tokens.secondaryColor,
                        animationSpec = tween(220),
                        label = "bunnyTint_${tab.name}"
                    )
                    Box(
                        modifier = Modifier
                            .width(slotW)
                            .fillMaxHeight()
                            .semantics {
                                contentDescription = tab.localizedLabel(strings)
                                role = Role.Tab
                                selected = isSelected
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag(tab.tag),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.offset(y = liftY)) {
                            AstraLineIcon(icon = tab.toAstraIconType(), tint = tint, size = 23.dp)
                        }
                    }
                }
            }
        }
        if (onQuickActionClick != null) {
            Spacer(modifier = Modifier.width(10.dp))
            QuickLogMiniButton(tokens = tokens, onClick = onQuickActionClick, size = 56.dp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5.4 SHIBA: Paper Pop — Full-width cream bar with 2.5dp dark top border,
// icon + 10sp label; active tab becomes a raised accent block (white content,
// 2.5dp dark border, 3dp hard shadow, lifted 6dp).
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun ShibaPaperPopNav(
    selectedTab: AppTab,
    tokens: AnimalStyleTokens,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    val ink = Color(0xFF2B2118)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFFDF8))
            .drawBehind {
                drawLine(
                    color = ink,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2.5.dp.toPx()
                )
            }
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag("animal_nav_shiba")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val lift by animateDpAsState(
                    targetValue = if (isSelected) (-6).dp else 0.dp,
                    animationSpec = if (reducedMotion) snap() else tween(180),
                    label = "shibaLift_${tab.name}"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .offset(y = lift)
                        .then(
                            if (isSelected) {
                                Modifier.drawBehind {
                                    val o = 3.dp.toPx()
                                    val r = 10.dp.toPx()
                                    drawRoundRect(
                                        color = ink,
                                        topLeft = Offset(o, o),
                                        size = size,
                                        cornerRadius = CornerRadius(r, r)
                                    )
                                }
                            } else Modifier
                        )
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) tokens.accentColor else Color.Transparent)
                        .then(
                            if (isSelected) Modifier.border(2.5.dp, ink, RoundedCornerShape(10.dp))
                            else Modifier
                        )
                        .semantics {
                            contentDescription = tab.localizedLabel(strings)
                            role = Role.Tab
                            selected = isSelected
                        }
                        .clickable { onSelectTab(tab) }
                        .testTag(tab.tag),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AstraLineIcon(
                            icon = tab.toAstraIconType(),
                            tint = if (isSelected) Color.White else ink,
                            size = 20.dp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = if (isSelected) Color.White else ink,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = tokens.bodyFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (onQuickActionClick != null) {
                QuickLogMiniButton(tokens = tokens, onClick = onQuickActionClick, size = 48.dp)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5.5 FOX: Ember Dark — Dark dock (#2B1D16, r=22dp, orange 1dp border + glow),
// icon + 9sp uppercase tracked label, 3dp glowing orange top-edge line (250ms).
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun FoxEmberDockNav(
    selectedTab: AppTab,
    tokens: AnimalStyleTokens,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
            .testTag("animal_nav_fox"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = tokens.accentColor.copy(alpha = 0.36f), spotColor = tokens.accentColor.copy(alpha = 0.36f))
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF2B1D16))
                .border(1.dp, tokens.accentColor.copy(alpha = 0.50f), RoundedCornerShape(22.dp))
                .padding(horizontal = 6.dp)
        ) {
            val slotW = maxWidth / tabs.size
            val lineW = (slotW * 0.56f).coerceAtLeast(28.dp)
            val targetX = slotW * selectedIndex + (slotW - lineW) / 2f
            val animX by animateDpAsState(
                targetValue = targetX,
                animationSpec = if (reducedMotion) snap() else tween(250, easing = FastOutSlowInEasing),
                label = "foxTopLineX"
            )

            // 3dp glowing orange top-edge bar
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = animX)
                    .width(lineW)
                    .height(3.dp)
                    .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                    .background(tokens.accentColor)
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) tokens.accentColor else Color(0xFFC9A58F),
                        animationSpec = tween(220),
                        label = "foxTint_${tab.name}"
                    )
                    Column(
                        modifier = Modifier
                            .width(slotW)
                            .fillMaxHeight()
                            .semantics {
                                contentDescription = tab.localizedLabel(strings)
                                role = Role.Tab
                                selected = isSelected
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag(tab.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AstraLineIcon(icon = tab.toAstraIconType(), tint = tint, size = 20.dp)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label.uppercase(),
                            color = tint,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            fontFamily = tokens.bodyFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        if (onQuickActionClick != null) {
            Spacer(modifier = Modifier.width(10.dp))
            QuickLogMiniButton(tokens = tokens, onClick = onQuickActionClick, size = 56.dp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5.6 KOALA: Slate Mono — Full-width flat white bar, 1dp top hairline, icon +
// 9sp monospace uppercase label; active label turns accent bold with [ TAB ].
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun KoalaSlateMonoNav(
    selectedTab: AppTab,
    tokens: AnimalStyleTokens,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .drawBehind {
                drawLine(
                    color = Color(0xFFD3DAE5),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 6.dp, vertical = 8.dp)
            .testTag("animal_nav_koala")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val tint by animateColorAsState(
                    targetValue = if (isSelected) tokens.accentColor else tokens.secondaryColor,
                    animationSpec = if (reducedMotion) snap() else tween(200),
                    label = "koalaTint_${tab.name}"
                )
                val shortTabLabel = when (tab) {
                    AppTab.HOME -> "HOME"
                    AppTab.ACTIVITY -> "ACT"
                    AppTab.MAP -> "MAP"
                    AppTab.PROGRESS -> "STAT"
                    AppTab.PROFILE -> "USER"
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .semantics {
                            contentDescription = tab.localizedLabel(strings)
                            role = Role.Tab
                            selected = isSelected
                        }
                        .clickable { onSelectTab(tab) }
                        .testTag(tab.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AstraLineIcon(icon = tab.toAstraIconType(), tint = tint, size = 19.dp)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isSelected) "[ $shortTabLabel ]" else shortTabLabel,
                        color = tint,
                        fontSize = 9.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontFamily = JetBrainsMonoFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
            if (onQuickActionClick != null) {
                QuickLogMiniButton(tokens = tokens, onClick = onQuickActionClick, size = 48.dp)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5.7 PENGUIN: Ice Gradient — Floating pill where inactive tabs are icon-only
// (weight 1f) and active tab expands (weight 2.4f spring 450ms) filling accent
// with white icon + 13sp label.
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun PenguinFlexExpandNav(
    selectedTab: AppTab,
    tokens: AnimalStyleTokens,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
            .testTag("animal_nav_penguin"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(62.dp)
                .shadow(14.dp, RoundedCornerShape(31.dp), ambientColor = tokens.accentColor.copy(alpha = 0.22f), spotColor = tokens.accentColor.copy(alpha = 0.22f))
                .clip(RoundedCornerShape(31.dp))
                .background(Color.White.copy(alpha = 0.90f))
                .border(1.dp, Color.White, RoundedCornerShape(31.dp))
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val w by animateFloatAsState(
                    targetValue = if (isSelected) 2.35f else 1f,
                    animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 240f),
                    label = "penguinWeight_${tab.name}"
                )
                val bg by animateColorAsState(
                    targetValue = if (isSelected) tokens.accentColor else Color.Transparent,
                    animationSpec = tween(240),
                    label = "penguinBg_${tab.name}"
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) Color.White else tokens.secondaryColor,
                    animationSpec = tween(240),
                    label = "penguinFg_${tab.name}"
                )
                Row(
                    modifier = Modifier
                        .weight(w)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(25.dp))
                        .background(bg)
                        .semantics {
                            contentDescription = tab.localizedLabel(strings)
                            role = Role.Tab
                            selected = isSelected
                        }
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 8.dp)
                        .testTag(tab.tag),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AstraLineIcon(icon = tab.toAstraIconType(), tint = fg, size = 20.dp)
                    if (isSelected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tab.label,
                            color = fg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = tokens.bodyFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        if (onQuickActionClick != null) {
            Spacer(modifier = Modifier.width(8.dp))
            QuickLogMiniButton(tokens = tokens, onClick = onQuickActionClick, size = 54.dp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5.8 TIGER: Bold Stripe — Full-width black bar (#1C1408) with sliding slanted
// yellow parallelogram (#F5A623) in 450ms; active icon & label turn #1C1408.
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun TigerBoldStripeNav(
    selectedTab: AppTab,
    tokens: AnimalStyleTokens,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val black = Color(0xFF1C1408)
    val yellow = Color(0xFFF5A623)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(black)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 6.dp, vertical = 8.dp)
            .testTag("animal_nav_tiger"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
        ) {
            val slotW = maxWidth / tabs.size
            val targetX = slotW * selectedIndex
            val animX by animateDpAsState(
                targetValue = targetX,
                animationSpec = if (reducedMotion) snap() else tween(420, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                label = "tigerStripeX"
            )
            val density = LocalDensity.current

            // Sliding slanted yellow parallelogram
            Canvas(modifier = Modifier.fillMaxSize()) {
                val xPx = with(density) { animX.toPx() }
                val wPx = with(density) { slotW.toPx() }
                val skew = with(density) { 8.dp.toPx() }
                val padY = with(density) { 4.dp.toPx() }
                val path = Path().apply {
                    moveTo(xPx + skew, padY)
                    lineTo(xPx + wPx, padY)
                    lineTo(xPx + wPx - skew, size.height - padY)
                    lineTo(xPx, size.height - padY)
                    close()
                }
                drawPath(path, yellow)
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val fg by animateColorAsState(
                        targetValue = if (isSelected) black else Color(0xFFFFF2BF),
                        animationSpec = tween(220),
                        label = "tigerFg_${tab.name}"
                    )
                    Column(
                        modifier = Modifier
                            .width(slotW)
                            .fillMaxHeight()
                            .semantics {
                                contentDescription = tab.localizedLabel(strings)
                                role = Role.Tab
                                selected = isSelected
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag(tab.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AstraLineIcon(icon = tab.toAstraIconType(), tint = fg, size = 19.dp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label.uppercase(),
                            color = fg,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = tokens.bodyFont,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
        if (onQuickActionClick != null) {
            Spacer(modifier = Modifier.width(6.dp))
            QuickLogMiniButton(tokens = tokens, onClick = onQuickActionClick, size = 48.dp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5.9 FROG: Fresh Sticker — White pill with 3dp green border & 5dp bottom green
// shadow, icons only; active tab pops a 50dp green circle (4dp #1B6F2E shadow)
// while icon jumps up 12dp and settles.
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun FrogFreshStickerNav(
    selectedTab: AppTab,
    tokens: AnimalStyleTokens,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    val frogGreen = Color(0xFF2E9E44)
    val darkGreen = Color(0xFF1B6F2E)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
            .testTag("animal_nav_frog"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(74.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Pill with 5dp bottom green sticker ledge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp)
                    .height(60.dp)
                    .drawBehind {
                        val r = 30.dp.toPx()
                        drawRoundRect(
                            color = frogGreen,
                            topLeft = Offset(0f, 5.dp.toPx()),
                            size = size,
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White)
                    .border(3.dp, frogGreen, RoundedCornerShape(30.dp))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp, start = 6.dp, end = 6.dp)
                    .height(60.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AppTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val jumpAnim = remember { Animatable(0f) }
                    LaunchedEffect(isSelected) {
                        if (isSelected && !reducedMotion) {
                            jumpAnim.snapTo(0f)
                            jumpAnim.animateTo(-12f, tween(160, easing = FastOutSlowInEasing))
                            jumpAnim.animateTo(-4f, spring(dampingRatio = 0.50f, stiffness = 360f))
                        } else if (isSelected) {
                            jumpAnim.snapTo(-4f)
                        } else {
                            jumpAnim.animateTo(0f, tween(160))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics {
                                contentDescription = tab.localizedLabel(strings)
                                role = Role.Tab
                                selected = isSelected
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag(tab.tag),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(y = jumpAnim.value.dp)
                                .size(if (isSelected) 48.dp else 44.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .drawBehind {
                                                drawCircle(
                                                    color = darkGreen,
                                                    radius = size.minDimension / 2f,
                                                    center = Offset(center.x, center.y + 4.dp.toPx())
                                                )
                                            }
                                            .clip(CircleShape)
                                            .background(frogGreen)
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            AstraLineIcon(
                                icon = tab.toAstraIconType(),
                                tint = if (isSelected) Color.White else Color(0xFF16321C).copy(alpha = 0.65f),
                                size = 22.dp
                            )
                        }
                    }
                }
            }
        }
        if (onQuickActionClick != null) {
            Spacer(modifier = Modifier.width(10.dp))
            QuickLogMiniButton(tokens = tokens, onClick = onQuickActionClick, size = 56.dp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5.10 PIGGY: Candy Pop — Single 72dp bottom-center circular gradient button
// (#D6336C -> #FF7AA8) showing Piggy face (60dp, 3dp white ring); tapping
// rotates 12deg + scales 1.06 and fans out the 5 white 48dp circular tab
// buttons along a 108dp radial arc at 180°, 135°, 90°, 45°, 0° with 50ms
// stagger & overshoot spring; choosing a tab closes the fan.
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun PiggyRadialFanNav(
    selectedTab: AppTab,
    tokens: AnimalStyleTokens,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    var isFanOpen by remember { mutableStateOf(false) }
    val tabs = AppTab.entries
    val anglesDeg = listOf(180.0, 135.0, 90.0, 45.0, 0.0)
    val arcRadiusDp = 104.dp
    val density = LocalDensity.current

    val mainRotation by animateFloatAsState(
        targetValue = if (isFanOpen && !reducedMotion) 12f else 0f,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.62f, stiffness = 300f),
        label = "piggyRot"
    )
    val mainScale by animateFloatAsState(
        targetValue = if (isFanOpen && !reducedMotion) 1.06f else 1.0f,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.62f, stiffness = 300f),
        label = "piggyScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 12.dp)
            .height(if (isFanOpen) 190.dp else 82.dp)
            .testTag("animal_nav_piggy"),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Fan-out 5 white 48dp circular tab buttons along the 104dp radial arc
        if (isFanOpen) {
            tabs.forEachIndexed { idx, tab ->
                val isSelected = tab == selectedTab
                val fanProgress = remember(idx) { Animatable(0f) }
                LaunchedEffect(isFanOpen) {
                    if (isFanOpen) {
                        if (!reducedMotion) delay(idx * 50L)
                        fanProgress.animateTo(
                            1f,
                            animationSpec = if (reducedMotion) snap() else spring(
                                dampingRatio = 0.58f,
                                stiffness = 260f
                            )
                        )
                    } else {
                        fanProgress.snapTo(0f)
                    }
                }

                val p = fanProgress.value
                val rad = anglesDeg[idx] * (PI / 180.0)
                val radiusPx = with(density) { arcRadiusDp.toPx() } * p
                val offsetX = (cos(rad) * radiusPx).roundToInt()
                val offsetY = ((-sin(rad) * radiusPx) - with(density) { 12.dp.toPx() }).roundToInt()

                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetX, offsetY) }
                        .graphicsLayer {
                            scaleX = (0.4f + 0.6f * p).coerceAtLeast(0.01f)
                            scaleY = (0.4f + 0.6f * p).coerceAtLeast(0.01f)
                            alpha = p.coerceIn(0f, 1f)
                        }
                        .size(50.dp)
                        .shadow(10.dp, CircleShape, ambientColor = tokens.accentColor.copy(alpha = 0.25f), spotColor = tokens.accentColor.copy(alpha = 0.25f))
                        .clip(CircleShape)
                        .background(if (isSelected) tokens.accentColor else Color.White)
                        .border(2.dp, if (isSelected) Color.White else tokens.accentColor.copy(alpha = 0.45f), CircleShape)
                        .semantics {
                            contentDescription = tab.localizedLabel(strings)
                            role = Role.Tab
                            selected = isSelected
                        }
                        .clickable {
                            onSelectTab(tab)
                            isFanOpen = false
                        }
                        .testTag(tab.tag),
                    contentAlignment = Alignment.Center
                ) {
                    AstraLineIcon(
                        icon = tab.toAstraIconType(),
                        tint = if (isSelected) Color.White else tokens.accentColor,
                        size = 22.dp
                    )
                }
            }
        }

        // Quick-Log "+" side button (hidden while radial fan is expanded so 0° tab is unobstructed)
        if (onQuickActionClick != null && !isFanOpen) {
            QuickLogMiniButton(
                tokens = tokens,
                onClick = onQuickActionClick,
                size = 50.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 10.dp)
            )
        }

        // Center 72dp Candy Gradient Piggy Radial Toggle
        Box(
            modifier = Modifier
                .size(72.dp)
                .graphicsLayer {
                    rotationZ = mainRotation
                    scaleX = mainScale
                    scaleY = mainScale
                }
                .shadow(14.dp, CircleShape, ambientColor = Color(0xFFD6336C).copy(alpha = 0.42f), spotColor = Color(0xFFD6336C).copy(alpha = 0.42f))
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFD6336C), Color(0xFFFF7AA8))
                    )
                )
                .border(3.dp, Color.White, CircleShape)
                .semantics {
                    contentDescription = if (isFanOpen) "Close navigation fan" else "Open navigation fan"
                    role = Role.Button
                }
                .clickable { isFanOpen = !isFanOpen }
                .testTag("piggy_radial_nav_toggle"),
            contentAlignment = Alignment.Center
        ) {
            AnimalVectorFace(
                animal = AnimalStyleId.PIGGY,
                modifier = Modifier.size(58.dp),
                animateIdle = !isFanOpen
            )
        }
    }
}
