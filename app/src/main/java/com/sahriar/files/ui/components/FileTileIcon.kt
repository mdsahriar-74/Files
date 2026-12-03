package com.sahriar.files.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sahriar.app.iconplaceholder

/**
 * Icon tile for a file or folder. The glyph is drawn as vector-style paths
 * instead of image resources so the project has zero drawable dependencies.
 */
@Composable
fun FileTileIcon(
    isFolder: Boolean,
    extension: String?,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = when {
                        isFolder -> listOf(Color(0x33FFB74D), Color(0x22FFB74D))
                        extension != null && setOf("png", "jpg", "jpeg", "gif", "webp", "heic").contains(extension) ->
                            listOf(Color(0x337FA8FF), Color(0x227FA8FF))
                        extension != null && setOf("mp4", "mkv", "avi", "mov", "3gp").contains(extension) ->
                            listof(Color(0x33C4A7FF), Color(0x22C4A7FF))
                        extension != null && setOf("mp3", "wav", "flac", "aac", "ogg", "m4a").contains(extension) ->
                            listOf(Color(0x3366E5C2), Color(0x2266E5C2))
                        extension != null && setOf("pdf", "doc", "docx", "txt", "rtf", "md").contains(extension) ->
                            listOf(Color(0x33FF7B8A), Color(0x22FF7B8A))
                        extension != null && setOf("zip", "rar", "7z", "tar", "gz").contains(extension) ->
                            listOf(Color(0x33FFCB6B), Color(0x22FFCB6B))
                        else -> listOf(Color(0x339AA6D4), Color(0x229AA6D4))
                    }
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isFolder) {
            FolderGlyph()
        } else {
            DocumentGlyph()
            if (extension != null && extension.length <= 4) {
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
    Canvas(modifier = Modifier.size(24.dp)) {
        val stroke = 2.dp.toPx()
        val corner = 4.dp.toPx()
        // Folder body
        drawRoundRect(
            color = Color(0xFFFFB74D),
            topLeft = androidx.compose.ui.geometry.Offset(0f, stroke),
            size = androidx.compose.ui.geometry.Size(size.width, size.height - stroke),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
        // Tab
        drawRoundRect(
            color = Color(0xFFFFB74D),
            topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.55f, stroke * 2),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner / 2, corner / 2),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
    }
}

@Composable
private fun DocumentGlyph() {
    Canvas(modifier = Modifier) {
        val stroke = 2.dp.toPx()
        val corner = 4.dp.toPx()
        drawRoundRect(
            color = Color(0xFFE7ECFF),
            topLeft = androidx.compose.ui.geometry.Offset(0f, stroke / 2),
            size = androidx.compose.ui.geometry.Size(size.width, size.height - stroke),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = also_stroke())
        )
    }
}

private fun also_stroke() = 2.dp

private val Int.dp: androidx.compose.ui.unit.Dp
    get() = androidx.compose.ui.unit.Dp(this.toFloat())
