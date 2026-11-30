package com.khan.journalapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.khan.journalapplication.pin.PinStore
import com.khan.journalapplication.pin.PinVerificationResult

@Composable
fun PinGate(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var unlocked by remember {
        mutableStateOf(!PinStore.isPinSet(context))
    }

    var pin by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && PinStore.isPinSet(context)) {
                unlocked = false
                pin = ""
                errorMessage = null
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (unlocked || !PinStore.isPinSet(context)) {
        content()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Enter your PIN",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = pin,
            onValueChange = { value ->
                if (value.length <= 6 && value.all(Char::isDigit)) {
                    pin = value
                    errorMessage = null
                }
            },
            label = {
                Text("PIN")
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword
            ),
            isError = errorMessage != null,
            supportingText = {
                errorMessage?.let {
                    Text(it)
                }
            },
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Button(
            onClick = {
                when (val result = PinStore.verifyPin(context, pin)) {
                    PinVerificationResult.Success -> {
                        pin = ""
                        errorMessage = null
                        unlocked = true
                    }

                    PinVerificationResult.Incorrect -> {
                        pin = ""
                        errorMessage = "Incorrect PIN"
                    }

                    is PinVerificationResult.Locked -> {
                        pin = ""
                        val seconds = (result.remainingMillis + 999L) / 1_000L
                        errorMessage = "Too many attempts. Try again in ${seconds}s."
                    }
                }
            },
            enabled = PinStore.isValidUnlockPin(pin)
        ) {
            Text("Unlock")
        }
    }
}
