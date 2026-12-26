package com.mofukey

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiTabItem
import ui.feice.mochi.basic.MochiTabBarDefaults
import ui.feice.mochi.basic.MochiToastHost
import ui.feice.mochi.basic.Text
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.effect.overscroll.ProvideMochiOverscroll
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.navigation.MochiNavHost
import ui.feice.mochi.navigation.MochiNavigationRailDefaults
import ui.feice.mochi.navigation.MochiNavigationRailStyle
import ui.feice.mochi.navigation.MochiTabScaffold
import ui.feice.mochi.navigation.rememberMochiNavigator
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

private const val Root = "root"
private const val ThemeRoute = "me/theme"
private const val ShopRoute = "me/shop"
private const val SettingsRoute = "me/settings"
private const val ProfileEditRoute = "me/profile/edit"
private const val AboutRoute = "me/about"

@Composable
fun MofukeyApp() {
    val context = LocalContext.current
    val settingsState = remember { MofukeySettingsState(context) }
    val profileState = remember { MofukeyProfileState(context) }
    val settings = settingsState.settings
    val materials = remember(settings) { settings.toMaterials() }

    MochiTheme(controller = settingsState.controller, materials = materials) {
        val nav = rememberMochiNavigator(Root)
        val toast = rememberMochiToastState()

        ProvideMochiOverscroll {
            MochiNavHost(nav, Modifier.fillMaxSize()) { route ->
                when (route) {
                    Root -> MofukeyTabs(
                        profileState = profileState,
                        settingsState = settingsState,
                        onOpen = { nav.push(it) },
                        onMessage = { toast.show(it) },
                    )

                    ThemeRoute -> ThemeScreen(
                        settingsState = settingsState,
                        onMessage = { toast.show(it) },
                    )

                    ShopRoute -> ShopScreen(
                        profileState = profileState,
                        onMessage = { toast.show(it) },
                    )

                    SettingsRoute -> SettingsScreen(
                        profileState = profileState,
                        onOpenTheme = { nav.push(ThemeRoute) },
                        onOpenProfileEdit = { nav.push(ProfileEditRoute) },
                        onMessage = { toast.show(it) },
                    )

                    ProfileEditRoute -> ProfileEditScreen(
                        profileState = profileState,
                        onMessage = { toast.show(it) },
                    )

                    AboutRoute -> AboutScreen()
                }
            }
            MochiToastHost(toast)
        }
    }
}

@Composable
private fun MofukeyTabs(
    profileState: MofukeyProfileState,
    settingsState: MofukeySettingsState,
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

    val settings = settingsState.settings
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

    MochiTabScaffold(
        items = tabs,
        adaptiveNavigation = settings.tabAdaptiveNavigation,
        modifier = Modifier.fillMaxSize(),
        behavior = tabBehavior,
        collapseOnScroll = settings.tabCollapseOnScroll,
        swipeBetweenTabs = settings.tabSwipeEnabled,
        railBehavior = railBehavior,
        railStyle = railStyle,
    ) { index ->
        when (index) {
            0 -> HomeScreen(onMessage = onMessage)
            1 -> CirclesScreen(onMessage = onMessage)
            2 -> MessagesScreen(onMessage = onMessage)
            else -> MeScreen(
                profileState = profileState,
                onOpenTheme = { onOpen(ThemeRoute) },
                onOpenShop = { onOpen(ShopRoute) },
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
    content: LazyListScope.() -> Unit,
) {
    MochiLazyCompactTitleScaffold(
        title = "",
        navigationIcon = { RootTitle(title) },
        actions = actions,
        content = content,
    )
}

@Composable
private fun RootTitle(title: String) {
    Text(
        text = title,
        style = MochiTheme.textStyles.headlineSmall.prominent(),
        color = MochiTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.semantics { heading() },
    )
}
