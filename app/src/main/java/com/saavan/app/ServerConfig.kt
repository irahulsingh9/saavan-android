package com.saavan.app

import android.content.Context

/**
 * Holds the server address the user enters on the login screen.
 * Saavan is self-hosted: there is no fixed public server and no domain is needed.
 * The user runs the server and enters its link (for example a free Cloudflare quick tunnel URL).
 */
object ServerConfig {

    private const val PREFS_NAME = "saavan_settings"
    private const val KEY_BASE_URL = "api_base_url"

    /** Base URL used for API calls. Empty until the user saves a server link. */
    @Volatile
    var current: String = if (BuildConfig.DEBUG) BuildConfig.API_BASE_URL.trimEnd('/') else ""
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

    /** Release builds talk HTTPS only. Debug builds also allow local HTTP. */
    fun isValid(url: String): Boolean {
        val clean = url.trim()
        if (BuildConfig.DEBUG) {
            return clean.startsWith("https://") || clean.startsWith("http://")
        }
        return clean.startsWith("https://") && clean.removePrefix("https://").contains(".")
    }
}
