package com.example.randomfreegame.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.randomfreegame.domain.model.GameSummary
import com.example.randomfreegame.ui.components.AttributionFooter
import com.example.randomfreegame.ui.viewmodel.HomeViewModel
import com.example.randomfreegame.ui.viewmodel.SwipeAction
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun HomeScreen(
    outerPadding: PaddingValues,
    onOpenDetails: (Int) -> Unit,
    onOpenAbout: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val haptics = LocalHapticFeedback.current

    val dismissState = rememberSwipeToDismissBoxState(
        positionalThreshold = { it * 0.35f }
    )

    LaunchedEffect(dismissState) {
        snapshotFlow { dismissState.targetValue }
            .distinctUntilChanged()
            .collect { value ->
                when (value) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.favoriteCurrent()
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.dismissCurrent()
                    }
                    else -> Unit
                }
            }
    }

    LaunchedEffect(state.currentGame?.id) {
        dismissState.snapTo(SwipeToDismissBoxValue.Settled)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Home") },
                actions = {
                    IconButton(onClick = { viewModel.rebuildDeck(forceRefresh = true) }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh deck")
                    }
                    IconButton(
                        onClick = { viewModel.undoLastAction() },
                        enabled = state.canUndo
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo last swipe")
                    }
                    IconButton(onClick = onOpenAbout) {
                        Icon(Icons.Filled.Info, contentDescription = "About")
                    }
                }
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            when {
                state.isLoading -> {
                    LoadingCard()
                }
                state.errorMessage != null -> {
                    Text(
                        text = state.errorMessage ?: "Something went wrong",
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.rebuildDeck(forceRefresh = true) }) {
                        Text("Retry")
                    }
                }
                state.isEmpty || state.currentGame == null -> {
                    EmptyHomeState(
                        onResetDismissed = { viewModel.resetDismissed() },
                        onReload = { viewModel.rebuildDeck(forceRefresh = true) }
                    )
                }
                else -> {
                    AnimatedContent(
                        targetState = state.currentGame,
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.98f, animationSpec = tween(180)))
                                .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.98f, animationSpec = tween(140)))
                        },
                        label = "card"
                    ) {
                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                SwipeBackground(state = dismissState)
                            },
                            content = {
                                GameCard(
                                    game = it,
                                    onOpenDetails = onOpenDetails
                                )
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    SwipeHint()
                    Spacer(modifier = Modifier.height(12.dp))
                    ActionRow(
                        onDismiss = { viewModel.dismissCurrent() },
                        onFavorite = { viewModel.favoriteCurrent() }
                    )
                }
            }

            AttributionFooter()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GameCard(
    game: GameSummary?,
    onOpenDetails: (Int) -> Unit
) {
    if (game == null) return
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onOpenDetails(game.id) },
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = game.thumbnailUrl,
                contentDescription = "${game.title} thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (game.shortDescription.isNullOrBlank()) {
                    "No description available."
                } else {
                    game.shortDescription
                },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                game.genre?.let {
                    AssistChip(
                        onClick = {},
                        label = { Text(it) },
                        colors = AssistChipDefaults.assistChipColors(),
                        enabled = false
                    )
                }
                game.platform?.let {
                    AssistChip(
                        onClick = {},
                        label = { Text(it) },
                        colors = AssistChipDefaults.assistChipColors(),
                        enabled = false
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = game.releaseDate?.let { "Released $it" } ?: "Release date unknown",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SwipeBackground(state: androidx.compose.material3.SwipeToDismissBoxState) {
    val direction = state.dismissDirection
    val progress = state.progress
    val likeAlpha = if (direction == SwipeToDismissBoxValue.StartToEnd) progress else 0f
    val nopeAlpha = if (direction == SwipeToDismissBoxValue.EndToStart) progress else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        if (likeAlpha > 0f) {
            SwipeLabel(
                text = "LIKE",
                color = Color(0xFF2E7D32),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                alpha = likeAlpha
            )
        }
        if (nopeAlpha > 0f) {
            SwipeLabel(
                text = "NOPE",
                color = Color(0xFFC62828),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                alpha = nopeAlpha
            )
        }
    }
}

@Composable
private fun SwipeLabel(
    text: String,
    color: Color,
    modifier: Modifier,
    alpha: Float
) {
    Surface(
        color = color.copy(alpha = 0.12f * alpha),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = color.copy(alpha = 0.9f * alpha)
        )
    }
}

@Composable
private fun ActionRow(
    onDismiss: () -> Unit,
    onFavorite: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedIconButton(
            onClick = onDismiss,
            modifier = Modifier.size(56.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Dismiss")
        }
        Spacer(modifier = Modifier.size(24.dp))
        FilledIconButton(
            onClick = onFavorite,
            modifier = Modifier.size(64.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Filled.Favorite, contentDescription = "Favorite")
        }
    }
}

@Composable
private fun SwipeHint() {
    Text(
        text = "Swipe left to dismiss • right to favorite",
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun LoadingCard() {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}

@Composable
private fun EmptyHomeState(
    onResetDismissed: () -> Unit,
    onReload: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "No new games right now.",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onReload) {
                Text("Reload")
            }
            Button(onClick = onResetDismissed) {
                Text("Reset dismissed")
            }
        }
    }
}
