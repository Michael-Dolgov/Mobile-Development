package com.example.game2048.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.hardware.SensorManager
import android.util.AttributeSet
import android.view.Surface
import com.example.game2048.sensors.Accelerometer
import com.google.android.material.button.MaterialButton

class GlassButton(context: Context, attrs: AttributeSet?) : MaterialButton(context, attrs) {
    private val reflection = Paint()
    private val reflectionMatrix = Matrix()
    private val onAccelerationChanged: () -> Unit = { postInvalidateOnAnimation() }
    private var followsAcceleration = false

    init {
        clipToOutline = true
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        updateReflectionSubscription(isVisible && !isInEditMode && context.motionScale() > 0f)
    }

    override fun onDetachedFromWindow() {
        updateReflectionSubscription(false)
        super.onDetachedFromWindow()
    }

    private fun updateReflectionSubscription(active: Boolean) {
        if (followsAcceleration == active) return
        followsAcceleration = active
        if (active) Accelerometer.subscribe(context, onAccelerationChanged)
        else Accelerometer.unsubscribe(onAccelerationChanged)
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w == 0 || h == 0) {
            reflection.shader = null
            return
        }
        val centerX = w * 0.5f
        val centerY = h * 0.5f
        // Center the bright band in the resting position.
        reflection.shader = LinearGradient(
            centerX - h * 0.575f, centerY - h * 0.275f,
            centerX + h * 0.575f, centerY + h * 0.275f,
            intArrayOf(
                0x00C3AEFF, 0x1AC3AEFF, 0x38EBF7FF, 0x0ADDEAFF,
                0x08FFFFFF, 0x52FFFFFF, 0x20F0DFFF, 0x00F0DFFF,
            ),
            floatArrayOf(0f, 0.24f, 0.34f, 0.35f, 0.44f, 0.49f, 0.53f, 1f),
            Shader.TileMode.CLAMP,
        )
    }

    override fun onDraw(canvas: Canvas) {
        val shader = reflection.shader
        if (shader != null && isEnabled) {
            val reading = if (followsAcceleration) {
                Accelerometer.screenReading(display?.rotation ?: Surface.ROTATION_0)
            } else null
            val gravity = SensorManager.GRAVITY_EARTH
            val horizontal = ((reading?.x ?: 0f) / gravity).coerceIn(-1f, 1f)
            val vertical = ((reading?.y ?: 0f) / gravity).coerceIn(-1f, 1f)
            reflectionMatrix.setTranslate(horizontal * width * 0.32f, vertical * height * 0.55f)
            shader.setLocalMatrix(reflectionMatrix)
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), reflection)
        }
        super.onDraw(canvas)
    }
}
