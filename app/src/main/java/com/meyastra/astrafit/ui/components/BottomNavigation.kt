package com.meyastra.astrafit.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.domain.model.SpeedUnit
import com.meyastra.astrafit.ui.i18n.AstraStrings
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState

val GlassCyanAccent = Color(0xFF08B4D4)

enum class AppTab(
    val label: String,
    val icon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Outlined.Home, "nav_tab_home"),
    ACTIVITY("Activity", Icons.Outlined.DirectionsRun, "nav_tab_activity"),
    MAP("Map", Icons.Outlined.Map, "nav_tab_map"),
    PROGRESS("Progress", Icons.Outlined.BarChart, "nav_tab_progress"),
    PROFILE("Profile", Icons.Outlined.Person, "nav_tab_profile");

    fun localizedLabel(strings: AstraStrings): String = when (this) {
        HOME -> strings.navHome
        ACTIVITY -> strings.navActivities
        MAP -> strings.navMap
        PROGRESS -> strings.navProgress
        PROFILE -> strings.navProfile
    }
}

/**
 * Floating Frosted Glass Bottom Navigation with NO background bar:
 * - No full-width bar, no container color, no divider, no gradient or fade behind it.
 * - Screen content scrolls visibly underneath the navigation.
 * - Two separate floating glass shapes in one row, 12dp apart, 16dp from screen edges,
 *   above the system gesture area:
 *   1. A long pill (height 64dp, fully rounded) holding 5 icon-only 46dp circular tabs.
 *   2. A separate glass circle (64dp) on the right for the main "+" action (#08B4D4 cyan icon).
 * - One solid 46dp circle indicator slides continuously between tabs with a ~500ms springy
 *   ease-out curve (slight overshoot) without fading on/off.
 */
@Composable
fun AstraFitBottomNavigation(
    selectedTab: AppTab,
    isDark: Boolean,
    cardColor: Color,
    textColor: Color,
    secondaryColor: Color,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)? = null,
    liveSession: LiveGpsSessionState? = null,
    speedUnit: SpeedUnit = SpeedUnit.KMH,
    onTogglePauseResume: (() -> Unit)? = null,
    onOpenLiveWorkout: (() -> Unit)? = null
) {
    val strings = LocalAstraStrings.current
    val palette = LocalAstraPalette.current
    val reducedMotion = rememberReducedMotion()
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    // Harmonize active sliding circle & icons cleanly with ALL 27+ themes & Custom Studio
    val activeIndicatorCircleColor = palette.accent
    val activeIconColor = palette.onAccent
    val inactiveIconColor = if (isDark) palette.text.copy(alpha = 0.72f) else palette.text.copy(alpha = 0.68f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .testTag("floating_glass_nav_row"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // 1. Long Floating Frosted Glass Pill (height 62dp, fully rounded) holding 5 icon-only 46dp circular tabs
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(62.dp)
                .frostedGlassSurface(
                    isDark = isDark,
                    accentColor = palette.accent,
                    surfaceColor = palette.card,
                    cornerRadius = 31.dp
                )
                .padding(horizontal = 6.dp)
                .testTag("floating_glass_tab_pill"),
            contentAlignment = Alignment.CenterStart
        ) {
            val totalInnerWidth = maxWidth
            val slotWidth = totalInnerWidth / tabs.size
            val tabCircleSize = 46.dp

            // Target X offset centers the 46dp solid circle inside the active tab's slot
            val targetIndicatorX: Dp = (slotWidth * selectedIndex) + ((slotWidth - tabCircleSize) / 2f)

            // Smooth 240ms crisp sliding indicator (never fades on/off)
            val animatedIndicatorX by animateDpAsState(
                targetValue = targetIndicatorX,
                animationSpec = if (reducedMotion) {
                    snap()
                } else {
                    spring(
                        dampingRatio = 0.80f,
                        stiffness = 380f
                    )
                },
                label = "slidingCircleIndicatorOffset"
            )

            // Persistent Solid 46dp Theme-Accent Circle Indicator behind active icon
            Box(
                modifier = Modifier
                    .offset(x = animatedIndicatorX)
                    .size(tabCircleSize)
                    .shadow(
                        elevation = if (isDark) 8.dp else 5.dp,
                        shape = CircleShape,
                        ambientColor = palette.accent.copy(alpha = 0.36f),
                        spotColor = palette.accent.copy(alpha = 0.36f)
                    )
                    .clip(CircleShape)
                    .background(activeIndicatorCircleColor)
                    .testTag("sliding_active_tab_indicator")
            )

            // 5 Evenly Spaced 46dp Circular Icon-Only Tabs (never overflows on 360dp phones)
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val a11yDescription = tab.localizedLabel(strings)
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val isFocused by interactionSource.collectIsFocusedAsState()

                    // Active icon scales up slightly; pressing any icon shrinks it briefly
                    val iconScale by animateFloatAsState(
                        targetValue = when {
                            !reducedMotion && isPressed -> 0.86f
                            !reducedMotion && isSelected -> 1.12f
                            else -> 1.0f
                        },
                        animationSpec = if (reducedMotion) {
                            snap()
                        } else {
                            spring(
                                dampingRatio = 0.65f,
                                stiffness = Spring.StiffnessMedium
                            )
                        },
                        label = "tabIconScale_${tab.name}"
                    )

                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) activeIconColor else inactiveIconColor,
                        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 220),
                        label = "tabIconTint_${tab.name}"
                    )

                    Box(
                        modifier = Modifier
                            .width(slotWidth)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(tabCircleSize)
                                .clip(CircleShape)
                                .then(
                                    if (isFocused) {
                                        Modifier.border(
                                            width = 2.dp,
                                            color = GlassCyanAccent,
                                            shape = CircleShape
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .semantics {
                                    contentDescription = a11yDescription
                                    role = Role.Tab
                                    selected = isSelected
                                }
                                .focusable(interactionSource = interactionSource)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = ripple(bounded = true, color = palette.accent),
                                    onClick = { onSelectTab(tab) }
                                )
                                .testTag(tab.tag),
                            contentAlignment = Alignment.Center
                        ) {
                            OutlineTabVectorIcon(
                                tab = tab,
                                tint = iconTint,
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                        }
                    }
                }
            }
        }

        // 2. 12dp gap + Separate 64dp Glass Circle on the right for the main "+" action
        if (onQuickActionClick != null) {
            Spacer(modifier = Modifier.width(12.dp))

            val plusInteraction = remember { MutableInteractionSource() }
            val isPlusPressed by plusInteraction.collectIsPressedAsState()
            val isPlusFocused by plusInteraction.collectIsFocusedAsState()

            val plusScale by animateFloatAsState(
                targetValue = if (!reducedMotion && isPlusPressed) 0.85f else 1.0f,
                animationSpec = if (reducedMotion) {
                    snap()
                } else {
                    spring(
                        dampingRatio = 0.56f,
                        stiffness = Spring.StiffnessMedium
                    )
                },
                label = "plusGlassButtonScale"
            )

            Box(
                modifier = Modifier
                    .size(62.dp)
                    .graphicsLayer {
                        scaleX = plusScale
                        scaleY = plusScale
                    }
                    .frostedGlassSurface(
                        isDark = isDark,
                        accentColor = palette.accent,
                        surfaceColor = palette.card,
                        cornerRadius = 31.dp
                    )
                    .then(
                        if (isPlusFocused) {
                            Modifier.border(
                                width = 2.dp,
                                color = palette.accent,
                                shape = CircleShape
                            )
                        } else {
                            Modifier
                        }
                    )
                    .semantics {
                        contentDescription = "Quick Log Activity"
                        role = Role.Button
                    }
                    .focusable(interactionSource = plusInteraction)
                    .clickable(
                        interactionSource = plusInteraction,
                        indication = ripple(bounded = true, color = palette.accent),
                        onClick = onQuickActionClick
                    )
                    .testTag("homebar_quick_start_fab"),
                contentAlignment = Alignment.Center
            ) {
                OutlinePlusVectorIcon(
                    tint = palette.accentText,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * Theme-harmonized Frosted Liquid Glass modifier with:
 * - Translucent surface tinted softly with the active theme
 * - Crisp 1dp diagonal specular rim (white top-left -> theme accent bottom-right)
 * - Soft inner top glass highlight and diffused drop shadow
 */
private fun Modifier.frostedGlassSurface(
    isDark: Boolean,
    accentColor: Color,
    surfaceColor: Color,
    cornerRadius: Dp
): Modifier {
    val baseFill = if (isDark) {
        surfaceColor.copy(alpha = 0.72f)
    } else {
        Color.White.copy(alpha = 0.76f)
    }
    val topSheen = if (isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color.White.copy(alpha = 0.45f)
    }
    val bottomSheen = if (isDark) {
        accentColor.copy(alpha = 0.08f)
    } else {
        accentColor.copy(alpha = 0.07f)
    }
    val topRimColor = if (isDark) {
        Color.White.copy(alpha = 0.26f)
    } else {
        Color.White.copy(alpha = 0.94f)
    }
    val bottomRimColor = if (isDark) {
        accentColor.copy(alpha = 0.32f)
    } else {
        accentColor.copy(alpha = 0.24f)
    }
    val innerTopHighlightColor = if (isDark) {
        Color.White.copy(alpha = 0.26f)
    } else {
        Color.White.copy(alpha = 0.92f)
    }

    return this
        .shadow(
            elevation = 14.dp,
            shape = CircleShape,
            ambientColor = if (isDark) Color.Black.copy(alpha = 0.48f) else accentColor.copy(alpha = 0.18f),
            spotColor = if (isDark) Color.Black.copy(alpha = 0.48f) else accentColor.copy(alpha = 0.18f)
        )
        .clip(CircleShape)
        .background(baseFill)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(topSheen, bottomSheen)
            )
        )
        .drawWithContent {
            drawContent()
            val radiusPx = cornerRadius.toPx()
            val strokePx = 1.dp.toPx()
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        innerTopHighlightColor,
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.40f
                ),
                topLeft = Offset(strokePx, strokePx),
                size = Size(
                    width = (size.width - strokePx * 2f).coerceAtLeast(0f),
                    height = (size.height - strokePx * 2f).coerceAtLeast(0f)
                ),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
                style = Stroke(width = strokePx)
            )
        }
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(listOf(topRimColor, bottomRimColor)),
            shape = CircleShape
        )
}

/**
 * Clean 24dp outline SVG/vector icons rendered with a consistent 2dp stroke,
 * rounded caps, and rounded joins (no emojis, no text labels).
 */
@Composable
private fun OutlineTabVectorIcon(
    tab: AppTab,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokePx = 2.dp.toPx()
        val stroke = Stroke(
            width = strokePx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val w = size.width
        val h = size.height

        when (tab) {
            AppTab.HOME -> {
                // Clean architectural house outline + door
                val housePath = Path().apply {
                    moveTo(w * 0.14f, h * 0.46f)
                    lineTo(w * 0.50f, h * 0.15f)
                    lineTo(w * 0.86f, h * 0.46f)
                    lineTo(w * 0.86f, h * 0.85f)
                    lineTo(w * 0.14f, h * 0.85f)
                    close()
                }
                drawPath(path = housePath, color = tint, style = stroke)
                val doorPath = Path().apply {
                    moveTo(w * 0.39f, h * 0.85f)
                    lineTo(w * 0.39f, h * 0.58f)
                    lineTo(w * 0.61f, h * 0.58f)
                    lineTo(w * 0.61f, h * 0.85f)
                }
                drawPath(path = doorPath, color = tint, style = stroke)
            }

            AppTab.ACTIVITY -> {
                // Clean athletic ECG / velocity pulse wave outline
                val pulsePath = Path().apply {
                    moveTo(w * 0.10f, h * 0.52f)
                    lineTo(w * 0.28f, h * 0.52f)
                    lineTo(w * 0.40f, h * 0.20f)
                    lineTo(w * 0.56f, h * 0.82f)
                    lineTo(w * 0.70f, h * 0.42f)
                    lineTo(w * 0.78f, h * 0.52f)
                    lineTo(w * 0.90f, h * 0.52f)
                }
                drawPath(path = pulsePath, color = tint, style = stroke)
            }

            AppTab.MAP -> {
                // Clean 3-panel folded map outline
                val mapOutline = Path().apply {
                    moveTo(w * 0.12f, h * 0.24f)
                    lineTo(w * 0.37f, h * 0.15f)
                    lineTo(w * 0.63f, h * 0.25f)
                    lineTo(w * 0.88f, h * 0.16f)
                    lineTo(w * 0.88f, h * 0.76f)
                    lineTo(w * 0.63f, h * 0.85f)
                    lineTo(w * 0.37f, h * 0.75f)
                    lineTo(w * 0.12f, h * 0.84f)
                    close()
                }
                drawPath(path = mapOutline, color = tint, style = stroke)
                drawLine(
                    color = tint,
                    start = Offset(w * 0.37f, h * 0.15f),
                    end = Offset(w * 0.37f, h * 0.75f),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.63f, h * 0.25f),
                    end = Offset(w * 0.63f, h * 0.85f),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
            }

            AppTab.PROGRESS -> {
                // Clean ascending analytics bars with 2dp stroke
                drawLine(
                    color = tint,
                    start = Offset(w * 0.22f, h * 0.84f),
                    end = Offset(w * 0.22f, h * 0.56f),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.41f, h * 0.84f),
                    end = Offset(w * 0.41f, h * 0.38f),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.60f, h * 0.84f),
                    end = Offset(w * 0.60f, h * 0.46f),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.79f, h * 0.84f),
                    end = Offset(w * 0.79f, h * 0.20f),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
            }

            AppTab.PROFILE -> {
                // Clean user head circle + shoulders arc with 2dp stroke
                drawCircle(
                    color = tint,
                    radius = w * 0.19f,
                    center = Offset(w * 0.50f, h * 0.33f),
                    style = stroke
                )
                val shouldersPath = Path().apply {
                    arcTo(
                        rect = Rect(
                            left = w * 0.18f,
                            top = h * 0.58f,
                            right = w * 0.82f,
                            bottom = h * 1.10f
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = true
                    )
                }
                drawPath(path = shouldersPath, color = tint, style = stroke)
            }
        }
    }
}

@Composable
private fun OutlinePlusVectorIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokePx = 2.2.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.20f),
            end = Offset(w * 0.50f, h * 0.80f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.20f, h * 0.50f),
            end = Offset(w * 0.80f, h * 0.50f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun AstraFitNavigationRail(
    selectedTab: AppTab,
    isDark: Boolean,
    cardColor: Color,
    textColor: Color,
    secondaryColor: Color,
    onSelectTab: (AppTab) -> Unit
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    NavigationRail(
        containerColor = cardColor,
        contentColor = textColor,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        AppTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            val tabTitle = tab.localizedLabel(strings)
            NavigationRailItem(
                selected = isSelected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tabTitle
                    )
                },
                label = {
                    Text(
                        text = tabTitle,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = palette.onAccent,
                    selectedTextColor = palette.accentText,
                    indicatorColor = palette.accent,
                    unselectedIconColor = secondaryColor,
                    unselectedTextColor = secondaryColor
                ),
                modifier = Modifier.testTag("${tab.tag}_rail")
            )
        }
    }
}
