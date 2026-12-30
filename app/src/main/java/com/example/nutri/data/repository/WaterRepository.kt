package com.example.nutri.data.repository

import com.example.nutri.data.local.SyncStatus
import com.example.nutri.data.local.dao.WaterEntryDao
import com.example.nutri.data.local.entity.WaterEntryEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/**
 * Contract for reading and mutating daily water intake entries.
 */
interface WaterRepository {
    fun observeEntriesForDate(userId: String, date: LocalDate): Flow<List<WaterEntryEntity>>

    fun observeEntriesInRange(
        userId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<WaterEntryEntity>>

    suspend fun addWater(
        userId: String,
        amountMl: Int,
        recordedAt: Long = System.currentTimeMillis()
    ): WaterEntryEntity

    suspend fun deleteEntry(entryId: String)
}

/**
 * Room-backed offline-first implementation of [WaterRepository].
 */
class RoomWaterRepository(
    private val waterEntryDao: WaterEntryDao,
    private val zoneId: () -> ZoneId = ZoneId::systemDefault,
    private val clockMillis: () -> Long = System::currentTimeMillis
) : WaterRepository {

    override fun observeEntriesForDate(
        userId: String,
        date: LocalDate
    ): Flow<List<WaterEntryEntity>> {
        val zone = zoneId()
        val startOfDayMillis = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val endOfDayMillis = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return waterEntryDao.observeWaterEntriesForDay(
            userId = userId,
            startOfDayMillis = startOfDayMillis,
            endOfDayMillis = endOfDayMillis
        )
    }

    override fun observeEntriesInRange(
        userId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<WaterEntryEntity>> {
        val zone = zoneId()
        val startMillis = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMillis = endDate.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return waterEntryDao.observeWaterEntriesInRange(
            userId = userId,
            startMillis = startMillis,
            endMillis = endMillis
        )
    }

    override suspend fun addWater(
        userId: String,
        amountMl: Int,
        recordedAt: Long
    ): WaterEntryEntity {
        require(amountMl > 0) { "Water amount must be greater than zero." }
        val entry = WaterEntryEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            amountMl = amountMl,
            recordedAt = recordedAt,
            updatedAt = clockMillis(),
            syncStatus = SyncStatus.PENDING,
            isDeleted = false
        )
        waterEntryDao.upsertWaterEntry(entry)
        return entry
    }

    override suspend fun deleteEntry(entryId: String) {
        waterEntryDao.softDeleteWaterEntry(
            id = entryId,
            updatedAt = clockMillis(),
            syncStatus = SyncStatus.PENDING
        )
    }
}
