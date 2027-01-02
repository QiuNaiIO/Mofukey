package com.mofukey

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import ui.feice.mochi.basic.MochiTabBarDefaults
import ui.feice.mochi.basic.MochiTabItem
import ui.feice.mochi.basic.MochiBrowserSheet
import ui.feice.mochi.basic.ProvideMochiBrowserUriHandler
import ui.feice.mochi.basic.MochiToastHost
import ui.feice.mochi.basic.Text
import ui.feice.mochi.basic.mochiSheetBackdrop
import ui.feice.mochi.basic.rememberMochiBrowserState
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.effect.overscroll.ProvideMochiOverscroll
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.navigation.MochiNavHost
import ui.feice.mochi.navigation.MochiNavigationRailDefaults
import ui.feice.mochi.navigation.MochiNavigationRailStyle
import ui.feice.mochi.navigation.MochiTabScaffold
import ui.feice.mochi.navigation.MochiTabScaffoldState
import ui.feice.mochi.navigation.rememberMochiNavigator
import ui.feice.mochi.navigation.rememberMochiTabScaffoldState
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

private const val Root = "root"
private const val SearchRoute = "search"
private const val ThemeRoute = "me/theme"
private const val ShopRoute = "me/shop"
private const val SettingsRoute = "me/settings"
private const val ProfileEditRoute = "me/profile/edit"
private const val AboutRoute = "me/about"
private const val AdminRoute = "me/admin"
private const val MembershipRoute = "me/membership"
private const val OfficialMessagesRoute = "messages/official"
private const val InteractionPrefix = "interactions/"
private const val PostPrefix = "post/"
private const val MediaPrefix = "media/"
private const val StatsPrefix = "me/stats/"
private const val ComposeRoute = "compose"
private const val BoardPrefix = "board/"
private const val BoardComposePrefix = "compose/"
private const val ChatPrefix = "chat/"
private const val ChatInfoPrefix = "chatinfo/"
private const val UserPrefix = "user/"
private const val UserInfoPrefix = "userinfo/"

@Composable
fun MofukeyApp() {
    val store = LocalKeyValueStore.current
    val crypto = LocalPlatformCrypto.current
    val state = remember { MofukeyAppState(store, crypto) }
    val settings = state.settings.settings
    val look = remember(settings) { settings.toLook() }
    val isDark = when (settings.appearance) {
        AppearanceMode.System -> isSystemInDarkTheme()
        AppearanceMode.Light -> false
        AppearanceMode.Dark -> true
    }

    MochiTheme(look = look, isDark = isDark) {
        val toast = rememberMochiToastState()
        val browser = rememberMochiBrowserState()
        val toastColors = ui.feice.mochi.basic.MochiToastDefaults.colors(
            container = MochiTheme.colorScheme.surface,
            content = MochiTheme.colorScheme.onSurface,
            secondary = MochiTheme.colorScheme.onSurfaceVariant,
            glow = MochiTheme.colorScheme.primary.copy(alpha = 0.18f),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .mochiSheetBackdrop(browser.sheetState),
        ) {
            ProvideMochiBrowserUriHandler(browser) {
                ProvideMochiOverscroll {
                    when (state.stage) {
                        AppStage.Splash -> MofukeySplashScreen(onFinished = state::finishSplash)
                        AppStage.Auth -> MofukeyAuthScreen(
                            auth = state.auth,
                            profileState = state.profile,
                            onAuthenticated = state::onAuthenticated,
                        )

                        AppStage.Main -> MofukeyMain(state = state, toast = toast)
                    }
                    MochiToastHost(state = toast, colors = toastColors)
                }
            }
            MochiBrowserSheet(state = browser)
        }
    }
}

@Composable
private fun MofukeyMain(
    state: MofukeyAppState,
    toast: ui.feice.mochi.basic.MochiToastState,
) {
    val nav = rememberMochiNavigator(Root)
    val pendingReview = state.profile.pendingReview
    val updateClient = LocalPlatformUpdateClient.current
    val appVersion = LocalPlatformAppInfo.current.versionName.ifBlank { "0.0.0" }
    val uriHandler = LocalUriHandler.current
    val reopenCounter = LocalAppReopenCounter.current
    val homeTabIndex = remember(state.settings.settings.tabOrder) {
        val ordered = normalizedTabOrder(state.settings.settings.tabOrder).mapNotNull { key ->
            MofukeyTab.entries.firstOrNull { it.key == key }
        }
        ordered.indexOf(MofukeyTab.Home).coerceAtLeast(0)
    }
    val tabState = rememberMochiTabScaffoldState(initialIndex = homeTabIndex)
    var startupUpdate by remember { mutableStateOf<UpdateCheckResult?>(null) }

    LaunchedEffect(pendingReview) {
        if (pendingReview != null) {
            delay(3500)
            state.profile.approvePendingReview()
            toast.show("资料审核通过，新的内容已生效")
        }
    }

    LaunchedEffect(Unit) {
        if (state.update.autoCheck) {
            val result = checkMofukeyUpdate(updateClient, appVersion, state.update.channel)
            if (result.hasUpdate) {
                startupUpdate = result
            }
        }
    }

    LaunchedEffect(reopenCounter) {
        if (reopenCounter > 0) {
            nav.popToRootImmediately()
            tabState.select(homeTabIndex)
        }
    }

    MochiNavHost(nav, Modifier.fillMaxSize()) { route ->
        when {
            route == Root -> MofukeyTabs(
                state = state,
                tabState = tabState,
                onOpen = { nav.push(it) },
                onMessage = { toast.show(it) },
            )

            route == SearchRoute -> SearchScreen(
                state = state,
                onOpenProfile = { nav.push("$UserPrefix$it") },
                onOpenPost = { nav.push("$PostPrefix$it") },
                onOpenBoard = { nav.push("$BoardPrefix$it") },
            )

            route == ThemeRoute -> ThemeScreen(
                settingsState = state.settings,
                onMessage = { toast.show(it) },
            )

            route == ShopRoute -> ShopScreen(
                profileState = state.profile,
                onMessage = { toast.show(it) },
            )

            route == SettingsRoute -> SettingsScreen(
                profileState = state.profile,
                auth = state.auth,
                socialState = state.social,
                onOpenProfileEdit = { nav.push(ProfileEditRoute) },
                onOpenAbout = { nav.push(AboutRoute) },
                onOpenAdmin = { nav.push(AdminRoute) },
                onMessage = { toast.show(it) },
                onLogout = state::logout,
            )

            route == ProfileEditRoute -> ProfileEditScreen(
                authState = state.auth,
                profileState = state.profile,
                onOpenMembership = { nav.push(MembershipRoute) },
                onMessage = { toast.show(it) },
            )

            route == AboutRoute -> AboutScreen(updateState = state.update)
            route == AdminRoute -> AdminAccountsScreen(
                auth = state.auth,
                onMessage = { toast.show(it) },
            )
            route.startsWith(StatsPrefix) -> MyStatsScreen(
                kind = route.removePrefix(StatsPrefix),
                profileState = state.profile,
                socialState = state.social,
                onOpenUser = { nav.push("$UserPrefix$it") },
                onOpenPost = { nav.push("$PostPrefix$it") },
            )

            route == MembershipRoute -> MembershipScreen(
                profileState = state.profile,
                accountId = state.auth.currentHandle.orEmpty().ifBlank {
                    state.auth.currentNumericId?.toString() ?: "local"
                },
                onMessage = { toast.show(it) },
            )

            route == OfficialMessagesRoute -> OfficialMessagesScreen(
                state = state,
                onMessage = { toast.show(it) },
            )

            route == ComposeRoute -> PostComposerScreen(
                socialState = state.social,
                profileState = state.profile,
                initialBoardId = null,
                onPublished = { nav.pop() },
                onMessage = { toast.show(it) },
            )

            route.startsWith(BoardComposePrefix) -> {
                val boardId = route.removePrefix(BoardComposePrefix)
                PostComposerScreen(
                    socialState = state.social,
                    profileState = state.profile,
                    initialBoardId = boardId,
                    onPublished = { nav.pop() },
                    onMessage = { toast.show(it) },
                )
            }

            route.startsWith(BoardPrefix) -> {
                val boardId = route.removePrefix(BoardPrefix)
                BoardDetailScreen(
                    boardId = boardId,
                    state = state,
                    onOpenComposer = { nav.push("$BoardComposePrefix$boardId") },
                    onOpenProfile = { nav.push("$UserPrefix$it") },
                    onOpenPost = { nav.push("$PostPrefix$it") },
                    onOpenMedia = { id, index -> nav.push("$MediaPrefix$id/$index") },
                    onMessage = { toast.show(it) },
                )
            }

            route.startsWith(ChatPrefix) -> {
                val userId = route.removePrefix(ChatPrefix)
                ChatDetailScreen(
                    userId = userId,
                    state = state,
                    onOpenInfo = { nav.push("$ChatInfoPrefix$userId") },
                    onMessage = { toast.show(it) },
                )
            }

            route.startsWith(ChatInfoPrefix) -> {
                val userId = route.removePrefix(ChatInfoPrefix)
                ChatInfoScreen(
                    userId = userId,
                    state = state,
                    onOpenProfile = { nav.push("$UserPrefix$it") },
                    onOpenTheme = { nav.push(ThemeRoute) },
                    onMessage = { toast.show(it) },
                )
            }

            route.startsWith(UserPrefix) -> {
                val userId = route.removePrefix(UserPrefix)
                UserProfileScreen(
                    userId = userId,
                    state = state,
                    onOpenChat = { nav.push("$ChatPrefix$it") },
                    onOpenPost = { nav.push("$PostPrefix$it") },
                    onOpenProfile = { nav.push("$UserPrefix$it") },
                    onOpenUserInfo = { nav.push("userinfo/$it") },
                    onOpenMedia = { id, index -> nav.push("$MediaPrefix$id/$index") },
                    onMessage = { toast.show(it) },
                )
            }

            route.startsWith(UserInfoPrefix) -> {
                val userId = route.removePrefix(UserInfoPrefix)
                UserInfoScreen(userId = userId, state = state)
            }

            route.startsWith(PostPrefix) -> {
                val postId = route.removePrefix(PostPrefix)
                PostDetailScreen(
                    postId = postId,
                    state = state,
                    onOpenProfile = { nav.push("$UserPrefix$it") },
                    onOpenComposer = { nav.push("$BoardComposePrefix$it") },
                    onOpenMedia = { id, index -> nav.push("$MediaPrefix$id/$index") },
                    onMessage = { toast.show(it) },
                )
            }

            route.startsWith(MediaPrefix) -> {
                val rest = route.removePrefix(MediaPrefix)
                val postId = rest.substringBeforeLast('/')
                val startIndex = rest.substringAfterLast('/').toIntOrNull() ?: 0
                MediaViewerScreen(
                    postId = postId,
                    initialIndex = startIndex,
                    state = state,
                    onMessage = { toast.show(it) },
                )
            }

            route.startsWith(InteractionPrefix) -> {
                val kind = route.removePrefix(InteractionPrefix)
                InteractionListScreen(
                    kindKey = kind,
                    onOpenPost = { nav.push("$PostPrefix$it") },
                    onMessage = { toast.show(it) },
                )
            }
        }
    }
    startupUpdate?.let { result ->
        MofukeyUpdateDialog(
            result = result,
            currentVersion = appVersion,
            channel = state.update.channel,
            onDismiss = { startupUpdate = null },
            onOpenRelease = { url -> runCatching { uriHandler.openUri(url) } },
        )
    }
}

@Composable
private fun MofukeyTabs(
    state: MofukeyAppState,
    tabState: MochiTabScaffoldState,
    onOpen: (String) -> Unit,
    onMessage: (String) -> Unit,
) {
    val settings = state.settings.settings
    val orderedTabs = remember(settings.tabOrder) {
        normalizedTabOrder(settings.tabOrder).mapNotNull { key ->
            MofukeyTab.entries.firstOrNull { it.key == key }
        }
    }
    val tabs = remember(orderedTabs) {
        orderedTabs.map { tabItem(label = it.label, icon = it.icon) }.toImmutableList()
    }
    val labels = settings.tabLabelMode
    val tabBehavior = remember(labels, settings.tabMotionEnabled, settings.tabCompact) {
        val iconsOnly = labels == TabLabelMode.IconsOnly
        val compact = settings.tabCompact
        MochiTabBarDefaults.behavior(
            height = if (iconsOnly) 52.dp else if (compact) 56.dp else 64.dp,
            itemWidth = if (iconsOnly) 60.dp else if (compact) 78.dp else 92.dp,
            gel = if (settings.tabMotionEnabled) 0.6f else 0f,
            fuseRadius = if (settings.tabMotionEnabled) 22.dp else 0.dp,
            showLabels = !iconsOnly,
            selectedLabelOnly = labels == TabLabelMode.SelectedOnly,
        )
    }
    val railBehavior = remember(labels) {
        MochiNavigationRailDefaults.behavior(
            showLabels = labels != TabLabelMode.IconsOnly,
            selectedLabelOnly = labels != TabLabelMode.All,
        )
    }
    val railStyle = if (settings.tabFloatingRail) {
        MochiNavigationRailStyle.Floating
    } else {
        MochiNavigationRailStyle.Docked
    }
    MochiTabScaffold(
        items = tabs,
        adaptiveNavigation = settings.tabAdaptiveNavigation,
        modifier = Modifier.fillMaxSize(),
        state = tabState,
        behavior = tabBehavior,
        collapseOnScroll = settings.tabCollapseOnScroll,
        swipeBetweenTabs = settings.tabSwipeEnabled,
        railBehavior = railBehavior,
        railStyle = railStyle,
    ) { index ->
        when (orderedTabs.getOrNull(index) ?: return@MochiTabScaffold) {
            MofukeyTab.Home -> HomeScreen(
                state = state,
                isActive = tabState.selectedIndex == index,
                onCreatePost = { onOpen(ComposeRoute) },
                onOpenSearch = { onOpen(SearchRoute) },
                onOpenOfficialMessages = { onOpen(OfficialMessagesRoute) },
                onOpenProfile = { onOpen("$UserPrefix$it") },
                onOpenPost = { onOpen("$PostPrefix$it") },
                onOpenMedia = { id, index -> onOpen("$MediaPrefix$id/$index") },
                onMessage = onMessage,
            )

            MofukeyTab.Circles -> CirclesScreen(
                state = state,
                isActive = tabState.selectedIndex == index,
                onOpenBoard = { onOpen("$BoardPrefix$it") },
                onMessage = onMessage,
            )

            MofukeyTab.Messages -> MessagesScreen(
                state = state,
                isActive = tabState.selectedIndex == index,
                onMessage = onMessage,
                onOpenChat = { onOpen("$ChatPrefix$it") },
                onOpenInteraction = { onOpen("$InteractionPrefix$it") },
                onOpenPost = { onOpen("$PostPrefix$it") },
            )

            MofukeyTab.Me -> MeScreen(
                profileState = state.profile,
                socialState = state.social,
                authState = state.auth,
                onOpenTheme = { onOpen(ThemeRoute) },
                onOpenShop = { onOpen(ShopRoute) },
                onOpenMembership = { onOpen(MembershipRoute) },
                onOpenSettings = { onOpen(SettingsRoute) },
                onOpenAbout = { onOpen(AboutRoute) },
                onOpenStats = { onOpen("$StatsPrefix$it") },
                onLogout = state::logout,
            )
        }
    }
}

private fun tabItem(label: String, icon: String) = MochiTabItem(
    label = label,
    selectedIcon = { tint ->
        MochiLucideIcon(icon, tint = tint, style = MochiIconStyle.Filled)
    },
    icon = { tint ->
        MochiLucideIcon(icon, tint = tint)
    },
)

@Composable
internal fun RootPage(
    title: String,
    actions: (@Composable RowScope.() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    contentSpacing: Dp = MochiListDefaults.SectionSpacing,
    content: LazyListScope.() -> Unit,
) {
    MochiLazyCompactTitleScaffold(
        title = "",
        navigationIcon = { RootTitle(title) },
        actions = actions,
        listState = listState,
        contentSpacing = contentSpacing,
        content = content,
    )
}

@Composable
internal fun RootTitle(title: String) {
    Text(
        text = title,
        style = MochiTheme.textStyles.headlineSmall.prominent(),
        color = MochiTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.semantics { heading() },
    )
}
