package com.example.nutri.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.nutri.data.local.dao.AgendaItemDao
import com.example.nutri.data.local.dao.MealDao
import com.example.nutri.data.local.dao.NutritionGoalDao
import com.example.nutri.data.local.dao.WaterEntryDao
import com.example.nutri.data.local.entity.AgendaItemEntity
import com.example.nutri.data.local.entity.MealEntity
import com.example.nutri.data.local.entity.NutritionGoalEntity
import com.example.nutri.data.local.entity.WaterEntryEntity

/**
 * Local SQLite database for Nutri AI (offline-first source of truth).
 *
 * Version history:
 * - v1: `meals`, `nutrition_goals`
 * - v2: `water_entries` (via [MIGRATION_1_2])
 * - v3: `agenda_items` (via [MIGRATION_2_3])
 */
@Database(
    entities = [
        MealEntity::class,
        NutritionGoalEntity::class,
        WaterEntryEntity::class,
        AgendaItemEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class NutriDatabase : RoomDatabase() {

    abstract fun mealDao(): MealDao
    abstract fun nutritionGoalDao(): NutritionGoalDao
    abstract fun waterEntryDao(): WaterEntryDao
    abstract fun agendaItemDao(): AgendaItemDao

    companion object {
        private const val DATABASE_NAME = "nutri.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `water_entries` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `amountMl` INTEGER NOT NULL,
                        `recordedAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `syncStatus` TEXT NOT NULL,
                        `isDeleted` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_water_entries_userId_recordedAt` ON `water_entries` (`userId`, `recordedAt`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_water_entries_userId_syncStatus` ON `water_entries` (`userId`, `syncStatus`)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `agenda_items` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `typeLabel` TEXT NOT NULL,
                        `plannedDateEpochDay` INTEGER NOT NULL,
                        `timeMinutesOfDay` INTEGER,
                        `durationMinutes` INTEGER,
                        `notes` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `linkedMealId` TEXT,
                        `updatedAt` INTEGER NOT NULL,
                        `syncStatus` TEXT NOT NULL,
                        `isDeleted` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_agenda_items_userId_plannedDateEpochDay` ON `agenda_items` (`userId`, `plannedDateEpochDay`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_agenda_items_userId_syncStatus` ON `agenda_items` (`userId`, `syncStatus`)"
                )
            }
        }

        @Volatile
        private var instance: NutriDatabase? = null

        fun getInstance(context: Context): NutriDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NutriDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
