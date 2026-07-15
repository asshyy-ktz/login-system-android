package com.example.loginsystem.core.network

import com.example.loginsystem.data.local.TokenDataStore
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Attaches `Authorization: Bearer <accessToken>` to every outgoing request that
 * doesn't already carry one and isn't explicitly marked as no-auth.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        if (original.header(HEADER_NO_AUTH) != null) {
            return chain.proceed(original.newBuilder().removeHeader(HEADER_NO_AUTH).build())
        }

        val token = tokenDataStore.getAccessToken()
        val request = if (token != null && original.header(HEADER_AUTHORIZATION) == null) {
            original.newBuilder()
                .addHeader(HEADER_AUTHORIZATION, "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }

    companion object {
        const val HEADER_AUTHORIZATION = "Authorization"

        /** Requests tagged with this header skip token attachment (e.g. login, refresh). */
        const val HEADER_NO_AUTH = "No-Authentication"
    }
}
