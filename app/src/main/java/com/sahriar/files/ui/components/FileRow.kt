package com.sahriar.files.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sahriar.files.domain.FileItem

/**
 * Liquid glass list row for a file or folder.
 */
@Composable
fun FileRow(
    file: FileItem,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "press-scale"
    )

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        cornerRadius = 18.dp,
        containerColor = Color(0x22FFFFFF)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FileTileIcon(
                isFolder = file.isFolder,
                extension = file.extension,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    style = MediaTheme_title(),
                    color = Color(0xFFE7ECFF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (file.isFolder) {
                    Text(
                        text = "${file.itemCount} items",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0x99E7ECFF),
                        maxLines = 1
                    )
                } else {
                    Text(
                        text = file.sizeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0x99E7ECFF),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun MediaTheme_title() = MaterialTheme.typography.titleMedium
