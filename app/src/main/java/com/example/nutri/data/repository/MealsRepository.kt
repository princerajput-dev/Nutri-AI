package com.example.nutri.data.repository

import com.example.nutri.data.local.SyncStatus
import com.example.nutri.data.local.dao.MealDao
import com.example.nutri.data.local.entity.MealEntity
import com.example.nutri.data.model.MealType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/**
 * Contract for reading and mutating meal entries.
 *
 * Keeps Room details out of ViewModels and makes it straightforward to layer
 * WorkManager sync triggers or test doubles later.
 */
interface MealsRepository {
    fun observeMealsForDate(userId: String, date: LocalDate): Flow<List<MealEntity>>

    fun observeMealsInRange(
        userId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<MealEntity>>

    suspend fun addMeal(
        userId: String,
        name: String,
        mealType: MealType,
        servingSize: String,
        calories: Int,
        proteinGrams: Int,
        carbsGrams: Int,
        fatGrams: Int,
        consumedAt: Long = System.currentTimeMillis()
    ): MealEntity

    suspend fun updateMeal(meal: MealEntity)

    suspend fun deleteMeal(mealId: String)
}

/**
 * Room-backed offline-first implementation of [MealsRepository].
 *
 * Every local write marks the record [SyncStatus.PENDING] and stamps
 * `updatedAt` so the future WorkManager sync worker knows what to upload.
 */
class RoomMealsRepository(
    private val mealDao: MealDao,
    private val zoneId: () -> ZoneId = ZoneId::systemDefault,
    private val clockMillis: () -> Long = System::currentTimeMillis
) : MealsRepository {

    override fun observeMealsForDate(userId: String, date: LocalDate): Flow<List<MealEntity>> {
        val zone = zoneId()
        val startOfDayMillis = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val endOfDayMillis = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return mealDao.observeMealsForDay(
            userId = userId,
            startOfDayMillis = startOfDayMillis,
            endOfDayMillis = endOfDayMillis
        )
    }

    override fun observeMealsInRange(
        userId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<MealEntity>> {
        val zone = zoneId()
        val startMillis = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMillis = endDate.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return mealDao.observeMealsInRange(
            userId = userId,
            startMillis = startMillis,
            endMillis = endMillis
        )
    }

    override suspend fun addMeal(
        userId: String,
        name: String,
        mealType: MealType,
        servingSize: String,
        calories: Int,
        proteinGrams: Int,
        carbsGrams: Int,
        fatGrams: Int,
        consumedAt: Long
    ): MealEntity {
        val meal = MealEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            name = name.trim(),
            mealType = mealType,
            servingSize = servingSize.trim().ifEmpty { "1 serving" },
            calories = calories.coerceAtLeast(0),
            proteinGrams = proteinGrams.coerceAtLeast(0),
            carbsGrams = carbsGrams.coerceAtLeast(0),
            fatGrams = fatGrams.coerceAtLeast(0),
            consumedAt = consumedAt,
            updatedAt = clockMillis(),
            syncStatus = SyncStatus.PENDING,
            isDeleted = false
        )
        mealDao.upsertMeal(meal)
        return meal
    }

    override suspend fun updateMeal(meal: MealEntity) {
        val updated = meal.copy(
            name = meal.name.trim(),
            servingSize = meal.servingSize.trim().ifEmpty { "1 serving" },
            calories = meal.calories.coerceAtLeast(0),
            proteinGrams = meal.proteinGrams.coerceAtLeast(0),
            carbsGrams = meal.carbsGrams.coerceAtLeast(0),
            fatGrams = meal.fatGrams.coerceAtLeast(0),
            updatedAt = clockMillis(),
            syncStatus = SyncStatus.PENDING,
            isDeleted = false
        )
        mealDao.upsertMeal(updated)
    }

    override suspend fun deleteMeal(mealId: String) {
        mealDao.softDeleteMeal(
            id = mealId,
            updatedAt = clockMillis(),
            syncStatus = SyncStatus.PENDING
        )
    }
}
