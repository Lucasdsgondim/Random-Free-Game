package com.example.randomfreegame.ui.screens

import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.randomfreegame.ui.components.AttributionFooter
import com.example.randomfreegame.ui.viewmodel.GameDetailsViewModel
import androidx.core.net.toUri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailsScreen(
    outerPadding: PaddingValues,
    onOpenAbout: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: GameDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite() }) {
                        Icon(
                            imageVector = if (state.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (state.isFavorite) "Remove favorite" else "Add favorite"
                        )
                    }
                    IconButton(onClick = onOpenAbout) {
                        Icon(Icons.Filled.Info, contentDescription = "About")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                state.isLoading -> Text("Loading details...")
                state.errorMessage != null -> Text(
                    text = state.errorMessage ?: "Unable to load details",
                    color = MaterialTheme.colorScheme.error
                )
                state.details != null -> {
                    state.details?.let { details ->
                        AsyncImage(
                        model = details.thumbnailUrl,
                        contentDescription = "${details.title} thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                        Text(details.title, style = MaterialTheme.typography.headlineSmall)
                        Text(if (details.description.isNullOrBlank()) "No description available." else details.description)
                        Text(
                            text = listOfNotNull(details.genre, details.platform, details.releaseDate)
                                .joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Publisher: ${details.publisher ?: "Unknown"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Developer: ${details.developer ?: "Unknown"}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        if (details.minimumSystemRequirements != null) {
                            Text("Minimum system requirements", style = MaterialTheme.typography.titleSmall)
                            val req = details.minimumSystemRequirements
                            Text("OS: ${req.os ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
                            Text("Processor: ${req.processor ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
                            Text("Memory: ${req.memory ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
                            Text("Graphics: ${req.graphics ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
                            Text("Storage: ${req.storage ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
                        }

                        if (details.screenshots.isNotEmpty()) {
                            Text("Screenshots", style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(details.screenshots, key = { it.id }) { shot ->
                                    AsyncImage(
                                        model = shot.imageUrl,
                                        contentDescription = "Screenshot ${shot.id}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.height(120.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Button(
                                onClick = {
                                    details.gameUrl?.let {
                                        CustomTabsIntent.Builder().build()
                                            .launchUrl(context, it.toUri())
                                    }
                                },
                                enabled = !details.gameUrl.isNullOrBlank()
                            ) {
                                Text("Open Game")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            AttributionFooter()
        }
    }
}
