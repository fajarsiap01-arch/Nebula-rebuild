package com.reszx.app.core

import android.content.Context
import com.reszx.app.shizuku.ShizukuBridge
import org.json.JSONArray
import org.json.JSONObject

object Macro {

    data class Step(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val durationMs: Long)
    data class Recording(val name: String, val steps: List<Step>)

    private var recording = false
    private var currentSteps = mutableListOf<Step>()
    private var recordings = mutableListOf<Recording>()

    fun startRecording() {
        recording = true
        currentSteps = mutableListOf()
    }

    fun stopRecording(name: String): Recording? {
        recording = false
        if (currentSteps.isEmpty()) return null
        val rec = Recording(name, currentSteps.toList())
        recordings.add(rec)
        return rec
    }

    fun isRecording() = recording

    fun addStep(step: Step) {
        if (recording) currentSteps.add(step)
    }

    fun getRecordings() = recordings.toList()

    fun deleteRecording(name: String) {
        recordings.removeAll { it.name == name }
    }

    fun replay(rec: Recording): Pair<Boolean, String> {
        if (!ShizukuBridge.hasPermission()) return false to "Shizuku belum aktif"
        if (rec.steps.isEmpty()) return false to "Macro kosong"
        val sb = StringBuilder()
        rec.steps.forEachIndexed { i, s ->
            if (i > 0) sb.append(" ; ")
            sb.append("input swipe ${s.x1.toInt()} ${s.y1.toInt()} ${s.x2.toInt()} ${s.y2.toInt()} ${s.durationMs.toInt()}")
        }
        return ShizukuBridge.shell(sb.toString())
    }

    fun exportJson(): String {
        val arr = JSONArray()
        recordings.forEach { rec ->
            val o = JSONObject()
            o.put("name", rec.name)
            val stepsArr = JSONArray()
            rec.steps.forEach { s ->
                val so = JSONObject()
                so.put("x1", s.x1.toDouble()); so.put("y1", s.y1.toDouble())
                so.put("x2", s.x2.toDouble()); so.put("y2", s.y2.toDouble())
                so.put("durationMs", s.durationMs)
                stepsArr.put(so)
            }
            o.put("steps", stepsArr)
            arr.put(o)
        }
        return arr.toString(2)
    }

    fun importJson(json: String): Boolean {
        return runCatching {
            val arr = JSONArray(json)
            recordings.clear()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val name = o.getString("name")
                val stepsArr = o.getJSONArray("steps")
                val steps = mutableListOf<Step>()
                for (j in 0 until stepsArr.length()) {
                    val so = stepsArr.getJSONObject(j)
                    steps.add(Step(
                        so.getDouble("x1").toFloat(),
                        so.getDouble("y1").toFloat(),
                        so.getDouble("x2").toFloat(),
                        so.getDouble("y2").toFloat(),
                        so.getLong("durationMs")
                    ))
                }
                recordings.add(Recording(name, steps))
            }
            true
        }.getOrDefault(false)
    }

    fun saveToPrefs(ctx: Context) { Prefs.setMacroJson(ctx, exportJson()) }
    fun loadFromPrefs(ctx: Context) {
        val json = Prefs.getMacroJson(ctx)
        if (json.isNotBlank()) importJson(json)
    }
}