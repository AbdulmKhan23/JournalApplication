package com.khan.journalapplication.presentation.ProfileScreen

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.khan.journalapplication.presentation.components.OfflineModeComponent
import com.khan.journalapplication.presentation.components.PinSettingsComponent
import com.khan.journalapplication.presentation.components.ReminderComponent
import com.khan.journalapplication.presentation.components.SyncComponent
import com.khan.journalapplication.presentation.components.UserCard

@Composable
fun ProfileScreen(
    isOnline: Boolean,
    isSyncing: Boolean,
    lastSyncTime: Long?,
    onSync: () -> Unit,
    offlineModeEnabled: Boolean,
    onOfflineModeChange: (Boolean) -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context.findActivity()

    LaunchedEffect(Unit) {
        viewModel.restoreSession()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Pinned at the top and never scrolls.
        UserCard(
            user = state.user,
            isLoading = state.isLoading,
            onSignIn = {
                activity?.let(viewModel::signIn)
            },
            onSignOut = viewModel::signOut
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Everything inside this LazyColumn scrolls below the UserCard.
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            item {
                PinSettingsComponent(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                SyncComponent(
                    isOnline = isOnline,
                    isSyncing = isSyncing,
                    isOfflineMode = offlineModeEnabled,
                    lastSyncTime = lastSyncTime,
                    onSync = onSync,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            state.errorMessage?.let { message ->
                item {
                    Text(
                        text = message,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }

            item {
                ReminderComponent(
                    context = context,
                    modifier = Modifier.fillMaxWidth(),
                    onError = { message ->
                        Toast.makeText(
                            context,
                            message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }

            item {
                OfflineModeComponent(
                    enabled = offlineModeEnabled,
                    onEnabledChange = onOfflineModeChange,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp),
                    thickness = 1.dp,
                    color = Color.Black)
            }
            }



    }
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
