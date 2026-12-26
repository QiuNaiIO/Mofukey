package com.mofukey

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ui.feice.mochi.utils.mochiEnableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 必须在 super.onCreate 前调用，由 Mochi 接管透明系统栏与页面安全区。
        mochiEnableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { MofukeyApp() }
    }
}
