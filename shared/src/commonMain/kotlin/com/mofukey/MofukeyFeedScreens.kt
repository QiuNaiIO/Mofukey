package com.mofukey

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiBarButton
import ui.feice.mochi.basic.MochiBarGroup
import ui.feice.mochi.basic.MochiBarGroupItem
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonDefaults
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiCarousel
import ui.feice.mochi.basic.MochiChip
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.basic.MochiFloatingActionButton
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiSearchBar
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSegmentedDefaults
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.basic.Text
import ui.feice.mochi.effect.content.MochiRoomAxis
import ui.feice.mochi.effect.content.MochiRoomVisibility
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.navigation.LocalMochiBottomBarInset as TabBarInset
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.navigation.MochiTabScaffoldDefaults
import ui.feice.mochi.navigation.MochiTitleBar
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

@Composable
internal fun HomeScreen(
    state: MofukeyAppState,
    onCreatePost: () -> Unit,
    onOpenMessages: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val profile = state.profile.profile
    val avatarPath = state.profile.avatarPath
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val visiblePosts = state.social.allPosts(profile, avatarPath)
        .filter { post ->
            query.isBlank() ||
                post.text.contains(query, ignoreCase = true) ||
                post.user.name.contains(query, ignoreCase = true) ||
                post.user.title.orEmpty().contains(query, ignoreCase = true)
        }

    Box(Modifier.fillMaxSize()) {
        RootPage(
            title = "主页",
            contentSpacing = 14.dp,
            actions = {
                if (searchOpen) {
                    MochiRoomVisibility(visible = true, axis = MochiRoomAxis.Horizontal) {
                        MochiSearchBar(
                            query = query,
                            onQueryChange = { query = it },
                            modifier = Modifier.width(216.dp),
                            placeholder = "搜索动态、话题和用户",
                            height = MochiButtonDefaults.BarItemSize,
                            onCancel = {
                                searchOpen = false
                                query = ""
                            },
                        )
                    }
                } else {
                    MochiBarGroup {
                        MochiBarGroupItem(
                            onClick = { searchOpen = true },
                            navId = "home.search",
                            contentKey = "search",
                        ) {
                            MochiLucideIcon("search", size = 22.dp, contentDescription = "搜索")
                        }
                        MochiBarGroupItem(
                            onClick = onOpenMessages,
                            navId = "home.notifications",
                            contentKey = "bell",
                        ) {
                            MochiLucideIcon("bell", size = 22.dp, contentDescription = "动态提醒")
                        }
                    }
                }
            },
        ) {
            item {
                BannerCarousel()
            }

            if (visiblePosts.isEmpty()) {
                item {
                    MochiEmptyState(
                        title = "没有找到相关动态",
                        message = "换一个关键词再试试。",
                    )
                }
            } else {
                items(visiblePosts.size, key = { visiblePosts[it].id }) { index ->
                    PostCard(
                        post = visiblePosts[index],
                        socialState = state.social,
                        profileState = state.profile,
                        onMessage = onMessage,
                    )
                }
            }
        }

        val tabInset = TabBarInset.current
        MochiFloatingActionButton(
            onClick = onCreatePost,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = tabInset + 10.dp),
        ) {
            MochiLucideIcon(
                "plus",
                size = MochiButtonDefaults.IconGlyphFloating,
                contentDescription = "发布动态",
            )
        }
    }
}

@Composable
private fun BannerCarousel() {
    MochiCarousel(
        pageCount = Banners.size,
        height = 176.dp,
        modifier = Modifier.fillMaxWidth(),
        peek = 20.dp,
        spacing = 10.dp,
        cornerRadius = 24.dp,
    ) { page ->
        val banner = Banners[page]
        Box(Modifier.fillMaxSize()) {
            MofukeyImage(
                key = banner.imageKey,
                contentDescription = banner.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.18f),
                                Color.Black.copy(alpha = 0.72f),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = banner.kicker,
                    style = MochiTheme.textStyles.labelSmall,
                    color = Color.White.copy(alpha = 0.82f),
                )
                Text(
                    text = banner.title,
                    style = MochiTheme.textStyles.headlineSmall.prominent(),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun PostCard(
    post: FeedPost,
    socialState: MofukeySocialState,
    profileState: MofukeyProfileState,
    onMessage: (String) -> Unit,
) {
    var liked by rememberSaveable(post.id) { mutableStateOf(false) }
    var likeCount by rememberSaveable(post.id) { mutableIntStateOf(post.likes) }
    var commentsOpen by rememberSaveable(post.id) { mutableStateOf(false) }
    var commentDraft by rememberSaveable(post.id) { mutableStateOf("") }
    val followed = post.user.id in socialState.followedUsers
    val subscribed = post.user.id in socialState.subscribedUsers
    val localComments = socialState.commentsFor(post.id)
    val totalComments = post.comments + localComments.size
    val clipboard = LocalClipboardManager.current

    MochiListCard(
        showDividers = false,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MochiListDefaults.RowPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SocialAvatar(user = post.user, size = 46.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.user.name,
                            style = MochiTheme.textStyles.navTitle.prominent(),
                            color = MochiTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(Modifier.width(4.dp))
                        UserNameBadge(post.user)
                        if (post.user.membership != MemberTier.Free) {
                            Spacer(Modifier.width(6.dp))
                            MembershipBadge(post.user.membership)
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = post.time,
                            style = MochiTheme.textStyles.footnote,
                            color = MochiTheme.colorScheme.onSurfaceVariant,
                        )
                        post.user.title?.let { TitleBadge(it) }
                    }
                }
            }

            if (post.user.id != "me") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MochiChip(
                        label = if (followed) "已关注" else "关注",
                        selected = followed,
                        showCheck = followed,
                        onClick = {
                            val now = socialState.toggleFollow(post.user.id)
                            onMessage(if (now) "已关注 ${post.user.name}" else "已取消关注 ${post.user.name}")
                        },
                    )
                    if (followed) {
                        MochiChip(
                            label = if (subscribed) "已追更" else "追更",
                            selected = subscribed,
                            showCheck = subscribed,
                            onClick = {
                                val now = socialState.toggleSubscribe(post.user)
                                onMessage(
                                    if (now) "已追更 ${post.user.name}，更新会出现在「消息 → 动态」" else "已取消追更 ${post.user.name}",
                                )
                            },
                        )
                    }
                }
            }

            MarkdownText(text = post.text, modifier = Modifier.fillMaxWidth())

            when {
                post.videoKey != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MochiRoundedRectangle(20.dp)),
                    ) {
                        MofukeyImage(
                            key = post.videoKey,
                            contentDescription = "视频封面",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.48f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            MochiLucideIcon(
                                "play",
                                size = 24.dp,
                                style = MochiIconStyle.Filled,
                                tint = Color.White,
                                contentDescription = "播放",
                            )
                        }
                        post.videoDuration?.let { duration ->
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                                    .clip(MochiRoundedRectangle(8.dp))
                                    .background(Color.Black.copy(alpha = 0.62f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = duration,
                                    style = MochiTheme.textStyles.labelSmall,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }

                post.imageKey != null -> {
                    MofukeyImage(
                        key = post.imageKey,
                        contentDescription = "动态图片",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(MochiRoundedRectangle(20.dp)),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PostAction(
                    icon = "heart",
                    count = likeCount,
                    tint = if (liked) MochiTheme.colorScheme.error else MochiTheme.colorScheme.onSurfaceVariant,
                    active = liked,
                    onClick = {
                        liked = !liked
                        likeCount += if (liked) 1 else -1
                    },
                )
                PostAction(
                    icon = "message-circle",
                    count = totalComments,
                    tint = MochiTheme.colorScheme.onSurfaceVariant,
                    onClick = { commentsOpen = true },
                )
                PostAction(
                    icon = "repeat-2",
                    count = post.shares,
                    tint = MochiTheme.colorScheme.onSurfaceVariant,
                    onClick = {
                        clipboard.setText(
                            AnnotatedString("${post.user.name} 的动态：\n${post.text}\n\n来自 Mofukey"),
                        )
                        onMessage("动态内容已复制，可以直接粘贴分享")
                    },
                )
            }
        }
    }

    MochiDialog(
        visible = commentsOpen,
        onDismissRequest = { commentsOpen = false },
        title = "评论",
        actions = persistentListOf(
            MochiDialogAction("关闭", MochiDialogActionRole.Cancel),
            MochiDialogAction(
                "发表评论",
                MochiDialogActionRole.Primary,
                enabled = commentDraft.isNotBlank(),
            ) {
                socialState.addComment(
                    postId = post.id,
                    authorName = profileState.profile.displayName,
                    text = commentDraft,
                )
                commentDraft = ""
                onMessage("评论已发布")
            },
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (localComments.isEmpty()) {
                Text(
                    text = "还没有本地评论。",
                    style = MochiTheme.textStyles.body,
                    color = MochiTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                localComments.forEach { comment ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = comment.authorName,
                            style = MochiTheme.textStyles.navTitle.prominent(),
                            color = MochiTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = comment.text,
                            style = MochiTheme.textStyles.body,
                            color = MochiTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            MochiTextField(
                value = commentDraft,
                onValueChange = { if (it.length <= 200) commentDraft = it },
                placeholder = "写下你的评论…",
                maxLength = 200,
                singleLine = false,
                maxLines = 3,
            )
        }
    }
}

@Composable
private fun PostAction(
    icon: String,
    count: Int,
    tint: Color,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MochiButtonDefaults.colors(MochiButtonStyle.Text).copy(
        content = tint,
        disabledContent = tint.copy(alpha = 0.38f),
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        MochiIconButton(
            onClick = onClick,
            style = MochiButtonStyle.Text,
            colors = colors,
            size = MochiButtonDefaults.IconSizeSmall,
        ) {
            MochiLucideIcon(
                name = icon,
                style = if (active) MochiIconStyle.Filled else MochiIconStyle.Outline,
                tint = tint,
                size = 20.dp,
            )
        }
        Text(
            text = count.toString(),
            style = MochiTheme.textStyles.footnote,
            color = tint,
        )
    }
}

@Composable
internal fun CirclesScreen(
    state: MofukeyAppState,
    onOpenBoard: (String) -> Unit,
    onMessage: (String) -> Unit,
) {
    RootPage(title = "圈子", contentSpacing = 16.dp) {
        items(Boards.size, key = { Boards[it].id }) { index ->
            val board = Boards[index]
            val joined = board.id in state.social.joinedBoards
            BoardCard(
                board = board,
                joined = joined,
                onJoin = {
                    val nowJoined = state.social.toggleJoined(board.id)
                    onMessage(if (nowJoined) "已加入「${board.name}」" else "已退出「${board.name}」")
                },
                onOpen = { onOpenBoard(board.id) },
            )
        }
    }
}

@Composable
private fun BoardCard(
    board: BoardInfo,
    joined: Boolean,
    onJoin: () -> Unit,
    onOpen: () -> Unit,
) {
    MochiListCard(
        showDividers = false,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp),
            ) {
                MofukeyImage(
                    key = board.imageKey,
                    contentDescription = board.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.64f),
                                ),
                            ),
                        ),
                )
                Text(
                    text = board.name,
                    style = MochiTheme.textStyles.headlineSmall.prominent(),
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MochiListDefaults.RowPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = board.description,
                    style = MochiTheme.textStyles.subhead,
                    color = MochiTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${board.members} 成员  ${board.posts} 动态",
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    MochiChip(
                        label = if (joined) "已加入" else "加入",
                        selected = joined,
                        showCheck = joined,
                        onClick = onJoin,
                    )
                    Spacer(Modifier.width(6.dp))
                    MochiChip(
                        label = "浏览",
                        selected = false,
                        onClick = onOpen,
                    )
                }
            }
        }
    }
}

@Composable
internal fun BoardDetailScreen(
    boardId: String,
    state: MofukeyAppState,
    onOpenComposer: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val board = Boards.firstOrNull { it.id == boardId }
    if (board == null) {
        MochiLazyCompactTitleScaffold(
            title = "板块不存在",
            navigationIcon = { MochiBackButton() },
        ) {
            item {
                MochiEmptyState(
                    title = "找不到这个板块",
                    message = "返回圈子重新选择。",
                )
            }
        }
        return
    }

    val joined = board.id in state.social.joinedBoards
    val posts = state.social.postsForBoard(board.id, state.profile.profile, state.profile.avatarPath)

    MochiLazyCompactTitleScaffold(
        title = board.name,
        navigationIcon = { MochiBackButton() },
        actions = {
            MochiBarButton(
                text = if (joined) "已加入" else "加入",
                onClick = {
                    val nowJoined = state.social.toggleJoined(board.id)
                    onMessage(if (nowJoined) "已加入「${board.name}」" else "已退出「${board.name}」")
                },
                navId = "board.join",
            )
        },
        contentSpacing = 14.dp,
    ) {
        item {
            MochiListSection {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MochiListDefaults.RowPadding),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = board.description,
                        style = MochiTheme.textStyles.body,
                        color = MochiTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${board.members} 成员  ${board.posts} 动态",
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (posts.isEmpty()) {
            item {
                MochiEmptyState(
                    title = "这里还没有动态",
                    message = "发布第一条动态吧。",
                    action = {
                        MochiButton(onClick = onOpenComposer) {
                            Text("发布动态")
                        }
                    },
                )
            }
        } else {
            items(posts.size, key = { posts[it].id }) { index ->
                PostCard(
                    post = posts[index],
                    socialState = state.social,
                    profileState = state.profile,
                    onMessage = onMessage,
                )
            }
        }
    }
}

private enum class InteractionKind(val title: String, val lines: List<String>) {
    Mentions(
        title = "提到我的",
        lines = listOf(
            "林知夏在评论中提到了你",
            "周予安在动态中 @ 了你",
        ),
    ),
    Comments(
        title = "评论",
        lines = listOf(
            "林知夏评论了你的动态：这个角度真好看",
            "Mochi 编辑部回复了你的评论",
        ),
    ),
    Likes(
        title = "赞",
        lines = listOf(
            "林知夏赞了你的动态",
            "周予安赞了你的评论",
            "Mochi 编辑部赞了你的动态",
        ),
    ),
}

@Composable
internal fun MessagesScreen(
    state: MofukeyAppState,
    onMessage: (String) -> Unit,
    onOpenChat: (String) -> Unit,
) {
    var segment by rememberSaveable { mutableIntStateOf(0) }
    var chatQuery by rememberSaveable { mutableStateOf("") }
    var interaction by remember { mutableStateOf<InteractionKind?>(null) }
    val notices = state.social.notices()
    val conversations = Conversations.filter { conversation ->
        chatQuery.isBlank() ||
            conversation.user.name.contains(chatQuery, ignoreCase = true) ||
            conversation.preview.contains(chatQuery, ignoreCase = true) ||
            conversation.user.title.orEmpty().contains(chatQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MochiDefaults.groupedBackground()),
    ) {
        MochiTitleBar(
            title = "",
            navigationIcon = { RootTitle("消息") },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MochiSegmentedControl(
                selectedIndex = segment,
                onSelect = { segment = it },
                items = persistentListOf("动态", "消息"),
                modifier = Modifier.fillMaxWidth(),
                behavior = MochiSegmentedDefaults.behavior(height = 34.dp),
            )
            if (segment == 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InteractionKind.entries.forEach { kind ->
                        MochiChip(
                            label = when (kind) {
                                InteractionKind.Mentions -> "@我的"
                                InteractionKind.Comments -> "评论"
                                InteractionKind.Likes -> "赞"
                            },
                            selected = interaction == kind,
                            onClick = { interaction = kind },
                        )
                    }
                }
                MochiSearchBar(
                    query = chatQuery,
                    onQueryChange = { chatQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "搜索聊天的人或消息",
                    height = 40.dp,
                    onCancel = { chatQuery = "" },
                )
            }
        }

        val bottomPadding = MochiTabScaffoldDefaults.contentBottomPadding()
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 10.dp,
                end = 16.dp,
                bottom = bottomPadding,
            ),
        ) {
            if (segment == 0) {
                item {
                if (notices.isEmpty()) {
                    MochiEmptyState(
                        title = "还没有追更动态",
                        message = "关注创作者并点「追更」后，更新会出现在这里。",
                    )
                } else {
                    MochiListSection {
                        notices.forEach { notice ->
                            val author = notice.authorId?.let { id -> SampleUsers.firstOrNull { it.id == id } }
                            MochiListRow(
                                title = notice.title,
                                subtitle = notice.summary,
                                value = notice.timeLabel,
                                leading = {
                                    if (author != null) {
                                        SocialAvatar(user = author, size = 42.dp)
                                    } else {
                                        MochiLucideIcon(
                                            "bell",
                                            size = 22.dp,
                                            tint = MochiTheme.colorScheme.primary,
                                        )
                                    }
                                },
                                onClick = { onMessage("已查看「${notice.title}」") },
                            )
                        }
                    }
                }
                }
            } else {
                item {
                if (conversations.isEmpty()) {
                    MochiEmptyState(
                        title = "没有找到聊天",
                        message = "换个人名或关键词试试。",
                    )
                } else {
                    MochiListSection {
                        conversations.forEach { conversation ->
                            MochiListRow(
                                title = conversation.user.name,
                                subtitle = conversation.preview,
                                leading = { SocialAvatar(user = conversation.user, size = 46.dp) },
                                titleTrailing = {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        UserNameBadge(conversation.user)
                                        if (conversation.user.membership != MemberTier.Free) {
                                            MembershipBadge(conversation.user.membership)
                                        }
                                    }
                                },
                                trailing = {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = conversation.time,
                                            style = MochiTheme.textStyles.footnote,
                                            color = MochiTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (conversation.unread > 0) {
                                            Spacer(Modifier.height(4.dp))
                                            ui.feice.mochi.basic.MochiBadge(conversation.unread.toString())
                                        }
                                    }
                                },
                                onClick = { onOpenChat(conversation.user.id) },
                            )
                        }
                    }
                }
                }
            }
        }
    }

    val activeInteraction = interaction
    MochiDialog(
        visible = activeInteraction != null,
        onDismissRequest = { interaction = null },
        title = activeInteraction?.title ?: "",
        actions = persistentListOf(
            MochiDialogAction("关闭", MochiDialogActionRole.Cancel),
        ),
    ) {
        activeInteraction?.lines?.forEach { line ->
            Text(
                text = "•  $line",
                style = MochiTheme.textStyles.body,
                color = MochiTheme.colorScheme.onSurface,
            )
        }
    }
}
