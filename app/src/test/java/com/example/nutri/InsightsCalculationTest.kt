package com.example.nutri

import com.example.nutri.data.local.entity.AgendaItemEntity
import com.example.nutri.data.local.entity.MealEntity
import com.example.nutri.data.local.entity.NutritionGoalEntity
import com.example.nutri.data.local.entity.WaterEntryEntity
import com.example.nutri.data.model.InsightTimeRange
import com.example.nutri.data.model.MealType
import com.example.nutri.data.model.PlanCategory
import com.example.nutri.ui.viewmodel.calculateInsightsDashboard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class InsightsCalculationTest {

    private val zone = ZoneOffset.UTC
    private val today = LocalDate.of(2026, 12, 30)

    private fun millisOn(date: LocalDate): Long =
        date.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()

    private fun goal(effectiveDate: LocalDate, calories: Int) = NutritionGoalEntity(
        id = "g_${effectiveDate}",
        userId = "local_user",
        effectiveFrom = effectiveDate.toEpochDay(),
        caloriesTarget = calories,
        proteinTargetGrams = 150,
        carbsTargetGrams = 200,
        fatTargetGrams = 60,
        hydrationTargetMl = 2500,
        updatedAt = 0L
    )

    private fun meal(id: String, date: LocalDate, calories: Int, protein: Int = 100) = MealEntity(
        id = id,
        userId = "local_user",
        name = "Meal $id",
        mealType = MealType.Lunch,
        servingSize = "1 serving",
        calories = calories,
        proteinGrams = protein,
        carbsGrams = 150,
        fatGrams = 50,
        consumedAt = millisOn(date),
        updatedAt = millisOn(date)
    )

    @Test
    fun emptyHistory_reportsInsufficientDataAndNoFakeNumbers() {
        val result = calculateInsightsDashboard(
            range = InsightTimeRange.Week,
            endDate = today,
            meals = emptyList(),
            waterEntries = emptyList(),
            goals = emptyList(),
            agendaItems = emptyList(),
            zoneId = zone
        )

        assertFalse(result.hasSufficientData)
        assertEquals(0, result.uiState.avgCalories)
        assertEquals(0, result.uiState.adherencePercent)
        assertEquals(0, result.uiState.streakDays)
        assertEquals(7, result.uiState.weeklyBars.size)
        assertEquals("—", result.uiState.metricCards.first().value)
    }

    @Test
    fun historicalGoalSnapshot_scoresEachDayAgainstItsOwnGoal() {
        val yesterday = today.minusDays(1)
        val goals = listOf(
            goal(yesterday, calories = 1500),
            goal(today, calories = 2500)
        )
        // Yesterday 1500 hits its 1500 goal; today 2500 hits its 2500 goal -> 100% adherence
        val meals = listOf(
            meal("m1", yesterday, calories = 1500, protein = 120),
            meal("m2", today, calories = 2500, protein = 180)
        )
        val water = listOf(
            WaterEntryEntity("w1", "local_user", 2000, millisOn(today), millisOn(today))
        )
        val workouts = listOf(
            AgendaItemEntity(
                id = "a1",
                userId = "local_user",
                title = "Push Day",
                category = PlanCategory.Workout,
                typeLabel = "Strength",
                plannedDateEpochDay = today.toEpochDay(),
                isCompleted = true,
                updatedAt = millisOn(today)
            )
        )

        val result = calculateInsightsDashboard(
            range = InsightTimeRange.Week,
            endDate = today,
            meals = meals,
            waterEntries = water,
            goals = goals,
            agendaItems = workouts,
            zoneId = zone
        )

        assertTrue(result.hasSufficientData)
        assertEquals(100, result.uiState.adherencePercent)
        assertEquals(2000, result.uiState.avgCalories)
        assertEquals(2, result.uiState.streakDays)
        assertEquals("150", result.uiState.metricCards.first { it.id == "m_protein" }.value)
        assertEquals("2.0", result.uiState.metricCards.first { it.id == "m_water" }.value)
        assertEquals("1", result.uiState.metricCards.first { it.id == "m_workouts" }.value)
    }
}
