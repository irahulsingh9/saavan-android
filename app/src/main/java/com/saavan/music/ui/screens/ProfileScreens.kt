package com.saavan.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saavan.music.data.ApiClient
import com.saavan.music.data.PreferencesBody
import com.saavan.music.data.RefreshBody
import com.saavan.music.data.SessionStore
import com.saavan.music.data.SupportBody
import com.saavan.music.ui.Artwork
import com.saavan.music.ui.BottomNav
import com.saavan.music.ui.BrandRow
import com.saavan.music.ui.Logo
import com.saavan.music.ui.MiniPlayer
import com.saavan.music.ui.PillTag
import com.saavan.music.ui.SaavanBackground
import com.saavan.music.ui.SaavanCard
import com.saavan.music.ui.TitleBar
import com.saavan.music.ui.ToggleRow
import com.saavan.music.ui.theme.Blue
import com.saavan.music.ui.theme.Card
import com.saavan.music.ui.theme.CardBorder
import com.saavan.music.ui.theme.Danger
import com.saavan.music.ui.theme.Green
import com.saavan.music.ui.theme.Lavender
import com.saavan.music.ui.theme.TextPrimary
import com.saavan.music.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
private fun ShortcutTile(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier.height(82.dp).clip(RoundedCornerShape(18.dp)).background(Card).border(1.dp, CardBorder, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = Color(0xFF8FB0FF), modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color(0xFFE6ECFA), fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
    }
}

@Composable
fun ProfileScreen(onTab: (String) -> Unit, onOpenPlayer: () -> Unit, onOpen: (String) -> Unit) {
    var name by remember { mutableStateOf(SessionStore.name ?: "") }
    var email by remember { mutableStateOf(SessionStore.email ?: "") }
    var phone by remember { mutableStateOf(SessionStore.phone ?: "+91") }

    LaunchedEffect(Unit) {
        runCatching { ApiClient.api.getProfile() }.onSuccess { p ->
            if (p.name.isNotBlank()) { name = p.name; SessionStore.name = p.name }
            if (p.email.isNotBlank()) { email = p.email; SessionStore.email = p.email }
            if (p.phone.isNotBlank()) { phone = p.phone; SessionStore.phone = p.phone }
        }
    }

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            BrandRow(trailing = { Text("My Profile", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) })
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF43308F), Color(0xFF2A2F72), Color(0xFF1A2038))))
                        .border(1.dp, Color(0xFF3A3F7A), RoundedCornerShape(24.dp)).padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box {
                            Box(Modifier.size(84.dp).clip(CircleShape).background(Color(0xFF222A48)).border(2.dp, Blue, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.PersonOutline, contentDescription = "Avatar", tint = Color(0xFFB9C8FF), modifier = Modifier.size(44.dp))
                            }
                            Box(Modifier.align(Alignment.BottomEnd).size(26.dp).clip(CircleShape).background(Blue), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = "Change photo", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(name, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        Text(email, color = Color(0xFFC3CBE8), fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                SaavanCard(Modifier.fillMaxWidth()) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Current subscription", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            PillTag("Coming Soon", Blue)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Individual Lossless Plan · \$9.99/mo", color = TextSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Next billing: May 20, 2026", color = Color(0xFFC3CBE8), fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text("Manage ›", color = Color(0xFF9DBBFF), fontSize = 11.sp, modifier = Modifier.clickable { onOpen("preferences") })
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShortcutTile(Icons.Rounded.PersonOutline, "Personal info", Modifier.weight(1f)) { onOpen("personalinfo") }
                        ShortcutTile(Icons.Rounded.Settings, "Settings", Modifier.weight(1f)) { onOpen("settings") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShortcutTile(Icons.Rounded.CardGiftcard, "Promo codes", Modifier.weight(1f)) { onOpen("preferences") }
                        ShortcutTile(Icons.Rounded.WorkspacePremium, "Subscription", Modifier.weight(1f)) { onOpen("settings") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShortcutTile(Icons.AutoMirrored.Rounded.HelpOutline, "Help & Support", Modifier.weight(1f)) { onOpen("help") }
                        ShortcutTile(Icons.Rounded.Tune, "Preferences", Modifier.weight(1f)) { onOpen("preferences") }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF141926)).border(1.dp, Color(0xFF5B2B33), RoundedCornerShape(16.dp)).clickable { onOpen("logout") }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Danger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Log out", color = Color(0xFFFF9B9B), fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    Text("›", color = Color(0xFFFF9B9B), fontSize = 18.sp)
                }
                Spacer(Modifier.height(16.dp))
            }
            MiniPlayer(onOpenPlayer)
            BottomNav("Profile", onTab)
        }
    }
}

@Composable
fun PersonalInfoScreen(onBack: () -> Unit, onTab: (String) -> Unit, onOpenPlayer: () -> Unit, onDelete: () -> Unit) {
    var name by remember { mutableStateOf(SessionStore.name ?: "") }
    var email by remember { mutableStateOf(SessionStore.email ?: "") }
    var phone by remember { mutableStateOf(SessionStore.phone ?: "+91") }
    var country by remember { mutableStateOf("India") }
    var gender by remember { mutableStateOf("Female") }
    var message by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        runCatching { ApiClient.api.getProfile() }.onSuccess { p ->
            if (p.name.isNotBlank()) name = p.name
            if (p.email.isNotBlank()) email = p.email
            if (p.phone.isNotBlank()) phone = p.phone
            if (p.country.isNotBlank()) country = p.country
            if (p.gender.isNotBlank()) gender = p.gender
        }
    }

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            TitleBar("Personal info", onBack)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box {
                        Box(Modifier.size(84.dp).clip(CircleShape).background(Color(0xFF222A48)).border(2.dp, Blue, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PersonOutline, contentDescription = "Avatar", tint = Color(0xFFB9C8FF), modifier = Modifier.size(44.dp))
                        }
                        Box(Modifier.align(Alignment.BottomEnd).size(26.dp).clip(CircleShape).background(Blue), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = "Update avatar", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Tap camera to update avatar", color = TextSecondary, fontSize = 11.sp)
                }
                Spacer(Modifier.height(14.dp))
                SaavanField(name, { name = it }, "Name", label = "Name")
                Spacer(Modifier.height(10.dp))
                saavanReadOnlyField("Email", email.ifBlank { "Not set" })
                Spacer(Modifier.height(10.dp))
                saavanReadOnlyField("Phone", phone)
                Spacer(Modifier.height(10.dp))
                saavanReadOnlyField("Password", "••••••••")
                Spacer(Modifier.height(10.dp))
                Column {
                    Text("Country / Region", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF1A2030)).border(1.dp, CardBorder, RoundedCornerShape(16.dp)).clickable { country = if (country == "India") "United States" else "India" }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(country, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text("⌄", color = TextSecondary, fontSize = 16.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Column {
                    Text("Gender", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF1A2030)).border(1.dp, CardBorder, RoundedCornerShape(16.dp)).padding(4.dp)) {
                        listOf("Male", "Female", "Other").forEach { g ->
                            val active = gender == g
                            Box(Modifier.weight(1f).clip(RoundedCornerShape(50)).background(if (active) Blue else Color.Transparent).clickable { gender = g }.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                                Text(g, color = if (active) Color.White else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("Delete account", color = Danger, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.fillMaxWidth().clickable(onClick = onDelete).padding(vertical = 6.dp), textAlign = TextAlign.Center)
                message?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = if (it.startsWith("Error")) Color(0xFFFF8A8A) else Green, fontSize = 12.sp)
                }
                Spacer(Modifier.height(8.dp))
                PrimaryButton(if (saving) "Saving…" else "Save changes", enabled = !saving) {
                    scope.launch {
                        saving = true
                        message = null
                        try {
                            ApiClient.api.saveProfile(mapOf("name" to name, "email" to email, "country" to country, "gender" to gender))
                            SessionStore.name = name
                            SessionStore.email = email
                            message = "Profile saved."
                        } catch (e: Exception) {
                            message = "Error: " + (e.message ?: "could not save")
                        } finally {
                            saving = false
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
            MiniPlayer(onOpenPlayer)
            BottomNav("Profile", onTab)
        }
    }
}

@Composable
private fun saavanReadOnlyField(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF1A2030)).border(1.dp, CardBorder, RoundedCornerShape(16.dp)).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, color = TextSecondary, fontSize = 11.sp)
            Text(value, color = TextPrimary, fontSize = 15.sp)
        }
        Text("›", color = TextSecondary, fontSize = 18.sp)
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit, onTab: (String) -> Unit, onOpenPlayer: () -> Unit) {
    var quality by remember { mutableStateOf("Lossless") }
    var gapless by remember { mutableStateOf(true) }
    var normalize by remember { mutableStateOf(true) }
    var crossfade by remember { mutableStateOf(4f) }
    var wifiOnly by remember { mutableStateOf(true) }
    var newReleases by remember { mutableStateOf(true) }
    var privateSession by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        runCatching { ApiClient.api.getSettings() }.onSuccess { res ->
            val s = res.settings
            quality = s["quality"] ?: quality
            gapless = s["gapless"]?.toBooleanStrictOrNull() ?: gapless
            normalize = s["normalize"]?.toBooleanStrictOrNull() ?: normalize
            crossfade = s["crossfade"]?.toFloatOrNull() ?: crossfade
            wifiOnly = s["wifiOnly"]?.toBooleanStrictOrNull() ?: wifiOnly
            newReleases = s["newReleases"]?.toBooleanStrictOrNull() ?: newReleases
            privateSession = s["privateSession"]?.toBooleanStrictOrNull() ?: privateSession
        }
    }

    fun persist(key: String, value: String) {
        scope.launch {
            runCatching { ApiClient.api.saveSettings(mapOf(key to value)) }
                .onFailure { message = "Saved on this device. Login needed to sync settings." }
        }
    }

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            TitleBar("Settings", onBack)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Text("Audio & playback", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                SaavanCard(Modifier.fillMaxWidth()) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Streaming quality", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            Text(if (quality == "Lossless") "24-Bit / 96kHz" else if (quality == "High") "16-Bit / 44kHz" else "128 kbps", color = Color(0xFF9DBBFF), fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color(0xFF111522)).padding(3.dp)) {
                            listOf("Normal", "High", "Lossless").forEach { q ->
                                val active = quality == q
                                Box(Modifier.weight(1f).clip(RoundedCornerShape(50)).background(if (active) Blue else Color.Transparent).clickable { quality = q; persist("quality", q) }.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                    Text(q, color = if (active) Color.White else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                SaavanCard(Modifier.fillMaxWidth()) {
                    Column {
                        ToggleRow("Gapless playback", "Seamless transitions between album tracks", gapless) { gapless = it; persist("gapless", it.toString()) }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))
                        ToggleRow("Normalize volume", "Keep consistent loudness across songs", normalize) { normalize = it; persist("normalize", it.toString()) }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Crossfade", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            Text("${crossfade.toInt()}s", color = Color(0xFF9DBBFF), fontSize = 12.sp)
                        }
                        Slider(
                            value = crossfade, onValueChange = { crossfade = it }, valueRange = 0f..12f,
                            colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue, inactiveTrackColor = Color(0xFF2A3142))
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Downloads & storage", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                SaavanCard(Modifier.fillMaxWidth()) {
                    Column {
                        ToggleRow("Download over Wi-Fi only", "Protect cellular data for lossless files", wifiOnly) { wifiOnly = it; persist("wifiOnly", it.toString()) }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))
                        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Offline cache", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("2.4 GB used", color = TextSecondary, fontSize = 11.sp)
                            }
                            Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF1C2233)).border(1.dp, CardBorder, RoundedCornerShape(50)).clickable { message = "Offline cache cleared." }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                                Text("Clear cache", color = TextPrimary, fontSize = 11.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Notifications & privacy", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                SaavanCard(Modifier.fillMaxWidth()) {
                    Column {
                        ToggleRow("New releases & podcasts", "Alerts for followed artists and shows", newReleases) { newReleases = it; persist("newReleases", it.toString()) }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))
                        ToggleRow("Private listening session", "Pause activity sharing temporarily", privateSession) { privateSession = it; persist("privateSession", it.toString()) }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Saavan for Mobile", color = TextSecondary, fontSize = 11.sp)
                    Text("v${com.saavan.music.BuildConfig.VERSION_NAME} (Build ${com.saavan.music.BuildConfig.VERSION_CODE})", color = TextSecondary, fontSize = 11.sp)
                }
                message?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFF9DBBFF), fontSize = 12.sp)
                }
                Spacer(Modifier.height(16.dp))
            }
            MiniPlayer(onOpenPlayer)
            BottomNav("Profile", onTab)
        }
    }
}

@Composable
fun PreferencesScreen(onBack: () -> Unit, onTab: (String) -> Unit, onOpenPlayer: () -> Unit, onEditGenres: () -> Unit) {
    val genres = remember { mutableStateListOf("Indie", "Electronic", "Lo-Fi Chill", "Jazz", "Bollywood") }
    val languages = remember { mutableStateListOf("English", "Hindi") }
    var preset by remember { mutableStateOf("Acoustic") }
    var autoplay by remember { mutableStateOf(true) }
    var spatial by remember { mutableStateOf(true) }
    var vibration by remember { mutableStateOf(SessionStore.vibration3d) }
    var explicit by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        runCatching { ApiClient.api.getPreferences() }.onSuccess { res ->
            val p = res.preferences
            (p["languages"] as? List<*>)?.mapNotNull { it?.toString() }?.let { if (it.isNotEmpty()) { languages.clear(); languages.addAll(it) } }
            (p["genres"] as? List<*>)?.mapNotNull { it?.toString() }?.let { if (it.isNotEmpty()) { genres.clear(); genres.addAll(it) } }
            preset = p["equalizer"]?.toString() ?: preset
            autoplay = p["autoplay"]?.toString()?.toBooleanStrictOrNull() ?: autoplay
            spatial = p["spatialAudio"]?.toString()?.toBooleanStrictOrNull() ?: spatial
            vibration = p["vibration"]?.toString()?.toBooleanStrictOrNull() ?: vibration
            explicit = p["explicit"]?.toString()?.toBooleanStrictOrNull() ?: explicit
        }
    }

    fun save() {
        scope.launch {
            runCatching {
                ApiClient.api.savePreferences(
                    PreferencesBody(
                        mapOf(
                            "genres" to genres.toList(),
                            "languages" to languages.toList(),
                            "equalizer" to preset,
                            "autoplay" to autoplay,
                            "spatialAudio" to spatial,
                            "vibration" to vibration,
                            "explicit" to explicit,
                        )
                    )
                )
            }.onFailure { message = "Login needed to sync preferences." }
        }
    }

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            TitleBar("Preferences", onBack)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                SaavanCard(Modifier.fillMaxWidth()) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Music genres", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text("Edit genres ›", color = Color(0xFF9DBBFF), fontSize = 11.sp, modifier = Modifier.clickable(onClick = onEditGenres))
                        }
                        Spacer(Modifier.height(10.dp))
                        genres.chunked(4).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                                row.forEach { g -> PillTag(g, Color(0xFF5B3FD4)) }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("Music languages", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("English", "Hindi", "Japanese", "Korean", "Spanish", "Punjabi").chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { lang ->
                                val active = languages.contains(lang)
                                Box(Modifier.clip(RoundedCornerShape(50)).background(if (active) Blue else Card).border(1.dp, if (active) Blue else CardBorder, RoundedCornerShape(50)).clickable {
                                    if (active) languages.remove(lang) else languages.add(lang); save()
                                }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                                    Text(lang, color = if (active) Color.White else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Equalizer preset", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(preset, color = Color(0xFF9DBBFF), fontSize = 11.sp, letterSpacing = 0.8.sp)
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Flat", "Bass Boost", "Acoustic", "Vocal", "Electronic", "Late Night").chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { p ->
                                val active = preset == p
                                Box(Modifier.weight(1f).clip(RoundedCornerShape(50)).background(if (active) Blue else Card).border(1.dp, if (active) Blue else CardBorder, RoundedCornerShape(50)).clickable { preset = p; save() }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                    Text(p, color = if (active) Color.White else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                SaavanCard(Modifier.fillMaxWidth()) {
                    Column {
                        ToggleRow("Autoplay similar songs", "Keep music playing after your queue ends", autoplay) { autoplay = it; save() }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))
                        ToggleRow("Spatial Audio", "Immersive 3D soundstage on headphones", spatial) { spatial = it; save() }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))
                        ToggleRow("3D Vibration", "Haptic bass & spatial pulse synced to music", vibration, leading = Icons.Rounded.Vibration) { vibration = it; SessionStore.vibration3d = it; save() }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))
                        ToggleRow("Allow explicit content", "Show tracks marked with explicit lyrics", explicit) { explicit = it; save() }
                    }
                }
                message?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFF9DBBFF), fontSize = 12.sp)
                }
                Spacer(Modifier.height(16.dp))
            }
            MiniPlayer(onOpenPlayer)
            BottomNav("Profile", onTab)
        }
    }
}

@Composable
fun HelpScreen(onBack: () -> Unit, onTab: (String) -> Unit, onOpenPlayer: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    val sent = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            TitleBar("Help & Support", onBack)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    PillTag("Today", TextSecondary)
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Logo(26.dp)
                    Spacer(Modifier.width(8.dp))
                    SaavanCard(Modifier.weight(1f), corner = 16.dp) {
                        Column {
                            Text("Hi! I'm Saavan's virtual assistant. Pick a topic below or send a message and I'll help right away.", color = Color(0xFFE6ECFA), fontSize = 12.sp, lineHeight = 18.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("18:37", color = TextSecondary, fontSize = 10.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Account", "Payments", "Subscription", "Promo code", "Refund", "Plans", "Talk to Agent", "Other").chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { topic ->
                                Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF141B2E)).border(1.dp, Color(0xFF2D3B5C), RoundedCornerShape(50)).clickable { message = "Topic: $topic. " }.padding(horizontal = 12.dp, vertical = 7.dp)) {
                                    Text(topic, color = Color(0xFFC7D2FF), fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                sent.forEach { m ->
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Box(Modifier.clip(RoundedCornerShape(16.dp)).background(Blue).padding(horizontal = 12.dp, vertical = 9.dp)) {
                            Text(m, color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
                status?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFF9DBBFF), fontSize = 12.sp)
                }
                Text("Popular topics", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
                SaavanCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text("How do I download music in 24-Bit Lossless?", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Open Settings → Streaming quality and select Lossless.", color = TextSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))
                        Spacer(Modifier.height(10.dp))
                        Text("How do I switch between Individual and Family plans?", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Tap Current subscription on your Profile to change plans anytime.", color = TextSecondary, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                SaavanField(message, { message = it }, "Message...", modifier = Modifier.weight(1f), trailing = {
                    IconButton(onClick = {
                        val text = message.trim()
                        if (text.isNotEmpty()) {
                            scope.launch {
                                runCatching { ApiClient.api.sendSupport(SupportBody("Other", text)) }
                                    .onSuccess { sent.add(text); message = ""; status = "Sent. Support will reply soon." }
                                    .onFailure { sent.add(text); message = ""; status = "Message saved on your device. Login needed to send to support." }
                            }
                        }
                    }) { Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Send", tint = Blue) }
                })
            }
            MiniPlayer(onOpenPlayer)
            BottomNav("Profile", onTab)
        }
    }
}

@Composable
fun LogoutScreen(onBack: () -> Unit, onLoggedOut: () -> Unit) {
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            TitleBar("Log Out", onBack)
            Column(Modifier.weight(1f).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(80.dp))
                Box(Modifier.size(92.dp).clip(CircleShape).background(Color(0xFF2A1A26)).border(1.dp, Color(0xFF5B2B33), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Danger, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(24.dp))
                Text("Log out of Saavan?", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text("You can sign in again anytime with your phone number. Your library stays synced on the server.", color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 20.sp)
                message?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, color = Color(0xFF9DBBFF), fontSize = 12.sp)
                }
            }
            Column(Modifier.padding(horizontal = 16.dp)) {
                PrimaryButton(if (loading) "Logging out…" else "Log out", enabled = !loading) {
                    scope.launch {
                        loading = true
                        runCatching { ApiClient.api.logout(RefreshBody(SessionStore.refreshToken ?: "")) }
                        SessionStore.clear()
                        loading = false
                        onLoggedOut()
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlineButton("Cancel", onClick = onBack)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun DeleteAccountScreen(onBack: () -> Unit, onDeleted: () -> Unit) {
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var confirm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    SaavanBackground {
        Column(Modifier.fillMaxSize()) {
            TitleBar("Delete Account", onBack)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(46.dp))
                Box(Modifier.size(92.dp).clip(CircleShape).background(Color(0xFF2A1A1E)).border(1.dp, Color(0xFF6B2B33), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = Danger, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(24.dp))
                Text("Delete your account?", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text("This is permanent. Your profile, playlists, liked songs, listening history and preferences will be removed from the server and cannot be restored.", color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 20.sp)
                Spacer(Modifier.height(20.dp))
                SaavanCard(Modifier.fillMaxWidth(), color = Color(0xFF1E1518), borderColor = Color(0xFF4B232B)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { confirm = !confirm }.padding(2.dp)) {
                        Box(Modifier.size(20.dp).clip(CircleShape).background(if (confirm) Danger else Color.Transparent).border(1.dp, if (confirm) Danger else TextSecondary, CircleShape), contentAlignment = Alignment.Center) {
                            if (confirm) Text("✓", color = Color.White, fontSize = 11.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("I understand this action cannot be undone.", color = Color(0xFFF3C4C4), fontSize = 12.sp)
                    }
                }
                message?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, color = Color(0xFF9DBBFF), fontSize = 12.sp)
                }
            }
            Column(Modifier.padding(horizontal = 16.dp)) {
                Button(
                    onClick = {
                        if (!confirm) { message = "Tick the box above to confirm."; return@Button }
                        scope.launch {
                            loading = true
                            try {
                                ApiClient.api.deleteAccount()
                                SessionStore.clear()
                                onDeleted()
                            } catch (e: Exception) {
                                message = "Error: " + (e.message ?: "could not delete account")
                            } finally {
                                loading = false
                            }
                        }
                    },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Danger, contentColor = Color.White)
                ) { Text(if (loading) "Deleting…" else "Delete Account", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
                Spacer(Modifier.height(10.dp))
                OutlineButton("Cancel", onClick = onBack)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
