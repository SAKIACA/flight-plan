package com.flightfocus.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flightfocus.app.data.UserThemeConfig
import com.flightfocus.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeCustomizerSheet(
    config: UserThemeConfig,
    onUpdateConfig: (UserThemeConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = LocalAppAccent.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NavyCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "个性化航线配色与语音",
                color = TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("精选航空主题", color = TextSecondary, fontSize = 13.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(ThemePresets) { index, preset ->
                        val selected = !config.useCustomHue && config.presetIndex == index
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) NavyElevated else NavyDeep)
                                .border(
                                    width = if (selected) 1.5.dp else 0.dp,
                                    color = if (selected) preset.primary else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    onUpdateConfig(config.copy(presetIndex = index, useCustomHue = false))
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(preset.primary, preset.secondary))
                                    )
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = NavyDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = preset.name,
                                color = if (selected) TextPrimary else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Custom Hue Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("自定义主题色相", color = TextSecondary, fontSize = 13.sp)
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.hsl(config.customHue, 0.85f, 0.62f))
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.hsl(0f, 0.85f, 0.62f),
                                    Color.hsl(60f, 0.85f, 0.62f),
                                    Color.hsl(120f, 0.85f, 0.62f),
                                    Color.hsl(180f, 0.85f, 0.62f),
                                    Color.hsl(240f, 0.85f, 0.62f),
                                    Color.hsl(300f, 0.85f, 0.62f),
                                    Color.hsl(360f, 0.85f, 0.62f)
                                )
                            )
                        )
                )

                Slider(
                    value = config.customHue,
                    onValueChange = { hue ->
                        onUpdateConfig(config.copy(useCustomHue = true, customHue = hue))
                    },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = accent.primary,
                        activeTrackColor = Color.Transparent,
                        inactiveTrackColor = Color.Transparent
                    )
                )
            }

            // Airport PA Voice Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyElevated)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("机场与客舱语音广播", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text("起飞、巡航与降落时播放提示音与语音", color = TextSecondary, fontSize = 12.sp)
                }
                Switch(
                    checked = config.paEnabled,
                    onCheckedChange = { onUpdateConfig(config.copy(paEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NavyDeep,
                        checkedTrackColor = accent.primary
                    )
                )
            }
        }
    }
}
