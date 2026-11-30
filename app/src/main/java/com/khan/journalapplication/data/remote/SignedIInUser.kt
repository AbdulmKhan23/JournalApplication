package com.khan.journalapplication.data.remote

import com.google.gson.annotations.SerializedName

data class SignedInUser(
    val name: String,
    val email: String
)

data class SessionResponse(
    val name: String,
    val email: String,

    @SerializedName("access_token")
    val accessToken: String,

    @SerializedName("refresh_token")
    val refreshToken: String,

    @SerializedName("token_type")
    val tokenType: String
) {
    fun toUser(): SignedInUser {
        return SignedInUser(
            name = name,
            email = email
        )
    }
}

data class GoogleTokenRequest(
    @SerializedName("id_token")
    val idToken: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)
