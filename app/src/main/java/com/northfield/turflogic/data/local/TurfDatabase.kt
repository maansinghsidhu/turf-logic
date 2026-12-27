package com.northfield.turflogic.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LawnZoneEntity::class,
        ApplicationLogEntity::class,
        WeedLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class TurfDatabase : RoomDatabase() {
    abstract fun turfDao(): TurfDao

    companion object {
        const val DEFAULT_ZONE_ID = "primary_lawn"

        @Volatile
        private var instance: TurfDatabase? = null

        fun getInstance(context: Context): TurfDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TurfDatabase::class.java,
                    "turf_logic.db",
                ).build().also { instance = it }
            }
        }
    }
}
