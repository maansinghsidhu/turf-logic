package com.northfield.turflogic.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.turflogic.data.local.ApplicationLogEntity
import com.northfield.turflogic.data.local.LawnZoneEntity
import com.northfield.turflogic.domain.CsvApplicationRow
import com.northfield.turflogic.domain.CsvSanitizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

class TurfReportExporter(private val context: Context) {

    suspend fun exportCsvUri(
        zones: List<LawnZoneEntity>,
        applications: List<ApplicationLogEntity>,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val zoneMap = zones.associateBy { it.id }
            val rows = applications.map { app ->
                val zone = zoneMap[app.zoneId]
                CsvApplicationRow(
                    appliedAtEpochMs = app.appliedAtEpochMs,
                    zoneName = zone?.name ?: app.zoneId,
                    cultivarName = zone?.cultivar()?.displayName ?: "Unknown",
                    category = app.categoryName,
                    productName = app.productName,
                    nPercent = app.nPercent,
                    pPercent = app.pPercent,
                    kPercent = app.kPercent,
                    targetNPer1000 = app.targetNPer1000,
                    productLbsApplied = app.productLbsApplied,
                    spreaderSetting = app.spreaderSetting,
                    soilTempF = app.soilTempF,
                    notes = app.notes,
                )
            }
            val csvText = CsvSanitizer.formatApplicationsCsv(rows)
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "turflogic_applications.csv")
            file.writeText(csvText, Charsets.UTF_8)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }

    suspend fun exportPdfUri(
        activeZone: LawnZoneEntity,
        applications: List<ApplicationLogEntity>,
        soilTempF: Double,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(612, 792, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            val headerBg = Paint().apply { color = Color.rgb(43, 122, 62) }
            canvas.drawRect(0f, 0f, 612f, 88f, headerBg)

            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint().apply {
                color = Color.rgb(220, 240, 224)
                textSize = 11f
            }
            canvas.drawText("TurfLogic — Lawn Care & Nutrient Plan", 36f, 40f, titlePaint)
            canvas.drawText("Northfield Software LTD | Certified Agronomic Record", 36f, 62f, subPaint)

            val sectionPaint = Paint().apply {
                color = Color.rgb(20, 33, 23)
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(40, 56, 44)
                textSize = 11f
            }

            val cultivar = activeZone.cultivar()
            val ytdN = applications.filter { it.zoneId == activeZone.id }.sumOf { it.targetNPer1000 }
            var y = 122f
            canvas.drawText("Zone Summary: ${activeZone.name}", 36f, y, sectionPaint)
            y += 22f
            canvas.drawText(
                "Cultivar: ${cultivar.displayName} | Area: ${activeZone.areaSqFt.toInt()} sq ft | " +
                    "Mow Band: ${cultivar.mowMinInches}-${cultivar.mowMaxInches} in",
                36f,
                y,
                bodyPaint,
            )
            y += 18f
            canvas.drawText(
                "Annual N Applied: ${String.format(Locale.US, "%.2f", ytdN)} / " +
                    "${cultivar.annualMaxNPer1000} lb/1000 sq ft | Soil Temp: ${soilTempF.toInt()} F",
                36f,
                y,
                bodyPaint,
            )
            y += 32f
            canvas.drawText("Logged Applications (${applications.size})", 36f, y, sectionPaint)
            y += 20f

            val dateFmt = DateTimeFormatter.ISO_LOCAL_DATE.withZone(ZoneOffset.UTC)
            applications.take(22).forEach { app ->
                val date = dateFmt.format(Instant.ofEpochMilli(app.appliedAtEpochMs))
                val line = "$date | ${app.productName} (${app.nPercent.toInt()}-${app.pPercent.toInt()}-" +
                    "${app.kPercent.toInt()}) | ${String.format(Locale.US, "%.2f", app.targetNPer1000)} lb N/1k | " +
                    "${String.format(Locale.US, "%.1f", app.productLbsApplied)} lbs | Dial ${app.spreaderSetting}"
                canvas.drawText(line.take(92), 36f, y, bodyPaint)
                y += 18f
            }

            pdf.finishPage(page)
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "turflogic_nutrient_plan.pdf")
            FileOutputStream(file).use { out ->
                pdf.writeTo(out)
            }
            pdf.close()
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }
}
