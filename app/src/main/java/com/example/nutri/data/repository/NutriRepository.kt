package com.example.nutri.data.repository

import com.example.nutri.data.model.AgendaItem
import com.example.nutri.data.model.AutoPlanUiState
import com.example.nutri.data.model.InsightTimeRange
import com.example.nutri.data.model.InsightsUiState
import com.example.nutri.data.model.MealType
import com.example.nutri.data.model.NutritionUiState
import com.example.nutri.data.model.PlanCategory
import com.example.nutri.data.model.PlanUiState
import com.example.nutri.data.model.PlanViewMode
import com.example.nutri.data.model.ProfileUiState
import kotlinx.coroutines.flow.StateFlow

/**
 * Repository contract designed for drop-in replacement with Firebase Auth + Cloud Firestore.
 *
 * Future migration guide:
 * - Implement `FirebaseNutriRepository` backing each `StateFlow` with Firestore snapshot listeners.
 * - Map Firebase Auth user metadata into `ProfileUiState.user`.
 * - Wire `generateAutoPlan` to Firebase AI Logic / Cloud Functions.
 */
interface NutriRepository {
    val nutritionState: StateFlow<NutritionUiState>
    val planState: StateFlow<PlanUiState>
    val autoPlanState: StateFlow<AutoPlanUiState>
    val insightsState: StateFlow<InsightsUiState>
    val profileState: StateFlow<ProfileUiState>

    // Nutrition actions
    fun selectNutritionDay(dayId: String)
    fun selectMealFilter(mealType: MealType)
    fun toggleMealCompleted(mealType: MealType)
    fun toggleFastingPaused()
    fun addRecipeToMealBag(recipeId: String)

    // Plan actions
    fun selectPlanCategory(category: PlanCategory)
    fun selectPlanViewMode(mode: PlanViewMode)
    fun selectCalendarDay(dayId: String)
    fun shiftPlanDate(deltaDays: Int)
    fun toggleAgendaCompleted(itemId: String)
    fun addAgendaItem(item: AgendaItem)

    // AI Auto-Plan actions
    fun selectAutoPlanFocus(focus: String)
    fun updateAutoPlanPrompt(prompt: String)
    fun toggleAutoPlanSuggestionAccepted(suggestionId: String)
    fun applyAcceptedSuggestionsToPlan()
    fun regenerateAutoPlan()

    // Insights actions
    fun selectInsightRange(range: InsightTimeRange)

    // Profile actions
    fun updateProfile(displayName: String, email: String, calorieGoal: Int)
    fun incrementConnectedDevices()
    fun upgradeToPremium()
}
