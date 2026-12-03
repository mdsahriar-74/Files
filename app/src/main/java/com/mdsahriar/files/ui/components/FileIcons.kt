package com.mdsahriar.files.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.Icons.Rounded
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.mdsahriar.files.ui.theme.TintArchive
import com.mdsahriar.files.ui.theme.TintAudio
import com.mdsahriar.files.ui.theme.TintCode
import com.mdsahriar.files.ui.theme.TintDoc
import com.mdsahriar.files.ui.theme.TintFolder
import com.mdsahriar.files.ui.theme.TintGeneric
import com.mdsahriar.files.ui.theme.TintImage
import com.mdsahriar.files.ui.theme.TintPdf
import com.mdsahriar.files.ui.theme.TintVideo

data class FileVisual(val icon: ImageVector, val tint: Color)

private val imageExtensions = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "svg", "raw")
private val videoExtensions = setOf("mp4", "mkv", "avi", "mov", "webm", "3gp", "flv", "wmv")
private val audioExtensions = setOf("mp3", "wav", "flac", "aac", "ogg", "m4a", "wma", "amr")
private val archiveExtensions = setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz")
private val codeExtensions = setOf("kt", "java", "py", "js", "ts", "html", "css", "xml", "json", "c", "cpp", "go", "rb", "php", "sh")
private val docExtensions = setOf("txt", "doc", "docx", "rtf", "odt", "xls", "xlsx", "ppt", "pptx", "csv")

/** Returns the icon and accent tint for a file name. */
fun fileVisualFor(name: String, isDirectory: Boolean): FileVisual {
    if (isDirectory) return FileVisual(Rounded.Folder, TintFolder)
    val extension = name.substringAfterLast('.', "").lowercase()
    return when {
        extension in imageExtensions -> FileVisual(Rounded.Image, TintImage)
        extension in videoExtensions -> FileVisual(Rounded.VideoFile, TintVideo)
        extension in audioExtensions -> FileVisual(Rounded.AudioFile, TintAudio)
        extension == "pdf" -> FileVisual(Rounded.PictureAsPdf, TintPdf)
        extension in archiveExtensions -> FileVisual(Rounded.Archive, TintArchive)
        extension in codeExtensions -> FileVisual(Rounded.Code, TintCode)
        extension in docExtensions -> FileVisual(Rounded.Description, TintDoc)
        else -> FileVisual(Rounded.InsertDriveFile, TintGeneric)
    }
}
