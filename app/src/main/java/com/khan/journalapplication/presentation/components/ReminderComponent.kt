package com.khan.journalapplication.presentation.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.khan.journalapplication.R
import com.khan.journalapplication.notification.ReminderPreferences
import com.khan.journalapplication.notification.ReminderScheduler
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderComponent(
    context: Context,
    modifier: Modifier = Modifier,
    onError: (String) -> Unit = {}
) {
    var showTimePicker by remember {
        mutableStateOf(false)
    }

    var reminderEnabled by remember {
        mutableStateOf(ReminderPreferences.isEnabled(context))
    }

    var selectedHour by remember {
        mutableStateOf(ReminderPreferences.getHour(context))
    }

    var selectedMinute by remember {
        mutableStateOf(ReminderPreferences.getMinute(context))
    }

    var pendingTime by remember {
        mutableStateOf<Pair<Int, Int>?>(null)
    }

    fun saveReminder(hour: Int, minute: Int) {
        selectedHour = hour
        selectedMinute = minute
        reminderEnabled = true

        ReminderScheduler.schedule(
            context = context,
            hour = hour,
            minute = minute
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val time = pendingTime
        pendingTime = null

        if (granted && time != null) {
            saveReminder(
                hour = time.first,
                minute = time.second
            )
        } else if (!granted) {
            onError("Notification permission is required for reminders.")
        }
    }

    val iconBackground = colorResource(R.color.app_surface)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                showTimePicker = true
            }
            .padding(
                horizontal = 24.dp,
                vertical = 8.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = iconBackground,
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_reminder),
                contentDescription = "Reminder",
                tint = Color.Unspecified,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Reminder",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            if (reminderEnabled) {
                Text(
                    text = formatReminderTime(
                        selectedHour,
                        selectedMinute
                    ),
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }
        }

        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = "Choose reminder time",
            tint = Color.Black,
            modifier = Modifier.size(36.dp)
        )
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            is24Hour = DateFormat.is24HourFormat(context)
        )

        AlertDialog(
            onDismissRequest = {
                showTimePicker = false
            },
            title = {
                Text("Enter time")
            },
            text = {
                TimeInput(
                    state = timePickerState
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val hour = timePickerState.hour
                        val minute = timePickerState.minute

                        showTimePicker = false

                        val hasPermission =
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED

                        if (hasPermission) {
                            saveReminder(hour, minute)
                        } else {
                            pendingTime = hour to minute
                            permissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        }
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                Row {
                    if (reminderEnabled) {
                        TextButton(
                            onClick = {
                                ReminderScheduler.cancel(context)
                                reminderEnabled = false
                                showTimePicker = false
                            }
                        ) {
                            Text("Turn off")
                        }
                    }

                    TextButton(
                        onClick = {
                            showTimePicker = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            }
        )
    }
}

private fun formatReminderTime(
    hour: Int,
    minute: Int
): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
    }

    return SimpleDateFormat(
        "hh:mm a",
        Locale.getDefault()
    ).format(calendar.time)
}

