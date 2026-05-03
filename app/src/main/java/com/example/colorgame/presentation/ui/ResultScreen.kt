package com.example.colorgame.presentation.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text
import com.example.colorgame.presentation.game.HsvColor
import kotlin.math.roundToInt

@Composable
fun ResultScreen(
    targetColor: HsvColor,
    guessColor: HsvColor,
    score: Int,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val animatedScore = remember(score) { Animatable(0f) }
    var detailsVisible by remember(score) { mutableStateOf(false) }
    val feedback = remember(score) { scoreFeedback(score) }
    val scorePopScale by animateFloatAsState(
        targetValue = if (detailsVisible) 1f else 0.84f,
        animationSpec = tween(durationMillis = 260, easing = EaseOutCubic),
        label = "scorePopScale",
    )

    LaunchedEffect(score) {
        detailsVisible = false
        animatedScore.snapTo(0f)
        animatedScore.animateTo(
            targetValue = score.toFloat(),
            animationSpec = tween(durationMillis = 850, easing = EaseOutCubic),
        )
        haptics.performHapticFeedback(
            if (score >= 90) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
        )
        detailsVisible = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onContinue()
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.offset(y = (-8).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "${animatedScore.value.roundToInt()}%",
                modifier = Modifier.scale(scorePopScale),
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ColorPreviewDot(color = targetColor.toColor())
                ColorPreviewDot(color = guessColor.toColor())
            }
            AnimatedVisibility(
                visible = detailsVisible,
                enter = fadeIn(tween(durationMillis = 220)) +
                    slideInVertically(
                        animationSpec = tween(durationMillis = 220),
                        initialOffsetY = { it / 2 },
                    ),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = feedback.label,
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0x99101010))
                            .border(1.dp, feedback.accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = feedback.message,
                        modifier = Modifier.widthIn(max = 140.dp),
                        color = Color.White.copy(alpha = 0.64f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 12.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorPreviewDot(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(color)
            .border(2.dp, Color.White.copy(alpha = 0.72f), CircleShape),
    )
}

private data class ScoreFeedback(
    val label: String,
    val message: String,
    val accent: Color,
)

private fun scoreFeedback(score: Int): ScoreFeedback {
    return when {
        score >= 98 -> ScoreFeedback(
            label = "Perfect match",
            message = "That was almost exact.",
            accent = Color(0xFF42FF87),
        )
        score >= 90 -> ScoreFeedback(
            label = "Very close",
            message = "Your eye is locked in.",
            accent = Color(0xFF2ED9FF),
        )
        score >= 75 -> ScoreFeedback(
            label = "Good match",
            message = "Same neighborhood, slight drift.",
            accent = Color(0xFFFFD642),
        )
        score >= 55 -> ScoreFeedback(
            label = "Close enough",
            message = "The hue is there, tune it tighter.",
            accent = Color(0xFFFF8A42),
        )
        else -> ScoreFeedback(
            label = "Try again",
            message = "Reset your eye and trust the first flash.",
            accent = Color(0xFFFF4FD8),
        )
    }
}
