package com.example.game2048.game

import android.database.sqlite.SQLiteException
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.game2048.history.GameHistoryRepository
import com.example.game2048.history.GameProgressStore
import java.io.Serializable

class GameViewModel(private val savedState: SavedStateHandle, private val store: GameProgressStore) : ViewModel() {
    private val engine = GameEngine()
    private val main = Handler(Looper.getMainLooper())
    private val snapshot = savedState.getLiveData("activeGame", savedState.get<GameUiState>("activeGame") ?: engine.newGame())
    val state: LiveData<GameUiState> get() = snapshot
    // Only the active observer needs the movement that produced the new snapshot.
    var lastTransition: TileTransition? = null
        private set
    private val current get() = requireNotNull(snapshot.value)
    private val failed = MutableLiveData(false)
    val storageError: LiveData<Boolean> get() = failed

    private data class FinishedGame(val id: String, val time: Long, val tile: Int, val score: Int) : Serializable
    private val pending get() = savedState.get<ArrayList<FinishedGame>>("pendingGames").orEmpty()

    fun newGame() {
        lastTransition = null
        if (current.status == GameStatus.WON) queueResult(current)
        snapshot.value = engine.newGame(current.best)
    }

    fun togglePause() {
        when (current.status) {
            GameStatus.PLAYING -> snapshot.value = current.copy(status = GameStatus.PAUSED)
            GameStatus.PAUSED -> snapshot.value = current.copy(status = GameStatus.PLAYING)
            GameStatus.WON -> applyMove(engine.continueAfterWin(current))
            GameStatus.GAME_OVER -> Unit
        }
    }

    fun move(direction: Direction) {
        val next = engine.move(current, direction) { lastTransition = it }
        applyMove(next)
    }

    private fun applyMove(next: GameUiState) {
        val previous = current
        if (next === previous) return
        snapshot.value = next
        if (next.status == GameStatus.GAME_OVER) queueResult(next)
        else if (next.best > previous.best) syncProgress()
    }

    private fun queueResult(game: GameUiState) {
        savedState["pendingGames"] = ArrayList(pending + FinishedGame(
            game.gameId, System.currentTimeMillis(), game.largestTile, game.score
        ))
        syncProgress()
    }

    /** Also called when returning to the screen, to retry a pending save or restore the record. */
    fun syncProgress() {
        val best = current.best
        val results = pending.toList()
        GameHistoryRepository.worker.execute {
            try {
                if (best > 0) store.saveBest(best)
                for (result in results) store.finishGame(result.id, result.time, result.tile, result.score)
                val persistedBest = store.bestScore()
                main.post {
                    if (results.isNotEmpty()) savedState["pendingGames"] = ArrayList(pending - results.toSet())
                    if (persistedBest > current.best) snapshot.value = current.copy(best = persistedBest)
                    failed.value = false
                }
            } catch (e: SQLiteException) {
                Log.e("GameProgress", "Cannot synchronize game progress", e)
                main.post { if (failed.value != true) failed.value = true }
            }
        }
    }

    companion object {
        val factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[AndroidViewModelFactory.APPLICATION_KEY])
                GameViewModel(createSavedStateHandle(), GameHistoryRepository.get(app))
            }
        }
    }
}
