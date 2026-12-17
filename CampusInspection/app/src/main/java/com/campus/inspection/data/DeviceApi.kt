package com.campus.inspection.data

import com.campus.inspection.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class DevicesResponse(
    val classroom: Classroom,
    val devices: List<DeviceInfo>
)

class DeviceApi(
    private val baseUrl: String = BuildConfig.API_BASE_URL
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun fetchClassrooms(): List<Classroom> = withContext(Dispatchers.IO) {
        val body = get("$baseUrl/api/classrooms")
        val array = JSONObject(body).getJSONArray("classrooms")
        buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                add(
                    Classroom(
                        id = item.getString("id"),
                        name = item.getString("name"),
                        building = item.getString("building"),
                        floor = item.getInt("floor")
                    )
                )
            }
        }
    }

    suspend fun fetchDevices(classroomId: String): DevicesResponse = withContext(Dispatchers.IO) {
        val body = get("$baseUrl/api/devices?classroom=$classroomId")
        val root = JSONObject(body)
        val classroomJson = root.getJSONObject("classroom")
        val classroom = Classroom(
            id = classroomJson.getString("id"),
            name = classroomJson.getString("name"),
            building = classroomJson.getString("building"),
            floor = classroomJson.getInt("floor")
        )
        val array = root.getJSONArray("devices")
        val devices = buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                add(
                    DeviceInfo(
                        code = item.getString("code"),
                        name = item.getString("name"),
                        type = item.getString("type"),
                        status = item.getString("status"),
                        classroomId = classroom.id,
                        classroomName = classroom.name,
                        address = item.getString("address")
                    )
                )
            }
        }
        DevicesResponse(classroom, devices)
    }

    private fun get(url: String): String {
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("服务器返回 ${response.code}")
            }
            return response.body?.string() ?: throw IOException("响应为空")
        }
    }
}
