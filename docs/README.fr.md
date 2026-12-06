<div align="center">

<img src="icon-256.png" width="128" alt="Icône Lumen" />

# Lumen

**Un navigateur Android façon Safari, propulsé par GeckoView — le moteur de Firefox pour Android**

Extensions Firefox natives (XPI / AMO) · Téléchargements multithread et BitTorrent intégrés · Analyse vidéo et galeries
Capture web vers Markdown / PDF / DOCX · Bibliothèque PDF et EPUB · 7 langues

[![Stars](https://img.shields.io/github/stars/ook826092-cloud/lumen-browser?style=flat-square&label=stars&color=f5c542)](https://github.com/ook826092-cloud/lumen-browser/stargazers)
[![Downloads](https://img.shields.io/github/downloads/ook826092-cloud/lumen-browser/total?style=flat-square&label=downloads&color=2ea44f)](https://github.com/ook826092-cloud/lumen-browser/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/ook826092-cloud/lumen-browser/build.yml?style=flat-square&label=build)](https://github.com/ook826092-cloud/lumen-browser/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](../LICENSE)
[![Min SDK](https://img.shields.io/badge/minSdk-26-green.svg)](#)
[![ABI](https://img.shields.io/badge/ABI-arm64--v8a-orange.svg)](#)

[简体中文](../README.md) · [繁體中文](README.zh-TW.md) · [English](README.en.md) · [Русский](README.ru.md) · **Français** · [日本語](README.ja.md) · [한국어](README.ko.md) · [Index des documents](README.md)

</div>

---

## C'est quoi

Lumen est un navigateur Android écrit de zéro. Ce n'est pas une coquille WebView, et il ne compile pas Chromium : le moteur est l'**AAR GeckoView précompilé officiel** de Mozilla, exactement celui de Firefox pour Android.

La raison est pratique : **GeckoView est le seul moteur Android qui prend en charge les vraies extensions de navigateur dès la sortie de la boîte.** Chromium n'expose aucune API d'extension aux applications tierces ; ajouter le support CRX impose de forker le moteur — 100 Go de disque, 16 Go de RAM, 8 à 10 heures de compilation, et un combat permanent avec l'amont. Avec GeckoView, Mozilla a déjà tout compilé, extensions comprises.

## État actuel

À ce jour 0.3.1 : **il s'installe, il s'ouvre, il navigue — et vos données survivent au redémarrage.**

| Module | État |
| --- | --- |
| Intégration GeckoView, précédent / suivant / actualiser / onglets | ✅ Terminé |
| Barre flottante en capsule + bouton d'onglets séparé | ✅ 0.3.1 |
| Base locale (Room / SQLite, six tables) | ✅ 0.3.1 |
| Cœur journaux et sauvegarde (journal, log requêtes, règles de rétention, zip) | 🔵 Cœur terminé, UI en 0.4.0 |
| Refonte UI (domaine seul, état de recherche, grille d'onglets, mode lecture) | 🟡 En cours pour 0.4.0, barre 4 boutons livrée |
| Extensions (AMO / XPI local / conversion CRX) | 🔵 Convertisseur écrit, non branché |
| Téléchargeur (multi-fils, reprise, BT / magnet) | ⬜ Prévu 0.5 |
| Analyse et téléchargement vidéo / posts (16 sites) | 🔵 Ossature écrite |
| Capture web vers Markdown / PDF / DOCX | 🔵 Modèles écrits |
| Bibliothèque PDF / EPUB | ⬜ Prévu 0.6 |
| Traduction (Bergamot embarqué) | ⬜ Prévu 0.6 |
| Moteurs de recherche intégrés (Bing / Google / DuckDuckGo / Ecosia / Baidu / Yandex) | ✅ 6, commutables |
| Localisation (EN / ZH-Hans / ZH-Hant / RU / FR / JA / KO) | 🟡 7 locales branchées |
| Gestionnaire de mots de passe (coffre local + remplissage auto) | ⬜ Prévu 0.7 |

Légende : ⬜ Non commencé · 🟡 En cours · 🔵 Partiel · ✅ Terminé

## Pourquoi GeckoView, pas Chromium

| | GeckoView | Chromium (Android) |
| --- | --- | --- |
| Moteur précompilé | **Oui**, AAR officiel, une ligne de dépendance | Aucune bibliothèque, seulement une application complète |
| Extensions installables par une app | **Oui**, `AddonManager` + `mozAddonManager` | Non, même Chrome ne le fait pas |
| Coût d'une compilation maison | 0 | 100 Go de disque / 16 Go de RAM / 8–10 h |
| Taille du paquet | ~60–70 Mo pour une seule ABI arm64 | Équivalent ou plus |

CEF est une solution desktop (Windows / macOS / Linux), absente sur Android. Crosswalk est archivé depuis longtemps, Tencent X5 est une coquille propriétaire. Pour de vraies extensions sur Android, GeckoView est le seul choix réaliste.

## Pile technique

| Couche | Choix |
| --- | --- |
| Moteur | GeckoView `161.0.20261130185826` (arm64-v8a) |
| UI | Jetpack Compose + Material 3 |
| Architecture | Activity unique + ViewModel + Repository |
| Réseau | OkHttp 5 |
| Analyse HTML | jsoup |
| Téléchargements | OkHttp multithread + reprise ; BT via jlibtorrent |
| Rendu PDF | `PdfRenderer` système (PDFium pour la couche texte en P1) |
| EPUB / MOBI / FB2 / CBZ | foliate-js (page interne dans GeckoView) |
| Génération PDF | PdfBox-Android |
| Scan | ZXing |
| OCR | Tesseract |
| Traduction | Bergamot (WASM local, MPL-2.0) |
| Build | GitHub Actions, release uniquement, pas de debug |

## Arborescence

```
app/src/main/java/com/lumen/browser/
├── MainActivity.kt          point d'entrée unique
├── browser/                 wrapper GeckoView, sessions, UI
├── core/
│   ├── Models.kt            modèle métier (téléchargements/média/livres/capture/extensions)
│   ├── crx/                 convertisseur CRX → XPI
│   │   ├── CrxToXpi.kt      extraction du conteneur + pipeline + rapport
│   │   ├── ManifestMapper.kt mapping MV3 → MV2
│   │   ├── JsApiMapper.kt   chrome.* → browser.*
│   │   └── Crx3Proto.kt     extraction de la clé publique CRX3 protobuf
│   └── parser/              parseurs de sites
│       ├── SiteParserRegistry.kt  routage + repli à trois niveaux
│       └── SiteParsers.kt         Douyin / Bilibili / X / détection générique
```

## Compilation

### Dans le cloud (recommandé, seule voie officielle)

Poussez sur `main` ; GitHub Actions compile et publie dans [Releases](https://github.com/ook826092-cloud/lumen-browser/releases).

Les versions contenant `alpha` / `beta` / `rc` sont marquées **Pre-release** ; les numéros propres deviennent des versions stables.

### En local

```bash
export KEYSTORE_PATH=/path/to/lumen-release.jks
export KEYSTORE_PASSWORD='******'
export KEY_ALIAS=lumen
export KEY_PASSWORD='******'

./gradlew :app:assembleFullRelease
```

Sans keystore, la CI génère une signature de test temporaire : installable, mais impossible de mettre à jour une installation existante.

## Signature

Les builds release activent v1, v2 et v3 simultanément pour rester compatibles avec les anciens installateurs et les stores. Les paramètres et la sauvegarde sont documentés hors du dépôt ; **le keystore n'entre jamais dans ce dépôt** (déjà couvert par `.gitignore`).

## À propos de l'analyse et des téléchargements

La détection de ressources est une capacité de base du navigateur : elle ne voit que ce que le navigateur peut déjà consulter. Les parseurs dédiés ne traitent que des médias publiquement visibles — aucun contournement de paywall, aucun DRM, aucun contenu privé. Chacun doit respecter la loi locale et les conditions d'utilisation des sites.

## Licence

[Apache License 2.0](../LICENSE). Avec concession explicite de brevets ; usage commercial, modification et distribution fermée autorisés.

Les licences et attributions des composants tiers sont dans [NOTICE](../NOTICE).

## Contribuer

Projet solo assisté par IA pour l'instant. Ouvrir une issue est plus rapide qu'une PR — le code bouge vite et les PR entrent souvent en conflit.

---

<div align="center">
<sub>Lumen · redonner au navigateur mobile le goût d'un navigateur</sub>
</div>
