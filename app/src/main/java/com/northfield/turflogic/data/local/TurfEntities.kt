package com.northfield.turflogic.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.turflogic.domain.ApplicationCategory
import com.northfield.turflogic.domain.HerbicideSafetyLevel
import com.northfield.turflogic.domain.SpreaderModel
import com.northfield.turflogic.domain.TurfCultivar

@Entity(tableName = "lawn_zones")
data class LawnZoneEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val cultivarName: String = TurfCultivar.TALL_FESCUE.name,
    val areaSqFt: Double = 5000.0,
    val spreaderModelName: String = SpreaderModel.SCOTTS_BROADCAST.name,
    val annualCapOverride: Double? = null,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
) {
    fun cultivar(): TurfCultivar = runCatching { TurfCultivar.valueOf(cultivarName) }
        .getOrDefault(TurfCultivar.TALL_FESCUE)

    fun spreaderModel(): SpreaderModel = runCatching { SpreaderModel.valueOf(spreaderModelName) }
        .getOrDefault(SpreaderModel.SCOTTS_BROADCAST)
}

@Entity(
    tableName = "application_logs",
    foreignKeys = [
        ForeignKey(
            entity = LawnZoneEntity::class,
            parentColumns = ["id"],
            childColumns = ["zoneId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("zoneId"), Index("appliedAtEpochMs")],
)
data class ApplicationLogEntity(
    @PrimaryKey
    val id: String,
    val zoneId: String,
    val productName: String,
    val nPercent: Double,
    val pPercent: Double,
    val kPercent: Double,
    val targetNPer1000: Double,
    val productLbsApplied: Double,
    val spreaderSetting: String,
    val soilTempF: Double,
    val categoryName: String = ApplicationCategory.FERTILIZER.name,
    val notes: String = "",
    val appliedAtEpochMs: Long = System.currentTimeMillis(),
) {
    fun category(): ApplicationCategory = runCatching { ApplicationCategory.valueOf(categoryName) }
        .getOrDefault(ApplicationCategory.FERTILIZER)
}

@Entity(
    tableName = "weed_logs",
    foreignKeys = [
        ForeignKey(
            entity = LawnZoneEntity::class,
            parentColumns = ["id"],
            childColumns = ["zoneId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("zoneId"), Index("loggedAtEpochMs")],
)
data class WeedLogEntity(
    @PrimaryKey
    val id: String,
    val zoneId: String,
    val weedId: String,
    val weedName: String,
    val confidencePct: Int,
    val recommendedActive: String,
    val safetyLevelName: String = HerbicideSafetyLevel.TURF_SAFE.name,
    val notes: String = "",
    val isAiScan: Boolean = false,
    val loggedAtEpochMs: Long = System.currentTimeMillis(),
)
