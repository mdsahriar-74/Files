package com.sahriar.files.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class ViewMode { LIST, GRID }

data class FileUiModel(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val size: Long,
    val childCount: Int,
    val lastModified: Long,
    val extension: String
)

data class BrowserUiState(
    val currentPath: String = FileBrowserViewModel.ROOT_PATH,
    val files: List<FileUiModel> = emptyList(),
    val query: String = "",
    val loading: Boolean = false,
    val sortAscending: Boolean = true,
    val viewMode: ViewMode = ViewMode.LIST,
    val selectedPaths: Set<String> = emptySet(),
    val message: String? = null
)

class FileBrowserViewModel : ViewModel() {

    companion object {
        const val ROOT_PATH = "/storage/emulated/0"
    }

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    private var allFiles: List<FileUiModel> = emptyList()

    init {
        refresh()
    }

    fun refresh() = load(File(_uiState.value.currentPath))

    fun navigateTo(path: String) = load(File(path))

    fun navigateUp() {
        val current = File(_uiState.value.currentPath)
        if (current.absolutePath == ROOT_PATH) return
        current.parentFile?.let { load(it) }
    }

    fun goHome() = load(File(ROOT_PATH))

    fun setQuery(query: String) {
        _uiState.update { it.copy(query = query) }
        publish()
    }

    fun toggleSort() {
        _uiState.update { it.copy(sortAscending = !it.sortAscending) }
        publish()
    }

    fun toggleViewMode() {
        _uiState.update {
            it.copy(viewMode = if (it.viewMode == ViewMode.LIST) ViewMode.GRID else ViewMode.LIST)
        }
    }

    fun toggleSelection(path: String) {
        _uiState.update {
            it.copy(
                selectedPaths =
                    if (it.selectedPaths.contains(path)) {
                        it.selectedPaths - path
                    } else {
                        it.selectedPaths + path
                    }
            )
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedPaths = emptySet()) }
    }

    fun createFolder(name: String) = ioOperation {
        val dir = File(_uiState.value.currentPath, name)
        when {
            dir.exists() -> "Folder already exists"
            dir.mkdirs() -> null
            else -> "Could not create folder"
        }
    }

    fun deleteSelected() = ioOperation {
        var failure: String? = null
        _uiState.value.selectedPaths.forEach { path ->
            val file = File(path)
            if (file.exists() && !file.deleteRecursively()) {
                failure = "Could not delete \"${file.name}\""
            }
        }
        failure
    }

    fun renameFile(path: String, newName: String) {
        if (newName.isBlank()) {
            _uiState.update { it.copy(message = "Name cannot be empty") }
            return
        }
        ioOperation {
            val source = File(path)
            val val target = File(source.parentFile, newName)
            when {
                target.exists() -> "\"$newName\" already exists"
                source.renameTo(target) -> null
                else -> "Rename failed"
            }
        }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun load(dir: File) {
        if (!dir.isDirectory) {
            _uiState.update { it.copy(loading = false, message = "Folder is not accessible") }
            return
        }
        _uiState.update { it.copy(loading = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val models = runCatching {
                (dir.listFiles()?.toList() ?: emptyList()).map { file ->
                    FileUiModel(
                        name = file.name,
                        path = file.absolutePath,
                        isDirectory = file.isDirectory,
                        size = if (file.isDirectory) 0L else file.length(),
                        childCount = if (file.isDirectory) (file.listFiles()?.size ?: 0) else 0,
                        lastModified = file.lastModified(),
                        extension = if (file.isDirectory) "" else file.extension
                    )
                }
            }.getOrElse { emptyList() }
            withContext(Dispatchers.Main) {
                allFiles = models
                _uiState.update {
                    it.copy(
                        currentPath = dir.absolutePath,
                        loading = false,
                        selectedPaths = emptySet()
                    )
                }
                publish()
            }
        }
    }

    private fun publish() {
        val state = _uiState.value
        val visible = sortModels(allFiles, state.sortAscending)
            .filter { it.name.contains(state.query, ignoreCase = true) }
        _uiState.update { it.copy(files = visible) }
    }

    private fun sortModels(models: List<FileUiModel>, ascending: Boolean): List<FileUiModel> {
        return if (ascending) {
            models.sortedWith(
                compareBy({ !it.isDirectory }, { it.name.lowercase() })
            )
        } else {
            models.sortedWith(
                compareBy<FileUiModel> { !it.isDirectory }
                    .thenByDescending { it.name.lowercase() }
            )
        }
    }

    private fun ioOperation(block: () -> String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val error = runCatching(block).getOrElse { it.message ?: "Operation failed" }
            withContext(Dispatchers.Main) {
                error?.let { msg -> _uiState.update { it.copy(message = msg) } }
                refresh()
            }
        }
    }
}
