package com.example.loginsystem.core.network

import com.example.loginsystem.data.local.TokenDataStore
import com.example.loginsystem.data.remote.AuthApi
import com.example.loginsystem.data.remote.dto.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Provider
import javax.inject.Singleton

/**
 * OkHttp [Authenticator] that transparently refreshes an expired access token on
 * a 401 and retries the original request. Refresh is guarded by a lock so that
 * concurrent 401s trigger only a single network refresh; losers reuse the token
 * the winner obtained.
 *
 * The refresh call goes through [refreshApiProvider], which is wired to a
 * token-less OkHttp client to avoid recursing back into this authenticator.
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenDataStore: TokenDataStore,
    @Named("refresh") private val refreshApiProvider: Provider<AuthApi>,
    private val onSessionExpired: SessionExpiredNotifier,
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Give up after too many attempts to avoid an infinite retry loop.
        if (responseCount(response) >= MAX_RETRIES) {
            return null
        }

        val failedAccessToken = response.request.header(AuthInterceptor.HEADER_AUTHORIZATION)
            ?.removePrefix("Bearer ")

        synchronized(lock) {
            val currentAccess = tokenDataStore.getAccessToken()

            // Another thread already refreshed while we waited on the lock.
            if (currentAccess != null && "Bearer $currentAccess" != response.request.header(AuthInterceptor.HEADER_AUTHORIZATION)) {
                if (currentAccess != failedAccessToken) {
                    return response.request.newBuilder()
                        .header(AuthInterceptor.HEADER_AUTHORIZATION, "Bearer $currentAccess")
                        .build()
                }
            }

            val refreshToken = tokenDataStore.getRefreshToken() ?: run {
                onSessionExpired.notifyExpired()
                return null
            }

            val newAccess = runBlocking {
                runCatching { refreshApiProvider.get().refresh(RefreshRequest(refreshToken)) }
                    .getOrNull()
            }

            val body = newAccess?.takeIf { it.isSuccessful }?.body()
            if (body == null) {
                // Refresh failed: clear session and signal the app to route to login.
                tokenDataStore.clear()
                onSessionExpired.notifyExpired()
                return null
            }

            tokenDataStore.saveTokens(
                com.example.loginsystem.domain.model.AuthToken(body.accessToken, body.refreshToken),
            )

            return response.request.newBuilder()
                .header(AuthInterceptor.HEADER_AUTHORIZATION, "Bearer ${body.accessToken}")
                .build()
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

    private companion object {
        const val MAX_RETRIES = 2
    }
}
