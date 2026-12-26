package com.saavan.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import org.json.JSONObject

class ProfileActivity : Activity() {

    private lateinit var phoneText: TextView
    private lateinit var statusText: TextView
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)
        if (!session.hasSession()) {
            finish()
            return
        }

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
        }

        val title = TextView(this).apply {
            text = "Profile"
            textSize = 24f
            setPadding(0, 0, 0, 20)
        }
        layout.addView(title)

        phoneText = TextView(this).apply { textSize = 16f; setPadding(0, 10, 0, 5) }
        statusText = TextView(this).apply { textSize = 16f; setPadding(0, 5, 0, 20) }
        layout.addView(phoneText)
        layout.addView(statusText)

        val backButton = Button(this).apply {
            text = "Back"
            setOnClickListener { finish() }
        }
        layout.addView(backButton)

        val logoutButton = Button(this).apply {
            text = "Logout"
            setOnClickListener {
                Thread {
                    session.logout()
                    runOnUiThread {
                        startActivity(Intent(this@ProfileActivity, MainActivity::class.java))
                        finish()
                    }
                }.start()
            }
        }
        layout.addView(logoutButton)

        setContentView(layout)

        loadProfile()
    }

    private fun loadProfile() {
        Thread {
            try {
                val json: JSONObject = session.get("/auth/me")
                runOnUiThread {
                    phoneText.text = "Phone: ${json.optString("phone", "N/A")}"
                    statusText.text = "Status: ${json.optString("status", "N/A")}"
                }
            } catch (e: Exception) {
                runOnUiThread {
                    phoneText.text = "Failed to load profile: ${e.message}"
                }
            }
        }.start()
    }


}
