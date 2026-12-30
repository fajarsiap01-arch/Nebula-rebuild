package com.reszx.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reszx.app.core.MultiplierOverride
import com.reszx.app.core.Prefs

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var mult by remember { mutableStateOf(Prefs.getMultOverride(ctx)) }
    var bubbleSize by remember { mutableStateOf(Prefs.getBubbleSize(ctx)) }
    var bubbleColor by remember { mutableStateOf(Prefs.getBubbleColor(ctx)) }
    var crossColor by remember { mutableStateOf(Prefs.getCrosshairColor(ctx)) }
    var crossShape by remember { mutableStateOf(Prefs.getCrosshairShape(ctx)) }

    Column(
        Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("Pengaturan", fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
        }

        Card(colors = CardDefaults.cardColors(containerColor = BgSurface), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Multiplier Override", color = White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${"%.2f".format(mult)}×", color = PurpleLight)
                }
                Slider(
                    value = mult, onValueChange = { mult = it; Prefs.setMultOverride(ctx, it); MultiplierOverride.value = it },
                    valueRange = 0.5f..5f, steps = 9,
                    colors = SliderDefaults.colors(thumbColor = Purple, activeTrackColor = Purple)
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = BgSurface), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(12.dp)) {
                Text("Ukuran Bubble ${bubbleSize}dp", color = White, fontWeight = FontWeight.Bold)
                Slider(
                    value = bubbleSize.toFloat(), onValueChange = { bubbleSize = it.toInt(); Prefs.setBubbleSize(ctx, bubbleSize) },
                    valueRange = 48f..120f, steps = 7,
                    colors = SliderDefaults.colors(thumbColor = Purple, activeTrackColor = Purple)
                )
                Spacer(Modifier.height(6.dp))
                Text("Warna Bubble", color = White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0xFF8B5CF6, 0xFFEC4899, 0xFF3B82F6, 0xFF10B981, 0xFFF59E0B, 0xFFEF4444).forEach { c ->
                        val ci = c.toInt()
                        Box(
                            Modifier.size(36.dp).background(Color(ci), RoundedCornerShape(18.dp))
                        )
                        IconButton(onClick = { bubbleColor = ci; Prefs.setBubbleColor(ctx, ci) }) {
                            Icon(if (bubbleColor == ci) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked, null, tint = Color(ci))
                        }
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = BgSurface), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(12.dp)) {
                Text("Crosshair Shape", color = White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Circle+Cross" to 0, "Dot" to 1, "Triangle" to 2).forEach { (label, s) ->
                        Button(
                            onClick = { crossShape = s; Prefs.setCrosshairShape(ctx, s) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (crossShape == s) Purple else BgElevated
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text(label, fontSize = 11.sp) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Crosshair Color", color = White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0xFFFF0000, 0xFFFFFFFF, 0xFF8B5CF6, 0xFF10B981, 0xFFFFF000).forEach { c ->
                        val ci = c.toInt()
                        IconButton(onClick = { crossColor = ci; Prefs.setCrosshairColor(ctx, ci) }) {
                            Icon(if (crossColor == ci) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked, null, tint = Color(ci))
                        }
                    }
                }
            }
        }
    }
}