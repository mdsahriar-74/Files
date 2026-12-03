package com.sahriar.files.data

import com.sahriar.files.domain.FileItem
import com.sahriar.files.domain.SortMode
import com.sahriar.files.domain.toFileItem
import java.io.File

/**
 * Reads the device file system through java.io.File.
 * On Android 11+ only media/shared locations are readable without
 * extra permissions; Downloads and app-specific dirs always work.
 */
class FileRepository {

    fun listFiles(dir: File, sortMode: SortMode): List<FileItem> {
        val files = dir.listFiles()
            ?.filter { !it.name.startsWith(".") }
            ?: emptyList()
        return sort(files, sortMode)
    }

    fun canRead(dir: File): Boolean = dir.exists() && dir.isDirectory && dir.canRead()

    fun isRoot(dir: File): Boolean = dir == Environment_getStorageRoot()

    private fun Environment_getStorageRoot(): File {
        return File("/storage/emulated/0")
    }

    fun parentOf(dir: File): File? = dir.parentFile

    fun rename(file: File, newName: String): Boolean {
        val target = File(file.parentFile, newName)
        return file.renameTo(target)
    }

    fun delete(file: File): Boolean {
        return if (file.isDirectory) file.deleteRecursively() else file.delete()
    }

    private fun sort(files: List<File>, sortMode: SortMode): List<FileItem> {
        val mapped = files.map { it.toFileItem() }
        return when (sortMode) {
            SortMode.NAME_ASC -> mapped.sortedWith(compareByDescending<FileItem> { it.isFolder }.thenBy { it.name.lowercase() })
            SortMode.NAME_DESC -> mapped.sortedWith(compareByDescending<FileItem> { it.isFolder }.thenByDescending { it.name.lowercase() })
            SortMode.SIZE_DESC -> mapped.sortedWith(compareByDescending<FileItem> { it.isFolder }.thenByDescending { it.sizeBytes })
            SortMode.DATE_DESC -> mapped.sortedWith(compareByDescending<FileItem> { it.isFolder }.thenByDescending { it.lastModified })
        }
    }
}
