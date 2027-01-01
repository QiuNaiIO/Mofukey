package com.mofukey

// Adapted from the Mochi Compose example About page contributor playground (Apache-2.0).

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import ui.feice.mochi.anim.mochiReduceMotion
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.effect.content.MochiBlurText
import ui.feice.mochi.effect.content.MochiBlurVisibility
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.emphasized
import ui.feice.mochi.utils.rememberMochiHaptics

private class Credit(
    val name: String,
    val login: String,
    val role: String,
    val contribution: String,
)

private val Credits = listOf(
    Credit("秋奈", "QiuNaiIO", "Mofukey 作者", "独立开发、交互设计与持续维护"),
    Credit("top-xiaoshi", "top-xiaoshi", "Mofukey 朋友与支持者", "朋友与社区支持"),
    Credit("JPfeiche", "feice11", "Mochi Compose 作者", "设计系统、组件实现与文档"),
    Credit("N.F", "aliencodingjava", "Mochi Compose 贡献者", "组件实现与问题修复"),
    Credit("MovTery", "MovTery", "Mochi Compose 贡献者", "组件与工具链改进"),
    Credit("Xenith", "xenith198", "Mochi Compose 贡献者", "组件与文档修复"),
    Credit("yushu789", "yushu789", "Mochi Compose 贡献者", "社区贡献"),
)

@Stable
internal class ContributorCreditsState {
    val pile = MochiPile(Credits.size, top = HeaderHeight)
    var frame by mutableLongStateOf(0L)
    var running by mutableStateOf(true)
    var selected by mutableStateOf<Int?>(null)
    var introduced by mutableStateOf(false)

    /** 刚串满的那一串，拎起别的麻薯后清空。 */
    var served by mutableStateOf<List<Int>?>(null)

    fun wake() {
        pile.wake()
        running = true
    }
}

@Composable
private fun rememberCreditAvatars(): List<ImageBitmap?> {
    val images = LocalPlatformImages.current
    return listOf(
        images.rememberSampleImage("user_avatar"),
        images.rememberSampleImage("contributor_top_xiaoshi"),
        images.rememberSampleImage("contributor_feice11"),
        images.rememberSampleImage("contributor_aliencodingjava"),
        images.rememberSampleImage("contributor_movtery"),
        images.rememberSampleImage("contributor_xenith198"),
        images.rememberSampleImage("contributor_yushu789"),
    )
}

/**
 * 鸣谢互动区：每人一颗软麻薯。拎起来看名字，按住不放看介绍，拖到竹签上能串成团子。
 * 这部分沿用 Mochi 官方示例 About 页的交互和绘制方式，只把资源读取换成了 Mofukey 的平台图片。
 */
@Composable
internal fun ContributorCredits(
    state: ContributorCreditsState,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MochiTheme.colorScheme
    val ts = MochiTheme.textStyles
    val pile = state.pile
    val haptics = rememberMochiHaptics()
    val calm = mochiReduceMotion()
    val density = LocalDensity.current.density
    val path = remember { Path() }
    val layerPaint = remember { Paint() }
    val avatars = rememberCreditAvatars()
    val tilt = LocalPlatformTilt.current.rememberTilt()

    SideEffect {
        pile.calm = calm
        pile.onBump = haptics::tick
        pile.onPop = haptics::threshold
        pile.onIntroduce = {
            haptics.longPress()
            state.introduced = true
        }
        pile.onSkewer = { full ->
            if (full) haptics.confirm() else haptics.tapOpen()
            state.served = if (full) pile.skewer.sortedByDescending { it.y }.map { it.index } else null
        }
    }

    LaunchedEffect(tilt.x, tilt.y) {
        if (!calm) {
            pile.tilt(tilt.x, tilt.y)
            if (pile.awake && !state.running) state.running = true
        }
    }

    LaunchedEffect(state, state.running) {
        if (!state.running) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (pile.awake) {
            withFrameNanos { now ->
                pile.step((now - last) / 1e9f)
                last = now
                state.frame = now
            }
        }
        state.running = false
    }

    val served = state.served
    val person = state.selected?.let { Credits[it] }
    val title = when {
        served != null -> "串好了"
        person != null -> person.name
        else -> "拎起来看看"
    }
    val detail = when {
        served != null -> served.joinToString("、") { Credits[it].name }
        person != null && state.introduced -> "${person.role}，${person.contribution}"
        person != null -> "再按住一会儿"
        else -> "可以串到签子上"
    }
    val dough = cs.secondaryContainer
    val names = Credits.joinToString("、") { it.name }
    val actions = Credits.map { credit ->
        CustomAccessibilityAction("打开 GitHub ${credit.name}") {
            onOpen("https://github.com/${credit.login}")
            true
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(StageHeight)
            .clip(MochiRoundedRectangle(26.dp))
            .background(MochiDefaults.groupedContainer()),
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, top = 16.dp, end = 68.dp)) {
            MochiBlurText(title, style = ts.titleLarge.emphasized(), color = cs.onSurface, maxLines = 1)
            MochiBlurText(
                detail,
                style = ts.subhead,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Canvas(
            Modifier
                .fillMaxSize()
                .onSizeChanged {
                    pile.resize(it.width / density, it.height / density)
                    state.wake()
                }
                .semantics {
                    contentDescription = names
                    customActions = actions
                }
                .pointerInput(state, density) {
                    val held = mutableMapOf<PointerId, MochiBall>()
                    awaitPointerEventScope {
                        try {
                            while (true) {
                                for (change in awaitPointerEvent().changes) {
                                    val x = change.position.x / density
                                    val y = change.position.y / density
                                    if (change.changedToDown()) {
                                        val ball = pile.ballAt(x, y) ?: continue
                                        held[change.id] = ball
                                        pile.grab(ball, x, y)
                                        haptics.tapOpen()
                                        state.selected = ball.index
                                        state.introduced = false
                                        state.served = null
                                        state.wake()
                                        change.consume()
                                    }
                                    val ball = held[change.id] ?: continue
                                    if (change.pressed) {
                                        pile.moveTo(ball, x, y)
                                    } else {
                                        held.remove(change.id)
                                        pile.release(ball)
                                    }
                                    change.consume()
                                    state.wake()
                                }
                            }
                        } finally {
                            held.values.forEach(pile::release)
                        }
                    }
                },
        ) {
            state.frame
            drawStick(pile, StickColor)
            for (ball in pile.balls) {
                if (!ball.held) drawBall(ball, path, layerPaint, avatars.getOrNull(ball.index), dough)
            }
            for (ball in pile.balls) {
                if (ball.held) drawBall(ball, path, layerPaint, avatars.getOrNull(ball.index), dough)
            }
        }
        MochiBlurVisibility(
            visible = person != null && served == null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
        ) {
            val target = person ?: return@MochiBlurVisibility
            MochiIconButton(
                onClick = { onOpen("https://github.com/${target.login}") },
                modifier = Modifier.semantics { contentDescription = "打开 GitHub" },
                size = 44.dp,
            ) {
                MochiLucideIcon(
                    name = "external-link",
                    size = 20.dp,
                    tint = LocalContentColor.current,
                    contentDescription = "打开 GitHub",
                )
            }
        }
    }
}

private val StageHeight = 372.dp
private const val HeaderHeight = 76f
private const val DoughRim = 4f
private val StickColor = Color(0xFFB5835A)

private fun DrawScope.drawStick(pile: MochiPile, color: Color) {
    if (pile.width == 0f) return
    val k = density
    val stand = Size(MochiPile.StandWidth * k, MochiPile.StandHeight * k)
    drawRoundRect(
        color,
        Offset(pile.stickX * k - stand.width / 2f, pile.floor * k - stand.height),
        stand,
        CornerRadius(stand.height / 2f),
    )
    val stick = Path().apply {
        moveTo(pile.stickX * k, (pile.floor - MochiPile.StandHeight / 2f) * k)
        quadraticTo(
            pile.stickX * k,
            (pile.floor + pile.stickTop) / 2f * k,
            (pile.stickX + pile.sway) * k,
            pile.stickTop * k,
        )
    }
    drawPath(stick, color, style = Stroke(MochiPile.StickWidth * k, cap = StrokeCap.Round))
}

private fun DrawScope.drawBall(
    ball: MochiBall,
    path: Path,
    paint: Paint,
    avatar: ImageBitmap?,
    dough: Color,
) {
    val k = density
    val center = Offset(ball.x * k, ball.y * k)
    withTransform({ translate(center.x, center.y) }) {
        path.outline(ball, inset = 0f, scale = k)
        drawPath(path, dough)
        if (avatar == null) return@withTransform
        path.outline(ball, inset = DoughRim * ball.radius / MochiPile.Radius, scale = k)
        val bounds = path.getBounds()
        if (bounds.isEmpty) return@withTransform
        val canvas = drawContext.canvas
        canvas.saveLayer(bounds.inflate(1f), paint)
        drawPath(path, dough)
        withTransform({
            translate(bounds.center.x, bounds.center.y)
            scale(bounds.width / 2f, bounds.height / 2f, Offset.Zero)
            rotate(ball.tilt * 180f / PI.toFloat(), Offset.Zero)
            scale(2.26f / avatar.width, 2.26f / avatar.height, Offset.Zero)
            translate(-avatar.width / 2f, -avatar.height / 2f)
        }) {
            drawImage(
                avatar,
                srcSize = IntSize(avatar.width, avatar.height),
                dstSize = IntSize(avatar.width, avatar.height),
                blendMode = BlendMode.SrcIn,
                filterQuality = FilterQuality.High,
            )
        }
        canvas.restore()
    }
}

private val Directions = Array(MochiBall.Samples) {
    val angle = 2.0 * PI * it / MochiBall.Samples
    Offset(cos(angle).toFloat(), sin(angle).toFloat())
}

private fun Path.outline(ball: MochiBall, inset: Float, scale: Float) {
    rewind()
    val n = MochiBall.Samples
    val shape = ball.shape
    fun edge(i: Int): Offset {
        val at = (i + n) % n
        val even = (shape[(at + n - 1) % n] + shape[(at + 1) % n]) / 4f + shape[at] / 2f
        return Directions[at] * minOf(even, shape[at])
    }
    fun point(i: Int): Offset {
        val at = edge(i)
        if (inset == 0f) return at * scale
        val along = edge(i + 1) - edge(i - 1)
        val length = along.getDistance()
        if (length < 0.01f) return Offset.Zero
        return Offset(at.x - along.y / length * inset, at.y + along.x / length * inset) * scale
    }
    var from = point(0)
    val start = (point(n - 1) + from) / 2f
    moveTo(start.x, start.y)
    for (i in 1..n) {
        val to = point(i)
        val middle = (from + to) / 2f
        quadraticTo(from.x, from.y, middle.x, middle.y)
        from = to
    }
    close()
}
