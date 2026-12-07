package com.example.gametrackerproject.ui.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt

/**
 * Listens to the device's physical Accelerometer (Sensor.TYPE_ACCELEROMETER) while the screen
 * is resumed and triggers [onShakeDetected] when linear acceleration exceeds [shakeThreshold].
 *
 * @return true if an accelerometer is present on the device, false if hardware is unavailable.
 */
@Composable
fun rememberShakeDetector(
    shakeThreshold: Float = 12f,
    onShakeDetected: () -> Unit
): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val accelerometer = remember {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    var lastShakeTimestamp by remember { mutableLongStateOf(0L) }

    DisposableEffect(lifecycleOwner, accelerometer) {
        if (sensorManager == null || accelerometer == null) {
            return@DisposableEffect onDispose { }
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                // Subtract standard Earth gravity (~9.81 m/s^2) to isolate user shake movement
                val totalAcceleration = sqrt(x * x + y * y + z * z)
                val netAcceleration = kotlin.math.abs(totalAcceleration - SensorManager.GRAVITY_EARTH)

                val now = System.currentTimeMillis()
                if (netAcceleration > shakeThreshold && now - lastShakeTimestamp > 1500L) {
                    lastShakeTimestamp = now
                    onShakeDetected()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    sensorManager.registerListener(
                        listener,
                        accelerometer,
                        SensorManager.SENSOR_DELAY_UI
                    )
                }
                Lifecycle.Event.ON_PAUSE -> {
                    sensorManager.unregisterListener(listener)
                }
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorManager.unregisterListener(listener)
        }
    }

    return accelerometer != null
}

/**
 * Reads live room brightness in lux from the device's Ambient Light Sensor (Sensor.TYPE_LIGHT),
 * unregistering automatically when paused or disposed.
 *
 * @return Pair of (isSensorAvailable, currentLuxReading).
 */
@Composable
fun rememberAmbientLightLux(): Pair<Boolean, Float> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val lightSensor = remember {
        sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    }

    var currentLux by remember { mutableFloatStateOf(-1f) }

    DisposableEffect(lifecycleOwner, lightSensor) {
        if (sensorManager == null || lightSensor == null) {
            return@DisposableEffect onDispose { }
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                currentLux = event.values[0]
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    sensorManager.registerListener(
                        listener,
                        lightSensor,
                        SensorManager.SENSOR_DELAY_NORMAL
                    )
                }
                Lifecycle.Event.ON_PAUSE -> {
                    sensorManager.unregisterListener(listener)
                }
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorManager.unregisterListener(listener)
        }
    }

    return Pair(lightSensor != null, currentLux)
}
