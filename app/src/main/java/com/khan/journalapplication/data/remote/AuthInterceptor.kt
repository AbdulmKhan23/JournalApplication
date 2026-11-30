package com.khan.journalapplication.data.remote

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val accessTokenStore: AccessTokenStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = accessTokenStore.get()
        val request = if (token == null) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }

        return chain.proceed(request)
    }
}
