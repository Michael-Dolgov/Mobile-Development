package com.example.game2048.game

import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class GameViewModel(savedState: SavedStateHandle) : ViewModel() {
    private val snapshot = savedState.getLiveData("game", GameUiState.demo())
    val state: LiveData<GameUiState> get() = snapshot

    fun newGame() {
        snapshot.value = GameUiState.demo(best = requireNotNull(snapshot.value).best)
    }

    fun togglePause() {
        val current = requireNotNull(snapshot.value)
        snapshot.value = current.copy(paused = !current.paused)
    }
}
