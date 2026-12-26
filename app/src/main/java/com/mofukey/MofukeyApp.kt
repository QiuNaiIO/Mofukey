package com.mofukey

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiTabItem
import ui.feice.mochi.basic.MochiToastHost
import ui.feice.mochi.basic.Text
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.effect.overscroll.ProvideMochiOverscroll
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.navigation.MochiNavHost
import ui.feice.mochi.navigation.MochiTabScaffold
import ui.feice.mochi.navigation.rememberMochiNavigator
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

private const val Root = "root"
private const val ThemeRoute = "me/theme"
private const val SettingsRoute = "me/settings"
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
                        onOpen = { nav.push(it) },
                    )

                    ThemeRoute -> ThemeScreen(
                        settingsState = settingsState,
                        onMessage = { toast.show(it) },
                    )

                    SettingsRoute -> SettingsScreen(
                        profileState = profileState,
                        onOpenTheme = { nav.push(ThemeRoute) },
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
    onOpen: (String) -> Unit,
) {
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
            0 -> RootPage(title = "主页") {}
            1 -> RootPage(title = "圈子") {}
            2 -> RootPage(title = "消息") {}
            else -> MeScreen(
                profileState = profileState,
                onOpenTheme = { onOpen(ThemeRoute) },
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
internal fun RootPage(title: String, content: LazyListScope.() -> Unit) {
    MochiLazyCompactTitleScaffold(
        title = "",
        navigationIcon = { RootTitle(title) },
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
