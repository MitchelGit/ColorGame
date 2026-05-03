package com.example.colorgame.presentation.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.focusable
import androidx.wear.compose.material3.Text
import com.example.colorgame.presentation.game.ColorChannel
import com.example.colorgame.presentation.game.HsvColor
import com.example.colorgame.presentation.game.RoundState
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin

@Composable
fun GuessScreen(
    roundState: RoundState,
    onGuessChanged: (ColorChannel, Float) -> Unit,
    onActiveChannelClick: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val okInteractionSource = remember { MutableInteractionSource() }
    val okPressed by okInteractionSource.collectIsPressedAsState()
    val okScale by animateFloatAsState(
        targetValue = if (okPressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "okButtonScale",
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        ColorControlRings(
            guessColor = roundState.guessColor,
            activeChannel = roundState.activeChannel,
            onValueChanged = onGuessChanged,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(86.dp)
                .scale(okScale)
                .clip(CircleShape)
                .background(roundState.guessColor.toColor())
                .border(2.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                .clickable(
                    interactionSource = okInteractionSource,
                    indication = null,
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSubmit()
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "OK",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        ActiveChannelLabel(
            channel = roundState.activeChannel,
            channels = roundState.availableChannels,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onActiveChannelClick()
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
        )
    }
}

@Composable
private fun ColorControlRings(
    guessColor: HsvColor,
    activeChannel: ColorChannel,
    onValueChanged: (ColorChannel, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Canvas(
        modifier = modifier
            .focusRequester(focusRequester)
            .onRotaryScrollEvent { event ->
                val currentValue = guessColor.channelValue(activeChannel)
                val rawStep = -event.verticalScrollPixels / 3600f
                val step = if (rawStep != 0f && kotlin.math.abs(rawStep) < 0.0025f) {
                    rawStep.sign * 0.0025f
                } else {
                    rawStep
                }
                val nextValue = adjustedChannelValue(
                    channel = activeChannel,
                    value = currentValue + step,
                )
                onValueChanged(activeChannel, nextValue)
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                true
            }
            .focusable()
            .pointerInput(activeChannel) {
                detectDragGestures { change, _ ->
                    val canvasCenter = Offset(size.width / 2f, size.height / 2f)
                    val touch = change.position
                    val angle = atan2(
                        y = touch.y - canvasCenter.y,
                        x = touch.x - canvasCenter.x,
                    )
                    val normalized = ((Math.toDegrees(angle.toDouble()).toFloat() + 360f) % 360f) / 360f
                    onValueChanged(activeChannel, normalized)
                }
            }
    ) {
        drawGameRing(
            channel = activeChannel,
            guessColor = guessColor,
            radius = size.minDimension * 0.43f,
        )
    }
}

private fun DrawScope.drawGameRing(
    channel: ColorChannel,
    guessColor: HsvColor,
    radius: Float,
) {
    val strokeWidth = 12.dp.toPx()
    val ringColor = when (channel) {
        ColorChannel.Hue -> guessColor.copy(saturation = 0.95f, value = 1f).toColor()
        ColorChannel.Saturation -> guessColor.copy(saturation = 1f, value = maxOf(guessColor.value, 0.75f)).toColor()
        ColorChannel.Value -> Color.White
    }
    val value = guessColor.channelValue(channel)
    val diameter = radius * 2f
    val topLeft = Offset(center.x - radius, center.y - radius)
    val size = Size(diameter, diameter)
    val currentColor = guessColor.toColor()
    val trackColor = when (channel) {
        ColorChannel.Hue -> Color.White.copy(alpha = 0.18f)
        ColorChannel.Saturation -> guessColor.copy(saturation = 0f).toColor().copy(alpha = 0.34f)
        ColorChannel.Value -> Color.White.copy(alpha = 0.14f)
    }

    drawArc(
        color = trackColor,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = size,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
    )

    if (channel == ColorChannel.Hue) {
        drawSegmentedHueRing(
            radius = radius,
            strokeWidth = strokeWidth,
        )
    } else {
        drawArc(
            color = currentColor,
            startAngle = 0f,
            sweepAngle = 360f * value,
            useCenter = false,
            topLeft = topLeft,
            size = size,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }

    val angleRadians = Math.toRadians((value * 360f).toDouble())
    val handleCenter = Offset(
        x = center.x + (cos(angleRadians) * radius).toFloat(),
        y = center.y + (sin(angleRadians) * radius).toFloat(),
    )
    drawCircle(
        color = Color.Black.copy(alpha = 0.82f),
        radius = strokeWidth * 0.72f,
        center = handleCenter,
    )
    drawCircle(
        color = if (channel == ColorChannel.Hue) ringColor else currentColor,
        radius = strokeWidth * 0.48f,
        center = handleCenter,
    )
}

private fun DrawScope.drawSegmentedHueRing(
    radius: Float,
    strokeWidth: Float,
) {
    val segmentCount = 120
    val segmentSweep = 360f / segmentCount
    repeat(segmentCount) { index ->
        val hueFraction = index / segmentCount.toFloat()
        drawArc(
            color = hueColorAt(hueFraction),
            startAngle = index * segmentSweep,
            sweepAngle = segmentSweep + 0.35f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
    }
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

private fun adjustedChannelValue(
    channel: ColorChannel,
    value: Float,
): Float {
    return when (channel) {
        ColorChannel.Hue -> value.wrapUnit()
        ColorChannel.Saturation,
        ColorChannel.Value -> value.coerceIn(0f, 1f)
    }
}

private fun Float.wrapUnit(): Float {
    var wrapped = this
    while (wrapped < 0f) {
        wrapped += 1f
    }
    while (wrapped > 1f) {
        wrapped -= 1f
    }
    return wrapped
}

@Composable
private fun ActiveChannelLabel(
    channel: ColorChannel,
    channels: List<ColorChannel>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = channel.label,
            color = Color.White.copy(alpha = 0.86f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
        if (channels.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                channels.forEach { availableChannel ->
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(
                                if (availableChannel == channel) {
                                    Color.White.copy(alpha = 0.9f)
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
