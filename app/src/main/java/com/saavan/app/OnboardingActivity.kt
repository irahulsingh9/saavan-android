package com.saavan.app

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject

class OnboardingActivity : Activity() {

    private lateinit var session: SessionManager
    private val selectedGenres = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        if (!session.hasSession()) { finish(); return }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val title = TextView(this).apply { text = "Choose Music Categories"; textSize = 20f; setPadding(0, 0, 0, 16) }
        root.addView(title)

        val genres = listOf("Electronic", "Jazz", "Bollywood", "Hip-Hop", "Pop", "Rock", "R&B", "Classical", "Indie", "Lo-Fi")
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (g in genres) {
            val btn = Button(this).apply {
                text = g
                setOnClickListener {
                    if (selectedGenres.contains(g)) {
                        selectedGenres.remove(g)
                        text = g
                    } else {
                        selectedGenres.add(g)
                        text = "✓ $g"
                    }
                }
            }
            grid.addView(btn)
        }
        root.addView(grid)

        val continueBtn = Button(this).apply {
            text = "Continue"
            setOnClickListener {
                Thread {
                    try {
                        val body = JSONObject().put("genres", JSONArray(selectedGenres))
                        session.post("/api/settings/genres", body)
                        runOnUiThread { finish() }
                    } catch (e: Exception) { }
                }.start()
            }
        }
        root.addView(continueBtn)

        setContentView(root)
    }
}
