package com.shopapp.domain.repository

import com.shopapp.data.remote.dto.OrderStatsDto
import com.shopapp.domain.model.Order
import com.shopapp.domain.model.OrderStatus
import com.shopapp.domain.model.PaginatedResult

interface OrderRepository {
    suspend fun getOrders(
        status: OrderStatus? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): Result<PaginatedResult<Order>>

    suspend fun getOrder(id: Int): Result<Order>
    suspend fun createOrder(): Result<Order>
    suspend fun addItem(orderId: Int, productId: Int, quantity: Int): Result<Order>
    suspend fun confirmOrder(orderId: Int): Result<Order>
    suspend fun updateStatus(orderId: Int, status: OrderStatus): Result<Order>
    suspend fun getStats(): Result<OrderStatsDto>
}
