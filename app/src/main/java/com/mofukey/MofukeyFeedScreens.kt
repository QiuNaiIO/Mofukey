package com.mofukey

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiBadge
import ui.feice.mochi.basic.MochiBarGroup
import ui.feice.mochi.basic.MochiBarGroupItem
import ui.feice.mochi.basic.MochiButtonDefaults
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiCarousel
import ui.feice.mochi.basic.MochiChip
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiSearchBar
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSegmentedDefaults
import ui.feice.mochi.basic.Text
import ui.feice.mochi.effect.content.MochiBlurCrossfade
import ui.feice.mochi.effect.content.MochiRoomAxis
import ui.feice.mochi.effect.content.MochiRoomVisibility
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

private data class SampleUser(
    val name: String,
    val avatarRes: Int,
    val frame: AvatarFrame = AvatarFrame.None,
    val membership: MemberTier = MemberTier.Free,
    val nameMark: NameMark = NameMark.None,
    val title: String? = null,
)

private data class BannerItem(
    val kicker: String,
    val title: String,
    val imageRes: Int,
)

private data class FeedItem(
    val id: String,
    val user: SampleUser,
    val time: String,
    val text: String,
    val imageRes: Int? = null,
    val videoRes: Int? = null,
    val videoDuration: String? = null,
    val likes: Int,
    val comments: Int,
    val shares: Int,
)

private data class BoardItem(
    val id: String,
    val name: String,
    val description: String,
    val members: String,
    val posts: String,
    val imageRes: Int,
    val initiallyJoined: Boolean = false,
)

private data class NoticeItem(
    val title: String,
    val summary: String,
    val time: String,
    val icon: String,
    val unread: Boolean = false,
)

private data class ConversationItem(
    val user: SampleUser,
    val preview: String,
    val time: String,
    val unread: Int = 0,
)

private val LinZhixia = SampleUser(
    name = "林知夏",
    avatarRes = R.drawable.avatar_1,
    frame = AvatarFrame.Ocean,
    membership = MemberTier.Annual,
    nameMark = NameMark.Moon,
    title = "城市漫游者",
)

private val ZhouYuan = SampleUser(
    name = "周予安",
    avatarRes = R.drawable.avatar_2,
    frame = AvatarFrame.Gold,
    membership = MemberTier.Monthly,
    nameMark = NameMark.Paw,
    title = "故事收藏家",
)

private val MochiOfficial = SampleUser(
    name = "Mochi 编辑部",
    avatarRes = R.drawable.avatar_3,
    frame = AvatarFrame.Neon,
    membership = MemberTier.Annual,
    nameMark = NameMark.Star,
    title = "官方账号",
)

private val Banners = listOf(
    BannerItem("本周精选", "把海风装进口袋", R.drawable.post_1),
    BannerItem("城市漫游", "灯火与晚风", R.drawable.post_4),
    BannerItem("摄影计划", "周末去看世界", R.drawable.post_video),
)

private val Feed = listOf(
    FeedItem(
        id = "post-beach",
        user = LinZhixia,
        time = "12 分钟前",
        text = "傍晚沿着海岸线走了一段，浪声把一整天的嘈杂都慢慢盖过去了。",
        imageRes = R.drawable.post_1,
        likes = 328,
        comments = 42,
        shares = 12,
    ),
    FeedItem(
        id = "post-dock",
        user = ZhouYuan,
        time = "38 分钟前",
        text = "水边的木栈道很适合发呆。风不大，云很远，时间也慢了下来。",
        imageRes = R.drawable.post_2,
        likes = 216,
        comments = 27,
        shares = 8,
    ),
    FeedItem(
        id = "post-video",
        user = MochiOfficial,
        time = "1 小时前",
        text = "自由女神像的午后光线记录。城市地标也值得慢慢看。",
        videoRes = R.drawable.post_video,
        videoDuration = "01:24",
        likes = 642,
        comments = 86,
        shares = 35,
    ),
    FeedItem(
        id = "post-night",
        user = LinZhixia,
        time = "昨天 22:40",
        text = "夜晚的桥和水面把光拉得很长。散步到不想回家。",
        imageRes = R.drawable.post_4,
        likes = 184,
        comments = 19,
        shares = 5,
    ),
)

private val Boards = listOf(
    BoardItem(
        id = "travel",
        name = "旅行与摄影",
        description = "分享路上的风景、城市漫游和拍照心得。",
        members = "12.8 万",
        posts = "3.6 万",
        imageRes = R.drawable.post_3,
        initiallyJoined = true,
    ),
    BoardItem(
        id = "city",
        name = "城市漫游",
        description = "从街角到夜景，一起发现城市里被忽略的光。",
        members = "8.4 万",
        posts = "2.1 万",
        imageRes = R.drawable.post_4,
    ),
    BoardItem(
        id = "daily",
        name = "日常片段",
        description = "记录普通一天里值得被留下的小片段。",
        members = "6.2 万",
        posts = "1.8 万",
        imageRes = R.drawable.post_5,
    ),
    BoardItem(
        id = "sea",
        name = "去看海",
        description = "海岸线、风声和日落，收集所有关于海的时刻。",
        members = "5.7 万",
        posts = "9,460",
        imageRes = R.drawable.post_1,
    ),
)

private val Notices = listOf(
    NoticeItem(
        title = "Mofukey 社区公约更新",
        summary = "一起维护友善、真诚、有边界的交流空间。",
        time = "今天 09:30",
        icon = "shield",
        unread = true,
    ),
    NoticeItem(
        title = "新版主题与液态玻璃已上线",
        summary = "到「我的 → 主题」里换上你喜欢的材质和颜色。",
        time = "昨天 18:20",
        icon = "sparkles",
        unread = true,
    ),
    NoticeItem(
        title = "欢迎来到 Mofukey",
        summary = "这里是来自 Mofukey 团队的第一条问候。",
        time = "周一 10:00",
        icon = "megaphone",
    ),
)

private val Conversations = listOf(
    ConversationItem(
        user = LinZhixia,
        preview = "今晚的风很适合散步。",
        time = "21:18",
        unread = 2,
    ),
    ConversationItem(
        user = ZhouYuan,
        preview = "照片收到了，超喜欢！",
        time = "20:42",
    ),
    ConversationItem(
        user = MochiOfficial,
        preview = "欢迎加入 Mofukey，去看看新的主题吧。",
        time = "昨天",
    ),
)

@Composable
internal fun HomeScreen(onMessage: (String) -> Unit) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val visiblePosts = if (query.isBlank()) {
        Feed
    } else {
        Feed.filter { post ->
            post.text.contains(query, ignoreCase = true) ||
                post.user.name.contains(query, ignoreCase = true) ||
                post.user.title.orEmpty().contains(query, ignoreCase = true)
        }
    }

    RootPage(
        title = "主页",
        actions = {
            MochiBarGroup {
                MochiBarGroupItem(
                    onClick = {
                        searchOpen = !searchOpen
                        if (!searchOpen) query = ""
                    },
                    navId = "home.search",
                    contentKey = "search",
                ) {
                    MochiLucideIcon("search", size = 22.dp, contentDescription = if (searchOpen) "收起搜索" else "搜索")
                }
                MochiBarGroupItem(
                    onClick = { onMessage("通知中心将在后续版本开放") },
                    navId = "home.notifications",
                    contentKey = "bell",
                ) {
                    MochiLucideIcon("bell", size = 22.dp, contentDescription = "通知")
                }
            }
        },
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                MochiRoomVisibility(visible = searchOpen, axis = MochiRoomAxis.Vertical) {
                    MochiSearchBar(
                        query = query,
                        onQueryChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = "搜索帖子、话题和用户",
                        height = MochiButtonDefaults.BarItemSize,
                        onCancel = {
                            searchOpen = false
                            query = ""
                        },
                    )
                }
                if (!searchOpen) {
                    BannerCarousel()
                }
            }
        }

        if (visiblePosts.isEmpty()) {
            item {
                MochiEmptyState(
                    title = "没有找到相关帖子",
                    message = "换一个关键词再试试。",
                )
            }
        } else {
            items(visiblePosts.size, key = { visiblePosts[it].id }) { index ->
                PostCard(post = visiblePosts[index], onMessage = onMessage)
            }
        }
    }
}

@Composable
private fun BannerCarousel() {
    MochiCarousel(
        pageCount = Banners.size,
        height = 148.dp,
        modifier = Modifier.fillMaxWidth(),
        peek = 20.dp,
        spacing = 10.dp,
        cornerRadius = 24.dp,
    ) { page ->
        val banner = Banners[page]
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(banner.imageRes),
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
private fun PostCard(post: FeedItem, onMessage: (String) -> Unit) {
    var liked by rememberSaveable(post.id) { mutableStateOf(false) }
    var likeCount by rememberSaveable(post.id) { mutableIntStateOf(post.likes) }

    MochiListCard(
        showDividers = false,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MochiListDefaults.RowPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MofukeyAvatar(
                    size = 46.dp,
                    frame = post.user.frame,
                    imageRes = post.user.avatarRes,
                    initial = post.user.name,
                    contentDescription = "${post.user.name}的头像",
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = post.user.name,
                            style = MochiTheme.textStyles.navTitle.prominent(),
                            color = MochiTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (post.user.nameMark != NameMark.None) {
                            Spacer(Modifier.width(4.dp))
                            NameMarkBadge(post.user.nameMark)
                        }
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

            Text(
                text = post.text,
                style = MochiTheme.textStyles.body,
                color = MochiTheme.colorScheme.onSurface,
            )

            when {
                post.videoRes != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MochiRoundedRectangle(20.dp)),
                    ) {
                        Image(
                            painter = painterResource(post.videoRes),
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

                post.imageRes != null -> {
                    Image(
                        painter = painterResource(post.imageRes),
                        contentDescription = "帖子图片",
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
                    count = post.comments,
                    tint = MochiTheme.colorScheme.onSurfaceVariant,
                    onClick = { onMessage("评论功能将在后续版本开放") },
                )
                PostAction(
                    icon = "repeat-2",
                    count = post.shares,
                    tint = MochiTheme.colorScheme.onSurfaceVariant,
                    onClick = { onMessage("转发功能将在后续版本开放") },
                )
            }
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
internal fun CirclesScreen(onMessage: (String) -> Unit) {
    var joined by remember {
        mutableStateOf(Boards.filter { it.initiallyJoined }.map { it.id }.toSet())
    }

    RootPage(title = "圈子") {
        item {
            MochiListSection(
                header = "热门板块",
                footer = "加入板块后，可以在这里快速进入讨论。",
            ) {
                Boards.forEach { board ->
                    val isJoined = board.id in joined
                    MochiListRow(
                        title = board.name,
                        subtitle = "${board.description}\n${board.members} 成员  ${board.posts} 帖子",
                        leading = {
                            Image(
                                painter = painterResource(board.imageRes),
                                contentDescription = board.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(MochiRoundedRectangle(14.dp)),
                            )
                        },
                        trailing = {
                            MochiChip(
                                label = if (isJoined) "已加入" else "加入",
                                selected = isJoined,
                                showCheck = isJoined,
                                onClick = {
                                    joined = if (isJoined) joined - board.id else joined + board.id
                                    onMessage(if (isJoined) "已退出「${board.name}」" else "已加入「${board.name}」")
                                },
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun MessagesScreen(onMessage: (String) -> Unit) {
    var selected by rememberSaveable { mutableIntStateOf(0) }

    RootPage(title = "消息") {
        item {
            MochiSegmentedControl(
                selectedIndex = selected,
                onSelect = { selected = it },
                items = persistentListOf("官方消息", "聊天"),
                modifier = Modifier.fillMaxWidth(),
                behavior = MochiSegmentedDefaults.behavior(height = 34.dp),
            )
        }
        item {
            MochiBlurCrossfade(
                targetState = selected,
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) { index ->
                if (index == 0) {
                    OfficialMessageList(onMessage)
                } else {
                    ChatList(onMessage)
                }
            }
        }
    }
}

@Composable
private fun OfficialMessageList(onMessage: (String) -> Unit) {
    MochiListSection {
        Notices.forEach { notice ->
            MochiListRow(
                title = notice.title,
                subtitle = notice.summary,
                value = notice.time,
                leading = {
                    MochiLucideIcon(
                        name = notice.icon,
                        size = 22.dp,
                        tint = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                },
                titleTrailing = {
                    if (notice.unread) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MochiTheme.colorScheme.primary),
                        )
                    }
                },
                chevron = true,
                onClick = { onMessage("官方消息详情将在后续版本开放") },
            )
        }
    }
}

@Composable
private fun ChatList(onMessage: (String) -> Unit) {
    MochiListSection {
        Conversations.forEach { conversation ->
            MochiListRow(
                title = conversation.user.name,
                subtitle = conversation.preview,
                leading = {
                    MofukeyAvatar(
                        size = 46.dp,
                        frame = conversation.user.frame,
                        imageRes = conversation.user.avatarRes,
                        initial = conversation.user.name,
                        contentDescription = "${conversation.user.name}的头像",
                    )
                },
                titleTrailing = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (conversation.user.nameMark != NameMark.None) {
                            NameMarkBadge(conversation.user.nameMark)
                        }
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
                            MochiBadge(conversation.unread.toString())
                        }
                    }
                },
                onClick = { onMessage("与 ${conversation.user.name} 的聊天将在后续版本开放") },
            )
        }
    }
}
