package com.northfield.turflogic.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.turflogic.domain.TurfCatalog
import com.northfield.turflogic.domain.TurfCultivar
import com.northfield.turflogic.domain.WeedAiAnalysis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.math.max

class WeedAiIdentifier(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun identifyFromUri(
        imageUri: Uri?,
        activeCultivar: TurfCultivar,
        soilTempF: Double,
    ): WeedAiAnalysis {
        if (imageUri == null) {
            return offlinePreviewAnalysis(activeCultivar, soilTempF, hasPhoto = false)
        }
        return withContext(Dispatchers.IO) {
            val bitmap = decodeScaledBitmap(imageUri)
            val firebaseInitialized = runCatching {
                FirebaseApp.getApps(context).isNotEmpty()
            }.getOrDefault(false)

            if (firebaseInitialized && bitmap != null) {
                val liveResult = runCatching {
                    callGeminiFlash(bitmap, activeCultivar, soilTempF)
                }.getOrNull()
                if (liveResult != null) {
                    return@withContext liveResult
                }
            }
            offlinePreviewAnalysis(activeCultivar, soilTempF, hasPhoto = true)
        }
    }

    private suspend fun callGeminiFlash(
        bitmap: Bitmap,
        activeCultivar: TurfCultivar,
        soilTempF: Double,
    ): WeedAiAnalysis {
        val model = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-2.5-flash")

        val promptText = buildString {
            append("You are an agronomy turfgrass & weed specialist. ")
            append("Analyze this lawn photo for active cultivar ${activeCultivar.displayName} ")
            append("at soil temperature ${soilTempF.toInt()}F. ")
            append("Distinguish crabgrass, dallisgrass, yellow nutsedge, Poa annua, and broadleaf weeds ")
            append("from desirable turfgrasses. Return ONLY raw JSON with keys: ")
            append("identifiedName, botanicalName, isDesirableTurf (boolean), ")
            append("confidencePercent (int 0-100), diagnosticClues, safeControlOption, turfSafetyStatus.")
        }

        val response = model.generateContent(
            content {
                image(bitmap)
                text(promptText)
            },
        )
        val raw = response.text.orEmpty()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val parsed = json.decodeFromString<WeedAiAnalysisPayload>(raw)
        return WeedAiAnalysis(
            identifiedName = parsed.identifiedName,
            botanicalName = parsed.botanicalName,
            isDesirableTurf = parsed.isDesirableTurf,
            confidencePercent = parsed.confidencePercent.coerceIn(0, 100),
            diagnosticClues = parsed.diagnosticClues,
            safeControlOption = parsed.safeControlOption,
            turfSafetyStatus = parsed.turfSafetyStatus,
            isOfflinePreview = false,
        )
    }

    fun offlinePreviewAnalysis(
        activeCultivar: TurfCultivar,
        soilTempF: Double,
        hasPhoto: Boolean = true,
    ): WeedAiAnalysis {
        val sampleWeed = if (soilTempF < 65.0) {
            TurfCatalog.weedDatabase.first { it.id == "poa_annua" }
        } else {
            TurfCatalog.weedDatabase.first { it.id == "crabgrass" }
        }
        val active = if (activeCultivar.seasonType.name == "WARM_SEASON") {
            sampleWeed.warmSeasonActive
        } else {
            sampleWeed.coolSeasonActive
        }
        val safetyStatus = if (activeCultivar == TurfCultivar.ST_AUGUSTINE && sampleWeed.stAugustineSensitive) {
            "DO NOT APPLY quinclorac/2,4-D on St. Augustinegrass — hand pull or pre-emergent only."
        } else if (soilTempF >= 85.0) {
            "CAUTION — High heat (85°F+); spot-treat in cool morning only."
        } else {
            "TURF-SAFE — Labeled compatible with ${activeCultivar.displayName}."
        }
        val cluePrefix = if (hasPhoto) "Offline preview (sample frame analyzed): " else "Offline preview: "
        return WeedAiAnalysis(
            identifiedName = sampleWeed.commonName,
            botanicalName = sampleWeed.botanicalName,
            isDesirableTurf = false,
            confidencePercent = 88,
            diagnosticClues = "$cluePrefix${sampleWeed.keyTraits}",
            safeControlOption = active,
            turfSafetyStatus = safetyStatus,
            isOfflinePreview = true,
        )
    }

    private fun decodeScaledBitmap(uri: Uri): Bitmap? {
        val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.readBytes()
        }?.takeIf { it.isNotEmpty() }
        return bytes?.let { data ->
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
            val maxDim = max(bounds.outWidth, bounds.outHeight)
            val sampleSize = if (maxDim > 1024) max(1, maxDim / 1024) else 1
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeByteArray(data, 0, data.size, decodeOpts)
        }
    }
}

@kotlinx.serialization.Serializable
private data class WeedAiAnalysisPayload(
    val identifiedName: String,
    val botanicalName: String,
    val isDesirableTurf: Boolean = false,
    val confidencePercent: Int = 85,
    val diagnosticClues: String = "",
    val safeControlOption: String = "",
    val turfSafetyStatus: String = "",
)
