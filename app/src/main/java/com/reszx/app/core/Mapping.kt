package com.reszx.app.core

import android.content.Context
import org.json.JSONObject

object Mapping {

    data class GameMapping(
        val packageName: String,
        val mode: SensitivityMode,
        val multOverride: Float,
        val jitter: Boolean,
        val zoneLeftMult: Float,
        val zoneRightMult: Float,
        val zoneXMult: Float,
        val zoneYMult: Float
    )

    fun getMapping(ctx: Context, pkg: String): GameMapping {
        val mode = Prefs.getGameMode(ctx, pkg) ?: Prefs.getMode(ctx)
        return GameMapping(
            pkg, mode,
            Prefs.getMultOverride(ctx),
            Prefs.isJitter(ctx),
            Prefs.getZoneLeft(ctx), Prefs.getZoneRight(ctx),
            Prefs.getZoneX(ctx), Prefs.getZoneY(ctx)
        )
    }

    fun saveMapping(ctx: Context, m: GameMapping) {
        Prefs.setGameMode(ctx, m.packageName, m.mode)
        Prefs.setMultOverride(ctx, m.multOverride)
        Prefs.setJitter(ctx, m.jitter)
        Prefs.setZoneLeft(ctx, m.zoneLeftMult)
        Prefs.setZoneRight(ctx, m.zoneRightMult)
        Prefs.setZoneX(ctx, m.zoneXMult)
        Prefs.setZoneY(ctx, m.zoneYMult)
    }

    fun exportJson(ctx: Context, pkgs: List<String>): String {
        val root = JSONObject()
        pkgs.forEach { pkg ->
            val m = getMapping(ctx, pkg)
            val o = JSONObject()
            o.put("mode", m.mode.name)
            o.put("multOverride", m.multOverride.toDouble())
            o.put("jitter", m.jitter)
            o.put("zoneLeftMult", m.zoneLeftMult.toDouble())
            o.put("zoneRightMult", m.zoneRightMult.toDouble())
            o.put("zoneXMult", m.zoneXMult.toDouble())
            o.put("zoneYMult", m.zoneYMult.toDouble())
            root.put(pkg, o)
        }
        return root.toString(2)
    }

    fun importJson(ctx: Context, json: String): Boolean {
        return runCatching {
            val root = JSONObject(json)
            val keys = root.keys()
            while (keys.hasNext()) {
                val pkg = keys.next()
                val o = root.getJSONObject(pkg)
                val mode = runCatching {
                    SensitivityMode.valueOf(o.getString("mode"))
                }.getOrDefault(Prefs.getMode(ctx))
                Prefs.setGameMode(ctx, pkg, mode)
                Prefs.setMultOverride(ctx, o.optDouble("multOverride", 1.0).toFloat())
                Prefs.setJitter(ctx, o.optBoolean("jitter", true))
                Prefs.setZoneLeft(ctx, o.optDouble("zoneLeftMult", 1.0).toFloat())
                Prefs.setZoneRight(ctx, o.optDouble("zoneRightMult", 1.0).toFloat())
                Prefs.setZoneX(ctx, o.optDouble("zoneXMult", 1.0).toFloat())
                Prefs.setZoneY(ctx, o.optDouble("zoneYMult", 1.0).toFloat())
            }
            true
        }.getOrDefault(false)
    }
}