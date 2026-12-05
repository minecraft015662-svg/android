package com.legacy.music

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request

@Serializable
private data class JResponse(val results: List<JTrack> = emptyList())

@Serializable
private data class JTrack(
    val id: String,
    val name: String = "",
    @SerialName("artist_name") val artistName: String = "",
    val image: String = "",
    val audio: String = "",
    val audiodownload: String = "",
    @SerialName("audiodownload_allowed") val audiodownloadAllowed: Boolean = false,
)

/** Licensed music: Jamendo (CC licensed tracks). */
object JamendoApi {
    val http = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    suspend fun popular(): List<Track> = fetch(mapOf("order" to "popularity_week"))
    suspend fun search(q: String): List<Track> = fetch(mapOf("search" to q, "order" to "relevance"))

    private suspend fun fetch(extra: Map<String, String>): List<Track> = withContext(Dispatchers.IO) {
        val url = "https://api.jamendo.com/v3.0/tracks/".toHttpUrl().newBuilder()
            .addQueryParameter("client_id", Config.JAMENDO_CLIENT_ID)
            .addQueryParameter("format", "json")
            .addQueryParameter("limit", "30")
            .addQueryParameter("imagesize", "300")
            .apply { extra.forEach { (k, v) -> addQueryParameter(k, v) } }
            .build()
        http.newCall(Request.Builder().url(url).build()).execute().use { r ->
            if (!r.isSuccessful) error("Jamendo HTTP ${r.code}")
            json.decodeFromString<JResponse>(r.body!!.string()).results.map {
                Track(
                    id = it.id, title = it.name, artist = it.artistName, image = it.image,
                    audioUrl = it.audio, downloadUrl = it.audiodownload,
                    downloadAllowed = it.audiodownloadAllowed && it.audiodownload.isNotBlank(),
                )
            }
        }
    }
}
