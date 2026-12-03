package com.sahriar.files.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahriar.files.data.FileRepository
import com.sahriar.files.domain.FileItem
import com.sahriar.files.domain.SortMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class BrowserUiState(
    val currentDir: File,
    val items: List<FileItem> = emptyList(),
    val sortMode: SortMode = SortMode.NAME_ASC,
    val query: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val visibleItems: List<FileItem>
        get() = if (query.isBlank()) items
        else items.filter { it.name.contains(query, ignoreCase = true) }
}

class FilesViewModel(
    private val repository: FileRepository = FileRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        BrowserUiState(currentDir = repository.defaultDirectory())
    )
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    init {
        open(_uiState.value.currentDir)
    }

    fun open(dir: File) {
        if (!repository.canRead(dir)) {
            _uiState.update { it.copy(error = "Cannot read this location", isLoading = false) }
            return
        }
        _uiState.update { it.copy(currentDir = dir, isLoading = true, error = null, query = "") }
        viewModelScope.launch {
            val items = withContext(Dispatchers.IO) {
                repository.listFiles(dir, _uiState.value.sortMode)
            }
            _uiState.update { it.copy(items = items, isLoading = false) }
        }
    }

    fun goUp() {
        val parent = repository.parentOf(_uiState.value.currentDir)
        if (parent != null && repository.canRead(parent)) open(parent)
    }

    fun setSortMode(mode: SortMode) {
        _uiState.update { it.copy(sortMode = mode) }
        open(_uiState.value.currentDir)
    }

    fun setQuery(q: String) {
        _uiState.update { it.copy(query = q) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
