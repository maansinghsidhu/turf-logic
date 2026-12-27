package com.northfield.turflogic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.northfield.turflogic.domain.AppTier
import com.northfield.turflogic.domain.WeedAiAnalysis
import com.northfield.turflogic.ui.TurfUiState
import com.northfield.turflogic.ui.screens.FieldKeyScreen
import com.northfield.turflogic.ui.theme.TurfLogicTheme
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
            val ready = composeRule.onAllNodesWithTag("btn_target_n_plus").fetchSemanticsNodes().isNotEmpty()
            if (!ready) Thread.sleep(25)
            ready
        }

        composeRule.onNodeWithTag("dial_canvas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_target_n_plus").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_target_n_value").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_almanac").performClick()
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            val ready = composeRule.onAllNodesWithTag("soil_temp_gauge_canvas").fetchSemanticsNodes().isNotEmpty()
            if (!ready) Thread.sleep(25)
            ready
        }
        composeRule.onNodeWithTag("soil_temp_gauge_canvas").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_field_key").performClick()
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            val ready = composeRule.onAllNodesWithTag("input_weed_search").fetchSemanticsNodes().isNotEmpty()
            if (!ready) Thread.sleep(25)
            ready
        }
        composeRule.onNodeWithTag("input_weed_search").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            val ready = composeRule.onAllNodesWithTag("switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
            if (!ready) Thread.sleep(25)
            ready
        }
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            val found = composeRule.onAllNodesWithText("PRO").fetchSemanticsNodes().isNotEmpty()
            if (!found) Thread.sleep(25)
            found
        }
        composeRule.onNodeWithTag("badge_tier_header").assertIsDisplayed()
    }
}

@RunWith(RobolectricTestRunner::class)
class FieldKeyScreenComposeTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun proAiScannerSegmentDisplaysResultCardOnSampleScan() {
        rule.setContent {
            TurfLogicTheme {
                var uiState by remember {
                    mutableStateOf(TurfUiState(isLoading = false, tier = AppTier.PRO))
                }
                FieldKeyScreen(
                    state = uiState,
                    onUpdateFilter = {},
                    onLogWeedObservation = {},
                    onRunAiScan = {
                        uiState = uiState.copy(
                            latestAiResult = WeedAiAnalysis(
                                identifiedName = "Annual Bluegrass (Poa annua)",
                                botanicalName = "Poa annua",
                                isDesirableTurf = false,
                                confidencePercent = 88,
                                diagnosticClues = "Offline preview",
                                safeControlOption = "Ethofumesate",
                                turfSafetyStatus = "TURF-SAFE",
                                isOfflinePreview = true,
                            ),
                        )
                    },
                    onOpenPaywall = {},
                )
            }
        }

        rule.onNodeWithTag("seg_ai_weed_id").performClick()
        rule.onNodeWithTag("btn_run_ai_sample_scan").performScrollTo().assertIsDisplayed().performClick()
        rule.onNodeWithTag("card_ai_result").performScrollTo().assertIsDisplayed()
    }
}
