package com.ute.catalogo.network

import com.ute.catalogo.model.RespuestaConferenciasApi_mp
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService_mp {
    @GET("products/")
    suspend fun obtenerConferencias(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): RespuestaConferenciasApi_mp
}