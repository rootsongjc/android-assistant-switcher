# Android Assistant Switcher

English · [简体中文](README.zh-CN.md)

Switch the default Android digital assistant between ChatGPT and Muse from a home-screen icon.

## Download

[v1.1.0](https://github.com/rootsongjc/android-assistant-switcher/releases/tag/v1.1.0) · [APK](https://github.com/rootsongjc/android-assistant-switcher/releases/download/v1.1.0/Android-Assistant-Switcher-1.1.0.apk) · [SHA256SUMS](https://github.com/rootsongjc/android-assistant-switcher/releases/download/v1.1.0/SHA256SUMS)

The launcher shows **Assistant Switcher** (**助理切换** in Simplified Chinese for China). [Verify the APK](docs/guide.md#verify-the-apk). RC2 users can install over the existing app. RC1 users must install separately and grant Shizuku access again.

APK SHA-256 `d10ad6ff7d11148d83203bebc1eb94fdd7ef244ca02412de581a8796d9986879`

## Requirements

- Android 15 or later (API 35), primary user only (user 0).
- Both ChatGPT (`com.openai.chatgpt`) and Muse (`com.facebook.aura`) from trusted sources. Their signing certificates and voice services must match the [supported builds](docs/guide.md#supported-assistant-builds).
- [Shizuku](https://shizuku.rikka.app/guide/setup/) running as Android shell (UID 2000) via wireless debugging. Root mode is unsupported. Shizuku authorization grants broad shell privileges. Authorize only a verified build and revoke access in Shizuku when you no longer need it.

Version 1.1.0 has not been tested on a device. RC2 device testing covered switching in both directions and simulated power-button long presses on a Chinese Xiaomi Civi 5 Pro (HyperOS OS4.0.3.0.XOICNXM, Android 17). Other devices and ROMs remain unverified.

## Quick start

1. In Android’s default digital assistant settings, note the original selection and choose ChatGPT or Muse.
2. Follow the Shizuku guide to pair on trusted Wi-Fi and start the service. Start Shizuku again after each reboot.
3. Verify and install the APK. Tap the installed app, grant Shizuku access if prompted, then tap again to switch.
4. Wait for confirmation. If the app times out or cannot confirm the result, check the default assistant in Settings before retrying.

## HyperOS power button and Super XiaoAI

The switcher changes the **Android default digital assistant**. HyperOS manages the **power-button shortcut** separately. To invoke ChatGPT or Muse with a long press, configure the system assistant action in HyperOS gesture shortcuts where available.

To restore the Super XiaoAI shortcut, open **Super XiaoAI → Wake-up methods → Power button wake-up**. Turn it on, then hold the power button for 0.5 seconds and release to check. This path was verified on the Civi 5 Pro above. To also restore Super XiaoAI as the system default, select it in Android’s default digital assistant settings or Xiaomi’s voice assistant settings. Menu names vary by ROM.

[How it works, troubleshooting and building from source](docs/guide.md) · [License](LICENSE) · [Third-party notices](THIRD_PARTY_LICENSES)
