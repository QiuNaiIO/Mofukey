package com.mofukey

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal val MofukeyJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

enum class AvatarFrame(val label: String, val price: Int) {
    None("无边框", 0),
    Gold("鎏金", 160),
    Ocean("海蓝", 120),
    Sakura("樱花", 140),
    Neon("霓虹", 200),
}

enum class NameMark(
    val label: String,
    val symbol: String? = null,
    val glyph: String? = null,
    val price: Int = 0,
) {
    None("无标志"),
    Sparkles("星芒", symbol = "✨", price = 80),
    Moon("月牙", symbol = "🌙", price = 60),
    Paw("爪印", symbol = "🐾", price = 90),
    Star("小星标", glyph = "sparkles", price = 120),
}

enum class MemberTier(val label: String, val price: Int) {
    Free("普通用户", 0),
    Monthly("月度会员", 300),
    Annual("年度会员", 680),
}

data class ShopTitle(val name: String, val price: Int)

val ShopTitles = listOf(
    ShopTitle("Mofukey 居民", 0),
    ShopTitle("城市漫游者", 100),
    ShopTitle("故事收藏家", 180),
    ShopTitle("夜猫子", 120),
    ShopTitle("温柔观察员", 160),
)

data class MofukeyProfile(
    val displayName: String = "秋奈",
    val bio: String = "在 Mofukey 记录风景，也收藏每一次认真聊天。",
    val frame: AvatarFrame = AvatarFrame.None,
    val title: String = "Mofukey 居民",
    val membership: MemberTier = MemberTier.Free,
    val nameMark: NameMark = NameMark.None,
    val nameBadgeText: String = "",
    val nameBadgeImagePath: String? = null,
    val coins: Int = 5200,
    val ownedFrames: Set<String> = setOf(AvatarFrame.None.name),
    val ownedTitles: Set<String> = setOf("Mofukey 居民"),
    val ownedMarks: Set<String> = setOf(NameMark.None.name),
    val ownedMemberships: Set<String> = setOf(MemberTier.Free.name),
)

val MofukeyProfile.hasMemberBadgeSlot: Boolean
    get() = membership != MemberTier.Free

@Serializable
data class AuthAccount(
    val username: String,
    val passwordHash: String,
    /** 旧版本保留字段，仅为读取历史数据。 */
    val accountId: String = "",
    val displayName: String = "",
    /** 邮箱登录用地址，仅保存小写值。 */
    val email: String = "",
    val numericId: Long = 0L,
    /** 对外展示的 @用户名，和登录名分开以兼容历史账号。 */
    val handle: String = "",
    val isAdmin: Boolean = false,
    val disabled: Boolean = false,
)

@Serializable
data class AuthMemory(
    val accounts: List<AuthAccount> = emptyList(),
    val session: String? = null,
    val uidSchema: Int = 0,
)

@Serializable
data class LocalPost(
    val id: String,
    val boardId: String,
    val text: String,
    val imageKey: String? = null,
    val timeLabel: String = "刚刚",
    val ipLocation: String = "浙江",
    val likes: Int = 0,
    val comments: Int = 0,
    val shares: Int = 0,
)

@Serializable
data class DynamicNotice(
    val id: String,
    val authorId: String? = null,
    val postId: String? = null,
    val title: String,
    val summary: String,
    val timeLabel: String,
    val system: Boolean = false,
)

@Serializable
data class LocalComment(
    val id: String,
    val authorName: String,
    val text: String,
    val attachments: List<ChatAttachment> = emptyList(),
    val timeLabel: String = "刚刚",
    val likes: Int = 0,
)

@Serializable
data class ChatAttachment(
    val id: String,
    val kind: ResourceKind,
    val path: String,
    val displayName: String,
)

@Serializable
data class ChatMessage(
    val id: String,
    val text: String = "",
    val outgoing: Boolean = false,
    val timeLabel: String = "刚刚",
    val attachments: List<ChatAttachment> = emptyList(),
    val replyToSender: String? = null,
    val replyToText: String? = null,
    val reactionIndex: Int = -1,
)

object MofukeyLevels {
    private val thresholds = listOf(0, 10, 50, 200, 500, 1000, 2000)

    fun levelFor(experience: Int): Int =
        thresholds.indexOfLast { experience >= it }.coerceAtLeast(0)

    fun nextThreshold(level: Int): Int? = thresholds.getOrNull(level + 1)

    fun progress(experience: Int): Float {
        val level = levelFor(experience)
        val current = thresholds[level]
        val next = thresholds.getOrNull(level + 1) ?: return 1f
        return ((experience - current).toFloat() / (next - current).toFloat()).coerceIn(0f, 1f)
    }

    fun levelRange(level: Int): IntRange {
        val start = thresholds.getOrElse(level) { 0 }
        val end = thresholds.getOrNull(level + 1) ?: return start..Int.MAX_VALUE
        return start until end
    }
}

@Serializable
data class SocialMemory(
    val joinedBoards: Set<String> = setOf("travel"),
    val followedUsers: Set<String> = setOf("linzhixia"),
    val subscribedUsers: Set<String> = setOf("linzhixia"),
    val localPosts: List<LocalPost> = emptyList(),
    val notices: List<DynamicNotice> = emptyList(),
    val comments: Map<String, List<LocalComment>> = emptyMap(),
    val experience: Int = 36,
    val hiddenUsers: Set<String> = emptySet(),
    val blockedUsers: Set<String> = emptySet(),
    val uninterestedPosts: Set<String> = emptySet(),
    val likedPosts: Set<String> = emptySet(),
    val repostedPosts: Set<String> = emptySet(),
    val repostComments: Map<String, String> = emptyMap(),
    val repostAttachments: Map<String, List<ChatAttachment>> = emptyMap(),
    val favoritedPosts: Set<String> = emptySet(),
    val userRemarks: Map<String, String> = emptyMap(),
    val reportedUsers: Set<String> = emptySet(),
    val reportedPosts: Set<String> = emptySet(),
    val userReportReasons: Map<String, String> = emptyMap(),
    val postReportReasons: Map<String, String> = emptyMap(),
    val draftText: String = "",
    val draftBoardId: String? = null,
    val chatMessages: Map<String, List<ChatMessage>> = emptyMap(),
    val chatSequence: Int = 0,
    val pinnedChats: Set<String> = emptySet(),
    val mutedChats: Set<String> = emptySet(),
    val chatUnreadOverrides: Map<String, Int> = emptyMap(),
    val postSequence: Int = 0,
)

@Serializable
data class ProfileReviewDraft(
    val avatarPath: String? = null,
    val coverPath: String? = null,
    val badgeText: String? = null,
    val badgeImagePath: String? = null,
)
