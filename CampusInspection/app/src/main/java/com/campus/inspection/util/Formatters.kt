package com.campus.inspection.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateTimeFormat = SimpleDateFormat("MM-dd HH:mm", Locale.CHINA)
private val fullTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
private val dateFormat = SimpleDateFormat("yyyy年MM月dd日", Locale.CHINA)

fun formatDateTime(time: Long): String = dateTimeFormat.format(Date(time))

fun formatFullTime(time: Long): String = fullTimeFormat.format(Date(time))

fun formatDate(time: Long = System.currentTimeMillis()): String = dateFormat.format(Date(time))

fun formatDuration(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

fun formatDistance(meters: Double): String =
    if (meters >= 1000) "%.2f km".format(meters / 1000) else "%.0f m".format(meters)
