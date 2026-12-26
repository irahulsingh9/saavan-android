package com.saavan.app

import android.app.Activity
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.widget.VideoView

class SplashActivity : Activity() {

    private lateinit var videoView: VideoView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        videoView = findViewById(R.id.splashVideo)
        val videoUri = Uri.parse("android.resource://${packageName}/${R.raw.splash}")
        videoView.setVideoURI(videoUri)
        videoView.setOnPreparedListener { mp: MediaPlayer ->
            mp.isLooping = false
            videoView.start()
        }
        videoView.setOnCompletionListener {
            openNext()
        }
        videoView.setOnErrorListener { _, _, _ ->
            openNext()
            true
        }
    }

    private fun openNext() {
        if (isFinishing) return
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        try { videoView.stopPlayback() } catch (_: Exception) { }
    }
}
