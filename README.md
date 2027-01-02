# Mofukey

一个基于 [Mochi Compose](https://github.com/QiuNaiIO/mochi-compose) 的跨平台项目。
Android、Windows、macOS 和 Linux 共用同一套 Compose 界面源码，各平台只保留入口和本地能力实现。

## 功能

- **主页**：搜索按钮打开独立搜索页，顶部为搜索框，下面是热点搜索、推荐圈子和推荐用户，可搜索动态、用户和圈子；224dp 大图轮播和左右箭头；动态正文/图片点击进入详情，底部操作仅显示图标和数字；标签栏滚动收起时发布按钮隐藏，标签栏重新展开后再显示。
- **动态详情与转帖**：点击动态进入详情页；顶部使用作者头像和名字；帖子下方显示圈子信息卡、热度 / 讨论、IP 属地和回复筛选；回复和转帖使用 MochiComposerBar，支持图片 / GIF、视频、语音、文件 / Markdown 和表情；附件可持久化并在评论或转帖卡片中显示；分享页支持复制内容、复制链接、私信联系人、转帖和系统分享。
- **媒体展示**：图片、视频、GIF 共用同一媒体列表；单媒体按比例并限制最大高度；多媒体为最多 3 列 9 格，超过 9 个时第 9 格保留缩略图并显示 `+N`；点击任意媒体进入全屏查看器，定位到原始索引，支持左右切换、图片双击放大、双指缩放；Android 端视频使用原生播放控件与进度控制。
- **富文本与内置浏览器**：正文和更新日志使用 MochiMarkdown 渲染；内置浏览器通过 `MochiBrowserSheet` 和 `ProvideMochiBrowserUriHandler` 接管外部链接，关于页和管理后台链接都会在应用内打开。
- **发布动态**：选择圈子板块、编辑 Markdown、实时预览；有内容时退出会提供保存草稿 / 不保存 / 继续编辑；发布后出现在主页和对应板块。
- **圈子**：顶部搜索圈子，切走标签时自动关闭并清空；进入圈子详情后，在圈子信息卡下方显示默认 / 最新排序；整张卡牌可点击进入；板块顶部显示信息和关注按钮。
- **消息**：顶部「动态 / 消息」分段；动态卡片点击跳转到对应动态；@我的 / 评论 / 赞进入互动列表，每条跳转到对应动态并显示来源提示；会话卡片支持左右滑标为已读 / 未读、置顶和免打扰，并有全部标为已读入口。
- **私信**：改用 Mochi 0.8.8 的「消息输入栏 / 聊天气泡」布局：标准 `MochiMessageRow`、`MochiMessageBubble`、引用块、发送者、末条已读状态和 `MochiComposerBar`；长按气泡使用组件库 `MochiContextMenu` 预览、表情回应条和操作菜单；支持回复 / 复制、图片 / 视频 / 文件与 Android 应用内录音；向左滑进入聊天信息，可设置置顶、免打扰、查看消息与媒体，点击联系人进入用户主页。
- **用户主页与社交**：关注后显示「已关注」，再次点击可选择设置备注、订阅 / 取消订阅或取消关注；右上角三点菜单提供分享、查看资料、黑名单 / 移出黑名单和举报；独立资料页显示等级、个人签名、注册时间和用户 UID。
- **我的**：164dp 封面、左对齐半叠头像、可分别进入详情页的动态 / 关注 / 粉丝卡片和等级卡；「更多」直接展示账号 UID 与身份。
- **主题**：使用 QiuNaiIO/mochi-compose 0.8.8 的四套完整主题 Mochi、Material 3、iOS、Nothing；保留明暗模式、深色纯黑、带色表面、列表样式、Material 3 控件、衬线标题、液态玻璃、顶栏滚动边缘、图形档位、GLSL 与旧系统完整折射设置。自定义主题色和配色算法保持关闭。
- **液态玻璃**：可在主题页选择启用 / 关闭、标准 / 厚实 / 毛玻璃、自动适配明暗、染色和融合间距，并使用组件库默认材质。
- **标签栏**：标签顺序上下调整、紧凑布局、标签文字样式、宽屏侧栏、悬浮侧栏、滚动收起、滑动切换和果冻动效；选中图标使用组件库真填充变体。
- **会员**：会员状态、权益和月度 / 年度档位在「更多 → 会员」；选择档位后可选择微信支付、支付宝或银行卡，由后台创建订单并查询到账；后台未配置时可显式使用本地演示开通。
- **商店**：头像框和称号改为带预览的展示框卡片，窄屏两列、宽屏三列；购买 / 佩戴状态显示在卡片上。
- **编辑资料**：头像、背景图、显示名称（昵称，最多 50 字符）与个人简介；头像和背景提交后进入审核；只读展示 @用户名。
- **设置**：编辑资料入口、当前 @用户名、顺序数字 UID、登录邮箱绑定 / 解绑、修改用户名、退出登录与关于入口；管理员额外显示账号管理和后台入口。
- **账号**：本地注册 / 登录与持久会话；支持用户名或邮箱登录；公开 @用户名独立于历史登录名，5–15 位，仅允许英文字母、数字和下划线，显示保留大小写、唯一性不区分大小写；普通账号不能使用 admin、平台保留名和单独 `x`，管理员可在修改用户名时使用保留名；显示名称最多 50 字符，可重复；密码只保存 SHA-256 哈希；仓库内提供演示账号 `mofukey / mofukey`。
- **UID 与管理员**：数字 UID 按账号顺序从 `00001` 起递增；当前登录账号在迁移时拥有 `00001` 和管理员身份；管理员页面可查看所有账号、停用 / 启用账号、设置或取消管理员；停用账号保留用户名和 UID，且无法登录。
- **会员标识**：为会员自动显示官方认证图标，不再提供自定义名字文字 / 小图像。
- **等级**：参考哔哩哔哩的 Lv0–Lv6 经验门槛，显示等级徽标、经验进度和下一级提示。
- **关于**：圆角项目 logo、版本标签、秋奈头像、开发者与 X / Telegram 账号；项目链接指向 `QiuNaiIO/mochi-compose`；鸣谢区沿用官方示例 About 的软麻薯、抛掷、碰撞、竹签串团子和手柄倾斜物理，真实贡献者包含秋奈（@QiuNaiIO）、@top-xiaoshi、feice11、aliencodingjava、MovTery、xenith198 和 yushu789。

完整名单与链接见 [CONTRIBUTORS.md](CONTRIBUTORS.md)。
- **举报**：帖子与用户举报都必须填写举报内容；本机保留举报记录，同时将目标、原因和内容提交到 `circle.mofukey.top` 的后台接口。
- **更新**：关于页可切换正式版 / 预览版，持久化自动检查开关；当前已是最新版本时只显示「已是最新版本」与关闭，不再出现发布页按钮；更新内容支持配图预览。
- **启动与提示**：启动动画右上角可选跳过；从 Launcher 重新进入时回到主页并清理子页面；Toast 使用随主题变化的 surface 配色。
- **状态机与记忆**：启动动画 → 登录 / 注册 → 主界面；主题、资料、审核草稿、登录会话、用户名、顺序数字 UID、管理员权限、账号停用状态、等级、资源消息、圈子、关注、追更、备注、举报记录、互动、收藏、动态草稿、评论与提醒都通过本机键值存储持久化。

主题设置会实时生效并保存到本机；头像和背景图会压缩后保存到本机应用数据目录。
升级应用不会重置主题、资料或社交记忆。商店金币和商品是本地演示数据；头像和背景图可在编辑资料中更换并审核。
其他用户的等级只显示徽标，经验进度与经验详情只在本人主页展示；访问他人主页可以查看单独的资料页。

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
每个版本的公告图必须使用独立的横向插画 `docs/releases/vX.Y.Z.png`，Release 工作流会校验图片存在且当前小节引用了它；旧版本的公告图不会随新版本覆盖。
可以用 `python3 tools/render_release_banner.py --version 0.2.0 --library-version 0.8.8 --subtitle "主题 · 私信 · 支付" --output docs/releases/v0.2.0.png` 重新生成对应版本的插画。
补丁号不为 0 的版本会自动标记为预发布，GitHub Latest 保持最近一次补丁号为 0 的正式版。
当前接入的是 Maven Central 已发布的 Mochi Compose / Icons / Markdown / M3 / iOS / Nothing `0.8.8` Android / desktop 变体；
iOS 与 Web 需要 Mochi 的源码包装模块，尚未纳入这个发布矩阵。

媒体查看器当前在 Android 使用 `VideoView` 播放本地 MP4；桌面端只显示视频封面占位。GIF 使用静态封面，HDR 目前是标签展示。`MediaItem` 已保留 `videoUrl`、`durationMs`、`hdr` 等字段，供后续接入 Media3、AVPlayer、libVLC/libmpv 和 HTML5 Video。

示例短视频来自 Blender Foundation 的 Big Buck Bunny（CC BY 3.0），通过 test-videos.co.uk 的 10 秒测试片段打包为本地 `post_video.mp4`。

应用 ID 已改为 `circle.mofukey.top`，分享链接使用 `https://circle.mofukey.top/post/{id}` 和 `/u/{handle}`。旧版 `com.mofukey` 安装与新版属于不同应用标识，安装新版前需要先卸载旧版。

## 后台服务

`server/` 目录包含 `circle.mofukey.top` 的零依赖 Node.js 后台和管理面板：

- 统计接口与 Chart.js 图表：用户、帖子、举报与轮播数据；
- 用户角色 / 停用管理，帖子精选 / 隐藏 / 删除，举报审核；
- 首页轮播图的新增、排序、启用和编辑；
- 公开举报接口 `POST /api/reports`，App 举报弹窗会把举报内容提交到这里；
- 支付订单接口：微信支付 APIv3 Native、支付宝当面付 precreate、Stripe Checkout 银行卡；默认 `PAYMENT_MODE=demo`，配置商户参数并切换为 `live` 后走真实下单与查单；
- Dockerfile、Compose 配置和 Nginx 反向代理示例。

本地启动与服务器部署步骤见 [server/README.md](server/README.md)。实际服务器部署尚未执行：当前环境没有可用的 SSH 登录凭据，域名当前解析到 `198.18.3.164`，443 没有有效响应。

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
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyMedia.kt`：媒体模型、单图比例、九宫格和 +N 布局引擎
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyMediaUi.kt`：帖子媒体网格、视频封面、GIF/HDR 标记和 +N 遮罩
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyMediaViewer.kt`：统一全屏媒体查看器
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyMarkdown.kt`：共享 Markdown 渲染
- `shared/src/commonMain/kotlin/com/mofukey/MofukeySocialModels.kt`：用户、动态、板块与示例数据
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyProfileModels.kt`：资料、认证与社交持久化模型
- `shared/src/commonMain/kotlin/com/mofukey/MofukeyComponents.kt`：头像框、称号、会员和官方标识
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
