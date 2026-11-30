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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khan.journalapplication.R
import com.khan.journalapplication.pin.PinStore
import com.khan.journalapplication.pin.PinVerificationResult

private enum class PinAction {
    Change,
    Remove
}

@Composable
fun PinSettingsComponent(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pinIsSet by remember { mutableStateOf(PinStore.isPinSet(context)) }
    var showSetDialog by remember { mutableStateOf(false) }
    var showManageDialog by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<PinAction?>(null) }

    val iconBackground = colorResource(R.color.app_surface)
    val iconColor = colorResource(R.color.app_accent)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (pinIsSet) {
                    showManageDialog = true
                } else {
                    showSetDialog = true
                }
            }
            .padding(horizontal = 24.dp, vertical = 8.dp),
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
                painter = painterResource(R.drawable.ic_pin),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "PIN Lock",
                color = Color.Black,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (pinIsSet) {
                    "Tap to change or remove PIN"
                } else {
                    "Tap to secure your journal"
                },
                color = Color.Black,
                fontSize = 14.sp
            )
        }
    }

    if (showSetDialog) {
        SetPinDialog(
            onDismiss = { showSetDialog = false },
            onSave = { newPin ->
                PinStore.savePin(context, newPin)
                pinIsSet = true
                showSetDialog = false
            }
        )
    }

    if (showManageDialog) {
        ManagePinDialog(
            onDismiss = { showManageDialog = false },
            onChangePin = {
                showManageDialog = false
                pendingAction = PinAction.Change
            },
            onRemovePin = {
                showManageDialog = false
                pendingAction = PinAction.Remove
            }
        )
    }

    pendingAction?.let { action ->
        VerifyPinDialog(
            title = when (action) {
                PinAction.Change -> "Verify current PIN"
                PinAction.Remove -> "Remove PIN"
            },
            confirmButtonText = "Continue",
            onDismiss = { pendingAction = null },
            onVerified = {
                pendingAction = null

                when (action) {
                    PinAction.Change -> showSetDialog = true
                    PinAction.Remove -> {
                        PinStore.removePin(context)
                        pinIsSet = false
                    }
                }
            }
        )
    }
}

@Composable
private fun ManagePinDialog(
    onDismiss: () -> Unit,
    onChangePin: () -> Unit,
    onRemovePin: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PIN Lock") },
        text = { Text("Change your current PIN or remove PIN protection.") },
        confirmButton = {
            TextButton(onClick = onChangePin) {
                Text("Change PIN")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onRemovePin) {
                    Text(
                        text = "Remove PIN",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
private fun SetPinDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmedPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set app PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PinField(
                    value = pin,
                    label = "New PIN",
                    onValueChange = {
                        pin = it
                        errorMessage = null
                    }
                )

                PinField(
                    value = confirmedPin,
                    label = "Confirm PIN",
                    onValueChange = {
                        confirmedPin = it
                        errorMessage = null
                    }
                )

                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    errorMessage = when {
                        !PinStore.isValidPin(pin) ->
                            "PIN must contain exactly 6 digits."

                        pin != confirmedPin ->
                            "PINs do not match."

                        else -> {
                            onSave(pin)
                            null
                        }
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun VerifyPinDialog(
    title: String,
    confirmButtonText: String,
    onDismiss: () -> Unit,
    onVerified: () -> Unit
) {
    val context = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                PinField(
                    value = pin,
                    label = "Current PIN",
                    onValueChange = {
                        pin = it
                        errorMessage = null
                    }
                )

                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when (val result = PinStore.verifyPin(context, pin)) {
                        PinVerificationResult.Success -> onVerified()
                        PinVerificationResult.Incorrect -> {
                            pin = ""
                            errorMessage = "Incorrect PIN"
                        }

                        is PinVerificationResult.Locked -> {
                            pin = ""
                            val seconds =
                                (result.remainingMillis + 999L) / 1_000L
                            errorMessage =
                                "Too many attempts. Try again in ${seconds}s."
                        }
                    }
                },
                enabled = PinStore.isValidUnlockPin(pin)
            ) {
                Text(confirmButtonText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun PinField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { updatedValue ->
            if (updatedValue.length <= 6 && updatedValue.all(Char::isDigit)) {
                onValueChange(updatedValue)
            }
        },
        label = { Text(label) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.NumberPassword
        ),
        modifier = Modifier.width(280.dp)
    )
}
