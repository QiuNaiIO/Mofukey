package com.mofukey

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.MochiChip
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme

/** 评论、转帖和聊天附件共用的轻量展示。GIF 仍按图片显示，但保留角标。 */
@Composable
internal fun SocialAttachmentStrip(
    attachments: List<ChatAttachment>,
    modifier: Modifier = Modifier,
) {
    if (attachments.isEmpty()) return
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        attachments.forEach { attachment ->
            if (attachment.kind == ResourceKind.Image) {
                val bitmap = rememberProfileImage(attachment.path)
                val gif = attachment.displayName.endsWith(".gif", ignoreCase = true) ||
                    attachment.path.endsWith(".gif", ignoreCase = true)
                if (bitmap != null) {
                    Box(
                        modifier = Modifier
                            .width(132.dp)
                            .height(92.dp)
                            .clip(MochiRoundedRectangle(12.dp)),
                    ) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = attachment.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (gif) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(5.dp)
                                    .clip(MochiRoundedRectangle(6.dp))
                                    .background(MochiTheme.colorScheme.scrim.copy(alpha = 0.72f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "GIF",
                                    style = MochiTheme.textStyles.labelSmall,
                                    color = MochiTheme.colorScheme.inverseOnSurface,
                                )
                            }
                        }
                    }
                } else {
                    AttachmentChip(attachment)
                }
            } else {
                AttachmentChip(attachment)
            }
        }
    }
}

@Composable
private fun AttachmentChip(attachment: ChatAttachment) {
    val icon = when (attachment.kind) {
        ResourceKind.Video -> "video"
        ResourceKind.Voice -> "mic"
        ResourceKind.File -> "file"
        ResourceKind.Image -> "image"
    }
    val prefix = when {
        attachment.kind == ResourceKind.Image &&
            (attachment.displayName.endsWith(".gif", ignoreCase = true) ||
                attachment.path.endsWith(".gif", ignoreCase = true)) -> "GIF"
        attachment.kind == ResourceKind.File &&
            (attachment.displayName.endsWith(".md", ignoreCase = true) ||
                attachment.displayName.endsWith(".markdown", ignoreCase = true)) -> "Markdown"
        else -> attachment.kind.label
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MochiChip(
            label = "$prefix · ${attachment.displayName}",
            selected = false,
            onClick = {},
            leadingIcon = {
                MochiLucideIcon(icon, size = 16.dp)
            },
        )
    }
}
