package com.mdsahriar.files.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile

/** A single entry in a folder listing. */
data class FileEntry(
    val name: String,
    val uri: Uri,
    val isDirectory: Boolean,
    val size: Long,
    val lastModified: Long
)

/** A folder currently being browsed, with its breadcrumb path. */
data class Breadcrumb(
    val name: String,
    val uri: Uri
)

enum class SortOrder { NAME, DATE, SIZE }

/**
 * Lists folders/files through the Storage Access Framework.
 * The root folder is chosen by the user with the system picker and
 * the permission is persisted, so access survives app restarts.
 */
object FilesRepository {

    fun listFiles(folder: DocumentFile, sortOrder: SortOrder): List<FileEntry> {
        val entries = folder.listFiles().map { doc ->
            FileEntry(
                name = doc.name ?: "Unnamed",
                uri = doc.uri,
                isDirectory = doc.isDirectory,
                size = if (doc.isFile) doc.length() else 0L,
                lastModified = doc.lastModified()
            )
        }
        val folders = entries.filter { it.isDirectory }.sortedWith(
            when (sortOrder) {
                SortOrder.NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
                SortOrder.DATE -> compareByDescending<FileEntry> { it.lastModified }
                SortOrder.SIZE -> compareByDescending<FileEntry> { it.lastModified }
            }
        )
        val files = entries.filter { !it.isDirectory }.sortedWith(
            when (sortOrder) {
                SortOrder.NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
                SortOrder.DATE -> compareByDescending<FileEntry> { it.lastModified }
                SortOrder.SIZE -> compareByDescending<FileEntry> { it.size }
            }
        )
        return folders + files
    }

    /** Builds a breadcrumb path from the current folder back to the root. */
    fun breadcrumbs(root: DocumentFile, current: DocumentFile): List<Breadcrumb> {
        val crumbs = mutableListOf<Breadcrumb>()
        var node: DocumentFile? = current
        while (node != null) {
            val name = node.name ?: "Storage"
            crumbs.add(0, Breadcrumb(name = name, uri = node.uri))
            if (node.uri == root.uri) break
            node = node.parentFile
        }
        return crumbs
    }

    /** Reads a persisted folder tree permission for the given root name. */
    fun persistedRoot(context: Context, name: String?): DocumentFile? {
        val roots = context.contentResolver.persistedUriPermissions
        for (perm in roots) {
            val file = DocumentFile.fromTreeUri(context, perm.uri)
            if (file != null && file.isDirectory && (name == null || file.name == name)) {
                return file
            }
        }
        return null
    }
}
