package com.mofukey

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.SharedPreferences
import android.app.Activity
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.MediaRecorder
import android.net.Uri
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AndroidKeyValueStore(private val preferences: SharedPreferences) : KeyValueStore {
    override fun getString(key: String, default: String?): String? = preferences.getString(key, default)

    override fun getInt(key: String, default: Int): Int = preferences.getInt(key, default)

    override fun getFloat(key: String, default: Float): Float = preferences.getFloat(key, default)

    override fun getBoolean(key: String, default: Boolean): Boolean = preferences.getBoolean(key, default)

    override fun getStringSet(key: String, default: Set<String>): Set<String> =
        preferences.getStringSet(key, null)?.toSet() ?: default

    override fun putString(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }

    override fun putInt(key: String, value: Int) {
        preferences.edit().putInt(key, value).apply()
    }

    override fun putFloat(key: String, value: Float) {
        preferences.edit().putFloat(key, value).apply()
    }

    override fun putBoolean(key: String, value: Boolean) {
        preferences.edit().putBoolean(key, value).apply()
    }

    override fun putStringSet(key: String, value: Set<String>) {
        preferences.edit().putStringSet(key, value).apply()
    }

    override fun remove(vararg keys: String) {
        val editor = preferences.edit()
        keys.forEach(editor::remove)
        editor.apply()
    }
}

class AndroidPlatformImages(private val context: Context) : PlatformImages {
    @Composable
    override fun rememberSampleImage(key: String): ImageBitmap? {
        val image by produceState<ImageBitmap?>(initialValue = null, key) {
            value = withContext(Dispatchers.IO) {
                val res = when (key) {
                    "avatar_1" -> R.drawable.avatar_1
                    "avatar_2" -> R.drawable.avatar_2
                    "avatar_3" -> R.drawable.avatar_3
                    "post_1" -> R.drawable.post_1
                    "post_2" -> R.drawable.post_2
                    "post_3" -> R.drawable.post_3
                    "post_4" -> R.drawable.post_4
                    "post_5" -> R.drawable.post_5
                    "post_video" -> R.drawable.post_video
                    "app_logo" -> R.drawable.app_logo
                    "user_avatar" -> R.drawable.user_avatar
                    "contributor_top_xiaoshi" -> R.drawable.contributor_top_xiaoshi
                    "contributor_feice11" -> R.drawable.contributor_feice11
                    "contributor_aliencodingjava" -> R.drawable.contributor_aliencodingjava
                    "contributor_movtery" -> R.drawable.contributor_movtery
                    "contributor_xenith198" -> R.drawable.contributor_xenith198
                    "contributor_yushu789" -> R.drawable.contributor_yushu789
                    else -> null
                }
                res?.let { BitmapFactory.decodeResource(context.resources, it)?.asImageBitmap() }
            }
        }
        return image
    }

    @Composable
    override fun rememberLocalImage(path: String?): ImageBitmap? {
        val image by produceState<ImageBitmap?>(initialValue = null, path) {
            value = withContext(Dispatchers.IO) {
                path?.let { file ->
                    runCatching { BitmapFactory.decodeFile(file)?.asImageBitmap() }.getOrNull()
                }
            }
        }
        return image
    }
}

class AndroidCrypto : PlatformCrypto {
    override fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.encodeToByteArray())
            .joinToString("") { byte -> ((byte.toInt() and 0xFF) + 0x100).toString(16).substring(1) }
}

class AndroidUpdateClient : PlatformUpdateClient {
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
                connection.setRequestProperty("User-Agent", "Mofukey-Android")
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

class AndroidVideoPlayer : PlatformVideoPlayer {
    @Composable
    override fun VideoPlayer(sourceKey: String, modifier: Modifier) {
        val context = LocalContext.current
        val videoView = remember(sourceKey) {
            VideoView(context).apply {
                setBackgroundColor(android.graphics.Color.BLACK)
                val controller = MediaController(context)
                controller.setAnchorView(this)
                setMediaController(controller)
                val resourceId = context.resources.getIdentifier(sourceKey, "raw", context.packageName)
                if (resourceId != 0) {
                    setVideoURI(Uri.parse("android.resource://${context.packageName}/$resourceId"))
                    setOnPreparedListener { player ->
                        player.isLooping = true
                        start()
                    }
                }
            }
        }
        DisposableEffect(videoView) {
            onDispose { videoView.stopPlayback() }
        }
        AndroidView(
            factory = { videoView },
            modifier = modifier,
        )
    }
}

class AndroidShare(private val context: Context) : PlatformShare {
    override fun shareText(title: String, text: String, onResult: (Boolean) -> Unit) {
        val shared = runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(
                Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }.isSuccess
        onResult(shared)
    }
}

class AndroidBackend : PlatformBackend {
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

class AndroidAppInfo(private val context: Context) : PlatformAppInfo {
    override val versionName: String
        get() = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        }.getOrDefault("")
}

class AndroidTilt(private val context: Context) : PlatformTilt {
    @Composable
    override fun rememberTilt(): TiltAngles {
        val view = LocalView.current
        val tilt = remember { mutableStateOf(TiltAngles()) }
        DisposableEffect(context, view) {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (sensorManager == null || sensor == null) {
                return@DisposableEffect onDispose { }
            }
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0] / SensorManager.GRAVITY_EARTH
                    val y = event.values[1] / SensorManager.GRAVITY_EARTH
                    tilt.value = when (view.display?.rotation) {
                        Surface.ROTATION_90 -> TiltAngles(y, x)
                        Surface.ROTATION_180 -> TiltAngles(x, -y)
                        Surface.ROTATION_270 -> TiltAngles(-y, -x)
                        else -> TiltAngles(-x, y)
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
            onDispose { sensorManager.unregisterListener(listener) }
        }
        return tilt.value
    }
}

@Composable
fun rememberAndroidProfileImagePicker(): ProfileImagePicker {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pending = remember { mutableStateOf<Pair<ProfileImageKind, (ProfileImagePickResult) -> Unit>?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val request = pending.value
        pending.value = null
        if (request == null) return@rememberLauncherForActivityResult
        if (uri == null) {
            request.second(ProfileImagePickResult.Cancelled)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val destination = when (request.first) {
                ProfileImageKind.Avatar -> profileImageFile(context, AvatarFileName)
                ProfileImageKind.Cover -> profileImageFile(context, CoverFileName)
                ProfileImageKind.NameBadge -> profileImageFile(context, BadgeFileName)
            }
            val maxDimension = when (request.first) {
                ProfileImageKind.Avatar -> AvatarMaxDimension
                ProfileImageKind.Cover -> CoverMaxDimension
                ProfileImageKind.NameBadge -> BadgeMaxDimension
            }
            val saved = importProfileImage(context, uri, destination, maxDimension)
            request.second(
                if (saved) ProfileImagePickResult.Picked(destination.absolutePath) else ProfileImagePickResult.Failed,
            )
        }
    }

    return remember(launcher) {
        object : ProfileImagePicker {
            override fun pick(kind: ProfileImageKind, onResult: (ProfileImagePickResult) -> Unit) {
                pending.value = kind to onResult
                launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
    }
}

@Composable
fun rememberAndroidResourcePicker(): PlatformResourcePicker {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pending = remember { mutableStateOf<Pair<ResourceKind, (ResourcePickResult) -> Unit>?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val request = pending.value
        pending.value = null
        if (request == null) return@rememberLauncherForActivityResult
        if (uri == null) {
            request.second(ResourcePickResult.Cancelled)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val destination = resourceFile(context, request.first)
            val saved = importResource(context, uri, destination)
            if (saved) {
                request.second(
                    ResourcePickResult.Picked(
                        kind = request.first,
                        path = destination.absolutePath,
                        displayName = resourceDisplayName(context, uri, request.first),
                    ),
                )
            } else {
                request.second(ResourcePickResult.Failed)
            }
        }
    }

    return remember(launcher) {
        object : PlatformResourcePicker {
            override fun pick(kind: ResourceKind, onResult: (ResourcePickResult) -> Unit) {
                pending.value = kind to onResult
                launcher.launch(
                    when (kind) {
                        ResourceKind.Voice -> arrayOf("audio/*")
                        ResourceKind.Image -> arrayOf("image/*")
                        ResourceKind.Video -> arrayOf("video/*")
                        ResourceKind.File -> arrayOf("*/*")
                    },
                )
            }
        }
    }
}

@Composable
fun rememberAndroidVoiceRecorder(): PlatformVoiceRecorder {
    val context = LocalContext.current.applicationContext
    val impl = remember(context) { AndroidVoiceRecorderImpl(context) }
    val hasMicrophone = remember(context) {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
    }
    val pending = remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val callback = pending.value
        pending.value = null
        if (callback == null) return@rememberLauncherForActivityResult
        if (!granted) {
            callback(false)
            return@rememberLauncherForActivityResult
        }
        callback(impl.start())
    }
    return remember(impl, launcher, hasMicrophone) {
        object : PlatformVoiceRecorder {
            override val isAvailable: Boolean = hasMicrophone

            override fun start(onStarted: (Boolean) -> Unit) {
                if (!hasMicrophone) {
                    onStarted(false)
                    return
                }
                if (impl.isRecording) {
                    onStarted(true)
                    return
                }
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    onStarted(impl.start())
                    return
                }
                pending.value = onStarted
                runCatching {
                    launcher.launch(Manifest.permission.RECORD_AUDIO)
                }.onFailure {
                    pending.value = null
                    onStarted(false)
                }
            }

            override fun stop(onResult: (ResourcePickResult) -> Unit) {
                onResult(impl.stop())
            }

            override fun cancel() {
                impl.cancel()
            }
        }
    }
}

private class AndroidVoiceRecorderImpl(
    private val context: Context,
) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    val isRecording: Boolean
        get() = recorder != null

    @Suppress("DEPRECATION")
    fun start(): Boolean {
        if (recorder != null) return true
        val file = File(
            context.filesDir,
            "resources/voice_${System.currentTimeMillis()}.m4a",
        ).also { it.parentFile?.mkdirs() }
        val next = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            MediaRecorder()
        }
        return runCatching {
            next.setAudioSource(MediaRecorder.AudioSource.MIC)
            next.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            next.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            next.setAudioEncodingBitRate(128_000)
            next.setAudioSamplingRate(44_100)
            next.setOutputFile(file.absolutePath)
            next.prepare()
            next.start()
            recorder = next
            outputFile = file
            true
        }.getOrElse {
            runCatching { next.release() }
            file.delete()
            false
        }
    }

    fun stop(): ResourcePickResult {
        val current = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        if (current == null || file == null) return ResourcePickResult.Failed
        val stopped = runCatching { current.stop() }.isSuccess
        runCatching { current.release() }
        if (!stopped || !file.exists() || file.length() == 0L) {
            file.delete()
            return ResourcePickResult.Failed
        }
        return ResourcePickResult.Picked(
            kind = ResourceKind.Voice,
            path = file.absolutePath,
            displayName = "语音消息",
        )
    }

    fun cancel() {
        val current = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        if (current != null) {
            runCatching { current.stop() }
            runCatching { current.release() }
        }
        file?.delete()
    }
}

private const val AvatarFileName = "avatar.jpg"
private const val CoverFileName = "cover.jpg"
private const val BadgeFileName = "badge.jpg"
private const val AvatarMaxDimension = 640
private const val CoverMaxDimension = 1600
private const val BadgeMaxDimension = 128

private fun resourceFile(context: Context, kind: ResourceKind): File {
    val extension = when (kind) {
        ResourceKind.Voice -> "audio"
        ResourceKind.Image -> "jpg"
        ResourceKind.Video -> "mp4"
        ResourceKind.File -> "bin"
    }
    return File(context.filesDir, "resources/${kind.name.lowercase()}_${System.currentTimeMillis()}.$extension")
        .also { it.parentFile?.mkdirs() }
}

private suspend fun importResource(
    context: Context,
    uri: android.net.Uri,
    destination: File,
): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val input = context.contentResolver.openInputStream(uri) ?: return@runCatching false
        input.use { source ->
            destination.outputStream().use { target -> source.copyTo(target) }
        }
        true
    }.getOrDefault(false)
}

private fun resourceDisplayName(context: Context, uri: android.net.Uri, kind: ResourceKind): String {
    var name: String? = null
    runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) name = cursor.getString(0)
        }
    }
    return name?.takeIf { it.isNotBlank() } ?: "${kind.label}资源"
}

private suspend fun importRecordedAudio(context: Context, uri: android.net.Uri): File? =
    withContext(Dispatchers.IO) {
        runCatching {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val extension = when {
                mime.contains("mpeg") -> "mp3"
                mime.contains("mp4") || mime.contains("m4a") -> "m4a"
                mime.contains("3gpp") -> "3gp"
                mime.contains("ogg") -> "ogg"
                else -> "audio"
            }
            val destination = File(
                context.filesDir,
                "resources/voice_${System.currentTimeMillis()}.$extension",
            ).also { it.parentFile?.mkdirs() }
            context.contentResolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output -> input.copyTo(output) }
            } ?: return@runCatching null
            destination
        }.getOrNull()
    }

private fun profileImageFile(context: Context, name: String): File =
    File(context.filesDir, "profile/$name").also { it.parentFile?.mkdirs() }

private suspend fun importProfileImage(
    context: Context,
    uri: android.net.Uri,
    destination: File,
    maxDimension: Int,
): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val bitmap = decodeScaledBitmap(context, uri, maxDimension) ?: return@runCatching false
        try {
            writeJpeg(bitmap, destination)
        } finally {
            bitmap.recycle()
        }
    }.getOrDefault(false)
}

private fun decodeScaledBitmap(context: Context, uri: android.net.Uri, maxDimension: Int): Bitmap? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        decodeModern(context, uri, maxDimension)
    } else {
        decodeLegacy(context, uri, maxDimension)
    }

private fun decodeModern(context: Context, uri: android.net.Uri, maxDimension: Int): Bitmap? {
    val source = ImageDecoder.createSource(context.contentResolver, uri)
    return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        val width = info.size.width.coerceAtLeast(1)
        val height = info.size.height.coerceAtLeast(1)
        val longest = max(width, height)
        if (longest > maxDimension) {
            val scale = maxDimension.toFloat() / longest
            decoder.setTargetSize(
                (width * scale).roundToInt().coerceAtLeast(1),
                (height * scale).roundToInt().coerceAtLeast(1),
            )
        }
    }
}

private fun decodeLegacy(context: Context, uri: android.net.Uri, maxDimension: Int): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    val options = BitmapFactory.Options().apply {
        inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
    }
    var bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
    val orientation = runCatching {
        resolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    bitmap = applyOrientation(bitmap, orientation)

    val longest = max(bitmap.width, bitmap.height)
    if (longest > maxDimension) {
        val scale = maxDimension.toFloat() / longest
        val scaled = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).roundToInt().coerceAtLeast(1),
            (bitmap.height * scale).roundToInt().coerceAtLeast(1),
            true,
        )
        if (scaled !== bitmap) bitmap.recycle()
        bitmap = scaled
    }
    return bitmap
}

private fun sampleSize(width: Int, height: Int, maxDimension: Int): Int {
    var sample = 1
    var longest = max(width, height)
    while (longest / 2 >= maxDimension) {
        longest /= 2
        sample *= 2
    }
    return sample
}

private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
        else -> return bitmap
    }
    val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    if (rotated !== bitmap) bitmap.recycle()
    return rotated
}

private fun writeJpeg(bitmap: Bitmap, destination: File): Boolean {
    val parent = destination.parentFile ?: return false
    if (!parent.exists() && !parent.mkdirs()) return false
    val temp = File(parent, "${destination.name}.tmp")
    val written = temp.outputStream().use { output ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output)
    }
    if (!written) {
        temp.delete()
        return false
    }
    if (destination.exists()) destination.delete()
    if (!temp.renameTo(destination)) {
        temp.copyTo(destination, overwrite = true)
        temp.delete()
    }
    return true
}
