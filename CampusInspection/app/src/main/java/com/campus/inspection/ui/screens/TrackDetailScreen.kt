package com.campus.inspection.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.campus.inspection.data.InspectionRepository
import com.campus.inspection.data.TrackRecord
import com.campus.inspection.ui.components.InfoRow
import com.campus.inspection.ui.components.SectionCard
import com.campus.inspection.ui.components.StatCard
import com.campus.inspection.ui.components.TrackMap
import com.campus.inspection.util.formatDistance
import com.campus.inspection.util.formatDuration
import com.campus.inspection.util.formatFullTime
import com.campus.inspection.util.parseTrackPoints
import kotlinx.coroutines.launch

@Composable
fun TrackDetailScreen(
    trackId: Long,
    repository: InspectionRepository,
    onDeleted: () -> Unit,
    notify: (String) -> Unit
) {
    var track by remember(trackId) { mutableStateOf<TrackRecord?>(null) }
    var loading by remember(trackId) { mutableStateOf(true) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(trackId) {
        track = repository.findTrack(trackId)
        loading = false
    }

    if (loading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val current = track
    if (current == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("轨迹不存在或已被删除")
        }
        return
    }

    val points = remember(current.pointsJson) { parseTrackPoints(current.pointsJson) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionCard(
            title = current.title,
            subtitle = "轨迹 #${current.id} · 保存后从 Room 回看"
        ) {
            Column {
                TrackMap(
                    points = points,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(current.pointCount.toString(), "定位点", Modifier.weight(1f))
                    StatCard(
                        formatDistance(current.distanceMeters),
                        "里程",
                        Modifier.weight(1f)
                    )
                    StatCard(
                        formatDuration(current.endedAt - current.startedAt),
                        "用时",
                        Modifier.weight(1f)
                    )
                }
            }
        }

        SectionCard(title = "轨迹信息") {
            Column {
                InfoRow("开始时间", formatFullTime(current.startedAt))
                InfoRow("结束时间", formatFullTime(current.endedAt))
                InfoRow("定位点数", current.pointCount.toString())
                InfoRow("坐标系", "WGS-84")
                if (points.isNotEmpty()) {
                    InfoRow(
                        "起点",
                        "%.6f, %.6f".format(
                            points.first().latitude,
                            points.first().longitude
                        )
                    )
                    InfoRow(
                        "终点",
                        "%.6f, %.6f".format(
                            points.last().latitude,
                            points.last().longitude
                        )
                    )
                }
            }
        }

        SectionCard(title = "绘制说明") {
            Text(
                text = "起点为绿色圆点，终点为红色圆点，绿色折线为按定位点顺序连接的实际轨迹。" +
                    "经纬度包围盒线性映射到画布，底图为示意校园平面。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedButton(
            onClick = { showDeleteConfirm = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("删除这条轨迹", color = MaterialTheme.colorScheme.error)
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除轨迹") },
            text = { Text("确定删除轨迹「${current.title}」吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    scope.launch {
                        repository.deleteTrack(current)
                        notify("轨迹已删除")
                        onDeleted()
                    }
                }) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
            }
        )
    }
}
