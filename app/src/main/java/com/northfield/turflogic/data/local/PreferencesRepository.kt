package com.northfield.turflogic.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

private val Context.turfDataStore: DataStore<Preferences> by preferencesDataStore(name = "turf_prefs")

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class TurfPreferences(
    val activeZoneId: String = TurfDatabase.DEFAULT_ZONE_ID,
    val useMetric: Boolean = false,
    val dynamicColor: Boolean = false,
    val themeMode: ThemePreference = ThemePreference.SYSTEM,
    val proPreviewEnabled: Boolean = false,
    val soilTempF: Double = 54.0,
    val nPercent: Double = 24.0,
    val pPercent: Double = 0.0,
    val kPercent: Double = 6.0,
    val bagWeightLbs: Double = 45.0,
    val targetNPer1000: Double = 0.75,
    val lastSyncTimestampMs: Long = 0L,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ACTIVE_ZONE_ID = stringPreferencesKey("active_zone_id")
        val USE_METRIC = booleanPreferencesKey("use_metric")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PRO_PREVIEW_ENABLED = booleanPreferencesKey("pro_preview_enabled")
        val SOIL_TEMP_F = doublePreferencesKey("soil_temp_f")
        val N_PERCENT = doublePreferencesKey("n_percent")
        val P_PERCENT = doublePreferencesKey("p_percent")
        val K_PERCENT = doublePreferencesKey("k_percent")
        val BAG_WEIGHT_LBS = doublePreferencesKey("bag_weight_lbs")
        val TARGET_N_PER_1000 = doublePreferencesKey("target_n_per_1000")
        val LAST_SYNC_MS = stringPreferencesKey("last_sync_ms")
    }

    val preferencesFlow: Flow<TurfPreferences> = context.turfDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            TurfPreferences(
                activeZoneId = prefs[Keys.ACTIVE_ZONE_ID] ?: TurfDatabase.DEFAULT_ZONE_ID,
                useMetric = prefs[Keys.USE_METRIC] ?: false,
                dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
                themeMode = runCatching {
                    ThemePreference.valueOf(prefs[Keys.THEME_MODE] ?: ThemePreference.SYSTEM.name)
                }.getOrDefault(ThemePreference.SYSTEM),
                proPreviewEnabled = prefs[Keys.PRO_PREVIEW_ENABLED] ?: false,
                soilTempF = prefs[Keys.SOIL_TEMP_F] ?: 54.0,
                nPercent = prefs[Keys.N_PERCENT] ?: 24.0,
                pPercent = prefs[Keys.P_PERCENT] ?: 0.0,
                kPercent = prefs[Keys.K_PERCENT] ?: 6.0,
                bagWeightLbs = prefs[Keys.BAG_WEIGHT_LBS] ?: 45.0,
                targetNPer1000 = prefs[Keys.TARGET_N_PER_1000] ?: 0.75,
                lastSyncTimestampMs = prefs[Keys.LAST_SYNC_MS]?.toLongOrNull() ?: 0L,
            )
        }

    suspend fun snapshot(): TurfPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setActiveZoneId(zoneId: String) = update { it[Keys.ACTIVE_ZONE_ID] = zoneId }

    suspend fun setUseMetric(useMetric: Boolean) = update { it[Keys.USE_METRIC] = useMetric }

    suspend fun setDynamicColor(enabled: Boolean) = update { it[Keys.DYNAMIC_COLOR] = enabled }

    suspend fun setThemeMode(mode: ThemePreference) = update { it[Keys.THEME_MODE] = mode.name }

    suspend fun setProPreviewEnabled(enabled: Boolean) = update { it[Keys.PRO_PREVIEW_ENABLED] = enabled }

    suspend fun setSoilTempF(tempF: Double) = update { it[Keys.SOIL_TEMP_F] = tempF }

    suspend fun setDialSettings(
        nPercent: Double,
        pPercent: Double,
        kPercent: Double,
        bagWeightLbs: Double,
        targetNPer1000: Double,
    ) = update {
        it[Keys.N_PERCENT] = nPercent
        it[Keys.P_PERCENT] = pPercent
        it[Keys.K_PERCENT] = kPercent
        it[Keys.BAG_WEIGHT_LBS] = bagWeightLbs
        it[Keys.TARGET_N_PER_1000] = targetNPer1000
    }

    suspend fun setLastSyncMs(epochMs: Long) = update {
        it[Keys.LAST_SYNC_MS] = epochMs.toString()
    }

    private suspend fun update(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        withContext(Dispatchers.IO) {
            context.turfDataStore.edit(block)
        }
    }
}
