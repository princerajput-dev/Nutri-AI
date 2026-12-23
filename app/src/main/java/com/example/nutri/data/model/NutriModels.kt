package com.example.nutri.data.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The 5 destinations shown in the floating bottom navigation bar.
 */
enum class NutriDestination(val route: String, val label: String) {
    Nutrition("nutrition", "Nutrition"),
    Plan("plan", "Plan"),
    AutoPlan("auto_plan", "AI Auto-Plan"),
    Insights("insights", "Insights"),
    Profile("profile", "Profile")
}

enum class MealType(val label: String) {
    Lunch("Lunch"),
    Dinner("Dinner"),
    Snacks("Snacks"),
    Breakfast("Breakfast")
}

enum class PlanCategory(val label: String) {
    Workout("Workout"),
    Nutrition("Nutrition")
}

enum class PlanViewMode {
    Calendar,
    List
}

enum class SettingsIconType {
    Preference,
    Account,
    HelpFeedback,
    AiCompanion
}

enum class InsightTimeRange(val label: String) {
    Week("7D"),
    Month("30D"),
    Quarter("90D")
}

@Immutable
data class DayStripItem(
    val id: String,
    val dayShort: String,
    val dayNumber: String,
    val isSelected: Boolean
)

@Immutable
data class MealFilterChipData(
    val mealType: MealType,
    val isCompleted: Boolean,
    val isSelected: Boolean
)

@Immutable
data class MacroProgress(
    val label: String,
    val currentGrams: Int,
    val targetGrams: Int,
    val accentColor: Color
) {
    val progress: Float
        get() = if (targetGrams > 0) (currentGrams.toFloat() / targetGrams).coerceIn(0f, 1f) else 0f
}

@Immutable
data class FastingState(
    val title: String = "Fasting",
    val subtitle: String = "Ends in",
    val remainingHours: String = "04:30",
    val unitLabel: String = "Hrs",
    val progress: Float = 0.72f,
    val isPaused: Boolean = false
)

@Immutable
data class RecipePreview(
    val id: String,
    val title: String,
    val cookMinutes: Int,
    val ingredientCount: Int,
    val calories: Int,
    val proteinGrams: Int = 38,
    val imageUrl: String? = null,
    val accentTint: Color = Color(0xFFFFF2E8)
)

@Immutable
data class NutritionUiState(
    val userDisplayName: String = "Johnathan Doe",
    val userAvatarUrl: String? = null,
    val cartCount: Int = 2,
    val days: List<DayStripItem> = emptyList(),
    val mealChips: List<MealFilterChipData> = emptyList(),
    val consumedCalories: Int = 1250,
    val targetCalories: Int = 2200,
    val calorieGoalPercent: Int = 64,
    val macros: List<MacroProgress> = emptyList(),
    val fasting: FastingState = FastingState(),
    val recipes: List<RecipePreview> = emptyList(),
    val isLoading: Boolean = false
) {
    val calorieProgress: Float
        get() = (calorieGoalPercent / 100f).coerceIn(0f, 1f)
}

@Immutable
data class CalendarDaySchedule(
    val id: String,
    val dayNumber: String,
    val dayShort: String,
    val isSelected: Boolean,
    val dotRows: List<List<PlanCategory>>
)

@Immutable
data class AgendaItem(
    val id: String,
    val category: PlanCategory,
    val typeLabel: String,
    val title: String,
    val timeLabel: String? = null,
    val isCompleted: Boolean = false
)

@Immutable
data class PlanUiState(
    val dateHeaderLabel: String = "27 August, 2025",
    val selectedCategory: PlanCategory = PlanCategory.Workout,
    val viewMode: PlanViewMode = PlanViewMode.Calendar,
    val calendarDays: List<CalendarDaySchedule> = emptyList(),
    val agendaItems: List<AgendaItem> = emptyList(),
    val isAutoPlanning: Boolean = false
)

@Immutable
data class AutoPlanSuggestion(
    val id: String,
    val category: PlanCategory,
    val tag: String,
    val title: String,
    val subtitle: String,
    val metricLabel: String,
    val isAccepted: Boolean = false
)

@Immutable
data class AutoPlanUiState(
    val promptText: String = "",
    val selectedFocus: String = "Balanced",
    val focusOptions: List<String> = listOf("Balanced", "High Protein", "Fat Loss", "Strength"),
    val summaryHeadline: String = "Ready for Wednesday",
    val summaryBody: String = "Nutri AI tailored 2 workouts and 3 meals around your 2,200 kcal target and 16:8 fasting window.",
    val targetCalories: Int = 2200,
    val estimatedMinutes: Int = 55,
    val suggestions: List<AutoPlanSuggestion> = emptyList(),
    val isGenerating: Boolean = false
)

@Immutable
data class InsightMetricCardData(
    val id: String,
    val title: String,
    val value: String,
    val unit: String,
    val deltaText: String,
    val isPositive: Boolean,
    val sparkline: List<Float>,
    val accentColor: Color
)

@Immutable
data class WeeklyBarData(
    val dayShort: String,
    val valueRatio: Float,
    val calories: Int,
    val isHighlight: Boolean = false
)

@Immutable
data class InsightsUiState(
    val selectedRange: InsightTimeRange = InsightTimeRange.Week,
    val adherencePercent: Int = 86,
    val streakDays: Int = 12,
    val avgCalories: Int = 2040,
    val targetCalories: Int = 2200,
    val weeklyBars: List<WeeklyBarData> = emptyList(),
    val metricCards: List<InsightMetricCardData> = emptyList(),
    val aiTakeaway: String = "Your protein intake hit 90%+ on 5 of the last 7 days. Moving dinner 30 mins earlier can improve your fasting completion rate."
)

@Immutable
data class UserProfile(
    val id: String = "user_1",
    val displayName: String = "Johnathan Doe",
    val email: String = "johnathandoe@gmail.com",
    val isPremium: Boolean = false,
    val avatarUrl: String? = null,
    val connectedDevicesCount: Int = 1,
    val dailyCalorieGoal: Int = 2200
)

@Immutable
data class SettingsItem(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val iconType: SettingsIconType
)

@Immutable
data class ProfileUiState(
    val user: UserProfile = UserProfile(),
    val settingsItems: List<SettingsItem> = emptyList(),
    val showPremiumBanner: Boolean = true
)

/**
 * Combined UI state holder so a ViewModel or Firebase listener can drive all 5 tabs cohesively.
 */
@Immutable
data class NutriAppUiState(
    val activeDestination: NutriDestination = NutriDestination.Nutrition,
    val nutrition: NutritionUiState = NutritionUiState(),
    val plan: PlanUiState = PlanUiState(),
    val autoPlan: AutoPlanUiState = AutoPlanUiState(),
    val insights: InsightsUiState = InsightsUiState(),
    val profile: ProfileUiState = ProfileUiState()
)
