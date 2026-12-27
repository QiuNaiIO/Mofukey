package com.mofukey

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import ui.feice.mochi.basic.MochiAvatar
import ui.feice.mochi.basic.Text
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent
import kotlin.math.abs
import kotlin.math.roundToInt

private data class TanghuluContributor(
    val id: String,
    val name: String,
    val handle: String,
    val role: String,
    val contribution: String,
    val imageKey: String,
)

private val TanghuluContributors = listOf(
    TanghuluContributor(
        id = "feice11",
        name = "JPfeiche",
        handle = "feice11",
        role = "Mochi Compose 作者",
        contribution = "设计系统、组件实现与文档 · 307 次贡献",
        imageKey = "contributor_feice11",
    ),
    TanghuluContributor(
        id = "aliencodingjava",
        name = "N.F",
        handle = "aliencodingjava",
        role = "Mochi Compose 贡献者",
        contribution = "组件实现与问题修复 · 43 次贡献",
        imageKey = "contributor_aliencodingjava",
    ),
    TanghuluContributor(
        id = "movtery",
        name = "MovTery",
        handle = "MovTery",
        role = "Mochi Compose 贡献者",
        contribution = "组件与工具链改进 · 24 次贡献",
        imageKey = "contributor_movtery",
    ),
    TanghuluContributor(
        id = "xenith198",
        name = "Xenith",
        handle = "xenith198",
        role = "Mochi Compose 贡献者",
        contribution = "组件与文档修复 · 11 次贡献",
        imageKey = "contributor_xenith198",
    ),
    TanghuluContributor(
        id = "yushu789",
        name = "yushu789",
        handle = "yushu789",
        role = "Mochi Compose 贡献者",
        contribution = "社区贡献 · 2 次贡献",
        imageKey = "contributor_yushu789",
    ),
    TanghuluContributor(
        id = "qiunai",
        name = "秋奈",
        handle = "QiuNaiIO",
        role = "Mofukey 作者",
        contribution = "独立开发、交互设计与持续维护",
        imageKey = "user_avatar",
    ),
    TanghuluContributor(
        id = "top-xiaoshi",
        name = "top-xiaoshi",
        handle = "top-xiaoshi",
        role = "Mofukey 朋友与支持者",
        contribution = "朋友与社区支持",
        imageKey = "contributor_top_xiaoshi",
    ),
)

@Composable
internal fun ContributorTanghuluCard() {
    var selectedId by remember { mutableStateOf(TanghuluContributors.first().id) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    val positions = remember {
        mutableStateMapOf<String, Offset>().also { map ->
            TanghuluContributors.forEachIndexed { index, contributor ->
                map[contributor.id] = Offset(
                    x = if (index % 2 == 0) 0.18f else 0.46f,
                    y = 0.30f + (index / 2) * 0.18f,
                )
            }
        }
    }
    val pinnedSlots = remember { mutableStateMapOf<String, Int>() }
    val selected = TanghuluContributors.firstOrNull { it.id == selectedId }
        ?: TanghuluContributors.first()
    val tilt = LocalPlatformTilt.current.rememberTilt()

    MochiListCard(
        showDividers = false,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MochiTheme.colorScheme.primaryContainer.copy(alpha = 0.50f),
                            MochiTheme.colorScheme.surface.copy(alpha = 0.20f),
                        ),
                    ),
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "鸣谢 · 贡献者糖葫芦",
                        style = MochiTheme.textStyles.headlineSmall.prominent(),
                        color = MochiTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "点头像看名字 · 拖到右侧杆子串起来",
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "${pinnedSlots.size} / ${TanghuluContributors.size}",
                    style = MochiTheme.textStyles.labelSmall,
                    color = MochiTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MochiTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MochiAvatar(size = 46.dp) {
                    MofukeyImage(
                        key = selected.imageKey,
                        contentDescription = "${selected.name} 的头像",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = selected.name,
                            style = MochiTheme.textStyles.body.prominent(),
                            color = MochiTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "@${selected.handle}",
                            style = MochiTheme.textStyles.footnote,
                            color = MochiTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = selected.role,
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = selected.contribution,
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()
                val density = androidx.compose.ui.platform.LocalDensity.current
                val ballHalf = with(density) { 28.dp.toPx() }
                val tiltX = tilt.x.coerceIn(-1f, 1f) * with(density) { 10.dp.toPx() }
                val tiltY = tilt.y.coerceIn(-1f, 1f) * with(density) { 8.dp.toPx() }
                val rodX = widthPx * RodX
                val rodTop = heightPx * RodTop
                val rodBottom = heightPx * RodBottom
                val rodWidth = with(density) { 6.dp.toPx() }
                val rodShadowColor = MochiTheme.colorScheme.onSurface.copy(alpha = 0.16f)
                val rodColor = MochiTheme.colorScheme.primary.copy(alpha = 0.72f)
                val rodDotColor = MochiTheme.colorScheme.surface.copy(alpha = 0.80f)

                Canvas(Modifier.fillMaxSize()) {
                    drawLine(
                        color = rodShadowColor,
                        start = Offset(rodX + 2.dp.toPx(), rodTop + 2.dp.toPx()),
                        end = Offset(rodX + 2.dp.toPx(), rodBottom + 2.dp.toPx()),
                        strokeWidth = rodWidth,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = rodColor,
                        start = Offset(rodX, rodTop),
                        end = Offset(rodX, rodBottom),
                        strokeWidth = rodWidth,
                        cap = StrokeCap.Round,
                    )
                    TanghuluContributors.indices.forEach { slot ->
                        val y = heightPx * (RodTop + RodStep * slot)
                        drawCircle(
                            color = rodDotColor,
                            radius = 3.2.dp.toPx(),
                            center = Offset(rodX, y),
                        )
                    }
                }

                Text(
                    text = "糖葫芦杆",
                    style = MochiTheme.textStyles.labelSmall,
                    color = MochiTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 2.dp),
                )

                TanghuluContributors.forEach { contributor ->
                    val position = positions[contributor.id] ?: return@forEach
                    val isDragging = draggingId == contributor.id
                    val isPinned = pinnedSlots.containsKey(contributor.id)
                    val scale = if (isDragging) 1.10f else if (isPinned) 1.02f else 1f
                    val ballModifier = Modifier
                        .offset {
                            IntOffset(
                                (position.x * widthPx - ballHalf + tiltX).roundToInt(),
                                (position.y * heightPx - ballHalf + tiltY).roundToInt(),
                            )
                        }
                        .size(56.dp)
                        .zIndex(if (isDragging) 2f else if (isPinned) 1f else 0f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .shadow(
                            elevation = if (isDragging) 18.dp else 8.dp,
                            shape = CircleShape,
                            clip = false,
                        )
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            color = if (selectedId == contributor.id) {
                                MochiTheme.colorScheme.primary
                            } else {
                                MochiTheme.colorScheme.surface
                            },
                            shape = CircleShape,
                        )
                        .pointerInput(contributor.id, widthPx, heightPx) {
                            detectTapGestures(onTap = { selectedId = contributor.id })
                        }
                        .pointerInput(contributor.id, widthPx, heightPx) {
                            detectDragGestures(
                                onDragStart = {
                                    selectedId = contributor.id
                                    draggingId = contributor.id
                                    pinnedSlots.remove(contributor.id)
                                },
                                onDragCancel = {
                                    draggingId = null
                                },
                                onDragEnd = {
                                    draggingId = null
                                    val current = positions[contributor.id]
                                    if (current != null && current.x > 0.72f) {
                                        val nearest = ((current.y - RodTop) / RodStep)
                                            .roundToInt()
                                            .coerceIn(0, TanghuluContributors.lastIndex)
                                        val occupied = pinnedSlots
                                            .filterKeys { it != contributor.id }
                                            .values
                                            .toSet()
                                        val free = TanghuluContributors.indices
                                            .sortedBy { abs(it - nearest) }
                                            .firstOrNull { it !in occupied }
                                        val slot = free ?: nearest
                                        pinnedSlots[contributor.id] = slot
                                        positions[contributor.id] = Offset(
                                            x = RodX,
                                            y = RodTop + RodStep * slot,
                                        )
                                    } else {
                                        pinnedSlots.remove(contributor.id)
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val current = positions[contributor.id] ?: return@detectDragGestures
                                    positions[contributor.id] = Offset(
                                        x = (current.x + dragAmount.x / widthPx).coerceIn(0.09f, 0.91f),
                                        y = (current.y + dragAmount.y / heightPx).coerceIn(0.10f, 0.92f),
                                    )
                                },
                            )
                        }

                    Box(modifier = ballModifier) {
                        MochiAvatar(size = 56.dp) {
                            MofukeyImage(
                                key = contributor.imageKey,
                                contentDescription = "${contributor.name} 的头像",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val RodX = 0.87f
private const val RodTop = 0.30f
private const val RodBottom = 0.97f
private const val RodStep = 0.098f
