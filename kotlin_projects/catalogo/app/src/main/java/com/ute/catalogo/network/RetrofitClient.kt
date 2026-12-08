// network/RetrofitClient.kt
package com.ute.catalogo.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// object: singleton en Kotlin — una sola instancia en toda la app
object RetrofitClient {
    private const val BASE_URL =
        "https://higuera-billing-api.desarrollo-software.xyz/api/"

    // by lazy: se inicializa solo cuando se accede por primera vez
    val productosApi: ProductosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // GsonConverterFactory: convierte JSON ↔ data classes automáticamente
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProductosApiService::class.java)
    }
}