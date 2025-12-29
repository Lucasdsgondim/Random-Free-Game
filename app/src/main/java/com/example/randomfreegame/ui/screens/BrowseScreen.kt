package com.example.randomfreegame.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.randomfreegame.domain.model.GameSummary
import com.example.randomfreegame.ui.components.AttributionFooter
import com.example.randomfreegame.ui.viewmodel.BrowseViewModel

private val PlatformOptions = listOf("all", "pc", "browser")
private val SortOptions = listOf("relevance", "popularity", "release-date", "alphabetical")
private val CategoryOptions = listOf(
    "mmorpg", "shooter", "strategy", "moba", "racing", "sports", "social", "sandbox",
    "open-world", "survival", "pvp", "pve", "pixel", "voxel", "zombie", "turn-based",
    "first-person", "third-Person", "top-down", "tank", "space", "sailing", "side-scroller",
    "superhero", "permadeath", "card", "battle-royale", "mmo", "mmofps", "mmotps", "3d",
    "2d", "anime", "fantasy", "sci-fi", "fighting", "action-rpg", "action", "military",
    "martial-arts", "flight", "low-spec", "tower-defense", "horror", "mmorts"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    outerPadding: PaddingValues,
    onOpenDetails: (Int) -> Unit,
    onOpenAbout: () -> Unit,
    viewModel: BrowseViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Browse") },
                actions = {
                    IconButton(onClick = onOpenAbout) {
                        Icon(Icons.Filled.Info, contentDescription = "About")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FiltersSection(
                    search = state.filters.search,
                    platform = state.filters.platform,
                    sort = state.filters.sort,
                    category = state.filters.category,
                    onSearch = viewModel::updateSearch,
                    onPlatform = viewModel::updatePlatform,
                    onCategory = viewModel::updateCategory,
                    onSort = viewModel::updateSort
                )
            }

            if (state.isLoading) {
                item {
                    Text("Loading games...", style = MaterialTheme.typography.bodyLarge)
                }
            } else if (state.errorMessage != null) {
                item {
                    Text(
                        text = state.errorMessage ?: "Unable to load games",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else if (state.games.isEmpty()) {
                item {
                    Text("No games found.")
                }
            } else {
                items(state.games, key = { it.id }) { game ->
                    BrowseRow(
                        game = game,
                        isFavorite = state.favoriteIds.contains(game.id),
                        onOpenDetails = onOpenDetails,
                        onToggleFavorite = { viewModel.toggleFavorite(game) }
                    )
                }
            }

            item {
                AttributionFooter()
            }
        }
    }
}

@Composable
private fun FiltersSection(
    search: String,
    platform: String,
    category: String?,
    sort: String,
    onSearch: (String) -> Unit,
    onPlatform: (String) -> Unit,
    onCategory: (String?) -> Unit,
    onSort: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = search,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search") }
        )
        Text("Platform", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PlatformOptions) { option ->
                FilterChip(
                    selected = platform == option,
                    onClick = { onPlatform(option) },
                    label = { Text(option) }
                )
            }
        }
        Text("Sort", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SortOptions) { option ->
                FilterChip(
                    selected = sort == option,
                    onClick = { onSort(option) },
                    label = { Text(option) }
                )
            }
        }
        Text("Category", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CategoryOptions) { option ->
                FilterChip(
                    selected = category == option,
                    onClick = {
                        if (category == option) {
                            onCategory(null)
                        } else {
                            onCategory(option)
                        }
                    },
                    label = { Text(option) }
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrowseRow(
    game: GameSummary,
    isFavorite: Boolean,
    onOpenDetails: (Int) -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onOpenDetails(game.id) }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = game.thumbnailUrl,
                contentDescription = "${game.title} thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .height(72.dp)
                    .width(72.dp)
                    .clip(MaterialTheme.shapes.medium)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    game.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                if (!game.shortDescription.isNullOrBlank()) {
                    Text(
                        text = game.shortDescription,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = listOfNotNull(game.genre, game.platform).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove favorite" else "Add favorite"
                )
            }
        }
    }
}
