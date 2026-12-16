package com.flightfocus.app.model

import kotlin.math.*

data class Airport(
    val code: String,
    val city: String,
    val name: String,
    val lat: Double,
    val lon: Double
)

object AirportRepository {
    val airports = listOf(
        Airport("PEK", "北京", "首都国际机场", 40.0799, 116.6031),
        Airport("PKX", "北京", "大兴国际机场", 39.5098, 116.4105),
        Airport("SHA", "上海", "虹桥国际机场", 31.1979, 121.3363),
        Airport("PVG", "上海", "浦东国际机场", 31.1443, 121.8083),
        Airport("CAN", "广州", "白云国际机场", 23.3924, 113.2988),
        Airport("SZX", "深圳", "宝安国际机场", 22.6393, 113.8107),
        Airport("HGH", "杭州", "萧山国际机场", 30.2295, 120.4344),
        Airport("CTU", "成都", "天府国际机场", 30.3125, 104.4413),
        Airport("HKG", "香港", "香港国际机场", 22.3080, 113.9185),
        Airport("TPE", "台北", "桃园国际机场", 25.0797, 121.2342),
        Airport("HND", "东京", "羽田机场", 35.5494, 139.7798),
        Airport("NRT", "东京", "成田国际机场", 35.7720, 140.3929),
        Airport("ICN", "首尔", "仁川国际机场", 37.4602, 126.4407),
        Airport("SIN", "新加坡", "樟宜机场", 1.3644, 103.9915),
        Airport("BKK", "曼谷", "素万那普机场", 13.6900, 100.7501),
        Airport("DXB", "迪拜", "迪拜国际机场", 25.2532, 55.3657),
        Airport("LHR", "伦敦", "希思罗机场", 51.4700, -0.4543),
        Airport("CDG", "巴黎", "戴高乐机场", 49.0097, 2.5479),
        Airport("JFK", "纽约", "肯尼迪国际机场", 40.6413, -73.7781),
        Airport("LAX", "洛杉矶", "洛杉矶国际机场", 33.9416, -118.4085),
        Airport("SYD", "悉尼", "金斯福德·史密斯机场", -33.9399, 151.1753)
    )

    fun distanceKm(from: Airport, to: Airport): Int {
        val r = 6371.0
        val dLat = Math.toRadians(to.lat - from.lat)
        val dLon = Math.toRadians(to.lon - from.lon)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(from.lat)) * cos(Math.toRadians(to.lat)) *
                sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).roundToInt().coerceAtLeast(120)
    }

    /**
     * Computes true spherical great-circle intermediate coordinates (Slerp)
     * between departure and destination.
     */
    fun greatCirclePoints(from: Airport, to: Airport, steps: Int = 60): List<Pair<Double, Double>> {
        val lat1 = Math.toRadians(from.lat)
        val lon1 = Math.toRadians(from.lon)
        val lat2 = Math.toRadians(to.lat)
        val lon2 = Math.toRadians(to.lon)

        val x1 = cos(lat1) * cos(lon1)
        val y1 = cos(lat1) * sin(lon1)
        val z1 = sin(lat1)

        val x2 = cos(lat2) * cos(lon2)
        val y2 = cos(lat2) * sin(lon2)
        val z2 = sin(lat2)

        val dot = (x1 * x2 + y1 * y2 + z1 * z2).coerceIn(-1.0, 1.0)
        val omega = acos(dot)

        val result = ArrayList<Pair<Double, Double>>(steps + 1)
        for (i in 0..steps) {
            val t = i.toDouble() / steps.toDouble()
            val (x, y, z) = if (omega < 1e-6) {
                Triple(x1, y1, z1)
            } else {
                val sinOmega = sin(omega)
                val w1 = sin((1.0 - t) * omega) / sinOmega
                val w2 = sin(t * omega) / sinOmega
                Triple(w1 * x1 + w2 * x2, w1 * y1 + w2 * y2, w1 * z1 + w2 * z2)
            }
            val lat = Math.toDegrees(atan2(z, sqrt(x * x + y * y)))
            val lon = Math.toDegrees(atan2(y, x))
            result.add(lat to lon)
        }
        return result
    }

    fun bearingDegrees(lat1Deg: Double, lon1Deg: Double, lat2Deg: Double, lon2Deg: Double): Float {
        val lat1 = Math.toRadians(lat1Deg)
        val lat2 = Math.toRadians(lat2Deg)
        val dLon = Math.toRadians(lon2Deg - lon1Deg)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
    }
}
