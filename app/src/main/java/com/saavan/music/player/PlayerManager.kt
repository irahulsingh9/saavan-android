package com.saavan.music.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.saavan.music.data.ApiClient
import com.saavan.music.data.CatalogItem
import com.saavan.music.data.Episode
import com.saavan.music.data.OfflineManager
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
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isPodcast: Boolean = false,
    val hasAudio: Boolean = true,
    val isYouTube: Boolean = false,
    val webUrl: String? = null,
    val links: Map<String, String>? = null,
    val errorMessage: String? = null,
    val activeSource: String? = null,
    val shuffle: Boolean = false,
    /** 0 = off, 1 = repeat all, 2 = repeat one */
    val repeatMode: Int = 0,
    /** 4-6 suggested songs shown after the current queue ends. */
    val upNext: List<CatalogItem> = emptyList(),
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

    // Playback order (respects shuffle) and the position of the current track inside it.
    private var order: List<Int> = emptyList()
    private var orderPos = 0

    private var shuffleEnabled = false
    private var repeatMode = 0

    // Guards against skipping through the whole queue when every stream fails.
    private var errorSkipGuard = 0

    // True after the official 30s preview lookup was tried for the current track.
    private var previewTried = false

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
                when (state) {
                    Player.STATE_BUFFERING -> _state.value = _state.value.copy(isBuffering = true)
                    Player.STATE_READY -> {
                        errorSkipGuard = 0
                        _state.value = _state.value.copy(isBuffering = false)
                    }
                    Player.STATE_ENDED -> {
                        _state.value = _state.value.copy(isBuffering = false)
                        onTrackEnded()
                    }
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                // Dual-API playback recovery: try the next candidate stream/preview URL.
                if (candidateIndex + 1 < candidates.size) {
                    candidateIndex++
                    start(candidates[candidateIndex], _state.value.title, _state.value.artist, _state.value.artworkUrl)
                    return
                }
                // Second API: catalog items without a direct stream (for example JioSaavn
                // metadata-only results) fall back to the official iTunes 30s preview.
                if (!previewTried) {
                    previewTried = true
                    resolvePreviewFallback()
                    return
                }
                handlePlaybackFailed()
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

    /** Looks up an official iTunes preview when the primary stream API fails. */
    private fun resolvePreviewFallback() {
        val title = _state.value.title
        val artist = _state.value.artist
        val q = listOf(artist, title).filter { it.isNotBlank() }.joinToString(" ").trim()
        if (q.isBlank()) { handlePlaybackFailed(); return }
        _state.value = _state.value.copy(isBuffering = true, isPlaying = true, errorMessage = null)
        scope.launch {
            val alt = runCatching {
                ApiClient.api.itunesSearch(q, 5).items.firstOrNull { !it.previewUrl.isNullOrBlank() }
            }.getOrNull() ?: runCatching {
                ApiClient.directItunesApi.search(q, limit = 5).results.firstOrNull { it.previewUrl != null }?.toCatalogItem()
            }.getOrNull()
            val url = alt?.previewUrl?.takeIf { it.startsWith("http") }
                ?: alt?.let { ApiClient.absoluteUrl(it.streamUrl) }
            if (url != null) {
                candidates = listOf(url)
                candidateIndex = 0
                _state.value = _state.value.copy(
                    isBuffering = true,
                    isPlaying = true,
                    activeSource = "preview",
                    errorMessage = null,
                    artworkUrl = _state.value.artworkUrl ?: alt?.artworkUrl,
                )
                start(url, title, artist, _state.value.artworkUrl)
            } else {
                handlePlaybackFailed()
            }
        }
    }

    private fun handlePlaybackFailed() {
        // Every candidate failed for this track: skip to the next playable track.
        if (queue.size > 1 && errorSkipGuard < queue.size) {
            errorSkipGuard++
            next()
            return
        }
        _state.value = _state.value.copy(
            isPlaying = false,
            isBuffering = false,
            errorMessage = "Direct audio unavailable. Open the full song on JioSaavn, YouTube, Spotify or Amazon Music below.",
        )
    }

    /** Plays a catalog song using ordered dual-API playback candidates. */
    fun play(item: CatalogItem, list: List<CatalogItem> = listOf(item)): Boolean {
        val idx = list.indexOfFirst { it.id == item.id && it.source == item.source }.let { if (it >= 0) it else 0 }
        return playAt(item, list, idx)
    }

    fun currentItemOrNull(): CatalogItem? = currentItem

    private fun playAt(item: CatalogItem, list: List<CatalogItem>, index: Int): Boolean {
        val offline = OfflineManager.localUrl(item)
        val urls = if (offline != null) listOf(offline) + ApiClient.playbackCandidates(item) else ApiClient.playbackCandidates(item)
        if (urls.isEmpty()) return false
        queue = list
        queueIndex = index
        currentItem = item
        candidates = urls
        candidateIndex = 0
        previewTried = false
        reuseOrRebuildOrder()
        _state.value = NowPlaying(
            source = item.source,
            id = item.id,
            title = item.title,
            artist = item.artist ?: item.publisher ?: "",
            artworkUrl = item.artworkUrl,
            isPlaying = true,
            isBuffering = true,
            durationMs = item.durationSeconds * 1000L,
            webUrl = item.webUrl,
            links = item.links,
            activeSource = item.source,
            shuffle = shuffleEnabled,
            repeatMode = repeatMode,
        )
        start(urls[0], item.title, item.artist ?: "", item.artworkUrl)
        recordPlay(item, 0)
        return true
    }

    /** Plays a YouTube video in the official embedded player (no stream URL is extracted). */
    fun playYouTube(item: CatalogItem): Boolean {
        val videoId = item.youtubeId?.takeIf { it.isNotBlank() } ?: item.id
        if (videoId.isBlank()) return false
        resetQueue()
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
            shuffle = shuffleEnabled,
            repeatMode = repeatMode,
        )
        recordPlay(item, 0)
        return true
    }

    fun playEpisode(ep: Episode, artworkUrl: String?, publisher: String) {
        val urls = listOfNotNull(ep.audioUrl, ep.audioUrl?.let { ApiClient.absoluteUrl(it) }).distinct()
        if (urls.isEmpty()) return
        resetQueue()
        candidates = urls
        candidateIndex = 0
        previewTried = false
        _state.value = NowPlaying(
            source = "podcast",
            id = ep.id,
            title = ep.title,
            artist = publisher,
            artworkUrl = ep.artworkUrl ?: artworkUrl,
            isPlaying = true,
            isBuffering = true,
            durationMs = ep.durationSeconds * 1000L,
            isPodcast = true,
            shuffle = shuffleEnabled,
            repeatMode = repeatMode,
        )
        start(urls[0], ep.title, publisher, ep.artworkUrl ?: artworkUrl)
    }

    private fun resetQueue() {
        queue = emptyList()
        queueIndex = -1
        order = emptyList()
        orderPos = 0
        candidates = emptyList()
        candidateIndex = 0
        currentItem = null
        errorSkipGuard = 0
        previewTried = false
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

    /** Called when a track reaches its natural end. */
    private fun onTrackEnded() {
        if (repeatMode == 2) {
            // Repeat one: replay the current track.
            player?.seekTo(0)
            player?.play()
            return
        }
        if (queue.isEmpty() || queueIndex < 0) {
            playSuggestions()
            return
        }
        if (repeatMode == 0 && !shuffleEnabled && orderPos >= order.size - 1) {
            // Repeat off at the end of the list: continue with suggested songs.
            playSuggestions()
            return
        }
        next()
    }

    /** Fetches 4-6 playable songs based on the current track and starts the first one. */
    private fun playSuggestions() {
        val item = currentItem
        val seed = listOfNotNull(item?.artist, item?.title)
            .filter { it.isNotBlank() }.joinToString(" ").trim()
            .ifBlank { _state.value.artist.ifBlank { "top hits" } }
        scope.launch {
            val primary = runCatching { ApiClient.api.suggestions(seed, 6) }.getOrNull()?.items ?: emptyList()
            val suggestions = primary.ifEmpty {
                runCatching { ApiClient.api.suggestions("top hits", 6) }.getOrNull()?.items ?: emptyList()
            }
            var played = false
            for (candidate in suggestions) {
                if (play(candidate, suggestions)) { played = true; break }
            }
            if (played) {
                _state.value = _state.value.copy(upNext = suggestions)
            } else {
                _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
            }
        }
    }

    /**
     * Advances to the next track. Skips items that have no playable stream so a single
     * bad song never leaves the player stuck or silent.
     */
    fun next() {
        if (queue.isEmpty() || queueIndex < 0) return
        rebuildOrderIfStale()
        if (order.isEmpty()) return
        repeat(order.size) {
            orderPos = (orderPos + 1) % order.size
            val idx = order[orderPos]
            if (playAt(queue[idx], queue, idx)) return
        }
        // Nothing in the queue is playable.
        _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
    }

    fun previous() {
        val p = player
        if (p != null && p.currentPosition > 4000) {
            p.seekTo(0)
            return
        }
        if (queue.isEmpty() || queueIndex < 0) return
        rebuildOrderIfStale()
        if (order.isEmpty()) return
        repeat(order.size) {
            orderPos = (orderPos - 1 + order.size) % order.size
            val idx = order[orderPos]
            if (playAt(queue[idx], queue, idx)) return
        }
    }

    fun seekTo(ms: Long) {
        player?.seekTo(ms.coerceAtLeast(0))
    }

    fun toggleShuffle() {
        shuffleEnabled = !shuffleEnabled
        rebuildOrder()
        _state.value = _state.value.copy(shuffle = shuffleEnabled)
    }

    /** Cycles repeat: off -> all -> one -> off. */
    fun cycleRepeat() {
        repeatMode = (repeatMode + 1) % 3
        _state.value = _state.value.copy(repeatMode = repeatMode)
    }

    private fun rebuildOrder() {
        if (queue.isEmpty()) {
            order = emptyList()
            orderPos = 0
            return
        }
        val indices = queue.indices.toList()
        order = if (shuffleEnabled) indices.shuffled() else indices
        orderPos = order.indexOf(queueIndex).let { if (it >= 0) it else 0 }
    }

    private fun rebuildOrderIfStale() {
        if (order.size != queue.size) rebuildOrder()
        else if (queueIndex in queue.indices && order.getOrNull(orderPos) != queueIndex) {
            val pos = order.indexOf(queueIndex)
            if (pos >= 0) orderPos = pos
        }
    }

    /** Rebuilds the order only when starting a new queue, otherwise keeps the current position. */
    private fun reuseOrRebuildOrder() {
        if (order.size != queue.size) {
            rebuildOrder()
        } else {
            val pos = order.indexOf(queueIndex)
            orderPos = if (pos >= 0) pos else 0
        }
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
            SessionStore.addRecentPlay(item)
        }
    }
}
