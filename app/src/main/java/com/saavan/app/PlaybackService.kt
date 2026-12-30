package com.saavan.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import java.io.File

/**
 * Foreground playback service backed by Media3 ExoPlayer + a 64 MiB disk cache.
 * Range requests, bounded HTTP timeouts, ExoPlayer's load retry/backoff and local
 * caching keep audio playing through Render cold starts and slow networks.
 */
class PlaybackService : Service() {

    private var player: ExoPlayer? = null
    private var title: String = "Saavan Music"
    private var streamUrl: String = ""

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_ENDED -> {
                    broadcastState("finished")
                    stopAndRelease()
                }
                Player.STATE_BUFFERING -> broadcastState("buffering")
                Player.STATE_READY -> {
                    if (player?.playWhenReady == true) broadcastState("playing")
                }
            }
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            // Never log tokens or full URLs (signed URLs carry exp/sig).
            broadcastState("Playback error - check connection and try again")
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) broadcastState("playing")
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> {
                val url = intent.getStringExtra(EXTRA_URL).orEmpty()
                if (url.isBlank()) {
                    stopAndRelease()
                    return START_NOT_STICKY
                }
                streamUrl = url
                title = intent.getStringExtra(EXTRA_TITLE)?.takeIf { it.isNotBlank() } ?: "Saavan Music"
                startPlayback()
            }
            ACTION_PAUSE -> {
                player?.playWhenReady = false
                broadcastState("paused")
                refreshNotification()
            }
            ACTION_RESUME -> {
                if (player == null && streamUrl.isNotBlank()) startPlayback()
                else {
                    player?.playWhenReady = true
                    broadcastState("playing")
                    refreshNotification()
                }
            }
            ACTION_STOP -> stopAndRelease()
            else -> stopAndRelease()
        }
        return START_NOT_STICKY
    }

    private fun startPlayback() {
        player?.release()
        val p = buildPlayer()
        player = p
        p.setMediaItem(MediaItem.fromUri(streamUrl))
        p.playWhenReady = true
        p.prepare()
        startForeground(NOTIFICATION_ID, buildNotification("Loading..."))
        broadcastState("loading")
    }

    private fun buildPlayer(): ExoPlayer {
        val http = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(20_000)
            .setAllowCrossProtocolRedirects(false)
        val cacheSource = CacheDataSource.Factory()
            .setCache(sharedCache(this))
            .setUpstreamDataSourceFactory(http)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        return ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(cacheSource))
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply { addListener(playerListener) }
    }

    private fun stopAndRelease() {
        player?.removeListener(playerListener)
        player?.release()
        player = null
        streamUrl = ""
        broadcastState("stopped")
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Saavan playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "Music playback controls" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun serviceIntent(action: String): PendingIntent {
        val intent = Intent(this, PlaybackService::class.java).setAction(action)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getService(this, action.hashCode(), intent, flags)
    }

    private fun buildNotification(status: String): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, TracksActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        builder.setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(status)
            .setContentIntent(openApp)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setVisibility(Notification.VISIBILITY_PUBLIC)

        val playIcon = android.graphics.drawable.Icon.createWithResource(this, android.R.drawable.ic_media_play)
        val pauseIcon = android.graphics.drawable.Icon.createWithResource(this, android.R.drawable.ic_media_pause)
        val stopIcon = android.graphics.drawable.Icon.createWithResource(this, R.drawable.ic_stop)
        if (player?.playWhenReady == true) {
            builder.addAction(Notification.Action.Builder(pauseIcon, "Pause", serviceIntent(ACTION_PAUSE)).build())
            builder.addAction(Notification.Action.Builder(stopIcon, "Stop", serviceIntent(ACTION_STOP)).build())
        } else {
            builder.addAction(Notification.Action.Builder(playIcon, "Play", serviceIntent(ACTION_RESUME)).build())
            builder.addAction(Notification.Action.Builder(stopIcon, "Stop", serviceIntent(ACTION_STOP)).build())
        }
        return builder.build()
    }

    private fun refreshNotification() {
        val playing = player?.playWhenReady == true
        getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, buildNotification(if (playing) "Playing" else "Paused"))
    }

    private fun broadcastState(state: String) {
        sendBroadcast(Intent(ACTION_STATE).setPackage(packageName).putExtra(EXTRA_STATE, state))
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_PLAY = "com.saavan.app.action.PLAY"
        const val ACTION_PAUSE = "com.saavan.app.action.PAUSE"
        const val ACTION_RESUME = "com.saavan.app.action.RESUME"
        const val ACTION_STOP = "com.saavan.app.action.STOP"
        const val ACTION_STATE = "com.saavan.app.action.STATE"
        const val EXTRA_URL = "url"
        const val EXTRA_TITLE = "title"
        const val EXTRA_STATE = "state"

        private const val CHANNEL_ID = "saavan_playback"
        private const val NOTIFICATION_ID = 2026
        private const val CACHE_BYTES = 64L * 1024 * 1024

        @Volatile
        private var cache: SimpleCache? = null

        @Synchronized
        private fun sharedCache(context: Context): SimpleCache {
            cache?.let { return it }
            val dir = File(context.applicationContext.cacheDir, "saavan-audio-cache")
            val created = SimpleCache(
                dir,
                LeastRecentlyUsedCacheEvictor(CACHE_BYTES),
                StandaloneDatabaseProvider(context.applicationContext)
            )
            cache = created
            return created
        }

        fun start(context: Context, url: String, title: String) {
            val intent = Intent(context, PlaybackService::class.java)
                .setAction(ACTION_PLAY)
                .putExtra(EXTRA_URL, url)
                .putExtra(EXTRA_TITLE, title)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun sendAction(context: Context, action: String) {
            context.startService(Intent(context, PlaybackService::class.java).setAction(action))
        }
    }
}
