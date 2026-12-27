package com.mofukey

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.MochiBarButton
import ui.feice.mochi.basic.MochiChip
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

@Composable
internal fun ShopScreen(
    profileState: MofukeyProfileState,
    onMessage: (String) -> Unit,
) {
    val profile = profileState.profile
    val avatar = rememberProfileImage(profileState.avatarPath)

    MochiLazyCompactTitleScaffold(
        title = "商店",
        navigationIcon = { MochiBackButton() },
    ) {
        item {
            MochiListSection(
                header = "我的装扮",
                footer = "可用金币 ${profile.coins}。金币、头像框和称号为本地演示数据；会员入口已移到「更多 → 会员」。",
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MochiListDefaults.RowPadding, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MofukeyAvatar(
                        size = 64.dp,
                        frame = profile.frame,
                        image = avatar,
                        imageKey = if (avatar == null) "user_avatar" else null,
                        initial = profile.displayName,
                        contentDescription = "当前头像",
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.displayName,
                                style = MochiTheme.textStyles.navTitle.prominent(),
                                color = MochiTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Spacer(Modifier.width(4.dp))
                            TitleBadge(profile.title)
                            Spacer(Modifier.width(4.dp))
                            ProfileNameBadge(profile)
                        }
                        Text(
                            text = profile.bio,
                            style = MochiTheme.textStyles.subhead,
                            color = MochiTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        item {
            MochiListSection(header = "头像框") {
                AvatarFrame.entries.forEach { frame ->
                    val owned = frame.name in profile.ownedFrames
                    val equipped = profile.frame == frame
                    ShopItemRow(
                        title = frame.label,
                        owned = owned,
                        equipped = equipped,
                        price = frame.price,
                        onClick = {
                            when {
                                equipped -> onMessage("当前已佩戴「${frame.label}」")
                                owned -> {
                                    profileState.updateProfile { it.copy(frame = frame) }
                                    onMessage("已佩戴「${frame.label}」")
                                }

                                profile.coins >= frame.price -> {
                                    profileState.updateProfile {
                                        it.copy(
                                            coins = it.coins - frame.price,
                                            ownedFrames = it.ownedFrames + frame.name,
                                            frame = frame,
                                        )
                                    }
                                    onMessage("已购买并佩戴「${frame.label}」")
                                }

                                else -> onMessage("金币不足")
                            }
                        },
                    )
                }
            }
        }

        item {
            MochiListSection(header = "称号") {
                ShopTitles.forEach { item ->
                    val owned = item.name in profile.ownedTitles
                    val equipped = profile.title == item.name
                    ShopItemRow(
                        title = item.name,
                        owned = owned,
                        equipped = equipped,
                        price = item.price,
                        onClick = {
                            when {
                                equipped -> onMessage("当前称号已是「${item.name}」")
                                owned -> {
                                    profileState.updateProfile { it.copy(title = item.name) }
                                    onMessage("已佩戴称号「${item.name}」")
                                }

                                profile.coins >= item.price -> {
                                    profileState.updateProfile {
                                        it.copy(
                                            coins = it.coins - item.price,
                                            ownedTitles = it.ownedTitles + item.name,
                                            title = item.name,
                                        )
                                    }
                                    onMessage("已购买并佩戴称号「${item.name}」")
                                }

                                else -> onMessage("金币不足")
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopItemRow(
    title: String,
    owned: Boolean,
    equipped: Boolean,
    price: Int,
    onClick: () -> Unit,
) {
    MochiListRow(
        title = title,
        subtitle = when {
            equipped -> "使用中"
            owned -> "已拥有"
            else -> "需要 $price 金币"
        },
        trailing = {
            MochiChip(
                label = when {
                    equipped -> "使用中"
                    owned -> "使用"
                    else -> "$price 金币"
                },
                selected = equipped,
                showCheck = equipped,
                onClick = onClick,
            )
        },
    )
}

@Composable
internal fun ProfileEditScreen(
    authState: MofukeyAuthState,
    profileState: MofukeyProfileState,
    onOpenShop: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val profile = profileState.profile
    val pending = profileState.pendingReview
    val imagePicker = LocalProfileImagePicker.current
    val member = profile.hasMemberBadgeSlot

    var nickname by rememberSaveable(profile.displayName) { mutableStateOf(profile.displayName) }
    var bio by rememberSaveable(profile.bio) { mutableStateOf(profile.bio) }
    var avatarPath by remember(pending, profileState.avatarPath) {
        mutableStateOf(if (pending != null) pending.avatarPath else profileState.avatarPath)
    }
    var coverPath by remember(pending, profileState.coverPath) {
        mutableStateOf(if (pending != null) pending.coverPath else profileState.coverPath)
    }
    val avatarImage = rememberProfileImage(avatarPath)
    val coverImage = rememberProfileImage(coverPath)

    MochiLazyCompactTitleScaffold(
        title = "编辑资料",
        navigationIcon = { MochiBackButton() },
        actions = {
            MochiBarButton(
                text = "提交",
                onClick = {
                    val trimmedName = nickname.trim()
                    val trimmedBio = bio.trim()
                    val visualChanged = avatarPath != profileState.avatarPath ||
                        coverPath != profileState.coverPath
                    val nameResult = authState.updateDisplayName(trimmedName)
                    if (!nameResult.success) {
                        onMessage(nameResult.message)
                    } else {
                        profileState.updateProfile {
                            it.copy(
                                displayName = trimmedName.ifBlank { authState.currentUsername.orEmpty() },
                                bio = trimmedBio,
                            )
                        }
                        if (visualChanged) {
                            profileState.submitReview(
                                ProfileReviewDraft(
                                    avatarPath = avatarPath,
                                    coverPath = coverPath,
                                    badgeText = "",
                                    badgeImagePath = null,
                                ),
                            )
                            onMessage("资料已保存，头像 / 背景已提交审核")
                        } else {
                            onMessage("个人资料已保存")
                        }
                    }
                },
                navId = "profile.save",
            )
        },
        contentSpacing = 16.dp,
    ) {
        if (pending != null) {
            item {
                MochiListSection {
                    MochiListRow(
                        title = "资料审核中",
                        subtitle = "头像和背景会在审核通过后生效。",
                        leading = { MochiLucideIcon("shield") },
                    )
                }
            }
        }

        item {
            MochiListCard(
                showDividers = false,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(118.dp),
                    ) {
                        if (coverImage != null) {
                            Image(
                                bitmap = coverImage,
                                contentDescription = "背景预览",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            DefaultCoverArt()
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MofukeyAvatar(
                            size = 68.dp,
                            frame = profile.frame,
                            image = avatarImage,
                            imageKey = if (avatarImage == null) "user_avatar" else null,
                            initial = nickname,
                            contentDescription = "头像预览",
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = nickname.ifBlank { "未命名" },
                                    style = MochiTheme.textStyles.navTitle.prominent(),
                                    color = MochiTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.width(4.dp))
                                TitleBadge(profile.title)
                                if (member) {
                                    Spacer(Modifier.width(4.dp))
                                    ProfileNameBadge(profile)
                                }
                            }
                            Text(
                                text = "@${authState.currentUsername.orEmpty()}",
                                style = MochiTheme.textStyles.footnote,
                                color = MochiTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        item {
            MochiListSection(header = "用户名", footer = "用户名以 @ 开头，5–15 位，只能使用字母、数字和下划线。") {
                MochiListRow(
                    title = "用户名",
                    value = "@${authState.currentUsername.orEmpty()}",
                )
            }
        }

        item {
            MochiListSection(
                header = "头像与背景",
                footer = "提交后进入审核，审核通过后才会替换公开显示的头像和背景。",
            ) {
                MochiListRow(
                    title = "更换头像",
                    leading = { MochiLucideIcon("user-round") },
                    chevron = true,
                    onClick = {
                        imagePicker.pick(ProfileImageKind.Avatar) { result ->
                            when (result) {
                                is ProfileImagePickResult.Picked -> avatarPath = result.path
                                ProfileImagePickResult.Cancelled -> Unit
                                ProfileImagePickResult.Failed -> onMessage("头像读取失败，请换一张图片")
                            }
                        }
                    },
                )
                MochiListRow(
                    title = "更换背景图",
                    leading = { MochiLucideIcon("image") },
                    chevron = true,
                    onClick = {
                        imagePicker.pick(ProfileImageKind.Cover) { result ->
                            when (result) {
                                is ProfileImagePickResult.Picked -> coverPath = result.path
                                ProfileImagePickResult.Cancelled -> Unit
                                ProfileImagePickResult.Failed -> onMessage("背景图读取失败，请换一张图片")
                            }
                        }
                    },
                )
                MochiListRow(
                    title = "恢复默认头像和背景",
                    enabled = avatarPath != null || coverPath != null,
                    onClick = {
                        avatarPath = null
                        coverPath = null
                        onMessage("已选择默认头像和背景，提交后进入审核")
                    },
                )
            }
        }

        item {
            MochiListSection(
                header = "会员标识",
                footer = "获取会员后会自动显示官方标识，不再使用自定义文字或小图像。",
            ) {
                if (member) {
                    MochiListRow(
                        title = "官方会员标识",
                        subtitle = "已自动显示在名字旁边",
                        leading = { MochiLucideIcon("badge-check") },
                    )
                } else {
                    MochiListRow(
                        title = "官方会员标识",
                        subtitle = "开通会员后自动显示",
                        leading = { MochiLucideIcon("crown") },
                        chevron = true,
                        onClick = onOpenShop,
                    )
                }
            }
        }

        item {
            MochiListSection(header = "显示名称（昵称）", footer = "最多 50 个字符，支持中文、英文、数字、空格、符号和 Emoji；昵称可以重复。") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MochiListDefaults.RowPadding, vertical = 14.dp),
                ) {
                    MochiTextField(
                        value = nickname,
                        onValueChange = { if (it.length <= 50) nickname = it },
                        placeholder = "输入昵称",
                        maxLength = 50,
                        singleLine = true,
                    )
                }
            }
        }

        item {
            MochiListSection(
                header = "个人简介",
                footer = "最多 80 个字符。",
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MochiListDefaults.RowPadding, vertical = 14.dp),
                ) {
                    MochiTextField(
                        value = bio,
                        onValueChange = { if (it.length <= 80) bio = it },
                        placeholder = "介绍一下自己",
                        maxLength = 80,
                        singleLine = false,
                        maxLines = 4,
                    )
                }
            }
        }
    }
}
