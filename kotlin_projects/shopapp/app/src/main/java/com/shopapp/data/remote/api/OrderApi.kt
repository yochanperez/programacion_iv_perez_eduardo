package com.shopapp.data.remote.api

import com.shopapp.data.remote.dto.AddItemRequestDto
import com.shopapp.data.remote.dto.OrderDto
import com.shopapp.data.remote.dto.OrderStatsDto
import com.shopapp.data.remote.dto.PaginatedDto
import com.shopapp.data.remote.dto.UpdateStatusRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface OrderApi {
    @GET("orders/")
    suspend fun getOrders(
        @Query("status") status: String? = null,
        @Query("page") page: Int? = null,
        @Query("page_size") pageSize: Int? = null,
    ): Response<PaginatedDto<OrderDto>>

    @GET("orders/{id}/")
    suspend fun getOrder(@Path("id") id: Int): Response<OrderDto>

    @POST("orders/")
    suspend fun createOrder(): Response<OrderDto>

    @POST("orders/{id}/add_item/")
    suspend fun addItem(
        @Path("id") orderId: Int,
        @Body request: AddItemRequestDto,
    ): Response<OrderDto>

    @POST("orders/{id}/confirm/")
    suspend fun confirmOrder(@Path("id") orderId: Int): Response<OrderDto>

    @PATCH("orders/{id}/update_status/")
    suspend fun updateStatus(
        @Path("id") orderId: Int,
        @Body request: UpdateStatusRequestDto,
    ): Response<OrderDto>

    @GET("orders/stats/")
    suspend fun getStats(): Response<OrderStatsDto>
}
