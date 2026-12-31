package com.saavan.music.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** All app server endpoints. Base URL comes from BuildConfig.API_BASE_URL. */
interface SaavanApi {

    // Auth
    @POST("auth/otp/request")
    suspend fun requestOtp(@Body body: OtpRequest): OtpRequestResponse

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body body: OtpRequestBody): TokenResponse

    @POST("auth/google")
    suspend fun googleSignIn(@Body body: Map<String, String>): TokenResponse

    @POST("auth/facebook")
    suspend fun facebookSignIn(@Body body: Map<String, String>): TokenResponse

    @POST("auth/token/refresh")
    suspend fun refresh(@Body body: RefreshBody): TokenResponse

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshBody): SimpleResponse

    @GET("auth/me")
    suspend fun me(): MeResponse

    @POST("auth/account/delete")
    suspend fun deleteAccount(): SimpleResponse

    // Profile / personal info
    @GET("api/user/profile")
    suspend fun getProfile(): ProfileResponse

    @POST("api/user/profile")
    suspend fun saveProfile(@Body body: Map<String, String>): SimpleResponse

    // Preferences
    @GET("api/user/preferences")
    suspend fun getPreferences(): PreferencesResponse

    @PUT("api/user/preferences")
    suspend fun savePreferences(@Body body: PreferencesBody): SimpleResponse

    // Settings & onboarding
    @GET("api/settings")
    suspend fun getSettings(): SettingsResponse

    @POST("api/settings")
    suspend fun saveSettings(@Body body: Map<String, String>): SimpleResponse

    @GET("api/catalog/genres")
    suspend fun catalogGenres(): GenresResponse

    @POST("api/settings/genres")
    suspend fun saveUserGenres(@Body body: GenreSaveBody): SimpleResponse

    // Catalog: JioSaavn + YouTube
    @GET("api/catalog/search")
    suspend fun searchCatalog(
        @Query("q") query: String,
        @Query("type") type: String = "song",
        @Query("source") source: String = "all",
        @Query("limit") limit: Int = 20,
    ): CatalogSearchResponse

    /** Secondary catalog APIs: official previews when the primary source has no direct audio. */
    @GET("api/catalog/itunes/search")
    suspend fun itunesSearch(@Query("q") query: String, @Query("limit") limit: Int = 10): CatalogSearchResponse

    @GET("api/catalog/deezer/search")
    suspend fun deezerSearch(@Query("q") query: String, @Query("limit") limit: Int = 10): CatalogSearchResponse

    // Full catalog paging: JioSaavn (song|album|artist|playlist)
    @GET("api/catalog/jiosaavn/search")
    suspend fun jiosaavnSearch(
        @Query("q") query: String,
        @Query("type") type: String = "song",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): CatalogPagedResponse

    @GET("api/catalog/jiosaavn/trending")
    suspend fun jiosaavnTrending(@Query("limit") limit: Int = 20): CatalogPagedResponse

    // YouTube full catalog paging (Data API v3; playback uses the embedded player)
    @GET("api/catalog/youtube/search")
    suspend fun youtubeSearch(
        @Query("q") query: String,
        @Query("type") type: String = "video",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("order") order: String = "relevance",
        @Query("musicOnly") musicOnly: Boolean = false,
    ): CatalogPagedResponse

    @GET("api/catalog/youtube/trending")
    suspend fun youtubeTrending(@Query("limit") limit: Int = 20, @Query("region") region: String = "IN"): CatalogPagedResponse

    @GET("api/catalog/featured")
    suspend fun featured(): FeaturedResponse

    @POST("api/catalog/plays")
    suspend fun recordPlay(@Body body: PlayBody): SimpleResponse

    // Podcasts
    @GET("api/catalog/podcasts")
    suspend fun podcasts(@Query("q") query: String = "", @Query("limit") limit: Int = 30): PodcastResponse

    @GET("api/catalog/podcasts/{id}/episodes")
    suspend fun episodes(@Path("id") id: String, @Query("source") source: String = "auto"): EpisodesResponse

    // Support
    @GET("api/user/support/messages")
    suspend fun supportMessages(): List<SupportMessage>

    @POST("api/user/support/messages")
    suspend fun sendSupport(@Body body: SupportBody): SimpleResponse

    // Personal library
    @GET("music/playlists")
    suspend fun playlists(): List<PlaylistDto>

    @POST("music/playlists")
    suspend fun createPlaylist(@Body body: Map<String, String>): SimpleResponse

    @DELETE("music/playlists/{id}")
    suspend fun deletePlaylist(@Path("id") id: Long): SimpleResponse

    @GET("music/favorites")
    suspend fun favorites(): List<TrackDto>

    @GET("music/tracks")
    suspend fun tracks(): List<TrackDto>

    // Lyrics server fallback (LRCLIB -> lyrics.ovh chain on the server)
    @GET("api/lyrics")
    suspend fun serverLyrics(
        @Query("title") title: String,
        @Query("artist") artist: String,
        @Query("album") album: String? = null,
        @Query("duration") duration: Int? = null,
    ): LyricsResponse

    // Liked songs
    @GET("api/likes")
    suspend fun likes(): LikesResponse

    @POST("api/likes")
    suspend fun like(@Body body: Map<String, String>): SimpleResponse

    @DELETE("api/likes")
    suspend fun unlike(@Query("provider") provider: String, @Query("id") id: String): SimpleResponse

    // Suggestions after a song ends
    @GET("api/catalog/suggestions")
    suspend fun suggestions(@Query("seed") seed: String, @Query("limit") limit: Int = 6): CatalogSearchResponse

    // Import playlist from Spotify / YouTube / Apple Music / JioSaavn
    @GET("api/catalog/import/playlist")
    suspend fun importPlaylist(@Query("url") url: String): ImportPlaylistResponse

    // In-app update check
    @GET("api/app/version")
    suspend fun appVersion(): AppVersionResponse
}

/** Public lyrics API (LRCLIB, no key). */
interface LyricsApi {
    @GET("api/get")
    suspend fun get(
        @Query("artist_name") artist: String,
        @Query("track_name") title: String,
        @Query("album_name") album: String? = null,
        @Query("duration") duration: Int? = null,
    ): LyricsResponse

    @GET("api/search")
    suspend fun search(
        @Query("track_name") track: String? = null,
        @Query("artist_name") artist: String? = null,
        @Query("album_name") album: String? = null,
        @Query("duration") duration: Int? = null,
    ): List<LyricsResponse>
}

/** Direct iTunes Search API: independent second API for metadata and official 30s previews. */
interface ItunesSearchApi {
    @GET("search")
    suspend fun search(
        @Query("term") term: String,
        @Query("entity") entity: String = "song",
        @Query("limit") limit: Int = 10,
    ): ItunesResponse
}

/** Secondary lyrics API (lyrics.ovh, no key). */
interface SecondaryLyricsApi {
    @GET("v1/{artist}/{title}")
    suspend fun get(
        @Path("artist") artist: String,
        @Path("title") title: String,
    ): SecondaryLyricsResponse
}

data class SecondaryLyricsResponse(val lyrics: String? = null)

data class ItunesResponse(val resultCount: Int = 0, val results: List<ItunesTrack> = emptyList())
data class ItunesTrack(
    val trackId: Long = 0,
    val trackName: String = "",
    val artistName: String = "",
    val collectionName: String? = null,
    val artworkUrl100: String? = null,
    val trackTimeMillis: Long = 0,
    val previewUrl: String? = null,
    val trackViewUrl: String? = null,
) {
    fun toCatalogItem(): CatalogItem = CatalogItem(
        source = "itunes",
        id = trackId.toString(),
        title = trackName,
        artist = artistName,
        album = collectionName,
        artworkUrl = artworkUrl100?.replace("100x100bb", "600x600bb"),
        durationSeconds = (trackTimeMillis / 1000).toInt(),
        streamType = "preview",
        previewUrl = previewUrl,
        webUrl = trackViewUrl,
    )
}
