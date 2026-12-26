package com.mofukey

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
    val coins: Int = 5200,
    val ownedFrames: Set<String> = setOf(AvatarFrame.None.name),
    val ownedTitles: Set<String> = setOf("Mofukey 居民"),
    val ownedMarks: Set<String> = setOf(NameMark.None.name),
    val ownedMemberships: Set<String> = setOf(MemberTier.Free.name),
)
