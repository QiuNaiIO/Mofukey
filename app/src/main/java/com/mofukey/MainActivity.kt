package com.mofukey

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import ui.feice.mochi.basic.MochiToastHost
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.effect.overscroll.ProvideMochiOverscroll
import ui.feice.mochi.navigation.MochiLazyLargeTitleScaffold
import ui.feice.mochi.navigation.MochiNavHost
import ui.feice.mochi.navigation.rememberMochiNavigator
import ui.feice.mochi.theme.ColorSchemeMode
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.ThemeController
import ui.feice.mochi.utils.mochiEnableEdgeToEdge

private const val Home = "home"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 必须在 super.onCreate 前调用，由 Mochi 接管透明系统栏与页面安全区。
        mochiEnableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { MofukeyApp() }
    }
}

/**
 * Mofukey 的空白应用骨架：只接好 Mochi 主题、越界回弹、导航宿主与提示条。
 * 首页正文故意留空，后续按页面内容选择组件并填写。
 */
@Composable
fun MofukeyApp() {
    val controller = remember { ThemeController(ColorSchemeMode.MonetSystem) }

    MochiTheme(controller = controller) {
        val nav = rememberMochiNavigator(Home)
        val toast = rememberMochiToastState()

        ProvideMochiOverscroll {
            MochiNavHost(nav, Modifier.fillMaxSize()) {
                MochiLazyLargeTitleScaffold(title = "Mofukey") {
                    // 首页内容
                }
            }
            MochiToastHost(toast)
        }
    }
}
