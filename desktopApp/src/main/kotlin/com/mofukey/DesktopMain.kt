package com.mofukey

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.io.File

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Mofukey",
        state = rememberWindowState(width = 430.dp, height = 880.dp),
    ) {
        val store = remember {
            DesktopKeyValueStore(File(System.getProperty("user.home"), ".mofukey/settings.properties"))
        }
        val images = remember { DesktopPlatformImages() }
        val imagePicker = remember { DesktopProfileImagePicker() }
        val resourcePicker = remember { DesktopResourcePicker() }
        val voiceRecorder = remember { DesktopVoiceRecorder() }
        val crypto = remember { DesktopCrypto() }
        val tilt = remember { DesktopTilt() }
        val appInfo = remember { DesktopAppInfo() }
        val updateClient = remember { DesktopUpdateClient() }
        CompositionLocalProvider(
            LocalKeyValueStore provides store,
            LocalPlatformImages provides images,
            LocalProfileImagePicker provides imagePicker,
            LocalPlatformResourcePicker provides resourcePicker,
            LocalPlatformVoiceRecorder provides voiceRecorder,
            LocalPlatformBackend provides DesktopBackend(),
            LocalPlatformCrypto provides crypto,
            LocalPlatformTilt provides tilt,
            LocalPlatformAppInfo provides appInfo,
            LocalPlatformUpdateClient provides updateClient,
            LocalAppReopenCounter provides 0,
        ) {
            MofukeyApp()
        }
    }
}
