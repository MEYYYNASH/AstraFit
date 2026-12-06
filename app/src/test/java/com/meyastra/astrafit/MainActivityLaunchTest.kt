package com.meyastra.astrafit

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.meyastra.astrafit.ui.theme.AstraAppearancePrefs
import com.meyastra.astrafit.ui.theme.AstraThemePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
    fun firstTimeOnboarding_selectsFocusAndThemeThenEntersHome() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        AstraAppearancePrefs.setOnboardingCompleted(context, false)
        AstraAppearancePrefs.saveTheme(context, AstraThemePreset.LIME_STUDIO)

        composeRule.setContent {
            AstraFitRootApp(forceLocalOfflineMode = true, skipOnboardingForTest = false)
        }
        composeRule.waitForIdle()

        // Step 1: Focus & Activities squircle selector
        composeRule.onNodeWithTag("onboarding_focus_step").assertExists()
        composeRule.onNodeWithTag("onboarding_personalize_button").assertExists()
        composeRule.onNodeWithTag("onboarding_next_button").performClick()
        composeRule.waitForIdle()

        // Step 2: 8-Theme visual gallery
        composeRule.onNodeWithTag("onboarding_theme_step").assertExists()
        composeRule.onNodeWithTag("theme_preset_midnight_cyan").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Finish setup and enter Home
        composeRule.onNodeWithTag("onboarding_finish_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_screen_column").assertExists()
        assertEquals(AstraThemePreset.MIDNIGHT_CYAN, AstraAppearancePrefs.loadTheme(context))
        assertTrue(AstraAppearancePrefs.isOnboardingCompleted(context))
    }

    @Test
    fun localOfflineMode_rendersAllFiveTabsAndSwitchesThemesWithoutCrash() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        composeRule.setContent {
            AstraFitRootApp(forceLocalOfflineMode = true, skipOnboardingForTest = true)
        }
        composeRule.waitForIdle()

        // Home screen renders with clean Quick-Start launcher and compact Training Focus bar
        composeRule.onNodeWithTag("home_screen_column").assertExists()
        composeRule.onNodeWithTag("home_quick_start_running").assertExists()
        composeRule.onNodeWithTag("home_training_focus_card").assertExists()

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
        composeRule.onNodeWithTag("profile_theme_studio_card").assertExists()

        // Switch theme inside Profile Theme Studio
        composeRule.onNodeWithTag("theme_preset_ember_carbon").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(AstraThemePreset.EMBER_CARBON, AstraAppearancePrefs.loadTheme(context))

        composeRule.onNodeWithTag("nav_tab_home").performClick()
        composeRule.waitForIdle()

        // Open quick-log bottom sheet
        composeRule.onNodeWithTag("homebar_quick_start_fab").performClick()
        composeRule.waitForIdle()
    }
}

