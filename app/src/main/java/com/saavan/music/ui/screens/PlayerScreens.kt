package com.saavan.music.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Vibration
import com.saavan.music.data.OfflineManager
import com.saavan.music.data.SessionStore
import kotlinx.coroutines.launch
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.saavan.music.data.ApiClient
import com.saavan.music.data.LyricsLine
import com.saavan.music.player.NowPlaying
import com.saavan.music.player.PlayerManager
import com.saavan.music.ui.Artwork
import com.saavan.music.ui.PillTag
import com.saavan.music.ui.SaavanBackground
import com.saavan.music.ui.SaavanCard
import com.saavan.music.ui.SegmentedMusicPodcast
import com.saavan.music.ui.formatTime
import com.saavan.music.ui.theme.Blue
import com.saavan.music.ui.theme.Card
import com.saavan.music.ui.theme.CardBorder
import com.saavan.music.ui.theme.Green
import com.saavan.music.ui.theme.Lavender
import com.saavan.music.ui.theme.TextPrimary
import com.saavan.music.ui.theme.TextSecondary

private data class QueueItem(val title: String, val artist: String, val duration: String)

private val sampleQueue = listOf(
    QueueItem("Golden Rhodes", "Julian Mercer", "03:51"),
    QueueItem("Blue Velvet Hour", "Clara Vance", "04:54"),
    QueueItem("Neon Echoes", "Kiasmos", "04:26"),
)

@Composable
private fun AnimatedEq(playing: Boolean, animated: Boolean, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "beatEq")
    val baseHeights = listOf(10, 22, 14, 26, 12, 18)
    val bars = baseHeights.mapIndexed { i, _ ->
        transition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(360 + i * 80, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "bar$i"
        )
    }
    Row(
        modifier = modifier.clip(RoundedCornerShape(50)).background(Card).border(1.dp, CardBorder, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        bars.forEachIndexed { i, anim ->
            val factor = if (!animated) 1f else if (playing) 0.35f + anim.value * 0.65f else 0.22f
            Box(
                Modifier.padding(horizontal = 1.5.dp).width(3.dp).height((baseHeights[i] * factor).dp)
                    .clip(RoundedCornerShape(2.dp)).background(if (i % 2 == 0) Blue else Color(0xFF9DBBFF))
            )
        }
    }
}

/** Vibrates the phone on the beat while 3D haptics are on (Apple Music style pulse). */
@Composable
private fun BeatVibration(playing: Boolean, enabled: Boolean) {
    val context = LocalContext.current
    LaunchedEffect(playing, enabled) {
        if (!enabled || !playing) return@LaunchedEffect
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION") (context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)
        }
        if (vibrator == null || !vibrator.hasVibrator()) return@LaunchedEffect
        var beat = 0
        while (true) {
            val amp = when (beat % 4) { 0 -> 200; 1 -> 90; 2 -> 150; else -> 70 }
            val dur = if (beat % 4 == 0) 70L else 35L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(dur, amp))
            } else {
                @Suppress("DEPRECATION") vibrator.vibrate(dur)
            }
            beat++
            kotlinx.coroutines.delay(if (beat % 2 == 0) 280L else 140L)
        }
    }
}

@Composable
fun NowPlayingScreen(onBack: () -> Unit, onOpenLyrics: () -> Unit) {
    val state by PlayerManager.state.collectAsState()
    if (state.isYouTube) {
        YouTubeNowPlaying(state, onBack)
        return
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var segment by remember { mutableStateOf(0) }
    var tab by remember { mutableStateOf(0) }
    var haptic by remember { mutableStateOf(SessionStore.vibration3d) }
    var equalizerOn by remember { mutableStateOf(SessionStore.equalizerAnimated) }
    var liked by remember { mutableStateOf(false) }
    var downloaded by remember { mutableStateOf(false) }
    var downloadBusy by remember { mutableStateOf(false) }
    val duration = if (state.durationMs > 0) state.durationMs else 258000L
    val progress = (state.positionMs.toFloat() / duration).coerceIn(0f, 1f)
    val tuneTransition = rememberInfiniteTransition(label = "tune")
    val tuneSpin by tuneTransition.animateFloat(0f, 360f, infiniteRepeatable(tween(7000, easing = LinearEasing)), label = "tuneSpin")

    LaunchedEffect(state.source, state.id) {
        val item = PlayerManager.currentItemOrNull()
        downloaded = item != null && OfflineManager.isDownloaded(item)
        liked = runCatching { ApiClient.api.likes().items.any { it.source == state.source && it.id == state.id } }.getOrDefault(false)
    }
    BeatVibration(playing = state.isPlaying, enabled = haptic)

    SaavanBackground {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1B2030)).border(1.dp, CardBorder, CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close player", tint = TextPrimary, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PLAYING FROM ALBUM", color = TextSecondary, fontSize = 9.sp, letterSpacing = 1.sp)
                    Text("Midnight Kyoto", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1B2030)).border(1.dp, CardBorder, CircleShape).clickable {
                        val item = PlayerManager.currentItemOrNull()
                        if (item == null) {
                            Toast.makeText(context, "Play a song to download it offline.", Toast.LENGTH_SHORT).show()
                        } else if (!downloaded && !downloadBusy) {
                            scope.launch {
                                downloadBusy = true
                                val url = ApiClient.playbackCandidates(item).firstOrNull()
                                val ok = if (url != null) OfflineManager.download(item, url) else false
                                downloaded = ok
                                downloadBusy = false
                                Toast.makeText(context, if (ok) "Saved for offline listening." else "Could not download this track.", Toast.LENGTH_SHORT).show()
                            }
                        } else if (downloaded) {
                            Toast.makeText(context, "Already available offline.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (downloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download, contentDescription = "Download offline", tint = if (downloaded) Green else TextPrimary, modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1B2030)).border(1.dp, CardBorder, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Equalizer", tint = if (state.isPlaying) Blue else TextPrimary, modifier = Modifier.size(19.dp).graphicsLayer { rotationZ = if (state.isPlaying) tuneSpin else 0f })
                }
            }
            Spacer(Modifier.height(12.dp))
            SegmentedMusicPodcast(segment) { segment = it }
            Spacer(Modifier.height(18.dp))
            // Artwork with side previews
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Box(Modifier.size(width = 38.dp, height = 110.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF2A3350)))
                Spacer(Modifier.width(10.dp))
                Artwork(state.artworkUrl, 236.dp, 26.dp)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(width = 38.dp, height = 110.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF2A3350)))
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                AnimatedEq(
                    playing = state.isPlaying,
                    animated = equalizerOn,
                    modifier = Modifier.clickable {
                        equalizerOn = !equalizerOn
                        SessionStore.equalizerAnimated = equalizerOn
                        Toast.makeText(context, if (equalizerOn) "Animated equalizer on" else "Animated equalizer off", Toast.LENGTH_SHORT).show()
                    }
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(state.title, color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
                    Text(state.artist, color = TextSecondary, fontSize = 13.sp)
                }
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF1B2030)).border(1.dp, if (liked) Blue else CardBorder, CircleShape).clickable {
                        val item = PlayerManager.currentItemOrNull()
                        if (item == null) {
                            Toast.makeText(context, "Play a song to like it.", Toast.LENGTH_SHORT).show()
                        } else {
                            val next = !liked
                            liked = next
                            scope.launch {
                                runCatching {
                                    if (next) ApiClient.api.like(
                                        mapOf(
                                            "source" to item.source,
                                            "id" to item.id,
                                            "title" to item.title,
                                            "artist" to (item.artist ?: ""),
                                            "artworkUrl" to (item.artworkUrl ?: "")
                                        )
                                    ) else ApiClient.api.unlike(item.source, item.id)
                                }
                            }
                        }
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Like", tint = if (liked) Blue else TextSecondary, modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.width(8.dp))
                Row(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF1B2030)).border(1.dp, CardBorder, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color(0xFFB9C8FF), modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Flat", color = TextPrimary, fontSize = 11.sp)
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    Modifier.clip(RoundedCornerShape(50)).background(if (haptic) Color(0xFF24325C) else Color(0xFF1B2030)).border(1.dp, if (haptic) Blue else CardBorder, RoundedCornerShape(50)).clickable {
                        haptic = !haptic
                        SessionStore.vibration3d = haptic
                        Toast.makeText(context, if (haptic) "3D vibration on" else "3D vibration off", Toast.LENGTH_SHORT).show()
                    }.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Vibration, contentDescription = null, tint = if (haptic) Color(0xFFB9C8FF) else TextSecondary, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (haptic) "◉ 3D" else "○ 3D", color = TextPrimary, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF232A3B))) {
                Box(Modifier.fillMaxWidth(progress).height(4.dp).clip(RoundedCornerShape(4.dp)).background(Blue))
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth()) {
                Text(formatTime(state.positionMs), color = TextSecondary, fontSize = 11.sp)
                Text(if (state.isBuffering) "BUFFERING…" else "24-BIT  ·  HQ", color = Color(0xFF9DBBFF), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Text(formatTime(duration), color = TextSecondary, fontSize = 11.sp)
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                IconButton(onClick = { PlayerManager.toggleShuffle() }) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (state.shuffle) Blue else TextSecondary, modifier = Modifier.size(21.dp))
                }
                IconButton(onClick = { PlayerManager.previous() }) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = TextPrimary, modifier = Modifier.size(28.dp)) }
                Box(Modifier.size(64.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF4B7BFF), Color(0xFF3A55E8)))).clickable { PlayerManager.toggle() }, contentAlignment = Alignment.Center) {
                    Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play or pause", tint = Color.White, modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = { PlayerManager.next() }) { Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = TextPrimary, modifier = Modifier.size(28.dp)) }
                IconButton(onClick = { PlayerManager.cycleRepeat() }) {
                    Icon(if (state.repeatMode == 2) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", tint = if (state.repeatMode != 0) Blue else TextSecondary, modifier = Modifier.size(21.dp))
                }
            }
            state.errorMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Color(0xFF9DBBFF), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            val platformLinks = state.links
            if (!platformLinks.isNullOrEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("FULL SONG ON", color = TextSecondary, fontSize = 9.sp, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    platformLinks.forEach { (name, _) ->
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).background(Card)
                                .border(1.dp, CardBorder, RoundedCornerShape(50))
                                .clickable { PlayerManager.openFullSong(name) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                when (name) {
                                    "jiosaavn" -> "JioSaavn"
                                    "youtube" -> "YouTube"
                                    "spotify" -> "Spotify"
                                    "amazon" -> "Amazon Music"
                                    else -> name.replaceFirstChar { it.uppercase() }
                                },
                                color = TextPrimary, fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            SaavanCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Up Next", "Lyrics", "Notes").forEachIndexed { i, label ->
                            val active = tab == i
                            Row(
                                Modifier.clip(RoundedCornerShape(50)).background(if (active) Blue else Color.Transparent).clickable {
                                    tab = i
                                    if (i == 1) onOpenLyrics()
                                }.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (i == 0) {
                                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, tint = if (active) Color.White else TextSecondary, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(label, color = if (active) Color.White else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (state.upNext.isNotEmpty()) {
                        state.upNext.take(6).forEachIndexed { index, q ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(12.dp)).clickable { PlayerManager.play(q, state.upNext) }.padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Artwork(q.artworkUrl, 40.dp, 10.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(q.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                                    Text(q.artist ?: q.publisher ?: "Suggested", color = TextSecondary, fontSize = 11.sp, maxLines = 1)
                                }
                                Text(if (q.durationSeconds > 0) formatTime(q.durationSeconds * 1000L) else "Suggested", color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                    } else {
                        sampleQueue.forEach { q ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Artwork(null, 40.dp, 10.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(q.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    Text(q.artist, color = TextSecondary, fontSize = 11.sp)
                                }
                                Text(q.duration, color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeNowPlaying(state: NowPlaying, onBack: () -> Unit) {
    val context = LocalContext.current
    SaavanBackground {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1B2030)).border(1.dp, CardBorder, CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close player", tint = TextPrimary, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PLAYING FROM YOUTUBE", color = TextSecondary, fontSize = 9.sp, letterSpacing = 1.sp)
                    Text("Embedded Player", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.weight(1f))
                PillTag("YOUTUBE", Color(0xFFEF4444))
            }
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(20.dp)).background(Color.Black).border(1.dp, CardBorder, RoundedCornerShape(20.dp))
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.domStorageEnabled = true
                            webChromeClient = WebChromeClient()
                            webViewClient = WebViewClient()
                            loadUrl("https://www.youtube.com/embed/${state.id}?autoplay=1&playsinline=1&rel=0")
                        }
                    },
                    update = { web ->
                        val wanted = "https://www.youtube.com/embed/${state.id}?autoplay=1&playsinline=1&rel=0"
                        if (web.url != wanted) web.loadUrl(wanted)
                    },
                    onRelease = { web -> web.destroy() }
                )
            }
            Spacer(Modifier.height(16.dp))
            SaavanCard(Modifier.fillMaxWidth(), corner = 20.dp) {
                Column {
                    Text(state.title, color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(state.artist, color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Full song plays in the official YouTube embedded player. No audio is downloaded.", color = Color(0xFF9DBBFF), fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(50)).background(Blue).clickable {
                                val web = state.webUrl ?: "https://www.youtube.com/watch?v=${state.id}"
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(web))) }
                            }.padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) { Text("Open in YouTube", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(50)).background(Card).border(1.dp, CardBorder, RoundedCornerShape(50)).clickable(onClick = onBack).padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) { Text("Back", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Text("YouTube catalog: search, playlists and trending music use the official Data API.", color = TextSecondary, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
        }
    }
}

private val fallbackLyrics = listOf(
    "Silver drops fall across the crossing light," to 6000L,
    "Neon pools along the wet stone street," to 16000L,
    "Last train humming beneath our feet," to 28000L,
    "Midnight Kyoto fades into the rain." to 40000L,
    "Paper lanterns blur in amber glass," to 54000L,
    "Soft piano echoes through the pass," to 68000L,
    "Every frequency holds the night in place," to 82000L,
    "Until the morning clears the mist away." to 96000L,
)

private fun parseLrc(lrc: String): List<LyricsLine> {
    val out = mutableListOf<LyricsLine>()
    val regex = Regex("\\[(\\d{1,2}):(\\d{1,2})(?:[.:](\\d{1,3}))?]\\s*(.*)")
    lrc.lines().forEach { line ->
        val m = regex.find(line) ?: return@forEach
        val min = m.groupValues[1].toLongOrNull() ?: 0
        val sec = m.groupValues[2].toLongOrNull() ?: 0
        val fracRaw = m.groupValues[3]
        val ms = when (fracRaw.length) { 1 -> (fracRaw.toLongOrNull() ?: 0) * 100; 2 -> (fracRaw.toLongOrNull() ?: 0) * 10; 3 -> fracRaw.toLongOrNull() ?: 0; else -> 0 }
        val text = m.groupValues[4].trim()
        if (text.isNotEmpty()) out.add(LyricsLine(min * 60000 + sec * 1000 + ms, text))
    }
    return out.sortedBy { it.timeMs }
}

@Composable
fun LyricsScreen(onBack: () -> Unit) {
    val state by PlayerManager.state.collectAsState()
    var lines by remember { mutableStateOf<List<LyricsLine>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var synced by remember { mutableStateOf(false) }

    LaunchedEffect(state.title, state.artist) {
        loading = true
        error = null
        lines = emptyList()
        synced = false
        val durationSec = if (state.durationMs > 0) (state.durationMs / 1000).toInt() else null
        var foundSynced: List<LyricsLine>? = null
        var plainText: String? = null

        // 1. LRCLIB exact get
        runCatching { ApiClient.lyricsApi.get(state.artist, state.title, null, durationSec) }.getOrNull()?.let { res ->
            res.syncedLyrics?.let { parseLrc(it) }?.takeIf { it.isNotEmpty() }?.let { foundSynced = it }
            if (foundSynced == null) plainText = res.plainLyrics
        }
        // 2. LRCLIB search fallback
        if (foundSynced == null && plainText.isNullOrBlank()) {
            runCatching { ApiClient.lyricsApi.search(state.title, state.artist, null, durationSec) }.getOrNull()?.let { list ->
                val withSynced = list.firstOrNull { !it.syncedLyrics.isNullOrBlank() }
                if (withSynced != null) {
                    foundSynced = parseLrc(withSynced.syncedLyrics!!)
                } else {
                    plainText = list.firstOrNull()?.plainLyrics
                }
            }
        }
        // 3. lyrics.ovh fallback
        if (foundSynced == null && plainText.isNullOrBlank() && state.artist.isNotBlank()) {
            runCatching { ApiClient.secondaryLyricsApi.get(state.artist, state.title) }.getOrNull()?.lyrics?.let { plainText = it }
        }
        // 4. Saavan server lyrics fallback (itself tries LRCLIB then lyrics.ovh)
        if (foundSynced == null && plainText.isNullOrBlank()) {
            runCatching { ApiClient.api.serverLyrics(state.title, state.artist, null, durationSec) }.getOrNull()?.let { res ->
                res.syncedLyrics?.let { parseLrc(it) }?.takeIf { it.isNotEmpty() }?.let { foundSynced = it }
                if (foundSynced == null) plainText = res.plainLyrics
            }
        }

        if (foundSynced != null) {
            lines = foundSynced!!
            synced = true
        } else if (!plainText.isNullOrBlank()) {
            lines = plainText!!.lineSequence().filter { it.isNotBlank() }.mapIndexed { i, l ->
                LyricsLine((i * 4000).toLong(), l.trim())
            }.toList()
            synced = false
        } else {
            lines = emptyList()
            error = "No lyrics found for this track."
        }
        loading = false
    }

    val currentIndex = if (synced && lines.isNotEmpty()) lines.indexOfLast { it.timeMs <= state.positionMs }.coerceAtLeast(0) else -1
    val duration = if (state.durationMs > 0) state.durationMs else 258000L
    val progress = (state.positionMs.toFloat() / duration).coerceIn(0f, 1f)

    val listState = rememberLazyListState()
    LaunchedEffect(currentIndex, lines) {
        if (synced && currentIndex in lines.indices) {
            runCatching { listState.animateScrollToItem(currentIndex, scrollOffset = -40) }
        }
    }

    SaavanBackground {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1B2030)).border(1.dp, CardBorder, CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close lyrics", tint = TextPrimary, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(12.dp))
                Artwork(state.artworkUrl, 42.dp, 10.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(state.title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(state.artist, color = TextSecondary, fontSize = 12.sp)
                }
                PillTag(if (synced) "Synced" else "Plain", if (synced) Green else Color(0xFF9DBBFF))
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF12251F)).border(1.dp, Color(0xFF1F5F4A), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(if (synced) Green else Color(0xFF9DBBFF)))
                    Spacer(Modifier.width(6.dp))
                    Text(if (synced) "LIVE LYRICS  ·  TAP LINE TO SEEK" else "LYRICS  ·  TAP LINE TO SEEK", color = Color(0xFFB9E8D8), fontSize = 9.sp, letterSpacing = 0.6.sp)
                }
                Spacer(Modifier.weight(1f))
                Text(if (synced) "Synced" else "Plain", color = Color(0xFF9DBBFF), fontSize = 11.sp)
            }
            Spacer(Modifier.height(8.dp))
            if (loading) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Loading lyrics…", color = TextSecondary, fontSize = 12.sp)
                }
            } else if (lines.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(error ?: "No lyrics available.", color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
                    itemsIndexed(lines) { i, line ->
                        val active = synced && i == currentIndex
                        Text(
                            line.text,
                            color = if (active) Color.White else Color(0xFFD3DAEA),
                            fontSize = if (active) 17.sp else 15.sp,
                            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                            lineHeight = 23.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) Color(0xFF2A3F8F).copy(alpha = 0.55f) else Color.Transparent)
                                .border(if (active) 1.dp else 0.dp, if (active) Blue.copy(alpha = 0.6f) else Color.Transparent, RoundedCornerShape(14.dp))
                                .clickable { if (synced) PlayerManager.seekTo(line.timeMs) }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }
            SaavanCard(Modifier.fillMaxWidth(), corner = 24.dp) {
                Column {
                    Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF232A3B))) {
                        Box(Modifier.fillMaxWidth(progress).height(3.dp).clip(RoundedCornerShape(3.dp)).background(Lavender))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        Text(formatTime(state.positionMs), color = TextSecondary, fontSize = 11.sp)
                        Text(if (synced) "24-BIT  ·  SYNCED" else "24-BIT", color = Color(0xFF9DBBFF), fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        Text(formatTime(duration), color = TextSecondary, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                        Icon(Icons.Rounded.Favorite, contentDescription = "Like", tint = Blue, modifier = Modifier.size(20.dp))
                        IconButton(onClick = { PlayerManager.previous() }) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = TextPrimary, modifier = Modifier.size(26.dp)) }
                        Box(Modifier.size(56.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF4B7BFF), Color(0xFF3A55E8)))).clickable { PlayerManager.toggle() }, contentAlignment = Alignment.Center) {
                            Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play or pause", tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        IconButton(onClick = { PlayerManager.next() }) { Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = TextPrimary, modifier = Modifier.size(26.dp)) }
                        IconButton(onClick = { PlayerManager.toggleShuffle() }) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (state.shuffle) Blue else TextSecondary, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
