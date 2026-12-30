package com.reszx.app.ui

import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reszx.app.core.Mapping
import com.reszx.app.core.Prefs

@Composable
fun MappingScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var json by remember { mutableStateOf("") }
    var log by remember { mutableStateOf("Tekan Export untuk lihat JSON.") }

    Column(
        Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("MAPPING EXPORT/IMPORT", fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
        }
        Text("Export semua config per-game ke JSON. Import buat restore.", fontSize = 11.sp, color = GrayText)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    json = Mapping.exportJson(ctx, Prefs.getGames(ctx).toList())
                    log = "✓ Export ${json.length} chars."
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Purple)
            ) { Text("Export", fontWeight = FontWeight.Bold) }
            Button(
                onClick = {
                    val ok = Mapping.importJson(ctx, json)
                    log = if (ok) "✓ Import berhasil." else "✗ JSON invalid."
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = GreenOk)
            ) { Text("Import", fontWeight = FontWeight.Bold) }
        }

        OutlinedTextField(
            value = json,
            onValueChange = { json = it },
            label = { Text("JSON mapping") },
            modifier = Modifier.fillMaxWidth().height(240.dp),
            maxLines = 20
        )

        Button(
            onClick = {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newPlainText("mapping", json))
                log = "✓ Copy ke clipboard."
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = BgElevated)
        ) { Text("Copy JSON", color = PurpleLight) }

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