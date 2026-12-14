package com.jbuilds.bingemode.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel

@Composable
internal fun TmdbSettingsScreen(viewModel: BingeViewModel, onNavigateBack: () -> Unit) {
    val savedKey by viewModel.tmdbApiKey.collectAsStateWithLifecycle()
    var input by remember(savedKey) { mutableStateOf(savedKey) }
    var visible by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    SettingsPageScaffold("TMDB API key", onNavigateBack) {
        Text(
            "A TMDB API key enables Discover, title search and artwork.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("TMDB API key") },
            singleLine = true,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (visible) "Hide API key" else "Show API key"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { viewModel.saveApiKey(input.trim()) },
            enabled = input.trim() != savedKey,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (input.isBlank() && savedKey.isNotBlank()) "Remove key" else "Save key")
        }
        TextButton(onClick = { uriHandler.openUri("https://www.themoviedb.org/settings/api") }) {
            Text("Open TMDB API settings")
        }
    }
}
