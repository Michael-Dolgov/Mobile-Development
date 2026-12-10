package com.example.game2048.game

import java.io.Serializable

/** Row-major board snapshot. A zero denotes an empty cell. */
data class GameUiState(
    val cells: List<Int>,
    val score: Int = 0,
    val best: Int = 0,
    val paused: Boolean = false,
) : Serializable {
    init {
        require(cells.size == SIDE * SIDE) { "A 2048 board must contain 16 cells" }
    }

    val largestTile: Int get() = cells.max()

    companion object {
        const val SIDE = 4

        fun demo(best: Int = 0) = GameUiState(
            cells = listOf(
                 2,  4,  0, 0,
                 4,  8,  2, 0,
                 8, 16, 32, 0,
                16,  4,  0, 0,
            ),
            best = best,
        )
    }
}
