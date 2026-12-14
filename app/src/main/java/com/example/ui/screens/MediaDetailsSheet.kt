package com.jbuilds.bingemode.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.jbuilds.bingemode.data.model.Show
import com.jbuilds.bingemode.data.repository.DiscoveryDetail
import com.jbuilds.bingemode.ui.components.MediaImage
import com.jbuilds.bingemode.ui.theme.elementBorder
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel
import java.util.Locale
import kotlinx.coroutines.CancellationException

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun MediaDetailsSheet(
    item: Show,
    viewModel: BingeViewModel,
    onDismiss: () -> Unit,
    onTrack: () -> Unit,
    onOpenArtwork: () -> Unit
) {
    val tmdbId = item.tmdbId
    val isMovie = item.isMovie()
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    var attempt by remember(item) { mutableIntStateOf(0) }
    var loading by remember(item) { mutableStateOf(tmdbId != null) }
    var failed by remember(item) { mutableStateOf(false) }
    var detail by remember(item) { mutableStateOf<DiscoveryDetail?>(null) }

    LaunchedEffect(item, attempt) {
        if (tmdbId == null) return@LaunchedEffect
        loading = true
        failed = false
        try {
            detail = viewModel.fetchDiscoveryDetail(tmdbId, isMovie)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
        loading = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (loading) {
                DetailSkeleton()
            } else {
                val posterShape = MaterialTheme.shapes.medium
                val rating = detail?.rating?.takeIf { it > 0.0 } ?: item.rating
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .aspectRatio(0.68f)
                            .elementBorder(posterShape)
                            .clip(posterShape)
                            .background(colors.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        val poster = detail?.poster ?: item.poster
                        if (poster.isNullOrBlank()) {
                            Icon(Icons.Rounded.Movie, contentDescription = null, tint = colors.onSurfaceVariant)
                        } else {
                            MediaImage(
                                model = poster,
                                contentDescription = "Poster for ${item.title}",
                                contentScale = ContentScale.Crop,
                                enableViewer = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(detail?.title ?: item.title, style = typography.titleLarge)
                        Text(
                            text = if (isMovie) "Movie" else "TV series",
                            style = typography.labelMedium,
                            color = if (isMovie) colors.onTertiaryContainer else colors.onSecondaryContainer,
                            modifier = Modifier
                                .background(
                                        if (isMovie) colors.tertiaryContainer else colors.secondaryContainer,
                                        MaterialTheme.shapes.extraSmall
                                    )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        listOfNotNull(detail?.dateOrSeason, detail?.runtimeOrEpisodes)
                            .filter { it.isNotBlank() }
                            .forEach { Text(it, style = typography.bodySmall, color = colors.onSurfaceVariant) }
                        if (rating > 0.0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = colors.primary, modifier = Modifier.size(14.dp))
                                Text(String.format(Locale.US, "%.1f / 10", rating), style = typography.labelLarge)
                            }
                        }
                    }
                }

                if (failed) {
                    MediaStatus("Couldn’t load title details.", onRetry = { attempt++ })
                } else {
                    detail?.genres?.takeIf { it.isNotEmpty() }?.let { genres ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Genres", style = typography.titleSmall)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                genres.forEach { genre ->
                                    Text(
                                        genre,
                                        style = typography.labelMedium,
                                        color = colors.onSecondaryContainer,
                                        modifier = Modifier
                                            .background(colors.secondaryContainer, MaterialTheme.shapes.small)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider()
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Synopsis", style = typography.titleSmall)
                        Text(
                            detail?.overview?.takeIf { it.isNotBlank() } ?: "No synopsis is available.",
                            style = typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                if (!isMovie || detail?.let { item.canTrack(it.dateOrSeason) } == true) {
                    Button(onClick = onTrack, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text("Track in BingeMode")
                    }
                }
                if (tmdbId != null) {
                    OutlinedButton(onClick = onOpenArtwork, modifier = Modifier.fillMaxWidth()) {
                        Text("Photos & artwork")
                    }
                }
            }
        }
    }
}
