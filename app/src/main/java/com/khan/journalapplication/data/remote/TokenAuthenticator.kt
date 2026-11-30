package com.khan.journalapplication.data.remote

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class TokenAuthenticator @Inject constructor(
    private val authApi: AuthApi,
    private val accessTokenStore: AccessTokenStore,
    private val sessionStore: SecureSessionStore
) : Authenticator {
    private val refreshLock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.responseCount() >= MAX_AUTH_ATTEMPTS) return null

        val tokenUsedByRequest = response.request
            .header("Authorization")
            ?.removePrefix("Bearer ")

        synchronized(refreshLock) {
            val latestToken = accessTokenStore.get()

            if (latestToken != null && latestToken != tokenUsedByRequest) {
                return response.request.withBearerToken(latestToken)
            }

            return try {
                val refreshToken = runBlocking {
                    sessionStore.readRefreshToken()
                } ?: return null

                val session = runBlocking {
                    authApi.refreshSession(
                        RefreshTokenRequest(refreshToken)
                    )
                }

                runBlocking {
                    sessionStore.saveRefreshToken(session.refreshToken)
                }
                accessTokenStore.set(session.accessToken)

                response.request.withBearerToken(session.accessToken)
            } catch (error: HttpException) {
                if (error.code() == 401) {
                    clearSession()
                }
                null
            } catch (_: IOException) {
                null
            }
        }
    }

    private fun clearSession() {
        accessTokenStore.clear()
        runBlocking { sessionStore.clear() }
    }

    private fun Request.withBearerToken(token: String): Request =
        newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

    private fun Response.responseCount(): Int {
        var count = 1
        var previous = priorResponse

        while (previous != null) {
            count++
            previous = previous.priorResponse
        }

        return count
    }

    private companion object {
        const val MAX_AUTH_ATTEMPTS = 2
    }
}
