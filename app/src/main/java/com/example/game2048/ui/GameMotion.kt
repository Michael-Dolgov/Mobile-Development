package com.example.game2048.ui

import android.animation.ValueAnimator
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.view.View
import com.example.game2048.R

internal fun Context.motionScale(): Float {
    if (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return 0f
    return Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f).coerceAtLeast(0f)
}

internal fun View.showPause(paused: Boolean, transition: Boolean) {
    animate().cancel()
    if (!transition || !isLaidOut || context.motionScale() == 0f) {
        visibility = if (paused) View.VISIBLE else View.GONE
        alpha = if (paused) 1f else 0f
        return
    }
    if (paused) visibility = View.VISIBLE
    animate().alpha(if (paused) 1f else 0f)
        .setDuration(resources.getInteger(R.integer.pause_fade_ms).toLong())
        .withEndAction { if (!paused) visibility = View.GONE }.start()
}
