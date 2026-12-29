package com.example.nutri.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.nutri.data.local.SyncStatus
import com.example.nutri.data.local.entity.AgendaItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AgendaItemDao {

    /**
     * Emits active agenda items for a single calendar day, ordered chronologically.
     * Untimed items appear cleanly at the bottom.
     */
    @Query(
        """
        SELECT * FROM agenda_items
        WHERE userId = :userId
          AND isDeleted = 0
          AND plannedDateEpochDay = :dateEpochDay
        ORDER BY (timeMinutesOfDay IS NULL) ASC, timeMinutesOfDay ASC, updatedAt ASC
        """
    )
    fun observeItemsForDay(
        userId: String,
        dateEpochDay: Long
    ): Flow<List<AgendaItemEntity>>

    /**
     * Emits active agenda items within `[startEpochDay, endEpochDay]` inclusive.
     * Used by Plan's weekly dot matrix and by Insights for completed workout counts.
     */
    @Query(
        """
        SELECT * FROM agenda_items
        WHERE userId = :userId
          AND isDeleted = 0
          AND plannedDateEpochDay >= :startEpochDay
          AND plannedDateEpochDay <= :endEpochDay
        ORDER BY plannedDateEpochDay ASC, (timeMinutesOfDay IS NULL) ASC, timeMinutesOfDay ASC
        """
    )
    fun observeItemsInRange(
        userId: String,
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<AgendaItemEntity>>

    @Upsert
    suspend fun upsertItem(item: AgendaItemEntity)

    @Query(
        """
        UPDATE agenda_items
        SET isCompleted = :isCompleted,
            updatedAt = :updatedAt,
            syncStatus = :syncStatus
        WHERE id = :id
        """
    )
    suspend fun setItemCompleted(
        id: String,
        isCompleted: Boolean,
        updatedAt: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING
    )

    @Query(
        """
        UPDATE agenda_items
        SET isDeleted = 1,
            updatedAt = :updatedAt,
            syncStatus = :syncStatus
        WHERE id = :id
        """
    )
    suspend fun softDeleteItem(
        id: String,
        updatedAt: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING
    )

    @Query(
        """
        SELECT * FROM agenda_items
        WHERE userId = :userId
          AND syncStatus = :status
        ORDER BY updatedAt ASC
        """
    )
    suspend fun getItemsBySyncStatus(
        userId: String,
        status: SyncStatus = SyncStatus.PENDING
    ): List<AgendaItemEntity>
}
