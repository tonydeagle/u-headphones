<p align="center">
  <img src="assets/banner.svg" alt="U Headphones — Local Bluetooth control for Sony WH headphones" width="100%">
</p>

<p align="center">
  <a href="https://github.com/tonydeagle/u-headphones/releases/latest">
    <img src="https://img.shields.io/github/v/release/tonydeagle/u-headphones?style=for-the-badge&label=Download&color=EA2836&labelColor=09090C" alt="Download latest release">
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-FFFFFF?style=for-the-badge&labelColor=09090C" alt="MIT License">
  </a>
  <img src="https://img.shields.io/badge/Android-12%2B-FFFFFF?style=for-the-badge&labelColor=09090C" alt="Android 12+">
  <img src="https://img.shields.io/badge/Network-Offline%20Only-FFFFFF?style=for-the-badge&labelColor=09090C" alt="Offline Only">
</p>

<p align="center">
  <a href="https://github.com/tonydeagle/u-headphones/releases/latest"><strong>Download signed APK (v1.0.0)</strong></a> ·
  <a href="#supported-headphones">Supported models</a> ·
  <a href="#build-from-source">Build from source</a> ·
  <a href="THIRD_PARTY_LICENSES.md">Credits &amp; licenses</a>
</p>

---

## Interface

Designed around a two-tone **Atmospheric Glass** aesthetic with frosted translucent surfaces, GPU-blurred ambient lighting, bundled **Inter** typography, and adaptive Android monochrome icons. Switch between **Red & Black**, **White & Black (Dark)**, and **White & Black (Light)** right from the top bar.

<p align="center">
  <img src="assets/themes-showcase.png" alt="U Headphones two-tone Atmospheric Glass themes: Red & Black, White & Black Dark, White & Black Light" width="100%">
</p>

## Why U Headphones

- **Completely private and offline** — declares zero internet permission, requires no account, and talks directly to your headset over local Bluetooth RFCOMM.
- **Instant hardware state** — auto-syncs on launch and reacts live when your headphones power off or reconnect over Bluetooth.
- **Tactile acoustic controls** — connected Noise cancelling / Ambient / Off control, inline Ambient level slider (`1–20`) with haptic step ticks, Focus on voice, and Speak-to-Chat on supported models.
- **Multi-headset ready** — stays clutter-free with one headset paired; when two or more supported Sony WH headsets are paired, tap the headset name in the header to switch.

## Supported headphones

| Model | Protocol | Battery | Noise control &amp; Ambient | Speak-to-Chat | Status |
| --- | --- | :---: | :---: | :---: | --- |
| **WH-1000XM4** | MDR v1 | Yes | Yes (`1–20` + Focus on voice) | Yes | Verified on Pixel 10 |
| **WH-1000XM3** | MDR v1 | Yes | Yes (`1–20` + Focus on voice) | — | Protocol-verified (beta) |
| **WH-XB910N / WH-XB900N / WH-H910N / WH-CH710N** | MDR v1 | Yes | Yes (`1–20` + Focus on voice) | — | Protocol-verified (beta) |
| **WH-1000XM5** | MDR v2 | Yes | Yes (`1–20` + Focus on voice) | Yes | Protocol-verified (beta) |
| **WH-1000XM6** | MDR v2 | Yes | Yes (`1–20` + Focus on voice) | Yes | Protocol-verified (beta) |
| **WH-CH720N** | MDR v2 | Yes | Yes (`1–20` + Focus on voice) | — | Protocol-verified (beta) |
| **ULT WEAR (`WH-ULT900N`)** | MDR v2 | Yes | Yes (`1–20` + Focus on voice) | — | Protocol-verified (beta) |

## Quick start

1. Install the latest signed APK from [Releases](https://github.com/tonydeagle/u-headphones/releases/latest) (Android 12 / API 31+).
2. Pair your Sony WH headphones in Android Bluetooth settings and grant **Nearby devices** access.
3. Open **U Headphones** — battery, listening mode, and headset settings sync automatically.

> **Note:** If Sony Sound Connect is holding the headset's control connection, close it before syncing.

## Build from source

<details>
<summary>Requirements, commands, and release signing</summary>

Use JDK 17 and the Android SDK with Android 36, Build Tools 35.0.0, and Platform Tools. Set `JAVA_HOME` if Java is outside your `PATH` and `ANDROID_HOME` to the SDK directory.

```sh
# Run protocol unit tests, debug APK, and lint
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug

# Build a minified release APK
./gradlew :app:assembleRelease
```

To sign the release APK, create a git-ignored `keystore.properties` in the project root with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`, or pass `SIGNING_STORE_FILE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, and `SIGNING_KEY_PASSWORD` as environment variables.

Install over USB debugging:

```sh
"$ANDROID_HOME/platform-tools/adb" install -r app/build/outputs/apk/release/app-release.apk
```

</details>

## Credits &amp; licenses

U Headphones implements the Sony Bluetooth MDR v1 and v2 wire protocols independently in Kotlin, researched and cross-checked with gratitude against:

- **[Sony Device Center](https://github.com/marconvcm/sony-device-center)** (MIT) — MDR v1/v2 protocol reference and WH-series device capability mappings.
- **[SonyHeadphonesClient](https://github.com/Plutoberth/SonyHeadphonesClient)** (MIT) — foundational MDR v1 framing and NC/ASM reverse-engineering.
- **[Gadgetbridge](https://codeberg.org/Freeyourgadget/Gadgetbridge)** (AGPL-3.0) — protocol behavior cross-check (no source code copied).
- **[Inter](https://github.com/rsms/inter)** (SIL OFL-1.1) — bundled variable typeface.

Licensed under the **[MIT License](LICENSE)**. See [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) for full third-party notices and license texts.
