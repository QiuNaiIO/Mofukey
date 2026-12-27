# 更新记录

## v0.1.1 - 2026-12-27

修正启动页跳过按钮位置和应用重新进入后的落地页面。

### Changed

- 启动动画的「跳过」按钮从底部居中移到右上角。
- 从桌面图标或 Launcher 重新进入应用时，返回主页标签并关闭之前打开的子页面。
- 主界面重新进入时会重置导航栈和标签选中项，标签顺序自定义的情况下仍会定位到「主页」。
- Android MainActivity 使用 `singleTop`，重新进入使用 `onNewIntent` 判断 Launcher Intent；系统图片 / 语音选择器返回不会触发回主页。

### Tests

- `./gradlew :app:assembleDebug`：Android 构建成功。

## v0.1.0 - 2026-12-27

换成三段式自动版本号，并在关于页加入可切换正式版 / 预览版的更新检查。补丁号为 0 的版本作为 GitHub Latest 正式版，其余版本标为预发布。

### Added

- 关于页新增「更新」区域：更新通道可选正式版 / 预览版，自动检查更新开关会持久化，点击「检查更新」显示版本号和完整更新内容。
- 更新检查通过 GitHub Releases API 完成，展示当前版本、最新版本、发布说明，并可直接前往发布页。
- 自动检查更新开启后，主界面启动时会检查一次，有新版本时弹出更新提示。
- Android 清单新增网络权限；Android 与桌面端都实现独立的 GitHub Release 获取客户端。
- 开发者信息新增 X（https://x.com/Qiunai_520）和 Telegram（@Qiunai520）入口。

### Changed

- 自动版本号改为 `<major>.<minor>.<patch>`：
  - patch 为 0–9，满 10 进 minor；
  - minor 为 0–99，满 100 进 major；
  - 从第 13 个提交开始基线为 v0.1.0；
  - patch 为 0 是正式版，其余版本在 GitHub 上自动标记为预发布，Latest 只指向正式版。
- Android versionCode 改为 `major * 10000 + minor * 100 + patch`，与 versionName 同步递增。
- 开发者区域中的「Mofukey 作者（QiuNaiIO）」改为「Mofukey 作者」，GitHub 链接仍保留开发者信息中。

### Tests

- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew -PdesktopOnly=true :desktopApp:compileKotlin`：桌面共享代码编译成功。

## v0.0.12 - 2026-12-27

补齐搜索状态清理和关于页贡献者信息，并区分圈子与我的标签图标。

### Added

- 关于页新增「贡献者」分组：Mochi Compose 作者、Mochi Compose 社区贡献者和 Lucide 图标贡献者链接。

### Changed

- 主页和圈子搜索在切换到其他标签页时自动关闭并清空关键词。
- 消息页聊天搜索在离开消息标签时自动清空关键词。
- 圈子标签图标从 `users` 改为 `compass`，与「我的」的 `user` 图标明确区分。

### Tests

- `./gradlew :app:assembleDebug`：Android 构建成功。

## v0.0.11 - 2026-12-27

按组件库继续补齐互动体验：内联搜索动效、动态详情、分享面板、转帖弹窗、消息长按预览/引用回复，并修复关于页闪退、提示配色、标签栏布局自定义和 logo 边框。

### Added

- 主页搜索重新改为标题栏原位展开（MochiRoomVisibility），保留轮播图并带展开动效；不再使用全屏弹出搜索层。
- 动态正文/图片点击进入独立动态详情页；详情页展示回复列表。
- 动态底部的回复 / 转帖 / 点赞 / 分享只显示图标和数字，不再显示文字标签；点赞、转帖等操作持久化。
- 分享按钮接入组件库 `MochiShareSheet`：展示动态预览、可私信联系人、复制内容和转帖目标。
- 转帖改为弹窗，可填写评论后转帖，也可以不填；已转帖可更新或取消。
- 消息快捷入口 @我的 / 评论 / 赞 点击后进入独立互动列表页，不再弹出对话框。
- 私信消息支持长按预览（MochiContextMenu）与回复 / 复制；回复使用 `MochiComposerReplyBanner` 和引用消息展示。
- 私信输入栏加入麦克风按钮和系统语音录制入口；系统录音器不可用时退回语音文件选择。
- 启动动画新增“跳过”按钮。
- 标签栏设置新增标签顺序（上下调整）、紧凑布局和恢复默认顺序；选中的主页 / 圈子 / 消息 / 我的图标改用支持真填充的组件库图标。
- 「我的 → 更多 → 应用」新增退出登录入口和确认对话框。
- 圈子页新增默认 / 最新排序。
- 关于页使用裁掉黑边并带圆角的项目 logo；项目作者为秋奈并使用指定头像。

### Changed

- 发布动态悬浮按钮改用组件库 `MochiFloatingActionButton` 的主题色调样式，减弱高饱和色。
- Toast 配色改为主题 `primaryContainer / onPrimaryContainer`，避免浅色主题下出现突兀的黑色提示。
- 删除其他用户主页的经验进度卡和等级统计，只保留本人主页的经验详情；等级徽标仍可显示。
- 消息页保留联系人式快捷入口，消息列表、动态列表和搜索仍走本机记忆。
- 动态整卡点击改为正文和媒体区域点击，避免抢占点赞、菜单和头像点击。

### Fixed

- 修复关于页在 Android Debug 包中因 `github` 图标不存在而闪退的问题（改用 `link` 图标）。
- 修复发布动态悬浮按钮的定位和点击命中，并避免遮挡动态操作栏。
- 修复消息页快捷互动仍走旧对话框的问题。
- 修复关于页 logo 的多余绿色外框。

### Tests

- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew -PdesktopOnly=true :desktopApp:compileKotlin :desktopApp:jar`：桌面共享代码编译成功。
- 通过桌面预览截图验证：主页、内联搜索、动态详情、转帖弹窗、MochiShareSheet、消息长按预览、引用回复条、主题 Toast、标签栏顺序/紧凑布局。
- 全局扫描代码中的 Lucide 图标名，确认 Android Debug 无缺失图标。

## v0.0.10 - 2026-12-27

重做主页交互、消息与圈子结构，加入 ID / 等级、资源私信和原仓库风格的关于页，并把官方消息从消息动态中拆出。

### Added

- 主页搜索改为弹出式搜索面板，包含用户和动态结果；主页轮播改为 224dp 大图，左右箭头与指示点放在图片下方两侧。
- 动态卡片右上角新增三点菜单：不感兴趣、关注 / 取消关注、隐藏这个人、屏蔽这个人；动态可以恢复隐藏和屏蔽。
- 动态底部操作改为「回复、转帖、点赞、分享」；转帖与点赞状态会持久化。
- 用户主页新增关注 / 追更 / 已追更和私信按钮；关注后按钮切换为追更，再点可订阅更新；只有个人主页显示会员徽标。
- Mofukey ID：注册时设置唯一 ID，可在编辑资料中修改；ID 显示在个人主页名字下方，不出现在动态卡片上。
- 参考哔哩哔哩的 Lv0–Lv6 等级系统：经验门槛、等级徽标、经验进度条和升级提示；发布、回复、关注、追更、私信等会产生经验。
- 消息页的「动态」只保留用户追更提醒；官方公告移到主页右上角独立「官方消息」页面。
- 圈子页新增搜索；移除卡片上的加入 / 浏览按钮，整张卡牌点击进入；圈子详情顶部显示信息与关注按钮。
- 私信回复输入框支持加号展开资源面板，可选择图片、视频、语音和文件，资源与聊天消息会持久化。
- 我的页「更多」导航分为「会员与装扮」「应用」；会员状态与权益进入独立页面，商店移除会员区但保留购买逻辑。
- 关于页按原仓库 `feice11/mochi-compose` 的 About 页风格重做：项目 logo、秋奈头像、版本标签、开发者、项目链接与鸣谢。
- 使用用户提供的项目 logo 与秋奈头像；替换启动页、登录页、关于页 logo 和 Android 启动器图标。

### Changed

- 主页动态不再出现关注 / 追更按钮，关注 / 追更移到点击头像或名字后的用户主页。
- 动态、消息和搜索中的称号统一放在名字后面；会员徽标从动态卡片和聊天列表移除，只保留在个人主页。
- 动态卡片显示等级徽标与名字标志；消息快捷入口改为联系人列表样式。
- 我的页头像从 0dp 移到 12dp，主页底部发布按钮改为稳定的点击覆盖层。
- 设置页新增「恢复隐藏和屏蔽的内容」；账号区显示当前 Mofukey ID。
- 版本显示：关于页显示应用版本；桌面版本通过构建时 JVM 参数读取。

### Fixed

- 修复主页加号发布按钮在部分情况下点击不响应的问题。
- 修复个人信息中称号显示在名字下一行的问题。
- 修复官方公告混在消息动态中的问题。

### Tests

- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew -PdesktopOnly=true :desktopApp:compileKotlin`：桌面共享代码编译成功。
- 使用桌面预览截图验证主页、弹出搜索、官方消息、我的、关于、用户主页、圈子、消息联系人、聊天详情与加号发布按钮。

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
