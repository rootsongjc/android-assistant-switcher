# AI Toggle RC · AI Toggle

**1.1-rc1 · 独立签名，包名 io.github.rootsongjc.aitoggle，可与个人版并存。**

点一次桌面图标，在 ChatGPT 和 Muse 之间切换系统默认数字助理。没有设置页，操作结果通过短提示显示。

Switch the default assistant between ChatGPT and Muse on Android 15+ (user 0). Install the signed APK after checking its digest and certificate. Start Shizuku via wireless debugging, grant shell access yourself and launch AI Toggle RC again. Restart Shizuku after reboot. Configure the HyperOS power shortcut separately. Both apps must match the current signing certificates and voice services below. If verification fails after a write, check Settings and manually restore the previous assistant before revoking access. Tested on one Chinese Xiaomi Civi 5 Pro only, in both directions via launcher intents and simulated power long presses. No reboot or physical key test. Unaffiliated with the vendors.

## 安装前

- 最低 Android 15（API 35），仅主用户 0。本候选仅 在国行小米 Civi 5 Pro、HyperOS OS4.0.3.0.XOICNXM、Android 17 上通过 ADB 显式启动独立版 MAIN / LAUNCHER 实测 ChatGPT ↔ Muse 双向切换。其他设备、桌面、重启和实体按键未测。
- 先安装可信来源的双方应用，在系统设置搜索「默认数字助理」，记下原选项，手动选择其中之一。只支持下表的包和服务。名称是实测环境中的称呼，请核对实际安装包，尤其是 Muse。双方当前签名均须符合下列指纹。

| 助理 | 包名 | 语音服务 |
| --- | --- | --- |
| ChatGPT | com.openai.chatgpt | com.openai.feature.assistant.impl.AssistantVoiceInteractionService |
| Muse | com.facebook.aura | .assist.HatchVoiceInteractionService |

## 安装与使用

1. 按 [Shizuku 指南](https://shizuku.rikka.app/zh-hans/guide/setup/) 在可信 Wi-Fi 下通过开发者选项的无线调试配对并启动服务。仅支持 shell UID 2000，拒绝 root 模式。**重启后需要重新启动 Shizuku**，必要时重新配对。不要关闭系统安全保护。
2. 正式发布后从本仓库 Releases 选择 AI-Toggle-1.1-rc1.apk，对照发布说明核验 SHA-256 和签名证书后打开安装。如临时允许安装未知应用，完成后撤销。遇签名冲突先核实来源。
3. 点桌面「AI Toggle RC」，确认来源后自行决定是否授权。Shizuku 授权赋予广泛 shell 能力。首次授权成功后再点一次才切换。拒绝或撤权可在 Shizuku 的已授权应用中管理。
4. 等待提示并自动返回。进程内操作结束后三秒内忽略重复点击。HyperOS 长按电源键需要另行在系统快捷手势中配置为调用系统助理，选项因 ROM 而异。本工具不改按键映射。

## 权限、失败与回滚

仅申请 Shizuku API_V23，无网络权限或开机广播。桌面入口要求调用方持有 MANAGE_ACTIVITY_TASKS，只处理无数据的 MAIN / LAUNCHER，第三方桌面可能无法启动。Provider 受 INTERACT_ACROSS_USERS_FULL 保护。非守护服务仅执行一次无参数操作，最长约 30 秒。

只在当前主用户的 ASSISTANT 角色恰为表中一方时请求切换。写入前通过应用侧 PackageManager 查询双方当前用户的 VoiceInteractionService，各须唯一可解析，包与完整类名匹配、已安装启用、未挂起、服务已导出、要求 android.permission.BIND_VOICE_INTERACTION，元数据 XML 根为 voice-interaction-service。查询异常或角色复查变化则停止。另核对双方唯一当前签名证书的 SHA-256，仍不保证服务可正常绑定，也无法排除检查后发生变化。写入后核对角色、assistant、voice_interaction_service 和语音服务绑定。ROM 输出格式或应用升级可能使核验失败。**超时或未确认时角色可能已经改变**，请先查看系统设置，避免盲目重试。

恢复时在系统默认数字助理中手动选回原应用，再撤销 Shizuku 授权并卸载本工具。卸载不会自动还原角色。如不再需要无线调试，可关闭并移除配对。

## 从源码构建

在 macOS Bash 环境使用 JDK 21（验证版本 Temurin 21.0.8）、Android SDK Platform 35 rev 2、Build Tools 35.0.0、curl、zip、unzip 和 shasum。设置 ANDROID_HOME 指向 SDK 根目录，也可分别设置 BUILD_TOOLS 和 ANDROID_JAR。目录路径请使用绝对路径。

```sh
./test.sh
./build.sh
```

测试使用合成数据模拟命令，覆盖双方预检条件、异常、角色变化、双向、未绑定与恢复、其他助理和非主用户，无需手机。构建从 Maven Central 下载四个 AAR，按 deps.sha256 校验，提取 classes.jar。另从 Google Maven 获取 AndroidX annotation 1.3.0（仅编译）与 R8 8.7.18（运行 D8），同样核验摘要，不打入 APK。生成 AI-Toggle-unsigned.apk。复核解压内容时比较 classes.dex、AndroidManifest.xml、resources.arsc 、res/drawable/icon.xml 和 assets/THIRD_PARTY_LICENSES。时间戳及签名会影响整包哈希。

自用安装需自行签名。以下命令假定 Build Tools 已加入 PATH，密钥保存在仓库外，密码按提示输入。首次生成后请安全备份，后续跳过第一行。

```sh
keytool -genkeypair -alias toggle -keyalg RSA -keysize 3072 -validity 10000 -keystore "$HOME/ai-toggle.p12" -dname CN=PersonalToggle
apksigner sign --ks "$HOME/ai-toggle.p12" --out AI-Toggle.apk AI-Toggle-unsigned.apk
apksigner verify --verbose --print-certs AI-Toggle.apk
shasum -a 256 AI-Toggle.apk
```

包名 io.github.rootsongjc.aitoggle。自签版本无法直接覆盖其他签名的同包名安装。更换签名时先恢复并撤权，再卸载旧版、安装新版并重新授权。

## 许可

项目许可见 LICENSE。APK 包含 [Shizuku API](https://github.com/RikkaApps/Shizuku-API)（dev.rikka.shizuku 的 api、provider、shared、aidl 13.1.5，MIT，版权声明见 THIRD_PARTY_LICENSES，构建时已嵌入 APK 的 assets）。Shizuku 管理器、两款助理和 Android SDK 均未随源码分发。

## 证书来源 / Signing certificates

2026-12-27 通过 HTTPS 核对下列发布方 Digital Asset Links 中的包名和 SHA-256，并与实机当前证书交叉比对。

- com.openai.chatgpt · [ChatGPT](https://chatgpt.com/.well-known/assetlinks.json) · [OpenAI](https://platform.openai.com/.well-known/assetlinks.json)
  `b24f4bfbb3cf293f938703b9d87027c1102cc36dc4fa206910e08927db40473c`
- com.facebook.aura · [Muse](https://muse.ai/.well-known/assetlinks.json) · [Meta](https://agent.meta.ai/.well-known/assetlinks.json)
  `a16bbe0247a738bc8f09fef50d890dc177ec875a83a121f877329b1b89667e99`

仅适用于使用这些证书签署且组件匹配的版本。无法确认具体安装商店。重签、多签、换钥或查询失败均拒绝写入，需要重新核实后更新。证书不能保证应用行为或下载渠道安全。

Only builds with the listed signer and expected component qualify. These links do not establish the installation channel. Unknown, rotated and multiple signers fail closed.
