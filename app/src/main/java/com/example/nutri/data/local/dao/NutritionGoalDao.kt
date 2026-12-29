package com.example.nutri.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.nutri.data.local.SyncStatus
import com.example.nutri.data.local.entity.NutritionGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionGoalDao {

    /**
     * Emits the most recent goal effective on or before [dateEpochDay].
     * This lets past days evaluate adherence against the goal active on that day.
     */
    @Query(
        """
        SELECT * FROM nutrition_goals
        WHERE userId = :userId
          AND effectiveFrom <= :dateEpochDay
        ORDER BY effectiveFrom DESC
        LIMIT 1
        """
    )
    fun observeGoalForDate(
        userId: String,
        dateEpochDay: Long
    ): Flow<NutritionGoalEntity?>

    @Query(
        """
        SELECT * FROM nutrition_goals
        WHERE userId = :userId
          AND effectiveFrom = :dateEpochDay
        LIMIT 1
        """
    )
    suspend fun getGoalEffectiveOn(
        userId: String,
        dateEpochDay: Long
    ): NutritionGoalEntity?

    @Upsert
    suspend fun upsertGoal(goal: NutritionGoalEntity)

    @Query(
        """
        SELECT * FROM nutrition_goals
        WHERE userId = :userId
          AND syncStatus = :status
        ORDER BY updatedAt ASC
        """
    )
    suspend fun getGoalsBySyncStatus(
        userId: String,
        status: SyncStatus = SyncStatus.PENDING
    ): List<NutritionGoalEntity>
}
