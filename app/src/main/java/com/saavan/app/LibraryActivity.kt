package com.saavan.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject

class LibraryActivity : Activity() {

    private lateinit var contentLayout: LinearLayout
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)
        if (!session.hasSession()) { finish(); return }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val title = TextView(this).apply { text = "Library"; textSize = 24f; setPadding(0, 0, 0, 16) }
        root.addView(title)

        contentLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(contentLayout)

        val backBtn = Button(this).apply { text = "Back"; setOnClickListener { finish() } }
        root.addView(backBtn)

        setContentView(root)

        loadLibrary()
    }

    private fun loadLibrary() {
        Thread {
            try {
                val playlists = session.getArray("/music/playlists")
                val favorites = session.getArray("/music/favorites")
                runOnUiThread {
                    contentLayout.removeAllViews()

                    // Playlists section
                    val plHeader = TextView(this).apply { text = "Playlists"; textSize = 18f; setPadding(0, 12, 0, 8) }
                    contentLayout.addView(plHeader)

                    if (playlists.length() == 0) {
                        contentLayout.addView(TextView(this).apply { text = "No playlists yet. Create one from the app." })
                    }
                    for (i in 0 until playlists.length()) {
                        val p = playlists.getJSONObject(i)
                        val name = p.optString("name")
                        val count = p.optInt("trackCount", 0)
                        val tv = TextView(this).apply {
                            text = "$name ($count tracks)"
                            textSize = 14f
                            setPadding(8, 4, 8, 4)
                        }
                        contentLayout.addView(tv)
                    }

                    // Favorites section
                    val favHeader = TextView(this).apply { text = "Favorites"; textSize = 18f; setPadding(0, 16, 0, 8) }
                    contentLayout.addView(favHeader)

                    if (favorites.length() == 0) {
                        contentLayout.addView(TextView(this).apply { text = "No favorites yet." })
                    }
                    for (i in 0 until favorites.length()) {
                        val t = favorites.getJSONObject(i)
                        val title = t.optString("title")
                        val artist = t.optString("artist")
                        val tv = TextView(this).apply {
                            text = "$title - $artist"
                            textSize = 14f
                            setPadding(8, 4, 8, 4)
                        }
                        contentLayout.addView(tv)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    contentLayout.addView(TextView(this).apply { text = "Error: ${e.message}" })
                }
            }
        }.start()
    }
}
