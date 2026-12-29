package com.example.nutri.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutri.data.model.AgendaItem
import com.example.nutri.data.model.CalendarDaySchedule
import com.example.nutri.data.model.PlanCategory
import com.example.nutri.data.model.PlanUiState
import com.example.nutri.data.model.PlanViewMode
import com.example.nutri.data.repository.NutriSampleData
import com.example.nutri.ui.components.NutriCard
import com.example.nutri.ui.components.NutriCircleIconButton
import com.example.nutri.ui.icons.NutriIcons
import com.example.nutri.ui.theme.TABULAR_NUMS
import com.example.nutri.ui.theme.NutriBorder
import com.example.nutri.ui.theme.NutriCanvas
import com.example.nutri.ui.theme.NutriDivider
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriSurface
import com.example.nutri.ui.theme.NutriSurfaceMuted
import com.example.nutri.ui.theme.NutriTextPrimary
import com.example.nutri.ui.theme.NutriTextSecondary
import com.example.nutri.ui.theme.NutriTextTertiary
import com.example.nutri.ui.theme.NutriTheme

@Composable
fun PlanYourDayScreen(
    uiState: PlanUiState,
    onSelectCategory: (PlanCategory) -> Unit,
    onSelectViewMode: (PlanViewMode) -> Unit,
    onSelectCalendarDay: (String) -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onAutoPlanClick: () -> Unit,
    onAddAgendaClick: () -> Unit,
    onToggleAgendaItem: (String) -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 108.dp,
    onEditAgendaItem: (String) -> Unit = {},
    onDeleteAgendaItem: (String) -> Unit = {}
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NutriCanvas)
    ) {
        val horizontalPadding = when {
            maxWidth < 360.dp -> 14.dp
            maxWidth > 600.dp -> 28.dp
            else -> 18.dp
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 10.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "top_bar") {
                PlanTopBar(
                    viewMode = uiState.viewMode,
                    onSelectViewMode = onSelectViewMode
                )
            }

            item(key = "action_bar") {
                PlanActionBar(
                    selectedCategory = uiState.selectedCategory,
                    onSelectCategory = onSelectCategory,
                    onAutoPlanClick = onAutoPlanClick
                )
            }

            item(key = "date_header") {
                DateNavigationHeader(
                    dateLabel = uiState.dateHeaderLabel,
                    onPrevious = onPreviousDay,
                    onNext = onNextDay
                )
            }

            if (uiState.viewMode == PlanViewMode.Calendar) {
                item(key = "calendar_matrix") {
                    WeekScheduleMatrix(
                        days = uiState.calendarDays,
                        onSelectDay = onSelectCalendarDay
                    )
                }
            }

            item(key = "agenda_header") {
                AgendaSectionHeader(onAddClick = onAddAgendaClick)
            }

            if (uiState.agendaItems.isEmpty()) {
                item(key = "agenda_empty") {
                    NutriCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        borderColor = NutriBorder,
                        contentPadding = PaddingValues(16.dp),
                        onClick = onAddAgendaClick
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Nothing planned for this day",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NutriTextPrimary
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "Tap to schedule a workout or meal",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    color = NutriTextSecondary
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            } else {
                items(items = uiState.agendaItems, key = { it.id }) { item ->
                    AgendaRowCard(
                        item = item,
                        isEmphasized = item.category == uiState.selectedCategory,
                        onClick = { onToggleAgendaItem(item.id) },
                        onEditClick = { onEditAgendaItem(item.id) },
                        onDeleteClick = { onDeleteAgendaItem(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanTopBar(
    viewMode: PlanViewMode,
    onSelectViewMode: (PlanViewMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Plan Your Day",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = NutriTextPrimary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Surface(
            shape = CircleShape,
            color = NutriSurface,
            border = BorderStroke(1.dp, NutriBorder)
        ) {
            Row(
                modifier = Modifier.padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ViewToggleButton(
                    icon = NutriIcons.Calendar,
                    contentDescription = "Calendar view",
                    selected = viewMode == PlanViewMode.Calendar,
                    onClick = { onSelectViewMode(PlanViewMode.Calendar) }
                )
                ViewToggleButton(
                    icon = NutriIcons.ListRows,
                    contentDescription = "List view",
                    selected = viewMode == PlanViewMode.List,
                    onClick = { onSelectViewMode(PlanViewMode.List) }
                )
            }
        }
    }
}

@Composable
private fun ViewToggleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) NutriSurfaceMuted else Color.Transparent,
        label = "viewToggleBg"
    )
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 40.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) NutriTextPrimary else NutriTextSecondary,
            modifier = Modifier.size(19.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanActionBar(
    selectedCategory: PlanCategory,
    onSelectCategory: (PlanCategory) -> Unit,
    onAutoPlanClick: () -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Segmented Workout | Nutrition toggle (typo fixed from mockup)
        Surface(
            shape = CircleShape,
            color = NutriSurface,
            border = BorderStroke(1.dp, NutriBorder)
        ) {
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategorySegmentPill(
                    label = PlanCategory.Workout.label,
                    icon = NutriIcons.Dumbbell,
                    selected = selectedCategory == PlanCategory.Workout,
                    onClick = { onSelectCategory(PlanCategory.Workout) }
                )
                VerticalDivider(
                    modifier = Modifier
                        .height(20.dp)
                        .padding(horizontal = 2.dp),
                    thickness = 1.dp,
                    color = NutriDivider
                )
                CategorySegmentPill(
                    label = PlanCategory.Nutrition.label,
                    icon = NutriIcons.Utensils,
                    selected = selectedCategory == PlanCategory.Nutrition,
                    onClick = { onSelectCategory(PlanCategory.Nutrition) }
                )
            }
        }

        // Auto-Plan sparkle pill button
        Surface(
            modifier = Modifier
                .height(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onAutoPlanClick),
            shape = CircleShape,
            color = NutriSurface,
            border = BorderStroke(1.dp, NutriOrange.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = NutriIcons.Sparkle,
                    contentDescription = null,
                    tint = NutriOrange,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Auto-Plan",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NutriOrange
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CategorySegmentPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) NutriSurfaceMuted else Color.Transparent,
        label = "segBg"
    )
    Row(
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) NutriTextPrimary else NutriTextSecondary,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) NutriTextPrimary else NutriTextSecondary
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun DateNavigationHeader(
    dateLabel: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = NutriTextPrimary,
                fontFeatureSettings = TABULAR_NUMS
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            NutriCircleIconButton(
                icon = NutriIcons.ChevronLeft,
                contentDescription = "Previous day",
                onClick = onPrevious,
                visualSize = 36.dp,
                iconSize = 16.dp
            )
            NutriCircleIconButton(
                icon = NutriIcons.ChevronRight,
                contentDescription = "Next day",
                onClick = onNext,
                visualSize = 36.dp,
                iconSize = 16.dp
            )
        }
    }
}

@Composable
private fun WeekScheduleMatrix(
    days: List<CalendarDaySchedule>,
    onSelectDay: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        days.forEach { day ->
            val bgColor by animateColorAsState(
                targetValue = if (day.isSelected) NutriSurface else Color(0xFFECEDF1),
                label = "calDayBg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (day.isSelected) NutriBorder else Color.Transparent,
                label = "calDayBorder"
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(132.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectDay(day.id) },
                shape = RoundedCornerShape(12.dp),
                color = bgColor,
                border = BorderStroke(1.dp, borderColor),
                shadowElevation = if (day.isSelected) 2.dp else 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 10.dp, horizontal = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = day.dayNumber,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = if (day.isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = NutriTextPrimary,
                            fontFeatureSettings = TABULAR_NUMS
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = day.dayShort,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            color = if (day.isSelected) NutriTextSecondary else NutriTextTertiary
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Compact vertical stack of micro-dots/icons representing scheduled items
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        day.dotRows.take(5).forEach { rowCategories ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                rowCategories.forEach { category ->
                                    Icon(
                                        imageVector = if (category == PlanCategory.Workout) {
                                            NutriIcons.Dumbbell
                                        } else {
                                            NutriIcons.Utensils
                                        },
                                        contentDescription = null,
                                        tint = if (day.isSelected && category == PlanCategory.Workout) {
                                            NutriOrange
                                        } else {
                                            NutriTextSecondary.copy(alpha = 0.8f)
                                        },
                                        modifier = Modifier.size(9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgendaSectionHeader(
    onAddClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Agenda",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = NutriTextPrimary
            )
        )

        Surface(
            modifier = Modifier
                .height(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onAddClick),
            shape = CircleShape,
            color = Color.Transparent
        ) {
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    shape = CircleShape,
                    color = NutriSurface,
                    border = BorderStroke(1.dp, NutriBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = NutriIcons.PlusCircle,
                            contentDescription = null,
                            tint = NutriTextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NutriTextPrimary
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AgendaRowCard(
    item: AgendaItem,
    isEmphasized: Boolean,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val icon = when (item.category) {
        PlanCategory.Workout -> NutriIcons.Dumbbell
        PlanCategory.Nutrition -> NutriIcons.Utensils
    }
    val iconBg = when {
        item.isCompleted -> NutriOrangeSoft
        isEmphasized -> Color(0xFFECEEF2)
        else -> NutriSurfaceMuted
    }

    NutriCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderColor = if (item.isCompleted) NutriOrange.copy(alpha = 0.28f) else NutriBorder,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.isCompleted) NutriIcons.Check else icon,
                    contentDescription = null,
                    tint = if (item.isCompleted) NutriOrange else NutriTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.typeLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.isCompleted) NutriTextSecondary else NutriTextPrimary,
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        color = NutriTextSecondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (item.timeLabel != null) {
                Text(
                    text = item.timeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        color = NutriTextTertiary,
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onEditClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = NutriIcons.EditPencil,
                    contentDescription = "Edit ${item.title}",
                    tint = NutriTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDeleteClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = NutriIcons.CloseCircle,
                    contentDescription = "Delete ${item.title}",
                    tint = NutriTextTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Preview(
    name = "Plan Your Day — Standard Phone",
    device = "spec:width=411dp,height=891dp,dpi=420",
    showSystemUi = false
)
@Composable
private fun PlanYourDayStandardPreview() {
    NutriTheme {
        PlanYourDayScreen(
            uiState = NutriSampleData.plan,
            onSelectCategory = {},
            onSelectViewMode = {},
            onSelectCalendarDay = {},
            onPreviousDay = {},
            onNextDay = {},
            onAutoPlanClick = {},
            onAddAgendaClick = {},
            onToggleAgendaItem = {}
        )
    }
}

//@Preview(
//    name = "Plan Your Day — Compact Phone",
//    device = "spec:width=340dp,height=740dp,dpi=420",
//    showSystemUi = false
//)
//@Composable
//private fun PlanYourDayCompactPreview() {
//    NutriTheme {
//        PlanYourDayScreen(
//            uiState = NutriSampleData.plan,
//            onSelectCategory = {},
//            onSelectViewMode = {},
//            onSelectCalendarDay = {},
//            onPreviousDay = {},
//            onNextDay = {},
//            onAutoPlanClick = {},
//            onAddAgendaClick = {},
//            onToggleAgendaItem = {}
//        )
//    }
//}
