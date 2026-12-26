# Mofukey

一个基于 [Mochi Compose](https://github.com/QiuNaiIO/mochi-compose) 的 Android 项目。
当前已接入主题、导航宿主、越界回弹与四栏根标签：
「主页、圈子、消息、我的」。

- **主页**：顶栏按钮组搜索与展开动效、轮播图、图片 / 视频帖子流和互动栏。
- **圈子**：热门板块列表，支持加入和退出。
- **消息**：顶部分段滑块切换「官方消息 / 聊天」，列表显示会员、名字标志和头像框。
- **我的**：164dp 封面、96dp 半叠头像、个人资料摘要与「主题、商店、设置、关于」导航。

「我的」页包含封面卡片、半叠封面下沿的圆形头像，以及「主题、商店、设置、关于」导航：

- **主题**：外观模式、壁纸取色、任意主题色、色板风格、对比度、纯黑背景。
- **液态玻璃**：开关、标准 / 厚实 / 毛玻璃、自动明暗适配、染色颜色。
- **图形**：顶栏滚动边缘、图形档位、GLSL 与旧系统完整折射设置。
- **标签栏**：标签文字样式、宽屏侧栏、悬浮侧栏、滚动收起、滑动切换和果冻动效。
- **商店**：用本地演示金币兑换头像框、称号、会员和名字后缀标志。
- **设置**：通过系统照片选择器自定义头像与背景图，编辑昵称与个人简介。
- **关于**：项目介绍、仓库地址与人员名单。

主题设置会实时生效并保存到本机；头像和背景图会压缩后保存在应用私有目录，
不需要额外存储权限。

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

- `app/src/main/java/com/mofukey/MainActivity.kt`：应用入口
- `app/src/main/java/com/mofukey/MofukeyApp.kt`：主题接入、根导航与标签栏
- `app/src/main/java/com/mofukey/MofukeyScreens.kt`：我的、主题、设置与关于页面
- `app/src/main/java/com/mofukey/MofukeyShopScreens.kt`：商店与个人资料编辑
- `app/src/main/java/com/mofukey/MofukeyFeedScreens.kt`：主页、圈子与消息
- `app/src/main/java/com/mofukey/MofukeyComponents.kt`：头像框、称号、会员和名字标志
- `app/src/main/java/com/mofukey/MofukeyProfileModels.kt`：个人资料与商店数据模型
- `app/src/main/java/com/mofukey/MofukeyStores.kt`：主题设置与头像背景状态存储
- `app/src/main/java/com/mofukey/ProfileImages.kt`：图片选择后的压缩与读取
- `app/build.gradle.kts`：Mochi 依赖、Android 配置与自动版本号
- `app/src/main/res/values/themes.xml`：启动阶段主题
- `.github/workflows/release.yml`：自动构建与 GitHub Release

当前依赖 Maven Central 已发布的 Mochi `0.7.0`。开始添加页面时，先阅读
[应用接入规范](https://github.com/QiuNaiIO/mochi-compose/blob/main/docs/zh_CN/guide/application-integration.md)
和[设计规范](https://github.com/QiuNaiIO/mochi-compose/blob/main/docs/zh_CN/guide/design-principles.md)。
