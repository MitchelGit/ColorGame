package com.example.colorgame.presentation.game

import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

data class HsvColor(
    val hue: Float,
    val saturation: Float,
    val value: Float,
) {
    fun toColor(): Color {
        return Color(
            AndroidColor.HSVToColor(
                floatArrayOf(
                    hue.coerceIn(0f, 360f),
                    saturation.coerceIn(0f, 1f),
                    value.coerceIn(0f, 1f),
                ),
            ),
        )
    }

    fun withChannel(channel: ColorChannel, normalizedValue: Float): HsvColor {
        val clamped = normalizedValue.coerceIn(0f, 1f)
        return when (channel) {
            ColorChannel.Hue -> copy(hue = clamped * 360f)
            ColorChannel.Saturation -> copy(saturation = clamped)
            ColorChannel.Value -> copy(value = clamped)
        }
    }

    fun channelValue(channel: ColorChannel): Float {
        return when (channel) {
            ColorChannel.Hue -> hue / 360f
            ColorChannel.Saturation -> saturation
            ColorChannel.Value -> value
        }.coerceIn(0f, 1f)
    }
}

fun GameDifficulty.channels(): List<ColorChannel> {
    return when (this) {
        GameDifficulty.Easy -> listOf(ColorChannel.Hue)
        GameDifficulty.Normal -> listOf(ColorChannel.Hue, ColorChannel.Value)
        GameDifficulty.Hard -> listOf(ColorChannel.Hue, ColorChannel.Saturation, ColorChannel.Value)
    }
}

fun randomTargetColor(difficulty: GameDifficulty): HsvColor {
    val hue = Random.nextFloat() * 360f
    return when (difficulty) {
        GameDifficulty.Easy -> HsvColor(
            hue = hue,
            saturation = 0.92f,
            value = 0.96f,
        )
        GameDifficulty.Normal -> HsvColor(
            hue = hue,
            saturation = 0.88f,
            value = Random.nextFloat().scaleTo(0.48f, 0.98f),
        )
        GameDifficulty.Hard -> HsvColor(
            hue = hue,
            saturation = Random.nextFloat().scaleTo(0.38f, 1f),
            value = Random.nextFloat().scaleTo(0.42f, 1f),
        )
    }
}

fun initialGuessColor(difficulty: GameDifficulty): HsvColor {
    return when (difficulty) {
        GameDifficulty.Easy -> HsvColor(hue = 210f, saturation = 0.92f, value = 0.96f)
        GameDifficulty.Normal -> HsvColor(hue = 210f, saturation = 0.88f, value = 0.74f)
        GameDifficulty.Hard -> HsvColor(hue = 210f, saturation = 0.72f, value = 0.74f)
    }
}

fun colorMatchScore(target: HsvColor, guess: HsvColor, difficulty: GameDifficulty): Int {
    val hueDistance = circularHueDistance(target.hue, guess.hue) / 180f
    val saturationDistance = abs(target.saturation - guess.saturation)
    val valueDistance = abs(target.value - guess.value)
    val weightedDistance = when (difficulty) {
        GameDifficulty.Easy -> hueDistance
        GameDifficulty.Normal -> (hueDistance * 0.68f) + (valueDistance * 0.32f)
        GameDifficulty.Hard -> (hueDistance * 0.55f) + (saturationDistance * 0.22f) + (valueDistance * 0.23f)
    }
    return (100f - (weightedDistance * 100f)).toInt().coerceIn(0, 100)
}

private fun circularHueDistance(first: Float, second: Float): Float {
    val directDistance = abs(first - second)
    return min(directDistance, 360f - directDistance)
}

private fun Float.scaleTo(minValue: Float, maxValue: Float): Float {
    return minValue + (this * max(0f, maxValue - minValue))
}
