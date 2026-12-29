package com.example.nutri.data.local

import androidx.room.TypeConverter
import com.example.nutri.data.model.MealType
import com.example.nutri.data.model.PlanCategory

/**
 * Room type converters for storing Kotlin enums as stable strings in SQLite.
 */
class Converters {

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus =
        runCatching { SyncStatus.valueOf(value) }.getOrDefault(SyncStatus.PENDING)

    @TypeConverter
    fun fromMealType(mealType: MealType): String = mealType.name

    @TypeConverter
    fun toMealType(value: String): MealType =
        runCatching { MealType.valueOf(value) }.getOrDefault(MealType.Lunch)

    @TypeConverter
    fun fromPlanCategory(category: PlanCategory): String = category.name

    @TypeConverter
    fun toPlanCategory(value: String): PlanCategory =
        runCatching { PlanCategory.valueOf(value) }.getOrDefault(PlanCategory.Workout)
}
