# 更新记录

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
