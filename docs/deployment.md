# CallMate 部署指南

这份文档按“没有 Android 开发基础”的假设来写。你可以先照着跑通本地后端和 Android Studio，再逐步接入真实云端 ASR。

## 1. 你要部署什么

CallMate 有两个部分：

- Android App：负责麦克风采集、权限、前台服务、悬浮窗/震动/通知提醒、本地保存记录。
- 后端 AI Adapter：负责临时接收音频/文本请求，调用 ASR/事件检测/摘要逻辑，再把结构化结果返回给 App。

MVP 测试时，两者通常这样连：

```text
Android 手机或模拟器
        |
        | HTTP 请求
        v
你的电脑：运行后端服务，端口 8080
```

## 2. 安装工具

你需要：

- Python 3.10 或更新版本
- Android Studio
- Android SDK，通常由 Android Studio 安装
- 一个 Android 模拟器，或一台真实 Android 手机

Android Studio 建议这样配置：

1. 安装并打开 Android Studio。
2. 打开 `Settings -> Languages & Frameworks -> Android SDK`。
3. 安装这些组件：
   - Android SDK Platform 35
   - Android SDK Build-Tools
   - Android Emulator
   - Android SDK Platform-Tools
4. 如果你用模拟器，在 `Device Manager` 里创建一个 Android 设备。

如果你用真机：

1. 在手机设置里打开“开发者选项”。
2. 打开“USB 调试”。
3. 用 USB 连接电脑。
4. 手机上弹出调试授权时选择允许。

## 3. 一键本地检查

在项目根目录运行：

```bash
chmod +x scripts/*.sh
./scripts/dev-one-click.sh
```

这个脚本会做三件事：

- 检查 Python、Java、Gradle、adb 等环境。
- 跑后端自动测试。
- 告诉你下一步怎么启动后端和打开 Android 项目。

如果脚本提示 `Java runtime/JDK is required for Android builds`，说明当前命令行没有可用 JDK。后端测试仍然可以跑，但 Android App 需要用 Android Studio/JDK 构建。

## 4. 启动后端

打开一个新的终端，进入项目根目录，运行：

```bash
./scripts/start-backend.sh
```

这个终端要一直开着。后端默认监听：

```text
http://0.0.0.0:8080
```

Android App 里要填的后端地址分两种：

- Android 模拟器：`http://10.0.2.2:8080`
- Android 真机：`http://<你的电脑局域网IP>:8080`

在 Mac 上查看局域网 IP：

```bash
ipconfig getifaddr en0
```

如果没有输出，再试：

```bash
ipconfig getifaddr en1
```

例如你查到的 IP 是 `192.168.1.8`，那真机里填写：

```text
http://192.168.1.8:8080
```

注意：真机和电脑必须在同一个 Wi-Fi 下。不要在真机里填 `localhost`，那会指向手机自己，不是你的电脑。

## 5. 用 Android Studio 运行 App

1. 打开 Android Studio。
2. 选择 `File -> Open`。
3. 选择这个项目目录：`phone_assistant`。
4. 等 Gradle Sync 完成。
5. 选择模拟器或真机。
6. 点击 Run。

App 打开后：

1. 在“后端地址”输入框里填后端 URL。
2. 点击 `保存后端地址`。
3. 点击 `检查并申请权限`。
4. 授权麦克风和通知权限。
5. 点击 `打开悬浮窗权限`，允许 CallMate 显示悬浮窗。
6. 回到 CallMate。
7. 点击 `开始旁听`。

## 6. 第一次冒烟测试

用另一台设备或电脑扬声器，在 Android 手机附近播放这句话：

```text
你明天下午能不能把方案发我一下？
```

预期结果：

- App 启动前台旁听服务。
- Android 通知栏出现 CallMate 正在旁听。
- 后端终端能看到请求日志。
- 如果已接入真实 ASR，转写文本会进入事件检测。
- 检测到 `QUESTION` 或 `TASK_REQUEST` 后，App 对 `P0` 事件触发强提醒。

当前后端默认 ASR 是 stub，不会真正识别麦克风音频。它主要用于本地接口测试。要识别真实音频，需要接入云端 ASR。

## 7. 接入真实云端 ASR

后端预留了一个通用 HTTP ASR 网关。启动后端前设置：

```bash
export CALLMATE_ASR_URL="https://your-asr-gateway.example/v1/transcribe"
export CALLMATE_ASR_API_KEY="your-api-key"
./scripts/start-backend.sh
```

ASR 网关需要接收 `/v1/asr` 的请求，并返回类似结构：

```json
{
  "segment": {
    "id": "seg_123",
    "sessionId": "session_123",
    "text": "你明天下午能不能把方案发我一下？",
    "startMs": 0,
    "endMs": 1000,
    "confidence": 0.95,
    "isFinal": true
  }
}
```

如果没有识别到人声，返回：

```json
{
  "segment": null,
  "noSpeech": true
}
```

## 8. 常见问题

### App 连不上后端

检查这些点：

- 模拟器必须填 `http://10.0.2.2:8080`。
- 真机必须填电脑的局域网 IP，不能填 `localhost`。
- 手机和电脑必须在同一个 Wi-Fi。
- `./scripts/start-backend.sh` 终端必须保持运行。
- 如果还是不通，检查 macOS 防火墙是否拦截了 Python。

### App 提示权限缺失

需要授权：

- 麦克风
- 通知
- 悬浮窗/显示在其他应用上层

不同 Android 厂商的悬浮窗权限入口可能不一样，通常在“特殊应用权限”里。

### 没有转写文本

这是正常的：默认 ASR 是 stub，不会识别真实麦克风音频。你需要配置 `CALLMATE_ASR_URL` 接真实 ASR。

### Android Studio 同步失败

检查：

- Android Studio 是否安装完整。
- Android SDK Platform 35 是否安装。
- Android Studio 是否配置了 JDK。
- 网络是否能下载 Gradle 依赖。

## 9. MVP 验收清单

- `./scripts/test-backend.sh` 通过。
- Android App 能安装到模拟器或真机。
- 未授权时不能开始旁听。
- 旁听时前台服务通知保持可见。
- 紧急 `P0` 事件能触发悬浮窗/震动/通知。
- 本地记录页面能查看并删除通话记录。
- 后端日志不会输出原始音频、转写文本、摘要、待办和证据文本。

## 10. 常用命令

环境检查：

```bash
./scripts/doctor.sh
```

后端测试：

```bash
./scripts/test-backend.sh
```

启动后端：

```bash
./scripts/start-backend.sh
```

换端口启动：

```bash
CALLMATE_PORT=9090 ./scripts/start-backend.sh
```
