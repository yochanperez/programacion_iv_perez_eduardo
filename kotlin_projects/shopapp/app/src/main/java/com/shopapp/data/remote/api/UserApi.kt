package com.shopapp.data.remote.api

import com.shopapp.data.remote.dto.PaginatedDto
import com.shopapp.data.remote.dto.ToggleActiveResponseDto
import com.shopapp.data.remote.dto.UserDto
import com.shopapp.data.remote.dto.UserRequestDto
import com.shopapp.data.remote.dto.UserStatsDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UserApi {
    @GET("users/")
    suspend fun getUsers(
        @Query("search") search: String? = null,
        @Query("is_staff") isStaff: Boolean? = null,
        @Query("is_active") isActive: Boolean? = null,
        @Query("page") page: Int? = null,
        @Query("page_size") pageSize: Int? = null,
    ): Response<PaginatedDto<UserDto>>

    @GET("users/{id}/")
    suspend fun getUser(@Path("id") id: Int): Response<UserDto>

    @POST("users/")
    suspend fun createUser(@Body request: UserRequestDto): Response<UserDto>

    @PUT("users/{id}/")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body request: UserRequestDto,
    ): Response<UserDto>

    @PATCH("users/{id}/")
    suspend fun patchUser(
        @Path("id") id: Int,
        @Body request: UserRequestDto,
    ): Response<UserDto>

    @DELETE("users/{id}/")
    suspend fun deleteUser(@Path("id") id: Int): Response<Unit>

    @POST("users/{id}/toggle_active/")
    suspend fun toggleActive(@Path("id") id: Int): Response<ToggleActiveResponseDto>

    @GET("users/stats/")
    suspend fun getStats(): Response<UserStatsDto>
}
