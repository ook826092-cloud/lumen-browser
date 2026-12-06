<div align="center">

<img src="icon-256.png" width="128" alt="Lumen 아이콘" />

# Lumen · 流光

**Firefox와 같은 GeckoView를 탑재한 Safari 스타일 Android 브라우저**

Firefox 확장(XPI / AMO) 기본 지원 · 멀티스레드 다운로드와 BT 내장 · 동영상·이미지 분석 다운로드
웹 페이지를 Markdown / PDF / DOCX로 내보내기 · PDF & EPUB 책장 · 7개 언어

[![Stars](https://img.shields.io/github/stars/ook826092-cloud/lumen-browser?style=flat-square&label=stars&color=f5c542)](https://github.com/ook826092-cloud/lumen-browser/stargazers)
[![Downloads](https://img.shields.io/github/downloads/ook826092-cloud/lumen-browser/total?style=flat-square&label=downloads&color=2ea44f)](https://github.com/ook826092-cloud/lumen-browser/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/ook826092-cloud/lumen-browser/build.yml?style=flat-square&label=build)](https://github.com/ook826092-cloud/lumen-browser/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](../LICENSE)
[![Min SDK](https://img.shields.io/badge/minSdk-26-green.svg)](#)
[![ABI](https://img.shields.io/badge/ABI-arm64--v8a-orange.svg)](#)

[简体中文](../README.md) · [繁體中文](README.zh-TW.md) · [English](README.en.md) · [Русский](README.ru.md) · [Français](README.fr.md) · [日本語](README.ja.md) · **한국어** · [문서 목록](README.md)

</div>

---

## 무엇인가

Lumen(중국어 이름 「流光」)은 처음부터 직접 작성한 Android 브라우저입니다. WebView를 감싼 껍데기도, Chromium을 직접 빌드한 것도 아닙니다. 엔진은 Mozilla가 공식 배포하는 **미리 빌드된 GeckoView AAR**, 즉 Firefox for Android와 같은 엔진입니다.

이유는 현실적입니다. **Android에서 진짜 브라우저 확장을 기본으로 지원하는 엔진은 GeckoView뿐입니다.** Chromium은 서드파티 앱에 확장 API를 열어주지 않습니다. CRX를 쓰려면 엔진을 포크해야 하고, 100GB 디스크, 16GB 메모리, 8~10시간의 전체 빌드, 그리고 업스트림과의 끝없는 싸움이 따라옵니다. GeckoView는 엔진도 확장 시스템도 Mozilla가 이미 만들어 두었습니다.

## 현재 상태

0.3.1 기준: **설치되고, 열리고, 인터넷이 된다. 데이터도 사라지지 않는다.**

| 모듈 | 상태 |
| --- | --- |
| GeckoView 연동, 뒤로 / 앞으로 / 새로고침 / 탭 | ✅ 완료 |
| 플로팅 캡슐 툴바 + 독립 탭 버튼 | ✅ 0.3.1 |
| 로컬 데이터베이스 (Room / SQLite 6개 테이블) | ✅ 0.3.1 |
| 로그·백업 기반 (실행 로그, 요청 로그, 보존 규칙, zip 백업) | 🔵 기반 완료, UI는 0.4.0 |
| UI 재구성 (도메인 표시 바, 검색 상태, 탭 그리드, 리더 모드) | 🟡 0.4.0 진행 중, 4버튼 바 적용 완료 |
| 확장 프로그램 (AMO 스토어 / 로컬 XPI / CRX 변환) | 🔵 변환기 작성됨, 연결 대기 |
| 다운로더 (멀티스레드, 이어받기, BT / 마그넷) | ⬜ 0.5 예정 |
| 동영상 / 게시물 파싱 다운로드 (16개 사이트) | 🔵 골격 작성됨 |
| 웹 캡처 → Markdown / PDF / DOCX | 🔵 모델 작성됨 |
| PDF / EPUB 책장 | ⬜ 0.6 예정 |
| 번역 (온디바이스 Bergamot) | ⬜ 0.6 예정 |
| 내장 검색 엔진 (Bing / Google / DuckDuckGo / Ecosia / Baidu / Yandex) | ✅ 6개, 전환 가능 |
| 다국어 (영 / 간중 / 번중 / 러 / 불 / 일 / 한) | 🟡 7개 언어 UI 문구 연결됨 |
| 비밀번호 관리자 (로컬 보관함 + 시스템 자동 입력) | ⬜ 0.7 예정 |

범례: ⬜ 미시작 · 🟡 진행 중 · 🔵 부분 완료 · ✅ 완료

## 왜 Chromium이 아니라 GeckoView인가

| | GeckoView | Chromium(Android) |
| --- | --- | --- |
| 미리 빌드된 엔진 | **있음**, 공식 AAR, 의존성 한 줄 | 라이브러리 없음, 완성된 앱뿐 |
| 앱이 확장을 설치할 수 있는가 | **가능**, `AddonManager` + `mozAddonManager` | 불가, Chrome 자신도 불가 |
| 직접 빌드 비용 | 0 | 디스크 100GB / 메모리 16GB / 8~10시간 |
| 패키지 크기 | arm64 단일 ABI 약 60~70MB | 같거나 더 큼 |

CEF는 데스크톱용(Windows / macOS / Linux)이라 Android에는 없습니다. Crosswalk는 오래전에 아카이브되었고 Tencent X5는 클로즈드 소스 껍데기입니다. Android에서 진짜 확장을 쓰려면 GeckoView가 유일한 현실적 선택입니다.

## 기술 스택

| 계층 | 선택 |
| --- | --- |
| 엔진 | GeckoView `161.0.20261130185826`(arm64-v8a) |
| UI | Jetpack Compose + Material 3 |
| 구조 | 단일 Activity + ViewModel + Repository |
| 네트워크 | OkHttp 5 |
| HTML 파싱 | jsoup |
| 다운로드 | OkHttp 멀티스레드 + 이어받기, BT는 jlibtorrent |
| PDF 렌더링 | 시스템 `PdfRenderer`(P1에서 PDFium으로 텍스트 레이어) |
| EPUB / MOBI / FB2 / CBZ | foliate-js(GeckoView 내부 페이지) |
| PDF 생성 | PdfBox-Android |
| 스캔 | ZXing |
| OCR | Tesseract |
| 번역 | Bergamot(로컬 WASM, MPL-2.0) |
| 빌드 | GitHub Actions, release만, debug 없음 |

## 디렉터리 구조

```
app/src/main/java/com/lumen/browser/
├── MainActivity.kt          단일 Activity 진입점
├── browser/                 GeckoView 래퍼, 세션, UI
├── core/
│   ├── Models.kt            전체 도메인 모델(다운로드/미디어/책장/캡처/확장)
│   ├── crx/                 CRX → XPI 변환기
│   │   ├── CrxToXpi.kt      컨테이너 분리 + 본체 처리 + 리포트
│   │   ├── ManifestMapper.kt MV3 → MV2 필드 매핑
│   │   ├── JsApiMapper.kt   chrome.* → browser.*
│   │   └── Crx3Proto.kt     CRX3 protobuf 공개키 추출
│   └── parser/              사이트 파서
│       ├── SiteParserRegistry.kt  라우팅 + 3단 폴백
│       └── SiteParsers.kt         더우인 / Bilibili / X / 범용 스니핑
```

## 빌드

### 클라우드(권장, 유일한 공식 방법)

`main`에 푸시하면 GitHub Actions가 자동으로 빌드하고 [Releases](https://github.com/ook826092-cloud/lumen-browser/releases)에 올립니다.

`alpha` / `beta` / `rc`가 포함된 버전은 자동으로 **Pre-release**, 그 외는 정식 릴리스로 표시됩니다.

### 로컬

```bash
export KEYSTORE_PATH=/path/to/lumen-release.jks
export KEYSTORE_PASSWORD='******'
export KEY_ALIAS=lumen
export KEY_PASSWORD='******'

./gradlew :app:assembleFullRelease
```

keystore가 없으면 CI가 임시 테스트 서명을 만듭니다. 설치는 되지만 기존 설치를 덮어쓰는 업그레이드는 안 됩니다.

## 서명

릴리스 빌드는 v1 / v2 / v3를 동시에 켜서 구형 설치 프로그램과 각종 앱 스토어 호환성을 확보합니다. 서명 파라미터와 백업 안내는 저장소 밖 문서에 있으며, **keystore는 절대 이 저장소에 들어가지 않습니다**(`.gitignore`로 차단).

## 분석·다운로드에 대하여

리소스 스니핑은 브라우저의 기본 기능이며, 브라우저가 원래 접근할 수 있는 공개 콘텐츠만 다룹니다. 사이트 전용 파서는 공개된 미디어만 처리하고 유료 장벽 우회, DRM, 비공개 콘텐츠는 건드리지 않습니다. 사용자는 각 지역 법률과 사이트 이용약관을 스스로 지켜야 합니다.

## 라이선스

[Apache License 2.0](../LICENSE). 명시적 특허 허여가 포함되어 상업적 사용, 수정, 클로즈드 소스 배포가 모두 가능합니다.

서드파티 컴포넌트의 라이선스와 출처는 [NOTICE](../NOTICE)에 정리되어 있습니다.

## 참여

현재는 1인 개발 + AI 보조 단계입니다. 문제를 발견하면 PR보다 Issue가 빠릅니다. 코드가 빠르게 바뀌어 PR이 자주 충돌합니다.

---

<div align="center">
<sub>Lumen / 流光 · 모바일 브라우저를 다시 브라우저답게</sub>
</div>
