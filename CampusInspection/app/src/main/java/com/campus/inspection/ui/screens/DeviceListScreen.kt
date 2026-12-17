package com.campus.inspection.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.campus.inspection.data.Classroom
import com.campus.inspection.data.DeviceApi
import com.campus.inspection.data.DeviceInfo
import com.campus.inspection.ui.components.EmptyState
import com.campus.inspection.ui.components.ErrorState
import com.campus.inspection.ui.components.LoadingState
import com.campus.inspection.ui.components.StatusPill
import com.campus.inspection.ui.theme.CampusMint
import com.campus.inspection.util.formatFullTime

private sealed interface DeviceUiState {
    data object Loading : DeviceUiState
    data class Error(val message: String) : DeviceUiState
    data class Ready(val devices: List<DeviceInfo>, val fetchedAt: Long) : DeviceUiState
}

@Composable
fun DeviceListScreen(
    classroom: Classroom,
    onDeviceClick: (DeviceInfo) -> Unit,
    onOpenTrack: () -> Unit
) {
    val api = remember { DeviceApi() }
    var state by remember { mutableStateOf<DeviceUiState>(DeviceUiState.Loading) }
    var retryKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(classroom.id, retryKey) {
        state = DeviceUiState.Loading
        state = runCatching { api.fetchDevices(classroom.id) }
            .fold(
                onSuccess = { DeviceUiState.Ready(it.devices, System.currentTimeMillis()) },
                onFailure = { DeviceUiState.Error(it.message ?: "网络异常") }
            )
    }

    when (val current = state) {
        DeviceUiState.Loading -> LoadingState(
            "正在请求 /api/devices?classroom=${classroom.id}…"
        )

        is DeviceUiState.Error -> Column {
            ErrorState(current.message) { retryKey++ }
            TextButton(
                onClick = onOpenTrack,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) { Text("或者先去记录定位轨迹 →") }
        }

        is DeviceUiState.Ready -> LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = CampusMint,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${classroom.name} · ${current.devices.size} 台设备",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "GET 成功 · ${formatFullTime(current.fetchedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                        TextButton(onClick = { retryKey++ }) { Text("刷新") }
                    }
                }
            }

            if (current.devices.isEmpty()) {
                item {
                    EmptyState(
                        title = "该教室暂无设备",
                        message = "后端返回了 0 条设备记录，属于正常的空数据状态。",
                        actionLabel = "重新查询",
                        onAction = { retryKey++ }
                    )
                }
            } else {
                items(current.devices, key = { it.code }) { device ->
                    Card(
                        onClick = { onDeviceClick(device) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = device.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                StatusPill(device.status)
                            }
                            Text(
                                text = "${device.type} · 编号 ${device.code}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 5.dp)
                            )
                            Text(
                                text = "安装位置：${device.address}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Text(
                                text = "填写巡检记录 →",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                }
            }

            item {
                TextButton(onClick = onOpenTrack, modifier = Modifier.padding(top = 4.dp)) {
                    Text("巡检完成后，去记录定位轨迹 →")
                }
            }
        }
    }
}
