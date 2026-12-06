# Lumen 文档目录

这里放**除根目录 `README.md` 之外的全部文档**。根目录只留一份简体中文说明当门面，其余都在 `docs/` 里。

## 多语言说明文档

| 语言 | 文件 | 说明 |
| --- | --- | --- |
| 简体中文 | [`../README.md`](../README.md) | 默认文档，唯一放在仓库根目录的说明 |
| 繁體中文 | [`README.zh-TW.md`](README.zh-TW.md) | 台湾 / 香港用语 |
| English | [`README.en.md`](README.en.md) | 国际通用 |
| Русский | [`README.ru.md`](README.ru.md) | |
| Français | [`README.fr.md`](README.fr.md) | |
| 日本語 | [`README.ja.md`](README.ja.md) | |
| 한국어 | [`README.ko.md`](README.ko.md) | |

每份文档顶部都有语言切换栏，任意一份都能跳到其它六份。

## 其他文档

| 文件 | 内容 |
| --- | --- |
| [`CHANGELOG.md`](CHANGELOG.md) | 版本更新日志，CI 从这里抽 Release 说明 |
| [`../LICENSE`](../LICENSE) | Apache-2.0 正文，按许可证要求必须留在根目录 |
| [`../NOTICE`](../NOTICE) | 第三方组件、版权与出处 |

## 仓库根目录怎么摆

```
lumen-browser/
├── README.md              简体中文说明（唯一放在根目录的文档）
├── LICENSE                Apache-2.0，必须留在根：GitHub 靠它识别许可证，条款也要求随分发附带
├── NOTICE                 第三方组件清单，和法律文件放一起
├── docs/                  除根 README 外的全部文档（本目录）
│   ├── README.md          本索引
│   ├── README.<lang>.md   六种语言的完整说明
│   └── CHANGELOG.md       更新日志
├── app/                   应用源码与资源（Compose UI、GeckoView 封装、核心模型）
├── gradle/                version catalog（libs.versions.toml）与 wrapper
├── build.gradle.kts       根构建脚本
├── settings.gradle.kts    模块与仓库配置
├── gradle.properties      JVM 参数、AndroidX 开关
├── .github/workflows/     CI（build.yml：构建、签名、发 Release）
└── .gitignore             构建产物与签名文件一律忽略
```

判断标准就三条：**构建必需**的留根、**法律必需**的留根、**门面**只留一份 `README.md`。剩下凡是"给人读的"都进 `docs/`。

## 维护约定

1. 新增一种语言要动两处：根 `README.md` 顶部的切换栏、本页的语言表；新文档自己也要带切换栏。
2. 文档之间的链接一律用相对路径，别写死 `github.com` 地址，改名和迁移时才不会断链。
3. 文档配图统一放 `docs/`，目前用 `icon-256.png`，别在根目录堆图片。
4. 改功能先改 `docs/CHANGELOG.md`，再改各语言说明，顺序别反，免得漏掉某一种语言。
5. 签名手册、keystore、口令这类东西**永远不进仓库**，`.gitignore` 已经拦住 `*.jks` / `keystore/`。
