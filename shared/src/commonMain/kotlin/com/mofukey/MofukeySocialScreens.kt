package com.mofukey

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiBarButton
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.basic.MochiIconDropdown
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSegmentedDefaults
import ui.feice.mochi.basic.MochiShareContact
import ui.feice.mochi.basic.MochiSharePreview
import ui.feice.mochi.basic.MochiShareSheet
import ui.feice.mochi.basic.MochiShareTarget
import ui.feice.mochi.basic.MochiSheet
import ui.feice.mochi.basic.MochiSheetContent
import ui.feice.mochi.basic.MochiSheetDetent
import ui.feice.mochi.basic.MochiSheetHeader
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.basic.MochiToolbarScaffold
import ui.feice.mochi.basic.Text
import ui.feice.mochi.basic.mochiSheetBackdrop
import ui.feice.mochi.basic.rememberMochiSheetState
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.shape.MochiRoundedRectangle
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

private data class MembershipPlan(
    val tier: MemberTier,
    val productId: String,
    val title: String,
    val price: String,
    val period: String,
    val description: String,
    val perks: List<String>,
)

private val MembershipPlans = listOf(
    MembershipPlan(
        tier = MemberTier.Monthly,
        productId = "membership_monthly",
        title = "月度发电",
        price = "¥3",
        period = " / 月",
        description = "一杯饮料的金额，支持 Mofukey 继续更新。",
        perks = listOf("专属会员徽标", "名字标志", "会员身份优先展示"),
    ),
    MembershipPlan(
        tier = MemberTier.Annual,
        productId = "membership_annual",
        title = "年度发电",
        price = "¥68",
        period = " / 年",
        description = "一次支持一整年，获得年度会员标识。",
        perks = listOf("包含月度权益", "年度会员徽章", "优先体验新功能"),
    ),
)

@Composable
internal fun MembershipScreen(
    profileState: MofukeyProfileState,
    accountId: String,
    onMessage: (String) -> Unit,
) {
    val profile = profileState.profile
    val backend = LocalPlatformBackend.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    var selectedPlan by remember { mutableStateOf<MembershipPlan?>(null) }
    var pendingOrder by remember { mutableStateOf<PaymentOrderResponse?>(null) }
    var pendingPlan by remember { mutableStateOf<MembershipPlan?>(null) }
    var creating by remember { mutableStateOf(false) }
    var paymentError by remember { mutableStateOf<String?>(null) }
    var localDemoPlan by remember { mutableStateOf<MembershipPlan?>(null) }
    var cancelMembership by remember { mutableStateOf(false) }

    fun completeMembership(plan: MembershipPlan) {
        profileState.updateProfile { it.copy(membership = plan.tier) }
        selectedPlan = null
        pendingOrder = null
        pendingPlan = null
        paymentError = null
        localDemoPlan = null
        onMessage("已开通 ${plan.title}")
    }

    fun startPayment(plan: MembershipPlan, method: PaymentMethodOption) {
        if (creating) return
        val currentBackend = backend
        if (currentBackend == null) {
            paymentError = "支付服务未连接"
            localDemoPlan = plan
            return
        }
        scope.launch {
            creating = true
            paymentError = null
            localDemoPlan = null
            val response = runCatching {
                currentBackend.requestPaymentOrder(
                    PaymentOrderRequest(
                        productId = plan.productId,
                        method = method.id,
                        userId = accountId,
                        platform = "app",
                    ),
                )
            }.getOrNull()
            creating = false
            if (response == null) {
                paymentError = "支付服务暂时不可用"
                localDemoPlan = plan
                return@launch
            }
            if (response.error.isNotBlank()) {
                paymentError = response.error
                localDemoPlan = plan
                return@launch
            }
            if (response.status == "paid" || response.status == "fulfilled") {
                completeMembership(plan)
                return@launch
            }
            selectedPlan = null
            pendingOrder = response
            pendingPlan = plan
            val action = response.clientAction
            val url = action?.url.orEmpty()
            if (url.isNotBlank()) {
                runCatching { uriHandler.openUri(url) }
                    .onFailure { paymentError = "无法打开支付页面" }
            }
            onMessage(action?.text?.takeIf { it.isNotBlank() } ?: "已创建支付订单")
        }
    }

    fun refreshPayment() {
        val order = pendingOrder ?: return
        val plan = pendingPlan ?: return
        val currentBackend = backend ?: return
        if (creating) return
        scope.launch {
            creating = true
            val result = runCatching { currentBackend.refreshPaymentOrder(order) }.getOrNull()
            creating = false
            if (result == null) {
                onMessage("暂时无法查询支付状态")
                return@launch
            }
            if (result.error.isNotBlank()) {
                onMessage(result.error)
                return@launch
            }
            pendingOrder = result
            if (result.status == "paid" || result.status == "fulfilled") {
                completeMembership(plan)
            } else {
                onMessage("尚未到账，请完成支付后再试")
            }
        }
    }

    LaunchedEffect(pendingOrder?.id, pendingPlan?.productId) {
        val order = pendingOrder ?: return@LaunchedEffect
        val plan = pendingPlan ?: return@LaunchedEffect
        if (order.clientAction?.type == "demo") return@LaunchedEffect
        val currentBackend = backend ?: return@LaunchedEffect
        while (true) {
            delay(4_000)
            val current = pendingOrder ?: return@LaunchedEffect
            if (creating) continue
            val result = runCatching { currentBackend.refreshPaymentOrder(current) }.getOrNull() ?: continue
            if (result.error.isNotBlank()) continue
            pendingOrder = result
            if (result.status == "paid" || result.status == "fulfilled") {
                completeMembership(plan)
                return@LaunchedEffect
            }
        }
    }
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
            MochiListSection(
                header = "选择支持方式",
                footer = "支付方式由后台订单接口创建，支持微信支付、支付宝和银行卡；未部署支付后台时可以显式选择本地演示开通。",
            ) {
                MembershipPlans.forEach { plan ->
                    val active = profile.membership == plan.tier
                    MochiListRow(
                        title = plan.title,
                        subtitle = "${plan.price}${plan.period} · ${plan.description}",
                        leading = { MochiLucideIcon(if (active) "check" else "heart") },
                        trailing = {
                            Text(
                                text = if (active) "已订阅" else "选择",
                                style = MochiTheme.textStyles.footnote.prominent(),
                                color = MochiTheme.colorScheme.primary,
                            )
                        },
                        onClick = { selectedPlan = plan },
                    )
                }
                if (profile.membership != MemberTier.Free) {
                    MochiListRow(
                        title = "取消当前订阅",
                        subtitle = "保留当前资料，仅取消会员身份",
                        leading = { MochiLucideIcon("x") },
                        destructive = true,
                        onClick = { cancelMembership = true },
                    )
                }
            }
        }
        item {
            MochiListSection(header = "发电权益") {
                MembershipPlans.flatMap { it.perks }.distinct().forEach { perk ->
                    MochiListRow(
                        title = perk,
                        leading = { MochiLucideIcon("sparkles") },
                    )
                }
            }
        }
    }

    selectedPlan?.let { plan ->
        MochiDialog(
            visible = true,
            onDismissRequest = {
                if (!creating) {
                    selectedPlan = null
                    paymentError = null
                    localDemoPlan = null
                }
            },
            title = "选择支付方式",
            message = "将开通 ${plan.title}：${plan.price}${plan.period}。支付结果由后台订单确认。",
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (creating) {
                        Text(
                            text = "正在创建支付订单…",
                            style = MochiTheme.textStyles.footnote,
                            color = MochiTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    paymentError?.let { error ->
                        Text(
                            text = error,
                            style = MochiTheme.textStyles.footnote,
                            color = MochiTheme.colorScheme.error,
                        )
                    }
                    MochiListSection {
                        PaymentMethodOption.entries.forEach { method ->
                            MochiListRow(
                                title = method.label,
                                subtitle = method.hint,
                                leading = { MochiLucideIcon(method.icon) },
                                chevron = true,
                                enabled = !creating,
                                onClick = { startPayment(plan, method) },
                            )
                        }
                        if (localDemoPlan == plan) {
                            MochiListRow(
                                title = "本地演示开通",
                                subtitle = "支付后台不可用时，仅用于本地验证会员流程",
                                leading = { MochiLucideIcon("play") },
                                chevron = true,
                                enabled = !creating,
                                onClick = { completeMembership(plan) },
                            )
                        }
                    }
                }
            },
            actions = persistentListOf(
                MochiDialogAction("关闭", MochiDialogActionRole.Cancel) {
                    if (!creating) {
                        selectedPlan = null
                        paymentError = null
                        localDemoPlan = null
                    }
                },
            ),
        )
    }

    pendingOrder?.let { order ->
        val plan = pendingPlan
        if (plan != null) {
            val demo = order.clientAction?.type == "demo"
            val method = PaymentMethodOption.entries.firstOrNull { it.id == order.method }?.label ?: order.method
            MochiDialog(
                visible = true,
                onDismissRequest = {
                    if (!creating) {
                        pendingOrder = null
                        pendingPlan = null
                    }
                },
                title = if (demo) "演示支付" else "等待支付",
                message = if (demo) {
                    order.clientAction?.text ?: "当前为演示支付。"
                } else {
                    "请完成支付后返回应用。支付结果确认前请不要关闭订单。"
                },
                content = {
                    MochiListSection {
                        MochiListRow(
                            title = "支付方式",
                            value = method,
                            leading = { MochiLucideIcon("credit-card") },
                        )
                        MochiListRow(
                            title = "订单号",
                            value = order.id,
                            leading = { MochiLucideIcon("receipt") },
                        )
                    }
                },
                actions = persistentListOf(
                    MochiDialogAction("关闭", MochiDialogActionRole.Cancel) {
                        if (!creating) {
                            pendingOrder = null
                            pendingPlan = null
                        }
                    },
                    MochiDialogAction(
                        label = if (demo) "模拟支付成功" else "我已支付",
                        role = MochiDialogActionRole.Primary,
                    ) {
                        refreshPayment()
                    },
                ),
            )
        }
    }

    if (cancelMembership) {
        MochiDialog(
            visible = true,
            onDismissRequest = { cancelMembership = false },
            title = "取消订阅？",
            message = "取消后会员身份会恢复为普通用户。",
            actions = persistentListOf(
                MochiDialogAction("保留会员", MochiDialogActionRole.Cancel),
                MochiDialogAction("取消订阅", MochiDialogActionRole.Destructive) {
                    profileState.updateProfile { it.copy(membership = MemberTier.Free) }
                    cancelMembership = false
                    onMessage("已取消订阅")
                },
            ),
        )
    }
}

@Composable
internal fun UserProfileScreen(
    userId: String,
    state: MofukeyAppState,
    onOpenChat: (String) -> Unit,
    onOpenPost: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenUserInfo: (String) -> Unit,
    onOpenMedia: (String, Int) -> Unit,
    onMessage: (String) -> Unit,
) {
    val profile = state.profile.profile
    val social = state.social
    val user = if (userId == "me") {
        profile.toSocialUser(
            avatarPath = state.profile.avatarPath,
            handle = state.auth.currentHandle.orEmpty(),
            experience = social.memory.experience,
            numericId = state.auth.currentNumericId,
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
    val blocked = user.id in social.memory.blockedUsers
    val remark = social.remarkFor(user.id)
    val handle = user.handle.ifBlank { user.id }
    val clipboard = LocalClipboardManager.current
    val platformShare = LocalPlatformShare.current
    val shareSheet = rememberMochiSheetState()
    var profileMenuOpen by remember { mutableStateOf(false) }
    var followMenuOpen by remember { mutableStateOf(false) }
    var remarkDialogOpen by remember { mutableStateOf(false) }
    var remarkDraft by remember(user.id, remark) { mutableStateOf(remark) }
    var reportUserOpen by remember(user.id) { mutableStateOf(false) }
    var reportUserText by remember(user.id) { mutableStateOf("") }
    val platformBackend = LocalPlatformBackend.current
    val reportScope = rememberCoroutineScope()
    val sharePreview = MochiSharePreview(
        title = user.name,
        subtitle = "@$handle · ${(user.bio.ifBlank { "Mofukey 用户" }).take(40)}",
        thumbnail = { SocialAvatar(user = user, size = 48.dp) },
    )
    val shareContacts = SampleUsers
        .filter { it.id != user.id && it.id !in social.memory.blockedUsers }
        .map { contact ->
            MochiShareContact(
                id = contact.id,
                name = contact.name,
                channelLabel = "私信",
                avatar = { SocialAvatar(user = contact, size = 56.dp) },
                onClick = {
                    social.sendChatMessage(
                        userId = contact.id,
                        text = "分享了 Mofukey 用户：${user.name}（@$handle）",
                    )
                    shareSheet.hide()
                    onMessage("已分享给 ${contact.name}")
                },
            )
        }
        .toImmutableList()
    val shareTargets = persistentListOf(
        MochiShareTarget(
            id = "copy",
            label = "复制资料",
            icon = { ProfileShareTargetTile(icon = "copy") },
            onClick = {
                clipboard.setText(
                    AnnotatedString("${user.name}（@$handle）\n${user.bio}"),
                )
                shareSheet.hide()
                onMessage("用户资料已复制")
            },
        ),
        MochiShareTarget(
            id = "link",
            label = "复制主页链接",
            icon = { ProfileShareTargetTile(icon = "link") },
            onClick = {
                clipboard.setText(AnnotatedString(profileShareUrl(handle)))
                shareSheet.hide()
                onMessage("主页链接已复制")
            },
        ),
        MochiShareTarget(
            id = "system-share",
            label = "分享到其他平台",
            icon = { ProfileShareTargetTile(icon = "share-2") },
            onClick = {
                val link = profileShareUrl(handle)
                val text = "${user.name}（@$handle）\n${user.bio}\n$link"
                val share = platformShare
                if (share != null) {
                    share.shareText("分享用户主页", text) { opened ->
                        if (opened) {
                            shareSheet.hide()
                            onMessage("已打开系统分享")
                        } else {
                            clipboard.setText(AnnotatedString(text))
                            shareSheet.hide()
                            onMessage("系统分享不可用，资料和链接已复制")
                        }
                    }
                } else {
                    clipboard.setText(AnnotatedString(text))
                    shareSheet.hide()
                    onMessage("资料和链接已复制，可粘贴到其他平台")
                }
            },
        ),
    )
    val profileMenuItems = remember(user.id, blocked, user.name, handle) {
        persistentListOf(
            MochiItem(
                label = "分享",
                icon = { tint -> MochiLucideIcon("share", tint = tint, size = 20.dp) },
                onClick = { shareSheet.show() },
            ),
            MochiItem(
                label = "查看他的资料",
                icon = { tint -> MochiLucideIcon("user-round", tint = tint, size = 20.dp) },
                onClick = { onOpenUserInfo(user.id) },
            ),
            MochiItem(
                label = if (blocked) "移出黑名单" else "加入黑名单",
                icon = { tint -> MochiLucideIcon("ban", tint = tint, size = 20.dp) },
                onClick = {
                    val nowBlocked = social.toggleBlocked(user.id)
                    onMessage(if (nowBlocked) "已将 ${user.name} 加入黑名单" else "已将 ${user.name} 移出黑名单")
                },
            ),
            MochiItem(
                label = "举报",
                icon = { tint -> MochiLucideIcon("flag", tint = tint, size = 20.dp) },
                onClick = {
                    reportUserText = ""
                    reportUserOpen = true
                },
            ),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .mochiSheetBackdrop(shareSheet),
    ) {
    MochiLazyCompactTitleScaffold(
        title = user.name,
        navigationIcon = { MochiBackButton() },
        actions = {
            if (!isMe) {
                MochiIconDropdown(
                    expanded = profileMenuOpen,
                    onExpandedChange = { profileMenuOpen = it },
                    items = profileMenuItems,
                    onItemClick = {},
                    icon = {
                        MochiLucideIcon(
                            "ellipsis",
                            size = 20.dp,
                            contentDescription = "更多操作",
                        )
                    },
                )
            }
        },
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
                                if (isMe && state.auth.isCurrentAdmin) {
                                    AdminBadge()
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                MembershipBadge(user.membership)
                                UserLevelBadge(user.experience)
                            }
                            Text(
                                text = "@$handle",
                                style = MochiTheme.textStyles.footnote,
                                color = MochiTheme.colorScheme.onSurfaceVariant,
                            )
                            if (remark.isNotBlank()) {
                                Text(
                                    text = "备注：$remark",
                                    style = MochiTheme.textStyles.footnote,
                                    color = MochiTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (subscribed) {
                                Text(
                                    text = "已订阅更新",
                                    style = MochiTheme.textStyles.footnote,
                                    color = MochiTheme.colorScheme.primary,
                                )
                            }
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
                                            followMenuOpen = true
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    style = if (followed) MochiButtonStyle.Tonal else MochiButtonStyle.Filled,
                                ) {
                                    Text(
                                        if (followed) "已关注" else "关注",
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
                    onOpenProfile = onOpenProfile,
                    onOpenPost = { onOpenPost(posts[index].id) },
                    onOpenMedia = onOpenMedia,
                    onMessage = onMessage,
                )
            }
        }
    }
    }
    MochiShareSheet(
        state = shareSheet,
        preview = sharePreview,
        contacts = shareContacts,
        targets = shareTargets,
    )
    if (!isMe) {
        MochiDialog(
            visible = followMenuOpen,
            onDismissRequest = { followMenuOpen = false },
            title = "关注设置",
            dismissOnOutsideTap = true,
            actions = persistentListOf(MochiDialogAction("关闭", MochiDialogActionRole.Cancel)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MochiListRow(
                    title = if (remark.isBlank()) "设置备注" else "修改备注",
                    subtitle = remark.takeIf { it.isNotBlank() } ?: "给 ${user.name} 设置一个只有你可见的备注",
                    leading = { MochiLucideIcon("pencil") },
                    onClick = {
                        followMenuOpen = false
                        remarkDraft = remark
                        remarkDialogOpen = true
                    },
                )
                MochiListRow(
                    title = if (subscribed) "取消订阅" else "订阅",
                    subtitle = "订阅后，${user.name} 的更新会出现在消息动态里",
                    leading = {
                        MochiLucideIcon(if (subscribed) "bell-off" else "bell")
                    },
                    onClick = {
                        val now = social.toggleSubscribe(user)
                        followMenuOpen = false
                        onMessage(if (now) "已订阅 ${user.name}" else "已取消订阅 ${user.name}")
                    },
                )
                MochiListRow(
                    title = "取消关注",
                    subtitle = "取消关注会同时取消订阅",
                    leading = { MochiLucideIcon("user-round") },
                    destructive = true,
                    onClick = {
                        social.toggleFollow(user.id)
                        followMenuOpen = false
                        onMessage("已取消关注 ${user.name}")
                    },
                )
            }
        }
        MochiDialog(
            visible = remarkDialogOpen,
            onDismissRequest = { remarkDialogOpen = false },
            title = "设置备注",
            actions = persistentListOf(
                MochiDialogAction("取消", MochiDialogActionRole.Cancel),
                MochiDialogAction(
                    "保存",
                    MochiDialogActionRole.Primary,
                ) {
                    social.setRemark(user.id, remarkDraft)
                    remarkDialogOpen = false
                    onMessage(
                        if (remarkDraft.isBlank()) "已清除备注" else "已设置备注",
                    )
                },
            ),
        ) {
            MochiTextField(
                value = remarkDraft,
                onValueChange = { if (it.length <= 30) remarkDraft = it },
                placeholder = "给 ${user.name} 设置备注",
                maxLength = 30,
                singleLine = true,
            )
        }
        MochiDialog(
            visible = reportUserOpen,
            onDismissRequest = { reportUserOpen = false },
            title = "举报 ${user.name}",
            actions = persistentListOf(
                MochiDialogAction("取消", MochiDialogActionRole.Cancel),
                MochiDialogAction(
                    label = "提交举报",
                    role = MochiDialogActionRole.Destructive,
                    enabled = reportUserText.isNotBlank(),
                ) {
                    val submittedContent = reportUserText
                    social.reportUser(user.id, reportUserText)
                    reportUserText = ""
                    reportUserOpen = false
                    onMessage("已提交对 ${user.name} 的举报")
                    if (platformBackend != null && submittedContent.isNotBlank()) {
                        reportScope.launch {
                            platformBackend.submitReport(
                                targetType = "user",
                                targetId = user.id,
                                reason = "用户举报",
                                content = submittedContent,
                                reporter = state.profile.profile.displayName,
                            )
                        }
                    }
                },
            ),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "请填写举报原因或具体内容，方便后续审核。",
                    style = MochiTheme.textStyles.footnote,
                    color = MochiTheme.colorScheme.onSurfaceVariant,
                )
                MochiTextField(
                    value = reportUserText,
                    onValueChange = { if (it.length <= 300) reportUserText = it },
                    placeholder = "举报内容",
                    maxLength = 300,
                    singleLine = false,
                    maxLines = 5,
                )
            }
        }
    }
}

@Composable
private fun ProfileShareTargetTile(icon: String) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(MochiRoundedRectangle(12.dp))
            .background(MochiTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        MochiLucideIcon(
            icon,
            size = 24.dp,
            tint = MochiTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
internal fun UserInfoScreen(
    userId: String,
    state: MofukeyAppState,
) {
    val profile = state.profile.profile
    val social = state.social
    val user = if (userId == "me") {
        profile.toSocialUser(
            avatarPath = state.profile.avatarPath,
            handle = state.auth.currentHandle.orEmpty(),
            experience = social.memory.experience,
            numericId = state.auth.currentNumericId,
        )
    } else {
        SampleUsers.firstOrNull { it.id == userId }
    }

    if (user == null) {
        MochiLazyCompactTitleScaffold(
            title = "用户资料",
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

    val handle = user.handle.ifBlank { user.id }
    MochiLazyCompactTitleScaffold(
        title = "用户资料",
        navigationIcon = { MochiBackButton() },
        contentSpacing = 16.dp,
    ) {
        item {
            MochiListCard(
                showDividers = false,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SocialAvatar(user = user, size = 64.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = user.name,
                                style = MochiTheme.textStyles.headlineSmall.prominent(),
                                color = MochiTheme.colorScheme.onSurface,
                            )
                            UserNameBadge(user)
                        }
                        Text(
                            text = "@$handle",
                            style = MochiTheme.textStyles.footnote,
                            color = MochiTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MembershipBadge(user.membership)
                            UserLevelBadge(user.experience)
                        }
                    }
                }
            }
        }
        item {
            MochiListSection(header = "个人签名") {
                Text(
                    text = user.bio.ifBlank { "这个人还没有填写个人签名。" },
                    style = MochiTheme.textStyles.body,
                    color = MochiTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MochiListDefaults.RowPadding),
                )
            }
        }
        item {
            MochiListSection(header = "账号信息") {
                MochiListRow(
                    title = "等级",
                    value = "Lv${MofukeyLevels.levelFor(user.experience)}",
                )
                MochiListRow(
                    title = "注册时间",
                    value = user.registeredAt ?: "未记录",
                )
                MochiListRow(
                    title = "用户 UID",
                    value = user.numericId?.let(::formatNumericUid) ?: "未记录",
                )
                MochiListRow(
                    title = "用户名",
                    value = "@$handle",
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
    onOpenPost: (String) -> Unit,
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
                    kind.items.forEach { item ->
                        MochiListRow(
                            title = item.text,
                            subtitle = item.timeLabel,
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
                            onClick = {
                                onOpenPost(item.postId)
                                onMessage("来自${kind.title}：${item.text}")
                            },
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
    onOpenComposer: (String) -> Unit,
    onOpenMedia: (String, Int) -> Unit,
    onMessage: (String) -> Unit,
) {
    val post = state.social
        .allPosts(state.profile.profile, state.profile.avatarPath)
        .firstOrNull { it.id == postId }
    if (post == null) {
        MochiLazyCompactTitleScaffold(
            title = "动态",
            navigationIcon = { MochiBackButton() },
            contentSpacing = 14.dp,
        ) {
            item {
                MochiEmptyState(
                    title = "动态不存在",
                    message = "这条动态可能已经被隐藏。",
                )
            }
        }
        return
    }

    val social = state.social
    val profile = state.profile.profile
    val localComments = social.commentsFor(postId)
    val totalComments = post.comments + localComments.size
    var replyFilter by remember(postId) { mutableStateOf(0) }
    val comments = remember(localComments, replyFilter, post.user.name) {
        when (replyFilter) {
            1 -> localComments.reversed()
            2 -> localComments.sortedByDescending { it.likes }
            3 -> localComments.filter { it.authorName == post.user.name }
            else -> localComments
        }
    }
    val liked = post.id in social.memory.likedPosts
    val reposted = post.id in social.memory.repostedPosts
    val favorited = post.id in social.memory.favoritedPosts
    val board = Boards.firstOrNull { it.id == post.boardId }
    val boardFollowed = board?.id != null && board.id in social.joinedBoards
    val replySheet = rememberMochiSheetState(
        detents = listOf(MochiSheetDetent.Medium),
        initial = MochiSheetDetent.Medium,
    )
    val repostSheet = rememberMochiSheetState(
        detents = listOf(MochiSheetDetent.Medium),
        initial = MochiSheetDetent.Medium,
    )
    var replyText by remember(postId) { mutableStateOf("") }
    var repostText by remember(postId) { mutableStateOf(social.repostComment(post.id)) }
    val replyAttachments = remember(postId) { mutableStateListOf<ChatAttachment>() }
    val repostAttachments = remember(postId, reposted) {
        mutableStateListOf<ChatAttachment>().apply {
            addAll(social.repostAttachments(post.id))
        }
    }

    MochiToolbarScaffold(
        modifier = Modifier
            .fillMaxSize()
            .mochiSheetBackdrop(replySheet)
            .mochiSheetBackdrop(repostSheet),
        toolbar = {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MochiButton(
                    onClick = { replySheet.show() },
                    modifier = Modifier.weight(1f),
                    style = MochiButtonStyle.Tonal,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MochiLucideIcon("message-square", size = 18.dp)
                        Text("写评论")
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(MochiCapsule)
                        .background(MochiTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PostDetailToolbarAction(
                        icon = "heart",
                        label = "点赞",
                        active = liked,
                        activeColor = MochiTheme.colorScheme.error,
                        onClick = {
                            val now = social.toggleLike(post.id)
                            onMessage(if (now) "已点赞" else "已取消点赞")
                        },
                    )
                    PostDetailToolbarAction(
                        icon = "message-circle",
                        label = "评论",
                        onClick = { replySheet.show() },
                    )
                    PostDetailToolbarAction(
                        icon = "bookmark",
                        label = "收藏",
                        active = favorited,
                        onClick = {
                            val now = social.toggleFavorite(post.id)
                            onMessage(if (now) "已收藏" else "已取消收藏")
                        },
                    )
                    PostDetailToolbarAction(
                        icon = "repeat-2",
                        label = "转发",
                        active = reposted,
                        onClick = {
                            repostText = social.repostComment(post.id)
                            repostSheet.show()
                        },
                    )
                }
            }
        },
    ) {
        MochiLazyCompactTitleScaffold(
            title = post.user.name,
            navigationIcon = { MochiBackButton() },
            actions = {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { onOpenProfile(post.user.id) },
                ) {
                    SocialAvatar(user = post.user, size = 34.dp)
                }
            },
            contentSpacing = 14.dp,
        ) {
            item {
                PostCard(
                    post = post,
                    socialState = social,
                    profileState = state.profile,
                    onOpenProfile = onOpenProfile,
                    onOpenMedia = onOpenMedia,
                    showActions = false,
                    onMessage = onMessage,
                )
            }
            if (board != null) {
                item {
                    PostBoardInfoCard(
                        board = board,
                        followed = boardFollowed,
                        onToggleFollow = {
                            val now = social.toggleJoined(board.id)
                            onMessage(
                                if (now) "已关注圈子「${board.name}」" else "已取消关注圈子「${board.name}」",
                            )
                        },
                        onCompose = { onOpenComposer(board.id) },
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MochiLucideIcon(
                        "map-pin",
                        size = 14.dp,
                        tint = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "发布于 ${post.ipLocation}",
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "共 $totalComments 条回复",
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    MochiSegmentedControl(
                        selectedIndex = replyFilter,
                        onSelect = { replyFilter = it },
                        items = persistentListOf("默认", "最新", "热门", "楼主"),
                        modifier = Modifier.weight(1.35f),
                        behavior = MochiSegmentedDefaults.behavior(height = 30.dp),
                    )
                }
            }
            item {
                MochiListSection {
                    if (comments.isEmpty()) {
                        MochiListRow(
                            title = if (localComments.isEmpty()) "还没有回复" else "没有符合条件的回复",
                            subtitle = if (replyFilter == 3) "楼主还没有参与回复。" else "点击“写评论”，留下第一条回复。",
                            leading = { MochiLucideIcon("message-circle") },
                        )
                    } else {
                        comments.forEach { comment ->
                            if (comment.attachments.isEmpty()) {
                                MochiListRow(
                                    title = buildString {
                                        append(comment.authorName)
                                        if (comment.authorName == post.user.name) append(" · 楼主")
                                    },
                                    subtitle = comment.text,
                                    value = comment.timeLabel,
                                    leading = { MochiLucideIcon("message-circle") },
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = buildString {
                                                append(comment.authorName)
                                                if (comment.authorName == post.user.name) append(" · 楼主")
                                            },
                                            style = MochiTheme.textStyles.navTitle.prominent(),
                                            color = MochiTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = comment.timeLabel,
                                            style = MochiTheme.textStyles.footnote,
                                            color = MochiTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (comment.text.isNotBlank()) {
                                        Text(
                                            text = comment.text,
                                            style = MochiTheme.textStyles.body,
                                            color = MochiTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    SocialAttachmentStrip(comment.attachments)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(92.dp)) }
        }
    }

    MochiSheet(
        state = replySheet,
        onDismiss = {
            replyText = ""
            replyAttachments.clear()
        },
    ) {
        MochiSheetHeader(
            title = "写评论",
            actions = {
                MochiBarButton(text = "关闭", onClick = { replySheet.hide() })
            },
        )
        MochiSheetContent {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PostComposerBar(
                    value = replyText,
                    onValueChange = { if (it.length <= 200) replyText = it },
                    placeholder = "写评论…",
                    attachments = replyAttachments,
                    maxLength = 200,
                    onMessage = onMessage,
                    onSend = {
                        social.addComment(
                            postId = post.id,
                            authorName = profile.displayName,
                            text = replyText,
                            attachments = replyAttachments.toList(),
                        )
                        replyText = ""
                        replyAttachments.clear()
                        replyFilter = 0
                        replySheet.hide()
                        onMessage("回复已发布")
                    },
                )
            }
        }
    }

    MochiSheet(
        state = repostSheet,
        onDismiss = {},
    ) {
        MochiSheetHeader(
            title = "转发",
            actions = {
                MochiBarButton(text = "关闭", onClick = { repostSheet.hide() })
            },
        )
        MochiSheetContent {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SocialAvatar(user = post.user, size = 38.dp)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = post.user.name,
                            style = MochiTheme.textStyles.navTitle.prominent(),
                            color = MochiTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = post.text.replace("\n", " ").take(72),
                            style = MochiTheme.textStyles.footnote,
                            color = MochiTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                PostComposerBar(
                    value = repostText,
                    onValueChange = { if (it.length <= 200) repostText = it },
                    placeholder = "说点什么吧，也可以不写",
                    attachments = repostAttachments,
                    maxLength = 200,
                    onMessage = onMessage,
                    allowEmpty = true,
                    onSend = {
                        social.repost(
                            postId = post.id,
                            comment = repostText,
                            attachments = repostAttachments.toList(),
                        )
                        repostText = ""
                        repostSheet.hide()
                        onMessage(if (reposted) "已更新转帖" else "已转帖")
                    },
                )
                if (reposted) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MochiButton(
                            onClick = {
                                social.cancelRepost(post.id)
                                repostText = ""
                                repostAttachments.clear()
                                repostSheet.hide()
                                onMessage("已取消转帖")
                            },
                            modifier = Modifier.weight(1f),
                            style = MochiButtonStyle.Tonal,
                        ) {
                            Text("取消转帖")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostBoardInfoCard(
    board: BoardInfo,
    followed: Boolean,
    onToggleFollow: () -> Unit,
    onCompose: () -> Unit,
) {
    MochiListCard(
        showDividers = false,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(MochiRoundedRectangle(12.dp)),
                ) {
                    MofukeyImage(
                        key = board.imageKey,
                        contentDescription = "${board.name}的圈子图标",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = board.name,
                        style = MochiTheme.textStyles.navTitle.prominent(),
                        color = MochiTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "热度 ${board.members} · 讨论 ${board.posts}",
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MochiButton(
                    onClick = onToggleFollow,
                    modifier = Modifier.weight(1f),
                    style = if (followed) MochiButtonStyle.Tonal else MochiButtonStyle.Filled,
                ) {
                    Text(if (followed) "已关注" else "关注")
                }
                MochiButton(
                    onClick = onCompose,
                    modifier = Modifier.weight(1f),
                    style = MochiButtonStyle.Tonal,
                ) {
                    Text("我也发一条")
                }
            }
        }
    }
}

@Composable
private fun PostDetailToolbarAction(
    icon: String,
    label: String,
    active: Boolean = false,
    activeColor: Color = MochiTheme.colorScheme.primary,
    onClick: () -> Unit,
) {
    val tint = if (active) activeColor else MochiTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .clip(MochiRoundedRectangle(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        MochiLucideIcon(
            name = icon,
            size = 18.dp,
            tint = tint,
            contentDescription = label,
        )
        Text(
            text = label,
            style = MochiTheme.textStyles.footnote,
            color = tint,
            maxLines = 1,
        )
    }
}
