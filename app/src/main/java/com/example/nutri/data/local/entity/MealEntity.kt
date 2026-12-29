package com.example.nutri.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.nutri.data.local.SyncStatus
import com.example.nutri.data.model.MealType

/**
 * Local source of truth for logged meal entries.
 *
 * Includes sync metadata (`userId`, `updatedAt`, `syncStatus`, `isDeleted`)
 * from day one so Cloud Firestore and WorkManager can be added without
 * breaking schema migrations.
 *
 * Dates are stored as UTC epoch milliseconds (`consumedAt`) and queried
 * using the user's local calendar day bounds `[startOfDay, endOfDay)`.
 */
@Entity(
    tableName = "meals",
    indices = [
        Index(value = ["userId", "consumedAt"]),
        Index(value = ["userId", "syncStatus"])
    ]
)
data class MealEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val mealType: MealType,
    val servingSize: String,
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val consumedAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val isDeleted: Boolean = false
)
