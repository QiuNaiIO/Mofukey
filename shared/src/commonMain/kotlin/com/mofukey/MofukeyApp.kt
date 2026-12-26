package com.mofukey

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import ui.feice.mochi.basic.MochiTabBarDefaults
import ui.feice.mochi.basic.MochiTabItem
import ui.feice.mochi.basic.MochiToastHost
import ui.feice.mochi.basic.Text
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
import ui.feice.mochi.navigation.rememberMochiNavigator
import ui.feice.mochi.navigation.rememberMochiTabScaffoldState
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

private const val Root = "root"
private const val ThemeRoute = "me/theme"
private const val ShopRoute = "me/shop"
private const val SettingsRoute = "me/settings"
private const val ProfileEditRoute = "me/profile/edit"
private const val AboutRoute = "me/about"
private const val MembershipRoute = "me/membership"
private const val OfficialMessagesRoute = "messages/official"
private const val ComposeRoute = "compose"
private const val BoardPrefix = "board/"
private const val BoardComposePrefix = "compose/"
private const val ChatPrefix = "chat/"
private const val UserPrefix = "user/"

@Composable
fun MofukeyApp() {
    val store = LocalKeyValueStore.current
    val crypto = LocalPlatformCrypto.current
    val state = remember { MofukeyAppState(store, crypto) }
    val settings = state.settings.settings
    val materials = remember(settings) { settings.toMaterials() }

    MochiTheme(controller = state.settings.controller, materials = materials) {
        val toast = rememberMochiToastState()
        ProvideMochiOverscroll {
            when (state.stage) {
                AppStage.Splash -> MofukeySplashScreen(onFinished = state::finishSplash)
                AppStage.Auth -> MofukeyAuthScreen(
                    auth = state.auth,
                    onAuthenticated = state::onAuthenticated,
                )

                AppStage.Main -> MofukeyMain(state = state, toast = toast)
            }
            MochiToastHost(toast)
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

    LaunchedEffect(pendingReview) {
        if (pendingReview != null) {
            delay(3500)
            state.profile.approvePendingReview()
            toast.show("资料审核通过，新的内容已生效")
        }
    }

    MochiNavHost(nav, Modifier.fillMaxSize()) { route ->
        when {
            route == Root -> MofukeyTabs(
                state = state,
                onOpen = { nav.push(it) },
                onMessage = { toast.show(it) },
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
                onMessage = { toast.show(it) },
                onLogout = state::logout,
            )

            route == ProfileEditRoute -> ProfileEditScreen(
                authState = state.auth,
                profileState = state.profile,
                onOpenShop = { nav.push(ShopRoute) },
                onMessage = { toast.show(it) },
            )

            route == AboutRoute -> AboutScreen()

            route == MembershipRoute -> MembershipScreen(
                profileState = state.profile,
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
                    onMessage = { toast.show(it) },
                )
            }

            route.startsWith(ChatPrefix) -> {
                val userId = route.removePrefix(ChatPrefix)
                ChatDetailScreen(
                    userId = userId,
                    state = state,
                    onMessage = { toast.show(it) },
                )
            }

            route.startsWith(UserPrefix) -> {
                val userId = route.removePrefix(UserPrefix)
                UserProfileScreen(
                    userId = userId,
                    state = state,
                    onOpenChat = { nav.push("$ChatPrefix$it") },
                    onMessage = { toast.show(it) },
                )
            }
        }
    }
}

@Composable
private fun MofukeyTabs(
    state: MofukeyAppState,
    onOpen: (String) -> Unit,
    onMessage: (String) -> Unit,
) {
    val tabs = remember {
        persistentListOf(
            tabItem(label = "主页", icon = "house"),
            tabItem(label = "圈子", icon = "users-round"),
            tabItem(label = "消息", icon = "message-circle"),
            tabItem(label = "我的", icon = "user-round"),
        )
    }

    val settings = state.settings.settings
    val labels = settings.tabLabelMode
    val tabBehavior = remember(labels, settings.tabMotionEnabled) {
        val iconsOnly = labels == TabLabelMode.IconsOnly
        MochiTabBarDefaults.behavior(
            height = if (iconsOnly) 52.dp else 64.dp,
            itemWidth = if (iconsOnly) 60.dp else 92.dp,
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
    val tabState = rememberMochiTabScaffoldState()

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
        when (index) {
            0 -> HomeScreen(
                state = state,
                onCreatePost = { onOpen(ComposeRoute) },
                onOpenOfficialMessages = { onOpen(OfficialMessagesRoute) },
                onOpenProfile = { onOpen("$UserPrefix$it") },
                onMessage = onMessage,
            )

            1 -> CirclesScreen(
                state = state,
                onOpenBoard = { onOpen("$BoardPrefix$it") },
                onMessage = onMessage,
            )

            2 -> MessagesScreen(
                state = state,
                onMessage = onMessage,
                onOpenChat = { onOpen("$ChatPrefix$it") },
            )

            else -> MeScreen(
                profileState = state.profile,
                socialState = state.social,
                authState = state.auth,
                onOpenTheme = { onOpen(ThemeRoute) },
                onOpenShop = { onOpen(ShopRoute) },
                onOpenMembership = { onOpen(MembershipRoute) },
                onOpenSettings = { onOpen(SettingsRoute) },
                onOpenAbout = { onOpen(AboutRoute) },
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
    contentSpacing: Dp = MochiListDefaults.SectionSpacing,
    content: LazyListScope.() -> Unit,
) {
    MochiLazyCompactTitleScaffold(
        title = "",
        navigationIcon = { RootTitle(title) },
        actions = actions,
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
