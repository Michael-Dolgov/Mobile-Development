package com.example.game2048.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.view.animation.LinearInterpolator
import com.example.game2048.R
import com.google.android.material.button.MaterialButton

class GlassButton(context: Context, attrs: AttributeSet?) : MaterialButton(context, attrs) {
    private val reflection = Paint()
    private val restMs = resources.getInteger(R.integer.glass_rest_ms)
    private val sweep = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = resources.getInteger(R.integer.glass_sweep_ms).toLong()
        interpolator = LinearInterpolator()
        addUpdateListener { invalidate() }
    }

    private val play = object : Runnable {
        override fun run() {
            val scale = context.motionScale()
            if (scale == 0f) return
            sweep.start()
            postDelayed(this, restMs + (sweep.duration * scale).toLong())
        }
    }

    init {
        clipToOutline = true
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        stopSweep()
        if (isVisible && !isInEditMode) {
            // Stagger the highlights across each row of buttons.
            postDelayed(play, 450L + (left / resources.displayMetrics.density * 2).toLong())
        }
    }

    override fun onDetachedFromWindow() {
        stopSweep()
        super.onDetachedFromWindow()
    }

    private fun stopSweep() {
        removeCallbacks(play)
        sweep.cancel()
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (h == 0) return
        // A narrow white facet and a softer violet reflection pass together.
        reflection.shader = LinearGradient(
            0f, 0f, h * 1.15f, h * 0.55f,
            intArrayOf(
                0x00C3AEFF, 0x1AC3AEFF, 0x38EBF7FF, 0x0ADDEAFF,
                0x08FFFFFF, 0x52FFFFFF, 0x20F0DFFF, 0x00F0DFFF,
            ),
            floatArrayOf(0f, 0.24f, 0.34f, 0.35f, 0.44f, 0.49f, 0.53f, 1f),
            Shader.TileMode.CLAMP,
        )
    }

    override fun onDraw(canvas: Canvas) {
        if (sweep.isRunning && isEnabled) {
            val h = height.toFloat()
            val x = (width + 2f * h) * sweep.animatedFraction - 1.5f * h
            val save = canvas.save()
            canvas.translate(x, 0f)
            canvas.drawRect(-0.5f * h, 0f, 1.5f * h, h, reflection)
            canvas.restoreToCount(save)
        }
        super.onDraw(canvas)
    }
}
