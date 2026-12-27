package com.mofukey

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import ui.feice.mochi.utils.mochiEnableEdgeToEdge

class MainActivity : ComponentActivity() {
    private val reopenCounter = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        // 必须在 super.onCreate 前调用，由 Mochi 接管透明系统栏与页面安全区。
        mochiEnableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            reopenCounter.intValue += 1
        }
        setContent {
            val context = LocalContext.current.applicationContext
            val store = remember {
                AndroidKeyValueStore(context.getSharedPreferences("mofukey", Context.MODE_PRIVATE))
            }
            val images = remember { AndroidPlatformImages(context) }
            val imagePicker = rememberAndroidProfileImagePicker()
            val resourcePicker = rememberAndroidResourcePicker()
            val voiceRecorder = rememberAndroidVoiceRecorder()
            val crypto = remember { AndroidCrypto() }
            val tilt = remember { AndroidTilt(context) }
            val appInfo = remember { AndroidAppInfo(context) }
            val updateClient = remember { AndroidUpdateClient() }
            val videoPlayer = remember { AndroidVideoPlayer() }
            val share = remember { AndroidShare(applicationContext) }
            val backend = remember { AndroidBackend() }
            CompositionLocalProvider(
                LocalKeyValueStore provides store,
                LocalPlatformImages provides images,
                LocalProfileImagePicker provides imagePicker,
                LocalPlatformResourcePicker provides resourcePicker,
                LocalPlatformVoiceRecorder provides voiceRecorder,
                LocalPlatformCrypto provides crypto,
                LocalPlatformTilt provides tilt,
                LocalPlatformAppInfo provides appInfo,
                LocalPlatformUpdateClient provides updateClient,
                LocalPlatformVideoPlayer provides videoPlayer,
                LocalPlatformShare provides share,
                LocalPlatformBackend provides backend,
                LocalAppReopenCounter provides reopenCounter.intValue,
            ) {
                MofukeyApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_LAUNCHER)) {
            reopenCounter.intValue += 1
        }
    }
}
