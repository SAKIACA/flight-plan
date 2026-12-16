package com.flightfocus.app

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplaneTicket
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.flightfocus.app.audio.AirportAnnouncer
import com.flightfocus.app.audio.AmbientSoundPlayer
import com.flightfocus.app.data.FlightStorage
import com.flightfocus.app.data.UserThemeConfig
import com.flightfocus.app.model.ActiveFlight
import com.flightfocus.app.model.AirportRepository
import com.flightfocus.app.model.FlightRecord
import com.flightfocus.app.model.Soundscape
import com.flightfocus.app.ui.components.ThemeCustomizerSheet
import com.flightfocus.app.ui.screens.BookingScreen
import com.flightfocus.app.ui.screens.InFlightScreen
import com.flightfocus.app.ui.screens.LogbookScreen
import com.flightfocus.app.ui.theme.*
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    private val soundPlayer = AmbientSoundPlayer()
    private lateinit var announcer: AirportAnnouncer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val storage = FlightStorage(applicationContext)
        announcer = AirportAnnouncer(applicationContext)

        setContent {
            var themeConfig by remember { mutableStateOf(storage.loadThemeConfig()) }

            FlightFocusTheme(themeConfig = themeConfig) {
                FlightFocusApp(
                    storage = storage,
                    themeConfig = themeConfig,
                    onUpdateThemeConfig = { newCfg ->
                        themeConfig = newCfg
                        storage.saveThemeConfig(newCfg)
                    },
                    soundPlayer = soundPlayer,
                    announcer = announcer
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.stop()
        announcer.shutdown()
    }
}

@Composable
fun FlightFocusApp(
    storage: FlightStorage,
    themeConfig: UserThemeConfig,
    onUpdateThemeConfig: (UserThemeConfig) -> Unit,
    soundPlayer: AmbientSoundPlayer,
    announcer: AirportAnnouncer
) {
    val accent = LocalAppAccent.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeFlight by remember { mutableStateOf<ActiveFlight?>(null) }
    var remainingMs by remember { mutableLongStateOf(0L) }

    var selectedSoundscape by remember { mutableStateOf(Soundscape.CABIN) }
    var soundVolume by remember { mutableFloatStateOf(0.7f) }
    var showThemeSheet by remember { mutableStateOf(false) }

    var records by remember { mutableStateOf(storage.loadRecords()) }
    var landedFlightBanner by remember { mutableStateOf<FlightRecord?>(null) }

    var announcedCruise by remember { mutableStateOf(false) }
    var announcedDescent by remember { mutableStateOf(false) }

    // High-accuracy timer loop anchored to SystemClock.elapsedRealtime()
    LaunchedEffect(activeFlight) {
        val current = activeFlight
        if (current != null && !current.isPaused) {
            val totalMs = (current.durationMinutes * 60_000L).coerceAtLeast(1L)
            while (true) {
                val left = current.endElapsedRealtimeMs - SystemClock.elapsedRealtime()
                val progress = (1f - left.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)

                if (!announcedCruise && progress >= 0.14f && progress < 0.85f) {
                    announcedCruise = true
                    announcer.announce(
                        "各位旅客，飞机已进入平流层巡航阶段，祝您保持专注。",
                        enabled = themeConfig.paEnabled
                    )
                }
                if (!announcedDescent && progress >= 0.88f && left > 0L) {
                    announcedDescent = true
                    announcer.announce(
                        "各位旅客，航班即将下降并飞往${current.destination.city}，请准备着陆。",
                        enabled = themeConfig.paEnabled
                    )
                }

                if (left <= 0L) {
                    remainingMs = 0L
                    soundPlayer.stop()

                    announcer.announce(
                        "各位旅客，${current.flightNumber}次航班已安全抵达${current.destination.city}${current.destination.name}，本次专注圆满完成。",
                        enabled = themeConfig.paEnabled
                    )

                    val record = FlightRecord(
                        id = UUID.randomUUID().toString(),
                        flightNumber = current.flightNumber,
                        fromCode = current.departure.code,
                        fromCity = current.departure.city,
                        toCode = current.destination.code,
                        toCity = current.destination.city,
                        tag = current.tag.label,
                        plannedMinutes = current.durationMinutes,
                        actualMinutes = current.durationMinutes,
                        distanceKm = current.distanceKm,
                        timestampMs = System.currentTimeMillis(),
                        landed = true
                    )
                    storage.addRecord(record)
                    records = storage.loadRecords()
                    activeFlight = null
                    landedFlightBanner = record
                    selectedTab = 1
                    break
                } else {
                    remainingMs = left
                }
                delay(500L)
            }
        }
    }

    Scaffold(
        containerColor = NavyDeep,
        bottomBar = {
            if (activeFlight == null) {
                NavigationBar(containerColor = NavyCard) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.AirplaneTicket, contentDescription = null) },
                        label = { Text("启航") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = accent.primary,
                            selectedTextColor = accent.primary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = NavyDeep
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.History, contentDescription = null) },
                        label = { Text("护照") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = accent.primary,
                            selectedTextColor = accent.primary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = NavyDeep
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val currentFlight = activeFlight
            if (currentFlight != null) {
                InFlightScreen(
                    flight = currentFlight,
                    remainingMs = remainingMs,
                    soundscape = selectedSoundscape,
                    soundVolume = soundVolume,
                    paEnabled = themeConfig.paEnabled,
                    onSelectSoundscape = { sound ->
                        selectedSoundscape = sound
                        soundPlayer.setSoundscape(sound)
                    },
                    onVolumeChange = { vol ->
                        soundVolume = vol
                        soundPlayer.setVolume(vol)
                    },
                    onTriggerManualPA = {
                        announcer.announce(
                            "机长广播：本次${currentFlight.flightNumber}次航班正在飞往${currentFlight.destination.city}，请保持专注，祝您旅途愉快。",
                            enabled = true
                        )
                    },
                    onTogglePause = {
                        if (currentFlight.isPaused) {
                            soundPlayer.setSoundscape(selectedSoundscape)
                            activeFlight = currentFlight.copy(
                                isPaused = false,
                                endElapsedRealtimeMs = SystemClock.elapsedRealtime() + currentFlight.remainingMsWhenPaused
                            )
                        } else {
                            soundPlayer.stop()
                            val left = (currentFlight.endElapsedRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                            remainingMs = left
                            activeFlight = currentFlight.copy(
                                isPaused = true,
                                remainingMsWhenPaused = left
                            )
                        }
                    },
                    onAbortFlight = {
                        soundPlayer.stop()
                        val totalMs = currentFlight.durationMinutes * 60_000L
                        val elapsedMinutes = ((totalMs - remainingMs) / 60_000L).toInt().coerceAtLeast(0)
                        val progress = ((totalMs - remainingMs).toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                        val record = FlightRecord(
                            id = UUID.randomUUID().toString(),
                            flightNumber = currentFlight.flightNumber,
                            fromCode = currentFlight.departure.code,
                            fromCity = currentFlight.departure.city,
                            toCode = currentFlight.destination.code,
                            toCity = currentFlight.destination.city,
                            tag = currentFlight.tag.label,
                            plannedMinutes = currentFlight.durationMinutes,
                            actualMinutes = elapsedMinutes,
                            distanceKm = (currentFlight.distanceKm * progress).toInt(),
                            timestampMs = System.currentTimeMillis(),
                            landed = false
                        )
                        storage.addRecord(record)
                        records = storage.loadRecords()
                        activeFlight = null
                        selectedTab = 1
                    }
                )
            } else {
                when (selectedTab) {
                    0 -> BookingScreen(
                        selectedSoundscape = selectedSoundscape,
                        onSelectSoundscape = { selectedSoundscape = it },
                        onOpenThemeSheet = { showThemeSheet = true },
                        onStartFlight = { from, to, tag, minutes ->
                            val durationMs = minutes * 60_000L
                            val distance = AirportRepository.distanceKm(from, to)
                            val flightNum = "FF-${Random.nextInt(100, 999)}"
                            remainingMs = durationMs
                            announcedCruise = false
                            announcedDescent = false

                            soundPlayer.setVolume(soundVolume)
                            soundPlayer.setSoundscape(selectedSoundscape)

                            announcer.announce(
                                "各位旅客请注意，欢迎乘坐${flightNum}次航班，由${from.city}飞往${to.city}。本次专注航程预计${minutes}分钟，祝您专注愉快。",
                                enabled = themeConfig.paEnabled
                            )

                            activeFlight = ActiveFlight(
                                flightNumber = flightNum,
                                seat = "12A",
                                gate = "G${Random.nextInt(1, 28)}",
                                departure = from,
                                destination = to,
                                tag = tag,
                                durationMinutes = minutes,
                                distanceKm = distance,
                                startTimeEpochMs = System.currentTimeMillis(),
                                endElapsedRealtimeMs = SystemClock.elapsedRealtime() + durationMs
                            )
                        }
                    )
                    else -> LogbookScreen(records = records)
                }
            }
        }
    }

    if (showThemeSheet) {
        ThemeCustomizerSheet(
            config = themeConfig,
            onUpdateConfig = onUpdateThemeConfig,
            onDismiss = { showThemeSheet = false }
        )
    }

    landedFlightBanner?.let { record ->
        AlertDialog(
            onDismissRequest = { landedFlightBanner = null },
            containerColor = NavyCard,
            icon = { Icon(Icons.Default.Flight, contentDescription = null, tint = accent.primary) },
            title = { Text("已安全着陆！", color = TextPrimary) },
            text = {
                Text(
                    "航班 ${record.flightNumber} 已抵达 ${record.toCity} (${record.toCode})，本次专注 ${record.actualMinutes} 分钟，里程 ${record.distanceKm} km 已记入护照。",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { landedFlightBanner = null }) {
                    Text("太棒了", color = accent.primary)
                }
            }
        )
    }
}
