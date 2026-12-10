package com.example.game2048

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.isVisible
import com.example.game2048.ui.RulesDescriptionFragment
import com.example.game2048.ui.RulesIllustrationFragment
import com.example.game2048.ui.RulesTiltListener
import com.example.game2048.ui.applyGameInsets
import com.google.android.material.tabs.TabLayout

class RulesActivity : AppCompatActivity() {
    private lateinit var tabs: TabLayout
    private var tiltListener: RulesTiltListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_rules)
        findViewById<View>(R.id.rulesRoot).applyGameInsets()
        ViewCompat.setAccessibilityHeading(findViewById(R.id.rulesTitle), true)
        findViewById<View>(R.id.backToGame).setOnClickListener { finish() }

        tabs = findViewById(R.id.rulesTabs)
        tabs.selectTab(tabs.getTabAt(savedInstanceState?.getInt(SELECTED_TAB) ?: 0))
        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = showRules(showBoth = false)
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        showRules(showBoth = landscape)
        // A portrait window can stay vertical when system auto-rotation is locked.
        if (!landscape) tiltListener = RulesTiltListener(tabs, ::showRules)
    }

    private fun showRules(showBoth: Boolean) {
        val manager = supportFragmentManager
        if (manager.isStateSaved) return
        tabs.isVisible = !showBoth
        findViewById<View>(R.id.rulesSide).isVisible = showBoth

        val current = manager.findFragmentById(R.id.rulesContent)
        val side = manager.findFragmentById(R.id.rulesSide)
        val transaction = manager.beginTransaction().setReorderingAllowed(true)
        if (!showBoth && tabs.selectedTabPosition == 1) {
            if (current !is RulesIllustrationFragment) {
                transaction.replace(R.id.rulesContent, RulesIllustrationFragment())
            }
        } else if (current !is RulesDescriptionFragment) {
            transaction.replace(R.id.rulesContent, RulesDescriptionFragment())
        }

        if (showBoth && side == null) {
            transaction.add(R.id.rulesSide, RulesIllustrationFragment())
        } else if (!showBoth && side != null) {
            transaction.remove(side)
        }
        if (!transaction.isEmpty) transaction.commitNow()
    }

    override fun onResume() {
        super.onResume()
        tiltListener?.start()
    }

    override fun onPause() {
        tiltListener?.stop()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(SELECTED_TAB, tabs.selectedTabPosition)
        super.onSaveInstanceState(outState)
    }

    private companion object {
        const val SELECTED_TAB = "rules.selectedTab"
    }
}

