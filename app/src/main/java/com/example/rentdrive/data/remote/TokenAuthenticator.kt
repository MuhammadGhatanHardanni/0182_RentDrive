package com.example.rentdrive.data.remote

import com.example.rentdrive.data.local.SessionManager
import com.example.rentdrive.data.model.RefreshTokenRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val refreshApiService: TokenRefreshApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return null
        }

        if (responseCount(response) >= 2) {
            sessionManager.clearSessionAndNotifyExpired()
            return null
        }

        synchronized(this) {
            val currentAccessToken = sessionManager.getAccessToken()
            val requestAuthHeader = response.request.header("Authorization")

            // Jika thread lain sudah memperbarui token, gunakan token baru tersebut
            if (currentAccessToken.isNotBlank() && requestAuthHeader != "Bearer $currentAccessToken") {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = sessionManager.getRefreshToken()
            if (refreshToken.isBlank()) {
                sessionManager.clearSessionAndNotifyExpired()
                return null
            }

            return runCatching {
                val refreshResponse = refreshApiService
                    .refreshTokenSync(RefreshTokenRequest(refreshToken))
                    .execute()

                val refreshData = refreshResponse.body()?.data
                if (refreshResponse.isSuccessful && refreshData != null && refreshData.accessToken.isNotBlank()) {
                    sessionManager.updateTokens(
                        accessToken = refreshData.accessToken,
                        refreshToken = refreshData.refreshToken
                    )
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${refreshData.accessToken}")
                        .build()
                } else {
                    sessionManager.clearSessionAndNotifyExpired()
                    null
                }
            }.getOrElse {
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
