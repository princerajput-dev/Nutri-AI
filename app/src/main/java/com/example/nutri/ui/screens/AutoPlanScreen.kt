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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutri.data.model.AutoPlanSuggestion
import com.example.nutri.data.model.AutoPlanUiState
import com.example.nutri.data.model.PlanCategory
import com.example.nutri.data.repository.NutriSampleData
import com.example.nutri.ui.components.NutriCard
import com.example.nutri.ui.components.NutriCircleIconButton
import com.example.nutri.ui.icons.NutriIcons
import com.example.nutri.ui.theme.TABULAR_NUMS
import com.example.nutri.ui.theme.NutriBorder
import com.example.nutri.ui.theme.NutriCanvas
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriPeach
import com.example.nutri.ui.theme.NutriSkyBlue
import com.example.nutri.ui.theme.NutriSurface
import com.example.nutri.ui.theme.NutriSurfaceMuted
import com.example.nutri.ui.theme.NutriTextPrimary
import com.example.nutri.ui.theme.NutriTextSecondary
import com.example.nutri.ui.theme.NutriTextTertiary
import com.example.nutri.ui.theme.NutriTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AutoPlanScreen(
    uiState: AutoPlanUiState,
    onSelectFocus: (String) -> Unit,
    onPromptChange: (String) -> Unit,
    onToggleSuggestion: (String) -> Unit,
    onApplyToPlan: () -> Unit,
    onRegenerate: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 108.dp
) {
    val acceptedCount = uiState.suggestions.count { it.isAccepted }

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
                top = 10.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "top_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = horizontalPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Auto-Plan",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = NutriTextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    NutriCircleIconButton(
                        icon = NutriIcons.Refresh,
                        contentDescription = "Regenerate suggestions",
                        onClick = onRegenerate,
                        visualSize = 42.dp,
                        iconSize = 19.dp
                    )
                }
            }

            item(key = "hero_card") {
                AutoPlanHeroCard(
                    headline = uiState.summaryHeadline,
                    body = uiState.summaryBody,
                    targetCalories = uiState.targetCalories,
                    estimatedMinutes = uiState.estimatedMinutes,
                    promptText = uiState.promptText,
                    onPromptChange = onPromptChange,
                    onRegenerate = onRegenerate,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )
            }

            item(key = "focus_chips") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = uiState.focusOptions, key = { it }) { option ->
                        val selected = option == uiState.selectedFocus
                        val bg by animateColorAsState(
                            targetValue = if (selected) NutriOrangeSoft else NutriSurface,
                            label = "focusBg"
                        )
                        val border by animateColorAsState(
                            targetValue = if (selected) NutriOrange.copy(alpha = 0.4f) else NutriBorder,
                            label = "focusBorder"
                        )
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectFocus(option) },
                            shape = CircleShape,
                            color = Color.Transparent
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Surface(
                                    shape = CircleShape,
                                    color = bg,
                                    border = BorderStroke(1.dp, border)
                                ) {
                                    Text(
                                        text = option,
                                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 13.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (selected) NutriOrange else NutriTextSecondary
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "suggestions_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Suggested Additions",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NutriTextPrimary
                        )
                    )
                    Text(
                        text = "$acceptedCount selected",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            color = NutriOrange,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = TABULAR_NUMS
                        )
                    )
                }
            }

            items(items = uiState.suggestions, key = { it.id }) { suggestion ->
                AutoPlanSuggestionCard(
                    suggestion = suggestion,
                    onClick = { onToggleSuggestion(suggestion.id) },
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )
            }

            item(key = "apply_cta") {
                Button(
                    onClick = onApplyToPlan,
                    enabled = acceptedCount > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding)
                        .height(54.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NutriOrange,
                        contentColor = Color.White,
                        disabledContainerColor = NutriSurfaceMuted,
                        disabledContentColor = NutriTextTertiary
                    )
                ) {
                    Icon(
                        imageVector = NutriIcons.SparkleFilled,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (acceptedCount > 0) {
                            "Add $acceptedCount Selected to Plan"
                        } else {
                            "Select Items to Add"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (acceptedCount > 0) Color.White else NutriTextTertiary,
                            fontFeatureSettings = TABULAR_NUMS
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun AutoPlanHeroCard(
    headline: String,
    body: String,
    targetCalories: Int,
    estimatedMinutes: Int,
    promptText: String,
    onPromptChange: (String) -> Unit,
    onRegenerate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, Color.White),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        0.0f to NutriPeach,
                        0.45f to Color.White,
                        1.0f to NutriSkyBlue
                    )
                )
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(NutriOrangeSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = NutriIcons.SparkleFilled,
                        contentDescription = null,
                        tint = NutriOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NutriTextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Adaptive workout & macro composer",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            color = NutriTextSecondary
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = NutriTextSecondary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTagPill(label = "${formatter.format(targetCalories)} kcal target")
                MetricTagPill(label = "$estimatedMinutes min total")
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, NutriBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (promptText.isEmpty()) {
                            Text(
                                text = "Ask e.g. \"Swap dinner for vegetarian\"",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    color = NutriTextTertiary
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = promptText,
                            onValueChange = onPromptChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.sp,
                                color = NutriTextPrimary
                            ),
                            cursorBrush = SolidColor(NutriOrange),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(NutriOrange)
                            .clickable(onClick = onRegenerate),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = NutriIcons.SparkleFilled,
                            contentDescription = "Generate",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTagPill(label: String) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, NutriBorder)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = NutriTextPrimary,
                fontFeatureSettings = TABULAR_NUMS
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun AutoPlanSuggestionCard(
    suggestion: AutoPlanSuggestion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = if (suggestion.category == PlanCategory.Workout) {
        NutriIcons.Dumbbell
    } else {
        NutriIcons.Utensils
    }
    val borderColor by animateColorAsState(
        targetValue = if (suggestion.isAccepted) NutriOrange.copy(alpha = 0.45f) else NutriBorder,
        label = "suggBorder"
    )

    NutriCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderColor = borderColor,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (suggestion.isAccepted) NutriOrangeSoft else NutriSurfaceMuted,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (suggestion.isAccepted) NutriOrange else NutriTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = suggestion.tag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NutriOrange
                        )
                    )
                    Text(
                        text = "• ${suggestion.metricLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            color = NutriTextTertiary,
                            fontFeatureSettings = TABULAR_NUMS
                        )
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = suggestion.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NutriTextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = suggestion.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = NutriTextSecondary
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        color = if (suggestion.isAccepted) NutriOrange else Color.Transparent,
                        shape = CircleShape
                    )
                    .then(
                        if (!suggestion.isAccepted) {
                            Modifier.background(NutriSurfaceMuted, CircleShape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (suggestion.isAccepted) NutriIcons.Check else NutriIcons.PlusCircle,
                    contentDescription = if (suggestion.isAccepted) "Selected" else "Select",
                    tint = if (suggestion.isAccepted) Color.White else NutriTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Preview(
    name = "AI Auto-Plan — Standard Phone",
    device = "spec:width=411dp,height=891dp,dpi=420",
    showSystemUi = false
)
@Composable
private fun AutoPlanScreenPreview() {
    NutriTheme {
        AutoPlanScreen(
            uiState = NutriSampleData.autoPlan,
            onSelectFocus = {},
            onPromptChange = {},
            onToggleSuggestion = {},
            onApplyToPlan = {},
            onRegenerate = {}
        )
    }
}
