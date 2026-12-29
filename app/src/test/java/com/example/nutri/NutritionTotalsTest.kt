package com.example.nutri

import com.example.nutri.data.local.entity.MealEntity
import com.example.nutri.data.local.entity.NutritionGoalEntity
import com.example.nutri.data.model.MealType
import com.example.nutri.ui.viewmodel.calculateDailyNutritionTotals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionTotalsTest {

    private fun testGoal(caloriesTarget: Int = 2200) = NutritionGoalEntity(
        id = "g1",
        userId = "local_user",
        effectiveFrom = 20_000L,
        caloriesTarget = caloriesTarget,
        proteinTargetGrams = 165,
        carbsTargetGrams = 248,
        fatTargetGrams = 61,
        hydrationTargetMl = 2500,
        updatedAt = 0L
    )

    private fun testMeal(
        id: String,
        calories: Int,
        protein: Int = 0,
        carbs: Int = 0,
        fat: Int = 0,
        type: MealType = MealType.Lunch
    ) = MealEntity(
        id = id,
        userId = "local_user",
        name = "Meal $id",
        mealType = type,
        servingSize = "1 serving",
        calories = calories,
        proteinGrams = protein,
        carbsGrams = carbs,
        fatGrams = fat,
        consumedAt = 1_700_000_000_000L,
        updatedAt = 1_700_000_000_000L
    )

    @Test
    fun emptyMeals_returnsZeroTotalsAndFullRemaining() {
        val result = calculateDailyNutritionTotals(meals = emptyList(), goal = testGoal(2000))

        assertEquals(0, result.consumedCalories)
        assertEquals(2000, result.remainingCalories)
        assertEquals(0, result.overTargetCalories)
        assertEquals(0, result.calorieGoalPercent)
        assertFalse(result.isOverTarget)
    }

    @Test
    fun multipleMeals_sumsCaloriesMacrosAndComputesAccuratePercent() {
        val meals = listOf(
            testMeal("1", calories = 500, protein = 35, carbs = 50, fat = 15, type = MealType.Breakfast),
            testMeal("2", calories = 750, protein = 55, carbs = 60, fat = 20, type = MealType.Lunch)
        )

        val result = calculateDailyNutritionTotals(meals = meals, goal = testGoal(2200))

        assertEquals(1250, result.consumedCalories)
        assertEquals(90, result.proteinGrams)
        assertEquals(110, result.carbsGrams)
        assertEquals(35, result.fatGrams)
        assertEquals(950, result.remainingCalories)
        assertEquals(0, result.overTargetCalories)
        assertEquals(57, result.calorieGoalPercent)
        assertFalse(result.isOverTarget)
    }

    @Test
    fun overTargetMeals_neverReturnsNegativeRemaining() {
        val meals = listOf(
            testMeal("1", calories = 1400),
            testMeal("2", calories = 1000)
        )

        val result = calculateDailyNutritionTotals(meals = meals, goal = testGoal(2000))

        assertEquals(2400, result.consumedCalories)
        assertEquals(0, result.remainingCalories)
        assertEquals(400, result.overTargetCalories)
        assertEquals(120, result.calorieGoalPercent)
        assertTrue(result.isOverTarget)
    }

    @Test
    fun zeroTarget_handlesDivisionSafely() {
        val result = calculateDailyNutritionTotals(
            meals = listOf(testMeal("1", calories = 300)),
            goal = testGoal(caloriesTarget = 0)
        )

        assertEquals(0, result.calorieGoalPercent)
        assertEquals(0, result.remainingCalories)
        assertEquals(300, result.overTargetCalories)
        assertTrue(result.isOverTarget)
    }
}
