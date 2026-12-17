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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.campus.inspection.data.InspectionRecord
import com.campus.inspection.ui.components.EmptyState
import com.campus.inspection.ui.components.StatusPill
import com.campus.inspection.ui.theme.CampusMint
import com.campus.inspection.util.PhotoStore
import com.campus.inspection.util.formatDateTime

@Composable
fun HistoryScreen(
    records: List<InspectionRecord>,
    onOpen: (Long) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var onlyWithPhoto by remember { mutableStateOf(false) }

    val filtered = records.filter { record ->
        val matchQuery = query.isBlank() ||
            record.deviceName.contains(query, ignoreCase = true) ||
            record.classroomName.contains(query, ignoreCase = true) ||
            record.deviceCode.contains(query, ignoreCase = true) ||
            record.inspector.contains(query, ignoreCase = true)
        val matchPhoto = !onlyWithPhoto || PhotoStore.decodePaths(record.photoPaths).isNotEmpty()
        matchQuery && matchPhoto
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = CampusMint,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Room 巡检历史",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "共 ${records.size} 条记录；当前筛选出 ${filtered.size} 条。全部按时间倒序排列。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("筛选设备、教室或巡检员") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !onlyWithPhoto,
                    onClick = { onlyWithPhoto = false },
                    label = { Text("全部") }
                )
                FilterChip(
                    selected = onlyWithPhoto,
                    onClick = { onlyWithPhoto = true },
                    label = { Text("含照片") }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyState(
                    title = "没有匹配的巡检记录",
                    message = if (records.isEmpty()) {
                        "完成一次设备巡检并保存后，记录会出现在这里。"
                    } else {
                        "调整关键词或筛选条件再试试。"
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { record ->
                val photoCount = PhotoStore.decodePaths(record.photoPaths).size
                Card(
                    onClick = { onOpen(record.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(15.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = record.deviceName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            StatusPill(record.status)
                        }
                        Text(
                            text = "${record.classroomName} · ${record.deviceCode}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        if (record.note.isNotBlank()) {
                            Text(
                                text = "备注：${record.note}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${record.inspector} · ${formatDateTime(record.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "照片 $photoCount · #${record.id} →",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
