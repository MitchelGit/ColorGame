package com.example.colorgame.presentation.ui

import android.graphics.Color as AndroidColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import com.example.colorgame.presentation.game.GameDifficulty
import com.example.colorgame.presentation.theme.ColorGameTheme

private val StartHueColors = listOf(
    Color(0xFFFF3158),
    Color(0xFFFFD642),
    Color(0xFF42FF87),
    Color(0xFF2ED9FF),
    Color(0xFF7161FF),
    Color(0xFFFF4FD8),
    Color(0xFFFF3158),
)

@Composable
fun StartScreen(
    selectedDifficulty: GameDifficulty,
    onDifficultySelected: (GameDifficulty) -> Unit,
    onStartGame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val transition = rememberInfiniteTransition(label = "startAnimation")
    val ringRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ringRotation",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        FullScreenHueRing(
            rotationDegrees = ringRotation,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MenuButton(
                    text = "Play",
                    difficulty = null,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onStartGame()
                    },
                )
                MenuButton(
                    text = selectedDifficulty.label,
                    difficulty = selectedDifficulty,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDifficultySelected(selectedDifficulty.next())
                    },
                )
            }
        }
    }
}

@Composable
private fun FullScreenHueRing(
    rotationDegrees: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawCircle(
            color = Color(0xFF050505),
            radius = size.minDimension * 0.43f,
            center = center,
        )
        drawColorRing(
            rotationDegrees = rotationDegrees,
            strokeWidth = 14.dp.toPx(),
            radius = size.minDimension * 0.45f,
            alpha = 0.95f,
        )
        drawColorRing(
            rotationDegrees = rotationDegrees + 28f,
            strokeWidth = 3.dp.toPx(),
            radius = size.minDimension * 0.36f,
            alpha = 0.38f,
        )
        drawColorRing(
            rotationDegrees = rotationDegrees + 64f,
            strokeWidth = 7.dp.toPx(),
            radius = size.minDimension * 0.29f,
            alpha = 0.78f,
            sweepAngle = 250f,
        )
    }
}

private fun DrawScope.drawColorRing(
    rotationDegrees: Float,
    strokeWidth: Float,
    radius: Float,
    alpha: Float,
    sweepAngle: Float = 360f,
) {
    val segmentCount = if (sweepAngle >= 360f) 120 else 84
    val segmentSweep = sweepAngle / segmentCount
    repeat(segmentCount) { index ->
        val segmentStart = rotationDegrees + (index * segmentSweep)
        val hueFraction = index / segmentCount.toFloat()
        drawSolidRingSegment(
            color = hueColorAt(hueFraction).copy(alpha = alpha),
            startAngle = segmentStart,
            sweepAngle = segmentSweep + 0.35f,
            strokeWidth = strokeWidth,
            radius = radius,
        )
    }
}

private fun DrawScope.drawSolidRingSegment(
    color: Color,
    startAngle: Float,
    sweepAngle: Float,
    strokeWidth: Float,
    radius: Float,
) {
    val diameter = radius * 2f
    drawArc(
        color = color,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = Offset(x = center.x - radius, y = center.y - radius),
        size = Size(diameter, diameter),
        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
    )
}

private fun hueColorAt(fraction: Float): Color {
    return Color(
        AndroidColor.HSVToColor(
            floatArrayOf(
                (fraction.coerceIn(0f, 1f) * 360f) % 360f,
                0.82f,
                1f,
            ),
        ),
    )
}

@Composable
private fun MenuButton(
    text: String,
    difficulty: GameDifficulty?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    val background = Color(0xEE050505)
    val content = Color.White.copy(alpha = 0.96f)

    Column(
        modifier = modifier
            .width(94.dp)
            .height(36.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .background(background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = text,
            color = content,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        if (difficulty != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                GameDifficulty.entries.forEach { option ->
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(
                                if (option == difficulty) {
                                    difficulty.accentColor()
                                } else {
                                    Color.White.copy(alpha = 0.24f)
                                },
                            ),
                    )
                }
            }
        }
    }
}

private fun GameDifficulty.accentColor(): Color {
    return when (this) {
        GameDifficulty.Easy -> Color(0xFF42FF87)
        GameDifficulty.Normal -> Color(0xFF2ED9FF)
        GameDifficulty.Hard -> Color(0xFFFF4FD8)
    }
}

private fun GameDifficulty.next(): GameDifficulty {
    return when (this) {
        GameDifficulty.Easy -> GameDifficulty.Normal
        GameDifficulty.Normal -> GameDifficulty.Hard
        GameDifficulty.Hard -> GameDifficulty.Easy
    }
}

@WearPreviewDevices
@Preview
@Composable
private fun StartScreenPreview() {
    ColorGameTheme {
        StartScreen(
            selectedDifficulty = GameDifficulty.Easy,
            onDifficultySelected = {},
            onStartGame = {},
        )
    }
}
