package com.campus.inspection.data

import android.content.Context
import com.campus.inspection.util.PhotoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class InspectionRepository private constructor(
    private val database: AppDatabase,
    private val prefs: PreferencesRepository,
    private val context: Context
) {
    val records: Flow<List<InspectionRecord>> = database.inspectionDao().observeAll()
    val tracks: Flow<List<TrackRecord>> = database.trackDao().observeAll()
    val inspectorName: Flow<String> = prefs.inspectorName

    suspend fun saveInspector(name: String) = prefs.saveInspectorName(name)

    suspend fun findRecord(id: Long): InspectionRecord? = database.inspectionDao().findById(id)

    suspend fun findTrack(id: Long): TrackRecord? = database.trackDao().findById(id)

    suspend fun deleteRecord(record: InspectionRecord) {
        PhotoStore.decodePaths(record.photoPaths).forEach { path ->
            PhotoStore.deleteQuietly(path)
        }
        database.inspectionDao().delete(record)
    }

    suspend fun deleteTrack(record: TrackRecord) = database.trackDao().delete(record)

    suspend fun saveInspection(
        inspector: String,
        device: DeviceInfo,
        note: String,
        photos: List<PendingPhoto>
    ): Long = withContext(Dispatchers.IO) {
        val storedPaths = photos.map { photo ->
            PhotoStore.importPhoto(context, photo.localPath)
        }
        val record = InspectionRecord(
            inspector = inspector,
            classroomId = device.classroomId,
            classroomName = device.classroomName,
            deviceCode = device.code,
            deviceName = device.name,
            address = device.address,
            note = note.trim(),
            photoPaths = JSONArray(storedPaths).toString(),
            status = device.status,
            createdAt = System.currentTimeMillis()
        )
        database.inspectionDao().insert(record)
    }

    suspend fun saveTrack(
        title: String,
        startedAt: Long,
        endedAt: Long,
        points: List<TrackPoint>
    ): Long = withContext(Dispatchers.IO) {
        val array = JSONArray()
        points.forEach { point ->
            array.put(
                JSONObject().apply {
                    put("lat", point.latitude)
                    put("lon", point.longitude)
                    put("time", point.timestamp)
                    put("accuracy", point.accuracy.toDouble())
                }
            )
        }
        val record = TrackRecord(
            title = title.trim().ifEmpty { "校园巡检轨迹" },
            startedAt = startedAt,
            endedAt = endedAt,
            pointCount = points.size,
            distanceMeters = calculateDistance(points),
            pointsJson = array.toString()
        )
        database.trackDao().insert(record)
    }

    fun calculateDistance(points: List<TrackPoint>): Double {
        var total = 0.0
        for (i in 1 until points.size) {
            total += haversine(points[i - 1], points[i])
        }
        return total
    }

    private fun haversine(a: TrackPoint, b: TrackPoint): Double {
        val radius = 6_371_000.0
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val h = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2)
        return 2 * radius * Math.asin(Math.sqrt(h))
    }

    companion object {
        @Volatile
        private var instance: InspectionRepository? = null

        fun get(context: Context): InspectionRepository =
            instance ?: synchronized(this) {
                instance ?: InspectionRepository(
                    AppDatabase.get(context),
                    PreferencesRepository(context.applicationContext),
                    context.applicationContext
                ).also { instance = it }
            }
    }
}
