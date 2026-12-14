package com.example.game2048.game

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameUiStateTest {
    private val engine = GameEngine(Random(2048))

    @Test fun newGameHasExactlyTwoRandomTiles() {
        val board = engine.newGame()
        assertEquals(4, GameUiState.SIDE)
        assertEquals(16, board.cells.size)
        assertEquals(2, board.cells.count { it > 0 })
        assertTrue(board.cells.all { it in listOf(0, 2, 4) })
    }

    @Test fun startingGameKeepsTheRecordAndStartsUnpaused() {
        val board = engine.newGame(best = 128)
        assertEquals(0, board.score)
        assertEquals(128, board.best)
        assertEquals(GameStatus.PLAYING, board.status)
    }

    @Test(expected = IllegalArgumentException::class) fun incompleteBoardsAreRejected() {
        GameUiState(cells = List(15) { 2 })
    }

    @Test fun snapshotCanBeRestoredWithoutLosingTheBoardOrPause() {
        val initial = engine.newGame(best = 1024).copy(score = 160, status = GameStatus.PAUSED)
        val buffer = ByteArrayOutputStream()
        ObjectOutputStream(buffer).use { it.writeObject(initial) }
        val restored = ObjectInputStream(ByteArrayInputStream(buffer.toByteArray())).use { it.readObject() }
        assertEquals(initial, restored)
    }

    @Test fun pairsMergeOnceAndSpawnOneTile() {
        val before = GameUiState(listOf(2, 2, 4, 0, 2, 2, 2, 2) + List(8) { 0 })
        val after = engine.move(before, Direction.LEFT)
        assertEquals(listOf(4, 4), after.cells.take(2))
        assertEquals(listOf(4, 4), after.cells.subList(4, 6))
        assertEquals(12, after.score)
        assertEquals(12, after.best)
        assertEquals(5, after.cells.count { it > 0 })
        assertEquals(0, before.score)
    }

    @Test fun allDirectionsMoveToTheRequestedEdge() {
        val before = GameUiState(List(16) { if (it == 5) 16 else 0 })
        for ((direction, target) in mapOf(Direction.LEFT to 4, Direction.RIGHT to 7, Direction.UP to 1, Direction.DOWN to 13)) {
            val after = engine.move(before, direction)
            assertEquals(16, after.cells[target])
            assertEquals(2, after.cells.count { it > 0 })
            assertEquals(0, after.score)
        }
    }

    @Test fun blockedMovesAndPauseDoNotSpawn() {
        val board = GameUiState(listOf(2, 4, 0, 0) + List(12) { 0 })
        assertSame(board, engine.move(board, Direction.LEFT))
        val paused = board.copy(status = GameStatus.PAUSED)
        assertSame(paused, engine.move(paused, Direction.DOWN))
    }

    @Test fun first2048OffersContinuationOnlyOnce() {
        val board = GameUiState(listOf(1024, 0, 1024, 0) + List(12) { 0 })
        val won = engine.move(board, Direction.LEFT)
        assertEquals(GameStatus.WON, won.status)
        assertEquals(2048, won.score)
        assertSame(won, engine.move(won, Direction.DOWN))
        val continued = engine.continueAfterWin(won)
        assertEquals(GameStatus.PLAYING, continued.status)
        assertEquals(GameStatus.PLAYING, engine.move(continued.copy(cells = board.cells), Direction.LEFT).status)
    }

    @Test fun lastSpawnCanEndTheGame() {
        val board = GameUiState(listOf(0, 32, 8, 16, 8, 16, 32, 64, 16, 32, 64, 8, 32, 64, 8, 16))
        val last = engine.move(board, Direction.LEFT)
        assertEquals(GameStatus.GAME_OVER, last.status)
        assertTrue(last.cells.none { it == 0 })
        assertSame(last, engine.move(last, Direction.RIGHT))
    }
}
