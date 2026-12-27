package com.northfield.turflogic.domain

import kotlinx.serialization.Serializable

enum class TurfSeasonType {
    COOL_SEASON,
    WARM_SEASON,
}

enum class LiguleType {
    MEMBRANOUS,
    FRINGE_OF_HAIRS,
    ABSENT,
}

enum class AuricleType {
    CLASPING,
    SHORT,
    ABSENT,
}

enum class VernationType {
    FOLDED,
    ROLLED,
}

enum class GrowthHabit {
    STOLONS,
    RHIZOMES,
    BUNCH,
}

data class BotanicalProfile(
    val ligule: LiguleType,
    val auricle: AuricleType,
    val vernation: VernationType,
    val primaryHabit: GrowthHabit,
    val leafTipNote: String,
)

enum class TurfCultivar(
    val displayName: String,
    val seasonType: TurfSeasonType,
    val botany: BotanicalProfile,
    val mowMinInches: Double,
    val mowMaxInches: Double,
    val annualMaxNPer1000: Double,
    val activeMonths: Set<Int>,
) {
    BERMUDA(
        displayName = "Bermudagrass",
        seasonType = TurfSeasonType.WARM_SEASON,
        botany = BotanicalProfile(
            ligule = LiguleType.FRINGE_OF_HAIRS,
            auricle = AuricleType.ABSENT,
            vernation = VernationType.FOLDED,
            primaryHabit = GrowthHabit.STOLONS,
            leafTipNote = "Pointed tip, fine-to-medium blades with both stolons and rhizomes",
        ),
        mowMinInches = 0.75,
        mowMaxInches = 2.0,
        annualMaxNPer1000 = 4.0,
        activeMonths = setOf(5, 6, 7, 8, 9),
    ),
    ZOYSIA(
        displayName = "Zoysiagrass",
        seasonType = TurfSeasonType.WARM_SEASON,
        botany = BotanicalProfile(
            ligule = LiguleType.FRINGE_OF_HAIRS,
            auricle = AuricleType.ABSENT,
            vernation = VernationType.ROLLED,
            primaryHabit = GrowthHabit.STOLONS,
            leafTipNote = "Stiff, needle-like pointed blades; dense carpet via stolons & rhizomes",
        ),
        mowMinInches = 1.0,
        mowMaxInches = 2.5,
        annualMaxNPer1000 = 2.5,
        activeMonths = setOf(5, 6, 7, 8, 9),
    ),
    ST_AUGUSTINE(
        displayName = "St. Augustinegrass",
        seasonType = TurfSeasonType.WARM_SEASON,
        botany = BotanicalProfile(
            ligule = LiguleType.FRINGE_OF_HAIRS,
            auricle = AuricleType.ABSENT,
            vernation = VernationType.FOLDED,
            primaryHabit = GrowthHabit.STOLONS,
            leafTipNote = "Broad coarse blade, pinched petiole base, boat-shaped tip",
        ),
        mowMinInches = 3.0,
        mowMaxInches = 4.0,
        annualMaxNPer1000 = 3.5,
        activeMonths = setOf(4, 5, 6, 7, 8, 9, 10),
    ),
    TALL_FESCUE(
        displayName = "Turf-Type Tall Fescue",
        seasonType = TurfSeasonType.COOL_SEASON,
        botany = BotanicalProfile(
            ligule = LiguleType.MEMBRANOUS,
            auricle = AuricleType.SHORT,
            vernation = VernationType.ROLLED,
            primaryHabit = GrowthHabit.BUNCH,
            leafTipNote = "Prominent vertical ribs on upper blade, serrated edges, bunch-type",
        ),
        mowMinInches = 3.0,
        mowMaxInches = 4.0,
        annualMaxNPer1000 = 3.5,
        activeMonths = setOf(3, 4, 5, 9, 10, 11),
    ),
    KENTUCKY_BLUEGRASS(
        displayName = "Kentucky Bluegrass",
        seasonType = TurfSeasonType.COOL_SEASON,
        botany = BotanicalProfile(
            ligule = LiguleType.MEMBRANOUS,
            auricle = AuricleType.ABSENT,
            vernation = VernationType.FOLDED,
            primaryHabit = GrowthHabit.RHIZOMES,
            leafTipNote = "Distinctive boat-shaped leaf tip with dual translucent midrib lines",
        ),
        mowMinInches = 2.5,
        mowMaxInches = 3.5,
        annualMaxNPer1000 = 4.0,
        activeMonths = setOf(4, 5, 6, 9, 10, 11),
    ),
    PERENNIAL_RYEGRASS(
        displayName = "Perennial Ryegrass",
        seasonType = TurfSeasonType.COOL_SEASON,
        botany = BotanicalProfile(
            ligule = LiguleType.MEMBRANOUS,
            auricle = AuricleType.CLASPING,
            vernation = VernationType.FOLDED,
            primaryHabit = GrowthHabit.BUNCH,
            leafTipNote = "Glossy dark-green underside, reddish stem base, narrow clasping auricles",
        ),
        mowMinInches = 2.0,
        mowMaxInches = 3.0,
        annualMaxNPer1000 = 3.5,
        activeMonths = setOf(3, 4, 5, 9, 10, 11),
    ),
    ;

    val ligule: LiguleType get() = botany.ligule
    val auricle: AuricleType get() = botany.auricle
    val vernation: VernationType get() = botany.vernation
    val primaryHabit: GrowthHabit get() = botany.primaryHabit
    val leafTipNote: String get() = botany.leafTipNote
}

enum class SpreaderModel(val displayName: String, val maxDial: Double, val dialStep: Double) {
    SCOTTS_BROADCAST("Scotts Broadcast (EdgeGuard)", 15.0, 0.5),
    SCOTTS_DROP("Scotts Drop Spreader", 18.0, 0.5),
    ECHO_RB60("Echo RB-60 Rotary", 10.0, 0.5),
    LESCO_ROTARY("Lesco Commercial Rotary", 24.0, 1.0),
    EARTHWAY_2600("EarthWay 2600A Plus", 30.0, 1.0),
}

data class NpkPreset(
    val label: String,
    val nPercent: Double,
    val pPercent: Double,
    val kPercent: Double,
    val summary: String,
)

data class NpkCalculationInput(
    val areaSqFt: Double,
    val nPercent: Double,
    val pPercent: Double,
    val kPercent: Double,
    val bagWeightLbs: Double,
    val targetNPer1000: Double,
    val ytdAppliedNPer1000: Double,
    val cultivar: TurfCultivar,
    val spreaderModel: SpreaderModel,
)

data class NpkCalculationResult(
    val productLbsPer1000: Double,
    val productKgPer100SqM: Double,
    val totalProductLbs: Double,
    val totalProductKg: Double,
    val bagsNeeded: Double,
    val wholeBagsToBuy: Int,
    val leftoverLbs: Double,
    val p2o5Per1000: Double,
    val k2oPer1000: Double,
    val spreaderSetting: String,
    val projectedAnnualNPer1000: Double,
    val remainingAnnualNPer1000: Double,
    val annualCapFraction: Float,
    val isCapExceeded: Boolean,
    val isNearCapWarning: Boolean,
)

enum class SoilTempWindow {
    DORMANT,
    SPRING_PRE_EMERGENT_PRIME,
    ACTIVE_GROWTH_POST_EMERGENT,
    HEAT_VOLATILITY_CAUTION,
    HIGH_HEAT_LOCKOUT,
}

data class SoilWindowAdvice(
    val window: SoilTempWindow,
    val soilTempF: Double,
    val springTriggerReached: Boolean,
    val fallPoaTriggerZone: Boolean,
    val herbicideHeatCaution: Boolean,
    val headlineKey: String,
    val guidanceText: String,
)

enum class HerbicideSafetyLevel {
    TURF_SAFE,
    CAUTION_SPOT,
    DO_NOT_APPLY,
}

data class WeedSpecies(
    val id: String,
    val commonName: String,
    val botanicalName: String,
    val category: String,
    val keyTraits: String,
    val coolSeasonActive: String,
    val warmSeasonActive: String,
    val stAugustineSensitive: Boolean,
    val bermudaCaution: Boolean,
    val zoysiaCaution: Boolean,
    val coolSeasonSensitive: Boolean,
    val preEmergentNote: String,
)

data class WeedSafetyEvaluation(
    val weed: WeedSpecies,
    val safetyLevel: HerbicideSafetyLevel,
    val recommendedActive: String,
    val safetyReason: String,
    val temperatureWarning: Boolean,
)

data class SeasonalTaskItem(
    val monthNumber: Int,
    val monthShort: String,
    val mowHeightText: String,
    val primaryAction: String,
    val nitrogenTargetLbs: Double,
    val isActiveGrowthMonth: Boolean,
)

enum class ApplicationCategory {
    FERTILIZER,
    PRE_EMERGENT,
    HERBICIDE,
}

enum class AppTier {
    FREE,
    PRO,
}

@Serializable
data class WeedAiAnalysis(
    val identifiedName: String,
    val botanicalName: String,
    val isDesirableTurf: Boolean,
    val confidencePercent: Int,
    val diagnosticClues: String,
    val safeControlOption: String,
    val turfSafetyStatus: String,
    val isOfflinePreview: Boolean,
)
