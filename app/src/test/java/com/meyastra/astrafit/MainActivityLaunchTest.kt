package com.meyastra.astrafit

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.meyastra.astrafit.ui.i18n.AstraLanguage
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

        // Step 2: Collapsible 18-Theme + Custom Studio visual gallery
        composeRule.onNodeWithTag("onboarding_theme_step").assertExists()
        composeRule.onNodeWithTag("toggle_theme_gallery_expand").performScrollTo().performClick()
        composeRule.waitForIdle()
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
    fun localOfflineMode_rendersAllFiveTabs_switchesKhmerAndThemes_andTestsMusicAndMapSpeed() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        AstraAppearancePrefs.saveLanguage(context, AstraLanguage.ENGLISH)

        composeRule.setContent {
            AstraFitRootApp(forceLocalOfflineMode = true, skipOnboardingForTest = true)
        }
        composeRule.waitForIdle()

        // Home screen renders with clean Quick-Start launcher and compact Training Focus bar
        composeRule.onNodeWithTag("home_screen_column").assertExists()
        composeRule.onNodeWithTag("home_quick_start_running").assertExists()
        composeRule.onNodeWithTag("home_training_focus_card").assertExists()

        // Activity screen renders Workout Music Hub & Power Songs tracker
        composeRule.onNodeWithTag("nav_tab_activity").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("workout_music_hub_card").assertExists()

        // Map screen renders Ghost Pacer selector & clean Start GPS Track card (without replay speed clutter when no route is recorded)
        composeRule.onNodeWithTag("nav_tab_map").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_start_gps_button").assertExists()
        composeRule.onNodeWithTag("ghost_pacer_selector_bar").assertExists()
        composeRule.onNodeWithTag("ghost_pacer_chip_300").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_replay_speed_0_5").assertDoesNotExist()

        composeRule.onNodeWithTag("nav_tab_progress").performClick()
        composeRule.waitForIdle()

        // Profile screen renders Khmer/English language switcher, v2.3.0 release notes in Updates card, and collapsible 18+Custom Theme Studio
        composeRule.onNodeWithTag("nav_tab_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sign_out_button").assertDoesNotExist()
        composeRule.onNodeWithTag("profile_language_card").assertExists()
        composeRule.onNodeWithTag("release_notes_v230_box").assertExists()
        composeRule.onNodeWithTag("language_option_km").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(AstraLanguage.KHMER, AstraAppearancePrefs.loadLanguage(context))

        // Expand theme gallery from compact 4-card mode to show all 19 themes
        composeRule.onNodeWithTag("profile_theme_studio_card").assertExists()
        composeRule.onNodeWithTag("toggle_theme_gallery_expand").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Switch theme inside expanded Profile Theme Studio
        composeRule.onNodeWithTag("theme_preset_ember_carbon").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(AstraThemePreset.EMBER_CARBON, AstraAppearancePrefs.loadTheme(context))

        // Hide extra themes back to compact mode
        composeRule.onNodeWithTag("toggle_theme_gallery_expand").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Switch back to English and return Home
        composeRule.onNodeWithTag("language_option_en").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_home").performClick()
        composeRule.waitForIdle()

        // Open quick-log bottom sheet
        composeRule.onNodeWithTag("homebar_quick_start_fab").performClick()
        composeRule.waitForIdle()
    }
}
