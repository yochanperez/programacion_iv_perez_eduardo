package com.shopapp.domain.repository

import com.shopapp.domain.model.LoggedUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val isLoggedIn: Flow<Boolean>
    val storedUser: Flow<LoggedUser?>

    suspend fun getStoredUser(): LoggedUser?
    suspend fun login(username: String, password: String): Result<LoggedUser>
    suspend fun register(
        username: String,
        email: String,
        password: String,
        password2: String,
    ): Result<LoggedUser>
    suspend fun logout(): Result<Unit>
}
