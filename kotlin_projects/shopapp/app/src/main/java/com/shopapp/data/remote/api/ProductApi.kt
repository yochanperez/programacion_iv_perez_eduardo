package com.shopapp.data.remote.api

import com.shopapp.data.remote.dto.PaginatedDto
import com.shopapp.data.remote.dto.ProductDto
import com.shopapp.data.remote.dto.ProductRequestDto
import com.shopapp.data.remote.dto.ProductStatsDto
import com.shopapp.data.remote.dto.RestockRequestDto
import com.shopapp.data.remote.dto.RestockResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductApi {
    @GET("products/")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("category") category: Int? = null,
        @Query("price_min") priceMin: Double? = null,
        @Query("price_max") priceMax: Double? = null,
        @Query("stock_min") stockMin: Int? = null,
        @Query("is_active") isActive: Boolean? = null,
        @Query("ordering") ordering: String? = null,
        @Query("page") page: Int? = null,
        @Query("page_size") pageSize: Int? = null,
    ): Response<PaginatedDto<ProductDto>>

    @GET("products/{id}/")
    suspend fun getProduct(@Path("id") id: Int): Response<ProductDto>

    @POST("products/")
    suspend fun createProduct(@Body request: ProductRequestDto): Response<ProductDto>

    @PUT("products/{id}/")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Body request: ProductRequestDto,
    ): Response<ProductDto>

    @PATCH("products/{id}/")
    suspend fun patchProduct(
        @Path("id") id: Int,
        @Body request: ProductRequestDto,
    ): Response<ProductDto>

    @DELETE("products/{id}/")
    suspend fun deleteProduct(@Path("id") id: Int): Response<Unit>

    @POST("products/{id}/restock/")
    suspend fun restockProduct(
        @Path("id") id: Int,
        @Body request: RestockRequestDto,
    ): Response<RestockResponseDto>

    @GET("products/stats/")
    suspend fun getStats(): Response<ProductStatsDto>
}
