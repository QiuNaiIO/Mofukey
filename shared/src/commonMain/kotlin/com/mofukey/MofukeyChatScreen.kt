package com.mofukey

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiBarIconButton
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
import ui.feice.mochi.basic.MochiReactionBar
import ui.feice.mochi.basic.MochiReactionItem
import ui.feice.mochi.basic.MochiRemovableChip
import ui.feice.mochi.basic.MochiToolbarScaffold
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.basic.Text
import ui.feice.mochi.effect.scroll.mochiScrollIndicator
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.list.withMochiItemAnimation
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.navigation.MochiTitleBar
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.emphasized
import ui.feice.mochi.theme.LocalContentColor

@Composable
internal fun ChatInfoScreen(
    userId: String,
    state: MofukeyAppState,
    onOpenProfile: (String) -> Unit,
    onOpenTheme: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val user = SampleUsers.firstOrNull { it.id == userId }
    if (user == null) {
        MochiLazyCompactTitleScaffold(
            title = "聊天信息",
            navigationIcon = { MochiBackButton() },
        ) {
            item {
                Text(
                    text = "找不到这个聊天对象。",
                    modifier = Modifier.padding(24.dp),
                )
            }
        }
        return
    }

    val muted = user.id in state.social.memory.mutedChats
    val pinned = user.id in state.social.memory.pinnedChats
    val messages = state.social.chatMessages(user.id)
    val mediaCount = messages.sumOf { message ->
        message.attachments.count { it.kind == ResourceKind.Image || it.kind == ResourceKind.Video }
    }

    MochiLazyCompactTitleScaffold(
        title = "聊天信息",
        navigationIcon = { MochiBackButton() },
        contentSpacing = 16.dp,
    ) {
        item {
            MochiListSection {
                MochiListRow(
                    title = user.name,
                    subtitle = "@${user.handle}",
                    leading = { SocialAvatar(user = user, size = 52.dp) },
                    chevron = true,
                    onClick = { onOpenProfile(user.id) },
                )
            }
        }
        item {
            MochiListSection(header = "聊天设置") {
                MochiListRow(
                    title = "免打扰",
                    subtitle = if (muted) "已开启" else "关闭",
                    leading = { MochiLucideIcon("bell-off") },
                    trailing = {
                        MochiSwitch(
                            checked = muted,
                            onCheckedChange = {
                                val next = state.social.toggleConversationMuted(user.id)
                                onMessage(if (next) "已开启免打扰" else "已关闭免打扰")
                            },
                        )
                    },
                )
                MochiListRow(
                    title = "置顶聊天",
                    subtitle = if (pinned) "已置顶" else "未置顶",
                    leading = { MochiLucideIcon("pin") },
                    trailing = {
                        MochiSwitch(
                            checked = pinned,
                            onCheckedChange = {
                                val next = state.social.toggleConversationPinned(user.id)
                                onMessage(if (next) "已置顶会话" else "已取消置顶")
                            },
                        )
                    },
                )
            }
        }
        item {
            MochiListSection(header = "聊天内容") {
                MochiListRow(
                    title = "消息",
                    subtitle = "共 ${messages.size} 条",
                    leading = { MochiLucideIcon("message-circle") },
                )
                MochiListRow(
                    title = "图片与视频",
                    subtitle = if (mediaCount == 0) "暂无图片或视频" else "$mediaCount 项",
                    leading = { MochiLucideIcon("images") },
                )
            }
        }
        item {
            MochiListSection(
                header = "聊天外观",
                footer = "聊天背景和气泡由当前组件库主题统一提供。",
            ) {
                MochiListRow(
                    title = "聊天背景与气泡",
                    subtitle = "跟随当前组件库主题",
                    leading = { MochiLucideIcon("palette") },
                    chevron = true,
                    onClick = onOpenTheme,
                )
            }
        }
    }
}

@Composable
internal fun ChatDetailScreen(
    userId: String,
    state: MofukeyAppState,
    onOpenInfo: () -> Unit,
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
    val listState = rememberLazyListState()
    val attachmentSequence = remember { intArrayOf(0) }
    val clipboard = LocalClipboardManager.current
    val swipeThreshold = with(LocalDensity.current) { 72.dp.toPx() }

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
        background = MochiTheme.colorScheme.surfaceContainer,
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
                .background(MochiTheme.colorScheme.surfaceContainer),
        ) {
            MochiTitleBar(
                title = user.name,
                navigationIcon = { MochiBackButton() },
                background = MochiTheme.colorScheme.surfaceContainer,
                actions = {
                    MochiBarIconButton(
                        onClick = onOpenInfo,
                        navId = "chat.info",
                        contentKey = "info",
                    ) {
                        MochiLucideIcon("info", size = 22.dp, contentDescription = "聊天信息")
                    }
                },
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .mochiScrollIndicator(listState)
                    .pointerInput(userId, onOpenInfo) {
                        var dragged = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { dragged = 0f },
                            onHorizontalDrag = { change, amount ->
                                dragged += amount
                                change.consume()
                            },
                            onDragEnd = {
                                if (dragged <= -swipeThreshold) onOpenInfo()
                                dragged = 0f
                            },
                            onDragCancel = { dragged = 0f },
                        )
                    },
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 12.dp,
                    end = 16.dp,
                    bottom = 124.dp,
                ),
                verticalArrangement = Arrangement.Top,
            ) {
                with(withMochiItemAnimation()) {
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
                        status = if (message.id == messages.lastOrNull { it.outgoing }?.id) "已读" else null,
                        onReply = { replyingTo = message },
                        onCopy = {
                            clipboard.setText(AnnotatedString(chatMessageCopyText(message)))
                            onMessage("已复制消息")
                        },
                        onReaction = { reaction ->
                            state.social.setMessageReaction(user.id, message.id, reaction)
                        },
                    )
                    }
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
    status: String?,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onReaction: (Int) -> Unit,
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
    val cs = MochiTheme.colorScheme
    val reactions = remember(cs) {
        persistentListOf(
            MochiReactionItem(
                id = "heart",
                contentDescription = "爱心",
            ) { selected ->
                MochiLucideIcon(
                    "heart",
                    style = if (selected) MochiIconStyle.Filled else MochiIconStyle.Outline,
                    tint = if (selected) cs.error else LocalContentColor.current,
                    size = 20.dp,
                )
            },
            MochiReactionItem(
                id = "like",
                contentDescription = "赞同",
            ) { selected ->
                MochiLucideIcon(
                    "thumbs-up",
                    style = if (selected) MochiIconStyle.Filled else MochiIconStyle.Outline,
                    tint = if (selected) cs.primary else LocalContentColor.current,
                    size = 20.dp,
                )
            },
            MochiReactionItem(
                id = "smile",
                contentDescription = "微笑",
            ) { selected ->
                MochiLucideIcon(
                    "face-slightly-smiling",
                    style = if (selected) MochiIconStyle.Filled else MochiIconStyle.Outline,
                    tint = if (selected) cs.tertiary else LocalContentColor.current,
                    size = 20.dp,
                )
            },
            MochiReactionItem(
                id = "flame",
                contentDescription = "强调",
            ) { selected ->
                MochiLucideIcon(
                    "flame",
                    style = if (selected) MochiIconStyle.Filled else MochiIconStyle.Outline,
                    tint = if (selected) cs.secondary else LocalContentColor.current,
                    size = 20.dp,
                )
            },
        )
    }
    MochiMessageRow(
        outgoing = message.outgoing,
        position = position,
        status = status,
    ) {
        MochiContextMenu(
            items = items,
            shape = MochiMessageBubbleDefaults.shape(message.outgoing, position),
            cornerRadius = 20.dp,
            accessory = { close ->
                MochiReactionBar(
                    items = reactions,
                    selectedIndex = message.reactionIndex,
                    onSelect = { index ->
                        onReaction(index)
                        close()
                    },
                )
            },
        ) {
            MochiMessageBubble(
                outgoing = message.outgoing,
                position = position,
            ) {
                ChatBubbleContent(message, user.name)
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
private fun ChatBubbleContent(message: ChatMessage, senderName: String) {
    val contentColor = LocalContentColor.current
    val subFg = contentColor.copy(alpha = 0.72f)
    val quoteShape = remember { MochiRoundedRectangle(10.dp) }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (!message.outgoing) {
            Text(
                text = senderName,
                style = MochiTheme.textStyles.labelSmall.emphasized(),
                color = MochiTheme.colorScheme.primary,
                maxLines = 1,
            )
        }
        if (!message.replyToText.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .height(IntrinsicSize.Min)
                    .background(
                        if (message.outgoing) contentColor.copy(alpha = 0.12f) else MochiDefaults.fill(),
                        quoteShape,
                    )
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Spacer(
                    Modifier
                        .width(2.5.dp)
                        .fillMaxHeight()
                        .background(contentColor, MochiCapsule),
                )
                Column {
                    Text(
                        text = message.replyToSender.orEmpty(),
                        style = MochiTheme.textStyles.labelSmall.emphasized(),
                        color = contentColor,
                        maxLines = 1,
                    )
                    Text(
                        text = message.replyToText.orEmpty(),
                        style = MochiTheme.textStyles.labelSmall,
                        color = subFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        message.attachments.forEach { attachment ->
            ChatAttachmentView(attachment)
        }
        if (message.text.isNotBlank()) {
            Text(
                text = message.text,
                style = MochiTheme.textStyles.body,
                color = contentColor,
            )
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
