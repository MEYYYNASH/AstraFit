package com.meyastra.astrafit.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.ui.theme.AstraLime
import com.meyastra.astrafit.ui.theme.AstraLimeLightMode

enum class AppTab(val label: String, val icon: ImageVector, val tag: String) {
    HOME("Home", Icons.Default.Home, "nav_tab_home"),
    ACTIVITY("Activity", Icons.Default.FitnessCenter, "nav_tab_activity"),
    MAP("Map", Icons.Default.Map, "nav_tab_map"),
    PROGRESS("Progress", Icons.Default.Insights, "nav_tab_progress"),
    PROFILE("Profile", Icons.Default.Person, "nav_tab_profile")
}

@Composable
fun AstraFitBottomNavigation(
    selectedTab: AppTab,
    isDark: Boolean,
    cardColor: Color,
    textColor: Color,
    secondaryColor: Color,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationBar(
        containerColor = cardColor,
        contentColor = textColor,
        windowInsets = WindowInsets.navigationBars
    ) {
        AppTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        fontSize = 10.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = if (isDark) AstraLime else AstraLimeLightMode,
                    selectedTextColor = textColor,
                    indicatorColor = if (isDark) Color(0xFF343D2C) else Color(0xFFE4EEDB),
                    unselectedIconColor = secondaryColor,
                    unselectedTextColor = secondaryColor
                ),
                modifier = Modifier.testTag(tab.tag)
            )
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
            NavigationRailItem(
                selected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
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
