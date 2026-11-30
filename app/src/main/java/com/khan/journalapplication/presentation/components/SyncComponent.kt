package com.khan.journalapplication.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khan.journalapplication.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds



@Composable
fun SyncComponent(
    isOnline: Boolean,
    isSyncing: Boolean,
    lastSyncTime: Long?,
    isOfflineMode: Boolean,
    onSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(lastSyncTime) {
        while (lastSyncTime != null) {
            currentTime = System.currentTimeMillis()

            val elapsed = (currentTime - lastSyncTime).coerceAtLeast(0L)
            val nextMinuteUpdate = if (elapsed < 60_000L) {
                60_000L - elapsed
            } else {
                60_000L - (elapsed % 60_000L)
            }

            delay(nextMinuteUpdate.coerceAtLeast(1_000L).milliseconds)
        }
    }

    val SyncIconBackground = colorResource(R.color.app_surface)
    val SyncIconColor = colorResource(R.color.app_accent)

    val status = when {
        isOfflineMode ->
            "Unavailable while Offline Mode is on"

        isSyncing ->
            "Syncing draft entries..."

        !isOnline ->
            "Offline - drafts remain saved"

        lastSyncTime != null ->
            syncTimeText(lastSyncTime, currentTime)

        else ->
            "Tap to sync draft entries"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                enabled = !isSyncing && !isOfflineMode,
                onClick = onSync
            )
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = SyncIconBackground,
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSyncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(30.dp),
                    color = SyncIconColor,
                    strokeWidth = 3.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = null,
                    tint = SyncIconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Sync",
                color = Color.Black,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = status,
                color = Color.Black,
                fontSize = 14.sp
            )
        }
    }
}

private fun syncTimeText(
    timestamp: Long,
    currentTime: Long
): String {
    val elapsedSeconds = ((currentTime - timestamp).coerceAtLeast(0L)) / 1_000
    val elapsedMinutes = elapsedSeconds / 60

    return when {
        elapsedSeconds < 60 -> "Synced few seconds ago"
        elapsedMinutes < 5 -> "Synced $elapsedMinutes min ago"
        elapsedMinutes == 5L -> "Synced 5 min ago"
        else -> "Synced 5+ min ago"
    }
}
