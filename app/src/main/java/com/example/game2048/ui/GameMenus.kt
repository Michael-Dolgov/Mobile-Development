package com.example.game2048.ui

import android.view.Gravity
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.PopupMenu
import androidx.appcompat.widget.TooltipCompat
import androidx.core.os.LocaleListCompat
import com.example.game2048.R

/** The settings anchor owns language choices; the game's overflow only owns game actions. */
fun bindGameMenus(settings: View, more: View, showRules: () -> Unit) {
    fun showLanguages() {
        PopupMenu(settings.context, settings, Gravity.END).apply {
            inflate(R.menu.settings_languages)
            val current = settings.resources.getString(R.string.active_language_tag)
            menu.findItem(if (current == "en") R.id.languageEn else R.id.languageRu).isChecked = true
            setOnMenuItemClickListener { item ->
                val tag = when (item.itemId) {
                    R.id.languageRu -> "ru"
                    R.id.languageEn -> "en"
                    else -> return@setOnMenuItemClickListener false
                }
                val requested = LocaleListCompat.forLanguageTags(tag)
                if (requested != AppCompatDelegate.getApplicationLocales()) AppCompatDelegate.setApplicationLocales(requested)
                true
            }
        }.show()
    }
    settings.setOnClickListener { showLanguages() }
    settings.setOnLongClickListener { showLanguages(); true }
    TooltipCompat.setTooltipText(more, more.contentDescription)
    more.setOnClickListener {
        PopupMenu(more.context, more, Gravity.END).apply {
            inflate(R.menu.game_actions)
            setOnMenuItemClickListener { item ->
                if (item.itemId != R.id.gameRules) return@setOnMenuItemClickListener false
                showRules()
                true
            }
        }.show()
    }
}
