package com.mofukey

data class SocialUser(
    val id: String,
    val handle: String = "",
    val name: String,
    val avatarKey: String? = null,
    val avatarPath: String? = null,
    val frame: AvatarFrame = AvatarFrame.None,
    val membership: MemberTier = MemberTier.Free,
    val nameMark: NameMark = NameMark.None,
    val badgeText: String? = null,
    val badgeImagePath: String? = null,
    val title: String? = null,
    val bio: String = "",
    val experience: Int = 0,
    val followers: Int = 0,
    val numericId: Long? = null,
    val registeredAt: String? = null,
)

data class BannerInfo(
    val kicker: String,
    val title: String,
    val imageKey: String,
)

data class FeedPost(
    val id: String,
    val user: SocialUser,
    val boardId: String,
    val time: String,
    val text: String,
    val imageKey: String? = null,
    val videoKey: String? = null,
    val videoDuration: String? = null,
    val media: List<MediaItem> = emptyList(),
    val ipLocation: String = "浙江",
    val likes: Int,
    val comments: Int,
    val shares: Int,
)

data class BoardInfo(
    val id: String,
    val name: String,
    val description: String,
    val members: String,
    val posts: String,
    val imageKey: String,
    val updatedAt: Long = 0L,
)

data class ConversationInfo(
    val user: SocialUser,
    val preview: String,
    val time: String,
    val unread: Int = 0,
    val pinned: Boolean = false,
    val muted: Boolean = false,
)

internal val LinZhixia = SocialUser(
    id = "linzhixia",
    handle = "linzhixia",
    name = "林知夏",
    avatarKey = "avatar_1",
    frame = AvatarFrame.Ocean,
    membership = MemberTier.Annual,
    nameMark = NameMark.Moon,
    title = "城市漫游者",
    bio = "喜欢城市漫游、海边和把日常拍成故事。",
    experience = 1280,
    followers = 2380,
    numericId = 2L,
    registeredAt = "2019-03-18",
)

internal val ZhouYuan = SocialUser(
    id = "zhouyuan",
    handle = "zhouyuan",
    name = "周予安",
    avatarKey = "avatar_2",
    frame = AvatarFrame.Gold,
    membership = MemberTier.Monthly,
    nameMark = NameMark.Paw,
    title = "故事收藏家",
    bio = "水边的木栈道、旧相机，还有慢慢发生的故事。",
    experience = 420,
    followers = 1360,
    numericId = 3L,
    registeredAt = "2021-07-02",
)

internal val MochiOfficial = SocialUser(
    id = "mochi",
    handle = "mochi",
    name = "Mochi 编辑部",
    avatarKey = "avatar_3",
    frame = AvatarFrame.Neon,
    membership = MemberTier.Annual,
    nameMark = NameMark.Star,
    title = "官方账号",
    bio = "Mofukey 官方更新与社区公告。",
    experience = 2860,
    followers = 12600,
    numericId = 4L,
    registeredAt = "2026-01-01",
)

internal val SampleUsers = listOf(LinZhixia, ZhouYuan, MochiOfficial)

internal val Banners = listOf(
    BannerInfo("本周精选", "把海风装进口袋", "post_1"),
    BannerInfo("城市漫游", "灯火与晚风", "post_4"),
    BannerInfo("摄影计划", "周末去看世界", "post_video"),
)

internal val SampleFeed = listOf(
    FeedPost(
        id = "post-beach",
        user = LinZhixia,
        boardId = "travel",
        time = "12 分钟前",
        text = "傍晚沿着海岸线走了一段，浪声把一整天的嘈杂都慢慢盖过去了。\n\n**今天最喜欢的瞬间**：浪退下去以后，沙滩上留下了一层金色的光。",
        imageKey = "post_1",
        likes = 328,
        comments = 42,
        shares = 12,
    ),
    FeedPost(
        id = "post-dock",
        user = ZhouYuan,
        boardId = "sea",
        time = "38 分钟前",
        text = "水边的木栈道很适合发呆。风不大，云很远，时间也慢了下来。",
        imageKey = "post_2",
        likes = 216,
        comments = 27,
        shares = 8,
    ),
    FeedPost(
        id = "post-video",
        user = MochiOfficial,
        boardId = "city",
        time = "1 小时前",
        text = "自由女神像的午后光线记录。城市地标也值得慢慢看。\n\n> 把日常拍成风景，是这周的小练习。",
        videoKey = "post_video",
        videoDuration = "01:24",
        ipLocation = "浙江",
        likes = 642,
        comments = 86,
        shares = 35,
    ),
    FeedPost(
        id = "post-night",
        user = LinZhixia,
        boardId = "city",
        time = "昨天 22:40",
        text = "夜晚的桥和水面把光拉得很长。散步到不想回家。",
        imageKey = "post_4",
        likes = 184,
        comments = 19,
        shares = 5,
    ),
    FeedPost(
        id = "post-gallery-10",
        user = ZhouYuan,
        boardId = "travel",
        time = "3 小时前",
        text = "一组旅行途中的图片、视频和 GIF 混排。顺序就是拍摄顺序，超过九张的部分会在查看器里继续浏览。",
        media = sampleGalleryMedia("gallery10", 10),
        ipLocation = "江苏",
        likes = 536,
        comments = 47,
        shares = 21,
    ),
    FeedPost(
        id = "post-gallery-20",
        user = LinZhixia,
        boardId = "daily",
        time = "今天 09:20",
        text = "二十个媒体单元的九宫格测试：前九个正常展示，第九格保留真实缩略图并显示 +11。",
        media = sampleGalleryMedia("gallery20", 20),
        ipLocation = "上海",
        likes = 728,
        comments = 63,
        shares = 32,
    ),
)

internal val Boards = listOf(
    BoardInfo(
        id = "travel",
        name = "旅行与摄影",
        description = "分享路上的风景、城市漫游和拍照心得。",
        members = "12.8 万",
        posts = "3.6 万",
        imageKey = "post_3",
        updatedAt = 1L,
    ),
    BoardInfo(
        id = "city",
        name = "城市漫游",
        description = "从街角到夜景，一起发现城市里被忽略的光。",
        members = "8.4 万",
        posts = "2.1 万",
        imageKey = "post_4",
        updatedAt = 4L,
    ),
    BoardInfo(
        id = "daily",
        name = "日常片段",
        description = "记录普通一天里值得被留下的小片段。",
        members = "6.2 万",
        posts = "1.8 万",
        imageKey = "post_5",
        updatedAt = 2L,
    ),
    BoardInfo(
        id = "sea",
        name = "去看海",
        description = "海岸线、风声和日落，收集所有关于海的时刻。",
        members = "5.7 万",
        posts = "9,460",
        imageKey = "post_1",
        updatedAt = 3L,
    ),
)

internal val DefaultDynamicNotices = listOf(
    DynamicNotice(
        id = "notice-lin-1",
        authorId = "linzhixia",
        postId = "post-beach",
        title = "林知夏 更新了动态",
        summary = "傍晚沿着海岸线走了一段，浪声把一整天的嘈杂都慢慢盖过去了。",
        timeLabel = "12 分钟前",
    ),
    DynamicNotice(
        id = "notice-lin-2",
        authorId = "linzhixia",
        postId = "post-night",
        title = "你追更的 林知夏 有新内容",
        summary = "夜晚的桥和水面把光拉得很长。散步到不想回家。",
        timeLabel = "昨天 22:40",
    ),
    DynamicNotice(
        id = "notice-system-1",
        title = "Mofukey 更新公告",
        summary = "新的主题、液态玻璃和动态编辑体验已经上线。",
        timeLabel = "今天 09:30",
        system = true,
    ),
)

internal val Conversations = listOf(
    ConversationInfo(
        user = LinZhixia,
        preview = "今晚的风很适合散步。",
        time = "21:18",
        unread = 2,
    ),
    ConversationInfo(
        user = ZhouYuan,
        preview = "照片收到了，超喜欢！",
        time = "20:42",
    ),
    ConversationInfo(
        user = MochiOfficial,
        preview = "欢迎加入 Mofukey，去看看新的主题吧。",
        time = "昨天",
    ),
)

internal val DefaultChatMessages: Map<String, List<ChatMessage>> = mapOf(
    "linzhixia" to listOf(
        ChatMessage(id = "chat-lin-1", text = "今晚的风很适合散步。", timeLabel = "21:10"),
        ChatMessage(id = "chat-lin-2", text = "要不要一起去看看？", timeLabel = "21:12"),
        ChatMessage(id = "chat-lin-3", text = "好呀，等我把手头的事忙完。", outgoing = true, timeLabel = "21:18"),
    ),
    "zhouyuan" to listOf(
        ChatMessage(id = "chat-zhou-1", text = "照片收到了，超喜欢！", timeLabel = "20:40"),
        ChatMessage(id = "chat-zhou-2", text = "下次再给我留一张。", outgoing = true, timeLabel = "20:42"),
    ),
    "mochi" to listOf(
        ChatMessage(id = "chat-mochi-1", text = "欢迎加入 Mofukey，去看看新的主题吧。", timeLabel = "昨天"),
    ),
)

internal fun MofukeyProfile.toSocialUser(
    avatarPath: String?,
    handle: String = "",
    experience: Int = 0,
    numericId: Long? = null,
    registeredAt: String? = null,
): SocialUser = SocialUser(
    id = "me",
    handle = handle,
    name = displayName,
    avatarPath = avatarPath,
    frame = frame,
    membership = membership,
    nameMark = NameMark.None,
    badgeText = null,
    badgeImagePath = null,
    title = title,
    bio = bio,
    experience = experience,
    numericId = numericId,
    registeredAt = registeredAt,
)

internal fun LocalPost.toFeedPost(
    profile: MofukeyProfile,
    avatarPath: String?,
    experience: Int,
): FeedPost = FeedPost(
    id = id,
    user = profile.toSocialUser(avatarPath, experience = experience),
    boardId = boardId,
    time = timeLabel,
    text = text,
    imageKey = imageKey,
    likes = likes,
    comments = comments,
    shares = shares,
    ipLocation = ipLocation,
)
