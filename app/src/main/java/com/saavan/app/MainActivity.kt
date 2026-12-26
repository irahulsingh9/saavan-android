package com.saavan.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var serverUrlInput: EditText
    private lateinit var aboutButton: Button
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
        serverUrlInput = findViewById(R.id.serverUrlInput)
        phoneInput = findViewById(R.id.phoneInput)
        val savedUrl = ServerConfig.stored(this)
        if (savedUrl != null) {
            serverUrlInput.setText(savedUrl)
        } else {
            if (ServerConfig.current.isNotBlank()) serverUrlInput.setText(ServerConfig.current)
            if (!BuildConfig.DEBUG) loadDefaultServerLink()
        }
        requestOtpButton = findViewById(R.id.requestOtpButton)
        otpInput = findViewById(R.id.otpInput)
        verifyOtpButton = findViewById(R.id.verifyOtpButton)
        logoutButton = findViewById(R.id.logoutButton)
        aboutButton = findViewById(R.id.aboutButton)
        statusText = findViewById(R.id.statusText)

        requestOtpButton.setOnClickListener { requestOtp() }
        verifyOtpButton.setOnClickListener { verifyOtp() }
        logoutButton.setOnClickListener { logout() }
        aboutButton.setOnClickListener { showAbout() }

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
        if (!applyServerUrl()) return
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
        if (!applyServerUrl()) return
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

    /** Loads the shared default server link from the GitHub repo file app-config.json. */
    private fun loadDefaultServerLink() {
        Thread {
            val url = ServerConfig.defaultFromGitHub() ?: return@Thread
            ServerConfig.useDefault(this, url)
            runOnUi {
                if (ServerConfig.stored(this) == null && serverUrlInput.text.isBlank()) {
                    serverUrlInput.setText(url)
                    showStatus(getString(R.string.server_default_loaded))
                }
            }
        }.start()
    }

    private fun showAbout() {
        AlertDialog.Builder(this)
            .setTitle(R.string.about_title)
            .setMessage(getString(R.string.about_text, BuildConfig.VERSION_NAME))
            .setPositiveButton(R.string.about_close, null)
            .show()
    }

    /** Validates and saves the server link typed by the user. Returns true when it is usable. */
    private fun applyServerUrl(): Boolean {
        val raw = serverUrlInput.text.toString().trim()
        if (raw.isEmpty()) {
            showStatus(getString(R.string.error_server_empty))
            serverUrlInput.requestFocus()
            return false
        }
        if (!ServerConfig.isValid(raw)) {
            showStatus(getString(R.string.error_server_https))
            serverUrlInput.requestFocus()
            return false
        }
        val changed = ServerConfig.save(this, raw)
        if (changed) {
            // Tokens belong to the old server.
            session.clearLocal()
            logoutButton.isEnabled = false
            otpInput.text.clear()
        }
        return true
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
