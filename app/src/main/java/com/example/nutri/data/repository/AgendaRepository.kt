package com.example.nutri.data.repository

import com.example.nutri.data.local.SyncStatus
import com.example.nutri.data.local.dao.AgendaItemDao
import com.example.nutri.data.local.entity.AgendaItemEntity
import com.example.nutri.data.model.PlanCategory
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID

/**
 * Contract for reading and mutating scheduled Plan Your Day agenda items.
 */
interface AgendaRepository {
    fun observeItemsForDate(userId: String, date: LocalDate): Flow<List<AgendaItemEntity>>

    fun observeItemsInRange(
        userId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<AgendaItemEntity>>

    suspend fun addItem(
        userId: String,
        date: LocalDate,
        category: PlanCategory,
        typeLabel: String,
        title: String,
        timeMinutesOfDay: Int?,
        durationMinutes: Int?,
        notes: String = ""
    ): AgendaItemEntity

    suspend fun updateItem(item: AgendaItemEntity)

    suspend fun setCompleted(itemId: String, isCompleted: Boolean)

    suspend fun deleteItem(itemId: String)
}

/**
 * Room-backed offline-first implementation of [AgendaRepository].
 */
class RoomAgendaRepository(
    private val agendaItemDao: AgendaItemDao,
    private val clockMillis: () -> Long = System::currentTimeMillis
) : AgendaRepository {

    override fun observeItemsForDate(
        userId: String,
        date: LocalDate
    ): Flow<List<AgendaItemEntity>> = agendaItemDao.observeItemsForDay(
        userId = userId,
        dateEpochDay = date.toEpochDay()
    )

    override fun observeItemsInRange(
        userId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<AgendaItemEntity>> = agendaItemDao.observeItemsInRange(
        userId = userId,
        startEpochDay = startDate.toEpochDay(),
        endEpochDay = endDate.toEpochDay()
    )

    override suspend fun addItem(
        userId: String,
        date: LocalDate,
        category: PlanCategory,
        typeLabel: String,
        title: String,
        timeMinutesOfDay: Int?,
        durationMinutes: Int?,
        notes: String
    ): AgendaItemEntity {
        val item = AgendaItemEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            title = title.trim(),
            category = category,
            typeLabel = typeLabel.trim().ifEmpty { category.label },
            plannedDateEpochDay = date.toEpochDay(),
            timeMinutesOfDay = timeMinutesOfDay?.coerceIn(0, 1_439),
            durationMinutes = durationMinutes?.coerceAtLeast(1),
            notes = notes.trim(),
            isCompleted = false,
            linkedMealId = null,
            updatedAt = clockMillis(),
            syncStatus = SyncStatus.PENDING,
            isDeleted = false
        )
        agendaItemDao.upsertItem(item)
        return item
    }

    override suspend fun updateItem(item: AgendaItemEntity) {
        agendaItemDao.upsertItem(
            item.copy(
                title = item.title.trim(),
                typeLabel = item.typeLabel.trim().ifEmpty { item.category.label },
                timeMinutesOfDay = item.timeMinutesOfDay?.coerceIn(0, 1_439),
                durationMinutes = item.durationMinutes?.coerceAtLeast(1),
                notes = item.notes.trim(),
                updatedAt = clockMillis(),
                syncStatus = SyncStatus.PENDING,
                isDeleted = false
            )
        )
    }

    override suspend fun setCompleted(itemId: String, isCompleted: Boolean) {
        agendaItemDao.setItemCompleted(
            id = itemId,
            isCompleted = isCompleted,
            updatedAt = clockMillis(),
            syncStatus = SyncStatus.PENDING
        )
    }

    override suspend fun deleteItem(itemId: String) {
        agendaItemDao.softDeleteItem(
            id = itemId,
            updatedAt = clockMillis(),
            syncStatus = SyncStatus.PENDING
        )
    }
}
