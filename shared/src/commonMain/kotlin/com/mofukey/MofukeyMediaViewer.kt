package com.mofukey

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.MochiBarGroup
import ui.feice.mochi.basic.MochiBarGroupItem
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent
import kotlin.math.abs
import kotlinx.coroutines.launch

@Composable
internal fun MediaViewerScreen(
    postId: String,
    initialIndex: Int,
    state: MofukeyAppState,
    onMessage: (String) -> Unit,
) {
    val media = state.social
        .allPosts(state.profile.profile, state.profile.avatarPath)
        .firstOrNull { it.id == postId }
        ?.resolvedMedia()
        .orEmpty()

    if (media.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            MochiBackButton(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(12.dp),
            )
            Text(
                text = "没有可查看的媒体",
                style = MochiTheme.textStyles.body,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        return
    }

    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, media.lastIndex),
        pageCount = { media.size },
    )
    var zoomed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val platformShare = LocalPlatformShare.current
    LaunchedEffect(pagerState.currentPage) {
        zoomed = false
    }
    val current = media[pagerState.currentPage.coerceIn(0, media.lastIndex)]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        HorizontalPager(
            state = pagerState,
            // 图片页的手势由页面自己处理；视频页交给 Pager，避免和播放器控制冲突。
            userScrollEnabled = current.type == MediaType.Video && !zoomed,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val item = media[page]
            when (item.type) {
                MediaType.Image, MediaType.Gif -> ZoomableMediaImage(
                    item = item,
                    onZoomChanged = { zoomed = it },
                    onSwipe = { direction ->
                        val target = (pagerState.currentPage + direction)
                            .coerceIn(0, media.lastIndex)
                        if (target != pagerState.currentPage) {
                            scope.launch { pagerState.animateScrollToPage(target) }
                        }
                    },
                )

                MediaType.Video -> {
                    val player = LocalPlatformVideoPlayer.current
                    if (player != null) {
                        player.VideoPlayer(
                            sourceKey = item.videoUrl ?: item.sourceKey.orEmpty(),
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        VideoPlayerFallback(item)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MochiBackButton()
            Spacer(Modifier.weight(1f))
            Text(
                text = "${pagerState.currentPage + 1} / ${media.size}",
                style = MochiTheme.textStyles.footnote,
                color = Color.White,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val typeLabel = when (current.type) {
                MediaType.Image -> "图片"
                MediaType.Video -> "视频"
                MediaType.Gif -> "GIF"
            }
            Text(
                text = if (current.hdr) "$typeLabel · HDR" else typeLabel,
                style = MochiTheme.textStyles.footnote,
                color = Color.White.copy(alpha = 0.86f),
            )
            if (current.type != MediaType.Video) {
                Text(
                    text = "双击放大 · 双指缩放 · 左右滑动切换",
                    style = MochiTheme.textStyles.footnote,
                    color = Color.White.copy(alpha = 0.62f),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            MochiBarGroup(modifier = Modifier.padding(top = 10.dp)) {
                MochiBarGroupItem(
                    onClick = {
                        val link = postShareUrl(postId)
                        val share = platformShare
                        if (share != null) {
                            share.shareText("分享图片", link) { opened ->
                                if (!opened) {
                                    clipboard.setText(AnnotatedString(link))
                                    onMessage("链接已复制")
                                }
                            }
                        } else {
                            clipboard.setText(AnnotatedString(link))
                            onMessage("链接已复制")
                        }
                    },
                ) {
                    MochiLucideIcon("share-2", contentDescription = "分享")
                }
                MochiBarGroupItem(
                    onClick = {
                        clipboard.setText(AnnotatedString(postShareUrl(postId)))
                        onMessage("链接已复制")
                    },
                ) {
                    MochiLucideIcon("link", contentDescription = "复制链接")
                }
            }
        }
    }
}

@Composable
private fun ZoomableMediaImage(
    item: MediaItem,
    onZoomChanged: (Boolean) -> Unit,
    onSwipe: (Int) -> Unit,
) {
    var scale by remember(item.id) { mutableStateOf(1f) }
    var offset by remember(item.id) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(item.id) {
                detectTapGestures(
                    onDoubleTap = {
                        val target = if (scale > 1.01f) 1f else 2f
                        scale = target
                        if (target == 1f) offset = Offset.Zero
                        onZoomChanged(target > 1.01f)
                    },
                )
            }
            .pointerInput(item.id) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var multiTouch = scale > 1.001f
                    var hadMultiTouch = multiTouch
                    var horizontalDrag = 0f
                    var verticalDrag = 0f
                    val swipeThreshold = 56.dp.toPx()
                    do {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.size >= 2) {
                            multiTouch = true
                            hadMultiTouch = true
                            horizontalDrag = 0f
                            verticalDrag = 0f
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
                            scale = nextScale
                            offset = if (nextScale > 1.001f) {
                                offset + panChange
                            } else {
                                Offset.Zero
                            }
                            onZoomChanged(nextScale > 1.001f)
                            event.changes.forEach { change ->
                                if (change.positionChanged()) change.consume()
                            }
                        } else if (!multiTouch && scale <= 1.001f) {
                            val change = pressed.firstOrNull()
                            if (change != null) {
                                val delta = change.positionChange()
                                horizontalDrag += delta.x
                                verticalDrag += delta.y
                            }
                        } else if (multiTouch || scale > 1.001f) {
                            val change = pressed.firstOrNull()
                            if (change != null) {
                                offset += change.positionChange()
                                change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })
                    if (!hadMultiTouch &&
                        scale <= 1.001f &&
                        abs(horizontalDrag) > swipeThreshold &&
                        abs(horizontalDrag) > abs(verticalDrag) * 1.2f
                    ) {
                        onSwipe(if (horizontalDrag < 0f) 1 else -1)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val sourceKey = item.sourceKey ?: item.thumbnailUrl ?: item.originalUrl
        if (!sourceKey.isNullOrBlank()) {
            MofukeyImage(
                key = sourceKey,
                contentDescription = "媒体查看器中的${if (item.type == MediaType.Gif) "GIF" else "图片"}",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    },
            )
        } else {
            MochiLucideIcon(
                name = "image",
                size = 56.dp,
                tint = Color.White.copy(alpha = 0.6f),
            )
        }
    }
}

@Composable
private fun VideoPlayerFallback(item: MediaItem) {
    val sourceKey = item.sourceKey ?: item.thumbnailUrl
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        if (!sourceKey.isNullOrBlank()) {
            MofukeyImage(
                key = sourceKey,
                contentDescription = "视频封面",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center,
            ) {
                MochiLucideIcon(
                    name = "play",
                    size = 30.dp,
                    tint = Color.White,
                )
            }
            Text(
                text = "当前平台尚未接入视频播放",
                style = MochiTheme.textStyles.footnote,
                color = Color.White,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}
