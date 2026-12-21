package com.jbuilds.bingemode.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.jbuilds.bingemode.ui.components.SettingsChoiceRow
import com.jbuilds.bingemode.ui.components.SettingsGroup
import com.jbuilds.bingemode.ui.components.SettingsIcon
import com.jbuilds.bingemode.ui.theme.bingeColorScheme
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel

@Composable
fun ThemeAndAppearanceScreen(
    viewModel: BingeViewModel,
    onNavigateBack: () -> Unit
) {
    val currentThemeMode by viewModel.themeMode.collectAsState()
    val displayMode by viewModel.displayMode.collectAsState()
    val elementBorders by viewModel.elementBorders.collectAsState()
    val hideNavLabels by viewModel.hideNavLabels.collectAsState()

    val darkPreview = when (displayMode) {
        "dark", "amoled" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val modes = listOf(
        Triple("system", "System", Icons.Rounded.Settings),
        Triple("light", "Light", Icons.Rounded.LightMode),
        Triple("dark", "Dark", Icons.Rounded.DarkMode),
        Triple("amoled", "AMOLED", Icons.Rounded.Contrast)
    )
    val themePresets = listOf(
        "adaptive" to "Adaptive",
        "cinema" to "Cinema",
        "cyberpunk" to "Cyberpunk",
        "sunset" to "Sunset",
        "forest" to "Forest",
        "lavender" to "Lavender"
    )

    SettingsPageScaffold("Appearance", onNavigateBack) {
        SettingsGroup("Display mode", Modifier.selectableGroup()) {
            modes.forEachIndexed { index, (id, label, icon) ->
                SettingsChoiceRow(
                    title = label,
                    selected = displayMode == id,
                    first = index == 0,
                    last = index == modes.lastIndex,
                    leadingContent = { SettingsIcon(icon, MaterialTheme.colorScheme.tertiaryContainer) }
                ) { viewModel.saveDisplayMode(id) }
            }
        }
        SettingsGroup("Color theme", Modifier.selectableGroup()) {
            themePresets.forEachIndexed { index, (id, label) ->
                val preview = bingeColorScheme(id, darkPreview, displayMode == "amoled")
                SettingsChoiceRow(
                    title = label,
                    summary = if (id == "adaptive") "Use colors from your Android wallpaper" else null,
                    selected = currentThemeMode == id,
                    first = index == 0,
                    last = index == themePresets.lastIndex,
                    leadingContent = {
                        Row(Modifier.size(40.dp).clip(CircleShape)) {
                            Box(Modifier.weight(1f).fillMaxHeight().background(preview.primary))
                            Box(Modifier.weight(1f).fillMaxHeight().background(preview.secondary))
                        }
                    }
                ) { viewModel.saveThemeMode(id) }
            }
        }
        SettingsGroup("Interface") {
            SettingsSwitch(
                title = "Element borders",
                description = "Outline cards and containers",
                checked = elementBorders,
                count = 2,
                onCheckedChange = viewModel::saveElementBorders
            )
            SettingsSwitch(
                title = "Hide navigation labels",
                description = "Show icons only in the toolbar or navigation rail",
                checked = hideNavLabels,
                index = 1,
                count = 2,
                onCheckedChange = viewModel::saveHideNavLabels
            )
        }
    }
}
