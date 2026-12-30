package com.reszx.app.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reszx.app.core.*
import com.reszx.app.service.*
import com.reszx.app.shizuku.ShizukuBridge

@Composable
fun ToolScreen(
    onBack: () -> Unit,
    onOpenZone: () -> Unit,
    onOpenMacro: () -> Unit,
    onOpenMapping: () -> Unit
) {
    val ctx = LocalContext.current
    var shizukuOk by remember { mutableStateOf(ShizukuBridge.hasPermission()) }
    var inputOk by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf(Prefs.getMode(ctx)) }
    var jitter by remember { mutableStateOf(Prefs.isJitter(ctx)) }
    var fullscreen by remember { mutableStateOf(Prefs.isFullscreen(ctx)) }
    var multiTap by remember { mutableStateOf(Prefs.isMultiTapEnabled(ctx)) }
    var log by remember { mutableStateOf("Pilih fitur lalu tekan INJECT.") }

    LaunchedEffect(shizukuOk) {
        inputOk = if (shizukuOk) ShizukuBridge.checkInputAvailable() else false
    }

    Column(
        Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("TOOL", fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
        }

        Row(
            Modifier.background(BgSurface, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).background(if (shizukuOk) GreenOk else RedWarn, RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(6.dp))
            Text(if (shizukuOk) "Shizuku: ON" else "Shizuku: OFF", fontSize = 11.sp, color = White)
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(8.dp).background(if (inputOk) GreenOk else RedWarn, RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(6.dp))
            Text(if (inputOk) "input: OK" else "input: ??", fontSize = 11.sp, color = White)
        }

        Text("v3.0: drag via Shizuku. Sensi FF 0. Multi-tap + zone + macro.", fontSize = 11.sp, color = GrayText)

        Section("Sensitivity Preset")
        ModeButton("High Sensitivity", mode == SensitivityMode.HIGH) {
            mode = SensitivityMode.HIGH; Prefs.setMode(ctx, mode); DragEngine.mode = mode
        }
        ModeButton("Medium Sens", mode == SensitivityMode.MEDIUM) {
            mode = SensitivityMode.MEDIUM; Prefs.setMode(ctx, mode); DragEngine.mode = mode
        }
        ModeButton("Low Sens", mode == SensitivityMode.LOW) {
            mode = SensitivityMode.LOW; Prefs.setMode(ctx, mode); DragEngine.mode = mode
        }

        Section("Drag Assist")
        ModeButton("Fullscreen touch", fullscreen) {
            fullscreen = !fullscreen; Prefs.setFullscreen(ctx, fullscreen)
        }
        ModeButton("Jitter anti-ban", jitter) {
            jitter = !jitter; Prefs.setJitter(ctx, jitter); DragEngine.jitter = jitter
        }
        ModeButton("Multi-tap (gloo wall)", multiTap) {
            multiTap = !multiTap; Prefs.setMultiTapEnabled(ctx, multiTap); DragEngine.multiTapEnabled = multiTap
        }

        Section("Menu Lanjut")
        ActionButton("Zone Sensitivity", Purple) { onOpenZone() }
        ActionButton("Macro Recorder", Purple) { onOpenMacro() }
        ActionButton("Mapping Export/Import", Purple) { onOpenMapping() }

        Section("Aksi")
        ActionButton("⚡ INJECT", Purple) {
            if (!shizukuOk) { log = "✗ Shizuku belum aktif."; return@ActionButton }
            if (!inputOk) { log = "✗ `input` command nggak tersedia."; return@ActionButton }
            DragEngine.mode = mode
            DragEngine.jitter = jitter
            DragEngine.multiTapEnabled = multiTap
            DragEngine.enabled = true
            Prefs.setEnabled(ctx, true)
            ctx.startForegroundService(Intent(ctx, FloatingOverlayService::class.java))
            log = "✓ INJECT berhasil. Drag via Shizuku aktif."
        }
        ActionButton("▶ MASUK FREE FIRE", BgSurface) {
            if (!shizukuOk) { log = "✗ Shizuku belum aktif."; return@ActionButton }
            DragEngine.enabled = true
            Prefs.setEnabled(ctx, true)
            ctx.startForegroundService(Intent(ctx, FloatingOverlayService::class.java))
            val (ok, msg) = ShizukuBridge.launchApp("com.dts.freefireth")
            log = if (ok) "✓ FF di-launch." else "✗ Launch gagal: $msg"
        }
        ActionButton("Matikan semua", BgSurface) {
            if (shizukuOk) Tweaks.resetAll()
            DragEngine.enabled = false
            Prefs.setEnabled(ctx, false)
            ctx.stopService(Intent(ctx, FloatingOverlayService::class.java))
            ctx.stopService(Intent(ctx, FullscreenTouchService::class.java))
            ctx.stopService(Intent(ctx, CrosshairService::class.java))
            ctx.stopService(Intent(ctx, MonitorService::class.java))
            log = "✓ Semua dimatikan."
        }
        ActionButton("Tampilkan Monitoring", BgSurface) {
            Prefs.setMonitorOn(ctx, true)
            ctx.startForegroundService(Intent(ctx, MonitorService::class.java))
            log = "✓ Monitor aktif."
        }
        ActionButton("Matikan Monitoring", BgSurface) {
            Prefs.setMonitorOn(ctx, false)
            ctx.stopService(Intent(ctx, MonitorService::class.java))
            log = "✓ Monitor dimatikan."
        }
        ActionButton("Atur Crosshair", BgSurface) {
            Prefs.setCrosshairOn(ctx, true)
            ctx.startForegroundService(Intent(ctx, CrosshairService::class.java))
            log = "✓ Crosshair aktif."
        }
        ActionButton("Matikan Crosshair", BgSurface) {
            Prefs.setCrosshairOn(ctx, false)
            ctx.stopService(Intent(ctx, CrosshairService::class.java))
            log = "✓ Crosshair dimatikan."
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = BgSurface),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Text("✓ ${DragEngine.swipesSent}", color = GreenOk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("✗ ${DragEngine.swipesFailed}", color = RedWarn, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Text("LOG", fontSize = 11.sp, color = GrayText, fontWeight = FontWeight.Bold)
        Card(
            colors = CardDefaults.cardColors(containerColor = BgSurface),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(log, Modifier.padding(12.dp), color = PurpleLight, fontSize = 11.sp)
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(title, fontSize = 11.sp, color = GrayText, fontWeight = FontWeight.Bold)
}

@Composable
private fun ModeButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Purple else BgSurface,
            contentColor = White
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(44.dp)
    ) {
        Text(if (selected) "✓ $label" else label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun ActionButton(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(46.dp)
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}