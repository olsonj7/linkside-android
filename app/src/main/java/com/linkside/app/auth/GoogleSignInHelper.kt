package com.linkside.app.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.linkside.app.BuildConfig
import com.linkside.app.data.api.ApiException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GoogleSignInHelper {
    /**
     * Explicit "Continue with Google" button flow.
     * Uses [GetSignInWithGoogleOption] (full account picker), not One Tap —
     * One Tap often returns "No credentials available" for first-time sign-in.
     *
     * Requires an Android OAuth client in the same Google Cloud project as
     * [BuildConfig.GOOGLE_WEB_CLIENT_ID], with package `com.linkside.app` and the
     * Play App Signing SHA-1 (Play Console → Setup → App signing).
     */
    suspend fun signIn(context: Context): Result<String> = withContext(Dispatchers.Main) {
        try {
            val credentialManager = CredentialManager.create(context)
            val signInOption = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                Result.success(googleCredential.idToken)
            } else {
                Result.failure(ApiException("Unexpected Google credential type"))
            }
        } catch (e: GetCredentialCancellationException) {
            // Play Services also reports OAuth/SHA-1 misconfiguration (e.g. "[16] Account reauth
            // failed") as a cancellation after an account is picked.
            val message = e.message.orEmpty()
            if (message.isBlank() || message.contains("cancelled by the user", ignoreCase = true)) {
                Result.failure(e)
            } else {
                Result.failure(ApiException("Google sign-in failed: $message"))
            }
        } catch (e: NoCredentialException) {
            Result.failure(
                ApiException(
                    "Google sign-in isn’t available on this build. In Google Cloud (project for " +
                        "client ${BuildConfig.GOOGLE_WEB_CLIENT_ID.substringBefore('.')}), add an " +
                        "Android OAuth client for package com.linkside.app with the Play App " +
                        "Signing SHA-1 from Play Console → Setup → App signing.",
                ),
            )
        } catch (e: Exception) {
            val detail = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
            Result.failure(ApiException("Google sign-in failed: $detail"))
        }
    }
}
