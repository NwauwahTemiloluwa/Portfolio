package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.ImportResult
import com.example.data.MarkdownParser
import com.example.ui.theme.FolioThemeExtras
import com.example.ui.theme.JetBrainsMonoFamily

private enum class BackupTab { EXPORT, IMPORT }

@Composable
fun JsonBackupDialog(
    userPostsCount: Int,
    exportJsonProvider: (includeBuiltIn: Boolean) -> String,
    onImportJson: (String, (ImportResult) -> Unit) -> Unit,
    onMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(BackupTab.EXPORT) }
    var importText by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }

    val exportedJson = remember(userPostsCount) {
        exportJsonProvider(false)
    }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(exportedJson.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onMessage(context.getString(R.string.backup_saved_toast))
            }.onFailure { err ->
                onMessage(err.message ?: "Failed to save file")
            }
        }
    }

    val openFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                }.orEmpty()
            }.onSuccess { text ->
                importText = text
                importError = null
            }.onFailure { err ->
                importError = err.message ?: "Unable to read file"
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.backup_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.backup_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("backup_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.action_cancel),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tab Toggle
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp)
                    ) {
                        BackupTabPill(
                            label = stringResource(R.string.action_export_json),
                            selected = activeTab == BackupTab.EXPORT,
                            testTag = "backup_tab_export",
                            onClick = { activeTab = BackupTab.EXPORT },
                            modifier = Modifier.weight(1f)
                        )
                        BackupTabPill(
                            label = stringResource(R.string.action_import_json),
                            selected = activeTab == BackupTab.IMPORT,
                            testTag = "backup_tab_import",
                            onClick = { activeTab = BackupTab.IMPORT },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (activeTab == BackupTab.EXPORT) {
                        Text(
                            text = "$userPostsCount ${if (userPostsCount == 1) "post" else "posts"} saved locally",
                            style = MaterialTheme.typography.labelMedium,
                            color = FolioThemeExtras.colors.inkTertiary
                        )

                        // JSON preview box
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = FolioThemeExtras.colors.codeBackground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 240.dp)
                        ) {
                            Text(
                                text = exportedJson,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = FolioThemeExtras.colors.codeText,
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    FolioActions.copyToClipboard(context, "Folio JSON", exportedJson)
                                    onMessage(context.getString(R.string.backup_copied_toast))
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("backup_copy_json_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = stringResource(R.string.action_copy_json))
                            }
                            OutlinedButton(
                                onClick = { FolioActions.shareJsonText(context, exportedJson) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("backup_share_json_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = stringResource(R.string.action_share_json),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                saveFileLauncher.launch("folio-backup-${MarkdownParser.todayIso()}.json")
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("backup_save_file_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.action_save_json_file))
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                openFileLauncher.launch(arrayOf("application/json", "text/plain"))
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("backup_load_file_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FileOpen,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.action_pick_json_file))
                        }

                        OutlinedTextField(
                            value = importText,
                            onValueChange = {
                                importText = it
                                importError = null
                            },
                            label = { Text(stringResource(R.string.backup_paste_label)) },
                            placeholder = {
                                Text(
                                    text = "{ \"posts\": [ { \"title\": \"...\", \"category\": \"WRITING\", ... } ] }",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp
                                )
                            },
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            ),
                            isError = importError != null,
                            supportingText = importError?.let { msg -> { Text(msg) } },
                            minLines = 6,
                            maxLines = 10,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = FolioThemeExtras.colors.hairline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("backup_import_input")
                        )

                        Button(
                            onClick = {
                                onImportJson(importText) { result ->
                                    when (result) {
                                        is ImportResult.Success -> {
                                            onMessage(
                                                context.getString(
                                                    R.string.backup_import_success,
                                                    result.importedCount
                                                )
                                            )
                                            onDismiss()
                                        }
                                        is ImportResult.Error -> {
                                            importError = result.reason
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("backup_confirm_import_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Upload,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.action_import_json))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupTabPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onSurface else FolioThemeExtras.colors.inkTertiary
        )
    }
}
