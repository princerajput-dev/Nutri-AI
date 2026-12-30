package com.example.nutri.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.nutri.data.local.SyncStatus
import com.example.nutri.data.local.entity.WaterEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterEntryDao {

    /**
     * Emits active (non-deleted) water entries for a user inside
     * `[startOfDayMillis, endOfDayMillis)`, ordered oldest to newest so the
     * last item is the most recent entry for Undo.
     */
    @Query(
        """
        SELECT * FROM water_entries
        WHERE userId = :userId
          AND isDeleted = 0
          AND recordedAt >= :startOfDayMillis
          AND recordedAt < :endOfDayMillis
        ORDER BY recordedAt ASC
        """
    )
    fun observeWaterEntriesForDay(
        userId: String,
        startOfDayMillis: Long,
        endOfDayMillis: Long
    ): Flow<List<WaterEntryEntity>>

    @Query(
        """
        SELECT * FROM water_entries
        WHERE userId = :userId
          AND isDeleted = 0
          AND recordedAt >= :startMillis
          AND recordedAt < :endMillis
        ORDER BY recordedAt ASC
        """
    )
    fun observeWaterEntriesInRange(
        userId: String,
        startMillis: Long,
        endMillis: Long
    ): Flow<List<WaterEntryEntity>>

    @Upsert
    suspend fun upsertWaterEntry(entry: WaterEntryEntity)

    @Query(
        """
        UPDATE water_entries
        SET isDeleted = 1,
            updatedAt = :updatedAt,
            syncStatus = :syncStatus
        WHERE id = :id
        """
    )
    suspend fun softDeleteWaterEntry(
        id: String,
        updatedAt: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING
    )

    @Query(
        """
        SELECT * FROM water_entries
        WHERE userId = :userId
          AND syncStatus = :status
        ORDER BY updatedAt ASC
        """
    )
    suspend fun getWaterEntriesBySyncStatus(
        userId: String,
        status: SyncStatus = SyncStatus.PENDING
    ): List<WaterEntryEntity>
}
