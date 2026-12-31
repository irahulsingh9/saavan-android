package com.saavan.music.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.saavan.music.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Networking with dual-API resilience:
 *  - primary Saavan server + optional backup server (BuildConfig.BACKUP_API_BASE_URL)
 *  - GET retry on network errors, 429 and 5xx
 *  - playback URL candidate chain so one failing stream API falls through to the next
 */
object ApiClient {

    private const val MAX_RETRIES = 2

    private fun baseClient(): OkHttpClient.Builder {
        val builder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val token = SessionStore.accessToken
                val req = if (token.isNullOrBlank()) chain.request() else {
                    chain.request().newBuilder().header("Authorization", "Bearer $token").build()
                }
                chain.proceed(req)
            }
            .addInterceptor { chain ->
                val req = chain.request()
                var attempt = 0
                while (true) {
                    try {
                        val res = chain.proceed(req)
                        if (req.method == "GET" && (res.code == 429 || res.code >= 500) && attempt < MAX_RETRIES) {
                            res.close()
                            attempt++
                            Thread.sleep(350L * attempt.toLong())
                            continue
                        }
                        return@addInterceptor res
                    } catch (e: IOException) {
                        if (req.method != "GET" || attempt >= MAX_RETRIES) throw e
                        attempt++
                        Thread.sleep(350L * attempt.toLong())
                    }
                }
                throw IOException("unreachable")
            }
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            })
        }
        return builder
    }

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl.trimEnd('/') + "/")
        .client(baseClient().build())
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val primaryBaseUrl: String = BuildConfig.API_BASE_URL.trimEnd('/') + "/"
    val backupBaseUrl: String? = BuildConfig.BACKUP_API_BASE_URL.trim().takeIf { it.isNotBlank() }

    val api: SaavanApi by lazy { retrofit(primaryBaseUrl).create(SaavanApi::class.java) }
    val backupApi: SaavanApi? by lazy { backupBaseUrl?.let { retrofit(it).create(SaavanApi::class.java) } }

    val lyricsApi: LyricsApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://lrclib.net/")
            .client(baseClient().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LyricsApi::class.java)
    }

    val secondaryLyricsApi: SecondaryLyricsApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.lyrics.ovh/")
            .client(baseClient().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SecondaryLyricsApi::class.java)
    }

    /** Direct iTunes Search API fallback (independent of the Saavan server). */
    val directItunesApi: ItunesSearchApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://itunes.apple.com/")
            .client(baseClient().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ItunesSearchApi::class.java)
    }

    /** Turns a relative server path into a full playable URL. */
    fun absoluteUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        return primaryBaseUrl.trimEnd('/') + "/" + path.trimStart('/')
    }

    fun absoluteStreamUrl(item: CatalogItem): String? = absoluteUrl(item.streamUrl)

    /**
     * Ordered playback candidates: primary stream -> official 30s preview -> server stream proxy
     * -> backup server proxy. ExoPlayer tries each one in order until audio plays.
     */
    fun playbackCandidates(item: CatalogItem): List<String> {
        val out = LinkedHashSet<String>()
        absoluteStreamUrl(item)?.let { out.add(it) }
        item.previewUrl?.takeIf { it.startsWith("http") }?.let { out.add(it) }
        if (item.source == "itunes" && item.id.isNotBlank()) {
            out.add(primaryBaseUrl.trimEnd('/') + "/api/catalog/itunes/preview/" + item.id)
        }
        if (item.source.isNotBlank() && item.id.isNotBlank()) {
            out.add(primaryBaseUrl.trimEnd('/') + "/api/catalog/songs/${item.source}/${item.id}/stream")
            backupBaseUrl?.let {
                out.add(it.trimEnd('/') + "/api/catalog/songs/${item.source}/${item.id}/stream")
            }
        }
        return out.filter { it.startsWith("https://") || it.startsWith("http://") }
    }

    /** Opens the official licensed platform / browser for full-song playback. */
    fun openExternal(context: Context, url: String?) {
        if (url.isNullOrBlank()) return
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
