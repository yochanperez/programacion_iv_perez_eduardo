package com.shopapp.data.repository

import com.shopapp.data.remote.api.ProductApi
import com.shopapp.data.remote.dto.ProductStatsDto
import com.shopapp.data.remote.dto.RestockRequestDto
import com.shopapp.data.remote.dto.toDomain
import com.shopapp.data.remote.dto.toRequest
import com.shopapp.data.remote.parseApiError
import com.shopapp.domain.model.PaginatedResult
import com.shopapp.domain.model.Product
import com.shopapp.domain.model.ProductFilters
import com.shopapp.domain.model.ProductPayload
import com.shopapp.domain.repository.ProductRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val productApi: ProductApi,
) : ProductRepository {

    override suspend fun getProducts(filters: ProductFilters): Result<PaginatedResult<Product>> = try {
        val response = productApi.getProducts(
            search = filters.search?.takeIf { it.isNotBlank() },
            category = filters.category,
            priceMin = filters.priceMin,
            priceMax = filters.priceMax,
            stockMin = filters.stockMin,
            isActive = filters.isActive,
            ordering = filters.ordering,
            page = filters.page,
            pageSize = filters.pageSize,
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

    override suspend fun getProduct(id: Int): Result<Product> = try {
        val response = productApi.getProduct(id)
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun createProduct(payload: ProductPayload): Result<Product> = try {
        val response = productApi.createProduct(payload.toRequest())
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateProduct(id: Int, payload: ProductPayload): Result<Product> = try {
        val response = productApi.updateProduct(id, payload.toRequest())
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteProduct(id: Int): Result<Unit> = try {
        val response = productApi.deleteProduct(id)
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun restockProduct(id: Int, quantity: Int): Result<Int> = try {
        val response = productApi.restockProduct(id, RestockRequestDto(quantity))
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.stock)
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getStats(): Result<ProductStatsDto> = try {
        val response = productApi.getStats()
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
