package com.saavan.music

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {
    private val codeMap = mapOf(
        "English" to "en",
        "Hindi" to "hi",
        "Spanish" to "es",
        "French" to "fr",
        "German" to "de",
        "Arabic" to "ar",
        "Bengali" to "bn",
        "Tamil" to "ta",
        "Telugu" to "te",
        "Marathi" to "mr",
        "Gujarati" to "gu",
        "Punjabi" to "pa",
        "Urdu" to "ur",
        "Japanese" to "ja",
        "Korean" to "ko",
        "Chinese (Simplified)" to "zh",
        "Chinese (Traditional)" to "zh",
        "Russian" to "ru",
        "Portuguese" to "pt",
        "Italian" to "it",
        "Turkish" to "tr",
        "Indonesian" to "id",
        "Vietnamese" to "vi",
        "Thai" to "th",
        "Dutch" to "nl",
        "Polish" to "pl",
        "Malay" to "ms",
        "Filipino" to "tl",
    )

    fun codeFor(languageName: String): String = codeMap[languageName] ?: "en"

    fun applyLocale(context: Context, languageName: String) {
        val code = codeFor(languageName)
        val locale = Locale(code)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }

    fun applyAndRecreate(activity: Activity, languageName: String) {
        com.saavan.music.data.SessionStore.language = languageName
        applyLocale(activity, languageName)
        activity.recreate()
    }
}