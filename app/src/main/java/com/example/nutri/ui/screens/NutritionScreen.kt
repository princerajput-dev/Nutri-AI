package com.example.nutri.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.getValue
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
import com.example.nutri.data.model.DayStripItem
import com.example.nutri.data.model.FastingState
import com.example.nutri.data.model.MacroProgress
import com.example.nutri.data.model.MealFilterChipData
import com.example.nutri.data.model.MealType
import com.example.nutri.data.model.NutritionUiState
import com.example.nutri.data.model.RecipePreview
import com.example.nutri.data.repository.NutriSampleData
import com.example.nutri.ui.components.NutriAvatar
import com.example.nutri.ui.components.NutriCard
import com.example.nutri.ui.components.NutriFastingRing
import com.example.nutri.ui.components.NutriProgressRing
import com.example.nutri.ui.components.NutriRecipeBowlArt
import com.example.nutri.ui.icons.NutriIcons
import com.example.nutri.ui.theme.TABULAR_NUMS
import com.example.nutri.ui.theme.NutriBorder
import com.example.nutri.ui.theme.NutriCanvas
import com.example.nutri.ui.theme.NutriDivider
import com.example.nutri.ui.theme.NutriNumericStyles
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriOrangeTrack
import com.example.nutri.ui.theme.NutriSurface
import com.example.nutri.ui.theme.NutriSurfaceElevated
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
    onToggleFastingPaused: () -> Unit,
    onRecipeClick: (RecipePreview) -> Unit,
    onAvatarClick: () -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 108.dp
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NutriCanvas)
    ) {
        val screenWidth = maxWidth
        val horizontalPadding = when {
            screenWidth < 360.dp -> 14.dp
            screenWidth > 600.dp -> 28.dp
            else -> 18.dp
        }
        val contentWidth = (screenWidth - horizontalPadding * 2).coerceAtLeast(240.dp)
        // Fasting card occupies ~60-62% of available width so the Recipe card peeks invitingly.
        val fastingCardWidth = (contentWidth * 0.62f).coerceIn(200.dp, 310.dp)
        val recipeCardWidth = (contentWidth * 0.56f).coerceIn(185.dp, 280.dp)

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
                    cartCount = uiState.cartCount,
                    onAvatarClick = onAvatarClick,
                    onCartClick = onCartClick,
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
                    macros = uiState.macros,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )
            }

            item(key = "bottom_split_cards") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "fasting_card") {
                        FastingCard(
                            fasting = uiState.fasting,
                            onTogglePause = onToggleFastingPaused,
                            modifier = Modifier.width(fastingCardWidth)
                        )
                    }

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
    cartCount: Int,
    onAvatarClick: () -> Unit,
    onCartClick: () -> Unit,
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

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onCartClick),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = NutriSurface,
                    border = BorderStroke(1.dp, NutriBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = NutriIcons.Basket,
                            contentDescription = "Meal bag",
                            tint = NutriTextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                if (cartCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-1).dp, y = 1.dp)
                            .size(18.dp)
                            .background(NutriOrange, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (cartCount > 9) "9+" else cartCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontFeatureSettings = TABULAR_NUMS
                            ),
                            maxLines = 1
                        )
                    }
                }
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
            val containerColor by animateColorAsState(
                targetValue = if (day.isSelected) NutriSurface else Color.Transparent,
                label = "dayBg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (day.isSelected) NutriBorder else Color.Transparent,
                label = "dayBorder"
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(if (day.isSelected) 66.dp else 56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelectDay(day.id) },
                shape = RoundedCornerShape(14.dp),
                color = containerColor,
                border = BorderStroke(1.dp, borderColor),
                shadowElevation = if (day.isSelected) 2.dp else 0.dp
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
    LazyRow(
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = chips, key = { it.mealType.name }) { chip ->
            val bgColor by animateColorAsState(
                targetValue = if (chip.isSelected) NutriSurface else Color(0xFFF0F1F4),
                label = "chipBg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (chip.isSelected) NutriOrange.copy(alpha = 0.35f) else NutriBorder,
                label = "chipBorder"
            )
            val textColor by animateColorAsState(
                targetValue = if (chip.isSelected) NutriOrange else NutriTextSecondary,
                label = "chipText"
            )

            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (chip.isSelected) onToggleMealCompleted(chip.mealType)
                        else onSelectMeal(chip.mealType)
                    },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = bgColor,
                    border = BorderStroke(1.dp, borderColor),
                    shadowElevation = if (chip.isSelected) 1.dp else 0.dp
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
}

@Composable
private fun TodaysNutritionCard(
    consumedCalories: Int,
    targetCalories: Int,
    goalPercent: Int,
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
                                color = NutriTextPrimary,
                                fontFeatureSettings = TABULAR_NUMS,
                                letterSpacing = (-0.8).sp
                            )
                        ) {
                            append(formatter.format(consumedCalories))
                        }
                        append(" ")
                        withStyle(
                            SpanStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = NutriTextSecondary,
                                fontFeatureSettings = TABULAR_NUMS
                            )
                        ) {
                            append("/${formatter.format(targetCalories)}kcal")
                        }
                    },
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
            Box(
                modifier = Modifier
                    .fillMaxWidth(macro.progress.coerceAtLeast(0.08f))
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(macro.accentColor)
            )
        }
    }
}

@Composable
private fun FastingCard(
    fasting: FastingState,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    NutriCard(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        borderColor = NutriBorder,
        contentPadding = PaddingValues(18.dp),
        onClick = onTogglePause
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = fasting.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NutriTextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            NutriFastingRing(
                progress = fasting.progress,
                isPaused = fasting.isPaused,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .widthIn(max = 178.dp)
                    .aspectRatio(1f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (fasting.isPaused) "Paused" else fasting.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = NutriTextSecondary
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NutriTextPrimary,
                                    fontFeatureSettings = TABULAR_NUMS
                                )
                            ) {
                                append(fasting.remainingHours)
                            }
                            withStyle(
                                SpanStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = NutriTextSecondary
                                )
                            ) {
                                append(" ${fasting.unitLabel}")
                            }
                        },
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (fasting.isPaused) "Tap to resume timer" else "Tap to pause fast",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    color = NutriTextTertiary
                ),
                maxLines = 1
            )
        }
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
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(recipe.accentTint, NutriSurfaceElevated)
                        )
                    ),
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
            onToggleFastingPaused = {},
            onRecipeClick = {},
            onAvatarClick = {},
            onCartClick = {}
        )
    }
}

@Preview(
    name = "Nutrition — Compact Phone",
    device = "spec:width=340dp,height=740dp,dpi=420",
    showSystemUi = false
)
@Composable
private fun NutritionScreenCompactPreview() {
    NutriTheme {
        NutritionScreen(
            uiState = NutriSampleData.nutrition,
            onSelectDay = {},
            onSelectMeal = {},
            onToggleMealCompleted = {},
            onToggleFastingPaused = {},
            onRecipeClick = {},
            onAvatarClick = {},
            onCartClick = {}
        )
    }
}

@Preview(
    name = "Nutrition — Large Font Scale",
    device = "spec:width=411dp,height=891dp,dpi=420",
    fontScale = 1.3f,
    showSystemUi = false
)
@Composable
private fun NutritionScreenLargeFontPreview() {
    NutriTheme {
        NutritionScreen(
            uiState = NutriSampleData.nutrition,
            onSelectDay = {},
            onSelectMeal = {},
            onToggleMealCompleted = {},
            onToggleFastingPaused = {},
            onRecipeClick = {},
            onAvatarClick = {},
            onCartClick = {}
        )
    }
}
