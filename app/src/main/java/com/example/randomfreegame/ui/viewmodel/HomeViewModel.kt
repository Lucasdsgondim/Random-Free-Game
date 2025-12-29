package com.example.randomfreegame.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.randomfreegame.data.repository.GamesRepository
import com.example.randomfreegame.domain.model.GameSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentGame: GameSummary? = null,
    val remainingCount: Int = 0,
    val canUndo: Boolean = false,
    val isEmpty: Boolean = false,
    val lastAction: SwipeAction? = null,
    val lastActionId: Long = 0L
)

enum class SwipeAction {
    FAVORITE,
    DISMISS
}

private sealed class LastAction {
    data class Favorited(val game: GameSummary) : LastAction()
    data class Dismissed(val game: GameSummary) : LastAction()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: GamesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState

    private val deck = ArrayDeque<GameSummary>()
    private var lastAction: LastAction? = null

    init {
        rebuildDeck(forceRefresh = false)
    }

    fun rebuildDeck(forceRefresh: Boolean, preserveUndo: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val allGames = repository.getAllGames(forceRefresh)
                val favoriteIds = repository.getFavoriteIds()
                val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
                val dismissedIds = repository.getDismissedIdsSince(cutoff)

                val candidates = allGames.filter { game ->
                    game.id !in favoriteIds && game.id !in dismissedIds
                }.shuffled()

                deck.clear()
                deck.addAll(candidates)
                if (!preserveUndo) {
                    lastAction = null
                }

                val current = deck.firstOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentGame = current,
                        remainingCount = deck.size,
                        canUndo = lastAction != null,
                        isEmpty = current == null
                    )
                }
            } catch (error: Throwable) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to load games",
                        isEmpty = true
                    )
                }
            }
        }
    }

    fun favoriteCurrent() {
        val current = deck.firstOrNull() ?: return
        viewModelScope.launch {
            repository.upsertFavorite(current)
            lastAction = LastAction.Favorited(current)
            _uiState.update {
                it.copy(
                    canUndo = true,
                    lastAction = SwipeAction.FAVORITE,
                    lastActionId = it.lastActionId + 1
                )
            }
            advanceDeck()
        }
    }

    fun dismissCurrent() {
        val current = deck.firstOrNull() ?: return
        viewModelScope.launch {
            repository.dismissGame(current.id, System.currentTimeMillis())
            lastAction = LastAction.Dismissed(current)
            _uiState.update {
                it.copy(
                    canUndo = true,
                    lastAction = SwipeAction.DISMISS,
                    lastActionId = it.lastActionId + 1
                )
            }
            advanceDeck()
        }
    }

    fun undoLastAction() {
        val action = lastAction ?: return
        viewModelScope.launch {
            val game = when (action) {
                is LastAction.Favorited -> {
                    repository.removeFavorite(action.game.id)
                    action.game
                }
                is LastAction.Dismissed -> {
                    repository.undismissGame(action.game.id)
                    action.game
                }
            }
            deck.addFirst(game)
            lastAction = null
            _uiState.update {
                it.copy(
                    currentGame = deck.firstOrNull(),
                    remainingCount = deck.size,
                    canUndo = false,
                    isEmpty = deck.isEmpty(),
                    lastAction = null
                )
            }
        }
    }

    fun resetDismissed() {
        viewModelScope.launch {
            repository.clearDismissed()
            rebuildDeck(forceRefresh = true)
        }
    }

    private fun advanceDeck() {
        deck.removeFirstOrNull()
        if (deck.isEmpty()) {
            rebuildDeck(forceRefresh = true, preserveUndo = true)
        } else {
            _uiState.update {
                it.copy(
                    currentGame = deck.firstOrNull(),
                    remainingCount = deck.size,
                    canUndo = lastAction != null,
                    isEmpty = false
                )
            }
        }
    }
}
