package com.jbuilds.bingemode.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jbuilds.bingemode.data.backup.BackupParser
import com.jbuilds.bingemode.data.backup.BackupPayload
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel
import com.jbuilds.bingemode.ui.components.SettingsGroup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BackupRestoreScreen(viewModel: BingeViewModel, onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var busy by remember { mutableStateOf(false) }
    var showPaste by rememberSaveable { mutableStateOf(false) }
    var backupText by remember { mutableStateOf("") }
    var pasteError by remember { mutableStateOf<String?>(null) }
    var pendingRestore by remember { mutableStateOf<BackupPayload?>(null) }

    fun runOperation(errorMessage: String, operation: suspend () -> String?) {
        if (busy) return
        busy = true
        scope.launch {
            val message = try {
                operation()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                errorMessage
            } finally {
                busy = false
            }
            message?.let { snackbar.showSnackbar(it) }
        }
    }

    val createDocument = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) runOperation("Couldn’t save the backup file.") {
            val json = viewModel.createBackupJson()
            withContext(Dispatchers.IO) {
                checkNotNull(context.contentResolver.openOutputStream(uri)).use { stream ->
                    stream.write(json.toByteArray(Charsets.UTF_8))
                }
            }
            "Backup file saved"
        }
    }

    val openDocument = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runOperation("Couldn’t open a valid BingeMode backup from this file.") {
            pendingRestore = withContext(Dispatchers.IO) {
                val json = checkNotNull(context.contentResolver.openInputStream(uri)).bufferedReader().use { it.readText() }
                BackupParser.parse(json)
            }
            null
        }
    }

    BackHandler(enabled = busy) {}
    SettingsPageScaffold(
        title = "Backup & restore",
        onNavigateBack = { if (!busy) onNavigateBack() },
        snackbarHost = { SnackbarHost(snackbar) }
    ) {
        Text(
            "Backups include your library, watch progress and app settings. Your TMDB key stays on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (busy) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        SettingsGroup("Back up") {
            SettingsLink(
                "Save backup file", "Save a JSON backup to a location you choose",
                Icons.Rounded.Save, showArrow = false, enabled = !busy
            ) { createDocument.launch("bingemode_backup.json") }
            SettingsLink(
                "Share backup text", "Send the backup using Android’s share sheet",
                Icons.Rounded.Share, index = 1, showArrow = false, enabled = !busy
            ) {
                runOperation("Couldn’t share the backup.") {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "BingeMode backup")
                        putExtra(Intent.EXTRA_TEXT, viewModel.createBackupJson())
                    }
                    context.startActivity(Intent.createChooser(intent, "Share backup text"))
                    null
                }
            }
        }
        SettingsGroup("Restore") {
            SettingsLink(
                "Restore from file", "Review a saved backup before applying it",
                Icons.Rounded.FolderOpen, showArrow = false, enabled = !busy
            ) { openDocument.launch(arrayOf("*/*")) }
            SettingsLink(
                "Paste backup text", "Restore from backup text you’ve copied",
                Icons.Rounded.Description, index = 1, showArrow = false, enabled = !busy
            ) { showPaste = true }
        }
    }

    if (showPaste) {
        fun dismissPaste() {
            showPaste = false
            backupText = ""
            pasteError = null
        }
        AlertDialog(
            onDismissRequest = { if (!busy) dismissPaste() },
            title = { Text("Paste backup text") },
            text = {
                OutlinedTextField(
                    value = backupText,
                    onValueChange = {
                        backupText = it
                        pasteError = null
                    },
                    label = { Text("BingeMode backup JSON") },
                    supportingText = pasteError?.let { { Text(it) } },
                    isError = pasteError != null,
                    enabled = !busy,
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = backupText.isNotBlank() && !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                pendingRestore = withContext(Dispatchers.Default) { BackupParser.parse(backupText) }
                                dismissPaste()
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                pasteError = "This text isn’t a valid BingeMode backup."
                            } finally {
                                busy = false
                            }
                        }
                    }
                ) { Text("Review backup") }
            },
            dismissButton = { TextButton(onClick = { dismissPaste() }, enabled = !busy) { Text("Cancel") } }
        )
    }

    pendingRestore?.let { backup ->
        AlertDialog(
            onDismissRequest = { if (!busy) pendingRestore = null },
            title = { Text("Replace your library?") },
            text = {
                val titles = backup.shows.size
                val preferences = backup.settings.size
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("This backup contains $titles ${if (titles == 1) "title" else "titles"} and $preferences ${if (preferences == 1) "setting" else "settings"}.")
                    Text("Restoring replaces your current library and watch progress and applies the settings in the backup.")
                    if (titles == 0) Text("This backup will leave your library empty.", color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !busy,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        pendingRestore = null
                        runOperation("Couldn’t restore the backup. Your current library is intact.") {
                            val count = viewModel.restoreBackup(backup)
                            "Restored $count ${if (count == 1) "title" else "titles"}"
                        }
                    }
                ) { Text("Replace library") }
            },
            dismissButton = { TextButton(onClick = { pendingRestore = null }, enabled = !busy) { Text("Cancel") } }
        )
    }
}
