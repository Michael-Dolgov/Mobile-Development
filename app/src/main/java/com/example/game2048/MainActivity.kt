package com.example.game2048

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import com.example.game2048.game.GameUiState
import com.example.game2048.game.GameStatus
import com.example.game2048.game.GameViewModel
import com.example.game2048.ui.GameBoardView
import com.example.game2048.ui.StatsDialog
import com.example.game2048.ui.adaptSecondaryActions
import com.example.game2048.ui.applyGameInsets
import com.example.game2048.ui.bindGameMenus
import com.example.game2048.ui.showBoardOverlay
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat

class MainActivity : AppCompatActivity() {
    private val game by lazy { ViewModelProvider(this, GameViewModel.factory)[GameViewModel::class.java] }
    private val numberFormat by lazy { NumberFormat.getIntegerInstance(resources.configuration.locales[0]) }
    private lateinit var board: GameBoardView
    private lateinit var overlay: TextView
    private lateinit var score: TextView
    private lateinit var best: TextView
    private lateinit var pause: MaterialButton
    private var previousStatus: GameStatus? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)
        findViewById<View>(R.id.gameRoot).applyGameInsets()
        ViewCompat.setAccessibilityHeading(findViewById(R.id.gameTitle), true)
        board = findViewById(R.id.board)
        board.onSwipe = game::move
        overlay = findViewById(R.id.pauseOverlay)
        score = findViewById(R.id.scoreValue)
        best = findViewById(R.id.bestValue)
        pause = findViewById(R.id.pauseButton)
        val stats = findViewById<MaterialButton>(R.id.statsButton)
        findViewById<LinearLayout>(R.id.secondaryActions).adaptSecondaryActions(pause, stats)

        findViewById<View>(R.id.newGameButton).setOnClickListener {
            game.newGame()
            board.revealTiles()
        }
        pause.setOnClickListener { game.togglePause() }
        stats.setOnClickListener {
            if (supportFragmentManager.findFragmentByTag("stats") == null) StatsDialog().show(supportFragmentManager, "stats")
        }
        bindGameMenus(findViewById(R.id.settingsButton), findViewById(R.id.moreButton)) {
            startActivity(Intent(this, RulesActivity::class.java))
        }
        game.state.observe(this, ::render)
        game.storageError.observe(this) { failed ->
            if (failed) Toast.makeText(this, R.string.progress_error, Toast.LENGTH_LONG).show()
        }
        if (savedInstanceState == null) board.post { board.revealTiles() }
    }

    override fun onStart() {
        super.onStart()
        game.syncProgress()
    }

    override fun onStop() {
        board.finishSwipe()
        super.onStop()
    }

    private fun render(state: GameUiState) {
        if (state.status == GameStatus.PAUSED) board.finishSwipe()
        board.render(state.cells, game.lastTransition)
        score.text = numberFormat.format(state.score)
        best.text = numberFormat.format(state.best)
        val playing = state.status == GameStatus.PLAYING
        val resume = state.status == GameStatus.PAUSED || state.status == GameStatus.WON
        pause.isEnabled = state.status != GameStatus.GAME_OVER
        pause.setText(if (resume) R.string.resume else R.string.cd_pause)
        pause.setIconResource(if (resume) R.drawable.ic_play else R.drawable.ic_pause)
        if (previousStatus != state.status) {
            when (state.status) {
                GameStatus.PAUSED -> overlay.setText(R.string.paused)
                GameStatus.WON -> overlay.setText(R.string.game_won)
                GameStatus.GAME_OVER -> overlay.setText(R.string.game_over)
                GameStatus.PLAYING -> Unit
            }
            val animateOverlay = previousStatus != null
            if (state.status == GameStatus.WON || state.status == GameStatus.GAME_OVER) {
                board.whenSwipeEnds {
                    if (game.state.value?.status == state.status) overlay.showBoardOverlay(true, animateOverlay)
                }
            } else {
                overlay.showBoardOverlay(!playing, animateOverlay)
            }
            previousStatus = state.status
        }
        board.isEnabled = playing
        board.importantForAccessibility = if (!playing) View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            else View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
    }
}
