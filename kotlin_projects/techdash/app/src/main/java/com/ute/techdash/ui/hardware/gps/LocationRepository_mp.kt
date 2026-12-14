package com.ute.techdash.ui.hardware.gps

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Datos de geolocalización para ubicar sedes, pabellones y puntos de acreditación
 * del evento (versión _mp).
 */
data class UbicacionSedeDatoMp(
    val latitud: Double,
    val longitud: Double,
    val precision: Float,
    val altitud: Double,
    val velocidad: Float,
    val timestamp: Long
) {
    val coordenadas: String get() = "${"%.6f".format(latitud)}, ${"%.6f".format(longitud)}"
    val precisionTexto: String get() = "±${"%.0f".format(precision)}m"
}

fun Location.toUbicacionSedeDatoMp(): UbicacionSedeDatoMp = UbicacionSedeDatoMp(
    latitud = latitude,
    longitud = longitude,
    precision = accuracy,
    altitud = altitude,
    velocidad = speed,
    timestamp = time
)

/**
 * Repositorio de ubicación para el personal de logística y sedes de conferencias (versión _mp).
 */
class LocationRepositoryMp(context: Context) {

    private val clienteUbicacion: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val peticionUbicacion = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        5_000L
    )
        .setMinUpdateIntervalMillis(2_000L)
        .setMaxUpdateDelayMillis(10_000L)
        .setMinUpdateDistanceMeters(5f)
        .build()

    @SuppressLint("MissingPermission")
    fun ubicacionFlow(): Flow<UbicacionSedeDatoMp> = callbackFlow {
        val callback = object : LocationCallback() {
            override fun onLocationResult(resultado: LocationResult) {
                resultado.lastLocation?.let { location ->
                    trySend(location.toUbicacionSedeDatoMp())
                }
            }
        }

        clienteUbicacion.requestLocationUpdates(
            peticionUbicacion,
            callback,
            Looper.getMainLooper()
        )

        awaitClose {
            clienteUbicacion.removeLocationUpdates(callback)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun ultimaUbicacionConocida(): UbicacionSedeDatoMp? {
        return clienteUbicacion.lastLocation.await()?.toUbicacionSedeDatoMp()
    }
}
