package com.ute.techdash.ui.hardware.red

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

enum class EstadoRedMp { CONECTADO_WIFI, CONECTADO_DATOS, SIN_CONEXION }

/**
 * Repositorio para monitorear la conectividad de red en terminales de check-in
 * y validación de acreditaciones del evento (versión _mp).
 */
class ConectividadRepositoryMp(context: Context) {

    private val conectividadManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun estadoActual(): EstadoRedMp {
        val red = conectividadManager.activeNetwork ?: return EstadoRedMp.SIN_CONEXION
        val caps = conectividadManager.getNetworkCapabilities(red) ?: return EstadoRedMp.SIN_CONEXION
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> EstadoRedMp.CONECTADO_WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> EstadoRedMp.CONECTADO_DATOS
            else -> EstadoRedMp.SIN_CONEXION
        }
    }

    fun conectividadFlow(): Flow<EstadoRedMp> = callbackFlow {
        trySend(estadoActual())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val caps = conectividadManager.getNetworkCapabilities(network)
                val estado = when {
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true ->
                        EstadoRedMp.CONECTADO_WIFI
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true ->
                        EstadoRedMp.CONECTADO_DATOS
                    else -> EstadoRedMp.CONECTADO_DATOS
                }
                trySend(estado)
            }

            override fun onLost(network: Network) {
                trySend(EstadoRedMp.SIN_CONEXION)
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                val estado = when {
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ->
                        EstadoRedMp.CONECTADO_WIFI
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ->
                        EstadoRedMp.CONECTADO_DATOS
                    else -> EstadoRedMp.SIN_CONEXION
                }
                trySend(estado)
            }
        }

        val peticion = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        conectividadManager.registerNetworkCallback(peticion, callback)

        awaitClose {
            conectividadManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()
}
