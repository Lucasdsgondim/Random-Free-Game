package com.example.randomfreegame.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.randomfreegame.data.repository.GamesRepository
import com.example.randomfreegame.domain.model.GameDetails
import com.example.randomfreegame.domain.model.GameSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GameDetailsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val details: GameDetails? = null,
    val isFavorite: Boolean = false
)

@HiltViewModel
class GameDetailsViewModel @Inject constructor(
    private val repository: GamesRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val gameId: Int = checkNotNull(savedStateHandle["id"])
    private val _uiState = MutableStateFlow(GameDetailsUiState())
    val uiState: StateFlow<GameDetailsUiState> = _uiState

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val details = repository.getGameDetails(gameId)
                val isFavorite = repository.isFavorite(gameId)
                _uiState.update {
                    it.copy(isLoading = false, details = details, isFavorite = isFavorite)
                }
            } catch (error: Throwable) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to load details"
                    )
                }
            }
        }
    }

    fun toggleFavorite() {
        val details = _uiState.value.details ?: return
        viewModelScope.launch {
            val currentlyFavorite = repository.isFavorite(details.id)
            if (currentlyFavorite) {
                repository.removeFavorite(details.id)
            } else {
                repository.upsertFavorite(
                    GameSummary(
                        id = details.id,
                        title = details.title,
                        thumbnailUrl = details.thumbnailUrl,
                        shortDescription = details.description,
                        genre = details.genre,
                        platform = details.platform,
                        publisher = details.publisher,
                        releaseDate = details.releaseDate
                    )
                )
            }
            _uiState.update { it.copy(isFavorite = !currentlyFavorite) }
        }
    }
}
