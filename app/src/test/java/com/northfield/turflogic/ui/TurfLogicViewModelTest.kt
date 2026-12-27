package com.northfield.turflogic.ui

import androidx.test.core.app.ApplicationProvider
import com.northfield.turflogic.TurfLogicApplication
import com.northfield.turflogic.domain.AppTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class TurfLogicViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `enabling pro preview unlocks offline AI weed scan`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<TurfLogicApplication>()
        val viewModel = TurfLogicViewModel(app)

        viewModel.setProPreviewEnabled(true)
        val proState = withTimeout(10_000) {
            viewModel.uiState.first { it.tier == AppTier.PRO }
        }
        assertEquals(AppTier.PRO, proState.tier)

        viewModel.runAiWeedIdentification(null)
        val aiState = withTimeout(10_000) {
            viewModel.uiState.first { it.latestAiResult != null }
        }
        assertNotNull(aiState.latestAiResult)
    }
}
