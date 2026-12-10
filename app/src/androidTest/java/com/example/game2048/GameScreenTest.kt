package com.example.game2048

import android.graphics.Rect
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.graphics.ColorUtils
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.game2048.game.GameUiState
import com.example.game2048.game.GameViewModel
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameScreenTest {
    @Test fun squareBoardAndAccessibleControls() = ActivityScenario.launch(MainActivity::class.java).use { scenario ->
        scenario.onActivity { a ->
            val board = a.findViewById<LinearLayout>(R.id.board)
            assertTrue(board.width > 0)
            assertEquals(board.width, board.height)
            assertEquals(4, board.childCount)
            repeat(4) { i ->
                val row = board.getChildAt(i) as LinearLayout
                assertEquals(4, row.childCount)
                repeat(4) { j ->
                    val tile = row.getChildAt(j) as TextView
                    assertTrue(tile.width > 0 && kotlin.math.abs(tile.width - tile.height) <= 1)
                    if (tile.text.isNotEmpty()) assertFalse(tile.contentDescription.isNullOrEmpty())
                }
            }
            val minTarget = (48 * a.resources.displayMetrics.density).toInt()
            for (id in listOf(R.id.settingsButton, R.id.moreButton, R.id.newGameButton, R.id.pauseButton, R.id.statsButton)) {
                val button = a.findViewById<View>(id)
                assertTrue("Small touch target: $id", button.width >= minTarget && button.height >= minTarget)
                if (button is TextView && button.text.isNotEmpty()) {
                    val layout = requireNotNull(button.layout)
                    assertEquals(0, layout.getEllipsisCount(layout.lineCount - 1))
                }
            }
            val frame = a.findViewById<View>(R.id.boardFrame)
            val boardBounds = Rect().also { frame.getGlobalVisibleRect(it) }
            val headerBounds = Rect().also { a.findViewById<View>(R.id.gameTitle).getGlobalVisibleRect(it) }
            assertFalse(Rect.intersects(boardBounds, headerBounds))
            val sideBySide = a.resources.configuration.run { screenWidthDp >= 600 || screenWidthDp >= 560 && orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE }
            if (sideBySide) assertTrue(boardBounds.right <= headerBounds.left) else assertTrue(headerBounds.bottom <= boardBounds.top)
        }
        Unit
    }

    @Test fun pauseSurvivesRecreationAndNewGameClearsIt() = ActivityScenario.launch(MainActivity::class.java).use { scenario ->
        tap(R.id.pauseButton)
        onView(withId(R.id.pauseOverlay)).check(matches(isDisplayed()))
        scenario.recreate()
        onView(withId(R.id.pauseButton)).check(matches(withText(R.string.resume)))
        tap(R.id.statsButton)
        scenario.onActivity { a ->
            val dialog = a.supportFragmentManager.findFragmentByTag("stats") as androidx.fragment.app.DialogFragment
            val message = requireNotNull(dialog.requireDialog().findViewById<TextView>(android.R.id.message))
            assertEquals(a.getString(R.string.stats_details, 0, 0, 32), message.text.toString())
        }
        pressBack()
        tap(R.id.newGameButton)
        scenario.onActivity { a -> assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO, a.findViewById<View>(R.id.board).importantForAccessibility) }
        onView(withId(R.id.pauseButton)).check(matches(withText(R.string.cd_pause)))
        Unit
    }

    @Test fun languageIsExclusiveToSettingsAndSwitchingPreservesPause() {
        val original = AppCompatDelegate.getApplicationLocales()
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                tap(R.id.pauseButton)
                tap(R.id.settingsButton)
                onView(withText(R.string.rules)).check(doesNotExist())
                onView(withText("English")).check(matches(isDisplayed()))
                onView(withText("Русский")).perform(click())
                onView(withId(R.id.pauseButton)).check(matches(withText("Продолжить")))
                tap(R.id.moreButton)
                onView(withText("English")).check(doesNotExist())
                onView(withText("Правила игры")).perform(click())
                onView(withText(R.string.rule_demo)).check(matches(withText(R.string.rule_demo)))
                pressBack()
                tap(R.id.settingsButton)
                onView(withText("English")).perform(click())
                onView(withId(R.id.pauseButton)).check(matches(withText("Resume")))
                scenario.recreate()
                onView(withText("New game")).check(matches(withText(R.string.cd_new_game)))
            }
        } finally {
            InstrumentationRegistry.getInstrumentation().runOnMainSync { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(original.toLanguageTags())) }
        }
    }

    @Test fun viewModelUsesTheSavedSnapshotAndResetsOnlyTheCurrentRun() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val before = GameUiState.demo(90).copy(score = 64)
            val handle = SavedStateHandle(mapOf("game" to before))
            val model = GameViewModel(handle)
            model.togglePause()
            assertEquals(before.copy(paused = true), handle.get<GameUiState>("game"))
            model.newGame()
            assertEquals(GameUiState.demo(best = 90), model.state.value)
        }
    }

    @Test fun glassControlsAndAllTilesMeetTextContrast() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        fun color(id: Int) = ctx.getColor(id)
        val dark = color(R.color.background)
        val glow = ColorUtils.compositeColors(color(R.color.ambient_glow), color(R.color.background_top))
        for (background in listOf(dark, glow)) {
            assertTrue(ColorUtils.calculateContrast(color(R.color.subtitle), background) >= 4.5)
            for ((ink, glass) in listOf(R.color.on_primary to R.color.glass_primary, R.color.title to R.color.glass_pause,
                R.color.title to R.color.glass_stats, R.color.title to R.color.glass_icon)) {
                val surface = ColorUtils.compositeColors(color(glass), background)
                assertTrue(ColorUtils.calculateContrast(color(ink), surface) >= 4.5)
            }
        }
        listOf(R.color.tile_2, R.color.tile_4, R.color.tile_8, R.color.tile_16, R.color.tile_32, R.color.tile_64,
            R.color.tile_128, R.color.tile_256, R.color.tile_512, R.color.tile_1024, R.color.tile_2048).forEachIndexed { i, tile ->
            val ink = if (i < 3) R.color.tile_text_light else R.color.tile_text_dark
            assertTrue(ColorUtils.calculateContrast(color(ink), color(tile)) >= 4.5)
        }
    }

    private fun tap(id: Int) { onView(withId(id)).perform(scrollTo(), click()) }
}
