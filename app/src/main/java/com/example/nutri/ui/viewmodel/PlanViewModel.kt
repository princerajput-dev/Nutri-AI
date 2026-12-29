package com.example.nutri.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nutri.AppContainer
import com.example.nutri.data.local.entity.AgendaItemEntity
import com.example.nutri.data.model.AgendaItem
import com.example.nutri.data.model.CalendarDaySchedule
import com.example.nutri.data.model.PlanCategory
import com.example.nutri.data.model.PlanUiState
import com.example.nutri.data.model.PlanViewMode
import com.example.nutri.data.repository.AgendaRepository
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
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val PLAN_HEADER_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMMM, yyyy", Locale.ENGLISH)
private val DISPLAY_TIME_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
private val PARSE_TIME_FORMATTERS: List<DateTimeFormatter> = listOf(
    DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
    DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH),
    DateTimeFormatter.ofPattern("H:mm", Locale.ENGLISH),
    DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
)

fun formatMinutesToTimeLabel(minutesOfDay: Int?): String? {
    if (minutesOfDay == null || minutesOfDay !in 0..1_439) return null
    val time = LocalTime.of(minutesOfDay / 60, minutesOfDay % 60)
    return time.format(DISPLAY_TIME_FORMATTER)
}

fun parseTimeLabelToMinutes(input: String): Int? {
    val normalized = input.trim().uppercase(Locale.ENGLISH)
    if (normalized.isEmpty()) return null
    for (formatter in PARSE_TIME_FORMATTERS) {
        val parsed = runCatching { LocalTime.parse(normalized, formatter) }.getOrNull()
        if (parsed != null) return parsed.hour * 60 + parsed.minute
    }
    return null
}

@Immutable
data class PlanDashboardState(
    val uiState: PlanUiState = PlanUiState(),
    val selectedDate: LocalDate = LocalDate.now(),
    val rawItemsForDay: List<AgendaItemEntity> = emptyList(),
    val errorMessage: String? = null
)

/**
 * ViewModel for Plan Your Day backed by Room (`agenda_items`).
 *
 * Computes real 7-day calendar dots from Room and keeps agenda items ordered
 * chronologically by `timeMinutesOfDay`.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PlanViewModel(
    private val userId: String,
    private val agendaRepository: AgendaRepository,
    private val todayProvider: () -> LocalDate = LocalDate::now
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(todayProvider())
    private val _selectedCategory = MutableStateFlow(PlanCategory.Workout)
    private val _viewMode = MutableStateFlow(PlanViewMode.Calendar)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val itemsForWeek = _selectedDate.flatMapLatest { selectedDate ->
        val startDate = selectedDate.minusDays(3)
        val endDate = selectedDate.plusDays(3)
        agendaRepository.observeItemsInRange(
            userId = userId,
            startDate = startDate,
            endDate = endDate
        )
    }

    private val uiFilters = combine(
        _selectedCategory,
        _viewMode,
        _errorMessage,
        ::Triple
    )

    val state: StateFlow<PlanDashboardState> = combine(
        _selectedDate,
        itemsForWeek,
        uiFilters
    ) { selectedDate, weekItems, (category, viewMode, errorMessage) ->
        val selectedEpochDay = selectedDate.toEpochDay()
        val rawForDay = weekItems.filter { it.plannedDateEpochDay == selectedEpochDay }
        val itemsByDay = weekItems.groupBy { it.plannedDateEpochDay }

        val startDate = selectedDate.minusDays(3)
        val calendarDays = (0L..6L).map { offset ->
            val date = startDate.plusDays(offset)
            val dayItems = itemsByDay[date.toEpochDay()].orEmpty()
            val dotCategories = dayItems.map { it.category }.take(10)
            val dotRows = dotCategories.chunked(2)

            CalendarDaySchedule(
                id = date.toString(),
                dayNumber = date.dayOfMonth.toString(),
                dayShort = date.dayOfWeek
                    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                    .take(2),
                isSelected = date == selectedDate,
                dotRows = dotRows
            )
        }

        val agendaUiItems = rawForDay.map { entity ->
            val formattedTime = formatMinutesToTimeLabel(entity.timeMinutesOfDay)
            val timeWithDuration = when {
                formattedTime != null && entity.durationMinutes != null ->
                    "$formattedTime • ${entity.durationMinutes} min"
                formattedTime != null -> formattedTime
                entity.durationMinutes != null -> "${entity.durationMinutes} min"
                else -> null
            }
            AgendaItem(
                id = entity.id,
                category = entity.category,
                typeLabel = entity.typeLabel,
                title = entity.title,
                timeLabel = timeWithDuration,
                isCompleted = entity.isCompleted
            )
        }

        PlanDashboardState(
            uiState = PlanUiState(
                dateHeaderLabel = selectedDate.format(PLAN_HEADER_FORMATTER),
                selectedCategory = category,
                viewMode = viewMode,
                calendarDays = calendarDays,
                agendaItems = agendaUiItems,
                isAutoPlanning = false
            ),
            selectedDate = selectedDate,
            rawItemsForDay = rawForDay,
            errorMessage = errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlanDashboardState(selectedDate = _selectedDate.value)
    )

    fun selectCategory(category: PlanCategory) {
        _selectedCategory.value = category
    }

    fun selectViewMode(mode: PlanViewMode) {
        _viewMode.value = mode
    }

    fun selectCalendarDay(dayId: String) {
        val parsed = runCatching { LocalDate.parse(dayId) }.getOrNull() ?: return
        _selectedDate.value = parsed
    }

    fun shiftDate(deltaDays: Int) {
        _selectedDate.update { it.plusDays(deltaDays.toLong()) }
    }

    fun addAgendaItem(
        category: PlanCategory,
        typeLabel: String,
        title: String,
        timeText: String,
        durationMinutes: Int?,
        notes: String = "",
        date: LocalDate = _selectedDate.value
    ) {
        if (title.isBlank()) {
            _errorMessage.value = "Title cannot be empty."
            return
        }
        viewModelScope.launch {
            runCatching {
                agendaRepository.addItem(
                    userId = userId,
                    date = date,
                    category = category,
                    typeLabel = typeLabel,
                    title = title,
                    timeMinutesOfDay = parseTimeLabelToMinutes(timeText),
                    durationMinutes = durationMinutes,
                    notes = notes
                )
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to save agenda item."
            }
        }
    }

    fun updateAgendaItem(
        existing: AgendaItemEntity,
        category: PlanCategory,
        typeLabel: String,
        title: String,
        timeText: String,
        durationMinutes: Int?,
        notes: String
    ) {
        if (title.isBlank()) {
            _errorMessage.value = "Title cannot be empty."
            return
        }
        viewModelScope.launch {
            runCatching {
                agendaRepository.updateItem(
                    existing.copy(
                        category = category,
                        typeLabel = typeLabel,
                        title = title,
                        timeMinutesOfDay = parseTimeLabelToMinutes(timeText),
                        durationMinutes = durationMinutes,
                        notes = notes
                    )
                )
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to update agenda item."
            }
        }
    }

    fun toggleAgendaCompleted(itemId: String) {
        val current = state.value.rawItemsForDay.firstOrNull { it.id == itemId } ?: return
        viewModelScope.launch {
            runCatching {
                agendaRepository.setCompleted(
                    itemId = itemId,
                    isCompleted = !current.isCompleted
                )
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to update completion."
            }
        }
    }

    fun deleteAgendaItem(itemId: String) {
        viewModelScope.launch {
            runCatching {
                agendaRepository.deleteItem(itemId)
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to delete agenda item."
            }
        }
    }

    fun clearError() {
        _errorMessage.update { null }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(PlanViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return PlanViewModel(
                        userId = container.currentUserId,
                        agendaRepository = container.agendaRepository
                    ) as T
                }
            }
    }
}
