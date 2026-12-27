package com.northfield.turflogic.data

import androidx.test.core.app.ApplicationProvider
import com.northfield.turflogic.data.ai.WeedAiIdentifier
import com.northfield.turflogic.data.local.LawnZoneEntity
import com.northfield.turflogic.data.local.TurfPreferences
import com.northfield.turflogic.data.sync.CloudSyncRepository
import com.northfield.turflogic.domain.TurfCultivar
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WeedAiAndSyncFallbackTest {

    @Test
    fun `WeedAiIdentifier returns deterministic offline preview when unprovisioned`() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val identifier = WeedAiIdentifier(context)

        val result = identifier.identifyFromUri(
            imageUri = null,
            activeCultivar = TurfCultivar.ST_AUGUSTINE,
            soilTempF = 72.0,
        )

        assertTrue(result.isOfflinePreview)
        assertTrue(result.turfSafetyStatus.contains("DO NOT APPLY"))
        assertTrue(result.confidencePercent > 0)
    }

    @Test
    fun `CloudSyncRepository degrades cleanly offline when Firebase is uninitialized`() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val repo = CloudSyncRepository(context)

        val account = repo.currentAccountState()
        assertFalse(account.isSignedIn)

        val syncRes = repo.syncSnapshot(
            zones = listOf(LawnZoneEntity(id = "z1", name = "Front Lawn")),
            applications = emptyList(),
            weedLogs = emptyList(),
            preferences = TurfPreferences(),
        )
        assertTrue(syncRes.isSuccess)
    }
}
