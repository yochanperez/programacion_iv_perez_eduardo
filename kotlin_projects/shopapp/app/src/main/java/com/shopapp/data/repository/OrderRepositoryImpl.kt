package com.shopapp.data.repository

import com.shopapp.data.remote.api.OrderApi
import com.shopapp.data.remote.dto.AddItemRequestDto
import com.shopapp.data.remote.dto.OrderStatsDto
import com.shopapp.data.remote.dto.UpdateStatusRequestDto
import com.shopapp.data.remote.dto.toDomain
import com.shopapp.data.remote.parseApiError
import com.shopapp.domain.model.Order
import com.shopapp.domain.model.OrderStatus
import com.shopapp.domain.model.PaginatedResult
import com.shopapp.domain.repository.OrderRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val orderApi: OrderApi,
) : OrderRepository {

    override suspend fun getOrders(
        status: OrderStatus?,
        page: Int,
        pageSize: Int,
    ): Result<PaginatedResult<Order>> = try {
        val response = orderApi.getOrders(
            status = status?.value,
            page = page,
            pageSize = pageSize,
        )
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(
                PaginatedResult(
                    items = body.results.map { it.toDomain() },
                    count = body.count,
                    hasNext = !body.next.isNullOrBlank(),
                ),
            )
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getOrder(id: Int): Result<Order> = try {
        val response = orderApi.getOrder(id)
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun createOrder(): Result<Order> = try {
        val response = orderApi.createOrder()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun addItem(orderId: Int, productId: Int, quantity: Int): Result<Order> = try {
        val response = orderApi.addItem(
            orderId = orderId,
            request = AddItemRequestDto(productId = productId, quantity = quantity),
        )
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun confirmOrder(orderId: Int): Result<Order> = try {
        val response = orderApi.confirmOrder(orderId)
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateStatus(orderId: Int, status: OrderStatus): Result<Order> = try {
        val response = orderApi.updateStatus(
            orderId = orderId,
            request = UpdateStatusRequestDto(status = status.value),
        )
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getStats(): Result<OrderStatsDto> = try {
        val response = orderApi.getStats()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body)
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}
