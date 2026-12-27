# Mofukey

一个基于 [Mochi Compose](https://github.com/QiuNaiIO/mochi-compose) 的跨平台项目。
Android、Windows、macOS 和 Linux 共用同一套 Compose 界面源码，各平台只保留入口和本地能力实现。

## 功能

- **主页**：搜索按钮在标题栏原位展开搜索栏并有展开动效、224dp 大图轮播和左右箭头；动态正文/图片点击进入详情，底部操作仅显示图标和数字。
- **动态详情与转帖**：点击动态进入详情页；转帖弹窗可写评论或直接转帖；分享使用 MochiShareSheet 组件库面板。
- **发布动态**：选择圈子板块、编辑 Markdown、实时预览，发布后出现在主页和对应板块。
- **圈子**：顶部搜索圈子，切走标签时自动关闭并清空；默认 / 最新排序；整张卡牌可点击进入；板块顶部显示信息和关注按钮。
- **消息**：顶部「动态 / 消息」分段；动态只放用户追更，官方公告走主页右上角按钮的独立页面；消息页用联系人入口展示 @我的 / 评论 / 赞，点击进入独立互动页；常驻搜索和聊天列表。
- **私信**：支持长按消息预览与回复 / 复制、回复引用条、加号资源面板、图片 / 视频 / 文件以及语音录制（降级为语音文件选择）。
- **我的**：164dp 封面、左对齐半叠头像、动态 / 关注 / 粉丝和等级卡；「更多」分成会员与装扮、应用等导航分组。
- **主题**：外观模式、壁纸取色、任意主题色、色板风格、对比度、纯黑背景。
- **液态玻璃**：开关、标准 / 厚实 / 毛玻璃、自动明暗适配、染色颜色。
- **图形**：顶栏滚动边缘、图形档位、GLSL 与旧系统完整折射设置。
- **标签栏**：标签顺序上下调整、紧凑布局、标签文字样式、宽屏侧栏、悬浮侧栏、滚动收起、滑动切换和果冻动效；选中图标使用组件库真填充变体。
- **会员**：会员状态和权益移到「更多 → 会员」；商店只保留头像框和称号，会员购买逻辑保留但暂不展示。
- **商店**：用本地演示金币兑换头像框和称号。
- **编辑资料**：头像、背景图、昵称、个人简介、Mofukey ID 与会员名字标志（emoji / 短文字 / 小图像）；头像、背景和名字标志提交后进入审核。
- **设置**：编辑资料入口、当前账号与退出登录；关于入口。
- **账号**：本地注册 / 登录、持久会话；注册和编辑资料时可设置唯一 Mofukey ID；密码只保存 SHA-256 哈希，仓库内提供演示账号 `mofukey / mofukey`。
- **等级**：参考哔哩哔哩的 Lv0–Lv6 经验门槛，显示等级徽标、经验进度和下一级提示。
- **关于**：按原仓库 About 页重做：圆角项目 logo、版本标签、秋奈头像、开发者与 X / Telegram 社交账号、贡献者、项目链接和开源鸣谢。
- **更新**：关于页可切换正式版 / 预览版，持久化自动检查开关；手动检查会弹出当前版本、最新版本与更新内容，并可直接前往 GitHub Release。
- **启动与提示**：启动动画右上角可选跳过；从 Launcher 重新进入时回到主页并清理子页面；Toast 使用主题 `primaryContainer` 配色。
- **状态机与记忆**：启动动画 → 登录 / 注册 → 主界面；主题、资料、审核草稿、登录会话、ID、等级、资源消息、圈子、关注、追更、动态、评论与提醒都通过本机键值存储持久化。

主题设置会实时生效并保存到本机；头像和背景图会压缩后保存到本机应用数据目录。
升级应用不会重置主题、资料或社交记忆。商店金币和商品是本地演示数据；头像和背景图可在编辑资料中更换并审核。
其他用户的等级只显示徽标，经验进度与经验详情只在本人主页展示。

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
补丁号不为 0 的版本会自动标记为预发布，GitHub Latest 保持最近一次补丁号为 0 的正式版。
当前接入的是 Maven Central 已发布的 Mochi `0.7.0` Android / desktop 变体；
iOS 与 Web 需要 Mochi 的源码包装模块，尚未纳入这个发布矩阵。

## 自动版本号

版本号不需要手动修改，由 Git 提交数自动计算：

```text
versionName = <major>.<minor>.<patch>
versionCode = major * 10000 + minor * 100 + patch
```

从第 13 个提交开始使用新规则，基线为 `v0.1.0`。
patch 为 0–9，满 10 进 minor；minor 为 0–99，满 100 进 major。
patch 为 0 的版本是正式版，GitHub 默认展示为 Latest；其余版本是测试 / 补丁版，发布时标记为预发布。
没有 Git 历史时回退到 `v0.1.0`，因此源码压缩包也能直接构建。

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
- `shared/src/commonMain/kotlin/com/mofukey/MofukeySocialScreens.kt`：官方消息、用户主页与会员页
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyComposerScreen.kt`：发布动态
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyChatScreen.kt`：聊天详情
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyUpdate.kt`：版本解析、更新通道选择和 GitHub Release 检查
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
