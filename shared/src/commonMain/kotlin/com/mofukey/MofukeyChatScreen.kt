package com.mofukey

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiChipGroup
import ui.feice.mochi.basic.MochiComposerBar
import ui.feice.mochi.basic.MochiRemovableChip
import ui.feice.mochi.basic.MochiToolbarScaffold
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiTitleBar
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme

@Composable
internal fun ChatDetailScreen(
    userId: String,
    state: MofukeyAppState,
    onMessage: (String) -> Unit,
) {
    val user = SampleUsers.firstOrNull { it.id == userId }
    if (user == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MochiDefaults.groupedBackground()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MochiTitleBar(
                title = "聊天",
                navigationIcon = { MochiBackButton() },
            )
            Text(
                text = "找不到这个聊天对象。",
                modifier = Modifier.padding(24.dp),
            )
        }
        return
    }

    var draft by rememberSaveable { mutableStateOf("") }
    var trayExpanded by rememberSaveable { mutableStateOf(false) }
    val draftAttachments = remember { mutableStateListOf<ChatAttachment>() }
    val resourcePicker = LocalPlatformResourcePicker.current
    val messages = state.social.chatMessages(user.id)
    val listState = rememberLazyListState()
    val attachmentSequence = remember { intArrayOf(0) }

    fun addAttachment(result: ResourcePickResult) {
        when (result) {
            is ResourcePickResult.Picked -> {
                attachmentSequence[0] += 1
                draftAttachments += ChatAttachment(
                    id = "draft-${attachmentSequence[0]}",
                    kind = result.kind,
                    path = result.path,
                    displayName = result.displayName,
                )
                trayExpanded = false
            }

            ResourcePickResult.Cancelled -> Unit
            ResourcePickResult.Failed -> onMessage("资源读取失败，请换一个文件")
        }
    }

    fun pick(kind: ResourceKind) {
        resourcePicker.pick(kind, ::addAttachment)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    MochiToolbarScaffold(
        modifier = Modifier.fillMaxSize(),
        toolbar = {
            MochiComposerBar(
                value = draft,
                onValueChange = { draft = it },
                onSend = {
                    state.social.sendChatMessage(
                        userId = user.id,
                        text = draft,
                        attachments = draftAttachments.toList(),
                    )
                    draft = ""
                    draftAttachments.clear()
                },
                modifier = Modifier.align(Alignment.BottomCenter),
                placeholder = "回复 ${user.name}…",
                canSend = draft.isNotBlank() || draftAttachments.isNotEmpty(),
                trayExpanded = trayExpanded,
                onTrayExpandedChange = { trayExpanded = it },
                attachmentsRow = if (draftAttachments.isNotEmpty()) {
                    {
                        MochiChipGroup {
                            draftAttachments.forEach { attachment ->
                                MochiRemovableChip(
                                    label = attachment.displayName,
                                    onRemove = { draftAttachments.remove(attachment) },
                                )
                            }
                        }
                    }
                } else {
                    null
                },
                attachmentTray = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ResourceChoice(
                            icon = "image",
                            label = "图片",
                            onClick = { pick(ResourceKind.Image) },
                        )
                        ResourceChoice(
                            icon = "video",
                            label = "视频",
                            onClick = { pick(ResourceKind.Video) },
                        )
                        ResourceChoice(
                            icon = "mic",
                            label = "语音",
                            onClick = { pick(ResourceKind.Voice) },
                        )
                        ResourceChoice(
                            icon = "file",
                            label = "文件",
                            onClick = { pick(ResourceKind.File) },
                        )
                    }
                },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MochiDefaults.groupedBackground()),
        ) {
            MochiTitleBar(
                title = user.name,
                navigationIcon = { MochiBackButton() },
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 12.dp,
                    end = 16.dp,
                    bottom = 124.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(messages.size, key = { messages[it].id }) { index ->
                    ChatMessageBubble(message = messages[index])
                }
            }
        }
    }
}

@Composable
private fun ResourceChoice(icon: String, label: String, onClick: () -> Unit) {
    MochiButton(
        onClick = onClick,
        style = MochiButtonStyle.Tonal,
    ) {
        MochiLucideIcon(icon, size = 18.dp)
        Spacer(Modifier.width(4.dp))
        Text(label)
    }
}

@Composable
private fun ChatMessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.outgoing) Arrangement.End else Arrangement.Start,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 292.dp),
            horizontalAlignment = if (message.outgoing) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(MochiRoundedRectangle(18.dp))
                    .background(
                        if (message.outgoing) {
                            MochiTheme.colorScheme.primary
                        } else {
                            MochiTheme.colorScheme.surfaceContainerHigh
                        },
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (message.text.isNotBlank()) {
                        Text(
                            text = message.text,
                            style = MochiTheme.textStyles.body,
                            color = if (message.outgoing) {
                                MochiTheme.colorScheme.onPrimary
                            } else {
                                MochiTheme.colorScheme.onSurface
                            },
                        )
                    }
                    message.attachments.forEach { attachment ->
                        ChatAttachmentView(attachment, outgoing = message.outgoing)
                    }
                }
            }
            Text(
                text = message.timeLabel,
                style = MochiTheme.textStyles.labelSmall,
                color = MochiTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChatAttachmentView(attachment: ChatAttachment, outgoing: Boolean) {
    when (attachment.kind) {
        ResourceKind.Image -> {
            val bitmap = rememberProfileImage(attachment.path)
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = attachment.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(190.dp)
                        .size(width = 190.dp, height = 132.dp)
                        .clip(MochiRoundedRectangle(12.dp)),
                )
            } else {
                ResourceAttachmentLabel(
                    icon = "image",
                    label = attachment.displayName,
                    outgoing = outgoing,
                )
            }
        }

        else -> {
            val icon = when (attachment.kind) {
                ResourceKind.Video -> "video"
                ResourceKind.Voice -> "mic"
                ResourceKind.File -> "file"
                ResourceKind.Image -> "image"
            }
            val prefix = when (attachment.kind) {
                ResourceKind.Video -> "视频"
                ResourceKind.Voice -> "语音"
                ResourceKind.File -> "文件"
                ResourceKind.Image -> "图片"
            }
            ResourceAttachmentLabel(
                icon = icon,
                label = "$prefix · ${attachment.displayName}",
                outgoing = outgoing,
            )
        }
    }
}

@Composable
private fun ResourceAttachmentLabel(icon: String, label: String, outgoing: Boolean) {
    Row(
        modifier = Modifier
            .clip(MochiRoundedRectangle(12.dp))
            .background(
                if (outgoing) {
                    MochiTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                } else {
                    MochiTheme.colorScheme.surfaceContainerHighest
                },
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MochiLucideIcon(
            icon,
            size = 20.dp,
            tint = if (outgoing) MochiTheme.colorScheme.onPrimary else MochiTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MochiTheme.textStyles.footnote,
            color = if (outgoing) MochiTheme.colorScheme.onPrimary else MochiTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
