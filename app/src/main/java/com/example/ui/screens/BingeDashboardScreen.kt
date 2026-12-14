package com.jbuilds.bingemode.ui.screens

import com.jbuilds.bingemode.ui.theme.elementBorder
import com.jbuilds.bingemode.ui.theme.screenBackground
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import kotlinx.coroutines.launch
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import com.jbuilds.bingemode.ui.components.MediaImage
import com.jbuilds.bingemode.data.model.Show
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel
import com.jbuilds.bingemode.ui.viewmodel.DiscoveryState
import com.jbuilds.bingemode.ui.viewmodel.SearchFilter
import com.jbuilds.bingemode.ui.viewmodel.matchesTrackedTitle
import com.jbuilds.bingemode.ui.viewmodel.matchingTitles
import com.jbuilds.bingemode.ui.viewmodel.searchMatches

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BingeDashboardScreen(
    viewModel: BingeViewModel,
    onNavigateToAddShow: () -> Unit,
    onNavigateToChecklist: (showId: Int) -> Unit,
    onNavigateToSectionGrid: (sectionId: String) -> Unit,
    onOpenSettingsPage: (SettingsPage) -> Unit,
    onNavigateToArtworkGallery: (Show) -> Unit
) {
    val shows by viewModel.trackedShows.collectAsState()
    var showDeleteConfirmDialogForId by remember { mutableStateOf<Int?>(null) }
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    var requestDiscoverSearch by remember { mutableStateOf(false) }
    var libraryQuery by rememberSaveable { mutableStateOf("") }
    var libraryFilterIndex by rememberSaveable { mutableIntStateOf(0) }
    var isFabExpanded by remember { mutableStateOf(false) }
    var selectedDiscoveryItem by remember { mutableStateOf<Show?>(null) }
    val hideNavLabels by viewModel.hideNavLabels.collectAsState()
    val context = LocalContext.current
    val motion = MaterialTheme.motionScheme

    fun selectTab(tab: Int, focusSearch: Boolean = false) {
        requestDiscoverSearch = focusSearch
        activeTab = tab
    }

    BackHandler(enabled = activeTab == 2) { selectTab(0) }

    BoxWithConstraints(Modifier.fillMaxSize().screenBackground()) {
        val useRail = maxWidth >= 840.dp && maxHeight >= 480.dp
        val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        val showToolbarSearch = maxWidth >= 300.dp
        val railWidth = 96.dp
        val destinations = listOf(
            Triple(0, Icons.Rounded.Explore, "Discover"),
            Triple(1, Icons.Rounded.VideoLibrary, "Library"),
            Triple(2, Icons.Rounded.Settings, "Settings")
        )
        if (useRail) {
            NavigationRail(
                modifier = Modifier.fillMaxHeight().width(railWidth),
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                header = {
                    FloatingActionButton(
                        onClick = onNavigateToAddShow,
                        modifier = Modifier.elementBorder(FloatingActionButtonDefaults.shape)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Show")
                    }
                }
            ) {
                destinations.forEach { (tab, icon, label) ->
                    NavigationRailItem(
                        selected = activeTab == tab,
                        onClick = { selectTab(tab) },
                        icon = { Icon(icon, contentDescription = if (hideNavLabels) label else null) },
                        label = if (hideNavLabels) null else { { Text(label, maxLines = 1) } }
                    )
                }
            }
        }

        Scaffold(
            modifier = Modifier.padding(start = if (useRail) railWidth else 0.dp),
            containerColor = Color.Transparent,
            topBar = {
                if (activeTab < 2) {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(id = com.jbuilds.bingemode.R.drawable.ic_app_logo),
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "BingeMode",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        ),
                        actions = {
                            if (useRail || !showToolbarSearch) {
                                IconButton(onClick = { selectTab(0, focusSearch = true) }) {
                                    Icon(Icons.Rounded.Search, contentDescription = "Search Discover")
                                }
                            }
                            if (!useRail) IconButton(onClick = { selectTab(2) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Settings",
                                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                                )
                            }
                        }
                    )
                }
            },
        bottomBar = {
            if (!useRail && !keyboardVisible) Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                BoxWithConstraints {
                    val colors = MaterialTheme.colorScheme
                    val labelStyle = MaterialTheme.typography.labelLarge
                    val actions = if (showToolbarSearch) {
                        destinations.toMutableList().apply {
                            add(1, Triple(-1, Icons.Rounded.Search, "Search Discover"))
                        }
                    } else destinations
                    val tabLabel = destinations.firstOrNull { it.first == activeTab }?.third.orEmpty()
                    val iconTarget = 48.dp
                    val buttonPadding = 12.dp
                    val iconSize = 20.dp
                    val labelGap = 4.dp
                    val toolbarPadding = 4.dp
                    val fabWidth = 56.dp
                    val fabGap = 12.dp
                    val gapCount = actions.size - 1
                    val fixedWidth = toolbarPadding * 2 + fabWidth + fabGap
                    val actionGap = ((maxWidth - fixedWidth - iconTarget * actions.size) / gapCount)
                        .coerceIn(0.dp, 8.dp)
                    val chromeWidth = (iconTarget + actionGap) * gapCount +
                        buttonPadding * 2 + iconSize + labelGap + fixedWidth
                    val labelWidth = rememberTextMeasurer().measure(tabLabel, labelStyle).size.width
                    val showLabel = !hideNavLabels && with(LocalDensity.current) {
                        labelWidth <= (maxWidth - chromeWidth).roundToPx()
                    }
                    val toolbarShape = FloatingToolbarDefaults.ContainerShape
                    val toolbarMaxWidth = (maxWidth - fabWidth - fabGap).coerceAtLeast(0.dp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(fabGap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalFloatingToolbar(
                            expanded = true,
                            modifier = Modifier
                                .widthIn(max = toolbarMaxWidth)
                                .border(1.dp, colors.outline.copy(alpha = 0.65f), toolbarShape),
                            shape = toolbarShape,
                            contentPadding = PaddingValues(horizontal = toolbarPadding, vertical = 4.dp),
                            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                                toolbarContainerColor = colors.surfaceContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(actionGap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                actions.forEach { (tab, icon, label) ->
                                    if (activeTab == tab && showLabel) {
                                        FilledTonalButton(
                                            onClick = { selectTab(tab) },
                                            contentPadding = PaddingValues(horizontal = buttonPadding, vertical = 10.dp),
                                            modifier = Modifier.semantics {
                                                role = Role.Tab
                                                selected = true
                                            }
                                        ) {
                                            Icon(icon, contentDescription = null, modifier = Modifier.size(iconSize))
                                            Spacer(Modifier.width(labelGap))
                                            Text(label, style = labelStyle, maxLines = 1)
                                        }
                                    } else if (tab == -1) {
                                        IconButton(
                                            onClick = { selectTab(0, focusSearch = true) },
                                            modifier = Modifier.width(iconTarget)
                                        ) {
                                            Icon(icon, contentDescription = label)
                                        }
                                    } else {
                                        FilledTonalIconToggleButton(
                                            checked = activeTab == tab,
                                            onCheckedChange = { selectTab(tab) },
                                            modifier = Modifier.width(iconTarget).semantics {
                                                role = Role.Tab
                                                selected = activeTab == tab
                                            },
                                            colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                                                containerColor = Color.Transparent
                                            )
                                        ) {
                                            Icon(icon, contentDescription = label)
                                        }
                                    }
                                }
                            }
                        }
                        FloatingToolbarDefaults.StandardFloatingActionButton(
                            onClick = onNavigateToAddShow,
                            containerColor = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                            modifier = Modifier.size(fabWidth)
                                .elementBorder(FloatingActionButtonDefaults.shape)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add Show")
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        val viewportPadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection),
            top = innerPadding.calculateTopPadding(),
            end = innerPadding.calculateEndPadding(layoutDirection)
        )
        // Apply the measured toolbar clearance inside each scrollable viewport.
        val bottomContentPadding = if (keyboardVisible) 0.dp else innerPadding.calculateBottomPadding()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(viewportPadding)
                .consumeWindowInsets(viewportPadding)
                .imePadding()
        ) {
        androidx.compose.animation.AnimatedContent(
            targetState = activeTab,
            label = "tab_content_animation",
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (
                    androidx.compose.animation.slideInHorizontally(
                        animationSpec = motion.defaultSpatialSpec()
                    ) { direction * (it / 12) } +
                        androidx.compose.animation.fadeIn(
                            animationSpec = motion.defaultEffectsSpec()
                        ) +
                        androidx.compose.animation.scaleIn(
                            initialScale = 0.985f,
                            animationSpec = motion.defaultSpatialSpec()
                        )
                ).togetherWith(
                    androidx.compose.animation.slideOutHorizontally(
                        animationSpec = motion.fastSpatialSpec()
                    ) { -direction * (it / 18) } +
                        androidx.compose.animation.fadeOut(
                            animationSpec = motion.defaultEffectsSpec()
                        ) +
                        androidx.compose.animation.scaleOut(
                            targetScale = 0.99f,
                            animationSpec = motion.fastSpatialSpec()
                        )
                )
            }
        ) { tab ->
            if (tab == 1) {
                // TRACKED LIBRARY VIEW
                Column(modifier = Modifier.fillMaxSize()) {
                    TitleSearchField(
                        query = libraryQuery,
                        onQueryChange = { libraryQuery = it },
                        placeholder = "Search your library"
                    )
                    if (shows.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                                .padding(bottom = bottomContentPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(MaterialTheme.shapes.largeIncreased)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Movie,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "Library Empty",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Tap the '+' button in the bottom corner to track your first series.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.widthIn(max = 280.dp),
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    } else {
                        val filterOptions = listOf("All", "TV", "Movies", "Done")
                        val libraryFilter = when (libraryFilterIndex) {
                            1 -> "tv"
                            2 -> "movie"
                            3 -> "completed"
                            else -> "all"
                        }
                        var isStatsExpanded by remember { mutableStateOf(false) }

                        val allSeries = shows.filterNot { it.isMovie() }
                        val completedTracked = shows.filter { show ->
                            if (show.isMovie()) {
                                false
                            } else {
                                val currentSeasonObj = show.seasonData.find { s -> s.number == show.season }
                                val totalEpisodes = currentSeasonObj?.episodes ?: 0
                                totalEpisodes > 0 && show.episode >= totalEpisodes
                            }
                        }

                        val totalEpisodesWatched = allSeries.sumOf { it.episode }
                        val totalTrackedTitles = shows.size
                        val completionPercent = if (allSeries.isNotEmpty()) {
                            (completedTracked.size.toFloat() / allSeries.size.toFloat()).coerceIn(0f, 1f)
                        } else 0f

                        val matches = remember(shows, libraryQuery) { shows.matchingTitles(libraryQuery) }
                        val tvShowsTracked = matches.filterNot { it.isMovie() }
                        val moviesTracked = matches.filter { it.isMovie() }
                        val completedMatches = completedTracked.matchingTitles(libraryQuery)

                        // Collapsible Expressive Analytics Card (collapsible by default)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            ),
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .elementBorder(MaterialTheme.shapes.large)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isStatsExpanded = !isStatsExpanded },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Analytics,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "Library overview",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodySmall,
                                                letterSpacing = 0.5.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "$totalTrackedTitles titles • ${completedTracked.size} completed",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { isStatsExpanded = !isStatsExpanded },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isStatsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = if (isStatsExpanded) "Collapse statistics" else "Expand statistics",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                AnimatedVisibility(
                                    visible = isStatsExpanded,
                                    enter = androidx.compose.animation.expandVertically(animationSpec = motion.defaultSpatialSpec()) +
                                        androidx.compose.animation.fadeIn(animationSpec = motion.defaultEffectsSpec()),
                                    exit = androidx.compose.animation.shrinkVertically(animationSpec = motion.fastSpatialSpec()) +
                                        androidx.compose.animation.fadeOut(animationSpec = motion.defaultEffectsSpec())
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                modifier = Modifier.weight(1f),
                                                shape = MaterialTheme.shapes.medium,
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                                                )
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text("Titles", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text("$totalTrackedTitles", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Surface(
                                                modifier = Modifier.weight(1f),
                                                shape = MaterialTheme.shapes.medium,
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                                                )
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text("Episodes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text("$totalEpisodesWatched", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Surface(
                                                modifier = Modifier.weight(1f),
                                                shape = MaterialTheme.shapes.medium,
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                                                )
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text("Finished", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text("${completedTracked.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("Series Completion", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("${(completionPercent * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            }
                                            WatchProgress(completionPercent)
                                        }
                                    }
                                }
                            }
                        }

                        BoxWithConstraints(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            val filterCounts = listOf(matches.size, tvShowsTracked.size, moviesTracked.size, completedMatches.size)
                            val countedLabels = filterOptions.mapIndexed { index, label -> "$label (${filterCounts[index]})" }
                            val filterLabelStyle = MaterialTheme.typography.labelMedium
                            val textMeasurer = rememberTextMeasurer()
                            val density = LocalDensity.current
                            val cellWidth = (maxWidth - ButtonGroupDefaults.HorizontalArrangement.spacing * filterOptions.lastIndex) / filterOptions.size
                            val showCounts = with(density) {
                                countedLabels.all {
                                    textMeasurer.measure(it, filterLabelStyle, maxLines = 1, softWrap = false).size.width <=
                                        (cellWidth * (1f - ButtonGroupDefaults.ExpandedRatio) - 16.dp).roundToPx()
                                }
                            }
                            val buttonPadding = if (showCounts) 8.dp else 4.dp
                            val buttonLabels = if (showCounts) countedLabels else filterOptions
                            val equalWidths = with(density) {
                                buttonLabels.all {
                                    textMeasurer.measure(it, filterLabelStyle, maxLines = 1, softWrap = false).size.width <=
                                        (cellWidth - buttonPadding * 2).roundToPx()
                                }
                            }
                            ButtonGroup(
                                overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) },
                                modifier = Modifier.fillMaxWidth().selectableGroup()
                            ) {
                                filterOptions.indices.forEach { index ->
                                    val countedLabel = countedLabels[index]
                                    val buttonLabel = buttonLabels[index]
                                    val checked = libraryFilterIndex == index
                                    customItem(
                                        buttonGroupContent = {
                                            val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                                            val shapes = when (index) {
                                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                                filterOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                            }
                                            ToggleButton(
                                                checked = checked,
                                                onCheckedChange = { libraryFilterIndex = index },
                                                shapes = shapes,
                                                colors = ToggleButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                                ),
                                                interactionSource = interaction,
                                                contentPadding = PaddingValues(horizontal = buttonPadding),
                                                modifier = Modifier
                                                    .then(if (equalWidths) Modifier.weight(1f) else Modifier)
                                                    .then(if (showCounts) Modifier.animateWidth(interaction) else Modifier)
                                                    .semantics {
                                                        role = Role.RadioButton
                                                        selected = checked
                                                        if (!showCounts) contentDescription = countedLabel
                                                    }
                                            ) {
                                                Text(buttonLabel, style = filterLabelStyle, maxLines = 1)
                                            }
                                        },
                                        menuContent = { menu ->
                                            DropdownMenuItem(
                                                text = { Text(countedLabel) },
                                                onClick = {
                                                    libraryFilterIndex = index
                                                    menu.dismiss()
                                                },
                                                modifier = Modifier.semantics {
                                                    role = Role.RadioButton
                                                    selected = checked
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        if (libraryFilter == "all" && libraryQuery.isBlank()) {
                            androidx.compose.foundation.lazy.LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = bottomContentPadding + 16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                item {
                                    Column {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "TV Series (${tvShowsTracked.size})",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            if (tvShowsTracked.size > 2) {
                                                TextButton(onClick = { libraryFilterIndex = 1 }) {
                                                    Text("See All", style = MaterialTheme.typography.bodySmall)
                                                }
                                            }
                                        }

                                        if (tvShowsTracked.isEmpty()) {
                                            Card(
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                                ),
                                                shape = MaterialTheme.shapes.small,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp)
                                                    .elementBorder(MaterialTheme.shapes.small)
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(16.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        "No tracked TV series yet.",
                                                        fontSize = 13.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        } else {
                                            LazyRow(
                                                contentPadding = PaddingValues(horizontal = 16.dp),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                items(tvShowsTracked, key = { it.id }) { show ->
                                                    Box(modifier = Modifier.width(160.dp)) {
                                                        ShowGridCard(
                                                            show = show,
                                                            onClick = { onNavigateToChecklist(show.id) },
                                                            onLongClick = { showDeleteConfirmDialogForId = show.id },
                                                            onQuickDelete = { showDeleteConfirmDialogForId = show.id }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    Column {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Theatrical Movies (${moviesTracked.size})",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            if (moviesTracked.size > 2) {
                                                TextButton(onClick = { libraryFilterIndex = 2 }) {
                                                    Text("See All", style = MaterialTheme.typography.bodySmall)
                                                }
                                            }
                                        }

                                        if (moviesTracked.isEmpty()) {
                                            Card(
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                                ),
                                                shape = MaterialTheme.shapes.small,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp)
                                                    .elementBorder(MaterialTheme.shapes.small)
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(16.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        "No actively tracked movies yet. Track an upcoming release to try!",
                                                        fontSize = 13.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        } else {
                                            LazyRow(
                                                contentPadding = PaddingValues(horizontal = 16.dp),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                items(moviesTracked, key = { it.id }) { show ->
                                                    Box(modifier = Modifier.width(160.dp)) {
                                                        ShowGridCard(
                                                            show = show,
                                                            onClick = { onNavigateToChecklist(show.id) },
                                                            onLongClick = { showDeleteConfirmDialogForId = show.id },
                                                            onQuickDelete = { showDeleteConfirmDialogForId = show.id }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val visibleTitles = when (libraryFilter) {
                                "tv" -> tvShowsTracked
                                "movie" -> moviesTracked
                                "completed" -> completedMatches
                                else -> matches
                            }
                            LibraryGrid(
                                titles = visibleTitles,
                                bottomContentPadding = bottomContentPadding,
                                emptyMessage = when {
                                    libraryQuery.isNotBlank() -> "No matching titles in this section."
                                    libraryFilter == "tv" -> "No tracked TV shows."
                                    libraryFilter == "movie" -> "No tracked movies."
                                    else -> "No completed shows."
                                },
                                onOpen = onNavigateToChecklist,
                                onDelete = { showDeleteConfirmDialogForId = it }
                            )
                        }
                    }
                }
            } else if (tab == 0) {
                val discoveryState by viewModel.discoveryState.collectAsState()
                when (discoveryState) {
                    DiscoveryState.RESTORING -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            LoadingIndicator()
                        }
                        return@AnimatedContent
                    }
                    DiscoveryState.NEEDS_KEY, DiscoveryState.INVALID_KEY -> {
                        LaunchedEffect(requestDiscoverSearch) { requestDiscoverSearch = false }
                        DiscoverySetup(
                            invalidKey = discoveryState == DiscoveryState.INVALID_KEY,
                            bottomContentPadding = bottomContentPadding,
                            onSave = viewModel::saveApiKey
                        )
                        return@AnimatedContent
                    }
                    else -> Unit
                }

                // DISCOVERY CAROUSELS VIEW
                val tvShows by viewModel.trendingTvShows.collectAsState()
                val movies by viewModel.trendingMovies.collectAsState()
                val upcomingMovies by viewModel.upcomingMovies.collectAsState()
                val topRatedMovies by viewModel.topRatedMovies.collectAsState()
                val topRatedTvShows by viewModel.topRatedTvShows.collectAsState()
                val popularTvShows by viewModel.popularTvShows.collectAsState()
                val apiKey by viewModel.tmdbApiKey.collectAsState()
                val searchQuery by viewModel.searchQuery.collectAsState()
                val catalogResults by viewModel.searchResults.collectAsState()
                val searchFilter by viewModel.searchFilter.collectAsState()
                val searchResults = remember(searchFilter, searchQuery, catalogResults, shows) {
                    searchMatches(searchFilter, searchQuery, catalogResults, shows)
                }
                val searchingLibrary = searchFilter == SearchFilter.LIBRARY
                val showLibraryResults = searchingLibrary && searchQuery.isNotBlank()
                val isSearching by viewModel.isSearching.collectAsState()
                val searchFailed by viewModel.searchFailed.collectAsState()
 
                val discoveryScrollState = rememberScrollState()
                val searchFocus = remember { FocusRequester() }
                val keyboard = LocalSoftwareKeyboardController.current
                val genreSectionOffsets = remember { mutableStateMapOf<String, Int>() }
                val discoveryGenres = remember {
                    listOf(
                        Triple("Action", 28, 10759),
                        Triple("Adventure", 12, 10759),
                        Triple("Animation", 16, 16),
                        Triple("Comedy", 35, 35),
                        Triple("Crime", 80, 80),
                        Triple("Documentary", 99, 99),
                        Triple("Drama", 18, 18),
                        Triple("Family", 10751, 10751),
                        Triple("Fantasy", 14, 10765),
                        Triple("Horror", 27, 0),
                        Triple("Music", 10402, 0),
                        Triple("Mystery", 9648, 9648),
                        Triple("Romance", 10749, 0),
                        Triple("Science Fiction", 878, 10765),
                        Triple("Thriller", 53, 0),
                        Triple("War", 10752, 10768),
                        Triple("Western", 37, 37)
                    )
                }
                var visibleGenreCount by remember { mutableIntStateOf(0) }
                var pendingGenreScrollKey by remember { mutableStateOf<String?>(null) }
                val genreResults = remember { mutableStateMapOf<String, List<Show>>() }
                val genreLoadQueue = remember { mutableStateListOf<String>() }
                val loadedGenreKeys = remember { mutableStateListOf<String>() }
                val failedGenreKeys = remember { mutableStateListOf<String>() }

                fun requestGenreLoad(key: String, retryFailed: Boolean = false) {
                    if (
                        key !in loadedGenreKeys &&
                        key !in genreLoadQueue &&
                        (retryFailed || key !in failedGenreKeys)
                    ) {
                        if (retryFailed) failedGenreKeys.remove(key)
                        genreLoadQueue.add(key)
                    }
                }

                LaunchedEffect(apiKey) {
                    if (apiKey.isNotBlank()) {
                        snapshotFlow { genreLoadQueue.firstOrNull() }
                            .filterNotNull()
                            .collect { key ->
                                genreLoadQueue.remove(key)
                                var results = emptyList<Show>()
                                for (attempt in 0..2) {
                                    results = viewModel.fetchSectionPage("genre_${key}", 1).orEmpty()
                                    if (results.isNotEmpty()) break
                                    if (attempt < 2) kotlinx.coroutines.delay(700L * (attempt + 1))
                                }
                                if (results.isNotEmpty()) {
                                    genreResults[key] = results
                                    loadedGenreKeys.add(key)
                                } else {
                                    failedGenreKeys.add(key)
                                }
                                kotlinx.coroutines.delay(900L)
                            }
                    }
                }

                // Run after Discover enters AnimatedContent and its input is attached.
                if (requestDiscoverSearch && activeTab == 0) {
                    LaunchedEffect(Unit) {
                        pendingGenreScrollKey = null
                        discoveryScrollState.scrollTo(0)
                        searchFocus.requestFocus()
                        keyboard?.show()
                        requestDiscoverSearch = false
                    }
                }

                LaunchedEffect(pendingGenreScrollKey, visibleGenreCount) {
                    val key = pendingGenreScrollKey ?: return@LaunchedEffect
                    val offset = snapshotFlow { genreSectionOffsets[key] }
                        .filterNotNull()
                        .first()
                    discoveryScrollState.animateScrollTo(offset)
                    pendingGenreScrollKey = null
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (showLibraryResults) Modifier
                            else Modifier.verticalScroll(discoveryScrollState)
                                .padding(bottom = bottomContentPadding + 32.dp)
                        ),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    TitleSearchField(
                        query = searchQuery,
                        onQueryChange = viewModel::onSearchQueryChanged,
                        modifier = Modifier.focusRequester(searchFocus),
                        placeholder = if (searchingLibrary) "Search your library" else "Search movies or series",
                        selectedFilter = searchFilter,
                        onFilterClick = viewModel::toggleSearchFilter
                    )

                    if (searchQuery.isNotBlank()) {
                        if (searchingLibrary) {
                            LibraryGrid(
                                titles = searchResults,
                                bottomContentPadding = bottomContentPadding,
                                emptyMessage = "No matching titles in your library.",
                                onOpen = onNavigateToChecklist,
                                onDelete = { showDeleteConfirmDialogForId = it }
                            )
                        } else if (isSearching) {
                            GridSkeleton(Modifier.padding(horizontal = 16.dp))
                        } else if (searchFailed) {
                            MediaStatus(
                                "Couldn’t search TMDB.",
                                supportingText = "Check your connection or API key.",
                                onRetry = { viewModel.onSearchQueryChanged(searchQuery) }
                            )
                        } else if (searchResults.isEmpty()) {
                            MediaStatus(
                                "No results found for \"$searchQuery\"",
                                supportingText = "Try another title or check the spelling."
                            )
                        } else {
                            Text(
                                text = "Search Results (${searchResults.size})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            searchResults.chunked(2).forEach { resultRow ->
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = true,
                                    enter = androidx.compose.animation.fadeIn(
                                        animationSpec = motion.defaultEffectsSpec()
                                    ) + androidx.compose.animation.slideInVertically(
                                        animationSpec = motion.defaultSpatialSpec()
                                    ) { it / 24 }
                                ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    resultRow.forEach { resultShow ->
                                        val isTracked = shows.any { it.matchesTrackedTitle(resultShow) }
                                        Box(modifier = Modifier.weight(1f)) {
                                            DiscoveryCardWithTrack(
                                                item = resultShow,
                                                isTracked = isTracked,
                                                onCardClick = { selectedDiscoveryItem = resultShow },
                                                onTrackClick = {
                                                    if (!isTracked) {
                                                        viewModel.trackDiscoveredShow(resultShow, context)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                    if (resultRow.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                }
                            }
                        }
                    } else if (discoveryState == DiscoveryState.LOADING) {
                        FeedSkeleton()
                    } else if (discoveryState == DiscoveryState.FAILED) {
                        MediaStatus(
                            "Couldn’t load Discover.",
                            supportingText = "Check your connection and try again.",
                            onRetry = viewModel::loadDiscoveryFeed
                        )
                    } else {
                        // Spotlight Featured Banner
                        val featured = tvShows.firstOrNull() ?: movies.firstOrNull()
                        if (featured != null) {
                            Column(
                                modifier = Modifier.padding(top = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Featured spotlight",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.5.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                 
                                Card(
                                    shape = MaterialTheme.shapes.extraExtraLarge,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .padding(horizontal = 16.dp)
                                        .clip(MaterialTheme.shapes.extraExtraLarge)
                                        .clickable { selectedDiscoveryItem = featured },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        if (featured.poster != null) {
                                            MediaImage(
                                                model = featured.poster,
                                                contentDescription = featured.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color.Black.copy(alpha = 0.08f),
                                                            Color.Black.copy(alpha = 0.24f),
                                                            Color.Black.copy(alpha = 0.92f)
                                                        )
                                                    )
                                                )
                                        )
                                         
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(MaterialTheme.shapes.extraSmall)
                                                    .background(MaterialTheme.colorScheme.primary)
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "Popular now",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 0.5.sp,
                                                        color = MaterialTheme.colorScheme.onPrimary
                                                    )
                                                )
                                            }
                                            Text(
                                                text = featured.title,
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White
                                                ),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (featured.rating > 0.0) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                                    Text(
                                                        text = String.format(java.util.Locale.US, "%.1f", featured.rating),
                                                        style = MaterialTheme.typography.labelLarge.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
 
                        // Genre browsing
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Browse by genre",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(discoveryGenres) { (genreName, movieGenreId, tvGenreId) ->
                                    SuggestionChip(
                                        onClick = {
                                            val key = "${movieGenreId}_${tvGenreId}"
                                            val targetIndex = discoveryGenres.indexOfFirst {
                                                it.second == movieGenreId && it.third == tvGenreId
                                            }
                                            if (targetIndex >= 0 && targetIndex >= visibleGenreCount) {
                                                val oldCount = visibleGenreCount
                                                visibleGenreCount = targetIndex + 1
                                                discoveryGenres.subList(oldCount, targetIndex + 1).forEach { (_, movieId, tvId) ->
                                                    requestGenreLoad("${movieId}_${tvId}")
                                                }
                                            } else {
                                                requestGenreLoad(key)
                                            }
                                            pendingGenreScrollKey = key
                                        },
                                        label = { Text(genreName) },
                                        shape = CircleShape
                                    )
                                }
                            }
                        }

                        // Upcoming Movies row
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Coming Soon",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            if (upcomingMovies.isEmpty()) {
                                Text(
                                    text = "No upcoming movies found.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(upcomingMovies, key = { it.tmdbId ?: it.id }) { mv ->
                                        DiscoveryCard(item = mv, showRegionalMovieDate = true) {
                                            selectedDiscoveryItem = mv
                                        }
                                    }
                                    item {
                                        PullToViewAllItem { onNavigateToSectionGrid("coming_soon") }
                                    }
                                }
                            }
                        }

                        // Trending Movies row
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Trending Movies",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            if (movies.isEmpty()) {
                                Text(
                                    text = "No movies found.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(movies, key = { it.tmdbId ?: it.id }) { mv ->
                                        DiscoveryCard(item = mv) {
                                            selectedDiscoveryItem = mv
                                        }
                                    }
                                    item {
                                        PullToViewAllItem { onNavigateToSectionGrid("trending_movies") }
                                    }
                                }
                            }
                        }

                        // Top Rated Movies row
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = "Best Movies",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            if (topRatedMovies.isEmpty()) {
                                Text(
                                    text = "No movies found.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(topRatedMovies, key = { it.tmdbId ?: it.id }) { mv ->
                                        DiscoveryCard(item = mv) {
                                            selectedDiscoveryItem = mv
                                        }
                                    }
                                    item {
                                        PullToViewAllItem { onNavigateToSectionGrid("top_rated_movies") }
                                    }
                                }
                            }
                        }

                        // Trending TV Shows row
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Trending TV Series",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            if (tvShows.isEmpty()) {
                                Text(
                                    text = "No shows found.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(tvShows) { tv ->
                                        DiscoveryCard(item = tv) {
                                            selectedDiscoveryItem = tv
                                        }
                                    }
                                    item {
                                        PullToViewAllItem { onNavigateToSectionGrid("trending_tv") }
                                    }
                                }
                            }
                        }

                        // Highly Rated TV Shows row
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Highly Rated Series",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            if (topRatedTvShows.isEmpty()) {
                                Text(
                                    text = "No shows found.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(topRatedTvShows, key = { it.tmdbId ?: it.id }) { tv ->
                                        DiscoveryCard(item = tv) {
                                            selectedDiscoveryItem = tv
                                        }
                                    }
                                    item {
                                        PullToViewAllItem { onNavigateToSectionGrid("top_rated_tv") }
                                    }
                                }
                            }
                        }

                        // Popular TV Shows row
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Popular Series Right Now",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            if (popularTvShows.isEmpty()) {
                                Text(
                                    text = "No shows found.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(popularTvShows, key = { it.tmdbId ?: it.id }) { tv ->
                                        DiscoveryCard(item = tv) {
                                            selectedDiscoveryItem = tv
                                        }
                                    }
                                    item {
                                        PullToViewAllItem { onNavigateToSectionGrid("popular_tv") }
                                    }
                                }
                            }
                        }

                        // Dedicated genre sections
                        discoveryGenres.take(visibleGenreCount).forEach { (genreName, movieGenreId, tvGenreId) ->
                            val genreKey = "${movieGenreId}_${tvGenreId}"
                            val results = genreResults[genreKey].orEmpty()
                            val movieResults = results.filter { it.mediaType.equals("movie", true) }
                            val tvResults = results.filter { it.mediaType.equals("tv", true) }

                            Column(
                                modifier = Modifier
                                    .onGloballyPositioned { coordinates ->
                                        val positionY = coordinates.positionInRoot().y
                                        genreSectionOffsets[genreKey] =
                                            (positionY + discoveryScrollState.value).toInt()

                                    }
                                    .clickable { requestGenreLoad(genreKey, retryFailed = true) },
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "$genreName Movies",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                if (genreKey !in loadedGenreKeys && genreKey !in failedGenreKeys) {
                                    GenreSkeleton()
                                } else if (movieResults.isEmpty()) {
                                    Text(
                                        text = if (genreKey in failedGenreKeys) "Couldn't load this section. Tap to retry."
                                            else "No movies found.",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                } else {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(movieResults, key = { "movie_${it.tmdbId ?: it.id}" }) { item ->
                                            DiscoveryCard(item = item) { selectedDiscoveryItem = item }
                                        }
                                        item { PullToViewAllItem { onNavigateToSectionGrid("genre_${movieGenreId}_${tvGenreId}") } }
                                    }
                                }

                                Text(
                                    text = "$genreName TV Series",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                if (genreKey !in loadedGenreKeys && genreKey !in failedGenreKeys) {
                                    GenreSkeleton()
                                } else if (tvResults.isEmpty()) {
                                    Text(
                                        text = if (genreKey in failedGenreKeys) "Couldn't load this section. Tap to retry."
                                            else "No TV shows found.",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                } else {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(tvResults, key = { "tv_${it.tmdbId ?: it.id}" }) { item ->
                                            DiscoveryCard(item = item) { selectedDiscoveryItem = item }
                                        }
                                        item { PullToViewAllItem { onNavigateToSectionGrid("genre_${movieGenreId}_${tvGenreId}") } }
                                    }
                                }
                            }
                        }

                        if (visibleGenreCount < discoveryGenres.size) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Button(
                                    onClick = {
                                        val startIndex = visibleGenreCount
                                        val endIndex = (startIndex + 4).coerceAtMost(discoveryGenres.size)
                                        visibleGenreCount = endIndex
                                        discoveryGenres.subList(startIndex, endIndex).forEach { (_, movieId, tvId) ->
                                            requestGenreLoad("${movieId}_${tvId}")
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Load More Genres")
                                }
                            }
                        }


                    }
                }
            } else if (tab == 2) {
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { selectTab(0) },
                    onOpenPage = onOpenSettingsPage,
                    bottomOverlayPadding = bottomContentPadding
                )
            } else if (tab == 3) {
                // DEDICATED MATERIAL 3 EXPRESSIVE SEARCH EXPERIENCE
                val searchQuery by viewModel.searchQuery.collectAsState()
                val searchResults by viewModel.searchResults.collectAsState()
                val isSearching by viewModel.isSearching.collectAsState()
                val searchFailed by viewModel.searchFailed.collectAsState()
                val trendingMovies by viewModel.trendingMovies.collectAsState()
                val trendingTv by viewModel.trendingTvShows.collectAsState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    // Expressive Search Input Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = viewModel::onSearchQueryChanged,
                        placeholder = { Text("Search movies, TV series, anime...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search query"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 12.dp)
                    )

                    // Quick Suggestion Chips (Material 3 SuggestionChip)
                    val quickGenres = listOf("Sci-Fi", "Anime", "Action", "Drama", "Comedy", "Thriller")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        items(quickGenres) { genre ->
                            SuggestionChip(
                                onClick = { viewModel.onSearchQueryChanged(genre) },
                                label = { Text(genre, style = MaterialTheme.typography.bodySmall) },
                                shape = CircleShape,
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = SuggestionChipDefaults.suggestionChipBorder(
                                    enabled = true,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )
                            )
                        }
                    }

                    if (isSearching) {
                        GridSkeleton()
                    } else if (searchFailed) {
                        MediaStatus("Couldn’t search TMDB.", onRetry = { viewModel.onSearchQueryChanged(searchQuery) })
                    } else if (searchQuery.isNotBlank() && searchResults.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SearchOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(54.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Text(
                                    text = "No titles matching '$searchQuery'",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Try another spelling, genre, or keyword.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else if (searchQuery.isNotBlank()) {
                        // Real-time Search Results Grid
                        Text(
                            text = "Results (${searchResults.size})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 150.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = bottomContentPadding + 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(searchResults, key = { it.tmdbId ?: it.id }) { resultShow ->
                                val isTracked = shows.any { it.matchesTrackedTitle(resultShow) }
                                DiscoveryCardWithTrack(
                                    item = resultShow,
                                    isTracked = isTracked,
                                    onCardClick = { selectedDiscoveryItem = resultShow },
                                    onTrackClick = {
                                        if (!isTracked) {
                                            viewModel.trackDiscoveredShow(resultShow, context)
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        // Default Trending Suggestions when search bar is idle
                        Text(
                            text = "Trending suggestions",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        val idleSuggestions = (trendingMovies.take(6) + trendingTv.take(6)).shuffled()
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 150.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = bottomContentPadding + 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(idleSuggestions, key = { it.tmdbId ?: it.id }) { suggestionShow ->
                                val isTracked = shows.any { it.matchesTrackedTitle(suggestionShow) }
                                DiscoveryCardWithTrack(
                                    item = suggestionShow,
                                    isTracked = isTracked,
                                    onCardClick = { selectedDiscoveryItem = suggestionShow },
                                    onTrackClick = {
                                        if (!isTracked) {
                                            viewModel.trackDiscoveredShow(suggestionShow, context)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

    if (showDeleteConfirmDialogForId != null) {
        val deleteId = showDeleteConfirmDialogForId!!
        val deletingShow = shows.find { it.id == deleteId }
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialogForId = null },
            title = { Text("Delete Tracked Series?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will remove '${deletingShow?.title ?: "this show"}' and all its tracked progress permanently offline."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteShow(deleteId)
                        showDeleteConfirmDialogForId = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete Tracked Show")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialogForId = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    selectedDiscoveryItem?.let { item ->
        MediaDetailsSheet(
            item = item,
            viewModel = viewModel,
            onDismiss = { selectedDiscoveryItem = null },
            onTrack = {
                viewModel.trackDiscoveredShow(item, context)
                selectedDiscoveryItem = null
            },
            onOpenArtwork = {
                selectedDiscoveryItem = null
                onNavigateToArtworkGallery(item)
            }
        )
    }

    }
    }
    }
}

@Composable
fun DiscoveryCard(
    item: Show,
    showRegionalMovieDate: Boolean = false,
    onClick: () -> Unit
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "PressScale"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = MaterialTheme.shapes.largeIncreased,
        modifier = Modifier
            .width(140.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .elementBorder(MaterialTheme.shapes.largeIncreased)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.68f)
                    .elementBorder(MaterialTheme.shapes.medium)
                    .clip(MaterialTheme.shapes.medium)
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
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
                                        startY = 100f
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
                        Icon(
                            imageVector = Icons.Rounded.Movie,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (item.rating > 0.0) {
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .align(Alignment.TopStart),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                modifier = Modifier.size(10.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = String.format(java.util.Locale.US, "%.1f", item.rating),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                textAlign = TextAlign.Center
            )

            if ((!item.isMovie() || showRegionalMovieDate) && !item.releaseDate.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.releaseDate,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


@Composable
private fun LibraryGrid(
    titles: List<Show>,
    bottomContentPadding: Dp,
    emptyMessage: String,
    onOpen: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    if (titles.isEmpty()) {
        Box(
            Modifier.fillMaxSize().padding(bottom = bottomContentPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(emptyMessage, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(titles, key = { it.id }) { show ->
            ShowGridCard(
                show = show,
                onClick = { onOpen(show.id) },
                onLongClick = { onDelete(show.id) },
                onQuickDelete = { onDelete(show.id) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShowGridCard(
    show: Show,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onQuickDelete: () -> Unit
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "PressScale"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = MaterialTheme.shapes.largeIncreased,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPressed) 2.dp else 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .elementBorder(MaterialTheme.shapes.largeIncreased)
            .clip(MaterialTheme.shapes.largeIncreased)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.68f)
                    .elementBorder(MaterialTheme.shapes.medium)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                if (show.poster != null) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        MediaImage(
                            model = show.poster,
                            contentDescription = show.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
                                        startY = 100f
                                    )
                                )
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = show.title.take(2).uppercase(),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Rounded.Movie,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { onQuickDelete() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Delete",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = show.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (show.isMovie()) {
                    val days by produceState(initialValue = show.daysUntilRelease(), key1 = show.releaseDate) {
                        while (true) {
                            value = show.daysUntilRelease()
                            kotlinx.coroutines.delay(60_000L)
                        }
                    }
                    val remaining = days
                    Text(
                        text = when {
                            remaining == null -> "Release date unknown"
                            remaining > 0L -> if (remaining == 1L) "1 day until release" else "$remaining days until release"
                            remaining == 0L -> "Releases today"
                            else -> "Release date passed"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (remaining != null) {
                        Text(show.releaseDate.orEmpty(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else if (show.seasonData.isNotEmpty()) {
                    val currentSeasonObj = show.seasonData.find { s -> s.number == show.season }
                    val totalEpisodes = currentSeasonObj?.episodes ?: 0
                    val isFinished = totalEpisodes > 0 && show.episode >= totalEpisodes
                    val progressPercent = if (totalEpisodes > 0) show.episode.toFloat() / totalEpisodes else 0f

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Season ${show.season}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isFinished) "Finished" else "${show.episode}/$totalEpisodes",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isFinished) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    WatchProgress(progressPercent, height = 6.dp)
                } else {
                    val isFinished = show.episode >= 1 // For movies default
                    val progressPercent = if (isFinished) 1f else 0f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (show.status == "Movie") "Movie" else "Custom Show",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isFinished) "Watched" else "Tracking",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isFinished) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    WatchProgress(progressPercent, height = 6.dp)
                }
            }
        }
    }
}

@Composable
fun PullToViewAllItem(
    onTrigger: () -> Unit
) {
    var dragOffset by remember { mutableStateOf(0f) }
    val maxDragThreshold = 250f // pixels
    val progress = (dragOffset / maxDragThreshold).coerceIn(0f, 1f)
    
    Box(
        modifier = Modifier
            .width(136.dp)
            .height(200.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable { onTrigger() }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragOffset > 150f) {
                            onTrigger()
                        }
                        dragOffset = 0f
                    },
                    onDragCancel = {
                        dragOffset = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        if (dragAmount < 0f) {
                            dragOffset = (dragOffset - dragAmount).coerceAtMost(maxDragThreshold)
                        } else if (dragAmount > 0f) {
                            dragOffset = (dragOffset - dragAmount).coerceAtLeast(0f)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .graphicsLayer {
                        scaleX = 0.85f + (progress * 0.35f)
                        scaleY = 0.85f + (progress * 0.35f)
                        rotationZ = -progress * 185f
                    }
                    .clip(CircleShape)
                    .background(
                        if (progress >= 0.6f) MaterialTheme.colorScheme.primary 
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "View All",
                    tint = if (progress >= 0.6f) MaterialTheme.colorScheme.onPrimary 
                           else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            
            Text(
                text = if (progress >= 0.6f) "Release to view" else "Pull to view all",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DiscoveryCardWithTrack(
    item: Show,
    isTracked: Boolean,
    onCardClick: () -> Unit,
    onTrackClick: () -> Unit
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "pressScale"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .elementBorder(MaterialTheme.shapes.large)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onCardClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.7f)
                    .clip(MaterialTheme.shapes.medium)
                    .elementBorder(MaterialTheme.shapes.medium)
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
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f)),
                                        startY = 100f
                                    )
                                )
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Movie,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Top start: Rating badge
                if (item.rating > 0.0) {
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(Color.Black.copy(alpha = 0.75f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .align(Alignment.TopStart),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                modifier = Modifier.size(11.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = String.format(java.util.Locale.US, "%.1f", item.rating),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Top end: Media type badge (TV / MOVIE)
                Box(
                    modifier = Modifier
                        .padding(6.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(
                            if (item.status == "Movie") MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.85f)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .align(Alignment.TopEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (item.status == "Movie") "MOVIE" else "SERIES",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )

            if (!item.isMovie() && !item.releaseDate.isNullOrBlank()) {
                Text(
                    text = item.releaseDate,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 1-tap Track Button (Material 3 FilledTonalButton)
            FilledTonalButton(
                onClick = if (item.isMovie()) onCardClick else onTrackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                shape = CircleShape,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isTracked) MaterialTheme.colorScheme.surfaceContainerHighest
                                     else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (isTracked) MaterialTheme.colorScheme.onSurfaceVariant
                                   else MaterialTheme.colorScheme.onPrimaryContainer
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (item.isMovie()) Icons.Rounded.Movie else if (isTracked) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (item.isMovie()) "Release info" else if (isTracked) "Tracked" else "Track",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBottomSheetDialog(
    viewModel: BingeViewModel,
    trackedShows: List<Show>,
    onDismiss: () -> Unit,
    onShowSelected: (Show) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val trendingMovies by viewModel.trendingMovies.collectAsState()
    val trendingTv by viewModel.trendingTvShows.collectAsState()
    val context = LocalContext.current
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Search & Discover",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                placeholder = { Text("Search movies, TV series, anime...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isSearching) {
                GridSkeleton()
            } else if (searchQuery.isNotBlank() && searchResults.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            text = "No results found for \"$searchQuery\"",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Try checking for typos or searching by another title",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (searchResults.isNotEmpty()) {
                Text(
                    text = "Search Results (${searchResults.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(searchResults, key = { it.tmdbId ?: it.id }) { resultShow ->
                        val isTracked = trackedShows.any { it.matchesTrackedTitle(resultShow) }
                        DiscoveryCardWithTrack(
                            item = resultShow,
                            isTracked = isTracked,
                            onCardClick = { onShowSelected(resultShow) },
                            onTrackClick = {
                                if (!isTracked) {
                                    viewModel.trackDiscoveredShow(resultShow, context)
                                }
                            }
                        )
                    }
                }
            } else {
                Text(
                    text = "Trending Recommendations",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )
                val idleSuggestions = (trendingMovies.take(6) + trendingTv.take(6)).distinctBy { it.tmdbId }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(idleSuggestions, key = { it.tmdbId ?: it.id }) { suggestionShow ->
                        val isTracked = trackedShows.any { it.matchesTrackedTitle(suggestionShow) }
                        DiscoveryCardWithTrack(
                            item = suggestionShow,
                            isTracked = isTracked,
                            onCardClick = { onShowSelected(suggestionShow) },
                            onTrackClick = {
                                if (!isTracked) {
                                    viewModel.trackDiscoveredShow(suggestionShow, context)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
