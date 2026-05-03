package com.example.colorgame.presentation.game

data class RoundState(
    val difficulty: GameDifficulty,
    val targetColor: HsvColor,
    val guessColor: HsvColor,
    val activeChannel: ColorChannel,
    val roundNumber: Int = 1,
    val totalRounds: Int = 5,
) {
    val availableChannels: List<ColorChannel> = difficulty.channels()

    fun updateGuess(channel: ColorChannel, normalizedValue: Float): RoundState {
        return copy(
            guessColor = guessColor.withChannel(channel, normalizedValue),
            activeChannel = channel,
        )
    }

    fun selectNextChannel(): RoundState {
        val currentIndex = availableChannels.indexOf(activeChannel).coerceAtLeast(0)
        val nextIndex = (currentIndex + 1) % availableChannels.size
        return copy(activeChannel = availableChannels[nextIndex])
    }

    companion object {
        fun newRound(difficulty: GameDifficulty): RoundState {
            val channels = difficulty.channels()
            return RoundState(
                difficulty = difficulty,
                targetColor = randomTargetColor(difficulty),
                guessColor = initialGuessColor(difficulty),
                activeChannel = channels.first(),
            )
        }
    }
}
