package com.saavan.music.data

import com.google.gson.annotations.SerializedName

data class OtpRequest(val phone: String)
data class OtpRequestBody(val phone: String, val otp: String, val requestId: Long? = null)
data class OtpRequestResponse(val requestId: Long = 0, val expiresIn: Int = 0, val otp: String? = null)
data class TokenResponse(
    val accessToken: String = "",
    val refreshToken: String = "",
    val tokenType: String = "Bearer",
    val expiresIn: Long = 0,
)
data class RefreshBody(val refreshToken: String)
data class MeResponse(val phone: String = "", val status: String = "")

data class ProfileResponse(
    val phone: String = "",
    val name: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val country: String = "India",
    val gender: String = "",
)
data class PreferencesResponse(val preferences: Map<String, Any> = emptyMap())
data class PreferencesBody(val preferences: Map<String, Any>)

data class Genre(val name: String, val subtitle: String = "")
data class GenresResponse(val count: Int = 0, val genres: List<Genre> = emptyList())
data class GenreSaveBody(val genres: List<String>)

data class CatalogItem(
    val source: String = "",
    val id: String = "",
    val title: String = "",
    val artist: String? = null,
    val album: String? = null,
    val publisher: String? = null,
    val artworkUrl: String? = null,
    val durationSeconds: Int = 0,
    val streamType: String? = null,
    val streamUrl: String? = null,
    val previewUrl: String? = null,
    val links: Map<String, String>? = null,
    val webUrl: String? = null,
    val feedUrl: String? = null,
    val kind: String? = null,
    val releaseDate: String? = null,
    val embedUrl: String? = null,
    val youtubeId: String? = null,
    val viewCount: Long? = null,
    val publishedAt: String? = null,
    val songCount: Int = 0,
    val episodeCount: Int = 0,
    val category: String? = null,
    val description: String? = null,
    val featured: Boolean? = null,
)
data class CatalogSearchResponse(
    val query: String = "",
    val count: Int = 0,
    val items: List<CatalogItem> = emptyList(),
    val apisTried: List<String>? = null,
)
data class PodcastResponse(val count: Int = 0, val items: List<CatalogItem> = emptyList())
data class CatalogPagedResponse(
    val provider: String = "",
    val type: String = "",
    val query: String = "",
    val page: Int = 1,
    val total: Int = 0,
    val count: Int = 0,
    val totalResults: Int = 0,
    val nextPageToken: String? = null,
    val items: List<CatalogItem> = emptyList(),
    val error: String? = null,
)
data class Episode(
    val id: String = "",
    val title: String = "",
    val description: String? = null,
    val audioUrl: String? = null,
    val durationSeconds: Int = 0,
    val publishedAt: String? = null,
    val artworkUrl: String? = null,
)
data class EpisodesResponse(val podcastId: String = "", val count: Int = 0, val items: List<Episode> = emptyList())
data class FeaturedResponse(val count: Int = 0, val items: List<CatalogItem> = emptyList())
data class PlayBody(
    val source: String,
    val id: String,
    val title: String,
    val artist: String? = null,
    val secondsPlayed: Int = 0,
)
data class SupportMessage(val id: Long = 0, val topic: String? = null, val message: String = "", val status: String? = null, val created_at: String? = null)
data class SupportBody(val topic: String, val message: String)
data class SimpleResponse(val ok: Boolean = true, val updated: Boolean = false, val saved: Boolean = false, val deleted: Boolean = false)
data class SettingsResponse(val settings: Map<String, String> = emptyMap())

data class PlaylistDto(val id: Long = 0, val name: String = "", val trackCount: Int = 0)
data class TrackDto(
    val id: Long = 0,
    val title: String = "",
    val artist: String = "",
    val album: String? = null,
    val durationSeconds: Int = 0,
    val streamUrl: String? = null,
)

data class LyricsResponse(val syncedLyrics: String? = null, val plainLyrics: String? = null, val source: String? = null, val found: Boolean? = null)
data class LyricsLine(val timeMs: Long, val text: String)

data class LikesResponse(val count: Int = 0, val items: List<CatalogItem> = emptyList())
data class ImportPlaylistResponse(
    val platform: String = "",
    val title: String = "",
    val query: String = "",
    val source: String = "saavan",
    val count: Int = 0,
    val items: List<CatalogItem> = emptyList(),
)
data class AppVersionResponse(
    val versionCode: Int = 0,
    val versionName: String = "",
    val apkUrl: String = "",
    val notes: String = "",
    val force: Boolean = false,
)
