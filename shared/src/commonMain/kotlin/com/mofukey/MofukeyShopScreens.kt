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
                footer = "可用金币 ${profile.coins}。金币、会员和商品均为本地演示数据；名字标志仅限会员并在编辑资料中设置。",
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
                        imageKey = if (avatar == null) "avatar_1" else null,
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
                            ProfileNameBadge(profile)
                            if (profile.membership != MemberTier.Free) {
                                Spacer(Modifier.width(6.dp))
                                MembershipBadge(profile.membership)
                            }
                        }
                        TitleBadge(profile.title)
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
            MochiListSection(header = "会员") {
                MemberTier.entries.forEach { tier ->
                    val owned = tier.name in profile.ownedMemberships
                    val equipped = profile.membership == tier
                    MochiListRow(
                        title = tier.label,
                        subtitle = when {
                            equipped -> "当前会员等级"
                            owned -> "已拥有"
                            tier == MemberTier.Free -> "默认会员等级"
                            else -> "需要 ${tier.price} 金币"
                        },
                        trailing = {
                            MochiChip(
                                label = when {
                                    equipped -> "使用中"
                                    owned -> "使用"
                                    else -> "${tier.price} 金币"
                                },
                                selected = equipped,
                                showCheck = equipped,
                                onClick = {
                                    when {
                                        equipped -> onMessage("当前已是「${tier.label}」")
                                        owned -> {
                                            profileState.updateProfile { it.copy(membership = tier) }
                                            onMessage("已切换为「${tier.label}」")
                                        }

                                        profile.coins >= tier.price -> {
                                            profileState.updateProfile {
                                                it.copy(
                                                    coins = it.coins - tier.price,
                                                    ownedMemberships = it.ownedMemberships + tier.name,
                                                    membership = tier,
                                                )
                                            }
                                            onMessage("已开通「${tier.label}」，现在可以在编辑资料中设置名字标志")
                                        }

                                        else -> onMessage("金币不足")
                                    }
                                },
                            )
                        },
                    )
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
    var badgeText by remember(pending, profile.nameBadgeText) {
        mutableStateOf(if (pending != null) pending.badgeText.orEmpty() else profile.nameBadgeText)
    }
    var badgeImagePath by remember(pending, profile.nameBadgeImagePath) {
        mutableStateOf(if (pending != null) pending.badgeImagePath else profile.nameBadgeImagePath)
    }

    val avatarImage = rememberProfileImage(avatarPath)
    val coverImage = rememberProfileImage(coverPath)
    val badgeImage = rememberProfileImage(badgeImagePath)

    MochiLazyCompactTitleScaffold(
        title = "编辑资料",
        navigationIcon = { MochiBackButton() },
        actions = {
            MochiBarButton(
                text = "提交",
                onClick = {
                    val trimmedName = nickname.trim()
                    val trimmedBio = bio.trim()
                    val nextBadgeText = if (member) badgeText.trim() else profile.nameBadgeText
                    val nextBadgeImage = if (member) badgeImagePath else profile.nameBadgeImagePath
                    val visualChanged = avatarPath != profileState.avatarPath ||
                        coverPath != profileState.coverPath ||
                        (member && (
                            nextBadgeText != profile.nameBadgeText ||
                                nextBadgeImage != profile.nameBadgeImagePath
                            ))

                    profileState.updateProfile {
                        it.copy(
                            displayName = trimmedName,
                            bio = trimmedBio,
                        )
                    }
                    if (visualChanged || pending != null) {
                        profileState.submitReview(
                            ProfileReviewDraft(
                                avatarPath = avatarPath,
                                coverPath = coverPath,
                                badgeText = nextBadgeText,
                                badgeImagePath = nextBadgeImage,
                            ),
                        )
                        onMessage("资料已保存，头像 / 背景 / 名字标志已提交审核")
                    } else {
                        onMessage("个人资料已保存")
                    }
                },
                enabled = nickname.trim().isNotEmpty(),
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
                        subtitle = "头像、背景和名字标志会在审核通过后生效。",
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
                                if (member) {
                                    Spacer(Modifier.width(4.dp))
                                    when {
                                        badgeImage != null -> Image(
                                            bitmap = badgeImage,
                                            contentDescription = "名字标志预览",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(androidx.compose.foundation.shape.CircleShape),
                                        )

                                        badgeText.isNotBlank() -> Text(
                                            text = badgeText,
                                            style = MochiTheme.textStyles.footnote,
                                        )
                                    }
                                }
                            }
                            if (profile.membership != MemberTier.Free) {
                                MembershipBadge(profile.membership)
                            }
                            TitleBadge(profile.title)
                        }
                    }
                }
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
            if (member) {
                MochiListSection(
                    header = "名字标志",
                    footer = "会员专属，显示在名字后面。可填写 emoji / 短文字，或上传一个小图像；提交后需要审核。",
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MochiListDefaults.RowPadding, vertical = 14.dp),
                    ) {
                        MochiTextField(
                            value = badgeText,
                            onValueChange = {
                                if (it.length <= 4) {
                                    badgeText = it
                                    if (it.isNotBlank()) badgeImagePath = null
                                }
                            },
                            placeholder = "输入 emoji 或短文字（最多 4 个字符）",
                            maxLength = 4,
                            singleLine = true,
                        )
                    }
                    MochiListRow(
                        title = "选择小图像",
                        subtitle = if (badgeImagePath != null) "已选择小图像" else "从本机图片中选择",
                        leading = { MochiLucideIcon("image") },
                        chevron = true,
                        onClick = {
                            imagePicker.pick(ProfileImageKind.NameBadge) { result ->
                                when (result) {
                                    is ProfileImagePickResult.Picked -> {
                                        badgeImagePath = result.path
                                        badgeText = ""
                                    }

                                    ProfileImagePickResult.Cancelled -> Unit
                                    ProfileImagePickResult.Failed -> onMessage("小图像读取失败，请换一张图片")
                                }
                            }
                        },
                    )
                    if (badgeText.isNotBlank() || badgeImagePath != null) {
                        MochiListRow(
                            title = "清除名字标志",
                            destructive = true,
                            onClick = {
                                badgeText = ""
                                badgeImagePath = null
                            },
                        )
                    }
                }
            } else {
                MochiListSection(header = "名字标志") {
                    MochiListRow(
                        title = "会员专属",
                        subtitle = "开通会员后，可设置 emoji、短文字或小图像名字标志",
                        leading = { MochiLucideIcon("crown") },
                        chevron = true,
                        onClick = onOpenShop,
                    )
                }
            }
        }

        item {
            MochiListSection(header = "昵称") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MochiListDefaults.RowPadding, vertical = 14.dp),
                ) {
                    MochiTextField(
                        value = nickname,
                        onValueChange = { if (it.length <= 16) nickname = it },
                        placeholder = "输入昵称",
                        maxLength = 16,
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
