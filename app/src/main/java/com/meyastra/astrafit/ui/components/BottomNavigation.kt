package com.meyastra.astrafit.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.SpeedUnit
import com.meyastra.astrafit.ui.i18n.AstraStrings
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import com.meyastra.astrafit.viewmodel.ActiveTrackerState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import java.util.Locale

enum class AppTab(
    val label: String,
    val icon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Outlined.Home, "nav_tab_home"),
    ACTIVITY("Activities", Icons.Outlined.DirectionsRun, "nav_tab_activity"),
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
 * Dynamic Island Navigation Bar:
 * 1. Morphing Active Tab Pill: Active tab expands horizontally with spring physics to display
 *    both its icon and localized title inside a glowing accent capsule, while inactive tabs
 *    remain compact icon targets.
 * 2. Live Telemetry Dynamic Island Expansion: Whenever a GPS workout is RUNNING or PAUSED,
 *    the island smoothly expands vertically to reveal a live workout telemetry bar (pulsing status dot,
 *    speed, distance, elapsed time, and 1-tap Pause/Resume + Map jump) right inside the floating island.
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
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val reducedMotion = rememberReducedMotion()
    val capsuleColor = palette.capsuleBg
    val tabs = AppTab.entries

    val isWorkoutActive = liveSession != null && liveSession.trackerState != ActiveTrackerState.IDLE
    val isWorkoutRunning = liveSession?.trackerState == ActiveTrackerState.RUNNING

    val islandCornerRadius by animateDpAsState(
        targetValue = if (isWorkoutActive) 30.dp else 36.dp,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "dynamicIslandCornerRadius"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("dynamic_island_nav_container"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Main Morphing Dynamic Island Capsule
            Surface(
                shape = RoundedCornerShape(islandCornerRadius),
                color = capsuleColor,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .weight(1f)
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f),
                                palette.accent.copy(alpha = if (isWorkoutActive) 0.35f else 0.10f)
                            )
                        ),
                        shape = RoundedCornerShape(islandCornerRadius)
                    )
                    .animateContentSize(
                        animationSpec = if (reducedMotion) snap() else spring(
                            dampingRatio = 0.76f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    .testTag("dynamic_island_surface")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    // Top Tier of Dynamic Island: Live Workout Telemetry Strip (expands when workout is RUNNING or PAUSED)
                    AnimatedVisibility(
                        visible = isWorkoutActive && liveSession != null,
                        enter = expandVertically(
                            animationSpec = spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
                    ) {
                        if (liveSession != null) {
                            DynamicIslandLiveTelemetryBar(
                                liveSession = liveSession,
                                isRunning = isWorkoutRunning,
                                speedUnit = speedUnit,
                                accentColor = palette.accent,
                                onAccentColor = palette.onAccent,
                                onTogglePauseResume = onTogglePauseResume,
                                onOpenLiveWorkout = onOpenLiveWorkout
                            )
                        }
                    }

                    // Bottom Tier of Dynamic Island: Morphing 5-Tab Navigation Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        tabs.forEach { tab ->
                            val isSelected = tab == selectedTab
                            val tabTitle = tab.localizedLabel(strings)
                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed by interactionSource.collectIsPressedAsState()

                            val itemScale by animateFloatAsState(
                                targetValue = when {
                                    !reducedMotion && isPressed -> 0.92f
                                    isSelected -> 1.0f
                                    else -> 0.96f
                                },
                                animationSpec = if (reducedMotion) snap() else spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "islandTabScale"
                            )

                            val pillBgColor by animateColorAsState(
                                targetValue = if (isSelected) palette.accent else Color.Transparent,
                                animationSpec = if (reducedMotion) snap() else tween(220),
                                label = "islandPillBg"
                            )

                            val contentTint by animateColorAsState(
                                targetValue = if (isSelected) palette.onAccent else palette.capsuleUnselectedIcon,
                                animationSpec = if (reducedMotion) snap() else tween(200),
                                label = "islandIconTint"
                            )

                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = itemScale
                                        scaleY = itemScale
                                    }
                                    .minimumInteractiveComponentSize()
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(pillBgColor)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                        onClick = { onSelectTab(tab) }
                                    )
                                    .padding(
                                        horizontal = if (isSelected) 14.dp else 11.dp,
                                        vertical = 8.dp
                                    )
                                    .animateContentSize(
                                        animationSpec = if (reducedMotion) snap() else spring(
                                            dampingRatio = 0.74f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                    .testTag(tab.tag),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tabTitle,
                                        tint = contentTint,
                                        modifier = Modifier.size(21.dp)
                                    )

                                    AnimatedVisibility(
                                        visible = isSelected,
                                        enter = expandHorizontally(
                                            animationSpec = spring(
                                                dampingRatio = 0.75f,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        ) + fadeIn(tween(180)),
                                        exit = shrinkHorizontally(tween(140)) + fadeOut(tween(100))
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = tabTitle,
                                                color = contentTint,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dynamic Island Quick-Action Satellite (+ Button)
            if (onQuickActionClick != null) {
                Spacer(modifier = Modifier.width(8.dp))
                val fabInteraction = remember { MutableInteractionSource() }
                val fabPressed by fabInteraction.collectIsPressedAsState()
                val fabScale by animateFloatAsState(
                    targetValue = if (!reducedMotion && fabPressed) 0.88f else 1f,
                    animationSpec = if (reducedMotion) snap() else spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "fabScale"
                )

                Surface(
                    onClick = onQuickActionClick,
                    interactionSource = fabInteraction,
                    shape = CircleShape,
                    color = palette.accent,
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .size(58.dp)
                        .graphicsLayer {
                            scaleX = fabScale
                            scaleY = fabScale
                        }
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                        .testTag("homebar_quick_start_fab")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Log Activity",
                            tint = palette.onAccent,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DynamicIslandLiveTelemetryBar(
    liveSession: LiveGpsSessionState,
    isRunning: Boolean,
    speedUnit: SpeedUnit,
    accentColor: Color,
    onAccentColor: Color,
    onTogglePauseResume: (() -> Unit)?,
    onOpenLiveWorkout: (() -> Unit)?
) {
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == com.meyastra.astrafit.ui.i18n.AstraLanguage.KHMER
    val elapsedMinutes = liveSession.elapsedSeconds / 60L
    val elapsedRemSec = liveSession.elapsedSeconds % 60L
    val timeText = String.format(Locale.US, "%02d:%02d", elapsedMinutes, elapsedRemSec)
    val speedText = SpeedCalculator.formatSpeedWithUnit(liveSession.currentSpeedKmh, speedUnit)
    val distText = String.format(Locale.US, "%.2f km", liveSession.distanceKm)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.08f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(enabled = onOpenLiveWorkout != null) {
                onOpenLiveWorkout?.invoke()
            }
            .testTag("dynamic_island_live_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                LivePulseDot(
                    color = if (isRunning) accentColor else Color(0xFFFACC15),
                    isPulsing = isRunning,
                    dotSize = 8.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.sportDisplayName(liveSession.activityType),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$speedText · $distText · $timeText",
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (liveSession.ghostConfig.isActive) {
                    Spacer(modifier = Modifier.width(6.dp))
                    val isAhead = liveSession.ghostDeltaMeters >= 0
                    val ghostBadgeColor = if (isAhead) Color(0xFF22C55E) else Color(0xFFF59E0B)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ghostBadgeColor.copy(alpha = 0.22f),
                        modifier = Modifier.testTag("dynamic_island_ghost_badge")
                    ) {
                        Text(
                            text = liveSession.formattedGhostShortBadge(isKhmer),
                            color = ghostBadgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            maxLines = 1
                        )
                    }
                }
            }

            if (onTogglePauseResume != null) {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { onTogglePauseResume() }
                        .testTag("dynamic_island_pause_resume")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isRunning) Icons.Outlined.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isRunning) "Pause workout" else "Resume workout",
                            tint = onAccentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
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
