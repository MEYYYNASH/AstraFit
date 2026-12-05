package com.meyastra.astrafit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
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
import com.meyastra.astrafit.ui.theme.AstraLime
import com.meyastra.astrafit.ui.theme.AstraLimeLightMode

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Default.Home, Icons.Outlined.Home, "nav_tab_home"),
    ACTIVITY("Activity", Icons.Default.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_tab_activity"),
    MAP("Map", Icons.Default.Explore, Icons.Outlined.Explore, "nav_tab_map"),
    PROGRESS("Journal", Icons.Default.Insights, Icons.Outlined.Insights, "nav_tab_progress"),
    PROFILE("Profile", Icons.Default.Person, Icons.Outlined.Person, "nav_tab_profile")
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
    val capsuleColor = if (isDark) Color(0xFF171A15) else Color(0xFF181A17)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Sleek Floating Capsule HOMEBAR with spring active indicator
            Surface(
                shape = RoundedCornerShape(50),
                color = capsuleColor,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .height(64.dp)
                    .weight(1f, fill = false)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        val circleColor by animateColorAsState(
                            targetValue = if (isSelected) Color.White else Color.Transparent,
                            animationSpec = tween(durationMillis = 220),
                            label = "homebarCircle"
                        )
                        val iconTint by animateColorAsState(
                            targetValue = if (isSelected) Color(0xFF121411) else Color(0xFFE0E5DC),
                            animationSpec = tween(durationMillis = 220),
                            label = "homebarIcon"
                        )
                        val pillScale by animateFloatAsState(
                            targetValue = if (isSelected) 1f else 0.88f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "homebarPillScale"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.12f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "homebarIconScale"
                        )

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .graphicsLayer {
                                    scaleX = pillScale
                                    scaleY = pillScale
                                }
                                .clip(CircleShape)
                                .background(circleColor)
                                .clickable { onSelectTab(tab) }
                                .testTag(tab.tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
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

            if (onQuickActionClick != null) {
                Spacer(modifier = Modifier.width(10.dp))
                val fabInteraction = remember { MutableInteractionSource() }
                val fabPressed by fabInteraction.collectIsPressedAsState()
                val fabScale by animateFloatAsState(
                    targetValue = if (fabPressed) 0.90f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "fabScale"
                )
                val fabRotation by animateFloatAsState(
                    targetValue = if (selectedTab == AppTab.ACTIVITY) 45f else 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "fabRotation"
                )

                Surface(
                    onClick = onQuickActionClick,
                    interactionSource = fabInteraction,
                    shape = CircleShape,
                    color = AstraLime,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .size(56.dp)
                        .graphicsLayer {
                            scaleX = fabScale
                            scaleY = fabScale
                        }
                        .testTag("homebar_quick_start_fab")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Quick Start Workout",
                            tint = Color(0xFF10120F),
                            modifier = Modifier
                                .size(26.dp)
                                .graphicsLayer { rotationZ = fabRotation }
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
    NavigationRail(
        containerColor = cardColor,
        contentColor = textColor,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        AppTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            NavigationRailItem(
                selected = isSelected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = if (isDark) AstraLime else AstraLimeLightMode,
                    selectedTextColor = textColor,
                    indicatorColor = if (isDark) Color(0xFF343D2C) else Color(0xFFE4EEDB),
                    unselectedIconColor = secondaryColor,
                    unselectedTextColor = secondaryColor
                ),
                modifier = Modifier.testTag("${tab.tag}_rail")
            )
        }
    }
}
