package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PetStateEntity::class,
        WellnessLogEntity::class,
        ChatMessageEntity::class,
        CustomGameEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class VitalPetDatabase : RoomDatabase() {
    abstract fun vitalPetDao(): VitalPetDao

    companion object {
        @Volatile
        private var INSTANCE: VitalPetDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_games` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `gameType` TEXT NOT NULL,
                        `speed` TEXT NOT NULL,
                        `themeColor` TEXT NOT NULL,
                        `rewardStat` TEXT NOT NULL,
                        `durationSeconds` INTEGER NOT NULL,
                        `targetTokenLabel` TEXT NOT NULL,
                        `roundsCount` INTEGER NOT NULL,
                        `triviaPayload` TEXT NOT NULL,
                        `timesPlayed` INTEGER NOT NULL,
                        `bestScore` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): VitalPetDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitalPetDatabase::class.java,
                    "vitalpet_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
