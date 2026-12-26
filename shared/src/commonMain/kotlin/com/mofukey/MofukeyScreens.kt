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
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListPickerRow
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.list.MochiListSliderRow
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.picker.MochiColorWell
import ui.feice.mochi.picker.MochiSeedPalette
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
    onOpenTheme: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val avatar = rememberProfileImage(profileState.avatarPath)
    val cover = rememberProfileImage(profileState.coverPath)
    val profile = profileState.profile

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
            ProfileSummary(profile)
        }
        item {
            ProfileStatsCard(
                dynamicCount = socialState.memory.localPosts.size,
                followingCount = socialState.memory.followedUsers.size,
            )
        }
        item {
            MochiListSection(header = "导航") {
                MochiListRow(
                    title = "主题",
                    subtitle = "颜色、液态玻璃与图形效果",
                    leading = { MochiLucideIcon("palette") },
                    chevron = true,
                    onClick = onOpenTheme,
                )
                MochiListRow(
                    title = "商店",
                    subtitle = "头像框、称号与会员",
                    leading = { MochiLucideIcon("gem") },
                    chevron = true,
                    onClick = onOpenShop,
                )
                MochiListRow(
                    title = "设置",
                    subtitle = "编辑资料、账号与审核",
                    leading = { MochiLucideIcon("settings") },
                    chevron = true,
                    onClick = onOpenSettings,
                )
                MochiListRow(
                    title = "关于",
                    subtitle = "项目介绍与人员名单",
                    leading = { MochiLucideIcon("info") },
                    chevron = true,
                    onClick = onOpenAbout,
                )
            }
        }
    }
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
                .offset(x = 0.dp, y = 112.dp)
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
                initial = initial,
                contentDescription = "我的头像",
            )
        }
    }
}

@Composable
private fun ProfileSummary(profile: MofukeyProfile) {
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
            if (
                profile.hasMemberBadgeSlot &&
                (profile.nameBadgeText.isNotBlank() || profile.nameBadgeImagePath != null)
            ) {
                Spacer(Modifier.width(4.dp))
                ProfileNameBadge(profile)
            }
            if (profile.membership != MemberTier.Free) {
                Spacer(Modifier.width(8.dp))
                MembershipBadge(profile.membership)
            }
        }
        Spacer(Modifier.height(6.dp))
        TitleBadge(profile.title)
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
            ProfileStat(label = "动态", value = dynamicCount)
            ProfileStat(label = "关注", value = followingCount)
            ProfileStat(label = "粉丝", value = 128)
        }
    }
}

@Composable
private fun RowScope.ProfileStat(label: String, value: Int) {
    Column(
        modifier = Modifier.weight(1f),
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
internal fun SettingsScreen(
    profileState: MofukeyProfileState,
    auth: MofukeyAuthState,
    onOpenProfileEdit: () -> Unit,
    onOpenAbout: () -> Unit,
    onMessage: (String) -> Unit,
    onLogout: () -> Unit,
) {
    var confirmLogout by remember { mutableStateOf(false) }

    MochiLazyCompactTitleScaffold(
        title = "设置",
        navigationIcon = { MochiBackButton() },
    ) {
        item {
            MochiListSection(header = "个人资料") {
                MochiListRow(
                    title = "编辑资料",
                    subtitle = "${profileState.profile.displayName} · 头像、背景、昵称、简介与名字标志",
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
                    value = auth.currentUsername ?: "未登录",
                )
                MochiListRow(
                    title = "退出登录",
                    destructive = true,
                    onClick = { confirmLogout = true },
                )
            }
        }
        item {
            MochiListSection(header = "关于") {
                MochiListRow(
                    title = "关于 Mofukey",
                    subtitle = "项目介绍与人员名单",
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
internal fun AboutScreen() {
    MochiLazyCompactTitleScaffold(
        title = "关于",
        navigationIcon = { MochiBackButton() },
    ) {
        item {
            MochiListSection(
                header = "项目介绍",
                footer = "项目仓库：github.com/QiuNaiIO/Mofukey",
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MochiListDefaults.RowPadding, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Mofukey",
                        style = MochiTheme.textStyles.largeTitle,
                        color = MochiTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "一个基于 Mochi Compose 构建的移动端社区客户端。" +
                            "当前已接入主页、圈子、消息、我的四栏导航，" +
                            "提供 Markdown 动态、轮播、圈子板块、动态与聊天提醒，" +
                            "并支持注册登录、主题配色、液态玻璃、会员装扮、资料审核和本机记忆。",
                        style = MochiTheme.textStyles.body,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            StaffTiltCard()
        }
    }
}

@Composable
private fun StaffTiltCard() {
    val tilt = LocalPlatformTilt.current.rememberTilt()
    val tertiaryContainer = MochiTheme.colorScheme.tertiaryContainer
    MochiListCard(
        showDividers = false,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationX = -tilt.y * 10f
                rotationY = tilt.x * 10f
                cameraDistance = 12f * density
                transformOrigin = TransformOrigin.Center
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MochiTheme.colorScheme.primaryContainer),
        ) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = size.minDimension * 0.42f,
                    center = Offset(size.width * 0.92f, size.height * 0.08f),
                )
                drawCircle(
                    color = tertiaryContainer.copy(alpha = 0.72f),
                    radius = size.minDimension * 0.32f,
                    center = Offset(size.width * 0.06f, size.height * 0.98f),
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "人员名单",
                    style = MochiTheme.textStyles.headlineSmall.prominent(),
                    color = MochiTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "转动手机，开发团队卡片会跟随方向倾斜。",
                    style = MochiTheme.textStyles.footnote,
                    color = MochiTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    DeveloperPortrait(
                        name = "秋奈",
                        role = "发起与开发",
                        avatarKey = "avatar_1",
                        frame = AvatarFrame.Gold,
                    )
                    DeveloperPortrait(
                        name = "Mochi Compose",
                        role = "组件与设计",
                        avatarKey = "avatar_2",
                        frame = AvatarFrame.Ocean,
                    )
                    DeveloperPortrait(
                        name = "Lucide",
                        role = "图标支持",
                        avatarKey = "avatar_3",
                        frame = AvatarFrame.Sakura,
                    )
                }
            }
        }
    }
}

@Composable
private fun DeveloperPortrait(
    name: String,
    role: String,
    avatarKey: String,
    frame: AvatarFrame,
) {
    Column(
        modifier = Modifier.width(104.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MofukeyAvatar(
            size = 66.dp,
            frame = frame,
            imageKey = avatarKey,
            initial = name,
            contentDescription = "$name 的原型头像",
        )
        Text(
            text = name,
            style = MochiTheme.textStyles.navTitle.prominent(),
            color = MochiTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
        Text(
            text = role,
            style = MochiTheme.textStyles.footnote,
            color = MochiTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
            maxLines = 1,
        )
    }
}

private fun formatContrast(value: Float): String {
    val rounded = (value * 10f).roundToInt() / 10f
    return if (rounded > 0f) "+$rounded" else rounded.toString()
}
