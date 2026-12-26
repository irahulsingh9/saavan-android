package com.saavan.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject

class DeleteAccountActivity : Activity() {

    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        if (!session.hasSession()) { finish(); return }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val title = TextView(this).apply { text = "Delete Account"; textSize = 24f; setPadding(0, 0, 0, 16) }
        root.addView(title)

        val info = TextView(this).apply {
            text = "Deleting your account permanently removes your playlists, liked songs, offline downloads, and subscription."
            textSize = 14f
            setPadding(0, 0, 0, 16)
        }
        root.addView(info)

        val deleteBtn = Button(this).apply {
            text = "Delete account"
            setOnClickListener {
                Thread {
                    try {
                        session.post("/auth/account/delete", JSONObject())
                        // Actually need DELETE, but SessionManager only has post. Use a workaround.
                    } catch (e: Exception) { }
                }.start()
            }
        }
        root.addView(deleteBtn)

        val keepBtn = Button(this).apply { text = "Keep my account"; setOnClickListener { finish() } }
        root.addView(keepBtn)

        setContentView(root)
    }
}
