package com.example.randomfreegame.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.randomfreegame.data.repository.GamesRepository
import com.example.randomfreegame.domain.model.GameSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BrowseFilters(
    val platform: String = "all",
    val category: String? = null,
    val sort: String = "relevance",
    val search: String = ""
)

data class BrowseUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val games: List<GameSummary> = emptyList(),
    val filters: BrowseFilters = BrowseFilters(),
    val favoriteIds: Set<Int> = emptySet()
)

@OptIn(FlowPreview::class)
@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val repository: GamesRepository
) : ViewModel() {

    private val filtersState = MutableStateFlow(BrowseFilters())
    private val searchState = MutableStateFlow("")
    private val allGamesState = MutableStateFlow<List<GameSummary>>(emptyList())
    private val _uiState = MutableStateFlow(BrowseUiState(isLoading = true))
    val uiState: StateFlow<BrowseUiState> = _uiState

    init {
        observeFavorites()
        observeFilters()
        observeSearch()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            repository.observeFavoriteIds().collect { ids ->
                _uiState.update { it.copy(favoriteIds = ids) }
            }
        }
    }

    private fun observeFilters() {
        viewModelScope.launch {
            filtersState.collect { filters ->
                loadGames(filters)
            }
        }
    }

    private fun observeSearch() {
        viewModelScope.launch {
            combine(
                allGamesState,
                searchState.debounce(300)
            ) { games, search ->
                val filtered = if (search.isBlank()) {
                    games
                } else {
                    val query = search.trim().lowercase()
                    games.filter { it.title.lowercase().contains(query) }
                }
                Pair(filtered, search)
            }.collect { (filtered, search) ->
                _uiState.update {
                    it.copy(
                        games = filtered,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updatePlatform(platform: String) {
        filtersState.update { it.copy(platform = platform) }
    }

    fun updateCategory(category: String?) {
        filtersState.update { it.copy(category = category?.ifBlank { null }) }
    }

    fun updateSort(sort: String) {
        filtersState.update { it.copy(sort = sort) }
    }

    fun updateSearch(query: String) {
        searchState.value = query
        filtersState.update { it.copy(search = query) }
        _uiState.update { it.copy(filters = it.filters.copy(search = query)) }
    }

    fun refresh() {
        loadGames(filtersState.value)
    }

    fun toggleFavorite(game: GameSummary) {
        viewModelScope.launch {
            if (repository.isFavorite(game.id)) {
                repository.removeFavorite(game.id)
            } else {
                repository.upsertFavorite(game)
            }
        }
    }

    private fun loadGames(filters: BrowseFilters) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, filters = filters) }
            try {
                val data = repository.getFilteredGames(
                    platform = filters.platform,
                    category = filters.category,
                    sort = filters.sort
                )
                allGamesState.value = data
                _uiState.update { it.copy(isLoading = false, filters = filters) }
            } catch (error: Throwable) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to load games",
                        filters = filters
                    )
                }
            }
        }
    }
}
