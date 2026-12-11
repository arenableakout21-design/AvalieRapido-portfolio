package com.avalierapido.app.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

data class CardTilt(
    val x: Float = 0f,
    val y: Float = 0f
)

/**
 * Lê suavemente a inclinação do aparelho para gerar o reflexo metálico
 * estilo cartão Black sem pesar bateria (desregistrado ao sair da tela).
 */
@Composable
fun rememberCardTilt(): State<CardTilt> {
    val context = LocalContext.current
    val tiltState = remember { mutableStateOf(CardTilt()) }

    DisposableEffect(context) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (manager == null || sensor == null) {
            onDispose { }
        } else {
            var smoothX = 0f
            var smoothY = 0f
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val normX = (event.values[0] / 9.81f).coerceIn(-1f, 1f)
                    val normY = (event.values[1] / 9.81f).coerceIn(-1f, 1f)
                    smoothX += (normX - smoothX) * 0.14f
                    smoothY += (normY - smoothY) * 0.14f
                    tiltState.value = CardTilt(x = smoothX, y = smoothY)
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose {
                manager.unregisterListener(listener)
            }
        }
    }

    return tiltState
}
