package com.eightharsh.eightharsh.screens

import android.app.Activity
import android.app.KeyguardManager
import android.hardware.biometrics.BiometricManager.Authenticators
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

/**
 * Asks for the fingerprint (or the phone's PIN, pattern or password) before an app from a hidden group opens.
 * Uses the system prompt, so it looks like the rest of the phone; with no screen lock set there is nothing to check.
 */
@Composable
fun HiddenAppUnlock(appName: String, onResult: (Boolean) -> Unit) {
    val activity = LocalActivity.current ?: return
    val currentOnResult by rememberUpdatedState(onResult)
    val credentialLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        currentOnResult(it.resultCode == Activity.RESULT_OK)
    }

    DisposableEffect(appName) {
        val keyguard = activity.getSystemService(KeyguardManager::class.java)
        val cancel = CancellationSignal()
        val title = "Open $appName"
        val subtitle = "It's in a hidden group"
        when {
            keyguard == null || !keyguard.isDeviceSecure -> currentOnResult(true)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                val builder = BiometricPrompt.Builder(activity).setTitle(title).setSubtitle(subtitle)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    builder.setAllowedAuthenticators(Authenticators.BIOMETRIC_WEAK or Authenticators.DEVICE_CREDENTIAL)
                } else {
                    @Suppress("DEPRECATION")
                    builder.setDeviceCredentialAllowed(true)
                }
                // If the system refuses the prompt, the app simply stays closed
                runCatching {
                    builder.build().authenticate(cancel, activity.mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) = currentOnResult(true)
                        // Cancelled, too many tries or dismissed; a single wrong finger just lets the prompt try again
                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) = currentOnResult(false)
                    })
                }.onFailure { currentOnResult(false) }
            }
            else -> {
                @Suppress("DEPRECATION")
                val intent = keyguard.createConfirmDeviceCredentialIntent(title, subtitle)
                if (intent == null) currentOnResult(true) else credentialLauncher.launch(intent)
            }
        }
        onDispose { cancel.cancel() }
    }
}
