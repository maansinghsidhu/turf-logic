package com.northfield.turflogic.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TurfAgronomyEngineTest {

    @Test
    fun `calculateNpkRate computes exact product weight and bags for 24-0-6`() {
        val result = TurfAgronomyEngine.calculateNpkRate(
            NpkCalculationInput(
                areaSqFt = 5000.0,
                nPercent = 24.0,
                pPercent = 0.0,
                kPercent = 6.0,
                bagWeightLbs = 45.0,
                targetNPer1000 = 0.75,
                ytdAppliedNPer1000 = 0.50,
                cultivar = TurfCultivar.TALL_FESCUE,
                spreaderModel = SpreaderModel.SCOTTS_BROADCAST,
            ),
        )

        assertEquals(3.125, result.productLbsPer1000, 0.001)
        assertEquals(15.625, result.totalProductLbs, 0.001)
        assertEquals(1, result.wholeBagsToBuy)
        assertEquals(29.375, result.leftoverLbs, 0.01)
        assertEquals(0.1875, result.k2oPer1000, 0.001)
        assertEquals(1.25, result.projectedAnnualNPer1000, 0.001)
        assertEquals(2.25, result.remainingAnnualNPer1000, 0.001)
        assertFalse(result.isCapExceeded)
    }

    @Test
    fun `calculateNpkRate flags annual nitrogen cap exceeded for zoysia`() {
        val result = TurfAgronomyEngine.calculateNpkRate(
            NpkCalculationInput(
                areaSqFt = 4000.0,
                nPercent = 24.0,
                pPercent = 0.0,
                kPercent = 6.0,
                bagWeightLbs = 45.0,
                targetNPer1000 = 1.0,
                ytdAppliedNPer1000 = 2.0,
                cultivar = TurfCultivar.ZOYSIA,
                spreaderModel = SpreaderModel.ECHO_RB60,
            ),
        )

        assertTrue(result.isCapExceeded)
        assertEquals(0.0, result.remainingAnnualNPer1000, 0.001)
    }

    @Test
    fun `evaluateSoilTempWindow hits 55F spring and 70F fall and 85F lockout`() {
        val springPrime = TurfAgronomyEngine.evaluateSoilTempWindow(53.0, TurfCultivar.TALL_FESCUE)
        assertEquals(SoilTempWindow.SPRING_PRE_EMERGENT_PRIME, springPrime.window)
        assertFalse(springPrime.springTriggerReached)

        val optimal = TurfAgronomyEngine.evaluateSoilTempWindow(64.0, TurfCultivar.TALL_FESCUE)
        assertEquals(SoilTempWindow.ACTIVE_GROWTH_POST_EMERGENT, optimal.window)
        assertTrue(optimal.springTriggerReached)
        assertTrue(optimal.fallPoaTriggerZone)

        val lockout = TurfAgronomyEngine.evaluateSoilTempWindow(88.0, TurfCultivar.BERMUDA)
        assertEquals(SoilTempWindow.HIGH_HEAT_LOCKOUT, lockout.window)
        assertTrue(lockout.herbicideHeatCaution)
    }

    @Test
    fun `identifyTurfCultivars matches clasping auricle to perennial ryegrass`() {
        val matches = TurfAgronomyEngine.identifyTurfCultivars(
            ligule = LiguleType.MEMBRANOUS,
            auricle = AuricleType.CLASPING,
            vernation = VernationType.FOLDED,
            habit = GrowthHabit.BUNCH,
        )

        assertEquals(listOf(TurfCultivar.PERENNIAL_RYEGRASS), matches)
    }

    @Test
    fun `evaluateWeedSafety blocks crabgrass quinclorac on St Augustine`() {
        val crabgrass = TurfCatalog.weedDatabase.first { it.id == "crabgrass" }
        val evalStAug = TurfAgronomyEngine.evaluateWeedSafety(
            weed = crabgrass,
            cultivar = TurfCultivar.ST_AUGUSTINE,
            soilOrAirTempF = 72.0,
        )
        assertEquals(HerbicideSafetyLevel.DO_NOT_APPLY, evalStAug.safetyLevel)

        val evalFescue = TurfAgronomyEngine.evaluateWeedSafety(
            weed = crabgrass,
            cultivar = TurfCultivar.TALL_FESCUE,
            soilOrAirTempF = 72.0,
        )
        assertEquals(HerbicideSafetyLevel.TURF_SAFE, evalFescue.safetyLevel)
    }

    @Test
    fun `buildSeasonalCalendar generates all 12 months`() {
        val calendar = TurfAgronomyEngine.buildSeasonalCalendar(TurfCultivar.BERMUDA)
        assertEquals(12, calendar.size)
        assertEquals("Jan", calendar.first().monthShort)
        assertEquals("Dec", calendar.last().monthShort)
    }
}
