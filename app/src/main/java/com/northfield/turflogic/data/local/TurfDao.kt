package com.northfield.turflogic.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TurfDao {
    @Query("SELECT * FROM lawn_zones ORDER BY updatedAtEpochMs ASC")
    fun observeZones(): Flow<List<LawnZoneEntity>>

    @Query("SELECT * FROM lawn_zones ORDER BY updatedAtEpochMs ASC")
    suspend fun getAllZonesOnce(): List<LawnZoneEntity>

    @Query("SELECT COUNT(*) FROM lawn_zones")
    suspend fun countZones(): Int

    @Upsert
    suspend fun upsertZone(zone: LawnZoneEntity)

    @Query("DELETE FROM lawn_zones WHERE id = :zoneId")
    suspend fun deleteZone(zoneId: String)

    @Query("SELECT * FROM application_logs ORDER BY appliedAtEpochMs DESC")
    fun observeAllApplications(): Flow<List<ApplicationLogEntity>>

    @Query("SELECT * FROM application_logs WHERE zoneId = :zoneId ORDER BY appliedAtEpochMs DESC")
    fun observeApplicationsForZone(zoneId: String): Flow<List<ApplicationLogEntity>>

    @Query("SELECT * FROM application_logs ORDER BY appliedAtEpochMs DESC")
    suspend fun getAllApplicationsOnce(): List<ApplicationLogEntity>

    @Upsert
    suspend fun upsertApplication(log: ApplicationLogEntity)

    @Query("DELETE FROM application_logs WHERE id = :logId")
    suspend fun deleteApplication(logId: String)

    @Query("SELECT * FROM weed_logs ORDER BY loggedAtEpochMs DESC")
    fun observeAllWeedLogs(): Flow<List<WeedLogEntity>>

    @Query("SELECT * FROM weed_logs ORDER BY loggedAtEpochMs DESC")
    suspend fun getAllWeedLogsOnce(): List<WeedLogEntity>

    @Upsert
    suspend fun upsertWeedLog(log: WeedLogEntity)

    @Query("DELETE FROM weed_logs WHERE id = :logId")
    suspend fun deleteWeedLog(logId: String)
}
