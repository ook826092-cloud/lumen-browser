<div align="center">

<img src="icon-256.png" width="128" alt="Lumen 圖示" />

# Lumen · 流光

**一個 Safari 風格的 Android 瀏覽器，核心採用 Firefox 同款 GeckoView**

原生支援 Firefox 擴充套件（XPI / AMO）· 內建多執行緒下載與 BT · 影片圖文解析下載
網頁擷取匯出 Markdown / PDF / DOCX · PDF & EPUB 書櫃 · 7 種語言

[![Stars](https://img.shields.io/github/stars/ook826092-cloud/lumen-browser?style=flat-square&label=stars&color=f5c542)](https://github.com/ook826092-cloud/lumen-browser/stargazers)
[![Downloads](https://img.shields.io/github/downloads/ook826092-cloud/lumen-browser/total?style=flat-square&label=downloads&color=2ea44f)](https://github.com/ook826092-cloud/lumen-browser/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/ook826092-cloud/lumen-browser/build.yml?style=flat-square&label=build)](https://github.com/ook826092-cloud/lumen-browser/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](../LICENSE)
[![Min SDK](https://img.shields.io/badge/minSdk-26-green.svg)](#)
[![ABI](https://img.shields.io/badge/ABI-arm64--v8a-orange.svg)](#)

[简体中文](../README.md) · **繁體中文** · [English](README.en.md) · [Русский](README.ru.md) · [Français](README.fr.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [文件目錄](README.md)

</div>

---

## 這是什麼

Lumen（中文名「流光」）是一個從零開始寫的 Android 瀏覽器。它不是包著 WebView 的外殼，也沒有自己編譯 Chromium——核心直接用 Mozilla 官方釋出的 **GeckoView 預編譯 AAR**，也就是 Firefox for Android 用的同一個核心。

理由很實際：**Android 上只有 GeckoView 開箱就支援真正的瀏覽器擴充套件。** Chromium 不讓第三方 App 使用擴充介面，想支援 CRX 就得自己改核心，那是 100GB 磁碟、16GB 記憶體、8 到 10 小時的完整編譯，還要長期和上游對抗。GeckoView 這邊，Mozilla 已經把核心和擴充系統都編好給你了。

## 目前狀態

現在到 0.3.1：**能安裝、能開啟、能上網，資料不再遺失**。

| 模組 | 狀態 |
| --- | --- |
| GeckoView 核心接入、上一頁 / 下一頁 / 重新整理 / 多分頁 | ✅ 已完成 |
| 懸浮膠囊底欄 + 獨立分頁圓鈕 | ✅ 0.3.1 |
| 本機資料庫（Room / SQLite 六張表，書籤歷史引擎分頁日誌） | ✅ 0.3.1 |
| 日誌與備份底層（執行日誌、請求日誌、清理規則、zip 備份） | 🔵 底層完成，介面排 0.4.0 |
| UI 重構（網域頂欄、輸入態搜尋頁、分頁牆、閱讀模式） | 🟡 0.4.0 進行中，底欄已改四動作 |
| 擴充套件系統（AMO 商店 / 本機 XPI / CRX 轉換） | 🔵 轉換器已寫，待接線 |
| 下載器（多執行緒、斷點續傳、BT / 磁力） | ⬜ 排 0.5 |
| 影片 / 圖文解析下載（16 站起） | 🔵 骨架已寫 |
| 網頁擷取匯出 Markdown / PDF / DOCX | 🔵 模型已寫 |
| PDF / EPUB 書櫃 | ⬜ 排 0.6 |
| 翻譯（本機 Bergamot） | ⬜ 排 0.6 |
| 內建搜尋引擎（Bing / Google / DuckDuckGo / Ecosia / 百度 / Yandex） | ✅ 6 個，可切換 |
| 多語言（英 / 簡中 / 繁中 / 俄 / 法 / 日 / 韓） | 🟡 7 種介面文案已接入 |
| 密碼管理員（本機加密保險箱 + 系統自動填入） | ⬜ 排 0.7 |

圖例：⬜ 未開始 · 🟡 進行中 · 🔵 部分完成 · ✅ 已完成

## 為什麼是 GeckoView，不是 Chromium

| | GeckoView | Chromium（Android） |
| --- | --- | --- |
| 有沒有預編譯核心 | **有**，官方 AAR，一行依賴 | 沒有現成函式庫，只有完整 App |
| App 能不能裝擴充 | **能**，`AddonManager` + `mozAddonManager` 原生支援 | 不能，連 Chrome 自己都不給 |
| 自己編一次的成本 | 0 | 100GB 磁碟 / 16GB 記憶體 / 8–10 小時 |
| 套件大小 | arm64 單一 ABI 約 60–70MB | 同等或更大 |

CEF 是桌面方案，只支援 Windows / macOS / Linux，Android 上沒有。Crosswalk 早已封存，騰訊 X5 是閉源外殼。所以在 Android 上要走「真擴充」，GeckoView 是唯一務實的選擇。

## 技術棧

| 層 | 選型 |
| --- | --- |
| 核心 | GeckoView `161.0.20261130185826`（arm64-v8a） |
| UI | Jetpack Compose + Material 3 |
| 架構 | 單 Activity + ViewModel + Repository |
| 網路 | OkHttp 5 |
| HTML 解析 | jsoup |
| 下載 | OkHttp 多執行緒 + 斷點續傳；BT 走 jlibtorrent |
| PDF 渲染 | 系統 PdfRenderer（P1 以 PDFium 補文字層） |
| EPUB / MOBI / FB2 / CBZ | foliate-js（GeckoView 內部頁面） |
| PDF 產生 | PdfBox-Android |
| 掃碼 | ZXing |
| OCR | Tesseract |
| 翻譯 | Bergamot（本地 WASM，MPL-2.0） |
| 建置 | GitHub Actions，只出 release，不出 debug |

## 目錄結構

```
app/src/main/java/com/lumen/browser/
├── MainActivity.kt          單 Activity 入口
├── browser/                 GeckoView 封裝、工作階段管理、UI
├── core/
│   ├── Models.kt            全領域模型（下載/媒體/書櫃/擷取/擴充）
│   ├── crx/                 CRX → XPI 轉換器
│   │   ├── CrxToXpi.kt      容器剝離 + 主流程 + 報告
│   │   ├── ManifestMapper.kt MV3 → MV2 欄位對應
│   │   ├── JsApiMapper.kt   chrome.* → browser.*
│   │   └── Crx3Proto.kt     CRX3 protobuf 公鑰擷取
│   └── parser/              站點解析器
│       ├── SiteParserRegistry.kt  路由 + 三層備援
│       └── SiteParsers.kt         抖音 / B 站 / X / 通用嗅探
```

## 建置

### 雲端（推薦，也是唯一正式出包方式）

推程式碼到 `main`，GitHub Actions 自動執行，產物在 [Releases](https://github.com/ook826092-cloud/lumen-browser/releases)。

版本號含 `alpha` / `beta` / `rc` 的，自動標為 **Pre-release**；純淨版本號標為正式版。

### 本地

```bash
export KEYSTORE_PATH=/path/to/lumen-release.jks
export KEYSTORE_PASSWORD='******'
export KEY_ALIAS=lumen
export KEY_PASSWORD='******'

./gradlew :app:assembleFullRelease
```

沒有 keystore 時 CI 會產生臨時測試簽章，只能安裝，不能覆蓋升級。

## 簽章

正式簽章同時開啟 v1 + v2 + v3，相容 Android 7 及更舊的安裝器與各家應用商店。簽章參數與備份說明在倉庫外的手冊，**keystore 永遠不進這個倉庫**（`.gitignore` 已阻擋）。

## 關於解析下載

瀏覽器自帶的資源嗅探是基礎能力，抓的是瀏覽器本來就能存取的公開內容。站點專用解析器只處理公開可見的媒體，不繞過付費牆、不碰 DRM、不下載私密內容。使用者需自行遵守所在地法律與目標站點的服務條款。

## 授權

[Apache License 2.0](../LICENSE)。帶明確的專利授權，商用、修改、閉源散布都允許。

第三方元件的授權與出處見 [NOTICE](../NOTICE)。

## 參與

目前是單人開發 + AI 輔助的階段。發現問題直接開 Issue，比送 PR 更快——程式碼節奏變化快，PR 容易衝突。

---

<div align="center">
<sub>Lumen / 流光 · 讓手機上的瀏覽器，重新像個瀏覽器</sub>
</div>
