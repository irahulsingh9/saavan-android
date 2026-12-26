package com.saavan.app

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject

class PersonalInfoActivity : Activity() {

    private lateinit var nameField: EditText
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        if (!session.hasSession()) { finish(); return }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val title = TextView(this).apply { text = "Personal Info"; textSize = 24f; setPadding(0, 0, 0, 16) }
        root.addView(title)

        val nameLabel = TextView(this).apply { text = "Name"; textSize = 14f; setPadding(0, 8, 0, 4) }
        root.addView(nameLabel)
        nameField = EditText(this).apply { hint = "Your name" }
        root.addView(nameField)

        val saveBtn = Button(this).apply {
            text = "Save changes"
            setOnClickListener { saveProfile() }
        }
        root.addView(saveBtn)

        val backBtn = Button(this).apply { text = "Back"; setOnClickListener { finish() } }
        root.addView(backBtn)

        setContentView(root)
    }

    private fun saveProfile() {
        Thread {
            try {
                val body = JSONObject().put("name", nameField.text.toString())
                session.post("/auth/profile", body) // using post as put wrapper
                runOnUiThread {
                    android.widget.Toast.makeText(this, "Profile updated", android.widget.Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    android.widget.Toast.makeText(this, "Error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}
