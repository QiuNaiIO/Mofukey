package com.mofukey

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.Color
import java.awt.FileDialog
import java.awt.Frame
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Properties
import javax.imageio.ImageIO
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image

class DesktopKeyValueStore(private val file: File) : KeyValueStore {
    private val properties = Properties().apply {
        if (file.exists()) {
            runCatching { file.inputStream().use(::load) }
        }
    }

    override fun getString(key: String, default: String?): String? = properties.getProperty(key) ?: default

    override fun getInt(key: String, default: Int): Int =
        properties.getProperty(key)?.toIntOrNull() ?: default

    override fun getFloat(key: String, default: Float): Float =
        properties.getProperty(key)?.toFloatOrNull() ?: default

    override fun getBoolean(key: String, default: Boolean): Boolean =
        properties.getProperty(key)?.toBooleanStrictOrNull() ?: default

    override fun getStringSet(key: String, default: Set<String>): Set<String> {
        val raw = properties.getProperty(key) ?: return default
        if (raw.isEmpty()) return emptySet()
        return raw.split(SetSeparator).filter { it.isNotEmpty() }.toSet()
    }

    override fun putString(key: String, value: String) {
        properties.setProperty(key, value)
        save()
    }

    override fun putInt(key: String, value: Int) = putString(key, value.toString())

    override fun putFloat(key: String, value: Float) = putString(key, value.toString())

    override fun putBoolean(key: String, value: Boolean) = putString(key, value.toString())

    override fun putStringSet(key: String, value: Set<String>) {
        properties.setProperty(key, value.joinToString(SetSeparator))
        save()
    }

    override fun remove(vararg keys: String) {
        keys.forEach(properties::remove)
        save()
    }

    private fun save() {
        runCatching {
            file.parentFile?.mkdirs()
            file.outputStream().use { output -> properties.store(output, "Mofukey settings") }
        }
    }

    private companion object {
        const val SetSeparator = "\u001F"
    }
}

class DesktopPlatformImages : PlatformImages {
    @Composable
    override fun rememberSampleImage(key: String): ImageBitmap? = remember(key) {
        runCatching {
            val loader = DesktopPlatformImages::class.java.classLoader
            val stream = loader.getResourceAsStream("images/$key.jpg")
                ?: loader.getResourceAsStream("images/$key.png")
                ?: return@runCatching null
            Image.makeFromEncoded(stream.use { it.readBytes() }).toComposeImageBitmap()
        }.getOrNull()
    }

    @Composable
    override fun rememberLocalImage(path: String?): ImageBitmap? {
        val bitmap by produceState<ImageBitmap?>(initialValue = null, path) {
            value = withContext(Dispatchers.IO) {
                path?.let { file ->
                    runCatching {
                        val bytes = File(file).takeIf { it.exists() }?.readBytes() ?: return@runCatching null
                        Image.makeFromEncoded(bytes).toComposeImageBitmap()
                    }.getOrNull()
                }
            }
        }
        return bitmap
    }
}

class DesktopProfileImagePicker : ProfileImagePicker {
    override fun pick(kind: ProfileImageKind, onResult: (ProfileImagePickResult) -> Unit) {
        try {
            val dialog = FileDialog(null as Frame?, "选择图片", FileDialog.LOAD)
            dialog.setFilenameFilter { _, name ->
                val lower = name.lowercase()
                lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") ||
                    lower.endsWith(".webp") || lower.endsWith(".bmp")
            }
            dialog.isVisible = true
            val name = dialog.file
            val directory = dialog.directory
            if (name == null || directory == null) {
                onResult(ProfileImagePickResult.Cancelled)
                return
            }
            val source = File(directory, name)
            val destination = when (kind) {
                ProfileImageKind.Avatar -> File(dataDirectory(), "avatar.jpg")
                ProfileImageKind.Cover -> File(dataDirectory(), "cover.jpg")
                ProfileImageKind.NameBadge -> File(dataDirectory(), "badge.jpg")
            }
            val maxDimension = when (kind) {
                ProfileImageKind.Avatar -> 640
                ProfileImageKind.Cover -> 1600
                ProfileImageKind.NameBadge -> 128
            }
            val original = ImageIO.read(source)
            if (original == null) {
                onResult(ProfileImagePickResult.Failed)
                return
            }
            val target = scaleToJpeg(original, maxDimension)
            destination.parentFile?.mkdirs()
            val written = ImageIO.write(target, "jpg", destination)
            onResult(if (written) ProfileImagePickResult.Picked(destination.absolutePath) else ProfileImagePickResult.Failed)
        } catch (_: Throwable) {
            onResult(ProfileImagePickResult.Failed)
        }
    }

    private fun scaleToJpeg(source: BufferedImage, maxDimension: Int): BufferedImage {
        val longest = maxOf(source.width, source.height)
        val scale = if (longest > maxDimension) maxDimension.toFloat() / longest else 1f
        val width = (source.width * scale).roundToInt().coerceAtLeast(1)
        val height = (source.height * scale).roundToInt().coerceAtLeast(1)
        val target = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val graphics = target.createGraphics()
        try {
            graphics.color = Color.WHITE
            graphics.fillRect(0, 0, width, height)
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
            graphics.drawImage(source, 0, 0, width, height, null)
        } finally {
            graphics.dispose()
        }
        return target
    }

    private fun dataDirectory(): File =
        File(System.getProperty("user.home"), ".mofukey")
}

class DesktopResourcePicker : PlatformResourcePicker {
    override fun pick(kind: ResourceKind, onResult: (ResourcePickResult) -> Unit) {
        try {
            val dialog = FileDialog(null as Frame?, "选择${kind.label}", FileDialog.LOAD)
            dialog.setFilenameFilter { _, name -> allowed(kind, name) }
            dialog.isVisible = true
            val name = dialog.file
            val directory = dialog.directory
            if (name == null || directory == null) {
                onResult(ResourcePickResult.Cancelled)
                return
            }
            val source = File(directory, name)
            val extension = source.extension.takeIf { it.isNotBlank() } ?: "bin"
            val destination = File(dataDirectory(), "resources/${kind.name.lowercase()}_${System.currentTimeMillis()}.$extension")
            destination.parentFile?.mkdirs()
            source.inputStream().use { input ->
                destination.outputStream().use { output -> input.copyTo(output) }
            }
            onResult(ResourcePickResult.Picked(kind, destination.absolutePath, source.name))
        } catch (_: Throwable) {
            onResult(ResourcePickResult.Failed)
        }
    }

    private fun allowed(kind: ResourceKind, name: String): Boolean {
        if (kind == ResourceKind.File) return true
        val lower = name.lowercase()
        return when (kind) {
            ResourceKind.Image -> lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
                lower.endsWith(".png") || lower.endsWith(".webp") || lower.endsWith(".bmp") ||
                lower.endsWith(".gif")

            ResourceKind.Video -> lower.endsWith(".mp4") || lower.endsWith(".mov") ||
                lower.endsWith(".mkv") || lower.endsWith(".webm")

            ResourceKind.Voice -> lower.endsWith(".mp3") || lower.endsWith(".wav") ||
                lower.endsWith(".m4a") || lower.endsWith(".ogg") || lower.endsWith(".aac")

            ResourceKind.File -> true
        }
    }

    private fun dataDirectory(): File =
        File(System.getProperty("user.home"), ".mofukey")
}

class DesktopVoiceRecorder : PlatformVoiceRecorder {
    override val isAvailable: Boolean = false

    override fun start(onStarted: (Boolean) -> Unit) {
        onStarted(false)
    }

    override fun stop(onResult: (ResourcePickResult) -> Unit) {
        onResult(ResourcePickResult.Failed)
    }

    override fun cancel() = Unit
}

class DesktopBackend : PlatformBackend {
    override suspend fun submitReport(
        targetType: String,
        targetId: String,
        reason: String,
        content: String,
        reporter: String,
    ): Boolean = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL("https://$MofukeyBackendDomain/api/reports")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 6_000
                readTimeout = 6_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            connection.outputStream.use { output ->
                output.write(
                    reportPayload(
                        targetType = targetType,
                        targetId = targetId,
                        reason = reason,
                        content = content,
                        reporter = reporter,
                    ).toByteArray(Charsets.UTF_8),
                )
            }
            connection.responseCode in 200..299
        } catch (_: Throwable) {
            false
        } finally {
            connection?.disconnect()
        }
    }

    private suspend fun request(method: String, path: String, payload: String? = null): String? =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL("https://$MofukeyBackendDomain$path").openConnection() as HttpURLConnection).apply {
                    requestMethod = method
                    connectTimeout = 8_000
                    readTimeout = 10_000
                    if (payload != null) {
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    }
                }
                if (payload != null) {
                    connection.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                }
                val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
                stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            } catch (_: Throwable) {
                null
            } finally {
                connection?.disconnect()
            }
        }

    override suspend fun paymentMethods(): String? =
        request("GET", "/api/payments/methods")

    override suspend fun createPaymentOrder(payload: String): String? =
        request("POST", "/api/payments/orders", payload)

    override suspend fun fetchPaymentOrder(orderId: String, token: String): String? =
        request(
            "GET",
            "/api/payments/orders/${URLEncoder.encode(orderId, "UTF-8")}?token=${URLEncoder.encode(token, "UTF-8")}",
        )

    override suspend fun syncPaymentOrder(orderId: String, token: String): String? =
        request(
            "POST",
            "/api/payments/orders/${URLEncoder.encode(orderId, "UTF-8")}/sync?token=${URLEncoder.encode(token, "UTF-8")}",
        )

    override suspend fun completeDemoPayment(orderId: String, token: String): String? =
        request(
            "POST",
            "/api/payments/demo/orders/${URLEncoder.encode(orderId, "UTF-8")}/complete?token=${URLEncoder.encode(token, "UTF-8")}",
        )
}

class DesktopUpdateClient : PlatformUpdateClient {
    override suspend fun fetchReleaseJson(): String? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = URL(
                "https://api.github.com/repos/QiuNaiIO/Mofukey/releases?per_page=30",
            ).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = 8_000
                connection.readTimeout = 8_000
                connection.setRequestProperty("Accept", "application/vnd.github+json")
                connection.setRequestProperty("User-Agent", "Mofukey-Desktop")
                if (connection.responseCode !in 200..299) {
                    null
                } else {
                    connection.inputStream.bufferedReader().use { it.readText() }
                }
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }
}

class DesktopCrypto : PlatformCrypto {
    override fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.encodeToByteArray())
            .joinToString("") { byte -> ((byte.toInt() and 0xFF) + 0x100).toString(16).substring(1) }
}

class DesktopAppInfo : PlatformAppInfo {
    override val versionName: String
        get() = System.getProperty("mofukey.version") ?: "0.0.0"
}

class DesktopTilt : PlatformTilt {
    @Composable
    override fun rememberTilt(): TiltAngles {
        val tilt by produceState(initialValue = TiltAngles()) {
            var time = 0f
            while (true) {
                delay(16)
                time += 0.016f
                value = TiltAngles(
                    x = sin(time * 0.8f) * 0.32f,
                    y = cos(time * 0.55f) * 0.22f,
                )
            }
        }
        return tilt
    }
}
