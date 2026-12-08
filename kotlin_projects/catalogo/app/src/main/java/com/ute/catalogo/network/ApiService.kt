// network/ApiService.kt
package com.ute.catalogo.network

import com.ute.catalogo.model.PaginatedResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ProductosApiService {
    // suspend: función suspendible — Retrofit la ejecuta en un hilo de I/O
    // @GET: método HTTP y ruta relativa a la BASE_URL
    // @Query: parámetros opcionales de query string (?page=1&search=teclado)
    @GET("products/")
    suspend fun obtenerProductos(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 10,
        @Query("search") search: String? = null
    ): PaginatedResponse
}