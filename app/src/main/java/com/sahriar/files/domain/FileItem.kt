package com.sahriar.files.domain

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * A single file or folder entry shown in the browser.
 */
data class FileItem(
    val name: String,
    val path: String,
    val isFolder: Boolean,
    val sizeBytes: Long,
    val itemCount: Int,
    val lastModified: Long
) {
    val extension: String?
        get() = if (isFolder) null else name.substringAfterLast('.', "").ifEmpty { null }?.lowercase(Locale.ROOT)

    val sizeText: String
        get() = formatSize(sizeBytes)

    val lastModifiedText: String
        get() = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(lastModified))
}

fun formatSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.US, "%.1f GB", gb)
}

fun File.toFileItem(): FileItem {
    val children = if (isDirectory) listFiles()?.size ?: 0 else 0
    return FileItem(
        name = name,
        path = absolutePath,
        isFolder = isDirectory,
        sizeBytes = if (isDirectory) 0L else length(),
        itemCount = children,
        lastModified = lastModified()
    )
}
