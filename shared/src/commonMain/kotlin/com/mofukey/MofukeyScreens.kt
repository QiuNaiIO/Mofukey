package com.mofukey

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiAvatarButton
import ui.feice.mochi.basic.Text
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListLeadingStyle
import ui.feice.mochi.list.MochiListPickerRow
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.list.MochiListSliderRow
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.picker.MochiColorWell
import ui.feice.mochi.picker.MochiSeedPalette
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.theme.MochiGlassStyle
import ui.feice.mochi.theme.MochiGraphicsLevel
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.MochiTopBarStyle
import ui.feice.mochi.theme.PaletteStyle
import ui.feice.mochi.theme.prominent
import kotlin.math.roundToInt

private val AppearanceLabels = persistentListOf("跟随系统", "浅色", "深色")
private val PaletteLabels = persistentListOf("色调点缀", "表现力", "鲜艳", "内容色", "保真", "中性")
private val GlassLabels = persistentListOf("标准", "厚实", "毛玻璃")
private val TopBarLabels = persistentListOf("渐变模糊", "毛玻璃", "实心渐隐", "半透明渐隐")
private val GraphicsLabels = persistentListOf("省电", "平衡", "增强")
private val TabLabelLabels = persistentListOf("完整标签", "仅选中文字", "仅图标")

@Composable
internal fun MeScreen(
    profileState: MofukeyProfileState,
    socialState: MofukeySocialState,
    authState: MofukeyAuthState,
    onOpenTheme: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenMembership: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenStats: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val avatar = rememberProfileImage(profileState.avatarPath)
    val cover = rememberProfileImage(profileState.coverPath)
    val profile = profileState.profile
    var confirmLogout by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    RootPage(title = "我的", contentSpacing = 18.dp) {
        item {
            ProfileHeader(
                avatar = avatar,
                cover = cover,
                frame = profile.frame,
                initial = profile.displayName,
            )
        }
        item {
            ProfileSummary(
                profile = profile,
                accountId = authState.currentHandle,
                experience = socialState.memory.experience,
                isAdmin = authState.isCurrentAdmin,
            )
        }
        item {
            ProfileStatsCard(
                dynamicCount = socialState.memory.localPosts.size,
                followingCount = socialState.memory.followedUsers.size,
                onOpen = onOpenStats,
            )
        }
        item {
            UserLevelCard(experience = socialState.memory.experience)
        }
        item {
            Text(
                text = "更多",
                style = MochiTheme.textStyles.headlineSmall.prominent(),
                color = MochiTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        item {
            MochiListSection(header = "账号") {
                MochiListRow(
                    title = "@${authState.currentHandle.orEmpty()}",
                    subtitle = buildString {
                        append("UID ")
                        append(authState.currentNumericId?.let(::formatNumericUid) ?: "-")
                        append(" · ")
                        append(if (authState.isCurrentAdmin) "管理员" else "普通账号")
                    },
                    leading = { MochiLucideIcon("id-card") },
                    chevron = true,
                    onClick = onOpenSettings,
                )
            }
        }
        item {
            MochiListSection(header = "会员与装扮") {
                MochiListRow(
                    title = "会员",
                    subtitle = "会员状态与权益",
                    leading = { MochiLucideIcon("crown") },
                    chevron = true,
                    onClick = onOpenMembership,
                )
                MochiListRow(
                    title = "主题",
                    subtitle = "颜色、液态玻璃与图形效果",
                    leading = { MochiLucideIcon("palette") },
                    chevron = true,
                    onClick = onOpenTheme,
                )
                MochiListRow(
                    title = "商店",
                    subtitle = "头像框与称号",
                    leading = { MochiLucideIcon("gem") },
                    chevron = true,
                    onClick = onOpenShop,
                )
            }
        }
        item {
            MochiListSection(header = "应用") {
                if (authState.isCurrentAdmin) {
                    MochiListRow(
                        title = "管理后台",
                        subtitle = "$MofukeyBackendDomain/admin",
                        leading = { MochiLucideIcon("shield") },
                        chevron = true,
                        onClick = {
                            runCatching {
                                uriHandler.openUri("https://$MofukeyBackendDomain/admin/")
                            }
                        },
                    )
                }
                MochiListRow(
                    title = "设置",
                    subtitle = "编辑资料、账号与审核",
                    leading = { MochiLucideIcon("settings") },
                    chevron = true,
                    onClick = onOpenSettings,
                )
                MochiListRow(
                    title = "关于",
                    subtitle = "项目介绍与开源鸣谢",
                    leading = { MochiLucideIcon("info") },
                    chevron = true,
                    onClick = onOpenAbout,
                )
                MochiListRow(
                    title = "退出登录",
                    destructive = true,
                    onClick = { confirmLogout = true },
                )
            }
        }
    }

    MochiDialog(
        visible = confirmLogout,
        onDismissRequest = { confirmLogout = false },
        title = "退出当前账号？",
        message = "本机的主题、资料和社交记忆会保留，下一次登录继续使用。",
        actions = persistentListOf(
            MochiDialogAction("取消", MochiDialogActionRole.Cancel),
            MochiDialogAction("退出登录", MochiDialogActionRole.Destructive) {
                confirmLogout = false
                onLogout()
            },
        ),
    )
}

@Composable
private fun ProfileHeader(
    avatar: ImageBitmap?,
    cover: ImageBitmap?,
    frame: AvatarFrame,
    initial: String,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp),
    ) {
        MochiListCard(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(164.dp),
            showDividers = false,
            animateHeight = false,
        ) {
            Box(Modifier.fillMaxSize()) {
                if (cover != null) {
                    Image(
                        bitmap = cover,
                        contentDescription = "我的背景图",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    DefaultCoverArt()
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 12.dp, y = 112.dp)
                .size(104.dp)
                .clip(CircleShape)
                .background(MochiTheme.colorScheme.background)
                .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            MofukeyAvatar(
                size = 96.dp,
                frame = frame,
                image = avatar,
                imageKey = if (avatar == null) "user_avatar" else null,
                initial = initial,
                contentDescription = "我的头像",
            )
        }
    }
}

@Composable
private fun ProfileSummary(
    profile: MofukeyProfile,
    accountId: String?,
    experience: Int,
    isAdmin: Boolean,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = profile.displayName,
                style = MochiTheme.textStyles.headlineSmall.prominent(),
                color = MochiTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(Modifier.width(4.dp))
            TitleBadge(profile.title)
            if (profile.hasMemberBadgeSlot) {
                Spacer(Modifier.width(4.dp))
                ProfileNameBadge(profile)
            }
            Spacer(Modifier.width(4.dp))
            LevelBadge(MofukeyLevels.levelFor(experience))
            if (isAdmin) {
                Spacer(Modifier.width(4.dp))
                AdminBadge()
            }
            if (profile.membership != MemberTier.Free) {
                Spacer(Modifier.width(4.dp))
                MembershipBadge(profile.membership)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "@${accountId?.takeIf { it.isNotBlank() } ?: "mofukey"}",
            style = MochiTheme.textStyles.footnote,
            color = MochiTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = profile.bio,
            style = MochiTheme.textStyles.body,
            color = MochiTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ProfileStatsCard(
    dynamicCount: Int,
    followingCount: Int,
    onOpen: (String) -> Unit,
) {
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
            ProfileStat(label = "动态", value = dynamicCount, onClick = { onOpen("posts") })
            ProfileStat(label = "关注", value = followingCount, onClick = { onOpen("following") })
            ProfileStat(label = "粉丝", value = 128, onClick = { onOpen("followers") })
        }
    }
}

@Composable
private fun RowScope.ProfileStat(label: String, value: Int, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value.toString(),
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
internal fun DefaultCoverArt() {
    val colors = MochiTheme.colorScheme
    Canvas(Modifier.fillMaxSize()) {
        drawRect(color = colors.primaryContainer)
        drawCircle(
            color = colors.tertiaryContainer,
            radius = size.minDimension * 0.52f,
            center = Offset(size.width * 0.86f, size.height * 0.2f),
        )
        drawCircle(
            color = colors.secondaryContainer,
            radius = size.minDimension * 0.38f,
            center = Offset(size.width * 0.12f, size.height * 0.86f),
        )
        drawCircle(
            color = colors.primary.copy(alpha = 0.24f),
            radius = size.minDimension * 0.2f,
            center = Offset(size.width * 0.62f, size.height * 0.72f),
        )
    }
}

@Composable
internal fun MyStatsScreen(
    kind: String,
    profileState: MofukeyProfileState,
    socialState: MofukeySocialState,
    onOpenUser: (String) -> Unit,
    onOpenPost: (String) -> Unit,
) {
    val title = when (kind) {
        "posts" -> "我的动态"
        "following" -> "我的关注"
        "followers" -> "我的粉丝"
        else -> "我的"
    }
    val localPosts = socialState.memory.localPosts
    val followedIds = socialState.memory.followedUsers
    val followingUsers = SampleUsers.filter { it.id in followedIds }
    val followerUsers = SampleUsers

    MochiLazyCompactTitleScaffold(
        title = title,
        navigationIcon = { MochiBackButton() },
        contentSpacing = 16.dp,
    ) {
        when (kind) {
            "posts" -> {
                if (localPosts.isEmpty()) {
                    item {
                        MochiEmptyState(
                            title = "还没有动态",
                            message = "发布第一条动态后会出现在这里。",
                        )
                    }
                } else {
                    item {
                        MochiListSection(header = "共 ${localPosts.size} 条动态") {
                            localPosts.forEach { post ->
                                MochiListRow(
                                    title = Boards.firstOrNull { it.id == post.boardId }?.name ?: "动态",
                                    subtitle = post.text.replace("\n", " ").take(72),
                                    value = post.timeLabel,
                                    leading = { MochiLucideIcon("message-square") },
                                    chevron = true,
                                    onClick = { onOpenPost(post.id) },
                                )
                            }
                        }
                    }
                }
            }

            "following" -> {
                item {
                    MochiListSection(
                        header = "关注 ${followingUsers.size} 人",
                        footer = "这里使用本机演示账号数据，关注关系会随本机操作持久化。",
                    ) {
                        if (followingUsers.isEmpty()) {
                            MochiListRow(
                                title = "还没有关注",
                                subtitle = "到用户主页点击关注。",
                                leading = { MochiLucideIcon("user-round") },
                            )
                        } else {
                            followingUsers.forEach { user ->
                                MochiListRow(
                                    title = user.name,
                                    subtitle = "@${user.handle.ifBlank { user.id }}",
                                    leading = { SocialAvatar(user = user, size = 40.dp) },
                                    chevron = true,
                                    onClick = { onOpenUser(user.id) },
                                )
                            }
                        }
                    }
                }
            }

            "followers" -> {
                item {
                    MochiListSection(
                        header = "粉丝 128 人",
                        footer = "当前展示本地演示粉丝，后续接入后台后使用真实关注关系。",
                    ) {
                        followerUsers.forEach { user ->
                            MochiListRow(
                                title = user.name,
                                subtitle = "@${user.handle.ifBlank { user.id }}",
                                leading = { SocialAvatar(user = user, size = 40.dp) },
                                chevron = true,
                                onClick = { onOpenUser(user.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SettingsScreen(
    profileState: MofukeyProfileState,
    auth: MofukeyAuthState,
    socialState: MofukeySocialState,
    onOpenProfileEdit: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAdmin: () -> Unit,
    onMessage: (String) -> Unit,
    onLogout: () -> Unit,
) {
    var confirmLogout by remember { mutableStateOf(false) }
    var handleDialogOpen by remember { mutableStateOf(false) }
    var handleDraft by remember { mutableStateOf("") }
    var handleError by remember { mutableStateOf<String?>(null) }
    var emailDialogOpen by remember { mutableStateOf(false) }
    var emailDraft by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }

    MochiLazyCompactTitleScaffold(
        title = "设置",
        navigationIcon = { MochiBackButton() },
    ) {
        item {
            MochiListSection(header = "个人资料") {
                MochiListRow(
                    title = "编辑资料",
                    subtitle = "${profileState.profile.displayName} · 头像、背景、显示名称与简介",
                    leading = { MochiLucideIcon("user-round") },
                    chevron = true,
                    onClick = onOpenProfileEdit,
                )
            }
        }
        item {
            MochiListSection(
                header = "账号",
                footer = "账号和密码只保存在当前设备，密码使用本机哈希存储。",
            ) {
                MochiListRow(
                    title = "当前账号",
                    value = auth.currentHandle?.let { "@$it" } ?: "未登录",
                )
                MochiListRow(
                    title = "用户 UID",
                    value = auth.currentNumericId?.let(::formatNumericUid) ?: "-",
                )
                MochiListRow(
                    title = "账号身份",
                    value = if (auth.isCurrentAdmin) "管理员" else "普通用户",
                )
                MochiListRow(
                    title = "登录邮箱",
                    value = auth.currentEmail ?: "未绑定",
                    subtitle = "绑定后可使用邮箱登录",
                    leading = { MochiLucideIcon("mail") },
                    chevron = true,
                    onClick = {
                        emailDraft = auth.currentEmail.orEmpty()
                        emailError = null
                        emailDialogOpen = true
                    },
                )
                MochiListRow(
                    title = "修改用户名",
                    subtitle = "5–15 位字母、数字和下划线；大小写会保留，唯一性不区分大小写",
                    leading = { MochiLucideIcon("at-sign") },
                    chevron = true,
                    onClick = {
                        handleDraft = auth.currentHandle.orEmpty()
                        handleError = null
                        handleDialogOpen = true
                    },
                )
                if (auth.isCurrentAdmin) {
                    MochiListRow(
                        title = "账号管理",
                        subtitle = "${auth.accounts.size} 个账号 · 管理员可停用或调整权限",
                        leading = { MochiLucideIcon("shield") },
                        chevron = true,
                        onClick = onOpenAdmin,
                    )
                }
                MochiListRow(
                    title = "退出登录",
                    destructive = true,
                    onClick = { confirmLogout = true },
                )
            }
        }
        item {
            MochiListSection(
                header = "内容偏好",
                footer = "隐藏、屏蔽和「不感兴趣」会保存在本机，可在这里恢复。",
            ) {
                MochiListRow(
                    title = "恢复隐藏和屏蔽的内容",
                    subtitle = "${socialState.memory.hiddenUsers.size} 个隐藏账号 · ${socialState.memory.blockedUsers.size} 个屏蔽账号",
                    leading = { MochiLucideIcon("eye") },
                    chevron = true,
                    onClick = {
                        socialState.clearContentPreferences()
                        onMessage("已恢复隐藏、屏蔽和不再感兴趣的动态")
                    },
                )
            }
        }
        item {
            MochiListSection(header = "关于") {
                MochiListRow(
                    title = "关于 Mofukey",
                    subtitle = "项目介绍与开源鸣谢",
                    leading = { MochiLucideIcon("info") },
                    chevron = true,
                    onClick = onOpenAbout,
                )
            }
        }
    }

    MochiDialog(
        visible = confirmLogout,
        onDismissRequest = { confirmLogout = false },
        title = "退出当前账号？",
        message = "退出后仍会保留本机主题、资料和动态记忆，下一次登录即可恢复。",
        actions = persistentListOf(
            MochiDialogAction("取消", MochiDialogActionRole.Cancel),
            MochiDialogAction("退出登录", MochiDialogActionRole.Destructive) {
                onLogout()
                onMessage("已退出登录")
            },
        ),
    )
    MochiDialog(
        visible = handleDialogOpen,
        onDismissRequest = { handleDialogOpen = false },
        title = "修改用户名",
        actions = persistentListOf(
            MochiDialogAction("关闭", MochiDialogActionRole.Cancel),
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MochiTextField(
                value = handleDraft,
                onValueChange = {
                    if (it.length <= 15) handleDraft = it
                    handleError = null
                },
                placeholder = "5–15 位字母、数字或下划线",
                maxLength = 15,
                singleLine = true,
                leading = { MochiLucideIcon("at-sign", size = 18.dp) },
            )
            handleError?.let {
                Text(
                    text = it,
                    style = MochiTheme.textStyles.footnote,
                    color = MochiTheme.colorScheme.error,
                )
            }
            MochiButton(
                onClick = {
                    val result = auth.changeHandle(handleDraft)
                    if (result.success) {
                        handleDialogOpen = false
                        handleError = null
                        onMessage(result.message)
                    } else {
                        handleError = result.message
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                style = MochiButtonStyle.Filled,
            ) {
                Text("保存用户名")
            }
        }
    }
    MochiDialog(
        visible = emailDialogOpen,
        onDismissRequest = { emailDialogOpen = false },
        title = "登录邮箱",
        actions = persistentListOf(
            MochiDialogAction("关闭", MochiDialogActionRole.Cancel),
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MochiTextField(
                value = emailDraft,
                onValueChange = {
                    if (it.length <= 100) emailDraft = it
                    emailError = null
                },
                placeholder = "name@example.com（留空可解绑）",
                maxLength = 100,
                singleLine = true,
                leading = { MochiLucideIcon("mail", size = 18.dp) },
            )
            emailError?.let {
                Text(
                    text = it,
                    style = MochiTheme.textStyles.footnote,
                    color = MochiTheme.colorScheme.error,
                )
            }
            MochiButton(
                onClick = {
                    val result = auth.updateEmail(emailDraft)
                    if (result.success) {
                        emailDialogOpen = false
                        emailError = null
                        onMessage(result.message)
                    } else {
                        emailError = result.message
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                style = MochiButtonStyle.Filled,
            ) {
                Text("保存邮箱")
            }
        }
    }
}

@Composable
internal fun AdminAccountsScreen(
    auth: MofukeyAuthState,
    onMessage: (String) -> Unit,
) {
    var selectedUsername by remember { mutableStateOf<String?>(null) }
    val accounts = auth.accounts.sortedBy { it.numericId }
    val selected = accounts.firstOrNull { it.username == selectedUsername }

    if (!auth.isCurrentAdmin) {
        MochiLazyCompactTitleScaffold(
            title = "账号管理",
            navigationIcon = { MochiBackButton() },
        ) {
            item {
                MochiEmptyState(
                    title = "需要管理员权限",
                    message = "只有管理员账号可以进入账号管理。",
                )
            }
        }
        return
    }

    MochiLazyCompactTitleScaffold(
        title = "账号管理",
        navigationIcon = { MochiBackButton() },
        contentSpacing = 16.dp,
    ) {
        item {
            MochiListSection(
                header = "全部账号 · ${accounts.size}",
                footer = "UID 按创建顺序从 00001 开始递增。停用账号保留用户名和 UID，登录会被阻止。",
            ) {
                accounts.forEach { account ->
                    val isSelf = account.username == auth.currentUsername
                    MochiListRow(
                        title = "@${account.handle.ifBlank { account.username }}",
                        subtitle = buildString {
                            append(account.displayName)
                            append(" · UID ")
                            append(formatNumericUid(account.numericId))
                            if (isSelf) append(" · 当前账号")
                            if (account.isAdmin) append(" · 管理员")
                            if (account.disabled) append(" · 已停用")
                        },
                        leading = {
                            MochiLucideIcon(
                                if (account.isAdmin) "shield" else "user-round",
                            )
                        },
                        chevron = true,
                        onClick = { selectedUsername = account.username },
                    )
                }
            }
        }
    }

    selected?.let { account ->
        val isSelf = account.username == auth.currentUsername
        val actions = buildList {
            add(MochiDialogAction("关闭", MochiDialogActionRole.Cancel))
            if (!isSelf) {
                add(
                    MochiDialogAction(
                        label = if (account.disabled) "启用账号" else "停用账号",
                        role = if (account.disabled) {
                            MochiDialogActionRole.Default
                        } else {
                            MochiDialogActionRole.Destructive
                        },
                    ) {
                        val result = auth.setAccountDisabled(account.username, !account.disabled)
                        onMessage(result.message)
                        selectedUsername = null
                    },
                )
                add(
                    MochiDialogAction(
                        label = if (account.isAdmin) "取消管理员" else "设为管理员",
                        role = if (account.isAdmin) {
                            MochiDialogActionRole.Default
                        } else {
                            MochiDialogActionRole.Primary
                        },
                    ) {
                        val result = auth.setAccountAdmin(account.username, !account.isAdmin)
                        onMessage(result.message)
                        selectedUsername = null
                    },
                )
            }
        }
        MochiDialog(
            visible = true,
            onDismissRequest = { selectedUsername = null },
            title = "管理 @${account.handle.ifBlank { account.username }}",
            message = buildString {
                append(account.displayName)
                append(" · UID ")
                append(formatNumericUid(account.numericId))
                if (isSelf) append("\n当前登录账号不能停用或取消管理员。")
            },
            actions = persistentListOf(*actions.toTypedArray()),
        )
    }
}

@Composable
internal fun ThemeScreen(
    settingsState: MofukeySettingsState,
    onMessage: (String) -> Unit,
) {
    val settings = settingsState.settings
    var confirmReset by remember { mutableStateOf(false) }

    MochiLazyCompactTitleScaffold(
        title = "主题",
        navigationIcon = { MochiBackButton() },
    ) {
        item {
            MochiListSection(header = "外观") {
                MochiListPickerRow(
                    title = "外观",
                    options = AppearanceLabels,
                    selectedIndex = settings.colorSchemeMode.appearanceMode.ordinal,
                    onSelect = { index ->
                        val appearance = AppearanceMode.entries[index]
                        settingsState.update { current ->
                            current.copy(
                                colorSchemeMode = colorSchemeModeOf(
                                    appearance = appearance,
                                    wallpaper = current.colorSchemeMode.usesWallpaper,
                                ),
                            )
                        }
                    },
                )
                MochiListRow(
                    title = "使用壁纸取色",
                    subtitle = "Android 12 及以上优先使用系统壁纸色",
                    trailing = {
                        MochiSwitch(
                            checked = settings.colorSchemeMode.usesWallpaper,
                            onCheckedChange = { enabled ->
                                settingsState.update { current ->
                                    current.copy(
                                        colorSchemeMode = colorSchemeModeOf(
                                            appearance = current.colorSchemeMode.appearanceMode,
                                            wallpaper = enabled,
                                        ),
                                    )
                                }
                            },
                        )
                    },
                )
                MochiListRow(
                    title = "深色纯黑背景",
                    subtitle = "只影响深色模式下的页面画布",
                    trailing = {
                        MochiSwitch(
                            checked = settings.pureBlackDark,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(pureBlackDark = enabled) }
                            },
                        )
                    },
                )
            }
        }

        item {
            val wallpaper = settings.colorSchemeMode.usesWallpaper
            MochiListSection(
                header = "主题色",
                footer = if (wallpaper) {
                    "当前跟随壁纸取色；点选任意色块会切换为固定主题色。"
                } else {
                    "最右侧的彩虹色块可以选择任意主题色。"
                },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MochiListDefaults.RowPadding, vertical = 14.dp),
                ) {
                    MochiSeedPalette(
                        selected = if (wallpaper) null else Color(settings.keyColorArgb),
                        onSelect = { color ->
                            settingsState.update {
                                it.copy(
                                    keyColorArgb = color.toArgb(),
                                    colorSchemeMode = it.colorSchemeMode.withoutWallpaper(),
                                )
                            }
                        },
                        style = settings.paletteStyle,
                        custom = true,
                    )
                }
            }
        }

        item {
            MochiListSection(header = "配色算法") {
                MochiListPickerRow(
                    title = "色板风格",
                    options = PaletteLabels,
                    selectedIndex = settings.paletteStyle.ordinal,
                    onSelect = { index ->
                        settingsState.update { it.copy(paletteStyle = PaletteStyle.entries[index]) }
                    },
                )
                MochiListSliderRow(
                    value = settings.contrastLevel,
                    onValueChange = { value ->
                        settingsState.update(persist = false) { it.copy(contrastLevel = value) }
                    },
                    valueRange = -1f..1f,
                    title = "对比度",
                    valueText = formatContrast(settings.contrastLevel),
                    onValueChangeFinished = { settingsState.persist() },
                )
            }
        }

        item {
            MochiListSection(
                header = "液态玻璃",
                footer = "液态玻璃会实时采样背景，功耗高于纯色表面；没有背景来源时会自动回退。",
            ) {
                MochiListRow(
                    title = "启用液态玻璃",
                    subtitle = "用于标签栏、菜单、面板与栏内按钮",
                    trailing = {
                        MochiSwitch(
                            checked = settings.glassEnabled,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(glassEnabled = enabled) }
                            },
                        )
                    },
                )
                MochiListPickerRow(
                    title = "玻璃风格",
                    options = GlassLabels,
                    selectedIndex = settings.glassStyle.ordinal,
                    enabled = settings.glassEnabled,
                    onSelect = { index ->
                        settingsState.update { it.copy(glassStyle = MochiGlassStyle.entries[index]) }
                    },
                )
                MochiListRow(
                    title = "自动适配明暗",
                    subtitle = "根据背后亮度翻转玻璃的明暗",
                    enabled = settings.glassEnabled,
                    trailing = {
                        MochiSwitch(
                            checked = settings.glassAdaptive,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(glassAdaptive = enabled) }
                            },
                            enabled = settings.glassEnabled,
                        )
                    },
                )
                MochiListRow(
                    title = "玻璃染色",
                    subtitle = "关闭时保持中性玻璃",
                    enabled = settings.glassEnabled,
                    trailing = {
                        MochiSwitch(
                            checked = settings.glassTintEnabled,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(glassTintEnabled = enabled) }
                            },
                            enabled = settings.glassEnabled,
                        )
                    },
                )
                if (settings.glassEnabled && settings.glassTintEnabled) {
                    MochiListRow(
                        title = "染色颜色",
                        subtitle = "透明度控制染色层强度",
                        trailing = {
                            MochiColorWell(
                                color = Color(settings.glassTintArgb),
                                onColorChange = { color ->
                                    settingsState.update { it.copy(glassTintArgb = color.toArgb()) }
                                },
                                title = "玻璃染色",
                                supportsAlpha = true,
                            )
                        },
                    )
                }
            }
        }

        item {
            MochiListSection(
                header = "顶栏滚动边缘",
                footer = "内容滚到顶栏下方时使用的模糊或渐隐方式。",
            ) {
                MochiListRow(
                    title = "启用滚动边缘",
                    trailing = {
                        MochiSwitch(
                            checked = settings.scrollEdgeEnabled,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(scrollEdgeEnabled = enabled) }
                            },
                        )
                    },
                )
                MochiListPickerRow(
                    title = "边缘样式",
                    options = TopBarLabels,
                    selectedIndex = settings.scrollEdgeStyle.ordinal,
                    enabled = settings.scrollEdgeEnabled,
                    onSelect = { index ->
                        settingsState.update { it.copy(scrollEdgeStyle = MochiTopBarStyle.entries[index]) }
                    },
                )
            }
        }

        item {
            MochiListSection(
                header = "图形与着色器",
                footer = "更高的图形档位会带来更完整的玻璃与融合效果，也会增加耗电。",
            ) {
                MochiListPickerRow(
                    title = "图形档位",
                    options = GraphicsLabels,
                    selectedIndex = settings.graphicsLevel.ordinal,
                    onSelect = { index ->
                        settingsState.update { it.copy(graphicsLevel = MochiGraphicsLevel.entries[index]) }
                    },
                )
                MochiListRow(
                    title = "GLSL 着色器",
                    subtitle = "允许设备使用自定义玻璃与融合效果",
                    trailing = {
                        MochiSwitch(
                            checked = settings.glslEnabled,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(glslEnabled = enabled) }
                            },
                        )
                    },
                )
                MochiListRow(
                    title = "强制 GLSL 对照",
                    subtitle = "Android 13 及以上用 GLSL 对照 AGSL",
                    enabled = settings.glslEnabled,
                    trailing = {
                        MochiSwitch(
                            checked = settings.forceGlsl,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(forceGlsl = enabled) }
                            },
                            enabled = settings.glslEnabled,
                        )
                    },
                )
                MochiListRow(
                    title = "旧系统完整折射",
                    subtitle = "Android 10–12 的玻璃启用完整折射，功耗更高",
                    trailing = {
                        MochiSwitch(
                            checked = settings.legacyFullLiquidGlass,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(legacyFullLiquidGlass = enabled) }
                            },
                        )
                    },
                )
            }
        }

        item {
            MochiListSection(
                header = "标签栏",
                footer = "自定义底部标签栏的文字样式、宽屏侧栏和切换行为。",
            ) {
                MochiListPickerRow(
                    title = "标签样式",
                    options = TabLabelLabels,
                    selectedIndex = settings.tabLabelMode.ordinal,
                    onSelect = { index ->
                        settingsState.update { it.copy(tabLabelMode = TabLabelMode.entries[index]) }
                    },
                )
                MochiListRow(
                    title = "紧凑布局",
                    subtitle = "降低标签栏高度和每项宽度",
                    trailing = {
                        MochiSwitch(
                            checked = settings.tabCompact,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(tabCompact = enabled) }
                            },
                        )
                    },
                )
                MochiListRow(
                    title = "宽屏自动切换侧栏",
                    subtitle = "宽度达到中等屏幕时改用侧栏",
                    trailing = {
                        MochiSwitch(
                            checked = settings.tabAdaptiveNavigation,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(tabAdaptiveNavigation = enabled) }
                            },
                        )
                    },
                )
                MochiListRow(
                    title = "悬浮侧栏",
                    subtitle = "宽屏侧栏改为居中悬浮容器",
                    enabled = settings.tabAdaptiveNavigation,
                    trailing = {
                        MochiSwitch(
                            checked = settings.tabFloatingRail,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(tabFloatingRail = enabled) }
                            },
                            enabled = settings.tabAdaptiveNavigation,
                        )
                    },
                )
                MochiListRow(
                    title = "滚动时收起标签栏",
                    trailing = {
                        MochiSwitch(
                            checked = settings.tabCollapseOnScroll,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(tabCollapseOnScroll = enabled) }
                            },
                        )
                    },
                )
                MochiListRow(
                    title = "左右滑动切换页面",
                    trailing = {
                        MochiSwitch(
                            checked = settings.tabSwipeEnabled,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(tabSwipeEnabled = enabled) }
                            },
                        )
                    },
                )
                MochiListRow(
                    title = "标签果冻动效",
                    subtitle = "关闭后选中块直接平移",
                    trailing = {
                        MochiSwitch(
                            checked = settings.tabMotionEnabled,
                            onCheckedChange = { enabled ->
                                settingsState.update { it.copy(tabMotionEnabled = enabled) }
                            },
                        )
                    },
                )
            }
        }
        item {
            MochiListSection(
                header = "标签顺序",
                footer = "使用上下按钮调整导航项顺序，布局会立即保存并生效。",
            ) {
                normalizedTabOrder(settings.tabOrder).mapNotNull { key ->
                    MofukeyTab.entries.firstOrNull { it.key == key }
                }.forEachIndexed { index, tab ->
                    MochiListRow(
                        title = tab.label,
                        leading = {
                            MochiLucideIcon(
                                tab.icon,
                                style = if (index == 0) MochiIconStyle.Filled else MochiIconStyle.Outline,
                            )
                        },
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MochiIconButton(
                                    onClick = {
                                        val order = normalizedTabOrder(settings.tabOrder).toMutableList()
                                        if (index > 0) {
                                            val item = order.removeAt(index)
                                            order.add(index - 1, item)
                                            settingsState.update { it.copy(tabOrder = order) }
                                        }
                                    },
                                    enabled = index > 0,
                                    style = MochiButtonStyle.Text,
                                    size = 36.dp,
                                ) {
                                    MochiLucideIcon("arrow-up", size = 18.dp, contentDescription = "上移")
                                }
                                MochiIconButton(
                                    onClick = {
                                        val order = normalizedTabOrder(settings.tabOrder).toMutableList()
                                        if (index < order.lastIndex) {
                                            val item = order.removeAt(index)
                                            order.add(index + 1, item)
                                            settingsState.update { it.copy(tabOrder = order) }
                                        }
                                    },
                                    enabled = index < MofukeyTab.entries.lastIndex,
                                    style = MochiButtonStyle.Text,
                                    size = 36.dp,
                                ) {
                                    MochiLucideIcon("arrow-down", size = 18.dp, contentDescription = "下移")
                                }
                            }
                        },
                    )
                }
                MochiListRow(
                    title = "恢复默认顺序",
                    leading = { MochiLucideIcon("rotate-ccw") },
                    onClick = {
                        settingsState.update { it.copy(tabOrder = defaultTabOrder()) }
                        onMessage("已恢复默认标签顺序")
                    },
                )
            }
        }

        item {
            MochiListSection {
                MochiListRow(
                    title = "恢复默认主题",
                    destructive = true,
                    onClick = { confirmReset = true },
                )
            }
        }
    }

    MochiDialog(
        visible = confirmReset,
        onDismissRequest = { confirmReset = false },
        title = "恢复默认主题？",
        message = "颜色、液态玻璃、顶栏边缘和图形设置都会恢复默认。",
        actions = persistentListOf(
            MochiDialogAction("取消", MochiDialogActionRole.Cancel),
            MochiDialogAction("恢复默认", MochiDialogActionRole.Destructive) {
                settingsState.reset()
                onMessage("已恢复默认主题")
            },
        ),
    )
}

@Composable
internal fun AboutScreen(updateState: MofukeyUpdateState) {
    val version = LocalPlatformAppInfo.current.versionName
    val versionLabel = version.ifBlank { "0.0.0" }
    val uriHandler = LocalUriHandler.current
    val updateClient = LocalPlatformUpdateClient.current
    val scope = rememberCoroutineScope()
    var checkingUpdate by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    val checkForUpdate: () -> Unit = {
        if (!checkingUpdate) {
            checkingUpdate = true
            scope.launch {
                val result = checkMofukeyUpdate(
                    client = updateClient,
                    currentVersion = versionLabel,
                    channel = updateState.channel,
                )
                checkingUpdate = false
                updateResult = result
            }
        }
    }
    val open: (String) -> Unit = { url ->
        runCatching { uriHandler.openUri(url) }
    }
    MochiLazyCompactTitleScaffold(
        title = "关于",
        navigationIcon = { MochiBackButton() },
        contentSpacing = 16.dp,
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MofukeyLogo(size = 136.dp, contentDescription = "Mofukey 项目 logo")
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Mofukey",
                    style = MochiTheme.textStyles.largeTitle,
                    color = MochiTheme.colorScheme.onSurface,
                )
                Text(
                    text = "记录动态，收藏每一次认真聊天",
                    style = MochiTheme.textStyles.subhead.copy(textAlign = TextAlign.Center),
                    color = MochiTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .clip(MochiCapsule)
                        .background(MochiTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (version.isBlank()) "测试版" else "v$version",
                        style = MochiTheme.textStyles.labelSmall,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            val developerAvatar = LocalPlatformImages.current.rememberSampleImage("user_avatar")
            MochiListSection(
                header = "开发者",
                footer = "Mofukey 由秋奈独立开发维护。",
            ) {
                MochiListRow(
                    title = "秋奈",
                    subtitle = "Mofukey 作者",
                    leadingStyle = MochiListLeadingStyle.Tile,
                    leading = {
                        MochiAvatarButton(
                            onClick = { open("https://github.com/QiuNaiIO") },
                            size = 48.dp,
                        ) {
                            if (developerAvatar != null) {
                                Image(
                                    bitmap = developerAvatar,
                                    contentDescription = "秋奈的头像",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize(),
                                )
                            } else {
                                Text(
                                    text = "秋",
                                    style = MochiTheme.textStyles.navTitle.prominent(),
                                )
                            }
                        }
                    },
                )
                MochiListRow(
                    title = "GitHub",
                    subtitle = "QiuNaiIO",
                    leading = { MochiLucideIcon("link") },
                    chevron = true,
                    onClick = { open("https://github.com/QiuNaiIO") },
                )
                MochiListRow(
                    title = "X",
                    subtitle = "https://x.com/Qiunai_520",
                    leading = { MochiLucideIcon("at-sign") },
                    chevron = true,
                    onClick = { open("https://x.com/Qiunai_520") },
                )
                MochiListRow(
                    title = "Telegram",
                    subtitle = "@Qiunai520",
                    leading = { MochiLucideIcon("send") },
                    chevron = true,
                    onClick = { open("https://t.me/Qiunai520") },
                )
            }
        }
        item {
            MochiListSection(
                header = "更新",
                footer = "正式版为补丁号为 0 的版本；预览版包含预发布版本。",
            ) {
                MochiListPickerRow(
                    title = "更新通道",
                    options = persistentListOf("正式版", "预览版"),
                    selectedIndex = updateState.channel.ordinal,
                    onSelect = { index ->
                        updateState.updateChannel(UpdateChannel.entries[index])
                    },
                )
                MochiListRow(
                    title = "自动检查更新",
                    subtitle = "启动应用时检查新版本并提示",
                    trailing = {
                        MochiSwitch(
                            checked = updateState.autoCheck,
                            onCheckedChange = updateState::updateAutoCheck,
                        )
                    },
                )
                MochiListRow(
                    title = "检查更新",
                    subtitle = "当前版本 v$versionLabel",
                    leading = { MochiLucideIcon("refresh-cw") },
                    loading = checkingUpdate,
                    chevron = true,
                    onClick = checkForUpdate,
                )
            }
        }
        item {
            MochiListSection(header = "项目") {
                MochiListRow(
                    title = "Mofukey 仓库",
                    subtitle = "github.com/QiuNaiIO/Mofukey",
                    leading = { MochiLucideIcon("folder") },
                    chevron = true,
                    onClick = { open("https://github.com/QiuNaiIO/Mofukey") },
                )
                MochiListRow(
                    title = "Mochi Compose",
                    subtitle = "github.com/feice11/mochi-compose",
                    leading = { MochiLucideIcon("palette") },
                    chevron = true,
                    onClick = { open("https://github.com/feice11/mochi-compose") },
                )
            }
        }
        item {
            ContributorTanghuluCard()
        }
        item {
            MochiListSection(header = "鸣谢") {
                MochiListRow(
                    title = "Mochi Compose",
                    subtitle = "界面组件与交互",
                    leading = { MochiLucideIcon("layout-grid") },
                )
                MochiListRow(
                    title = "Jetpack Compose / Compose Multiplatform",
                    subtitle = "Android 与桌面共享界面",
                    leading = { MochiLucideIcon("layers") },
                )
                MochiListRow(
                    title = "Lucide",
                    subtitle = "矢量图标",
                    leading = { MochiLucideIcon("sparkles") },
                )
                MochiListRow(
                    title = "kotlinx.serialization",
                    subtitle = "本机状态与记忆持久化",
                    leading = { MochiLucideIcon("database") },
                )
            }
        }
        item {
            Text(
                text = "由秋奈开发 · 记录动态，也收藏每一次认真聊天",
                style = MochiTheme.textStyles.footnote.copy(textAlign = TextAlign.Center),
                color = MochiTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
            )
        }
    }
    updateResult?.let { result ->
        MofukeyUpdateDialog(
            result = result,
            currentVersion = versionLabel,
            channel = updateState.channel,
            onDismiss = { updateResult = null },
            onOpenRelease = open,
        )
    }
}

private fun formatContrast(value: Float): String {
    val rounded = (value * 10f).roundToInt() / 10f
    return if (rounded > 0f) "+$rounded" else rounded.toString()
}
