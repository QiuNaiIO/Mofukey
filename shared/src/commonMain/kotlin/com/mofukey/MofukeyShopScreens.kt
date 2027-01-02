package com.mofukey

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

@Composable
internal fun ShopScreen(
    profileState: MofukeyProfileState,
    onMessage: (String) -> Unit,
) {
    val profile = profileState.profile
    val avatar = rememberProfileImage(profileState.avatarPath)
    val buyOrEquipFrame: (AvatarFrame) -> Unit = { frame ->
        val owned = frame.name in profileState.profile.ownedFrames
        val equipped = profileState.profile.frame == frame
        when {
            equipped -> onMessage("当前已佩戴「${frame.label}」")
            owned -> {
                profileState.updateProfile { it.copy(frame = frame) }
                onMessage("已佩戴「${frame.label}」")
            }

            profileState.profile.coins >= frame.price -> {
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
    }
    val buyOrEquipTitle: (ShopTitle) -> Unit = { item ->
        val owned = item.name in profileState.profile.ownedTitles
        val equipped = profileState.profile.title == item.name
        when {
            equipped -> onMessage("当前称号已是「${item.name}」")
            owned -> {
                profileState.updateProfile { it.copy(title = item.name) }
                onMessage("已佩戴称号「${item.name}」")
            }

            profileState.profile.coins >= item.price -> {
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
    }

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
            ShopShowcaseSection(
                title = "头像框",
                footer = "头像框预览使用你当前的头像。金币购买后会立即佩戴。",
                count = AvatarFrame.entries.size,
            ) { index ->
                val frame = AvatarFrame.entries[index]
                ShopShowcaseCard(
                    title = frame.label,
                    owned = frame.name in profile.ownedFrames,
                    equipped = profile.frame == frame,
                    price = frame.price,
                    onClick = { buyOrEquipFrame(frame) },
                    preview = {
                        MofukeyAvatar(
                            size = 76.dp,
                            frame = frame,
                            image = avatar,
                            imageKey = if (avatar == null) "user_avatar" else null,
                            initial = profile.displayName,
                            contentDescription = "头像框 ${frame.label}",
                        )
                    },
                )
            }
        }

        item {
            ShopShowcaseSection(
                title = "称号",
                footer = "称号预览会显示在个人主页和资料页。",
                count = ShopTitles.size,
            ) { index ->
                val item = ShopTitles[index]
                ShopShowcaseCard(
                    title = item.name,
                    owned = item.name in profile.ownedTitles,
                    equipped = profile.title == item.name,
                    price = item.price,
                    onClick = { buyOrEquipTitle(item) },
                    preview = { TitleBadge(item.name) },
                )
            }
        }
    }
}

@Composable
private fun ShopShowcaseSection(
    title: String,
    footer: String? = null,
    count: Int,
    each: @Composable (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Text(
            text = title,
            style = MochiTheme.textStyles.titleLarge.prominent(),
            color = MochiTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 520.dp) 3 else 2
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                (0 until count).toList().chunked(columns).forEach { rowIndices ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowIndices.forEach { index ->
                            Box(Modifier.weight(1f)) { each(index) }
                        }
                        repeat(columns - rowIndices.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        if (footer != null) {
            Text(
                text = footer,
                style = MochiTheme.textStyles.footnote,
                color = MochiTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun ShopShowcaseCard(
    title: String,
    owned: Boolean,
    equipped: Boolean,
    price: Int,
    onClick: () -> Unit,
    preview: @Composable () -> Unit,
) {
    MochiListCard(
        showDividers = false,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MochiRoundedRectangle(22.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(MochiRoundedRectangle(18.dp))
                    .background(MochiTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center,
            ) {
                preview()
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MochiTheme.textStyles.navTitle.prominent(),
                color = MochiTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = when {
                    equipped -> "使用中"
                    owned -> "已拥有"
                    price == 0 -> "免费"
                    else -> "需要 $price 金币"
                },
                style = MochiTheme.textStyles.footnote,
                color = MochiTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            MochiChip(
                label = when {
                    equipped -> "使用中"
                    owned -> "使用"
                    price == 0 -> "领取"
                    else -> "$price 金币"
                },
                selected = equipped,
                showCheck = equipped,
                onClick = onClick,
            )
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
    onOpenMembership: () -> Unit,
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
                                displayName = trimmedName.ifBlank { authState.currentHandle.orEmpty() },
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
                                text = "@${authState.currentHandle.orEmpty()}",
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
                    value = "@${authState.currentHandle.orEmpty()}",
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
                        onClick = onOpenMembership,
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
