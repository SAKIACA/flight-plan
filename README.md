# FlightFocus (飞行专注) - Android 飞行计时器

一款优雅的飞行主题专注计时 Android 应用（Kotlin + Jetpack Compose + Material 3 + OSMDroid 真实地图）。

## 核心特性
- **真实世界地图与大圆航线**：集成 OSMDroid 暗色航空地图，支持手势缩放与拖动，实时绘制真实球面大圆航线（Great-Circle）与飞机航向。
- **个性化主题配色**：内置 5 套航空主题色（极夜航线、日落余晖、极光翡翠、樱花云端、星际紫罗兰），并支持自定义色相（Hue）滑块调节专属强调色。
- **多场景白噪音**：纯代码实时合成 **客舱引擎**、**雨天细雨**、**高空气流** 三种环境音，支持飞行中一键切换与音量调节。
- **机场与客舱广播语音**：内置「叮咚」客舱提示音 + Android TTS 语音播报（起飞欢迎、平流层巡航、准备降落、安全着陆），增强沉浸式飞行体验。
- **电子登机牌与飞行护照**：动态锯齿登机牌预览、实时飞行遥测 HUD、本地保存航程记录与里程统计。

## 使用 GitHub 自动编译 APK
1. 将本压缩包解压后的所有文件上传到 GitHub 仓库的 `main` 分支（注意包含 `.github/workflows/build-apk.yml`）。
2. 打开仓库页面的 **Actions** 标签页，等待 **Build Android APK** 工作流运行完成。
3. 在运行结果底部的 **Artifacts** 下载 `FlightFocus-debug-apk`，解压即可安装 `app-debug.apk`。
