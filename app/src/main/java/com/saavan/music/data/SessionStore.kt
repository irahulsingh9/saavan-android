package com.saavan.music.data

import android.content.Context
import android.content.SharedPreferences

/** Small persisted session + onboarding state. */
object SessionStore {
    private const val FILE = "saavan_session"
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    }

    var accessToken: String?
        get() = prefs.getString("access_token", null)
        set(value) = prefs.edit().putString("access_token", value).apply()

    var refreshToken: String?
        get() = prefs.getString("refresh_token", null)
        set(value) = prefs.edit().putString("refresh_token", value).apply()

    var phone: String?
        get() = prefs.getString("phone", null)
        set(value) = prefs.edit().putString("phone", value).apply()

    var name: String?
        get() = prefs.getString("name", null)
        set(value) = prefs.edit().putString("name", value).apply()

    var email: String?
        get() = prefs.getString("email", null)
        set(value) = prefs.edit().putString("email", value).apply()

    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(value) = prefs.edit().putBoolean("onboarded", value).apply()

    var language: String
        get() = prefs.getString("language", "English") ?: "English"
        set(value) = prefs.edit().putString("language", value).apply()

    var privacyAccepted: Boolean
        get() = prefs.getBoolean("privacy_accepted", false)
        set(value) = prefs.edit().putBoolean("privacy_accepted", value).apply()

    var vibration3d: Boolean
        get() = prefs.getBoolean("vibration_3d", true)
        set(value) = prefs.edit().putBoolean("vibration_3d", value).apply()

    var equalizerAnimated: Boolean
        get() = prefs.getBoolean("equalizer_animated", true)
        set(value) = prefs.edit().putBoolean("equalizer_animated", value).apply()

    var updateDismissedCode: Int
        get() = prefs.getInt("update_dismissed_code", 0)
        set(value) = prefs.edit().putInt("update_dismissed_code", value).apply()

    var recentSearches: List<String>
        get() = prefs.getString("recent_searches", "")!!.split("\n").filter { it.isNotBlank() }
        set(value) {
            val clean = (value.distinct().take(8)).joinToString("\n")
            prefs.edit().putString("recent_searches", clean).apply()
        }

    fun addRecentSearch(q: String) {
        if (q.isBlank()) return
        recentSearches = listOf(q.trim()) + recentSearches.filterNot { it.equals(q.trim(), true) }
    }

    fun saveTokens(tokens: TokenResponse, phoneNumber: String?) {
        accessToken = tokens.accessToken
        refreshToken = tokens.refreshToken
        if (phoneNumber != null) phone = phoneNumber
    }

    fun clear() {
        prefs.edit().remove("access_token").remove("refresh_token").remove("phone").remove("name").remove("email").apply()
    }

    fun isLoggedIn(): Boolean = !accessToken.isNullOrBlank()
}
