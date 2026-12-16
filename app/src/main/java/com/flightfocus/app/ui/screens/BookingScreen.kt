package com.flightfocus.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flightfocus.app.model.Airport
import com.flightfocus.app.model.AirportRepository
import com.flightfocus.app.model.FocusTag
import com.flightfocus.app.model.Soundscape
import com.flightfocus.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    selectedSoundscape: Soundscape,
    onSelectSoundscape: (Soundscape) -> Unit,
    onOpenThemeSheet: () -> Unit,
    onStartFlight: (Airport, Airport, FocusTag, Int) -> Unit
) {
    val accent = LocalAppAccent.current
    val haptic = LocalHapticFeedback.current
    val airports = AirportRepository.airports

    var departure by remember { mutableStateOf(airports[0]) }
    var destination by remember { mutableStateOf(airports[10]) }
    var selectedTag by remember { mutableStateOf(FocusTag.STUDY) }
    var durationMinutes by remember { mutableIntStateOf(45) }

    var pickingForDeparture by remember { mutableStateOf<Boolean?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val distanceKm = remember(departure, destination) {
        AirportRepository.distanceKm(departure, destination)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header with Theme Customizer Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "FLIGHT FOCUS",
                        color = accent.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.5.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "开启专注航程",
                        color = TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenThemeSheet()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NavyCard)
                        .border(1.dp, accent.primary.copy(alpha = 0.35f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "个性化配色",
                        tint = accent.primary
                    )
                }
            }
        }

        // Airline Boarding Pass Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(accent.primary.copy(alpha = 0.4f), NavyElevated)
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.secondary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "BOARDING PASS · 登机牌",
                                color = accent.secondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "大圆航程 $distanceKm km",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    searchQuery = ""
                                    pickingForDeparture = true
                                }
                                .padding(8.dp)
                        ) {
                            Text("出发地", color = TextSecondary, fontSize = 11.sp)
                            Text(
                                text = departure.code,
                                color = TextPrimary,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(departure.city, color = accent.primary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }

                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val temp = departure
                                departure = destination
                                destination = temp
                            },
                            modifier = Modifier
                                .background(NavyElevated, CircleShape)
                                .size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "交换机场",
                                tint = accent.primary
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    searchQuery = ""
                                    pickingForDeparture = false
                                }
                                .padding(8.dp)
                        ) {
                            Text("目的地", color = TextSecondary, fontSize = 11.sp)
                            Text(
                                text = destination.code,
                                color = TextPrimary,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(destination.city, color = accent.primary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Perforated ticket tear line
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                    ) {
                        drawLine(
                            color = Color(0xFF334155),
                            start = Offset(0f, size.height / 2f),
                            end = Offset(size.width, size.height / 2f),
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("专注任务", color = TextSecondary, fontSize = 11.sp)
                            Text(selectedTag.label, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("预计时长", color = TextSecondary, fontSize = 11.sp)
                            Text("$durationMinutes 分钟", color = accent.secondary, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("客舱音效", color = TextSecondary, fontSize = 11.sp)
                            Text(selectedSoundscape.label, color = accent.primary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Focus Tag Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("专注主题", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(FocusTag.entries) { tag ->
                        val selected = tag == selectedTag
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) accent.primary else NavyCard)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedTag = tag
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = tag.label,
                                color = if (selected) NavyDeep else TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // Ambient Soundscape Pre-Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("背景白噪音", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(Soundscape.entries) { sound ->
                        val selected = sound == selectedSoundscape
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) accent.primary.copy(alpha = 0.2f) else NavyCard)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) accent.primary else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectSoundscape(sound)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = sound.label,
                                color = if (selected) accent.primary else TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = sound.subtitle,
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Duration Selector
        item {
            val presets = listOf(25, 45, 60, 90, 120)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("飞行时长", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("$durationMinutes 分钟", color = accent.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { mins ->
                        val selected = durationMinutes == mins
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) accent.secondary else NavyCard)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    durationMinutes = mins
                                }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = "${mins}m",
                                color = if (selected) NavyDeep else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Slider(
                    value = durationMinutes.toFloat(),
                    onValueChange = { durationMinutes = ((it.toInt() / 5) * 5).coerceAtLeast(5) },
                    valueRange = 5f..180f,
                    colors = SliderDefaults.colors(
                        thumbColor = accent.primary,
                        activeTrackColor = accent.primary,
                        inactiveTrackColor = NavyElevated
                    )
                )
            }
        }

        // Take Off Button
        item {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onStartFlight(departure, destination, selectedTag, durationMinutes)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent.primary)
            ) {
                Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = NavyDeep)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "办理登机并起飞",
                    color = NavyDeep,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }

    // Airport Picker Modal with Search
    pickingForDeparture?.let { isDeparture ->
        val filtered = remember(searchQuery, airports) {
            if (searchQuery.isBlank()) airports
            else airports.filter {
                it.city.contains(searchQuery, ignoreCase = true) ||
                    it.code.contains(searchQuery, ignoreCase = true) ||
                    it.name.contains(searchQuery, ignoreCase = true)
            }
        }
        ModalBottomSheet(
            onDismissRequest = { pickingForDeparture = null },
            containerColor = NavyCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = if (isDeparture) "选择出发机场" else "选择目的机场",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("搜索城市或机场三字码 (如 PEK)", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = accent.primary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered) { airport ->
                        val isBlocked = if (isDeparture) airport.code == destination.code else airport.code == departure.code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(NavyElevated)
                                .clickable(enabled = !isBlocked) {
                                    if (isDeparture) departure = airport else destination = airport
                                    pickingForDeparture = null
                                }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${airport.city} · ${airport.name}",
                                color = if (isBlocked) TextSecondary else TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = airport.code,
                                color = if (isBlocked) TextSecondary else accent.primary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
