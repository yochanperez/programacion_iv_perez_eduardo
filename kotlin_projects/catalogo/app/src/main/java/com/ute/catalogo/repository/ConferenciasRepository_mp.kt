// repository/ConferenciasRepository_mp.kt
package com.ute.catalogo.repository

import com.ute.catalogo.model.RespuestaConferenciasApi_mp
import com.ute.catalogo.network.RetrofitClient_mp

class ConferenciasRepository_mp {
    suspend fun obtenerConferencias(
        page: Int = 1,
        search: String? = null
    ): Result<RespuestaConferenciasApi_mp> = try {
        val respuesta = RetrofitClient_mp.conferenciasApi
            .obtenerConferencias(page = page, search = search)
        Result.success(respuesta)
    } catch (e: Exception) {
        Result.failure(e)
    }
}