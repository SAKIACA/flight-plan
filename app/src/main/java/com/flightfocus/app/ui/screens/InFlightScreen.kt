package com.flightfocus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flightfocus.app.model.ActiveFlight
import com.flightfocus.app.model.Soundscape
import com.flightfocus.app.ui.components.RealFlightMap
import com.flightfocus.app.ui.theme.*

@Composable
fun InFlightScreen(
    flight: ActiveFlight,
    remainingMs: Long,
    soundscape: Soundscape,
    soundVolume: Float,
    paEnabled: Boolean,
    onSelectSoundscape: (Soundscape) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onTriggerManualPA: () -> Unit,
    onTogglePause: () -> Unit,
    onAbortFlight: () -> Unit
) {
    val accent = LocalAppAccent.current
    var showAbortDialog by remember { mutableStateOf(false) }
    var showSoundPanel by remember { mutableStateOf(false) }

    val totalMs = (flight.durationMinutes * 60_000L).coerceAtLeast(1L)
    val progress = (1f - remainingMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)

    val phaseText = when {
        flight.isPaused -> "悬停待命"
        progress < 0.12f -> "正在爬升"
        progress > 0.88f -> "准备降落"
        else -> "平流层巡航"
    }

    val altitudeFt = when {
        progress < 0.12f -> (36000 * (progress / 0.12f)).toInt()
        progress > 0.88f -> (36000 * ((1f - progress) / 0.12f)).toInt()
        else -> 36000
    }

    val flownKm = (flight.distanceKm * progress).toInt()
    val remainKm = (flight.distanceKm - flownKm).coerceAtLeast(0)

    val totalSeconds = (remainingMs / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val timeText = if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Full-screen Real Map Background
        RealFlightMap(
            from = flight.departure,
            to = flight.destination,
            progress = progress,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle top & bottom gradient scrims for crisp readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(NavyDeep.copy(alpha = 0.9f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, NavyDeep.copy(alpha = 0.96f))
                    )
                )
        )

        // 2. Top Floating Flight Status Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${flight.flightNumber} · ${flight.tag.label}",
                    color = accent.secondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${flight.departure.city} (${flight.departure.code}) → ${flight.destination.city} (${flight.destination.code})",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = NavyCard.copy(alpha = 0.9f),
                modifier = Modifier.border(
                    1.dp,
                    if (flight.isPaused) accent.secondary else EmeraldLanded,
                    RoundedCornerShape(20.dp)
                )
            ) {
                Text(
                    text = phaseText,
                    color = if (flight.isPaused) accent.secondary else EmeraldLanded,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // 3. Bottom Floating Cockpit HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Optional inline Soundscape & Volume drawer
            if (showSoundPanel) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyCard.copy(alpha = 0.94f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("客舱环境白噪音", color = TextSecondary, fontSize = 12.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(Soundscape.entries) { item ->
                                val selected = item == soundscape
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) accent.primary else NavyElevated)
                                        .clickable { onSelectSoundscape(item) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = item.label,
                                        color = if (selected) NavyDeep else TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        if (soundscape != Soundscape.NONE) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null, tint = accent.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Slider(
                                    value = soundVolume,
                                    onValueChange = onVolumeChange,
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(
                                        thumbColor = accent.primary,
                                        activeTrackColor = accent.primary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Main Countdown + Progress HUD Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCard.copy(alpha = 0.92f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accent.primary.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = timeText,
                        color = TextPrimary,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = accent.primary,
                        trackColor = NavyElevated
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("高度 $altitudeFt ft", color = TextSecondary, fontSize = 12.sp)
                        Text("已飞 $flownKm km · 剩余 $remainKm km", color = accent.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { showSoundPanel = !showSoundPanel },
                    modifier = Modifier.size(54.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (soundscape != Soundscape.NONE) accent.primary else NavyCard,
                        contentColor = if (soundscape != Soundscape.NONE) NavyDeep else TextPrimary
                    )
                ) {
                    Icon(Icons.Default.GraphicEq, contentDescription = "白噪音选项")
                }

                FilledTonalIconButton(
                    onClick = onTriggerManualPA,
                    modifier = Modifier.size(54.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = NavyCard,
                        contentColor = if (paEnabled) accent.secondary else TextSecondary
                    )
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = "客舱广播")
                }

                Button(
                    onClick = onTogglePause,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (flight.isPaused) EmeraldLanded else NavyCard
                    )
                ) {
                    Icon(
                        imageVector = if (flight.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = null,
                        tint = if (flight.isPaused) NavyDeep else TextPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (flight.isPaused) "继续航程" else "暂停",
                        color = if (flight.isPaused) NavyDeep else TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                FilledTonalIconButton(
                    onClick = { showAbortDialog = true },
                    modifier = Modifier.size(54.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = NavyCard,
                        contentColor = CoralAlert
                    )
                ) {
                    Icon(Icons.Default.Stop, contentDescription = "备降结束")
                }
            }
        }
    }

    if (showAbortDialog) {
        AlertDialog(
            onDismissRequest = { showAbortDialog = false },
            containerColor = NavyCard,
            title = { Text("确认提前备降？", color = TextPrimary) },
            text = {
                Text(
                    "提前结束航程将记录为「备降」，无法获得完整的着陆印章。",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAbortDialog = false
                        onAbortFlight()
                    }
                ) {
                    Text("确认备降", color = CoralAlert, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbortDialog = false }) {
                    Text("继续飞行", color = accent.primary)
                }
            }
        )
    }
}
