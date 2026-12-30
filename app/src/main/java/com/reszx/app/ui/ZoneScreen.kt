package com.reszx.app.ui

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
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Prefs

@Composable
fun ZoneScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var zoneLeft by remember { mutableStateOf(Prefs.getZoneLeft(ctx)) }
    var zoneRight by remember { mutableStateOf(Prefs.getZoneRight(ctx)) }
    var zoneX by remember { mutableStateOf(Prefs.getZoneX(ctx)) }
    var zoneY by remember { mutableStateOf(Prefs.getZoneY(ctx)) }

    Column(
        Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("ZONE SENSITIVITY", fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
        }
        Text("Kiri/kanan layar multiplier beda + X/Y scaling terpisah.", fontSize = 11.sp, color = GrayText)

        SliderCard("Zona Kiri", zoneLeft) { zoneLeft = it; Prefs.setZoneLeft(ctx, it); DragEngine.zoneLeft = it }
        SliderCard("Zona Kanan", zoneRight) { zoneRight = it; Prefs.setZoneRight(ctx, it); DragEngine.zoneRight = it }
        SliderCard("X Axis", zoneX) { zoneX = it; Prefs.setZoneX(ctx, it); DragEngine.zoneX = it }
        SliderCard("Y Axis", zoneY) { zoneY = it; Prefs.setZoneY(ctx, it); DragEngine.zoneY = it }

        Card(
            colors = CardDefaults.cardColors(containerColor = BgSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp)) {
                Text("Cara kerja", fontWeight = FontWeight.Bold, color = White, fontSize = 13.sp)
                Text("Drag di kiri layar → multiplier kiri.\nDrag di kanan → multiplier kanan.\nX scaling = horizontal, Y scaling = vertikal.",
                    fontSize = 11.sp, color = GrayText)
            }
        }
    }
}

@Composable
private fun SliderCard(label: String, value: Float, onChange: (Float) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BgSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, fontWeight = FontWeight.Bold, color = White, modifier = Modifier.weight(1f))
                Text("${"%.2f".format(value)}×", color = PurpleLight, fontWeight = FontWeight.Black)
            }
            Slider(
                value = value,
                onValueChange = onChange,
                valueRange = 0.5f..5.0f,
                steps = 8,
                colors = SliderDefaults.colors(thumbColor = Purple, activeTrackColor = Purple)
            )
        }
    }
}