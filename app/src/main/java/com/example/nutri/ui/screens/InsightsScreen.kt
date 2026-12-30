package com.example.nutri.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutri.data.model.InsightMetricCardData
import com.example.nutri.data.model.InsightTimeRange
import com.example.nutri.data.model.InsightsUiState
import com.example.nutri.data.model.WeeklyBarData
import com.example.nutri.data.repository.NutriSampleData
import com.example.nutri.ui.components.NutriCard
import com.example.nutri.ui.components.NutriProgressRing
import com.example.nutri.ui.icons.NutriIcons
import com.example.nutri.ui.theme.TABULAR_NUMS
import com.example.nutri.ui.theme.NutriBorder
import com.example.nutri.ui.theme.NutriCanvas
import com.example.nutri.ui.theme.NutriGreenSoft
import com.example.nutri.ui.theme.NutriGreenText
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriOrangeTrack
import com.example.nutri.ui.theme.NutriPeach
import com.example.nutri.ui.theme.NutriRose
import com.example.nutri.ui.theme.NutriRoseSoft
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
fun InsightsScreen(
    uiState: InsightsUiState,
    onSelectRange: (InsightTimeRange) -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 108.dp,
    hasData: Boolean = true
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
                InsightsTopBar(
                    selectedRange = uiState.selectedRange,
                    onSelectRange = onSelectRange
                )
            }

            if (!hasData) {
                item(key = "empty_insights_notice") {
                    NutriCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        borderColor = NutriBorder,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "No activity logged in this period",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = NutriTextPrimary
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "Log meals, water, or completed workouts to populate your real ${uiState.selectedRange.label} trends.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = NutriTextSecondary
                                )
                            )
                        }
                    }
                }
            }

            item(key = "adherence_card") {
                AdherenceHeroCard(
                    adherencePercent = uiState.adherencePercent,
                    streakDays = uiState.streakDays,
                    avgCalories = uiState.avgCalories,
                    targetCalories = uiState.targetCalories,
                    bars = uiState.weeklyBars
                )
            }

            item(key = "metrics_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.metricCards.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { card ->
                                InsightMiniMetricCard(
                                    data = card,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item(key = "ai_takeaway") {
                AiTakeawayCard(text = uiState.aiTakeaway)
            }
        }
    }
}

@Composable
private fun InsightsTopBar(
    selectedRange: InsightTimeRange,
    onSelectRange: (InsightTimeRange) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Insights",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = NutriTextPrimary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Surface(
            shape = CircleShape,
            color = NutriSurface,
            border = BorderStroke(1.dp, NutriBorder)
        ) {
            Row(
                modifier = Modifier.padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                InsightTimeRange.entries.forEach { range ->
                    val isSelected = range == selectedRange
                    val bg by animateColorAsState(
                        targetValue = if (isSelected) NutriTextPrimary else Color.Transparent,
                        label = "rangeBg"
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { onSelectRange(range) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = range.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else NutriTextSecondary,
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
private fun AdherenceHeroCard(
    adherencePercent: Int,
    streakDays: Int,
    avgCalories: Int,
    targetCalories: Int,
    bars: List<WeeklyBarData>
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)

    NutriCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Goal Adherence",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = NutriTextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${formatter.format(avgCalories)} kcal",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = NutriTextPrimary,
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "avg / ${formatter.format(targetCalories)} target",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            color = NutriTextSecondary,
                            fontFeatureSettings = TABULAR_NUMS
                        )
                    )
                    Surface(
                        shape = CircleShape,
                        color = NutriOrangeSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = NutriIcons.Flame,
                                contentDescription = null,
                                tint = NutriOrange,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "${streakDays}d streak",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NutriOrange,
                                    fontFeatureSettings = TABULAR_NUMS
                                )
                            )
                        }
                    }
                }
            }

            NutriProgressRing(
                progress = adherencePercent / 100f,
                modifier = Modifier.size(72.dp),
                strokeWidth = 6.dp,
                progressColor = NutriOrange,
                trackColor = NutriOrangeTrack
            ) {
                Text(
                    text = "${adherencePercent}%",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NutriTextPrimary,
                        fontFeatureSettings = TABULAR_NUMS
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        WeeklyCalorieBarChart(bars = bars)
    }
}

@Composable
private fun WeeklyCalorieBarChart(bars: List<WeeklyBarData>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
        ) {
            val w = size.width
            val h = size.height
            val targetY = h * 0.14f

            // Subtle dashed target line
            drawLine(
                color = NutriBorder,
                start = Offset(0f, targetY),
                end = Offset(w, targetY),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            val count = bars.size.coerceAtLeast(1)
            val slotW = w / count
            val barW = (slotW * 0.52f).coerceAtMost(40.dp.toPx())

            bars.forEachIndexed { idx, bar ->
                val centerX = slotW * idx + slotW / 2f
                val left = centerX - barW / 2f

                // Track pill
                drawRoundRect(
                    color = NutriSurfaceMuted,
                    topLeft = Offset(left, 0f),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW / 2f)
                )

                // Filled value pill
                val barH = (h * bar.valueRatio.coerceIn(0.08f, 1f))
                drawRoundRect(
                    color = if (bar.isHighlight) NutriOrange else Color(0xFF1F2937),
                    topLeft = Offset(left, h - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW / 2f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            bars.forEach { bar ->
                Text(
                    text = bar.dayShort,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (bar.isHighlight) FontWeight.Bold else FontWeight.Medium,
                        color = if (bar.isHighlight) NutriOrange else NutriTextSecondary,
                        fontFeatureSettings = TABULAR_NUMS,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun InsightMiniMetricCard(
    data: InsightMetricCardData,
    modifier: Modifier = Modifier
) {
    NutriCard(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = data.title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    color = NutriTextSecondary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = CircleShape,
                color = if (data.isPositive) NutriGreenSoft else NutriRoseSoft
            ) {
                Text(
                    text = data.deltaText,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (data.isPositive) NutriGreenText else NutriRose,
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = data.value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = NutriTextPrimary,
                    fontFeatureSettings = TABULAR_NUMS
                ),
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = data.unit,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    color = NutriTextTertiary
                ),
                maxLines = 1,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        MiniSparkline(
            points = data.sparkline,
            color = data.accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
        )
    }
}

@Composable
private fun MiniSparkline(
    points: List<Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val stepX = w / (points.size - 1)
        val path = Path()

        points.forEachIndexed { idx, value ->
            val x = stepX * idx
            val y = h - (value.coerceIn(0.05f, 1f) * (h - 4f)) - 2f
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 2.4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        val lastX = stepX * (points.size - 1)
        val lastY = h - (points.last().coerceIn(0.05f, 1f) * (h - 4f)) - 2f
        drawCircle(color = color, radius = 3.5.dp.toPx(), center = Offset(lastX, lastY))
    }
}

@Composable
private fun AiTakeawayCard(text: String) {
    NutriCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(NutriOrangeSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = NutriIcons.TrendUp,
                    contentDescription = null,
                    tint = NutriOrange,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Nutri AI Takeaway",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NutriTextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = NutriTextSecondary
                    )
                )
            }
        }
    }
}

@Preview(
    name = "Insights — Standard Phone",
    device = "spec:width=411dp,height=891dp,dpi=420",
    showSystemUi = false
)
@Composable
private fun InsightsScreenPreview() {
    NutriTheme {
        InsightsScreen(
            uiState = NutriSampleData.insights,
            onSelectRange = {}
        )
    }
}
