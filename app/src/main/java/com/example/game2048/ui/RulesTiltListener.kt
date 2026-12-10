package com.example.game2048.ui

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.view.View
import kotlin.math.abs

/** Detects a sideways phone while the rules window is still in portrait. */
internal class RulesTiltListener(
    private val anchor: View,
    private val onSidewaysChanged: (Boolean) -> Unit
) : SensorEventListener {
    private val sensors = anchor.context.getSystemService(SensorManager::class.java)
    private val accelerometer = sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var sideways = false
    private var pendingSince = 0L

    fun start() {
        pendingSince = 0L
        if (accelerometer != null) {
            sensors?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensors?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        // Sensor axes use the device's natural orientation, including on landscape tablets.
        val rotation = anchor.display?.rotation ?: return
        val swapped = rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270
        val horizontal = abs(event.values[if (swapped) 1 else 0])
        val vertical = abs(event.values[if (swapped) 0 else 1])

        // Ignore flat devices, diagonal tilts and short movements during auto-rotation.
        if (maxOf(horizontal, vertical) < 5f || abs(horizontal - vertical) < 2f ||
            (horizontal > vertical) == sideways) {
            pendingSince = 0L
            return
        }
        if (pendingSince == 0L) pendingSince = event.timestamp
        if (event.timestamp - pendingSince >= 300_000_000L) {
            sideways = horizontal > vertical
            pendingSince = 0L
            onSidewaysChanged(sideways)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
