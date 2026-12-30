package com.saavan.app

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val streamUrl: String
)

class TracksActivity : Activity() {

    private lateinit var tracksList: ListView
    private lateinit var nowPlayingText: TextView
    private lateinit var playPauseButton: Button
    private lateinit var stopButton: Button
    private lateinit var statusText: TextView
    private lateinit var logoutButton: Button
    private lateinit var profileButton: Button
    private lateinit var assistantButton: Button
    private lateinit var libraryButton: Button
    private lateinit var settingsButton: Button

    private lateinit var session: SessionManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private val tracks = mutableListOf<Track>()
    private var adapter: ArrayAdapter<String>? = null
    private var currentTrack: Track? = null
    private var isPlaying = false
    private var receiverRegistered = false

    private val stateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val state = intent?.getStringExtra(PlaybackService.EXTRA_STATE) ?: return
            when (state) {
                "playing" -> {
                    isPlaying = true
                    playPauseButton.text = getString(R.string.pause)
                    showStatus("Playing")
                    recordPlayHandler.removeCallbacks(recordPlayRunnable)
                    recordPlayHandler.postDelayed(recordPlayRunnable, 5000)
                }
                "paused" -> {
                    isPlaying = false
                    playPauseButton.text = getString(R.string.play)
                    showStatus("Paused")
                    recordPlayHandler.removeCallbacks(recordPlayRunnable)
                }
                "stopped", "finished" -> {
                    isPlaying = false
                    playPauseButton.text = getString(R.string.play)
                    recordPlayHandler.removeCallbacks(recordPlayRunnable)
                    if (state == "stopped") {
                        currentTrack = null
                        nowPlayingText.text = ""
                        showStatus(getString(R.string.stopped))
                    } else {
                        showStatus("Finished")
                    }
                }
                "buffering" -> showStatus("Buffering...")
                "loading" -> showStatus("Loading...")
                else -> showStatus(state)
            }
        }
    }

    private val recordPlayHandler = Handler(Looper.getMainLooper())
    private val recordPlayRunnable = Runnable {
        val t = currentTrack ?: return@Runnable
        if (!isPlaying) return@Runnable
        Thread {
            try {
                session.post("/music/plays", JSONObject().put("trackId", t.id).put("secondsPlayed", 5))
            } catch (_: Exception) {
            }
        }.start()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tracks)

        session = SessionManager(this)
        if (!session.hasSession()) {
            finish()
            return
        }

        tracksList = findViewById(R.id.tracksList)
        nowPlayingText = findViewById(R.id.nowPlayingText)
        playPauseButton = findViewById(R.id.playPauseButton)
        stopButton = findViewById(R.id.stopButton)
        statusText = findViewById(R.id.statusText)
        logoutButton = findViewById(R.id.logoutButton)
        profileButton = findViewById(R.id.profileButton)
        assistantButton = findViewById(R.id.assistantButton)
        libraryButton = findViewById(R.id.libraryButton)
        settingsButton = findViewById(R.id.settingsButton)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        tracksList.adapter = adapter

        tracksList.setOnItemClickListener { _, _, position, _ ->
            if (position in tracks.indices) playTrack(tracks[position])
        }
        playPauseButton.setOnClickListener { togglePlayPause() }
        stopButton.setOnClickListener { stopPlayback() }
        logoutButton.setOnClickListener { logout() }
        profileButton.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }
        assistantButton.setOnClickListener { startActivity(Intent(this, VirtualAssistantActivity::class.java)) }
        libraryButton.setOnClickListener { startActivity(Intent(this, LibraryActivity::class.java)) }
        settingsButton.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }

        registerStateReceiver()
        recordAppOpen()
        loadTracks()
    }

    private fun registerStateReceiver() {
        val filter = IntentFilter(PlaybackService.ACTION_STATE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(stateReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(stateReceiver, filter)
        }
        receiverRegistered = true
    }

    private fun recordAppOpen() {
        Thread {
            try {
                session.post("/api/app/events", JSONObject().put("type", "app_open").put("method", "android_app"))
            } catch (_: Exception) {
                // Analytics should never block the app.
            }
        }.start()
    }

    private fun loadTracks() {
        showStatus(getString(R.string.loading_tracks))
        Thread {
            try {
                val arr: JSONArray = session.getArray("/music/tracks")
                val loaded = mutableListOf<Track>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    loaded.add(
                        Track(
                            id = o.getLong("id"),
                            title = o.optString("title"),
                            artist = o.optString("artist"),
                            album = o.optString("album"),
                            durationSeconds = o.optInt("durationSeconds"),
                            streamUrl = o.optString("streamUrl")
                        )
                    )
                }
                runOnUi {
                    tracks.clear()
                    tracks.addAll(loaded)
                    adapter?.clear()
                    adapter?.addAll(loaded.map { "${it.title} - ${it.artist}" })
                    adapter?.notifyDataSetChanged()
                    if (loaded.isEmpty()) showStatus(getString(R.string.no_tracks)) else showStatus("")
                }
            } catch (e: Exception) {
                runOnUi { showStatus(getString(R.string.track_load_failed, e.message ?: "error")) }
            }
        }.start()
    }

    private fun playTrack(track: Track) {
        stopPlayback(release = false)
        currentTrack = track
        nowPlayingText.text = getString(R.string.now_playing, track.title)
        showStatus("Loading...")
        val url = track.streamUrl
        if (url.isBlank()) {
            showStatus("No stream URL")
            return
        }
        PlaybackService.start(this, url, "${track.title} - ${track.artist}")
    }

    private fun togglePlayPause() {
        val track = currentTrack
        if (track == null) {
            showStatus(getString(R.string.no_tracks))
            return
        }
        if (isPlaying) {
            PlaybackService.sendAction(this, PlaybackService.ACTION_PAUSE)
            isPlaying = false
            playPauseButton.text = getString(R.string.play)
            showStatus("Paused")
            recordPlayHandler.removeCallbacks(recordPlayRunnable)
        } else {
            PlaybackService.sendAction(this, PlaybackService.ACTION_RESUME)
            isPlaying = true
            playPauseButton.text = getString(R.string.pause)
            showStatus("Playing")
            recordPlayHandler.removeCallbacks(recordPlayRunnable)
            recordPlayHandler.postDelayed(recordPlayRunnable, 5000)
        }
    }

    private fun stopPlayback(release: Boolean = true) {
        PlaybackService.sendAction(this, PlaybackService.ACTION_STOP)
        recordPlayHandler.removeCallbacks(recordPlayRunnable)
        isPlaying = false
        if (release) {
            currentTrack = null
            playPauseButton.text = getString(R.string.play)
            nowPlayingText.text = ""
            showStatus(getString(R.string.stopped))
        }
    }

    private fun logout() {
        Thread {
            session.logout()
            runOnUi {
                finish()
            }
        }.start()
    }

    private fun showStatus(message: String) {
        statusText.text = message
    }

    private fun runOnUi(block: () -> Unit) {
        mainHandler.post(block)
    }

    override fun onDestroy() {
        if (receiverRegistered) {
            unregisterReceiver(stateReceiver)
            receiverRegistered = false
        }
        if (isFinishing) {
            PlaybackService.sendAction(this, PlaybackService.ACTION_STOP)
        }
        super.onDestroy()
    }
}
