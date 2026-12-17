package com.campus.inspection.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.campus.inspection.ui.components.ErrorState
import com.campus.inspection.ui.components.LoadingState
import com.campus.inspection.ui.theme.CampusMint

private sealed interface ClassroomUiState {
    data object Loading : ClassroomUiState
    data class Error(val message: String) : ClassroomUiState
    data class Ready(val classrooms: List<Classroom>) : ClassroomUiState
}

@Composable
fun ClassroomScreen(
    onSelect: (Classroom) -> Unit
) {
    val api = remember { DeviceApi() }
    var state by remember { mutableStateOf<ClassroomUiState>(ClassroomUiState.Loading) }
    var retryKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(retryKey) {
        state = ClassroomUiState.Loading
        state = runCatching { api.fetchClassrooms() }
            .fold(
                onSuccess = { ClassroomUiState.Ready(it) },
                onFailure = { ClassroomUiState.Error(it.message ?: "网络异常") }
            )
    }

    when (val current = state) {
        ClassroomUiState.Loading -> LoadingState("正在请求教室列表 /api/classrooms…")
        is ClassroomUiState.Error -> ErrorState(current.message) { retryKey++ }
        is ClassroomUiState.Ready -> LazyColumn(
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
                            text = "联网查询 · 教学区教室",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "共 ${current.classrooms.size} 间教室，点击后向 Python 后端请求该教室的设备。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            items(current.classrooms, key = { it.id }) { classroom ->
                Card(
                    onClick = { onSelect(classroom) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${classroom.floor}F",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 14.dp)
                        ) {
                            Text(
                                text = classroom.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${classroom.building} · 教室编号 ${classroom.id}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                        Text(
                            text = "查询 →",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
