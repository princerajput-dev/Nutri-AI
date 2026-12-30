package com.example.nutri.data.repository

import com.example.nutri.data.local.SyncStatus
import com.example.nutri.data.local.dao.NutritionGoalDao
import com.example.nutri.data.local.entity.NutritionGoalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID

/**
 * Contract for reading and saving versioned daily nutrition goals.
 */
interface GoalsRepository {
    /**
     * Emits the goal active on [date]. Returns sensible defaults if the user
     * has not saved a custom goal yet (without fabricating meal logs).
     */
    fun observeGoalForDate(userId: String, date: LocalDate): Flow<NutritionGoalEntity>

    fun observeGoalsUpTo(userId: String, endDate: LocalDate): Flow<List<NutritionGoalEntity>>

    /**
     * Saves or updates the goal snapshot effective on [effectiveDate].
     * Updating today's goal leaves earlier dates' goals untouched.
     */
    suspend fun saveGoal(
        userId: String,
        effectiveDate: LocalDate,
        caloriesTarget: Int,
        proteinTargetGrams: Int,
        carbsTargetGrams: Int,
        fatTargetGrams: Int,
        hydrationTargetMl: Int
    ): NutritionGoalEntity
}

/**
 * Room-backed implementation of [GoalsRepository].
 */
class RoomGoalsRepository(
    private val goalDao: NutritionGoalDao,
    private val clockMillis: () -> Long = System::currentTimeMillis
) : GoalsRepository {

    override fun observeGoalForDate(
        userId: String,
        date: LocalDate
    ): Flow<NutritionGoalEntity> {
        val epochDay = date.toEpochDay()
        return goalDao.observeGoalForDate(userId = userId, dateEpochDay = epochDay)
            .map { existing -> existing ?: defaultGoal(userId = userId, effectiveFrom = epochDay) }
    }

    override fun observeGoalsUpTo(
        userId: String,
        endDate: LocalDate
    ): Flow<List<NutritionGoalEntity>> = goalDao.observeGoalsUpTo(
        userId = userId,
        endEpochDay = endDate.toEpochDay()
    )

    override suspend fun saveGoal(
        userId: String,
        effectiveDate: LocalDate,
        caloriesTarget: Int,
        proteinTargetGrams: Int,
        carbsTargetGrams: Int,
        fatTargetGrams: Int,
        hydrationTargetMl: Int
    ): NutritionGoalEntity {
        val epochDay = effectiveDate.toEpochDay()
        val existingForDay = goalDao.getGoalEffectiveOn(userId = userId, dateEpochDay = epochDay)

        val goal = NutritionGoalEntity(
            id = existingForDay?.id ?: UUID.randomUUID().toString(),
            userId = userId,
            effectiveFrom = epochDay,
            caloriesTarget = caloriesTarget.coerceIn(500, 10_000),
            proteinTargetGrams = proteinTargetGrams.coerceIn(0, 1_000),
            carbsTargetGrams = carbsTargetGrams.coerceIn(0, 2_000),
            fatTargetGrams = fatTargetGrams.coerceIn(0, 1_000),
            hydrationTargetMl = hydrationTargetMl.coerceIn(250, 10_000),
            updatedAt = clockMillis(),
            syncStatus = SyncStatus.PENDING
        )
        goalDao.upsertGoal(goal)
        return goal
    }

    companion object {
        const val DEFAULT_CALORIES_TARGET = 2200
        const val DEFAULT_PROTEIN_TARGET_G = 165
        const val DEFAULT_CARBS_TARGET_G = 248
        const val DEFAULT_FAT_TARGET_G = 61
        const val DEFAULT_HYDRATION_TARGET_ML = 2500

        fun defaultGoal(
            userId: String,
            effectiveFrom: Long = LocalDate.now().toEpochDay()
        ): NutritionGoalEntity = NutritionGoalEntity(
            id = "default_goal_$userId",
            userId = userId,
            effectiveFrom = effectiveFrom,
            caloriesTarget = DEFAULT_CALORIES_TARGET,
            proteinTargetGrams = DEFAULT_PROTEIN_TARGET_G,
            carbsTargetGrams = DEFAULT_CARBS_TARGET_G,
            fatTargetGrams = DEFAULT_FAT_TARGET_G,
            hydrationTargetMl = DEFAULT_HYDRATION_TARGET_ML,
            updatedAt = 0L,
            syncStatus = SyncStatus.SYNCED
        )
    }
}
