package com.sahriar.files.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val imageExtensions = setOf("png", "jpg", "jpeg", "gif", "webp", "heic", "bmp")
private val videoExtensions = setOf("mp4", "mkv", "avi", "mov", "3gp", "webm")
private val audioExtensions = setOf("mp3", "wav", "flac", "aac", "ogg", "m4a")
private val docExtensions = setOf("pdf", "doc", "docx", "txt", "rtf", "md", "xlsx", "pptx", "csv")
private val archiveExtensions = setOf("zip", "rar", "7z", "tar", "gz")

/**
 * Icon tile for a file or folder. Glyphs are drawn with Canvas so the
 * project needs no drawable resources.
 */
@Composable
fun FileTileIcon(
    isFolder: Boolean,
    extension: String?,
    modifier: Modifier = Modifier
) {
    val colors = when {
        isFolder -> listOf(Color(0x33FFB74D), Color(0x22FFB74D))
        extension in imageExtensions -> listOf(Color(0x337FA8FF), Color(0x227FA8FF))
        extension in videoExtensions -> listOf(Color(0x33C4A7FF), Color(0x22C4A7FF))
        extension in audioExtensions -> listOf(Color(0x3366E5C2), Color(0x2266E5C2))
        extension in docExtensions -> listOf(Color(0x33FF7B8A), Color(0x22FF7B8A))
        extension in archiveExtensions -> listOf(Color(0x33FFCB6B), Color(0x22FFCB6B))
        else -> listOf(Color(0x339AA6D4), Color(0x229AA6D4))
    }

    Box(
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        if (isFolder) {
            FolderGlyph()
        } else {
            DocumentGlyph()
            if (!extension.isNullOrEmpty() && extension.length <= 4) {
                androidx.compose.material3.Text(
                    text = extension.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE7ECFF)
                )
            }
        }
    }
}

@Composable
private fun FolderGlyph() {
    Canvas(modifier = Modifier.size(26.dp)) {
        val stroke = 2.dp.toPx()
        val corner = 4.dp.toPx()
        // Folder tab
        drawRoundRect(
            color = Color(0xFFFFB74D),
            topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.55f, stroke * 3f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner / 2f, corner / 2f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
        // Folder body
        drawRoundRect(
            color = Color(0xFFFFB74D),
            topLeft = androidx.compose.ui.geometry.Offset(0f, stroke * 2f),
            size = androidx.compose.ui.geometry.Size(size.width, size.height - stroke * 2f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
    }
}

@Composable
private fun DocumentGlyph() {
    Canvas(modifier = Modifier.size(22.dp)) {
        val stroke = 2.dp.toPx()
        val corner = 4.dp.toPx()
        drawRoundRect(
            color = Color(0xFFE7ECFF),
            topLeft = androidx.compose.ui.geometry.Offset(0f, stroke / 2f),
            size = androidx.compose.ui.geometry.Size(size.width, size.height - stroke),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
        // Folded corner hint line
        drawLine(
            color = Color(0xFFE7ECFF),
            start = androidx.compose.ui.geometry.Offset(size.width * 0.7f, 0f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.7f, size.height * 0.28f),
            strokeWidth = stroke
        )
    }
}
