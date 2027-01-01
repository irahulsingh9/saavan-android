package com.saavan.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import android.content.Context
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saavan.music.data.ApiClient
import com.saavan.music.data.CatalogItem
import com.saavan.music.data.Episode
import com.saavan.music.data.OfflineManager
import com.saavan.music.data.SessionStore
import com.saavan.music.data.UpdateManager
import com.saavan.music.player.PlayerManager
import com.saavan.music.ui.Artwork
import com.saavan.music.ui.BottomNav
import com.saavan.music.ui.BrandRow
import com.saavan.music.ui.EmptyState
import com.saavan.music.ui.MiniPlayer
import com.saavan.music.ui.PillTag
import com.saavan.music.ui.SaavanBackground
import com.saavan.music.ui.SaavanCard
import com.saavan.music.ui.SectionTitle
import com.saavan.music.ui.SegmentedMusicPodcast
import com.saavan.music.ui.theme.Blue
import com.saavan.music.ui.theme.Card
import com.saavan.music.ui.theme.CardBorder
import com.saavan.music.ui.theme.Green
import com.saavan.music.ui.theme.Lavender
import com.saavan.music.ui.theme.Purple
import com.saavan.music.ui.theme.TextPrimary
import com.saavan.music.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private val fallbackPicks = listOf(
    CatalogItem(source = "saavan", id = "1", title = "Rain on Shinjuku", artist = "Haruka Nakamura", durationSeconds = 258, streamType = "local"),
    CatalogItem(source = "saavan", id = "2", title = "Neon Echoes", artist = "Kiasmos", durationSeconds = 266, streamType = "local"),
)
private val fallbackPodcasts = listOf(
    "Figuring Out" to "Raj Shamani", "The Joe Rogan Experience" to "Joe Rogan", "Huberman Lab" to "Andrew Huberman",
    "The Diary Of A CEO" to "Steven Bartlett", "The Ranveer Show (TRS)" to "Ranveer Allahbadia", "Lex Fridman Podcast" to "Lex Fridman",
    "WTF is with Nikhil Kamath" to "Nikhil Kamath", "Call Her Daddy" to "Alex Cooper", "On Purpose" to "Jay Shetty", "All-In Podcast" to "Chamath & Team"
)

/** Plays a catalog item with dual-API fallback to official previews, then licensed platform links. */
private suspend fun playOrReport(item: CatalogItem, list: List<CatalogItem>, context: Context, onOpenPlayer: () -> Unit, onMessage: (String) -> Unit) {
    if (item.streamType == "embed" || item.source == "youtube") {
        if (PlayerManager.playYouTube(item)) onOpenPlayer() else onMessage("This YouTube item cannot play right now.")
        return
    }
    // Items without a direct stream (for example JioSaavn metadata-only results) resolve an
    // official 30s preview first so playback starts immediately instead of failing.
    var target = item
    if (item.streamType == "external" || item.streamUrl.isNullOrBlank()) {
        val q = listOfNotNull(item.artist, item.title).filter { it.isNotBlank() }.joinToString(" ")
        val alt = runCatching {
            ApiClient.api.itunesSearch(q, 5).items.firstOrNull { !it.previewUrl.isNullOrBlank() }
        }.getOrNull() ?: runCatching {
            ApiClient.directItunesApi.search(q, limit = 5).results.firstOrNull { it.previewUrl != null }?.toCatalogItem()
        }.getOrNull()
        if (alt != null) {
            target = item.copy(
                streamType = alt.streamType ?: "preview",
                streamUrl = alt.streamUrl ?: alt.previewUrl,
                previewUrl = alt.previewUrl ?: alt.streamUrl,
                artworkUrl = item.artworkUrl ?: alt.artworkUrl,
            )
        }
    }
    val playList = list.map { if (it.source == item.source && it.id == item.id) target else it }
    if (PlayerManager.play(target, playList)) { onOpenPlayer(); return }

    // Second API: iTunes official preview lookup using title + artist.
    val q = listOfNotNull(item.artist, item.title).filter { it.isNotBlank() }.joinToString(" ")
    val alternative = runCatching {
        ApiClient.api.itunesSearch(q, 5).items.firstOrNull { it.previewUrl != null }
    }.getOrNull() ?: runCatching {
        ApiClient.directItunesApi.search(q, limit = 5).results.firstOrNull { it.previewUrl != null }?.toCatalogItem()
    }.getOrNull()

    if (alternative != null && PlayerManager.play(alternative, listOf(alternative))) {
        onOpenPlayer()
        return
    }
    val link = item.links?.values?.firstOrNull { it.startsWith("https://") } ?: item.webUrl
    if (!link.isNullOrBlank()) {
        onMessage("Playing full track on the licensed platform.")
        ApiClient.openExternal(context, link)
    } else {
        onMessage("This track cannot play right now.")
    }
}

@Composable
fun HomeScreen(onTab: (String) -> Unit, onOpenPlayer: () -> Unit, onOpenLyrics: () -> Unit, onOpenCategories: () -> Unit) {
    var segment by remember { mutableStateOf(0) }
    var picks by remember { mutableStateOf<List<CatalogItem>>(emptyList()) }
    var featured by remember { mutableStateOf<List<CatalogItem>>(emptyList()) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val update by UpdateManager.update.collectAsState()

    LaunchedEffect(Unit) {
        runCatching { ApiClient.api.featured().items }.onSuccess { featured = it.filter { item -> !item.streamUrl.isNullOrBlank() || item.source == "youtube" } }
        runCatching { ApiClient.api.searchCatalog("lofi chill", "song", "jiosaavn", 6).items }.onSuccess { picks = it }
        UpdateManager.check()
    }

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            BrandRow(trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    update?.let { u ->
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(Blue.copy(alpha = 0.22f)).border(1.dp, Blue, CircleShape)
                                .clickable { UpdateManager.downloadAndInstall(context, u) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = "Update available", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    PillTag("24-BIT · HI-RES", Green)
                }
            })
            SegmentedMusicPodcast(segment) { segment = it; if (it == 1) onTab("podcasts") }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(12.dp))
                update?.let { u ->
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF1B2A4A)).border(1.dp, Blue, RoundedCornerShape(16.dp))
                            .clickable { UpdateManager.downloadAndInstall(context, u) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Notifications, contentDescription = null, tint = Blue, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Update available · v${u.versionName}", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Tap to download and install the new version.", color = TextSecondary, fontSize = 11.sp)
                        }
                        Text("Download", color = Color(0xFF9DBBFF), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                // Hero card: My Rhythm
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF3B2C86), Color(0xFF2A2F72), Color(0xFF1A2038))))
                        .border(1.dp, Color(0xFF3A3F7A), RoundedCornerShape(24.dp)).padding(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("FOR YOU  ·  EVENING", color = Color(0xFFC7D2FF), fontSize = 10.sp, letterSpacing = 1.sp)
                                Text("My Rhythm", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                                Text("Haruka Nakamura, Julian Mercer & Clara Vance", color = Color(0xFFC3CBE8), fontSize = 12.sp)
                            }
                            Box(Modifier.size(44.dp).clip(CircleShape).background(Blue).clickable { PlayerManager.toggle() }, contentAlignment = Alignment.Center) {
                                val st by PlayerManager.state.collectAsState()
                                Icon(if (st.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            listOf(42, 76, 42).forEachIndexed { i, s ->
                                Box(
                                    Modifier.size(s.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF2E3A6E), Color(0xFF6A3F8F), Color(0xFF1D2440)))),
                                    contentAlignment = Alignment.Center
                                ) { Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(0xFFB9C8FF), modifier = Modifier.size((s * 0.4f).dp)) }
                                if (i < 2) Spacer(Modifier.width(2.dp))
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF1B2140)).border(1.dp, Color(0xFF343C66), RoundedCornerShape(50)).clickable(onClick = onOpenLyrics).padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Synced Lyrics", color = TextPrimary, fontSize = 12.sp)
                            }
                            Row(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF1B2140)).border(1.dp, Color(0xFF343C66), RoundedCornerShape(50)).clickable(onClick = onOpenCategories).padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Tune Mix", color = TextPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                message?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFF9DBBFF), fontSize = 12.sp)
                }
                SectionTitle("Recently played", trailing = "See all")
                val recentPlays = SessionStore.recentPlays.take(4)
                if (recentPlays.isEmpty()) {
                    val recentItems = listOf("Rain on Shinjuku" to "Haruka Nakamura", "Golden Rhodes" to "Julian Mercer", "Blue Velvet Hour" to "Clara Vance", "Neon Echoes" to "Kiasmos")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentItems.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { (title, artist) ->
                                    Row(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color(0xFF141926)).border(1.dp, CardBorder, RoundedCornerShape(14.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Artwork(null, 38.dp, 9.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(title, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(artist, color = TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentPlays.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { item ->
                                    Row(
                                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color(0xFF141926)).border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                                            .clickable { scope.launch { playOrReport(item, recentPlays, context, onOpenPlayer) { message = it } } }.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Artwork(item.artworkUrl, 38.dp, 9.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(item.title, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(item.artist ?: item.source, color = TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
                SectionTitle("New releases", trailing = "See all")
                val newItems = if (featured.isNotEmpty()) featured.take(4) else picks.take(4)
                if (newItems.isEmpty() && picks.isEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf("Sunlit Atelier" to "Julian Mercer · 24-Bit", "Blue Velvet Hour" to "Clara Vance · FLAC").forEach { (t, a) ->
                            SaavanCard(Modifier.weight(1f), corner = 20.dp) {
                                Column {
                                    Box(Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Color(0xFF41507F), Color(0xFF7A5C9E), Color(0xFF2A2F4A)))))
                                    Spacer(Modifier.height(8.dp))
                                    Text(t, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(a, color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        newItems.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                row.forEach { item ->
                                    SaavanCard(Modifier.weight(1f), corner = 18.dp) {
                                        Column {
                                            Box {
                                                Artwork(item.artworkUrl, 140.dp, 14.dp, Modifier.fillMaxWidth())
                                                Box(Modifier.align(Alignment.BottomEnd).padding(8.dp).size(34.dp).clip(CircleShape).background(Blue).clickable {
                                                    scope.launch { playOrReport(item, newItems, context, onOpenPlayer) { message = it } }
                                                }, contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(20.dp))
                                                }
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(item.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Text(item.artist ?: item.source, color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
                SectionTitle("Hi-Res 24-Bit Picks", trailing = "Player")
                val hiRes = picks.ifEmpty { fallbackPicks }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    hiRes.take(6).forEach { item ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF141926)).border(1.dp, CardBorder, RoundedCornerShape(16.dp)).clickable {
                                scope.launch { playOrReport(item, hiRes, context, onOpenPlayer) { message = it } }
                            }.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Artwork(item.artworkUrl, 44.dp, 12.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${item.artist ?: "Unknown"} · ${if (item.source == "jiosaavn") "JioSaavn" else item.source.replaceFirstChar { it.uppercase() }}", color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = TextPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            MiniPlayer(onOpenPlayer)
            BottomNav("Home", onTab)
        }
    }
}

@Composable
fun SearchScreen(onTab: (String) -> Unit, onOpenPlayer: () -> Unit) {
    var segment by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("all") }
    var type by remember { mutableStateOf("song") }
    var results by remember { mutableStateOf<List<CatalogItem>>(emptyList()) }
    val (recent, setRecent) = remember { mutableStateOf(SessionStore.recentSearches) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun runSearch(q: String) {
        if (q.isBlank()) return
        scope.launch {
            loading = true
            message = null
            try {
                val res = ApiClient.api.searchCatalog(q, type, source, 25)
                // Music tab shows only music; Podcast tab shows only podcasts.
                results = if (type == "podcast") res.items.filter { it.kind == "podcast" || it.source == "itunes" }
                else res.items.filter { it.kind != "podcast" }
                if (res.items.isEmpty()) message = "No results from primary API. Try iTunes or Deezer above."
                SessionStore.addRecentSearch(q)
                setRecent(SessionStore.recentSearches)
            } catch (e: Exception) {
                message = "Search failed: ${e.message ?: "network error"}"
            } finally {
                loading = false
            }
        }
    }

    // Instant search: debounce 300ms then search automatically as user types
    LaunchedEffect(query) {
        if (query.isBlank()) {
            results = emptyList()
            message = null
            return@LaunchedEffect
        }
        kotlinx.coroutines.delay(300)
        runSearch(query)
    }

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            BrandRow()
            SegmentedMusicPodcast(segment) {
                segment = it
                type = if (it == 1) "podcast" else "song"
                if (it == 1) onTab("podcasts")
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(10.dp))
                Text("Search", color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                SaavanField(
                    query, { query = it },
                    if (type == "podcast") "Search podcasts, hosts, shows..." else "Artists, albums, genres, or tracks...",
                    leading = Icons.Rounded.Search,
                    trailing = {
                        if (query.isNotBlank()) IconButton(onClick = { runSearch(query) }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Search", tint = Blue)
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("all" to "All sources", "jiosaavn" to "JioSaavn", "itunes" to "iTunes", "deezer" to "Deezer", "youtube" to "YouTube").forEach { (key, label) ->
                        val active = source == key
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).background(if (active) Blue else Card).border(1.dp, if (active) Blue else CardBorder, RoundedCornerShape(50)).clickable { source = key; if (query.isNotBlank()) runSearch(query) }.padding(horizontal = 12.dp, vertical = 7.dp)
                        ) { Text(label, color = if (active) Color.White else TextSecondary, fontSize = 11.sp) }
                    }
                }
                if (loading) {
                    Spacer(Modifier.height(10.dp))
                    Text("Searching…", color = TextSecondary, fontSize = 12.sp)
                }
                message?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFF9DBBFF), fontSize = 12.sp)
                }
                if (results.isNotEmpty()) {
                    SectionTitle("Results", trailing = "${results.size} found")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        results.forEach { item ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF141926)).border(1.dp, CardBorder, RoundedCornerShape(14.dp)).clickable {
                                    scope.launch { playOrReport(item, results, context, onOpenPlayer) { message = it } }
                                }.padding(9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Artwork(item.artworkUrl, 46.dp, 11.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("${item.artist ?: item.publisher ?: ""} · ${sourceLabel(item.source)}", color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                PillTag(sourceLabel(item.source), when (item.source) { "youtube" -> Color(0xFFEF4444); else -> Blue })
                            }
                        }
                    }
                } else {
                    SectionTitle("Recent searches", trailing = "Clear", onTrailing = {
                        SessionStore.recentSearches = emptyList(); setRecent(emptyList())
                    })
                    if (recent.isEmpty()) EmptyState("No recent searches yet.")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recent.forEach { q ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color(0xFF141926)).border(1.dp, CardBorder, RoundedCornerShape(50)).clickable { query = q; runSearch(q) }.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.History, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(q, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Text("↗", color = TextSecondary, fontSize = 14.sp)
                            }
                        }
                    }
                }
                SectionTitle("Browse genres", trailing = "All 36")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple("Electronic", "♪", Color(0xFF2F6BFF)) to Triple("Jazz", "♫", Color(0xFF3B2C9E)),
                        Triple("Indie", "♪", Color(0xFF222A38)) to Triple("Ambient", "♫", Color(0xFF6D4FD8)),
                        Triple("Podcasts", "◉", Color(0xFF20283A)) to Triple("Bollywood", "♪", Color(0xFF28324A)),
                    ).forEach { (a, b) ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GenreTile(a.first, a.second, a.third, Modifier.weight(1f)) {
                                if (a.first == "Podcasts") onTab("podcasts") else { type = "song"; query = a.first; runSearch(a.first) }
                            }
                            GenreTile(b.first, b.second, b.third, Modifier.weight(1f)) {
                                type = "song"; query = b.first; runSearch(b.first)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            MiniPlayer(onOpenPlayer)
            BottomNav("Search", onTab)
        }
    }
}

private fun sourceLabel(source: String) = when (source) {
    "jiosaavn" -> "JioSaavn"
    "youtube" -> "YouTube"
    "itunes" -> "Podcast"
    else -> source.replaceFirstChar { it.uppercase() }
}

@Composable
private fun GenreTile(name: String, symbol: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.height(86.dp).clip(RoundedCornerShape(18.dp)).background(color).border(1.dp, CardBorder.copy(alpha = 0.7f), RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(14.dp)
    ) {
        Text(name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart))
        Box(Modifier.align(Alignment.BottomEnd).size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
            Text(symbol, color = Color.White, fontSize = 17.sp)
        }
    }
}

@Composable
fun LibraryScreen(onTab: (String) -> Unit, onOpenPlayer: () -> Unit) {
    var segment by remember { mutableStateOf(0) }
    var tab by remember { mutableStateOf(0) }
    var playlists by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var message by remember { mutableStateOf<String?>(null) }
    var importUrl by remember { mutableStateOf("") }
    var importing by remember { mutableStateOf(false) }
    var imported by remember { mutableStateOf<List<CatalogItem>>(emptyList()) }
    var importedTitle by remember { mutableStateOf("") }
    var offlineRefresh by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        runCatching { ApiClient.api.playlists() }.onSuccess { list -> playlists = list.map { it.name to "${it.trackCount} tracks · 24-Bit Lossless" } }
    }
    val display = playlists.ifEmpty {
        listOf("Midnight Kyoto" to "18 tracks · 24-Bit Lossless", "Sunlit Studio" to "14 tracks · Acoustic & Rhodes", "Glass Horizon" to "22 tracks · Electronic")
    }

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            BrandRow()
            SegmentedMusicPodcast(segment) { segment = it; if (it == 1) onTab("podcasts") }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("My Music", color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            scope.launch {
                                runCatching { ApiClient.api.createPlaylist(mapOf("name" to "My Playlist ${System.currentTimeMillis() % 1000}")) }
                                    .onSuccess { message = "Playlist created."; runCatching { ApiClient.api.playlists() }.onSuccess { l -> playlists = l.map { it.name to "${it.trackCount} tracks · 24-Bit Lossless" } } }
                                    .onFailure { message = "Login needed to create playlists." }
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White),
                        modifier = Modifier.height(40.dp)
                    ) { Text("+ New playlist", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                }
                Spacer(Modifier.height(12.dp))
                SaavanCard(Modifier.fillMaxWidth()) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Import & Local Sync", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text("Unified Library", color = Color(0xFF8FB0FF), fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Spotify", "YouTube", "Apple Music", "JioSaavn").forEach { label ->
                                Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF1C2233)).border(1.dp, CardBorder, RoundedCornerShape(50)).clickable { message = "Paste your $label playlist link below and tap Import." }.padding(horizontal = 12.dp, vertical = 7.dp)) {
                                    Text("+ $label", color = Color(0xFFC3CBE0), fontSize = 11.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        SaavanField(importUrl, { importUrl = it }, "Paste Spotify / YouTube / Apple Music / JioSaavn playlist link", leading = Icons.Rounded.Search)
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Imports stay inside Saavan catalog", color = TextSecondary, fontSize = 10.sp, modifier = Modifier.weight(1f))
                            Button(
                                onClick = {
                                    val link = importUrl.trim()
                                    if (link.isBlank()) { message = "Paste a playlist link first." }
                                    else scope.launch {
                                        importing = true
                                        message = null
                                        runCatching { ApiClient.api.importPlaylist(link) }
                                            .onSuccess { res ->
                                                imported = res.items
                                                importedTitle = res.title.ifBlank { res.platform.replaceFirstChar { it.uppercase() } }
                                                message = "Imported ${res.count} songs from ${res.platform.replaceFirstChar { it.uppercase() }} into Saavan."
                                            }
                                            .onFailure { message = "Import failed: ${it.message ?: "check the link"}" }
                                        importing = false
                                    }
                                },
                                enabled = !importing,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White),
                                modifier = Modifier.height(36.dp)
                            ) { Text(if (importing) "Importing…" else "Import", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                        }
                        if (imported.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Text("$importedTitle · ${imported.size} songs", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            imported.take(10).forEach { item ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF141926)).clickable {
                                        scope.launch { playOrReport(item, imported, context, onOpenPlayer) { message = it } }
                                    }.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Artwork(item.artworkUrl, 38.dp, 9.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(item.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(item.artist ?: "Saavan", color = TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = TextPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                message?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFF9DBBFF), fontSize = 12.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF3D3287), Color(0xFF2B3A7A), Color(0xFF1A2038))))
                        .border(1.dp, Color(0xFF3A3F7A), RoundedCornerShape(20.dp)).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(Blue), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Liked Songs", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("24 saved · 24-Bit Lossless", color = Color(0xFFC3CBE8), fontSize = 11.sp)
                    }
                    Box(Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f)).clickable {
                        val first = ApiClient.absoluteStreamUrl(CatalogItem(source = "saavan", id = "1", title = "Liked Songs")) ?: ""
                        if (first.isBlank()) message = "Liked songs play after you save tracks from the catalog."
                    }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play liked", tint = Color.White, modifier = Modifier.size(19.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Playlists", "Albums", "Artists", "Offline").forEachIndexed { i, label ->
                        val active = tab == i
                        Box(Modifier.clip(RoundedCornerShape(50)).background(if (active) Blue else Card).border(1.dp, if (active) Blue else CardBorder, RoundedCornerShape(50)).clickable { tab = i; if (i == 3) offlineRefresh++ }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text(label, color = if (active) Color.White else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (tab == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        display.forEachIndexed { i, (name, sub) ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF141926)).border(1.dp, CardBorder, RoundedCornerShape(18.dp)).clickable { message = "$name opened." }.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Artwork(null, 48.dp, 50.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    Text(sub, color = TextSecondary, fontSize = 11.sp)
                                }
                                Text("›", color = TextSecondary, fontSize = 20.sp)
                            }
                        }
                    }
                } else if (tab == 3) {
                    val offlineItems = remember(offlineRefresh) { OfflineManager.list() }
                    if (offlineItems.isEmpty()) {
                        EmptyState("No offline songs yet. Open a song in the player and tap the download icon.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            offlineItems.forEach { item ->
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF141926)).border(1.dp, CardBorder, RoundedCornerShape(16.dp)).clickable {
                                        scope.launch { playOrReport(item, offlineItems, context, onOpenPlayer) { message = it } }
                                    }.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Artwork(item.artworkUrl, 42.dp, 10.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(item.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Offline · ${item.artist ?: ""}", color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = TextPrimary, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                } else {
                    EmptyState("No ${listOf("albums", "artists")[tab - 1]} saved yet.")
                }
                Spacer(Modifier.height(16.dp))
            }
            MiniPlayer(onOpenPlayer)
            BottomNav("Library", onTab)
        }
    }
}

@Composable
fun PodcastsScreen(onTab: (String) -> Unit, onOpenPlayer: () -> Unit) {
    var segment by remember { mutableStateOf(1) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All Top 50") }
    var podcasts by remember { mutableStateOf<List<CatalogItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }
    var episodesFor by remember { mutableStateOf<CatalogItem?>(null) }
    var episodes by remember { mutableStateOf<List<Episode>>(emptyList()) }
    var episodesLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun load(q: String = "") {
        scope.launch {
            loading = true
            message = null
            try {
                podcasts = ApiClient.api.podcasts(q, 50).items.filter { it.kind != "song" }
                if (podcasts.isEmpty() && q.isBlank()) message = "No podcasts loaded. Check your connection."
            } catch (e: Exception) {
                message = "Could not load podcasts: ${e.message ?: "network error"}"
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { load() }

    fun openEpisodes(p: CatalogItem) {
        episodesFor = p
        episodes = emptyList()
        scope.launch {
            episodesLoading = true
            try {
                episodes = ApiClient.api.episodes(p.id, if (p.source == "itunes") "itunes" else "auto").items
            } catch (e: Exception) {
                message = "Episodes could not load: ${e.message ?: "network error"}"
            } finally {
                episodesLoading = false
            }
        }
    }

    val heroPodcast = podcasts.firstOrNull()
    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            BrandRow(trailing = { PillTag("GLOBAL · 50", Blue) })
            SegmentedMusicPodcast(segment) { segment = it; if (it == 0) onTab("home") }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(10.dp))
                Text("World Top 50\nPodcasts", color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
                Spacer(Modifier.height(6.dp))
                Text("Top podcasters worldwide, featuring India's #1 Raj Shamani", color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                // Hero podcast
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF3B2C86), Color(0xFF2A2F72), Color(0xFF161B2E))))
                        .border(1.dp, Color(0xFF3A3F7A), RoundedCornerShape(22.dp)).padding(14.dp)
                ) {
                    Column {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PillTag("INDIA #1 · GLOBAL TOP", Color(0xFF8B7BF7))
                            PillTag("YOUTUBE", Blue)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Artwork(null, 64.dp, 32.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(heroPodcast?.title ?: "Figuring Out", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(heroPodcast?.publisher ?: heroPodcast?.artist ?: "Raj Shamani", color = Color(0xFFC3CBE8), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${heroPodcast?.category ?: "Top chart"} · ${heroPodcast?.episodeCount ?: 0} episodes", color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Box(Modifier.size(44.dp).clip(CircleShape).background(Blue).clickable {
                                val first = podcasts.firstOrNull() ?: CatalogItem(source = "itunes", id = "", title = "Figuring Out", publisher = "Raj Shamani")
                                openEpisodes(first)
                            }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SaavanField(query, { query = it }, "Search Raj Shamani, Joe Rogan, Huberman...", leading = Icons.Rounded.Search, trailing = {
                    IconButton(onClick = { load(query) }) { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Blue) }
                })
                Spacer(Modifier.height(10.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All Top 50", "India", "YouTube").forEach { f ->
                        val active = filter == f
                        Box(Modifier.clip(RoundedCornerShape(50)).background(if (active) Blue else Card).border(1.dp, if (active) Blue else CardBorder, RoundedCornerShape(50)).clickable {
                            filter = f
                            if (f == "YouTube") load("youtube podcast") else if (f == "India") load("india podcast") else load(query)
                        }.padding(horizontal = 14.dp, vertical = 8.dp)) { Text(f, color = if (active) Color.White else TextSecondary, fontSize = 11.sp) }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Top 50 Podcasters", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(if (podcasts.isNotEmpty()) "${podcasts.size} shows" else "50 shows", color = TextSecondary, fontSize = 11.sp)
                }
                message?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFF9DBBFF), fontSize = 12.sp)
                }
                Spacer(Modifier.height(10.dp))
                if (loading) EmptyState("Loading podcasts…")
                val list = if (podcasts.isNotEmpty()) podcasts else fallbackPodcasts.map { (t, a) -> CatalogItem(source = "sample", id = "", title = t, publisher = a) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    list.take(50).forEachIndexed { i, p ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF141926)).border(1.dp, CardBorder, RoundedCornerShape(14.dp)).clickable { openEpisodes(p) }.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#${i + 1}", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.width(30.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(p.publisher ?: p.artist ?: providerName(p.source), color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Box(Modifier.size(30.dp).clip(CircleShape).background(Color(0xFF20283A)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color(0xFFB9C8FF), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            // Episodes panel
            episodesFor?.let { p ->
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF141926)).border(1.dp, Blue.copy(alpha = 0.5f), RoundedCornerShape(18.dp)).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(if (episodesLoading) "Loading episodes…" else "${episodes.size} episodes", color = TextSecondary, fontSize = 11.sp)
                        }
                        IconButton(onClick = { episodesFor = null }) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary) }
                    }
                    episodes.take(6).forEach { ep ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(10.dp)).clickable {
                                if (ep.audioUrl.isNullOrBlank()) message = "This episode has no audio URL." else { PlayerManager.playEpisode(ep, p.artworkUrl, p.publisher ?: p.artist ?: ""); onOpenPlayer() }
                            }.padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Blue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(ep.title, color = TextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(if (ep.durationSeconds > 0) "${ep.durationSeconds / 60}m" else "", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }
            MiniPlayer(onOpenPlayer)
            BottomNav("Home", onTab)
        }
    }
}

private fun providerName(source: String) = when (source) {
    "itunes" -> "Podcast · iTunes"
    "youtube" -> "YouTube"
    "jiosaavn" -> "JioSaavn"
    else -> source.replaceFirstChar { it.uppercase() }
}
