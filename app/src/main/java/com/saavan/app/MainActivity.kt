package com.saavan.app

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var phoneInput: EditText
    private lateinit var requestOtpButton: Button
    private lateinit var otpInput: EditText
    private lateinit var verifyOtpButton: Button
    private lateinit var logoutButton: Button
    private lateinit var statusText: TextView
    private lateinit var session: SessionManager

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        session = SessionManager(this)
        phoneInput = findViewById(R.id.phoneInput)
        requestOtpButton = findViewById(R.id.requestOtpButton)
        otpInput = findViewById(R.id.otpInput)
        verifyOtpButton = findViewById(R.id.verifyOtpButton)
        logoutButton = findViewById(R.id.logoutButton)
        statusText = findViewById(R.id.statusText)

        requestOtpButton.setOnClickListener { requestOtp() }
        verifyOtpButton.setOnClickListener { verifyOtp() }
        logoutButton.setOnClickListener { logout() }

        if (session.hasSession()) {
            logoutButton.isEnabled = true
            showStatus(getString(R.string.session_active))
            // Refresh an expired access token in the background so the next screen works at once.
            Thread {
                val token = try {
                    session.accessToken()
                } catch (_: Exception) {
                    null
                }
                runOnUi {
                    if (token == null && !session.hasSession()) {
                        logoutButton.isEnabled = false
                        showStatus(getString(R.string.logged_out))
                    }
                }
            }.start()
        }
    }

    private fun requestOtp() {
        val phone = phoneInput.text.toString().trim()
        if (!PHONE_PATTERN.matches(phone)) {
            showStatus(getString(R.string.error_phone))
            return
        }
        setBusy(true, getString(R.string.requesting_otp))
        Thread {
            try {
                AuthApi.requestOtp(phone)
                runOnUi {
                    setBusy(false, getString(R.string.otp_sent))
                    otpInput.requestFocus()
                }
            } catch (e: Exception) {
                runOnUi { setBusy(false, getString(R.string.error_prefix, e.message ?: "request failed")) }
            }
        }.start()
    }

    private fun verifyOtp() {
        val phone = phoneInput.text.toString().trim()
        val otp = otpInput.text.toString().trim()
        if (!PHONE_PATTERN.matches(phone)) {
            showStatus(getString(R.string.error_phone))
            return
        }
        if (!OTP_PATTERN.matches(otp)) {
            showStatus(getString(R.string.error_otp))
            return
        }
        setBusy(true, getString(R.string.verifying))
        Thread {
            try {
                val tokens = AuthApi.verifyOtp(phone, otp)
                session.save(tokens)
                runOnUi {
                    setBusy(false, getString(R.string.logged_in_secure))
                    logoutButton.isEnabled = true
                    otpInput.text.clear()
                    hideKeyboard()
                }
            } catch (e: Exception) {
                runOnUi { setBusy(false, getString(R.string.error_prefix, e.message ?: "verify failed")) }
            }
        }.start()
    }

    private fun logout() {
        setBusy(true, getString(R.string.logging_out))
        Thread {
            session.logout()
            runOnUi {
                setBusy(false, getString(R.string.logged_out))
                logoutButton.isEnabled = false
            }
        }.start()
    }

    private fun setBusy(busy: Boolean, message: String) {
        showStatus(message)
        requestOtpButton.isEnabled = !busy
        verifyOtpButton.isEnabled = !busy
        if (busy) logoutButton.isEnabled = false
    }

    private fun showStatus(message: String) {
        statusText.text = message
    }

    private fun runOnUi(block: () -> Unit) {
        mainHandler.post(block)
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(otpInput.windowToken, 0)
    }

    companion object {
        private val PHONE_PATTERN = Regex("^\\+?[0-9]{7,15}$")
        private val OTP_PATTERN = Regex("^[0-9]{6}$")
    }
}
