package com.example.game2048.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import androidx.annotation.MainThread

/** Shares one accelerometer subscription among visible UI controls. Use on the main thread. */
internal object Accelerometer {
    data class Reading(val x: Float, val y: Float, val z: Float)

    private val zero = Reading(0f, 0f, 0f)
    private val observers = mutableSetOf<() -> Unit>()
    private var registeredManager: SensorManager? = null

    /** Device coordinates in m/s², including gravity. */
    var reading: Reading = zero
        private set

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (registeredManager == null) return
            val (x, y, z) = event.values
            val valid = event.accuracy != SensorManager.SENSOR_STATUS_NO_CONTACT &&
                x.isFinite() && y.isFinite() && z.isFinite()
            publish(if (valid) Reading(x, y, z) else zero)
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
            if (registeredManager != null && accuracy == SensorManager.SENSOR_STATUS_NO_CONTACT) {
                publish(zero)
            }
        }
    }

    @MainThread
    fun subscribe(context: Context, onChange: () -> Unit) {
        if (!observers.add(onChange) || observers.size != 1) return
        try {
            val manager = context.applicationContext.getSystemService(SensorManager::class.java) ?: return
            val sensor = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
            if (manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)) {
                registeredManager = manager
            }
        } catch (_: SecurityException) {
            // A restricted sensor leaves the reading at zero.
        }
    }

    @MainThread
    fun unsubscribe(onChange: () -> Unit) {
        if (!observers.remove(onChange) || observers.isNotEmpty()) return
        registeredManager?.unregisterListener(listener)
        registeredManager = null
        reading = zero
    }

    /** Rotates the reading into display coordinates, with positive Y pointing down. */
    @MainThread
    fun screenReading(rotation: Int): Reading {
        val current = reading
        if (current == zero) return zero
        val (x, y, z) = current
        return when (rotation) {
            Surface.ROTATION_90 -> Reading(-y, -x, z)
            Surface.ROTATION_180 -> Reading(-x, y, z)
            Surface.ROTATION_270 -> Reading(y, x, z)
            else -> Reading(x, -y, z)
        }
    }

    private fun publish(next: Reading) {
        if (reading == next) return
        reading = next
        observers.forEach { it() }
    }
}
