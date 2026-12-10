package com.example.game2048.ui

import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.game2048.R
import com.google.android.material.button.MaterialButton

/** Apply safe areas to the content, leaving the gradient visible under the system bars. */
fun View.applyGameInsets() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        view.updatePadding(safe.left, safe.top, safe.right, safe.bottom)
        insets
    }
    ViewCompat.requestApplyInsets(this)
}

/** Keep complete labels (including Resume) visible at narrow widths and large font sizes. */
fun LinearLayout.adaptSecondaryActions(pause: MaterialButton, stats: MaterialButton) {
    val gap = resources.getDimensionPixelSize(R.dimen.control_gap)
    fun minimum(button: MaterialButton, vararg labels: Int): Int {
        val textWidth = labels.maxOf { button.paint.measureText(resources.getString(it)) }
        return kotlin.math.ceil(textWidth).toInt() + button.paddingStart + button.paddingEnd + button.iconSize + button.iconPadding
    }
    val minimumPair = 2 * maxOf(minimum(pause, R.string.cd_pause, R.string.resume), minimum(stats, R.string.cd_stats)) + gap
    addOnLayoutChangeListener { _, left, _, right, _, _, _, _, _ ->
        val stacked = right - left < minimumPair
        val target = if (stacked) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        if (orientation != target) {
            orientation = target
            fun params(second: Boolean) = LinearLayout.LayoutParams(if (stacked) MATCH_PARENT else 0, WRAP_CONTENT, if (stacked) 0f else 1f).apply {
                if (second && stacked) topMargin = gap
                if (second && !stacked) marginStart = gap
            }
            pause.layoutParams = params(false)
            stats.layoutParams = params(true)
        }
    }
}
