package com.example.game2048.game

import java.io.Serializable
import java.util.UUID

enum class GameStatus { PLAYING, PAUSED, WON, GAME_OVER }

/** Row-major board snapshot. A zero denotes an empty cell. */
data class GameUiState(
    val cells: List<Int>,
    val score: Int = 0,
    val best: Int = 0,
    val status: GameStatus = GameStatus.PLAYING,
    val reached2048: Boolean = false,
    val gameId: String = UUID.randomUUID().toString(),
) : Serializable {
    init {
        require(cells.size == SIDE * SIDE) { "A 2048 board must contain 16 cells" }
    }

    val largestTile: Int get() = cells.max()

    companion object {
        const val SIDE = 4

        // Android may still unpack the old demo snapshot during an app update.
        private const val serialVersionUID = 6033490515270568229L
    }
}
