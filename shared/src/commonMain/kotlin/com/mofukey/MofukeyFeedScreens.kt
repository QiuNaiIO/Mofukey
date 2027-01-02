package com.mofukey

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import ui.feice.mochi.basic.MochiBadge
import ui.feice.mochi.basic.MochiBarGroup
import ui.feice.mochi.basic.MochiBarGroupItem
import ui.feice.mochi.basic.MochiBarButton
import ui.feice.mochi.basic.MochiChip
import ui.feice.mochi.basic.MochiChipGroup
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonDefaults
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.basic.MochiComposerBar
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.basic.MochiFloatingActionButton
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiIconDropdown
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.basic.MochiSearchBar
import ui.feice.mochi.basic.MochiRemovableChip
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSegmentedDefaults
import ui.feice.mochi.basic.MochiSheet
import ui.feice.mochi.basic.MochiSheetContent
import ui.feice.mochi.basic.MochiSheetDetent
import ui.feice.mochi.basic.MochiSheetHeader
import ui.feice.mochi.basic.MochiShareContact
import ui.feice.mochi.basic.MochiSharePreview
import ui.feice.mochi.basic.MochiShareSheet
import ui.feice.mochi.basic.MochiShareTarget
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.basic.Text
import ui.feice.mochi.basic.mochiSheetBackdrop
import ui.feice.mochi.basic.rememberMochiSheetState
import ui.feice.mochi.effect.content.MochiRoomAxis
import ui.feice.mochi.effect.content.MochiRoomVisibility
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.list.MochiSwipeAction
import ui.feice.mochi.list.MochiSwipeRow
import ui.feice.mochi.navigation.LocalMochiBottomBarInset as TabBarInset
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.navigation.MochiTabScaffoldDefaults
import ui.feice.mochi.navigation.MochiTitleBar
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

@Composable
internal fun HomeScreen(
    state: MofukeyAppState,
    isActive: Boolean,
    onCreatePost: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenOfficialMessages: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenPost: (String) -> Unit,
    onOpenMedia: (String, Int) -> Unit,
    onMessage: (String) -> Unit,
) {
    val listState = rememberLazyListState()
    var scrollDirection by remember { mutableIntStateOf(0) }
    var fabVisible by remember { mutableStateOf(true) }
    LaunchedEffect(listState) {
        var previousIndex = listState.firstVisibleItemIndex
        var previousOffset = listState.firstVisibleItemScrollOffset
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            val movedDown = index > previousIndex || (index == previousIndex && offset > previousOffset)
            val movedUp = index < previousIndex || (index == previousIndex && offset < previousOffset)
            if (movedDown) scrollDirection = 1 else if (movedUp) scrollDirection = -1
            previousIndex = index
            previousOffset = offset
        }
    }
    LaunchedEffect(scrollDirection, state.settings.settings.tabCollapseOnScroll) {
        when {
            !state.settings.settings.tabCollapseOnScroll -> fabVisible = true
            scrollDirection > 0 -> fabVisible = false
            scrollDirection < 0 -> {
                delay(460)
                fabVisible = true
            }
        }
    }
    val profile = state.profile.profile
    val avatarPath = state.profile.avatarPath
    val experience = state.social.memory.experience
    val visiblePosts = state.social.allPosts(profile, avatarPath, experience)

    Box(Modifier.fillMaxSize()) {
        RootPage(
            title = "主页",
            listState = listState,
            contentSpacing = 14.dp,
            actions = {
                MochiBarGroup {
                    MochiBarGroupItem(
                        onClick = onOpenSearch,
                        navId = "home.search",
                        contentKey = "search",
                    ) {
                        MochiLucideIcon("search", size = 22.dp, contentDescription = "搜索")
                    }
                    MochiBarGroupItem(
                        onClick = onOpenOfficialMessages,
                        navId = "home.official",
                        contentKey = "offical-messages",
                    ) {
                        MochiLucideIcon("bell", size = 22.dp, contentDescription = "官方消息")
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
                        title = "这里暂时没有动态",
                        message = "发布一条动态，或者去圈子看看。",
                    )
                }
            } else {
                items(visiblePosts.size, key = { visiblePosts[it].id }) { index ->
                    PostCard(
                        post = visiblePosts[index],
                        socialState = state.social,
                        profileState = state.profile,
                        onOpenProfile = onOpenProfile,
                        onOpenPost = { onOpenPost(visiblePosts[index].id) },
                        onOpenMedia = onOpenMedia,
                        onMessage = onMessage,
                    )
                }
            }
        }

        val tabInset = TabBarInset.current
        AnimatedVisibility(
            visible = fabVisible,
            enter = fadeIn() + scaleIn(initialScale = 0.82f),
            exit = fadeOut() + scaleOut(targetScale = 0.82f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = tabInset + 32.dp)
                .zIndex(2f),
        ) {
            MochiFloatingActionButton(
                onClick = onCreatePost,
                size = 60.dp,
                colors = MochiButtonDefaults.colors(MochiButtonStyle.ProminentGlass),
            ) {
                MochiLucideIcon(
                    "plus",
                    size = 28.dp,
                    contentDescription = "发布动态",
                )
            }
        }

    }
}

@Composable
private fun SearchSectionLabel(text: String) {
    Text(
        text = text,
        style = MochiTheme.textStyles.footnote,
        color = MochiTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp),
    )
}

@Composable
private fun SearchUserRow(user: SocialUser, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MochiRoundedRectangle(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SocialAvatar(user = user, size = 40.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user.name,
                    style = MochiTheme.textStyles.navTitle.prominent(),
                    color = MochiTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                user.title?.let {
                    Spacer(Modifier.width(4.dp))
                    TitleBadge(it)
                }
                Spacer(Modifier.width(4.dp))
                UserNameBadge(user)
            }
            Text(
                text = "@${user.handle}",
                style = MochiTheme.textStyles.footnote,
                color = MochiTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SearchPostRow(post: FeedPost, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MochiRoundedRectangle(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        SocialAvatar(user = post.user, size = 34.dp)
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = post.user.name,
                style = MochiTheme.textStyles.navTitle,
                color = MochiTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = post.text.replace("\n", " "),
                style = MochiTheme.textStyles.subhead,
                color = MochiTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SearchPopup(
    visible: Boolean,
    onClose: () -> Unit,
    searchBar: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(20f),
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(120)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose,
                    ),
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(120)) + scaleIn(
                initialScale = 0.92f,
                transformOrigin = TransformOrigin(0.5f, 0f),
                animationSpec = tween(160),
            ),
            exit = fadeOut(tween(100)) + scaleOut(
                targetScale = 0.96f,
                transformOrigin = TransformOrigin(0.5f, 0f),
                animationSpec = tween(120),
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                MochiListCard(
                    showDividers = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        searchBar()
                        content()
                    }
                }
            }
        }
    }
}

@Composable
internal fun SearchScreen(
    state: MofukeyAppState,
    onOpenProfile: (String) -> Unit,
    onOpenPost: (String) -> Unit,
    onOpenBoard: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val profile = state.profile.profile
    val me = profile.toSocialUser(
        avatarPath = state.profile.avatarPath,
        handle = state.auth.currentHandle.orEmpty(),
        experience = state.social.memory.experience,
        numericId = state.auth.currentNumericId,
    )
    val users = (listOf(me) + SampleUsers).distinctBy { it.id }
    val posts = state.social.allPosts(profile, state.profile.avatarPath)
    val trimmed = query.trim()
    val userResults = if (trimmed.isBlank()) {
        users.take(5)
    } else {
        users.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.handle.contains(trimmed, ignoreCase = true) ||
                it.title.orEmpty().contains(trimmed, ignoreCase = true)
        }
    }
    val postResults = if (trimmed.isBlank()) {
        emptyList()
    } else {
        posts.filter {
            it.text.contains(trimmed, ignoreCase = true) ||
                it.user.name.contains(trimmed, ignoreCase = true)
        }
    }
    val boardResults = if (trimmed.isBlank()) {
        Boards.take(4)
    } else {
        Boards.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.description.contains(trimmed, ignoreCase = true)
        }
    }

    MochiLazyCompactTitleScaffold(
        title = "搜索",
        navigationIcon = { MochiBackButton() },
        contentSpacing = 16.dp,
    ) {
        item {
            MochiSearchBar(
                query = query,
                onQueryChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = "搜索动态、用户或圈子",
                onCancel = { query = "" },
            )
        }

        if (trimmed.isBlank()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SearchSectionLabel("热点搜索")
                    MochiChipGroup(
                        wrap = true,
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        HotSearches.forEach { term ->
                            MochiChip(
                                label = term,
                                selected = false,
                                onClick = { query = term },
                            )
                        }
                    }
                }
            }
            item {
                MochiListSection(header = "推荐圈子") {
                    boardResults.forEach { board ->
                        MochiListRow(
                            title = board.name,
                            subtitle = "${board.members} 成员",
                            leading = { MochiLucideIcon("compass") },
                            chevron = true,
                            onClick = { onOpenBoard(board.id) },
                        )
                    }
                }
            }
            item {
                MochiListSection(header = "推荐用户") {
                    userResults.forEach { user ->
                        SearchUserRow(user = user, onClick = { onOpenProfile(user.id) })
                    }
                }
            }
        } else {
            if (userResults.isEmpty() && postResults.isEmpty() && boardResults.isEmpty()) {
                item {
                    MochiEmptyState(
                        title = "没有找到相关内容",
                        message = "换一个关键词，或者试试下面的推荐搜索。",
                    )
                }
            } else {
                if (userResults.isNotEmpty()) {
                    item {
                        MochiListSection(header = "用户") {
                            userResults.forEach { user ->
                                SearchUserRow(user = user, onClick = { onOpenProfile(user.id) })
                            }
                        }
                    }
                }
                if (postResults.isNotEmpty()) {
                    item {
                        MochiListSection(header = "动态") {
                            postResults.take(8).forEach { post ->
                                SearchPostRow(
                                    post = post,
                                    onClick = { onOpenPost(post.id) },
                                )
                            }
                        }
                    }
                }
                if (boardResults.isNotEmpty()) {
                    item {
                        MochiListSection(header = "圈子") {
                            boardResults.forEach { board ->
                                MochiListRow(
                                    title = board.name,
                                    subtitle = board.description,
                                    leading = { MochiLucideIcon("compass") },
                                    chevron = true,
                                    onClick = { onOpenBoard(board.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val HotSearches = listOf("旅行与摄影", "九宫格", "Mochi", "林知夏", "海边", "摄影")

@Composable
private fun BannerCarousel() {
    val pagerState = rememberPagerState(pageCount = { Banners.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(224.dp),
            pageSpacing = 10.dp,
        ) { page ->
            val banner = Banners[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MochiRoundedRectangle(24.dp)),
            ) {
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
                                    Color.Black.copy(alpha = 0.12f),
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MochiIconButton(
                onClick = {
                    scope.launch {
                        val previous = (pagerState.currentPage - 1 + Banners.size) % Banners.size
                        pagerState.animateScrollToPage(previous)
                    }
                },
                size = 36.dp,
                style = MochiButtonStyle.Tonal,
            ) {
                MochiLucideIcon("chevron-left", size = 18.dp, contentDescription = "上一张")
            }
            Spacer(Modifier.width(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Banners.indices.forEach { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(width = if (selected) 18.dp else 7.dp, height = 7.dp)
                            .clip(MochiCapsule)
                            .background(
                                if (selected) MochiTheme.colorScheme.primary
                                else MochiTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
                            ),
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            MochiIconButton(
                onClick = {
                    scope.launch {
                        val next = (pagerState.currentPage + 1) % Banners.size
                        pagerState.animateScrollToPage(next)
                    }
                },
                size = 36.dp,
                style = MochiButtonStyle.Tonal,
            ) {
                MochiLucideIcon("chevron-right", size = 18.dp, contentDescription = "下一张")
            }
        }
    }
}

@Composable
internal fun PostCard(
    post: FeedPost,
    socialState: MofukeySocialState,
    profileState: MofukeyProfileState,
    onOpenProfile: (String) -> Unit,
    onOpenPost: (() -> Unit)? = null,
    onOpenMedia: ((String, Int) -> Unit)? = null,
    showActions: Boolean = true,
    onMessage: (String) -> Unit,
) {
    var commentDraft by rememberSaveable(post.id) { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var repostText by remember { mutableStateOf("") }
    var reportOpen by remember(post.id) { mutableStateOf(false) }
    var reportText by remember(post.id) { mutableStateOf("") }
    val commentAttachments = remember(post.id) { mutableStateListOf<ChatAttachment>() }
    val repostAttachments = remember(post.id, post.id in socialState.memory.repostedPosts) {
        mutableStateListOf<ChatAttachment>().apply {
            addAll(socialState.repostAttachments(post.id))
        }
    }
    val shareSheet = rememberMochiSheetState()
    val commentSheet = rememberMochiSheetState(
        detents = listOf(MochiSheetDetent.Medium),
        initial = MochiSheetDetent.Medium,
    )
    val repostSheet = rememberMochiSheetState(
        detents = listOf(MochiSheetDetent.Medium),
        initial = MochiSheetDetent.Medium,
    )
    val followed = post.user.id in socialState.followedUsers
    val liked = post.id in socialState.memory.likedPosts
    val reposted = post.id in socialState.memory.repostedPosts
    val repostComment = socialState.repostComment(post.id)
    val localComments = socialState.commentsFor(post.id)
    val totalComments = post.comments + localComments.size
    val media = remember(post.id, post.media, post.imageKey, post.videoKey) {
        post.resolvedMedia()
    }
    val clipboard = LocalClipboardManager.current
    val platformShare = LocalPlatformShare.current
    val platformBackend = LocalPlatformBackend.current
    val reportScope = rememberCoroutineScope()
    val menuItems = remember(post.id, followed) {
        persistentListOf(
            MochiItem(
                label = "不感兴趣",
                icon = { tint -> MochiLucideIcon("eye-off", tint = tint, size = 20.dp) },
                onClick = {
                    socialState.markUninterested(post.id)
                    onMessage("已设为不感兴趣")
                },
            ),
            MochiItem(
                label = if (followed) "取消关注" else "关注",
                icon = { tint -> MochiLucideIcon("user-round", tint = tint, size = 20.dp) },
                onClick = {
                    val now = socialState.toggleFollow(post.user.id)
                    onMessage(if (now) "已关注 ${post.user.name}" else "已取消关注 ${post.user.name}")
                },
            ),
            MochiItem(
                label = "隐藏这个人",
                icon = { tint -> MochiLucideIcon("eye-off", tint = tint, size = 20.dp) },
                onClick = {
                    socialState.toggleHidden(post.user.id)
                    onMessage("已隐藏 ${post.user.name} 的动态")
                },
            ),
            MochiItem(
                label = "举报帖子",
                destructive = true,
                divider = true,
                icon = { tint -> MochiLucideIcon("flag", tint = tint, size = 20.dp) },
                onClick = {
                    reportText = ""
                    reportOpen = true
                },
            ),
            MochiItem(
                label = "屏蔽这个人",
                destructive = true,
                divider = true,
                icon = { tint -> MochiLucideIcon("ban", tint = tint, size = 20.dp) },
                onClick = {
                    socialState.toggleBlocked(post.user.id)
                    onMessage("已屏蔽 ${post.user.name}")
                },
            ),
        )
    }
    val shareContacts = SampleUsers
        .filter { it.id !in socialState.memory.blockedUsers }
        .map { user ->
            MochiShareContact(
                id = user.id,
                name = user.name,
                channelLabel = "私信",
                avatar = { SocialAvatar(user = user, size = 56.dp) },
                onClick = {
                    socialState.sendChatMessage(
                        userId = user.id,
                        text = "分享了一条 ${post.user.name} 的动态：\n${post.text}",
                    )
                    shareSheet.hide()
                    onMessage("已分享给 ${user.name}")
                },
            )
        }
        .toImmutableList()
    val shareTargets = persistentListOf(
        MochiShareTarget(
            id = "copy",
            label = "复制内容",
            icon = {
                ShareTargetTile(icon = "copy")
            },
            onClick = {
                clipboard.setText(
                    AnnotatedString("${post.user.name} 的动态：\n${post.text}\n\n来自 Mofukey"),
                )
                shareSheet.hide()
                onMessage("动态内容已复制")
            },
        ),
        MochiShareTarget(
            id = "link",
            label = "复制链接",
            icon = {
                ShareTargetTile(icon = "link")
            },
            onClick = {
                clipboard.setText(AnnotatedString(postShareUrl(post.id)))
                shareSheet.hide()
                onMessage("链接已复制")
            },
        ),
        MochiShareTarget(
            id = "system-share",
            label = "分享到其他平台",
            icon = {
                ShareTargetTile(icon = "share-2")
            },
            onClick = {
                val link = postShareUrl(post.id)
                val shareText = "${post.user.name} 的动态：\n${post.text}\n\n$link"
                val share = platformShare
                if (share != null) {
                    share.shareText("分享动态", shareText) { opened ->
                        if (opened) {
                            shareSheet.hide()
                            onMessage("已打开系统分享")
                        } else {
                            clipboard.setText(AnnotatedString(shareText))
                            shareSheet.hide()
                            onMessage("系统分享不可用，内容和链接已复制")
                        }
                    }
                } else {
                    clipboard.setText(AnnotatedString(shareText))
                    shareSheet.hide()
                    onMessage("内容和链接已复制，可粘贴到其他平台")
                }
            },
        ),
        MochiShareTarget(
            id = "repost",
            label = "转帖",
            icon = {
                ShareTargetTile(icon = "repeat-2")
            },
            onClick = {
                shareSheet.hide()
                repostText = repostComment
                repostSheet.show()
            },
        ),
    )
    val sharePreview = MochiSharePreview(
        title = post.user.name,
        subtitle = post.text.lineSequence().firstOrNull().orEmpty().take(48),
        thumbnail = { SocialAvatar(user = post.user, size = 48.dp) },
    )
    val openPostModifier = if (onOpenPost != null) {
        Modifier.clickable(onClick = onOpenPost)
    } else {
        Modifier
    }

    MochiListCard(
        showDividers = false,
        modifier = Modifier
            .fillMaxWidth()
            .mochiSheetBackdrop(shareSheet)
            .mochiSheetBackdrop(commentSheet)
            .mochiSheetBackdrop(repostSheet)
            .then(
                if (onOpenPost != null) {
                    Modifier.clickable(onClick = onOpenPost)
                } else {
                    Modifier
                },
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MochiListDefaults.RowPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onOpenProfile(post.user.id) },
                ) {
                    SocialAvatar(user = post.user, size = 46.dp)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = post.user.name,
                            style = MochiTheme.textStyles.navTitle.prominent(),
                            color = MochiTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clickable { onOpenProfile(post.user.id) },
                        )
                        post.user.title?.let { TitleBadge(it) }
                        UserNameBadge(post.user)
                        UserLevelBadge(post.user.experience)
                    }
                    Text(
                        text = post.time,
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (post.user.id != "me") {
                    MochiIconButton(onClick = { menuOpen = true }) {
                        MochiLucideIcon(
                            "ellipsis",
                            size = 20.dp,
                            contentDescription = "更多操作",
                        )
                    }
                }
            }

            val storedRepostAttachments = socialState.repostAttachments(post.id)
            if (reposted && (repostComment.isNotBlank() || storedRepostAttachments.isNotEmpty())) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MochiRoundedRectangle(12.dp))
                        .background(MochiTheme.colorScheme.primaryContainer)
                        .then(openPostModifier)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (repostComment.isNotBlank()) {
                            Text(
                                text = "我的转帖：$repostComment",
                                style = MochiTheme.textStyles.footnote,
                                color = MochiTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        SocialAttachmentStrip(storedRepostAttachments)
                    }
                }
            }

            MarkdownText(
                text = post.text,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(openPostModifier),
            )

            if (media.isNotEmpty()) {
                PostMediaSection(
                    media = media,
                    onOpenMedia = { index ->
                        if (onOpenMedia != null) {
                            onOpenMedia(post.id, index)
                        } else {
                            onOpenPost?.invoke()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (showActions) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PostAction(
                        icon = "message-circle",
                        label = "回复",
                        count = totalComments,
                        onClick = { commentSheet.show() },
                    )
                    PostAction(
                        icon = "repeat-2",
                        label = "转帖",
                        count = post.shares + if (reposted) 1 else 0,
                        active = reposted,
                        onClick = {
                            repostText = repostComment
                            repostSheet.show()
                        },
                    )
                    PostAction(
                        icon = "heart",
                        label = "点赞",
                        count = post.likes + if (liked) 1 else 0,
                        active = liked,
                        activeColor = MochiTheme.colorScheme.error,
                        onClick = {
                            val now = socialState.toggleLike(post.id)
                            onMessage(if (now) "已点赞" else "已取消点赞")
                        },
                    )
                    PostAction(
                        icon = "share-2",
                        label = "分享",
                        onClick = { shareSheet.show() },
                    )
                }
            }
        }
    }

    MochiSheet(
        state = commentSheet,
        onDismiss = {
            commentDraft = ""
            commentAttachments.clear()
        },
    ) {
        MochiSheetHeader(
            title = "回复",
            actions = {
                MochiBarButton(text = "关闭", onClick = { commentSheet.hide() })
            },
        )
        MochiSheetContent {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (localComments.isEmpty()) {
                    Text(
                        text = "还没有本地回复。",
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
                            SocialAttachmentStrip(comment.attachments)
                        }
                    }
                }
                PostComposerBar(
                    value = commentDraft,
                    onValueChange = { if (it.length <= 200) commentDraft = it },
                    placeholder = "写下你的回复…",
                    attachments = commentAttachments,
                    maxLength = 200,
                    onMessage = onMessage,
                    onSend = {
                        socialState.addComment(
                            postId = post.id,
                            authorName = profileState.profile.displayName,
                            text = commentDraft,
                            attachments = commentAttachments.toList(),
                        )
                        commentDraft = ""
                        commentAttachments.clear()
                        commentSheet.hide()
                        onMessage("回复已发布")
                    },
                )
            }
        }
    }

    MochiSheet(
        state = repostSheet,
        onDismiss = {},
    ) {
        MochiSheetHeader(
            title = "转帖",
            actions = {
                MochiBarButton(text = "关闭", onClick = { repostSheet.hide() })
            },
        )
        MochiSheetContent {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SocialAvatar(user = post.user, size = 38.dp)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = post.user.name,
                            style = MochiTheme.textStyles.navTitle.prominent(),
                            color = MochiTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = post.text.replace("\n", " ").take(72),
                            style = MochiTheme.textStyles.footnote,
                            color = MochiTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                PostComposerBar(
                    value = repostText,
                    onValueChange = { if (it.length <= 200) repostText = it },
                    placeholder = "说点什么吧，也可以不写",
                    attachments = repostAttachments,
                    maxLength = 200,
                    onMessage = onMessage,
                    allowEmpty = true,
                    onSend = {
                        socialState.repost(
                            postId = post.id,
                            comment = repostText,
                            attachments = repostAttachments.toList(),
                        )
                        repostText = ""
                        repostSheet.hide()
                        onMessage(if (reposted) "已更新转帖" else "已转帖")
                    },
                )
                if (reposted) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MochiButton(
                            onClick = {
                                socialState.cancelRepost(post.id)
                                repostText = ""
                                repostAttachments.clear()
                                repostSheet.hide()
                                onMessage("已取消转帖")
                            },
                            modifier = Modifier.weight(1f),
                            style = MochiButtonStyle.Tonal,
                        ) {
                            Text("取消转帖")
                        }
                    }
                }
            }
        }
    }

    MochiShareSheet(
        state = shareSheet,
        preview = sharePreview,
        contacts = shareContacts,
        targets = shareTargets,
    )
    MochiDialog(
        visible = menuOpen,
        onDismissRequest = { menuOpen = false },
        title = "帖子操作",
        dismissOnOutsideTap = true,
        actions = persistentListOf(MochiDialogAction("关闭", MochiDialogActionRole.Cancel)),
    ) {
        MochiListCard(showDividers = true) {
            menuItems.forEach { item ->
                MochiListRow(
                    title = item.label,
                    leading = item.icon?.let { icon ->
                        {
                            icon(
                                if (item.destructive) {
                                    MochiTheme.colorScheme.error
                                } else {
                                    MochiTheme.colorScheme.onSurface
                                },
                            )
                        }
                    },
                    onClick = {
                        menuOpen = false
                        item.onClick?.invoke()
                    },
                )
            }
        }
    }
    MochiDialog(
        visible = reportOpen,
        onDismissRequest = { reportOpen = false },
        title = "举报帖子",
        actions = persistentListOf(
            MochiDialogAction("取消", MochiDialogActionRole.Cancel),
            MochiDialogAction(
                label = "提交举报",
                role = MochiDialogActionRole.Destructive,
                enabled = reportText.isNotBlank(),
            ) {
                val submittedContent = reportText
                socialState.reportPost(post.id, reportText)
                reportText = ""
                reportOpen = false
                onMessage("已提交举报")
                if (platformBackend != null && submittedContent.isNotBlank()) {
                    reportScope.launch {
                        platformBackend.submitReport(
                            targetType = "post",
                            targetId = post.id,
                            reason = "用户举报",
                            content = submittedContent,
                            reporter = profileState.profile.displayName,
                        )
                    }
                }
            },
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "请填写举报原因或具体内容，方便后续审核。",
                style = MochiTheme.textStyles.footnote,
                color = MochiTheme.colorScheme.onSurfaceVariant,
            )
            MochiTextField(
                value = reportText,
                onValueChange = { if (it.length <= 300) reportText = it },
                placeholder = "举报内容",
                maxLength = 300,
                singleLine = false,
                maxLines = 5,
            )
        }
    }
}

@Composable
internal fun PostComposerBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    attachments: SnapshotStateList<ChatAttachment>,
    maxLength: Int,
    onMessage: (String) -> Unit,
    allowEmpty: Boolean = false,
    onSend: () -> Unit,
) {
    val picker = LocalPlatformResourcePicker.current
    val recorder = LocalPlatformVoiceRecorder.current
    var trayExpanded by remember { mutableStateOf(false) }
    var recording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    val sequence = remember { intArrayOf(0) }

    fun addResult(result: ResourcePickResult) {
        when (result) {
            is ResourcePickResult.Picked -> {
                sequence[0] += 1
                attachments += ChatAttachment(
                    id = "social-${sequence[0]}",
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
        picker.pick(kind, ::addResult)
    }

    fun toggleVoice() {
        if (!recorder.isAvailable) {
            pick(ResourceKind.Voice)
            return
        }
        if (recording) {
            recorder.stop { result ->
                recording = false
                addResult(result)
            }
        } else {
            recorder.start { started ->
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

    DisposableEffect(recorder) {
        onDispose { recorder.cancel() }
    }

    MochiComposerBar(
        value = value,
        onValueChange = onValueChange,
        onSend = onSend,
        placeholder = if (recording) {
            val minutes = (recordingSeconds / 60).toString().padStart(2, '0')
            val seconds = (recordingSeconds % 60).toString().padStart(2, '0')
            "正在录音 $minutes:$seconds"
        } else {
            placeholder
        },
        canSend = !recording && (allowEmpty || value.isNotBlank() || attachments.isNotEmpty()),
        trayExpanded = trayExpanded,
        onTrayExpandedChange = { trayExpanded = it },
        attachmentsRow = if (attachments.isNotEmpty()) {
            {
                MochiChipGroup {
                    attachments.forEach { attachment ->
                        MochiRemovableChip(
                            label = attachment.displayName,
                            onRemove = { attachments.remove(attachment) },
                        )
                    }
                }
            }
        } else {
            null
        },
        attachmentTray = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PostResourceChoice(
                        icon = "image",
                        label = "图片/GIF",
                        onClick = { pick(ResourceKind.Image) },
                    )
                    PostResourceChoice(
                        icon = "video",
                        label = "视频",
                        onClick = { pick(ResourceKind.Video) },
                    )
                    PostResourceChoice(
                        icon = "mic",
                        label = if (recording) "停止录音" else "语音",
                        onClick = ::toggleVoice,
                    )
                    PostResourceChoice(
                        icon = "file",
                        label = "文件/MD",
                        onClick = { pick(ResourceKind.File) },
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("😀", "😂", "❤️", "🔥", "🎉", "👍", "🥹", "✨").forEach { emoji ->
                        MochiChip(
                            label = emoji,
                            selected = false,
                            onClick = {
                                if (value.length + emoji.length <= maxLength) {
                                    onValueChange(value + emoji)
                                }
                            },
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun PostResourceChoice(
    icon: String,
    label: String,
    onClick: () -> Unit,
) {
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
private fun ShareTargetTile(icon: String) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(MochiRoundedRectangle(12.dp))
            .background(MochiTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        MochiLucideIcon(
            icon,
            size = 24.dp,
            tint = MochiTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun PostAction(
    icon: String,
    label: String,
    count: Int? = null,
    active: Boolean = false,
    activeColor: Color = MochiTheme.colorScheme.primary,
    onClick: () -> Unit,
) {
    val tint = if (active) activeColor else MochiTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .clip(MochiRoundedRectangle(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MochiLucideIcon(
            name = icon,
            style = if (active) MochiIconStyle.Filled else MochiIconStyle.Outline,
            tint = tint,
            size = 20.dp,
            contentDescription = label,
        )
        if (count != null && count > 0) {
            Spacer(Modifier.width(3.dp))
            Text(
                text = count.toString(),
                style = MochiTheme.textStyles.footnote,
                color = tint,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun CirclesScreen(
    state: MofukeyAppState,
    isActive: Boolean,
    onOpenBoard: (String) -> Unit,
    onMessage: (String) -> Unit,
) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(isActive) {
        if (!isActive) {
            searchOpen = false
            query = ""
        }
    }
    val visibleBoards = Boards.filter {
        query.isBlank() ||
            it.name.contains(query, ignoreCase = true) ||
            it.description.contains(query, ignoreCase = true)
    }

    Box(Modifier.fillMaxSize()) {
        RootPage(
            title = "圈子",
            contentSpacing = 16.dp,
            actions = {
                MochiRoomVisibility(
                    visible = searchOpen,
                    axis = MochiRoomAxis.Horizontal,
                ) {
                    MochiSearchBar(
                        query = query,
                        onQueryChange = { query = it },
                        modifier = Modifier.width(210.dp),
                        placeholder = "搜索圈子",
                        height = 44.dp,
                        onCancel = {
                            searchOpen = false
                            query = ""
                        },
                    )
                }
                if (!searchOpen) {
                    MochiBarGroup {
                        MochiBarGroupItem(
                            onClick = { searchOpen = true },
                            navId = "circles.search",
                            contentKey = "search",
                        ) {
                            MochiLucideIcon("search", size = 22.dp, contentDescription = "搜索圈子")
                        }
                    }
                }
            },
        ) {
            if (visibleBoards.isEmpty()) {
                item {
                    MochiEmptyState(
                        title = "没有找到圈子",
                        message = "换一个关键词再试试。",
                    )
                }
            } else {
                items(visibleBoards.size, key = { visibleBoards[it].id }) { index ->
                    BoardCard(
                        board = visibleBoards[index],
                        onOpen = { onOpenBoard(visibleBoards[index].id) },
                    )
                }
            }
        }

    }
}

@Composable
private fun BoardCard(
    board: BoardInfo,
    onOpen: () -> Unit,
) {
    MochiListCard(
        showDividers = false,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MochiRoundedRectangle(24.dp))
            .clickable(onClick = onOpen),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp),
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
                                    Color.Black.copy(alpha = 0.66f),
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = board.description,
                    style = MochiTheme.textStyles.subhead,
                    color = MochiTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${board.members} 成员  ${board.posts} 动态",
                    style = MochiTheme.textStyles.footnote,
                    color = MochiTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun BoardDetailScreen(
    boardId: String,
    state: MofukeyAppState,
    onOpenComposer: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenPost: (String) -> Unit,
    onOpenMedia: (String, Int) -> Unit,
    onMessage: (String) -> Unit,
) {
    val board = Boards.firstOrNull { it.id == boardId }
    if (board == null) {
        MochiLazyCompactTitleScaffold(
            title = "圈子不存在",
            navigationIcon = { MochiBackButton() },
        ) {
            item {
                MochiEmptyState(
                    title = "找不到这个圈子",
                    message = "返回圈子重新选择。",
                )
            }
        }
        return
    }

    val followed = board.id in state.social.joinedBoards
    val posts = state.social.postsForBoard(board.id, state.profile.profile, state.profile.avatarPath)
    var sortMode by rememberSaveable { mutableIntStateOf(0) }
    val orderedPosts = if (sortMode == 1) posts.reversed() else posts

    MochiLazyCompactTitleScaffold(
        title = board.name,
        navigationIcon = { MochiBackButton() },
        contentSpacing = 14.dp,
    ) {
        item {
            MochiListCard(
                showDividers = false,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(164.dp),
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
                                            Color.Black.copy(alpha = 0.7f),
                                        ),
                                    ),
                                ),
                        )
                        Text(
                            text = board.name,
                            style = MochiTheme.textStyles.headlineMedium.prominent(),
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MochiListDefaults.RowPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = board.description,
                            style = MochiTheme.textStyles.body,
                            color = MochiTheme.colorScheme.onSurface,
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
                            MochiButton(
                                onClick = {
                                    val now = state.social.toggleJoined(board.id)
                                    onMessage(if (now) "已关注「${board.name}」" else "已取消关注「${board.name}」")
                                },
                                style = if (followed) MochiButtonStyle.Tonal else MochiButtonStyle.Filled,
                            ) {
                                Text(if (followed) "已关注" else "关注")
                            }
                        }
                    }
                }
            }
        }

        item {
            MochiSegmentedControl(
                selectedIndex = sortMode,
                onSelect = { sortMode = it },
                items = persistentListOf("默认", "最新"),
                modifier = Modifier.fillMaxWidth(),
                behavior = MochiSegmentedDefaults.behavior(height = 34.dp),
            )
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
            items(orderedPosts.size, key = { orderedPosts[it].id }) { index ->
                PostCard(
                    post = orderedPosts[index],
                    socialState = state.social,
                    profileState = state.profile,
                    onOpenProfile = onOpenProfile,
                    onOpenPost = { onOpenPost(orderedPosts[index].id) },
                    onOpenMedia = onOpenMedia,
                    onMessage = onMessage,
                )
            }
        }
    }
}

internal data class InteractionItem(
    val id: String,
    val actorId: String?,
    val text: String,
    val postId: String,
    val timeLabel: String = "刚刚",
)

internal enum class InteractionKind(
    val key: String,
    val title: String,
    val icon: String,
    val items: List<InteractionItem>,
) {
    Mentions(
        key = "mentions",
        title = "@我的",
        icon = "at-sign",
        items = listOf(
            InteractionItem("mention-lin", "linzhixia", "林知夏在回复中提到了你", "post-beach", "刚刚"),
            InteractionItem("mention-zhou", "zhouyuan", "周予安在动态中 @ 了你", "post-dock", "昨天"),
        ),
    ),
    Comments(
        key = "comments",
        title = "评论",
        icon = "message-circle",
        items = listOf(
            InteractionItem("comment-lin", "linzhixia", "林知夏评论了你的动态：这个角度真好看", "post-beach", "刚刚"),
            InteractionItem("comment-mochi", "mochi", "Mochi 编辑部回复了你的评论", "post-video", "今天"),
        ),
    ),
    Likes(
        key = "likes",
        title = "赞",
        icon = "thumbs-up",
        items = listOf(
            InteractionItem("like-lin", "linzhixia", "林知夏赞了你的动态", "post-beach", "刚刚"),
            InteractionItem("like-zhou", "zhouyuan", "周予安赞了你的评论", "post-dock", "今天"),
            InteractionItem("like-mochi", "mochi", "Mochi 编辑部赞了你的动态", "post-video", "昨天"),
        ),
    ),
}

@Composable
internal fun MessagesScreen(
    state: MofukeyAppState,
    isActive: Boolean,
    onMessage: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenInteraction: (String) -> Unit,
    onOpenPost: (String) -> Unit,
) {
    var segment by rememberSaveable { mutableIntStateOf(0) }
    var chatQuery by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(isActive) {
        if (!isActive) {
            chatQuery = ""
        }
    }
    val notices = state.social.notices()
    val conversations = state.social.visibleConversations().filter { conversation ->
        chatQuery.isBlank() ||
            conversation.user.name.contains(chatQuery, ignoreCase = true) ||
            conversation.user.handle.contains(chatQuery, ignoreCase = true) ||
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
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
                                val postId = notice.postId ?: notice.authorId?.let { authorId ->
                                    state.social
                                        .allPosts(state.profile.profile, state.profile.avatarPath)
                                        .firstOrNull { it.user.id == authorId }
                                        ?.id
                                }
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
                                    onClick = {
                                        if (postId != null) {
                                            onOpenPost(postId)
                                            onMessage("来自动态：${notice.title}")
                                        } else {
                                            onMessage("这条动态已不可用")
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    MochiListSection {
                        InteractionKind.entries.forEach { kind ->
                            MochiListRow(
                                title = kind.title,
                                subtitle = "${kind.items.size} 条新消息",
                                leading = {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MochiTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        MochiLucideIcon(
                                            kind.icon,
                                            size = 22.dp,
                                            tint = MochiTheme.colorScheme.onPrimaryContainer,
                                        )
                                    }
                                },
                                chevron = true,
                                onClick = { onOpenInteraction(kind.key) },
                            )
                        }
                    }
                }
                item {
                    if (conversations.isEmpty()) {
                        MochiEmptyState(
                            title = "没有找到聊天",
                            message = "换个人名或关键词试试。",
                        )
                    } else {
                        MochiListSection {
                            val unreadCount = conversations.count { it.unread > 0 }
                            if (unreadCount > 0) {
                                MochiListRow(
                                    title = "全部标为已读",
                                    subtitle = "$unreadCount 个会话有新消息",
                                    leading = { MochiLucideIcon("check-check") },
                                    onClick = {
                                        state.social.markAllConversationsRead()
                                        onMessage("已全部标为已读")
                                    },
                                )
                            }
                            conversations.forEach { conversation ->
                                val muted = conversation.muted
                                MochiSwipeRow(
                                    actions = listOf(
                                        MochiSwipeAction(
                                            label = if (conversation.unread > 0) "已读" else "未读",
                                            color = MochiTheme.colorScheme.primary,
                                            onClick = {
                                                val read = conversation.unread > 0
                                                state.social.setConversationRead(conversation.user.id, read)
                                                onMessage(if (read) "已标为已读" else "已标为未读")
                                            },
                                            icon = { tint ->
                                                MochiLucideIcon(if (conversation.unread > 0) "mail" else "mail-dot", tint = tint)
                                            },
                                        ),
                                        MochiSwipeAction(
                                            label = if (muted) "取消" else "免打扰",
                                            color = MochiTheme.colorScheme.tertiary,
                                            onClick = {
                                                val next = state.social.toggleConversationMuted(conversation.user.id)
                                                onMessage(if (next) "已开启免打扰" else "已关闭免打扰")
                                            },
                                            icon = { tint -> MochiLucideIcon("bell-off", tint = tint) },
                                        ),
                                    ),
                                    leadingActions = listOf(
                                        MochiSwipeAction(
                                            label = if (conversation.pinned) "取消" else "置顶",
                                            color = MochiTheme.colorScheme.secondary,
                                            onClick = {
                                                val next = state.social.toggleConversationPinned(conversation.user.id)
                                                onMessage(if (next) "已置顶会话" else "已取消置顶")
                                            },
                                            icon = { tint -> MochiLucideIcon("pin", tint = tint) },
                                        ),
                                    ),
                                ) {
                                    MochiListRow(
                                        title = conversation.user.name,
                                        subtitle = conversation.preview,
                                        leading = { SocialAvatar(user = conversation.user, size = 46.dp) },
                                        titleTrailing = {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                if (conversation.pinned) {
                                                    MochiLucideIcon(
                                                        "pin",
                                                        style = MochiIconStyle.Filled,
                                                        tint = MochiTheme.colorScheme.primary,
                                                        size = 13.dp,
                                                    )
                                                }
                                                if (muted) {
                                                    MochiLucideIcon(
                                                        "bell-off",
                                                        style = MochiIconStyle.Filled,
                                                        tint = MochiTheme.colorScheme.onSurfaceVariant,
                                                        size = 13.dp,
                                                    )
                                                }
                                                conversation.user.title?.let { TitleBadge(it) }
                                                UserNameBadge(conversation.user)
                                                UserLevelBadge(conversation.user.experience)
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
                                                    MochiBadge(
                                                        text = conversation.unread.toString(),
                                                        color = if (muted) {
                                                            MochiTheme.colorScheme.outline
                                                        } else {
                                                            MochiTheme.colorScheme.primary
                                                        },
                                                        contentColor = Color.White,
                                                    )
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
    }

}
