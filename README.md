<img src="assets/icon.svg" width="64" height="64" alt="">

# U Headphones

An Android app for fast, local Bluetooth control of Sony WH-series headphones without requiring an account or cloud app.

## Supported headphones

| Model | Protocol | Battery | Noise control & Ambient | Speak-to-Chat | Hardware verification |
| --- | --- | --- | --- | --- | --- |
| **WH-1000XM4** | MDR v1 | Yes | Yes (1–20 + Focus on voice) | Yes | Verified on Pixel 10 |
| **WH-1000XM3** | MDR v1 | Yes | Yes (1–20 + Focus on voice) | — | Protocol-verified (beta) |
| **WH-XB910N / WH-XB900N / WH-H910N / WH-CH710N** | MDR v1 | Yes | Yes (1–20 + Focus on voice) | — | Protocol-verified (beta) |
| **WH-1000XM5** | MDR v2 | Yes | Yes (1–20 + Focus on voice) | Yes | Protocol-verified (beta) |
| **WH-1000XM6** | MDR v2 | Yes | Yes (1–20 + Focus on voice) | Yes | Protocol-verified (beta) |
| **WH-CH720N** | MDR v2 | Yes | Yes (1–20 + Focus on voice) | — | Protocol-verified (beta) |
| **ULT WEAR (`WH-ULT900N`)** | MDR v2 | Yes | Yes (1–20 + Focus on voice) | — | Protocol-verified (beta) |

## Usage

1. Pair your Sony WH headphones in Android Bluetooth settings and grant **Nearby devices** access.
2. U Headphones syncs automatically on launch and reacts to Bluetooth disconnect/reconnect events. If more than one supported Sony WH headset is paired, tap the headset name in the top bar to switch between them.
3. Choose **Noise cancelling**, **Ambient**, or **Off** in the segmented control. The highlighted segment reflects the mode reported back by the headset.
4. When **Ambient** is active, adjust the level from `1` to `20` or toggle **Focus on voice** directly inside the Noise control panel. Models that support **Speak-to-Chat** display its toggle below.
5. Tap the two-tone swatch in the top bar to switch between **Red & Black**, **White & Black (dark)**, and **White & Black (light)** glass themes.

If Sony Sound Connect is holding the headset's control connection, close it before retrying.

## Build and test

Use JDK 17 and the Android SDK with Android 36, Build Tools 35.0.0, and Platform Tools. Set `JAVA_HOME` if Java is installed outside your `PATH` and `ANDROID_HOME` to the SDK directory.

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

To build a minified release APK:

```sh
./gradlew :app:assembleRelease
```

To sign the release APK, create a local `keystore.properties` file in the project root (ignored by git) with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`, or supply `SIGNING_STORE_FILE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, and `SIGNING_KEY_PASSWORD` as environment variables.

On the current development workstation, the SDK is at `~/Android/Sdk` and the JDK is at `~/.local/share/u-headphones/jdk-17`.

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk` and the release APK is at `app/build/outputs/apk/release/`. To install on a phone with authorised USB debugging:

```sh
"$ANDROID_HOME/platform-tools/adb" install -r app/build/outputs/apk/debug/app-debug.apk
```

## Credits & licenses

U Headphones communicates locally over Bluetooth RFCOMM using the Sony MDR v1 and v2 wire protocols documented by the open-source community:

- [Sony Device Center](https://github.com/marconvcm/sony-device-center) (MIT) — MDR v1/v2 protocol reference and WH-series device capability mappings.
- [SonyHeadphonesClient](https://github.com/Plutoberth/SonyHeadphonesClient) (MIT) — foundational MDR v1 framing and NC/ASM reverse-engineering.
- [Gadgetbridge](https://codeberg.org/Freeyourgadget/Gadgetbridge) (AGPL-3.0) — protocol behavior cross-check (no code copied).
- [Inter](https://github.com/rsms/inter) (SIL OFL-1.1) — bundled typeface.

See [LICENSE](LICENSE) (MIT) for U Headphones and [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) for complete notices and full third-party license texts.
