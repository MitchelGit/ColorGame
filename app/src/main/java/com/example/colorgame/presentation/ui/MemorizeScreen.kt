package com.example.colorgame.presentation.ui

import android.graphics.Color as AndroidColor
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.colorgame.presentation.game.HsvColor

@Composable
fun MemorizeScreen(
    targetColor: HsvColor,
    memorizationSeconds: Int,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember(targetColor) { Animatable(1f) }
    val flashAlpha = remember(targetColor) { Animatable(1f) }
    val displayColor = targetColor.toColor()

    LaunchedEffect(targetColor, memorizationSeconds) {
        progress.snapTo(1f)
        flashAlpha.snapTo(1f)
        progress.animateTo(
            targetValue = 0f,
            animationSpec = tween(
                durationMillis = memorizationSeconds * 1000,
                easing = LinearEasing,
            ),
        )
        flashAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 180),
        )
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(152.dp)
                .scale(0.96f + (0.04f * flashAlpha.value))
                .alpha(flashAlpha.value)
                .clip(CircleShape)
                .background(displayColor),
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(flashAlpha.value),
        ) {
            val strokeWidth = 9.dp.toPx()
            val radius = size.minDimension * 0.43f
            drawArc(
                color = Color.White.copy(alpha = 0.12f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawCountdownArc(
                progress = progress.value,
                radius = radius,
                strokeWidth = strokeWidth,
            )
        }
    }
}

private fun DrawScope.drawCountdownArc(
    progress: Float,
    radius: Float,
    strokeWidth: Float,
) {
    val totalSweep = -360f * progress.coerceIn(0f, 1f)
    val segmentCount = 96
    val segmentSweep = totalSweep / segmentCount
    repeat(segmentCount) { index ->
        val segmentProgress = index / segmentCount.toFloat()
        drawArc(
            color = countdownColorAt(segmentProgress).copy(alpha = 0.95f),
            startAngle = -90f + (index * segmentSweep),
            sweepAngle = segmentSweep - 0.25f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
    }
}

private fun countdownColorAt(fraction: Float): Color {
    return Color(
        AndroidColor.HSVToColor(
            floatArrayOf(
                190f + (fraction.coerceIn(0f, 1f) * 150f),
                0.78f,
                1f,
            ),
        ),
    )
}
