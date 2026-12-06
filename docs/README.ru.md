<div align="center">

<img src="icon-256.png" width="128" alt="Иконка Lumen" />

# Lumen

**Android-браузер в стиле Safari на движке GeckoView — том же, что в Firefox для Android**

Нативные расширения Firefox (XPI / AMO) · Встроенные многопоточные загрузки и BitTorrent · Разбор видео и галерей
Сохранение страниц в Markdown / PDF / DOCX · Полка PDF и EPUB · 7 языков

[![Stars](https://img.shields.io/github/stars/ook826092-cloud/lumen-browser?style=flat-square&label=stars&color=f5c542)](https://github.com/ook826092-cloud/lumen-browser/stargazers)
[![Downloads](https://img.shields.io/github/downloads/ook826092-cloud/lumen-browser/total?style=flat-square&label=downloads&color=2ea44f)](https://github.com/ook826092-cloud/lumen-browser/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/ook826092-cloud/lumen-browser/build.yml?style=flat-square&label=build)](https://github.com/ook826092-cloud/lumen-browser/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](../LICENSE)
[![Min SDK](https://img.shields.io/badge/minSdk-26-green.svg)](#)
[![ABI](https://img.shields.io/badge/ABI-arm64--v8a-orange.svg)](#)

[简体中文](../README.md) · [繁體中文](README.zh-TW.md) · [English](README.en.md) · **Русский** · [Français](README.fr.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Каталог документации](README.md)

</div>

---

## Что это

Lumen — Android-браузер, написанный с нуля. Это не оболочка над WebView и не собственная сборка Chromium: движок — официальный готовый **AAR GeckoView** от Mozilla, тот же, что используется в Firefox для Android.

Причина простая: **на Android только GeckoView из коробки поддерживает настоящие браузерные расширения.** Chromium не даёт сторонним приложениям интерфейс расширений; чтобы добавить CRX, придётся форкать движок — 100 ГБ диска, 16 ГБ памяти, 8–10 часов на сборку и постоянная борьба с апстримом. В GeckoView движок и система расширений уже собраны за вас.

## Текущий статус

На 0.3.1: **устанавливается, открывается, работает в сети — и данные не теряются.**

| Модуль | Статус |
| --- | --- |
| Интеграция GeckoView, назад / вперёд / обновить / вкладки | ✅ Готово |
| Плавающая капсульная панель + отдельная кнопка вкладок | ✅ 0.3.1 |
| Локальная база (Room / SQLite, шесть таблиц) | ✅ 0.3.1 |
| Ядро журналов и резервных копий (журнал, лог запросов, правила хранения, zip) | 🔵 Ядро готово, UI в 0.4.0 |
| Переработка UI (домен в адресной строке, поиск, сетка вкладок, режим чтения) | 🟡 В работе для 0.4.0, панель на 4 кнопки готова |
| Расширения (AMO / локальный XPI / конвертер CRX) | 🔵 Конвертер написан, не подключён |
| Загрузчик (многопоточный, докачка, BT / magnet) | ⬜ План 0.5 |
| Разбор и скачивание видео / постов (16 сайтов) | 🔵 Каркас написан |
| Захват страниц в Markdown / PDF / DOCX | 🔵 Модели написаны |
| Полка PDF / EPUB | ⬜ План 0.6 |
| Перевод (локальный Bergamot) | ⬜ План 0.6 |
| Встроенные поисковики (Bing / Google / DuckDuckGo / Ecosia / Baidu / Yandex) | ✅ 6, переключаемые |
| Локализация (EN / ZH-Hans / ZH-Hant / RU / FR / JA / KO) | 🟡 7 локалей подключены |
| Менеджер паролей (локальное хранилище + автозаполнение) | ⬜ План 0.7 |

Обозначения: ⬜ не начато · 🟡 в работе · 🔵 частично · ✅ готово

## Почему GeckoView, а не Chromium

| | GeckoView | Chromium (Android) |
| --- | --- | --- |
| Готовый движок | **Есть**, официальный AAR, одна строка зависимости | Библиотеки нет, только целое приложение |
| Могут ли приложения ставить расширения | **Да**, `AddonManager` + `mozAddonManager` | Нет, даже сам Chrome не может |
| Стоимость своей сборки | 0 | 100 ГБ диска / 16 ГБ памяти / 8–10 часов |
| Размер пакета | ~60–70 МБ для одной ABI arm64 | Столько же или больше |

CEF — решение для десктопа (Windows / macOS / Linux), на Android его нет. Crosswalk давно в архиве, Tencent X5 — закрытая оболочка. Если нужны настоящие расширения на Android, GeckoView — единственный практичный вариант.

## Технологический стек

| Слой | Выбор |
| --- | --- |
| Движок | GeckoView `161.0.20261130185826` (arm64-v8a) |
| UI | Jetpack Compose + Material 3 |
| Архитектура | Один Activity + ViewModel + Repository |
| Сеть | OkHttp 5 |
| Разбор HTML | jsoup |
| Загрузки | OkHttp, многопоточно + докачка; BT через jlibtorrent |
| Рендеринг PDF | Системный `PdfRenderer` (PDFium для текстового слоя в P1) |
| EPUB / MOBI / FB2 / CBZ | foliate-js (внутренняя страница в GeckoView) |
| Создание PDF | PdfBox-Android |
| Сканирование | ZXing |
| OCR | Tesseract |
| Перевод | Bergamot (локальный WASM, MPL-2.0) |
| Сборка | GitHub Actions, только release, без debug |

## Структура проекта

```
app/src/main/java/com/lumen/browser/
├── MainActivity.kt          единственная точка входа
├── browser/                 обёртка GeckoView, сессии, UI
├── core/
│   ├── Models.kt            доменные модели (загрузки/медиа/книги/сохранение/расширения)
│   ├── crx/                 конвертер CRX → XPI
│   │   ├── CrxToXpi.kt      разбор контейнера + процесс + отчёт
│   │   ├── ManifestMapper.kt сопоставление полей MV3 → MV2
│   │   ├── JsApiMapper.kt   chrome.* → browser.*
│   │   └── Crx3Proto.kt     извлечение публичного ключа из CRX3 protobuf
│   └── parser/              парсеры сайтов
│       ├── SiteParserRegistry.kt  маршрутизация + три уровня резерва
│       └── SiteParsers.kt         Douyin / Bilibili / X / общий сниффинг
```

## Сборка

### В облаке (рекомендуется, единственный официальный способ)

Пуш в `main` — GitHub Actions собирает и публикует в [Releases](https://github.com/ook826092-cloud/lumen-browser/releases).

Версии с `alpha` / `beta` / `rc` помечаются как **Pre-release**; чистые номера становятся стабильными релизами.

### Локально

```bash
export KEYSTORE_PATH=/path/to/lumen-release.jks
export KEYSTORE_PASSWORD='******'
export KEY_ALIAS=lumen
export KEY_PASSWORD='******'

./gradlew :app:assembleFullRelease
```

Без keystore CI создаёт временную тестовую подпись — установить можно, обновить существующую установку нельзя.

## Подпись

В релизных сборках одновременно включены схемы v1, v2 и v3 — для совместимости со старыми установщиками и магазинами приложений. Параметры подписи и инструкции по резервному копированию хранятся вне репозитория; **keystore никогда не попадает в этот репозиторий** (уже закрыт `.gitignore`).

## О разборе ссылок и загрузках

Сниффинг ресурсов — базовая возможность браузера: он видит только то, к чему браузер и так имеет доступ. Парсеры конкретных сайтов работают лишь с публично доступным медиа — без обхода платных стен, без DRM, без приватного контента. Пользователь сам отвечает за соблюдение местных законов и условий сайтов.

## Лицензия

[Apache License 2.0](../LICENSE). С явным патентным грантом; коммерческое использование, изменение и закрытое распространение разрешены.

Лицензии и указание авторства сторонних компонентов — в [NOTICE](../NOTICE).

## Участие

Сейчас это одиночный проект с помощью ИИ. Открыть Issue быстрее, чем присылать PR — код меняется быстро, и PR часто конфликтуют.

---

<div align="center">
<sub>Lumen · вернуть мобильному браузеру ощущение браузера</sub>
</div>
