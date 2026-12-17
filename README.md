[English](README.en.md) | **繁體中文**

# WebViewSource

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Build APK](https://github.com/hohojia886/WebViewSource/actions/workflows/build-apk.yml/badge.svg)](https://github.com/hohojia886/WebViewSource/actions/workflows/build-apk.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-3DDC84.svg)

一款採用 **Jetpack Compose + Material 3** 打造的輕量級 Android 網頁原始碼檢視與結構擷取工具。輸入網址或從手機瀏覽器分享連結，即可檢視語法高亮的 HTML 原始碼、即時篩選與摺疊標籤，並一鍵複製「目前所見的純標籤架構」。

本專案專為 **「Fork 即編譯」** 與 **個人開發測試** 設計：免配置私密金鑰（Keystore Secrets）、免在電腦安裝 Android Studio，直接在 GitHub 網頁點選 Actions 即可免費產出已自動套用 Debug Key 簽章的 APK，並透過 ADB 安裝到自己的手機。

---

## 功能特色

- **Material 3 現代化介面與動態配色**
  - 完整支援 **Edge-to-Edge** 全螢幕延伸、鍵盤安全間距與深淺色主題切換。
  - Android 12+ 自動套用系統 **Material You Dynamic Color**，並搭配專為程式碼檢視調校的高對比語法高亮配色。
  - 支援 **繁體中文 / English** 雙語介面，隨系統語言自動切換。
- **高效能虛擬化程式碼檢視器**
  - 以純 Kotlin DOM 引擎解析 HTML，搭配 `LazyColumn` 虛擬化渲染、行號邊欄與文字選取（`SelectionContainer`）。
  - 頂部即時顯示頁面狀態摘要（HTTP 狀態碼、位元組大小、可見行數與載入耗時）。
- **互動式標籤摺疊與顯示控制**
  - **點擊摺疊**：點擊任意含有子元素的標籤或左側箭頭圖示，即可即時摺疊／展開該節點。
  - **全部摺疊（Collapse All）**：一鍵收合內層元素，同時保留 `<html>`、`<head>`、`<body>` 骨架展開以便導覽。
  - **Script / CSS 篩選**：即時顯示或隱藏 `<script>` 與 `<style>` 區塊。
  - **自動換行（Wrap）**：在「自動換行」與「同步水平捲動」兩種檢視模式間流暢切換。
  - **忽略 SSL（Ignore SSL）**：供測試自簽憑證或內網開發環境使用；遭遇 SSL 握手失敗時會顯示一鍵切換重試按鈕。
- **一鍵複製目前所見的標籤結構（不含文字內容）**
  - 點擊右下角 **「複製結構」** 按鈕，僅匯出當前畫面上可見的 HTML 標籤骨架：
    - 自動略過所有純文字內容（`TextNode`）、內嵌腳本／樣式本文（`DataNode`）與 HTML 註解。
    - 嚴格同步目前的 `Script`、`CSS` 勾選狀態：取消勾選即完全排除對應標籤；已勾選則保留精簡標籤外殼（如 `<script></script>`）。
    - 嚴格同步摺疊狀態：已摺疊節點輸出為 `<div class="...">...</div>`，不會展開隱藏的子結構。
    - 正確處理 HTML5 空元素（如 `<meta>`、`<link>`、`<br>`、`<img>` 等不會多出結尾標籤）。
- **瀏覽器分享整合**
  - 支援從手機瀏覽器點擊「分享」並選擇 **WebViewSource**，自動擷取網址並載入原始碼。
- **原創「Code Lens」向量圖示**
  - 專為本專案設計的 Adaptive Vector Icon（`</>` 標籤融合視窗鏡頭意象），支援 Android 13+ 單色主題化圖示與 Android 7.0+ 向量相容。

---

## 為何推薦自行編譯並透過 ADB 安裝？

因應 **Google 最新 Android 開發者實名驗證政策（Android Developer Verification）**，自 2026 年 9 月底起在首批試點地區啟動、並於 2027 年逐步推展至全球認證 Android 裝置，未完成開發者身分登記與簽章指紋註冊的一般側載（Sideload）APK，在手機上直接點擊安裝將面臨嚴格的風險警告或進階阻擋流程。

然而，Google 官方明確保留了開發與測試通道的豁免權：

> **透過 Android Debug Bridge（`adb install`）安裝應用程式不受開發者實名驗證限制。**

因此，對重視隱私與開源透明度的使用者而言，最佳的使用方式是：
1. **在自己的 GitHub 帳號 Fork 本專案**（不需在電腦安裝龐大的 Android Studio）。
2. **透過 GitHub Actions 雲端虛擬機自動編譯並套用臨時 Debug Key 簽章**，確保每一行程式皆來自您親自檢視與觸發建置的原始碼。
3. **下載 APK 後透過 `adb install` 指令直接安裝到自己的手機**。

---

## 免安裝開發環境：Fork + GitHub Actions 一鍵雲端編譯

GitHub 虛擬機在執行 `./gradlew assembleDebug`（以及未設定自訂金鑰時的 `./gradlew assembleRelease`）時，**Android Gradle Plugin 會直接在虛擬機內自動產生臨時的 Debug Keystore 完成簽章**，因此本專案不需要任何 `Secrets` 或提前上傳 `.keystore` 檔案。

### 操作步驟

1. **Fork 本專案**
   點擊本頁右上角的 **Fork** 按鈕，將專案複製到您自己的 GitHub 帳號。
2. **啟用 GitHub Actions**
   進入您 Fork 後的 Repository，點擊上方 **Actions** 分頁。GitHub 預設會暫停 Fork 專案的工作流程，請點擊綠色按鈕 **"I understand my workflows, go ahead and enable them"**。
3. **觸發雲端編譯**
   - 推送程式碼至 `main`、建立 `v*` 版本標籤，或手動觸發皆會**同時自動編譯 `release` 與 `debug` 兩個版本**並一併發佈 GitHub Release 與 Tag：
     - **`web-view-source-v2.0.0-b<run_number>-release.apk`**：啟用 R8 壓縮混淆、體積更小（推薦日常使用，同樣自動套用虛擬機 Debug Key）。
     - **`web-view-source-v2.0.0-b<run_number>-debug.apk`**：完整除錯版本（方便開發測試）。
   - 若要手動觸發，請在左側清單選擇 **`Build APK`** → 點擊右側 **`Run workflow`**（預設 `create_release` 為 `true`，會自動建立 `v2.0.0-b<run_number>` Tag 與 Release）。
4. **下載 APK**
   - **Releases 頁面（推薦）**：直接前往您專案右側 **Releases** 頁面同時下載 `-release.apk` 或 `-debug.apk`（若為自建 Fork 且出現權限不足 403，請檢查 **Settings → Actions → General → Workflow permissions** 是否設為 **Read and write permissions**）。
   - **Artifacts**：亦可點入該次綠色打勾的執行紀錄 → 拉到最下方 **Artifacts** → 下載 `web-view-source-v2.0.0-b<run_number>-apks.zip` 解壓縮取得兩個 `.apk`。

> [!NOTE]
> **關於 GitHub 虛擬機臨時 Debug Key 的覆蓋安裝提醒**
> 由於倉庫內不存放固定金鑰，每次 GitHub Actions 雲端編譯都會在虛擬機產生一把**全新的臨時 Debug Key**。當您日後想安裝新編譯的 APK 時，請先在電腦執行 `adb uninstall com.mydroidtools.webviewsource` 移除舊版，再安裝新版即可（否則 Android 會因前後簽章不同而回報 `INSTALL_FAILED_UPDATE_INCOMPATIBLE`）。

---

## 透過 ADB 命令安裝到手機

### 步驟一：在手機開啟「USB 偵錯」

1. 開啟手機 **設定** → **關於手機**（部分品牌位於「軟體資訊」）。
2. 連續點擊 **版本號碼（Build number）** 7 次，直到畫面提示「您已成為開發人員」。
3. 返回設定 → 進入 **系統** → **開發人員選項**（Developer options）。
4. 開啟 **USB 偵錯（USB debugging）**。
   - *選用（免傳輸線）*：Android 11 以上裝置可在同一頁面開啟 **無線偵錯（Wireless debugging）**。

### 步驟二：在電腦安裝 ADB（Android Platform Tools）

擇一平台執行以下指令或下載官方套件：

- **Windows**
  - 使用 Winget 一鍵安裝：
    ```powershell
    winget install Google.PlatformTools
    ```
  - 或前往 [Android SDK Platform-Tools 官方下載頁](https://developer.android.com/tools/releases/platform-tools) 下載 ZIP 解壓縮，在該資料夾內開啟終端機。
- **macOS**
  ```bash
  brew install --cask android-platform-tools
  ```
- **Linux (Ubuntu / Debian)**
  ```bash
  sudo apt update && sudo apt install -y adb
  ```

### 步驟三：連接手機並執行安裝指令

#### 方式 A：USB 傳輸線安裝（推薦）

1. 用 USB 傳輸線將手機接上電腦，手機畫面若跳出「允許 USB 偵錯嗎？」請勾選一律允許並點選 **允許**。
2. 在電腦終端機確認裝置已連線（狀態應顯示為 `device`，而非 `unauthorized`）：
   ```bash
   adb devices
   ```
3. 切換到下載 APK 的目錄並安裝（以下載到的實際檔名為準，推薦使用 `-release.apk`）：
   ```bash
   adb install web-view-source-v2.0.0-b<run_number>-release.apk
   ```
   畫面出現 `Success` 即代表安裝完成！

#### 方式 B：無線 ADB 安裝（Android 11+，免接線）

確保電腦與手機連在**同一個 Wi-Fi 網路**：
1. 手機開啟 **開發人員選項** → 點入 **無線偵錯** → 點選 **使用配對碼配對裝置**，記下畫面顯示的 `IP:配對連接埠` 與 6 位數配對碼。
2. 電腦執行配對：
   ```bash
   adb pair <手機IP>:<配對連接埠>
   ```
   輸入 6 位數配對碼。
3. 查看手機「無線偵錯」主畫面上方顯示的 `IP:連線連接埠`（注意這個 Port 與剛才配對用的不同），執行連線並安裝：
   ```bash
   adb connect <手機IP>:<連線連接埠>
   adb install web-view-source-v2.0.0-b<run_number>-release.apk
   ```

#### 常見錯誤排解

- **`INSTALL_FAILED_UPDATE_INCOMPATIBLE`**：手機上已存在不同簽章的舊版（例如前一次雲端編譯的版本）。請先解除安裝後再重裝：
  ```bash
  adb uninstall com.mydroidtools.webviewsource
  adb install web-view-source-v2.0.0-b<run_number>-release.apk
  ```
- **`unauthorized`**：拔插 USB 線或關閉重開手機的「USB 偵錯」，並在手機上點選允許偵錯授權。

---

## 本地自行編譯與測試

若您的電腦已安裝 JDK 17+ 與 Android SDK（含 `compileSdk = 37`），可直接透過 Gradle Wrapper 進行本地建置與測試：

```bash
# 執行全部 JVM 單元測試
./gradlew testDebugUnitTest

# 編譯 Debug APK（輸出位於 app/build/outputs/apk/debug/app-debug.apk）
./gradlew assembleDebug

# 編譯 Release APK（啟用 R8 混淆壓縮；未設定環境變數時自動套用 debug key）
./gradlew assembleRelease
```

Windows PowerShell 請使用 `.\gradlew.bat`。

> **進階：使用自己的 Release Keystore 本地簽章**
> 若希望在本地或私人環境固定簽章以保留覆蓋升級能力，可設定以下四個環境變數後再執行 `assembleRelease`（切勿將 `.keystore` 提交至公開版本庫）：
> `RELEASE_KEYSTORE_PATH`、`RELEASE_KEYSTORE_PASSWORD`、`RELEASE_KEY_ALIAS`、`RELEASE_KEY_PASSWORD`

---

## 架構與技術棧

```text
app/src/main/java/com/mydroidtools/webviewsource/
├── MainActivity.kt               # ComponentActivity、Edge-to-Edge 與分享 Intent 接收
├── data/
│   ├── SourceRepository.kt       # 網頁抓取契約與 URL 正規化
│   └── OkHttpSourceRepository.kt # OkHttp 非同步請求、協程取消、安全／忽略 SSL 雙模式
├── domain/                       # 純 Kotlin 層（零 Android 依賴，完整單元測試覆蓋）
│   ├── HtmlNodeModel.kt          # 不可變 DOM 節點模型與 Void Elements 定義
│   ├── HtmlTreeParser.kt         # Jsoup DOM 解析與摺疊索引建構
│   ├── HtmlDisplayFormatter.kt   # 語法高亮 Token 與 LazyColumn 虛擬化行模型
│   └── HtmlStructureExporter.kt  # 一鍵複製「唯可見標籤結構」引擎
└── ui/
    ├── theme/                    # Material 3 主題、Dynamic Color 與深淺色語法配色
    └── main/                     # MainViewModel (StateFlow UDF)、MainScreen 與 Compose 元件
```

- **語言與平台**：Kotlin 2.5、Java 17、Min SDK 24（Android 7.0）、Target SDK 36、Compile SDK 37
- **UI 框架**：Jetpack Compose、Material 3（Dynamic Color + Edge-to-Edge）
- **核心函式庫**：OkHttp 5、Jsoup 1.24、Kotlin Coroutines & Flow

---

## 授權條款

本專案依據 **GNU General Public License v3.0（GPLv3）** 釋出，完整授權條文請參閱 [LICENSE](LICENSE)。您可以自由使用、研究、修改並依據相同條款散佈本軟體與衍生作品。
