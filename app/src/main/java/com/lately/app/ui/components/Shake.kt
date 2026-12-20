package com.lately.app.ui.components

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlin.math.sqrt

/**
 * Calls [onShake] when the phone is shaken firmly. It listens only while [enabled] and only to
 * the accelerometer, which needs no permission and records nothing.
 */
@Composable
fun ShakeEffect(enabled: Boolean, onShake: () -> Unit) {
    val context = LocalContext.current
    val current = rememberUpdatedState(onShake)
    DisposableEffect(enabled) {
        val manager = context.getSystemService(SensorManager::class.java)
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (!enabled || manager == null || sensor == null) {
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                private var last = 0L
                override fun onSensorChanged(event: SensorEvent) {
                    val g = sqrt(event.values[0] * event.values[0] + event.values[1] * event.values[1] + event.values[2] * event.values[2]) /
                        SensorManager.GRAVITY_EARTH
                    val now = System.currentTimeMillis()
                    if (g > 2.6f && now - last > 1800) {
                        last = now
                        current.value()
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { manager.unregisterListener(listener) }
        }
    }
}
