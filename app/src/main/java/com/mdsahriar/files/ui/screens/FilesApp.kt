package com.mdsahriar.files.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import com.mdsahriar.files.data.Breadcrumb
import com.mdsahriar.files.data.FileEntry
import com.mdsahriar.files.data.FilesRepository
import com.mdsahriar.files.data.SortOrder
import com.mdsahriar.files.ui.components.fileVisualFor
import com.mdsahriar.files.ui.glass.GlassChip
import com.mdsahriar.files.ui.glass.GlassPane
import com.mdsahriar.files.ui.glass.LiquidGlassBackground
import com.mdsahriar.files.ui.theme.AccentBlue
import com.mdsahriar.files.ui.theme.AccentCyan
import com.mdsahriar.files.ui.theme.TextPrimary
import com.mdsahriar.files.ui.theme.TextSecondary
import com.mdsahriar.files.ui.theme.TextTertiary
import com.mdsahriar.files.util.formatDate
import com.mdsahriar.files.util.formatFileSize

/** The main Files browser screen with Liquid Glass UI. */
@Composable
fun FilesApp() {
    var rootFolder by remember { mutableStateOf<DocumentFile?>(null) }
    var currentFolder by remember { mutableStateOf<DocumentFile?>(null) }
    var entries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var breadcrumbs by remember { mutableStateOf<List<Breadcrumb>>(emptyList()) }
    var sortOrder by remember { mutableStateOf(SortOrder.NAME) }
    var searchQuery by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Restore a previously granted root on launch.
    LaunchedEffect(Unit) {
        val restored = FilesRepository.persistedRoot(context, null)
        if (restored != null) {
            rootFolder = restored
            currentFolder = restored
        }
    }

    // Reload whenever the folder, sort order or search changes.
    LaunchedEffect(currentFolder, sortOrder, searchQuery) {
        val folder = currentFolder ?: return@LaunchedEffect
        val root = rootFolder ?: return@LaunchedEffect
        loading = true
        entries = FilesRepository.listFiles(folder, sortOrder)
            .filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
        breadcrumbs = FilesRepository.breadcrumbs(root, folder)
        loading = false
    }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val folder = DocumentFile.fromTreeUri(context, uri)
            rootFolder = folder
            currentFolder = folder
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top glass header bar
            GlassPane(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                cornerRadius = 26,
                elevated = true
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Files",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (currentFolder != null) {
                            IconButton(onClick = { /* menu placeholder */ }) {
                                Icon(
                                    Icons.Rounded.Menu,
                                    contentDescription = "Menu",
                                    tint = TextSecondary
                                )
                            }
                            IconButton(onClick = { folderPicker.launch(null) }) {
                                Icon(
                                    Icons.Rounded.FolderOpen,
                                    contentDescription = "Choose folder",
                                    tint = AccentCyan
                                )
                            }
                        }
                    }

                    if (currentFolder == null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Liquid Glass File Manager",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextTertiary
                        )
                    } else {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text("Search files…", style = MaterialTheme.typography.bodyMedium)
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = TextTertiary)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = AccentBlue.copy(alpha = 0.6f),
                                unfocusedBorderColor = Color(0x33FFFFFF),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = AccentCyan
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        SortBar(sortOrder = sortOrder, onSortChange = { sortOrder = it })
                    }
                }
            }

            if (currentFolder != null) {
                BreadcrumbsRow(
                    breadcrumbs = breadcrumbs,
                    onCrumbClick = { crumb ->
                        DocumentFile.fromTreeUri(context, crumb.uri)?.let { currentFolder = it }
                    }
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                when {
                    currentFolder == null -> EmptyGrantPrompt(
                        onPick = { folderPicker.launch(null) }
                    )
                    loading -> LoadingState()
                    entries.isEmpty() -> EmptyState(hasQuery = searchQuery.isNotBlank())
                    else -> FileList(
                        entries = entries,
                        onEntryClick = { entry ->
                            if (entry.isDirectory) {
                                DocumentFile.fromTreeUri(context, entry.uri)?.let { currentFolder = it }
                            } else {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(
                                                entry.uri,
                                                context.contentResolver.getType(entry.uri)
                                            )
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SortBar(sortOrder: SortOrder, onSortChange: (SortOrder) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SortChip(
            label = "Name",
            icon = Icons.Rounded.SortByAlpha,
            selected = sortOrder == SortOrder.NAME,
            onClick = { onSortChange(SortOrder.NAME) },
            modifier = Modifier.weight(1f)
        )
        SortChip(
            label = "Date",
            icon = Icons.Rounded.Schedule,
            selected = sortOrder == SortOrder.DATE,
            onClick = { onSortChange(SortOrder.DATE) },
            modifier = Modifier.weight(1f)
        )
        SortChip(
            label = "Size",
            icon = Icons.Rounded.DataObject,
            selected = sortOrder == SortOrder.SIZE,
            onClick = { onSortChange(SortOrder.SIZE) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SortChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .background(
                if (selected) Brush.verticalGradient(
                    listOf(Color(0x337CC5FF), Color(0x1A5FE3D8))
                ) else Brush.verticalGradient(
                    listOf(Color(0x18FFFFFF), Color(0x0AFFFFFF))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) AccentCyan else TextTertiary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) TextPrimary else TextTertiary
            )
        }
    }
}

@Composable
private fun BreadcrumbsRow(breadcrumbs: List<Breadcrumb>, onCrumbClick: (Breadcrumb) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        breadcrumbs.forEachIndexed { index, crumb ->
            if (index > 0) {
                Text("›", color = TextTertiary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = crumb.name,
                style = MaterialTheme.typography.bodySmall,
                color = if (index == breadcrumbs.lastIndex) AccentBlue else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onCrumbClick(crumb) }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun FileList(
    entries: List<FileEntry>,
    onEntryClick: (FileEntry) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 12.dp, end = 12.dp, top = 4.dp, bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(entries, key = { it.uri.toString() }) { entry ->
            FileCard(entry = entry, onClick = { onEntryClick(entry) })
        }
    }
}

@Composable
private fun FileCard(entry: FileEntry, onClick: () -> Unit) {
    val visual = fileVisualFor(entry.name, entry.isDirectory)
    GlassPane(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 20
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(visual.tint.copy(alpha = 0.30f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    visual.icon,
                    contentDescription = null,
                    tint = visual.tint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val date = formatDate(entry.lastModified)
                val meta = when {
                    entry.isDirectory && date.isNotBlank() -> "Folder • $date"
                    entry.isDirectory -> "Folder"
                    date.isNotBlank() -> "${formatFileSize(entry.size)} • $date"
                    else -> formatFileSize(entry.size)
                }
                if (meta.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(meta, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                }
            }
        }
    }
}

@Composable
private fun EmptyGrantPrompt(onPick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GlassPane(modifier = Modifier.fillMaxWidth(), cornerRadius = 28) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    tint = AccentBlue,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    "Choose a folder to browse",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Files uses Android's storage picker to grant access safely. Your choice is remembered for next time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                GlassChip(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onPick)
                        .padding(horizontal = 26.dp, vertical = 12.dp)
                ) {
                    Text(
                        "Open folder picker",
                        style = MaterialTheme.typography.labelLarge,
                        color = AccentCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(hasQuery: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassPane(modifier = Modifier.fillMaxWidth(), cornerRadius = 24) {
            Text(
                text = if (hasQuery) "No files match your search" else "This folder is empty",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp)
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Loading…", style = MaterialTheme.typography.bodyMedium, color = TextTertiary)
    }
}
