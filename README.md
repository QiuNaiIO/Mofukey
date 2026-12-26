# Mofukey

一个基于 [Mochi Compose](https://github.com/QiuNaiIO/mochi-compose) 的跨平台项目。
Android、Windows、macOS 和 Linux 共用同一套 Compose 界面源码，各平台只保留入口和本地能力实现。

## 功能

- **主页**：标题栏内展开搜索、176dp 轮播图、Markdown 图片 / 视频动态流、关注 / 追更和圆形发布加号按钮。
- **发布动态**：选择圈子板块、编辑 Markdown、实时预览，发布后出现在主页和对应板块。
- **圈子**：单列图文板块卡牌，支持加入、进入板块动态流和板块内发布。
- **消息**：顶部「动态 / 消息」分段；动态页显示追更提醒，消息页固定展示 @我的 / 评论 / 赞、常驻搜索和聊天列表。
- **我的**：164dp 封面、96dp 左对齐半叠头像、动态 / 关注 / 粉丝统计卡，以及「主题、商店、设置、关于」导航。
- **主题**：外观模式、壁纸取色、任意主题色、色板风格、对比度、纯黑背景。
- **液态玻璃**：开关、标准 / 厚实 / 毛玻璃、自动明暗适配、染色颜色。
- **图形**：顶栏滚动边缘、图形档位、GLSL 与旧系统完整折射设置。
- **标签栏**：标签文字样式、宽屏侧栏、悬浮侧栏、滚动收起、滑动切换和果冻动效。
- **商店**：用本地演示金币兑换头像框、称号和会员；名字标志仅限会员。
- **编辑资料**：头像、背景图、昵称、个人简介与会员名字标志（emoji / 短文字 / 小图像）；头像、背景和名字标志提交后进入审核。
- **设置**：编辑资料入口、当前账号与退出登录；关于入口。
- **账号**：本地注册 / 登录、持久会话；密码只保存 SHA-256 哈希，仓库内提供演示账号 `mofukey / mofukey`。
- **关于**：项目介绍与可用陀螺仪倾斜的大号团队卡片。
- **状态机与记忆**：启动动画 → 登录 / 注册 → 主界面；主题、资料、审核草稿、登录会话、圈子加入、关注、追更、动态、评论与提醒都通过本机键值存储持久化。

主题设置会实时生效并保存到本机；头像和背景图会压缩后保存到本机应用数据目录。
升级应用不会重置主题、资料或社交记忆。商店金币、会员和商品是本地演示数据。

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
Release 正文会自动从 `CHANGELOG.md` 提取当前版本小节，生成中文更新公告。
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
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyState.kt`：全局状态机、认证、社交和本机记忆
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyEntryScreens.kt`：启动动画与登录 / 注册页
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyScreens.kt`：我的、主题、设置与关于页面
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyShopScreens.kt`：商店与个人资料编辑
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyFeedScreens.kt`：主页、圈子与消息
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyComposerScreen.kt`：发布动态
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyChatScreen.kt`：聊天详情
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyMarkdown.kt`：共享 Markdown 渲染
- `shared/src/commonMain/kotlin/com/mofukey/MofukeySocialModels.kt`：用户、动态、板块与示例数据
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyProfileModels.kt`：资料、认证与社交持久化模型
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyComponents.kt`：头像框、称号、会员和名字标志
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyStores.kt`：主题与资料状态
- `shared/src/commonMain/kotlin/com/mofukey/Platform.kt`：跨平台存储、图片和选择器接口
- `app/src/main/java/com/mofukey/MainActivity.kt`：Android 入口
- `app/src/main/java/com/mofukey/AndroidPlatform.kt`：Android 存储、图片选择与解码、SHA-256 和陀螺仪
- `desktopApp/src/main/kotlin/com/mofukey/DesktopMain.kt`：桌面入口
- `desktopApp/src/main/kotlin/com/mofukey/DesktopPlatform.kt`：桌面存储、图片选择与解码、SHA-256 和模拟倾斜
- `desktopApp/build.gradle.kts`：桌面打包配置
- `.github/workflows/release.yml`：多平台自动构建与 GitHub Release

开始添加页面时，先阅读
[应用接入规范](https://github.com/QiuNaiIO/mochi-compose/blob/main/docs/zh_CN/guide/application-integration.md)
和[设计规范](https://github.com/QiuNaiIO/mochi-compose/blob/main/docs/zh_CN/guide/design-principles.md)。
