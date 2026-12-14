package com.jbuilds.bingemode.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun DiscoverySetup(
    invalidKey: Boolean,
    bottomContentPadding: Dp,
    onSave: (String) -> Unit
) {
    val input = remember { TextFieldState() }
    var showAddress by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val uriHandler = LocalUriHandler.current
    fun save() {
        val key = input.text.toString().trim()
        if (key.isEmpty()) return
        focus.clearFocus()
        onSave(key)
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .padding(bottom = bottomContentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(
            if (invalidKey) "TMDB rejected this API key" else "Enter your API key to discover titles",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Text(
            "Sign in to TMDB and request a developer key if you need one. Copy the API Key (v3 auth) and paste it below.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = {
            try {
                uriHandler.openUri("https://www.themoviedb.org/settings/api")
            } catch (_: IllegalArgumentException) {
                showAddress = true
            }
        }) {
            Text("Open TMDB API settings")
        }
        if (showAddress) {
            Text("Visit themoviedb.org/settings/api in a browser.", textAlign = TextAlign.Center)
        }
        OutlinedSecureTextField(
            state = input,
            label = { Text("TMDB API key") },
            textObfuscationMode = TextObfuscationMode.Hidden,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            onKeyboardAction = { save() },
            modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth()
        )
        Button(
            onClick = { save() },
            enabled = input.text.isNotBlank(),
            modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth()
        ) {
            Text("Save and discover")
        }
    }
}
