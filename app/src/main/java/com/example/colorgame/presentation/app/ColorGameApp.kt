package com.example.colorgame.presentation.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.colorgame.presentation.game.ColorChannel
import com.example.colorgame.presentation.game.GameDifficulty
import com.example.colorgame.presentation.game.RoundState
import com.example.colorgame.presentation.game.colorMatchScore
import com.example.colorgame.presentation.theme.ColorGameTheme
import com.example.colorgame.presentation.ui.GuessScreen
import com.example.colorgame.presentation.ui.MemorizeScreen
import com.example.colorgame.presentation.ui.ResultScreen
import com.example.colorgame.presentation.ui.StartScreen

@Composable
fun ColorGameApp() {
    ColorGameTheme {
        var selectedDifficulty by remember { mutableStateOf(GameDifficulty.Easy) }
        var phase by remember { mutableStateOf(AppPhase.Start) }
        var roundState by remember { mutableStateOf<RoundState?>(null) }
        var lastScore by remember { mutableStateOf(0) }

        fun startRound() {
            roundState = RoundState.newRound(selectedDifficulty)
            phase = AppPhase.Memorize
        }

        when (phase) {
            AppPhase.Start -> {
                StartScreen(
                    selectedDifficulty = selectedDifficulty,
                    onDifficultySelected = { selectedDifficulty = it },
                    onStartGame = { startRound() },
                )
            }
            AppPhase.Memorize -> {
                val currentRound = roundState ?: RoundState.newRound(selectedDifficulty).also {
                    roundState = it
                }
                MemorizeScreen(
                    targetColor = currentRound.targetColor,
                    memorizationSeconds = currentRound.difficulty.memorizationSeconds,
                    onFinished = { phase = AppPhase.Guess },
                )
            }
            AppPhase.Guess -> {
                val currentRound = roundState ?: RoundState.newRound(selectedDifficulty).also {
                    roundState = it
                }
                GuessScreen(
                    roundState = currentRound,
                    onGuessChanged = { channel: ColorChannel, value: Float ->
                        roundState = currentRound.updateGuess(channel, value)
                    },
                    onActiveChannelClick = {
                        roundState = currentRound.selectNextChannel()
                    },
                    onSubmit = {
                        lastScore = colorMatchScore(
                            target = currentRound.targetColor,
                            guess = currentRound.guessColor,
                            difficulty = currentRound.difficulty,
                        )
                        phase = AppPhase.Result
                    },
                )
            }
            AppPhase.Result -> {
                val currentRound = roundState ?: RoundState.newRound(selectedDifficulty).also {
                    roundState = it
                }
                ResultScreen(
                    targetColor = currentRound.targetColor,
                    guessColor = currentRound.guessColor,
                    score = lastScore,
                    onContinue = { phase = AppPhase.Start },
                )
            }
        }
    }
}
