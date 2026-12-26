package com.saavan.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ApiException(message: String, val code: Int = 0) : Exception(message)

data class AuthTokens(val accessToken: String, val refreshToken: String)

object AuthApi {

    data class OtpRequestResult(val requestId: Long, val expiresIn: Int)

    fun requestOtp(phone: String): OtpRequestResult {
        val body = JSONObject().put("phone", phone)
        val json = post("/auth/otp/request", body)
        return OtpRequestResult(
            requestId = json.optLong("requestId", 0L),
            expiresIn = json.optInt("expiresIn", 0)
        )
    }

    fun verifyOtp(phone: String, otp: String): AuthTokens {
        val body = JSONObject().put("phone", phone).put("otp", otp)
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
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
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
            if (code !in 200..299) {
                val err = if (text.isBlank()) "" else try { org.json.JSONObject(text).optString("error") } catch (_: Exception) { "" }
                throw ApiException(err.ifBlank { "Server error ($code)" }, code)
            }
            return text
        } finally {
            conn.disconnect()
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
