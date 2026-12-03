package com.sahriar.files.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sahriar.files.ui.components.FileRow
import com.sahriar.files.ui.components.GlassCard
import com.sahriar.files.ui.theme.GlassOnSurfaceDim
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Main browser screen with the Liquid Glass look.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesBrowserScreen(
    viewModel: FilesViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showSearch by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Top glass bar
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 12.dp),
            cornerRadius = 22.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.goUp() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate up",
                        tint = GlassOnSurfaceDim
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.currentDir.name.ifEmpty { "Internal storage" },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFE7ECFF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = state.currentDir.absolutePath,
                        style = APK_Breadcrumbs(),
                        color = GlassOnSurfaceDim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { showSearch = !showSearch }) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = GlassOnSurfaceDim
                    )
                }
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(
                        iconVector = Icons.Filled.Sort,
                        contentDescription = "Sort",
                        tint = GlassOnSurfaceDim
                    )
                }
            }
        }

        if (showSearch) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                cornerRadius = 18.dp
            ) {
                TextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    placeholder = { Text("Search current folder") },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFE7ECFF),
                        unfocusedTextColor = Color(0xFFE7ECFF),
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setQuery("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                    tint = GlassOnSurfaceDim
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF7FA8FF))
            }
        } else if (state.error != null) {
            Box(modifier = GlassErrorBox(), contentAlignment = Alignment.Center) {
                Text(text = state.error!!, color = Color(0xFFFF7B8A))
            }
        } else if (state.visibleItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (state.query.isBlank()) "Folder is empty" else "No matching files",
                    color = GlassOnSurfaceDim
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues_bottom()
            ) {
                items(state.visibleItems) { item ->
                    FileRow(
                        file = item,
                        onClick = {
                            val target = java.io.File(item.path)
                            if (item.isFolder) viewModel.open(target)
                            // TODO: open file with an ACTION_VIEW intent
                        },
                        onLongPress = {
                            // TODO: multi-select / context actions
                        }
                    )
                }
            }
        }
    }
}

private fun APK_Breadcrumbs() = MaterialTheme.typography.labelSmall

private fun GlassErrorBox(): Modifier = Modifier.fillMaxSize()

private fun PaddingValues_bottom() = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)
