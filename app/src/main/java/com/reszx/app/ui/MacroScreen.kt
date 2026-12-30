package com.reszx.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Macro

@Composable
fun MacroScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var recording by remember { mutableStateOf(false) }
    var recordings by remember { mutableStateOf(Macro.getRecordings()) }
    var log by remember { mutableStateOf("Tekan REC untuk mulai rekam drag.") }
    var nameInput by remember { mutableStateOf("macro1") }

    LaunchedEffect(Unit) {
        Macro.loadFromPrefs(ctx)
        recordings = Macro.getRecordings()
    }

    Column(
        Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("MACRO RECORDER", fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
        }
        Text("Rekam urutan drag lo, replay via Shizuku. Export/import JSON.", fontSize = 11.sp, color = GrayText)

        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text("Nama macro") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (!recording) {
                    Macro.startRecording()
                    DragEngine.macroRecording = true
                    recording = true
                    log = "● REC aktif — drag di bubble sekarang."
                } else {
                    val rec = Macro.stopRecording(nameInput.ifBlank { "macro1" })
                    DragEngine.macroRecording = false
                    recording = false
                    recordings = Macro.getRecordings()
                    Macro.saveToPrefs(ctx)
                    log = if (rec != null) "✓ Tersimpan: ${rec.name} (${rec.steps.size} step)" else "✗ Kosong, nggak ada drag."
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (recording) RedWarn else Purple,
                contentColor = White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(if (recording) Icons.Default.Stop else Icons.Default.FiberManualRecord, null)
            Spacer(Modifier.width(8.dp))
            Text(if (recording) "STOP REKAM" else "REC", fontWeight = FontWeight.Bold)
        }

        Text("Macro Tersimpan", fontWeight = FontWeight.Bold, color = White)
        recordings.forEach { rec ->
            Card(
                colors = CardDefaults.cardColors(containerColor = BgSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(rec.name, color = White, fontWeight = FontWeight.Bold)
                        Text("${rec.steps.size} step", color = GrayText, fontSize = 11.sp)
                    }
                    IconButton(onClick = {
                        val (ok, msg) = Macro.replay(rec)
                        log = if (ok) "✓ Replay ${rec.name}" else "✗ Replay gagal: $msg"
                    }) { Icon(Icons.Default.PlayArrow, null, tint = GreenOk) }
                    IconButton(onClick = {
                        Macro.deleteRecording(rec.name)
                        recordings = Macro.getRecordings()
                        Macro.saveToPrefs(ctx)
                        log = "✓ Hapus ${rec.name}"
                    }) { Icon(Icons.Default.Delete, null, tint = RedWarn) }
                }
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