package com.example.nutri.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutri.ui.theme.NutriBorder
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeTrack
import com.example.nutri.ui.theme.NutriSurface
import com.example.nutri.ui.theme.NutriTextPrimary

/**
 * Primary reusable card container with clean white surface, subtle 1.dp hairline border, and soft ambient shadow per design.md.
 */
@Composable
fun NutriCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    containerColor: Color = NutriSurface,
    borderColor: Color = NutriBorder,
    borderWidth: Dp = 1.dp,
    shadowElevation: Dp = 2.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = if (onClick != null) {
            modifier
                .clip(shape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = onClick
                )
        } else {
            modifier
        },
        shape = shape,
        color = containerColor,
        shadowElevation = shadowElevation,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Circular icon button with a minimum 48.dp touch target and clean hairline border.
 */
@Composable
fun NutriCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = NutriSurface,
    iconTint: Color = NutriTextPrimary,
    borderColor: Color = NutriBorder,
    visualSize: Dp = 44.dp,
    iconSize: Dp = 20.dp
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(visualSize),
            shape = CircleShape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

/**
 * Crisp single-arc circular progress indicator drawn with Canvas for smooth rounded caps.
 */
@Composable
fun NutriProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 6.dp,
    progressColor: Color = NutriOrange,
    trackColor: Color = NutriOrangeTrack,
    startAngle: Float = -90f,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "ringProgress"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            drawArc(
                color = progressColor,
                startAngle = startAngle,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        content()
    }
}

/**
 * Signature dual-arc fasting progress ring inspired by the reference card:
 * an outer warm orange sweep plus a delicate inner accent arc over a clean soft track.
 */
@Composable
fun NutriFastingRing(
    progress: Float,
    modifier: Modifier = Modifier,
    isPaused: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "fastingProgress"
    )
    val outerColor = if (isPaused) Color(0xFF9CA3AF) else NutriOrange
    val innerColor = if (isPaused) Color(0xFFCBD5E1) else Color(0xFFFB923C)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outerStroke = size.minDimension * 0.048f
            val innerStroke = size.minDimension * 0.036f
            val trackStroke = size.minDimension * 0.042f

            val trackInset = outerStroke * 1.1f
            drawArc(
                color = NutriOrangeTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(trackInset, trackInset),
                size = Size(size.width - trackInset * 2f, size.height - trackInset * 2f),
                style = Stroke(width = trackStroke, cap = StrokeCap.Round)
            )

            // Outer primary arc (matches reference bottom-left to top-right bold orange sweep)
            val outerInset = outerStroke / 2f
            drawArc(
                brush = Brush.sweepGradient(
                    0f to Color(0xFFFDBA74),
                    0.35f to outerColor,
                    0.85f to Color(0xFFEA580C),
                    1f to outerColor
                ),
                startAngle = -55f,
                sweepAngle = 215f * animatedProgress.coerceAtLeast(0.2f),
                useCenter = false,
                topLeft = Offset(outerInset, outerInset),
                size = Size(size.width - outerInset * 2f, size.height - outerInset * 2f),
                style = Stroke(width = outerStroke, cap = StrokeCap.Round)
            )

            // Inner counter-arc for subtle depth
            val innerInset = outerStroke * 2.25f
            drawArc(
                color = innerColor,
                startAngle = 92f,
                sweepAngle = 148f * animatedProgress.coerceAtLeast(0.25f),
                useCenter = false,
                topLeft = Offset(innerInset, innerInset),
                size = Size(size.width - innerInset * 2f, size.height - innerInset * 2f),
                style = Stroke(width = innerStroke, cap = StrokeCap.Round)
            )
        }
        content()
    }
}

/**
 * Illustrated local avatar designed to cleanly swap to Coil `AsyncImage(model = avatarUrl)`
 * once Firebase Storage URLs are wired up.
 */
@Composable
fun NutriAvatar(
    displayName: String,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    size: Dp = 36.dp,
    borderColor: Color = NutriBorder
) {
    val initials = remember(displayName) {
        displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "JD" }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF3F3D46), Color(0xFF23222A))
                )
            )
            .border(1.dp, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        // Stylized warm portrait backdrop + silhouette so it feels alive even without bundled photo.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Soft studio backdrop gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE7DDD3), Color(0xFFCBBBA8))
                )
            )
            // Warm glow
            drawCircle(
                color = Color(0x55FFF5E6),
                radius = w * 0.45f,
                center = Offset(w * 0.35f, h * 0.28f)
            )
            // Shoulders / dark crew neck
            drawOval(
                color = Color(0xFF1F242D),
                topLeft = Offset(w * 0.08f, h * 0.68f),
                size = Size(w * 0.84f, h * 0.52f)
            )
            // Neck
            drawRoundRect(
                color = Color(0xFFD6A888),
                topLeft = Offset(w * 0.41f, h * 0.56f),
                size = Size(w * 0.18f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.06f)
            )
            // Head
            drawOval(
                color = Color(0xFFE8BE9E),
                topLeft = Offset(w * 0.30f, h * 0.20f),
                size = Size(w * 0.40f, h * 0.46f)
            )
            // Hair
            drawArc(
                color = Color(0xFF231F20),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.29f, h * 0.16f),
                size = Size(w * 0.42f, h * 0.30f)
            )
            // Subtle beard contour
            drawArc(
                color = Color(0xFF2F2623),
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(w * 0.33f, h * 0.39f),
                size = Size(w * 0.34f, h * 0.25f),
                style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
            )
            // Glasses frames
            val glassY = h * 0.38f
            val glassW = w * 0.135f
            val glassH = h * 0.095f
            val stroke = Stroke(width = (w * 0.024f).coerceAtLeast(1.2f))
            drawRoundRect(
                color = Color(0xFF18181B),
                topLeft = Offset(w * 0.34f, glassY),
                size = Size(glassW, glassH),
                cornerRadius = CornerRadius(w * 0.03f),
                style = stroke
            )
            drawRoundRect(
                color = Color(0xFF18181B),
                topLeft = Offset(w * 0.525f, glassY),
                size = Size(glassW, glassH),
                cornerRadius = CornerRadius(w * 0.03f),
                style = stroke
            )
            drawLine(
                color = Color(0xFF18181B),
                start = Offset(w * 0.475f, glassY + glassH * 0.45f),
                end = Offset(w * 0.525f, glassY + glassH * 0.45f),
                strokeWidth = (w * 0.024f).coerceAtLeast(1.2f)
            )
            // Friendly smile
            drawArc(
                color = Color(0xFFFFFFFF),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.43f, h * 0.50f),
                size = Size(w * 0.14f, h * 0.075f),
                style = Stroke(width = (w * 0.022f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
            )
        }
        // Accessibility semantic label kept cleanly without cluttering portrait
        Text(
            text = initials,
            fontSize = 0.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Transparent
        )
    }
}

/**
 * Clean vector-illustrated salad bowl thumbnail used when a remote `imageUrl` is absent.
 * Replace inner Canvas with Coil `AsyncImage` when connecting Firebase Storage.
 */
@Composable
fun NutriRecipeBowlArt(
    modifier: Modifier = Modifier,
    accentTint: Color = Color(0xFFFFF2E8)
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(accentTint),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Ceramic bowl rim + shadow
            drawCircle(color = Color(0xFFE5E7EB), radius = w * 0.49f, center = Offset(cx, cy + 1.5f))
            drawCircle(color = Color(0xFFFFFFFF), radius = w * 0.47f, center = Offset(cx, cy))
            drawCircle(color = Color(0xFF1F2937), radius = w * 0.40f, center = Offset(cx, cy))

            // Fresh greens base
            drawCircle(color = Color(0xFF3F7D3B), radius = w * 0.36f, center = Offset(cx, cy))
            drawCircle(color = Color(0xFF5FA34E), radius = w * 0.17f, center = Offset(cx - w * 0.14f, cy - h * 0.08f))
            drawCircle(color = Color(0xFF6BB555), radius = w * 0.15f, center = Offset(cx + w * 0.16f, cy + h * 0.10f))

            // Cherry tomatoes
            drawCircle(color = Color(0xFFEF4444), radius = w * 0.095f, center = Offset(cx - w * 0.16f, cy + h * 0.14f))
            drawCircle(color = Color(0xFFDC2626), radius = w * 0.08f, center = Offset(cx + w * 0.19f, cy - h * 0.13f))
            drawCircle(color = Color(0xFFFB923C), radius = w * 0.07f, center = Offset(cx - w * 0.02f, cy - h * 0.20f))

            // Grilled chicken slices
            val sliceOffsets = listOf(-0.14f, -0.02f, 0.10f)
            sliceOffsets.forEachIndexed { idx, yOff ->
                drawRoundRect(
                    color = if (idx == 1) Color(0xFFF3D5B5) else Color(0xFFE7BA8A),
                    topLeft = Offset(cx - w * 0.18f, cy + h * yOff),
                    size = Size(w * 0.38f, h * 0.095f),
                    cornerRadius = CornerRadius(w * 0.05f)
                )
                drawLine(
                    color = Color(0xFF9A5B2A),
                    start = Offset(cx - w * 0.08f, cy + h * (yOff + 0.02f)),
                    end = Offset(cx - w * 0.04f, cy + h * (yOff + 0.08f)),
                    strokeWidth = w * 0.022f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF9A5B2A),
                    start = Offset(cx + w * 0.06f, cy + h * (yOff + 0.02f)),
                    end = Offset(cx + w * 0.10f, cy + h * (yOff + 0.08f)),
                    strokeWidth = w * 0.022f,
                    cap = StrokeCap.Round
                )
            }
            // Sesame highlights
            drawCircle(color = Color(0xFFFFFBEB), radius = w * 0.018f, center = Offset(cx + w * 0.04f, cy - h * 0.02f))
            drawCircle(color = Color(0xFFFFFBEB), radius = w * 0.016f, center = Offset(cx - w * 0.09f, cy + h * 0.05f))
        }
    }
}
