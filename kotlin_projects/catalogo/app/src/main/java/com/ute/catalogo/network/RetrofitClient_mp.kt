package com.ute.catalogo.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient_mp {
    private const val BASE_URL =
        "https://higuera-billing-api.desarrollo-software.xyz/api/"

    val conferenciasApi: ApiService_mp by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService_mp::class.java)
    }
}