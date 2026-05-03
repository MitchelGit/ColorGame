package com.example.colorgame.presentation.game

enum class GameDifficulty(
    val label: String,
    val ringCount: Int,
    val memorizationSeconds: Int,
) {
    Easy(
        label = "Easy",
        ringCount = 1,
        memorizationSeconds = 4,
    ),
    Normal(
        label = "Normal",
        ringCount = 2,
        memorizationSeconds = 4,
    ),
    Hard(
        label = "Hard",
        ringCount = 3,
        memorizationSeconds = 4,
    ),
}
