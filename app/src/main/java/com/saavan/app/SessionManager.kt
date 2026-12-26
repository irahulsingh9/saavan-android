package com.saavan.app

import android.content.Context
import android.util.Base64
import org.json.JSONObject

/**
 * Owns the login session. Keeps the 15-minute access token fresh and retries one time
 * after a 401. Use get() and post() for every authenticated API call.
 */
class SessionManager(context: Context) {

    private val store = SecureTokenStore(context)

    init {
        ServerConfig.load(context)
    }

    fun hasSession(): Boolean = store.refreshToken() != null

    fun save(tokens: AuthTokens) {
        store.save(tokens.accessToken, tokens.refreshToken)
    }

    /**
     * Returns a valid access token, or refreshes it first when it expires within 60 seconds.
     * Returns null when the user must log in again.
     */
    @Synchronized
    fun accessToken(): String? {
        val access = store.accessToken()
        val refresh = store.refreshToken()
        if (access == null || refresh == null) return null
        if (!expiresSoon(access)) return access

        return try {
            val fresh = AuthApi.refreshToken(refresh)
            store.save(fresh.accessToken, fresh.refreshToken)
            fresh.accessToken
        } catch (e: ApiException) {
            // Server rejected the refresh token: the session is over.
            if (e.code in 400..403) store.clear()
            null
        }
    }

    /** GET with the access token. Refreshes once and retries on 401. */
    fun get(path: String): JSONObject = authorized { token -> AuthApi.get(path, token) }

    /** GET returning a JSON array. */
    fun getArray(path: String): org.json.JSONArray =
        authorizedArray { token -> AuthApi.getArray(path, token) }

    /** POST with the access token. Refreshes once and retries on 401. */
    fun post(path: String, body: JSONObject): JSONObject =
        authorized { token -> AuthApi.post(path, body, token) }

    fun clearLocal() {
        store.clear()
    }

    @Synchronized
    fun logout() {
        val refresh = store.refreshToken()
        try {
            if (refresh != null) AuthApi.logout(refresh)
        } catch (_: Exception) {
            // Local tokens are still cleared when the server is unreachable.
        } finally {
            store.clear()
        }
    }

    private fun authorizedArray(call: (String) -> org.json.JSONArray): org.json.JSONArray {
        val token = accessToken() ?: throw ApiException("not logged in", 401)
        return try {
            call(token)
        } catch (e: ApiException) {
            if (e.code != 401) throw e
            val refresh = store.refreshToken() ?: throw e
            val fresh = AuthApi.refreshToken(refresh)
            store.save(fresh.accessToken, fresh.refreshToken)
            call(fresh.accessToken)
        }
    }

    private fun authorized(call: (String) -> JSONObject): JSONObject {
        val token = accessToken() ?: throw ApiException("not logged in", 401)
        return try {
            call(token)
        } catch (e: ApiException) {
            if (e.code != 401) throw e
            val refresh = store.refreshToken() ?: throw e
            val fresh = AuthApi.refreshToken(refresh)
            store.save(fresh.accessToken, fresh.refreshToken)
            call(fresh.accessToken)
        }
    }

    private fun expiresSoon(jwt: String): Boolean {
        val exp = jwtExpirySeconds(jwt) ?: return true
        val now = System.currentTimeMillis() / 1000
        return exp - now <= 60
    }

    private fun jwtExpirySeconds(jwt: String): Long? {
        return try {
            val parts = jwt.split(".")
            if (parts.size != 3) return null
            val payload = String(
                Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP),
                Charsets.UTF_8
            )
            val exp = JSONObject(payload).optLong("exp", 0L)
            if (exp > 0) exp else null
        } catch (_: Exception) {
            null
        }
    }
}
