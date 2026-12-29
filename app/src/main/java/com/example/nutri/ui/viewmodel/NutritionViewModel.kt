package com.example.nutri.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nutri.AppContainer
import com.example.nutri.data.local.entity.MealEntity
import com.example.nutri.data.local.entity.NutritionGoalEntity
import com.example.nutri.data.local.entity.WaterEntryEntity
import com.example.nutri.data.model.DayStripItem
import com.example.nutri.data.model.MacroProgress
import com.example.nutri.data.model.MealFilterChipData
import com.example.nutri.data.model.MealType
import com.example.nutri.data.model.NutritionUiState
import com.example.nutri.data.repository.GoalsRepository
import com.example.nutri.data.repository.MealsRepository
import com.example.nutri.data.repository.RoomGoalsRepository
import com.example.nutri.data.repository.WaterRepository
import com.example.nutri.ui.theme.NutriAmber
import com.example.nutri.ui.theme.NutriBlue
import com.example.nutri.ui.theme.NutriOrange
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Pure, Android-free totals calculated from stored [MealEntity] rows and the
 * active [NutritionGoalEntity] snapshot.
 *
 * Kept separate from Compose so it can be reused by Insights and unit-tested
 * directly on the JVM.
 */
@Immutable
data class DailyNutritionTotals(
    val consumedCalories: Int,
    val targetCalories: Int,
    val remainingCalories: Int,
    val overTargetCalories: Int,
    val calorieGoalPercent: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int
) {
    val isOverTarget: Boolean
        get() = overTargetCalories > 0
}

fun calculateDailyNutritionTotals(
    meals: List<MealEntity>,
    goal: NutritionGoalEntity
): DailyNutritionTotals {
    val consumedCalories = meals.sumOf { it.calories }
    val proteinGrams = meals.sumOf { it.proteinGrams }
    val carbsGrams = meals.sumOf { it.carbsGrams }
    val fatGrams = meals.sumOf { it.fatGrams }
    val targetCalories = goal.caloriesTarget.coerceAtLeast(0)

    val percent = if (targetCalories > 0) {
        ((consumedCalories.toFloat() / targetCalories) * 100f).roundToInt().coerceAtLeast(0)
    } else {
        0
    }

    return DailyNutritionTotals(
        consumedCalories = consumedCalories,
        targetCalories = targetCalories,
        remainingCalories = (targetCalories - consumedCalories).coerceAtLeast(0),
        overTargetCalories = (consumedCalories - targetCalories).coerceAtLeast(0),
        calorieGoalPercent = percent,
        proteinGrams = proteinGrams,
        carbsGrams = carbsGrams,
        fatGrams = fatGrams
    )
}

/**
 * Complete reactive state for the Nutrition tab backed by Room.
 *
 * Wraps the existing [NutritionUiState] so `NutritionScreen` can keep its
 * visual layout untouched while gaining real meal lists, goal snapshots,
 * remaining/over-target values, and error feedback.
 */
@Immutable
data class NutritionDashboardState(
    val uiState: NutritionUiState = NutritionUiState(isLoading = true),
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedMealType: MealType = MealType.Lunch,
    val mealsForDay: List<MealEntity> = emptyList(),
    val waterEntriesForDay: List<WaterEntryEntity> = emptyList(),
    val waterConsumedMl: Int = 0,
    val activeGoal: NutritionGoalEntity = RoomGoalsRepository.defaultGoal("local_user"),
    val totals: DailyNutritionTotals = calculateDailyNutritionTotals(
        meals = emptyList(),
        goal = RoomGoalsRepository.defaultGoal("local_user")
    ),
    val errorMessage: String? = null
) {
    val filteredMeals: List<MealEntity>
        get() = mealsForDay.filter { it.mealType == selectedMealType }

    val waterTargetMl: Int
        get() = activeGoal.hydrationTargetMl

    val waterProgress: Float
        get() = if (waterTargetMl > 0) {
            (waterConsumedMl.toFloat() / waterTargetMl).coerceIn(0f, 1f)
        } else {
            0f
        }

    val canUndoWater: Boolean
        get() = waterEntriesForDay.isNotEmpty()
}

/**
 * ViewModel for the Nutrition tab (Meals, Goals, and Hydration).
 *
 * Data flow:
 * `selectedDate` -> `flatMapLatest` -> Room `Flow`s (meals + active goal + water)
 *   -> `combine` with UI selections -> immutable `StateFlow<NutritionDashboardState>`
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModel(
    private val userId: String,
    private val mealsRepository: MealsRepository,
    private val goalsRepository: GoalsRepository,
    private val waterRepository: WaterRepository,
    private val todayProvider: () -> LocalDate = LocalDate::now,
    private val zoneId: () -> ZoneId = ZoneId::systemDefault
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(todayProvider())
    private val _selectedMealType = MutableStateFlow(MealType.Lunch)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val mealsForSelectedDate = _selectedDate.flatMapLatest { date ->
        mealsRepository.observeMealsForDate(userId = userId, date = date)
    }

    private val goalForSelectedDate = _selectedDate.flatMapLatest { date ->
        goalsRepository.observeGoalForDate(userId = userId, date = date)
    }

    private val waterForSelectedDate = _selectedDate.flatMapLatest { date ->
        waterRepository.observeEntriesForDate(userId = userId, date = date)
    }

    private val dayDataFlow = combine(
        mealsForSelectedDate,
        goalForSelectedDate,
        waterForSelectedDate,
        ::Triple
    )

    val state: StateFlow<NutritionDashboardState> = combine(
        _selectedDate,
        _selectedMealType,
        dayDataFlow,
        _errorMessage
    ) { selectedDate, selectedMealType, (meals, goal, waterEntries), errorMessage ->
        val totals = calculateDailyNutritionTotals(meals = meals, goal = goal)
        val waterConsumedMl = waterEntries.sumOf { it.amountMl }
        val days = buildWeekStrip(anchorDate = todayProvider(), selectedDate = selectedDate)
        val mealChips = MealType.entries.map { mealType ->
            MealFilterChipData(
                mealType = mealType,
                isCompleted = meals.any { it.mealType == mealType },
                isSelected = mealType == selectedMealType
            )
        }
        val macros = listOf(
            MacroProgress(
                label = "Protein",
                currentGrams = totals.proteinGrams,
                targetGrams = goal.proteinTargetGrams,
                accentColor = NutriOrange
            ),
            MacroProgress(
                label = "Carbs",
                currentGrams = totals.carbsGrams,
                targetGrams = goal.carbsTargetGrams,
                accentColor = NutriAmber
            ),
            MacroProgress(
                label = "Fats",
                currentGrams = totals.fatGrams,
                targetGrams = goal.fatTargetGrams,
                accentColor = NutriBlue
            )
        )

        NutritionDashboardState(
            uiState = NutritionUiState(
                days = days,
                mealChips = mealChips,
                consumedCalories = totals.consumedCalories,
                targetCalories = totals.targetCalories,
                calorieGoalPercent = totals.calorieGoalPercent,
                macros = macros,
                isLoading = false
            ),
            selectedDate = selectedDate,
            selectedMealType = selectedMealType,
            mealsForDay = meals,
            waterEntriesForDay = waterEntries,
            waterConsumedMl = waterConsumedMl,
            activeGoal = goal,
            totals = totals,
            errorMessage = errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = NutritionDashboardState(
            selectedDate = _selectedDate.value,
            activeGoal = RoomGoalsRepository.defaultGoal(userId, _selectedDate.value.toEpochDay())
        )
    )

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun selectDayById(dayId: String) {
        val parsed = runCatching { LocalDate.parse(dayId) }.getOrNull() ?: return
        _selectedDate.value = parsed
    }

    fun selectMealFilter(mealType: MealType) {
        _selectedMealType.value = mealType
    }

    fun addMeal(
        name: String,
        mealType: MealType,
        servingSize: String,
        calories: Int,
        proteinGrams: Int,
        carbsGrams: Int,
        fatGrams: Int,
        date: LocalDate = _selectedDate.value
    ) {
        if (name.isBlank()) {
            _errorMessage.value = "Meal name cannot be empty."
            return
        }
        viewModelScope.launch {
            runCatching {
                val consumedAt = timestampForDate(date)
                mealsRepository.addMeal(
                    userId = userId,
                    name = name,
                    mealType = mealType,
                    servingSize = servingSize,
                    calories = calories,
                    proteinGrams = proteinGrams,
                    carbsGrams = carbsGrams,
                    fatGrams = fatGrams,
                    consumedAt = consumedAt
                )
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to save meal."
            }
        }
    }

    fun updateMeal(meal: MealEntity) {
        if (meal.name.isBlank()) {
            _errorMessage.value = "Meal name cannot be empty."
            return
        }
        viewModelScope.launch {
            runCatching {
                mealsRepository.updateMeal(meal)
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to update meal."
            }
        }
    }

    fun deleteMeal(mealId: String) {
        viewModelScope.launch {
            runCatching {
                mealsRepository.deleteMeal(mealId)
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to delete meal."
            }
        }
    }

    fun saveGoal(
        caloriesTarget: Int,
        proteinTargetGrams: Int,
        carbsTargetGrams: Int,
        fatTargetGrams: Int,
        hydrationTargetMl: Int,
        effectiveDate: LocalDate = _selectedDate.value
    ) {
        if (caloriesTarget <= 0) {
            _errorMessage.value = "Calorie target must be greater than zero."
            return
        }
        viewModelScope.launch {
            runCatching {
                goalsRepository.saveGoal(
                    userId = userId,
                    effectiveDate = effectiveDate,
                    caloriesTarget = caloriesTarget,
                    proteinTargetGrams = proteinTargetGrams,
                    carbsTargetGrams = carbsTargetGrams,
                    fatTargetGrams = fatTargetGrams,
                    hydrationTargetMl = hydrationTargetMl
                )
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to save goal."
            }
        }
    }

    fun addWater(
        amountMl: Int,
        date: LocalDate = _selectedDate.value
    ) {
        if (amountMl <= 0) {
            _errorMessage.value = "Water amount must be greater than zero."
            return
        }
        viewModelScope.launch {
            runCatching {
                waterRepository.addWater(
                    userId = userId,
                    amountMl = amountMl,
                    recordedAt = timestampForDate(date)
                )
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to log water."
            }
        }
    }

    fun undoLastWaterEntry() {
        val lastEntry = state.value.waterEntriesForDay.lastOrNull() ?: return
        viewModelScope.launch {
            runCatching {
                waterRepository.deleteEntry(lastEntry.id)
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to undo water entry."
            }
        }
    }

    fun clearError() {
        _errorMessage.update { null }
    }

    private fun buildWeekStrip(anchorDate: LocalDate, selectedDate: LocalDate): List<DayStripItem> {
        val startDate = anchorDate.minusDays(3)
        return (0L..6L).map { offset ->
            val date = startDate.plusDays(offset)
            val shortName = date.dayOfWeek
                .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                .take(2)
            DayStripItem(
                id = date.toString(),
                dayShort = shortName,
                dayNumber = date.dayOfMonth.toString(),
                isSelected = date == selectedDate
            )
        }
    }

    private fun timestampForDate(date: LocalDate): Long {
        val now = java.time.LocalTime.now(zoneId())
        return date.atTime(now).atZone(zoneId()).toInstant().toEpochMilli()
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(NutritionViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return NutritionViewModel(
                        userId = container.currentUserId,
                        mealsRepository = container.mealsRepository,
                        goalsRepository = container.goalsRepository,
                        waterRepository = container.waterRepository
                    ) as T
                }
            }
    }
}
