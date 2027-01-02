package com.mofukey

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.serialization.Serializable

enum class ProfileImageKind { Avatar, Cover, NameBadge }

@Serializable
enum class ResourceKind(val label: String) {
    Voice("语音"),
    Image("图片"),
    Video("视频"),
    File("文件"),
}

sealed interface ProfileImagePickResult {
    data class Picked(val path: String) : ProfileImagePickResult
    data object Cancelled : ProfileImagePickResult
    data object Failed : ProfileImagePickResult
}

sealed interface ResourcePickResult {
    data class Picked(
        val kind: ResourceKind,
        val path: String,
        val displayName: String,
    ) : ResourcePickResult

    data object Cancelled : ResourcePickResult
    data object Failed : ResourcePickResult
}

interface ProfileImagePicker {
    fun pick(kind: ProfileImageKind, onResult: (ProfileImagePickResult) -> Unit)
}

interface PlatformResourcePicker {
    fun pick(kind: ResourceKind, onResult: (ResourcePickResult) -> Unit)
}

interface PlatformVoiceRecorder {
    val isAvailable: Boolean
    fun start(onStarted: (Boolean) -> Unit)
    fun stop(onResult: (ResourcePickResult) -> Unit)
    fun cancel()
}

interface PlatformShare {
    fun shareText(title: String, text: String, onResult: (Boolean) -> Unit)
}

interface PlatformBackend {
    suspend fun submitReport(
        targetType: String,
        targetId: String,
        reason: String,
        content: String,
        reporter: String,
    ): Boolean

    suspend fun paymentMethods(): String?

    suspend fun createPaymentOrder(payload: String): String?

    suspend fun fetchPaymentOrder(orderId: String, token: String): String?

    suspend fun syncPaymentOrder(orderId: String, token: String): String?

    suspend fun completeDemoPayment(orderId: String, token: String): String?
}

interface PlatformImages {
    @Composable
    fun rememberSampleImage(key: String): ImageBitmap?

    @Composable
    fun rememberLocalImage(path: String?): ImageBitmap?
}

interface PlatformCrypto {
    fun sha256(value: String): String
}

data class TiltAngles(val x: Float = 0f, val y: Float = 0f)

interface PlatformTilt {
    @Composable
    fun rememberTilt(): TiltAngles
}

interface PlatformAppInfo {
    val versionName: String
}

interface PlatformUpdateClient {
    suspend fun fetchReleaseJson(): String?
}

interface PlatformVideoPlayer {
    @Composable
    fun VideoPlayer(sourceKey: String, modifier: Modifier = Modifier)
}

interface KeyValueStore {
    fun getString(key: String, default: String? = null): String?
    fun getInt(key: String, default: Int): Int
    fun getFloat(key: String, default: Float): Float
    fun getBoolean(key: String, default: Boolean): Boolean
    fun getStringSet(key: String, default: Set<String>): Set<String>

    fun putString(key: String, value: String)
    fun putInt(key: String, value: Int)
    fun putFloat(key: String, value: Float)
    fun putBoolean(key: String, value: Boolean)
    fun putStringSet(key: String, value: Set<String>)
    fun remove(vararg keys: String)
}

val LocalKeyValueStore = staticCompositionLocalOf<KeyValueStore> {
    error("LocalKeyValueStore 尚未提供")
}

val LocalPlatformImages = staticCompositionLocalOf<PlatformImages> {
    error("LocalPlatformImages 尚未提供")
}

val LocalProfileImagePicker = staticCompositionLocalOf<ProfileImagePicker> {
    error("LocalProfileImagePicker 尚未提供")
}

val LocalPlatformResourcePicker = staticCompositionLocalOf<PlatformResourcePicker> {
    error("LocalPlatformResourcePicker 尚未提供")
}

val LocalPlatformVoiceRecorder = staticCompositionLocalOf<PlatformVoiceRecorder> {
    error("LocalPlatformVoiceRecorder 尚未提供")
}

val LocalPlatformCrypto = staticCompositionLocalOf<PlatformCrypto> {
    error("LocalPlatformCrypto 尚未提供")
}

val LocalPlatformTilt = staticCompositionLocalOf<PlatformTilt> {
    error("LocalPlatformTilt 尚未提供")
}

val LocalPlatformAppInfo = staticCompositionLocalOf<PlatformAppInfo> {
    error("LocalPlatformAppInfo 尚未提供")
}

val LocalPlatformUpdateClient = staticCompositionLocalOf<PlatformUpdateClient> {
    error("LocalPlatformUpdateClient 尚未提供")
}

val LocalPlatformVideoPlayer = compositionLocalOf<PlatformVideoPlayer?> { null }
val LocalPlatformShare = compositionLocalOf<PlatformShare?> { null }
val LocalPlatformBackend = compositionLocalOf<PlatformBackend?> { null }

/** 每次应用从后台回到前台或系统恢复页面时递增；0 表示首次启动。 */
val LocalAppReopenCounter = compositionLocalOf { 0 }

@Composable
fun rememberProfileImage(path: String?): ImageBitmap? =
    LocalPlatformImages.current.rememberLocalImage(path)

@Composable
fun MofukeyImage(
    key: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val image = LocalPlatformImages.current.rememberSampleImage(key)
    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    }
}
