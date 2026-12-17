package com.campus.inspection.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.campus.inspection.data.DeviceInfo
import com.campus.inspection.data.InspectionRepository
import com.campus.inspection.data.PendingPhoto
import com.campus.inspection.ui.components.InfoRow
import com.campus.inspection.ui.components.PhotoThumbnail
import com.campus.inspection.ui.components.SectionCard
import com.campus.inspection.ui.components.StatusPill
import com.campus.inspection.ui.theme.CampusMint
import com.campus.inspection.util.PhotoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DeviceFormScreen(
    device: DeviceInfo,
    inspectorName: String,
    repository: InspectionRepository,
    onSaved: (Long) -> Unit,
    notify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var note by remember(device.code) { mutableStateOf("") }
    val photos = remember(device.code) { mutableStateListOf<PendingPhoto>() }
    var cameraPath by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var previewPath by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val path = cameraPath
        if (success && path != null) {
            if (photos.size < 3) {
                photos.add(PendingPhoto(path, "camera"))
                notify("拍照完成，已加入待保存照片")
            } else {
                notify("最多只能保存 3 张照片")
            }
        }
        cameraPath = null
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = runCatching {
                    withContext(Dispatchers.IO) { PhotoStore.importUri(context, uri) }
                }.getOrNull()
                if (path != null) {
                    if (photos.size < 3) {
                        photos.add(PendingPhoto(path, "gallery"))
                        notify("已从相册选择 1 张图片")
                    } else {
                        notify("最多只能保存 3 张照片")
                    }
                } else {
                    notify("图片读取失败")
                }
            }
        }
    }

    fun takePhoto() {
        val file = PhotoStore.createCameraFile(context)
        cameraPath = file.absolutePath
        cameraLauncher.launch(PhotoStore.uriFor(context, file))
    }

    fun save() {
        if (saving) return
        saving = true
        scope.launch {
            runCatching {
                repository.saveInspection(
                    inspector = inspectorName.ifBlank { "未设置巡检员" },
                    device = device,
                    note = note,
                    photos = photos.toList()
                )
            }.onSuccess { id ->
                saving = false
                notify("巡检记录已保存")
                onSaved(id)
            }.onFailure { error ->
                saving = false
                notify("保存失败：${error.message ?: "未知错误"}")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionCard(title = "设备信息", subtitle = "数据来自本次联网查询结果") {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.titleLarge
                    )
                    StatusPill(device.status)
                }
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    InfoRow("设备编号", device.code)
                    InfoRow("设备类型", device.type)
                    InfoRow("所在教室", device.classroomName)
                    InfoRow("安装位置", device.address)
                }
            }
        }

        SectionCard(
            title = "巡检信息",
            subtitle = "记录会写入 Room 数据库，可在巡检历史中按 ID 回查"
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "巡检员：",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = inspectorName.ifBlank { "未设置（将记为未设置巡检员）" },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (inspectorName.isBlank()) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("巡检备注") },
                    placeholder = { Text("例如：投影仪画面正常，遥控器电池电量低") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
                Text(
                    text = "常用备注模板",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("设备运行正常", "遥控器电池电量低").forEach { template ->
                        AssistChip(
                            onClick = {
                                note = if (note.isBlank()) template else "$note；$template"
                            },
                            label = { Text(template) }
                        )
                    }
                }
            }
        }

        SectionCard(
            title = "现场照片",
            subtitle = "拍照或从相册选图，两种来源合计最多 3 张"
        ) {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { takePhoto() },
                        enabled = photos.size < 3,
                        modifier = Modifier.weight(1f)
                    ) { Text("拍照") }
                    OutlinedButton(
                        onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        enabled = photos.size < 3,
                        modifier = Modifier.weight(1f)
                    ) { Text("从相册选择") }
                }
                Text(
                    text = "已选择 ${photos.size}/3 张",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp)
                )
                if (photos.isEmpty()) {
                    Surface(
                        color = CampusMint,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(
                            text = "还没有照片。保存后原图会复制到 App 私有目录，并在记录详情再次显示。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        items(photos, key = { it.localPath }) { photo ->
                            PhotoThumbnail(
                                path = photo.localPath,
                                onClick = { previewPath = photo.localPath },
                                onRemove = {
                                    photos.remove(photo)
                                    if (photo.source == "camera") {
                                        PhotoStore.deleteQuietly(photo.localPath)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = { save() },
            enabled = !saving,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            if (saving) {
                CircularProgressIndicator(
                    modifier = Modifier.heightIn(max = 20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
                Text(text = "  保存中…")
            } else {
                Text("保存巡检记录")
            }
        }
    }

    previewPath?.let { path ->
        PhotoPreviewDialog(path = path, onDismiss = { previewPath = null })
    }
}

@Composable
private fun PhotoPreviewDialog(path: String, onDismiss: () -> Unit) {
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
                        contentDescription = "照片预览",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 520.dp)
                            .background(Color.Black)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("照片不存在", color = Color.White)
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
