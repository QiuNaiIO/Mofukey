package com.mofukey

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiTabItem
import ui.feice.mochi.effect.overscroll.ProvideMochiOverscroll
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.navigation.MochiLazyLargeTitleScaffold
import ui.feice.mochi.navigation.MochiNavHost
import ui.feice.mochi.navigation.MochiTabScaffold
import ui.feice.mochi.navigation.rememberMochiNavigator
import ui.feice.mochi.theme.ColorSchemeMode
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.ThemeController

private const val Root = "root"
private const val Profile = "me/profile"
private const val Settings = "me/settings"
private const val About = "me/about"

@Composable
fun MofukeyApp() {
    val controller = remember { ThemeController(ColorSchemeMode.MonetSystem) }

    MochiTheme(controller = controller) {
        val nav = rememberMochiNavigator(Root)

        ProvideMochiOverscroll {
            MochiNavHost(nav, Modifier.fillMaxSize()) { route ->
                when (route) {
                    Root -> MofukeyTabs(onOpen = { nav.push(it) })
                    Profile -> PlaceholderScreen(title = "个人资料")
                    Settings -> PlaceholderScreen(title = "设置")
                    About -> PlaceholderScreen(title = "关于")
                }
            }
        }
    }
}

@Composable
private fun MofukeyTabs(onOpen: (String) -> Unit) {
    val tabs = remember {
        persistentListOf(
            tabItem(label = "主页", icon = "house"),
            tabItem(label = "圈子", icon = "users-round"),
            tabItem(label = "消息", icon = "message-circle"),
            tabItem(label = "我的", icon = "user-round"),
        )
    }

    MochiTabScaffold(items = tabs, modifier = Modifier.fillMaxSize()) { index ->
        when (index) {
            0 -> BlankTab(title = "主页")
            1 -> BlankTab(title = "圈子")
            2 -> BlankTab(title = "消息")
            else -> MeScreen(
                onOpenProfile = { onOpen(Profile) },
                onOpenSettings = { onOpen(Settings) },
                onOpenAbout = { onOpen(About) },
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
private fun BlankTab(title: String) {
    MochiLazyLargeTitleScaffold(title = title) {
        // 内容留给后续页面
    }
}

@Composable
private fun MeScreen(
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    MochiLazyCompactTitleScaffold(title = "我的") {
        item {
            MochiListSection(header = "导航") {
                MochiListRow(
                    title = "个人资料",
                    leading = { MochiLucideIcon("user-round") },
                    chevron = true,
                    onClick = onOpenProfile,
                )
                MochiListRow(
                    title = "设置",
                    leading = { MochiLucideIcon("settings") },
                    chevron = true,
                    onClick = onOpenSettings,
                )
                MochiListRow(
                    title = "关于",
                    leading = { MochiLucideIcon("info") },
                    chevron = true,
                    onClick = onOpenAbout,
                )
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    MochiLazyCompactTitleScaffold(
        title = title,
        navigationIcon = { MochiBackButton() },
    ) {
        // 内容留给后续页面
    }
}
