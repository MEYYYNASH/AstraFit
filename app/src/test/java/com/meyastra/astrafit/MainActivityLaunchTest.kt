package com.meyastra.astrafit

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityLaunchTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun mainActivity_createsAndResumesWithoutCrash() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        controller.pause().resume()
        controller.destroy()
    }

    @Test
    fun localOfflineMode_rendersAllFiveTabsAndQuickLogSheetWithoutCrash() {
        composeRule.setContent {
            AstraFitRootApp(forceLocalOfflineMode = true)
        }
        composeRule.waitForIdle()

        // Home screen renders
        composeRule.onNodeWithTag("home_screen_column").assertExists()

        // Navigate across all 5 bottom bar tabs
        composeRule.onNodeWithTag("nav_tab_activity").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_map").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_progress").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sign_out_button").assertDoesNotExist()

        composeRule.onNodeWithTag("nav_tab_home").performClick()
        composeRule.waitForIdle()

        // Open quick-log bottom sheet
        composeRule.onNodeWithTag("homebar_quick_start_fab").performClick()
        composeRule.waitForIdle()
    }
}
