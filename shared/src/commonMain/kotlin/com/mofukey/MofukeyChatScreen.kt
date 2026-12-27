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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiChipGroup
import ui.feice.mochi.basic.MochiComposerBar
import ui.feice.mochi.basic.MochiComposerIconButton
import ui.feice.mochi.basic.MochiComposerReplyBanner
import ui.feice.mochi.basic.MochiContextMenu
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.basic.MochiMessageBubble
import ui.feice.mochi.basic.MochiMessageBubbleDefaults
import ui.feice.mochi.basic.MochiMessagePosition
import ui.feice.mochi.basic.MochiMessageRow
import ui.feice.mochi.basic.MochiRemovableChip
import ui.feice.mochi.basic.MochiToolbarScaffold
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiTitleBar
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.LocalContentColor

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
    var replyingTo by remember { mutableStateOf<ChatMessage?>(null) }
    var recording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    val draftAttachments = remember { mutableStateListOf<ChatAttachment>() }
    val resourcePicker = LocalPlatformResourcePicker.current
    val voiceRecorder = LocalPlatformVoiceRecorder.current
    val messages = state.social.chatMessages(user.id)
    val myAvatar = rememberProfileImage(state.profile.avatarPath)
    val myName = state.profile.profile.displayName
    val listState = rememberLazyListState()
    val attachmentSequence = remember { intArrayOf(0) }
    val clipboard = LocalClipboardManager.current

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

    fun sendDraft() {
        if (draft.isBlank() && draftAttachments.isEmpty()) return
        state.social.sendChatMessage(
            userId = user.id,
            text = draft,
            attachments = draftAttachments.toList(),
            replyToSender = replyingTo?.let { if (it.outgoing) "我" else user.name },
            replyToText = replyingTo?.let(::chatMessagePreview),
        )
        draft = ""
        draftAttachments.clear()
        replyingTo = null
    }

    fun startVoiceMessage() {
        if (!voiceRecorder.isAvailable) {
            pick(ResourceKind.Voice)
            return
        }
        if (recording) {
            voiceRecorder.stop { result ->
                recording = false
                addAttachment(result)
                if (result is ResourcePickResult.Picked) {
                    sendDraft()
                }
            }
        } else {
            voiceRecorder.start { started ->
                recording = started
                if (started) {
                    trayExpanded = false
                } else {
                    onMessage("需要麦克风权限才能录音")
                }
            }
        }
    }

    LaunchedEffect(recording) {
        if (recording) {
            recordingSeconds = 0
            while (true) {
                delay(1000)
                recordingSeconds += 1
            }
        }
    }

    DisposableEffect(voiceRecorder) {
        onDispose { voiceRecorder.cancel() }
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
                onSend = ::sendDraft,
                modifier = Modifier.align(Alignment.BottomCenter),
                placeholder = if (recording) {
                    val minutes = (recordingSeconds / 60).toString().padStart(2, '0')
                    val seconds = (recordingSeconds % 60).toString().padStart(2, '0')
                    "正在录音 $minutes:$seconds"
                } else {
                    "回复 ${user.name}…"
                },
                canSend = !recording && (draft.isNotBlank() || draftAttachments.isNotEmpty()),
                replyBanner = replyingTo?.let { message ->
                    {
                        MochiComposerReplyBanner(
                            sender = if (message.outgoing) "我" else user.name,
                            previewText = chatMessagePreview(message),
                            onDismiss = { replyingTo = null },
                        )
                    }
                },
                secondaryAction = {
                    MochiComposerIconButton(onClick = ::startVoiceMessage) {
                        MochiLucideIcon(
                            if (recording) "square" else "mic",
                            contentDescription = if (recording) "停止录音" else "开始录音",
                        )
                    }
                },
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
                            label = "录音",
                            onClick = ::startVoiceMessage,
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
                verticalArrangement = Arrangement.Top,
            ) {
                items(messages.size, key = { messages[it].id }) { index ->
                    val message = messages[index]
                    val position = MochiMessagePosition.of(
                        joinsPrevious = index > 0 && messages[index - 1].outgoing == message.outgoing,
                        joinsNext = index < messages.lastIndex &&
                            messages[index + 1].outgoing == message.outgoing,
                    )
                    ChatMessageWithMenu(
                        message = message,
                        position = position,
                        user = user,
                        myAvatar = myAvatar,
                        myName = myName,
                        onReply = { replyingTo = message },
                        onCopy = {
                            clipboard.setText(AnnotatedString(chatMessageCopyText(message)))
                            onMessage("已复制消息")
                        },
                    )
                }
            }
        }
    }
}

private fun chatMessagePreview(message: ChatMessage): String {
    if (message.text.isNotBlank()) return message.text.replace("\n", " ")
    return message.attachments
        .joinToString(" · ") { "${it.kind.label}：${it.displayName}" }
        .ifBlank { "消息" }
}

private fun chatMessageCopyText(message: ChatMessage): String = buildString {
    if (message.text.isNotBlank()) append(message.text)
    if (message.attachments.isNotEmpty()) {
        if (isNotEmpty()) append('\n')
        append(message.attachments.joinToString("\n") { "${it.kind.label}：${it.displayName}" })
    }
}

@Composable
private fun ChatMessageWithMenu(
    message: ChatMessage,
    position: MochiMessagePosition,
    user: SocialUser,
    myAvatar: ImageBitmap?,
    myName: String,
    onReply: () -> Unit,
    onCopy: () -> Unit,
) {
    val items = persistentListOf(
        MochiItem(
            label = "回复",
            icon = { tint -> MochiLucideIcon("reply", tint = tint) },
            onClick = onReply,
        ),
        MochiItem(
            label = "复制",
            icon = { tint -> MochiLucideIcon("copy", tint = tint) },
            onClick = onCopy,
        ),
    )
    val status = buildString {
        append(message.timeLabel)
        if (message.outgoing) append(" · 已读")
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!message.outgoing) {
            SocialAvatar(user = user, size = 34.dp)
            Spacer(Modifier.width(6.dp))
        }
        MochiMessageRow(
            outgoing = message.outgoing,
            modifier = Modifier.weight(1f),
            position = position,
            status = status,
        ) {
            MochiContextMenu(
                items = items,
                shape = MochiMessageBubbleDefaults.shape(message.outgoing, position),
                previewCornerRadius = 22.dp,
                preview = {
                    MochiMessageBubble(
                        outgoing = message.outgoing,
                        position = position,
                    ) {
                        ChatBubbleContent(message)
                    }
                },
            ) {
                MochiMessageBubble(
                    outgoing = message.outgoing,
                    position = position,
                ) {
                    ChatBubbleContent(message)
                }
            }
        }
        if (message.outgoing) {
            Spacer(Modifier.width(6.dp))
            MofukeyAvatar(
                size = 34.dp,
                image = myAvatar,
                imageKey = if (myAvatar == null) "user_avatar" else null,
                initial = myName,
                contentDescription = "我的头像",
            )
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
private fun ChatBubbleContent(message: ChatMessage) {
    val contentColor = LocalContentColor.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!message.replyToText.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MochiRoundedRectangle(10.dp))
                    .background(contentColor.copy(alpha = 0.10f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "回复 ${message.replyToSender.orEmpty()}",
                    style = MochiTheme.textStyles.labelSmall,
                    color = contentColor.copy(alpha = 0.76f),
                )
                Text(
                    text = message.replyToText,
                    style = MochiTheme.textStyles.footnote,
                    color = contentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (message.text.isNotBlank()) {
            Text(
                text = message.text,
                style = MochiTheme.textStyles.body,
                color = contentColor,
            )
        }
        message.attachments.forEach { attachment ->
            ChatAttachmentView(attachment)
        }
    }
}

@Composable
private fun ChatAttachmentView(attachment: ChatAttachment) {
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
            )
        }
    }
}

@Composable
private fun ResourceAttachmentLabel(icon: String, label: String) {
    val contentColor = LocalContentColor.current
    Row(
        modifier = Modifier
            .clip(MochiRoundedRectangle(12.dp))
            .background(contentColor.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MochiLucideIcon(
            icon,
            size = 20.dp,
            tint = contentColor,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MochiTheme.textStyles.footnote,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
