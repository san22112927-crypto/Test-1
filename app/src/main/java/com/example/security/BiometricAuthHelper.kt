package com.example.security

import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

object BiometricAuthHelper {

  fun isAuthenticationAvailable(activity: FragmentActivity, allowDeviceCredential: Boolean): Boolean {
    val manager = BiometricManager.from(activity)
    val authenticators = allowedAuthenticators(allowDeviceCredential)
    return manager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
  }

  fun authenticate(
    activity: FragmentActivity,
    title: String,
    subtitle: String,
    allowDeviceCredential: Boolean,
    onSuccess: () -> Unit,
    onFailure: (String) -> Unit,
  ) {
    val manager = BiometricManager.from(activity)
    val authenticators = allowedAuthenticators(allowDeviceCredential)
    val status = manager.canAuthenticate(authenticators)
    if (status != BiometricManager.BIOMETRIC_SUCCESS) {
      val reason =
        when (status) {
          BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
            "No screen lock or biometric credential is enrolled on this device."
          BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
            "Biometric hardware is unavailable on this device."
          else -> "Device authentication is currently unavailable."
        }
      onFailure(reason)
      return
    }

    val executor = ContextCompat.getMainExecutor(activity)
    val prompt =
      BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
          override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            super.onAuthenticationSucceeded(result)
            onSuccess()
          }

          override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            super.onAuthenticationError(errorCode, errString)
            if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
              errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
            ) {
              onFailure(errString.toString())
            }
          }

          override fun onAuthenticationFailed() {
            super.onAuthenticationFailed()
            onFailure("Authentication did not match. Try again.")
          }
        },
      )

    val builder =
      BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setAllowedAuthenticators(authenticators)

    if (!allowDeviceCredential || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
      builder.setNegativeButtonText("Cancel")
    }

    prompt.authenticate(builder.build())
  }

  private fun allowedAuthenticators(allowDeviceCredential: Boolean): Int {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      if (allowDeviceCredential) {
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
          BiometricManager.Authenticators.BIOMETRIC_WEAK or
          BiometricManager.Authenticators.DEVICE_CREDENTIAL
      } else {
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
          BiometricManager.Authenticators.BIOMETRIC_WEAK
      }
    } else {
      @Suppress("DEPRECATION")
      if (allowDeviceCredential) {
        BiometricManager.Authenticators.BIOMETRIC_WEAK or
          BiometricManager.Authenticators.DEVICE_CREDENTIAL
      } else {
        BiometricManager.Authenticators.BIOMETRIC_WEAK
      }
    }
  }
}
