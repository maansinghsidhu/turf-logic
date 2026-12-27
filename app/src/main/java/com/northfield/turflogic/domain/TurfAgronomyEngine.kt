package com.northfield.turflogic.domain

import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object TurfAgronomyEngine {
    const val SQ_FT_PER_1000 = 1000.0
    const val LB_PER_1000_TO_KG_PER_100_SQM = 0.488243
    const val LBS_TO_KG = 0.45359237
    const val SQ_M_TO_SQ_FT = 10.7639104
    const val SPRING_PRE_EMERGENT_SOIL_F = 55.0
    const val FALL_POA_PRE_EMERGENT_SOIL_F = 70.0
    const val HERBICIDE_HEAT_CAUTION_F = 85.0

    fun calculateNpkRate(input: NpkCalculationInput): NpkCalculationResult {
        val safeArea = max(0.0, input.areaSqFt)
        val safeBagWeight = max(1.0, input.bagWeightLbs)
        val safeN = input.nPercent.coerceIn(0.0, 100.0)
        val safeP = input.pPercent.coerceIn(0.0, 100.0)
        val safeK = input.kPercent.coerceIn(0.0, 100.0)
        val safeTargetN = input.targetNPer1000.coerceIn(0.0, 3.0)
        val safeYtdN = max(0.0, input.ytdAppliedNPer1000)

        val productLbsPer1000 = if (safeN > 0.0) safeTargetN / (safeN / 100.0) else 0.0
        val productKgPer100SqM = productLbsPer1000 * LB_PER_1000_TO_KG_PER_100_SQM
        val totalProductLbs = productLbsPer1000 * (safeArea / SQ_FT_PER_1000)
        val totalProductKg = totalProductLbs * LBS_TO_KG
        val bagsNeeded = if (totalProductLbs > 0.0) totalProductLbs / safeBagWeight else 0.0
        val wholeBagsToBuy = if (totalProductLbs > 0.0) ceil(bagsNeeded).toInt() else 0
        val leftoverLbs = max(0.0, (wholeBagsToBuy * safeBagWeight) - totalProductLbs)

        val p2o5Per1000 = productLbsPer1000 * (safeP / 100.0)
        val k2oPer1000 = productLbsPer1000 * (safeK / 100.0)
        val spreaderSetting = estimateSpreaderSetting(input.spreaderModel, productLbsPer1000)

        val projectedAnnualN = safeYtdN + safeTargetN
        val maxAnnualN = input.cultivar.annualMaxNPer1000
        val remainingAnnualN = max(0.0, maxAnnualN - projectedAnnualN)
        val capFraction = if (maxAnnualN > 0.0) {
            (projectedAnnualN / maxAnnualN).toFloat().coerceIn(0f, 1.5f)
        } else {
            0f
        }
        val isCapExceeded = projectedAnnualN > maxAnnualN + 0.001
        val isNearCapWarning = !isCapExceeded && projectedAnnualN >= maxAnnualN * 0.85

        return NpkCalculationResult(
            productLbsPer1000 = productLbsPer1000,
            productKgPer100SqM = productKgPer100SqM,
            totalProductLbs = totalProductLbs,
            totalProductKg = totalProductKg,
            bagsNeeded = bagsNeeded,
            wholeBagsToBuy = wholeBagsToBuy,
            leftoverLbs = leftoverLbs,
            p2o5Per1000 = p2o5Per1000,
            k2oPer1000 = k2oPer1000,
            spreaderSetting = spreaderSetting,
            projectedAnnualNPer1000 = projectedAnnualN,
            remainingAnnualNPer1000 = remainingAnnualN,
            annualCapFraction = capFraction,
            isCapExceeded = isCapExceeded,
            isNearCapWarning = isNearCapWarning,
        )
    }

    fun estimateSpreaderSetting(model: SpreaderModel, productLbsPer1000: Double): String {
        if (productLbsPer1000 <= 0.05) return "Closed"
        val normalized = (productLbsPer1000 / 8.0).coerceIn(0.12, 1.0)
        val rawSetting = when (model) {
            SpreaderModel.SCOTTS_BROADCAST -> 2.5 + normalized * 8.0
            SpreaderModel.SCOTTS_DROP -> 3.0 + normalized * 9.5
            SpreaderModel.ECHO_RB60 -> 2.0 + normalized * 5.5
            SpreaderModel.LESCO_ROTARY -> 7.0 + normalized * 11.0
            SpreaderModel.EARTHWAY_2600 -> 8.0 + normalized * 14.0
        }
        val clamped = rawSetting.coerceIn(model.dialStep, model.maxDial)
        val stepped = (clamped / model.dialStep).roundToInt() * model.dialStep
        return if (model.dialStep >= 1.0) {
            stepped.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.1f", stepped)
        }
    }

    fun evaluateSoilTempWindow(soilTempF: Double, cultivar: TurfCultivar): SoilWindowAdvice {
        val springReached = soilTempF >= SPRING_PRE_EMERGENT_SOIL_F
        val fallPoaZone = soilTempF in (SPRING_PRE_EMERGENT_SOIL_F + 2.0)..FALL_POA_PRE_EMERGENT_SOIL_F
        val heatCaution = soilTempF >= HERBICIDE_HEAT_CAUTION_F
        val isWarm = cultivar.seasonType == TurfSeasonType.WARM_SEASON

        return when {
            soilTempF < 50.0 -> SoilWindowAdvice(
                window = SoilTempWindow.DORMANT,
                soilTempF = soilTempF,
                springTriggerReached = false,
                fallPoaTriggerZone = false,
                herbicideHeatCaution = false,
                headlineKey = "dormant",
                guidanceText = if (isWarm) {
                    "Soil below 50°F: ${cultivar.displayName} is dormant. Skip N; prep spring pre-emergent."
                } else {
                    "Soil below 50°F: Minimal root uptake. Hold fertilizer until spring soil reaches 50–55°F."
                },
            )
            soilTempF < SPRING_PRE_EMERGENT_SOIL_F -> SoilWindowAdvice(
                window = SoilTempWindow.SPRING_PRE_EMERGENT_PRIME,
                soilTempF = soilTempF,
                springTriggerReached = false,
                fallPoaTriggerZone = false,
                herbicideHeatCaution = false,
                headlineKey = "spring_pre_emergent",
                guidanceText = "50–55°F Prime Pre-Emergent Window: Apply prodiamine or dithiopyr " +
                    "before 55°F crabgrass germination.",
            )
            soilTempF <= FALL_POA_PRE_EMERGENT_SOIL_F -> SoilWindowAdvice(
                window = SoilTempWindow.ACTIVE_GROWTH_POST_EMERGENT,
                soilTempF = soilTempF,
                springTriggerReached = true,
                fallPoaTriggerZone = fallPoaZone,
                herbicideHeatCaution = false,
                headlineKey = "active_growth",
                guidanceText = "55–70°F Optimal Turf Window: Safe for post-emergent spot sprays; " +
                    "fall Poa annua pre-emergent target at 70°F falling.",
            )
            soilTempF < HERBICIDE_HEAT_CAUTION_F -> SoilWindowAdvice(
                window = SoilTempWindow.HEAT_VOLATILITY_CAUTION,
                soilTempF = soilTempF,
                springTriggerReached = springReached,
                fallPoaTriggerZone = false,
                herbicideHeatCaution = false,
                headlineKey = "heat_caution",
                guidanceText = if (isWarm) {
                    "70–84°F: Peak ${cultivar.displayName} growth window. Maintain mowing frequency and N/Fe."
                } else {
                    "70–84°F: ${cultivar.displayName} heat stress rising—raise mow height and avoid heavy N."
                },
            )
            else -> SoilWindowAdvice(
                window = SoilTempWindow.HIGH_HEAT_LOCKOUT,
                soilTempF = soilTempF,
                springTriggerReached = springReached,
                fallPoaTriggerZone = false,
                herbicideHeatCaution = heatCaution,
                headlineKey = "heat_lockout",
                guidanceText = "85°F+ Herbicide Lockout: Avoid 2,4-D, dicamba, and triclopyr esters " +
                    "due to turf injury and vapor drift.",
            )
        }
    }

    fun identifyTurfCultivars(
        ligule: LiguleType?,
        auricle: AuricleType?,
        vernation: VernationType?,
        habit: GrowthHabit?,
    ): List<TurfCultivar> {
        return TurfCultivar.entries.filter { cultivar ->
            (ligule == null || cultivar.ligule == ligule) &&
                (auricle == null || cultivar.auricle == auricle) &&
                (vernation == null || cultivar.vernation == vernation) &&
                (habit == null || cultivar.primaryHabit == habit)
        }
    }

    fun evaluateWeedSafety(
        weed: WeedSpecies,
        cultivar: TurfCultivar,
        soilOrAirTempF: Double,
    ): WeedSafetyEvaluation {
        val tempCaution = soilOrAirTempF >= HERBICIDE_HEAT_CAUTION_F
        val isWarm = cultivar.seasonType == TurfSeasonType.WARM_SEASON
        val activeChoice = if (isWarm) weed.warmSeasonActive else weed.coolSeasonActive

        return when {
            cultivar == TurfCultivar.ST_AUGUSTINE && weed.stAugustineSensitive -> {
                val stAugOption = if (weed.id == "crabgrass" || weed.id == "goosegrass") {
                    "Pre-emergent Prodiamine / Pendimethalin only (or hand pull)"
                } else {
                    "Atrazine (dormant/label rate) or hand removal"
                }
                WeedSafetyEvaluation(
                    weed = weed,
                    safetyLevel = HerbicideSafetyLevel.DO_NOT_APPLY,
                    recommendedActive = stAugOption,
                    safetyReason = "Standard quinclorac/2,4-D/MSMA rates injure St. Augustinegrass stolons.",
                    temperatureWarning = tempCaution,
                )
            }
            tempCaution -> WeedSafetyEvaluation(
                weed = weed,
                safetyLevel = HerbicideSafetyLevel.CAUTION_SPOT,
                recommendedActive = activeChoice,
                safetyReason = "85°F+ heat caution: delay broadcast sprays until cooler morning (<80°F).",
                temperatureWarning = true,
            )
            isCultivarCaution(weed, cultivar) -> WeedSafetyEvaluation(
                weed = weed,
                safetyLevel = HerbicideSafetyLevel.CAUTION_SPOT,
                recommendedActive = activeChoice,
                safetyReason = "Spot-treat at label rate; temporary discoloration possible on " +
                    "${cultivar.displayName}.",
                temperatureWarning = false,
            )
            else -> WeedSafetyEvaluation(
                weed = weed,
                safetyLevel = HerbicideSafetyLevel.TURF_SAFE,
                recommendedActive = activeChoice,
                safetyReason = "Labeled safe for established ${cultivar.displayName} under 85°F.",
                temperatureWarning = false,
            )
        }
    }

    private fun isCultivarCaution(weed: WeedSpecies, cultivar: TurfCultivar): Boolean {
        val warmCaution = (cultivar == TurfCultivar.BERMUDA && weed.bermudaCaution) ||
            (cultivar == TurfCultivar.ZOYSIA && weed.zoysiaCaution)
        val coolCaution = cultivar.seasonType == TurfSeasonType.COOL_SEASON && weed.coolSeasonSensitive
        return warmCaution || coolCaution
    }

    fun buildSeasonalCalendar(cultivar: TurfCultivar): List<SeasonalTaskItem> {
        val months = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
        )
        val mowText = "${cultivar.mowMinInches}–${cultivar.mowMaxInches} in"
        val isWarm = cultivar.seasonType == TurfSeasonType.WARM_SEASON
        val perActiveSplit = (cultivar.annualMaxNPer1000 / max(1, cultivar.activeMonths.size)).let {
            (it * 20.0).roundToInt() / 20.0
        }

        return months.mapIndexed { index, shortName ->
            val monthNum = index + 1
            val isActive = monthNum in cultivar.activeMonths
            SeasonalTaskItem(
                monthNumber = monthNum,
                monthShort = shortName,
                mowHeightText = mowText,
                primaryAction = seasonalActionForMonth(monthNum, isWarm),
                nitrogenTargetLbs = if (isActive) min(1.0, perActiveSplit) else 0.0,
                isActiveGrowthMonth = isActive,
            )
        }
    }

    private fun seasonalActionForMonth(monthNum: Int, isWarm: Boolean): String {
        val warmActions = mapOf(
            1 to "Dormant check & soil test",
            2 to "Dormant check & soil test",
            3 to "Spring pre-emergent at 55°F soil",
            4 to "Second pre-emergent split",
            5 to "Green-up N feed & scalp check",
            6 to "Peak N & core aerate",
            7 to "Summer N + iron foliar",
            8 to "Late summer N & armyworm watch",
            9 to "Fall pre-emergent at 70°F falling",
            10 to "Potassium winterizer (0-0-50)",
            11 to "Dormancy transition",
            12 to "Clean equipment & review annual N log",
        )
        val coolActions = mapOf(
            1 to "Winter snow-mold watch",
            2 to "Winter snow-mold watch",
            3 to "Early pre-emergent & light N",
            4 to "Spring growth feed & mow",
            5 to "Late spring broadleaf spot check",
            6 to "Raise mow height for summer",
            7 to "Heat defense: iron & deep water",
            8 to "Prep fall aeration & overseed",
            9 to "Core aerate, overseed & starter N",
            10 to "Peak fall root-builder N",
            11 to "Late fall winterizer N",
            12 to "Clean equipment & review annual N log",
        )
        val table = if (isWarm) warmActions else coolActions
        return table[monthNum] ?: "Inspect turf & log observations"
    }

    fun fahrenheitToCelsius(tempF: Double): Double = (tempF - 32.0) * 5.0 / 9.0
    fun sqFtToSqM(sqFt: Double): Double = sqFt / SQ_M_TO_SQ_FT
    fun sqMToSqFt(sqM: Double): Double = sqM * SQ_M_TO_SQ_FT
}
