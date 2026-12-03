package com.khan.journalapplication.presentation.ProfileScreen

import android.app.Activity
import android.util.Log
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khan.journalapplication.data.remote.GoogleAuthClient
import com.khan.journalapplication.data.remote.SignedInUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

data class ProfileUiState(
    val user: SignedInUser? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val googleAuthClient: GoogleAuthClient
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    private var restoreAttempted = false

    fun restoreSession() {
        if (restoreAttempted) return
        restoreAttempted = true

        viewModelScope.launch {
            try {
                val restoredUser =
                    googleAuthClient.restoreSession()

                if (restoredUser != null) {
                    _uiState.update {
                        it.copy(user = restoredUser)
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // Keep the encrypted refresh token when the server
                // is temporarily unreachable.
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    fun signIn(activity: Activity) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val user = googleAuthClient.signIn(activity)

                _uiState.update {
                    it.copy(user = user)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e(TAG, "Google sign-in failed", error)
                _uiState.update {
                    it.copy(
                        errorMessage = signInErrorMessage(error)
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    fun signOut() {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                googleAuthClient.signOut()

                _uiState.update {
                    it.copy(user = null)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Sign-out failed. Please try again."
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    private fun signInErrorMessage(error: Exception): String {
        return when (error) {
            is GetCredentialCancellationException -> {
                if (error.message?.contains("Account reauth failed") == true) {
                    "Your Google account needs verification. Sign in to it again in phone settings."
                } else {
                    "Google sign-in was cancelled."
                }
            }

            is NoCredentialException ->
                "No available Google account was found on this device."

            is GetCredentialException ->
                "Google Credential Manager failed (${error.type})."

            is HttpException -> when (error.code()) {
                401 -> "Google rejected this app's OAuth configuration."
                500 -> "The sign-in server is not configured correctly."
                else -> "The sign-in server returned error ${error.code()}."
            }

            is IOException ->
                "Unable to reach the sign-in server. Check your connection."

            else -> "Google sign-in failed. Please try again."
        }
    }

    private companion object {
        const val TAG = "ProfileViewModel"
    }
}
