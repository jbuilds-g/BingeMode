package com.jbuilds.bingemode.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jbuilds.bingemode.ui.theme.bingeColorScheme
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel

@OptIn(ExperimentalMaterial3Api::class)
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
    val themePresets = listOf(
        "adaptive" to "Adaptive",
        "cinema" to "Cinema",
        "cyberpunk" to "Cyberpunk",
        "sunset" to "Sunset",
        "forest" to "Forest",
        "lavender" to "Lavender"
    )

    SettingsPageScaffold("Theme & appearance", onNavigateBack) {
        SettingsGroup("Display mode") {
        // Display Mode Selection Group
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val modes = listOf(
                Triple("system", Icons.Default.Settings, "System"),
                Triple("dark", Icons.Default.DarkMode, "Dark"),
                Triple("light", Icons.Default.LightMode, "Light"),
                Triple("amoled", Icons.Default.Contrast, "Amoled")
            )
            modes.forEach { (modeId, icon, label) ->
                val isSelected = displayMode == modeId
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.medium)
                        .selectable(isSelected, role = Role.RadioButton) { viewModel.saveDisplayMode(modeId) }
                        .padding(vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.medium
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = MaterialTheme.shapes.medium
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        }
        SettingsGroup("Color theme") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            themePresets.forEach { (id, name) ->
                val isSelected = currentThemeMode == id
                val preview = bingeColorScheme(id, darkPreview, displayMode == "amoled")

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .selectable(isSelected, role = Role.RadioButton) { viewModel.saveThemeMode(id) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 80.dp, height = 140.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(preview.background)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) preview.secondary else Color.Transparent,
                                shape = MaterialTheme.shapes.medium
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.SpaceEvenly,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Header placeholder
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.8f)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(preview.primary.copy(alpha = 0.3f))
                            )

                            // Content item placeholder
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .height(30.dp)
                                    .clip(MaterialTheme.shapes.extraSmall)
                                    .background(preview.primary.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(preview.secondary)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(preview.primary)
                                    )
                                }
                            }

                            // Content item placeholder 2
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(preview.primary.copy(alpha = 0.3f))
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            // FAB placeholder
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(preview.primary)
                            )
                        }
                    }

                    Text(
                        text = name,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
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
