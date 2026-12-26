# Mofukey

一个基于 [Mochi Compose](https://github.com/QiuNaiIO/mochi-compose) 的 Android 空白项目。
当前已接入主题、导航宿主、越界回弹与四栏根标签：
「主页、圈子、消息、我的」。其中「我的」页包含三个 Mochi 导航入口，
其余页面正文保持为空。

首个版本为 `v0.0.1`。

## 自动版本号

版本号不需要手动修改，由 Git 提交数自动计算：

```text
versionName = 0.0.<git rev-list --count HEAD>
versionCode = <git rev-list --count HEAD>
```

首个提交是 `v0.0.1`，之后每次提交到 `main` 都会自动变为 `v0.0.2`、`v0.0.3`……
没有 Git 历史时回退到 `0.0.1`，因此源码压缩包也能直接构建。

每次向 `main` 推送提交时，[发布工作流](.github/workflows/release.yml)会构建调试 APK，
并以对应版本创建或更新 GitHub Release。

## 环境

- JDK 17
- Android SDK Platform 36
- 项目已包含 Gradle Wrapper；Android Studio 可直接打开

## 运行

```bash
./gradlew :app:assembleDebug
./gradlew :app:installDebug
```

调试 APK 生成在 `app/build/outputs/apk/debug/app-debug.apk`。
命令行构建时，请通过 `ANDROID_HOME`、`ANDROID_SDK_ROOT` 或 `local.properties`
提供本机 Android SDK 路径。

## 代码入口

- `app/src/main/java/com/mofukey/MainActivity.kt`：应用入口与空白首页
- `app/src/main/java/com/mofukey/MofukeyApp.kt`：根标签栏与「我的」页导航
- `app/build.gradle.kts`：Mochi 依赖、Android 配置与自动版本号
- `app/src/main/res/values/themes.xml`：启动阶段主题
- `.github/workflows/release.yml`：自动构建与 GitHub Release

当前依赖 Maven Central 已发布的 Mochi `0.7.0`。开始添加页面时，先阅读
[应用接入规范](https://github.com/QiuNaiIO/mochi-compose/blob/main/docs/zh_CN/guide/application-integration.md)
和[设计规范](https://github.com/QiuNaiIO/mochi-compose/blob/main/docs/zh_CN/guide/design-principles.md)。
