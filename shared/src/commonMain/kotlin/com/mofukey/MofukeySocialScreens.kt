package com.mofukey

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent
import ui.feice.mochi.theme.emphasized

@Composable
internal fun OfficialMessagesScreen(
    state: MofukeyAppState,
    onMessage: (String) -> Unit,
) {
    val notices = state.social.officialNotices()
    MochiLazyCompactTitleScaffold(
        title = "官方消息",
        navigationIcon = { MochiBackButton() },
        contentSpacing = 16.dp,
    ) {
        if (notices.isEmpty()) {
            item {
                MochiEmptyState(
                    title = "暂时没有官方消息",
                    message = "新的公告会出现在这里。",
                )
            }
        } else {
            item {
                MochiListSection(header = "Mofukey 官方") {
                    notices.forEach { notice ->
                        MochiListRow(
                            title = notice.title,
                            subtitle = notice.summary,
                            value = notice.timeLabel,
                            leading = {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MochiTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    MochiLucideIcon("megaphone", size = 22.dp)
                                }
                            },
                            onClick = { onMessage("已查看「${notice.title}」") },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MembershipScreen(
    profileState: MofukeyProfileState,
    onMessage: (String) -> Unit,
) {
    val profile = profileState.profile
    MochiLazyCompactTitleScaffold(
        title = "会员",
        navigationIcon = { MochiBackButton() },
        contentSpacing = 16.dp,
    ) {
        item {
            MochiListCard(
                showDividers = false,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MochiTheme.colorScheme.primaryContainer,
                                    MochiTheme.colorScheme.tertiaryContainer,
                                ),
                            ),
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MochiLucideIcon(
                        "crown",
                        size = 34.dp,
                        tint = MochiTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = profile.membership.label,
                        style = MochiTheme.textStyles.headlineMedium.prominent(),
                        color = MochiTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "当前会员等级",
                        style = MochiTheme.textStyles.subhead,
                        color = MochiTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.76f),
                    )
                }
            }
        }
        item {
            MochiListSection(header = "会员权益") {
                MochiListRow(
                    title = "专属名字标志",
                    subtitle = "可在编辑资料中设置 emoji、短文字或小图像",
                    leading = { MochiLucideIcon("sparkles") },
                )
                MochiListRow(
                    title = "专属会员徽标",
                    subtitle = "会员标识会显示在个人主页和资料页",
                    leading = { MochiLucideIcon("badge-check") },
                )
                MochiListRow(
                    title = "更多会员玩法",
                    subtitle = "后续会通过活动或新的入口开放",
                    leading = { MochiLucideIcon("gift") },
                )
            }
        }
        item {
            MochiListSection {
                MochiListRow(
                    title = "会员开通与续费",
                    subtitle = "当前版本暂不在商店中展示，后续开放",
                    trailing = {
                        Text(
                            text = "敬请期待",
                            style = MochiTheme.textStyles.footnote,
                            color = MochiTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    onClick = { onMessage("会员开通方式会在后续版本开放") },
                )
            }
        }
    }
}

@Composable
internal fun UserProfileScreen(
    userId: String,
    state: MofukeyAppState,
    onOpenChat: (String) -> Unit,
    onOpenPost: (String) -> Unit,
    onMessage: (String) -> Unit,
) {
    val profile = state.profile.profile
    val social = state.social
    val user = if (userId == "me") {
        profile.toSocialUser(
            avatarPath = state.profile.avatarPath,
            handle = state.auth.currentAccountId.orEmpty(),
            experience = social.memory.experience,
        )
    } else {
        SampleUsers.firstOrNull { it.id == userId }
    }

    if (user == null) {
        MochiLazyCompactTitleScaffold(
            title = "用户",
            navigationIcon = { MochiBackButton() },
        ) {
            item {
                MochiEmptyState(
                    title = "找不到这个用户",
                    message = "TA 可能已经离开了。",
                )
            }
        }
        return
    }

    val isMe = user.id == "me"
    val followed = user.id in social.followedUsers
    val subscribed = user.id in social.subscribedUsers
    val posts = social.allPosts(profile, state.profile.avatarPath).filter { it.user.id == user.id }
    val profileCover = if (isMe) rememberProfileImage(state.profile.coverPath) else null
    val coverKey = when (user.id) {
        "linzhixia" -> "post_1"
        "zhouyuan" -> "post_2"
        "mochi" -> "post_3"
        else -> null
    }

    MochiLazyCompactTitleScaffold(
        title = user.name,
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
                            .height(156.dp),
                    ) {
                        when {
                            profileCover != null -> Image(
                                bitmap = profileCover,
                                contentDescription = "背景",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )

                            coverKey != null -> MofukeyImage(
                                key = coverKey,
                                contentDescription = "背景",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )

                            else -> DefaultCoverArt()
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(y = (-44).dp)
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(MochiTheme.colorScheme.background)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            SocialAvatar(user = user, size = 88.dp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = user.name,
                                    style = MochiTheme.textStyles.headlineSmall.prominent(),
                                    color = MochiTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                user.title?.let { TitleBadge(it) }
                                UserNameBadge(user)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                MembershipBadge(user.membership)
                                UserLevelBadge(user.experience)
                            }
                            Text(
                                text = "@${user.handle.ifBlank { user.id }}",
                                style = MochiTheme.textStyles.footnote,
                                color = MochiTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = user.bio,
                            style = MochiTheme.textStyles.body,
                            color = MochiTheme.colorScheme.onSurfaceVariant,
                        )
                        if (!isMe) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                MochiButton(
                                    onClick = {
                                        if (!followed) {
                                            social.toggleFollow(user.id)
                                            onMessage("已关注 ${user.name}")
                                        } else {
                                            val now = social.toggleSubscribe(user)
                                            onMessage(
                                                if (now) "已追更 ${user.name}" else "已取消追更 ${user.name}",
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    style = if (followed) MochiButtonStyle.Tonal else MochiButtonStyle.Filled,
                                ) {
                                    Text(
                                        when {
                                            !followed -> "关注"
                                            subscribed -> "已追更"
                                            else -> "追更"
                                        },
                                    )
                                }
                                MochiButton(
                                    onClick = { onOpenChat(user.id) },
                                    modifier = Modifier.weight(1f),
                                    style = MochiButtonStyle.Tonal,
                                ) {
                                    Text("私信")
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            MochiListCard(
                showDividers = false,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UserStat("动态", posts.size.toString())
                    UserStat("粉丝", user.followers.toString())
                }
            }
        }
        if (posts.isEmpty()) {
            item {
                MochiEmptyState(
                    title = "还没有动态",
                    message = "TA 还没有发布内容。",
                )
            }
        } else {
            items(posts.size, key = { posts[it].id }) { index ->
                PostCard(
                    post = posts[index],
                    socialState = social,
                    profileState = state.profile,
                    onOpenProfile = { },
                    onOpenPost = { onOpenPost(posts[index].id) },
                    onMessage = onMessage,
                )
            }
        }
    }
}

@Composable
private fun RowScope.UserStat(label: String, value: String) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MochiTheme.textStyles.headlineSmall.prominent(),
            color = MochiTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MochiTheme.textStyles.footnote,
            color = MochiTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun UserLevelCard(experience: Int) {
    val level = MofukeyLevels.levelFor(experience)
    val next = MofukeyLevels.nextThreshold(level)
    MochiListCard(
        showDividers = false,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LevelBadge(level)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "经验 $experience",
                    style = MochiTheme.textStyles.navTitle.emphasized(),
                    color = MochiTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.weight(1f))
                if (next != null) {
                    Text(
                        text = "$experience / $next",
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(MochiCapsule)
                    .background(MochiTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(MofukeyLevels.progress(experience))
                        .fillMaxHeight()
                        .clip(MochiCapsule)
                        .background(MochiTheme.colorScheme.primary),
                )
            }
            Text(
                text = if (next != null) {
                    "距离 LV${level + 1} 还需要 ${(next - experience).coerceAtLeast(0)} 经验"
                } else {
                    "已经达到最高等级"
                },
                style = MochiTheme.textStyles.footnote,
                color = MochiTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun InteractionListScreen(
    kindKey: String,
    onMessage: (String) -> Unit,
) {
    val kind = InteractionKind.entries.firstOrNull { it.key == kindKey }
    MochiLazyCompactTitleScaffold(
        title = kind?.title ?: "互动消息",
        navigationIcon = { MochiBackButton() },
        contentSpacing = 16.dp,
    ) {
        if (kind == null) {
            item {
                MochiEmptyState(
                    title = "没有这条互动",
                    message = "返回消息页重新选择。",
                )
            }
        } else {
            item {
                MochiListSection(header = kind.title) {
                    kind.lines.forEachIndexed { index, line ->
                        MochiListRow(
                            title = line,
                            subtitle = if (index == 0) "刚刚" else "今天",
                            leading = {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MochiTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    MochiLucideIcon(
                                        kind.icon,
                                        size = 20.dp,
                                        tint = MochiTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            },
                            onClick = { onMessage("已查看互动消息") },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PostDetailScreen(
    postId: String,
    state: MofukeyAppState,
    onOpenProfile: (String) -> Unit,
    onMessage: (String) -> Unit,
) {
    val post = state.social
        .allPosts(state.profile.profile, state.profile.avatarPath)
        .firstOrNull { it.id == postId }

    MochiLazyCompactTitleScaffold(
        title = "动态详情",
        navigationIcon = { MochiBackButton() },
        contentSpacing = 14.dp,
    ) {
        if (post == null) {
            item {
                MochiEmptyState(
                    title = "动态不存在",
                    message = "这条动态可能已经被隐藏。",
                )
            }
        } else {
            item {
                PostCard(
                    post = post,
                    socialState = state.social,
                    profileState = state.profile,
                    onOpenProfile = onOpenProfile,
                    onMessage = onMessage,
                )
            }
            val comments = state.social.commentsFor(postId)
            item {
                MochiListSection(header = "回复") {
                    if (comments.isEmpty()) {
                        MochiListRow(
                            title = "还没有回复",
                            subtitle = "点击动态下方的回复图标，写下第一条回复。",
                            leading = { MochiLucideIcon("message-circle") },
                        )
                    } else {
                        comments.forEach { comment ->
                            MochiListRow(
                                title = comment.authorName,
                                subtitle = comment.text,
                                value = comment.timeLabel,
                                leading = { MochiLucideIcon("message-circle") },
                            )
                        }
                    }
                }
            }
        }
    }
}
