package com.mofukey

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.MochiBarButton
import ui.feice.mochi.basic.MochiChip
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.basic.Text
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
                footer = "可用金币 ${profile.coins}。金币、会员和商品均为本地演示数据。",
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
                        imageRes = if (avatar == null) R.drawable.avatar_1 else null,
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
                            if (profile.nameMark != NameMark.None) {
                                Spacer(Modifier.width(4.dp))
                                NameMarkBadge(profile.nameMark)
                            }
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
                                            onMessage("已开通「${tier.label}」")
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

        item {
            MochiListSection(
                header = "名字标志",
                footer = "标志会显示在会员名字后面。",
            ) {
                NameMark.entries.forEach { mark ->
                    val owned = mark.name in profile.ownedMarks
                    val equipped = profile.nameMark == mark
                    ShopItemRow(
                        title = if (mark.symbol == null) mark.label else "${mark.label} ${mark.symbol}",
                        owned = owned,
                        equipped = equipped,
                        price = mark.price,
                        onClick = {
                            when {
                                equipped -> onMessage("当前名字标志已是「${mark.label}」")
                                owned -> {
                                    profileState.updateProfile { it.copy(nameMark = mark) }
                                    onMessage("已使用名字标志「${mark.label}」")
                                }

                                profile.coins >= mark.price -> {
                                    profileState.updateProfile {
                                        it.copy(
                                            coins = it.coins - mark.price,
                                            ownedMarks = it.ownedMarks + mark.name,
                                            nameMark = mark,
                                        )
                                    }
                                    onMessage("已购买并佩戴「${mark.label}」")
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
    onMessage: (String) -> Unit,
) {
    val profile = profileState.profile
    var displayName by rememberSaveable { mutableStateOf(profile.displayName) }
    var bio by rememberSaveable { mutableStateOf(profile.bio) }
    val canSave = displayName.trim().isNotEmpty()

    MochiLazyCompactTitleScaffold(
        title = "编辑资料",
        navigationIcon = { MochiBackButton() },
        actions = {
            MochiBarButton(
                text = "保存",
                onClick = {
                    profileState.updateProfile {
                        it.copy(
                            displayName = displayName.trim(),
                            bio = bio.trim(),
                        )
                    }
                    onMessage("个人资料已保存")
                },
                enabled = canSave,
                navId = "profile.save",
            )
        },
    ) {
        item {
            MochiListSection(header = "昵称") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MochiListDefaults.RowPadding, vertical = 14.dp),
                ) {
                    MochiTextField(
                        value = displayName,
                        onValueChange = { if (it.length <= 16) displayName = it },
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
