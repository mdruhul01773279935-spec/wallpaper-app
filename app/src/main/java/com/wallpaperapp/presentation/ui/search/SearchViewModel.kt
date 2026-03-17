package com.wallpaperapp.presentation.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wallpaperapp.domain.model.LiveWallpaper
import com.wallpaperapp.domain.model.SearchQuery
import com.wallpaperapp.domain.model.Wallpaper
import com.wallpaperapp.domain.repository.WallpaperRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val wallpapers: List<Wallpaper> = emptyList(),
    val liveWallpapers: List<LiveWallpaper> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasSearched: Boolean = false,
    val recentSearches: List<String> = emptyList()
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: WallpaperRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query) }
        
        // Debounced search
        searchJob?.cancel()
        if (query.length >= 2) {
            searchJob = viewModelScope.launch {
                delay(500) // debounce
                performSearch(query)
            }
        } else if (query.isEmpty()) {
            _uiState.update { it.copy(wallpapers = emptyList(), liveWallpapers = emptyList(), hasSearched = false) }
        }
    }

    fun onSearchSubmit() {
        val query = _uiState.value.query
        if (query.isNotBlank()) {
            searchJob?.cancel()
            searchJob = viewModelScope.launch {
                performSearch(query)
                // Add to recent searches
                val recent = _uiState.value.recentSearches.toMutableList()
                recent.remove(query)
                recent.add(0, query)
                if (recent.size > 10) recent.removeLast()
                _uiState.update { it.copy(recentSearches = recent) }
            }
        }
    }

    fun onRecentSearchClicked(query: String) {
        _uiState.update { it.copy(query = query) }
        onSearchSubmit()
    }

    fun clearSearch() {
        _uiState.update { SearchUiState(recentSearches = it.recentSearches) }
    }

    private suspend fun performSearch(query: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }

        val searchQuery = SearchQuery(query = query)

        val wallpaperResult = repository.searchWallpapers(searchQuery)
        val liveWallpaperResult = repository.searchLiveWallpapers(searchQuery)

        _uiState.update { state ->
            state.copy(
                isLoading = false,
                hasSearched = true,
                wallpapers = wallpaperResult.getOrElse { emptyList() },
                liveWallpapers = liveWallpaperResult.getOrElse { emptyList() },
                error = if (wallpaperResult.isFailure && liveWallpaperResult.isFailure) {
                    wallpaperResult.exceptionOrNull()?.message ?: "Search failed"
                } else null
            )
        }
    }
}
