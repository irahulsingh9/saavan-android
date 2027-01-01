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

    /** Recently played songs (separate from search history). */
    var recentPlays: List<com.saavan.music.data.CatalogItem>
        get() = runCatching {
            val raw = prefs.getString("recent_plays", null) ?: return emptyList()
            val arr = com.google.gson.Gson().fromJson(raw, Array<com.saavan.music.data.CatalogItem>::class.java)
            arr?.toList() ?: emptyList()
        }.getOrDefault(emptyList())
        set(value) {
            runCatching {
                prefs.edit().putString("recent_plays", com.google.gson.Gson().toJson(value.take(8))).apply()
            }
        }

    fun addRecentPlay(item: com.saavan.music.data.CatalogItem) {
        if (item.id.isBlank() || item.source.isBlank()) return
        val updated = listOf(item) + recentPlays.filterNot { it.id == item.id && it.source == item.source }
        recentPlays = updated.take(8)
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
