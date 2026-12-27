# AI Toggle

English · [简体中文](README.zh-CN.md)

Tap **AI Toggle RC2** on your home screen to switch the default Android assistant between ChatGPT and Muse. This independent project is unaffiliated with either vendor.

## Download and verify

[v1.1-rc2](https://github.com/rootsongjc/android-assistant-switcher/releases/tag/v1.1-rc2) · [AI-Toggle-1.1-rc2.apk](https://github.com/rootsongjc/android-assistant-switcher/releases/download/v1.1-rc2/AI-Toggle-1.1-rc2.apk) · [SHA256SUMS](https://github.com/rootsongjc/android-assistant-switcher/releases/download/v1.1-rc2/SHA256SUMS)

RC2 uses `io.jimmysong.aitoggle`. It can coexist with [RC1](https://github.com/rootsongjc/android-assistant-switcher/releases/tag/v1.1-rc1) (`io.github.rootsongjc.aitoggle`) but cannot update it in place. Grant Shizuku access separately to RC2. Both versions change the same system role.

APK SHA-256 `a113d7d8c143d28e54fee2b6230eb0ef888d362e26a7322d97fcfdfed4895fd7`

This is a prerelease. Save both files in one directory and use apksigner from Android SDK Build Tools. Install only if both checks pass and the signer certificate SHA-256 matches the fingerprint below.

```sh
shasum -a 256 -c SHA256SUMS
apksigner verify --verbose --print-certs AI-Toggle-1.1-rc2.apk
```

`6cd818ff67f834354160ad2de76c768594e6d8a35817114b68b183658457965f`

## Requirements and test coverage

Android 15+ (API 35), primary user 0 only. On one Chinese Xiaomi Civi 5 Pro (HyperOS OS4.0.3.0.XOICNXM, Android 17), launching RC2 via ADB MAIN / LAUNCHER switched Muse → ChatGPT → Muse. The role, both settings and service binding matched each time. Simulated power-button long presses opened both voice panels. Jimmy also reported normal use. The automated run did not verify toast text, physical button presses, manual icon taps or reboot behavior. Other devices remain untested.

Install both apps from trusted sources. In Settings, find the default digital assistant, note the original selection and select either app. Check the package, especially for Muse. Both apps must match the signing certificates below.

| Assistant | Package | Voice service |
| --- | --- | --- |
| ChatGPT | com.openai.chatgpt | com.openai.feature.assistant.impl.AssistantVoiceInteractionService |
| Muse | com.facebook.aura | .assist.HatchVoiceInteractionService |

## Setup and use

1. Follow the [Shizuku guide](https://shizuku.rikka.app/guide/setup/) to pair and start Shizuku over wireless debugging on trusted Wi-Fi. Only shell UID 2000 works. Root mode is rejected. **Restart Shizuku after every reboot** and pair again if needed. Keep system protections enabled.
2. Install the verified APK. Revoke any temporary permission to install unknown apps afterward. Investigate signature conflicts before proceeding.
3. Tap AI Toggle RC2. Shizuku grants broad shell access, so authorize only a trusted build. Tap again after granting access to switch. Manage denials and revoke access in Shizuku.
4. Wait for the confirmation message and automatic return. The same process ignores taps for three seconds after completion. To launch ChatGPT or Muse on HyperOS, configure the power-button long press separately in gesture shortcuts to invoke the system assistant. Options vary by ROM. AI Toggle leaves button mappings unchanged.

## How it works

1. Tap the icon. If Shizuku asks for permission, grant it and tap again. A short-lived service running as Android shell reads the default assistant role for user 0.
2. If ChatGPT or Muse holds the role, AI Toggle checks both apps’ signing certificates and voice services. It reads the role again and stops if the checks fail or the holder changed.
3. The service asks Android to assign the role to the other app. It verifies the role, both assistant settings and the active voice service binding. If confirmation fails, check Settings and restore the previous assistant manually if needed. There is no automatic rollback.

HyperOS handles the power-button shortcut and invokes the configured assistant. AI Toggle does not handle the key or read screen contents.

```mermaid
flowchart TD
    A["Tap AI Toggle"] --> B{"Shizuku authorized?"}
    B -->|No| C["Grant access and tap again"]
    C --> A
    B -->|Yes| D["Read current assistant"]
    D --> E{"Supported role, both signers and services valid?"}
    E -->|No| F["Stop without writing"]
    E -->|Yes| G["Recheck role and request switch if unchanged"]
    G --> H{"Role, settings and binding confirmed?"}
    H -->|Yes| I["Done"]
    H -->|No| J["Check Settings and restore if needed"]
    K["Long press power key"] --> L["HyperOS shortcut configured separately"]
    L --> M["Invoke current assistant"]
```

## Permissions and failed switches

The app requests only Shizuku API_V23, with no network permission or boot receiver. The launcher must hold MANAGE_ACTIVITY_TASKS and send MAIN / LAUNCHER without data. Some third-party launchers may fail. INTERACT_ACROSS_USERS_FULL protects the provider. The non-daemon service accepts one fixed operation and exits within about 30 seconds.

The current ASSISTANT role must belong to one of the two apps. Before writing, AI Toggle checks both current signing certificates and queries PackageManager for exactly one VoiceInteractionService per app. It checks package and class, installation, enabled and unsuspended status, export, android.permission.BIND_VOICE_INTERACTION and the voice-interaction-service XML root. Query errors or a changed role stop the operation. Checks cannot guarantee binding or prevent later changes.

After writing, it checks the role, assistant, voice_interaction_service and live binding. ROM output changes or app updates can break verification. **A timeout or missing confirmation may still mean the role changed.** Check Settings before retrying.

If you stop using AI Toggle, you can revoke its Shizuku access and uninstall it. Disable wireless debugging and remove pairing if no longer needed.

## Installation effects and restoring Super XiaoAI

**To bring back Super XiaoAI on the power button only**, open Super XiaoAI → Wake-up methods → Power button wake-up and turn it back on. Hold the power button for 0.5 seconds, then release it to verify that Super XiaoAI opens. Jimmy verified this on a Chinese Xiaomi Civi 5 Pro running HyperOS 4. There was no need to change the default digital assistant first, uninstall AI Toggle or run ADB commands. Other models and builds may differ.

**Only if you also want Super XiaoAI as the system default**, select it in the default digital assistant settings or Xiaomi’s voice assistant settings. Menu names vary by ROM. The power-button test did not establish whether the toggle changes the assistant role or whether turning it off restores a third-party shortcut.

### Installation and permissions

Installing AI Toggle adds a launcher icon. Granting Shizuku access gives it broad shell privileges. Neither step changes the default assistant or power shortcut. Each subsequent tap requests a switch between ChatGPT and Muse only. If Super XiaoAI is the default, the authorized switcher reports that the current assistant is neither Muse nor ChatGPT and makes no change. To start switching, first select one of the two manually.

All switchers share the same Android assistant role. Avoid running multiple switchers or changing Settings at the same time. Restart Shizuku after reboot. AI Toggle does not read screen contents or record audio. Check the invoked assistant’s own microphone and context permissions separately.

### Other settings you may have changed

- To restore a different previous power-button action, use HyperOS gesture shortcuts. Before changing it, record the output of `adb shell settings --user 0 get system long_press_power_key`. Only on the tested phone, the known original command was `adb shell settings --user 0 put system long_press_power_key launch_voice_assistant`. On other devices restore your own saved value. Do not copy this value across devices or overwrite global settings.
- Restore any app-specific background pop-up permissions you changed to their previous values. Revoking Shizuku access or uninstalling AI Toggle does not undo system settings.

On the tested Civi 5 Pro, Jimmy could still invoke Super XiaoAI by long-pressing the bottom edge of the screen and using its wake word both while locked and during normal unlocked use. This observation covers only those entry points on that build.

## Build from source

Tested with macOS Bash, JDK 21 (Temurin 21.0.8), SDK Platform 35 rev 2, Build Tools 35.0.0, curl, zip, unzip and shasum. Set ANDROID_HOME to the SDK root or supply BUILD_TOOLS and ANDROID_JAR as absolute paths.

```sh
./test.sh
./build.sh
```

Synthetic tests cover both directions, signer and service checks, exceptions, role changes, failed binding, recovery, other assistants and secondary users without a phone. The build verifies four Maven Central AARs against deps.sha256 and extracts classes.jar. Google Maven supplies checksum-verified AndroidX annotation 1.3.0 and R8 8.7.18 (D8) for build use only.

Compare classes.dex, AndroidManifest.xml, resources.arsc, res/drawable/icon.xml and assets/THIRD_PARTY_LICENSES inside AI-Toggle-unsigned.apk. Timestamps and signing affect whole-file hashes.

For personal builds, add Build Tools to PATH. Keep the key outside the repository, enter passwords interactively, back it up securely and skip key generation on later builds.

```sh
keytool -genkeypair -alias toggle -keyalg RSA -keysize 3072 -validity 10000 -keystore "$HOME/ai-toggle.p12" -dname CN=PersonalToggle
apksigner sign --ks "$HOME/ai-toggle.p12" --out AI-Toggle.apk AI-Toggle-unsigned.apk
apksigner verify --verbose --print-certs AI-Toggle.apk
shasum -a 256 AI-Toggle.apk
```

Package io.jimmysong.aitoggle requires a matching signer for updates. To change signers, revoke access, uninstall the old build, install the new one and authorize again.

## License

See [LICENSE](LICENSE). The APK includes [Shizuku API](https://github.com/RikkaApps/Shizuku-API) (dev.rikka.shizuku api, provider, shared and aidl 13.1.5, MIT). [THIRD_PARTY_LICENSES](THIRD_PARTY_LICENSES) is embedded in APK assets. Shizuku Manager, the assistants and Android SDK are distributed separately.

## Assistant signing certificates

On 2026-12-27 we checked the package names and SHA-256 fingerprints against the publishers’ Digital Asset Links over HTTPS and compared them with the installed certificates.

- com.openai.chatgpt · [ChatGPT](https://chatgpt.com/.well-known/assetlinks.json) · [OpenAI](https://platform.openai.com/.well-known/assetlinks.json)
  `b24f4bfbb3cf293f938703b9d87027c1102cc36dc4fa206910e08927db40473c`
- com.facebook.aura · [Muse](https://muse.ai/.well-known/assetlinks.json) · [Meta](https://agent.meta.ai/.well-known/assetlinks.json)
  `a16bbe0247a738bc8f09fef50d890dc177ec875a83a121f877329b1b89667e99`

Only builds with these signing certificates and matching components qualify. The installation store is unknown. Re-signed, multi-signer or rotated builds and failed queries block switching pending review. Certificates cannot guarantee safe behavior or distribution.
