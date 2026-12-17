package com.campus.inspection.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.campus.inspection.data.InspectionRecord
import com.campus.inspection.data.InspectionRepository
import com.campus.inspection.ui.components.InfoRow
import com.campus.inspection.ui.components.PhotoThumbnail
import com.campus.inspection.ui.components.SectionCard
import com.campus.inspection.ui.components.StatusPill
import com.campus.inspection.util.PhotoStore
import com.campus.inspection.util.formatFullTime
import kotlinx.coroutines.launch

@Composable
fun RecordDetailScreen(
    recordId: Long,
    repository: InspectionRepository,
    onDeleted: () -> Unit,
    notify: (String) -> Unit
) {
    var record by remember(recordId) { mutableStateOf<InspectionRecord?>(null) }
    var loading by remember(recordId) { mutableStateOf(true) }
    var previewPath by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(recordId) {
        record = repository.findRecord(recordId)
        loading = false
    }

    if (loading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val current = record
    if (current == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("记录不存在或已被删除")
        }
        return
    }

    val photoPaths = PhotoStore.decodePaths(current.photoPaths)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionCard(title = "记录 #${current.id}", subtitle = "保存于 ${formatFullTime(current.createdAt)}") {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = current.deviceName,
                        style = MaterialTheme.typography.titleLarge
                    )
                    StatusPill(current.status)
                }
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    InfoRow("巡检员", current.inspector)
                    InfoRow("教室", current.classroomName)
                    InfoRow("设备编号", current.deviceCode)
                    InfoRow("安装位置", current.address)
                    InfoRow("记录 ID", current.id.toString())
                }
            }
        }

        SectionCard(title = "巡检备注") {
            Text(
                text = current.note.ifBlank { "（未填写备注）" },
                style = MaterialTheme.typography.bodyLarge,
                color = if (current.note.isBlank()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }

        SectionCard(
            title = "现场照片",
            subtitle = if (photoPaths.isEmpty()) "本次巡检没有照片" else "共 ${photoPaths.size} 张，点击「查看」可放大"
        ) {
            if (photoPaths.isEmpty()) {
                Text(
                    text = "无照片",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(photoPaths, key = { it }) { path ->
                        PhotoThumbnail(
                            path = path,
                            onClick = { previewPath = path }
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { showDeleteConfirm = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("删除这条记录", color = MaterialTheme.colorScheme.error)
        }
    }

    previewPath?.let { path ->
        PhotoViewerDialog(path = path, onDismiss = { previewPath = null })
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除记录") },
            text = { Text("删除后照片文件也会一并清理，确定删除记录 #${current.id} 吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    scope.launch {
                        repository.deleteRecord(current)
                        notify("记录已删除")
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

@Composable
fun PhotoViewerDialog(path: String, onDismiss: () -> Unit) {
    val bitmap = remember(path) { PhotoStore.decode(path, 1400) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF111111),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                val image = bitmap
                if (image != null) {
                    Image(
                        bitmap = image.asImageBitmap(),
                        contentDescription = "照片大图",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 560.dp)
                            .background(Color.Black)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("照片文件不存在", color = Color.White)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) { Text("关闭", color = Color.White) }
            }
        }
    }
}
