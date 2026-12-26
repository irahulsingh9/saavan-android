package com.saavan.app

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject

class SettingsActivity : Activity() {

    private lateinit var session: SessionManager
    private lateinit var qualityField: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        if (!session.hasSession()) { finish(); return }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val title = TextView(this).apply { text = "Settings"; textSize = 24f; setPadding(0, 0, 0, 16) }
        root.addView(title)

        val qualityLabel = TextView(this).apply { text = "Streaming Quality"; textSize = 14f; setPadding(0, 8, 0, 4) }
        root.addView(qualityLabel)
        qualityField = EditText(this).apply { hint = "e.g. Lossless, High, Normal" }
        root.addView(qualityField)

        val saveBtn = Button(this).apply {
            text = "Save"
            setOnClickListener {
                Thread {
                    try {
                        val body = JSONObject().put("quality", qualityField.text.toString())
                        session.post("/api/settings", body)
                        runOnUiThread {
                            android.widget.Toast.makeText(this@SettingsActivity, "Saved", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        runOnUiThread {
                            android.widget.Toast.makeText(this@SettingsActivity, "Error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                }.start()
            }
        }
        root.addView(saveBtn)

        val backBtn = Button(this).apply { text = "Back"; setOnClickListener { finish() } }
        root.addView(backBtn)

        setContentView(root)
        loadSettings()
    }

    private fun loadSettings() {
        Thread {
            try {
                val json = session.get("/api/settings")
                val settings = json.optJSONObject("settings")
                val quality = settings?.optString("quality", "") ?: ""
                runOnUiThread { qualityField.setText(quality) }
            } catch (e: Exception) { }
        }.start()
    }
}
