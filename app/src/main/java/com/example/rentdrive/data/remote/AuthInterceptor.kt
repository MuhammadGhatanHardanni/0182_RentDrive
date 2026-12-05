package com.example.rentdrive.data.remote

import com.example.rentdrive.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sessionManager.getAccessToken()
        val builder = original.newBuilder()
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")

        val isPublicAuth = original.url.encodedPath.endsWith("/auth/login") ||
            original.url.encodedPath.endsWith("/auth/register") ||
            original.url.encodedPath.endsWith("/auth/refresh")

        if (token.isNotBlank() && !isPublicAuth) {
            builder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(builder.build())
    }
}
