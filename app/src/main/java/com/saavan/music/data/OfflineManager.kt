package com.saavan.music.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/** Download songs for offline listening and play them without the network. */
object OfflineManager {
    private const val FILE = "saavan_offline"
    private lateinit var context: Context
    private val gson = Gson()
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
    private val items = mutableListOf<CatalogItem>()

    fun init(ctx: Context) {
        context = ctx.applicationContext
        val raw = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString("items", "[]") ?: "[]"
        runCatching {
            val type = object : TypeToken<List<CatalogItem>>() {}.type
            val saved: List<CatalogItem> = gson.fromJson(raw, type) ?: emptyList()
            items.clear()
            items.addAll(saved.filter { fileFor(it).exists() })
        }
    }

    private fun key(item: CatalogItem): String = "${item.source}_${item.id}".replace(Regex("[^A-Za-z0-9_.-]"), "_")

    private fun dir(): File = File(context.filesDir, "offline").apply { mkdirs() }

    private fun fileFor(item: CatalogItem): File = File(dir(), key(item) + ".audio")

    private fun persist() {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putString("items", gson.toJson(items)).apply()
    }

    fun list(): List<CatalogItem> = items.toList()

    fun isDownloaded(item: CatalogItem): Boolean = fileFor(item).exists()

    fun localUrl(item: CatalogItem): String? {
        val f = fileFor(item)
        return if (f.exists() && f.length() > 1024) f.toURI().toString() else null
    }

    /** Downloads the audio stream to app storage. Returns true when the file is saved. */
    suspend fun download(item: CatalogItem, url: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val req = Request.Builder().url(url).header("User-Agent", "SaavanMusic").build()
            http.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@withContext false
                val body = res.body ?: return@withContext false
                val tmp = File(dir(), key(item) + ".tmp")
                tmp.outputStream().use { out -> body.byteStream().copyTo(out) }
                val dest = fileFor(item)
                if (dest.exists()) dest.delete()
                if (!tmp.renameTo(dest)) {
                    tmp.copyTo(dest, overwrite = true)
                    tmp.delete()
                }
                items.removeAll { it.source == item.source && it.id == item.id }
                items.add(0, item)
                persist()
                true
            }
        } catch (e: Exception) {
            false
        }
    }

    fun delete(item: CatalogItem) {
        fileFor(item).delete()
        items.removeAll { it.source == item.source && it.id == item.id }
        persist()
    }
}
