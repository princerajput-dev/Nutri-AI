package com.example.nutri.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.nutri.data.local.SyncStatus
import com.example.nutri.data.local.entity.MealEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    /**
     * Emits active (non-deleted) meals for a user inside `[startOfDayMillis, endOfDayMillis)`.
     * Room automatically re-emits whenever the `meals` table changes.
     */
    @Query(
        """
        SELECT * FROM meals
        WHERE userId = :userId
          AND isDeleted = 0
          AND consumedAt >= :startOfDayMillis
          AND consumedAt < :endOfDayMillis
        ORDER BY consumedAt ASC
        """
    )
    fun observeMealsForDay(
        userId: String,
        startOfDayMillis: Long,
        endOfDayMillis: Long
    ): Flow<List<MealEntity>>

    /**
     * Emits active (non-deleted) meals across `[startMillis, endMillis)` for
     * date-bounded analytics (7D / 30D / 90D Insights).
     */
    @Query(
        """
        SELECT * FROM meals
        WHERE userId = :userId
          AND isDeleted = 0
          AND consumedAt >= :startMillis
          AND consumedAt < :endMillis
        ORDER BY consumedAt ASC
        """
    )
    fun observeMealsInRange(
        userId: String,
        startMillis: Long,
        endMillis: Long
    ): Flow<List<MealEntity>>

    @Query("SELECT * FROM meals WHERE id = :id AND isDeleted = 0 LIMIT 1")
    fun observeMealById(id: String): Flow<MealEntity?>

    @Query("SELECT * FROM meals WHERE id = :id LIMIT 1")
    suspend fun getMealById(id: String): MealEntity?

    /**
     * Inserts a new meal or updates an existing one with the same primary key.
     */
    @Upsert
    suspend fun upsertMeal(meal: MealEntity)

    /**
     * Soft-deletes a meal using a tombstone flag so offline sync can propagate
     * the deletion to Firestore instead of letting another device resurrect it.
     */
    @Query(
        """
        UPDATE meals
        SET isDeleted = 1,
            updatedAt = :updatedAt,
            syncStatus = :syncStatus
        WHERE id = :id
        """
    )
    suspend fun softDeleteMeal(
        id: String,
        updatedAt: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING
    )

    /**
     * Returns meals awaiting upload (used later by WorkManager).
     */
    @Query(
        """
        SELECT * FROM meals
        WHERE userId = :userId
          AND syncStatus = :status
        ORDER BY updatedAt ASC
        """
    )
    suspend fun getMealsBySyncStatus(
        userId: String,
        status: SyncStatus = SyncStatus.PENDING
    ): List<MealEntity>
}
