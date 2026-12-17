package com.shopapp.data.repository

import com.shopapp.data.remote.api.CategoryApi
import com.shopapp.data.remote.dto.CategoryStatsDto
import com.shopapp.data.remote.dto.toDomain
import com.shopapp.data.remote.dto.toRequest
import com.shopapp.data.remote.parseApiError
import com.shopapp.domain.model.Category
import com.shopapp.domain.model.CategoryPayload
import com.shopapp.domain.repository.CategoryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryApi: CategoryApi,
) : CategoryRepository {

    override suspend fun getCategories(
        isActive: Boolean?,
        search: String?,
        page: Int,
        pageSize: Int,
    ): Result<List<Category>> = try {
        val response = categoryApi.getCategories(
            isActive = isActive,
            search = search,
            page = page,
            pageSize = pageSize,
        )
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.results.map { it.toDomain() })
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getCategory(id: Int): Result<Category> = try {
        val response = categoryApi.getCategory(id)
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun createCategory(payload: CategoryPayload): Result<Category> = try {
        val response = categoryApi.createCategory(payload.toRequest())
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateCategory(id: Int, payload: CategoryPayload): Result<Category> = try {
        val response = categoryApi.updateCategory(id, payload.toRequest())
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteCategory(id: Int): Result<Unit> = try {
        val response = categoryApi.deleteCategory(id)
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(parseApiError(response.code(), response.errorBody()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getStats(): Result<CategoryStatsDto> = try {
        val response = categoryApi.getStats()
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
