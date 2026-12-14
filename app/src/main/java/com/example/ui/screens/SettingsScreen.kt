package com.jbuilds.bingemode.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jbuilds.bingemode.BuildConfig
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
    onOpenPage: (SettingsPage) -> Unit
) {
    val use24HourClock by viewModel.use24HourClock.collectAsStateWithLifecycle()
    val sequentialAutoFill by viewModel.sequentialAutoFill.collectAsStateWithLifecycle()
    val apiKey by viewModel.tmdbApiKey.collectAsStateWithLifecycle()

    SettingsPageScaffold("Settings", onNavigateBack) {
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
                onCheckedChange = viewModel::saveSequentialAutoFill
            )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsPageScaffold(
    title: String,
    onNavigateBack: () -> Unit,
    snackbarHost: @Composable () -> Unit = {},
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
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
        trailingContent = { Switch(checked, onCheckedChange = null) }
    ) { Text(title, style = MaterialTheme.typography.titleMedium) }
}
