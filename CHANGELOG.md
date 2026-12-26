# 更新记录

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
