package com.noshorts.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.noshorts.app.data.Prefs
import com.noshorts.app.data.Video
import com.noshorts.app.data.YouTubeApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class UiState(
    val hasApiKey: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val videos: List<Video> = emptyList(),
    val sectionTitle: String = "À la une",
    val selectedCategory: String = "trending",
    val query: String? = null,
    val selectedVideo: Video? = null,
    val suggestions: List<Video> = emptyList(),
    val suggestionsLoading: Boolean = false
)

data class Settings(
    val apiKey: String,
    val filterShorts: Boolean,
    val region: String
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = Prefs(app)

    private val _state = MutableStateFlow(
        UiState(hasApiKey = prefs.apiKey.isNotBlank())
    )
    val state: StateFlow<UiState> = _state

    /** Volontairement SANS catégorie « Shorts » : catégories classiques uniquement. */
    val categories: List<Pair<String, String?>> = listOf(
        "À la une" to null,
        "Musique" to "10",
        "Jeux vidéo" to "20",
        "Sciences" to "28",
        "Tech" to "28",
        "Actualités" to "25",
        "Sport" to "17",
        "Apprendre" to "27"
    )

    /**
     * Filtre anti-Shorts : supprime toute vidéo de 60 s ou moins (le format
     * « vertical court » de YouTube). Activé par défaut, désactivable en Réglages.
     */
    private fun filterNoShorts(videos: List<Video>): List<Video> =
        if (prefs.filterShorts) videos.filter { !it.isShortLike } else videos

    fun loadCategory(categoryId: String?) {
        val apiKey = prefs.apiKey
        if (apiKey.isBlank()) return
        val label = categories.firstOrNull { it.second == categoryId }?.first ?: "À la une"
        _state.value = _state.value.copy(
            loading = true,
            error = null,
            selectedCategory = categoryId ?: "trending",
            query = null,
            sectionTitle = label
        )
        viewModelScope.launch {
            try {
                val videos = YouTubeApi.mostPopular(apiKey, categoryId, prefs.region)
                _state.value = _state.value.copy(loading = false, videos = filterNoShorts(videos))
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, videos = emptyList(), error = e.message)
            }
        }
    }

    fun search(query: String) {
        val apiKey = prefs.apiKey
        if (apiKey.isBlank() || query.isBlank()) return
        _state.value = _state.value.copy(
            loading = true,
            error = null,
            query = query,
            sectionTitle = "Résultats pour « $query »"
        )
        viewModelScope.launch {
            try {
                val videos = YouTubeApi.search(apiKey, query, prefs.region)
                _state.value = _state.value.copy(loading = false, videos = filterNoShorts(videos))
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, videos = emptyList(), error = e.message)
            }
        }
    }

    fun openVideo(video: Video) {
        _state.value = _state.value.copy(selectedVideo = video, suggestions = emptyList())
        loadSuggestions(video)
    }

    fun closeVideo() {
        _state.value = _state.value.copy(selectedVideo = null, suggestions = emptyList())
    }

    private fun loadSuggestions(video: Video) {
        val apiKey = prefs.apiKey
        if (apiKey.isBlank()) return
        _state.value = _state.value.copy(suggestionsLoading = true)
        viewModelScope.launch {
            try {
                val query = video.title.split("|", "-", "–", "(").first().trim().take(60)
                val found = if (query.isBlank()) emptyList()
                else YouTubeApi.search(apiKey, query, prefs.region, maxResults = 12)
                    .filter { it.id != video.id }
                _state.value = _state.value.copy(suggestionsLoading = false, suggestions = filterNoShorts(found))
            } catch (e: Exception) {
                _state.value = _state.value.copy(suggestionsLoading = false, suggestions = emptyList())
            }
        }
    }

    fun currentSettings(): Settings = Settings(prefs.apiKey, prefs.filterShorts, prefs.region)

    fun saveSettings(settings: Settings) {
        prefs.apiKey = settings.apiKey
        prefs.filterShorts = settings.filterShorts
        prefs.region = settings.region
        _state.value = _state.value.copy(hasApiKey = settings.apiKey.isNotBlank(), error = null)
        if (settings.apiKey.isNotBlank()) loadCategory(null)
    }

    fun refreshIfPossible() {
        if (prefs.apiKey.isBlank()) {
            _state.value = _state.value.copy(
                error = "Ajoute ta clé API YouTube Data v3 dans Réglages pour charger les vidéos."
            )
        } else if (_state.value.videos.isEmpty() && !_state.value.loading) {
            loadCategory(null)
        }
    }
}
