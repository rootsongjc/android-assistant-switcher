# Android Assistant Switcher 使用与开发指南

[项目首页](../README.zh-CN.md) · [English](guide.md)

## 校验 APK

1.1.0 沿用 [RC2](https://github.com/rootsongjc/android-assistant-switcher/releases/tag/v1.1-rc2) 的包名 `io.jimmysong.aitoggle` 和签名，版本码从 3 增至 4。静态核验符合覆盖升级条件，未实际升级。[RC1](https://github.com/rootsongjc/android-assistant-switcher/releases/tag/v1.1-rc1) 包名不同，需另装 1.1.0 并单独授权 Shizuku。两版共用系统助理角色。

APK SHA-256 `d10ad6ff7d11148d83203bebc1eb94fdd7ef244ca02412de581a8796d9986879`

把 APK 和校验文件放在同一目录，使用 Android SDK Build Tools 中的 apksigner 校验。仅在摘要和签名验证通过且签名证书 SHA-256 与下方指纹一致时安装。

```sh
shasum -a 256 -c SHA256SUMS
apksigner verify --verbose --print-certs Android-Assistant-Switcher-1.1.0.apk
```

`6cd818ff67f834354160ad2de76c768594e6d8a35817114b68b183658457965f`

## 受支持的助理版本

| 助理 | 包名 | 语音服务 |
| --- | --- | --- |
| ChatGPT | com.openai.chatgpt | com.openai.feature.assistant.impl.AssistantVoiceInteractionService |
| Muse | com.facebook.aura | .assist.HatchVoiceInteractionService |

签名指纹来源为下列发布方的 Digital Asset Links。

- com.openai.chatgpt · [ChatGPT](https://chatgpt.com/.well-known/assetlinks.json) · [OpenAI](https://platform.openai.com/.well-known/assetlinks.json)
  `b24f4bfbb3cf293f938703b9d87027c1102cc36dc4fa206910e08927db40473c`
- com.facebook.aura · [Muse](https://muse.ai/.well-known/assetlinks.json) · [Meta](https://agent.meta.ai/.well-known/assetlinks.json)
  `a16bbe0247a738bc8f09fef50d890dc177ec875a83a121f877329b1b89667e99`

仅适用于使用这些证书签署且组件匹配的版本。重签、多签、换钥或查询失败均拒绝写入，需要重新核实后更新。证书不能保证应用行为或下载渠道安全。

## 工作原理

1. 点击图标。如果 Shizuku 请求授权，请本人确认后再点一次。短时运行的服务以 Android shell 身份读取主用户 0 的默认数字助理角色。
2. 只有当前助理是 ChatGPT 或 Muse 时，切换器才会核对双方的签名证书和语音服务，再次读取角色。核验失败或角色持有者发生变化时停止切换。
3. 服务请求 Android 将角色交给另一款应用，再复核角色、两项助理设置和语音服务的实际绑定状态。若无法确认结果，请在系统设置中核对，必要时手动选回原助理。应用不会自动回滚。

HyperOS 负责响应电源键快捷手势并唤起已配置的助理。切换器不接管按键，也不读取屏幕内容。

```mermaid
flowchart TD
    A["点击图标"] --> B{"已获 Shizuku 授权？"}
    B -->|否| C["授权后再次点击"]
    C --> A
    B -->|是| D["读取当前助理"]
    D --> E{"角色受支持且双方签名和服务匹配？"}
    E -->|否| F["停止，不写入"]
    E -->|是| G["复查角色，未变才请求切换"]
    G --> H{"角色、设置和绑定均已确认？"}
    H -->|是| I["完成"]
    H -->|否| J["检查系统设置，必要时手动恢复"]
    K["长按电源键"] --> L["由 HyperOS 另行配置的快捷手势处理"]
    L --> M["唤起当前助理"]
```

## 权限与切换失败

仅申请 Shizuku API_V23，无网络权限或开机广播。桌面入口要求调用方持有 MANAGE_ACTIVITY_TASKS，只处理无数据的 MAIN / LAUNCHER，第三方桌面可能无法启动。Provider 受 INTERACT_ACROSS_USERS_FULL 保护。非守护服务仅执行一次固定切换操作，最长约 30 秒。

只在当前主用户的 ASSISTANT 角色恰为表中一方时请求切换。写入前通过应用侧 PackageManager 查询双方当前用户的 VoiceInteractionService，各须唯一可解析，包与完整类名匹配、已安装启用、未挂起、服务已导出、要求 android.permission.BIND_VOICE_INTERACTION，元数据 XML 根为 voice-interaction-service。查询异常或角色复查变化则停止。另核对双方唯一当前签名证书的 SHA-256，仍不保证服务可正常绑定，也无法排除检查后发生变化。写入后核对角色、assistant、voice_interaction_service 和语音服务绑定。ROM 输出格式或应用升级可能使核验失败。**超时或未确认时角色可能已经改变**，请先查看系统设置，避免盲目重试。

如果不再使用切换器，可撤销其 Shizuku 授权并卸载。如不再需要无线调试，可关闭并移除配对。

同一进程在操作结束后三秒内忽略重复点击。若桌面图标无法启动，请尝试系统桌面。若曾拒绝授权，请打开 Shizuku 检查服务是否已启动，并在已授权应用中检查权限。完成安装后可撤销临时的「安装未知应用」权限。安装遇到签名冲突时，请先核实 APK 来源。

### 安装与权限

安装切换器会增加桌面图标。授予 Shizuku 权限后，应用可使用广泛的 shell 能力。这两步都不会更改默认助理或电源键。授权后再次点击才会请求切换，且仅在 ChatGPT 和 Muse 之间切换。若当前默认助理是超级小爱，应用会提示「当前助理不是 Muse 或 ChatGPT，未切换」，不会写入。要开始双向切换，请先手动选中其中一款。

不同切换工具共用系统默认助理角色，请避免同时操作多个工具或修改系统设置。重启后需重新启动 Shizuku。切换器不读取屏幕内容，也不录音。请另行检查被唤起助理自身的麦克风和上下文访问权限。

### 其他设置的恢复

- 如需恢复其他电源键动作，请在 HyperOS 快捷手势中选回原动作。修改前可用 `adb shell settings --user 0 get system long_press_power_key` 记录原值。只使用本机保存的值恢复。
- 如果改过应用的后台弹窗权限，请逐个恢复原值。撤销 Shizuku 授权或卸载切换器都不会自动还原系统配置。

## 实机验证范围

RC2 在 README 所列设备上，通过 ADB 的 MAIN / LAUNCHER 入口完成 Muse → ChatGPT → Muse，每次均核对角色、两项设置及服务绑定。模拟长按电源键打开了两款助理的语音面板。自动化验证未覆盖提示文字、实体按键、手点图标或重启行为。在同一设备上，从屏幕底部边缘长按仍可唤起超级小爱，锁屏和解锁时均可使用唤醒词。超级小爱的电源键唤醒开关是否改变默认助理角色、关闭后是否恢复第三方映射，均未验证。

## 从源码构建

在 macOS Bash 环境使用 JDK 21（验证版本 Temurin 21.0.8）、Android SDK Platform 35 rev 2、Build Tools 35.0.0、curl、zip、unzip 和 shasum。设置 ANDROID_HOME 指向 SDK 根目录，也可分别设置 BUILD_TOOLS 和 ANDROID_JAR。目录路径请使用绝对路径。

```sh
./test.sh
./build.sh
```

测试使用合成数据模拟命令，覆盖双方预检条件、异常、角色变化、双向、未绑定与恢复、其他助理和非主用户，无需手机。构建从 Maven Central 下载四个 AAR，按 deps.sha256 校验，提取 classes.jar。另从 Google Maven 获取 AndroidX annotation 1.3.0（仅编译）与 R8 8.7.18（运行 D8），同样核验摘要，不打入 APK。生成 Android-Assistant-Switcher-unsigned.apk。复核解压内容时比较 classes.dex、AndroidManifest.xml、resources.arsc、res/drawable/icon.xml 和 assets/THIRD_PARTY_LICENSES。时间戳及签名会影响整包哈希。

自用安装需自行签名。以下命令假定 Build Tools 已加入 PATH，密钥保存在仓库外，密码按提示输入。首次生成后请安全备份，后续跳过第一行。

```sh
keytool -genkeypair -alias toggle -keyalg RSA -keysize 3072 -validity 10000 -keystore "$HOME/ai-toggle.p12" -dname CN=PersonalToggle
apksigner sign --ks "$HOME/ai-toggle.p12" --out Android-Assistant-Switcher.apk Android-Assistant-Switcher-unsigned.apk
apksigner verify --verbose --print-certs Android-Assistant-Switcher.apk
shasum -a 256 Android-Assistant-Switcher.apk
```

包名 io.jimmysong.aitoggle。自签版本无法直接覆盖其他签名的同包名安装。更换签名时先撤权，再卸载旧版、安装新版并重新授权。

## 许可

项目许可见 [LICENSE](../LICENSE)。APK 包含 [Shizuku API](https://github.com/RikkaApps/Shizuku-API)（dev.rikka.shizuku 的 api、provider、shared、aidl 13.1.5，MIT，版权声明见 [THIRD_PARTY_LICENSES](../THIRD_PARTY_LICENSES)，构建时已嵌入 APK 的 assets）。Shizuku 管理器、两款助理和 Android SDK 均未随源码分发。
