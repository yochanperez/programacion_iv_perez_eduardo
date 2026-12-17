package com.shopapp.data.remote.api

import com.shopapp.data.remote.dto.AuthResponseDto
import com.shopapp.data.remote.dto.LoginRequest
import com.shopapp.data.remote.dto.LogoutRequest
import com.shopapp.data.remote.dto.RegisterRequest
import com.shopapp.data.remote.dto.TokenRefreshRequest
import com.shopapp.data.remote.dto.TokenRefreshResponseDto
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login/")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponseDto>

    @POST("auth/register/")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponseDto>

    @POST("auth/token/refresh/")
    suspend fun refreshToken(@Body request: TokenRefreshRequest): Response<TokenRefreshResponseDto>

    @POST("auth/token/refresh/")
    fun refreshTokenSync(@Body request: TokenRefreshRequest): Call<TokenRefreshResponseDto>

    @POST("auth/logout/")
    suspend fun logout(@Body request: LogoutRequest): Response<Unit>
}
