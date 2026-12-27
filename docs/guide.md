# Android Assistant Switcher guide

[Project home](../README.md) · [简体中文](guide.zh-CN.md)

## Verify the APK

Version 1.1.0 keeps the [RC2](https://github.com/rootsongjc/android-assistant-switcher/releases/tag/v1.1-rc2) package `io.jimmysong.aitoggle` and signer, increasing versionCode from 3 to 4. These static checks support an in-place update. No upgrade was run. [RC1](https://github.com/rootsongjc/android-assistant-switcher/releases/tag/v1.1-rc1) uses a separate package and requires a fresh install of 1.1.0 with separate Shizuku authorization. Both apps control the same system role.

APK SHA-256 `d10ad6ff7d11148d83203bebc1eb94fdd7ef244ca02412de581a8796d9986879`

Save both files in one directory and use apksigner from Android SDK Build Tools. Install only if both checks pass and the signer certificate SHA-256 matches the fingerprint below.

```sh
shasum -a 256 -c SHA256SUMS
apksigner verify --verbose --print-certs Android-Assistant-Switcher-1.1.0.apk
```

`6cd818ff67f834354160ad2de76c768594e6d8a35817114b68b183658457965f`

## Supported assistant builds

| Assistant | Package | Voice service |
| --- | --- | --- |
| ChatGPT | com.openai.chatgpt | com.openai.feature.assistant.impl.AssistantVoiceInteractionService |
| Muse | com.facebook.aura | .assist.HatchVoiceInteractionService |

The signing fingerprints come from the publishers’ Digital Asset Links.

- com.openai.chatgpt · [ChatGPT](https://chatgpt.com/.well-known/assetlinks.json) · [OpenAI](https://platform.openai.com/.well-known/assetlinks.json)
  `b24f4bfbb3cf293f938703b9d87027c1102cc36dc4fa206910e08927db40473c`
- com.facebook.aura · [Muse](https://muse.ai/.well-known/assetlinks.json) · [Meta](https://agent.meta.ai/.well-known/assetlinks.json)
  `a16bbe0247a738bc8f09fef50d890dc177ec875a83a121f877329b1b89667e99`

Only builds with these signing certificates and matching components qualify. Re-signed, multi-signer or rotated builds and failed queries block switching pending review. Certificates cannot guarantee safe behavior or distribution.

## How it works

1. Tap the icon. If Shizuku asks for permission, grant it and tap again. A short-lived service running as Android shell reads the default assistant role for user 0.
2. If ChatGPT or Muse holds the role, the switcher checks both apps’ signing certificates and voice services. It reads the role again and stops if the checks fail or the holder changed.
3. The service asks Android to assign the role to the other app. It verifies the role, both assistant settings and the active voice service binding. If confirmation fails, check Settings and restore the previous assistant manually if needed. There is no automatic rollback.

HyperOS handles the power-button shortcut and invokes the configured assistant. the switcher does not handle the key or read screen contents.

```mermaid
flowchart TD
    A["Tap the icon"] --> B{"Shizuku authorized?"}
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

The current ASSISTANT role must belong to one of the two apps. Before writing, the switcher checks both current signing certificates and queries PackageManager for exactly one VoiceInteractionService per app. It checks package and class, installation, enabled and unsuspended status, export, android.permission.BIND_VOICE_INTERACTION and the voice-interaction-service XML root. Query errors or a changed role stop the operation. Checks cannot guarantee binding or prevent later changes.

After writing, it checks the role, assistant, voice_interaction_service and live binding. ROM output changes or app updates can break verification. **A timeout or missing confirmation may still mean the role changed.** Check Settings before retrying.

If you stop using the switcher, you can revoke its Shizuku access and uninstall it. Disable wireless debugging and remove pairing if no longer needed.

The same process ignores repeated taps for three seconds after an operation completes. If the icon fails to launch, try the system launcher. If you denied authorization, check whether Shizuku is running and review the app’s permissions in Shizuku. Revoke any temporary permission to install unknown apps after installation. Verify the APK source if Android reports a signing conflict.

### Installation and permissions

Installing the switcher adds a launcher icon. Granting Shizuku access gives it broad shell privileges. Neither step changes the default assistant or power shortcut. Each subsequent tap requests a switch between ChatGPT and Muse only. If Super XiaoAI is the default, the authorized switcher reports that the current assistant is neither Muse nor ChatGPT and makes no change. To start switching, first select one of the two manually.

All switchers share the same Android assistant role. Avoid running multiple switchers or changing Settings at the same time. Restart Shizuku after reboot. the switcher does not read screen contents or record audio. Check the invoked assistant’s own microphone and context permissions separately.

### Other settings you may have changed

- To restore a previous power-button action, select it in HyperOS gesture shortcuts. Before changing it, record the original value with `adb shell settings --user 0 get system long_press_power_key`. Use only the value saved from your device.
- Restore any app-specific background pop-up permissions you changed to their previous values. Revoking Shizuku access or uninstalling the switcher does not undo system settings.

## Device test coverage

For RC2 on the device listed in the README, launching through ADB MAIN / LAUNCHER switched Muse → ChatGPT → Muse. Each switch confirmed the role, both settings and the voice service binding. Simulated power-button long presses opened both assistants’ voice panels. The automated checks did not cover toast text, physical button presses, manual icon taps or reboot behavior. On the same device, a long press on the bottom edge still invoked Super XiaoAI, and the wake word worked both while locked and unlocked. The effect of Super XiaoAI’s wake-up setting on the default role and on restoring third-party button mappings remains unverified.

## Build from source

Tested with macOS Bash, JDK 21 (Temurin 21.0.8), SDK Platform 35 rev 2, Build Tools 35.0.0, curl, zip, unzip and shasum. Set ANDROID_HOME to the SDK root or supply BUILD_TOOLS and ANDROID_JAR as absolute paths.

```sh
./test.sh
./build.sh
```

Synthetic tests cover both directions, signer and service checks, exceptions, role changes, failed binding, recovery, other assistants and secondary users without a phone. The build verifies four Maven Central AARs against deps.sha256 and extracts classes.jar. Google Maven supplies checksum-verified AndroidX annotation 1.3.0 and R8 8.7.18 (D8) for build use only.

Compare classes.dex, AndroidManifest.xml, resources.arsc, res/drawable/icon.xml and assets/THIRD_PARTY_LICENSES inside Android-Assistant-Switcher-unsigned.apk. Timestamps and signing affect whole-file hashes.

For personal builds, add Build Tools to PATH. Keep the key outside the repository, enter passwords interactively, back it up securely and skip key generation on later builds.

```sh
keytool -genkeypair -alias toggle -keyalg RSA -keysize 3072 -validity 10000 -keystore "$HOME/ai-toggle.p12" -dname CN=PersonalToggle
apksigner sign --ks "$HOME/ai-toggle.p12" --out Android-Assistant-Switcher.apk Android-Assistant-Switcher-unsigned.apk
apksigner verify --verbose --print-certs Android-Assistant-Switcher.apk
shasum -a 256 Android-Assistant-Switcher.apk
```

Package io.jimmysong.aitoggle requires a matching signer for updates. To change signers, revoke access, uninstall the old build, install the new one and authorize again.

## License

See [LICENSE](../LICENSE). The APK includes [Shizuku API](https://github.com/RikkaApps/Shizuku-API) (dev.rikka.shizuku api, provider, shared and aidl 13.1.5, MIT). [THIRD_PARTY_LICENSES](../THIRD_PARTY_LICENSES) is embedded in APK assets. Shizuku Manager, the assistants and Android SDK are distributed separately.
