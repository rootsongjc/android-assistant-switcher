# Android Assistant Switcher

[English](README.md) · 简体中文

通过桌面图标在 ChatGPT 和 Muse 之间切换 Android 默认数字助理。

## 下载

[v1.1.0](https://github.com/rootsongjc/android-assistant-switcher/releases/tag/v1.1.0) · [APK](https://github.com/rootsongjc/android-assistant-switcher/releases/download/v1.1.0/Android-Assistant-Switcher-1.1.0.apk) · [SHA256SUMS](https://github.com/rootsongjc/android-assistant-switcher/releases/download/v1.1.0/SHA256SUMS)

桌面短名为 **助理切换**（中国大陆简体中文）或 **Assistant Switcher**（默认）。[安装前校验 APK](docs/guide.zh-CN.md#校验-apk)。RC2 用户可覆盖安装，RC1 用户需另装并重新授权 Shizuku。

APK SHA-256 `d10ad6ff7d11148d83203bebc1eb94fdd7ef244ca02412de581a8796d9986879`

## 使用条件

- Android 15 及以上（API 35），仅支持主用户（用户 0）。
- 从可信来源安装 ChatGPT（`com.openai.chatgpt`）和 Muse（`com.facebook.aura`）。两款应用的签名证书和语音服务均须符合[受支持的版本](docs/guide.zh-CN.md#受支持的助理版本)。
- 通过无线调试以 Android shell（UID 2000）身份启动 [Shizuku](https://shizuku.rikka.app/zh-hans/guide/setup/)。不支持 root 模式。Shizuku 授权提供广泛的 shell 权限，只向已校验的版本授权，不再使用时可在 Shizuku 中撤权。

1.1.0 尚未上机。RC2 实机验证覆盖国行 Xiaomi Civi 5 Pro（HyperOS OS4.0.3.0.XOICNXM、Android 17）的双向切换及模拟长按电源键。其他设备和 ROM 尚未验证。

## 快速操作

1. 在 Android「默认数字助理」设置中记下原选项，再选中 ChatGPT 或 Muse。
2. 按 Shizuku 指南在可信 Wi-Fi 下配对并启动服务。每次重启手机后重新启动 Shizuku。
3. 校验并安装 APK。点击桌面图标，按提示授予 Shizuku 权限，再点击一次切换。
4. 等待确认提示。若超时或未确认，请先在系统设置中查看当前默认助理，再决定是否重试。

## HyperOS 电源键与超级小爱

切换器更改 **Android 默认数字助理**。**电源键快捷手势**由 HyperOS 单独管理。若系统提供相应选项，可在 HyperOS 的快捷手势设置中把长按电源键设为调用系统助理，以唤起 ChatGPT 或 Muse。

要恢复通过电源键唤起超级小爱，请进入 **超级小爱 → 唤醒方式 → 电源键唤醒**，开启后长按电源键 0.5 秒再松手验证。该路径已在上述 Civi 5 Pro 上验证。若也要恢复系统默认助理，请在 Android「默认数字助理」或小米「语音助手」设置中选回超级小爱。菜单名称可能因 ROM 而异。

[工作原理、排障与源码构建](docs/guide.zh-CN.md) · [许可](LICENSE) · [第三方许可声明](THIRD_PARTY_LICENSES)
