package com.saavan.app

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Holds the server address the user enters on the login screen.
 * Saavan is self-hosted: there is no fixed public server and no domain is needed.
 * For people who just want to try the app, the default link is read from the
 * GitHub repo file app-config.json. The user can change the link at any time.
 */
object ServerConfig {

    private const val PREFS_NAME = "saavan_settings"
    private const val KEY_BASE_URL = "api_base_url"
    private const val CONFIG_URL =
        "https://raw.githubusercontent.com/irahulsingh9/saavan-android/main/app-config.json"

    /** Base URL used for API calls. Build-time default until the user saves a link. */
    @Volatile
    var current: String = BuildConfig.API_BASE_URL.trimEnd('/')
        private set

    fun load(context: Context) {
        val saved = stored(context)
        if (saved != null) current = saved
    }

    /** Saved server link, or null when the user has not set one yet. */
    fun stored(context: Context): String? {
        val saved = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BASE_URL, null)
        return saved?.takeIf { it.isNotBlank() }?.trimEnd('/')
    }

    /** Saves a server link. Returns true when the address changed. */
    fun save(context: Context, url: String): Boolean {
        val clean = url.trim().trimEnd('/')
        val changed = clean != current
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BASE_URL, clean)
            .apply()
        current = clean
        return changed
    }

    /** Uses the GitHub default only when the user has not saved a link yet. */
    fun useDefault(context: Context, url: String) {
        if (stored(context) == null) current = url.trim().trimEnd('/')
    }

    /** Blocking call. Reads the default server link from the GitHub repo file app-config.json. */
    fun defaultFromGitHub(): String? {
        return try {
            val conn = (URL(CONFIG_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5_000
                readTimeout = 5_000
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (conn.responseCode != 200) return null
                val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val url = JSONObject(text).optString("serverUrl").trim().trimEnd('/')
                if (isValid(url)) url else null
            } finally {
                conn.disconnect()
            }
        } catch (_: Exception) {
            null
        }
    }

    /** Release builds talk HTTPS only. Debug builds also allow local HTTP. */
    fun isValid(url: String): Boolean {
        val clean = url.trim()
        if (BuildConfig.DEBUG) {
            return clean.startsWith("https://") || clean.startsWith("http://")
        }
        return clean.startsWith("https://") && clean.removePrefix("https://").contains(".")
    }
}
