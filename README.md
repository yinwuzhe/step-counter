# 步数监测器 (Step Counter)

<div align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green.svg" alt="Platform">
  <img src="https://img.shields.io/badge/Language-Kotlin-blue.svg" alt="Language">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-orange.svg" alt="UI">
  <img src="https://img.shields.io/badge/Version-1.0-brightgreen.svg" alt="Version">
</div>

## 📱 项目简介

**步数监测器**是一款基于Android原生传感器的步数监测应用，采用Jetpack Compose构建现代化UI界面。当用户达到6666步目标时，会在通知栏发送抽奖提醒。

### ✨ 核心功能

- 🚶 **实时步数监测**：基于Android传感器API实时监测用户步数
- 🎯 **目标提醒**：达到6666步时自动发送通知栏提醒
- 🎨 **现代化UI**：采用Jetpack Compose + Material Design 3
- 📊 **状态显示**：实时显示当前步数和监测状态
- 🔔 **通知系统**：高优先级通知，确保用户不错过提醒

## 🎨 界面预览

- **渐变背景**：紫蓝色到粉紫色的优雅渐变
- **卡片式设计**：清晰的信息层次和视觉效果
- **响应式交互**：流畅的用户体验

## 🛠️ 技术栈

- **开发语言**：Kotlin
- **UI框架**：Jetpack Compose
- **最低SDK**：Android 8.0 (API 26)
- **目标SDK**：Android 14 (API 34)
- **传感器**：TYPE_STEP_COUNTER
- **权限管理**：Activity Recognition + Post Notifications

## 📦 项目结构

```
MyApplication/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/myapplication/
│   │   │   │   └── MainActivity.kt          # 主Activity
│   │   │   ├── res/
│   │   │   │   ├── drawable/                # 图标资源
│   │   │   │   ├── values/                  # 配置文件
│   │   │   │   └── mipmap/                  # 应用图标
│   │   │   └── AndroidManifest.xml          # 应用配置
│   │   └── build.gradle                     # 应用构建配置
├── docs/
│   ├── architecture.md                      # 架构文档
│   └── app_branding.md                      # 品牌标识文档
└── README.md                                # 项目说明
```

## 🚀 快速开始

### 环境要求

- Android Studio Hedgehog | 2023.1.1 或更高版本
- JDK 17 或更高版本
- Android SDK 34
- Gradle 8.2

### 构建步骤

1. **克隆项目**
   ```bash
   git clone https://github.com/YOUR_USERNAME/step-counter.git
   cd step-counter
   ```

2. **打开项目**
   - 使用Android Studio打开项目
   - 等待Gradle同步完成

3. **构建APK**
   ```bash
   # Debug版本
   ./gradlew assembleDebug
   
   # Release版本
   ./gradlew assembleRelease
   ```

4. **安装到设备**
   ```bash
   # 通过ADB安装
   adb install ./app/build/outputs/apk/debug/步数监测器_v1.0_debug.apk
   ```

## 📱 使用说明

1. **首次启动**：应用会请求活动识别和通知权限
2. **开始监测**：点击"开始监测步数"按钮
3. **查看步数**：实时显示当前步数
4. **接收提醒**：达到6666步时会收到通知栏提醒

## 🔐 权限说明

- `ACTIVITY_RECOGNITION`：用于访问步数传感器数据
- `POST_NOTIFICATIONS`：用于发送通知栏提醒（Android 13+）

## 📖 文档

- [架构文档](./docs/architecture.md) - 详细的项目架构说明
- [品牌标识文档](./docs/app_branding.md) - 应用名称和图标配置

## 🔧 开发指南

### 修改应用名称

编辑 `app/src/main/res/values/strings.xml`:
```xml
<string name="app_name">步数监测器</string>
```

### 修改目标步数

在 `MainActivity.kt` 中修改：
```kotlin
private val targetSteps = 6666  // 修改为你想要的目标步数
```

### 自定义UI主题

在 `MainActivity.kt` 的 `StepCounterApp` 函数中修改渐变色：
```kotlin
brush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF667eea),  // 起始色
        Color(0xFF764ba2),  // 中间色
        Color(0xFFf093fb)   // 结束色
    )
)
```

## 🐛 调试日志

应用包含详细的日志输出，使用以下命令查看：

```bash
# 查看所有日志
adb logcat | grep StepCounter

# 只查看错误日志
adb logcat | grep -E "StepCounter.*E/"
```

## 📝 版本历史

### v1.0 (2025-12-03)
- ✅ 实现基础步数监测功能
- ✅ 添加通知栏提醒
- ✅ 优化UI界面设计
- ✅ 添加详细日志输出
- ✅ 完善权限管理

## 🤝 贡献指南

欢迎提交Issue和Pull Request！

1. Fork本项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启Pull Request

## 📄 开源协议

本项目采用 MIT 协议 - 详见 [LICENSE](LICENSE) 文件

## 👨‍💻 作者

- **Willie Yin** - *Initial work*

## 🙏 致谢

- Android官方文档
- Jetpack Compose社区
- Material Design 3

## 📮 联系方式

如有问题或建议，欢迎通过以下方式联系：

- 提交Issue：[GitHub Issues](https://github.com/YOUR_USERNAME/step-counter/issues)
- 邮箱：your.email@example.com

---

<div align="center">
  Made with ❤️ by Willie Yin
</div>
