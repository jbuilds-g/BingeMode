package com.jbuilds.bingemode.ui.screens

import com.jbuilds.bingemode.ui.theme.elementBorder
import com.jbuilds.bingemode.ui.theme.screenBackground
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jbuilds.bingemode.ui.components.MediaImage
import com.jbuilds.bingemode.data.model.Show
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SectionGridScreen(
    sectionId: String,
    viewModel: BingeViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToArtworkGallery: (Show) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Determine user friendly title of the section
    val sectionTitle = when (sectionId) {
        "coming_soon" -> "Coming Soon"
        "trending_movies" -> "Trending Movies"
        "top_rated_movies" -> "Best Movies of All Time"
        "trending_tv" -> "Trending TV Series"
        "top_rated_tv" -> "Highly Rated Series"
        "popular_tv" -> "Popular Series Right Now"
        else -> {
            val genreIds = sectionId.removePrefix("genre_").split("_").mapNotNull { it.toIntOrNull() }
            val genreName = mapOf(
                "28_10759" to "Action", "12_10759" to "Adventure", "16_16" to "Animation",
                "35_35" to "Comedy", "80_80" to "Crime", "99_99" to "Documentary",
                "18_18" to "Drama", "10751_10751" to "Family", "14_10765" to "Fantasy",
                "9648_9648" to "Mystery", "878_10765" to "Science Fiction",
                "10752_10768" to "War", "37_37" to "Western"
            )[genreIds.joinToString("_")]
            if (genreName != null) genreName else "Discover Feed"
        }
    }
    
    var itemsList by remember(sectionId) { mutableStateOf<List<Show>>(emptyList()) }
    var currentPage by remember(sectionId) { mutableIntStateOf(1) }
    var isLoadingInitial by remember(sectionId) { mutableStateOf(true) }
    var isLoadingMore by remember(sectionId) { mutableStateOf(false) }
    var hasCompletedAllPages by remember(sectionId) { mutableStateOf(false) }
    var initialFailed by remember(sectionId) { mutableStateOf(false) }
    var pageFailed by remember(sectionId) { mutableStateOf(false) }
    var initialAttempt by remember(sectionId) { mutableIntStateOf(0) }
    var pageAttempt by remember(sectionId) { mutableIntStateOf(0) }
    var selectedItem by remember(sectionId) { mutableStateOf<Show?>(null) }

    LaunchedEffect(sectionId, initialAttempt) {
        isLoadingInitial = true
        initialFailed = false
        val results = viewModel.fetchSectionPage(sectionId, 1)
        initialFailed = results == null
        itemsList = results.orEmpty().distinctBy { it.sectionItemKey() }
        isLoadingInitial = false
    }

    val gridState = rememberLazyGridState()
    val nearEnd by remember {
        derivedStateOf {
            val info = gridState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index
            lastVisible != null && lastVisible >= itemsList.size - 3
        }
    }

    LaunchedEffect(sectionId, nearEnd, currentPage, isLoadingInitial, pageAttempt) {
        if (!nearEnd || isLoadingInitial || isLoadingMore || initialFailed || pageFailed ||
            hasCompletedAllPages || itemsList.isEmpty()
        ) return@LaunchedEffect

        isLoadingMore = true
        scope.launch {
            try {
                val nextPage = currentPage + 1
                val results = viewModel.fetchSectionPage(sectionId, nextPage)
                when {
                    results == null -> pageFailed = true
                    results.isEmpty() -> hasCompletedAllPages = true
                    else -> {
                        val updated = (itemsList + results).distinctBy { it.sectionItemKey() }
                        hasCompletedAllPages = updated.size == itemsList.size
                        itemsList = updated
                        currentPage = nextPage
                    }
                }
            } finally {
                isLoadingMore = false
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().screenBackground(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = sectionTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isLoadingInitial) {
                GridSkeleton(Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            } else if (initialFailed) {
                MediaStatus("Couldn’t load this section.", onRetry = { initialAttempt++ })
            } else if (itemsList.isEmpty()) {
                MediaStatus("No titles are available in this section.")
            } else {
                LazyVerticalGrid(
                    state = gridState,
                    columns = if (maxWidth < 480.dp) GridCells.Fixed(2) else GridCells.Adaptive(160.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(itemsList, key = { it.sectionItemKey() }) { item ->
                        GridDiscoveryCard(item = item, showRegionalMovieDate = sectionId == "coming_soon") {
                            selectedItem = item
                        }
                    }
                    
                    if (isLoadingMore) {
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                            GridSkeleton(rows = 1)
                        }
                    } else if (pageFailed) {
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                            MediaStatus("Couldn’t load more titles.", onRetry = {
                                pageFailed = false
                                pageAttempt++
                            })
                        }
                    }
                }
            }
        }
    }
    
    selectedItem?.let { item ->
        MediaDetailsSheet(
            item = item,
            viewModel = viewModel,
            onDismiss = { selectedItem = null },
            onTrack = {
                viewModel.trackDiscoveredShow(item, context)
                selectedItem = null
            },
            onOpenArtwork = {
                selectedItem = null
                onNavigateToArtworkGallery(item)
            }
        )
    }

}

@Composable
fun GridDiscoveryCard(
    item: Show,
    showRegionalMovieDate: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .elementBorder(MaterialTheme.shapes.medium)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.68f)
                    .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
            ) {
                if (item.poster != null) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        MediaImage(
                            model = item.poster,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        colors = listOf(androidx.compose.ui.graphics.Color.Transparent, androidx.compose.ui.graphics.Color.Black.copy(alpha=0.4f)),
                                        startY = 150f
                                    )
                                )
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Movie, contentDescription = null, modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                
                if (item.rating > 0.0) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .align(Alignment.TopStart),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(11.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = String.format("%.1f", item.rating),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
            
            // "And there are only two posters side by side, two lines."
            // Enabling maxLines = 2 for rich title descriptions, with centered typography alignment.
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                minLines = 2, // Keeps layout alignment uniform across both posters
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                textAlign = TextAlign.Center
            )

            if ((!item.isMovie() || showRegionalMovieDate) && !item.releaseDate.isNullOrBlank()) {
                Text(
                    text = item.releaseDate,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

private fun Show.sectionItemKey(): String = "${if (isMovie()) "movie" else "tv"}:${tmdbId ?: id}"
