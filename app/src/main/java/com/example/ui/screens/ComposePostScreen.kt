package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MarkdownParser
import com.example.data.PortfolioCategory
import com.example.data.PortfolioItem
import com.example.ui.components.CategoryTag
import com.example.ui.components.EditorialContentBlock
import com.example.ui.components.EditorialCoverArt
import com.example.ui.components.EditorialDivider
import com.example.ui.theme.FolioThemeExtras
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlayfairDisplayFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

private enum class EditorTab { WRITE, PREVIEW }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposePostScreen(
    existingItem: PortfolioItem? = null,
    onClose: () -> Unit,
    onPublish: (PortfolioItem) -> Unit,
    onOpenBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = existingItem != null
    val initialMarkdown = remember(existingItem) {
        existingItem?.let { it.rawMarkdown ?: MarkdownParser.blocksToMarkdown(it.blocks) }.orEmpty()
    }

    var activeTab by remember { mutableStateOf(EditorTab.WRITE) }
    var title by remember(existingItem) { mutableStateOf(existingItem?.title.orEmpty()) }
    var category by remember(existingItem) {
        mutableStateOf(
            existingItem?.category?.takeIf { it != PortfolioCategory.ALL }
                ?: PortfolioCategory.WRITING
        )
    }
    var dateIso by remember(existingItem) {
        mutableStateOf(existingItem?.dateIso ?: MarkdownParser.todayIso())
    }
    var bodyMarkdown by remember(existingItem) { mutableStateOf(initialMarkdown) }
    var manualReadTime by remember(existingItem) {
        mutableStateOf(existingItem?.readTimeMinutes?.toString().orEmpty())
    }
    var isReadTimeManual by remember(existingItem) { mutableStateOf(existingItem != null) }
    var summary by remember(existingItem) { mutableStateOf(existingItem?.summary.orEmpty()) }
    var coverImageUrl by remember(existingItem) {
        mutableStateOf(existingItem?.coverImageUrl.orEmpty())
    }
    var externalUrl by remember(existingItem) { mutableStateOf(existingItem?.liveUrl.orEmpty()) }
    var tagsInput by remember(existingItem) {
        mutableStateOf(existingItem?.tags?.joinToString(", ").orEmpty())
    }
    var featured by remember(existingItem) { mutableStateOf(existingItem?.featured ?: false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf<Int?>(null) }
    var summaryError by remember { mutableStateOf<Int?>(null) }
    var bodyError by remember { mutableStateOf<Int?>(null) }
    var dateError by remember { mutableStateOf<Int?>(null) }

    val autoReadMinutes = remember(bodyMarkdown, summary) {
        MarkdownParser.estimateReadTimeMinutes("$summary\n$bodyMarkdown")
    }
    val effectiveReadMinutes = remember(isReadTimeManual, manualReadTime, autoReadMinutes) {
        if (isReadTimeManual) {
            manualReadTime.toIntOrNull()?.coerceAtLeast(1) ?: autoReadMinutes
        } else {
            autoReadMinutes
        }
    }
    val parsedBlocks = remember(bodyMarkdown) { MarkdownParser.parse(bodyMarkdown) }
    val categoryAccent = category.accentColor(FolioThemeExtras.colors)

    fun buildPreviewItem(): PortfolioItem {
        val safeTitle = title.trim().ifEmpty { "Untitled Dispatch" }
        val safeDate = if (MarkdownParser.isValidIsoDate(dateIso)) dateIso.trim() else MarkdownParser.todayIso()
        val parsedTags = tagsInput.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf(category.displayName) }
        return PortfolioItem(
            id = existingItem?.id ?: "user_${UUID.randomUUID().toString().take(8)}",
            title = safeTitle,
            summary = summary.trim().ifEmpty { "Add a short summary to introduce this dispatch." },
            category = category,
            dateIso = safeDate,
            displayDate = MarkdownParser.formatDisplayDate(safeDate),
            readTimeMinutes = effectiveReadMinutes,
            featured = featured,
            clientOrPublication = existingItem?.clientOrPublication ?: "Temiloluwa Nwauwah",
            role = existingItem?.role ?: "Author",
            liveUrl = externalUrl.trim(),
            coverResId = null,
            coverImageUrl = coverImageUrl.trim().takeIf { it.isNotEmpty() },
            plateStyle = MarkdownParser.defaultPlateFor(category),
            monogram = MarkdownParser.deriveMonogram(safeTitle),
            tags = parsedTags,
            blocks = parsedBlocks,
            isUserCreated = true,
            rawMarkdown = bodyMarkdown
        )
    }

    fun validateAndPublish() {
        titleError = if (title.trim().isEmpty()) R.string.editor_error_title_required else null
        summaryError = if (summary.trim().isEmpty()) R.string.editor_error_summary_required else null
        bodyError = if (bodyMarkdown.trim().isEmpty()) R.string.editor_error_body_required else null
        dateError = if (!MarkdownParser.isValidIsoDate(dateIso)) R.string.editor_error_date_invalid else null

        if (titleError == null && summaryError == null && bodyError == null && dateError == null) {
            onPublish(buildPreviewItem())
        } else {
            activeTab = EditorTab.WRITE
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            dateIso = formatter.format(Date(millis))
                            dateError = null
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Set date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Distraction-free Editorial Top Bar
        Surface(color = MaterialTheme.colorScheme.background, tonalElevation = 0.dp) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(start = 4.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("editor_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.action_cancel),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = stringResource(
                            if (isEditing) R.string.editor_edit_title else R.string.editor_new_title
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onOpenBackup,
                        modifier = Modifier.testTag("editor_backup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DataObject,
                            contentDescription = stringResource(R.string.action_backup_json),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = ::validateAndPublish,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("editor_publish_button")
                    ) {
                        Text(
                            text = stringResource(
                                if (isEditing) R.string.action_update else R.string.action_publish
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                EditorialDivider(horizontalPadding = 0.dp)
            }
        }

        // Write / Preview Switcher
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    EditorTabButton(
                        label = stringResource(R.string.editor_tab_write),
                        selected = activeTab == EditorTab.WRITE,
                        testTag = "editor_tab_write",
                        onClick = { activeTab = EditorTab.WRITE },
                        modifier = Modifier.weight(1f)
                    )
                    EditorTabButton(
                        label = stringResource(R.string.editor_tab_preview),
                        selected = activeTab == EditorTab.PREVIEW,
                        testTag = "editor_tab_preview",
                        onClick = { activeTab = EditorTab.PREVIEW },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Main Editor or Live Preview Column
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            if (activeTab == EditorTab.WRITE) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Title
                    item(key = "field_title") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FieldKicker(stringResource(R.string.editor_field_title))
                            OutlinedTextField(
                                value = title,
                                onValueChange = {
                                    title = it
                                    if (titleError != null) titleError = null
                                },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.editor_placeholder_title),
                                        fontFamily = PlayfairDisplayFamily,
                                        color = FolioThemeExtras.colors.inkTertiary
                                    )
                                },
                                textStyle = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = PlayfairDisplayFamily,
                                    fontSize = 20.sp
                                ),
                                isError = titleError != null,
                                supportingText = titleError?.let { err -> { Text(stringResource(err)) } },
                                shape = RoundedCornerShape(12.dp),
                                colors = editorialFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_title_input")
                            )
                        }
                    }

                    // Category Selector (explicit single choice of 5 categories)
                    item(key = "field_category") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FieldKicker(stringResource(R.string.editor_field_category))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PortfolioCategory.publishable, key = { it.name }) { cat ->
                                    val selected = cat == category
                                    val accent = cat.accentColor(FolioThemeExtras.colors)
                                    Box(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("editor_category_${cat.name.lowercase()}")
                                            .clip(CircleShape)
                                            .clickable { category = cat },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) accent
                                                    else MaterialTheme.colorScheme.surface
                                                )
                                                .border(
                                                    1.dp,
                                                    if (selected) accent else FolioThemeExtras.colors.hairline,
                                                    CircleShape
                                                )
                                                .padding(horizontal = 14.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (selected) MaterialTheme.colorScheme.surface
                                                        else accent
                                                    )
                                            )
                                            Text(
                                                text = cat.displayName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.surface
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Publication Date + Reading Time side-by-side
                    item(key = "field_meta_row") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1.3f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FieldKicker(stringResource(R.string.editor_field_date))
                                OutlinedTextField(
                                    value = dateIso,
                                    onValueChange = {
                                        dateIso = it
                                        dateError = null
                                    },
                                    singleLine = true,
                                    isError = dateError != null,
                                    supportingText = dateError?.let { err -> { Text(stringResource(err)) } },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { showDatePicker = true },
                                            modifier = Modifier.testTag("editor_date_picker_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CalendarToday,
                                                contentDescription = "Pick publication date",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = editorialFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("editor_date_input")
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FieldKicker(stringResource(R.string.editor_field_read_time))
                                    if (isReadTimeManual) {
                                        Text(
                                            text = stringResource(R.string.editor_read_time_auto).uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = categoryAccent,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .clickable {
                                                    isReadTimeManual = false
                                                    manualReadTime = autoReadMinutes.toString()
                                                }
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = if (isReadTimeManual) manualReadTime else autoReadMinutes.toString(),
                                    onValueChange = { input ->
                                        val digits = input.filter { it.isDigit() }
                                        isReadTimeManual = true
                                        manualReadTime = digits
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = editorialFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("editor_read_time_input")
                                )
                            }
                        }
                    }

                    // Short Summary
                    item(key = "field_summary") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FieldKicker(stringResource(R.string.editor_field_summary))
                            OutlinedTextField(
                                value = summary,
                                onValueChange = {
                                    summary = it
                                    if (summaryError != null) summaryError = null
                                },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.editor_placeholder_summary),
                                        color = FolioThemeExtras.colors.inkTertiary
                                    )
                                },
                                minLines = 2,
                                maxLines = 4,
                                isError = summaryError != null,
                                supportingText = summaryError?.let { err -> { Text(stringResource(err)) } },
                                shape = RoundedCornerShape(12.dp),
                                colors = editorialFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_summary_input")
                            )
                        }
                    }

                    // Feature Toggle
                    item(key = "field_featured") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { featured = !featured }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                    Text(
                                        text = stringResource(R.string.editor_field_featured),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = stringResource(R.string.editor_field_featured_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = featured,
                                    onCheckedChange = { featured = it },
                                    colors = SwitchDefaults.colors(
                                        checkedTrackColor = categoryAccent
                                    ),
                                    modifier = Modifier.testTag("editor_featured_switch")
                                )
                            }
                        }
                    }

                    // Full Body Content (Markdown) + Formatting Toolbar
                    item(key = "field_body") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FieldKicker(stringResource(R.string.editor_field_body))
                                Text(
                                    text = "MARKDOWN · ~$autoReadMinutes MIN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FolioThemeExtras.colors.inkTertiary
                                )
                            }

                            // Clean Markdown quick-insert toolbar
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    MarkdownToolbarChip(
                                        icon = Icons.Outlined.Title,
                                        label = "Heading",
                                        onClick = { bodyMarkdown = appendSnippet(bodyMarkdown, "## Section heading") }
                                    )
                                }
                                item {
                                    MarkdownToolbarChip(
                                        icon = Icons.AutoMirrored.Outlined.FormatListBulleted,
                                        label = "Bullet",
                                        onClick = { bodyMarkdown = appendSnippet(bodyMarkdown, "- Key point one\n- Key point two") }
                                    )
                                }
                                item {
                                    MarkdownToolbarChip(
                                        icon = Icons.Outlined.FormatQuote,
                                        label = "Quote",
                                        onClick = { bodyMarkdown = appendSnippet(bodyMarkdown, "> Clarity is kindness to the reader. — Folio") }
                                    )
                                }
                                item {
                                    MarkdownToolbarChip(
                                        icon = Icons.Outlined.Info,
                                        label = "Callout",
                                        onClick = { bodyMarkdown = appendSnippet(bodyMarkdown, "> [!NOTE]\n> Highlight a takeaway here.") }
                                    )
                                }
                                item {
                                    MarkdownToolbarChip(
                                        icon = Icons.Outlined.Code,
                                        label = "Code",
                                        onClick = { bodyMarkdown = appendSnippet(bodyMarkdown, "```kotlin\nval published = true\n```") }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = bodyMarkdown,
                                onValueChange = {
                                    bodyMarkdown = it
                                    if (bodyError != null) bodyError = null
                                },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.editor_placeholder_body),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = JetBrainsMonoFamily
                                        ),
                                        color = FolioThemeExtras.colors.inkTertiary
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = 22.sp
                                ),
                                minLines = 9,
                                isError = bodyError != null,
                                supportingText = bodyError?.let { err -> { Text(stringResource(err)) } },
                                shape = RoundedCornerShape(12.dp),
                                colors = editorialFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_body_input")
                            )
                        }
                    }

                    // Cover Image URL (Optional)
                    item(key = "field_cover_url") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FieldKicker(stringResource(R.string.editor_field_cover_url))
                            OutlinedTextField(
                                value = coverImageUrl,
                                onValueChange = { coverImageUrl = it },
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.editor_placeholder_cover_url),
                                        color = FolioThemeExtras.colors.inkTertiary
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                shape = RoundedCornerShape(12.dp),
                                colors = editorialFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_cover_url_input")
                            )
                            if (coverImageUrl.isNotBlank()) {
                                EditorialCoverArt(
                                    item = buildPreviewItem(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                )
                            }
                        }
                    }

                    // External Link URL (Optional)
                    item(key = "field_external_url") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FieldKicker(stringResource(R.string.editor_field_external_url))
                            OutlinedTextField(
                                value = externalUrl,
                                onValueChange = { externalUrl = it },
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.editor_placeholder_external_url),
                                        color = FolioThemeExtras.colors.inkTertiary
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                shape = RoundedCornerShape(12.dp),
                                colors = editorialFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_external_url_input")
                            )
                        }
                    }

                    // Tags (Optional)
                    item(key = "field_tags") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FieldKicker(stringResource(R.string.editor_field_tags))
                            OutlinedTextField(
                                value = tagsInput,
                                onValueChange = { tagsInput = it },
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.editor_placeholder_tags),
                                        color = FolioThemeExtras.colors.inkTertiary
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = editorialFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_tags_input")
                            )
                        }
                    }
                }
            } else {
                // Live Editorial Preview matching DetailScreen
                val preview = buildPreviewItem()
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    item {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CategoryTag(category = preview.category)
                                Text(
                                    text = "·",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FolioThemeExtras.colors.inkTertiary
                                )
                                Text(
                                    text = "${preview.readTimeMinutes} MIN READ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FolioThemeExtras.colors.inkTertiary
                                )
                                if (preview.featured) {
                                    Text(
                                        text = "· FEATURED",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = categoryAccent
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = preview.title,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 30.sp,
                                    lineHeight = 36.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = preview.summary,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item {
                        EditorialCoverArt(
                            item = preview,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                    }
                    item {
                        Text(
                            text = "${preview.displayDate} · ${preview.clientOrPublication}",
                            style = MaterialTheme.typography.labelMedium,
                            color = FolioThemeExtras.colors.inkTertiary
                        )
                    }
                    items(preview.blocks.indices.toList(), key = { "preview_$it" }) { idx ->
                        EditorialContentBlock(
                            block = preview.blocks[idx],
                            accent = categoryAccent
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun FieldKicker(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = FolioThemeExtras.colors.inkTertiary
    )
}

@Composable
private fun EditorTabButton(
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
            .background(
                if (selected) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.surfaceVariant
            )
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

@Composable
private fun MarkdownToolbarChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun editorialFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = FolioThemeExtras.colors.hairline,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface
)

private fun appendSnippet(existing: String, snippet: String): String {
    val trimmed = existing.trimEnd()
    return if (trimmed.isEmpty()) snippet else "$trimmed\n\n$snippet"
}
