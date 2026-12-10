package com.example.game2048.game

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameUiStateTest {
    @Test fun demoHasFourRowsAndOnlyValidTiles() {
        val board = GameUiState.demo()
        assertEquals(4, GameUiState.SIDE)
        assertEquals(16, board.cells.size)
        assertTrue(0 in board.cells)
        assertTrue(board.cells.all { it == 0 || it >= 2 && it and (it - 1) == 0 })
        assertEquals(32, board.largestTile)
    }

    @Test fun startingDemoKeepsTheRecordAndStartsUnpaused() {
        val board = GameUiState.demo(best = 128)
        assertEquals(0, board.score)
        assertEquals(128, board.best)
        assertFalse(board.paused)
    }

    @Test(expected = IllegalArgumentException::class) fun incompleteBoardsAreRejected() {
        GameUiState(cells = List(15) { 2 })
    }

    @Test fun snapshotCanBeRestoredWithoutLosingTheBoardOrPause() {
        val initial = GameUiState.demo(best = 1024).copy(score = 160, paused = true)
        val buffer = ByteArrayOutputStream()
        ObjectOutputStream(buffer).use { it.writeObject(initial) }
        val restored = ObjectInputStream(ByteArrayInputStream(buffer.toByteArray())).use { it.readObject() }
        assertEquals(initial, restored)
    }
}
