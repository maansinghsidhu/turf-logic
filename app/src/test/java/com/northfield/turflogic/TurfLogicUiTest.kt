package com.northfield.turflogic

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TurfLogicUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun fullTabNavigationAndOfflineWorkflowRenderCleanly() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("btn_target_n_plus").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("dial_canvas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_target_n_plus").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_target_n_value").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_almanac").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("soil_temp_gauge_canvas").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("soil_temp_gauge_canvas").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_field_key").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("input_weed_search").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("input_weed_search").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            val found = composeRule.onAllNodesWithText("PRO").fetchSemanticsNodes().isNotEmpty()
            if (!found) Thread.sleep(25)
            found
        }

        composeRule.onNodeWithTag("nav_field_key").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("seg_ai_weed_id").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("seg_ai_weed_id").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("btn_run_ai_sample_scan").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_run_ai_sample_scan").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            val found = composeRule.onAllNodesWithTag("card_ai_result").fetchSemanticsNodes().isNotEmpty()
            if (!found) Thread.sleep(25)
            found
        }
        composeRule.onNodeWithTag("card_ai_result").performScrollTo().assertIsDisplayed()
    }
}
