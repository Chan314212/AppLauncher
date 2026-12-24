# 启动台 · AppLauncher

轻量全屏应用搜索启动器：打开即弹出键盘，输入应用名或关键字，回车直接打开唯一匹配的应用，或从结果列表中点选。

## 功能

- **即时搜索**：列出全部已安装应用（按名称排序），输入时实时过滤，支持空格分隔的多关键字匹配，前缀命中优先、包含次之。
- **回车直达**：只有一个匹配结果时按回车直接启动；多个结果时显示带图标和包名的列表供点选。
- **简洁交互**：半透明暗色遮罩 + 圆角搜索卡片，自动唤起输入法，点卡片外空白处退出，不留在最近任务列表（`excludeFromRecents`）。
- **零依赖**：纯 Kotlin + 原生 View 实现，无网络权限、无第三方库。

## 使用

1. 安装后打开「启动台」，输入框自动获得焦点并弹出键盘。
2. 输入应用名或关键字（如 `相机`、`chrome`），实时查看匹配结果。
3. 回车打开唯一匹配项，或点击列表中的目标应用；点空白处关闭。

> 应用通过 `<queries>` 声明 `MAIN` / `LAUNCHER` intent 来枚举可启动应用，无需 `QUERY_ALL_PACKAGES` 权限。

## 构建

- 环境：JDK 21、Android SDK 36、Android Gradle Plugin 8.13.2、Kotlin 2.3.0
- 用 Android Studio 直接打开本项目即可（项目未附带 Gradle Wrapper，也可使用本机 Gradle 8.x 执行 `gradle assembleRelease`）
- 依赖仓库已配置阿里云镜像

### 签名（可选）

Release 构建默认不签名。如需签名，在项目根目录创建 `keystore.properties`（**不要提交**）：

```properties
storeFile=release.keystore
storePassword=...
keyAlias=...
keyPassword=...
```

产物命名为 `AppLauncher_v<versionName>.apk`。`local.properties`、`keystore.properties`、`*.keystore` 均已在 `.gitignore` 中排除。

## 技术栈

Kotlin · Android SDK（minSdk 26 / targetSdk 36）· 原生 View / BaseAdapter

## 主要文件

| 文件 | 说明 |
| --- | --- |
| `MainActivity.kt` | 搜索界面构建、应用列表加载、多关键字过滤与启动逻辑 |
