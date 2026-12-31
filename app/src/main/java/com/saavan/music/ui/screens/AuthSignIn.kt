package com.saavan.music.ui.screens

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import java.security.MessageDigest
import java.util.UUID

/** Result of a successful Google sign-in: the OIDC id token plus the account email. */
data class GoogleSignInResult(val idToken: String, val email: String?)

/**
 * Google Sign-In using the Credential Manager API (Google Identity Services).
 * This replaces the deprecated com.google.android.gms.auth.api.signin.* flow.
 *
 * Must be called from a coroutine on the main dispatcher; Credential Manager shows
 * the account picker UI itself and returns the chosen Google ID token credential.
 */
suspend fun signInWithGoogle(context: Context, serverClientId: String): GoogleSignInResult {
    val credentialManager = CredentialManager.create(context)

    // Nonce is recommended by Google to protect against replay attacks.
    val rawNonce = UUID.randomUUID().toString()
    val hashedNonce = MessageDigest.getInstance("SHA-256")
        .digest(rawNonce.toByteArray())
        .joinToString("") { "%02x".format(it) }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(serverClientId)
        .setNonce(hashedNonce)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    val result = credentialManager.getCredential(context = context, request = request)
    val credential = result.credential
    if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data)
        return GoogleSignInResult(googleIdToken.idToken, googleIdToken.id)
    }
    throw IllegalStateException("Unsupported credential type: ${credential.type}")
}

/**
 * Shared Facebook callback manager. The Facebook SDK delivers its login result through
 * Activity.onActivityResult, so MainActivity forwards results into this instance.
 */
object FacebookAuth {
    val callbackManager: CallbackManager = CallbackManager.Factory.create()
}

/**
 * Registers a Facebook login result handler and returns the shared CallbackManager.
 * Usage: call this composable in LoginScreen/SignUpScreen and launch the login from a button.
 */
@Composable
fun rememberFacebookLoginCallback(
    onResult: (String?, String?) -> Unit, // (accessToken, error)
): CallbackManager {
    val callbackManager = remember { FacebookAuth.callbackManager }
    LoginManager.getInstance().registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
        override fun onSuccess(result: LoginResult) {
            onResult(result.accessToken.token, null)
        }

        override fun onCancel() {
            onResult(null, "Cancelled")
        }

        override fun onError(error: FacebookException) {
            onResult(null, error.message)
        }
    })
    return callbackManager
}
