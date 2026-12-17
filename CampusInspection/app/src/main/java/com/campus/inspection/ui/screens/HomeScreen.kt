package com.campus.inspection.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.inspection.data.InspectionRecord
import com.campus.inspection.data.TrackRecord
import com.campus.inspection.ui.components.StatCard
import com.campus.inspection.ui.theme.CampusGold
import com.campus.inspection.ui.theme.CampusGreen
import com.campus.inspection.ui.theme.CampusGreenLight
import com.campus.inspection.util.formatDate
import com.campus.inspection.util.formatDateTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    inspectorName: String,
    records: List<InspectionRecord>,
    tracks: List<TrackRecord>,
    onStartInspection: () -> Unit,
    onHistory: () -> Unit,
    onTrack: () -> Unit,
    onInspector: () -> Unit,
    onOpenRecord: (Long) -> Unit
) {
    val todayKey = SimpleDateFormat("yyyyMMdd", Locale.CHINA).format(Date())
    val todayCount = records.count {
        SimpleDateFormat("yyyyMMdd", Locale.CHINA).format(Date(it.createdAt)) == todayKey
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(CampusGreen, CampusGreenLight)
                        )
                    )
                    .padding(22.dp)
            ) {
                Column {
                    Text(
                        text = "CAMPUS INSPECTION",
                        color = Color(0xFFB7E4C7),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "校园设备巡检",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Text(
                        text = formatDate() + " · 让每一台设备都有记录",
                        color = Color(0xFFD8EFE0),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(CampusGold, RoundedCornerShape(50))
                            )
                            Text(
                                text = "  巡检员：${inspectorName.ifBlank { "未设置" }}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    value = records.size.toString(),
                    label = "累计巡检",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = todayCount.toString(),
                    label = "今日巡检",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = tracks.size.toString(),
                    label = "轨迹记录",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction(
                    title = "开始巡检",
                    description = "选择教室\n联网查询设备",
                    badge = "01",
                    modifier = Modifier.weight(1f),
                    onClick = onStartInspection
                )
                QuickAction(
                    title = "巡检历史",
                    description = "备注与照片\nRoom 回查",
                    badge = "02",
                    modifier = Modifier.weight(1f),
                    onClick = onHistory
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction(
                    title = "定位轨迹",
                    description = "开始结束\n地图回看",
                    badge = "03",
                    modifier = Modifier.weight(1f),
                    onClick = onTrack
                )
                QuickAction(
                    title = "巡检员设置",
                    description = "姓名本机保存\nDataStore",
                    badge = "04",
                    modifier = Modifier.weight(1f),
                    onClick = onInspector
                )
            }
        }

        item {
            Text(
                text = "最近巡检",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 6.dp, start = 2.dp)
            )
        }

        if (records.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "还没有巡检记录，点击「开始巡检」走完第一次流程。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(records.take(3), key = { it.id }) { record ->
                Card(
                    onClick = { onOpenRecord(record.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = record.deviceName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = formatDateTime(record.createdAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${record.classroomName} · ${record.deviceCode} · ${record.inspector}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = "Kotlin · Jetpack Compose · Room · DataStore · OkHttp · LocationManager",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun QuickAction(
    title: String,
    description: String,
    badge: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelLarge,
                color = CampusGreenLight,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
