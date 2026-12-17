package com.campus.inspection.util

import com.campus.inspection.data.TrackPoint
import org.json.JSONArray

fun parseTrackPoints(json: String): List<TrackPoint> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                add(
                    TrackPoint(
                        latitude = item.getDouble("lat"),
                        longitude = item.getDouble("lon"),
                        timestamp = item.getLong("time"),
                        accuracy = item.optDouble("accuracy", 0.0).toFloat()
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}
