# 校园设备巡检 App（CampusInspection）

课程综合大作业：使用 Kotlin + Jetpack Compose 实现「查询设备 → 现场巡检 → 保存与回查 → 轨迹记录」的完整流程。

小组仓库：https://github.com/rs632/-App

## 功能清单

| 必做功能 | 实现情况 | 主要证据 |
| --- | --- | --- |
| 统一界面与导航 | Material3 主题、Scaffold + TopAppBar、sealed `Screen` + 返回栈，页面之间传递 classroom / device / id | `docs/02_home.png` |
| 联网查询设备 | OkHttp + 协程真实请求 Python 后端，`org.json` 解析；加载 / 成功 / 空数据 / 失败四种状态 | `docs/04_classrooms.png`、`docs/06_devices.png`、`docs/05_empty.png`、`docs/16_error.png` |
| 设置本机保存 | Preferences DataStore 保存巡检员姓名，重启后自动恢复 | `docs/01_inspector.png`、`docs/11_restart_home.png` |
| 拍照与相册 | TakePicture + FileProvider、PickVisualMedia，合计最多 3 张，缩略图、放大查看、保存到私有目录 | `docs/07_device_form.png`、`docs/09_photo_view.png` |
| Room 历史与详情 | Room 保存巡检记录和照片路径，历史倒序列表、按 ID 打开详情、重启后仍可查看 | `docs/10_history.png`、`docs/18_restart_record.png` |
| 定位与轨迹 | LocationManager GPS_PROVIDER，开始/结束连续定位，保存 WGS-84 轨迹并在 Canvas 示意地图上绘制、回看 | `docs/12_track_live.png`、`docs/13_track_saved.png`、`docs/14_track_detail.png` |

扩展：首页统计卡、历史关键词筛选 / 含照片筛选、常用备注模板、统一浅色/深色主题、加载/空/错误反馈、记录删除时同步清理照片文件、无需地图 Key 的离线轨迹底图。

## 技术栈

- Kotlin 2.2.10，AGP 9.4.1（内置 Kotlin），Gradle 9.9.1
- Jetpack Compose 1.10.4 / Material3 1.4.0
- Room 2.7.0 + KSP 2.3.4
- Preferences DataStore 1.3.0
- OkHttp 4.12.0，Kotlin Coroutines 1.9.0
- compileSdk / targetSdk 37，minSdk 26，JDK 21 运行 Gradle（编译目标 JVM 17）

## 目录

```
CampusInspection/
├── app/src/main/java/com/campus/inspection/
│   ├── MainActivity.kt              # Compose 入口、edge-to-edge
│   ├── InspectionApplication.kt     # Repository 单例
│   ├── data/                        # 模型、Room、DataStore、OkHttp API、Repository
│   ├── location/TrackRecorder.kt    # LocationManager 连续定位
│   ├── ui/App.kt                    # sealed Screen + 返回栈 + Scaffold
│   ├── ui/screens/                  # 首页/设置/教室/设备/表单/历史/详情/轨迹
│   ├── ui/components/               # 卡片、状态、缩略图、Canvas 轨迹图
│   └── ui/theme/                    # Material3 主题
├── server/device_server.py          # 本地 HTTP 后端（标准库）
├── server/devices.json              # 5 间教室、18 台设备测试数据
└── docs/                            # 实机运行截图
```

## 运行步骤（从零复现）

1. 启动后端（需要 Python 3）：

   ```powershell
   cd CampusInspection/server
   python device_server.py
   ```

   接口：`GET http://127.0.0.1:8000/api/classrooms`、`GET /api/devices?classroom=A101`、`GET /api/health`。

2. 启动 Android 模拟器（API 37）：

   ```powershell
   emulator -avd Medium_Phone_API_37.0
   ```

3. 端口映射（模拟器内 `127.0.0.1:8000` → 宿主机 8000）：

   ```powershell
   adb reverse tcp:8000 tcp:8000
   ```

4. 构建并安装：

   ```powershell
   ./gradlew :app:assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   adb shell am start -n com.campus.inspection/.MainActivity
   ```

5. 走查：首页 → 巡检员设置（选择“张三”保存）→ 开始巡检 → A101 多媒体教室 → 激光投影仪 → 填备注/选照片 → 保存 → 记录详情 → 首页 → 巡检历史 → 首页 → 定位轨迹。

6. 模拟轨迹（可选的坐标注入）：

   ```powershell
   adb emu geo fix 116.3900 39.9070
   # 在 App 中点击“开始记录”后，再连续注入多个点
   adb emu geo fix 116.3902 39.9071
   ...
   ```

## 关于网络地址

- 默认 `BuildConfig.API_BASE_URL = http://127.0.0.1:8000`，配合 `adb reverse` 使用，兼容本机模拟器。
- 如需使用模拟器标准宿主地址，将 `app/build.gradle` 中的 `API_BASE_URL` 改为 `http://10.0.2.2:8000` 并重新构建；`network_security_config.xml` 已放行 `10.0.2.2`、`127.0.0.1`、`localhost` 的明文 HTTP。

## 坐标系说明

定位来自 Android `LocationManager.GPS_PROVIDER`，坐标为 WGS-84。轨迹页把经纬度包围盒线性映射到 Compose Canvas（经度→X，纬度→Y 且翻转），底图是课程演示用校园平面示意，不是在线瓦片地图，因此不需要地图 SDK 或 Key。里程使用 Haversine 公式逐段累加。

## 截图

`docs/` 下包含 19 张运行截图，覆盖首页、巡检员设置、教室列表、加载/空/失败状态、设备列表、巡检表单、照片大图、记录详情、历史列表、轨迹实时/保存/回看，以及模拟器重启后的 DataStore、Room、照片持久化验证。

拍照路径也已单独实测：从巡检表单点击“拍照”会打开系统相机（模拟器虚拟场景），确认后返回 App 并显示“已选择 1/3 张”与“拍照完成”提示；相册路径则按截图中的 2/3 张完成验证。两条路径共用同一待保存列表，合计最多 3 张。
