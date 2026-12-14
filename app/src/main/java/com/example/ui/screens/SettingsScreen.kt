package com.jbuilds.bingemode.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jbuilds.bingemode.BuildConfig
import com.jbuilds.bingemode.ui.components.SwitchWithStateIcon
import com.jbuilds.bingemode.ui.theme.elementBorder
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel

enum class SettingsPage(val route: String) {
    Appearance("theme_appearance"),
    Backup("backup_restore"),
    Tmdb("tmdb_settings"),
    About("about")
}

@Composable
fun SettingsScreen(
    viewModel: BingeViewModel,
    onNavigateBack: () -> Unit,
    onOpenPage: (SettingsPage) -> Unit,
    bottomOverlayPadding: Dp? = null
) {
    val use24HourClock by viewModel.use24HourClock.collectAsStateWithLifecycle()
    val sequentialAutoFill by viewModel.sequentialAutoFill.collectAsStateWithLifecycle()
    val apiKey by viewModel.tmdbApiKey.collectAsStateWithLifecycle()

    SettingsPageScaffold("Settings", onNavigateBack, bottomOverlayPadding = bottomOverlayPadding) {
        SettingsGroup("Preferences") {
            SettingsLink(
                title = "Theme & appearance",
                description = "Display mode, colors and navigation",
                icon = Icons.Rounded.Palette,
                count = 2,
                onClick = { onOpenPage(SettingsPage.Appearance) }
            )
            SettingsSwitch(
                title = "24-hour clock",
                description = "Use 20:00 instead of 8:00 PM",
                icon = Icons.Rounded.Schedule,
                checked = use24HourClock,
                index = 1,
                count = 2,
                onCheckedChange = viewModel::saveUse24HourClock
            )
        }

        SettingsGroup("Tracking") {
            SettingsSwitch(
                title = "Sequential auto-fill",
                description = "Mark earlier episodes when you check a later one",
                icon = Icons.Rounded.VideoLibrary,
                checked = sequentialAutoFill,
                count = 2,
                onCheckedChange = viewModel::saveSequentialAutoFill
            )
            SequentialAutoFillPreview(enabled = sequentialAutoFill)
        }

        SettingsGroup("Data") {
            SettingsLink(
                title = "Backup & restore",
                description = "Save, share or restore your library and settings",
                icon = Icons.Rounded.Backup,
                count = 1,
                onClick = { onOpenPage(SettingsPage.Backup) }
            )
        }

        SettingsGroup("Discover") {
            SettingsLink(
                title = "TMDB API key",
                description = if (apiKey.isBlank()) "Set up title search and artwork" else "Key configured",
                icon = Icons.Rounded.Key,
                count = 1,
                onClick = { onOpenPage(SettingsPage.Tmdb) }
            )
        }

        SettingsGroup("App") {
            SettingsLink(
                title = "About BingeMode",
                description = "Version ${BuildConfig.VERSION_NAME}, source and licenses",
                icon = Icons.Rounded.Info,
                count = 1,
                onClick = { onOpenPage(SettingsPage.About) }
            )
        }
    }
}

@Composable
private fun SequentialAutoFillPreview(enabled: Boolean) {
    val shape = ListItemDefaults.segmentedShapes(index = 1, count = 2).shape
    val transition = rememberInfiniteTransition(label = "Sequential auto-fill preview")
    val progress = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 3000, easing = LinearEasing)),
        label = "Episode selection"
    )
    val lastEpisodeChecked by remember { derivedStateOf { progress.value < 0.55f } }
    val showTap by remember { derivedStateOf { progress.value < 0.12f || progress.value > 0.94f } }
    val colors = MaterialTheme.colorScheme

    Surface(
        shape = shape,
        color = colors.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().elementBorder(shape).clearAndSetSemantics {
            contentDescription = if (enabled) {
                "Example: Selecting episode 3 also marks episodes 1 and 2."
            } else {
                "Example: Selecting episode 3 leaves episodes 1 and 2 unmarked."
            }
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            for (episode in 1..3) {
                val checked = lastEpisodeChecked && (enabled || episode == 3)
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .heightIn(min = 44.dp)
                        .background(
                            if (checked) colors.primary else colors.surfaceVariant,
                            MaterialTheme.shapes.small
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (checked) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = colors.onPrimary
                        )
                    } else {
                        Text(
                            text = episode.toString(),
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (episode == 3 && showTap) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .size(16.dp)
                                .background(colors.surface.copy(alpha = 0.65f), CircleShape)
                                .border(1.dp, colors.onSurface, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsPageScaffold(
    title: String,
    onNavigateBack: () -> Unit,
    snackbarHost: @Composable () -> Unit = {},
    bottomOverlayPadding: Dp? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = snackbarHost,
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        val viewportPadding = if (bottomOverlayPadding == null) {
            padding
        } else {
            val layoutDirection = LocalLayoutDirection.current
            PaddingValues(
                start = padding.calculateStartPadding(layoutDirection),
                top = padding.calculateTopPadding(),
                end = padding.calculateEndPadding(layoutDirection)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(viewportPadding)
                .consumeWindowInsets(viewportPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .padding(bottom = bottomOverlayPadding ?: 0.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                content = content
            )
        }
    }
}

@Composable
internal fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title,
            modifier = Modifier.padding(start = 8.dp).semantics { heading() },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp), content = content)
    }
}

@Composable
internal fun SettingsLink(
    title: String,
    description: String,
    icon: ImageVector,
    index: Int = 0,
    count: Int = 2,
    leadingContent: (@Composable () -> Unit)? = null,
    showArrow: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val shapes = ListItemDefaults.segmentedShapes(index, count)
    SegmentedListItem(
        onClick = onClick,
        enabled = enabled,
        shapes = shapes,
        modifier = Modifier.fillMaxWidth().elementBorder(shapes.shape),
        leadingContent = leadingContent ?: { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        supportingContent = { Text(description) },
        trailingContent = if (showArrow) {
            { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null) }
        } else null
    ) { Text(title, style = MaterialTheme.typography.titleMedium) }
}

@Composable
internal fun SettingsSwitch(
    title: String,
    description: String,
    checked: Boolean,
    index: Int = 0,
    count: Int = 1,
    icon: ImageVector? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    val shapes = ListItemDefaults.segmentedShapes(index, count)
    SegmentedListItem(
        shapes = shapes,
        modifier = Modifier.fillMaxWidth()
            .elementBorder(shapes.shape)
            .toggleable(checked, role = Role.Switch, onValueChange = onCheckedChange),
        leadingContent = icon?.let { { Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.primary) } },
        supportingContent = { Text(description) },
        trailingContent = { SwitchWithStateIcon(checked, onCheckedChange = null) }
    ) { Text(title, style = MaterialTheme.typography.titleMedium) }
}
