# 更新记录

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
