package com.example.nutri.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.nutri.data.local.SyncStatus

/**
 * Local source of truth for logged water intake entries.
 *
 * Uses the same timestamp + tombstone + sync metadata convention as [MealEntity]
 * so offline writes, undo/delete, and future Firestore sync behave consistently.
 */
@Entity(
    tableName = "water_entries",
    indices = [
        Index(value = ["userId", "recordedAt"]),
        Index(value = ["userId", "syncStatus"])
    ]
)
data class WaterEntryEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val amountMl: Int,
    val recordedAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val isDeleted: Boolean = false
)
