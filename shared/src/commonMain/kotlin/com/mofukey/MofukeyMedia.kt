package com.mofukey

import kotlinx.serialization.Serializable

@Serializable
enum class MediaType {
    Image,
    Video,
    Gif,
}

@Serializable
data class MediaItem(
    val id: String,
    val type: MediaType,
    val width: Int,
    val height: Int,
    val thumbnailUrl: String? = null,
    val originalUrl: String? = null,
    val videoUrl: String? = null,
    val durationMs: Long? = null,
    val sourceKey: String? = null,
    val hdr: Boolean = false,
)

enum class MediaLayoutMode {
    Single,
    Grid,
}

data class MediaCell(
    val item: MediaItem,
    val index: Int,
    val row: Int,
    val column: Int,
    val overflowCount: Int = 0,
)

data class MediaLayoutResult(
    val mode: MediaLayoutMode,
    val cells: List<MediaCell>,
    val totalCount: Int,
    val remainingCount: Int,
    val columns: Int,
    val singleAspectRatio: Float? = null,
)

/**
 * 酷安风媒体展示计算：单媒体按比例展示，多媒体最多 3 列 9 格。
 * 这里不依赖 Compose，Android、桌面等平台共用同一套顺序与数量结果。
 */
object MediaLayoutEngine {
    const val MaxColumns = 3
    const val MaxVisible = 9

    private const val MinSingleAspectRatio = 1f / 1.8f
    private const val MaxSingleAspectRatio = 16f / 9f

    fun visibleCount(totalCount: Int): Int =
        totalCount.coerceAtLeast(0).coerceAtMost(MaxVisible)

    fun remainingCount(totalCount: Int): Int =
        (totalCount.coerceAtLeast(0) - MaxVisible).coerceAtLeast(0)

    fun layout(items: List<MediaItem>): MediaLayoutResult {
        val total = items.size
        if (total == 0) {
            return MediaLayoutResult(
                mode = MediaLayoutMode.Grid,
                cells = emptyList(),
                totalCount = 0,
                remainingCount = 0,
                columns = MaxColumns,
            )
        }
        if (total == 1) {
            val item = items.first()
            val rawAspect = if (item.width > 0 && item.height > 0) {
                item.width.toFloat() / item.height.toFloat()
            } else {
                1f
            }
            return MediaLayoutResult(
                mode = MediaLayoutMode.Single,
                cells = listOf(MediaCell(item = item, index = 0, row = 0, column = 0)),
                totalCount = 1,
                remainingCount = 0,
                columns = 1,
                singleAspectRatio = rawAspect.coerceIn(MinSingleAspectRatio, MaxSingleAspectRatio),
            )
        }

        val visible = visibleCount(total)
        val remaining = remainingCount(total)
        val cells = items.take(visible).mapIndexed { index, item ->
            MediaCell(
                item = item,
                index = index,
                row = index / MaxColumns,
                column = index % MaxColumns,
                overflowCount = if (index == MaxVisible - 1) remaining else 0,
            )
        }
        return MediaLayoutResult(
            mode = MediaLayoutMode.Grid,
            cells = cells,
            totalCount = total,
            remainingCount = remaining,
            columns = MaxColumns,
        )
    }
}

internal fun imageMedia(
    id: String,
    sourceKey: String,
    width: Int = 1200,
    height: Int = 800,
    type: MediaType = MediaType.Image,
    hdr: Boolean = false,
): MediaItem = MediaItem(
    id = id,
    type = type,
    width = width,
    height = height,
    thumbnailUrl = sourceKey,
    originalUrl = sourceKey,
    sourceKey = sourceKey,
    hdr = hdr,
)

internal fun videoMedia(
    id: String,
    sourceKey: String,
    durationMs: Long = 84_000L,
    width: Int = 1920,
    height: Int = 1080,
): MediaItem = MediaItem(
    id = id,
    type = MediaType.Video,
    width = width,
    height = height,
    thumbnailUrl = sourceKey,
    videoUrl = sourceKey,
    durationMs = durationMs,
    sourceKey = sourceKey,
)

internal fun sampleGalleryMedia(prefix: String, count: Int): List<MediaItem> =
    List(count) { index ->
        val key = when (index % 6) {
            0 -> "post_1"
            1 -> "post_video"
            2 -> "post_2"
            3 -> "post_3"
            4 -> "post_4"
            else -> "post_5"
        }
        when (index % 6) {
            1 -> videoMedia("$prefix-video-${index + 1}", key, 84_000L)
            4 -> imageMedia(
                id = "$prefix-gif-${index + 1}",
                sourceKey = key,
                type = MediaType.Gif,
            )
            5 -> imageMedia(
                id = "$prefix-hdr-${index + 1}",
                sourceKey = key,
                hdr = true,
            )
            else -> imageMedia("$prefix-image-${index + 1}", key)
        }
    }

internal fun FeedPost.resolvedMedia(): List<MediaItem> {
    if (media.isNotEmpty()) return media
    val video = videoKey?.let {
        videoMedia(
            id = "$id-video",
            sourceKey = it,
            durationMs = parseMediaDuration(videoDuration),
        )
    }
    if (video != null) return listOf(video)
    val image = imageKey?.let { imageMedia("$id-image", it) }
    return listOfNotNull(image)
}

private fun parseMediaDuration(text: String?): Long {
    val parts = text?.split(':')?.mapNotNull { it.toLongOrNull() } ?: return 0L
    return when (parts.size) {
        2 -> (parts[0] * 60L + parts[1]) * 1000L
        3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]) * 1000L
        else -> 0L
    }
}
