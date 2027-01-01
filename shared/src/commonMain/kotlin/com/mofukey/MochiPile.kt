package com.mofukey

// Ported from the Mochi Compose example About page's soft-mochi physics (Apache-2.0).

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** 一颗软麻薯，位置和尺寸单位都是 dp。 */
internal class MochiBall(val index: Int) {
    var x = 0f
    var y = 0f
    var vx = 0f
    var vy = 0f
    var tilt = 0f
    var spin = 0f
    var swell = 0f
    var held = false
    var skewered = false
    val shape = FloatArray(Samples)
    internal val shapeSpeed = FloatArray(Samples)
    internal val limit = FloatArray(Samples)
    internal var fingerX = 0f
    internal var fingerY = 0f
    internal var restX = 0f
    internal var restY = 0f
    internal var stillTime = 0f
    internal var introduced = false
    internal var grow = 0f
    internal var delay = 0f

    val radius: Float get() = MochiPile.Radius * (0.05f + 0.95f * grow) * (1f + 0.2f * swell)

    companion object {
        const val Samples = 64
    }
}

/**
 * 官方示例 About 页的软麻薯堆和竹签物理。
 * 碰撞按可压入的圆计算，外形再按接触面压平并把体积补到别处；静止后 awake 会变为 false。
 */
internal class MochiPile(count: Int, private val top: Float = 0f) {
    val balls = List(count) { MochiBall(it) }
    val skewer = mutableListOf<MochiBall>()
    var width = 0f
        private set
    var height = 0f
        private set
    var sway = 0f
        private set
    private var swaySpeed = 0f
    var awake = true
        private set
    private var quiet = 0f
    private var gravityX = 0f
    private var gravityY = 1f
    private var feltX = 0f
    private var feltY = 1f
    private var bumpWait = 0f
    var calm = false
    var onIntroduce: (MochiBall) -> Unit = {}
    var onBump: () -> Unit = {}
    var onSkewer: (full: Boolean) -> Unit = {}
    var onPop: () -> Unit = {}
    val stickX: Float get() = width - StickInset
    val floor: Float get() = height - Margin
    val stickTop: Float get() = floor - StickHeight

    fun stickAt(y: Float): Float {
        val up = ((floor - y) / StickHeight).coerceIn(0f, 1f)
        return stickX + sway * up * up
    }

    fun resize(width: Float, height: Float) {
        if (width <= 0f || height <= 0f || (width == this.width && height == this.height)) return
        val first = this.width == 0f
        val dx = width - this.width
        val dy = height - this.height
        this.width = width
        this.height = height
        if (first) {
            val room = stickX - Radius * 1.4f - Margin
            balls.forEachIndexed { i, ball ->
                ball.x = Margin + Radius + (room - Radius) * i / (balls.size - 1).coerceAtLeast(1)
                ball.y = floor - Radius * (if (i % 2 == 0) 1.2f else 3.1f)
                ball.tilt = if (i % 2 == 0) 0.4f else -0.4f
                ball.delay = i * 0.06f
            }
        } else {
            for (ball in balls) {
                if (ball.skewered) ball.x += dx
                ball.x = ball.x.coerceIn(Margin + Radius, max(Margin + Radius, width - Margin - Radius))
                ball.y += dy
            }
        }
        wake()
    }

    fun tilt(x: Float, y: Float) {
        if (!x.isFinite() || !y.isFinite()) return
        feltX += (x - feltX) * 0.35f
        feltY += (y - feltY) * 0.35f
        val felt = distance(feltX, feltY)
        val now = distance(gravityX, gravityY)
        val nx = if (felt > 0.15f) feltX / felt else gravityX / now
        val ny = if (felt > 0.15f) feltY / felt else gravityY / now
        val strength = (felt * 1.3f).let { if (it > 1.6f) min(it, 2.6f) else it.coerceIn(0.4f, 1f) }
        val toX = nx * strength
        val toY = ny * strength
        if (distance(toX - gravityX, toY - gravityY) < 0.09f) return
        gravityX = toX
        gravityY = toY
        wake()
    }

    fun wake() {
        awake = true
        quiet = 0f
    }

    fun ballAt(x: Float, y: Float): MochiBall? = balls
        .filter { !it.held && distance(it.x - x, it.y - y) <= it.radius + TouchSlack }
        .minByOrNull { distance(it.x - x, it.y - y) }

    fun grab(ball: MochiBall, x: Float, y: Float) {
        ball.held = true
        ball.stillTime = 0f
        ball.introduced = false
        ball.restX = x
        ball.restY = y
        moveTo(ball, x, y)
    }

    fun moveTo(ball: MochiBall, x: Float, y: Float) {
        ball.fingerX = x
        ball.fingerY = y
        if (distance(x - ball.restX, y - ball.restY) > StillSlop) {
            ball.restX = x
            ball.restY = y
            ball.stillTime = 0f
        }
        wake()
    }

    fun release(ball: MochiBall) {
        if (!ball.held) return
        ball.held = false
        val speed = distance(ball.vx, ball.vy)
        if (speed > MaxThrow) {
            ball.vx *= MaxThrow / speed
            ball.vy *= MaxThrow / speed
        }
        val near = abs(ball.x - stickX) < Radius * 0.8f && ball.y > stickTop - Radius * 1.6f
        if (!ball.skewered && near && speed < 900f) attach(ball)
        wake()
    }

    fun step(seconds: Float) {
        if (!awake || width == 0f) return
        var left = seconds.coerceIn(0f, 0.05f)
        while (left > 1e-5f) {
            val h = min(left, SubStep)
            advance(h)
            left -= h
        }
        val moving = balls.any { ball ->
            ball.held || ball.grow < 0.99f || distance(ball.vx, ball.vy) > 4f || abs(ball.spin) > 0.05f ||
                ball.shapeSpeed.any { abs(it) > 3f }
        } || abs(swaySpeed) > 2f
        quiet = if (moving) 0f else quiet + seconds
        if (quiet > 0.35f) awake = false
    }

    private fun attach(ball: MochiBall) {
        if (skewer.size >= SkewerSize || ball in skewer) return
        skewer += ball
        ball.skewered = true
        val full = skewer.size == SkewerSize
        swaySpeed += (ball.vx * 0.5f).coerceIn(-220f, 220f) + if (full) 160f else 60f
        if (full && !calm) {
            for (other in balls) if (!other.held) other.vy -= if (other.skewered) 260f else 520f
        }
        onSkewer(full)
    }

    private fun detach(ball: MochiBall) {
        skewer -= ball
        ball.skewered = false
        swaySpeed += (ball.x - stickX).coerceIn(-1f, 1f) * 180f
        onPop()
    }

    private fun advance(h: Float) {
        bumpWait -= h
        for (ball in balls) {
            if (calm) ball.grow = 1f
            ball.delay -= h
            if (ball.delay <= 0f) ball.grow += (1f - ball.grow) * (1f - exp(-11f * h))
            val previousY = ball.y
            if (ball.held) hold(ball, h)
            if (!ball.held) {
                val drag = exp(-(if (calm) 3f else 0.5f) * h)
                ball.vx *= drag
                ball.vy *= drag
            }
            ball.x += ball.vx * h
            ball.y += ball.vy * h
            if (!ball.held) {
                ball.vx += if (ball.skewered) {
                    ((stickAt(ball.y) - ball.x) * 1600f - ball.vx * 60f) * h
                } else {
                    Gravity * gravityX * h
                }
                ball.vy += Gravity * gravityY * h
            }
            if (ball.skewered && !ball.held && gravityY < 0f && ball.y < stickTop - Radius * 0.4f) detach(ball)
            val crossed = previousY < stickTop && ball.y >= stickTop
            if (crossed && !ball.held && !ball.skewered && abs(ball.x - stickX) < Radius * 0.5f) attach(ball)
            val target = if (ball.held && ball.introduced) 1f else 0f
            ball.swell += (target - ball.swell) * (1f - exp(-12f * h))
        }
        for (ball in balls) {
            press(ball, 0f, 1f, floorFor(ball) - ball.y, h)
            press(ball, 0f, -1f, ball.y - top, h)
            press(ball, 1f, 0f, width - Margin - ball.x, h)
            press(ball, -1f, 0f, ball.x - Margin, h)
            if (!ball.held && !ball.skewered) avoidStick(ball, h)
        }
        for (i in balls.indices) for (j in i + 1 until balls.size) collide(balls[i], balls[j], h)
        repeat(4) { separate() }
        shapeLimits()
        for (ball in balls) {
            turn(ball, h)
            deform(ball, h)
        }
        swaySpeed += ((gravityX * 7f - sway) * 420f - swaySpeed * (if (calm) 24f else 5f)) * h
        sway += swaySpeed * h
    }

    private fun floorFor(ball: MochiBall) = if (ball.skewered) floor - StandHeight else floor

    private fun hold(ball: MochiBall, h: Float) {
        ball.stillTime += h
        if (!ball.introduced && ball.stillTime > IntroduceSeconds) {
            ball.introduced = true
            onIntroduce(ball)
        }
        var tx = ball.fingerX
        if (ball.skewered) {
            val pull = ball.fingerX - stickX
            if (abs(pull) > Radius * 1.25f || ball.fingerY < stickTop - Radius) {
                detach(ball)
            } else {
                tx = stickX + pull * 0.3f
                swaySpeed += pull * 9f * h
            }
        }
        val reach = ball.radius * 0.9f
        val ty = ball.fingerY.coerceIn(top + reach, floorFor(ball) - reach)
        val right = if (ball.y > stickTop && !ball.skewered) stickX else width - Margin - reach
        tx = tx.coerceIn(Margin + reach, right)
        ball.vx += ((tx - ball.x) * 1500f - ball.vx * 62f) * h
        ball.vy += ((ty - ball.y) * 1500f - ball.vy * 62f) * h
    }

    private fun press(ball: MochiBall, nx: Float, ny: Float, gap: Float, h: Float) {
        val depth = ball.radius - gap
        if (depth <= 0f) return
        val into = ball.vx * nx + ball.vy * ny
        if (into > BumpSpeed && depth < 6f) bump()
        val push = (stiffness(depth) + into * Damping) * h
        ball.vx -= nx * push
        ball.vy -= ny * push
        if (ny != 0f) {
            val grip = 1f - exp(-5f * h)
            ball.vx -= (ball.vx - ball.spin * ball.radius * 0.4f) * grip
        }
    }

    private fun collide(a: MochiBall, b: MochiBall, h: Float) {
        var dx = b.x - a.x
        var dy = b.y - a.y
        var d = distance(dx, dy)
        val reach = a.radius + b.radius
        if (d >= reach) return
        if (d < 0.01f) {
            dx = 0.01f
            dy = 0f
            d = 0.01f
        }
        val nx = dx / d
        val ny = dy / d
        val closing = (a.vx - b.vx) * nx + (a.vy - b.vy) * ny
        if (closing > BumpSpeed && reach - d < 8f) bump()
        val push = (stiffness((reach - d) * 0.7f) + closing * Damping * 0.5f) * h
        val aShare = if (a.held) 0f else 1f
        val bShare = if (b.held) 0f else 1f
        a.vx -= nx * push * aShare
        a.vy -= ny * push * aShare
        b.vx += nx * push * bShare
        b.vy += ny * push * bShare
    }

    private fun separate() {
        for (i in balls.indices) {
            for (j in i + 1 until balls.size) {
                val a = balls[i]
                val b = balls[j]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val d = max(distance(dx, dy), 0.01f)
                val lack = (a.radius + b.radius) * MinGap - d
                if (lack <= 0f) continue
                val aShare = if (a.held) 0.1f else 1f
                val bShare = if (b.held) 0.1f else 1f
                val fix = lack / (aShare + bShare)
                val nx = if (d <= 0.01f) 1f else dx / d
                val ny = dy / d
                a.x -= nx * fix * aShare
                a.y -= ny * fix * aShare
                b.x += nx * fix * bShare
                b.y += ny * fix * bShare
            }
        }
        for (ball in balls) {
            val reach = ball.radius * MinGap
            ball.x = ball.x.coerceIn(Margin + reach, width - Margin - reach)
            ball.y = ball.y.coerceIn(top + reach, floorFor(ball) - reach)
        }
    }

    private fun shapeLimits() {
        for (ball in balls) {
            ball.limit.fill(Float.MAX_VALUE)
            flatten(ball, 0f, 1f, floorFor(ball) - ball.y)
            flatten(ball, 0f, -1f, ball.y - top)
            flatten(ball, 1f, 0f, width - Margin - ball.x)
            flatten(ball, -1f, 0f, ball.x - Margin)
            val beside = stickX - besideStick(ball.y) - Seam - ball.x
            if (!ball.held && !ball.skewered && ball.y > stickTop && beside > ball.radius * MinGap) {
                flatten(ball, 1f, 0f, beside)
            }
        }
        for (i in balls.indices) {
            for (j in i + 1 until balls.size) {
                val a = balls[i]
                val b = balls[j]
                val d = distance(b.x - a.x, b.y - a.y)
                val reach = a.radius + b.radius
                if (d < 0.01f || d > reach * 1.5f) continue
                val nx = (b.x - a.x) / d
                val ny = (b.y - a.y) / d
                val room = max(d - Seam, 0f)
                flatten(a, nx, ny, room * a.radius / reach)
                flatten(b, -nx, -ny, room * b.radius / reach)
            }
        }
    }

    private fun besideStick(y: Float): Float {
        val down = ((y - stickTop) / (Radius * 2f)).coerceIn(0f, 1f)
        return (StickWidth + (StandWidth - StickWidth) * down) / 2f
    }

    private fun avoidStick(ball: MochiBall, h: Float) {
        val dx = ball.x - stickX
        if (skewer.size < SkewerSize && ball.y < stickTop && ball.vy > 0f && abs(dx) < Radius * 0.5f) return
        if (ball.y > stickTop) {
            press(ball, 1f, 0f, max(-dx - besideStick(ball.y) - Seam, ball.radius * MinGap), h)
            return
        }
        if (dx > 0f && gravityY > 0.2f && gravityX < 0.3f && ball.y > stickTop - ball.radius * 1.6f) {
            ball.vx -= 3200f * h
        }
        val dy = ball.y - stickTop
        val d = max(distance(dx, dy), 0.01f)
        press(ball, -dx / d, -dy / d, max(d - StickWidth / 2f, ball.radius * MinGap), h)
    }

    private fun bump() {
        if (bumpWait > 0f) return
        bumpWait = 0.06f
        onBump()
    }

    private fun turn(ball: MochiBall, h: Float) {
        val lean = if (ball.held) (ball.vx * 0.0009f).coerceIn(-0.5f, 0.5f) else 0f
        val roll = if (ball.held || ball.skewered) 0f else ball.vx * 0.12f
        ball.spin += ((lean - ball.tilt) * 70f + roll - ball.spin * (if (calm) 18f else 7f)) * h
        ball.tilt += ball.spin * h
    }

    private fun flatten(ball: MochiBall, nx: Float, ny: Float, gap: Float) {
        for (i in 0 until MochiBall.Samples) {
            val facing = Cos[i] * nx + Sin[i] * ny
            if (facing > 0.05f) ball.limit[i] = min(ball.limit[i], gap / facing)
        }
    }

    private fun deform(ball: MochiBall, h: Float) {
        val n = MochiBall.Samples
        val r = ball.radius
        var area = 0f
        for (i in 0 until n) min(r, ball.limit[i]).let { area += it * it }
        val full = r * sqrt(r * r * n / area).coerceAtMost(1.22f)
        val speed = distance(ball.vx, ball.vy)
        val stretch = min(speed / 7000f, 0.18f)
        val ux = if (speed > 1f) ball.vx / speed else 0f
        val uy = if (speed > 1f) ball.vy / speed else 0f
        for (i in 0 until n) {
            val along = Cos[i] * ux + Sin[i] * uy
            val target = min(full * (1f + stretch * (2f * along * along - 1f)), ball.limit[i])
            val around = (ball.shape[(i + 1) % n] + ball.shape[(i + n - 1) % n]) / 2f - ball.shape[i]
            val damping = if (calm) 70f else 17f
            ball.shapeSpeed[i] += ((target - ball.shape[i]) * 2400f + around * 15000f - ball.shapeSpeed[i] * damping) * h
        }
        for (i in 0 until n) {
            ball.shape[i] = (ball.shape[i] + ball.shapeSpeed[i] * h).coerceIn(r * 0.3f, r * 1.45f)
            if (ball.shape[i] > ball.limit[i]) {
                ball.shape[i] = ball.limit[i]
                ball.shapeSpeed[i] = min(ball.shapeSpeed[i], 0f)
            }
        }
    }

    companion object {
        const val Radius = 34f
        const val SkewerSize = 3
        const val StickWidth = 5f
        const val StickHeight = 218f
        const val StandWidth = 26f
        const val StandHeight = 5f
        const val Margin = 10f
        private const val StickInset = 60f
        private const val Seam = 1.5f
        private const val TouchSlack = 6f
        private const val StillSlop = 9f
        private const val IntroduceSeconds = 0.42f
        private const val Gravity = 2200f
        private const val MaxThrow = 1700f
        private const val BumpSpeed = 420f
        private const val Damping = 10f
        private const val MinGap = 0.72f
        private const val SubStep = 1f / 240f
        private val Cos = FloatArray(MochiBall.Samples) { cos(2.0 * PI * it / MochiBall.Samples).toFloat() }
        private val Sin = FloatArray(MochiBall.Samples) { sin(2.0 * PI * it / MochiBall.Samples).toFloat() }

        private fun stiffness(depth: Float) = 520f * depth * (1f + depth / 7f)
        private fun distance(x: Float, y: Float) = sqrt(x * x + y * y)
    }
}
