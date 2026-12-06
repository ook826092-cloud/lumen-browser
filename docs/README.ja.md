<div align="center">

<img src="icon-256.png" width="128" alt="Lumen アイコン" />

# Lumen · 流光

**Firefox と同じ GeckoView を積んだ、Safari 風の Android ブラウザ**

Firefox 拡張機能（XPI / AMO）にネイティブ対応 · マルチスレッドダウンロードと BT を内蔵 · 動画・画像の解析ダウンロード
Web ページを Markdown / PDF / DOCX に書き出し · PDF & EPUB 本棚 · 7 言語

[![Stars](https://img.shields.io/github/stars/ook826092-cloud/lumen-browser?style=flat-square&label=stars&color=f5c542)](https://github.com/ook826092-cloud/lumen-browser/stargazers)
[![Downloads](https://img.shields.io/github/downloads/ook826092-cloud/lumen-browser/total?style=flat-square&label=downloads&color=2ea44f)](https://github.com/ook826092-cloud/lumen-browser/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/ook826092-cloud/lumen-browser/build.yml?style=flat-square&label=build)](https://github.com/ook826092-cloud/lumen-browser/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](../LICENSE)
[![Min SDK](https://img.shields.io/badge/minSdk-26-green.svg)](#)
[![ABI](https://img.shields.io/badge/ABI-arm64--v8a-orange.svg)](#)

[简体中文](../README.md) · [繁體中文](README.zh-TW.md) · [English](README.en.md) · [Русский](README.ru.md) · [Français](README.fr.md) · **日本語** · [한국어](README.ko.md) · [ドキュメント一覧](README.md)

</div>

---

## これは何か

Lumen（中国語名「流光」）は、ゼロから書いた Android ブラウザです。WebView のラッパーでも、Chromium の自前ビルドでもありません。エンジンは Mozilla 公式の**ビルド済み GeckoView AAR**、つまり Firefox for Android と同じエンジンです。

理由は現実的です。**Android で本物のブラウザ拡張をそのまま扱えるのは GeckoView だけ**です。Chromium はサードパーティ製アプリに拡張 API を公開していません。CRX を動かすにはエンジンをフォークするしかなく、100GB のディスク、16GB のメモリ、8〜10 時間のフルビルド、そして上流との終わらない戦いが待っています。GeckoView なら、エンジンも拡張システムも Mozilla が用意してくれています。

## 現在の状態

0.3.1 時点：**インストールでき、開けて、ネットが見られる。データも消えない。**

| モジュール | 状態 |
| --- | --- |
| GeckoView 組み込み、戻る / 進む / 再読み込み / タブ | ✅ 完了 |
| フローティングカプセルツールバー + 独立タブボタン | ✅ 0.3.1 |
| ローカルデータベース（Room / SQLite 6 テーブル） | ✅ 0.3.1 |
| ログとバックアップの基盤（実行ログ、リクエストログ、保持ルール、zip バックアップ） | 🔵 基盤完了、UI は 0.4.0 |
| UI 再構築（ドメイン表示バー、検索状態、タブグリッド、リーダーモード） | 🟡 0.4.0 で進行中、4 ボタンバー対応済み |
| 拡張機能（AMO ストア / ローカル XPI / CRX 変換） | 🔵 変換器は実装済み、接続待ち |
| ダウンローダー（マルチスレッド、レジューム、BT / マグネット） | ⬜ 0.5 予定 |
| 動画 / 投稿の解析ダウンロード（16 サイト） | 🔵 骨組み実装済み |
| Web キャプチャ → Markdown / PDF / DOCX | 🔵 モデル実装済み |
| PDF / EPUB ブックシェルフ | ⬜ 0.6 予定 |
| 翻訳（オンデバイス Bergamot） | ⬜ 0.6 予定 |
| 内蔵検索エンジン（Bing / Google / DuckDuckGo / Ecosia / Baidu / Yandex） | ✅ 6 個、切替可 |
| 多言語（英 / 簡中 / 繁中 / 露 / 仏 / 日 / 韓） | 🟡 7 言語の UI 文言を接続済み |
| パスワードマネージャー（ローカル保管庫 + システム自動入力） | ⬜ 0.7 予定 |

凡例：⬜ 未着手 · 🟡 進行中 · 🔵 一部完了 · ✅ 完了

## なぜ Chromium ではなく GeckoView か

| | GeckoView | Chromium（Android） |
| --- | --- | --- |
| ビルド済みエンジン | **あり**、公式 AAR、依存は 1 行 | ライブラリはなく、完全なアプリのみ |
| アプリが拡張を入れられるか | **可能**、`AddonManager` + `mozAddonManager` | 不可、Chrome 自身も不可 |
| 自前ビルドのコスト | 0 | ディスク 100GB / メモリ 16GB / 8〜10 時間 |
| パッケージサイズ | arm64 単一 ABI で約 60〜70MB | 同等以上 |

CEF はデスクトップ向け（Windows / macOS / Linux）で Android にはありません。Crosswalk はとっくにアーカイブ済み、Tencent X5 はクローズドなシェルです。Android で本物の拡張を使うなら、GeckoView が唯一の現実解です。

## 技術スタック

| 層 | 採用 |
| --- | --- |
| エンジン | GeckoView `161.0.20261130185826`（arm64-v8a） |
| UI | Jetpack Compose + Material 3 |
| アーキテクチャ | 単一 Activity + ViewModel + Repository |
| ネットワーク | OkHttp 5 |
| HTML 解析 | jsoup |
| ダウンロード | OkHttp マルチスレッド + レジューム、BT は jlibtorrent |
| PDF 描画 | システムの `PdfRenderer`（P1 で PDFium によりテキスト層） |
| EPUB / MOBI / FB2 / CBZ | foliate-js（GeckoView の内部ページ） |
| PDF 生成 | PdfBox-Android |
| スキャン | ZXing |
| OCR | Tesseract |
| 翻訳 | Bergamot（ローカル WASM、MPL-2.0） |
| ビルド | GitHub Actions、release のみ、debug は出さない |

## ディレクトリ構成

```
app/src/main/java/com/lumen/browser/
├── MainActivity.kt          単一 Activity の入口
├── browser/                 GeckoView ラッパー、セッション、UI
├── core/
│   ├── Models.kt            全ドメインモデル（DL/メディア/本棚/キャプチャ/拡張）
│   ├── crx/                 CRX → XPI 変換器
│   │   ├── CrxToXpi.kt      コンテナ剥離 + 本体処理 + レポート
│   │   ├── ManifestMapper.kt MV3 → MV2 のフィールド対応
│   │   ├── JsApiMapper.kt   chrome.* → browser.*
│   │   └── Crx3Proto.kt     CRX3 protobuf から公開鍵を抽出
│   └── parser/              サイト別パーサー
│       ├── SiteParserRegistry.kt  ルーティング + 三段フォールバック
│       └── SiteParsers.kt         抖音 / Bilibili / X / 汎用スニッフィング
```

## ビルド

### クラウド（推奨、唯一の正式な方法）

`main` に push すると GitHub Actions が自動でビルドし、[Releases](https://github.com/ook826092-cloud/lumen-browser/releases) に公開します。

`alpha` / `beta` / `rc` を含むバージョンは自動で **Pre-release**、それ以外は正式版になります。

### ローカル

```bash
export KEYSTORE_PATH=/path/to/lumen-release.jks
export KEYSTORE_PASSWORD='******'
export KEY_ALIAS=lumen
export KEY_PASSWORD='******'

./gradlew :app:assembleFullRelease
```

keystore がない場合、CI は一時的なテスト署名を生成します。インストールはできますが、既存版への上書き更新はできません。

## 署名

リリースビルドでは v1 / v2 / v3 を同時に有効化し、古いインストーラや各種アプリストアとの互換性を確保します。署名パラメータとバックアップ手順はリポジトリ外の手順書にあり、**keystore は決してこのリポジトリに入りません**（`.gitignore` で除外済み）。

## 解析とダウンロードについて

リソースのスニッフィングはブラウザの基本機能で、ブラウザがもともとアクセスできる公開コンテンツだけを扱います。サイト別パーサーは公開されているメディアのみを対象とし、ペイウォールの回避、DRM、私的なコンテンツの取得は行いません。利用者は各地域の法律と各サイトの利用規約を守る責任を負います。

## ライセンス

[Apache License 2.0](../LICENSE)。明確な特許許諾を含み、商用利用・改変・クローズドソース配布も可能です。

サードパーティコンポーネントのライセンスと出典は [NOTICE](../NOTICE) に記載しています。

## 参加

現在は個人開発 + AI 支援の段階です。Issue を立てるほうが PR より早いです。コードの変化が速く、PR はコンフリクトしがちです。

---

<div align="center">
<sub>Lumen / 流光 · スマホのブラウザを、もう一度ブラウザらしく</sub>
</div>
