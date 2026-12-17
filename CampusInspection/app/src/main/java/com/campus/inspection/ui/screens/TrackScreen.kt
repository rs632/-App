package com.campus.inspection.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.campus.inspection.data.InspectionRepository
import com.campus.inspection.data.TrackPoint
import com.campus.inspection.data.TrackRecord
import com.campus.inspection.location.TrackRecorder
import com.campus.inspection.ui.components.EmptyState
import com.campus.inspection.ui.components.SectionCard
import com.campus.inspection.ui.components.StatCard
import com.campus.inspection.ui.components.TrackMap
import com.campus.inspection.ui.theme.CampusMint
import com.campus.inspection.util.formatDateTime
import com.campus.inspection.util.formatDistance
import com.campus.inspection.util.formatDuration
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TrackScreen(
    repository: InspectionRepository,
    savedTracks: List<TrackRecord>,
    onOpenTrack: (Long) -> Unit,
    notify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { TrackRecorder(context.applicationContext) }

    var hasPermission by remember { mutableStateOf(recorder.hasPermission()) }
    var recording by remember { mutableStateOf(false) }
    val points = remember { mutableStateListOf<TrackPoint>() }
    var startedAt by remember { mutableStateOf(0L) }
    var endedAt by remember { mutableStateOf(0L) }
    var elapsed by remember { mutableStateOf(0L) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("校园巡检路线") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermission = result.values.any { it }
        if (!hasPermission) {
            notify("未授予定位权限，无法记录轨迹")
        }
    }

    LaunchedEffect(recording) {
        while (recording) {
            elapsed = System.currentTimeMillis() - startedAt
            delay(1000)
        }
    }

    DisposableEffect(Unit) {
        onDispose { recorder.stop() }
    }

    fun startOrStop() {
        if (!recording) {
            if (!hasPermission) {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
                return
            }
            if (!recorder.isLocationEnabled()) {
                notify("系统定位服务未开启，请先在设置中打开定位")
                return
            }
            points.clear()
            startedAt = System.currentTimeMillis()
            endedAt = 0L
            elapsed = 0L
            val started = recorder.start { point ->
                if (recording) points.add(point)
            }
            if (started) {
                recording = true
                notify("已开始连续定位")
            } else {
                notify("定位启动失败，请检查权限与定位开关")
            }
        } else {
            recording = false
            recorder.stop()
            endedAt = System.currentTimeMillis()
            notify("已结束记录，共 ${points.size} 个定位点")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!hasPermission) {
            Surface(color = CampusMint, shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "需要定位权限",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "开始轨迹记录前，请授权访问精确位置。定位数据仅用于本机轨迹绘制与保存。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        modifier = Modifier.padding(top = 10.dp)
                    ) { Text("申请定位权限") }
                }
            }
        }

        SectionCard(
            title = "实时轨迹",
            subtitle = "LocationManager GPS_PROVIDER · WGS-84 · 画布等距投影"
        ) {
            Column {
                TrackMap(
                    points = points,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(points.size.toString(), "定位点", Modifier.weight(1f))
                    StatCard(
                        formatDistance(repository.calculateDistance(points)),
                        "累计里程",
                        Modifier.weight(1f)
                    )
                    StatCard(
                        formatDuration(if (recording) elapsed else (endedAt - startedAt).coerceAtLeast(0)),
                        "用时",
                        Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { startOrStop() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (recording) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (recording) "结束记录" else "开始记录")
                    }
                    OutlinedButton(
                        onClick = { showSaveDialog = true },
                        enabled = !recording && points.size >= 2 && endedAt > startedAt,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("保存轨迹")
                    }
                }
                val last = points.lastOrNull()
                Text(
                    text = if (last == null) {
                        "等待定位数据… 可先在模拟器执行 geo fix 注入坐标。"
                    } else {
                        "最后定位：%.6f, %.6f · 精度 ±%.1fm".format(
                            last.latitude,
                            last.longitude,
                            last.accuracy
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }

        SectionCard(title = "坐标系与底图说明") {
            Text(
                text = "坐标来源：Android 系统 LocationManager 的 GPS_PROVIDER，坐标为 WGS-84 经纬度。" +
                    "绘制方式：取轨迹经纬度包围盒，经度映射 X、纬度映射 Y（Y 轴翻转），线性缩放到 Compose Canvas；" +
                    "底图为课程演示用校园平面示意，不是在线瓦片地图。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = "已保存轨迹（Room）",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        if (savedTracks.isEmpty()) {
            EmptyState(
                title = "还没有保存的轨迹",
                message = "开始记录并移动一段距离后，结束并保存，即可在这里回看。"
            )
        } else {
            savedTracks.forEach { track ->
                Card(
                    onClick = { onOpenTrack(track.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "#${track.id}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "${formatDateTime(track.startedAt)} · ${track.pointCount} 点 · " +
                                "${formatDistance(track.distanceMeters)} · ${formatDuration(track.endedAt - track.startedAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 5.dp)
                        )
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("保存轨迹") },
            text = {
                Column {
                    Text(
                        text = "将保存 ${points.size} 个定位点，里程 ${formatDistance(repository.calculateDistance(points))}。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("轨迹名称") },
                        singleLine = true,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSaveDialog = false
                    scope.launch {
                        runCatching {
                            repository.saveTrack(title, startedAt, endedAt, points.toList())
                        }.onSuccess { id ->
                            notify("轨迹已保存，记录 ID #$id")
                            points.clear()
                            endedAt = 0L
                            startedAt = 0L
                            elapsed = 0L
                        }.onFailure {
                            notify("轨迹保存失败：${it.message}")
                        }
                    }
                }) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("取消") }
            }
        )
    }
}
