# 雾镜 Mist · 1.0.0

一个独立的 Android Compose 背景模糊示例。把玻璃卡片拖到太阳、山脊或水纹上方，切换「原景」「均匀」「渐变」，观察卡片背后的细节，同时留意前景文字的清晰度。

[下载演示 APK](https://github.com/lwhhz/Android-MD3-Knowledge/releases/download/sample-mist-v1.0.0/Mist-1.0.0-debug.apk) · [独立源码 ZIP](https://github.com/lwhhz/Android-MD3-Knowledge/releases/download/sample-mist-v1.0.0/Mist-1.0.0-source.zip) · [版本说明与校验文件](https://github.com/lwhhz/Android-MD3-Knowledge/releases/tag/sample-mist-v1.0.0)

## 操作与兼容性

切换「落日」「青岚」「星夜」，拖动卡片或轻点画面改变位置。选择「原景」会保留卡片底色并关闭模糊。「重置」恢复默认场景、参数和位置。

| Android 版本 | 可体验的效果 |
|---|---|
| 13 及以上 | 均匀模糊、从上到下渐强的模糊、磨砂颗粒。半径范围为 0–32dp，颗粒在开启模糊且半径大于 0 时可调 |
| 12 / 12L | 均匀模糊与原景对比，渐变不可选，隐藏颗粒调节 |
| 8.0–11 | 实色卡片回退，可切换场景、移动卡片 |

## 代码导读

- [MainActivity.kt](app/src/main/java/com/androidmd3/mist/MainActivity.kt) 中的 `LandscapePanel` 先绘制风景，再给上层卡片应用 `Modifier.backdropBlur`。圆角交给 `BlurredEdgeTreatment(shape)`，随后绘制半透明底色、边框和文字。
- [Landscape.kt](app/src/main/java/com/androidmd3/mist/Landscape.kt) 使用 Compose Canvas 绘制山、湖面和树林，固定随机种子以方便对比。无需网络、相册或额外素材。
- [版本目录](gradle/libs.versions.toml) 使用 `compose-bom-alpha:2026.12.01`，对应 Compose UI `1.14.0-alpha03` 与 Material 3 `1.6.0-alpha03`。预发布依赖只用于这个示例。参考 [Compose UI 发布说明](https://developer.android.com/jetpack/androidx/releases/compose-ui#1.14.0-alpha03)。

## 自行构建

使用 JDK 21、Android SDK Platform 37.2 和项目自带的 Gradle Wrapper。在 Android Studio 中打开包含 `settings.gradle.kts` 的 Mist 目录，或配置好 `ANDROID_HOME` 后在该目录执行以下命令。

```bash
./gradlew :app:assembleDebug
```

Windows 可用 `gradlew.bat :app:assembleDebug`。如果中文路径导致启动脚本无法定位 JAR，可使用以下命令。

```powershell
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug
```

输出为 `app/build/outputs/apk/debug/app-debug.apk`，包名为 `com.androidmd3.mist`。本次发布的是调试签名 APK，已完成构建，未做真机或模拟器运行验证。
