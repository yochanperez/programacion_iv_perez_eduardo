package com.shopapp.data.remote.interceptor

import com.shopapp.data.local.TokenDataStore
import com.shopapp.data.remote.api.AuthApi
import com.shopapp.data.remote.dto.TokenRefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class BearerTokenInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        val isAuthEndpoint = path.contains("auth/login") ||
            path.contains("auth/register") ||
            path.contains("auth/token/refresh")

        if (isAuthEndpoint || original.header("Authorization") != null) {
            return chain.proceed(original)
        }

        val accessToken = runBlocking { tokenDataStore.getAccessToken() }
        val request = if (!accessToken.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $accessToken")
                .build()
        } else {
            original
        }

        return chain.proceed(request)
    }
}

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore,
    private val authApiProvider: Provider<AuthApi>,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.header("X-Retry") != null) {
            return null
        }

        val path = response.request.url.encodedPath
        if (path.contains("auth/token/refresh") ||
            path.contains("auth/login") ||
            path.contains("auth/register")
        ) {
            return null
        }

        synchronized(this) {
            val currentAccess = runBlocking { tokenDataStore.getAccessToken() }
            val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()

            if (!currentAccess.isNullOrBlank() && currentAccess != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccess")
                    .header("X-Retry", "true")
                    .build()
            }

            val refreshToken = runBlocking { tokenDataStore.getRefreshToken() }
            if (refreshToken.isNullOrBlank()) {
                runBlocking { tokenDataStore.clearSession() }
                return null
            }

            val refreshResponse = runCatching {
                authApiProvider.get()
                    .refreshTokenSync(TokenRefreshRequest(refreshToken))
                    .execute()
            }.getOrNull()

            val body = refreshResponse?.body()
            if (refreshResponse != null && refreshResponse.isSuccessful && body != null) {
                runBlocking {
                    val newRefresh = body.refresh
                    if (!newRefresh.isNullOrBlank()) {
                        tokenDataStore.saveTokens(body.access, newRefresh)
                    } else {
                        tokenDataStore.saveAccessToken(body.access)
                    }
                }
                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${body.access}")
                    .header("X-Retry", "true")
                    .build()
            } else {
                runBlocking { tokenDataStore.clearSession() }
                return null
            }
        }
    }
}
