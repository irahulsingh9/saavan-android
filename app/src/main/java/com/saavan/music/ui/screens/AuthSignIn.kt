package com.saavan.music.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.saavan.music.R

/**
 * Google Sign-In helper. Returns a GoogleSignInClient configured with the web client ID.
 * The actual sign-in is launched via ActivityResultLauncher<Intent>.
 */
fun createGoogleSignInClient(context: Context): GoogleSignInClient {
    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestEmail()
        .requestIdToken(context.getString(R.string.google_web_client_id))
        .build()
    return GoogleSignIn.getClient(context, gso)
}

/**
 * Facebook Sign-In helper. Returns a CallbackManager for handling login results.
 */
fun createFacebookCallbackManager(): CallbackManager = CallbackManager.Factory.create()

/**
 * Composable that provides Google Sign-In launcher and Facebook login callback.
 * Usage: call this composable in LoginScreen/SignUpScreen and pass the onResult callbacks.
 */
@Composable
fun rememberGoogleSignInLauncher(
    onResult: (GoogleSignInAccount?) -> Unit,
): androidx.activity.result.ActivityResultLauncher<Intent> {
    val context = LocalContext.current
    val client = remember { createGoogleSignInClient(context) }
    return rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                onResult(account)
            } catch (e: ApiException) {
                onResult(null)
            }
        } else {
            onResult(null)
        }
    }
}

@Composable
fun rememberFacebookLoginCallback(
    onResult: (String?, String?) -> Unit, // (accessToken, error)
): CallbackManager {
    val callbackManager = remember { createFacebookCallbackManager() }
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
