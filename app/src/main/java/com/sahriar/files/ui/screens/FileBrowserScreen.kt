package com.sahriar.files.ui.screens

import android.os.StatFs
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.North
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.South
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sahriar.files.data.BrowserUiState
import com.sahriar.files.data.FileBrowserViewModel
import com.sahriar.files.data.FileOperations
import com.sahriar.files.data.FileUiModel
import com.sahriar.files.data.ViewMode
import com.sahriar.files.ui.components.FileTypeIcon
import com.sahriar.files.ui.components.GlassSurface
import com.sahriar.files.util.displayPath
import com.sahriar.files.util.formatDate
import com.sahriar.files.util.formatFileSize
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun FileBrowserScreen(viewModel: FileBrowserViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showNewFolderDialog by remember { mutableStateOf(false) }
    var renameTargetPath by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    val storageInfo = remember {
        runCatching {
            val stat = StatFs(FileBrowserViewModel.ROOT_PATH)
            val used = stat.totalBytes - stat.availableBytes
            "${formatFileSize(used)} used" to "of ${formatFileSize(stat.totalBytes)}"
        }.getOrDefault("Storage" to "")
    }

    Box(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
            Spacer(Modifier.height(12.dp))
            if (state.selectedPaths.isNotEmpty()) {
                SelectionTopBar(
                    count = state.selectedPaths.size,
                    canRename = state.selectedPaths.size == 1,
                    onClear = viewModel::clearSelection,
                    onShare = {
                        val selected =
                            state.files.filter { it.path in state.selectedPaths && !it.isDirectory }
                        if (selected.isNotEmpty()) {
                            FileOperations.shareFiles(context, selected.map { File(it.path) })
                        } else {
                            scope.launch { snackbarHostState.showSnackbar("Only files can be shared") }
                        }
                    },
                    onRename = { renameTargetPath = state.selectedPaths.first() },
                    onDelete = { showDeleteDialog = true }
                )
            } else {
                BrowserTopBar(
                    title = displayPath(state.currentPath),
                    usedText = storageInfo.first,
                    totalText = storageInfo.second
                )
            }

            Spacer(Modifier.height(10.dp))
            SearchField(query = state.query, onQueryChange = viewModel::setQuery)
            Spacer(Modifier.height(10.dp))

            Box(Modifier.weight(1f)) {
                when {
                    state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    state.files.isEmpty() -> EmptyState(
                        hasQuery = state.query.isNotEmpty(),
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> {
                        val selectionActive = state.selectedPaths.isNotEmpty()
                        val handleFileClick: (FileUiModel) -> Unit = { model ->
                            if (selectionActive) {
                                viewModel.toggleSelection(model.path)
                            } else if (model.isDirectory) {
                                viewModel.navigateTo(model.path)
                            } else {
                                val file = File(model.path)
                                if (!FileOperations.openFile(context, file)) {
                                    if (!FileOperations.shareFile(context, file)) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "No app found for \"${model.name}\""
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        FileList(
                            modifier = Modifier.fillMaxSize(),
                            state = state,
                            viewModel = viewModel,
                            onOpenFile = handleFileClick,
                            onLongClick = viewModel::toggleSelection
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            BottomActionBar(
                state = state,
                viewModel = viewModel,
                onNewFolder = { showNewFolderDialog = true }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp)
        )
    }

    if (showNewFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("New folder") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    singleLine = true,
                    label = { Text("Folder name") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (folderName.isNotBlank()) {
                            viewModel.createFolder(folderName.trim())
                            showNewFolderDialog = false
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            }
        )
    }

    renameTargetPath?.let { path ->
        var newName by remember(path) { mutableStateOf(File(path).name) }
        AlertDialog(
            onDismissRequest = { renameTargetPath = null },
            title = { Text("Rename") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    label = { Text("New name") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.renameFile(path, newName.trim())
                        renameTargetPath = null
                    }
                ) { Text("Rename") }
            },
            dismissButton = {
                TextButton(onClick = { renameTargetPath = null }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteDialog) {
        val count = state.selectedPaths.size
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text("Delete ${if (count == 1) "item" else "$count items"}?")
            },
            text = {
                Text(
                    "This will permanently delete the selected " +
                        (if (count == 1) "item" else "items") + " from your device."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSelected()
                        showDeleteDialog = false
                    }
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun BrowserTopBar(title: String, usedText: String, totalText: String) {
    GlassSurface(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Liquid Glass Explorer",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(12.dp))
            GlassSurface(
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    "$usedText $totalText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SelectionTopBar(
    count: Int,
    canRename: Boolean,
    onClear: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    GlassSurface(
        Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "$count selected",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onShare) { Icon(Icons.Rounded.Share, contentDescription = "Share") }
            IconButton(
                onClick = onRename,
                enabled = canRename
            ) { Icon(Icons.Rounded.DriveFileRenameOutline, contentDescription = "Rename") }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error
                )
            }
            IconButton(onClick = onClear) {
                Icon(Icons.Rounded.Close, contentDescription = "Close selection")
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    GlassSurface(
        Modifier.fillMaxWidth(),
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        inner()
                    }
                }
            )
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FileList(
    modifier: Modifier,
    state: BrowserUiState,
    viewModel: FileBrowserViewModel,
    onOpenFile: (FileUiModel) -> Unit,
    onLongClick: (String) -> Unit
) {
    val selectionActive = state.selectedPaths.isNotEmpty()
    if (state.viewMode == ViewMode.LIST) {
        LazyColumn(
            modifier,
            contentPadding = PaddingValues(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listItems(state.files, key = { it.path }) { model ->
                FileRow(
                    model = model,
                    selected = state.selectedPaths.contains(model.path),
                    selectionActive = selectionActive,
                    onClick = { onOpenFile(model) },
                    onLongClick = { onLongClick(model.path) }
                )
            }
        }
    } else {
        LazyVerticalGrid(
            modifier,
            columns = GridCells.Adaptive(150.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            gridItems(state.files, key = { it.path }) { model ->
                FileGridItem(
                    model = model,
                    selected = state.selectedPaths.contains(model.path),
                    selectionActive = selectionActive,
                    onClick = { onOpenFile(model) },
                    onLongClick = { onLongClick(model.path) }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileRow(
    model: FileUiModel,
    selected: Boolean,
    selectionActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .background(
                if (selected) Color.White.copy(alpha = 0.10f) else Color.Transparent,
                RoundedCornerShape(26.dp)
            ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FileTypeIcon(model)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    model.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                val meta = if (model.isDirectory) {
                    if (model.childCount == 1) "1 item" else "${model.childCount} items"
                } else {
                    formatFileSize(model.size)
                }
                Text(
                    "$meta • ${formatDate(model.lastModified)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selectionActive) {
                Icon(
                    if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (selected) "Selected" else "Not selected",
                    tint = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileGridItem(
    model: FileUiModel,
    selected: Boolean,
    selectionActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    GlassSurface(
        modifier = Modifier
            .clip(RoundedCornerShape(26.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .background(
                if (selected) Color.White.copy(alpha = 0.10f) else Color.Transparent,
                RoundedCornerShape(26.dp)
            ),
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FileTypeIcon(model, boxSize = 52.dp, iconSize = 26.dp)
            Spacer(Modifier.height(8.dp))
            Text(
                model.name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (model.isDirectory) "${model.childCount} items" else formatFileSize(model.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyState(hasQuery: Boolean, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            Icons.Rounded.Inbox,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Text(
            if (hasQuery) "No matching files" else "This folder is empty",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BottomActionBar(
    state: BrowserUiState,
    viewModel: FileBrowserViewModel,
    onNewFolder: () -> Unit
) {
    GlassSurface(
        Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionIcon(Icons.Rounded.Home, "Home", viewModel::goHome)
            ActionIcon(Icons.Rounded.ArrowUpward, "Parent folder", viewModel::navigateUp)
            ActionIcon(Icons.Rounded.CreateNewFolder, "New folder", onNewFolder)
            ActionIcon(
                if (state.sortAscending) Icons.Rounded.South else Icons.Rounded.North,
                "Toggle sort",
                viewModel::toggleSort
            )
            ActionIcon(
                if (state.viewMode == ViewMode.LIST) Icons.Rounded.GridView else Icons.Rounded.ViewList,
                "Toggle layout",
                viewModel::toggleViewMode
            )
        }
    }
}

@Composable
private fun ActionIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}
