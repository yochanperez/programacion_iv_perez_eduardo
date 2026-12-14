package com.ute.techdash.ui.hardware.sensores

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlin.math.atan2
import kotlin.math.sqrt

data class DatoAcelerometroMp(val x: Float, val y: Float, val z: Float) {
    val magnitud: Float get() = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
    val inclinacion: Float get() = Math.toDegrees(atan2(y.toDouble(), x.toDouble())).toFloat()
}

data class DatoGiroscopioMp(val x: Float, val y: Float, val z: Float)

data class DatoLuzAuditorioMp(val lux: Float) {
    val descripcion: String
        get() = when {
            lux < 10 -> "Auditorio en penumbra (proyección)"
            lux < 100 -> "Iluminación tenue de sala"
            lux < 1000 -> "Sala de conferencias iluminada"
            lux < 10000 -> "Pabellón con luz natural"
            else -> "Exposición exterior directa"
        }
}

/**
 * Repositorio de sensores para monitorear iluminación de auditorios y estabilidad
 * de terminales de acreditación (versión _mp).
 */
class SensoresRepositoryMp(context: Context) {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private fun sensorFlow(tipoSensor: Int): Flow<FloatArray> = callbackFlow {
        val sensor = sensorManager.getDefaultSensor(tipoSensor)
            ?: run { close(Exception("Sensor $tipoSensor no disponible")); return@callbackFlow }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                trySend(event.values.clone())
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
        }

        sensorManager.registerListener(
            listener,
            sensor,
            SensorManager.SENSOR_DELAY_UI
        )

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }

    fun acelerometroFlow(): Flow<DatoAcelerometroMp> =
        sensorFlow(Sensor.TYPE_ACCELEROMETER).map { v ->
            DatoAcelerometroMp(v[0], v[1], v[2])
        }

    fun giroscopioFlow(): Flow<DatoGiroscopioMp> =
        sensorFlow(Sensor.TYPE_GYROSCOPE).map { v ->
            DatoGiroscopioMp(v[0], v[1], v[2])
        }

    fun luzAmbienteFlow(): Flow<DatoLuzAuditorioMp> =
        sensorFlow(Sensor.TYPE_LIGHT).map { v -> DatoLuzAuditorioMp(v[0]) }

    fun sensorDisponible(tipo: Int): Boolean =
        sensorManager.getDefaultSensor(tipo) != null
}
