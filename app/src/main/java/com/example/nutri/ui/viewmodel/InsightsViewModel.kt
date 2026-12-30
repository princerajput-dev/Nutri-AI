package com.example.nutri.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nutri.AppContainer
import com.example.nutri.data.local.entity.AgendaItemEntity
import com.example.nutri.data.local.entity.MealEntity
import com.example.nutri.data.local.entity.NutritionGoalEntity
import com.example.nutri.data.local.entity.WaterEntryEntity
import com.example.nutri.data.model.InsightMetricCardData
import com.example.nutri.data.model.InsightTimeRange
import com.example.nutri.data.model.InsightsUiState
import com.example.nutri.data.model.PlanCategory
import com.example.nutri.data.model.WeeklyBarData
import com.example.nutri.data.repository.AgendaRepository
import com.example.nutri.data.repository.GoalsRepository
import com.example.nutri.data.repository.MealsRepository
import com.example.nutri.data.repository.RoomGoalsRepository
import com.example.nutri.data.repository.WaterRepository
import com.example.nutri.ui.theme.NutriAmber
import com.example.nutri.ui.theme.NutriBlue
import com.example.nutri.ui.theme.NutriGreen
import com.example.nutri.ui.theme.NutriOrange
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Immutable
data class InsightsDashboardState(
    val uiState: InsightsUiState = InsightsUiState(),
    val loggedDaysCount: Int = 0,
    val totalMealsCount: Int = 0,
    val hasSufficientData: Boolean = false
)

/**
 * Pure, JVM-testable calculation converting raw Room history rows into
 * [InsightsDashboardState] for the selected [InsightTimeRange].
 *
 * Rules aligned with PRD §5.7:
 * - Zero fabricated metrics or invented "active burn".
 * - Missing days are never averaged as zero consumption.
 * - Each historical day is evaluated against the goal snapshot active on that day.
 */
fun calculateInsightsDashboard(
    range: InsightTimeRange,
    endDate: LocalDate,
    meals: List<MealEntity>,
    waterEntries: List<WaterEntryEntity>,
    goals: List<NutritionGoalEntity>,
    agendaItems: List<AgendaItemEntity>,
    zoneId: ZoneId = ZoneId.systemDefault()
): InsightsDashboardState {
    val dayCount = when (range) {
        InsightTimeRange.Week -> 7L
        InsightTimeRange.Month -> 30L
        InsightTimeRange.Quarter -> 90L
    }
    val startDate = endDate.minusDays(dayCount - 1)
    val allDates = (0L until dayCount).map { startDate.plusDays(it) }

    val fallbackGoal = RoomGoalsRepository.defaultGoal("local_user", endDate.toEpochDay())
    fun goalFor(date: LocalDate): NutritionGoalEntity {
        val epochDay = date.toEpochDay()
        return goals.lastOrNull { it.effectiveFrom <= epochDay } ?: fallbackGoal
    }

    val mealsByDate = meals.groupBy { entity ->
        Instant.ofEpochMilli(entity.consumedAt).atZone(zoneId).toLocalDate()
    }
    val waterByDate = waterEntries.groupBy { entity ->
        Instant.ofEpochMilli(entity.recordedAt).atZone(zoneId).toLocalDate()
    }
    val workoutsByDate = agendaItems
        .filter { it.category == PlanCategory.Workout && it.isCompleted }
        .groupBy { LocalDate.ofEpochDay(it.plannedDateEpochDay) }

    val loggedDates = allDates.filter { mealsByDate[it].orEmpty().isNotEmpty() }
    val waterDates = allDates.filter { waterByDate[it].orEmpty().isNotEmpty() }
    val todayGoal = goalFor(endDate)

    // Daily calories & adherence (within 15% of daily target counts as adherent)
    val avgCalories = if (loggedDates.isNotEmpty()) {
        loggedDates.map { date -> mealsByDate[date].orEmpty().sumOf { it.calories } }
            .average()
            .roundToInt()
    } else {
        0
    }

    val adherentDays = loggedDates.count { date ->
        val dayCals = mealsByDate[date].orEmpty().sumOf { it.calories }
        val target = goalFor(date).caloriesTarget
        target > 0 && abs(dayCals - target).toFloat() / target <= 0.15f
    }
    val adherencePercent = if (loggedDates.isNotEmpty()) {
        ((adherentDays.toFloat() / loggedDates.size) * 100f).roundToInt()
    } else {
        0
    }

    // Current consecutive logging streak ending today (or yesterday if nothing logged today yet)
    val streakEnd = if (mealsByDate[endDate].orEmpty().isNotEmpty()) endDate else endDate.minusDays(1)
    var streakDays = 0
    var cursor = streakEnd
    while (cursor >= startDate && mealsByDate[cursor].orEmpty().isNotEmpty()) {
        streakDays++
        cursor = cursor.minusDays(1)
    }

    // Averages across active days only (never treat unlogged days as 0)
    val avgProtein = if (loggedDates.isNotEmpty()) {
        loggedDates.map { date -> mealsByDate[date].orEmpty().sumOf { it.proteinGrams } }
            .average()
            .roundToInt()
    } else {
        null
    }
    val avgCarbs = if (loggedDates.isNotEmpty()) {
        loggedDates.map { date -> mealsByDate[date].orEmpty().sumOf { it.carbsGrams } }
            .average()
            .roundToInt()
    } else {
        null
    }
    val avgWaterLiters = if (waterDates.isNotEmpty()) {
        waterDates.map { date -> waterByDate[date].orEmpty().sumOf { it.amountMl } / 1000.0 }
            .average()
    } else {
        null
    }
    val completedWorkouts = agendaItems.count { it.category == PlanCategory.Workout && it.isCompleted }

    // Chart bars
    val bars: List<WeeklyBarData> = buildCalorieBars(
        range = range,
        allDates = allDates,
        endDate = endDate,
        mealsByDate = mealsByDate,
        targetCalories = todayGoal.caloriesTarget
    )

    // Sparklines from the most recent 7 days (honest 0f when no entry exists)
    val recent7 = (6L downTo 0L).map { endDate.minusDays(it) }
    val proteinSpark = normalizedSparkline(
        values = recent7.map { date -> mealsByDate[date].orEmpty().sumOf { it.proteinGrams }.toFloat() },
        target = todayGoal.proteinTargetGrams.toFloat()
    )
    val carbsSpark = normalizedSparkline(
        values = recent7.map { date -> mealsByDate[date].orEmpty().sumOf { it.carbsGrams }.toFloat() },
        target = todayGoal.carbsTargetGrams.toFloat()
    )
    val waterSpark = normalizedSparkline(
        values = recent7.map { date -> waterByDate[date].orEmpty().sumOf { it.amountMl }.toFloat() },
        target = todayGoal.hydrationTargetMl.toFloat()
    )
    val workoutSpark = normalizedSparkline(
        values = recent7.map { date -> workoutsByDate[date].orEmpty().size.toFloat() },
        target = 1f
    )

    val metricCards = listOf(
        InsightMetricCardData(
            id = "m_protein",
            title = "Avg Protein",
            value = avgProtein?.toString() ?: "—",
            unit = "g / day",
            deltaText = if (avgProtein != null && todayGoal.proteinTargetGrams > 0) {
                "${((avgProtein.toFloat() / todayGoal.proteinTargetGrams) * 100f).roundToInt()}% goal"
            } else {
                "No data"
            },
            isPositive = avgProtein != null && avgProtein >= (todayGoal.proteinTargetGrams * 0.85f),
            sparkline = proteinSpark,
            accentColor = NutriOrange
        ),
        InsightMetricCardData(
            id = "m_water",
            title = "Hydration",
            value = avgWaterLiters?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
            unit = "L / day",
            deltaText = if (avgWaterLiters != null && todayGoal.hydrationTargetMl > 0) {
                "${(((avgWaterLiters * 1000) / todayGoal.hydrationTargetMl) * 100).roundToInt()}% goal"
            } else {
                "No data"
            },
            isPositive = avgWaterLiters != null && (avgWaterLiters * 1000) >= (todayGoal.hydrationTargetMl * 0.8f),
            sparkline = waterSpark,
            accentColor = NutriBlue
        ),
        InsightMetricCardData(
            id = "m_carbs",
            title = "Avg Carbs",
            value = avgCarbs?.toString() ?: "—",
            unit = "g / day",
            deltaText = if (avgCarbs != null && todayGoal.carbsTargetGrams > 0) {
                "${((avgCarbs.toFloat() / todayGoal.carbsTargetGrams) * 100f).roundToInt()}% goal"
            } else {
                "No data"
            },
            isPositive = avgCarbs != null && avgCarbs <= (todayGoal.carbsTargetGrams * 1.1f),
            sparkline = carbsSpark,
            accentColor = NutriAmber
        ),
        InsightMetricCardData(
            id = "m_workouts",
            title = "Workouts",
            value = completedWorkouts.toString(),
            unit = "done (${range.label})",
            deltaText = if (completedWorkouts > 0) "Logged" else "None yet",
            isPositive = completedWorkouts > 0,
            sparkline = workoutSpark,
            accentColor = NutriGreen
        )
    )

    val takeaway = buildDeterministicTakeaway(
        range = range,
        loggedDays = loggedDates.size,
        adherencePercent = adherencePercent,
        avgProtein = avgProtein,
        proteinTarget = todayGoal.proteinTargetGrams,
        avgWaterLiters = avgWaterLiters,
        waterTargetMl = todayGoal.hydrationTargetMl,
        completedWorkouts = completedWorkouts
    )

    val hasAnyData = meals.isNotEmpty() || waterEntries.isNotEmpty() || completedWorkouts > 0

    return InsightsDashboardState(
        uiState = InsightsUiState(
            selectedRange = range,
            adherencePercent = adherencePercent,
            streakDays = streakDays,
            avgCalories = avgCalories,
            targetCalories = todayGoal.caloriesTarget,
            weeklyBars = bars,
            metricCards = metricCards,
            aiTakeaway = takeaway
        ),
        loggedDaysCount = loggedDates.size,
        totalMealsCount = meals.size,
        hasSufficientData = hasAnyData
    )
}

private fun buildCalorieBars(
    range: InsightTimeRange,
    allDates: List<LocalDate>,
    endDate: LocalDate,
    mealsByDate: Map<LocalDate, List<MealEntity>>,
    targetCalories: Int
): List<WeeklyBarData> {
    val safeTarget = targetCalories.coerceAtLeast(1)
    return when (range) {
        InsightTimeRange.Week -> allDates.map { date ->
            val calories = mealsByDate[date].orEmpty().sumOf { it.calories }
            WeeklyBarData(
                dayShort = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).take(2),
                valueRatio = (calories.toFloat() / safeTarget).coerceIn(0f, 1f),
                calories = calories,
                isHighlight = date == endDate
            )
        }

        InsightTimeRange.Month -> {
            // Group 30 days into 4 chronological buckets (W1..W4)
            allDates.chunked(8).mapIndexed { index, bucket ->
                val activeCals = bucket
                    .map { date -> mealsByDate[date].orEmpty().sumOf { it.calories } }
                    .filter { it > 0 }
                val avg = if (activeCals.isNotEmpty()) activeCals.average().roundToInt() else 0
                WeeklyBarData(
                    dayShort = "W${index + 1}",
                    valueRatio = (avg.toFloat() / safeTarget).coerceIn(0f, 1f),
                    calories = avg,
                    isHighlight = bucket.contains(endDate)
                )
            }
        }

        InsightTimeRange.Quarter -> {
            // Group 90 days into 3 monthly buckets
            allDates.chunked(30).map { bucket ->
                val activeCals = bucket
                    .map { date -> mealsByDate[date].orEmpty().sumOf { it.calories } }
                    .filter { it > 0 }
                val avg = if (activeCals.isNotEmpty()) activeCals.average().roundToInt() else 0
                val label = bucket.last().month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                WeeklyBarData(
                    dayShort = label,
                    valueRatio = (avg.toFloat() / safeTarget).coerceIn(0f, 1f),
                    calories = avg,
                    isHighlight = bucket.contains(endDate)
                )
            }
        }
    }
}

private fun normalizedSparkline(values: List<Float>, target: Float): List<Float> {
    val peak = maxOf(values.maxOrNull() ?: 0f, target, 1f)
    return values.map { (it / peak).coerceIn(0f, 1f) }
}

private fun buildDeterministicTakeaway(
    range: InsightTimeRange,
    loggedDays: Int,
    adherencePercent: Int,
    avgProtein: Int?,
    proteinTarget: Int,
    avgWaterLiters: Double?,
    waterTargetMl: Int,
    completedWorkouts: Int
): String {
    if (loggedDays == 0 && avgWaterLiters == null && completedWorkouts == 0) {
        return "Log your first meal, water entry, or workout to unlock real ${range.label} insights—no sample numbers are shown."
    }
    val highlights = mutableListOf<String>()
    if (loggedDays > 0) {
        highlights += "You logged meals on $loggedDays day${if (loggedDays == 1) "" else "s"} with $adherencePercent% goal adherence."
    }
    if (avgProtein != null && proteinTarget > 0) {
        val pct = ((avgProtein.toFloat() / proteinTarget) * 100f).roundToInt()
        highlights += "Average protein is ${avgProtein}g ($pct% of your ${proteinTarget}g target)."
    }
    if (avgWaterLiters != null && waterTargetMl > 0) {
        highlights += "Hydration averages ${String.format(Locale.US, "%.1f", avgWaterLiters)} L/day."
    }
    if (completedWorkouts > 0) {
        highlights += "You completed $completedWorkouts planned workout${if (completedWorkouts == 1) "" else "s"}."
    }
    return highlights.joinToString(" ")
}

@OptIn(ExperimentalCoroutinesApi::class)
class InsightsViewModel(
    private val userId: String,
    private val mealsRepository: MealsRepository,
    private val waterRepository: WaterRepository,
    private val goalsRepository: GoalsRepository,
    private val agendaRepository: AgendaRepository,
    private val todayProvider: () -> LocalDate = LocalDate::now,
    private val zoneId: () -> ZoneId = ZoneId::systemDefault
) : ViewModel() {

    private val _selectedRange = MutableStateFlow(InsightTimeRange.Week)

    val state: StateFlow<InsightsDashboardState> = _selectedRange.flatMapLatest { range ->
        val endDate = todayProvider()
        val days = when (range) {
            InsightTimeRange.Week -> 7L
            InsightTimeRange.Month -> 30L
            InsightTimeRange.Quarter -> 90L
        }
        val startDate = endDate.minusDays(days - 1)

        combine(
            mealsRepository.observeMealsInRange(userId, startDate, endDate),
            waterRepository.observeEntriesInRange(userId, startDate, endDate),
            goalsRepository.observeGoalsUpTo(userId, endDate),
            agendaRepository.observeItemsInRange(userId, startDate, endDate)
        ) { meals, waterEntries, goals, agendaItems ->
            calculateInsightsDashboard(
                range = range,
                endDate = endDate,
                meals = meals,
                waterEntries = waterEntries,
                goals = goals,
                agendaItems = agendaItems,
                zoneId = zoneId()
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = InsightsDashboardState()
    )

    fun selectRange(range: InsightTimeRange) {
        _selectedRange.value = range
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(InsightsViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return InsightsViewModel(
                        userId = container.currentUserId,
                        mealsRepository = container.mealsRepository,
                        waterRepository = container.waterRepository,
                        goalsRepository = container.goalsRepository,
                        agendaRepository = container.agendaRepository
                    ) as T
                }
            }
    }
}
