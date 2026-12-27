package com.northfield.turflogic.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.turflogic.MainActivity
import com.northfield.turflogic.R
import com.northfield.turflogic.data.local.PreferencesRepository
import com.northfield.turflogic.data.local.TurfDatabase
import com.northfield.turflogic.domain.TurfAgronomyEngine
import com.northfield.turflogic.domain.TurfCultivar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.max

private data class WidgetSnapshot(
    val zoneName: String,
    val cultivarName: String,
    val mowRange: String,
    val soilTempText: String,
    val windowBadge: String,
    val remainingNText: String,
)

class TurfWindowWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadSnapshot(context)
        provideContent {
            GlanceTheme {
                WidgetCard(context = context, snapshot = snapshot)
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): WidgetSnapshot = withContext(Dispatchers.IO) {
        val prefs = PreferencesRepository(context).snapshot()
        val dao = TurfDatabase.getInstance(context).turfDao()
        val zones = dao.getAllZonesOnce()
        val activeZone = zones.firstOrNull { it.id == prefs.activeZoneId } ?: zones.firstOrNull()
        val cultivar = activeZone?.cultivar() ?: TurfCultivar.TALL_FESCUE
        val apps = dao.getAllApplicationsOnce()
        val zoneId = activeZone?.id ?: TurfDatabase.DEFAULT_ZONE_ID
        val ytdN = apps.filter { it.zoneId == zoneId }.sumOf { it.targetNPer1000 }
        val remainingN = max(0.0, cultivar.annualMaxNPer1000 - ytdN)
        val soilAdvice = TurfAgronomyEngine.evaluateSoilTempWindow(prefs.soilTempF, cultivar)
        val windowLabel = when (soilAdvice.headlineKey) {
            "dormant" -> context.getString(R.string.widget_window_dormant)
            "spring_pre_emergent" -> context.getString(R.string.widget_window_pre_emergent)
            "active_growth" -> context.getString(R.string.widget_window_optimal)
            "heat_caution" -> context.getString(R.string.widget_window_heat_caution)
            else -> context.getString(R.string.widget_window_lockout)
        }
        val soilStr = if (prefs.useMetric) {
            "${TurfAgronomyEngine.fahrenheitToCelsius(prefs.soilTempF).toInt()}°C"
        } else {
            "${prefs.soilTempF.toInt()}°F"
        }
        WidgetSnapshot(
            zoneName = activeZone?.name ?: context.getString(R.string.default_zone_name),
            cultivarName = cultivar.displayName,
            mowRange = "${cultivar.mowMinInches}–${cultivar.mowMaxInches} in",
            soilTempText = soilStr,
            windowBadge = windowLabel,
            remainingNText = String.format(Locale.US, "%.2f lb N", remainingN),
        )
    }

    @Composable
    private fun WidgetCard(context: Context, snapshot: WidgetSnapshot) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(Color(0xFF142117)))
                .cornerRadius(16.dp)
                .clickable(actionStartActivity<MainActivity>())
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.app_name),
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF6FD185)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = snapshot.soilTempText,
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFE3AD4F)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = "${snapshot.zoneName} · ${snapshot.cultivarName}",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFE7F2E9)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = snapshot.windowBadge,
                style = TextStyle(
                    color = ColorProvider(Color(0xFFC7ECD0)),
                    fontSize = 12.sp,
                ),
                maxLines = 2,
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = context.getString(R.string.widget_mow_fmt, snapshot.mowRange),
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFAEC3B3)),
                        fontSize = 11.sp,
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = context.getString(R.string.widget_n_left_fmt, snapshot.remainingNText),
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF6FD185)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(TurfWindowWidget::class.java)
                ids.forEach { TurfWindowWidget().update(context, it) }
            }
        }
    }
}
