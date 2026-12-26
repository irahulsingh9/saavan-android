package com.saavan.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ApiException(message: String) : Exception(message)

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

    private fun parseTokens(json: JSONObject): AuthTokens {
        val access = json.optString("accessToken")
        val refresh = json.optString("refreshToken")
        if (access.isBlank() || refresh.isBlank()) throw ApiException("invalid token response")
        return AuthTokens(access, refresh)
    }

    private fun post(path: String, body: JSONObject): JSONObject {
        val url = URL(BuildConfig.API_BASE_URL.trimEnd('/') + path)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 10_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }
        try {
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            val json = if (text.isBlank()) JSONObject() else JSONObject(text)
            if (code !in 200..299) {
                throw ApiException(json.optString("error", "Server error ($code)"))
            }
            return json
        } finally {
            conn.disconnect()
        }
    }
}
