package com.khan.journalapplication.data.remote

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential


class GoogleAuthClient(
    context: Context,
    private val authApi: AuthApi,
    private val webClientId: String,
    private val sessionStore: SecureSessionStore,
    private val accessTokenStore: AccessTokenStore
) {
    private val credentialManager =
        CredentialManager.create(context)

    suspend fun signIn(activity: Activity): SignedInUser {
        val result = getGoogleCredential(activity)

        val credential = result.credential as? CustomCredential
            ?: error("Unexpected credential type")

        if (
            credential.type !=
            GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            error("The returned credential is not a Google credential")
        }

        val googleCredential =
            GoogleIdTokenCredential.createFrom(credential.data)

        val session = authApi.signInWithGoogle(
            GoogleTokenRequest(
                idToken = googleCredential.idToken
            )
        )

        saveSession(session)

        return session.toUser()
    }

    private suspend fun getGoogleCredential(
        activity: Activity
    ): GetCredentialResponse {
        val explicitSignInRequest = GetCredentialRequest.Builder()
            .addCredentialOption(
                GetSignInWithGoogleOption.Builder(
                    serverClientId = webClientId
                ).build()
            )
            .build()

        return try {
            credentialManager.getCredential(
                context = activity,
                request = explicitSignInRequest
            )
        } catch (_: NoCredentialException) {
            val accountChooserRequest = GetCredentialRequest.Builder()
                .addCredentialOption(
                    GetGoogleIdOption.Builder()
                        .setServerClientId(webClientId)
                        .setFilterByAuthorizedAccounts(false)
                        .build()
                )
                .build()

            credentialManager.getCredential(
                context = activity,
                request = accountChooserRequest
            )
        }
    }

    suspend fun restoreSession(): SignedInUser? {
        val refreshToken =
            sessionStore.readRefreshToken()
                ?: return null

        return try {
            val session = authApi.refreshSession(
                RefreshTokenRequest(refreshToken)
            )

            saveSession(session)

            session.toUser()
        } catch (error: retrofit2.HttpException) {
            if (error.code() == 401) {
                accessTokenStore.clear()
                sessionStore.clear()
                null
            } else {
                throw error
            }
        }
    }

    suspend fun signOut() {
        val refreshToken =
            sessionStore.readRefreshToken()

        try {
            if (refreshToken != null) {
                authApi.logout(
                    RefreshTokenRequest(refreshToken)
                )
            }
        } finally {
            accessTokenStore.clear()
            sessionStore.clear()

            credentialManager.clearCredentialState(
                ClearCredentialStateRequest()
            )
        }
    }

    fun currentAccessToken(): String? {
        return accessTokenStore.get()
    }

    private suspend fun saveSession(
        session: SessionResponse
    ) {
        accessTokenStore.set(session.accessToken)

        sessionStore.saveRefreshToken(
            session.refreshToken
        )
    }
}
