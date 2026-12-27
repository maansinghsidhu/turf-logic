package com.northfield.turflogic.ui

import androidx.test.core.app.ApplicationProvider
import com.northfield.turflogic.TurfLogicApplication
import com.northfield.turflogic.domain.AppTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TurfLogicViewModelTest {

    @Test
    fun `enabling pro preview unlocks offline AI weed scan`() = runTest {
        val app = ApplicationProvider.getApplicationContext<TurfLogicApplication>()
        val viewModel = TurfLogicViewModel(app)

        viewModel.setProPreviewEnabled(true)
        val proState = withContext(Dispatchers.Default) {
            viewModel.uiState.first { it.tier == AppTier.PRO }
        }
        assertEquals(AppTier.PRO, proState.tier)

        viewModel.runAiWeedIdentification(null)
        val aiState = withContext(Dispatchers.Default) {
            viewModel.uiState.first { it.latestAiResult != null }
        }
        assertNotNull(aiState.latestAiResult)
    }
}
