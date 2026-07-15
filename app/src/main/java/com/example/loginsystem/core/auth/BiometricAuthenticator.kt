package com.example.loginsystem.core.auth

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/** High-level availability of biometric hardware on this device. */
enum class BiometricAvailability {
    Available,
    NoHardware,
    Unavailable,
    NoneEnrolled,
}

/** Outcome of a biometric prompt. */
sealed interface BiometricResult {
    data object Success : BiometricResult
    data object Cancelled : BiometricResult
    data class Failed(val message: String) : BiometricResult
    data class HardwareUnavailable(val message: String) : BiometricResult
}

/**
 * Thin wrapper over [BiometricPrompt] / [BiometricManager] exposing a
 * callback-based prompt and a capability check. Requires a [FragmentActivity]
 * host (ComponentActivity in Compose extends FragmentActivity here).
 */
object BiometricAuthenticator {

    fun availability(context: Context): BiometricAvailability =
        when (BiometricManager.from(context).canAuthenticate(BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE,
            -> BiometricAvailability.NoHardware
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NoneEnrolled
            else -> BiometricAvailability.Unavailable
        }

    fun isAvailable(context: Context): Boolean =
        availability(context) == BiometricAvailability.Available

    fun prompt(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        negativeButtonText: String,
        onResult: (BiometricResult) -> Unit,
    ) {
        if (!isAvailable(activity)) {
            onResult(BiometricResult.HardwareUnavailable("Biometrics not available"))
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onResult(BiometricResult.Success)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    val cancelCodes = setOf(
                        BiometricPrompt.ERROR_USER_CANCELED,
                        BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                        BiometricPrompt.ERROR_CANCELED,
                    )
                    if (errorCode in cancelCodes) {
                        onResult(BiometricResult.Cancelled)
                    } else {
                        onResult(BiometricResult.Failed(errString.toString()))
                    }
                }

                override fun onAuthenticationFailed() {
                    // A single non-matching attempt — the prompt stays open, so no terminal callback.
                }
            },
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeButtonText)
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(info)
    }
}
