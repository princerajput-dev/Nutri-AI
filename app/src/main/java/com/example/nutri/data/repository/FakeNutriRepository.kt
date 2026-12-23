package com.example.nutri.data.repository

import com.example.nutri.data.model.AgendaItem
import com.example.nutri.data.model.AutoPlanSuggestion
import com.example.nutri.data.model.AutoPlanUiState
import com.example.nutri.data.model.CalendarDaySchedule
import com.example.nutri.data.model.DayStripItem
import com.example.nutri.data.model.FastingState
import com.example.nutri.data.model.InsightMetricCardData
import com.example.nutri.data.model.InsightTimeRange
import com.example.nutri.data.model.InsightsUiState
import com.example.nutri.data.model.MacroProgress
import com.example.nutri.data.model.MealFilterChipData
import com.example.nutri.data.model.MealType
import com.example.nutri.data.model.NutritionUiState
import com.example.nutri.data.model.PlanCategory
import com.example.nutri.data.model.PlanUiState
import com.example.nutri.data.model.PlanViewMode
import com.example.nutri.data.model.ProfileUiState
import com.example.nutri.data.model.RecipePreview
import com.example.nutri.data.model.SettingsIconType
import com.example.nutri.data.model.SettingsItem
import com.example.nutri.data.model.UserProfile
import com.example.nutri.data.model.WeeklyBarData
import com.example.nutri.ui.theme.NutriAmber
import com.example.nutri.ui.theme.NutriBlue
import com.example.nutri.ui.theme.NutriGreen
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriSkyBlue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * In-memory implementation of [NutriRepository] populated with realistic sample data
 * matching the Nutri AI reference screens. Useful for development and Compose `@Preview`s.
 */
class FakeNutriRepository : NutriRepository {

    private var currentPlanDate: LocalDate = LocalDate.of(2025, 8, 27)
    private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM, yyyy", Locale.ENGLISH)

    private val _nutritionState = MutableStateFlow(NutriSampleData.nutrition)
    override val nutritionState: StateFlow<NutritionUiState> = _nutritionState.asStateFlow()

    private val _planState = MutableStateFlow(NutriSampleData.plan)
    override val planState: StateFlow<PlanUiState> = _planState.asStateFlow()

    private val _autoPlanState = MutableStateFlow(NutriSampleData.autoPlan)
    override val autoPlanState: StateFlow<AutoPlanUiState> = _autoPlanState.asStateFlow()

    private val _insightsState = MutableStateFlow(NutriSampleData.insights)
    override val insightsState: StateFlow<InsightsUiState> = _insightsState.asStateFlow()

    private val _profileState = MutableStateFlow(NutriSampleData.profile)
    override val profileState: StateFlow<ProfileUiState> = _profileState.asStateFlow()

    override fun selectNutritionDay(dayId: String) {
        _nutritionState.update { state ->
            val updatedDays = state.days.map { it.copy(isSelected = it.id == dayId) }
            // Adjust headline numbers slightly so switching days feels alive.
            val offset = when (dayId) {
                "24" -> -140
                "25" -> 110
                "26" -> -40
                "27" -> 0
                "28" -> -290
                "29" -> -420
                else -> -610
            }
            val consumed = (1250 + offset).coerceIn(300, state.targetCalories)
            val percent = ((consumed.toFloat() / state.targetCalories) * 100).toInt().coerceIn(0, 100)
            state.copy(
                days = updatedDays,
                consumedCalories = consumed,
                calorieGoalPercent = if (dayId == "27") 64 else percent
            )
        }
    }

    override fun selectMealFilter(mealType: MealType) {
        _nutritionState.update { state ->
            state.copy(
                mealChips = state.mealChips.map {
                    it.copy(isSelected = it.mealType == mealType)
                }
            )
        }
    }

    override fun toggleMealCompleted(mealType: MealType) {
        _nutritionState.update { state ->
            state.copy(
                mealChips = state.mealChips.map { chip ->
                    if (chip.mealType == mealType) chip.copy(isCompleted = !chip.isCompleted) else chip
                }
            )
        }
    }

    override fun toggleFastingPaused() {
        _nutritionState.update { state ->
            state.copy(
                fasting = state.fasting.copy(isPaused = !state.fasting.isPaused)
            )
        }
    }

    override fun addRecipeToMealBag(recipeId: String) {
        _nutritionState.update { state ->
            state.copy(cartCount = state.cartCount + 1)
        }
    }

    override fun selectPlanCategory(category: PlanCategory) {
        _planState.update { state ->
            state.copy(selectedCategory = category)
        }
    }

    override fun selectPlanViewMode(mode: PlanViewMode) {
        _planState.update { state ->
            state.copy(viewMode = mode)
        }
    }

    override fun selectCalendarDay(dayId: String) {
        val parsedDay = dayId.toIntOrNull()
        if (parsedDay != null && parsedDay in 1..31) {
            currentPlanDate = currentPlanDate.withDayOfMonth(parsedDay)
        }
        _planState.update { state ->
            state.copy(
                dateHeaderLabel = currentPlanDate.format(dateFormatter),
                calendarDays = state.calendarDays.map { it.copy(isSelected = it.id == dayId) }
            )
        }
    }

    override fun shiftPlanDate(deltaDays: Int) {
        currentPlanDate = currentPlanDate.plusDays(deltaDays.toLong())
        val targetId = currentPlanDate.dayOfMonth.toString()
        _planState.update { state ->
            state.copy(
                dateHeaderLabel = currentPlanDate.format(dateFormatter),
                calendarDays = state.calendarDays.map { it.copy(isSelected = it.id == targetId) }
            )
        }
    }

    override fun toggleAgendaCompleted(itemId: String) {
        _planState.update { state ->
            state.copy(
                agendaItems = state.agendaItems.map { item ->
                    if (item.id == itemId) item.copy(isCompleted = !item.isCompleted) else item
                }
            )
        }
    }

    override fun addAgendaItem(item: AgendaItem) {
        _planState.update { state ->
            state.copy(agendaItems = state.agendaItems + item)
        }
    }

    override fun selectAutoPlanFocus(focus: String) {
        _autoPlanState.update { state ->
            val updatedHeadline = when (focus) {
                "High Protein" -> "Protein-first schedule"
                "Fat Loss" -> "Lean deficit plan"
                "Strength" -> "Strength & recovery day"
                else -> "Ready for Wednesday"
            }
            state.copy(selectedFocus = focus, summaryHeadline = updatedHeadline)
        }
    }

    override fun updateAutoPlanPrompt(prompt: String) {
        _autoPlanState.update { it.copy(promptText = prompt) }
    }

    override fun toggleAutoPlanSuggestionAccepted(suggestionId: String) {
        _autoPlanState.update { state ->
            state.copy(
                suggestions = state.suggestions.map { s ->
                    if (s.id == suggestionId) s.copy(isAccepted = !s.isAccepted) else s
                }
            )
        }
    }

    override fun applyAcceptedSuggestionsToPlan() {
        val accepted = _autoPlanState.value.suggestions.filter { it.isAccepted }
        if (accepted.isEmpty()) return
        _planState.update { state ->
            val existingIds = state.agendaItems.map { it.id }.toSet()
            val newItems = accepted.mapNotNull { suggestion ->
                val id = "ai_${suggestion.id}"
                if (id in existingIds) null
                else AgendaItem(
                    id = id,
                    category = suggestion.category,
                    typeLabel = suggestion.tag,
                    title = suggestion.title,
                    timeLabel = suggestion.metricLabel
                )
            }
            state.copy(agendaItems = state.agendaItems + newItems)
        }
    }

    override fun regenerateAutoPlan() {
        _autoPlanState.update { state ->
            val rotated = if (state.suggestions.size > 1) {
                state.suggestions.drop(1) + state.suggestions.first()
            } else {
                state.suggestions
            }
            state.copy(
                suggestions = rotated.mapIndexed { idx, s -> s.copy(isAccepted = idx < 2) },
                summaryBody = "Refreshed around your ${state.selectedFocus.lowercase()} goal with optimized macros and recovery spacing."
            )
        }
    }

    override fun selectInsightRange(range: InsightTimeRange) {
        _insightsState.update { state ->
            when (range) {
                InsightTimeRange.Week -> NutriSampleData.insights
                InsightTimeRange.Month -> state.copy(
                    selectedRange = range,
                    adherencePercent = 82,
                    avgCalories = 2095,
                    weeklyBars = listOf(
                        WeeklyBarData("W1", 0.78f, 1980),
                        WeeklyBarData("W2", 0.89f, 2140),
                        WeeklyBarData("W3", 0.94f, 2210, isHighlight = true),
                        WeeklyBarData("W4", 0.83f, 2050)
                    ),
                    aiTakeaway = "Monthly consistency climbed +6% compared to July. Keep dinner protein above 40g for steady energy."
                )
                InsightTimeRange.Quarter -> state.copy(
                    selectedRange = range,
                    adherencePercent = 79,
                    avgCalories = 2120,
                    weeklyBars = listOf(
                        WeeklyBarData("Jun", 0.72f, 2010),
                        WeeklyBarData("Jul", 0.85f, 2160),
                        WeeklyBarData("Aug", 0.91f, 2190, isHighlight = true)
                    ),
                    aiTakeaway = "Over 90 days you maintained an average 12-day streak and trimmed late-night snacking by 38%."
                )
            }
        }
    }

    override fun updateProfile(displayName: String, email: String, calorieGoal: Int) {
        val cleanName = displayName.trim().ifEmpty { _profileState.value.user.displayName }
        val cleanEmail = email.trim().ifEmpty { _profileState.value.user.email }
        val validGoal = calorieGoal.coerceIn(1200, 5000)

        _profileState.update { state ->
            state.copy(
                user = state.user.copy(
                    displayName = cleanName,
                    email = cleanEmail,
                    dailyCalorieGoal = validGoal
                )
            )
        }
        _nutritionState.update { state ->
            val pct = ((state.consumedCalories.toFloat() / validGoal) * 100).toInt().coerceIn(0, 100)
            state.copy(
                userDisplayName = cleanName,
                targetCalories = validGoal,
                calorieGoalPercent = pct
            )
        }
    }

    override fun incrementConnectedDevices() {
        _profileState.update { state ->
            state.copy(
                user = state.user.copy(
                    connectedDevicesCount = state.user.connectedDevicesCount + 1
                )
            )
        }
    }

    override fun upgradeToPremium() {
        _profileState.update { state ->
            state.copy(
                user = state.user.copy(isPremium = true),
                showPremiumBanner = false
            )
        }
    }
}

object NutriSampleData {
    private val workout = PlanCategory.Workout
    private val nutritionCat = PlanCategory.Nutrition

    val nutrition = NutritionUiState(
        userDisplayName = "Johnathan Doe",
        cartCount = 2,
        days = listOf(
            DayStripItem("24", "Su", "24", false),
            DayStripItem("25", "Mo", "25", false),
            DayStripItem("26", "Tu", "26", false),
            DayStripItem("27", "We", "27", true),
            DayStripItem("28", "Th", "28", false),
            DayStripItem("29", "Th", "29", false),
            DayStripItem("30", "Th", "30", false)
        ),
        mealChips = listOf(
            MealFilterChipData(MealType.Lunch, isCompleted = true, isSelected = true),
            MealFilterChipData(MealType.Dinner, isCompleted = false, isSelected = false),
            MealFilterChipData(MealType.Snacks, isCompleted = false, isSelected = false),
            MealFilterChipData(MealType.Breakfast, isCompleted = false, isSelected = false)
        ),
        consumedCalories = 1250,
        targetCalories = 2200,
        calorieGoalPercent = 64,
        macros = listOf(
            MacroProgress("Protein", 143, 202, NutriOrange),
            MacroProgress("Carbs", 271, 359, NutriAmber),
            MacroProgress("Fats", 169, 359, ColorPreset.FatsAmber)
        ),
        fasting = FastingState(
            title = "Fasting",
            subtitle = "Ends in",
            remainingHours = "04:30",
            unitLabel = "Hrs",
            progress = 0.72f
        ),
        recipes = listOf(
            RecipePreview(
                id = "r1",
                title = "Grilled Chicken Bowl",
                cookMinutes = 15,
                ingredientCount = 2,
                calories = 450,
                proteinGrams = 42,
                accentTint = NutriOrangeSoft
            ),
            RecipePreview(
                id = "r2",
                title = "Salmon Avocado Salad",
                cookMinutes = 12,
                ingredientCount = 4,
                calories = 520,
                proteinGrams = 38,
                accentTint = NutriSkyBlue
            ),
            RecipePreview(
                id = "r3",
                title = "Berry Protein Oats",
                cookMinutes = 8,
                ingredientCount = 3,
                calories = 380,
                proteinGrams = 29,
                accentTint = NutriOrangeSoft
            )
        )
    )

    val plan = PlanUiState(
        dateHeaderLabel = "27 August, 2025",
        selectedCategory = PlanCategory.Workout,
        viewMode = PlanViewMode.Calendar,
        calendarDays = listOf(
            CalendarDaySchedule(
                id = "24", dayNumber = "24", dayShort = "Su", isSelected = false,
                dotRows = listOf(
                    listOf(workout, workout),
                    listOf(nutritionCat, nutritionCat),
                    listOf(nutritionCat)
                )
            ),
            CalendarDaySchedule(
                id = "25", dayNumber = "25", dayShort = "Mo", isSelected = false,
                dotRows = listOf(
                    listOf(workout, workout),
                    listOf(nutritionCat, nutritionCat),
                    listOf(workout),
                    listOf(nutritionCat, nutritionCat)
                )
            ),
            CalendarDaySchedule(
                id = "26", dayNumber = "26", dayShort = "Tu", isSelected = false,
                dotRows = listOf(
                    listOf(workout, workout),
                    listOf(nutritionCat, nutritionCat),
                    listOf(nutritionCat, nutritionCat),
                    listOf(nutritionCat)
                )
            ),
            CalendarDaySchedule(
                id = "27", dayNumber = "27", dayShort = "We", isSelected = true,
                dotRows = listOf(
                    listOf(workout, workout),
                    listOf(nutritionCat, nutritionCat),
                    listOf(nutritionCat),
                    listOf(nutritionCat)
                )
            ),
            CalendarDaySchedule(
                id = "28", dayNumber = "28", dayShort = "Th", isSelected = false,
                dotRows = listOf(
                    listOf(workout, workout),
                    listOf(nutritionCat, nutritionCat),
                    listOf(nutritionCat, nutritionCat),
                    listOf(nutritionCat, nutritionCat),
                    listOf(nutritionCat)
                )
            ),
            CalendarDaySchedule(
                id = "29", dayNumber = "29", dayShort = "Fr", isSelected = false,
                dotRows = listOf(
                    listOf(workout, workout),
                    listOf(nutritionCat, nutritionCat),
                    listOf(nutritionCat),
                    listOf(nutritionCat, nutritionCat),
                    listOf(nutritionCat)
                )
            ),
            CalendarDaySchedule(
                id = "30", dayNumber = "30", dayShort = "Sa", isSelected = false,
                dotRows = listOf(
                    listOf(workout, workout),
                    listOf(nutritionCat, nutritionCat),
                    listOf(nutritionCat)
                )
            )
        ),
        agendaItems = listOf(
            AgendaItem(
                id = "a1",
                category = PlanCategory.Workout,
                typeLabel = "Strength",
                title = "Upper Body",
                timeLabel = "07:30 AM"
            ),
            AgendaItem(
                id = "a2",
                category = PlanCategory.Nutrition,
                typeLabel = "Breakfast",
                title = "Protein Oats with Berries",
                timeLabel = "09:00 AM"
            ),
            AgendaItem(
                id = "a3",
                category = PlanCategory.Nutrition,
                typeLabel = "Lunch",
                title = "Grilled Salmon Salad",
                timeLabel = "01:15 PM"
            )
        )
    )

    val autoPlan = AutoPlanUiState(
        suggestions = listOf(
            AutoPlanSuggestion(
                id = "s1",
                category = PlanCategory.Workout,
                tag = "Mobility",
                title = "15-Min Shoulder Recovery",
                subtitle = "Pairs cleanly after your Upper Body strength session",
                metricLabel = "15 mins",
                isAccepted = true
            ),
            AutoPlanSuggestion(
                id = "s2",
                category = PlanCategory.Nutrition,
                tag = "Dinner",
                title = "Herb Turkey & Quinoa Bowl",
                subtitle = "Closes your remaining 59g protein target cleanly",
                metricLabel = "540 kcal",
                isAccepted = true
            ),
            AutoPlanSuggestion(
                id = "s3",
                category = PlanCategory.Nutrition,
                tag = "Snack",
                title = "Greek Yogurt & Chia Crunch",
                subtitle = "Scheduled 45 mins before your fasting window starts",
                metricLabel = "210 kcal",
                isAccepted = false
            ),
            AutoPlanSuggestion(
                id = "s4",
                category = PlanCategory.Workout,
                tag = "Cardio",
                title = "Zone 2 Evening Walk",
                subtitle = "Low-impact recovery to improve overnight sleep depth",
                metricLabel = "25 mins",
                isAccepted = false
            )
        )
    )

    val insights = InsightsUiState(
        selectedRange = InsightTimeRange.Week,
        adherencePercent = 86,
        streakDays = 12,
        avgCalories = 2040,
        targetCalories = 2200,
        weeklyBars = listOf(
            WeeklyBarData("Su", 0.72f, 1890),
            WeeklyBarData("Mo", 0.90f, 2180),
            WeeklyBarData("Tu", 0.84f, 2060),
            WeeklyBarData("We", 0.64f, 1250, isHighlight = true),
            WeeklyBarData("Th", 0.88f, 2140),
            WeeklyBarData("Fr", 0.95f, 2240),
            WeeklyBarData("Sa", 0.79f, 1960)
        ),
        metricCards = listOf(
            InsightMetricCardData(
                id = "m1",
                title = "Avg Protein",
                value = "168",
                unit = "g / day",
                deltaText = "+8%",
                isPositive = true,
                sparkline = listOf(0.55f, 0.62f, 0.70f, 0.68f, 0.81f, 0.88f, 0.92f),
                accentColor = NutriOrange
            ),
            InsightMetricCardData(
                id = "m2",
                title = "Hydration",
                value = "2.4",
                unit = "L / day",
                deltaText = "+0.3L",
                isPositive = true,
                sparkline = listOf(0.5f, 0.65f, 0.6f, 0.72f, 0.78f, 0.80f, 0.85f),
                accentColor = NutriBlue
            ),
            InsightMetricCardData(
                id = "m3",
                title = "Fasting Window",
                value = "15.6",
                unit = "hrs avg",
                deltaText = "+1.2h",
                isPositive = true,
                sparkline = listOf(0.70f, 0.66f, 0.75f, 0.82f, 0.79f, 0.84f, 0.88f),
                accentColor = NutriGreen
            ),
            InsightMetricCardData(
                id = "m4",
                title = "Active Burn",
                value = "540",
                unit = "kcal / day",
                deltaText = "-4%",
                isPositive = false,
                sparkline = listOf(0.85f, 0.80f, 0.74f, 0.76f, 0.69f, 0.65f, 0.68f),
                accentColor = NutriAmber
            )
        )
    )

    val profile = ProfileUiState(
        user = UserProfile(
            displayName = "Johnathan Doe",
            email = "johnathandoe@gmail.com",
            isPremium = false,
            connectedDevicesCount = 1,
            dailyCalorieGoal = 2200
        ),
        settingsItems = listOf(
            SettingsItem("pref", "Preference", "Goals, units & reminders", SettingsIconType.Preference),
            SettingsItem("acc", "Account", "Security, email & sync", SettingsIconType.Account),
            SettingsItem("help", "Help & Feedback", "Guides & support chat", SettingsIconType.HelpFeedback),
            SettingsItem("ai", "AI Companion", "Tone & planning style", SettingsIconType.AiCompanion)
        )
    )

    private object ColorPreset {
        val FatsAmber = androidx.compose.ui.graphics.Color(0xFFF5A623)
    }
}
