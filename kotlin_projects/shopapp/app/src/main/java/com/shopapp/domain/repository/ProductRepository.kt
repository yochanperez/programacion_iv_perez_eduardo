package com.shopapp.domain.repository

import com.shopapp.data.remote.dto.ProductStatsDto
import com.shopapp.domain.model.PaginatedResult
import com.shopapp.domain.model.Product
import com.shopapp.domain.model.ProductFilters
import com.shopapp.domain.model.ProductPayload

interface ProductRepository {
    suspend fun getProducts(filters: ProductFilters = ProductFilters()): Result<PaginatedResult<Product>>
    suspend fun getProduct(id: Int): Result<Product>
    suspend fun createProduct(payload: ProductPayload): Result<Product>
    suspend fun updateProduct(id: Int, payload: ProductPayload): Result<Product>
    suspend fun deleteProduct(id: Int): Result<Unit>
    suspend fun restockProduct(id: Int, quantity: Int): Result<Int>
    suspend fun getStats(): Result<ProductStatsDto>
}
