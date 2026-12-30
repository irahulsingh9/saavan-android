package com.saavan.app

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Stores access and refresh tokens encrypted with an AES-256-GCM key that never leaves
 * the Android Keystore. The app never keeps tokens in plain SharedPreferences or logs.
 */
class SecureTokenStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        // Remove tokens encrypted with a superseded key (v1 / unversioned) so rotation
        // never leaves stale ciphertext behind; the user simply signs in again.
        val stale = listOf(KEY_ACCESS, KEY_REFRESH).any { key ->
            prefs.getString(key, null)?.let { !it.startsWith("$KEY_VERSION:") } ?: false
        }
        if (stale) clear()
    }

    fun save(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(KEY_ACCESS, encrypt(accessToken))
            .putString(KEY_REFRESH, encrypt(refreshToken))
            .apply()
    }

    fun accessToken(): String? = read(KEY_ACCESS)

    fun refreshToken(): String? = read(KEY_REFRESH)

    fun clear() {
        prefs.edit().clear().apply()
    }

    private fun read(key: String): String? {
        val stored = prefs.getString(key, null) ?: return null
        return try {
            decrypt(stored)
        } catch (e: Exception) {
            null
        }
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val encrypted = Base64.encodeToString(cipher.doFinal(plain.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
        return "$KEY_VERSION:$iv:$encrypted"
    }

    private fun decrypt(stored: String): String {
        val parts = stored.split(":")
        if (parts.size != 3 || parts[0] != KEY_VERSION) throw IllegalArgumentException("bad stored token")
        val iv = Base64.decode(parts[1], Base64.NO_WRAP)
        val encrypted = Base64.decode(parts[2], Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }

    companion object {
        private const val PREFS_NAME = "saavan_secure"
        private const val KEY_ACCESS = "access"
        private const val KEY_REFRESH = "refresh"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        // To rotate keys, bump both KEY_VERSION and KEY_ALIAS; old tokens are discarded on next launch.
        private const val KEY_VERSION = "v2"
        private const val KEY_ALIAS = "saavan_token_key_v2"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
