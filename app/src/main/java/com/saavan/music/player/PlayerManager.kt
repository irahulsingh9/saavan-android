package com.saavan.music.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.saavan.music.data.ApiClient
import com.saavan.music.data.CatalogItem
import com.saavan.music.data.Episode
import com.saavan.music.data.SessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class NowPlaying(
    val source: String = "saavan",
    val id: String = "",
    val title: String = "Rain on Shinjuku",
    val artist: String = "Haruka Nakamura",
    val artworkUrl: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isPodcast: Boolean = false,
    val hasAudio: Boolean = true,
    val isYouTube: Boolean = false,
    val webUrl: String? = null,
    val links: Map<String, String>? = null,
    val errorMessage: String? = null,
    val activeSource: String? = null,
)

/** One ExoPlayer for the whole app. UI observes [state]. */
object PlayerManager {

    private var player: ExoPlayer? = null
    private var appContext: Context? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _state = MutableStateFlow(NowPlaying())
    val state: StateFlow<NowPlaying> = _state

    private var queue: List<CatalogItem> = emptyList()
    private var queueIndex = -1
    private var candidates: List<String> = emptyList()
    private var candidateIndex = 0
    private var currentItem: CatalogItem? = null

    fun init(context: Context) {
        appContext = context.applicationContext
        if (player != null) return
        val p = ExoPlayer.Builder(context.applicationContext).build()
        player = p
        p.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.value = _state.value.copy(isPlaying = isPlaying)
            }
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED) next()
            }
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                // Dual-API playback recovery: try the next candidate stream/preview URL.
                if (candidateIndex + 1 < candidates.size) {
                    candidateIndex++
                    start(candidates[candidateIndex], _state.value.title, _state.value.artist, _state.value.artworkUrl)
                } else {
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        errorMessage = "Direct audio unavailable. Open the full song on JioSaavn, YouTube, Spotify or Amazon Music below.",
                    )
                }
            }
        })
        scope.launch {
            while (true) {
                val p2 = player
                if (p2 != null) {
                    val s = _state.value
                    val dur = p2.duration.takeIf { it > 0 } ?: s.durationMs
                    _state.value = s.copy(positionMs = p2.currentPosition.coerceAtLeast(0), durationMs = dur)
                }
                delay(500)
            }
        }
    }

    /** Plays a catalog song using ordered dual-API playback candidates. */
    fun play(item: CatalogItem, list: List<CatalogItem> = listOf(item)): Boolean {
        val urls = ApiClient.playbackCandidates(item)
        if (urls.isEmpty()) return false
        queue = list
        queueIndex = list.indexOfFirst { it.id == item.id && it.source == item.source }
        currentItem = item
        candidates = urls
        candidateIndex = 0
        _state.value = NowPlaying(
            source = item.source,
            id = item.id,
            title = item.title,
            artist = item.artist ?: item.publisher ?: "",
            artworkUrl = item.artworkUrl,
            isPlaying = true,
            durationMs = item.durationSeconds * 1000L,
            webUrl = item.webUrl,
            links = item.links,
            activeSource = item.source,
        )
        start(urls[0], item.title, item.artist ?: "", item.artworkUrl)
        recordPlay(item, 0)
        return true
    }

    /** Plays a YouTube video in the official embedded player (no stream URL is extracted). */
    fun playYouTube(item: CatalogItem): Boolean {
        val videoId = item.youtubeId?.takeIf { it.isNotBlank() } ?: item.id
        if (videoId.isBlank()) return false
        queue = emptyList()
        queueIndex = -1
        candidates = emptyList()
        currentItem = null
        player?.pause()
        _state.value = NowPlaying(
            source = "youtube",
            id = videoId,
            title = item.title,
            artist = item.artist ?: item.publisher ?: "YouTube",
            artworkUrl = item.artworkUrl,
            isPlaying = true,
            hasAudio = false,
            isYouTube = true,
            webUrl = item.webUrl ?: "https://www.youtube.com/watch?v=$videoId",
            links = item.links,
        )
        recordPlay(item, 0)
        return true
    }

    fun playEpisode(ep: Episode, artworkUrl: String?, publisher: String) {
        val urls = listOfNotNull(ep.audioUrl, ep.audioUrl?.let { ApiClient.absoluteUrl(it) }).distinct()
        if (urls.isEmpty()) return
        queue = emptyList()
        queueIndex = -1
        candidates = urls
        candidateIndex = 0
        currentItem = null
        _state.value = NowPlaying(
            source = "podcast",
            id = ep.id,
            title = ep.title,
            artist = publisher,
            artworkUrl = ep.artworkUrl ?: artworkUrl,
            isPlaying = true,
            durationMs = ep.durationSeconds * 1000L,
            isPodcast = true,
        )
        start(urls[0], ep.title, publisher, ep.artworkUrl ?: artworkUrl)
    }

    /** Opens the official licensed platform for the current track. */
    fun openFullSong(platform: String) {
        val url = _state.value.links?.get(platform) ?: _state.value.webUrl ?: return
        ApiClient.openExternal(appContext ?: return, url)
    }

    private fun start(url: String, title: String, artist: String, artwork: String?) {
        val p = player ?: return
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setArtworkUri(artwork?.let { android.net.Uri.parse(it) })
            .build()
        p.setMediaItem(MediaItem.Builder().setUri(url).setMediaMetadata(metadata).build())
        p.prepare()
        p.playWhenReady = true
    }

    fun toggle() {
        if (_state.value.isYouTube) {
            _state.value = _state.value.copy(isPlaying = !_state.value.isPlaying)
            return
        }
        if (candidates.isEmpty()) {
            val ctx = appContext ?: return
            ApiClient.openExternal(ctx, _state.value.webUrl)
            return
        }
        val p = player ?: return
        if (p.isPlaying) p.pause() else p.play()
    }

    fun next() {
        if (queue.isEmpty() || queueIndex < 0) return
        val nextIndex = (queueIndex + 1) % queue.size
        val item = queue[nextIndex]
        if (!play(item, queue)) queueIndex = nextIndex
    }

    fun previous() {
        val p = player
        if (p != null && p.currentPosition > 4000) {
            p.seekTo(0)
            return
        }
        if (queue.isEmpty() || queueIndex < 0) return
        val prevIndex = (queueIndex - 1 + queue.size) % queue.size
        val item = queue[prevIndex]
        if (!play(item, queue)) queueIndex = prevIndex
    }

    fun seekTo(ms: Long) {
        player?.seekTo(ms.coerceAtLeast(0))
    }

    private fun recordPlay(item: CatalogItem, seconds: Int) {
        scope.launch(Dispatchers.IO) {
            runCatching {
                ApiClient.api.recordPlay(
                    com.saavan.music.data.PlayBody(
                        source = item.source,
                        id = item.id,
                        title = item.title,
                        artist = item.artist,
                        secondsPlayed = seconds,
                    )
                )
            }
            SessionStore.addRecentSearch(item.title)
        }
    }
}
