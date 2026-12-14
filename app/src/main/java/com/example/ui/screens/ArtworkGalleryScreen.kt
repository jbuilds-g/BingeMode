package com.jbuilds.bingemode.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.jbuilds.bingemode.ui.components.MediaImage
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtworkGalleryScreen(
    tmdbId: Int,
    isMovie: Boolean,
    title: String,
    viewModel: BingeViewModel,
    onNavigateBack: () -> Unit
) {
    var artwork by remember(tmdbId, isMovie) {
        mutableStateOf<com.jbuilds.bingemode.data.api.ArtworkGallery?>(null)
    }
    var isLoading by remember(tmdbId, isMovie) { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = selectedCategory != null) { selectedCategory = null }
    var failed by remember(tmdbId, isMovie) { mutableStateOf(false) }
    var attempt by remember(tmdbId, isMovie) { mutableIntStateOf(0) }

    LaunchedEffect(tmdbId, isMovie, attempt) {
        isLoading = true
        failed = false
        try {
            artwork = viewModel.fetchArtwork(tmdbId, isMovie)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
        isLoading = false
    }

    val categories = artwork?.let {
        listOf(
            "Posters" to it.posters,
            "Backdrops" to it.backdrops,
            "Logos" to it.logos,
            "Photos & Media" to it.stills
        ).filter { it.second.isNotEmpty() }.map { (category, images) -> category to images.distinct() }
    }.orEmpty()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = selectedCategory ?: "Photos & Artwork",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedCategory != null) selectedCategory = null else onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading -> FeedSkeleton(artwork = true)
                failed -> MediaStatus("Couldn’t load artwork.", onRetry = { attempt++ })
                categories.isEmpty() -> MediaStatus("No additional artwork is available.")
                selectedCategory != null -> {
                    val images = categories.firstOrNull { it.first == selectedCategory }?.second.orEmpty()
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 112.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(images, key = { _, imageUrl -> imageUrl }) { index, imageUrl ->
                            MediaImage(
                                model = imageUrl,
                                contentDescription = "$selectedCategory for $title",
                                contentScale = ContentScale.Crop,
                                enableViewer = true,
                                viewerImages = images,
                                viewerIndex = index,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(
                                        if (selectedCategory == "Backdrops" || selectedCategory == "Photos & Media") 1.6f else 0.72f
                                    )
                                    .clip(MaterialTheme.shapes.small)
                            )
                        }
                    }
                }
                else -> {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        items(categories) { (category, images) ->
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(category, style = MaterialTheme.typography.titleMedium)
                                    TextButton(onClick = { selectedCategory = category }) {
                                        Text("View All")
                                    }
                                }
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    itemsIndexed(images.take(8), key = { _, imageUrl -> imageUrl }) { index, imageUrl ->
                                        MediaImage(
                                            model = imageUrl,
                                            contentDescription = "$category for $title",
                                            contentScale = ContentScale.Crop,
                                            enableViewer = true,
                                            viewerImages = images,
                                            viewerIndex = index,
                                            modifier = Modifier
                                                .width(124.dp)
                                                .aspectRatio(
                                                    if (category == "Backdrops" || category == "Photos & Media") 1.6f else 0.72f
                                                )
                                                .clip(MaterialTheme.shapes.small)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
