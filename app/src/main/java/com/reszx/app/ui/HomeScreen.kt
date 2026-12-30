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
import com.reszx.app.shizuku.ShizukuBridge

@Composable
fun HomeScreen(
    onOpenTool: () -> Unit,
    onOpenMacro: () -> Unit,
    onOpenZone: () -> Unit,
    onOpenMapping: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val ctx = LocalContext.current
    var shizukuOk by remember { mutableStateOf(ShizukuBridge.hasPermission()) }
    var logText by remember { mutableStateOf("Reszx v3.0 siap.") }

    Column(
        Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).background(Purple, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Star, null, tint = White, modifier = Modifier.size(28.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("RESZX TOOLS", fontWeight = FontWeight.Black, fontSize = 20.sp, color = White)
                Text("Nebula-style · purple-gray", fontSize = 11.sp, color = GrayText)
            }
            IconButton(onClick = onOpenSettings) { Icon(Icons.Default.Settings, null, tint = PurpleLight) }
        }

        Row(
            Modifier.background(BgSurface, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).background(if (shizukuOk) GreenOk else RedWarn, RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(6.dp))
            Text(if (shizukuOk) "Shizuku: TERHUBUNG" else "Shizuku: BELUM AKTIF", fontSize = 11.sp, color = White)
            if (!shizukuOk) {
                Spacer(Modifier.width(6.dp))
                TextButton(onClick = {
                    ShizukuBridge.requestPermission { ok ->
                        shizukuOk = ok
                        logText = if (ok) "✓ Shizuku aktif" else "✗ Izin ditolak"
                    }
                }) { Text("Aktifkan", color = PurpleLight, fontSize = 11.sp) }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = BgSurface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Selamat Datang\ndi RESZX TOOLS!", fontWeight = FontWeight.Black, color = White, fontSize = 18.sp)
                Spacer(Modifier.height(6.dp))
                Text("Full clone fitur Nebula Touch — purple-gray theme.", fontSize = 12.sp, color = GrayText)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenTool,
                        colors = ButtonDefaults.buttonColors(containerColor = Purple),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Mulai →", fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = onOpenZone,
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Zone Sensi", color = PurpleLight) }
                }
            }
        }

        Text("Fitur Utama", fontWeight = FontWeight.Bold, color = White, fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureTile("TOOL FF", Icons.Default.GpsFixed, Modifier.weight(1f)) { onOpenTool() }
            FeatureTile("MACRO", Icons.Default.FiberManualRecord, Modifier.weight(1f)) { onOpenMacro() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureTile("ZONE SENSI", Icons.Default.Tune, Modifier.weight(1f)) { onOpenZone() }
            FeatureTile("MAPPING", Icons.Default.Map, Modifier.weight(1f)) { onOpenMapping() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureTile("GAMES", Icons.Default.Gamepad, Modifier.weight(1f)) { onOpenGames() }
            FeatureTile("SETTINGS", Icons.Default.Settings, Modifier.weight(1f)) { onOpenSettings() }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = BgSurface),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint = PurpleLight)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Info Penting", fontWeight = FontWeight.Bold, color = White)
                    Text("Set sensi FF ke 0. Reszx handle drag via Shizuku.", fontSize = 11.sp, color = GrayText)
                }
            }
        }

        Text("LOG", fontSize = 11.sp, color = GrayText, fontWeight = FontWeight.Bold)
        Card(
            colors = CardDefaults.cardColors(containerColor = BgSurface),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(logText, Modifier.padding(12.dp), color = PurpleLight, fontSize = 11.sp)
        }
    }
}

@Composable
private fun FeatureTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = BgSurface),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(72.dp)
    ) {
        Column(
            Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = PurpleLight, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, color = White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}