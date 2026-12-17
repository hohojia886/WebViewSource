**English** | [繁體中文](README.md)

# WebViewSource

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Build APK](https://github.com/hohojia886/WebViewSource/actions/workflows/build-apk.yml/badge.svg)](https://github.com/hohojia886/WebViewSource/actions/workflows/build-apk.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-3DDC84.svg)

A modern, lightweight Android webpage HTML source inspector and structure extractor built with **Jetpack Compose & Material 3**. Enter any URL or share a page directly from your mobile browser to inspect syntax-highlighted HTML, toggle scripts/styles, fold elements interactively, and copy the **currently visible tag skeleton** with a single tap.

Designed to be **fork-friendly**: no signing secrets or local IDE required—anyone can fork this repository, trigger a GitHub Actions cloud build signed automatically with a debug key, download the APK, and install it on their own phone via ADB.

---

## Features

- **Material 3 UI & Dynamic Color**
  - Full **Edge-to-Edge** layout, IME-safe padding, and light/dark themes.
  - Automatic **Material You Dynamic Color** on Android 12+ with high-contrast syntax highlighting themes for both light and dark modes.
  - Bilingual UI (**English** & **Traditional Chinese**) following the device locale.
- **Virtualized High-Performance Code Viewer**
  - Pure Kotlin DOM tree engine paired with `LazyColumn` rendering, line-number gutter, and text selection (`SelectionContainer`).
  - Live page metadata summary in the top bar (HTTP status code, payload size, visible line count, and load duration).
- **Interactive Folding & Display Toggles**
  - **Tap-to-Fold**: Tap any collapsible opening tag or its gutter chevron to collapse/expand that subtree.
  - **Collapse All**: Folds inner containers while keeping `<html>`, `<head>`, and `<body>` expanded for easy navigation.
  - **Script / CSS Filters**: Instantly show or hide `<script>` and `<style>` blocks.
  - **Wrap Toggle**: Switch smoothly between word-wrapped lines and synchronized horizontal scrolling.
  - **Ignore SSL**: Optional trust-all mode for self-signed/staging hosts, with a one-tap recovery button when SSL validation fails.
- **One-Click Copy Visible Tag Structure (No Text Content)**
  - Tap the **Copy Structure** button to copy only the HTML tag skeleton currently visible on screen:
    - Automatically omits all plain text (`TextNode`), inline script/style bodies (`DataNode`), and HTML comments.
    - Respects current `Script` and `CSS` filter states: unchecked tags are completely omitted; checked tags keep their clean tag shell (e.g., `<script></script>`).
    - Respects collapsed nodes: folded elements export compactly as `<div class="...">...</div>` without expanding hidden children.
    - Properly formats HTML5 void elements (`<meta>`, `<link>`, `<br>`, `<img>`, etc.) without spurious closing tags.
- **Browser Share Integration**
  - Supports Android `ACTION_SEND` (`text/plain`), letting you share any link from your mobile browser directly into WebViewSource.
- **Original "Code Lens" Vector Icon**
  - Adaptive vector launcher icon combining `</>` brackets with a camera/eye lens motif, including Android 13+ monochrome themed icon support and Android 7.0+ vector compatibility.

---

## Why Self-Build & Install via ADB?

Under **Google's Android Developer Verification policy** (enforced starting September 2026 in initial pilot regions and expanding globally in 2027+), certified Android devices require apps distributed via general sideloading channels to come from verified developer identities with registered package names and signing-key fingerprints, or face strict multi-step warning screens.

However, Google explicitly preserves developer workflows:

> **Apps installed through Android Debug Bridge (`adb install`) are exempt from developer identity verification checks.**

By combining a personal GitHub Fork + GitHub Actions + ADB, any user can:
1. Inspect the open-source code and fork it into their own repository.
2. Compile the APK in the cloud for free (no Android Studio installation needed).
3. Install their self-built APK directly onto their phone using `adb`.

---

## Cloud Build Without an IDE (Fork + GitHub Actions)

When GitHub Actions runs `./gradlew assembleDebug` (or `./gradlew assembleRelease` when no custom release keystore secrets are set), **Android Gradle Plugin automatically generates an ephemeral debug keystore inside the VM and signs the APK**. No secrets or committed `.keystore` files are needed.

### Step-by-Step

1. **Fork this repository**
   Click **Fork** at the top-right corner of this GitHub repository.
2. **Enable GitHub Actions**
   Open the **Actions** tab in your fork and click **"I understand my workflows, go ahead and enable them"** (GitHub disables workflows by default on new forks).
3. **Run the Build Workflow**
   - Pushing to `main`, pushing a `v*` tag, or triggering manually **automatically compiles both `release` and `debug` APKs together** and publishes them under a single Tag and GitHub Release:
     - **`web-view-source-v2.0.0-b<run_number>-release.apk`**: R8-minified and smaller (recommended for daily use; automatically signed with the VM debug key).
     - **`web-view-source-v2.0.0-b<run_number>-debug.apk`**: Debuggable build for testing.
   - To trigger manually, select **`Build APK`** from the left sidebar and click **`Run workflow`** (`create_release` is `true` by default, creating tag `v2.0.0-b<run_number>` and its Release).
4. **Download Your APK**
   - **Releases page (recommended)**: Download `-release.apk` or `-debug.apk` directly from your fork's **Releases** page (if Release creation returns a 403 permission error on a fork, check **Settings → Actions → General → Workflow permissions → Read and write permissions**).
   - **Artifacts**: Or download `web-view-source-v2.0.0-b<run_number>-apks.zip` from **Artifacts** at the bottom of the completed workflow run.

> [!NOTE]
> **Ephemeral Debug Key & Upgrades**
> Because no keystore is stored in the repository, each GitHub Actions run signs the APKs with a fresh temporary debug key. Before installing a newer cloud build over an older cloud build on your phone, uninstall the previous build first (`adb uninstall com.mydroidtools.webviewsource`) to avoid `INSTALL_FAILED_UPDATE_INCOMPATIBLE`.

---

## Installing on Your Phone via ADB

### 1. Enable USB Debugging on Your Phone

1. Open **Settings** → **About phone** (or **Software information**).
2. Tap **Build number** 7 times until *"You are now a developer!"* appears.
3. Go to **Settings** → **System** → **Developer options**.
4. Enable **USB debugging** (or **Wireless debugging** on Android 11+ for cable-free installation).

### 2. Install Android Platform Tools (`adb`) on Your Computer

- **Windows**
  ```powershell
  winget install Google.PlatformTools
  ```
  Or download the official ZIP from [Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools).
- **macOS**
  ```bash
  brew install --cask android-platform-tools
  ```
- **Linux (Ubuntu / Debian)**
  ```bash
  sudo apt update && sudo apt install -y adb
  ```

### 3. Connect & Install

#### Option A: USB Cable

```bash
# 1. Verify connection (approve the prompt on your phone if asked; status should say "device")
adb devices

# 2. Install the APK (recommended: -release.apk; replace <run_number> with your build number)
adb install web-view-source-v2.0.0-b<run_number>-release.apk
```

#### Option B: Wireless Debugging (Android 11+, Same Wi-Fi)

1. On your phone, open **Developer options** → **Wireless debugging** → **Pair device with pairing code**.
2. Pair and connect from your terminal:
   ```bash
   adb pair <PHONE_IP>:<PAIRING_PORT>
   # Enter the 6-digit pairing code shown on your phone

   adb connect <PHONE_IP>:<CONNECT_PORT>
   adb install web-view-source-v2.0.0-b<run_number>-release.apk
   ```

#### Troubleshooting

- **`INSTALL_FAILED_UPDATE_INCOMPATIBLE`**: An older build with a different temporary debug signature is already installed. Uninstall it first:
  ```bash
  adb uninstall com.mydroidtools.webviewsource
  adb install web-view-source-v2.0.0-b<run_number>-release.apk
  ```
- **`unauthorized`**: Unplug and reconnect the USB cable (or toggle USB debugging) and tap **Allow** on the phone prompt.

---

## Local Build & Testing

Requires JDK 17+ and Android SDK (including `compileSdk = 37`):

```bash
# Run JVM unit tests
./gradlew testDebugUnitTest

# Build Debug APK (app/build/outputs/apk/debug/app-debug.apk)
./gradlew assembleDebug

# Build Release APK (R8 enabled; falls back to debug signing when release env vars are unset)
./gradlew assembleRelease
```

On Windows PowerShell, use `.\gradlew.bat`.

> **Optional Custom Release Signing**
> To sign `assembleRelease` with your own keystore locally, set `RELEASE_KEYSTORE_PATH`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, and `RELEASE_KEY_PASSWORD` in your environment. Never commit keystore files to public repositories.

---

## Architecture & Tech Stack

```text
app/src/main/java/com/mydroidtools/webviewsource/
├── MainActivity.kt               # ComponentActivity, Edge-to-Edge & ACTION_SEND URL intake
├── data/
│   ├── SourceRepository.kt       # Fetch contract & URL normalization
│   └── OkHttpSourceRepository.kt # Cancelable OkHttp client with strict & opt-in Ignore-SSL modes
├── domain/                       # Pure Kotlin (zero Android dependencies, unit-tested)
│   ├── HtmlNodeModel.kt          # Immutable DOM model & HTML5 void element set
│   ├── HtmlTreeParser.kt         # Jsoup parser & precomputed fold index builder
│   ├── HtmlDisplayFormatter.kt   # Syntax-tokenized LazyColumn line builder
│   └── HtmlStructureExporter.kt  # Visible tag-skeleton exporter (omits text, data & comments)
└── ui/
    ├── theme/                    # Material 3 Dynamic Color & light/dark syntax palettes
    └── main/                     # MainViewModel (StateFlow UDF), MainScreen & Compose components
```

- **Language & SDK**: Kotlin 2.5, Java 17, Min SDK 24 (Android 7.0), Target SDK 36, Compile SDK 37
- **UI**: Jetpack Compose, Material 3 (Dynamic Color + Edge-to-Edge)
- **Libraries**: OkHttp 5, Jsoup 1.24, Kotlin Coroutines & Flow

---

## License

This project is licensed under the **GNU General Public License v3.0 (GPLv3)** — see the [LICENSE](LICENSE) file for the full text.
