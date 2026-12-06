package com.meyastra.astrafit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.ui.i18n.AstraStrings
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.LocalAstraPalette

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

@Composable
fun AstraFitBottomNavigation(
    selectedTab: AppTab,
    isDark: Boolean,
    cardColor: Color,
    textColor: Color,
    secondaryColor: Color,
    onSelectTab: (AppTab) -> Unit,
    onQuickActionClick: (() -> Unit)? = null
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val reducedMotion = rememberReducedMotion()
    val capsuleColor = palette.capsuleBg
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Floating dark bottom bar with spring-sliding lime pill under active icon
            Surface(
                shape = RoundedCornerShape(50),
                color = capsuleColor,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    val slotWidth = maxWidth / tabs.size
                    val pillTargetOffset = slotWidth * selectedIndex
                    val pillOffset by animateDpAsState(
                        targetValue = pillTargetOffset,
                        animationSpec = if (reducedMotion) snap() else spring(
                            dampingRatio = 0.72f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "slidingLimePillOffset"
                    )

                    // Sliding theme accent pill indicator
                    Box(
                        modifier = Modifier
                            .offset(x = pillOffset)
                            .width(slotWidth)
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(50))
                            .background(palette.accent)
                    )

                    // Thin line tab icons
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEach { tab ->
                            val isSelected = tab == selectedTab
                            val iconTint by animateColorAsState(
                                targetValue = if (isSelected) palette.onAccent else palette.capsuleUnselectedIcon,
                                animationSpec = if (reducedMotion) snap() else tween(200),
                                label = "navIconTint"
                            )
                            val iconScale by animateFloatAsState(
                                targetValue = if (isSelected) 1.08f else 1f,
                                animationSpec = if (reducedMotion) snap() else spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "navIconScale"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { onSelectTab(tab) }
                                    )
                                    .testTag(tab.tag),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = iconTint,
                                    modifier = Modifier
                                        .size(23.dp)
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

            if (onQuickActionClick != null) {
                Spacer(modifier = Modifier.width(10.dp))
                val fabInteraction = remember { MutableInteractionSource() }
                val fabPressed by fabInteraction.collectIsPressedAsState()
                val fabScale by animateFloatAsState(
                    targetValue = if (!reducedMotion && fabPressed) 0.90f else 1f,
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
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .size(60.dp)
                        .graphicsLayer {
                            scaleX = fabScale
                            scaleY = fabScale
                        }
                        .testTag("homebar_quick_start_fab")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Log Activity",
                            tint = palette.onAccent,
                            modifier = Modifier.size(26.dp)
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
