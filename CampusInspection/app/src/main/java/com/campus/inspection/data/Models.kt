package com.campus.inspection.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inspection_records")
data class InspectionRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inspector: String,
    val classroomId: String,
    val classroomName: String,
    val deviceCode: String,
    val deviceName: String,
    val address: String,
    val note: String,
    val photoPaths: String,
    val status: String,
    val createdAt: Long
)

@Entity(tableName = "track_records")
data class TrackRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val startedAt: Long,
    val endedAt: Long,
    val pointCount: Int,
    val distanceMeters: Double,
    val pointsJson: String
)

data class Classroom(
    val id: String,
    val name: String,
    val building: String,
    val floor: Int
)

data class DeviceInfo(
    val code: String,
    val name: String,
    val type: String,
    val status: String,
    val classroomId: String,
    val classroomName: String,
    val address: String
)

data class TrackPoint(
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val accuracy: Float
)

data class PendingPhoto(
    val localPath: String,
    val source: String
)
