package com.mofukey

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.basic.MochiDialogScrollContent
import ui.feice.mochi.basic.Text
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

enum class UpdateChannel(val label: String) {
    Stable("正式版"),
    Preview("预览版"),
}

@Serializable
internal data class MofukeyRelease(
    @SerialName("tag_name") val tag: String = "",
    val name: String = "",
    val body: String = "",
    val prerelease: Boolean = false,
    val draft: Boolean = false,
    @SerialName("html_url") val url: String = "",
)

internal data class SemanticVersion(
    val major: Int,
    val minor: Int,
    val patch: Int,
) : Comparable<SemanticVersion> {
    override fun compareTo(other: SemanticVersion): Int =
        compareValuesBy(this, other, { it.major }, { it.minor }, { it.patch })

    override fun toString(): String = "$major.$minor.$patch"
}

internal fun parseSemanticVersion(raw: String): SemanticVersion? {
    val parts = raw.trim().removePrefix("v").removePrefix("V").split('.')
    if (parts.size != 3) return null
    return SemanticVersion(
        major = parts[0].toIntOrNull() ?: return null,
        minor = parts[1].toIntOrNull() ?: return null,
        patch = parts[2].toIntOrNull() ?: return null,
    )
}

internal data class UpdateCheckResult(
    val release: MofukeyRelease? = null,
    val currentVersion: SemanticVersion? = null,
    val latestVersion: SemanticVersion? = null,
    val channel: UpdateChannel = UpdateChannel.Stable,
    val hasUpdate: Boolean = false,
    val error: String? = null,
)

class MofukeyUpdateState(private val store: KeyValueStore) {
    var channel by mutableStateOf(
        UpdateChannel.entries.firstOrNull { it.name == store.getString("update_channel") }
            ?: UpdateChannel.Stable,
    )
        private set

    var autoCheck by mutableStateOf(store.getBoolean("update_auto_check", false))
        private set

    fun updateChannel(value: UpdateChannel) {
        channel = value
        store.putString("update_channel", value.name)
    }

    fun updateAutoCheck(value: Boolean) {
        autoCheck = value
        store.putBoolean("update_auto_check", value)
    }
}

internal suspend fun checkMofukeyUpdate(
    client: PlatformUpdateClient,
    currentVersion: String,
    channel: UpdateChannel,
): UpdateCheckResult {
    val json = client.fetchReleaseJson()
        ?: return UpdateCheckResult(
            currentVersion = parseSemanticVersion(currentVersion),
            channel = channel,
            error = "连接更新服务失败，请检查网络后重试",
        )
    val releases = runCatching {
        MofukeyJson.decodeFromString<List<MofukeyRelease>>(json)
    }.getOrNull() ?: return UpdateCheckResult(
        currentVersion = parseSemanticVersion(currentVersion),
        channel = channel,
        error = "更新信息解析失败，请稍后重试",
    )
    val candidates = releases
        .filter { !it.draft }
        .filter { release ->
            when (channel) {
                UpdateChannel.Stable -> !release.prerelease && parseSemanticVersion(release.tag)?.patch == 0
                UpdateChannel.Preview -> true
            }
        }
        .mapNotNull { release ->
            parseSemanticVersion(release.tag)?.let { version -> version to release }
        }
    val latest = candidates.maxByOrNull { it.first }
        ?: return UpdateCheckResult(
            currentVersion = parseSemanticVersion(currentVersion),
            channel = channel,
            error = if (channel == UpdateChannel.Stable) {
                "暂未找到正式版"
            } else {
                "暂未找到可用的预览版"
            },
        )
    val current = parseSemanticVersion(currentVersion)
    return UpdateCheckResult(
        release = latest.second,
        currentVersion = current,
        latestVersion = latest.first,
        channel = channel,
        hasUpdate = current != null && latest.first > current,
    )
}

@Composable
internal fun MofukeyUpdateDialog(
    result: UpdateCheckResult,
    currentVersion: String,
    channel: UpdateChannel,
    onDismiss: () -> Unit,
    onOpenRelease: (String) -> Unit,
) {
    val release = result.release
    val releaseUrl = release?.url.orEmpty()
    val latest = result.latestVersion?.toString()
    val title = when {
        result.error != null -> "检查更新失败"
        result.hasUpdate -> "发现新版本"
        else -> "已是最新版本"
    }
    val message = when {
        result.error != null -> result.error
        result.hasUpdate -> "当前版本 v$currentVersion，最新${channel.label} v${latest.orEmpty()}。"
        else -> "当前已是最新版本。"
    }
    val actions = buildList {
        add(MochiDialogAction("关闭", MochiDialogActionRole.Cancel))
        if (result.hasUpdate && releaseUrl.isNotBlank()) {
            add(
                MochiDialogAction(
                    label = "前往更新",
                    role = MochiDialogActionRole.Primary,
                    onClick = { onOpenRelease(releaseUrl) },
                ),
            )
        }
    }.toTypedArray()
    MochiDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = title,
        message = message,
        actions = persistentListOf(*actions),
        content = {
            if (result.hasUpdate && release != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MofukeyImage(
                        key = "release_preview",
                        contentDescription = "新版本更新插画",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                            .clip(MochiRoundedRectangle(16.dp)),
                    )
                    Text(
                        text = release.name.ifBlank { release.tag },
                        style = MochiTheme.textStyles.headlineSmall.prominent(),
                        color = MochiTheme.colorScheme.onSurface,
                    )
                    MochiDialogScrollContent(maxHeight = 280.dp) {
                        MarkdownText(
                            text = release.body.ifBlank { "该版本暂无更新说明" },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
    )
}
