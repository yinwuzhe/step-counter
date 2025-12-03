# 应用品牌标识配置

## 📱 应用名称

### 显示名称
- **应用名称**: 步数监测器
- **配置文件**: `app/src/main/res/values/strings.xml`
- **配置项**: `app_name`

### APK文件名
- **命名规则**: `步数监测器_v{版本号}_{构建类型}.apk`
- **示例**: `步数监测器_v1.0_debug.apk`
- **配置文件**: `app/build.gradle`

```gradle
android.applicationVariants.all { variant ->
    variant.outputs.all {
        outputFileName = "步数监测器_v${variant.versionName}_${variant.buildType.name}.apk"
    }
}
```

## 🎨 应用图标

### 图标设计
- **主题**: 步数监测 / 脚印
- **配色**: 紫蓝色渐变（与应用UI一致）
  - 起始色: `#667eea` (紫蓝色)
  - 中间色: `#764ba2` (深紫色)
  - 结束色: `#f093fb` (粉紫色)

### 图标元素
1. **背景**: 渐变色背景（紫蓝到粉紫）
2. **前景**: 
   - 两个白色脚印图案（象征步行）
   - 金色"6666"数字（目标步数）

### 图标文件
- **背景**: `app/src/main/res/drawable/ic_launcher_background.xml`
- **前景**: `app/src/main/res/drawable/ic_launcher_foreground.xml`
- **配置**: `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`

## 🔧 修改方法

### 修改应用名称
编辑 `app/src/main/res/values/strings.xml`:
```xml
<resources>
    <string name="app_name">步数监测器</string>
</resources>
```

### 修改APK文件名
编辑 `app/build.gradle`，在 `android` 块中添加:
```gradle
android.applicationVariants.all { variant ->
    variant.outputs.all {
        outputFileName = "自定义名称_v${variant.versionName}_${variant.buildType.name}.apk"
    }
}
```

### 修改图标
1. 编辑背景: `drawable/ic_launcher_background.xml`
2. 编辑前景: `drawable/ic_launcher_foreground.xml`
3. 重新构建: `./gradlew clean assembleDebug`

## 📦 构建输出

### Debug版本
- **文件名**: `步数监测器_v1.0_debug.apk`
- **路径**: `app/build/outputs/apk/debug/`
- **大小**: ~9.0MB

### Release版本
- **文件名**: `步数监测器_v1.0_release.apk`
- **路径**: `app/build/outputs/apk/release/`
- **构建命令**: `./gradlew assembleRelease`

## 🎯 版本管理

当前版本配置（`app/build.gradle`）:
```gradle
defaultConfig {
    versionCode 1
    versionName "1.0"
}
```

修改版本号后，APK文件名会自动更新。

## 📝 注意事项

1. **图标尺寸**: Android会自动适配不同分辨率（mdpi, hdpi, xhdpi, xxhdpi, xxxhdpi）
2. **图标格式**: 使用Vector Drawable（XML格式），支持任意缩放
3. **文件名编码**: 确保终端支持UTF-8编码以正确显示中文文件名
4. **构建缓存**: 修改图标后建议使用 `clean` 清理缓存再构建

## 🚀 快速构建

```bash
# 清理并构建Debug版本
./gradlew clean assembleDebug

# 清理并构建Release版本
./gradlew clean assembleRelease

# 查看生成的APK
ls -lh ./app/build/outputs/apk/debug/
```
