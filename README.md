# CryptoFloat - 悬浮球加密应用

## 项目概述

一个 Android 悬浮球加密应用，支持用户通过悬浮球快速加密或解密文本。单击悬浮球弹出加密面板，输入文本即可加密/解密，结果自动显示并可一键复制。

## 功能特性

- **悬浮球**：紫色锁头图标，75% 透明度，支持拖拽，松手自动边缘吸附
- **加密/解密**：AES-256-GCM 加密算法，支持密码保护
- **快捷操作**：单击悬浮球打开加密面板，加密/解密/复制三按钮
- **通知复制**：加密结果点击即可复制到剪贴板
- **深色模式**：自动适配系统深色/浅色主题
- **后台保活**：前台服务 + WorkManager 心跳 + 开机自启 + 网络变化监听

## 技术栈

| 层级 | 技术选型 |
|------|---------|
| 语言 | Kotlin |
| UI | 传统 View + Material Components |
| 加密 | AES-256-GCM |
| 悬浮球 | WindowManager + ImageView |
| 后台保活 | 前台服务 + WorkManager + 广播接收器 |
| 最低 API | Android 8.0（API 26） |

## 使用方法

1. 安装 APK
2. 授予通知权限和悬浮窗权限
3. 点击「启动悬浮球」按钮
4. 屏幕出现紫色锁头图标（75% 透明度）
5. 单击悬浮球，弹出加密面板
6. 输入文本和密码，点击「加密」或「解密」
7. 结果自动显示，点击可复制到剪贴板

## 权限说明

| 权限 | 用途 |
|------|------|
| FOREGROUND_SERVICE | 前台服务保活 |
| POST_NOTIFICATIONS | 通知权限 |
| SYSTEM_ALERT_WINDOW | 悬浮窗权限 |
| WAKE_LOCK | 防止 CPU 休眠 |
| RECEIVE_BOOT_COMPLETED | 开机自启动 |
| ACCESS_NETWORK_STATE | 网络状态监听 |
| IGNORE_BATTERY_OPTIMIZATIONS | 忽略电池优化 |

## 项目结构

```
app/src/main/java/com/cryptof/ricky/
├── MainActivity.kt                    # 主界面
├── CryptoFloatApplication.kt          # Application
├── service/
│   ├── ForegroundService.kt           # 前台服务
│   └── FloatingBallService.kt         # 悬浮球服务
├── security/
│   └── CryptoEngine.kt                # AES-256-GCM 加密引擎
└── receiver/
    ├── BootReceiver.kt                # 开机自启
    ├── NetworkChangeReceiver.kt       # 网络变化监听
    └── KeepAliveWorker.kt             # WorkManager 心跳
```

## 加密格式

```
v1|<base64 IV>|<base64 ciphertext>
```

- 算法：AES-256-GCM（认证加密）
- IV：12 字节随机初始化向量
- 版本化格式，支持未来算法升级

## 构建配置

- **compileSdk**: 33
- **minSdk**: 26
- **targetSdk**: 33
- **AGP**: 7.4.2
- **Kotlin**: 1.8.0
- **Gradle**: 7.6.1

## 构建命令

```bash
export JAVA_HOME=/opt/jdk-17.0.2
export ANDROID_HOME=/opt/android-sdk
export PATH=$JAVA_HOME/bin:$PATH
./gradlew assembleDebug --no-daemon
```

输出 APK：`app/build/outputs/apk/debug/app-debug.apk`

## 免责声明

- 本应用仅供学习交流之用，不得用于非法活动
- 用户应尊重版权，禁止非法使用或传播本应用
