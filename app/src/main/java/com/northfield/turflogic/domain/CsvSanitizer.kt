package com.northfield.turflogic.domain

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object CsvSanitizer {
    private val formulaTriggers = setOf('=', '+', '-', '@', '\t', '\r')
    private const val MAX_IMPORT_BYTES = 512 * 1024
    private const val MAX_IMPORT_LINES = 500

    fun sanitizeCell(raw: String): String {
        val trimmed = raw.trimEnd()
        val safe = if (trimmed.isNotEmpty() && trimmed.first() in formulaTriggers) {
            "'$trimmed"
        } else {
            trimmed
        }
        val escaped = safe.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun formatApplicationsCsv(rows: List<CsvApplicationRow>): String {
        val header = listOf(
            "DateUTC",
            "Zone",
            "Cultivar",
            "Category",
            "Product",
            "N-P-K",
            "TargetN_lb_1000",
            "Product_lbs",
            "SpreaderSetting",
            "SoilTempF",
            "Notes",
        ).joinToString(",") { sanitizeCell(it) }

        val formatter = DateTimeFormatter.ISO_LOCAL_DATE.withZone(ZoneOffset.UTC)
        val body = rows.joinToString("\n") { row ->
            listOf(
                formatter.format(Instant.ofEpochMilli(row.appliedAtEpochMs)),
                row.zoneName,
                row.cultivarName,
                row.category,
                row.productName,
                "${row.nPercent.toInt()}-${row.pPercent.toInt()}-${row.kPercent.toInt()}",
                String.format(Locale.US, "%.2f", row.targetNPer1000),
                String.format(Locale.US, "%.1f", row.productLbsApplied),
                row.spreaderSetting,
                String.format(Locale.US, "%.0f", row.soilTempF),
                row.notes,
            ).joinToString(",") { sanitizeCell(it) }
        }
        return if (body.isEmpty()) header else "$header\n$body"
    }

    fun validateImportPayload(bytes: ByteArray): Result<String> {
        val text = if (bytes.size <= MAX_IMPORT_BYTES) bytes.toString(Charsets.UTF_8) else null
        return when {
            text == null -> Result.failure(IllegalArgumentException("Import exceeds 512 KB limit"))
            text.lineSequence().take(MAX_IMPORT_LINES + 1).count() > MAX_IMPORT_LINES ->
                Result.failure(IllegalArgumentException("Import exceeds $MAX_IMPORT_LINES line limit"))
            else -> Result.success(text)
        }
    }
}

data class CsvApplicationRow(
    val appliedAtEpochMs: Long,
    val zoneName: String,
    val cultivarName: String,
    val category: String,
    val productName: String,
    val nPercent: Double,
    val pPercent: Double,
    val kPercent: Double,
    val targetNPer1000: Double,
    val productLbsApplied: Double,
    val spreaderSetting: String,
    val soilTempF: Double,
    val notes: String,
)
