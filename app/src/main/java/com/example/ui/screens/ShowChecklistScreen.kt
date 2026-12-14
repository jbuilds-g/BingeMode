package com.jbuilds.bingemode.ui.screens

import com.jbuilds.bingemode.ui.theme.elementBorder
import com.jbuilds.bingemode.ui.theme.screenBackground
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.*
import androidx.compose.ui.layout.ContentScale
import com.jbuilds.bingemode.ui.components.MediaImage
import com.jbuilds.bingemode.ui.components.SwitchWithStateIcon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jbuilds.bingemode.data.model.Show
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel
import com.jbuilds.bingemode.utils.AutoCheckHelper
import com.jbuilds.bingemode.utils.EpisodeTracker

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShowChecklistScreen(
    showId: Int,
    viewModel: BingeViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEditShow: (id: Int) -> Unit
) {
    val showState by viewModel.activeChecklistShow.collectAsState()
    val isLoading by viewModel.isLoadingChecklist.collectAsState()
    val use24HourClock by viewModel.use24HourClock.collectAsState()

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var seasonToDelete by remember { mutableStateOf<Int?>(null) }
    var showAddSeasonDialog by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    LaunchedEffect(showId) {
        viewModel.openShowChecklist(showId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .screenBackground()
    ) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = showState?.title ?: "Managing Program",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isLoading || showState == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                DetailSkeleton(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    checklist = true
                )
                ContainedLoadingIndicator(Modifier.align(Alignment.Center))
            }
        } else {
            val show = showState!!
            val currentSeasonDetails = show.seasonData.find { s -> s.number == show.season }
            val isMovie = show.isMovie()
            val episodeNamesList = currentSeasonDetails?.episodeList ?: emptyList()
            
            val sequentialAutoFill by viewModel.sequentialAutoFill.collectAsState()
            val watchedSet = remember(show.watchedEpisodes, show.season) {
                EpisodeTracker.getWatchedEpisodesForSeason(show.watchedEpisodes, show.season)
            }
            val watchedCount = watchedSet.size
            val totalEps = if (isMovie) 1 else (currentSeasonDetails?.episodes ?: maxOf(show.episode, watchedCount, 10))
            val allSeasonNums = (show.seasonData.map { it.number } + listOf(show.season, 1)).distinct().sorted()

            val autoMarkBanner by viewModel.autoMarkBanner.collectAsState()
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!isMovie && autoMarkBanner != null && autoMarkBanner?.showId == show.id) {
                    val banner = autoMarkBanner!!
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .elementBorder(MaterialTheme.shapes.large)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Rounded.AutoAwesome,
                                    contentDescription = "Automation Executed",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp).padding(top = 2.dp)
                                )
                                Column {
                                    Text(
                                        text = "Auto-Mark Executed",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Season ${banner.seasonNum} : Episode ${banner.episodeNum} was automatically checked today at ${banner.triggerTime}.",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { viewModel.dismissAutoMarkBanner() }) {
                                    Text("Dismiss", fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { viewModel.revertAutoMark() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Rounded.Undo,
                                        contentDescription = "Undo",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Revert", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

            if (isMovie) {
                MovieReleaseContent(show = show, onRemove = { showDeleteConfirm = true }, modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header details
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .elementBorder(MaterialTheme.shapes.medium)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                if (show.poster != null) {
                                    Box(
                                        modifier = Modifier
                                            .width(100.dp)
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp))
                                    ) {
                                        MediaImage(
                                            model = show.poster,
                                            contentDescription = show.title,
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                            enableViewer = true,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                
                                Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Season ${show.season} Tracking",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (show.rating > 0) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(12.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "${show.rating}",
                                                    fontWeight = FontWeight.SemiBold,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val progress = if (totalEps > 0) watchedCount.toFloat() / totalEps else 0f
                                    WatchProgress(progress)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Binge Progress: $watchedCount of $totalEps watched",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        AutoCheckConfigCard(
                            show = show,
                            use24HourClock = use24HourClock,
                            onSaveConfig = { enabled, days, time, type, count ->
                                viewModel.updateShowAutoCheck(show.id, enabled, days, time, type, count, showToast = false)
                            },
                            onTriggerManualCheck = {
                                viewModel.triggerManualAutoCheck(show.id)
                            }
                        )
                    }

                    // Material 3 Expressive Season Selector Pill Bar
                    item {
                        Column(
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Seasons",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 1.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Season ${show.season} Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (allSeasonNums.size > 1 && (show.tmdbId == null || show.season > 1)) {
                                        IconButton(
                                            onClick = { seasonToDelete = show.season },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Season ${show.season}",
                                                modifier = Modifier.size(15.dp),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }

                            androidx.compose.foundation.lazy.LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(allSeasonNums) { sNum ->
                                    val isSelected = sNum == show.season
                                    val sWatched = EpisodeTracker.getWatchedEpisodesForSeason(show.watchedEpisodes, sNum)
                                    val sData = show.seasonData.find { it.number == sNum }
                                    val sTotal = sData?.episodes ?: 0
                                    val isComplete = sTotal > 0 && sWatched.size >= sTotal

                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (!isSelected) {
                                                viewModel.selectSeason(show.id, sNum)
                                            }
                                        },
                                        label = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "Season $sNum",
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                                if (isComplete) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = "Completed",
                                                        modifier = Modifier.size(13.dp),
                                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                                    )
                                                } else if (sWatched.isNotEmpty()) {
                                                    Text(
                                                        text = "(${sWatched.size}${if (sTotal > 0) "/$sTotal" else ""})",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Normal
                                                    )
                                                }
                                            }
                                        },
                                        shape = MaterialTheme.shapes.small,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }

                                // "+ Season" is only for manually added shows since API shows have official season manifests
                                if (show.tmdbId == null) {
                                    item {
                                        val nextSeasonCandidate = (allSeasonNums.maxOrNull() ?: 1) + 1
                                        val prevSeason = show.seasonData.find { it.number == nextSeasonCandidate - 1 }
                                            ?: show.seasonData.maxByOrNull { it.number }
                                        val defaultEpisodes = prevSeason?.episodes?.takeIf { it > 0 } ?: (if (show.episode > 0) show.episode else 10)

                                        AssistChip(
                                            onClick = {
                                                showAddSeasonDialog = nextSeasonCandidate to defaultEpisodes
                                            },
                                            label = {
                                                Text(
                                                    text = "+ Season $nextSeasonCandidate",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            },
                                            shape = MaterialTheme.shapes.small
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Episodes",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }

                    items((1..totalEps).toList()) { epIndex ->
                        val isWatched = watchedSet.contains(epIndex)
                        val epObj = episodeNamesList.find { e -> e.number == epIndex }
                        val epTitle = epObj?.name ?: "Episode $epIndex"
                        val epOverview = epObj?.overview
                        val episodeImageCollection = episodeNamesList
                            .sortedBy { it.number }
                            .mapNotNull { episode ->
                                episode.stillPath?.let { "https://image.tmdb.org/t/p/original$it" }
                            }
                            .distinct()
                        val currentEpisodeImage = epObj?.stillPath?.let {
                            "https://image.tmdb.org/t/p/original$it"
                        }

                        EpisodeProgressRow(
                            seasonNum = show.season,
                            episodeNum = epIndex,
                            title = epTitle,
                            overview = epOverview,
                            runtime = epObj?.runtime,
                            thumbnailUrl = epObj?.stillPath?.let { "https://image.tmdb.org/t/p/w300$it" },
                            viewerImages = episodeImageCollection,
                            viewerIndex = episodeImageCollection.indexOf(currentEpisodeImage).coerceAtLeast(0),
                            isWatched = isWatched,
                            onClick = {
                                viewModel.setWatchedEpisode(show.id, epIndex)
                            }
                        )
                    }

                    // Finished season triggers
                    if (watchedCount >= totalEps && totalEps > 0) {
                        val nextSeasonObj = show.seasonData.find { s -> s.number == show.season + 1 }
                        if (nextSeasonObj != null) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                                    ),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .elementBorder(MaterialTheme.shapes.medium)
                                        .padding(vertical = 12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "Season Completed!",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.EmojiEvents,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                        Text(
                                            text = "You finished Season ${show.season}. Start Season ${show.season + 1} with ${nextSeasonObj.episodes} episodes?",
                                            fontSize = 13.sp,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                        )
                                        Button(
                                            onClick = {
                                                viewModel.startNextSeason(show.id, show.season + 1)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.tertiary
                                            )
                                        ) {
                                            Text("Start Season ${show.season + 1}")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Edit/Delete section
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { showDeleteConfirm = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    shape = RoundedCornerShape(100.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Delete Show", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }

                                if (show.tmdbId == null) {
                                    Button(
                                        onClick = {
                                            onNavigateToEditShow(show.id)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ),
                                        shape = RoundedCornerShape(100.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Edit Show", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (allSeasonNums.size > 1 && (show.tmdbId == null || show.season > 1)) {
                                OutlinedButton(
                                    onClick = { seasonToDelete = show.season },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(100.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Delete Season ${show.season}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (showState?.isMovie() == true) "Stop tracking movie?" else "Delete Tracked Series?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (showState?.isMovie() == true) "Remove '${showState?.title}' from tracking?" else "Are you sure you want to delete '${showState?.title}'? All tracked session history will be forgotten."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showState?.id?.let {
                            viewModel.deleteShow(it)
                        }
                        showDeleteConfirm = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(if (showState?.isMovie() == true) "Stop tracking" else "Delete Tracked Show")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (seasonToDelete != null) {
        val targetSeason = seasonToDelete!!
        AlertDialog(
            onDismissRequest = { seasonToDelete = null },
            title = { Text("Delete Season $targetSeason?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to delete Season $targetSeason from '${showState?.title}'? All logged episodes and tracking progress for this season will be removed.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showState?.let { s ->
                            viewModel.deleteSeason(s.id, targetSeason)
                        }
                        seasonToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete Season")
                }
            },
            dismissButton = {
                TextButton(onClick = { seasonToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddSeasonDialog != null) {
        val (seasonCandidate, defaultEpisodes) = showAddSeasonDialog!!
        var episodeCountText by remember(seasonCandidate) { mutableStateOf(defaultEpisodes.toString()) }
        var episodeCount by remember(seasonCandidate) { mutableIntStateOf(defaultEpisodes) }

        AlertDialog(
            onDismissRequest = { showAddSeasonDialog = null },
            title = {
                Text(
                    text = "Add Season $seasonCandidate",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Specify how many episodes Season $seasonCandidate will have. Defaults to $defaultEpisodes episodes based on the previous season.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                if (episodeCount > 1) {
                                    episodeCount--
                                    episodeCountText = episodeCount.toString()
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                        }
                        OutlinedTextField(
                            value = episodeCountText,
                            onValueChange = { input ->
                                val clean = input.filter { it.isDigit() }.take(4)
                                episodeCountText = clean
                                val parsed = clean.toIntOrNull()
                                if (parsed != null && parsed > 0) {
                                    episodeCount = parsed
                                }
                            },
                            modifier = Modifier
                                .width(90.dp)
                                .padding(horizontal = 8.dp),
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            )
                        )
                        FilledTonalIconButton(
                            onClick = {
                                episodeCount++
                                episodeCountText = episodeCount.toString()
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val count = episodeCountText.toIntOrNull() ?: episodeCount
                        showState?.let { s ->
                            viewModel.startNextSeason(
                                showId = s.id,
                                nextSeasonNum = seasonCandidate,
                                customEpisodeCount = count
                            )
                        }
                        showAddSeasonDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Add Season")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSeasonDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
}

@Composable
private fun MovieReleaseContent(show: Show, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    val days by produceState(initialValue = show.daysUntilRelease(), key1 = show.releaseDate) {
        while (true) {
            value = show.daysUntilRelease()
            kotlinx.coroutines.delay(60_000L)
        }
    }
    val remaining = days
    val status = when {
        remaining == null -> "Release date unavailable"
        remaining > 0L -> "Upcoming release"
        remaining == 0L -> "Releases today"
        else -> "Release date passed"
    }
    LazyColumn(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.largeIncreased,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth().elementBorder(MaterialTheme.shapes.largeIncreased)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.width(108.dp).aspectRatio(2f / 3f)
                            .clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (show.poster != null) {
                            MediaImage(model = show.poster, contentDescription = show.title,
                                contentScale = ContentScale.Crop, enableViewer = true, modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(Icons.Rounded.Movie, contentDescription = null, modifier = Modifier.size(36.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(show.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(status, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                        Text("Release date", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(if (remaining == null) "Unknown" else show.releaseDate.orEmpty(), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().elementBorder(MaterialTheme.shapes.largeIncreased),
                shape = MaterialTheme.shapes.largeIncreased,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(if (remaining != null && remaining > 0L) "Countdown to release" else status,
                        color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.SemiBold)
                    if (remaining != null && remaining > 0L) {
                        Text(remaining.toString(), fontSize = 48.sp, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(if (remaining == 1L) "day remaining" else "days remaining",
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                    } else {
                        Text(if (remaining == null) "Waiting for a confirmed date." else "Based on the listed release date.",
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }
        item {
            OutlinedButton(onClick = onRemove, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Stop tracking")
            }
        }
    }
}

@Composable
fun EpisodeProgressRow(
    seasonNum: Int,
    episodeNum: Int,
    title: String,
    overview: String?,
    runtime: Int? = null,
    thumbnailUrl: String? = null,
    viewerImages: List<String> = emptyList(),
    viewerIndex: Int = 0,
    isWatched: Boolean,
    onClick: () -> Unit
) {
    var expandedOverview by remember { mutableStateOf(false) }

    val containerColor by animateColorAsState(
        targetValue = if (isWatched) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "epContainerColor"
    )
    val runtimeLabel = com.jbuilds.bingemode.utils.RuntimeFormatter.format(runtime)

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isWatched) 0.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .elementBorder(MaterialTheme.shapes.medium)
            .clip(MaterialTheme.shapes.medium)
            .toggleable(value = isWatched, role = Role.Checkbox, onValueChange = { onClick() })
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(25.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(
                                if (isWatched) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainer
                            )
                            .border(
                                width = if (isWatched) 0.dp else 1.5.dp,
                                color = if (isWatched) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                shape = MaterialTheme.shapes.extraSmall
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isWatched) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .width(104.dp)
                        .height(64.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (!thumbnailUrl.isNullOrBlank()) {
                        MediaImage(
                            model = thumbnailUrl,
                            contentDescription = "Episode $episodeNum thumbnail",
                            contentScale = ContentScale.Crop,
                            enableViewer = true,
                            viewerImages = viewerImages,
                            viewerIndex = viewerIndex,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Movie,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "S$seasonNum E$episodeNum",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isWatched) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = if (isWatched) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (isWatched) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (runtimeLabel != null) {
                        Text(
                            text = runtimeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!overview.isNullOrBlank()) {
                    IconButton(
                        onClick = { expandedOverview = !expandedOverview },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (expandedOverview) Icons.Rounded.ExpandLess else Icons.Rounded.Info,
                            contentDescription = if (expandedOverview) "Less info" else "Show overview",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = expandedOverview && !overview.isNullOrBlank(),
                enter = expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()) +
                    fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec())
            ) {
                Column(
                    modifier = Modifier
                        .padding(top = 10.dp, start = 56.dp, end = 8.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(10.dp)
                ) {
                    Text(
                        text = overview ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun AutoCheckConfigCard(
    show: Show,
    use24HourClock: Boolean = true,
    onSaveConfig: (enabled: Boolean, days: String, time: String, type: String, count: Int) -> Unit,
    onTriggerManualCheck: () -> Unit = {}
) {
    var isExpanded by remember(show.id) { mutableStateOf(false) }
    var enabled by remember(show.id) { mutableStateOf(show.autoCheckEnabled) }
    val selectedType = "custom_days"
    var selectedDaysStr by remember(show.id) {
        val initialDays = if (show.autoCheckType == "daily") "1,2,3,4,5,6,7" else show.autoCheckDays
        mutableStateOf(if (initialDays.isBlank()) "1,2,3,4,5,6,7" else initialDays)
    }
    var timeStr by remember(show.id) { mutableStateOf(show.autoCheckTime) }
    var episodesCount by remember(show.id) { mutableIntStateOf(show.autoCheckCount) }

    val timeParts = timeStr.split(":")
    var selectedHour by remember(show.id) { mutableStateOf(timeParts.getOrNull(0) ?: "20") }
    var selectedMinute by remember(show.id) { mutableStateOf(timeParts.getOrNull(1) ?: "00") }

    val daysSet = remember(selectedDaysStr) {
        if (selectedDaysStr.isBlank()) emptySet()
        else selectedDaysStr.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    var showTimePicker by rememberSaveable(show.id) { mutableStateOf(false) }
    if (showTimePicker) {
        ScheduledTimePicker(
            hour = selectedHour.toIntOrNull()?.coerceIn(0, 23) ?: 20,
            minute = selectedMinute.toIntOrNull()?.coerceIn(0, 59) ?: 0,
            use24HourClock = use24HourClock,
            onDismiss = { showTimePicker = false },
            onSave = { hour, minute ->
                selectedHour = hour.toString().padStart(2, '0')
                selectedMinute = minute.toString().padStart(2, '0')
                timeStr = "$selectedHour:$selectedMinute"
                showTimePicker = false
                onSaveConfig(enabled, selectedDaysStr, timeStr, selectedType, episodesCount)
            }
        )
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "chevronRotation"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .elementBorder(MaterialTheme.shapes.large)
            .animateContentSize(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Collapsible Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (enabled) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Scheduled Auto-Check",
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            // Expressive status pill
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Text(
                                    text = if (enabled) "ACTIVE" else "OFF",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        Text(
                            text = if (enabled) {
                                AutoCheckHelper.formatNextScheduledTime(show, use24Hour = use24HourClock)
                            } else {
                                "Off • Tap to configure schedule"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SwitchWithStateIcon(
                        checked = enabled,
                        onCheckedChange = { isChecked ->
                            enabled = isChecked
                            onSaveConfig(isChecked, selectedDaysStr, "$selectedHour:$selectedMinute", selectedType, episodesCount)
                        }
                    )
                    IconButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.rotate(chevronRotation)
                        )
                    }
                }
            }

            // Collapsible Details Section
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()) +
                    fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec())
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.10f))

                    // Next Run Expressive Callout Banner
                    if (enabled) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccessTimeFilled,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Upcoming trigger",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = AutoCheckHelper.formatNextScheduledTime(show, use24Hour = use24HourClock),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }

                    // Schedule Quick Presets
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Presets",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val isDaily = daysSet.size == 7
                            val isWeekdays = daysSet == setOf(1, 2, 3, 4, 5)
                            val isWeekends = daysSet == setOf(6, 7)

                            listOf(
                                Triple("Daily", "1,2,3,4,5,6,7", isDaily),
                                Triple("Weekdays", "1,2,3,4,5", isWeekdays),
                                Triple("Weekends", "6,7", isWeekends)
                            ).forEach { (label, daysValue, isSelected) ->
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedDaysStr = daysValue
                                        onSaveConfig(enabled, daysValue, "$selectedHour:$selectedMinute", selectedType, episodesCount)
                                    },
                                    label = {
                                        Text(text = label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Trigger Days Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Custom days",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                "M" to 1,
                                "T" to 2,
                                "W" to 3,
                                "T" to 4,
                                "F" to 5,
                                "Sa" to 6,
                                "Su" to 7
                            ).forEach { (dayLabel, dayInt) ->
                                val isSelected = daysSet.contains(dayInt)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(MaterialTheme.shapes.small)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        )
                                        .clickable {
                                            val newSet = if (isSelected) daysSet - dayInt else daysSet + dayInt
                                            val newStr = newSet.sorted().joinToString(",")
                                            selectedDaysStr = newStr
                                            onSaveConfig(enabled, newStr, "$selectedHour:$selectedMinute", selectedType, episodesCount)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))

                    // Bottom Row: Time Picker and Episode Stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Trigger Time Box
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Trigger time",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp
                            )
                            Card(
                                onClick = { showTimePicker = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                shape = MaterialTheme.shapes.small,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth().heightIn(min = 48.dp)
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = formatDisplayTime(selectedHour, selectedMinute, use24HourClock),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Stepper for Episode Count
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Episodes to mark",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(MaterialTheme.colorScheme.surfaceContainer)
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                                        MaterialTheme.shapes.small
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clickable {
                                            if (episodesCount > 1) {
                                                episodesCount--
                                                onSaveConfig(enabled, selectedDaysStr, "$selectedHour:$selectedMinute", selectedType, episodesCount)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = episodesCount.toString(),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clickable {
                                            episodesCount++
                                            onSaveConfig(enabled, selectedDaysStr, "$selectedHour:$selectedMinute", selectedType, episodesCount)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Test Action: Run Check Now
                    FilledTonalButton(
                        onClick = onTriggerManualCheck,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Test Auto-Check Now (Mark $episodesCount Ep)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduledTimePicker(
    hour: Int,
    minute: Int,
    use24HourClock: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    val state = rememberTimePickerState(hour, minute, is24Hour = use24HourClock)
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    var useTextInput by rememberSaveable {
        mutableStateOf(configuration.screenHeightDp < 480 || configuration.screenWidthDp < 360 || configuration.fontScale >= 1.5f)
    }

    TimePickerDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scheduled check time") },
        modeToggleButton = {
            TextButton(onClick = { useTextInput = !useTextInput }) {
                Text(if (useTextInput) "Clock" else "Keyboard")
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(state.hour, state.minute) },
                enabled = !useTextInput || state.isInputValid
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        if (useTextInput) TimeInput(state) else TimePicker(state)
    }
}

private fun formatDisplayTime(hourStr: String, minuteStr: String, is24Hour: Boolean): String {
    val h = hourStr.toIntOrNull() ?: 20
    val m = minuteStr.toIntOrNull() ?: 0
    return if (is24Hour) {
        String.format("%02d:%02d", h, m)
    } else {
        val amPm = if (h >= 12) "PM" else "AM"
        val displayHour = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        String.format("%d:%02d %s", displayHour, m, amPm)
    }
}
