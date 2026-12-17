# 校园设备巡检 App 综合大作业

- 代码与运行说明：`CampusInspection/`（Kotlin + Jetpack Compose + Room + DataStore + OkHttp + LocationManager + Python 后端）
- 实验报告：`report/校园设备巡检App综合大作业实践报告.docx`（同目录附 PDF）
- 运行截图：`CampusInspection/docs/`（19 张）
- 调试 APK：`CampusInspection/dist/CampusInspection-debug.apk`

快速运行：

```powershell
cd CampusInspection/server
python device_server.py
# 另开终端
adb reverse tcp:8000 tcp:8000
adb install -r CampusInspection/dist/CampusInspection-debug.apk
adb shell am start -n com.campus.inspection/.MainActivity
```

详细步骤与后端接口见 `CampusInspection/README.md`。
