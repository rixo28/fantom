package com.noshorts.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Client minimaliste pour l'API YouTube Data v3 (HttpURLConnection + org.json,
 * aucune dépendance réseau supplémentaire).
 *
 * Remarque volontaire : cette app n'expose AUCUN contenu Shorts — pas d'onglet,
 * pas de bouton, et les vidéos verticales courtes sont filtrées côté ViewModel.
 */
object YouTubeApi {

    private const val BASE = "https://www.googleapis.com/youtube/v3"

    sealed class ApiException(message: String) : Exception(message) {
        class InvalidKey : ApiException("Clé API invalide ou restreinte. Vérifie-la dans Réglages.")
        class QuotaExceeded : ApiException("Quota API dépassé pour aujourd'hui. Réessaie demain.")
        class Network(cause: Exception) : ApiException("Erreur réseau : ${cause.message}")
        class Other(detail: String) : ApiException("Erreur API YouTube : $detail")
    }

    suspend fun mostPopular(apiKey: String, categoryId: String?, region: String): List<Video> =
        withContext(Dispatchers.IO) {
            val json = getJson(
                buildUrl(
                    "videos", apiKey,
                    mapOf(
                        "part" to "snippet,contentDetails,statistics",
                        "chart" to "mostPopular",
                        "regionCode" to region,
                        "maxResults" to "40",
                        "videoCategoryId" to categoryId
                    )
                )
            )
            parseVideos(json)
        }

    suspend fun search(apiKey: String, query: String, region: String, maxResults: Int = 32): List<Video> =
        withContext(Dispatchers.IO) {
            val searchJson = getJson(
                buildUrl(
                    "search", apiKey,
                    mapOf(
                        "part" to "snippet",
                        "type" to "video",
                        "q" to query,
                        "regionCode" to region,
                        "maxResults" to maxResults.toString()
                    )
                )
            )
            val ids = searchJson.optJSONArray("items")
                ?.let { arr ->
                    (0 until arr.length()).mapNotNull {
                        arr.getJSONObject(it).optJSONObject("id")?.optString("videoId")
                    }
                }
                ?: emptyList()
            if (ids.isEmpty()) return@withContext emptyList()
            fetchDetails(apiKey, ids)
        }

    private suspend fun fetchDetails(apiKey: String, ids: List<String>): List<Video> =
        withContext(Dispatchers.IO) {
            val all = mutableListOf<Video>()
            ids.chunked(50).forEach { chunk ->
                val json = getJson(
                    buildUrl(
                        "videos", apiKey,
                        mapOf(
                            "part" to "snippet,contentDetails,statistics",
                            "id" to chunk.joinToString(",")
                        )
                    )
                )
                all += parseVideos(json)
            }
            all
        }

    private fun parseVideos(json: JSONObject): List<Video> {
        val items = json.optJSONArray("items") ?: return emptyList()
        return (0 until items.length()).mapNotNull { i ->
            val item = items.getJSONObject(i)
            val id = item.optString("id").takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val snippet = item.optJSONObject("snippet") ?: return@mapNotNull null
            val thumbs = snippet.optJSONObject("thumbnails")
            val thumb = thumbs?.optJSONObject("maxres")?.optString("url")
                ?: thumbs?.optJSONObject("high")?.optString("url")
                ?: thumbs?.optJSONObject("medium")?.optString("url")
                ?: ""
            Video(
                id = id,
                title = snippet.optString("title"),
                channel = snippet.optString("channelTitle"),
                thumbnailUrl = thumb,
                durationSeconds = parseIsoDuration(item.optJSONObject("contentDetails")?.optString("duration")),
                viewCount = item.optJSONObject("statistics")?.optLong("viewCount")
            )
        }
    }

    /** Convertit une durée ISO 8601 (PT1H2M3S) en secondes. */
    fun parseIsoDuration(iso: String?): Long {
        if (iso.isNullOrBlank()) return 0L
        val regex = Regex("^P(?:(\\d+)D)?T?(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?$")
        val m = regex.find(iso) ?: return 0L
        val (d, h, min, s) = m.destructured
        return (d.toLongOrNull() ?: 0L) * 86400 +
            (h.toLongOrNull() ?: 0L) * 3600 +
            (min.toLongOrNull() ?: 0L) * 60 +
            (s.toLongOrNull() ?: 0L)
    }

    private fun buildUrl(endpoint: String, apiKey: String, params: Map<String, String?>): String {
        val sb = StringBuilder("$BASE/$endpoint?key=")
        sb.append(URLEncoder.encode(apiKey, "UTF-8"))
        for ((k, v) in params) {
            if (v.isNullOrBlank()) continue
            sb.append('&').append(k).append('=').append(URLEncoder.encode(v, "UTF-8"))
        }
        return sb.toString()
    }

    private fun getJson(url: String): JSONObject {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 15_000
            requestMethod = "GET"
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (code in 200..299) return JSONObject(body)

            val reason = runCatching {
                JSONObject(body).optJSONObject("error")
                    ?.optJSONArray("errors")
                    ?.optJSONObject(0)
                    ?.optString("reason")
            }.getOrNull()
            throw when {
                reason == "quotaExceeded" -> ApiException.QuotaExceeded()
                code == 400 || code == 403 || reason == "keyInvalid" -> ApiException.InvalidKey()
                else -> ApiException.Other("$code ${body.take(200)}")
            }
        } catch (e: java.io.IOException) {
            throw ApiException.Network(e)
        } finally {
            connection.disconnect()
        }
    }
}
