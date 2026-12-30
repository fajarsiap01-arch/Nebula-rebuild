package com.reszx.app.core

import com.reszx.app.shizuku.ShizukuBridge

object MultiTap {

    data class TapPoint(val x: Float, val y: Float, val delayMs: Long = 0L)

    var points: List<TapPoint> = defaultPoints()
        private set

    fun defaultPoints(): List<TapPoint> = listOf(
        TapPoint(200f, 400f, 0),
        TapPoint(800f, 400f, 20),
        TapPoint(200f, 1200f, 40),
        TapPoint(800f, 1200f, 60)
    )

    fun setPoints(list: List<TapPoint>) { points = list }
    fun addPoint(p: TapPoint) { points = points + p }
    fun clear() { points = emptyList() }

    fun execute(centerX: Float, centerY: Float): Boolean {
        if (!ShizukuBridge.hasPermission()) return false
        if (points.isEmpty()) return false
        val cmds = StringBuilder()
        points.forEachIndexed { i, p ->
            if (i > 0) cmds.append(" ; ")
            val targetX = centerX + (p.x - 500f)
            val targetY = centerY + (p.y - 800f)
            cmds.append("input swipe ${centerX.toInt()} ${centerY.toInt()} ${targetX.toInt()} ${targetY.toInt()} 30")
            if (p.delayMs > 0) {
                cmds.append(" ; sleep ${p.delayMs / 1000.0}")
            }
        }
        val (ok, _) = ShizukuBridge.shell(cmds.toString())
        return ok
    }
}