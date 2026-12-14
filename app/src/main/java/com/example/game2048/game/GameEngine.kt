package com.example.game2048.game

import com.example.game2048.game.GameUiState.Companion.SIDE
import kotlin.random.Random

enum class Direction { LEFT, RIGHT, UP, DOWN }

data class TileTravel(val from: Int, val to: Int)

data class TileTransition(
    val before: List<Int>,
    val after: List<Int>,
    val travels: List<TileTravel>,
    val merged: List<Int>,
    val spawned: Int,
)

class GameEngine(private val random: Random = Random.Default) {
    fun newGame(best: Int = 0): GameUiState {
        val cells = MutableList(SIDE * SIDE) { 0 }
        repeat(2) { spawn(cells) }
        return GameUiState(cells.toList(), best = best)
    }

    fun move(
        state: GameUiState,
        direction: Direction,
        onTransition: (TileTransition) -> Unit = {},
    ): GameUiState {
        if (state.status != GameStatus.PLAYING) return state
        val cells = state.cells.toMutableList()
        val travels = mutableListOf<TileTravel>()
        val merged = mutableListOf<Int>()
        var points = 0
        for (line in 0 until SIDE) {
            val positions = (0 until SIDE).map { offset ->
                when (direction) {
                    Direction.LEFT -> line * SIDE + offset
                    Direction.RIGHT -> line * SIDE + SIDE - 1 - offset
                    Direction.UP -> offset * SIDE + line
                    Direction.DOWN -> (SIDE - 1 - offset) * SIDE + line
                }
            }
            val sources = positions.filter { state.cells[it] != 0 }
            var read = 0
            for (position in positions) {
                if (read == sources.size) {
                    cells[position] = 0
                    continue
                }
                val source = sources[read++]
                var tile = state.cells[source]
                travels.add(TileTravel(source, position))
                if (read < sources.size && state.cells[sources[read]] == tile) {
                    travels.add(TileTravel(sources[read++], position))
                    merged.add(position)
                    tile *= 2
                    points += tile
                }
                cells[position] = tile
            }
        }

        if (cells == state.cells) {
            return if (canMove(cells)) state else state.copy(status = GameStatus.GAME_OVER)
        }
        val spawned = spawn(cells)
        val firstWin = !state.reached2048 && 2048 in cells
        val score = state.score + points
        val next = state.copy(
            cells = cells.toList(),
            score = score,
            best = maxOf(state.best, score),
            reached2048 = state.reached2048 || firstWin,
            status = when {
                firstWin -> GameStatus.WON
                canMove(cells) -> GameStatus.PLAYING
                else -> GameStatus.GAME_OVER
            },
        )
        onTransition(TileTransition(state.cells, next.cells, travels, merged, spawned))
        return next
    }

    fun continueAfterWin(state: GameUiState): GameUiState {
        if (state.status != GameStatus.WON) return state
        return state.copy(status = if (canMove(state.cells)) GameStatus.PLAYING else GameStatus.GAME_OVER)
    }

    private fun spawn(cells: MutableList<Int>): Int {
        val empty = cells.indices.filter { cells[it] == 0 }
        val index = empty.random(random)
        cells[index] = if (random.nextInt(10) == 0) 4 else 2
        return index
    }

    private fun canMove(cells: List<Int>): Boolean = cells.indices.any { i ->
        cells[i] == 0 ||
            (i % SIDE < SIDE - 1 && cells[i] == cells[i + 1]) ||
            (i + SIDE < cells.size && cells[i] == cells[i + SIDE])
    }
}
