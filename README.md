<div align="center">

<img src="docs/icon-256.png" width="128" alt="Lumen 图标" />

# Lumen · 流光

**一个 Safari 风格的 Android 浏览器，内核用 Firefox 同款 GeckoView**

原生支持 Firefox 扩展（XPI / AMO）· 内置多线程下载与 BT · 视频图文解析下载
网页抓取导出 Markdown / PDF / DOCX · PDF & EPUB 书架 · 7 种语言

[![Stars](https://img.shields.io/github/stars/ook826092-cloud/lumen-browser?style=flat-square&label=stars&color=f5c542)](https://github.com/ook826092-cloud/lumen-browser/stargazers)
[![Downloads](https://img.shields.io/github/downloads/ook826092-cloud/lumen-browser/total?style=flat-square&label=downloads&color=2ea44f)](https://github.com/ook826092-cloud/lumen-browser/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/ook826092-cloud/lumen-browser/build.yml?style=flat-square&label=build)](https://github.com/ook826092-cloud/lumen-browser/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)
[![Min SDK](https://img.shields.io/badge/minSdk-26-green.svg)](#)
[![ABI](https://img.shields.io/badge/ABI-arm64--v8a-orange.svg)](#)

**简体中文** · [繁體中文](docs/README.zh-TW.md) · [English](docs/README.en.md) · [Русский](docs/README.ru.md) · [Français](docs/README.fr.md) · [日本語](docs/README.ja.md) · [한국어](docs/README.ko.md) · [文档目录](docs/README.md)

</div>

---

## 这是什么

Lumen（中文名「流光」）是一个从零写的 Android 浏览器。它不做"套壳 WebView"，也不自己编 Chromium——内核直接用 Mozilla 官方发布的 **GeckoView 预编译 AAR**，也就是 Firefox for Android 的同一个内核。

这么选的原因很实际：**只有 GeckoView 在 Android 上开箱支持真正的浏览器扩展**。Chromium 在 Android 上不给 App 开放扩展接口，想装 CRX 只能自己魔改内核，那是 100GB 磁盘、16GB 内存、8 到 10 小时的全量编译，还得长期跟上游打仗。GeckoView 这边，Mozilla 把内核编好了给你，扩展系统是现成的。

## 现在是什么状态

现在到 0.3.1：**能装、能开、能上网，数据不再丢**。

| 模块 | 状态 |
| --- | --- |
| GeckoView 内核接入、前进后退 / 刷新 / 多标签 | ✅ 已完成 |
| 悬浮胶囊底栏 + 独立标签圆钮 | ✅ 0.3.1 |
| 本地数据库（Room / SQLite 六张表，书签历史引擎标签日志） | ✅ 0.3.1 |
| 日志与备份底层（运行日志、请求日志、清理规则、zip 备份） | 🔵 底层完成，界面排 0.4.0 |
| UI 重构（域名顶栏、输入态搜索页、标签墙、阅读模式） | 🟡 0.4.0 进行中，底栏已改四动作 |
| 扩展系统（AMO 商店 / 本地 XPI / CRX 转换） | 🔵 转换器已写，待接线 |
| 下载器（多线程、断点续传、BT / 磁力） | ⬜ 排 0.5 |
| 视频 / 图文解析下载（16 站起） | 🔵 骨架已写 |
| 网页抓取导出 Markdown / PDF / DOCX | 🔵 模型已写 |
| PDF / EPUB 书架 | ⬜ 排 0.6 |
| 翻译（本地 Bergamot） | ⬜ 排 0.6 |
| 内置搜索引擎（必应 / Google / DuckDuckGo / Ecosia / 百度 / Yandex） | ✅ 6 个，可切 |
| 多语言（英 / 简中 / 繁中 / 俄 / 法 / 日 / 韩） | 🟡 7 种界面文案已接入 |
| 密码管理器（本地加密保险箱 + 系统自动填充） | ⬜ 排 0.7 |

图例：⬜ 未开始 · 🟡 进行中 · 🔵 部分完成 · ✅ 已完成

## 为什么是 GeckoView，不是 Chromium

| | GeckoView | Chromium（Android） |
| --- | --- | --- |
| 有没有预编译内核 | **有**，官方 AAR，一行依赖 | 没有现成的库，只有完整 App |
| App 能不能装扩展 | **能**，`AddonManager` + `mozAddonManager` 原生支持 | 不能，Chrome 自己都不给 |
| 自己编一次的成本 | 0 | 100GB 磁盘 / 16GB 内存 / 8–10 小时 |
| 包体 | arm64 单 ABI 约 60–70MB | 同等或更大 |

CEF 是桌面方案，只支持 Windows / macOS / Linux，Android 上没有。Crosswalk 早就归档了，腾讯 X5 是闭源壳。所以 Android 上要走"真扩展"，GeckoView 是唯一务实的选择。

## 技术栈

| 层 | 选型 |
| --- | --- |
| 内核 | GeckoView `161.0.20261130185826`（arm64-v8a） |
| UI | Jetpack Compose + Material 3 |
| 架构 | 单 Activity + ViewModel + Repository |
| 网络 | OkHttp 5 |
| HTML 解析 | jsoup |
| 下载 | OkHttp 多线程 + 断点续传；BT 走 jlibtorrent |
| PDF 渲染 | 系统 PdfRenderer（P1 上 PDFium 补文本层） |
| EPUB / MOBI / FB2 / CBZ | foliate-js（GeckoView 内部页） |
| PDF 生成 | PdfBox-Android |
| 扫码 | ZXing |
| OCR | Tesseract |
| 翻译 | Bergamot（本地 WASM，MPL-2.0） |
| 构建 | GitHub Actions，只出 release，不出 debug |

## 目录结构

```
app/src/main/java/com/lumen/browser/
├── MainActivity.kt          单 Activity 入口
├── browser/                 GeckoView 封装、会话管理、UI
├── core/
│   ├── Models.kt            全领域模型（下载/媒体/书架/抓取/扩展）
│   ├── crx/                 CRX → XPI 转换器
│   │   ├── CrxToXpi.kt      容器剥离 + 主流程 + 报告
│   │   ├── ManifestMapper.kt MV3 → MV2 字段映射
│   │   ├── JsApiMapper.kt   chrome.* → browser.*
│   │   └── Crx3Proto.kt     CRX3 protobuf 公钥提取
│   └── parser/              站点解析器
│       ├── SiteParserRegistry.kt  路由 + 三层兜底
│       └── SiteParsers.kt         抖音 / B 站 / X / 通用嗅探
```

## 构建

### 云端（推荐，也是唯一正式出包方式）

推代码到 `main`，GitHub Actions 自动跑，产物在 [Releases](https://github.com/ook826092-cloud/lumen-browser/releases)。

版本号带 `alpha` / `beta` / `rc` 的，自动标成 **Pre-release**；纯净版本号标成正式版。

### 本地

```bash
export KEYSTORE_PATH=/path/to/lumen-release.jks
export KEYSTORE_PASSWORD='******'
export KEY_ALIAS=lumen
export KEY_PASSWORD='******'

./gradlew :app:assembleFullRelease
```

没有 keystore 时 CI 会生成一个临时测试签名，只能用来装，不能覆盖升级。

## 签名

正式签名走 v1 + v2 + v3 三套方案同时开，兼容 Android 7 及以下的旧安装器和各类应用商店。签名参数与备份说明见仓库外的手册，**keystore 永远不进这个仓库**（`.gitignore` 已挡）。

## 关于解析下载

浏览器自带的资源嗅探是基础能力，抓的是浏览器本来就能访问的公开内容。站点专用解析器只处理公开可见的媒体，不绕过付费墙、不碰 DRM、不下载私密内容。使用者需要自行遵守所在地区的法律和目标站点的服务条款。

## 协议

[Apache License 2.0](LICENSE)。带明确的专利授权，商用、修改、闭源分发都允许。

第三方组件的许可证与出处见 [NOTICE](NOTICE)。

## 参与

现在是单人开发 + AI 辅助的阶段。发现问题直接开 Issue，比提 PR 更快——代码节奏变得比较快，PR 容易冲突。

---

<div align="center">
<sub>Lumen / 流光 · 让手机上的浏览器，重新像个浏览器</sub>
</div>
