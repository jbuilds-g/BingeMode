package com.jbuilds.bingemode.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.jbuilds.bingemode.BuildConfig
import com.jbuilds.bingemode.ui.components.AboutAppHeader
import com.jbuilds.bingemode.ui.components.SettingsGroup
import com.jbuilds.bingemode.ui.components.SettingsIcon
import com.jbuilds.bingemode.R
import com.jbuilds.bingemode.data.github.GitHubProfileRepository

@Composable
internal fun AboutSettingsScreen(onNavigateBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    var showLicenses by rememberSaveable { mutableStateOf(false) }
    val profile by produceState<com.jbuilds.bingemode.data.github.GitHubProfile?>(null) {
        value = GitHubProfileRepository.loadProfile()
    }

    SettingsPageScaffold("About BingeMode", onNavigateBack) {
        AboutAppHeader("BingeMode", BuildConfig.VERSION_NAME)
        SettingsGroup("Project") {
            SettingsLink("Source code", "View the BingeMode repository on GitHub", Icons.Rounded.Code, count = 3) {
                uriHandler.openUri("https://github.com/jbuilds-g/BingeMode")
            }
            SettingsLink(
                title = profile?.name ?: "JBuilds",
                description = "Developer · @${profile?.login ?: "jbuilds-g"}",
                icon = Icons.Rounded.Person,
                index = 1,
                count = 3,
                leadingContent = {
                    val avatar = profile?.avatar
                    if (avatar == null) {
                        SettingsIcon(Icons.Rounded.Person, MaterialTheme.colorScheme.secondaryContainer)
                    } else {
                        Image(
                            avatar.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(40.dp).clip(CircleShape)
                        )
                    }
                }
            ) { uriHandler.openUri("https://github.com/jbuilds-g") }
            SettingsLink(
                "Licenses & credits", "Open-source license and TMDB attribution",
                Icons.Rounded.Description, index = 2, count = 3,
                leadingContent = { SettingsIcon(Icons.Rounded.Description, MaterialTheme.colorScheme.tertiaryContainer) }
            ) { showLicenses = true }
        }
    }

    if (showLicenses) {
        AlertDialog(
            onDismissRequest = { showLicenses = false },
            title = { Text("Licenses & credits") },
            text = {
                val fontLicense = remember(context) {
                    context.resources.openRawResource(R.raw.google_sans_flex_license).bufferedReader().use { it.readText() }
                }
                Column(
                    modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("This product uses the TMDB API but is not endorsed or certified by TMDB.")
                    Text("""MIT License

Copyright (c) 2026 JBuilds

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.""", style = MaterialTheme.typography.bodySmall)
                    Text(fontLicense, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { showLicenses = false }) { Text("Done") } }
        )
    }
}
