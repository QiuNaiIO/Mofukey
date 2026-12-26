# Mofukey

一个基于 [Mochi Compose](https://github.com/QiuNaiIO/mochi-compose) 的跨平台项目。
Android、Windows、macOS 和 Linux 共用同一套 Compose 界面源码，各平台只保留入口和本地能力实现。

## 功能

- **主页**：顶栏按钮组搜索与展开动效、148dp 轮播图、图片 / 视频帖子流和互动栏。
- **圈子**：热门板块列表，支持加入和退出。
- **消息**：顶部扁平分段滑块切换「官方消息 / 聊天」，列表显示会员、名字标志和头像框。
- **我的**：164dp 封面、96dp 半叠头像、个人资料摘要与「主题、商店、设置、关于」导航。
- **主题**：外观模式、壁纸取色、任意主题色、色板风格、对比度、纯黑背景。
- **液态玻璃**：开关、标准 / 厚实 / 毛玻璃、自动明暗适配、染色颜色。
- **图形**：顶栏滚动边缘、图形档位、GLSL 与旧系统完整折射设置。
- **标签栏**：标签文字样式、宽屏侧栏、悬浮侧栏、滚动收起、滑动切换和果冻动效。
- **商店**：用本地演示金币兑换头像框、称号、会员和名字后缀标志。
- **设置**：自定义头像与背景图、编辑昵称与个人简介。
- **关于**：项目介绍、仓库地址与人员名单。

主题设置会实时生效并保存到本机；头像和背景图会压缩后保存到本机应用数据目录。
商店金币、会员和商品是本地演示数据。

## 平台

| 平台 | 入口 | 构建 |
|---|---|---|
| Android | `app` + `shared` | `./gradlew :app:assembleDebug` |
| Windows / macOS / Linux | `desktopApp` + `shared` | `./gradlew -PdesktopOnly=true :desktopApp:createDistributable` |

每次向 `main` 推送提交时，[发布工作流](.github/workflows/release.yml)会构建：

- Android 调试 APK；
- Linux 桌面 `tar.gz`；
- Windows 桌面 `zip`；
- macOS 桌面 `zip`（由独立的 `macos.yml` 构建并补传到同一个 Release；受 GitHub macOS 运行器排队影响，可能晚于主 Release）。

Android、Linux、Windows 产物会阻塞式等待并附加到对应的 GitHub Release；
macOS 产物由独立工作流补传，不阻塞主发布。
当前接入的是 Maven Central 已发布的 Mochi `0.7.0` Android / desktop 变体；
iOS 与 Web 需要 Mochi 的源码包装模块，尚未纳入这个发布矩阵。

## 自动版本号

版本号不需要手动修改，由 Git 提交数自动计算：

```text
versionName = 0.0.<git rev-list --count HEAD>
versionCode = <git rev-list --count HEAD>
```

首个提交是 `v0.0.1`，之后每次提交到 `main` 都会自动变为 `v0.0.2`、`v0.0.3`……
没有 Git 历史时回退到 `0.0.1`，因此源码压缩包也能直接构建。

## 环境

- Android：JDK 17、Android SDK Platform 36
- 桌面：JDK 21
- 项目已包含 Gradle Wrapper；Android Studio 可直接打开 Android 入口

## 运行

```bash
# Android
./gradlew :app:assembleDebug
./gradlew :app:installDebug

# 桌面（当前系统可运行的镜像）
JAVA_HOME=/path/to/jdk-21 ./gradlew -PdesktopOnly=true :desktopApp:createDistributable

# 桌面本地运行
JAVA_HOME=/path/to/jdk-21 ./gradlew -PdesktopOnly=true :desktopApp:run
```

调试 APK 生成在 `app/build/outputs/apk/debug/app-debug.apk`。
桌面可运行目录生成在 `desktopApp/build/compose/binaries/main/app/`。

命令行构建 Android 时，请通过 `ANDROID_HOME`、`ANDROID_SDK_ROOT` 或 `local.properties`
提供本机 Android SDK 路径。

## 代码入口

- `shared/src/commonMain/kotlin/com/mofukey/MofukeyApp.kt`：主题接入、根导航与标签栏
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyScreens.kt`：我的、主题、设置与关于页面
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyShopScreens.kt`：商店与个人资料编辑
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyFeedScreens.kt`：主页、圈子与消息
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyComponents.kt`：头像框、称号、会员和名字标志
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyStores.kt`：主题与资料状态
- `shared/src/commonMain/kotlin/com/mofukey/Platform.kt`：跨平台存储、图片和选择器接口
- `app/src/main/java/com/mofukey/MainActivity.kt`：Android 入口
- `app/src/main/java/com/mofukey/AndroidPlatform.kt`：Android 存储、图片选择与解码
- `desktopApp/src/main/kotlin/com/mofukey/DesktopMain.kt`：桌面入口
- `desktopApp/src/main/kotlin/com/mofukey/DesktopPlatform.kt`：桌面存储、图片选择与解码
- `desktopApp/build.gradle.kts`：桌面打包配置
- `.github/workflows/release.yml`：多平台自动构建与 GitHub Release

开始添加页面时，先阅读
[应用接入规范](https://github.com/QiuNaiIO/mochi-compose/blob/main/docs/zh_CN/guide/application-integration.md)
和[设计规范](https://github.com/QiuNaiIO/mochi-compose/blob/main/docs/zh_CN/guide/design-principles.md)。
