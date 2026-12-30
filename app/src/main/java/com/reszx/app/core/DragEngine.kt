package com.reszx.app.core

import android.view.MotionEvent
import com.reszx.app.shizuku.ShizukuBridge
import kotlin.math.hypot
import kotlin.random.Random

object DragEngine {

    private val pointerX = mutableMapOf<Int, Float>()
    private val pointerY = mutableMapOf<Int, Float>()
    private val lastDispatchTime = mutableMapOf<Int, Long>()
    private val tapStartTime = mutableMapOf<Int, Long>()
    private val tapStartX = mutableMapOf<Int, Float>()
    private val tapStartY = mutableMapOf<Int, Float>()

    var mode: SensitivityMode = SensitivityMode.MEDIUM
    var enabled: Boolean = false
    var jitter: Boolean = true
    var screenHeight: Int = 1920
    var screenWidth: Int = 1080

    var zoneLeft: Float = 1.0f
    var zoneRight: Float = 1.0f
    var zoneX: Float = 1.0f
    var zoneY: Float = 1.0f

    var multiTapEnabled: Boolean = false
    var macroRecording: Boolean = false

    private const val MIN_DELTA = 4f
    private const val MIN_DISPATCH_INTERVAL_MS = 20L
    private const val TAP_THRESHOLD = 12f
    private const val TAP_MAX_DURATION_MS = 200L

    var swipesSent: Long = 0L
        private set
    var swipesFailed: Long = 0L
        private set

    fun onTouchEvent(event: MotionEvent) {
        if (!enabled) return
        if (!ShizukuBridge.hasPermission()) return

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val idx = event.actionIndex
                val id = event.getPointerId(idx)
                val x = if (idx == 0) event.rawX else event.getX(idx) + (event.rawX - event.getX(0))
                val y = if (idx == 0) event.rawY else event.getY(idx) + (event.rawY - event.getY(0))
                pointerX[id] = x; pointerY[id] = y
                lastDispatchTime[id] = 0L
                tapStartTime[id] = System.currentTimeMillis()
                tapStartX[id] = x; tapStartY[id] = y
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    val x = if (i == 0) event.rawX else event.getX(i) + (event.rawX - event.getX(0))
                    val y = if (i == 0) event.rawY else event.getY(i) + (event.rawY - event.getY(0))
                    val lastX = pointerX[id] ?: continue
                    val lastY = pointerY[id] ?: continue
                    handleMove(id, lastX, lastY, x, y)
                    pointerX[id] = x; pointerY[id] = y
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val idx = event.actionIndex
                val id = event.getPointerId(idx)
                val upX = if (idx == 0) event.rawX else event.getX(idx) + (event.rawX - event.getX(0))
                val upY = if (idx == 0) event.rawY else event.getY(idx) + (event.rawY - event.getY(0))
                val startTime = tapStartTime[id] ?: 0L
                val startX = tapStartX[id] ?: upX
                val startY = tapStartY[id] ?: upY
                val dur = System.currentTimeMillis() - startTime
                val moved = hypot(upX - startX, upY - startY)
                if (multiTapEnabled && dur < TAP_MAX_DURATION_MS && moved < TAP_THRESHOLD) {
                    MultiTap.execute(upX, upY)
                }
                pointerX.remove(id); pointerY.remove(id)
                lastDispatchTime.remove(id)
                tapStartTime.remove(id)
                tapStartX.remove(id); tapStartY.remove(id)
            }
        }
    }

    /** Dipanggil dari AccessibilityService saat interaksi sentuh selesai */
    fun onTouchEnd() {
        pointerX.clear()
        pointerY.clear()
        lastDispatchTime.clear()
        tapStartTime.clear()
        tapStartX.clear()
        tapStartY.clear()
    }

    private fun handleMove(id: Int, lastX: Float, lastY: Float, x: Float, y: Float) {
        val rawDx = x - lastX
        val rawDy = y - lastY
        if (hypot(rawDx, rawDy) < MIN_DELTA) return

        val now = System.currentTimeMillis()
        val last = lastDispatchTime[id] ?: 0L
        if (now - last < MIN_DISPATCH_INTERVAL_MS) return
        lastDispatchTime[id] = now

        val mult = MultiplierOverride.effective(mode)
        val zoneMult = if (x < screenWidth / 2f) zoneLeft else zoneRight
        val dx = rawDx * mult * zoneMult * zoneX
        val dy = rawDy * mult * zoneMult * zoneY

        val upward = if (rawDy < 0f) 1f else 0f
        val zoneBias = Offsets.upwardBias(y, screenHeight)
        val bias = mode.headshotBias * upward * zoneBias
        val finalDx = dx * (1f + bias)
        val finalDy = dy * (1f + bias)

        val jx = if (jitter) Random.nextFloat() * 5f - 2.5f else 0f
        val jy = if (jitter) Random.nextFloat() * 5f - 2.5f else 0f

        val endX = (x + finalDx + jx).coerceAtLeast(0f)
        val endY = (y + finalDy + jy).coerceAtLeast(0f)

        if (macroRecording) {
            Macro.addStep(Macro.Step(lastX, lastY, endX, endY, mode.swipeDurationMs.toLong()))
        }

        val n = mode.subStrokes.coerceAtLeast(1)
        val segDur = if (jitter) {
            (mode.swipeDurationMs + Random.nextInt(-4, 6)).coerceAtLeast(8).toLong()
        } else mode.swipeDurationMs.toLong()

        val ok = if (n == 1) {
            ShizukuBridge.inputSwipe(lastX, lastY, endX, endY, segDur)
        } else {
            val segs = mutableListOf<Pair<Float, Float>>()
            segs.add(lastX to lastY)
            for (i in 1..n) {
                val t = i.toFloat() / n
                val eased = if (mode.smooth > 0.5f) 1f - (1f - t) * (1f - t) * (1f - t) else t
                segs.add((lastX + (endX - lastX) * eased) to (lastY + (endY - lastY) * eased))
            }
            ShizukuBridge.inputSwipeMulti(segs, segDur)
        }
        if (ok) swipesSent++ else swipesFailed++
    }

    fun reset() {
        pointerX.clear(); pointerY.clear()
        lastDispatchTime.clear()
        tapStartTime.clear()
        tapStartX.clear(); tapStartY.clear()
    }
}