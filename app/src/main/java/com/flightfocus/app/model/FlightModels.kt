package com.flightfocus.app.model

enum class FocusTag(val label: String) {
    STUDY("学习"),
    WORK("工作"),
    READING("阅读"),
    CODING("编程"),
    MEDITATION("冥想")
}

enum class Soundscape(val label: String, val subtitle: String) {
    NONE("静音", "关闭背景音"),
    CABIN("客舱引擎", "低频巡航白噪"),
    RAIN("雨天细雨", "舷窗雨滴白噪"),
    TURBULENCE("高空气流", "平流层风声")
}

data class ActiveFlight(
    val flightNumber: String,
    val seat: String,
    val gate: String,
    val departure: Airport,
    val destination: Airport,
    val tag: FocusTag,
    val durationMinutes: Int,
    val distanceKm: Int,
    val startTimeEpochMs: Long,
    val endElapsedRealtimeMs: Long,
    val isPaused: Boolean = false,
    val remainingMsWhenPaused: Long = 0L
)

data class FlightRecord(
    val id: String,
    val flightNumber: String,
    val fromCode: String,
    val fromCity: String,
    val toCode: String,
    val toCity: String,
    val tag: String,
    val plannedMinutes: Int,
    val actualMinutes: Int,
    val distanceKm: Int,
    val timestampMs: Long,
    val landed: Boolean
)
