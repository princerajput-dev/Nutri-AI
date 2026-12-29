package com.example.nutri.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutri.data.local.entity.MealEntity
import com.example.nutri.data.model.DayStripItem
import com.example.nutri.data.model.MacroProgress
import com.example.nutri.data.model.MealFilterChipData
import com.example.nutri.data.model.MealType
import com.example.nutri.data.model.NutritionUiState
import com.example.nutri.data.model.RecipePreview
import com.example.nutri.data.repository.NutriSampleData
import com.example.nutri.ui.components.NutriAvatar
import com.example.nutri.ui.components.NutriCard
import com.example.nutri.ui.components.NutriProgressRing
import com.example.nutri.ui.components.NutriRecipeBowlArt
import com.example.nutri.ui.icons.NutriIcons
import com.example.nutri.ui.theme.TABULAR_NUMS
import com.example.nutri.ui.theme.NutriBlue
import com.example.nutri.ui.theme.NutriBorder
import com.example.nutri.ui.theme.NutriCanvas
import com.example.nutri.ui.theme.NutriDivider
import com.example.nutri.ui.theme.NutriNumericStyles
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriOrangeTrack
import com.example.nutri.ui.theme.NutriRose
import com.example.nutri.ui.theme.NutriSkyBlue
import com.example.nutri.ui.theme.NutriSurface
import com.example.nutri.ui.theme.NutriSurfaceElevated
import com.example.nutri.ui.theme.NutriSurfaceMuted
import com.example.nutri.ui.theme.NutriTextPrimary
import com.example.nutri.ui.theme.NutriTextSecondary
import com.example.nutri.ui.theme.NutriTextTertiary
import com.example.nutri.ui.theme.NutriTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun NutritionScreen(
    uiState: NutritionUiState,
    onSelectDay: (String) -> Unit,
    onSelectMeal: (MealType) -> Unit,
    onToggleMealCompleted: (MealType) -> Unit,
    onRecipeClick: (RecipePreview) -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 108.dp,
    selectedMealType: MealType = MealType.Lunch,
    loggedMeals: List<MealEntity> = emptyList(),
    remainingCalories: Int = (uiState.targetCalories - uiState.consumedCalories).coerceAtLeast(0),
    overTargetCalories: Int = (uiState.consumedCalories - uiState.targetCalories).coerceAtLeast(0),
    onAddMealClick: () -> Unit = {},
    onEditMealClick: (MealEntity) -> Unit = {},
    onDeleteMealClick: (MealEntity) -> Unit = {},
    onEditGoalsClick: () -> Unit = {},
    waterConsumedMl: Int = 0,
    waterTargetMl: Int = 2500,
    canUndoWater: Boolean = false,
    onQuickAddWater: (Int) -> Unit = {},
    onCustomWaterClick: () -> Unit = {},
    onUndoWaterClick: () -> Unit = {}
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val horizontalPadding = remember(screenWidth) {
        when {
            screenWidth < 360.dp -> 14.dp
            screenWidth > 600.dp -> 28.dp
            else -> 18.dp
        }
    }
    val contentWidth = (screenWidth - horizontalPadding * 2).coerceAtLeast(240.dp)
    val recipeCardWidth = (contentWidth * 0.68f).coerceIn(210.dp, 300.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NutriCanvas)
    ) {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                top = 10.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                NutritionTopBar(
                    displayName = uiState.userDisplayName,
                    onAvatarClick = onAvatarClick,
                    onEditGoalsClick = onEditGoalsClick,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )
            }

            item(key = "week_strip") {
                NutritionWeekStrip(
                    days = uiState.days,
                    onSelectDay = onSelectDay,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )
            }

            item(key = "meal_chips") {
                MealFilterChipRow(
                    chips = uiState.mealChips,
                    onSelectMeal = onSelectMeal,
                    onToggleMealCompleted = onToggleMealCompleted,
                    horizontalPadding = horizontalPadding
                )
            }

            item(key = "summary_card") {
                TodaysNutritionCard(
                    consumedCalories = uiState.consumedCalories,
                    targetCalories = uiState.targetCalories,
                    goalPercent = uiState.calorieGoalPercent,
                    remainingCalories = remainingCalories,
                    overTargetCalories = overTargetCalories,
                    macros = uiState.macros,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )
            }

            item(key = "logged_meals_header") {
                LoggedMealsHeader(
                    mealType = selectedMealType,
                    onAddMealClick = onAddMealClick,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )
            }

            if (loggedMeals.isEmpty()) {
                item(key = "logged_meals_empty") {
                    EmptyLoggedMealCard(
                        mealType = selectedMealType,
                        onAddMealClick = onAddMealClick,
                        modifier = Modifier.padding(horizontal = horizontalPadding)
                    )
                }
            } else {
                items(
                    items = loggedMeals,
                    key = { "meal_${it.id}" }
                ) { meal ->
                    val onEdit = remember(meal.id, onEditMealClick) { { onEditMealClick(meal) } }
                    val onDelete = remember(meal.id, onDeleteMealClick) { { onDeleteMealClick(meal) } }
                    LoggedMealRow(
                        meal = meal,
                        onEditClick = onEdit,
                        onDeleteClick = onDelete,
                        modifier = Modifier.padding(horizontal = horizontalPadding)
                    )
                }
            }

            item(key = "hydration_card") {
                HydrationCard(
                    consumedMl = waterConsumedMl,
                    targetMl = waterTargetMl,
                    canUndo = canUndoWater,
                    onQuickAdd = onQuickAddWater,
                    onCustomClick = onCustomWaterClick,
                    onUndoClick = onUndoWaterClick,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )
            }

            item(key = "bottom_split_cards") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = uiState.recipes, key = { it.id }) { recipe ->
                        RecipePreviewCard(
                            recipe = recipe,
                            onClick = { onRecipeClick(recipe) },
                            modifier = Modifier.width(recipeCardWidth)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NutritionTopBar(
    displayName: String,
    onAvatarClick: () -> Unit,
    onEditGoalsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onAvatarClick),
            contentAlignment = Alignment.CenterStart
        ) {
            NutriAvatar(
                displayName = displayName,
                size = 38.dp,
                borderColor = Color.White
            )
        }

        Text(
            text = "Nutrition",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = NutriTextPrimary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Surface(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onEditGoalsClick),
            shape = CircleShape,
            color = NutriOrangeSoft
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = NutriIcons.EditPencil,
                    contentDescription = "Edit goals",
                    tint = NutriOrange,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Goals",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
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
private fun NutritionWeekStrip(
    days: List<DayStripItem>,
    onSelectDay: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.forEach { day ->
            val containerColor = if (day.isSelected) NutriSurface else Color.Transparent
            val borderColor = if (day.isSelected) NutriBorder else Color.Transparent

            val onDayClick = remember(day.id, onSelectDay) { { onSelectDay(day.id) } }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(if (day.isSelected) 66.dp else 56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDayClick
                    ),
                shape = RoundedCornerShape(14.dp),
                color = containerColor,
                border = BorderStroke(1.dp, borderColor),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = day.dayShort,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = if (day.isSelected) FontWeight.Medium else FontWeight.Normal,
                            color = if (day.isSelected) NutriTextSecondary else NutriTextTertiary
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = day.dayNumber,
                        style = if (day.isSelected) {
                            NutriNumericStyles.DayNumberSelected
                        } else {
                            NutriNumericStyles.DayNumber.copy(
                                color = NutriTextPrimary.copy(alpha = 0.88f)
                            )
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MealFilterChipRow(
    chips: List<MealFilterChipData>,
    onSelectMeal: (MealType) -> Unit,
    onToggleMealCompleted: (MealType) -> Unit,
    horizontalPadding: Dp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { chip ->
            val bgColor = if (chip.isSelected) NutriSurface else Color(0xFFF0F1F4)
            val borderColor = if (chip.isSelected) NutriOrange.copy(alpha = 0.35f) else NutriBorder
            val textColor = if (chip.isSelected) NutriOrange else NutriTextSecondary

            val onClick = remember(chip.mealType, chip.isSelected, onSelectMeal, onToggleMealCompleted) {
                {
                    if (chip.isSelected) onToggleMealCompleted(chip.mealType)
                    else onSelectMeal(chip.mealType)
                }
            }

            Surface(
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClick),
                shape = CircleShape,
                color = bgColor,
                border = BorderStroke(1.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = chip.mealType.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = if (chip.isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = textColor
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = if (chip.isCompleted) NutriIcons.CheckCircle else NutriIcons.CloseCircle,
                        contentDescription = if (chip.isCompleted) "Completed" else "Pending",
                        tint = if (chip.isCompleted) NutriOrange else NutriTextTertiary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TodaysNutritionCard(
    consumedCalories: Int,
    targetCalories: Int,
    goalPercent: Int,
    remainingCalories: Int,
    overTargetCalories: Int,
    macros: List<MacroProgress>,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)

    NutriCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        borderColor = NutriBorder,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = "Today's Nutrition",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = NutriTextSecondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = NutriTextPrimary
                            )
                        ) {
                            append(formatter.format(consumedCalories))
                        }
                        withStyle(
                            SpanStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = NutriTextSecondary
                            )
                        ) {
                            append(" / ${formatter.format(targetCalories)} kcal")
                        }
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (overTargetCalories > 0) {
                        "${formatter.format(overTargetCalories)} kcal over target"
                    } else {
                        "${formatter.format(remainingCalories)} kcal remaining"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (overTargetCalories > 0) NutriRose else NutriTextSecondary,
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Progress ring with flame + percentage inside (matches reference card)
            NutriProgressRing(
                progress = goalPercent / 100f,
                modifier = Modifier.size(72.dp),
                strokeWidth = 6.dp,
                progressColor = NutriOrange,
                trackColor = NutriOrangeTrack
            ) {
                Surface(
                    shape = CircleShape,
                    color = NutriOrangeSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = NutriIcons.Flame,
                            contentDescription = null,
                            tint = NutriOrange,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${goalPercent}%",
                            style = NutriNumericStyles.Percentage.copy(fontSize = 12.sp),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Three equal macro columns with hairline dividers (clean borderless layout)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            macros.forEachIndexed { index, macro ->
                MacroColumn(
                    macro = macro,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                )
                if (index < macros.lastIndex) {
                    VerticalDivider(
                        modifier = Modifier.height(36.dp),
                        thickness = 1.dp,
                        color = NutriDivider.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroColumn(
    macro: MacroProgress,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = macro.label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = NutriTextPrimary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "${macro.currentGrams} / ${macro.targetGrams}g",
            style = NutriNumericStyles.MacroValue.copy(
                fontSize = 11.sp,
                color = NutriTextSecondary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(7.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(NutriOrangeTrack)
        ) {
            if (macro.progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(macro.progress.coerceIn(0f, 1f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(macro.accentColor)
                )
            }
        }
    }
}

@Composable
private fun LoggedMealsHeader(
    mealType: MealType,
    onAddMealClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${mealType.label} Log",
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = NutriTextPrimary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Surface(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onAddMealClick),
            shape = CircleShape,
            color = NutriOrange
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = NutriIcons.PlusCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Log meal",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EmptyLoggedMealCard(
    mealType: MealType,
    onAddMealClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NutriCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        borderColor = NutriBorder,
        shadowElevation = 0.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onAddMealClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = NutriOrangeSoft
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = NutriIcons.Utensils,
                        contentDescription = null,
                        tint = NutriOrange,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "No ${mealType.label.lowercase(Locale.ENGLISH)} logged yet",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = NutriTextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Tap to add your first entry for this day",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = NutriTextSecondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LoggedMealRow(
    meal: MealEntity,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NutriCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderColor = NutriBorder,
        shadowElevation = 0.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = onEditClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = meal.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = NutriTextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${meal.servingSize} • P ${meal.proteinGrams}g  C ${meal.carbsGrams}g  F ${meal.fatGrams}g",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        color = NutriTextSecondary,
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${meal.calories} kcal",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NutriOrange,
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDeleteClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = NutriIcons.CloseCircle,
                        contentDescription = "Delete ${meal.name}",
                        tint = NutriTextTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HydrationCard(
    consumedMl: Int,
    targetMl: Int,
    canUndo: Boolean,
    onQuickAdd: (Int) -> Unit,
    onCustomClick: () -> Unit,
    onUndoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    val progress = if (targetMl > 0) (consumedMl.toFloat() / targetMl).coerceIn(0f, 1f) else 0f
    val percent = if (targetMl > 0) ((consumedMl.toFloat() / targetMl) * 100f).toInt() else 0

    NutriCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        borderColor = NutriBorder,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hydration",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = NutriTextSecondary
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = NutriTextPrimary
                            )
                        ) {
                            append(formatter.format(consumedMl))
                        }
                        withStyle(
                            SpanStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = NutriTextSecondary
                            )
                        ) {
                            append(" / ${formatter.format(targetMl)} ml")
                        }
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = CircleShape,
                color = NutriSkyBlue
            ) {
                Text(
                    text = "$percent%",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NutriBlue,
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(NutriOrangeTrack)
        ) {
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(NutriBlue)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WaterActionPill(label = "+250 ml", onClick = { onQuickAdd(250) })
            WaterActionPill(label = "+500 ml", onClick = { onQuickAdd(500) })
            WaterActionPill(label = "Custom", onClick = onCustomClick)
            Spacer(modifier = Modifier.weight(1f))
            if (canUndo) {
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onUndoClick),
                    shape = CircleShape,
                    color = NutriSurfaceMuted
                ) {
                    Text(
                        text = "Undo",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NutriTextSecondary
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun WaterActionPill(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = NutriSkyBlue
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = NutriBlue
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun RecipePreviewCard(
    recipe: RecipePreview,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NutriCard(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        borderColor = NutriBorder,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick
    ) {
        val gradientBrush = remember(recipe.accentTint) {
            Brush.linearGradient(
                colors = listOf(recipe.accentTint, NutriSurfaceElevated)
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(brush = gradientBrush),
                contentAlignment = Alignment.Center
            ) {
                NutriRecipeBowlArt(
                    modifier = Modifier.size(84.dp),
                    accentTint = recipe.accentTint
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = NutriIcons.Clock,
                    contentDescription = null,
                    tint = NutriTextSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "${recipe.cookMinutes} mins to cook",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        color = NutriTextSecondary,
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = recipe.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NutriTextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = NutriDivider)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = NutriIcons.Bowl,
                        contentDescription = null,
                        tint = NutriTextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${recipe.ingredientCount} ingredients",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            color = NutriTextSecondary,
                            fontFeatureSettings = TABULAR_NUMS
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "${recipe.calories} kcal",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NutriOrange,
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = CircleShape,
                color = NutriOrangeSoft
            ) {
                Text(
                    text = "${recipe.proteinGrams}g protein • Tap to add",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NutriOrange,
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(
    name = "Nutrition — Standard Phone",
    device = "spec:width=411dp,height=891dp,dpi=420",
    showSystemUi = false
)
@Composable
private fun NutritionScreenStandardPreview() {
    NutriTheme {
        NutritionScreen(
            uiState = NutriSampleData.nutrition,
            onSelectDay = {},
            onSelectMeal = {},
            onToggleMealCompleted = {},
            onRecipeClick = {},
            onAvatarClick = {}
        )
    }
}

//@Preview(
//    name = "Nutrition — Compact Phone",
//    device = "spec:width=340dp,height=740dp,dpi=420",
//    showSystemUi = false
//)
//@Composable
//private fun NutritionScreenCompactPreview() {
//    NutriTheme {
//        NutritionScreen(
//            uiState = NutriSampleData.nutrition,
//            onSelectDay = {},
//            onSelectMeal = {},
//            onToggleMealCompleted = {},
//            onToggleFastingPaused = {},
//            onRecipeClick = {},
//            onAvatarClick = {},
//            onCartClick = {}
//        )
//    }
//}
//
//@Preview(
//    name = "Nutrition — Large Font Scale",
//    device = "spec:width=411dp,height=891dp,dpi=420",
//    fontScale = 1.3f,
//    showSystemUi = false
//)
//@Composable
//private fun NutritionScreenLargeFontPreview() {
//    NutriTheme {
//        NutritionScreen(
//            uiState = NutriSampleData.nutrition,
//            onSelectDay = {},
//            onSelectMeal = {},
//            onToggleMealCompleted = {},
//            onToggleFastingPaused = {},
//            onRecipeClick = {},
//            onAvatarClick = {},
//            onCartClick = {}
//        )
//    }
//}
