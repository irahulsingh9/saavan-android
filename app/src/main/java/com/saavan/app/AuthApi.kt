package com.saavan.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class ApiException(message: String, val code: Int = 0) : Exception(message)

data class AuthTokens(val accessToken: String, val refreshToken: String)

object AuthApi {

    data class OtpRequestResult(val requestId: Long, val expiresIn: Int)

    @Volatile
    private var deviceId: String = UUID.randomUUID().toString()

    fun initDeviceId(context: android.content.Context) {
        val prefs = context.applicationContext.getSharedPreferences("saavan_settings", android.content.Context.MODE_PRIVATE)
        val existing = prefs.getString("device_id", null)
        if (!existing.isNullOrBlank()) {
            deviceId = existing
            return
        }
        val created = UUID.randomUUID().toString()
        prefs.edit().putString("device_id", created).apply()
        deviceId = created
    }

    fun setDeviceId(id: String) {
        if (id.isNotBlank()) deviceId = id
    }

    fun requestOtp(phone: String): OtpRequestResult {
        val body = JSONObject().put("phone", phone)
        val json = post("/auth/otp/request", body)
        return OtpRequestResult(
            requestId = json.optLong("requestId", 0L),
            expiresIn = json.optInt("expiresIn", 0)
        )
    }

    fun verifyOtp(phone: String, otp: String, requestId: Long? = null): AuthTokens {
        val body = JSONObject().put("phone", phone).put("otp", otp)
        if (requestId != null && requestId > 0) body.put("requestId", requestId)
        return parseTokens(post("/auth/otp/verify", body))
    }

    fun refreshToken(refreshToken: String): AuthTokens {
        val body = JSONObject().put("refreshToken", refreshToken)
        return parseTokens(post("/auth/token/refresh", body))
    }

    fun logout(refreshToken: String) {
        post("/auth/logout", JSONObject().put("refreshToken", refreshToken))
    }

    /** Authenticated GET. Throws ApiException with code 401 when the access token is expired. */
    fun get(path: String, accessToken: String): JSONObject =
        request("GET", path, null, accessToken)

    /** Authenticated GET returning a JSON array. */
    fun getArray(path: String, accessToken: String): org.json.JSONArray =
        org.json.JSONArray(requestText("GET", path, null, accessToken))

    /** Authenticated POST. Throws ApiException with code 401 when the access token is expired. */
    fun post(path: String, body: JSONObject, accessToken: String): JSONObject =
        request("POST", path, body, accessToken)

    private fun post(path: String, body: JSONObject): JSONObject =
        request("POST", path, body, null)

    private fun parseTokens(json: JSONObject): AuthTokens {
        val access = json.optString("accessToken")
        val refresh = json.optString("refreshToken")
        if (access.isBlank() || refresh.isBlank()) throw ApiException("invalid token response")
        return AuthTokens(access, refresh)
    }

    private fun requestText(
        method: String,
        path: String,
        body: JSONObject?,
        accessToken: String?
    ): String {
        val base = ServerConfig.current
        if (base.isBlank()) throw ApiException("set the server link first")
        val url = URL(base.trimEnd('/') + path)
        var lastError: Exception? = null
        val maxAttempts = if (method == "GET") 4 else 1 // avoid duplicating non-idempotent writes
        for (attempt in 1..maxAttempts) {
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 12_000
                readTimeout = 20_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("X-Device-Id", deviceId)
                if (accessToken != null) {
                    setRequestProperty("Authorization", "Bearer $accessToken")
                }
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }
            }
            try {
                if (body != null) {
                    conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                if (code in 200..299) return text
                val err = if (text.isBlank()) "" else try { org.json.JSONObject(text).optString("error") } catch (_: Exception) { "" }
                val apiErr = ApiException(err.ifBlank { "Server error ($code)" }, code)
                // Retry transient cold-start/rate-limit errors for idempotent GETs only.
                if (attempt < maxAttempts && (code == 429 || code >= 500)) {
                    lastError = apiErr
                    backoff(attempt)
                    continue
                }
                throw apiErr
            } catch (e: ApiException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                if (attempt < maxAttempts) {
                    backoff(attempt)
                    continue
                }
                throw e
            } finally {
                conn.disconnect()
            }
        }
        throw (lastError ?: ApiException("request failed"))
    }

    /** Bounded exponential backoff (400ms, 800ms, 1200ms) with small jitter. */
    private fun backoff(attempt: Int) {
        val waitMs = 400L * attempt + ((System.nanoTime() and Long.MAX_VALUE) % 150L)
        try {
            Thread.sleep(waitMs)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }

    private fun request(
        method: String,
        path: String,
        body: JSONObject?,
        accessToken: String?
    ): JSONObject {
        val text = requestText(method, path, body, accessToken)
        return if (text.isBlank()) JSONObject() else JSONObject(text)
    }
}
