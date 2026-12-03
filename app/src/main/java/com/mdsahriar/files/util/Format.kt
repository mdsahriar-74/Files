package com.mdsahriar.files.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Formats a byte count into a human readable string. */
fun formatFileSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    bytes < 1024L * 1024 * 1024 -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024))
    else -> String.format(Locale.US, "%.1f GB", bytes / (1024.0 * 1024 * 1024))
}

/** Formats a unix epoch timestamp (ms) as a short date string. */
fun formatDate(epochMillis: Long): String =
    if (epochMillis <= 0L) "" else
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(epochMillis))
