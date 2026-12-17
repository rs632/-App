package com.campus.inspection.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campus.inspection.InspectionApplication
import com.campus.inspection.data.Classroom
import com.campus.inspection.data.DeviceInfo
import com.campus.inspection.ui.screens.ClassroomScreen
import com.campus.inspection.ui.screens.DeviceFormScreen
import com.campus.inspection.ui.screens.DeviceListScreen
import com.campus.inspection.ui.screens.HistoryScreen
import com.campus.inspection.ui.screens.HomeScreen
import com.campus.inspection.ui.screens.InspectorScreen
import com.campus.inspection.ui.screens.RecordDetailScreen
import com.campus.inspection.ui.screens.TrackDetailScreen
import com.campus.inspection.ui.screens.TrackScreen
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Home : Screen
    data object Inspector : Screen
    data object Classrooms : Screen
    data class Devices(val classroom: Classroom) : Screen
    data class DeviceForm(val device: DeviceInfo) : Screen
    data object History : Screen
    data class RecordDetail(val id: Long) : Screen
    data object Track : Screen
    data class TrackDetail(val id: Long) : Screen
}

private fun Screen.title(): String = when (this) {
    Screen.Home -> "校园设备巡检"
    Screen.Inspector -> "巡检员设置"
    Screen.Classrooms -> "选择教室"
    is Screen.Devices -> classroom.name
    is Screen.DeviceForm -> "设备巡检"
    Screen.History -> "巡检历史"
    is Screen.RecordDetail -> "巡检记录详情"
    Screen.Track -> "定位与轨迹"
    is Screen.TrackDetail -> "轨迹回看"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusApp() {
    val context = LocalContext.current
    val repository = remember {
        (context.applicationContext as InspectionApplication).repository
    }
    val inspectorName by repository.inspectorName.collectAsStateWithLifecycle(initialValue = "")
    val records by repository.records.collectAsStateWithLifecycle(initialValue = emptyList())
    val tracks by repository.tracks.collectAsStateWithLifecycle(initialValue = emptyList())

    val backStack = remember { mutableStateListOf<Screen>(Screen.Home) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val current = backStack.last()

    fun navigate(screen: Screen) {
        backStack.add(screen)
    }

    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun notify(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    BackHandler(enabled = backStack.size > 1) { goBack() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = current.title(),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 19.sp
                    )
                },
                navigationIcon = {
                    if (backStack.size > 1) {
                        TextButton(onClick = { goBack() }) {
                            Text("返回", color = Color.White)
                        }
                    }
                },
                actions = {
                    if (current != Screen.Home) {
                        TextButton(onClick = {
                            backStack.clear()
                            backStack.add(Screen.Home)
                        }) {
                            Text("首页", color = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            when (val screen = current) {
                Screen.Home -> HomeScreen(
                    inspectorName = inspectorName,
                    records = records,
                    tracks = tracks,
                    onStartInspection = { navigate(Screen.Classrooms) },
                    onHistory = { navigate(Screen.History) },
                    onTrack = { navigate(Screen.Track) },
                    onInspector = { navigate(Screen.Inspector) },
                    onOpenRecord = { navigate(Screen.RecordDetail(it)) }
                )

                Screen.Inspector -> InspectorScreen(
                    currentName = inspectorName,
                    onSave = { name ->
                        scope.launch {
                            repository.saveInspector(name)
                            notify("已保存巡检员：$name")
                            goBack()
                        }
                    }
                )

                Screen.Classrooms -> ClassroomScreen(
                    onSelect = { navigate(Screen.Devices(it)) }
                )

                is Screen.Devices -> DeviceListScreen(
                    classroom = screen.classroom,
                    onDeviceClick = { navigate(Screen.DeviceForm(it)) },
                    onOpenTrack = { navigate(Screen.Track) }
                )

                is Screen.DeviceForm -> DeviceFormScreen(
                    device = screen.device,
                    inspectorName = inspectorName,
                    repository = repository,
                    onSaved = { id -> navigate(Screen.RecordDetail(id)) },
                    notify = ::notify
                )

                Screen.History -> HistoryScreen(
                    records = records,
                    onOpen = { navigate(Screen.RecordDetail(it)) }
                )

                is Screen.RecordDetail -> RecordDetailScreen(
                    recordId = screen.id,
                    repository = repository,
                    onDeleted = { goBack() },
                    notify = ::notify
                )

                Screen.Track -> TrackScreen(
                    repository = repository,
                    savedTracks = tracks,
                    onOpenTrack = { navigate(Screen.TrackDetail(it)) },
                    notify = ::notify
                )

                is Screen.TrackDetail -> TrackDetailScreen(
                    trackId = screen.id,
                    repository = repository,
                    onDeleted = { goBack() },
                    notify = ::notify
                )
            }
        }
    }
}
