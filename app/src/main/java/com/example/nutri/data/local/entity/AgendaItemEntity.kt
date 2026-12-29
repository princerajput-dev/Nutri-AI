package com.example.nutri.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.nutri.data.local.SyncStatus
import com.example.nutri.data.model.PlanCategory

/**
 * Local source of truth for scheduled workouts and planned meals in Plan Your Day.
 *
 * Uses `plannedDateEpochDay` (`LocalDate.toEpochDay()`) for unambiguous calendar day
 * grouping and `timeMinutesOfDay` (`0..1439`, nullable) for reliable chronological
 * sorting without string-parsing `"07:30 AM"`.
 *
 * Completing a planned meal does NOT silently log calories in `meals`—it can later
 * link to a real [MealEntity] via `linkedMealId`.
 */
@Entity(
    tableName = "agenda_items",
    indices = [
        Index(value = ["userId", "plannedDateEpochDay"]),
        Index(value = ["userId", "syncStatus"])
    ]
)
data class AgendaItemEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val category: PlanCategory,
    val typeLabel: String,
    val plannedDateEpochDay: Long,
    val timeMinutesOfDay: Int? = null,
    val durationMinutes: Int? = null,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val linkedMealId: String? = null,
    val updatedAt: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val isDeleted: Boolean = false
)
