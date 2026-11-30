package com.khan.journalapplication.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/google")
    suspend fun signInWithGoogle(
        @Body request: GoogleTokenRequest
    ): SessionResponse

    @POST("auth/refresh")
    suspend fun refreshSession(
        @Body request: RefreshTokenRequest
    ): SessionResponse

    @POST("auth/logout")
    suspend fun logout(
        @Body request: RefreshTokenRequest
    )
}