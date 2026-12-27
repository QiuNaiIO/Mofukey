package com.mofukey

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

@Composable
internal fun PostMediaSection(
    media: List<MediaItem>,
    onOpenMedia: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (media.isEmpty()) return
    val layout = remember(media) { MediaLayoutEngine.layout(media) }
    when (layout.mode) {
        MediaLayoutMode.Single -> SingleMediaLayout(layout, onOpenMedia, modifier)
        MediaLayoutMode.Grid -> GridMediaLayout(layout, onOpenMedia, modifier)
    }
}

@Composable
private fun SingleMediaLayout(
    layout: MediaLayoutResult,
    onOpenMedia: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cell = layout.cells.firstOrNull() ?: return
    val aspect = layout.singleAspectRatio ?: 1f
    BoxWithConstraints(modifier.fillMaxWidth()) {
        MediaCellTile(
            cell = cell,
            corner = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height((maxWidth / aspect).coerceAtMost(520.dp)),
            onClick = { onOpenMedia(0) },
        )
    }
}

@Composable
private fun GridMediaLayout(
    layout: MediaLayoutResult,
    onOpenMedia: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowCount = (layout.cells.size + MediaLayoutEngine.MaxColumns - 1) /
        MediaLayoutEngine.MaxColumns
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(rowCount) { row ->
            val rowCells = layout.cells.filter { it.row == row }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                rowCells.forEach { cell ->
                    MediaCellTile(
                        cell = cell,
                        corner = 6.dp,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                        onClick = { onOpenMedia(cell.index) },
                    )
                }
                repeat(MediaLayoutEngine.MaxColumns - rowCells.size) {
                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaCellTile(
    cell: MediaCell,
    corner: Dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val item = cell.item
    val sourceKey = item.sourceKey ?: item.thumbnailUrl
    Box(
        modifier = modifier
            .clip(MochiRoundedRectangle(corner))
            .background(MochiTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick),
    ) {
        if (!sourceKey.isNullOrBlank()) {
            MofukeyImage(
                key = sourceKey,
                contentDescription = "${mediaTypeLabel(item.type)}缩略图",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            MochiLucideIcon(
                name = if (item.type == MediaType.Video) "video" else "image",
                size = 28.dp,
                tint = MochiTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        when (item.type) {
            MediaType.Video -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.46f)),
                    contentAlignment = Alignment.Center,
                ) {
                    MochiLucideIcon(
                        name = "play",
                        size = 23.dp,
                        tint = Color.White,
                        contentDescription = "播放视频",
                    )
                }
                item.durationMs?.takeIf { it > 0 }?.let { duration ->
                    MediaLabel(
                        text = formatMediaDuration(duration),
                        modifier = Modifier.align(Alignment.BottomEnd),
                    )
                }
            }

            MediaType.Gif -> {
                MediaLabel(
                    text = "GIF",
                    modifier = Modifier.align(Alignment.TopStart),
                )
            }

            MediaType.Image -> Unit
        }

        if (item.hdr) {
            MediaLabel(
                text = "HDR",
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }

        if (cell.overflowCount > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.44f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+${cell.overflowCount}",
                    style = MochiTheme.textStyles.headlineSmall.prominent(),
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun MediaLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MochiTheme.textStyles.labelSmall,
        color = Color.White,
        modifier = modifier
            .padding(6.dp)
            .clip(MochiCapsule)
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

private fun mediaTypeLabel(type: MediaType): String = when (type) {
    MediaType.Image -> "图片"
    MediaType.Video -> "视频"
    MediaType.Gif -> "GIF"
}

private fun formatMediaDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}
