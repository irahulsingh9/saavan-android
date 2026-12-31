package com.saavan.music

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.saavan.music.LocaleHelper
import com.saavan.music.data.OfflineManager
import com.saavan.music.data.SessionStore
import com.saavan.music.player.PlayerManager
import com.saavan.music.ui.AppNav
import com.saavan.music.ui.screens.FacebookAuth
import com.saavan.music.ui.theme.SaavanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SessionStore.init(this)
        OfflineManager.init(this)
        LocaleHelper.applyLocale(this, SessionStore.language)
        PlayerManager.init(this)
        setContent {
            SaavanTheme {
                AppNav()
            }
        }
    }

    @Deprecated("Facebook SDK still delivers its login result through onActivityResult")
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        FacebookAuth.callbackManager.onActivityResult(requestCode, resultCode, data)
    }
}
