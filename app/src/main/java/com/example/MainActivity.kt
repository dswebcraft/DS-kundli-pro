package com.example

import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.DSKundliApp
import com.example.ui.theme.DSKundliTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private var biometricCancelSignal: CancellationSignal? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            var isUnlocked by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(state.appLockEnabled, state.hasAppLockPin) {
                if (!state.appLockEnabled || !state.hasAppLockPin) {
                    isUnlocked = true
                }
            }

            DSKundliTheme(themeMode = state.themeMode, largeFontMode = state.largeFontMode) {
                if (state.appLockEnabled && state.hasAppLockPin && !isUnlocked) {
                    AppLockGate(
                        biometricAvailable = state.biometricLockEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P,
                        onVerifyPin = { pin ->
                            val ok = viewModel.verifyPin(pin)
                            if (ok) isUnlocked = true
                            ok
                        },
                        onRequestBiometric = {
                            triggerBiometricUnlock(
                                onSuccess = { isUnlocked = true }
                            )
                        }
                    )
                } else {
                    DSKundliApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onPause() {
        biometricCancelSignal?.cancel()
        biometricCancelSignal = null
        super.onPause()
    }

    override fun onDestroy() {
        biometricCancelSignal?.cancel()
        biometricCancelSignal = null
        super.onDestroy()
    }

    private fun triggerBiometricUnlock(onSuccess: () -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        biometricCancelSignal?.cancel()
        val signal = CancellationSignal()
        biometricCancelSignal = signal
        runCatching {
            val prompt = BiometricPrompt.Builder(this)
                .setTitle("Unlock DS Kundli Pro")
                .setSubtitle("Verify your identity to access saved Kundlis")
                .setNegativeButton("Use PIN", mainExecutor) { _, _ -> }
                .build()
            prompt.authenticate(
                signal,
                mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        super.onAuthenticationSucceeded(result)
                        biometricCancelSignal = null
                        onSuccess()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                        super.onAuthenticationError(errorCode, errString)
                        biometricCancelSignal = null
                    }
                }
            )
        }.onFailure {
            biometricCancelSignal = null
        }
    }
}

@Composable
private fun AppLockGate(
    biometricAvailable: Boolean,
    onVerifyPin: (String) -> Boolean,
    onRequestBiometric: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Column(
                modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = "App locked",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Text(
                    "DS Kundli Pro",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Enter your 4-digit PIN to unlock saved charts and consultation notes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            pin = it
                            errorMsg = ""
                            if (it.length == 4) {
                                if (!onVerifyPin(it)) {
                                    errorMsg = "Incorrect PIN. Please try again."
                                    pin = ""
                                }
                            }
                        }
                    },
                    label = { Text("4-Digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = errorMsg.isNotBlank(),
                    supportingText = if (errorMsg.isNotBlank()) ({ Text(errorMsg) }) else null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("lock_gate_pin_input")
                )
                Button(
                    onClick = {
                        if (pin.length == 4) {
                            if (!onVerifyPin(pin)) {
                                errorMsg = "Incorrect PIN. Please try again."
                                pin = ""
                            }
                        } else {
                            errorMsg = "Please enter 4 digits."
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("lock_gate_unlock_btn")
                ) {
                    Text("Unlock")
                }
                if (biometricAvailable) {
                    OutlinedButton(
                        onClick = onRequestBiometric,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("lock_gate_biometric_btn")
                    ) {
                        Icon(Icons.Rounded.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Unlock with Biometrics")
                    }
                }
            }
        }
    }
}

