package com.flightfocus.app.data

import android.content.Context
import com.flightfocus.app.model.FlightRecord
import org.json.JSONArray
import org.json.JSONObject

data class UserThemeConfig(
    val presetIndex: Int = 0,
    val useCustomHue: Boolean = false,
    val customHue: Float = 198f,
    val paEnabled: Boolean = true
)

class FlightStorage(context: Context) {
    private val prefs = context.getSharedPreferences("flight_focus_prefs", Context.MODE_PRIVATE)

    fun loadThemeConfig(): UserThemeConfig {
        return UserThemeConfig(
            presetIndex = prefs.getInt("theme_preset_index", 0),
            useCustomHue = prefs.getBoolean("theme_use_custom_hue", false),
            customHue = prefs.getFloat("theme_custom_hue", 198f),
            paEnabled = prefs.getBoolean("pa_enabled", true)
        )
    }

    fun saveThemeConfig(config: UserThemeConfig) {
        prefs.edit()
            .putInt("theme_preset_index", config.presetIndex)
            .putBoolean("theme_use_custom_hue", config.useCustomHue)
            .putFloat("theme_custom_hue", config.customHue)
            .putBoolean("pa_enabled", config.paEnabled)
            .apply()
    }

    fun loadRecords(): List<FlightRecord> {
        val raw = prefs.getString("flight_records", "[]") ?: "[]"
        val list = mutableListOf<FlightRecord>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    FlightRecord(
                        id = obj.optString("id"),
                        flightNumber = obj.optString("flightNumber"),
                        fromCode = obj.optString("fromCode"),
                        fromCity = obj.optString("fromCity"),
                        toCode = obj.optString("toCode"),
                        toCity = obj.optString("toCity"),
                        tag = obj.optString("tag"),
                        plannedMinutes = obj.optInt("plannedMinutes"),
                        actualMinutes = obj.optInt("actualMinutes"),
                        distanceKm = obj.optInt("distanceKm"),
                        timestampMs = obj.optLong("timestampMs"),
                        landed = obj.optBoolean("landed", true)
                    )
                )
            }
        }
        return list.sortedByDescending { it.timestampMs }
    }

    fun addRecord(record: FlightRecord) {
        val current = loadRecords().toMutableList()
        current.add(0, record)
        val arr = JSONArray()
        current.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("flightNumber", item.flightNumber)
                    put("fromCode", item.fromCode)
                    put("fromCity", item.fromCity)
                    put("toCode", item.toCode)
                    put("toCity", item.toCity)
                    put("tag", item.tag)
                    put("plannedMinutes", item.plannedMinutes)
                    put("actualMinutes", item.actualMinutes)
                    put("distanceKm", item.distanceKm)
                    put("timestampMs", item.timestampMs)
                    put("landed", item.landed)
                }
            )
        }
        prefs.edit().putString("flight_records", arr.toString()).apply()
    }
}
