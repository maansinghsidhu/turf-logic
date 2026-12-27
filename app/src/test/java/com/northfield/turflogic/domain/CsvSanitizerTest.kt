package com.northfield.turflogic.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvSanitizerTest {

    @Test
    fun `sanitizeCell neutralizes formula injection prefixes`() {
        assertEquals("\"'=CMD('calc')\"", CsvSanitizer.sanitizeCell("=CMD('calc')"))
        assertEquals("\"'+1+1\"", CsvSanitizer.sanitizeCell("+1+1"))
        assertEquals("\"'-2*3\"", CsvSanitizer.sanitizeCell("-2*3"))
        assertEquals("\"'@SUM(A1:A2)\"", CsvSanitizer.sanitizeCell("@SUM(A1:A2)"))
    }

    @Test
    fun `formatApplicationsCsv escapes notes and includes header`() {
        val csv = CsvSanitizer.formatApplicationsCsv(
            listOf(
                CsvApplicationRow(
                    appliedAtEpochMs = 1767225600000L,
                    zoneName = "=EvilZone",
                    cultivarName = "Tall Fescue",
                    category = "FERTILIZER",
                    productName = "24-0-6 Turf",
                    nPercent = 24.0,
                    pPercent = 0.0,
                    kPercent = 6.0,
                    targetNPer1000 = 0.75,
                    productLbsApplied = 15.6,
                    spreaderSetting = "5.5",
                    soilTempF = 55.0,
                    notes = "Applied \"morning\" pass",
                ),
            ),
        )
        assertTrue(csv.contains("\"'=EvilZone\""))
        assertTrue(csv.contains("\"Applied \"\"morning\"\" pass\""))
    }

    @Test
    fun `validateImportPayload enforces size and line count limits`() {
        val oversized = ByteArray(600 * 1024) { 'a'.code.toByte() }
        assertTrue(CsvSanitizer.validateImportPayload(oversized).isFailure)

        val tooManyLines = (1..600).joinToString("\n") { "line,$it" }.toByteArray()
        assertTrue(CsvSanitizer.validateImportPayload(tooManyLines).isFailure)

        val valid = "col1,col2\nval1,val2".toByteArray()
        assertTrue(CsvSanitizer.validateImportPayload(valid).isSuccess)
    }
}
