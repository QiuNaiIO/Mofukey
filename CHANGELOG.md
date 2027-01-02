# 更新记录

![Mofukey 预览](https://raw.githubusercontent.com/QiuNaiIO/Mofukey/main/docs/release-preview.png)

## v0.2.0 - 2027-01-02

![Mofukey v0.2.0 更新公告](https://raw.githubusercontent.com/QiuNaiIO/Mofukey/main/docs/releases/v0.2.0.png)

### Added

- 接入 QiuNaiIO/mochi-compose 0.8.8：主题、玻璃、列表、消息、输入栏、表情回应、长按预览和动画组件全部按最新组件库 API 使用。
- 主题页补齐组件库主题能力：明暗模式、四套外观、纯黑背景、带色表面、列表样式、Material 3 控件、衬线标题、液态玻璃开关与风格、自动明暗适配、玻璃染色、融合间距、顶栏滚动边缘、图形档位、GLSL 和旧系统完整折射。
- 会员支付：微信支付 Native、支付宝当面付、Stripe Checkout 银行卡；客户端订单流程与后台订单/权益接口已接通，并保留显式的本地演示开通。
- 独立搜索页：顶部搜索框，热点搜索、推荐圈子、推荐用户和动态/用户/圈子搜索结果。
- 商店改为展示框卡片：头像框使用真实头像预览，称号使用称号徽章预览；窄屏两列、宽屏三列。
- 私信聊天信息页：免打扰、置顶、消息数量、图片与视频、聊天外观入口；点击联系人进入主页。
- 会话列表支持左右滑操作：标记已读 / 未读、置顶、免打扰，以及全部标为已读。
- 聊天消息长按：组件库分离式预览、表情回应条、回复 / 复制菜单，并使用消息列表插入动画和滚动条。

### Changed

- 聊天页改为组件库“消息输入栏 / 聊天气泡”布局：标准 `MochiMessageBubble`、引用块、接收方发送者、末条已读状态，不再使用气泡外头像和逐条时间。
- 聊天页向左滑进入聊天信息；聊天外观可跳转到主题页统一设置。
- 消息页“动态”通知跳转到对应帖子；@我的 / 评论 / 赞的每条互动跳转到对应帖子，并显示来源提示。
- 关于页项目链接改为 `https://github.com/QiuNaiIO/mochi-compose`。
- 编辑资料中的会员入口改为打开会员页。
- 搜索按钮不再原位展开，改为新页面。
- 发布插画在四颗贡献者头像上方加入「GitHub 贡献者」标题，头像旁改为带 @ 的用户名：@QiuNaiIO、@top-xiaoshi、@feice11、@MovTery。

### Fixed

- Android 贡献者头像加载补齐 6 个 `contributor_*` 资源，修复鸣谢软麻薯只显示部分头像的问题。

### Server

- 新增 `/api/payments/methods`、订单创建、订单查询 / 同步、演示完成、支付回调应答等接口。
- 默认 `PAYMENT_MODE=demo`；切换 `live` 并配置微信 / 支付宝 / Stripe 商户参数后启用真实下单与查单。商户密钥只通过环境变量或只读 secrets 挂载，不写入仓库。

### Verified

- Android `:app:compileDebugKotlin`、`:app:assembleDebug` 构建成功。
- 桌面测试与 `:desktopApp:createDistributable` 构建成功。
- 支付后端 demo 闭环验证：创建订单 → 模拟完成 → 查询已履约 → 写入权益。
- 桌面实机预览：搜索页、完整主题页、商店展示框、会话左滑、聊天信息页、气泡布局、长按预览、支付方式弹窗。

## v0.1.9 - 2027-01-02

![Mofukey v0.1.9 更新公告插画](https://raw.githubusercontent.com/QiuNaiIO/Mofukey/main/docs/releases/v0.1.9.png)

### Changed

- 更新公告配图从界面截图拼接改为 1600×800 横向插画：四只主题麻薯头像球串在竹签上，搭配 Mofukey 吉祥物、版本徽章和「四套主题 · 软麻薯鸣谢」主题。
- 应用内更新弹窗、桌面更新弹窗和 GitHub Release 公告统一使用这张横向插画。
- 每个版本的公告图改为独立路径 `docs/releases/vX.Y.Z.png`，不再覆盖共享的 `docs/release-preview.png`；v0.1.6、v0.1.7、v0.1.8 的原图已归档。
- Release 工作流现在会校验当前版本的独立插画存在，并且当前版本 CHANGELOG 小节引用了该图。
- 新增 `tools/render_release_banner.py`，可按版本号重新生成横向插画。

### Verified

- 插画尺寸为 1600×800，PNG 格式。
- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew -PdesktopOnly=true :desktopApp:test :desktopApp:createDistributable`：桌面测试与分发构建成功。

## v0.1.8 - 2027-01-01

![Mofukey v0.1.8 四套主题与官方贡献者展示](https://raw.githubusercontent.com/QiuNaiIO/Mofukey/main/docs/releases/v0.1.8.png)

### Added

- 接入 Mochi Compose 0.8.5 及其 M3、iOS、Nothing 外观模块，主题页严格使用组件库四套完整主题：
  - Mochi
  - Material 3
  - iOS
  - Nothing
- 主题页使用官方 `MochiSelectFrame` + `MochiMiniature` 组合展示四套主题的实时小样。
- 关于页贡献者互动改为 Mochi 官方示例 About 的同款实现：软麻薯物理、抓取、抛掷、碰撞、三颗串成团子、竹签摆动、长按查看介绍和倾斜摇晃；真实贡献者包含 QiuNaiIO 与 top-xiaoshi。

### Changed

- 删除自定义主题色、壁纸取色开关、色板算法、对比度、纯黑背景、独立玻璃参数、玻璃染色、顶栏边缘和图形/着色器覆盖项。
- 主题配色、玻璃、列表、控件和顶栏完全由 `MochiLooks` 预设决定；仅保留跟随系统 / 浅色 / 深色设置。
- Android 贡献者倾斜输入改为与官方示例一致的加速度计与屏幕方向换算。
- Mochi Compose、Icons、Markdown、M3、iOS、Nothing 全部升级到 `0.8.5`。

### Verified

- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew -PdesktopOnly=true :desktopApp:test :desktopApp:createDistributable`：桌面测试与分发构建成功。
- 7 项测试通过。
- 桌面预览确认四套主题卡片正常展示，切换 iOS 后页面配色与控件样式同步变化；鸣谢区官方软麻薯卡片正常渲染。

## v0.1.7 - 2026-12-28

![Mofukey v0.1.7 贡献者预览](https://raw.githubusercontent.com/QiuNaiIO/Mofukey/main/docs/releases/v0.1.7.png)

### Added

- 关于页贡献者糖葫芦卡片加入 @top-xiaoshi，使用其真实 GitHub 头像；@QiuNaiIO（秋奈，Mofukey 作者）保留在贡献者名单中。
- 贡献者卡片的可用高度和串杆间距按 7 个贡献者重新调整，新增头像球可以正常点击选择、拖动并串到杆子上。

### Verified

- Android 构建成功，桌面测试与分发构建成功。
- 贡献者名单：feice11、aliencodingjava、MovTery、xenith198、yushu789、秋奈（@QiuNaiIO）、@top-xiaoshi。

## v0.1.6 - 2026-12-28

同步 QiuNaiIO/mochi-compose 最新发布能力，将 Mochi Compose、Mochi Icons 与 Mochi Markdown 从 0.8.0 升级到 0.8.1。

![Mofukey v0.1.6 预览](https://raw.githubusercontent.com/QiuNaiIO/Mofukey/main/docs/releases/v0.1.6.png)

### Changed

- Android 与桌面端统一升级：
  - `io.github.feice11:mochi-compose:0.8.1`
  - `io.github.feice11:mochi-icons:0.8.1`
  - `io.github.feice11:mochi-markdown:0.8.1`
- 同步 0.8.1 修复：`M3TextField` / `M3OutlinedTextField` 切换密码显示后的文字跳动，以及宽屏上 `MochiListCard` / `MochiListSection` 自定义内容在临时效果结束时的跳动。
- 保持既有公开 API 接入，聊天、评论、追更、鸣谢卡片和后台提交逻辑全部按升级后的组件编译验证。

### Verified

- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew -PdesktopOnly=true :desktopApp:test :desktopApp:createDistributable`：桌面测试与分发构建成功。
- 7 项测试通过：6 项媒体布局 + 1 项账号大小写 / 邮箱登录。

### Note

- QiuNaiIO/mochi-compose 的最新仓库提交还包含尚未发布到 Maven Central 的 iOS / Web 适配；项目当前发布矩阵仍以 Android 与桌面为主，后续接入 iOS / Web 时再切换对应源码模块。

## v0.1.5 - 2026-12-27

修复帖子与头像点击入口，补齐统计详情、真实贡献者鸣谢卡片、组件库聊天与输入栏、评论和转帖附件、邮箱登录、内置浏览器、分享链接以及后台管理服务。

### Added

- 聊天改用 Mochi 0.8.0 的 `MochiMessageRow` / `MochiMessageBubble` / `MochiContextMenu`，加入双方头像、时间与 `已读` 状态，长按预览的形状和气泡保持一致。
- Android 应用内直接录音：`MediaRecorder` 录音、麦克风权限申请、录音计时、停止后自动作为语音消息发送；桌面端仍降级为语音文件选择。
- 评论与转帖改用 MochiComposerBar 输入栏，支持图片 / GIF、视频、语音、文件 / Markdown 和表情入口，附件可持久化并显示在评论和转帖卡片中。
- 关于页鸣谢区加入贡献者糖葫芦大卡片：真人 GitHub 头像球、姓名 / 职务 / 贡献信息、点击与拖动选择、右侧串杆和陀螺仪晃动。
- 「我的」页动态 / 关注 / 粉丝三张统计卡可点击，分别进入动态、关注和粉丝详情页。
- 邮箱注册与登录、登录邮箱绑定 / 解绑。
- 会员页加入月度 / 年度发电订阅档位、本地开通 / 续订 / 取消流程和权益列表。
- 分享面板加入复制链接、私信联系人、转帖和系统分享；用户主页加入复制主页链接与系统分享。
- 媒体查看器底部加入 MochiBarGroup 工具栏，支持分享与复制帖子链接。
- 举报弹窗必须填写举报内容，本机保存记录并尝试提交后台 `/api/reports`。
- 关于页和改进后的更新弹窗加入版本配图；当前已是最新版本时只显示提示与关闭按钮。
- 新增 `server/` Node.js 后台：统计与图表、用户角色 / 停用、帖子精选 / 隐藏 / 删除、举报审核、首页轮播控制，以及 Docker / Compose / Nginx 配置。
- 帖子正文与更新日志改用 `mochi-markdown` 的 MochiMarkdown；外部链接使用 MochiBrowserSheet 内置浏览器。

### Changed

- 还原帖子卡片整块点击进入详情；用户主页帖子的头像也会调用主页导航回调。
- 圈子列表移除排序控件，排序改到圈子详情的信息卡下方。
- 账号信息直接展示在「我的 → 更多 → 账号」，管理员可直接打开管理后台。
- @用户名显示保留大小写，唯一性与登录匹配不区分大小写。
- 帖子右上角三点操作从易误触的滑动菜单改为独立对话框列表。
- 关注设置弹窗支持点击外部关闭。
- 首页发布按钮改用 `ProminentGlass` 按钮样式；Toast 改随主题 surface 配色。
- Mochi 依赖升级到 `0.8.0`，新增 `mochi-markdown:0.8.0`。
- Android applicationId 改为 `circle.mofukey.top`，与后台域名统一；升级安装需要先卸载旧的 `com.mofukey`。

### Fixed

- 修复帖子、用户头像从主页/动态页点击进入详情和主页的问题。
- 修复个人主页内帖子头像被空回调吞掉的问题。
- 修复相机/录音入口仍走资源文件选择的问题。

### Tests

- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew -PdesktopOnly=true :desktopApp:test :desktopApp:createDistributable`：桌面测试与分发构建成功。
- 新增账号测试：@用户名大写显示保留、唯一性不区分大小写、邮箱大小写不敏感登录、大小写改名。
- 桌面预览验证了帖子点击、用户头像、统计详情、9 格 +1 查看器及滑动、组件库聊天气泡、头像和已读。
- 后台脚本 `node --check`、HTML 内联脚本语法检查、`/api/health`、`/api/carousel`、`/api/admin/stats`、公开举报和管理员举报接口本地验证通过。

### Deployment note

- 后台代码和本地接口已经验证；实际部署到 `circle.mofukey.top` 尚未执行：当前环境没有可用 SSH 凭据，域名解析到 `198.18.3.164`，443 没有有效响应。部署步骤见 `server/README.md`。
- GIF 目前按静态封面展示，HDR 仍是标签展示；桌面端视频播放器仍显示封面占位。

## v0.1.4 - 2026-12-27

加入酷安风格媒体展示系统：统一媒体模型、最多九格的混合媒体网格、+N 超量提示和可切换完整媒体列表的查看器。

### Added

- `MediaItem` 统一支持图片、视频和 GIF，包含尺寸、缩略图、原图、视频地址、时长和 HDR 标记。
- `MediaLayoutEngine` 组件：
  - 单媒体按原始宽高比展示，并限制最大高度；
  - 多媒体固定三列、最多九格；
  - 超过九个时只显示前九个，第九格保留真实缩略图并显示 `total - 9` 的剩余数量；
  - 媒体顺序始终与上传顺序一致。
- 新增 10 个和 20 个媒体的示例动态，用于验证九宫格、`+1` 与 `+11`。
- 帖子媒体网格显示视频播放标记、时长、GIF 标记、HDR 标记和第 9 格半透明 `+N` 遮罩。
- 统一媒体查看器：从点击的原始索引打开，支持左右切换、图片双击放大和双指缩放，查看器可浏览完整的 20 个媒体。
- Android 端接入原生视频播放控件，示例视频资源用于播放、暂停和进度拖动。
- 新增 6 项媒体布局单元测试，覆盖 1–30 个媒体、+N 数量、混排顺序、单图宽高比和 GIF/视频同管线。

### Changed

- 帖子卡片改为使用统一的 `PostMediaSection`，旧单图/视频字段仍可通过 `resolvedMedia()` 兼容。
- 动态列表不自动播放视频，只显示视频封面。
- 媒体未加载时显示占位图标；GIF 在网格中使用静态封面，HDR 当前显示为标签。

### Tests

- `./gradlew -PdesktopOnly=true :desktopApp:test`：6 项媒体布局测试通过。
- `./gradlew :app:assembleDebug`：Android 构建成功。
- 桌面预览验证第 9 个带 `+1` 的媒体格、全屏查看器从 `9 / 10` 定位、图片页滑动到 `10 / 10`、双击放大以及标签栏收起时的发布按钮隐藏。

### Notes

- 项目当前发布矩阵只有 Android 与桌面；iOS/Web 目标不在仓库中。
- 桌面端、iOS 和 Web 的视频播放器尚未接入；Android 已使用 `VideoView`，其他平台查看器显示视频封面占位。

## v0.1.3 - 2026-12-27

把公开 @用户名与昵称、登录名分开，改为顺序数字 UID，并加入管理员权限和账号管理。

### Added

- 用户名与显示名称彻底分开：历史账号的中文登录名继续用于登录，对外展示的 @用户名迁移为合法 handle；当前账号若已有合法英文用户名则保留。
- 设置页新增「修改用户名」，按 5–15 位规则校验并检查全局唯一；管理员修改为保留名时放行，普通账号继续受限。
- UID 改为从 `00001` 开始顺延，后续账号依次为 `00002`、`00003`……，在设置页和用户资料页以五位补零显示。
- 管理员身份：当前登录账号在迁移时获得 `00001` 和管理员权限；个人主页显示「管理员」标识。
- 设置页对管理员显示「账号管理」入口；可查看全部账号，停用 / 启用账号，以及设置 / 取消管理员。
- 被停用账号禁止登录，同时保留用户名、handle 和 UID，不能通过重新注册占用。
- 历史账号升级时优先将当前登录账号设为 `00001`，并把该账号迁移为管理员；旧的无管理员的账号库会补上首个管理员。

### Changed

- 资料、动态和评论中展示的 @ 字段改用公开 handle，不再直接显示历史登录名。
- 旧版本随机数字 UID 在升级时整体迁移为顺序 UID。
- 管理员修改 handle 时不受 admin / 平台保留名限制；普通用户注册与修改继续受保留规则限制。

### Tests

- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew -PdesktopOnly=true :desktopApp:compileKotlin`：桌面共享代码编译成功。
- 桌面预览确认「我的」页显示管理员标识，历史数据可完成 UID / handle 迁移。

## v0.1.2 - 2026-12-27

补齐账号身份体系、用户社交操作和帖子详情的新布局，回复 / 转帖统一改为半屏底部面板。

### Added

- 用户名规则：5–15 位，只允许英文字母、数字和下划线，不区分大小写并全局唯一；admin、平台保留名和 `x` 不能注册。
- 显示名称（昵称）规则：最多 50 字符，支持中文、英文、数字、空格、常见符号和 Emoji，允许多个账号重复。
- 每个账号拥有隐藏数字 UID，显示在设置页的账号区域；支持旧账号迁移补齐 UID。
- 用户主页右上角三点菜单：分享、查看他的资料、加入 / 移出黑名单、举报。
- 独立「用户资料」页面：显示等级、个人签名、注册时间、用户名、数字 UID 和会员标识。
- 关注用户后按钮显示「已关注」，再次点击可选择设置备注、订阅 / 取消订阅和取消关注；备注只保存在本机。
- 关注圈子按钮切换为「已关注」并支持直接取消关注。
- 帖子详情页新布局：
  - 顶栏显示作者头像和名字；
  - 帖子下方显示圈子 logo、名字、热度和讨论数；
  - 显示「发布于 <IP 属地>」；
  - 显示回复总数与默认 / 最新 / 热门 / 楼主筛选；
  - 底部悬浮回复栏提供写评论、点赞、评论、收藏和转发，右侧工具栏同时显示图标与文字。
- 收藏、备注、举报用户、举报帖子和动态草稿持久化到本机。
- 发布动态写完内容后退出，可选择继续编辑、不保存或保存草稿。

### Changed

- 会员不再使用自定义名字标志文字或小图像，会员账号自动显示官方认证标识。
- 编辑资料中的 Mofukey ID 改为只读 @用户名；昵称上限从 16 调整为 50。
- 回复和转发改为半屏 MochiSheet 底部面板；帖子卡片和帖子详情都同步使用新交互。
- 主页标签栏滚动收起时隐藏发布动态悬浮按钮，标签栏展开后延迟显示。
- 注册界面改为显示名称、用户名、密码和确认密码，不再要求单独填写 Mofukey ID。

### Fixed

- 修复切换账号资料后显示名称与账号资料不同步的问题。
- 修复帖子详情内重复显示两套操作栏的问题。
- 修复旧 Mofukey ID 数据在多次注册后可能让界面显示旧标识的问题。

### Tests

- `./gradlew :app:assembleDebug`：Android 构建成功。
- `./gradlew -PdesktopOnly=true :desktopApp:compileKotlin`：桌面共享代码编译成功。
- 桌面预览验证帖子详情顶栏、圈子信息卡、回复筛选、悬浮工具栏和半屏回复面板。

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
