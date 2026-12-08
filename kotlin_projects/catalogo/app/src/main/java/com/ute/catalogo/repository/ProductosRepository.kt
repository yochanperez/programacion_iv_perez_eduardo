// repository/ProductosRepository.kt
package com.ute.catalogo.repository

import com.ute.catalogo.model.PaginatedResponse
import com.ute.catalogo.network.RetrofitClient

class ProductosRepository {
    // Result<T>: devuelve éxito o fallo sin propagar excepciones
    // El ViewModel decide qué hacer con cada caso
    suspend fun obtenerProductos(
        page: Int = 1,
        pageSize: Int = 10,
        search: String? = null
    ): Result<PaginatedResponse> = try {
        val respuesta = RetrofitClient.productosApi
            .obtenerProductos(page, pageSize, search)
        Result.success(respuesta)
    } catch (e: Exception) {
        Result.failure(e)
    }
}