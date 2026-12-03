package com.sahriar.files.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatFileSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1 -> String.format(Locale.US, "%.2f GB", gb)
        mb >= 1 -> String.format(Locale.US, "%.2f MB", mb)
        else -> String.format(Locale.US, "%.1f KB", kb)
    }
}

fun formatDate(timestamp: Long): String =
    SimpleDateFormat("MMM d, yyyy • HH:mm", Locale.getDefault()).format(Date(timestamp))

fun displayPath(path: String, root: String = "/storage/emulated/0"): String =
    if (path == root) {
        "Internal Storage"
    } else {
        "Internal Storage • ${path.removePrefix("$root/")}"
    }
