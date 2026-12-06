<div align="center">

<img src="icon-256.png" width="128" alt="Lumen icon" />

# Lumen

**A Safari-style Android browser powered by GeckoView — the same engine as Firefox for Android**

Native Firefox extensions (XPI / AMO) · Built-in multi-threaded downloads & BitTorrent · Video and gallery parsing
Web capture to Markdown / PDF / DOCX · PDF & EPUB bookshelf · 7 languages

[![Stars](https://img.shields.io/github/stars/ook826092-cloud/lumen-browser?style=flat-square&label=stars&color=f5c542)](https://github.com/ook826092-cloud/lumen-browser/stargazers)
[![Downloads](https://img.shields.io/github/downloads/ook826092-cloud/lumen-browser/total?style=flat-square&label=downloads&color=2ea44f)](https://github.com/ook826092-cloud/lumen-browser/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/ook826092-cloud/lumen-browser/build.yml?style=flat-square&label=build)](https://github.com/ook826092-cloud/lumen-browser/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](../LICENSE)
[![Min SDK](https://img.shields.io/badge/minSdk-26-green.svg)](#)
[![ABI](https://img.shields.io/badge/ABI-arm64--v8a-orange.svg)](#)

[简体中文](../README.md) · [繁體中文](README.zh-TW.md) · **English** · [Русский](README.ru.md) · [Français](README.fr.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Docs index](README.md)

</div>

---

## What is this

Lumen is an Android browser written from scratch. It is not a WebView shell, and it does not compile Chromium — the engine is Mozilla's official prebuilt **GeckoView AAR**, exactly what Firefox for Android ships.

The reasoning is practical: **GeckoView is the only Android engine that supports real browser extensions out of the box.** Chromium exposes no extension API to third-party apps; adding CRX support means forking the engine — 100 GB of disk, 16 GB of RAM, 8–10 hours per full build, plus a permanent fight with upstream. With GeckoView, Mozilla has already built the engine and the extension system for you.

## Status

As of 0.3.1: **it installs, it opens, it browses — and your data survives restarts.**

| Module | Status |
| --- | --- |
| GeckoView integration, back / forward / reload / tabs | ✅ Done |
| Floating capsule toolbar + standalone tab button | ✅ 0.3.1 |
| Local database (Room / SQLite, six tables: bookmarks, history, engines, tabs, logs) | ✅ 0.3.1 |
| Logging & backup core (run log, request log, retention rules, zip backup) | 🔵 Core done, UI in 0.4.0 |
| UI rebuild (domain-only bar, search state, tab grid, reader mode) | 🟡 In progress for 0.4.0, 4-button bar landed |
| Extensions (AMO store / local XPI / CRX conversion) | 🔵 Converter written, not wired |
| Downloader (multi-thread, resume, BT / magnet) | ⬜ Planned 0.5 |
| Video / post parsing & download (16 sites) | 🔵 Skeleton written |
| Web capture to Markdown / PDF / DOCX | 🔵 Models written |
| PDF / EPUB bookshelf | ⬜ Planned 0.6 |
| Translation (on-device Bergamot) | ⬜ Planned 0.6 |
| Built-in search engines (Bing / Google / DuckDuckGo / Ecosia / Baidu / Yandex) | ✅ 6, switchable |
| Localization (EN / ZH-Hans / ZH-Hant / RU / FR / JA / KO) | 🟡 7 UI locales wired |
| Password manager (local vault + system autofill) | ⬜ Planned 0.7 |

Legend: ⬜ Not started · 🟡 In progress · 🔵 Partial · ✅ Done

## Why GeckoView, not Chromium

| | GeckoView | Chromium (Android) |
| --- | --- | --- |
| Prebuilt engine available | **Yes**, official AAR, one dependency line | No library, only a full app |
| Can apps install extensions | **Yes**, `AddonManager` + `mozAddonManager` | No, not even Chrome itself |
| Cost of building it yourself | 0 | 100 GB disk / 16 GB RAM / 8–10 hours |
| Package size | ~60–70 MB for a single arm64 ABI | Equal or larger |

CEF is desktop-only (Windows / macOS / Linux) and does not exist on Android. Crosswalk is archived; Tencent X5 is a closed-source shell. If you want real extensions on Android, GeckoView is the only pragmatic answer.

## Tech stack

| Layer | Choice |
| --- | --- |
| Engine | GeckoView `161.0.20261130185826` (arm64-v8a) |
| UI | Jetpack Compose + Material 3 |
| Architecture | Single Activity + ViewModel + Repository |
| Network | OkHttp 5 |
| HTML parsing | jsoup |
| Downloads | OkHttp multi-threaded + resume; BT via jlibtorrent |
| PDF rendering | System `PdfRenderer` (PDFium for the text layer in P1) |
| EPUB / MOBI / FB2 / CBZ | foliate-js (internal page in GeckoView) |
| PDF generation | PdfBox-Android |
| Scanning | ZXing |
| OCR | Tesseract |
| Translation | Bergamot (local WASM, MPL-2.0) |
| Build | GitHub Actions, release only, no debug builds |

## Project layout

```
app/src/main/java/com/lumen/browser/
├── MainActivity.kt          single Activity entry point
├── browser/                 GeckoView wrapper, session, UI
├── core/
│   ├── Models.kt            full domain model (download/media/books/capture/extensions)
│   ├── crx/                 CRX → XPI converter
│   │   ├── CrxToXpi.kt      container stripping + pipeline + report
│   │   ├── ManifestMapper.kt MV3 → MV2 field mapping
│   │   ├── JsApiMapper.kt   chrome.* → browser.*
│   │   └── Crx3Proto.kt     CRX3 protobuf public-key extraction
│   └── parser/              site parsers
│       ├── SiteParserRegistry.kt  routing + three-tier fallback
│       └── SiteParsers.kt         Douyin / Bilibili / X / generic sniffing
```

## Build

### Cloud (recommended, the only official path)

Push to `main`; GitHub Actions builds and publishes to [Releases](https://github.com/ook826092-cloud/lumen-browser/releases).

Versions containing `alpha` / `beta` / `rc` are marked **Pre-release** automatically; clean version numbers become stable releases.

### Local

```bash
export KEYSTORE_PATH=/path/to/lumen-release.jks
export KEYSTORE_PASSWORD='******'
export KEY_ALIAS=lumen
export KEY_PASSWORD='******'

./gradlew :app:assembleFullRelease
```

Without a keystore, CI generates a temporary test signature — installable, but it cannot upgrade an existing install.

## Signing

Release builds enable v1, v2 and v3 schemes together for maximum compatibility with old installers and app stores. Signing parameters and backup notes live outside this repository; **the keystore never enters this repo** (already covered by `.gitignore`).

## About parsing and downloads

Resource sniffing is a baseline browser capability: it only sees content the browser can already access. Site-specific parsers handle publicly visible media only — no paywall bypass, no DRM, no private content. Users are responsible for complying with local law and each site's terms of service.

## License

[Apache License 2.0](../LICENSE). Includes an explicit patent grant; commercial use, modification and closed-source distribution are all permitted.

Third-party licenses and attributions are listed in [NOTICE](../NOTICE).

## Contributing

This is currently a solo project with AI assistance. Opening an issue is faster than sending a PR — the code moves quickly and PRs tend to conflict.

---

<div align="center">
<sub>Lumen · make the mobile browser feel like a browser again</sub>
</div>
