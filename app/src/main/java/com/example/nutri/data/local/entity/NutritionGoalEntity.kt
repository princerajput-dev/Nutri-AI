package com.example.nutri.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.nutri.data.local.SyncStatus

/**
 * Versioned daily nutrition target snapshot.
 *
 * Keying uniqueness on `(userId, effectiveFrom)` preserves historical goals:
 * changing today's goal inserts/updates today's snapshot without rewriting
 * past days' adherence in Insights.
 *
 * `effectiveFrom` stores `LocalDate.toEpochDay()` (local calendar day number).
 */
@Entity(
    tableName = "nutrition_goals",
    indices = [
        Index(value = ["userId", "effectiveFrom"], unique = true),
        Index(value = ["userId", "syncStatus"])
    ]
)
data class NutritionGoalEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val effectiveFrom: Long,
    val caloriesTarget: Int,
    val proteinTargetGrams: Int,
    val carbsTargetGrams: Int,
    val fatTargetGrams: Int,
    val hydrationTargetMl: Int,
    val updatedAt: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING
)
