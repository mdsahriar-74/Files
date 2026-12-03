package com.sahriar.files.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sahriar.files.data.FileUiModel
import com.sahriar.files.ui.theme.TypeApk
import com.sahriar.files.ui.theme.TypeArchive
import com.sahriar.files.ui.theme.TypeAudio
import com.sahriar.files.ui.theme.TypeDoc
import com.sahriar.files.ui.theme.TypeFolder
import com.sahriar.files.ui.theme.TypeGeneric
import com.sahriar.files.ui.theme.TypeImage
import com.sahriar.files.ui.theme.TypeVideo

/**
 * File type icon inside a frosted glass circle, tinted per file type.
 */
@Composable
fun FileTypeIcon(
    model: FileUiModel,
    modifier: Modifier = Modifier,
    boxSize: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    val ext = model.extension.lowercase()
    val icon: ImageVector
    val tint: Color
    when {
        model.isDirectory -> {
            icon = Icons.Rounded.Folder; tint = TypeFolder
        }
        ext in listOf("png", "jpg", "jpeg", "gif", "webp", "heic", "bmp") -> {
            icon = Icons.Rounded.Image; tint = TypeImage
        }
        ext in listOf("mp4", "mkv", "avi", "mov", "3gp", "webm", "flv") -> {
            icon = Icons.Rounded.Movie; tint = TypeVideo
        }
        ext in listOf("mp3", "wav", "flac", "aac", "m4a", "ogg", "amr") -> {
            icon = Icons.Rounded.MusicNote; tint = TypeAudio
        }
        ext == "pdf" -> {
            icon = Icons.Rounded.PictureAsPdf; tint = TypeDoc
        }
        ext == "apk" -> {
            icon = Icons.Rounded.Android; tint = TypeApk
        }
        ext in listOf("zip", "rar", "7z", "tar", "gz") -> {
            icon = Icons.Rounded.FolderZip; tint = TypeArchive
        }
        ext in listOf("txt", "md", "log", "doc", "docx", "xls", "xlsx", "ppt", "pptx") -> {
            icon = Icons.Rounded.Description; tint = TypeDoc
        }
        else -> {
            icon = Icons.Rounded.InsertDriveFile; tint = TypeGeneric
        }
    }
    Box(
        modifier
            .size(boxSize)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(tint.copy(alpha = 0.32f), tint.copy(alpha = 0.08f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}
