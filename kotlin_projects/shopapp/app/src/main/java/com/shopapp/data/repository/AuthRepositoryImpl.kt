package com.shopapp.data.repository

import com.shopapp.data.local.TokenDataStore
import com.shopapp.data.remote.ApiError
import com.shopapp.data.remote.api.AuthApi
import com.shopapp.data.remote.dto.LoginRequest
import com.shopapp.data.remote.dto.LogoutRequest
import com.shopapp.data.remote.dto.RegisterRequest
import com.shopapp.data.remote.parseApiError
import com.shopapp.domain.model.LoggedUser
import com.shopapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenDataStore: TokenDataStore,
) : AuthRepository {

    override val isLoggedIn: Flow<Boolean> = tokenDataStore.isLoggedIn

    override val storedUser: Flow<LoggedUser?> = tokenDataStore.userSnapshot

    override suspend fun getStoredUser(): LoggedUser? = tokenDataStore.getUserSnapshot()

    override suspend fun login(username: String, password: String): Result<LoggedUser> =
        try {
            val response = authApi.login(LoginRequest(username = username.trim(), password = password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val user = body.toLoggedUser()
                tokenDataStore.saveTokens(body.access, body.refresh)
                tokenDataStore.saveUser(user)
                Result.success(user)
            } else {
                Result.failure(parseApiError(response.code(), response.errorBody()))
            }
        } catch (e: ApiError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun register(
        username: String,
        email: String,
        password: String,
        password2: String,
    ): Result<LoggedUser> =
        try {
            val response = authApi.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password,
                    password2 = password2,
                ),
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val user = body.toLoggedUser()
                tokenDataStore.saveTokens(body.access, body.refresh)
                tokenDataStore.saveUser(user)
                Result.success(user)
            } else {
                Result.failure(parseApiError(response.code(), response.errorBody()))
            }
        } catch (e: ApiError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun logout(): Result<Unit> {
        return try {
            val refresh = tokenDataStore.getRefreshToken()
            if (!refresh.isNullOrBlank()) {
                runCatching { authApi.logout(LogoutRequest(refresh)) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            tokenDataStore.clearSession()
        }
    }
}
