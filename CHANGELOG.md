# 更新记录

## v0.0.9 - 2026-12-27

加入全局状态机、本机账号与资料审核，补齐动态发布、Markdown、圈子、消息和会员名字标志，并让 GitHub Release 自动附带更新公告。

### Added

- 新增 3 秒启动动画，以及本地注册 / 登录页；密码只保存带账号前缀的 SHA-256 哈希，登录会话持久化，提供演示账号 `mofukey / mofukey`。
- 新增 `MofukeyAppState` 全局状态机与 `KeyValueStore` 记忆：主题、资料、审核草稿、认证、圈子加入、关注、追更、动态、评论、提醒和序号都会在本机持久化，升级不会重置。
- 新增 Markdown 动态渲染（标题、粗体、斜体、删除线、行内代码、代码块、列表、引用、链接、分割线和硬换行）及发布页实时预览。
- 新增发布动态页：可选择圈子板块、编辑 Markdown、发布到主页与对应板块。
- 圈子改为单列图文卡牌，支持加入 / 退出和进入板块动态流，并可在板块内发布动态。
- 消息页改为顶部「动态 / 消息」分段：动态显示追更提醒，消息页固定显示 @我的 / 评论 / 赞、常驻聊天搜索和聊天列表，并新增本地聊天详情。
- 新增会员专属名字标志：在「设置 → 编辑资料」中填写 emoji / 短文字或选择小图像；头像、背景和名字标志提交后进入审核，约 3.5 秒后自动通过并生效。
- 「我的」页新增动态 / 关注 / 粉丝统计卡，头像改为左对齐半叠封面；关于页新增可用陀螺仪控制倾斜的大号团队卡片。
- GitHub Release 正文自动从 `CHANGELOG.md` 提取当前版本小节生成更新公告。

### Changed

- 主页搜索改为只在标题栏那一行展开，不隐藏轮播图；轮播图高度提升到 176dp，动态间距缩小到 14dp。
- 主页新增圆形加号悬浮按钮，位于标签栏上方并跟随标签栏收起而下降；通知按钮改为跳到「消息」页。
- 设置页移除「组件外观」和头像 / 背景区；头像、背景、昵称、简介与会员名字标志统一移到「编辑资料」。
- 关注按钮旁新增追更按钮，关注后可切换；追更内容会进入消息页的动态提醒。
- 评论改为可发表的本地评论；分享按钮复制动态内容；动态作者与聊天列表显示名字标志 / 会员徽标。
- 全局用户可见「帖子」文案改为「动态」，发布入口改为「发布动态」。
- 商店移除名字标志购买区；会员可解锁名字标志，非会员在编辑资料页显示会员引导。
- 编辑资料、我的页和商店使用新的成员名字标志预览，旧 `NameMark` 仅保留给示例用户。

### Tests

- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew -PdesktopOnly=true :desktopApp:compileKotlin`：桌面编译成功。
- `./gradlew -PdesktopOnly=true :desktopApp:createDistributable`：Linux 可运行目录生成成功。
- Xvfb + 软件渲染启动桌面版，截图验证启动页、登录页、主页搜索、我的、消息与评论弹窗。
- 模拟 `TAG=v0.0.8` 运行发布公告提取脚本，成功从 CHANGELOG 生成公告正文。

## v0.0.8 - 2026-12-26

把 macOS 构建从主发布工作流中拆分，避免 macOS 运行器排队阻塞 Android、Linux 和 Windows 发布。

### Changed

- `release.yml` 只依赖 Android、Linux、Windows 构建，继续自动发布主 Release。
- 新增独立的 `macos.yml`：macOS 构建完成后等待主 Release 出现，再将 `Mofukey-...-macos.zip` 补传到同一个 Release。
- macOS 构建使用 `macos-15-intel`，并设置为可选任务，不阻塞主发布。

## v0.0.7 - 2026-12-26

修复 macOS 自动构建矩阵。

### Fixed

- macOS 桌面任务改用 `macos-15-intel`，避开 GitHub arm64 macOS 运行器的长时间排队。
- Android、Linux、Windows、macOS 与最终 Release 任务继续由同一矩阵发布。

## v0.0.6 - 2026-12-26

加入桌面端与多平台自动发布。

### Added

- 把全部界面源码抽到 `shared/src/commonMain/kotlin`，Android 与桌面端共用同一套 Compose 页面。
- 新增 `desktopApp` 模块，使用 Compose Desktop 和 Mochi desktop 变体构建 Windows / macOS / Linux 桌面应用。
- 新增桌面端本地存储（`java.util.Properties`）、图片解码（Skia）和文件选择器。
- 新增 `desktopOnly` Gradle 开关，桌面构建不需要 Android SDK。
- 发布工作流拆成版本、Android、桌面和 Release 四个 Job；桌面使用 Ubuntu / Windows / macOS 矩阵。
- GitHub Release 同时附加 Android APK 与 Linux `tar.gz`、Windows `zip`、macOS `zip` 桌面产物。

### Changed

- Android 端改用平台接口注入存储、图片解码和照片选择器，界面代码不再直接引用 Android API 或资源 ID。
- Android 与桌面共用示例图片资源键，Android 通过 drawable 映射，桌面通过 classpath 资源加载。

### Tests

- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew :desktopApp:compileKotlin`：桌面编译成功。
- 使用 JDK 21 执行 `:desktopApp:createDistributable`：Linux 可运行目录生成成功。
- 在 Xvfb + 软件渲染环境启动桌面版，并截图验证主页、我的和商店页面。

## v0.0.5 - 2026-12-26

补齐主页、圈子、消息和「我的」页的内容与装扮系统。

### Added

- 主页顶栏右侧新增 Mochi 按钮组搜索与通知按钮，搜索栏使用 `MochiRoomVisibility` 做垂直展开动效。
- 主页新增 148dp 高的 `MochiCarousel` 轮播图和帖子流，包含图片帖、视频封面、点赞、评论、转发入口。
- 帖子、聊天和「我的」页显示头像框、称号、会员徽标、名字后缀 emoji 或小图标。
- 圈子页新增热门板块列表，支持加入 / 退出板块。
- 消息页新增「官方消息 / 聊天」扁平分段滑块，使用模糊交叉过渡无缝切换两组内容。
- 「我的」页封面高度降到 164dp，头像改为 96dp 并进一步向左偏移。
- 新增商店：头像框、称号、会员等级、名字标志，支持金币购买、切换和实时预览。
- 设置页新增个人资料编辑入口，可修改昵称与个人简介。
- 主题页新增标签栏自定义：完整标签 / 仅选中文字 / 仅图标、宽屏侧栏、悬浮侧栏、滚动收起、滑动切换、果冻动效。
- 新增本地演示资料状态：金币、已拥有物品、当前头像框、称号、会员和名字标志。

### Changed

- 「我的」页导航更新为「主题、商店、设置、关于」。
- 圈子、消息、帖子增加可直接浏览的示例内容。

### Tests

- `./gradlew :app:assembleDebug`：构建成功。

## v0.0.4 - 2026-12-26

接入完整主题系统，重做「我的」页头部，并补全主题、设置与关于页面。

### Added

- 新增「我的 → 主题」二级页面：外观模式、壁纸取色、纯黑深色背景。
- 新增主题色板与任意主题色选择、六种色板风格、对比度滑块。
- 新增液态玻璃开关、标准 / 厚实 / 毛玻璃风格、自动适配明暗、玻璃染色与任意染色选择。
- 新增顶栏滚动边缘开关与四种边缘样式。
- 新增图形档位、GLSL 着色器、强制 GLSL 对照、旧系统完整折射设置。
- 主题设置实时应用并通过 `SharedPreferences` 保存，可一键恢复默认。
- 「我的 → 设置」新增系统照片选择器，可更换头像和背景图，并压缩保存到本机应用目录；支持恢复默认。
- 「我的」页顶部使用大卡片背景图，圆形头像半叠在封面下沿并略偏左；导航包含「主题、设置、关于」。
- 「关于」页加入项目介绍、项目仓库地址与人员名单。

### Changed

- 「主页、圈子、消息、我的」的标题改用紧凑顶栏左上角标题，去掉原先位置偏低的大标题。
- 主题页与设置页使用 `MochiLazyCompactTitleScaffold` 和 Mochi 列表、开关、选择器、滑块组件。

### Tests

- `./gradlew :app:assembleDebug`：构建成功。

## v0.0.3 - 2026-12-26

接入 Mochi 根标签栏，并为「我的」页添加导航入口。

### Added

- 使用 `MochiTabScaffold` 添加「主页、圈子、消息、我的」四个底部标签；宽屏时自动切换为导航侧栏。
- 为四个标签配置 Mochi Lucide 图标与选中态填充样式。
- 「我的」页使用 `MochiListSection` 和 `MochiListRow` 添加「个人资料、设置、关于」三个导航入口。
- 三个入口分别进入空白子页面，并可通过 `MochiBackButton` 返回。

### Fixed

- 发布工作流改用 `android-actions/setup-android@v4`，避开旧版默认安装已下线的 `tools` 包。
- GitHub Release 动作升级到 `softprops/action-gh-release@v3`。
- 项目提交作者改为用户 GitHub 身份，保证 GitHub 贡献图正常计入。

## v0.0.2 - 2026-12-26

修复 SHA-256 仓库的自动发布流程。

### Fixed

- 发布工作流改用支持 SHA-256 对象格式的 `actions/checkout@v7`。
- JDK 配置动作升级到 `actions/setup-java@v6`。
- `v0.0.1` 标签保留不动，按自动版本规则递增到 `v0.0.2`。

## v0.0.1 - 2026-12-26

基于 Mochi Compose 创建 Mofukey 的 Android 空白项目。

### Added

- 使用 Mochi `0.7.0` 的 `MochiTheme`、`MochiNavHost`、`ProvideMochiOverscroll` 与 `MochiToastHost` 搭好应用根骨架。
- 添加空白首页，正文故意留空。
- 添加按 Git 提交数自动递增的 `versionName` 与 `versionCode`。
- 添加推送 `main` 后自动构建 APK 并创建 GitHub Release 的工作流。

### Tests

- `./gradlew :app:assembleDebug`：构建成功。
