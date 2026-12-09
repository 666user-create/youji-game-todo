# 游迹待办 (YouJi Todo)

一款面向手游玩家的纯原生 Android 个人游戏库与待办伴侣，采用 Kotlin + Jetpack Compose + Material 3 构建。

## 核心功能

- **本机应用与游戏导入**：自动扫描手机已安装的桌面应用与系统标记游戏，提取高清原生图标并支持一键直启。
- **热门手游预设库 + 自定义导入**：内置 18 款常见热门手游预设及起始日常任务，也支持通过系统 Photo Picker 零权限导入相册封面。
- **每日 / 每周待办与周期提醒**：支持为每款游戏配置多条日常/周常任务与 WorkManager 定时提醒周期。
- **游玩会话模式（通知栏常驻）**：点击「开始游玩」后，通知栏实时常驻展示剩余待办，支持通知栏内「全部打勾」和「下线结算」弹窗确认。

## 技术栈

- **UI**：Kotlin、Jetpack Compose、Material Design 3、Navigation Compose（类型安全路由）
- **数据持久化**：Room Database（1 对 N 外键级联 `GameEntity` ↔ `GameTodoEntity`）+ Jetpack DataStore
- **后台与系统交互**：WorkManager、NotificationCompat、BroadcastReceiver、PackageManager (`<queries>`)
- **图片加载**：Coil

## 本地构建

使用 Android Studio 打开项目目录，或直接运行 Gradle 命令编译 Debug APK：

```bash
./gradlew assembleDebug
```
