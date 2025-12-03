# 步数监测应用 - 项目架构文档

## 项目概述

**项目名称**: 步数监测器 (Step Counter)  
**应用包名**: com.example.myapplication  
**项目类型**: Android移动应用  
**主要功能**: 实时监测用户步数，达到6666步时发送通知提醒抽奖  
**技术栈**: Kotlin + Jetpack Compose + Android Sensors API  
**品牌标识**: 紫蓝色渐变主题 + 脚印图标

> 📖 详细的品牌标识配置请参考: [app_branding.md](./app_branding.md)

## 技术架构

### 技术栈概览

```
Android App (Kotlin + Jetpack Compose)
├── UI层: Jetpack Compose
├── 业务逻辑层: Activity + Sensor监听
├── 数据层: Android Sensors API
└── 通知层: Notification Manager
```

### 核心依赖库

- **Kotlin**: 2.0.21
- **Android Gradle Plugin**: 8.13.1
- **Jetpack Compose**: 2024.09.00 BOM
- **AndroidX Core**: 1.10.1
- **AndroidX Lifecycle**: 2.6.1
- **AndroidX Activity Compose**: 1.8.0

## 项目结构

```
MyApplication/
├── app/
│   ├── src/main/java/com/example/myapplication/
│   │   ├── MainActivity.kt          # 主Activity，包含所有业务逻辑
│   │   └── ui/theme/                # UI主题文件
│   ├── src/main/res/                # 资源文件
│   ├── build.gradle                 # 应用模块配置
│   └── AndroidManifest.xml          # 应用清单文件
├── gradle/
│   └── libs.versions.toml          # 依赖版本管理
├── build.gradle                     # 项目级配置
└── settings.gradle                 # 项目设置
```

## 核心功能模块

### 1. 权限管理模块
- **功能**: 处理活动识别权限请求
- **实现**: `ActivityResultContracts.RequestPermission()`
- **权限**: `Manifest.permission.ACTIVITY_RECOGNITION`

### 2. 传感器监测模块
- **传感器类型**: `Sensor.TYPE_STEP_COUNTER`
- **监听机制**: `SensorEventListener`
- **数据处理**: 计算当日步数（当前总步数 - 初始步数）

### 3. UI界面模块
- **框架**: Jetpack Compose
- **组件**: `StepCounterApp` Composable函数
- **状态管理**: `mutableStateOf`响应式状态

### 4. 通知提醒模块
- **渠道**: "步数监测提醒"通知渠道
- **触发条件**: 步数 ≥ 6666
- **优先级**: `NotificationManager.IMPORTANCE_HIGH`

## 核心业务流程

### 应用启动流程
```mermaid
flowchart TD
    A[应用启动] --> B[初始化传感器管理器]
    B --> C[创建通知渠道]
    C --> D[设置UI界面]
    D --> E[等待用户操作]
```

### 步数监测流程
```mermaid
flowchart TD
    A[用户点击开始监测] --> B{权限检查}
    B -->|已授权| C[启动传感器监听]
    B -->|未授权| D[请求权限]
    D --> E{用户授权}
    E -->|同意| C
    E -->|拒绝| F[显示错误提示]
    C --> G[实时监测步数变化]
    G --> H{步数≥6666?}
    H -->|是| I[发送通知提醒]
    H -->|否| G
```

### 应用生命周期管理
- **onResume**: 恢复步数监测（如果之前正在监测）
- **onPause**: 暂停步数监测（节省电量）
- **onCreate**: 初始化所有组件

## 关键代码结构

### MainActivity.kt 主要类结构

```kotlin
class MainActivity : ComponentActivity() {
    // 状态变量
    private var stepCount by mutableStateOf(0)
    private var isMonitoring by mutableStateOf(false)
    
    // 传感器相关
    private var sensorManager: SensorManager? = null
    private var stepSensor: Sensor? = null
    private var initialStepCount = 0
    
    // 监听器
    private val stepSensorListener = object : SensorEventListener { ... }
    
    // 权限管理
    private val permissionLauncher = registerForActivityResult(...)
    
    // 核心方法
    override fun onCreate(savedInstanceState: Bundle?) { ... }
    private fun checkPermissionAndStart() { ... }
    private fun startStepMonitoring() { ... }
    private fun stopStepMonitoring() { ... }
    private fun showLotteryReminder() { ... }
    private fun createNotificationChannel() { ... }
}

// UI组件
@Composable
fun StepCounterApp(...) { ... }
```

## 数据流设计

### 步数计算逻辑
```
设备累计步数 → 传感器读取 → 计算当日步数 → UI更新 → 条件判断 → 通知触发
```

### 状态管理
- **stepCount**: 当前步数（响应式更新UI）
- **isMonitoring**: 监测状态（控制按钮显示）
- **initialStepCount**: 初始基准值（用于计算当日步数）

## 配置和权限

### AndroidManifest.xml 关键配置
```xml
<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION" />
<uses-feature android:name="android.hardware.sensor.stepcounter" />
```

### 构建配置
- **minSdk**: 24 (Android 7.0)
- **targetSdk**: 36 (Android 14)
- **compileSdk**: 36

## 测试策略

### 单元测试
- `ExampleUnitTest.kt`: 基础单元测试框架
- 测试重点: 步数计算逻辑、权限检查逻辑

### 集成测试
- `ExampleInstrumentedTest.kt`: 设备端集成测试
- 测试重点: 传感器功能、通知发送

## 部署和构建

### 构建命令
```bash
./gradlew assembleDebug    # 生成调试APK
./gradlew assembleRelease  # 生成发布APK
```

### APK输出路径
- 调试版本: `app/build/outputs/apk/debug/app-debug.apk`
- 发布版本: `app/build/outputs/apk/release/app-release.apk`

## 性能优化考虑

### 电量优化
- 应用进入后台时自动停止传感器监测
- 使用`SENSOR_DELAY_NORMAL`平衡精度和性能

### 内存优化
- 及时注销传感器监听器
- 使用Compose的响应式状态管理

## 扩展性设计

### 可扩展功能点
1. **数据持久化**: 添加本地数据库存储历史步数
2. **云端同步**: 集成云服务备份步数数据
3. **目标自定义**: 允许用户自定义步数目标
4. **统计分析**: 添加步数趋势分析和图表展示
5. **社交功能**: 添加步数排行榜和分享功能

### 模块化设计
当前代码结构清晰，易于模块化重构：
- 将传感器逻辑提取为独立Service
- 将UI组件拆分为多个Composable函数
- 添加Repository层管理数据

## 维护指南

### 常见问题排查
1. **权限问题**: 检查`ACTIVITY_RECOGNITION`权限是否授予
2. **传感器问题**: 确认设备支持`TYPE_STEP_COUNTER`传感器
3. **通知问题**: 检查通知渠道是否创建成功

### 日志调试
应用内置详细日志，可通过Logcat过滤"StepCounter"标签进行调试。

---

*文档版本: 1.0  
最后更新: 2025-12-02  
维护者: 项目开发团队*