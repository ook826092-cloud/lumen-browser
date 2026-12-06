# Lumen（流光）开发文档

> 版本：v1.0-rc10（+ 33.7/33.8：rc1 实拍暴露的问题 + 0.4.0-rc2 UI 重做方案，交审）
> 更新日期：2026-12-06
> 项目代号：Lumen / 流光浏览器
> 开源协议：Apache-2.0
> 内核：GeckoView（Firefox 同款，预编译 AAR）
> 构建：GitHub Actions（本地机器不参与编译）

---

## 0. 更新记录

> 从 v1.0-rc1 起，本文档进 Git 仓库（`docs/Lumen-开发文档.md`），
> **每条改动由 Git 提交历史记录**，这里不再逐条堆更新日志。
> 要看历史改了什么：`git log -p docs/Lumen-开发文档.md`。

**v1.0-rc10（2026-12-06）——rc1 实拍复盘 + rc2 UI 重做方案**

- 33.7 面板必须是独立空间（rc1 三个毛病的根因）
- 33.8 UI 重做方案：逐页写清用 mochi 哪个组件、长什么样、怎么验收

**v1.0-rc9（2026-12-06）——补下载弹窗 10 条规则、5.16 用户脚本、5.17 Cookie 导出、5.4.0 下载稳定性**

- 5.4.1 下载唤起与弹窗去重（Edge 反面教材：下完永久闭嘴、输入时不弹、弹窗随标签作废）
- 5.16 油猴脚本自动识别 + 安装框 + 脚本库 + GM 兼容层
- 5.17 Cookie 导出（Netscape cookies.txt 默认，安全规矩）
- 5.4.0 下载稳定性 8 条（断点续传、ETag 校验、.lumenpart、自动重试）

**当前版本：v1.0-rc8（2026-12-06）——Safari 逐功能解剖，这轮看得最细**

- 35.2 **页面菜单 17 项逐条列出**（这是之前完全没写的核心）
- 35.3 隐私报告三层结构：总览 / 按网站 / 按跟踪器
- 35.4 无痕浏览的视觉与行为
- 35.5 分享菜单的分组逻辑
- 35.6 扩展管理、35.7 翻译、35.8 网页 App
- 35.9 iOS 26 三套布局的真实差异（修正 32 节）
- **35.10 Safari 的缺点清单**（防止我们抄错）
- 35.11 我们的菜单定稿
- 35.12 安卓上已有的"类 Safari"产品说明什么

**v1.0-rc7（2026-12-06）——Safari 用户视角调研**

- 34.1 又看了起始页、阅读器、标签组三组真图（Apple 官方中文/英文/繁中版）
- **34.2 五条新发现**：起始页搜索框在底部、起始页是纵向卡片流、阅读器是"换排版"不是"藏元素"、标签组是网格+底部分段控件、全站只有一种蓝
- 34.3 归纳苹果官方 + 网友口中的 8 个优点
- 34.4 我们能抄的三条（看得见的隐私 / 阅读器排版 / 卡片流起始页）
- **34.7 安卓还原度诚实评估表**

**v1.0-rc6（2026-12-06）——看了 Safari 真机照片，修正三处误判**

- 33.1 列了实际看的照片来源（Apple 官方支持文档、iOS 26 发布实拍、MacRumors beta 实拍）
- 33.2 十条照片里才看得到的细节
- **33.4 修正 32 节的错**：Safari Compact 底部胶囊只装 3 个东西，不是我说的 6 个；标签卡是"抬起"不是描边；菜单从按钮位置长出来
- 33.5 顶栏/底栏最终形态：底栏去掉刷新（顶栏已有），回到 4 个动作

**v1.0-rc5（2026-12-06）——Safari 解剖 + 全案定调**

- 第 32 节：把 Safari iOS 26 的三套布局、Liquid Glass 的四个物理特征拆开，明确我们复刻哪几条、放弃哪几条
- 定下设计基调：**「半玻璃 + 连续圆角 + 单一强调色」**，所有界面照这一条走，不再东一块西一块
- 标签页规格按你发的图重写（2 列卡片 + 当前项描边 + 底部大圆加号）

**v1.0-rc4（2026-12-06）——补视觉总纲，按 Via 的干净度重做**

- 31.9：把颜色、圆角、图标、间距、层次写成一张表，所有界面照这张表画，不许各画各的
- 顶栏改成白色胶囊 + 域名居中（照 Via），书签从顶栏挪回底栏
- 底线：宁可少一个装饰，也不许出现"白压白、灰压灰、边看不出"

**v1.0-rc3（2026-12-06）——加了输入态搜索页**

- 31.8：点地址栏之后不是"弹个键盘"，而是整页切成搜索态——搜索框 + 快捷方式网格 + 最近访问
- 快捷方式存 Room 新表，可增删排序；最近访问复用历史表

**v1.0-rc2（2026-12-06）——加了 0.4.0-rc1 的 UI 重构方案**

- 第 31 节：顶栏只留主域名、标签页从"叠面板"改成"独立空间"、四层页面层级总则
- 原 0.3.1 的底栏视觉规格作废重写（白压白没边界），新规格见 31.5

**v1.0-rc1（2026-12-06）——方案定型 + 版本路线图**

- 功能定义冻结，新增需求进第 30.6 节「待排期池」，不插当期的队
- 版本路线图钉死：0.3.1 打地基（Room + 底栏）→ 0.3.2 开发者工具 + JS 弹窗 → 0.3.3 扩展 → 0.4 体验补齐
- 全篇结构：1–4 定位与扩展，5 功能清单，6–22 设计与实现，23 UI 组件，24 浏览行为，25 下载，26 内核能力（含阅读模式/GPU/Widevine），27 开发者工具，28 Room 换库，29 缺陷排查，30 路线图

## 1. 项目定位

**一句话**：一个 Safari 风格的轻量浏览器，内置多线程下载器、BT/磁力、真正的浏览器扩展（XPI）、视频/图文解析下载、网页抓取导出 Markdown、PDF/EPUB 书架、网页源码查看、PWA 安装和 Markdown 阅读。

**目标用户**：

- 经常逛 GitHub、下 Release、看开源项目的人；
- 需要手机上快速看 Markdown / PDF / EPUB 的人；
- 想要一个干净、不臃肿、UI 好看的浏览器的人；
- 需要手机浏览器装扩展（广告拦截、翻译、脚本）的人；
- 需要把长文章、推文、公众号文章存成 Markdown 做笔记/归档的人；
- **海外用户**：用 X、YouTube、Instagram、Reddit、Vimeo 的人，需要一个能嗅探/下载、又能装扩展的浏览器。

**不做的事**：

- 不做账号系统、不做云同步，所有数据本地保存。
- 不做任何翻墙、代理、VPN、DNS 劫持类功能。
- 不提供任何资源站、磁力搜索、盗版内容入口。
- 不破解 DRM、不绕过付费墙和登录验证，不提供批量抓取博主主页的功能。
- 不冒充 Firefox：不使用 Firefox 名称、图标、品牌素材，只在关于页声明 "Powered by GeckoView"。

---

## 2. 命名与包名

- 中文名：**流光**
- 英文名：**Lumen**
- 包名：`com.lumen.browser`
- 仓库名建议：`lumen-browser`
- 版本从 `0.1.0` 起步，首个可安装测试版定为 `0.1.0-alpha01`

---

## 3. 扩展系统：原理与实现

这一章回答你反复问的那个问题：**为什么有的浏览器能直接通过 Google / 微软商店装插件？是劫持吗？**

### 3.1 真相：不是劫持，是浏览器自己开了"扩展管理 WebAPI"

以 Firefox for Android 装 AMO 扩展为例，完整链路是这样的：

1. Firefox 内核里自带扩展子系统（AddonManager），它有能力安装、启用、禁用 XPI。
2. Firefox 通过一个开关 `extensions.webapi.enabled`，向网页暴露一个特权对象：`navigator.mozAddonManager`。
3. AMO 网站打开时会探测这个对象：
   - 有 → 说明"这个浏览器能装扩展"，页面上的按钮变成"添加到 Firefox"，点击后调用 `mozAddonManager.createInstall()`，把 XPI 交给浏览器；
   - 没有 → 按钮变成"下载文件"或直接提示不支持。
4. 浏览器收到安装请求，弹出权限确认（这个扩展要读哪些网站、要什么权限），用户同意才真正安装。

所以：

- **不是劫持网站**，也不是"识别到有能力"这种玄学，而是浏览器主动把这个 WebAPI 开给 AMO 用；
- 商店页面的按钮是 AMO 自己根据能力探测渲染的，浏览器只是提供了接口；
- Chrome / Edge 商店同理，它们用的是另一套私有接口（`chrome.webstore.install` 已废弃，现在主要靠商店页 + 浏览器内置的安装流程）。

**GeckoView 默认是关掉这个 WebAPI 的**（安全考虑，不能让随便一个网页都往浏览器里塞扩展）。但它提供了开关：

```kotlin
GeckoRuntimeSettings.Builder()
    .extensionsWebAPIEnabled(true)   // 打开 mozAddonManager
    .build()
```

打开之后，AMO 会把我们当成"支持扩展的 Firefox 系浏览器"，安装按钮直接可用——这就是复刻 Firefox for Android 体验的关键，一行开关的事，不需要改内核、不需要劫持。

> 反过来，Android System WebView 为什么不行：它只有 Chromium 的**内容渲染层**，没有 extensions 模块，也没有 AddonManager。网页上就算调用 `mozAddonManager` 或 `chrome.webstore`，也没有任何东西接收。这是"缺模块"，不是"缺开关"。

### 3.2 我们提供的三个安装入口

| 入口 | 路径 | 体验 |
| --- | --- | --- |
| A. 直接逛 AMO | 地址栏打开 `addons.mozilla.org` | 和 Firefox 一样，页面自己出现"添加到 Lumen"，点一下弹权限，确认即装 |
| B. 内置扩展页 | 侧边菜单 → 扩展 → 商店 | 调 AMO 官方 API（v5）拉取精选/搜索/分类，列表直接装，不依赖网页 |
| C. 本地导入 | 扩展页 → 从文件导入 | 选 `.xpi` 文件，走 `install(file://..., "fromFile")`，同样弹权限 |

技术落点（已核对 GeckoView 161 的 API）：

- `GeckoRuntime.getWebExtensionController()`
- `install(String uri)` / `install(String uri, String installationMethod)`，其中 `INSTALLATION_METHOD_FROM_FILE` 用于本地 XPI
- `list()` / `enable(ext, flags)` / `disable(ext, flags)` / `uninstall(ext)`
- `WebExtensionController.PromptDelegate.onInstallPromptRequest(...)` 拿权限清单，自己画确认弹窗
- `WebExtensionController.AddonManagerDelegate` 监听安装中/成功/失败，用于进度与错误提示
- `WebExtension.MetaData` 里有名称、版本、作者、图标、权限、启用状态，够做管理页

### 3.3 签名：绕不过去的一道门

必须如实写清楚，避免做出来的功能"看起来能装，实际全失败"：

1. AMO 上架的扩展，Mozilla 都签过名（XPI 里有 `META-INF/mozilla.rsa`、`mozilla.sf`）。
2. Mozilla 官方发行的 GeckoView 在编译时开启了强制签名（`MOZ_REQUIRE_SIGNING`），**未签名 XPI 会被直接拒绝**，报 `ERROR_SIGNEDSTATE_REQUIRED` 之类的错误。
3. 所以"本地导入 XPI"只对**已签名**的包有效；用户自己写的扩展，要先传到 AMO 走 unlisted（自发行）渠道拿签名，免费。
4. 想彻底关掉签名校验，只有自编译 unbranded GeckoView 一条路——这正是我们不干的（编译内核不现实）。
5. **不存在"伪造 Mozilla 签名"**，私钥在 Mozilla 手里，别信网上那些"签名破解"。

我们能在产品层面做的：

- 安装失败时给**人话错误提示**，而不是抛一串英文；
- 内置"AMO 开发者签名向导"：一步步教用户把自己的扩展传上去拿签名（附官方链接与 API Key 申请入口）；
- 对 CRX 转换出来的包，直接对接 AMO 自动签名（见第 4 章），把这道门变成流水线的一步。

### 3.4 扩展能力边界（Firefox for Android 现状）

- AMO 上约 7 万+ add-ons，其中扩展类约 2 万个；
- Firefox for Android 从 2023-12 起全量开放扩展，不再限制白名单；
- **uBlock Origin 完整版**可在 Firefox Android 使用（这是相对 Chrome Android 的最大优势）；
- 常见可用：Dark Reader、Stylus、Tampermonkey、沉浸式翻译（部分功能）、Bitwarden、ClearURLs、SponsorBlock；
- 不可用/受限：依赖 `chrome.debugger` 的、依赖 native messaging 的、强依赖 MV3 Service Worker 生命周期的、Chrome 商店支付/身份的。

> 结论：火狐生态在"广告拦截 / 样式 / 脚本"这三类上比 Chrome Android 强，因为 Chrome Android 到 2026 年仍然不支持扩展。

### 3.5 在 AMO 网页上直装，实际会发生什么（v0.9.16）

你问的"能不能直接在 Firefox for Android 那个网页上装"——**能，而且体验可以做到一模一样**。把过程拆开看。

#### 前提：开一个开关

```kotlin
GeckoRuntimeSettings.Builder()
    .extensionsWebAPIEnabled(true)
    .build()
```

这一行的作用：向网页暴露 `navigator.mozAddonManager`。AMO 的前端 JS 一探测到这个对象，就把按钮从「下载文件」换成「添加到 Firefox」。

#### 开与不开，页面长这样

| | 开关开着 | 开关关着 |
| --- | --- | --- |
| 详情页按钮 | 「添加到 Firefox」/「Add to Firefox」 | 「下载文件」/「Download file」 |
| 点下去 | 弹权限确认 → 装 | 下载一个 `.xpi` 到下载目录，不会安装 |
| 装完 | 出现在扩展列表，图标进工具栏 | 什么都没有，用户手里多个没用的文件 |

#### 完整链路（逐步）

1. 地址栏输入 `addons.mozilla.org`，页面检测到 UA 是 Android + `mozAddonManager` 存在，顶部出现「Firefox for Android」的兼容提示。
2. 搜 `uBlock Origin`，进详情页。
3. 点「添加到 Firefox」→ AMO 的 JS 调 `mozAddonManager.createInstall({ url, hash })`。
4. GeckoView 回调我们的 `WebExtensionController.PromptDelegate.onInstallPromptRequest()`，参数里带扩展名、作者、图标、**权限清单**（能读哪些网站、能不能改数据）。
5. 我们自己画一个 mochi 风格的确认弹窗，列权限，用户点「添加」。
6. 内核下载 XPI → 验证 Mozilla 签名 → 安装 → `AddonManagerDelegate.onInstallationSucceeded()`。
7. 我们刷新扩展列表，把 `WebExtension.Action` 的图标画到工具栏（或收进菜单）。

**第 5 步的弹窗必须自己写。** 不实现 `PromptDelegate`，安装请求会被静默丢弃，用户看到的是"点了没反应"——这是最容易踩的坑。

#### 装完的扩展长什么样

- **工具栏图标**：`WebExtension.Action`，有 `icon`、`title`、`badgeText`，我们自己画到地址栏右侧或菜单里。
- **popup 面板**：`action.popupUrl` 是 `moz-extension://<uuid>/popup.html`，在普通 tab 里打开，或者做成底部小 sheet（mochi 的 sheet 正好）。
- **设置页**：`optionsUrl` 同样用 `moz-extension://` 打开。
- **后台页**：MV2 的 background page、MV3 的 service worker 由内核托管，我们不用管。

#### 哪些装得上，哪些装不上

AMO 详情页有一行「Works with Firefox for Android」，标了才能装。

| 类型 | 例子 | 能不能装 |
| --- | --- | --- |
| 广告拦截 | uBlock Origin | **能**，完整版 |
| 样式注入 | Stylus、Dark Reader | **能** |
| 用户脚本 | Tampermonkey | **能** |
| 密码管理 | Bitwarden | **能** |
| 桌面专用 | 依赖 `browser.windows`、`sidebarAction`、native messaging 的 | 装得上但功能缺，或者直接报错 |
| 未签名 | 自己写的、没传 AMO 的 | **装不上**，`ERROR_SIGNEDSTATE_REQUIRED` |

#### 一句话总结

**"网页上直接装"这件事，GeckoView 全都能做，差的只是那一行开关和三个回调。** 我们不是"模拟"Firefox for Android，是走同一套机制。


### 3.6 Firefox 安卓扩展简史：从 9 个到全量（v0.9.17）

你截图那个页面，是 2023 年底才变成现在这样的。之前很惨。

#### 时间线

| 时间 | 事件 |
| --- | --- |
| 2011–2017 | 老 Firefox for Android（Fennec）支持 XUL 扩展，生态还行 |
| 2017 | Firefox 57 Quantum，桌面转 WebExtensions，安卓版跟着转但残缺 |
| **2020 年 8 月** | Fenix 重写版（Firefox 79）上线，**只保留 9 个精选扩展**，后来涨到 22 个 |
| 2023 年 11 月 | Mozilla 宣布要开放 |
| **2023 年 12 月 14 日** | **正式全量开放**，450+ 扩展可用，Firefox 120 起生效 |
| 2023 年 12 月 19 日 | Firefox 121 发布说明写明"新增 400+ 扩展支持" |
| Firefox 122 | 支持从本地文件装 `.xpi` |

**所以答案是：自由装扩展这件事，2023 年 12 月 14 日才开始。** 之前那三年，安卓用户只能在 Mozilla 给的名单里挑。

那三年被骂得挺惨——桌面能装几万个，手机只有 9 个，还都是 Mozilla 挑的。uBlock Origin 在名单里，但稍微冷门一点的就没有。

#### 这些扩展是"专门为安卓做的"吗

**不是。** 三种情况：

| 类型 | 占比 | 说明 |
| --- | --- | --- |
| 跨平台通用 | 大多数 | 同一份代码，桌面和安卓都能跑。WebExtensions API 是统一的，安卓实现了绝大部分 |
| 需要适配 | 一部分 | 涉及 UI 的（popup、browserAction、options）要针对小屏调过，作者测试后才敢勾"Android 兼容" |
| 安卓专属 | 极少数 | 用了 Android 特有能力的 |

Mozilla 的机制是：**扩展作者在 AMO 后台主动勾选"Android 兼容"，这个扩展才会出现在你截图那个页面。** 不是 Mozilla 逐个适配，也不是专门开发。

所以那些没勾的，不是不能跑，是作者没测过、不敢保证。

#### 对我们意味着什么

我们开了 `extensionsWebAPIEnabled(true)` 之后，打开 `addons.mozilla.org/zh-CN/android/`，看到的就是你截图这个页面——**同一批扩展，同一个安装按钮**。

AMO 全部扩展两万多个，标了 Android 兼容的是其中一部分。我们能装的就是这一批，这是生态边界，不是我们的限制。

> 顺便说一句：Chrome for Android 到 2026 年仍然不支持扩展。这是 Firefox 系内核唯一能打的差异点，也是我们选 GeckoView 的核心原因之一。

---

## 4. CRX → XPI 实验转换器（重点）

你要求"必须做出来"。我的判断：**能做，但要分清楚哪些能转、哪些转了也跑不起来**。下面是可以直接开工的方案。

### 4.1 定位与红线

- 定位：实验功能，默认关闭，设置里开"实验室"才出现；
- 输入：用户自己提供的 `.crx` 文件、已解压的扩展目录、或用户粘贴的 Chrome 商店链接（仅解析 ID 并提示用户自行获取文件）；
- 输出：可在 Lumen 安装的 `.xpi`（已签名）或"可安装但未签名"的中间包；
- 红线：
  - 不内置 Chrome 商店爬虫，不批量下载别人的扩展；
  - 不绕过付费扩展的授权校验；
  - 不修改扩展的版权信息，转换后的包保留原作者、原主页、原许可；
  - 转换失败要明确说"不兼容"，不能装作成功。

### 4.2 CRX 文件结构（先拆壳）

CRX3 的结构：

```
"Cr24" (4B) | version=3 (4B, LE) | header_length (4B, LE) | CrxFileHeader (protobuf) | ZIP 数据...
```

- `CrxFileHeader` 里是签名列表（`sha256_with_rsa`）和被签名的 `signed_header_data`（含 crx_id）；
- 把前 12 字节 + header 跳过，剩下的就是标准 ZIP，直接当普通压缩包处理；
- CRX2 是另一种老结构（`Cr24` + version=2 + 公钥长度 + 签名长度 + 公钥 + 签名 + ZIP），也一并支持，代码里按 version 分支。

> 所以"CRX 解包"没有任何魔法，本质就是个带签名的 ZIP。

### 4.3 转换流水线（7 步）

```mermaid
flowchart LR
    A[输入 .crx] --> B[剥 CRX 头]
    B --> C[解压到临时目录]
    C --> D[读 manifest.json]
    D --> E[字段映射 + 生成 gecko id]
    E --> F[代码兼容处理]
    F --> G[重打包 ZIP]
    G --> H[AMO 签名]
    H --> I[输出 .xpi]
```

1. **剥壳**：按 CRX2/CRX3 解析，拿到 ZIP 流；校验 ZIP 完整性，损坏直接报错。
2. **解压**：解到 `cache/convert/<id>/`，拒绝路径穿越（`../`）和超大文件（>100MB 直接拒绝）。
3. **读 manifest**：必须是 JSON，必须有 `name`、`version`、`manifest_version`；缺字段直接失败。
4. **字段映射**：按 4.4 的表逐项转换，记录"改了哪些、删了哪些"，最后展示给用户。
5. **代码处理**：
   - 注入兼容 shim（见 4.5）；
   - MV3 的 `service_worker` 改成事件页；
   - 替换 `chrome.runtime.getURL` 等无需改（Firefox 兼容）；
   - 扫描明显的 Chrome 专有 API 调用，生成"风险清单"。
6. **重打包**：ZIP（store 或 deflate 均可），`manifest.json` 必须在根目录，不能多一层文件夹。
7. **签名**：走 AMO unlisted API（见 4.7），拿到签名 XPI；没有 API Key 时输出未签名包并明确提示"装不上，需要签名"。

### 4.4 manifest 字段映射表

| Chrome 字段 | Firefox 处理 | 说明 |
| --- | --- | --- |
| `manifest_version` | 保留 2 或 3 | Firefox 109+ 支持 MV3，但实现与 Chrome 有差异 |
| `background.service_worker` | 改为 `background.scripts: [worker.js]` | Firefox MV3 用事件页，不支持 service worker |
| `background.type: "module"` | 删除，改普通脚本 | 事件页不支持 ESM 入口，需打包成单文件 |
| `background.page` | 保留；解析失败则拆 `scripts` | 页面里有内联脚本时给出警告 |
| `action`（MV3） | 保留 | Firefox MV3 同样用 `action` |
| `browser_action`（MV2） | 保留 | Firefox MV2 支持 |
| `page_action` | 保留并提示 | Android 上没有地址栏图标位，入口收进菜单 |
| `permissions` 中的 `debugger`、`offscreen`、`sidePanel`、`identity.email` 等 | 删除并记录 | Chrome 专有，Firefox 无对应实现 |
| `permissions` 中的 `declarativeNetRequest` | 保留但降级 | Firefox 只支持静态规则子集，动态规则不支持 |
| `host_permissions` | 保留 | Firefox 127+ 的 MV3 支持 |
| `optional_permissions` | 保留 | 运行时再申请 |
| `content_security_policy` | 字符串 ↔ `{extension_pages: ...}` 互转 | MV2 是字符串，MV3 是对象 |
| `web_accessible_resources` | 字符串数组 ↔ `[{resources, matches}]` 互转 | MV3 结构差异必须转，否则页面加载不到资源 |
| `options_page` | 改为 `options_ui: {page, open_in_tab: true}` | Firefox 推荐 options_ui |
| `commands` 里的 `_execute_browser_action` | 改为 `_execute_action` | MV3 键名变化 |
| `chrome_url_overrides.newtab` | 删除并提示 | Firefox Android 不允许覆盖新标签页 |
| `side_panel`、`sandbox`、`storage.managed_schema`、`offline_enabled`、`minimum_chrome_version`、`update_url`、`key` | 删除 | 无意义或会造成校验失败 |
| `default_locale`、`_locales` | 保留 | 目录结构一致 |
| `icons` | 保留 | 尺寸不全时补默认图标 |
| （新增）`browser_specific_settings.gecko.id` | 生成 `crx-<sha1前12位>@lumen.local` | 签名必需；同一扩展多次转换要保持稳定 |
| （新增）`browser_specific_settings.gecko.strict_min_version` | 写 `128.0` | 低于此版本别装 |

### 4.5 代码层兼容

这一层决定"转出来能不能真的跑"，比字段映射更关键。

**（1）`chrome.*` 与 `browser.*`**

- Firefox 同时实现了 `chrome.*`（回调风格）和 `browser.*`（Promise 风格）；
- 大量 Chrome 扩展用的是 `chrome.*` + 回调，这部分**通常不用改**；
- 用 `chrome.*` 但依赖 Promise 返回值的（Chrome MV3 新写法），注入 `webextension-polyfill`（MIT）做适配；
- 内容脚本里如果用了 `chrome.runtime.sendMessage` 的 Promise 形式，polyfill 能兜住大部分。

**（2）Service Worker → 事件页**

- MV3 扩展的后台逻辑要改写成事件页可用的形式；
- `importScripts()` 在事件页不存在，shim 成动态 `import()` 或构建时内联；
- `self`、`caches`、`fetch` 大多可用，但 `skipWaiting`、`clients` 这类 SW 专有 API 不可用，遇到就记风险；
- 依赖 SW "随时可能被杀死"语义的定时任务，行为会变，需要在风险清单里标红。

**（3）CSP**

- Chrome MV3 默认禁止远程代码、禁止 `eval`；Firefox 类似；
- 扩展里如果有 `eval` / `new Function`，转换后大概率直接报错，扫描到就警告；
- `content_security_policy` 里的 `wasm-unsafe-eval` 两边都支持，保留。

**（4）资源路径**

- `chrome-extension://<id>/...` → Firefox 里是 `moz-extension://<uuid>/...`；
- 扩展内部写死 `chrome-extension://` 的地方要替换成 `browser.runtime.getURL()`，构建时做文本替换，替换不了的标记风险。

**（5）不支持的 API**

注入一个 `chrome` 代理，遇到不存在的命名空间时：

- `console.warn` 一条带扩展名的日志；
- 返回一个"空实现"对象，避免整个扩展因为一行调用直接崩掉；
- 同时在转换报告里列出"该扩展用到了 N 个 Firefox 不支持的 API"。

### 4.6 兼容性分级（给用户的预期管理）

| 级别 | 类型 | 典型例子 | 预期 |
| --- | --- | --- | --- |
| A | 内容脚本 / 样式注入 | 广告拦截（MV2）、Dark Reader、Stylus、沉浸式翻译（划词部分） | 大概率可用，少量样式差异 |
| B | 依赖 storage / 消息 / 弹窗 | 密码管理器、书签同步、RSS 阅读 | 需要改，转换后要测 |
| C | 依赖 Chrome 专有能力 | DevTools 类、`chrome.debugger`、native messaging、侧边栏、SW 生命周期强依赖 | 基本不可用，明确告知 |

产品上不承诺"一键全兼容"，而是转换前先跑静态扫描，给出 A/B/C 预判，让用户决定要不要继续。

### 4.7 签名流程（AMO unlisted，自动化）

Mozilla 提供官方 API，可以脚本化完成"上传 → 校验 → 签名 → 下载签名包"：

1. 在 `addons.mozilla.org/developers/addon/api/key/` 申请 API Key / Secret（免费，需 Mozilla 账号）。
2. 用 JWT（HS256，iss=key，secret 签名）调接口：

```
POST https://addons.mozilla.org/api/v5/addons/upload/     multipart: upload=<xpi>, channel=unlisted
GET  https://addons.mozilla.org/api/v5/addons/upload/<uuid>/   轮询 processed / valid
POST https://addons.mozilla.org/api/v5/addons/            {"upload": "<uuid>", "channel": "unlisted"}
→ 返回 version.file.url，即签名后的 XPI
```

3. 下载签名包，落到 App 私有目录，再走 `install(file://...)`。
4. 没配 API Key 的用户：转换器输出未签名 XPI + 一份"如何签名"的图文指引，不假装能装。

> 这条链路也解释了为什么"必须联网"：签名在 Mozilla 服务器上做，本地没有私钥。

### 4.8 交付形态

分两阶段，避免一上来把 App 做臃肿：

**阶段一：桌面 CLI（先验证可行性）**

- 一个 Python 脚本 `tools/crx2xpi.py`，命令行转换、生成报告、可选调 AMO 签名；
- 跑在 GitHub Actions 上，用户提 issue 附 CRX，CI 转完把结果作为 artifact 发出来；
- 好处：不占 App 体积，迭代快，先把"哪些能转"摸清楚。

**阶段二：App 内实验入口**

- 设置 → 实验室 → "导入 Chrome 扩展（实验）"；
- 选文件 → 本地转换（Kotlin 实现，复用 CLI 的规则表）→ 展示转换报告 → 引导签名 → 安装；
- 转换核心做成独立模块 `:converter`，CLI 和 App 共用同一套规则（JSON 配置驱动的映射表），避免两套逻辑跑偏。

### 4.9 失败模式与提示

| 失败 | 提示 |
| --- | --- |
| CRX 头损坏 | "这个文件不是完整的 CRX，可能下载中断了" |
| manifest 缺失/损坏 | "扩展清单读不出来，无法转换" |
| MV3 + Service Worker 强依赖 | "可以转，但后台逻辑可能不工作，建议找 Firefox 版" |
| 含 Chrome 专有 API | "用到了 N 个 Firefox 没有的接口，转换后部分功能会失效" |
| 未签名 | "转换成功，但 Mozilla 要求签名后才能安装，点这里看怎么签" |
| 签名失败 | 原样展示 AMO 返回的错误码 + 人话解释 |

### 4.10 法律与伦理

- 只转换用户自己拥有/有权使用的扩展；
- 保留原扩展的 LICENSE、作者署名、主页链接，不删除版权头；
- 不提供"破解付费扩展"的能力，检测到付费校验相关代码直接拒绝转换；
- 转换报告里注明"这是非官方转换版本，出现问题找转换者，不要去找原作者"。
- Chrome Web Store 的扩展下载本身受其服务条款约束，产品不内置批量抓取功能。

---

## 5. 功能清单

### 5.1 浏览核心（P0）

| 功能 | 说明 |
| --- | --- |
| Safari 风格 UI | 顶部圆角地址栏 + 底部悬浮玻璃工具栏，页面全屏铺满 |
| 多标签页 | 标签网格，左右滑动切换，上限 20 |
| 地址栏 | 网址/关键词，自动补全，长按粘贴并前往 |
| 默认搜索引擎 | Bing，可切换 |
| 自定义搜索引擎 | 名称 + URL 模板（`%s`），可导入导出 |
| 前进/后退/刷新/停止 | 工具栏 + 边缘手势 |
| 书签/历史 | 本地存储，搜索、删除、清空 |
| 无痕模式 | GeckoSession 独立实例，退出清理 |
| 页面内查找 | `session.finder`，高亮 + 上一个/下一个 |
| 桌面版网站 | `USER_AGENT_MODE_DESKTOP` |
| 长按链接/图片 | `ContentDelegate.onContextMenu` 拿 `linkUri`/`srcUri`，弹原生菜单：复制链接、新标签打开、下载图片、抓取正文（见 5.12） |
| 下载拦截 | `ContentDelegate.onExternalResponse` 接管 |
| 手势 | 边缘滑动前进后退、双击缩放 |
| 隐私报告 | 统计被拦截的跟踪器请求（ContentBlockingController） |

### 5.2 开发者功能（P0，你要的"查看源码"在这）

| 功能 | 实现 |
| --- | --- |
| 查看网页源码 | 菜单 → "查看源代码"：优先用 `view-source:` 打开；Gecko 不支持时回退到 `session.evaluateJS("document.documentElement.outerHTML")` 抓取，进内置代码查看器（等宽字体、行号、高亮、复制、保存为 .html） |
| 查看选中元素 | 长按元素 → 显示标签名、id、class、尺寸、外链资源（轻量版，不做完整 DevTools） |
| 控制台日志 | 注入 console 钩子，按页面收集 log/warn/error，浮层查看，可清空 |
| 网络请求记录 | GeckoView 的 `WebRequest`/`WebResponse` 观察能力 + 扩展层记录，展示 URL、方法、状态、耗时（P1） |
| 自定义 UA | 预设 Android / iPhone / Desktop + 自定义字符串 |
| 缩放 | 50%–200% |
| Cookie 管理 | 查看/清空当前站点 Cookie（`CookieManager`） |
| about:config | 打开 `about:config`（GeckoView 的 `aboutConfigEnabled(true)`），高级用户可调内核参数 |
| 页面信息 | 证书信息、编码、页面大小 |

> 参考：Kiwi Browser 的开发者工具交互、Firefox 的 view-source 行为。只参考交互，代码自己写。

### 5.3 扩展（P0）

- 三条安装入口（见 3.2）；
- 已装扩展管理：列表、启用/禁用、卸载、查看权限、打开选项页；
- 扩展按钮（browser action）收进菜单，点击触发 popup；
- 安装权限确认弹窗（自绘，展示权限 + 可访问域名）；
- 扩展更新检查（AMO `update()`）；
- 一键停用全部扩展（排障）；
- 扩展数据本地存储，不上传；
- 实验：CRX 导入转换（第 4 章）。

### 5.4 下载器（P0）

| 协议 | 支持方式 |
| --- | --- |
| http / https | 自研多线程下载器（8 连接，Range 分片，断点续传） |
| ftp | Apache Commons Net |
| thunder:// | Base64 解码还原 http/https |
| magnet / .torrent | jlibtorrent（libtorrent 封装） |
| ed2k:// | 解析并提示暂不支持，可复制/交给外部 App |
| 批量 | 多行粘贴，单次最多 50 条，自动去重 |

关键约束（你特别强调的）：

- 文件统一落 `/storage/emulated/0/Download/Lumen/`；
- 写入方式：API 29+ 走 MediaStore（`RELATIVE_PATH=Download/Lumen`），API 26–28 走文件路径 + 存储权限；
- **系统文件管理器能看到，App 内"文件"页也能看到，同一份文件，不复制、不搬移**；
- App 内维护一份任务索引（URL、文件名、大小、状态、完成时间），扫描目录时以实际文件为准，索引丢失也能从目录恢复；
- 长按任务：复制原始下载链接（跳转后的真实地址也保留）、复制文件名、重新下载、删除（可选同时删本地文件）；
- 通知：前台服务 + 进度通知，完成后点击打开；
- 下载引擎抽象成 `DownloadEngine` 接口，HTTP / FTP / BT 三套实现，UI 不感知。

#### 5.4.0 下载稳定性（你点名：不能连断点续传都不支持）

你提的要求："下载这个东西最好稳定一些。"写死这几条，缺一不出包：

| # | 能力 | 做法 |
| --- | --- | --- |
| 1 | **断点续传** | Range 分片下载，暂停/断网/杀进程后重新开始 → 先探测服务器 `Accept-Ranges: bytes`，有则从已完成字节续传（发 `Range: bytes=N-`），无则整文件重来并在 UI 标明"服务器不支持续传" |
| 2 | **校验一致性** | 续传前比对 `ETag`（优先）或 `Last-Modified`，变了就废弃旧分片重来，防止拼出错文件 |
| 3 | **临时文件** | 下载中写 `文件名.lumenpart`，全部校验完才改名成正式名；文件管理器里看不到半截文件，也杜绝"以为下完了" |
| 4 | **自动重试** | 网络抖动自动重连，指数退避（1s/2s/4s/8s，上限 5 次），单次失败不弹错误框，静默重试；连续 5 次失败才置"失败"状态，可手动重试 |
| 5 | **大小校验** | 完成后比对 Content-Length（有则比），不一致判失败不改名 |
| 6 | **406/416 兜底** | Range 被服务器拒绝时自动退回单线程全量下载，不卡死 |
| 7 | **限速与并发** | 同时最多 3 个任务、单任务 8 连接，可设置里调 |
| 8 | **通知可恢复** | 通知栏显示进度百分比和速度，点击进任务页；任务页里每条可暂停/继续/重试/复制链接 |

验收场景：

1. 下到一半关网 → 恢复网络后点继续 → 从断点续，不从 0 开始（拿一个 100MB+ 的文件实测）；
2. 下到一半强杀 App → 重开 → 任务还在，状态"已暂停"，点继续从断点续；
3. 换个不支持 Range 的服务器 → 自动退回整下，不死循环；
4. 文件下完 → 能直接打开（zip 能解、apk 能装），没有半截文件；
5. 三个任务同时下 + 第四个排队 → 不互相抢死。

#### 5.4.1 下载唤起与弹窗去重（来自你用 Edge 遇到的坑）

你反馈的 Edge 问题，本质是两个要求：

**要求一：贴了下载链接就必须唤起下载弹窗，不能什么都不做。**

- 触发来源不止"点了 <a download>"。真实世界里下载链接是这样的：
  - 服务端返回 `Content-Disposition: attachment`（CDN、网盘最常见）；
  - 返回的 MIME 类型不是浏览器能显示的（`application/octet-stream`、`application/zip`、`application/x-msdownload`、apk、rar、7z 等）；
  - `Content-Length` 很大且类型是二进制；
  - 地址栏直接贴了一个文件链接。
- 实现走 GeckoView 的 `NavigationDelegate.onExternalResponse` / `DownloadDelegate.onDownloadStart(session, info)`，命中就弹下载确认框（文件名、大小、来源域名、保存位置、[下载][取消]）。
- 网盘类跳转（http → http 302 → 真实文件地址）不重复弹，等最后一次响应判定。
- 显示不了的类型一律走下载，**不要白屏、不要把 zip 当文本渲染成乱码**。

**要求二（Edge 的反面教材）：弹一次就该安静，绝不能追着弹。**

你描述的"换到别的网页还在弹，换个链接又先弹旧的"，是缓存队列没清干净。我们写死这几条：

| # | 规则 | 说明 |
| --- | --- | --- |
| 1 | 一链接一弹窗 | 同一个下载 URL 在同一次会话里只弹一次，再次命中直接静默进任务列表（后台通知可见） |
| 2 | 离开即作废 | 页面导航走（`onLocationChange` 到别的 URL）后，该页遗留的待确认下载立即取消，不再弹 |
| 3 | 历史往返不复燃 | 前进/后退、从 bfcache 恢复的页面，不重新触发下载弹窗 |
| 4 | 弹窗单例 | 全局同时只允许一个下载确认框，新来的排到旧的后面，绝不叠层 |
| 5 | 可撤销 | 弹窗内"取消"后，同一 URL 的后续自动触发（如页面自动重试）静默忽略，30 秒内不再问 |
| 6 | 用户主动行为才算数 | 只有地址栏回车、点击链接、脚本导航到文件类型才触发；页面 <img>/<video> 等被动资源一律不弹 |
| 7 | 去重键 | `URL 去掉 fragment` + `Content-Disposition 文件名`，两个都相同才算同一个下载 |
| 8 | **下完就永久闭嘴** | 任务状态变成"下载中/已完成/失败"之后，同 URL + 同文件名**永远**不再弹框，只在页内给一条轻提示"已在任务列表"。不能因为 302 重试、页面自动重发请求、Service Worker 重新触发就复活弹窗 |
| 9 | **输入时不弹** | 地址栏聚焦、输入法开着的时候，任何下载确认框都不许出现（Edge 最逆天的就是你正在打字它弹出来）。此时触发的下载先静默排队，等输入框失焦后最多补一条"页内横幅"，不再弹框 |
| 10 | 弹窗归页面管 | 下载确认框随标签生命周期走：关闭标签、导航走，该标签名下所有待确认下载全部作废，不是"暂停等待" |

验收场景（对应你遇到的）：

1. 地址栏贴一个直链 apk → 立刻弹一次确认框；点"取消"→ 不再弹；
2. 确认下载后切到别的标签、再打开别的网页 → **不再出现任何下载弹窗**；
3. 同一个链接再贴一次 → 若已完成/已取消，提示"这个文件已经在任务里"，不弹新框；
4. 一个页面连续触发 3 个下载（打包下载常见）→ 一个框一个框排队出，不叠在一起；
5. 返回到刚才那个下载页（后退键）→ 安静，不复弹。
6. **点确认、下载完成之后**，不管 302 重试多少次、页面怎么重发请求、你切去地址栏开始打字——**一个窗都不能再出现**（你这次在 Edge 遇到的就是这条）；
7. 正在地址栏打字时触发下载 → 不弹框，打完字失焦后最多一条"已开始下载 xxx"的横幅。

### 5.5 Safari 特性对齐（P0）

对标版本：**iOS 26 的 Safari**（Liquid Glass 改版后的形态），同时把 iOS 27 的几项能力做成本地替代版放进 v1（见 5.5.8）：智能标签分组、网页变更提醒、玻璃透明度滑杆；自然语言生成扩展不做。

#### 5.5.1 三套布局：Compact / Bottom / Top

iOS 26 的 Safari 不再是"顶部/底部"二选一，而是三套：

| 布局 | 地址栏位置 | 默认 | 行为 |
| --- | --- | --- | --- |
| **Compact** | 底部悬浮，夹在返回键和"⋯"之间，单行 | 是 | 滚动时整条栏缩小，上滑恢复；在地址栏上左右滑切换标签，上滑进入标签视图 |
| **Bottom** | 底部全宽，地址栏 + 工具栏分开 | 否 | 分享、书签、标签按钮常驻；滚动同样收起 |
| **Top** | 顶部地址栏，底部工具栏 | 否 | 传统布局，适合单手够不到底部的用户 |

三套都继承液态玻璃质感，滚动时都会"缩下去"，把屏幕让给内容。实现上：

- Compose 维护 `ChromeLayout` 状态，三套各写一个 composable；
- 滚动方向由 GeckoView 的 `ContentDelegate.onShowDynamicToolbar` / `onHideDynamicToolbar` 驱动，不用自己猜滚动位置；
- `GeckoView.setDynamicToolbarMaxHeight` 预留底栏高度，避免网页底部被遮挡。

#### 5.5.2 干扰元素消除（Distraction Control，即"粒子消除"）

这是 Safari 18 起最特别的功能，也是你点名要的。完整还原它的交互：

1. 页面菜单 → **隐藏干扰元素**（Hide Distracting Items）；
2. 进入选择模式，页面顶部出现提示条"选择要隐藏的项目"；
3. 手指划过元素，元素出现蓝色描边，中间浮出"隐藏"按钮；
4. 点"隐藏"→ 元素**碎成粒子消散**，后面的内容立刻补位；
5. 可以连续隐藏多个，点"完成"确认，点"取消"全部还原；
6. 页面菜单里出现"显示隐藏项目"，一键恢复；
7. **按域名记住**：下次打开同一站点，隐藏过的元素自动不显示，刷新也不回来。

技术实现：

- 注入选择器脚本：`pointerdown` 命中 `elementFromPoint`，向上找"块级容器"（面积、定位、层级综合判断），画蓝色描边 + 隐藏按钮；
- 隐藏时记录稳定的 CSS 选择器路径（id > 唯一 class > nth-child），存进本地数据库，key 是域名；
- 页面加载时按域名注入 `display:none !important` 的样式表，实现"记住"；
- 粒子动画在页面内做：把元素克隆成若干 `clip-path` 小片，随机位移 + 淡出 + 轻微旋转，300–450ms 后移除克隆并隐藏原元素；
- 明确告知用户：**它不是广告拦截器**，动态刷新出来的广告可能再出现；要彻底拦截请装 uBlock Origin；
- 隐私模式下的隐藏记录不写入普通模式（和 Safari 一致）。

#### 5.5.3 阅读器（Reader）

- 入口：页面菜单里的"显示阅读器"，可读性足够时才出现；
- 提取：Readability.js 拿标题、作者、时间、正文、题图；
- 清洗：广告位、推荐流、评论区、悬浮按钮、Cookie 弹窗、相关阅读；
- 排版：
  - 字体：系统无衬线 / 衬线 / 圆体；
  - 字号 4 档（16 / 18 / 20 / 22sp）；
  - 行距 1.5 / 1.7 / 1.9；
  - 背景：纸白 / 米黄 / 浅灰 / 纯黑；
  - 页宽限制，图片居中自适应；
- 交互：滚动、进度记忆、退出、分享原文链接、**朗读页面**（系统 TTS，对应 Safari 的 Listen to Page）；
- 失败兜底：明确提示"这个页面不支持阅读器"，不硬改页面。

#### 5.5.4 起始页 / 标签页 / 配置文件

| 能力 | 说明 |
| --- | --- |
| 起始页模块 | 收藏、常访问、隐私报告、阅读列表、最近关闭、背景图，可自由开关与排序 |
| 标签页总览 | 网格卡片，拖动排序，上滑关闭，长按进入多选 |
| 标签页组 | 命名、配色、折叠；组内标签独立 |
| 配置文件（Profiles） | 工作/个人/学习分开，各自独立的 Cookie、历史、书签、扩展；地址栏颜色随配置文件变化 |
| 共享标签组 | 生成链接/文件分享标签组（不做账号同步，只做本地导出） |
| 最近关闭 | 保留最近 25 条，一键恢复 |

> Profiles 是 Safari 17 起的能力，对"工作号和生活号分开"很实用；我们本地实现，不联网。

#### 5.5.5 隐私

| Safari 能力 | Lumen 实现 |
| --- | --- |
| 智能防跟踪（ITP） | 第三方 Cookie 限制 + 跟踪器域名清单 + 请求拦截 |
| 高级指纹保护 | Safari 26 起对所有浏览生效；我们对 Canvas/WebGL/字体指纹做干扰，按站点可关 |
| 隐私报告 | 起始页 + 站点级：7 天内拦截的跟踪器数量、类型、来源 |
| 无痕浏览 | 独立 GeckoSession，退出即清；可加应用锁（指纹/密码） |
| 单站点设置 | 相机/麦克风/定位/通知/自动播放/阅读器/桌面版，按域名记忆 |

#### 5.5.6 其他容易漏掉的 Safari 细节

- **页面菜单**（地址栏左侧"ᴀA"位置）：阅读器、隐藏干扰元素、降低隐私保护、翻译、下载、管理扩展、打印、页面查找、请求桌面网站、隐藏工具栏；
- **地址栏手势**：点一下进入搜索，长按粘贴并前往，左右滑切换标签，上滑进标签总览；
- **下拉刷新**、**点状态栏回到顶部**；
- **长按链接预览**：弹出菜单（新标签打开、复制链接、下载、分享）；
- **下载**：页面触发的下载进"下载"列表，文件落 `Download/Lumen`；
- **添加到主屏幕**：Safari 26 支持任意网页装成 Web App（全屏、出现在应用切换器）；我们用 ShortcutManager + 独立任务栈实现；
- **网页翻译**：Safari 用系统翻译；我们没有 Apple 的翻译服务，方案是调用系统翻译 Intent，或推荐装翻译扩展；
- **标签页音频**：标签上显示喇叭图标，可静音；
- **密码/通行密钥自动填充**：接 Android Autofill；
- **书签导入导出**：支持 Chrome/Edge/Safari 的 HTML 书签文件；
- **打印 / 存 PDF**：走 Android PrintManager。

#### 5.5.7 优先级

| 优先级 | 功能 |
| --- | --- |
| P0（v1 必须有） | 三套布局、阅读器、干扰元素消除、标签总览、起始页、隐私报告、无痕、页面菜单、下载、桌面版、页面查找 |
| P1 | 标签组、Profiles、朗读页面、添加到主屏幕、书签导入导出、单站点设置、智能标签分组（本地）、网页变更提醒、本地摘要、玻璃透明度滑杆 |
| P2 | 指纹保护、共享标签组、翻译、打印/存 PDF、标签音频 |

#### 5.5.8 iOS 27 Safari 的新东西，我们跟哪些

iOS 27 的 Safari 主要加了三样 AI 能力，加上一个外观微调；页面摘要则是 Safari 之前就有的能力，我们顺带做本地版：

| 能力 | 实际作用 | 我们的取舍 |
| --- | --- | --- |
| Organize by Topic | 用 Apple Intelligence 把标签页按主题自动分组 | **做本地版**：按域名 + 标题关键词聚类，不联网；效果不如大模型，但隐私和离线优先 |
| Notify Me | 让 Safari 盯着网页，价格变了/补货了发通知，可设每天/每周/每月检查 | **做**：本地定时抓取 + 正文 diff + 本地通知，不经过服务器 |
| Describe an Extension | 用一句话描述，AI 直接生成一个 Safari 扩展 | **不做**：需要大模型和代码生成，成本和风险都高；用"脚本模板 + 油猴"替代 |
| Liquid Glass 透明度滑杆 | 设置里从"极透明"到"完全着色"可调（系统级） | **做**：设置里加"玻璃不透明度"滑杆，实时预览 |
| Ask to Browse（家长审批） | 孩子访问新网站时向家长发请求 | **可选 P2**：只做本机应用锁 + 站点白名单，不做跨设备审批 |
| 页面摘要（Safari 既有） | 阅读器里总结全文 | **做轻量版**：本地抽取式摘要（TextRank），不调用云端，质量一般但够用 |

> 资料来源：Apple 新闻稿《Major updates for Apple's software platforms are now available》（2026-09-14）、Apple 支持《What's new in iOS 27》、Apple 支持《About iOS 27 Updates》。

#### 5.5.9 这几个功能怎么落地（不吹牛版）

**智能标签分组（Organize by Topic 的本地替代）**

- 取每个标签的域名、标题、正文前 2KB；
- 标题分词后算 TF-IDF，按余弦相似度聚类；
- 同域名强制同组，组名取组内最高频的 2–3 个词；
- 用户可以手动改名、并组、拆组；
- 全程本地，不上传标题和正文；
- 局限：不懂语义，标题写得含糊时会分错，属于"帮你整理"而不是"真懂你"。

**网页变更提醒（Notify Me）**

- 用户主动把一个页面加入监控，选频率：每天 / 每周 / 每月；
- WorkManager 定时任务，用 OkHttp 拉 HTML，Readability 抽正文，去掉广告和导航；
- 对正文做规范化后算 SimHash，和上次基线比，超过阈值才通知；
- 通知里给"变了哪几句"的摘要，点开直接跳到页面；
- 只监控用户手动添加的页面，单域名限 5 个，避免变成爬虫；
- 需要登录的页面不监控（拿不到 Cookie 就明确失败）。

**页面摘要（本地抽取式）**

- Readability 抽正文 → 分句 → TextRank 选前 5 句；
- 不联网、不调用任何大模型；
- 适合新闻、博客，不适合小说和表格密集的页面；
- 界面上标注"本地摘要"，不冒充 AI 总结。

**Describe an Extension（明确不做）**

- 自然语言生成扩展需要大模型 + 代码沙箱 + 安全审核，成本和风险都不适合当前阶段；
- 替代方案：内置几个常用油猴脚本模板（去广告、夜间模式、网页宽屏、复制解锁），用户改两行就能用。

### 5.6 Markdown 阅读（P1）

- `.md` / `.txt`：marked.js 渲染 + 阅读主题；
- 目录跳转、字号、主题、进度记忆；
- 注册 Intent Filter，可从文件管理器"用 Lumen 打开"；
- 网页抓取导出的 Markdown 直接用这个阅读器打开，见 5.12；
- EPUB 已移到 5.10，统一用 Readium 读。

### 5.7 PWA（P1）

- 探测 `manifest.json`（name/icons/start_url/display）；
- 地址栏出现"安装"→ 创建桌面快捷方式；
- 独立任务栈、无地址栏打开；
- 不承诺完整离线包（GeckoView 的 Service Worker 能力有限），文档如实说明。

### 5.8 文件与关于（P0）

- 文件页：`Download/Lumen` 列表，大小、时间、类型图标，打开/分享/重命名/删除/查看所在目录；网页抓取导出的 `.md` / `.pdf` / `.docx` 都在这里；
- 关于页：组件清单 + 每个组件的协议原文（`assets/licenses/`），缺失时保留名称并给主页链接；
- 本项目 **Apache-2.0** 全文 + `NOTICE` 文件 + 版权声明；
- 致谢：GeckoView、Miuix、OkHttp、jlibtorrent、Readability.js、marked、highlight.js 等。

### 5.9 视频解析与下载（P0）

目标：像 yt-dlp 一样"贴个链接就能下"，但做成手机浏览器该有的体验；抖音的图文（图集）单独支持。

#### 5.9.1 输入方式

- 地址栏/下载页直接粘贴链接；
- 粘贴抖音分享文案（带口令、短链那种一整段），自动从文本里抠出 URL；
- 剪贴板识别：复制链接后打开 App，顶部提示"检测到视频链接，去解析"；
- 网页内长按视频/链接 → "解析并下载"。

#### 5.9.2 站点覆盖

| 站点 | 视频 | 图文/图集 | 主路径 |
| --- | --- | --- | --- |
| 抖音 | 支持 | **支持** | 原生解析 |
| 快手 | 支持 | 部分 | 原生解析 |
| 小红书 | 部分 | 部分 | 原生解析 |
| B 站 | 支持 | 部分 | 原生 + yt-dlp |
| 微博 | 支持 | 部分 | 原生解析 |
| TikTok | 支持 | 部分 | 原生 + yt-dlp |
| X / Twitter | 支持 | 部分 | **嗅探 + 原生** |
| YouTube | 尽力 | — | yt-dlp（受 JS 挑战影响，可能失败） |
| Instagram | 尽力 | 尽力 | yt-dlp（需登录的会失败） |
| Facebook | 支持 | 部分 | 嗅探 + yt-dlp |
| Reddit | 支持 | 部分 | 嗅探 |
| Vimeo | 支持 | — | 嗅探 |
| Twitch | 支持（点播） | — | 嗅探 + yt-dlp，直播不保证 |
| SoundCloud | 支持（音频） | — | yt-dlp |
| 直链 mp4 / m3u8 / webm | 支持 | — | 内置下载器 |

文本类平台（X、知乎、微信公众号、Reddit、Medium 等）的解析结果不是视频，而是 Markdown；解析器分层和平台清单见 5.9.9，抓取规则见 5.12。

不提供站内搜索、不提供"批量抓取某个博主全部作品"的入口，只处理用户主动粘贴或正在播放的单个内容。

#### 5.9.3 三路架构：浏览器嗅探 + 原生解析 + yt-dlp

先把话说明白：yt-dlp 确实要 Python，但不是让用户装 Python，而是把 CPython 运行时用 Chaquopy 打进 APK，用户看到的还是一个正常 App。真正的问题是"只靠浏览器技术能不能覆盖海外平台"——能覆盖一部分，但覆盖不了全部，所以要三路。

**第一路：浏览器媒体嗅探（纯浏览器技术，零 Python）**

- GeckoView 的 `WebRequest`/`WebResponse` 监听媒体请求：`video/*`、`audio/*`、`m3u8`、`mpd`、`mp4`；
- 注入 JS 钩住 `HTMLMediaElement.src`、`URL.createObjectURL`、`MediaSource.addSourceBuffer`，记录 blob/MSE 播放地址；
- 抓页面里的 `<video>`、`<source>`、`performance.getEntriesByType('resource')`；
- 用户点"下载"时，把嗅探到的候选按清晰度、是否含音轨列出来；
- m3u8/mpd 分片下载后，用 `MediaExtractor` + `MediaMuxer`（系统 API）或 Media3 Transformer（Apache-2.0）转封装成 mp4；
- 适用：X、Reddit、Vimeo、Facebook 这类"网页里直接播"的站点；
- 实现上不重复造轮子：以 **Media Downloader Unleashed**（MIT，Firefox Android 可用）为主参考，**FlowPick**（MIT）补 MPD/直链嗅探；能直接内置 XPI 就内置，不能就 fork 核心（见 5.9.7）；
- 局限：
  - 只能抓到"已经播过"的流，拿不到完整清晰度列表；
  - MSE 分段可能不完整，直播流不处理；
  - 加密流（DRM）直接拒绝，不做破解；
  - YouTube 这类签名/PO Token 站点，嗅探到的分片经常 403 或限速。

**第二路：原生 Kotlin 解析器（快、省电）**

- 抖音、快手、小红书、B 站、微博、TikTok、X；
- X 只处理单条公开帖：解析页面/公开接口，必要时用访客 token，不碰用户账号密码；
- 抖音图文从这里走，见 5.9.5；
- 优点：启动快、体积小、可控；缺点：站点改版要跟着改。

**第三路：yt-dlp 引擎（可选，覆盖长尾）**

- 用 **Chaquopy**（MIT）在 App 内嵌 CPython，**用户不需要安装 Python**；
- 内置 **yt-dlp 源码**（Unlicense），不是 PyInstaller 独立二进制——那个整体按 GPLv3+ 算；
- 只做解析（`--dump-single-json`），下载交给自研下载器；
- 不打包 ffmpeg，合并走系统 MediaMuxer；
- 覆盖 YouTube、Instagram、Facebook、Twitch、SoundCloud 等长尾站点；
- 做成 **可选引擎**：设置里可关；同时出 `full` 和 `lite` 两个构建，lite 不带 Python，包体小一圈；
- 部分站点需要 JS 运行时（YouTube nsig），没有 Deno 会失败，界面如实提示，不装作成功。

一句话：浏览器嗅探负责"看得见就能下"，原生解析负责国内高频和 X，yt-dlp 负责"剩下的几千个站"。

#### 5.9.4 解析结果与下载

统一的 `MediaInfo`：

```
title / author / cover / duration
type: VIDEO | IMAGES
formats: [url, quality, mime, size, hasAudio, headers]
images: [url...]
sourceUrl / site / extra
```

- 默认选"最高画质且含音轨"的格式；
- DASH 分离（视频轨、音频轨分开）时，分别下载临时文件，`MediaMuxer` 合并成 mp4，合并完删临时文件；
- 请求头按站点补 `Referer`、`User-Agent`，Cookie 从 GeckoView 的 CookieManager 取（用户已登录的站点能下更高清）；
- 落盘：
  - 视频 → `Download/Lumen/视频/<标题>.mp4`
  - 图文 → `Download/Lumen/图文/<标题>/01.jpg`、`02.jpg`…
  - 同时写 MediaStore（`Movies/Lumen`、`Pictures/Lumen`），系统相册和文件管理器都能看到；
- 下载页显示进度、速度、剩余时间；长按复制原始链接；失败可续传重试。

#### 5.9.5 抖音图文（重点）

1. 从分享文案里抠出 `v.douyin.com` 短链；
2. 跟随 302 到 `www.iesdouyin.com/share/video/{id}` 或 `/share/note/{id}`；
3. 抓 HTML 里的 `_ROUTER_DATA` JSON；
4. 取 `aweme_detail.images[].download_url_list`（没有就退回 `url_list` 最后一项），按顺序下载；
5. 视频取 `video.play_addr.url_list`；
6. 图集按原顺序下载，命名 `01.jpg`、`02.jpg`，同时写一个 `info.json` 保存标题、作者、原链接、发布时间；
7. 解析失败时给明确原因（链接失效、作品删除、需要登录），不反复重试。

> 说明：我们不做"去水印"处理，只是优先取平台自己提供的原图/原视频地址；如果平台只给带水印的版本，就保存带水印的版本。

#### 5.9.6 合规边界

- 只解析用户主动提供或正在播放的单个内容，不做搜索、榜单、批量爬取；
- 不破解 DRM、不绕过付费墙和登录验证；
- 下载内容版权归原作者，App 内首次使用提示"仅限个人离线保存"；
- 平台条款可能不允许下载，是否使用由用户自行判断。

#### 5.9.7 开源解析器调研（2026-12）

结论先说：**浏览器技术这条路成立，而且已经有能在 Firefox Android 上跑的现成开源扩展。** 不用从零造嗅探器。

| 项目 | 许可证 | 技术 | 覆盖 | 结论 |
| --- | --- | --- | --- | --- |
| **Media Downloader Unleashed** | MIT | Firefox WebExtension（JS） | M3U8、MPD、直链媒体；**明确支持 Firefox Android**；不支持 YouTube | **首选参考，甚至可以直接内置它的 XPI** |
| **FlowPick** | MIT | WebExtension（TypeScript/Vue） | M3U8、MPD、MP4/WebM/音频/图片；webRequest + fetch/XHR 注入四层嗅探；本地合并 | **次选参考，嗅探逻辑更完整** |
| **YunX（CYQawa）** | AGPL-3.0 | Kotlin/Compose Android App | 国内网盘 + 抖音/小红书/快手/微博/AcFun/B站/Pixiv；Range 分片、断点续传、图集、B站合轨 | **参考价值高**：完整 App 不是库；复制代码需整包 AGPL，网盘部分不建议碰 |
| **hls-downloader（puemos）** | MIT | WebExtension + ffmpeg.wasm | HLS；视频/音频轨道选择；本地合并 MP4/MKV | HLS 参考；wasm 约 10MB，偏重 |
| **OpenDownloader** | MIT OR Apache-2.0 | Rust → WebAssembly | HLS、直链、音视频合并、断点续传；**不支持 DASH，无移动端** | 核心可参考，不直接嵌 |
| **Cobalt** | AGPL-3.0 | Node/Svelte 服务端 | 100+ 站点，覆盖最广 | **不用**：AGPL + 要服务器，和 Apache-2.0/本地优先冲突 |
| **Lux（原 Annie）** | MIT | Go CLI | 40+ 站点，含 YouTube/B站/抖音；合并依赖 ffmpeg | 无 Python 备选，但不是浏览器技术 |
| **StreamDL** | GPL-3.0 | WebExtension | HLS/MP4/字幕 | 不用 |
| **Live Stream Downloader** | MPL-2.0 | WebExtension | HLS，多线程、断点续传 | 可参考，MPL 文件级 copyleft |

**怎么用：**

1. **首选 Media Downloader Unleashed**：它已经证明"Firefox Android + WebExtension + M3U8/MPD 嗅探 + 本地下载"可行，代码 MIT，体积 400KB 左右。我们可以：
   - 直接把它作为内置 XPI 预装，用户点扩展图标就能用；
   - 或者 fork 它的检测/下载逻辑，接进 Lumen 自己的下载页和 UI。
   - 如果 GeckoView 对 `downloads` API 支持不完整，就保留它的嗅探前端，把下载动作通过消息桥交给 Lumen 原生下载器。
2. **FlowPick 补细节**：它的四层嗅探（Content-Type、URL 正则、fetch/XHR 注入、MediaSource）比一般扩展完整，MPD 支持也更明确；MIT，适合参考/移植。
3. **hls-downloader 补轨道选择**：HLS 的音视频分离轨道选择、ffmpeg.wasm 本地合并思路可以借鉴；我们不用 wasm，改用原生 MediaMuxer，省 10MB。
4. **YouTube 仍然特殊**：上面这些浏览器扩展基本都明确"不支持 YouTube"。YouTube 的签名/PO Token 不是普通嗅探能解决的，所以 YouTube 还是走 yt-dlp 兜底，或者接受失败。
5. **Cobalt 只当覆盖范围的参考**：它支持 100+ 站点，但 AGPL-3.0 + Node 服务端，既不能链进 Apache-2.0 App，也不符合"本地处理"的方向；不采用。

> 也就是说：**X、Reddit、Vimeo、Facebook、大部分 HLS/DASH 站点，用开源浏览器扩展的路线就能拿下；YouTube、Instagram 这类再交给 yt-dlp。** 这比纯自研嗅探省很多时间，也比一上来就塞 Python 更符合你的想法。

#### 5.9.8 GPL / AGPL 组件评估：只有两个值得犹豫

| 组件 | 许可证 | 强在哪 | 值不值得为它换协议 |
| --- | --- | --- | --- |
| **NewPipe Extractor** | GPL-3.0 | YouTube / YouTube Music 原生 Java 实现，Android 上不依赖 Python、不依赖 Deno；对 YouTube 改版跟进快 | **唯一值得认真考虑**：如果 YouTube 是刚需，且接受整包 GPL-3.0，它确实比 yt-dlp 在手机上稳 |
| **MuPDF** | AGPL-3.0 / 商业 | PDF 渲染快、内存低、CJK 字体处理好 | 性能强，但 AGPL 代价大；原生 PdfRenderer + foliate-js 已经够用，**不换** |
| **Cobalt** | AGPL-3.0 | 100+ 站点，覆盖最广 | 服务端 Node，不能本地嵌入，**不算可用的 App 组件** |
| **youtubedl-android** | GPL-3.0 | 封装 yt-dlp，接入省事 | 不如直接用最新 yt-dlp；维护慢，**不换** |
| **StreamDL** | GPL-3.0 | HLS/MP4/字幕扩展 | MIT 的 Media Downloader Unleashed / FlowPick 更合适，**不换** |
| **aria2** | GPL-2.0 | 多线程下载很强 | 现有下载器 + jlibtorrent 够用，**不换** |
| **ffmpeg** | LGPL / GPL | 转码、合并、格式支持最全 | MediaMuxer + Media3 Transformer 够用；真需要时可用 LGPL 构建，**不必换 GPL** |

**结论：**

- 真正能明显提升体验的 GPL 组件，只有 **NewPipe Extractor 对 YouTube** 这一项；
- 但它只解决 YouTube / YouTube Music / SoundCloud / Bandcamp / PeerTube，不解决 Instagram、Facebook、Twitch；
- 为它换 GPL-3.0，等于整包开源；不换，YouTube 就继续用 yt-dlp 尽力，失败时明确提示；
- MuPDF 的 AGPL 收益/代价不划算；Cobalt 不是本地组件；其余 GPL 组件都没有明显优势。

**YunX（AGPL-3.0）单独说：**

- 它是目前最贴近我们技术栈的国内参考：Kotlin + Compose + OkHttp + Room + MediaExtractor/MediaMuxer，连 B 站音视频合轨都不依赖 ffmpeg；
- 强项是网盘 + 抖音/小红书/快手/微博/AcFun/B站/Pixiv，**不覆盖 X、YouTube、Instagram**，解决不了海外主战场；
- 它是完整 App，不是可链接的库；复制/链接它的代码，Lumen 必须 **AGPL-3.0**；
- 网盘解析涉及账号 Cookie、转存和限速绕过，合规/风控风险比视频解析高，**不建议搬进 Lumen**；
- 值得学的是：Range 分片并发、断点续传、请求头/Referer 管理、图集网格、B 站合轨；这些我们可以按自己的架构重写。

所以，YunX 是“好参考”，不是“好组件”。除非你决定整包 AGPL-3.0，否则别直接拷它的代码。

**“参考”的边界（重要）：**

- **可以**：读它的 README、公开文档、功能演示，记下需求（比如“Range 分片、32 并发、断点续传、B 站音视频合轨”），然后自己写实现；
- **不可以**：复制/粘贴代码、逐行翻译、照搬类名/包结构/注释/资源文件/图标/文案/独特 UI 布局——这些是“表达”，会触发 AGPL；
- **调用它的公开 API/服务**：一般不算链接代码，但要遵守对方的服务条款；
- **最稳的做法**：clean-room——需求规格和实现分开，仓库里不引入它的源码，发布前做一次相似性检查；
- **结论**：独立实现，Lumen 可以保持 Apache-2.0；想省事直接拿它的代码，就整包 AGPL-3.0。两条路不要混着走。

> 以上是工程上的通常做法，不是法律意见；正式发版前建议让懂开源合规的人过一眼。

仓库地址（自查用）：

- Media Downloader Unleashed：`github.com/helloyanis/media-downloader-unleashed`
- FlowPick：`github.com/ezwebtools/flowpick`
- hls-downloader：`github.com/puemos/hls-downloader`
- OpenDownloader：`github.com/opendownloader-app/opendownloader`
- Cobalt：`github.com/imputnet/cobalt`
- Lux：`github.com/iawia002/lux`

### 5.9.9 解析器分层：嗅探、原生解析、实验后备

目标：不把“支持几十个平台”写死在一个巨大解析器里，而是分三层。每层职责清楚，坏了一层不影响另外两层。

**第一层：浏览器资源嗅探（基础能力，不做成“站点解析器”）**

- 网络层：GeckoView `WebRequest` / `WebResponse` 监听 `video/*`、`audio/*`、`m3u8`、`mpd`、`mp4`；
- DOM 层：扫 `<video>`、`<source>`、`<audio>`、`performance.getEntriesByType('resource')`；
- 播放器层：注入 JS 钩 `HTMLMediaElement.src`、`URL.createObjectURL`、`MediaSource.addSourceBuffer`，记录 blob/MSE；
- 统一输出 `MediaCandidate`：`url / mime / size / duration / quality / headers / source`；
- UI：地址栏或工具栏出现“可下载媒体 N”，点开就是候选列表，按清晰度、是否含音轨排序；
- 这一层对任何站点都生效，不写站点规则，属于浏览器基本功能，不再展开。

**第二层：原生站点解析器（按站点注册，文本和媒体统一接口）**

```kotlin
interface SiteParser {
    val id: String
    fun match(url: String): Boolean
    suspend fun parse(page: PageSnapshot): ParsedContent
}

data class ParsedContent(
    val title: String?,
    val author: String?,
    val publishedAt: String?,
    val markdown: String?,          // 文本类平台：推文、文章、帖子
    val media: List<MediaCandidate>, // 媒体类平台：视频/音频
    val images: List<ImageCandidate>,
    val sourceUrl: String,
    val site: String,
    val extra: Map<String, String>
)
```

- `PageSnapshot`：最终 URL、HTML、标题、Cookie、请求头、可选的 `evaluateJS` 结果；解析器可以走 HTML，也可以走平台公开接口；
- `ParserRegistry` 按优先级匹配，第一个命中就用；没命中落到通用解析（Readability + 嗅探）；
- 文本类平台输出 `markdown`：X、Threads、Bluesky、Mastodon、Reddit、知乎、微信公众号、微博、Medium、Substack；
- 媒体类平台输出 `media`：抖音、快手、小红书、B站、TikTok、YouTube、Instagram、Facebook、Vimeo、Twitch、SoundCloud；
- 文本类的 Markdown 也要带 front matter（标题、作者、日期、原链接、站点），图片按 5.12 的规则处理；
- 解析器只处理用户主动打开/粘贴的单条内容，不带账号密码，不做站内搜索和批量抓取。

**首批 16 个（第一版就要能打）：**

| 类别 | 平台 | 主路径 | 输出 |
| --- | --- | --- | --- |
| 国内 | 抖音 | 原生 | 视频 + 图文 |
| 国内 | 快手 | 原生 | 视频 + 部分图文 |
| 国内 | 小红书 | 原生 | 图文 + 部分视频 |
| 国内 | B站 | 原生 + yt-dlp | 视频 + 专栏 |
| 国内 | 微博 | 原生 | 视频 + 图文 + 长文 |
| 国内 | 知乎 | 原生 | 回答/文章 → Markdown |
| 国内 | 微信公众号 | 原生 | 文章 → Markdown |
| 海外 | X / Twitter | 原生 + 嗅探 | 推文/长文 → Markdown + 媒体 |
| 海外 | Reddit | 原生 + 嗅探 | 帖子 → Markdown + 媒体 |
| 海外 | YouTube | yt-dlp 尽力 | 视频元数据 + 媒体 |
| 海外 | Instagram | yt-dlp 尽力 | 图文/视频 |
| 海外 | TikTok | 原生 + yt-dlp | 视频 |
| 海外 | Facebook | 嗅探 + yt-dlp | 视频 |
| 海外 | Vimeo | 嗅探 | 视频 |
| 海外 | SoundCloud | yt-dlp | 音频 |
| 通用 | 任意网页 | Readability + 嗅探 | 正文 → Markdown + 媒体候选 |

**后续再扩 15 个左右，凑到 30+：**

今日头条、AcFun、豆瓣、Pixiv、Threads、Bluesky、Mastodon、Twitch、Substack、Medium、GitHub、Pinterest、Tumblr、Dailymotion、Telegram 网页版。

> 这张表是“目标覆盖”，不是“每个都保证 100% 成功”。平台改版、登录墙、反爬都会让某个解析器失效；界面必须如实提示“这个站点暂时解析失败”，不能假装成功。

**第三层：实验后备（仓库里有代码，但不编进 release）**

有些站点反爬重、协议怪，直接写进主 App 既增加体积又增加风险。做法是：

- 在仓库里放一个独立的 `parser-lab/` 模块（JVM CLI，不是 Android library），**App 不依赖它**；
- `settings.gradle.kts` 可以 include，但 `app` 的 `implementation` 里没有它，release 变体不会打进 APK；
- 单独的 GitHub Actions 工作流 `parser-lab.yml`：拿样本 URL/离线 HTML 跑解析，输出 `parser-report.json` 和样例 `.md`，作为 artifact 上传；
- 报告里看四件事：能不能拿到标题/作者/正文、媒体候选数量、耗时、失败原因；
- 只有某个实验解析器稳定了、许可证也干净，才把它重写进第二层，或者做成可选 XPI；
- **许可证隔离**：如果实验代码是 GPL/AGPL，不要放进 Apache-2.0 主仓库；放独立私有仓库 `lumen-parser-lab`，主仓库只留接口、样本和报告格式。否则“没编译进去”也仍然是代码分发，协议边界会糊。

这样既能“看解析效果”，又不会把不成熟的东西塞进用户手机。

### 5.10 PDF 与书架（P0）

#### 5.10.1 PDF 阅读：原生 PdfRenderer 为主

- 引擎：系统自带的 `android.graphics.pdf.PdfRenderer`（API 21+，零依赖、零体积），逐页渲染成 Bitmap；
- 能力（P0）：
  - 翻页、跳页、连续滚动、双指缩放、适应宽度、旋转；
  - 夜间模式（反色 + 降亮度）、阅读进度记忆；
  - 封面与缩略图直接用第一页渲染，书架加载快；
- 元数据与目录：**PdfBox-Android**（Apache-2.0）读标题、作者、Outline；
- 文本层（P1 再做）：接 **PDFium**（BSD-3）补文本选择、复制、全文搜索、链接跳转；
- 加密 PDF：`PdfRenderer` 不支持密码，遇到时明确提示"暂不支持加密 PDF"，P1 由 PDFium 补；
- 为什么不用 PDF.js：多 8MB 包、JS 解析大文件慢、内存高；PDF 本来就是原生渲染更合适。

#### 5.10.2 EPUB / MOBI / AZW3 / FB2 / CBZ：foliate-js

- 引擎：**foliate-js**（MIT，John Factotum，Foliate 桌面版同款），纯 JS、原生 ES module、无强制依赖，按需加载不整本读进内存；
- 覆盖格式：EPUB 2 / EPUB 3、MOBI / KF8（AZW3）、FB2、CBZ 漫画；PDF 不走它（见 5.10.1）；
- 跑法：
  - `reader.html` + foliate-js 打包进 `assets/reader/`；
  - App 内起本地 HTTP 服务（NanoHTTPD，BSD-3，只监听 `127.0.0.1`），GeckoView 加载 `http://127.0.0.1:<port>/reader.html`；
  - `localhost` 属于安全上下文，ES module、Web Worker、Web Crypto（EPUB 字体去混淆要 SHA-1）都不会被卡；
  - 书籍文件同样由这个服务按字节范围提供，JS 侧直接 `fetch`，不用把整本书塞进内存；
- 能力：分页 / 滚动、目录、CFI 精确定位、阅读进度、书签、高亮批注（`overlayer.js`）、全文搜索（`search.js`）、脚注弹层、TTS（`tts.js`）、固定版式（`fixed-layout.js`）；
- 桥接：Kotlin 侧暴露 `bookshelf` 接口（书目、进度、书签读写 Room），JS 通过 JS Bridge 或本地 HTTP 的 JSON 接口调用；
- 主题与排版：纸白 / 米黄 / 深灰 / 纯黑，字号、行距、边距、字体、两端对齐，全部走 JS 侧的 CSS 变量；
- 风险与对策：
  - **API 未稳定**（作者明说会变）→ 以 git submodule 固定 commit 引入，升级前先跑回归；
  - **GeckoView 兼容性未知** → M8 第一件事做 4 项 POC：打开一本 EPUB、目录跳转、翻页、进度保存；
  - **大书性能** → 真机测 50MB 以上 EPUB 与 1000+ 页漫画，不行就限制单本大小并提示；
- 备选：**Readium Kotlin Toolkit**（BSD-3），只在 foliate-js 实测不过关时启用。

#### 5.10.3 书架

- 网格 / 列表两种视图，显示封面、标题、作者、进度；
- 导入：
  - 文件选择器多选 PDF / EPUB / MOBI / AZW3 / FB2 / CBZ；
  - 其他 App "分享 → 用 Lumen 打开"；
  - 扫描 `Download/Lumen` 自动发现；
- 存储：复制到 `files/books/<uuid>/`，原文件不动；数据库用 Room 记录元数据、进度、书签；
- 分组：全部 / 在读 / 已读完 / 自建合集；
- 排序：最近阅读、标题、作者、导入时间；
- 封面：EPUB 从 OPF 取，PDF 用第一页渲染；
- 删除：只删 App 内的副本，并询问"是否同时删除下载目录里的原文件"；
- 统计（可选）：本月读完几本、累计阅读时长。

#### 5.10.4 和浏览器打通

- 网页里的 PDF 链接点开，直接进原生 PDF 查看器读，不跳出浏览器；
- 下载完成的 PDF / EPUB 可自动进书架（设置里可关）；
- 长按链接 → "存到书架"；
- 书架里的书支持"用系统其他应用打开"。

### 5.11 国际化与海外用户（P0）

这 App 不是只给中国人用的，第一版就把国际化当基础设施做，而不是以后补。

#### 5.11.1 语言

- 默认跟随系统语言，可在设置里单独切；
- 首批：简体中文、繁體中文、English、日本語、한국어、Español、Português (BR)、Français、Deutsch、Русский、العربية（RTL）；
- 所有界面文案进 `values-*/strings.xml`，代码里禁止硬编码中文；
- 英文不是机翻，作为第二母语文案来写；
- 日期、数字、文件大小、复数形式按 Locale 走；
- Android 13+ 支持系统级"应用语言"设置。

#### 5.11.2 搜索引擎与起始页

- 中国大陆默认 Bing，海外默认 Google；
- 可切换 DuckDuckGo、Startpage、Brave Search、Ecosia；
- 起始页不预置任何新闻/政治内容源，只显示用户自己的书签、常访问和隐私报告；
- 搜索建议按地区走，不把国内热词推给海外用户。

#### 5.11.3 海外站点

- X / Twitter：原生解析 + 嗅探，单条公开帖；正文可导出 Markdown；
- YouTube：yt-dlp 尽力，失败明确提示；
- Instagram / Facebook：yt-dlp + 嗅探，需要登录的用用户自己的 Cookie；
- Reddit / Vimeo / Twitch 点播：嗅探优先；Reddit 帖子可导出 Markdown；
- TikTok：原生 + yt-dlp；
- 所有站点只处理用户主动粘贴或正在播放的单条内容，不做批量抓取。

#### 5.11.4 隐私与合规

- 无账号、无云同步、无广告 SDK、不收集设备标识；
- 隐私政策中英双语，首次启动可看；
- 不申请与功能无关的权限；
- 海外分发遵守当地法律；用户下载内容的版权责任由用户承担。

#### 5.11.5 分发

- **GitHub Releases**：全球主渠道，APK 直接下载；
- **Google Play**：视频下载类应用政策风险高，可能被拒，先不作为首发渠道；
- **F-Droid**：代码 Apache-2.0、可复现构建，符合 FOSS 要求；但"视频下载"可能被标 anti-feature，需单独沟通；
- **官网/APKPure**：作为备用下载入口。

### 5.12 网页抓取与 Markdown / PDF / DOCX 导出（P0）

先说结论：这个功能值得做，但不能做成“网页另存为”。另存为会把导航、广告、脚本、CSS 全带进来，得到的是一坨没法读的 HTML。我们做的是**正文/帖子抓取 + 结构化导出**：文字、标题、列表、代码块、表格尽量保住；图片可选下载到本地；音频、视频只留链接、封面和时长，不把二进制塞进 `.md`。同一份抓取结果可以导出 **Markdown、PDF、DOCX** 三种格式。

#### 5.12.1 入口

- 工具栏“抓取”按钮；
- 主菜单“保存为 Markdown / PDF / DOCX”；
- 系统分享面板“用 Lumen 抓取”（从别的 App 分享链接过来）；
- 阅读器右上角“导出”；
- 长按链接 → “抓取并保存”（后台开一个隐藏标签，抓完即关）。

#### 5.12.2 三种模式

| 模式 | 用途 | 说明 |
| --- | --- | --- |
| **正文（默认）** | 新闻、博客、公众号、知乎、Medium | Readability 抽正文，去掉导航/广告/推荐位 |
| **整页** | 文档站、论坛、教程 | 保留整个 `<body>` 的结构，可能带侧栏，保存前可预览删减 |
| **选区（P1）** | 只要某一段 | 选中后抓取选中 HTML，适合做摘录 |

**保存格式：**

| 格式 | 适合 | 说明 |
| --- | --- | --- |
| **Markdown** | 笔记、Obsidian、Git 仓库 | 轻，文本为主；图片可远程或本地 |
| **PDF** | 打印、归档、发给别人 | 阅读版排版，A4/Letter，图片嵌入，带来源页脚 |
| **DOCX** | Word/WPS 继续编辑 | 标题、正文、列表、表格、图片可编辑；复杂 CSS 不保证还原 |

保存前给一个预览：标题、字数、图片数量、预计大小，以及三个开关：

- 图片：保留远程链接 / 下载到本地 / 不保存图片；
- 是否包含评论区（P1，默认关）；
- 是否去掉 `utm_*`、`fbclid` 这类跟踪参数（默认开）。

#### 5.12.3 抓取流水线

1. **等页面稳定**：`load` 之后再等 500ms；可选自动滚 3–5 屏触发懒加载，滚动高度连续两次不变就停，最多 10 秒；
2. **克隆 DOM**：在副本上操作，不动原页面；删 `script`、`style`、`noscript`、广告位、固定导航；
3. **懒加载图片归一化**：`data-src`、`data-original`、`data-lazy-src` 提上来；`srcset` 取最大的一张；`<picture>` 取 `<img>` 兜底；
4. **抽元数据**：`og:title`、`og:description`、`article:author`、`article:published_time`、`canonical`、`lang`，没有就用 `title` / `h1` / `meta[name=author]`；
5. **抽正文**：Readability.js 跑一遍；结果太短（少于 200 字）或为空，退回 `<article>` → `<main>` → `<body>`；
6. **HTML → Markdown**：Turndown.js + GFM 插件；自定义规则处理 `figure`、`figcaption`、代码块语言、表格、数学公式、绝对链接；
7. **生成 front matter**：标题、原链接、作者、发布时间、抓取时间、语言、站点；
8. **落盘/导出**：写本地文件，或走系统文件选择器导出。

动态页面抓不到的部分，不硬编：在 Markdown 末尾加一行“> 注：此页面含动态加载内容，抓取结果可能不完整”。

#### 5.12.4 图片、音频、视频怎么处理（重点）

| 类型 | 默认 | 可选 | 说明 |
| --- | --- | --- | --- |
| **图片** | 保留远程 URL：`![alt](https://...)` | 下载到 `_files/` 并改相对路径 | 最稳；不怕图床防盗链，但离线看不了 |
| **懒加载图** | 取 `data-src` / `srcset` 最大图 | — | 不取的话经常抓到 1×1 占位图 |
| **data URI 图** | 小于 2MB 解码成文件 | 大于 2MB 跳过并保留原样 | 避免 Markdown 里塞巨长 base64 |
| **背景图 / CSS 图** | 不抓 | — | 九成是装饰，抓了只会让目录爆炸 |
| **Canvas / 图表** | 截图成 PNG 放 `_files/` | 不抓 | 不截图就无法保真，只能当图片存 |
| **音频** | 只写链接 + 标题 + 时长 | 用下载器下载到 `Download/Lumen/音频` | Markdown 里不嵌二进制，播放器打开链接即可 |
| **视频** | 只写链接 + 封面 + 时长 | 用 5.9 的视频下载 | 不在 Markdown 里嵌视频，避免文件巨大 |
| **iframe / 嵌入** | 转成“标题 + 链接” | — | 不执行第三方嵌入，安全 |
| **附件** | 只写链接 | 用下载器下载 | 同上 |

图片本地化的细节：

- 目录 `<标题>_files/`，按 `01.jpg`、`02.png` 顺序命名，URL 哈希去重；
- 并发 4 路，单张超过 10MB 跳过，失败保留远程链接并在文末列“未下载图片”；
- 默认保留原格式（webp 就 webp），不强行转 jpg，避免二次损失；
- 相对链接、协议相对链接（`//cdn...`）统一补成绝对 URL 再下载；
- SVG 当文件存，不内联。

#### 5.12.5 输出格式

有本地图片时：

```
Download/Lumen/网页/<标题>/
├── <标题>.md
└── <标题>_files/
    ├── 01.jpg
    └── 02.png
```

没有本地图片时，直接单文件：`Download/Lumen/网页/<标题>.md`。

同一份抓取结果还可以在同目录生成：

- `Download/Lumen/网页/<标题>/<标题>.pdf`
- `Download/Lumen/网页/<标题>/<标题>.docx`

PDF / DOCX 默认嵌入图片，共用 `_files/` 里的图；导出时也可以选“只导出文字，不嵌图”。

Front matter 示例：

```yaml
---
title: "示例标题"
source: "https://example.com/article"
author: "作者名"
published: "2026-12-06"
captured: "2026-12-06T14:30:00+08:00"
lang: "zh-CN"
site: "example.com"
---
```

文件名规则：去掉 `/ \ : * ? " < > |`，压掉连续空格，最长 80 字符，空了就用时间戳。导出走 SAF：单文件用 `ACTION_CREATE_DOCUMENT`（`text/markdown`），带图片目录时用 `ACTION_OPEN_DOCUMENT_TREE`；分享用 `FileProvider` + `ACTION_SEND`。

#### 5.12.6 PDF 导出

目标：给一份能打印、能归档、文字可搜索的“阅读版 PDF”，不追求网页像素级还原。

- **首选**：GeckoView 自带的打印/PDF 能力；如果 161 的 API 不支持分页、页眉页脚、目录，就走下面的 PdfBox 阅读版；
- **兜底**：**PdfBox-Android**（Apache-2.0，已在依赖里）生成 PDF；
- 排版：
  - A4 默认，可选 Letter；页边距 18mm；
  - 页眉：文章标题；页脚：来源 URL + 页码；
  - 标题层级、正文、引用、列表、代码块、表格按块级元素排；
  - 图片按最大宽度缩放，超过一页就分页；失败的图片留占位和原链接；
  - 代码块用等宽字体 + 浅灰底，长行软换行；
  - 表格先按列宽比例排，太宽就缩小字号或拆页；
- 字体：内置 **Noto Sans CJK** 子集（OFL-1.1）+ Noto Sans Latin，粗体/等宽各一份；不依赖系统字体，避免中文变方块；
- 性能：边解析边写页，图片用完回收；默认上限 200 页，超过提示“建议先保存 Markdown”；
- 输出：`<标题>.pdf`，`application/pdf`，可直接分享/打印。

#### 5.12.7 DOCX 导出

目标：给一份能在 Word / WPS 里继续改的文档，不是把 HTML 硬塞进 Word。

- **不引 POI / docx4j**：这两个在 Android 上重、依赖多，POI 还容易碰 `java.awt`；我们自研一个轻量 OOXML 生成器；
- DOCX 本质是 ZIP + XML，自己写这几个文件：
  - `[Content_Types].xml`
  - `_rels/.rels`
  - `word/document.xml`
  - `word/_rels/document.xml.rels`
  - `word/styles.xml`
  - `docProps/core.xml`、`docProps/app.xml`
  - `word/media/*`（图片）
- 支持：标题样式（Heading 1–3，Word 导航窗格能识别）、正文、粗体/斜体、链接、无序/有序列表、简单表格、图片、代码块（等宽 + 浅灰底）、页脚来源 URL 和页码；
- 复杂 CSS、绝对定位、动画、Canvas 不还原；Canvas 仍按 5.12.4 截图成 PNG 再嵌入；
- 图片：webp 先转 PNG（老版 Word 对 webp 支持不稳），单张超过 20MB 跳过并留链接；
- 字体：正文用等线/Calibri，中文回退 Noto Sans CJK；不嵌入字体文件，靠系统字体映射；
- 兼容性：CI 里用 LibreOffice headless 把生成的 DOCX 转一次 PDF，转失败就说明文件结构有问题；
- 输出：`<标题>.docx`，MIME `application/vnd.openxmlformats-officedocument.wordprocessingml.document`。

#### 5.12.8 平台特化

- **X / Twitter**：单条公开帖，抓正文、作者、@handle、时间、图片、视频封面；引用帖一起抓；同一作者的连续 thread 可选“抓整串”；输出成“作者 + 正文 + 图片 + 视频链接”的 Markdown。
- **微信公众号**：正文在 `#js_content`，图片多在 `data-src`；保留小标题、引用、代码块，评论区默认不抓。
- **知乎**：回答/文章正文，公式保留 LaTeX；折叠内容只抓当前可见部分，不模拟点击绕过。
- **Reddit**：帖子正文 + 可选前几条高赞评论；表格、代码块、spoiler 按 GFM 处理。
- **Medium / Substack**：只抓可见正文；付费墙后的内容抓不到就明确写“付费墙内容未包含”，不伪造。
- **文档站**：默认整页模式，代码块、表格、侧栏目录尽量保留。

#### 5.12.9 技术实现

- 抓取逻辑放在内置的 **Capture WebExtension** 里，content script 打包 **Readability.js**（Apache-2.0）+ **Turndown.js**（MIT）+ **turndown-plugin-gfm**（MIT）；
- content script 通过 GeckoView 的扩展消息通道把 Markdown/HTML 回传给 Kotlin；小页面失败时退回 `evaluateJS`；
- 图片下载、文件写入、SAF 导出、抓取历史都在原生层，用 OkHttp + Room；
- 抓取结果先归一成 `CapturedDocument` 块模型（标题/段落/列表/代码/表格/图片/引用），再分别交给 `MarkdownWriter`、`PdfExporter`、`DocxExporter`，三种格式不各写一套抓取逻辑；
- `PdfExporter` 用 PdfBox-Android；`DocxExporter` 用自研 ZIP + OOXML，不引 POI/docx4j；
- 渲染用现有的 marked.js；不需要再引一套 Markdown 引擎；
- 整套前端资源压缩后预计 100–200KB，PDF/DOCX 生成器代码预计 300–500KB，对包体影响很小；
- 全部本地处理，不上传网页内容，不走服务器。

#### 5.12.10 合规边界

- 只抓用户主动打开或分享进来的单个页面，不做站内批量抓取、不做整站镜像；
- 不绕过登录、付费墙、验证码、DRM；
- 抓取结果默认只存本地，供个人阅读/归档；界面提示“版权归原作者，请勿擅自转载”；
- 不内置任何内容源，不提供“抓取某个博主全部文章”的入口。

---

## 5.13 密码管理器（本地保险箱 + 系统自动填充）

### 5.13.1 定位与红线

浏览器每天要登录几十个站，密码散在备忘录、纸片、浏览器自带密码里。内置一个轻量、纯本地的保险箱，负责"记住、填上、生成、体检"四件事。

- 不上传、不联网校验密码（可选泄露比对默认关闭，且只发哈希前缀）；
- 不接任何第三方密码服务账号，不做云同步；
- 不做"替用户静默提交登录"这类越界动作。

### 5.13.2 五块能力

| 能力 | 内容 |
| --- | --- |
| 保险箱 | 条目增删改查、按站点分组、搜索、密码历史、自定义字段 |
| 填充 | 系统 `AutofillService` 覆盖本站与其它 App；网页表单两条路（系统结构 / 点击兜底） |
| 生成器 | 长度 8–64、字符集开关、排除易混字符、易读模式 |
| 体检 | 重复密码、弱密码、久未更换、无域名条目；可选离线泄露比对 |
| 导入导出 | Bitwarden / 1Password / Chrome / Edge CSV 导入；明文 CSV 与加密 JSON 导出 |

### 5.13.3 数据模型

```kotlin
data class Credential(
    val id: String,
    val domain: String?,        // 明文，用于按站点匹配与展示
    val domainKey: String,      // HMAC-SHA256(domain)，建索引、避免明文域名入索引
    val username: String,       // 明文，便于列表展示
    val passwordCipher: ByteArray,
    val passwordNonce: ByteArray,
    val notesCipher: ByteArray?,
    val tags: List<String>,
    val createdAt: Long,
    val updatedAt: Long,
    val lastUsedAt: Long?,
    val passwordHistory: List<EncryptedBlob>,  // 最近 5 条
    val customFields: List<EncryptedField>,
    val breachFlag: Boolean
)

data class VaultMeta(
    val kdfSalt: ByteArray,
    val verifierHash: ByteArray,   // Argon2id(主密码) 校验值，主密码本身不落盘
    val autoLockMillis: Long,
    val biometricEnabled: Boolean
)
```

### 5.13.4 加密与解锁

- 主密钥 32 字节随机生成，存 Android Keystore（优先 StrongBox，不支持退 TEE），`setUserAuthenticationRequired` 按开关设置；
- 用户主密码不存储，只存 `Argon2id(盐, 主密码)` 的校验值，用于二次验证与导出授权；
- 字段级 **AES-256-GCM**，每条记录独立 nonce；域名、用户明文，密码 / 备注 / 自定义字段 / 旧密码全加密；
- Room 存密文与索引，不引 SQLCipher（省 1.5–2MB 原生库，也少一层 16KB 页对齐风险）；
- 自动锁定：切后台可选立即 / 1 / 5 / 30 分钟；解锁优先指纹或人脸，连续失败 5 次强制主密码；
- 保险箱页面置 `FLAG_SECURE`，禁止截屏与最近任务缩略图；
- 复制密码后 30 秒自动清空剪贴板并提示；日志与崩溃信息绝不打印条目内容。

### 5.13.5 填充链路

1. 注册独立 `AutofillService`，`onFillRequest` 按 `webDomain` / `packageName` 查保险箱，返回 `Dataset`；解锁动作走 `authentication` 的 PendingIntent；
2. GeckoView 内先验证系统 Autofill 能否识别表单虚拟结构。能识别则零额外代码；识别不到时，仅在用户点"填充"的瞬间用 `evaluateJS` 注入一次性脚本，不常驻、不监听按键；
3. 提交后检测用户名/密码字段变化，弹"是否保存"，绝不静默入库；
4. 通行密钥（Passkey）P1 再看，需 GeckoView 暴露 WebAuthn 桥，当前不做承诺。

### 5.13.6 生成器与体检

- 生成器：长度 8–64，大小写/数字/符号可关，排除易混字符 `0O1lI`，易读模式生成可念的单词组合；
- 体检：重复密码、长度不足、超一年未改、无域名条目；结果只统计条数，不弹"必须修改"的强制引导；
- 可选泄露比对（默认关闭）：只把 SHA-1 前 5 位发出去做 k-匿名查询，命中仅标记"曾出现在泄露库"，绝不上传密码。

### 5.13.7 导入导出

- 导入：Bitwarden / 1Password / Chrome / Edge 的 CSV，字段自动映射，同名同域条目给出合并或跳过选择；
- 导出：明文 CSV（二次确认 + 风险提示）与加密 JSON（AES-GCM + 用户口令）两种，换机主推后者；
- 不做云同步、不做局域网同步、不接第三方网盘。

### 5.13.8 与扩展的关系

已有 Bitwarden 等扩展的用户可以直接装扩展，内置保险箱不抢这块，也不预装任何第三方密码扩展。两者不互斥：扩展管它自己的，系统 Autofill 选择器里优先展示内置条目。

### 5.13.9 验收标准

1. 存 50 条含中文、符号、超长密码，杀进程重进后全部可解；
2. 网页登录表单能被系统 Autofill 识别并填入（识别不到则兜底路径可用）；
3. 其它 App 的登录框也能调起内置保险箱；
4. 复制密码 30 秒后剪贴板自动清空；
5. Bitwarden CSV 导入 200 条不丢字段，加密 JSON 导出再导入内容一致；
6. 保险箱界面无法截屏。

### 5.13.10 包体与工期

- 不新增原生库；Argon2id 复用 Bouncy Castle 的纯 Java 实现；
- 预计新增代码 3500–5000 行，M11 排 6–8 天。

### 5.14 网页中文字体渲染优化（P0，必修）

**问题实锤**：同一必应搜索页，Lumen 与官方 Firefox for Android 渲染完全一致——字形忽中忽日（「门」「复」等字出日文字形或半宽）、同段落笔画粗细不均、小字号发虚发灰。这是 Gecko 的 CJK 字体回退老毛病（Mozilla bug 1660369 / fenix#13863，官方多年未修），不是 App 层 bug。

**修法（GeckoView 把字体偏好暴露为内核 prefs，可在 App 层修）**：

1. **锁定中文语言组**：`font.language.group = zh-CN`，强制 CJK 回退优先出简体字形，不再混入日文假名/汉字变体；
2. **指定系统中文字体**：`font.name-list.sans-serif.zh-CN / zh-TW / zh-HK` 指到设备系统字体（小米/华为/三星自带中文字体质量足够），英文继续走 Roboto 系；
3. **跟随系统字号**：`GeckoRuntimeSettings.automaticFontSizeAdjustment(true)`，系统字大网页字跟着大；
4. **最小字号兜底**：正文小于阈值（默认 12sp）自动放大，设置里可调；
5. **文字加粗开关（无障碍）**：偏好 `gfx.font_rendering.*` 或注入 userStyles 对正文 `-webkit-text-stroke` 加粗，给嫌细的用户一键加深；
6. **统一字体备选（P1，若设备字体仍乱）**：打包开源中文字体子集（思源黑体常用字子集，约 8–10MB），通过 userStyles `@font-face` 注入，全设备观感一致；full flavor 可选、lite 不带。

**验收**：同一必应搜索页、知乎、维基百科中文条目，字形全部为简体规范字形，无日文混入，笔画粗细均匀，跟随系统字号生效。

---

## 5.15 重定向控制（P0，用户可选限制）

**现状澄清**：重定向是网页的基础机制——HTTP 301/302/303/307/308、`<meta refresh>`、JS `location` 跳转都属于它。GeckoView 默认**全部自动跟随**，M0 骨架就是这个行为，没有也不该没有它（不跟重定向半个网页都打不开）。缺的不是"重定向功能"，是**用户对它的控制权**。

**技术可行性**：`NavigationDelegate.onLoadRequest` 的 `LoadRequest` 带 `isRedirect` 标记，每一跳都能放行或拒绝（返回 `AllowOrDeny`），跳转链条也能逐跳记录。跳数限制、跨站确认、追踪链接解包都在这一层做。

**设置项「重定向保护」**，三档模式：

| 模式 | 行为 |
| --- | --- |
| 智能（默认） | 正常跟随 HTTP 重定向；单次导航最多 5 跳，超限停止并报错；拦截劫持型行为（JS 短时间内反复跳转、`meta refresh` 自动跳到无关域名 → 停下并提示）；自动解包已知追踪跳转（google.com/url?q=、facebook l.php 等，直接进真实目标） |
| 严格 | 智能档全部行为 + **跨站重定向需用户确认**（http→https 同域升级除外）；`meta refresh` 一律提示；JS 自动跳转一律提示 |
| 关闭保护 | 传统浏览器行为，全部自动跟随 |

**高级细项**（折叠区，逐项开关）：

- 最大跳数（3 / 5 / 10，默认 5）
- 跨站重定向确认（跟随模式档位，默认随档）
- 追踪链接解包（默认开）
- `meta refresh` 处理：跟随 / 提示 / 禁止（默认提示）
- JS 自动跳转处理：跟随 / 提示 / 禁止（默认跟随，10 秒内 3 次以上跳转自动转提示）

**交互**：被拦截/需确认时，地址栏下方出一条提示条（"此页面试图将你带到 xxx.com"），给「前往 / 停留」两个按钮，Safari 的拦截提示同款样式。

**红线**：解包只处理公开的跳转参数（还原真实目标链接），不做"绕过访问限制"，不模拟登录跳转，不破解付费墙跳转链。

**验收**：
1. google.com/url?q=xxx 点击后直达 xxx，不再中转；
2. 模拟 6 跳链条在第 5 跳停止并报错；
3. 严格档下跨站跳转弹确认条；
4. 正常网站（含 http→https 升级、短链服务、登录跳转）不受影响。

---


## 5.16 用户脚本（油猴）：自动识别 + 一键收藏（P0）

你在用 Edge 时顺手提的："自动识别油猴脚本，保存到用户脚本里。"这是个完整功能块，写死如下。

### 5.16.1 一句话

浏览器认出"这是一个油猴脚本"时，不弹下载，弹**安装脚本**框；确认后存进"我的脚本"库，按脚本声明的规则在对应网页上自动跑起来。

### 5.16.2 什么时候算"油猴脚本"（识别规则）

命中任意一条就识别，按可信度排序：

| # | 信号 | 说明 |
| --- | --- | --- |
| 1 | URL 以 `.user.js` 结尾 | GreasyFork、OpenUserJS、GitHub raw 的标准约定，最强信号 |
| 2 | 内容里有 `==UserScript==` 元数据块 | 打开的是纯文本 JS 且头部有这个注释块，即使 URL 不是 .user.js（很多脚本走重命名链接） |
| 3 | 已知脚本站点 | greasyfork.org / openuserjs.org / sleazyfork.org 的脚本详情页，提取页面上的"安装"直链 |
| 4 | `Content-Type: application/javascript` + 元数据块 | 从下载响应头判定（对应 5.4.1 的 onDownloadStart，先过一遍脚本识别再走下载） |
| 5 | 用户手动 | 菜单"添加用户脚本"，粘贴代码或链接 |

**与 5.4.1 的衔接（重要）**：`.user.js` 的下载**不走下载弹窗**，走安装脚本弹窗。识别优先级高于下载：先判脚本，不是脚本才下载。

### 5.16.3 安装弹窗（元数据要摊开给人看）

脚本能改任何网页，装之前必须让人看清楚。弹窗内容：

```
┌──────────────────────────────┐
│ 🧩 安装用户脚本？             │
│                              │
│ 网页全屏助手                   │
│ v2.1.0   作者：xxx            │
│ 去掉各大视频站的黑边，全屏铺满。  │
│                              │
│ 将在这些网站上运行：            │
│   *://*.youtube.com/*         │
│   *://*.bilibili.com/*        │
│ 申请的权限：跨域请求、存储       │
│ 来源：greasyfork.org          │
│                              │
│ [查看源码]      [取消] [安装]  │
└──────────────────────────────┘
```

- 匹配规则（@match/@include）和权限（@grant）必须列出，不许折叠；
- "查看源码"点开全文可搜索，装之前能审；
- 冲突提示：已有同名脚本时显示"更新 v1.0 → v2.1"而不是装第二个。

### 5.16.4 存哪：Room 表 + 脚本库页

`user_scripts` 表：

| 字段 | 说明 |
| --- | --- |
| id / name / version / namespace / description / author | 来自元数据块 |
| matches / excludes / grants / requires | 规则与权限 |
| source_url / update_url / download_url | 来源与更新地址 |
| code | 脚本全文（Room 里存 TEXT） |
| enabled | 总开关 |
| installed_at / last_updated | 时间戳 |

**脚本库页**（设置 → 用户脚本）：每条一行（图标 + 名字 + 版本 + 匹配网站数 + 开关），长按删除、点进详情可看源码/权限/手动更新/导出。列表顶部"从文件导入 / 粘贴代码添加"。

### 5.16.5 怎么跑起来（注入与 GM 兼容层）

- **注入时机**：`document-start`，用 GeckoView 的 content script 注入能力（WebExtension content script / userScripts 通道），按 @match 匹配的页面自动注入，@run-at 可选 document-start / document-end；
- **GM 兼容层**：内置一个 shim，向脚本暴露 `GM_info / GM_getValue / GM_setValue / GM_deleteValue / GM_listValues / GM_addStyle / GM_addElement / GM_registerMenuCommand / GM_setClipboard / GM_xmlhttpRequest / GM_openInTab / GM_notification`，背后走消息桥接回宿主（存储进 Room 的 `script_storage` 表，键 = 脚本 id + key）；
- **`GM_xmlhttpRequest` 是高危**（绕开跨域限制），默认弹一次授权："脚本 X 想要跨域访问 y.com"，可选"本次/始终"；
- **存储隔离**：每个脚本一个命名空间，互相看不见；
- **API 分级落地**：0.8 先做 GM_info / GM_getValue / GM_setValue / GM_addStyle / GM_registerMenuCommand / GM_setClipboard；0.9 补 GM_xmlhttpRequest（带授权）、GM_notification、GM_openInTab、GM_addElement。

### 5.16.6 更新与安全

- `@updateURL` 定时检查（Wi-Fi 下，7 天一次），有新版时脚本库页显示小红点，**不自动装**；
- 脚本代码变更（更新）后重新过一遍安装弹窗的权限对比，新增 @grant 或扩大 @match 要标红提示；
- 无痕模式：脚本默认不跑，可按脚本单独打开"允许在无痕运行"；
- 单脚本崩溃不影响页面（注入失败只 console 报错 + 脚本库页该条标黄）；
- 与 5.5.2 干扰元素消除不冲突：脚本先跑，干扰消除的选择器在其后。

### 5.16.7 排期与验收

| 阶段 | 内容 | 版本 |
| --- | --- | --- |
| 一 | 识别规则 1/2/4/5 + 安装弹窗 + 脚本库 + 基础 GM API 注入 | 0.8 |
| 二 | GM_xmlhttpRequest 授权、更新检查、菜单命令面板、脚本库导入导出 | 0.9 |
| 三 | 规则 3（脚本站点识别）、脚本商店（精选脚本列表） | 1.0 后 |

验收：

1. 打开任意 greasyfork 脚本的 `.user.js` 直链 → 弹安装框（不是下载框），元数据齐全；
2. 安装后打开匹配网站 → 脚本生效；不匹配的网站不注入（console 里无痕迹）；
3. 脚本库里关掉开关 → 立即停跑，刷新页面验证；
4. 同名脚本再装 → 提示更新，不产生第二条；
5. `GM_xmlhttpRequest` 首次调用 → 弹授权，拒绝后脚本该项功能失效但页面不挂；
6. 无痕标签页打开匹配网站 → 脚本不跑（除非单独放行）。

## 5.17 Cookie 导出（P0）

你要的：导出浏览器 Cookie。写死如下。

### 5.17.1 导出什么格式

| 格式 | 用途 | 默认 |
| --- | --- | --- |
| **Netscape cookies.txt** | curl / Wget / yt-dlp / 油猴脚本 / 各种下载器通用，最保值 | ✅ 默认 |
| JSON（完整字段） | 自己解析、备份、迁移 | 可选 |
| 单站点 Cookie 字符串（`a=1; b=2`） | 直接贴进请求头调试 | 可选（只导当前站点） |

### 5.17.2 范围与入口

- 范围三选一：**全部 Cookie / 仅当前站点 / 指定域名前缀**（比如 `.baidu.com`）；
- 入口：站点菜单 → 网站设置 → 导出 Cookie；设置 → 隐私 → 导出 Cookie（批量）；
- 导出文件落 `/storage/emulated/0/Download/Lumen/cookies/`，命名 `cookies_域名_日期.txt`；
- 导完弹系统分享面板，可直接发给别的 App。

### 5.17.3 安全规矩（写死）

1. **Cookie 是账号凭证，导出前弹一次确认**，明说"这份文件包含你的登录状态，拿到它的人可以直接登录你的账号"；
2. 无痕模式的 Cookie **不混进**普通导出；无痕里单独导出时文件名带 `incognito` 标记；
3. 导出文件不进云、不上传，纯本地落盘；
4. 脚本存储（5.16 的 script_storage）不在导出范围。

### 5.17.4 实现

- 数据源：GeckoView 的 CookieStore（`GeckoRuntime.getCookieStore()`），`listAll()` 拉全量，字段 name/value/domain/path/expires/secure/httpOnly/sameSite；
- Netscape 格式：7 行表头 + 每行 `domain\tflag\tpath\tsecure\texpiry\tname\tvalue`（flag 统一 TRUE，secure 用 TRUE/FALSE）；
- expires 为会话级（session）的写 0；
- 导出走协程分页拉取，5000 条以上不卡 UI（进度弹窗参考 23.14）。

### 5.17.5 验收

1. 导出全部 Cookie → cookies.txt 能被 `curl --cookie` 直接用（拿一个登录态网站验证）；
2. 只导当前站点 → 文件里只有该域及其子域；
3. 无痕 Cookie 不出现在普通导出里；
4. 一万条导出过程 UI 不卡，有进度。

## 6. UI / UX

### 6.1 风格

- **三套布局**：Compact（默认，底部悬浮单行）/ Bottom（底部全宽）/ Top（顶部地址栏），设置里可切，三套共用液态玻璃与滚动收起行为。
- **液态玻璃**：底栏与地址栏半透明 + 实时背景模糊，边缘有高光和折射感；API 33+ 真模糊，低版本降级为半透明纯色，不做假玻璃。
- **iOS 观感**：18–24dp 大圆角、同心圆角（屏幕圆角与控件圆角平行）、克制的分隔线、线性图标、spring 动画。
- **动态工具栏**：向下滚动时工具栏缩小成一条细地址栏，向上滚动立刻弹回；由 GeckoView 的动态工具栏回调驱动，跟手不卡顿。
- **配色**：跟随系统深浅色，主色可选（默认 Safari 蓝），配置文件可各自配色。
- **动效**：标签页切换缩放+淡入；隐藏干扰元素时元素碎成粒子消散；页面转场用轻微视差。

### 6.2 结构

底部 5 个 Tab：

1. 浏览（默认）
2. 下载
3. 书架
4. 文件
5. 设置

页面菜单（地址栏左侧，对应 Safari 的"ᴀA"）：阅读器、隐藏干扰元素、显示隐藏项目、降低隐私保护、翻译、下载、管理扩展、打印、页面查找、请求桌面网站、隐藏工具栏。

"⋯"菜单（地址栏右侧）：新标签、书签、历史、分享、扩展、设置、查看网页源码、控制台。

### 6.3 适配

- 目标千元机流畅，不强制高刷；
- 模糊按 `isRuntimeShaderSupported()` 判断，不支持就关；
- 大文件下载全程 IO 协程，不阻塞 UI；
- 刘海屏/折叠屏用 `WindowInsets` 适配；
- 字体缩放 0.85x–1.3x 不破版；
- 深色模式下网页强制反色可选（默认跟随网站）。

---

## 7. 架构

```mermaid
graph TD
    A[MainActivity] --> B[Compose UI]
    B --> C[BrowserScreen]
    B --> D[DownloadScreen]
    B --> E[FilesScreen]
    B --> F[ExtensionsScreen]
    B --> G[SettingsScreen]
    B --> H2[VideoScreen]
    B --> I2[BooksScreen]

    C --> H[BrowserEngine]
    H --> I[GeckoRuntime]
    H --> J[TabManager]
    H --> K[SourceViewer]
    H --> L[ReaderMode]
    H --> M[UserscriptEngine]
    C --> C1[CaptureController]
    C1 --> C2[Readability + Turndown]
    C1 --> C3[ImageDownloader]
    C1 --> C4[MarkdownWriter]

    F --> N[ExtensionManager]
    N --> O[WebExtensionController]
    N --> P[AmoStoreClient]
    N --> Q[CrxConverter]

    D --> R[DownloadManager]
    R --> S[HttpDownloader]
    R --> T[TorrentDownloader]
    R --> U[MirrorResolver]

    E --> V[FileRepository]
    V --> W[MediaStore]

    H2 --> V1[VideoResolver]
    V1 --> V2[ParserRegistry]
    V2 --> V2a[国内/海外站点解析器]
    V1 --> V3[yt-dlp 引擎]
    V1 --> V4[MediaMuxer 合并]
    V1 --> V5[媒体嗅探器]

    I2 --> B1[BookshelfRepository]
    B1 --> B2[PdfReader]
    B1 --> B3[EpubReader]
    B2 --> B4[原生 PDF 查看器]
    B2 --> B5[PdfRenderer / PdfBox]
    B3 --> B6[Readium]

    B --> X[SettingsRepository]
    X --> Y[DataStore]
```

### 模块划分

```
app/
├── browser/        GeckoView 封装、标签页、导航、源码查看、阅读器、脚本注入
├── extensions/     扩展管理、AMO 商店、权限弹窗、XPI 导入
├── converter/      CRX 解析、manifest 映射、重打包、AMO 签名（实验）
├── download/       HTTP 分片、BT、FTP、镜像解析、任务调度
├── video/          站点解析器、yt-dlp 桥、格式选择、MediaMuxer 合并
├── parser/         SiteParser 接口、ParserRegistry、各站点解析器
├── capture/        网页抓取、Readability/Turndown 桥、图片本地化、Markdown 导出
├── books/          书架、导入、元数据、进度、书签、合集
├── pdf/            原生 PDF 查看器（PdfRenderer）、元数据与目录（PdfBox）
├── reader/         foliate-js 容器、本地 HTTP 服务、Markdown 阅读
├── files/          文件浏览、MediaStore
├── net/            DoH、IP 测速、镜像探测
├── settings/       搜索引擎、UA、主题、下载配置
└── ui/             Compose 页面与组件
```

### 关键流程：页面加载与扩展注入

```mermaid
sequenceDiagram
    participant U as 用户
    participant UI as Compose
    participant S as GeckoSession
    participant R as GeckoRuntime
    participant E as WebExtension

    U->>UI: 输入网址
    UI->>S: loadUri(url)
    S-->>UI: onLocationChange / onProgressChange
    S-->>UI: onTitleChange
    R->>E: 扩展 content script 自动注入
    S-->>UI: onPageStop(success)
    UI->>S: evaluateJS(Readability 探测)
    S-->>UI: 可读性结果 → 显示阅读器图标
```

### 关键流程：下载落盘

```mermaid
sequenceDiagram
    participant P as 页面
    participant G as GeckoSession
    participant D as DownloadManager
    participant F as 文件系统

    P->>G: 点击下载链接
    G-->>D: onExternalResponse(response)
    D->>D: 生成文件名 / 去重
    D->>F: 写入 Download/Lumen/xxx
    D-->>P: 通知进度
    D->>F: 完成后 MediaStore 扫描
    Note over F: 系统文件管理器与 App 文件页看到同一份文件
```

### 关键流程：视频/图文解析与下载

```mermaid
sequenceDiagram
    participant U as 用户
    participant V as VideoResolver
    participant P as 站点解析器
    participant Y as yt-dlp
    participant D as Downloader
    participant M as MediaMuxer

    U->>V: 粘贴分享文案 / 链接
    V->>V: 提取 URL、展开短链、匹配站点
    alt 国内高频站点
        V->>P: 解析
        P-->>V: MediaInfo（视频格式或图集）
    else 其他站点
        V->>Y: --dump-single-json
        Y-->>V: 格式列表
    end
    V-->>U: 选清晰度
    U->>D: 开始下载
    D->>D: 视频轨、音频轨分别下载
    D->>M: 合并 MP4
    M-->>D: 成片
    D->>D: 写 Download/Lumen + MediaStore
```

### 关键流程：打开 PDF / EPUB

```mermaid
sequenceDiagram
    participant U as 用户
    participant B as 书架
    participant S as 本地 HTTP 服务
    participant G as GeckoView
    participant R as Readium

    U->>B: 点一本书
    alt PDF
        B->>S: 映射 assets/pdfjs 与用户文件
        B->>G: 打开 http://127.0.0.1:port/viewer.html?file=...
        G-->>U: PdfRenderer 渲染、PdfBox 目录
    else EPUB
        B->>R: 打开出版物
        R-->>U: 分页/滚动、目录、主题、TTS
    end
```

---

## 8. 技术选型与包体

| 层 | 选型 | 理由 |
| --- | --- | --- |
| 语言 | Kotlin 2.5 | 官方推荐，协程 |
| UI | Jetpack Compose + Miuix 0.9.5 | 液态玻璃、悬浮组件 |
| 内核 | GeckoView 161（arm64-v8a） | 唯一可直接依赖、自带真扩展引擎的预编译内核 |
| 网络 | OkHttp 5.x | 连接池、拦截器、EventListener |
| 图片 | Coil | 图标/缩略图 |
| JSON | kotlinx.serialization | 类型安全 |
| 存储 | DataStore + Room | 设置、书签、书架元数据 |
| BT | jlibtorrent 1.2.x | Android 最成熟的 libtorrent 封装 |
| FTP | Apache Commons Net | 稳定 |
| Markdown 渲染 | marked.js（MIT） | 轻量，阅读器和网页共用 |
| 网页正文抽取 | Readability.js（Apache-2.0） | 浏览器同款正文算法，成熟 |
| HTML → Markdown | Turndown.js + GFM 插件（MIT） | 规则可定制，表格/代码块支持好 |
| 视频解析（国内站点） | 自研 Kotlin 解析器 | 抖音/快手/小红书/B站/微博，启动快、可支持图文 |
| 媒体嗅探 | GeckoView WebRequest + 注入 JS | 抓 `<video>`、MSE、m3u8/mpd，覆盖 X/Reddit/Vimeo 等 |
| HLS/DASH 转封装 | MediaExtractor/MediaMuxer + Media3 Transformer（Apache-2.0） | 不引 ffmpeg，也能把分片合成 mp4 |
| 视频解析（通用兜底） | yt-dlp（Unlicense）+ Chaquopy（MIT） | 覆盖上千站点；full 构建内置，lite 构建不带 |
| PDF 渲染 | 系统 `PdfRenderer`（P0）+ PDFium（P1） | 零体积、启动快；文本层与搜索 P1 补 |
| PDF 元数据/文本 | PdfBox-Android（Apache-2.0） | 封面、目录、搜索索引 |
| PDF 导出 | PdfBox-Android（Apache-2.0） | 阅读版排版，中文用内置 Noto 子集 |
| DOCX 导出 | 自研 OOXML（ZIP + XML） | 不引 POI/docx4j；标题、表格、图片可编辑 |
| PDF/DOCX 字体 | Noto Sans CJK 子集（OFL-1.1） | 避免中文变方块，不依赖系统字体 |
| EPUB | Readium Kotlin Toolkit（BSD-3） | EPUB2/3、目录、书签、高亮、TTS |
| 本地文件服务 | NanoHTTPD（BSD-3） | 把 assets 和用户文件喂给 GeckoView |
| 代码高亮 | highlight.js | 源码查看 |
| 最低版本 | API 26 | 覆盖绝大多数设备 |
| 目标版本 | API 36 | 新系统要求 |

### 体积预估

| 组成 | 大小 |
| --- | --- |
| GeckoView（arm64） | ~35 MB |
| jlibtorrent（arm64） | ~9 MB |
| Compose + Miuix | ~6 MB |
| OkHttp 等 | ~2 MB |
| 前端资源 | ~0.5 MB |
| CPython + yt-dlp（仅 full 构建） | ~12 MB |
| foliate-js（含 reader 页面） | ~1.5 MB |
| Readium + PdfBox | ~4 MB |
| 合计 full（未优化） | 约 72 MB |
| 合计 lite（未优化） | 约 60 MB |
| **full 压缩后** | **预计 55–62 MB** |
| **lite 压缩后** | **预计 45–50 MB** |

只打 arm64-v8a 单 ABI；需要老机型时用 ABI 拆分单独出 v7a 包，不做双 ABI 合包。`full` 带 yt-dlp/CPython，`lite` 只保留浏览器嗅探 + 原生解析器。

> 上面的压缩后体积是估算，最终以 CI 产物的实际大小为准；每次构建都会打印 APK 体积。

### 8.1 视频与阅读组件的取舍

| 方案 | 许可证 | 结论 |
| --- | --- | --- |
| youtubedl-android（yausername） | GPL-3.0 | **不用**：链接进来整个 App 就得 GPL，和 Apache-2.0 冲突 |
| yt-dlp 官方 PyInstaller 二进制 | GPLv3+（捆绑组件导致） | **不用** |
| yt-dlp 源码 / PyPI 包 + Chaquopy | Unlicense + MIT | **用**：纯 Python，许可干净 |
| python-for-android | MIT | 备选：要自己交叉编译 CPython，CI 复杂度高，暂不用 |
| NewPipe Extractor | GPL-3.0 | **不用** |
| Media Downloader Unleashed | MIT | **首选参考/可内置**：Firefox Android 上已验证 M3U8/MPD 嗅探 |
| FlowPick | MIT | **参考**：四层嗅探、MPD/直链更完整 |
| hls-downloader（puemos） | MIT | **参考**：HLS 轨道选择 + 本地合并 |
| Cobalt | AGPL-3.0 | **不用**：服务端 + 网络 copyleft |
| Lux（原 Annie） | MIT | 无 Python 备选，但依赖 ffmpeg，不是浏览器技术 |
| ffmpeg-kit / ffmpeg 预编译 | LGPL-3.0 或 GPL | **不用**：合并改用系统 MediaMuxer |
| Readium Kotlin Toolkit | BSD-3 | **用**：EPUB 主力 |
| foliate-js | MIT | **用**：EPUB / MOBI / AZW3 / FB2 / CBZ 主力 |
| PdfBox-Android | Apache-2.0 | **用**：元数据和文本 |
| MuPDF | AGPL-3.0 | **不用** |

Chaquopy 从 12.0.1 起是 MIT 开源，Gradle 插件和运行时都能直接商用/开源分发；CPython 本身是 PSF-2.0。这三层加起来仍然兼容 Apache-2.0。

---

## 9. 工程与构建（GitHub Actions）

### 9.1 为什么不在本地编译

这台机器是 2 核 4G，AGP + Kotlin + Compose 的编译守护进程一开就 OOM，编译一次十几分钟还可能中途被杀。GitHub Actions 的 `ubuntu-latest` 是 4 核 16G，编译 60MB 级别的项目几分钟搞定，而且缓存、日志、产物都现成。

### 9.2 仓库结构

```
lumen-browser/
├── app/
│   ├── src/main/java/com/lumen/browser/
│   │   ├── browser/  extensions/  converter/  download/
│   │   ├── video/    books/       pdf/        reader/
│   │   ├── capture/  parser/                  # 网页抓取、站点解析器
│   │   └── files/    net/         settings/   ui/
│   ├── src/main/python/
│   │   └── ytdlp_bridge.py        # Chaquopy 调用 yt-dlp 的薄桥
│   ├── src/main/assets/
│   │   ├── web/marked.min.js
│   │   ├── web/highlight.min.js
│   │   ├── web/readability.js
│   │   ├── web/turndown.js
│   │   ├── web/turndown-gfm.js
│   │   ├── fonts/NotoSansCJK-Regular.ttf
│   │   ├── fonts/NotoSansCJK-Bold.ttf
│   │   ├── extensions/           # 预装 XPI（如 Media Downloader Unleashed，MIT）
│   │   ├── reader/               # foliate-js + reader.html（固定 commit）
│   │   └── licenses/*.txt
│   └── src/main/res/
├── parser-lab/               # 独立 JVM CLI，App 不依赖，不编进 release
│   ├── src/main/kotlin/      # 实验解析器与样本跑批
│   └── build.gradle.kts
├── tools/
│   ├── crx2xpi.py          # 转换器 CLI（阶段一）
│   └── fetch_assets.sh     # 拉取并校验 foliate-js 等前端资源
├── .github/workflows/build.yml
├── .github/workflows/parser-lab.yml
├── build.gradle.kts
├── settings.gradle.kts
├── LICENSE
├── NOTICE
└── README.md
```

`parser-lab/` 只放自己写的、或许可证干净的实验代码；GPL/AGPL 的实验代码放独立私有仓库 `lumen-parser-lab`，避免主仓库协议边界混乱。

### 9.3 CI 工作流（草案，只出 release）

```yaml
name: Build Release APK

on:
  push:
    branches: [ main ]
    tags: [ 'v*' ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '17' }
      - uses: actions/setup-python@v5
        with: { python-version: '3.12' }
      - uses: android-actions/setup-android@v3
      - run: sdkmanager --install "platforms;android-36" "build-tools;36.0.0"
      - uses: gradle/actions/setup-gradle@v4
        with: { gradle-version: '9.9.3' }
      - run: gradle :app:assembleFullRelease :app:assembleLiteRelease --no-daemon --stacktrace
      - uses: actions/upload-artifact@v4
        with:
          name: lumen-apks
          path: app/build/outputs/apk/*/release/*.apk
```

**不再构建 debug**：本地和 CI 都只跑 `assembleRelease`。debug 包体积大、装完还要再卸，对测试没有额外价值。

`parser-lab.yml` 是独立工作流：只跑 `:parser-lab:run` 或样本测试，上传 `parser-report.json` 和样例 `.md`，**不产出 APK、不进 build.yml**。这样实验解析器怎么折腾都影响不到正式包。

### 9.4 签名托管

签名已经在本机生成，参数如下：

| 项 | 值 |
| --- | --- |
| keystore | `keystore-lumen/lumen-release.jks`（2.7 KB） |
| 别名 | `lumen` |
| 算法 | RSA 2048 / SHA256withRSA |
| 有效期 | 100 年（到 2126-11-12） |
| SHA256 指纹 | `10:0D:2F:6F:01:2F:CC:B0:99:1B:4E:AA:4F:52:B6:36:15:54:AA:24:01:ED:4F:EB:D8:EE:C7:44:CC:8C:BA:2B` |
| 签名方案 | **v1 + v2 + v3 全开**，v4 关闭 |

三种方案同时签，是为了覆盖面：

- **v1（JAR）**：Android 6 及以下只认它；部分老安装器、第三方商店、校验工具也只读 v1。
- **v2（APK Signature Scheme v2）**：Android 7+ 的主力方案，整包摘要，防篡改、验证快。
- **v3**：Android 9+，支持密钥轮换，为以后换钥匙留后路。
- **v4**：只用于 adb 增量安装，需要额外的 `.apk.idsig`，普通下载安装用不上，关掉。

Gradle 里已经显式写死：

```kotlin
enableV1Signing = true
enableV2Signing = true
enableV3Signing = true
enableV4Signing = false
```

CI 构建完会跑 `apksigner verify --verbose`，三项必须都是 `true`，否则直接失败，不产出半成品。

完整的签名使用说明（文件清单、密码、Secrets 配置、本地签名命令、校验、常见报错、恢复流程）单独写在 **`Lumen-签名手册.md`**，和 keystore 一起备份在网盘同一目录。

备份位置：**光鸭网盘 → Lumen签名备份 → Lumen-Release-Keystore-20261206**，共 6 个文件（jks / crt / der / truststore / 校验值 / 说明）。

使用方式：

1. **优先走 GitHub Secrets**（推荐，CI 全自动签名）：
   - `KEYSTORE_BASE64`：`base64 -w0 lumen-release.jks` 的结果
   - `KEYSTORE_PASSWORD` / `KEY_ALIAS` / `KEY_PASSWORD`
   - 配好后 workflow 里解码成临时文件，Gradle 通过环境变量读取，keystore 本身不进仓库。
2. **Secrets 没配时**：CI 出未签名 release 包，下载后用本机 `apksigner` 补签（只签一个 60MB 的包，2 核 4G 也很快，不需要 Gradle）。
3. keystore 丢失 = 无法覆盖升级，所以**网盘备份 + 本地备份**双份，密码单独记。

签名配置按环境变量读取，仓库里不出现任何密钥：

```kotlin
val keystorePath = System.getenv("KEYSTORE_PATH").orEmpty()
signingConfigs {
    if (keystorePath.isNotEmpty()) {
        create("release") {
            storeFile = file(keystorePath)
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }
}
```

### 9.5 迭代闭环

1. 我改代码 → push 到 `main`；
2. Actions 自动编译；
3. 产物在 Actions 的 Artifacts 里（`lumen-apks`，含 full / lite）；
4. 你下载安装测试；
5. 问题开 issue 或直接说，我改完再推；
6. 稳定一版打个 tag，出 Release。

> 这样"我写代码 → 云端编译 → 你装包"的闭环不需要本地环境，也不受这台机器性能限制。

### 9.6 版本参数

- AGP 9.5.3 / Gradle 9.9.3 / Kotlin 2.5.0 / Compose 1.13.0
- `minSdk 26` / `targetSdk 36` / `compileSdk 36`
- ABI：`arm64-v8a`
- applicationId：`com.lumen.browser`

### 9.7 编译优化：R8 + SO 压缩

release 构建默认开启，不做"关掉混淆图省事"的傻事。

**R8 混淆 + 资源裁剪**

```kotlin
release {
    isMinifyEnabled = true
    isShrinkResources = true
    proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
    )
}
```

- 业务代码（UI、下载器、扩展管理、转换器）全部参与混淆，类名、方法名、字段名缩短；
- 无用代码、无用资源、无用 Compose 资源一并裁掉；
- GeckoView 整包 `-keep`：它大量通过 JNI 和反射找类，混淆收益小、风险大，稳定性优先；
- GeckoSession 的各路 Delegate 接口额外保留，防止 native 回调找不到方法；
- OkHttp / Okio / 协程加 `-dontwarn` 和必要的 keep，避免 R8 误报；
- release 包删掉 `Log.v` / `Log.d`，少泄露、少体积；
- 保留 `SourceFile`、`LineNumberTable`，崩溃栈还能看。

**SO 压缩**

```kotlin
packaging {
    jniLibs {
        useLegacyPackaging = true
    }
}
```

- GeckoView 的 `libxul.so`、jlibtorrent 的 `libtorrent.so` 等以压缩形式进 APK；
- 安装时由系统解压到应用私有目录（`android:extractNativeLibs="true"`）；
- 好处：APK 下载体积明显变小，GeckoView 这类大库压缩率通常 40%–55%；
- 代价：安装后磁盘占用略增，首次启动多一次解压，之后不影响运行；
- 对低端机友好的是"下载小"，不是"安装后小"，这个取舍符合手机浏览器的分发场景。

**实测口径**

CI 每次构建会把最终 APK 体积打印出来，并在 artifact 里保留 `signature-report.txt`。文档里的 70MB 是未压缩估算，开了 R8 + SO 压缩后预计落在 55–62MB，以实际产物为准。

### 9.8 Python 运行时与前端资源的构建

**Chaquopy / yt-dlp**

- `buildPython` 固定 Python 3.12（ubuntu-latest 自带，CI 里用 `actions/setup-python` 显式装同版本）；
- Chaquopy 17.x，`abiFilters` 只留 `arm64-v8a`；
- `python { pip { install("yt-dlp==2026.11.18") } }` 固定版本，构建可复现；App 内"更新解析器"再从 GitHub 拉新 wheel 到私有目录；
- yt-dlp 是纯 Python 包，不带 native 依赖，不需要 NDK 交叉编译；
- 构建时间预计多 1–2 分钟，主要在打包 Python 标准库。

**foliate-js / 字体**

- foliate-js 以 git submodule 固定 commit 引入，构建时把需要的模块和 `reader.html` 拷进 `assets/reader/`；
- PDF 不引前端库，直接调系统 `PdfRenderer`；P1 上 PDFium 时走 Maven，不手工塞 aar；
- Readium 只有在 foliate-js POC 不过关时才启用，走 Maven 依赖；
- 所有第三方前端资源在 `assets/licenses/` 放协议原文，构建时检查缺一失败。

**CI 增加一步**

```yaml
      - uses: actions/setup-python@v5
        with: { python-version: '3.12' }
```

放在 `setup-java` 之后、Gradle 构建之前。

**full / lite 两个 flavor**

```kotlin
flavorDimensions += "engine"
productFlavors {
    create("full") { dimension = "engine" }  // 带 Chaquopy + yt-dlp
    create("lite") { dimension = "engine" }  // 不带 Python
}
```

CI 分别跑 `assembleFullRelease` 和 `assembleLiteRelease`，两个 APK 都上传 artifact。lite 构建里 Chaquopy 插件和 Python 源码不参与，避免把 12MB 白打进包。

> 这里有个待验证点：Chaquopy 的 Gradle 插件是否能在 lite 变体里彻底不打包 Python 运行时。M0 先花几分钟验证；如果插件按 variant 剥离不干净，lite 就改成独立 module 复用同一套 Kotlin 代码，不硬塞。

---

## 10. 权限与合规

| 权限 | 用途 |
| --- | --- |
| INTERNET | 浏览、下载 |
| ACCESS_NETWORK_STATE | 网络状态 |
| POST_NOTIFICATIONS | 下载通知、网页变更提醒（Android 13+ 动态申请） |
| FOREGROUND_SERVICE + DATA_SYNC | 后台下载 |
| RECEIVE_BOOT_COMPLETED | 重启后恢复网页监控任务 |
| WRITE_EXTERNAL_STORAGE（≤API 28） | 写公共下载目录 |

合规说明：

- 不提供内容源，不内置盗版资源入口；
- BT 仅作为协议实现，首次使用弹窗提示合法使用；
- 加速只针对可正常访问的合规站点，不提供突破网络管控的能力；
- 扩展转换只处理用户自己提供的文件，保留原作者版权信息；
- 视频解析只处理用户主动粘贴或正在播放的单个内容，不提供搜索、榜单、批量抓取；
- 网页抓取只处理用户主动打开/分享的单个页面，不批量抓取、不绕过登录和付费墙；
- 网页变更监控只在本地抓取用户主动添加的页面，不上传页面内容。

---

## 11. 开源协议与致谢

本项目使用 **Apache License 2.0**。

为什么不用 MIT：

- Apache-2.0 带**明确的专利授权**，对全球用户、企业用户更稳；
- 仍然宽松，允许商用、修改、闭源分发，只要求保留版权声明、LICENSE、NOTICE，并标注修改过的文件；
- 和现有的 MPL-2.0（GeckoView）、MIT（foliate-js、Chaquopy、Turndown）、BSD-3（Readium，备选）、Apache-2.0（PdfBox、Kotlin）组件都兼容；
- 以后真要用 GPL-3.0 组件，Apache-2.0 代码可以并入 GPLv3；GPLv2 不兼容，但我们目前没有 GPLv2 依赖。

仓库根目录放 `LICENSE` + `NOTICE`；每个源文件头部不强制加版权头，但修改第三方 Apache 文件时要在文件里标注“Modified by Lumen”。

| 组件 | 版本 | 许可证 |
| --- | --- | --- |
| GeckoView | 161 | MPL-2.0 |
| Kotlin | 2.5.0 | Apache-2.0 |
| Jetpack Compose | 1.13 | Apache-2.0 |
| AndroidX | 最新 | Apache-2.0 |
| Miuix | 0.9.5 | Apache-2.0 |
| OkHttp | 5.x | Apache-2.0 |
| Okio | 3.x | Apache-2.0 |
| Coil | 2.x | Apache-2.0 |
| kotlinx.serialization | 1.x | Apache-2.0 |
| kotlinx.coroutines | 1.x | Apache-2.0 |
| jlibtorrent | 1.2.x | BSD-3-Clause |
| libtorrent | 2.x | BSD-3-Clause |
| Apache Commons Net | 3.x | Apache-2.0 |
| marked.js | 最新 | MIT |
| highlight.js | 最新 | BSD-3-Clause |
| Readability.js | 最新 | Apache-2.0 |
| Turndown.js | 最新 | MIT |
| turndown-plugin-gfm | 最新 | MIT |
| webextension-polyfill | 最新 | MIT |
| Media Downloader Unleashed | 4.x | MIT |
| FlowPick | 1.x | MIT |
| hls-downloader（puemos） | 5.x | MIT |
| Chaquopy | 17.x | MIT |
| CPython | 3.12+ | PSF-2.0 |
| yt-dlp（源码） | 最新 | Unlicense |
| foliate-js | 固定 commit | MIT |
| Readium Kotlin Toolkit | 3.x | BSD-3-Clause |
| PdfBox-Android | 2.x | Apache-2.0 |
| Noto Sans CJK（子集） | 最新 | OFL-1.1 |
| NanoHTTPD | 2.3.x | BSD-3-Clause |
| Media3 Transformer | 最新 | Apache-2.0 |
| Room | 最新 | Apache-2.0 |
| Android MediaMuxer | 系统 API | Apache-2.0 |

**刻意不用的组件：**

- `youtubedl-android`：GPL-3.0，一旦链接，整个 App 必须改成 GPL，和 Apache-2.0 冲突；
- ffmpeg 预编译包：多数是 GPL，LGPL 版在 Android 上动态替换也麻烦，改用系统 `MediaMuxer`；
- MuPDF：AGPL-3.0，商用/闭源分发限制大；
- NewPipe Extractor：GPL-3.0，同上。

> yt-dlp 只内置**源码/PyPI 包**（Unlicense）。它官方用 PyInstaller 打的独立二进制捆绑了 GPLv3+ 代码，整体按 GPLv3+ 算，不能直接塞进来。

致谢（参考交互/架构，不复制代码）：Kiwi Browser、Fulguris、Lightning Browser、Styx Browser、Firefox for Android。

许可页交互：

1. 列表：组件名 + 版本 + 许可证；
2. 点击：读 `assets/licenses/<id>.txt` 显示原文；
3. 缺失：显示"协议原文未内置" + 项目主页；
4. 底部固定本项目 Apache-2.0 全文与 NOTICE。

### 11.1 动态链接与进程隔离的边界

你提的两条方向都对，但都不是“自动免传染”。它们是降低风险的工程手段，不是许可证开关。

**LGPL 动态链接：可以用，但要满足条件**

- 你的代码可以继续保持 Apache-2.0，但必须：
  - 显著声明用了哪个 LGPL 库、版本、许可证；
  - 提供该库的源码或获取方式；
  - 允许用户替换这个库并重新链接（LGPL 2.1 要求“合适的共享库机制”；LGPL 3 还涉及安装信息）；
  - 你改过 LGPL 库的部分，仍然按 LGPL 发布。
- Android 上“可替换”并不天然成立：APK 有签名、`.so` 在应用私有目录，用户没法像桌面 Linux 那样直接换库。真要合规，得额外提供目标文件、构建说明，或者独立的 `.so` 分发/加载机制。
- Java/Kotlin 库的“动态链接”更模糊：JVM 的 classpath 链接不是桌面意义上的 `.so` 动态链接，别把“动态/静态”二分当成免死金牌。原生 `.so` 通过 JNI 调用，边界相对清楚。
- 结论：LGPL 能用，但不是“随便链”；能不用就不用，非用不可就把合规包做完整。

**GPL/AGPL 独立进程：风险最低，但不是零风险**

- 方向是对的：独立可执行文件/独立服务，通过命令行、管道、socket、AIDL 传参数和结果，编译时分开，通常更像“独立程序”，不像衍生作品；
- 但判断标准不是“编译时分开”这么简单，而是看是不是**真正独立的程序**、是不是“arm's length”：
  - 只传简单参数/结果，通常没问题；
  - 共享内存、复杂内部数据结构、互相调用私有接口、打包成同一个 APK/同一个产品，容易被看成单一程序；
  - `android:process=":parser"` 只是同一个 APK 里的另一个进程，**不够**；真隔离要独立 APK、独立可执行文件或独立服务。
- 分发义务仍然在：GPL/AGPL 二进制随 App 发，就要附许可证、提供对应源码或获取方式；AGPL 如果改过并通过网络提供服务，还要向用户提供源码。
- 结论：进程隔离能降低“衍生作品”风险，但不是零风险；最稳的是独立可选组件、独立 App 或独立服务，别塞进主 APK。

**落到 Lumen：**

- GeckoView（MPL-2.0）：不修改它的源码，正常用；改了哪些文件，那些文件按 MPL 发布；
- LGPL：目前没有“非用不可”的组件；ffmpeg 继续不用，MediaMuxer / Media3 Transformer 够用；
- GPL/AGPL：NewPipe 是 Java 库，不是独立可执行文件，想靠进程隔离很别扭；真要用，就单独做一个 GPL 解析器 App，Lumen 通过 Intent/AIDL 调，或者继续 yt-dlp；Cobalt 是 Node 服务，Android 上不现实；YunX 是完整 App，不适用组件复用；
- 主 APK 保持 Apache-2.0，不把 GPL/AGPL 代码链进来。

> 这一节是工程判断，不是法律意见；真要用某个 GPL/AGPL 组件，发版前让懂开源合规的人过一眼。

---

## 12. 里程碑

**M0 骨架（1–2 天）**

- 仓库、CI、GeckoView 跑通"打开一个网页"；
- 最小 Compose 壳，能出 APK。

**M1 可用的浏览器（3–5 天）**

- 地址栏、前进后退、刷新、标签页、书签、历史；
- 下载拦截 + 落盘 Download/Lumen + 文件页；
- 设置（搜索引擎、UA、主题）。

**M2 扩展（3–5 天）**

- AMO 商店页 + 内置扩展页；
- 安装/启用/禁用/卸载、权限弹窗；
- 本地 XPI 导入；
- AMO WebAPI 开关验证（关键：装一个 uBlock Origin 实测）。

**M3 下载器（5–7 天）**

- 多线程 HTTP、断点续传、批量 50 条；
- FTP、thunder 解码；
- jlibtorrent 接入，磁力/种子；
- 任务列表、通知、长按复制链接。

**M4 Safari 特性（5–7 天）**

- 阅读器 + 干扰元素消除；
- 隐私报告、阅读列表、手势、底部地址栏；
- 液态玻璃 UI 打磨；
- iOS 27 本地替代：智能标签分组、网页变更提醒、本地摘要。

**M5 开发者功能（2–3 天）**

- 查看源码、页面查找、桌面版、Cookie、about:config；
- 元素信息浮层。

**M6 实验转换器（5–10 天，独立推进）**

- CLI 先行，GitHub Actions 跑转换；
- 规则表 + 兼容性报告；
- App 内入口。

**M7 视频解析与下载（8–10 天）**

- 浏览器媒体嗅探：基于 MIT 开源扩展（Media Downloader Unleashed / FlowPick）接入或移植，抓 `<video>`/MSE/m3u8/mpd；
- 解析器注册表 `SiteParser` + `ParserRegistry`；
- 首批 16 个解析器：抖音、快手、小红书、B站、微博、知乎、微信公众号、X、Reddit、YouTube、Instagram、TikTok、Facebook、Vimeo、SoundCloud、通用网页；
- X 原生解析（单条公开帖，可选整串 thread）；
- 抖音图文（图集）解析；
- Chaquopy + yt-dlp 接入，full 构建启用；
- 视频/音频分离流用 MediaMuxer / Media3 Transformer 合并；
- 下载落盘 + MediaStore 写入 + 失败重试；
- full / lite 两个 product flavor；
- `parser-lab` 独立模块 + `parser-lab.yml` CI，只出报告，不进 APK。

**M8 PDF 与书架（6–8 天）**

- 本地 HTTP 服务（NanoHTTPD）托管阅读器页面与书籍字节流；
- foliate-js 固定 commit 接入，先跑 4 项 POC（打开、目录、翻页、进度）；
- 书架补 MOBI / AZW3 / FB2 / CBZ 的识别与导入；
- PDF 走原生 `PdfRenderer`：翻页、缩放、夜间模式、封面与缩略图；PdfBox 读元数据与目录；
- 书架网格 / 列表、导入、进度、书签；
- 网页 PDF 直接打开（原生查看器 Activity）、下载自动入架。

**M9 国际化（3–4 天）**

- 字符串全部资源化，英文文案人工过一遍；
- 7 种语言（英 / 简中 / 繁中 / 俄 / 法 / 日 / 韩）界面文案已接入，M9 补商店文案与文档；
- 搜索引擎按地区默认，海外 Google、国内 Bing；
- RTL 布局检查；
- 隐私政策中英双语。

**M10 网页抓取与 Markdown / PDF / DOCX（6–8 天）**

- Capture WebExtension + Readability + Turndown 接入；
- 正文/整页两种模式，选区 P1；
- 预览、图片三选项（远程/本地/不保存）、front matter；
- 懒加载滚动、动态内容提示；
- SAF 导出、分享、抓取历史；
- 图片本地化下载、失败保留远程链接；
- `CapturedDocument` 块模型 + 三种导出器；
- PDF：PdfBox 阅读版、A4/Letter、页眉页脚、图片嵌入；
- DOCX：自研 OOXML、标题样式、表格、图片嵌入、Word/WPS 验证。

**M11 密码管理器（6–8 天）**

- 保险箱数据层：Room + 字段级 AES-GCM + Keystore 主密钥 + Argon2id 主密码校验；
- 解锁流程（生物识别 / 主密码 / 自动锁定 / 失败计数）与 `FLAG_SECURE`；
- 条目列表、编辑、搜索、按站点分组、密码历史；
- `AutofillService` 注册与 Dataset 返回；先实测 GeckoView 表单识别情况，再决定是否补点击兜底；
- 提交后"是否保存"提示；
- 密码生成器与体检页；
- CSV 导入（Bitwarden / 1Password / Chrome / Edge）与 CSV、加密 JSON 导出；
- 条目加密回归测试（50 条含中文与符号、杀进程重进）。

---

## 13. 测试计划

| 类型 | 内容 |
| --- | --- |
| 冒烟 | 启动、打开网页、搜索、切换标签、返回 |
| 扩展 | AMO 页面安装、内置商店安装、本地 XPI、禁用/卸载、权限弹窗 |
| 下载 | 小文件、大文件、断点续传、镜像、磁力、50 条批量 |
| 落盘 | 系统文件管理器可见、App 文件页可见、删除同步 |
| 阅读 | Markdown 渲染、EPUB 目录、图片 |
| 网页抓取 | 新闻/公众号/知乎/X 帖子各 3 篇；正文完整度、图片远程/本地两种、front matter、代码块/表格/公式 |
| PDF 导出 | 中英文各 5 篇、含图片/表格/代码；A4/Letter、页眉页脚、中文不变方块、200 页上限 |
| DOCX 导出 | 中英文各 5 篇；Word/WPS 打开、标题导航、表格、图片、页脚；LibreOffice 转 PDF 校验 |
| 解析器 | 首批 16 个平台各 1 条公开内容；成功字段、失败提示、超时；`parser-lab` 报告生成 |
| 视频 | 抖音视频/图文、B站、快手、小红书、直链 mp4/m3u8；解析失败提示 |
| 书架 | PDF 导入/翻页/搜索、EPUB 导入/目录/进度、删除副本 |
| 兼容 | Android 8/10/12/14/16，2GB 内存机型 |
| 异常 | 无网、下载中断、文件被删、权限拒绝 |
| 转换器 | A/B/C 三类样本各 3 个，记录成功率 |

---

## 14. 风险与对策

| 风险 | 影响 | 对策 |
| --- | --- | --- |
| GeckoView 体积大 | APK 55–62MB | 单 ABI；首次启动解压优化；文档说明 |
| AMO 国内访问慢 | 扩展装不上 | 内置商店走 API + 镜像线路；失败给离线导入指引 |
| 未签名 XPI 被拒 | 用户以为坏了 | 明确提示 + 签名向导 |
| CRX 转换兼容性差 | 用户预期落空 | 转换前静态扫描、A/B/C 预判、不承诺全兼容 |
| GeckoView API 变动 | 编译失败 | 锁版本 161；升级单独分支验证 |
| jlibtorrent 体积/ABI | 包体、兼容 | 只打 arm64；BT 可做成可选模块 |
| GitHub Actions 额度 | 构建受限 | 公开仓库免费额度充足；缓存 Gradle |
| yt-dlp 站点失效 | 部分视频解析失败 | 三路架构；yt-dlp 可在 App 内更新；失败给明确提示 |
| Python 运行时体积 | APK +12MB | 单 ABI；只带必要标准库；R8 + SO 压缩 |
| 抖音接口变动/风控 | 图文解析失败 | 解析器与规则可随版本更新；不做登录绕过 |
| foliate-js 大书性能 | 低端机翻页卡 | 真机压测 50MB EPUB；超限提示；必要时切 Readium |
| 视频下载版权争议 | 上架/投诉风险 | 只处理用户主动链接；首次使用提示；不内置内容源 |
| 海外站点 ToS/版权 | 投诉、下架 | 只做单条、不做批量；不破解 DRM；提示用户自行判断 |
| 媒体嗅探不完整 | MSE 分段/无音轨 | 三路兜底；候选里标注"可能不完整" |
| 网页抓取结构差异 | 正文抽不准、图片挂掉 | Readability 失败退整页；预览可改；图片失败保留远程链接并列出清单 |
| PDF 排版偏差 | 复杂网页排不下 | 定位是阅读版；表格缩排/拆页；超 200 页建议存 Markdown |
| DOCX 兼容性 | Word/WPS 打不开 | 自研 OOXML 严格按 schema；CI 用 LibreOffice 转 PDF 校验 |
| 解析器失效 | 平台改版后解析失败 | 三层兜底；失败明确提示；`parser-lab` 先跑样本再进主包 |
| Google Play 政策 | 视频下载类被拒 | 首发 GitHub Releases；Play 作为后续可选项 |
| 多语言文案质量 | 机翻感、海外口碑差 | 英文人工审校；其他语言开放社区校对 |
| 合规争议 | 上架风险 | 不内置内容源，风险提示 |

---

## 15. 已定决策

1. 名字 **Lumen / 流光**，包名 `com.lumen.browser`。
2. 内核 **GeckoView**（预编译 AAR），不自编 Chromium，不自编 Gecko。
3. 扩展走 **XPI / AMO**，打开 `extensionsWebAPIEnabled`，复刻 Firefox for Android 的一键安装体验。
4. **不做账号 / 云同步**，数据全部本地。
5. **BT 用 jlibtorrent**，v1 内置，只打 `arm64-v8a`。
6. **Apache-2.0 开源**，带明确专利授权；关于页内置 LICENSE、NOTICE 和组件协议原文。
7. **构建走 GitHub Actions**，本地不编译，只出 `assembleRelease`。
8. 下载文件统一落 `Download/Lumen`，系统文件管理器与 App 内同时可见。
9. **签名已生成并备份**：自签名证书，RSA 2048，100 年有效期；**v1 + v2 + v3 三方案同时开启**；keystore 存光鸭网盘，不进公开仓库；使用说明见《Lumen-签名手册》。
10. **release 构建开启 R8 混淆 + 资源裁剪 + SO 压缩**，不提供未混淆的正式包。
11. **视频解析走三路**：浏览器媒体嗅探（零 Python，基于 MIT 的 Media Downloader Unleashed / FlowPick，不重复造轮子）+ 国内/ X 原生 Kotlin 解析器 + yt-dlp（Unlicense）+ Chaquopy（MIT）可选兜底；不引 ffmpeg，音视频合并用 MediaMuxer/Media3 Transformer；抖音图文单独支持。
12. **PDF 用原生 `PdfRenderer` 渲染**，PdfBox 读元数据与目录；**EPUB / MOBI / AZW3 / FB2 / CBZ 用 foliate-js**（GeckoView 内部页 + 本地 HTTP）；书架用 Room。
13. **视频下载只处理用户主动粘贴或正在播放的单个内容**，不做站内搜索、不做批量抓取、不破解 DRM。
14. **第一版就做国际化**：默认跟随系统语言，首批 7 种语言（英 / 简中 / 繁中 / 俄 / 法 / 日 / 韩），英文不是机翻；海外默认 Google，国内默认 Bing。
15. **出 full / lite 两个构建**：full 带 CPython + yt-dlp，lite 不带，覆盖不同体积和合规偏好。
16. **网页抓取做“正文/帖子抓取”，不做网页另存为**：Readability + Turndown；默认正文模式；图片默认保留远程链接，可选下载到本地；音频/视频只存链接、封面、时长，不塞二进制；落 `Download/Lumen/网页`。
17. **解析器分三层**：浏览器资源嗅探（基础能力）+ 原生站点解析器（首批 16 个，后续扩到 30+）+ 实验后备；实验代码放独立 `parser-lab`，不编进 release，只在 CI 跑样本看报告。
18. **实验解析器的许可证隔离**：GPL/AGPL 代码不进 Apache-2.0 主仓库，放独立私有仓库；主仓库只留接口、样本和报告格式。
19. **网页抓取同时支持 Markdown / PDF / DOCX**：同一份 `CapturedDocument` 出三种格式；PDF 用 PdfBox 做阅读版，DOCX 用自研 OOXML，不引 POI/docx4j；三种格式都只处理用户主动打开的单页。
20. **Android 内核锁死 GeckoView**：CEF / 自编 Chromium / 腾讯 X5 / Crosswalk 全部排除；CEF 仅作为未来桌面版（Windows/macOS/Linux）的内核候选。
21. **第三方组件以 Apache-2.0 / MIT / BSD / MPL / OFL 为主**：GPL/AGPL 组件只在“独立扩展 XPI”或“独立进程/独立 App”场景使用，不链进主 APK。

---

## 16. 已拍板（5 个问题 + 答案）

| # | 问题 | 答案 |
| --- | --- | --- |
| 1 | 仓库名 | **`lumen-browser`**（包名已定 `com.lumen.browser`） |
| 2 | CRX 转换器形态 | **完整 App 内转换**（不做 CLI），首发就带实验入口 |
| 3 | 下载落盘策略 | **走开源路线**，不全自研：用 Fetch / OkDownload 等现成库做 HTTP 多线程 + 断点续传，BT 用 jlibtorrent，小文件兜底用系统 DownloadManager |
| 4 | 首版是否带 BT | **带**（jlibtorrent，+9MB） |
| 5 | 视频引擎范围 | **三路**：浏览器嗅探 + 原生解析器 + yt-dlp（full 带 Python / lite 不带），默认发 full |

> 完整待办（取舍、需要提供、需要验证、可帮找）见第 20 节。

---

## 17. 内核选型复盘：CEF / Chromium on Android 的真实成本

这条线反复被提，先一次性说清，避免再绕回来。

### 17.1 CEF 是什么，能不能用在 Android

CEF（Chromium Embedded Framework）= 把 Chromium 桌面版打包成可嵌入的库，C/C++ 接口。许可证 BSD-3-Clause，很干净。

但 CEF 自己的构建文档里，支持平台只有 **Windows、macOS、Linux** 三列，**没有 Android**。它从设计上就是桌面控件，不是移动内核。社区有过移植尝试，没有一个在维护。

所以：**CEF 用不上，不是“更好方案”，是“平台不对”。**

### 17.2 那 Android 上能不能自己搞一个 Chromium 内核

技术上可以，但成本是这样（来源：Chromium 官方 Android 构建文档 + 实测帖）：

| 项 | 要求 |
| --- | --- |
| 机器 | x86-64 Linux，**≥8GB 内存**（16GB+ 才舒服） |
| 磁盘 | **≥100GB 空闲**（checkout 约 50GB + 构建产物约 30–50GB） |
| 时间 | 4 核 8 线程 + 16GB 内存，**8–10 小时**一次全量 |
| 平台限制 | 只能在 Linux 上构建；Windows / Mac 不支持 Android 目标 |

GitHub Actions 标准 runner 是 4 核 / 16GB，**磁盘只有十几 GB**，塞不下 Chromium checkout；就算用大容量 runner（要加钱），单 job 6 小时上限也过不了 8–10 小时的全量构建。而且每次 Chromium 安全更新（几乎每周）都得重来一遍。

**这正是你一开始说的“不可能自己去编译 chromium 内核”**。你的直觉是对的。

### 17.3 就算编出来，扩展也没了

这才是更致命的一点。我们整个方案的核心卖点是 **装 XPI / AMO 扩展**。而：

- Chrome for Android **不支持扩展**；
- Kiwi Browser 是靠**改 Chromium 源码**强行加的扩展 API；
- CEF 本身也不带扩展安装 UI；
- 只有 GeckoView 开箱就有 AddonManager + `extensions.webapi.enabled` + AMO 一键安装链路。

所以换 Chromium 内核 = **丢掉扩展，换一个我们本来就能通过 GeckoView 拿到的东西**。不划算。

### 17.4 Android 上现成的 Chromium 内核库，一张表说完

| 方案 | 状态 | 能不能当内核库 |
| --- | --- | --- |
| **CEF** | 桌面 only | ❌ 没有 Android 构建 |
| **JCEF** | 桌面 JVM | ❌ 不跑 Android |
| **自己 build Chromium** | 可行但重 | ⚠️ 100GB / 16GB RAM / 8–10h，且扩展不开放 |
| **Crosswalk（Intel）** | 2017 已归档 | ❌ 死了 |
| **腾讯 X5 / TBS** | 闭源 SDK | ⚠️ 能用，但闭源、限场景、绑定腾讯 |
| **UC / Puffin 内核** | 闭源 | ❌ 不开放 |
| **Cromite / Bromite / Mull** | 完整浏览器 App | ❌ 不是库，不能嵌 |
| **Android System WebView** | 系统自带 | ✅ 但你已明确拒绝 |
| **GeckoView** | Mozilla 官方 AAR | ✅ **唯一在维护、自带扩展、可直接依赖的方案** |

### 17.5 那 CEF 什么时候有用

CEF 在 **桌面版 Lumen** 上非常合适：

- 想给 Lumen 出 Windows / macOS / Linux 桌面版时，CEF 就是首选内核（Steam、Spotify、Discord、Slack 都是 CEF）；
- BSD-3-Clause，跟 Apache-2.0 完全兼容；
- 桌面 Chromium 的扩展 API 比移动版强得多。

所以把 CEF 记到“**未来桌面版候选**”，Android 这边继续 GeckoView，不折腾。

### 17.6 结论

- **Android 主线不动，还是 GeckoView**；
- **CEF 记到桌面版候选**；
- **不自编 Chromium / Gecko**，这条已经写进“已定决策”，不再重复讨论。

如果你是想“以后出桌面版的时候有 Chromium 内核可用”，那 CEF 确实是对的答案，我已经把这条写进待办；如果你是想“Android 上换成 Chromium”，那这条路走不通，理由在 17.2 / 17.3。

---

## 18. 第三方组件全景清单（候选池）

这份清单不挑协议：宽松的、弱著佐权的、强著佐权的、闭源的、商业的，全都列出来。**列出来 ≠ 用**。每行最后一列是决策：**用 / 备选 / 排除 / 仅参考**。

许可证缩写：A2=Apache-2.0，M2=MIT，BSD=BSD-2/3，MPL=MPL-2.0，OFL=SIL OFL-1.1，GPL3=GPL-3.0，AGPL=AGPL-3.0，LGPL=LGPL-2.1/3，CC=Creative Commons，Prop=闭源/商业。

### 18.1 内核与浏览器

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **GeckoView** | `org.mozilla.geckoview:geckoview-arm64-v8a` | 161.0.x | MPL-2.0 | 浏览内核 + 扩展引擎 | **用** |
| GeckoView WebExtensions | 同上 | 161 | MPL-2.0 | XPI 安装 / AMO WebAPI | **用** |
| Mozilla Android Components | `org.mozilla.components:*` | 140+ | MPL-2.0 | 可选：浏览器 UI 组件 | **备选** |
| **CEF** | chromiumembedded/cef | 149 | BSD-3 | 桌面版内核 | **桌面版用** |
| JCEF | jcef | — | BSD-3 | 桌面 JVM | 排除 |
| Crosswalk | Intel | 已归档 | Apache-2.0 | 老 Chromium 壳 | 排除（死了） |
| 腾讯 X5 / TBS | com.tencent.tbs | 闭源 | Prop | 移动 Chromium | 排除（闭源+限制） |
| Cromite / Bromite / Mull | 完整 App | — | GPL-3.0 | 参考实现 | 仅参考 |
| Android System WebView | 系统 | — | Prop | — | 排除（已拒绝） |

### 18.2 网络与下载

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **OkHttp** | `com.squareup.okhttp3:okhttp` | 5.x | A2 | HTTP 客户端 | **用** |
| **Okio** | `com.squareup.okio:okio` | 3.x | A2 | IO 流 | **用** |
| Cronet | `com.google.net.cronet:cronet-embedded` | 14x | BSD-3 | QUIC/HTTP3 加速 | **备选** |
| **Apache Commons Net** | `commons-net:commons-net` | 3.x | A2 | FTP | **用** |
| **jlibtorrent** | `com.frostwire:jlibtorrent-android` | 2.1.3.0 | BSD/MIT | BT / 磁力 | **用** |
| libtorrent4j | `org.libtorrent4j:libtorrent4j` | 2.x | MIT | BT 备选封装 | **备选** |
| aria2 | aria2/aria2 | 1.37 | GPL-2.0 | 多线程下载 | 排除（除非独立进程） |
| Android DownloadManager | 系统 API | — | Prop | 小文件下载 | **用** |
| Fetch / PRDownloader | jitpack | 3.x | A2 | 纯 HTTP 下载封装 | **备选** |
| Kotlinx Coroutines | `org.jetbrains.kotlinx:kotlinx-coroutines-*` | 1.9+ | A2 | 异步 | **用** |
| Kotlinx Datetime | `org.jetbrains.kotlinx:kotlinx-datetime` | 0.6+ | A2 | 时间处理 | **用** |

### 18.3 媒体解析与嗅探

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **Media3 ExoPlayer** | `androidx.media3:media3-exoplayer` | 1.5+ | A2 | 播放 + HLS/DASH 解析 | **用** |
| **Media3 Transformer** | `androidx.media3:media3-transformer` | 1.5+ | A2 | 分片转封装 MP4 | **用** |
| **MediaExtractor / MediaMuxer** | 系统 API | — | Prop | 音视频合并 | **用** |
| open-m3u8 | `com.iheartradio.m3u8:open-m3u8` | 0.2.4 | M2 | M3U8 解析 | **备选** |
| Media3 HLS Playlist Parser | `androidx.media3:media3-exoplayer-hls` | 1.5+ | A2 | HLS manifest 解析 | **用** |
| hls_m3u8 (Rust) | rust crate | 0.7 | M2/A2 | 高性能 M3U8 | 排除（需 NDK） |
| mp4parser | `com.googlecode.mp4parser:isoparser` | 1.9 | A2 | MP4 容器读写 | **备选** |
| **yt-dlp（源码）** | github.com/yt-dlp/yt-dlp | 2026.x | Unlicense | 长尾站点兜底 | **用（full）** |
| **Chaquopy** | `com.chaquo:python` | 17.x | M2 | 内嵌 CPython | **用（full）** |
| CPython | python/cpython | 3.12 | PSF-2.0 | Python 运行时 | **用（full）** |
| NewPipe Extractor | TeamNewPipe/NewPipeExtractor | 0.24 | GPL3 | YouTube/YT Music/SoundCloud | **备选**（独立 App + Intent） |
| Cobalt | imputnet/cobalt | latest | AGPL | 100+ 站点 | **排除**（要服务端） |
| Lux / Annie | iawia002/lux | latest | M2 | Go CLI 解析器 | **备选**（独立进程） |
| you-get | soimort/you-get | latest | M2 | Python 解析器 | 排除（重） |
| Seal | JunkFood02/Seal | latest | GPL3 | 下载 App | 仅参考 |
| Grayjay | FUTO Grayjay | source-available | FUTO | 多平台 App | 仅参考 |
| youtubedl-android | yausername | latest | GPL3 | yt-dlp 封装 | **排除**（污染协议） |
| ffmpeg / ffmpeg-kit | ffmpeg / arthenica | 6.x | LGPL/GPL | 转码合并 | **排除**（用 MediaMuxer） |
| Whisper.cpp | ggerganov/whisper.cpp | latest | M2 | 语音转文字（未来） | **备选** |
| Tesseract | tesseract-ocr | 5.x | A2 | OCR（未来） | **备选** |
| OpenCV | opencv | 4.x | A2 | 图像处理 | **备选** |

### 18.4 网页抓取与文本处理

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **Readability.js** | mozilla/readability | latest | A2 | 正文抽取 | **用** |
| **Turndown.js** | mixmark-io/turndown | 7.2.5 | M2 | HTML → Markdown | **用** |
| **turndown-plugin-gfm** | domchristie/turndown-plugin-gfm | 1.0.2 | M2 | GFM 表格/删除线 | **用** |
| **jsoup** | `org.jsoup:jsoup` | 1.24.1 | M2 | Kotlin 侧 HTML 解析 | **用** |
| marked.js | markedjs/marked | 12+ | M2 | Markdown 渲染 | **用** |
| highlight.js | highlightjs | 11+ | BSD-3 | 代码高亮 | **用** |
| commonmark-java | `com.atlassian.commonmark:commonmark` | 0.22 | BSD-2 | Java Markdown 解析 | **备选** |
| JetBrains markdown | `org.jetbrains:markdown` | 0.7 | A2 | Kotlin Markdown | **备选** |
| snakeyaml | `org.yaml:snakeyaml` | 2.x | A2 | front matter | **用** |
| KaTeX | KaTeX/KaTeX | 0.16 | M2 | 数学公式（网页） | **用** |
| MathJax | mathjax | 3.x | A2 | 数学公式（备选） | **备选** |
| jlatexmath | opencollab/jlatexmath | 1.0.7 | GPL2+classpath | LaTeX 渲染 | **排除**（GPL 传染风险） |
| JSOUP-XPath | — | — | — | — | 排除 |

### 18.5 文档阅读（PDF / EPUB / Markdown）

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **foliate-js** | johnfactotum/foliate-js | 固定 commit | MIT | EPUB/MOBI/AZW3/FB2/CBZ 渲染 | **用** |
| PDF.js | mozilla/pdf.js | 4.x | A2 | PDF 渲染 | **不用**（改原生 PdfRenderer） |
| **PdfBox-Android** | `com.tom-roush:pdfbox-android` | 2.0.27.0 | A2 | 元数据/文本/PDF 生成 | **用** |
| AndroidPdfViewer | barteksc/android-pdf-viewer | 3.2 | A2 | 纯 Android PDF 渲染 | **备选**（已停更） |
| Readium Kotlin Toolkit | `org.readium.kotlin-toolkit:readium-*` | 3.4.0 | BSD-3 | EPUB2/3、FXL | **备选**（foliate-js 不过关时启用） |
| FolioReader-Android | FolioReader | 0.5 | A2 | EPUB 阅读器 | **备选** |
| epublib | psiegman/epublib | 3.x | 待核实 | EPUB 解析 | 排除 |
| MuPDF | Artifex mupdf | 1.24 | AGPL/商业 | PDF 渲染最快 | **排除**（AGPL） |
| **NanoHTTPD** | `org.nanohttpd:nanohttpd` | 2.3.1 | BSD-3 | 本地 HTTP 服务 | **用** |
| **Markwon** | `io.noties:markwon` | 4.6+ | A2 | 原生 Markdown 阅读 | **用** |
| **multiplatform-markdown-renderer** | `com.mikepenz:multiplatform-markdown-renderer-m3-android` | 0.39.0 | A2 | Compose 内渲染 Markdown | **备选** |
| Readium Navigator Web | `org.readium.kotlin-toolkit:readium-navigator-web-*` | 3.4.0 | BSD-3 | Compose EPUB 阅读 | **备选**（实验） |

### 18.6 导出与生成（Markdown / PDF / DOCX）

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **PdfBox-Android** | 同上 | 2.0.27.0 | A2 | 阅读版 PDF 生成 | **用** |
| **自研 OOXML** | — | — | A2（自研） | DOCX 生成 | **用** |
| Android PdfDocument | 系统 API | — | Prop | 极简 PDF | **备选** |
| Apache POI | `org.apache.poi:poi-ooxml` | 5.x | A2 | DOCX/XLSX | 排除（太重） |
| docx4j | docx4j | 11.x | A2 | DOCX 生成 | 排除（重） |
| XDocReport | fr.opensagres.xdocreport | 2.x | A2 | 模板文档 | **备选** |
| OpenHTMLtoPDF | danfickle/openhtmltopdf | 1.0 | LGPL-2.1 | HTML → PDF | **备选**（LGPL） |
| Flying Saucer | xhtmlrenderer | 9.x | LGPL-2.1 | XHTML → PDF | **备选** |
| iText / iText7 | iText | 8.x | AGPL/商业 | PDF 生成 | **排除** |
| **Noto Sans CJK** | googlefonts/noto-cjk | 2.04 | OFL-1.1 | 中文 PDF 字体 | **用** |
| Inter | rsms/inter | 4.x | OFL-1.1 | 拉丁字体 | **用** |
| JetBrains Mono | JetBrains/JetBrainsMono | 2.3 | OFL-1.1 | 等宽字体 | **用** |

### 18.7 UI 与交互

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **Jetpack Compose** | `androidx.compose.*` | 1.13 | A2 | UI 框架 | **用** |
| **Material3** | `androidx.compose.material3` | 1.4 | A2 | 基础组件 | **用** |
| **Miuix** | `com.miuix:miuix` | 0.9.5 | A2 | 液态玻璃 | **用** |
| Coil 3 | `io.coil-kt.coil3:coil-compose` | 3.6.3 | A2 | 图片加载 | **用** |
| **ZXing Android Embedded** | `com.journeyapps:zxing-android-embedded` | 4.3.0 | A2 | 二维码扫描 | **用** |
| Accompanist | `com.google.accompanist:*` | 0.36 | A2 | 权限/系统 UI | **备选**（大部分已并入） |
| LeakCanary | `com.squareup.leakcanary:leakcanary-android` | 2.14 | A2 | 内存泄漏（debug） | **备选** |
| Chucker | `com.github.chuckerteam:chucker` | 4.x | A2 | 网络调试（debug） | **备选** |

### 18.8 扩展与脚本

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **webextension-polyfill** | mozilla/webextension-polyfill | 0.12 | M2 | chrome.* 兼容 | **用** |
| **uBlock Origin（XPI）** | gorhill/uBlock | 1.71 | GPL3 | 预装广告拦截 | **用**（独立扩展，不链码） |
| EasyList / EasyPrivacy | easylist.to | 日更 | CC BY-SA 3.0 | 过滤规则 | **用** |
| AdGuard Filters | AdguardTeam | 日更 | GPL3 | 过滤规则 | **备选** |
| DuckDuckGo Tracker Radar | duckduckgo/tracker-radar | 日更 | 代码 A2 / **数据 CC BY-NC-SA 4.0** | 跟踪器数据 | **排除**（数据非商用） |
| Violentmonkey | violentmonkey | 2.x | M2 | 用户脚本运行时 | **备选** |
| Greasemonkey | greasemonkey | 4.x | M2 | 用户脚本 | **备选** |
| Rhino JS Engine | mozilla/rhino | 1.7 | MPL-2.0 | JS 运行时（Java） | **备选** |
| QuickJS | bellard/quickjs | 2024 | M2 | 嵌入式 JS | **备选** |
| GraalJS | oracle/graaljs | 24 | UPL/GPL | 高性能 JS | 排除（重） |

### 18.9 存储与数据

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **Room** | `androidx.room:room-*` | 2.7 | A2 | 本地数据库 | **用** |
| **DataStore** | `androidx.datastore:*` | 1.1 | A2 | 设置存储 | **用** |
| **Kotlinx Serialization** | `org.jetbrains.kotlinx:kotlinx-serialization-json` | 1.7 | A2 | JSON | **用** |
| SQLDelight | `app.cash.sqldelight:*` | 2.x | A2 | 类型安全 SQL | **备选** |
| Moshi | `com.squareup.moshi:moshi` | 1.15 | A2 | JSON | 排除 |
| Gson | `com.google.code.gson:gson` | 2.11 | A2 | JSON | 排除 |
| **java.util.zip / XmlSerializer** | JDK | — | Prop | DOCX 打包 | **用** |
| snakeyaml | `org.yaml:snakeyaml` | 2.x | A2 | YAML front matter | **用** |

### 18.10 依赖注入 / 架构 / 日志

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **Hilt** | `com.google.dagger:hilt-android` | 2.52 | A2 | 依赖注入 | **用** |
| Koin | `io.insert-koin:koin-android` | 4.x | A2 | 依赖注入 | **备选** |
| **Timber** | `com.jakewharton.timber:timber` | 5.0 | A2 | 日志 | **用** |
| **WorkManager** | `androidx.work:work-runtime-ktx` | 2.10 | A2 | 后台任务 | **用** |
| AndroidX Navigation | `androidx.navigation:navigation-compose` | 2.9 | A2 | 路由 | **用** |
| Paging3 | `androidx.paging:paging-compose` | 3.3 | A2 | 分页列表 | **备选** |

### 18.11 测试 / 静态检查 / CI

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| JUnit5 | `org.junit.jupiter:*` | 5.11 | EPL-2.0 | 单元测试 | **用** |
| Robolectric | `org.robolectric:robolectric` | 4.14 | A2 | Android 单测 | **用** |
| Espresso | `androidx.test.espresso:*` | 3.6 | A2 | UI 测试 | **用** |
| Paparazzi | `app.cash.paparazzi:paparazzi` | 1.3 | A2 | Compose 截图测试 | **备选** |
| ktlint | pinterest/ktlint | 1.x | M2 | Kotlin 代码风格 | **用** |
| detekt | detekt/detekt | 1.23 | A2 | 静态检查 | **用** |
| Gradle | gradle/gradle | 9.9 | A2 | 构建 | **用** |
| GitHub Actions | — | — | Prop（服务） | CI | **用** |
| fastlane | fastlane/fastlane | 2.x | M2 | 自动化发布 | **备选** |
| Dependabot / Renovate | — | — | A2 | 依赖更新 | **用** |

### 18.12 隐私 / 崩溃上报

| 组件 | 坐标 / 仓库 | 版本 | 许可 | 用途 | 决策 |
| --- | --- | --- | --- | --- | --- |
| **Sentry Android SDK** | `io.sentry:sentry-android` | 8.x | **M2** | 崩溃上报（SDK 开源） | **备选** |
| ACRA | `ch.acra:acra-core` | 5.x | A2 | 自建崩溃上报 | **备选**（可自托管） |
| Firebase Crashlytics | `com.google.firebase:*` | 闭源 | Prop | 崩溃上报 | **排除**（隐私） |
| Google Play Services | `com.google.android.gms:*` | 闭源 | Prop | 推送/地图等 | **排除** |
| Matomo / Umami | 自托管 | — | GPL3/A2 | 自建统计 | **备选** |
| AppsFlyer / Adjust | SDK | 闭源 | Prop | 归因 | **排除** |

### 18.13 闭源 / 商业候选（你不挑协议，我都列）

| 组件 | 用途 | 许可 | 决策 |
| --- | --- | --- | --- |
| **Google ML Kit** | OCR / 翻译 / 条码 / 人脸 | Prop（免费） | **备选**（不联网版本可考虑） |
| **Adobe PDF Services API** | 云端 PDF 处理 | 商业 | 排除（不本地优先） |
| **PSPDFKit / Apryse** | 专业 PDF SDK | 商业 | 排除（贵） |
| **Foxit PDF SDK** | PDF SDK | 商业 | 排除（贵） |
| **IronPDF** | PDF 生成 | 商业 | 排除 |
| **Google Translate API** | 翻译 | 商业 | **备选**（海外用户可选） |
| **DeepL API** | 翻译 | 商业 | **备选**（质量高） |
| **Azure / Google TTS** | 语音朗读 | 商业 | 排除（用系统 TTS） |
| **Wolfram / OpenAI API** | AI 摘要 | 商业 | **备选**（本地摘要优先） |
| **Sentry SaaS** | 崩溃上报托管 | 商业 | **备选** |
| **OneSignal** | 推送 | 商业 | 排除（不做推送） |
| **Cloudflare / Fastly** | CDN | 商业 | **备选**（官网下载） |

### 18.14 桌面版候选（未来）

| 组件 | 用途 | 许可 | 决策 |
| --- | --- | --- | --- |
| **CEF** | 桌面 Chromium 内核 | BSD-3 | **桌面版首选** |
| CefSharp | .NET CEF 封装 | MIT | 备选（Windows） |
| cefpython | Python CEF 封装 | BSD-3 | 备选 |
| Electron | 桌面壳 | MIT | 备选（重） |
| Tauri | 桌面壳（Rust） | MIT/A2 | 备选 |
| JetBrains Compose Multiplatform | 桌面 UI | A2 | **备选**（UI 复用） |
| libtorrent | BT | BSD-3 | **用** |
| aria2 | 下载 | GPL-2.0 | 备选（独立进程） |

---

## 19. 实现细节落地（代码骨架与 API 落点）

这一节把“方案”变成“可以直接照着写”。**代码是骨架，不是最终实现**；目的是把 API 用法定死，避免后面再争论。

### 19.1 Gradle 依赖（真实可用）

```kotlin
// app/build.gradle.kts —— 关键依赖块
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    id("com.chaquo.python")   // 仅 full flavor
}

android {
    namespace = "com.lumen.browser"
    compileSdk = 36
    defaultConfig {
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-alpha01"
        ndk { abiFilters += "arm64-v8a" }
    }
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("LUMEN_KEYSTORE") ?: "keystore-lumen/lumen-release.jks")
            storePassword = System.getenv("LUMEN_STOREPASS")
            keyAlias = System.getenv("LUMEN_KEYALIAS") ?: "lumen"
            keyPassword = System.getenv("LUMEN_KEYPASS")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    packaging { jniLibs.useLegacyPackaging = true }
    buildFeatures { compose = true }
    flavorDimensions += "engine"
    productFlavors {
        create("full") { dimension = "engine"; versionNameSuffix = "-full" }
        create("lite") { dimension = "engine"; versionNameSuffix = "-lite" }
    }
}

dependencies {
    // 内核
    implementation("org.mozilla.geckoview:geckoview-arm64-v8a:161.0.20261130185826")

    // UI
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.compose.material3:material3")
    implementation("com.miuix:miuix:0.9.5")
    implementation("io.coil-kt.coil3:coil-compose:3.6.3")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.6.3")
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // 网络与下载
    implementation("com.squareup.okhttp3:okhttp:5.1.0")
    implementation("com.squareup.okio:okio:3.10.2")
    implementation("commons-net:commons-net:3.11.1")
    implementation("com.frostwire:jlibtorrent-android:2.1.3.0")

    // 解析与嗅探
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.5.1")
    implementation("androidx.media3:media3-transformer:1.5.1")
    implementation("org.jsoup:jsoup:1.24.1")
    implementation("org.nanohttpd:nanohttpd:2.3.1")

    // 文档
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")
    implementation("org.readium.kotlin-toolkit:readium-shared:3.4.0")
    implementation("org.readium.kotlin-toolkit:readium-streamer:3.4.0")
    implementation("org.readium.kotlin-toolkit:readium-navigator:3.4.0")
    implementation("io.noties:markwon:4.6.2")

    // 存储 / 架构
    implementation("androidx.room:room-runtime:2.7.1")
    implementation("androidx.room:room-ktx:2.7.1")
    ksp("androidx.room:room-compiler:2.7.1")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")
    implementation("org.yaml:snakeyaml:2.2")

    // DI / 日志 / 后台
    implementation("com.google.dagger:hilt-android:2.52")
    ksp("com.google.dagger:hilt-compiler:2.52")
    implementation("com.jakewharton.timber:timber:5.0.1")
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    // 仅 full flavor
    fullImplementation("com.chaquo:python:17.0.0")

    // 测试
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.3")
    testImplementation("org.robolectric:robolectric:4.14")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
```

**注意**：GeckoView 版本必须和锁死的 161 一致；`jlibtorrent-android:2.1.3.0` 是单 AAR 含 arm64；Chaquot 仅 full flavor 引入，lite flavor 不带 CPython。

### 19.2 GeckoView 关键 API 落点

**（1）打印 / 导出 PDF —— GeckoView 原生就有**

```kotlin
// GeckoSession 161 已有 saveAsPdf()，v103 加入
fun exportCurrentPageAsPdf(session: GeckoSession): Flow<Result<File>> = callbackFlow {
    val result: GeckoResult<InputStream> = session.saveAsPdf()
    result.accept { stream ->
        val out = File(cacheDir, "page-${System.currentTimeMillis()}.pdf")
        out.outputStream().use { stream.copyTo(it) }
        trySend(Result.success(out))
        close()
    }
    result.exception { e -> trySend(Result.failure(e)); close() }
    awaitClose()
}
```

如果 161 的 `saveAsPdf()` 不给分页控制/页眉页脚，就退回 **5.12.6 的 PdfBox 阅读版**；这条已在文档里定为双路径。

**（2）扩展安装 / AMO WebAPI**

```kotlin
// 打开 mozAddonManager，让 AMO 页面能渲染“添加到 Firefox”
GeckoRuntimeSettings.Builder()
    .extensionsWebAPIEnabled(true)          // 关键开关
    .aboutConfigEnabled(true)
    .consoleOutput(true)
    .build()

// 本地 XPI 导入
val ext: WebExtension = runtime.webExtensionController.install(
    "file:///path/to/ext.xpi",
    WebExtensionController.INSTALLATION_METHOD_FROM_FILE
)

// 安装确认弹窗
session.promptDelegate = object : GeckoSession.PromptDelegate {
    override fun onInstallPromptRequest(session: GeckoSession, prompt: InstallPrompt): GeckoResult<PromptResponse> {
        // 展示权限列表，用户同意后返回 Allow
    }
}
```

**（3）媒体嗅探 —— WebRequest + 注入 JS**

```kotlin
// 网络层：抓 Content-Type 命中 video/* / audio/* / m3u8 / mpd
runtime.webRequestController.onRequest { request, response ->
    val ct = response?.contentType ?: return@onRequest
    if (ct.startsWith("video/") || ct.startsWith("audio/")
        || request.uri.endsWith(".m3u8") || request.uri.endsWith(".mpd")) {
        mediaSniffer.add(MediaCandidate(uri = request.uri, mime = ct, source = "network"))
    }
}

// DOM 层：注入 JS 抓 <video>/<source>/MSE
session.evaluateJS("""
    (() => {
      const out = [];
      document.querySelectorAll('video, audio, source').forEach(e => {
        if (e.src) out.push({url: e.src, tag: e.tagName, type: e.type || ''});
      });
      performance.getEntriesByType('resource').forEach(e => {
        if (/\\.(mp4|m3u8|mpd|webm|mp3)(\\?|$)/.test(e.name)) out.push({url: e.name, tag: 'perf'});
      });
      return JSON.stringify(out);
    })()
""") { json -> /* 解析进 MediaCandidate */ }
```

**（4）长按上下文菜单**

```kotlin
session.contentDelegate = object : GeckoSession.ContentDelegate {
    override fun onContextMenu(
        session: GeckoSession,
        screenX: Int, screenY: Int,
        element: GeckoSession.ContentDelegate.ContextElement
    ) {
        // element.type: IMAGE / VIDEO / AUDIO / LINK / NONE
        // element.linkUri / element.srcUri 拿到目标
        // 弹原生菜单：复制链接 / 新标签打开 / 下载 / 抓取正文
    }
    override fun onShowDynamicToolbar(session: GeckoSession) { /* 工具栏收起 */ }
    override fun onHideDynamicToolbar(session: GeckoSession) { /* 工具栏展开 */ }
}
```

### 19.3 核心数据模型

```kotlin
// 统一媒体候选
data class MediaCandidate(
    val url: String,
    val mime: String? = null,
    val size: Long? = null,
    val durationMs: Long? = null,
    val quality: String? = null,        // "1080p" / "720p" / "audio"
    val hasAudio: Boolean? = null,
    val headers: Map<String, String> = emptyMap(),
    val source: String                  // "network" | "dom" | "mse" | "parser"
)

data class ImageCandidate(
    val url: String,
    val alt: String? = null,
    val width: Int? = null,
    val height: Int? = null,
    val dataUri: Boolean = false
)

// 站点解析器输出
data class ParsedContent(
    val title: String?,
    val author: String?,
    val publishedAt: String?,
    val markdown: String?,              // 文本类
    val media: List<MediaCandidate>,
    val images: List<ImageCandidate>,
    val sourceUrl: String,
    val site: String,
    val extra: Map<String, String> = emptyMap()
)

// 网页抓取的块模型（三种格式共用）
sealed class Block {
    data class Heading(val level: Int, val text: String) : Block()
    data class Paragraph(val runs: List<Run>) : Block()
    data class ListBlock(val ordered: Boolean, val items: List<List<Block>>) : Block()
    data class Code(val language: String?, val code: String) : Block()
    data class Quote(val blocks: List<Block>) : Block()
    data class Table(val header: List<String>, val rows: List<List<String>>) : Block()
    data class Image(val src: String, val alt: String?, val localPath: String? = null) : Block()
    data class Audio(val src: String, val title: String?, val durationMs: Long?) : Block()
    data class Video(val src: String, val poster: String?, val durationMs: Long?) : Block()
    data class Link(val text: String, val href: String) : Block()
    data class Divider(val kind: String = "hr") : Block()
    data class Html(val raw: String) : Block()
}

sealed class Run {
    data class Text(val text: String, val bold: Boolean = false, val italic: Boolean = false) : Run()
    data class Code(val code: String) : Run()
    data class Link(val text: String, val href: String) : Run()
}

data class CapturedDocument(
    val title: String,
    val sourceUrl: String,
    val author: String?,
    val publishedAt: String?,
    val capturedAt: String,             // ISO-8601
    val lang: String?,
    val site: String,
    val blocks: List<Block>,
    val imageMode: ImageMode,           // REMOTE | LOCAL | NONE
    val localImagesDir: String? = null
)

enum class ImageMode { REMOTE, LOCAL, NONE }
```

### 19.4 站点解析器接口与注册表

```kotlin
interface SiteParser {
    val id: String
    fun match(url: String): Boolean
    suspend fun parse(page: PageSnapshot): ParsedContent
}

data class PageSnapshot(
    val finalUrl: String,
    val html: String,
    val title: String?,
    val cookies: String?,
    val headers: Map<String, String>,
    val evaluateJS: (String) -> String?   // 传入 JS，返回 JSON
)

object ParserRegistry {
    private val parsers: List<SiteParser> = listOf(
        DouyinParser(), KuaishouParser(), XiaohongshuParser(), BilibiliParser(),
        WeiboParser(), ZhihuParser(), WechatMpParser(),
        XParser(), RedditParser(), YoutubeParser(), InstagramParser(),
        TiktokParser(), FacebookParser(), VimeoParser(), SoundcloudParser(),
        GenericWebParser()   // 兜底：Readability + 嗅探
    )
    fun find(url: String): SiteParser =
        parsers.firstOrNull { it.match(url) } ?: GenericWebParser()
}
```

### 19.5 导出器接口

```kotlin
interface DocumentExporter {
    val format: String                  // "md" | "pdf" | "docx"
    val mimeType: String
    suspend fun export(doc: CapturedDocument, out: File)
}

class MarkdownExporter : DocumentExporter {
    override val format = "md"
    override val mimeType = "text/markdown"
    // front matter + turndown 输出 + 相对/远程图片
}

class PdfExporter(private val fonts: FontRegistry) : DocumentExporter {
    override val format = "pdf"
    override val mimeType = "application/pdf"
    // PdfBox-Android 排版：A4/Letter、页眉页脚、图片、代码块、表格
}

class DocxExporter : DocumentExporter {
    override val format = "docx"
    override val mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    // 自研 ZIP + OOXML：document.xml / styles.xml / media/
}
```

### 19.6 CI 工作流（真实骨架）

```yaml
# .github/workflows/build.yml
name: Build Release APK
on:
  push: { branches: [main], tags: ['v*'] }
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '17' }
      - uses: android-actions/setup-android@v3
      - run: sdkmanager --install "platforms;android-36" "build-tools;36.0.0"
      - uses: gradle/actions/setup-gradle@v4

      - name: Decode keystore
        run: echo "${{ secrets.LUMEN_KEYSTORE_B64 }}" | base64 -d > /tmp/lumen.jks

      - name: Assemble
        env:
          LUMEN_KEYSTORE: /tmp/lumen.jks
          LUMEN_STOREPASS: ${{ secrets.LUMEN_STOREPASS }}
          LUMEN_KEYALIAS: lumen
          LUMEN_KEYPASS: ${{ secrets.LUMEN_KEYPASS }}
        run: |
          ./gradlew :app:assembleFullRelease :app:assembleLiteRelease \
            --no-daemon --stacktrace

      - name: Verify signature
        run: |
          for apk in app/build/outputs/apk/*/release/*.apk; do
            $ANDROID_HOME/build-tools/36.0.0/apksigner verify --print-certs "$apk"
          done

      - uses: actions/upload-artifact@v4
        with:
          name: lumen-apks
          path: app/build/outputs/apk/*/release/*.apk

# .github/workflows/parser-lab.yml —— 实验解析器，只出报告
name: Parser Lab
on:
  workflow_dispatch:
  pull_request: { paths: ['parser-lab/**'] }
jobs:
  run-lab:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '17' }
      - uses: gradle/actions/setup-gradle@v4
      - run: ./gradlew :parser-lab:run --args="samples/ --out parser-report.json"
      - uses: actions/upload-artifact@v4
        with:
          name: parser-report
          path: |
            parser-report.json
            out/*.md
```

### 19.7 仓库结构（最终）

```
lumen-browser/
├── app/
│   ├── src/main/java/com/lumen/browser/
│   │   ├── browser/     GeckoView 封装、TabManager、SourceViewer、ReaderMode
│   │   ├── extensions/  扩展管理、AMO、权限弹窗、XPI 导入
│   │   ├── converter/   CRX→XPI
│   │   ├── download/    HTTP/BT/FTP、断点续传、任务调度
│   │   ├── parser/      SiteParser、ParserRegistry、16 个站点解析器
│   │   ├── capture/     抓取、Readability/Turndown 桥、图片本地化、导出器
│   │   ├── video/       媒体嗅探、yt-dlp 桥、MediaMuxer 合并
│   │   ├── books/       书架、导入、进度
│   │   ├── pdf/         原生 PDF 查看器、PdfRenderer、PdfBox
│   │   ├── epub/        Readium 封装
│   │   ├── reader/      Markdown 阅读（Markwon）
│   │   ├── files/       文件页、MediaStore
│   │   ├── net/         DoH、IP 测速、镜像探测
│   │   ├── settings/    搜索引擎、UA、主题、下载配置
│   │   └── ui/          Compose 页面
│   ├── src/main/python/ytdlp_bridge.py      # 仅 full
│   ├── src/main/assets/
│   │   ├── web/         marked.min.js / readability.js / turndown.js / turndown-gfm.js / highlight.min.js
│   │   ├── fonts/       NotoSansCJK-Regular.ttf / Bold.ttf / JetBrainsMono-Regular.ttf
│   │   ├── extensions/  预装 XPI（uBlock Origin 等）
│   │   ├── reader/      foliate-js + reader.html
│   │   └── licenses/    每个组件的协议原文
│   ├── src/main/res/    values-*/strings.xml（11 种语言）
│   └── proguard-rules.pro
├── parser-lab/          独立 JVM CLI，App 不依赖
├── tools/               crx2xpi.py / fetch_assets.sh / fonts-subset.py
├── .github/workflows/   build.yml / parser-lab.yml / codeql.yml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml     # 版本统一管理
├── LICENSE              # Apache-2.0
├── NOTICE               # 第三方组件声明
├── SECURITY.md          # 漏洞上报
└── README.md
```

### 19.8 关键类清单（谁负责什么）

| 类 | 职责 | 关键 API |
| --- | --- | --- |
| `BrowserEngine` | GeckoRuntime / Session 生命周期 | `GeckoRuntime.create()` |
| `TabManager` | 标签栈、前后台、恢复 | `GeckoSession` |
| `ExtensionManager` | XPI 安装/启用/禁用 | `WebExtensionController` |
| `MediaSniffer` | 三路候选收集 | `WebRequest` + `evaluateJS` |
| `ParserRegistry` | 站点解析器匹配 | `SiteParser.match()` |
| `VideoDownloader` | 分片下载 + 合并 | `MediaExtractor` / `MediaMuxer` |
| `CaptureController` | 抓取流水线 | Readability + Turndown 桥 |
| `DocumentExporter` | MD / PDF / DOCX | `PdfBox` / 自研 OOXML |
| `BookshelfRepository` | 书架数据 | Room |
| `PdfViewer` | PDF 阅读 | 原生 PdfRenderer + PdfBox |
| `EpubViewer` | EPUB 阅读 | Readium Navigator |
| `DownloadManager` | 任务调度、断点续传 | OkHttp + Room |
| `SettingsRepository` | 偏好 | DataStore |
| `NotificationHelper` | 下载/监控通知 | `NotificationManager` |

### 19.9 体积与性能预算

| 模块 | 预算 | 超了怎么办 |
| --- | --- | --- |
| GeckoView | ~35MB | 单 ABI，不可压缩 |
| jlibtorrent | ~9MB | 可做成可选模块 |
| Compose + Miuix | ~6MB | R8 裁剪 |
| foliate-js（EPUB 等） | ~1.5MB | MIT，纯 JS 模块，按需打包 |
| PDF 渲染 | 0 | 系统 `PdfRenderer`；P1 上 PDFium 约 +4MB |
| PdfBox-Android（可选） | ~2MB | 只做元数据 / 目录解析 |
| CPython + yt-dlp | ~12MB | 仅 full flavor |
| 启动时间 | < 2s（冷启） | GeckoView 预热 |
| 内存（10 标签） | < 400MB | 标签冻结策略 |
| 抓取导出（50 屏页） | < 5s | 流式处理 |

---

## 20. 待确认与待验证清单

分三类：**需要你拍板**、**需要你提供**、**需要我先验证**。

### 20.1 需要你拍板（5 个）

| # | 问题 | 选项 | 我的建议 |
| --- | --- | --- | --- |
| 1 | 仓库名 | `lumen-browser` / 沿用 `GitGo` | `lumen-browser` |
| 2 | CRX 转换器首发形态 | 只做 CLI / CLI + App 内实验入口 / 完整 App 内转换 | 先 CLI |
| 3 | 下载落盘策略 | 全自研多线程 / 全系统 DownloadManager / 混合 | 混合 |
| 4 | 首版是否带 BT | 带（+9MB） / 后续再加 | 带 |
| 5 | 视频引擎范围 | 三路（full 带 Python、lite 不带） / 纯浏览器 / 只出 full | 三路，默认 full |

### 20.2 取舍已定（2026-12-06）

| # | 问题 | 决定 | 说明 |
| --- | --- | --- | --- |
| 6 | NewPipe Extractor（GPL-3.0） | **不用** | 你说“组件不是越多越好，便于维护最好”。YouTube 不做专门组件，靠嗅探 + yt-dlp 兜底，失败就如实提示 |
| 7 | 崩溃上报 | **不做** | 没服务器，不上报。后期如果真要，自己起 ACRA + 自建接收端 |
| 8 | ML Kit（闭源） | **不用** | 改用开源：**ZXing**（Apache-2.0）扫码，OCR 用 **Tesseract**（Apache-2.0）或系统自带文字识别 |
| 9 | 翻译 | **Bergamot 本地为主 + 商业 API 可选** | 见 20.2.1，参考 Firefox for Android 的做法 |
| 10 | DuckDuckGo Tracker Radar | **不用** | 数据 CC BY-NC-SA 非商用，改用 EasyList / EasyPrivacy |
| 11 | uBlock Origin 预装 XPI | **预装** | 独立 GPL-3.0 扩展，不链代码，是卖点 |
| 12 | 视频引擎 | **轻量三路**：嗅探 + 原生 Kotlin 解析器 为主，yt-dlp 仅 full flavor | 移动端优先轻量；lite 不带 Python |
| 13 | YouTube 专项组件 | **不做** | 靠嗅探 + yt-dlp，不为单一站点加组件 |
| 14 | 电子书渲染（EPUB/MOBI/AZW3/FB2/CBZ） | **foliate-js（MIT），跑在 GeckoView 内部页** | 见 20.2.2；Readium 降为备选 |
| 15 | PDF 渲染 | **原生 `PdfRenderer` 为主，PDFium 做 P1 文本层** | PDF.js 砍掉，省约 8MB 且更快 |

### 20.2.1 翻译方案：抄 Firefox 作业（Bergamot）

**Firefox for Android 是怎么做的**：内置 Bergamot 翻译引擎（MPL-2.0，欧洲多所大学 + Mozilla 联合开发），**完全在手机本地跑**，文字不发到云端；语言包按需下载，下载完离线可用；FF 126 上 Android，2025 年 8 月加了中日韩。

**我们直接抄这套**：

- **主方案**：Bergamot（MPL-2.0，跟 Apache-2.0 兼容）+ Firefox Translations 的语言包（也是 MPL-2.0），在 GeckoView 里跑 WASM；
- 交互照 FF：进页面自动检测语言 → 工具栏弹翻译图标 → 选目标语言 → 整页翻译 / 显示原文；
- **不需要服务器**，不上传文本，符合你“咱们自己没有服务器翻译”的前提；
- **兜底（可选）**：用户自己填 DeepL / Google Translate API Key，作为高质量云翻译选项，默认不开启；
- **不推荐装翻译插件当主方案**：插件翻译质量参差、可能上传数据、更新不受控；我们内置 Bergamot 才是“浏览器该有的翻译”。

成本：Bergamot WASM 约 4–8MB + 语言包按需下载（每个语言对 20–40MB）。比 CPython + yt-dlp 轻，且和 GeckoView 是同一血统。

> 这条完美契合你说的“参考其他浏览器怎么做、用最好的方案、自己没服务器”。

### 20.2.2 阅读器渲染：为什么是 foliate-js + 原生 PDF

**结论**：电子书用 foliate-js 跑在 GeckoView 里，PDF 用系统 `PdfRenderer`。

**为什么这条路成立**：

- 我们本来就是浏览器，GeckoView 是最不缺的东西；把阅读器做成"内部网页"，等于白捡一个排版引擎，不用再塞一个原生渲染库；
- foliate-js 是 MIT，跟 Apache-2.0 兼容，可打包、可改；
- 一套引擎覆盖 EPUB / MOBI / AZW3 / FB2 / CBZ 五种格式，书架不用为格式写五套分支；
- 它已经有 CFI 定位、批注层、全文搜索、脚注、TTS 这些"读书人要的东西"，自己从零写至少两个月；
- Readest（27k stars）已经证明"JS 渲染 + 安卓 WebView"能做成产品，但它跑的是 Chromium WebView，我们是 GeckoView，必须自己实测。

**必须防的坑**：

1. `asset://` 不是安全上下文 → Web Crypto 拿不到，字体去混淆会失败。**对策**：一律走 `http://127.0.0.1`，不用 `asset://` 直开。
2. ES module 与 Worker 的加载路径 → 用本地 HTTP 服务托管整目录，路径就是普通相对路径，最省心。
3. foliate-js 没有正式版本 → 固定 commit，升级当一次小型重构来对待，不跟着 main 跑。
4. Readest 的代码不能看不能抄（AGPL-3.0 有传染性），只参考它的产品形态与交互。

**POC 验收标准（M8 第一天）**：

| # | 验证项 | 通过标准 |
| --- | --- | --- |
| 1 | 打开 EPUB | 10MB 小说 3 秒内出首页 |
| 2 | 目录 | 点章节能跳到正确位置，CFI 不串 |
| 3 | 翻页 | 连续翻 50 页不卡顿、不白屏 |
| 4 | 进度 | 退出重进能回到上次位置 |

四项全过 → 正式采用；任一项不过 → 切 Readium，接口层已经按 `BookRenderer` 抽象，替换成本可控。

### 20.3 需要你提供的（3 个）

| # | 需要什么 | 用来干嘛 |
| --- | --- | --- |
| 12 | **GitHub 账号 / 组织名** | 建仓库、配 Actions Secrets |
| 13 | **测试设备清单**（机型 / Android 版本） | 测试计划里写兼容矩阵 |
| 14 | **是否要我把签名手册也翻译成英文** | 海外协作者看不懂中文的话 |

### 20.4 我需要先验证的（8 个，不依赖你）

| # | 项 | 怎么验 | 风险 |
| --- | --- | --- | --- |
| 15 | GeckoView 161 的 `saveAsPdf()` 是否给分页/页眉页脚 | 写个最小 demo 跑一次 | 不支持就退 PdfBox 阅读版 |
| 16 | `extensionsWebAPIEnabled(true)` 在 161 是否真的能装 AMO 扩展 | 装 uBlock Origin 实测 | 不行就要改用本地 XPI |
| 17 | Chaquot 能否在 lite flavor 彻底剥离 Python | 两个 flavor 各编一次看体积 | 不行就拆独立 module |
| 18 | `WebRequest` 在 GeckoView 能否抓到 `video/*` Content-Type | 实测 X / Reddit | 抓不到就退 JS 注入 |
| 19 | Readium 3.4 在 Compose 下是否稳定 | 跑 EPUB2/3/FXL 样本 | 不稳就用旧版 EpubNavigatorFragment |
| 20 | PdfBox-Android 在 Android 14+ 上字体嵌入是否正常 | 中文 PDF 试生成 | 有问题就字体子集化 |
| 21 | 自研 OOXML 的 DOCX 在 Word/WPS/LibreOffice 三方都能开 | CI 跑 LibreOffice 转 PDF | 不行就降级用 XDocReport |
| 22 | GitHub Actions 标准 runner 磁盘是否够（GeckoView + 依赖） | 先跑一次 M0 | 不够就申请更大 runner |

### 20.5 顺手能帮你找的（你说可以帮）

| # | 缺什么 | 我先列个方向，你去找 |
| --- | --- | --- |
| 23 | **国内平台解析器的逆向资料** | 抖音 `_ROUTER_DATA`、B 站 WBI 签名、X 访客 token 的最新稳定做法 |
| 24 | **X / Instagram 反爬绕过的开源实现** | 看 Grayjay、NewPipe、Seal 怎么处理的（仅参考不抄码） |
| 25 | **GeckoView 161 的 WebExtension API 完整清单** | Mozilla 文档不全，需要 javap 反查 AAR |
| 26 | **11 种语言的母语校对者** | 尤其阿拉伯语（RTL）和俄语 |
| 27 | **Noto Sans CJK 子集化工具** | 只打包常用 3500 字 + 标点，能省一半体积 |
| 28 | **iOS 27 Safari 的更多细节截图** | 做 UI 对标时缺参考图 |

---

## 21. 下一步（2026-12-06 v0.8.5 重排）

**第一步：0.3.1 —— 视觉骨架重做 + 第一帧修复（当前主线）**

1. **先出设计稿**：起始页、浏览页（含顶部地址栏 + 底部工具栏）、面板与菜单，各出 2–3 个方向，你挑一版。
2. **按定稿重画界面骨架**，不是继续贴组件：顶部地址栏做成 Safari 那种可收起的搜索胶囊（域名优先、发丝进度条），底部一条真正看得见的胶囊（有底、有投影、组间有分隔），起始页换壁纸底 + 分组卡片 + 书签网格，骨架屏改成更像真实网页的排布。
3. **配色一次定死**：全套走 mochi 的取色（种子色＝流光青），Material 只作为存量组件的兜底层，不再让默认紫漏出来。
4. **修第一帧**：优先试配置文件改桌面回退宽度；同时把"揭幕"改成等视口稳定，而不是死等 450ms。
5. 出包真机验收，重点看：百度百科还放不放大字、底栏到底有没有"胶囊感"。

**0.3.1 并行插入：开发者工具 + 数据管理（你临时加的）**

- 运行日志页、网络请求调试、网络日志页、备份与恢复，四块一并进 0.3.1，见第 27 节。
- 理由：这四块都是"独立页面 + 独立数据"，不碰底栏和网页渲染，跟视觉改造不打架，一起出包省一轮验收。

**第二步：0.3.2 —— Markdown 读 + 写**

- 阅读：导入 `.md` 进书架，跟 EPUB 同一个入口，正文用 Markdown 渲染器，mermaid 走 pele.run，代码块带高亮。
- 编辑：cherry-markdown 做内置编辑页（本地服务 + 内核里跑），新建/打开/保存都进书架。
- 先不做云同步、不做协同。

**第三步：0.4.0 —— 功能密度（按 Via/Median 清单挑实用的，不贪多）**

- URL 清洗、资源嗅探下载、离线阅读、广告过滤（EasyList）、本地密码库（M11 方案已有）；
- 中文字体锁定（5.14，P0）顺带在这一版收掉：`font.language.group` + 系统字体指派。
- 之后再排 M2 扩展系统 / M3 下载器 / M7 解析器 / M8 书架扩展 / M9 翻译 / M10 抓取导出。

**历史里程碑（M0–M10 原计划，已大部分完成或顺延）**：M0/M1 已完成（0.1.0–0.3.0）；M2–M10 按第三步往后排。每完成一块就出一个 release APK，文件名用中文。

---

## 22. 当前代码状态（2026-12-06）

### 22.1 已落地的文件

工程根：`GitGo/`（GitHub 仓库名 `lumen-browser`）

```
GitGo/
├── .gitignore                          # 已排除 keystore/ *.jks
├── .github/workflows/build.yml         # CI：只出 release
├── build.gradle.kts
├── settings.gradle.kts                 # rootProject.name 待改成 lumen-browser
├── gradle.properties
├── gradle/libs.versions.toml           # 45 个依赖版本集中管理
├── keystore/release.jks                # 本地签名，.gitignore 已挡
├── app/
│   ├── build.gradle.kts                # full/lite flavor + R8 + 三方案签名 + SO 压缩
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/lumen/browser/
│       │   ├── MainActivity.kt
│       │   ├── Net.kt
│       │   ├── core/
│       │   │   ├── Models.kt           # 全领域模型
│       │   │   ├── crx/
│       │   │   │   ├── CrxToXpi.kt     # 转换器主入口 + 容器剥离 + 报告
│       │   │   │   ├── ManifestMapper.kt  # MV3→MV2 字段映射
│       │   │   │   ├── JsApiMapper.kt     # chrome.* → browser.*
│       │   │   │   └── Crx3Proto.kt       # CRX3 protobuf 公钥提取
│       │   │   └── parser/
│       │   │       ├── SiteParserRegistry.kt  # 路由 + 三层兜底
│       │   │       └── SiteParsers.kt         # 抖音/B站/X/通用嗅探
│       └── res/...
```

### 22.2 关键实现要点

**CRX→XPI 转换器**（`core/crx/`）：

- **容器剥离**：CRX2 走 `pubKeyLen/sigLen` 双长度头，CRX3 走 `headerSize` + protobuf；只取公钥不验签；
- **manifest 映射**：MV3→MV2，`background.service_worker`→`background.scripts`、`host_permissions`→`permissions`、`action`→`browser_action`、`web_accessible_resources` 格式归一，补 `browser_specific_settings.gecko.id`；
- **JS 重写**：只做 `chrome.*` 前缀的保守替换（带单词边界），遇 `chrome.debugger`/`chrome.tabCapture` 等无 Firefox 对应 API 直接标 C 级；检测 callback 写法提示人工改 Promise；
- **扩展 ID**：优先用 manifest 里的 `browser_specific_settings.gecko.id`，否则用 CRX 公钥 SHA-256 前 16 字节派生 `<hex>@crx2xpi.lumen`，保证同 CRX 多次转换 ID 稳定；
- **A/B/C 分级**：A=只用 `browser.*` 或纯声明式；B=有 `chrome.*` 替换痕迹；C=有 Service Worker / Native Messaging / `chrome.debugger`。

**解析器**（`core/parser/`）：

- `SiteParserRegistry` 按 host 最长后缀路由，没匹配走 `GenericMediaParser` 兜底；
- `DouyinParser`（A 级）：短链展开 → `RENDER_DATA` → 视频/图集直链；
- `XParser`（B 级）：走 fxtwitter/vxtwitter 开源镜像直接出 JSON，省掉 guest token；
- `BilibiliParser`（B 级）：WBI 签名未实现，先返回骨架，标注待补；
- `GenericMediaParser`（B 级）：jsoup 抓 `<video>` / `<audio>` / `og:video`。

**构建**：

- `full` flavor：Chaquopy + CPython + yt-dlp；`lite` flavor（默认）：不带 Python，纯 Kotlin；
- R8 + `shrinkResources` + `jniLibs.useLegacyPackaging = true`（SO 压缩）；
- 签名从 `KEYSTORE_PATH` / `KEYSTORE_PASSWORD` / `KEY_ALIAS` / `KEY_PASSWORD` 环境变量读，v1/v2/v3 全开、v4 关；
- `resourceConfigurations` 限定 11 种语言。

### 22.3 还差什么

| # | 缺口 | 影响 | 谁来做 |
| --- | --- | --- | --- |
| 1 | **0.2.8 真机验证未完成** | 白屏/FOUC 修复不能算收尾 | **你装包验收** |
| 2 | mochi 组件库接入 + UI 重做（0.3.0） | 观感还是 Demo 级 | 我 |
| 3 | 中文字体锁定（5.14，P0） | 中文发虚/混日文字形 | 我（从火狐仓库找线索） |
| 4 | 屏幕旋转丢标签 | 转屏后标签页全丢 | 我（TabManager 迁 ViewModel） |
| 5 | B 站 WBI 签名未实现 | B 站解析不出直链 | 我 |
| 6 | parser-lab 模块未建 | 实验解析器没地方放 | 我 |
| 7 | foliate-js / Bergamot 资源未打包 | 阅读 / 翻译没东西跑 | 我 |
| 8 | 开发文档 v0.8.3 未同步飞书 | 线上版本滞后 | 我（待你确认要不要同步） |

### 22.4 数据层现状（v0.9.4 更新）

- **0.3.0 及以前**：书签、历史、自定义搜索引擎各存一个 JSON 文件，设置存 SharedPreferences，运行日志和网络日志只在内存。
- **0.3.1 起**：全部换进 Room/SQLite，一个 `lumen.db` 六张表（见第 28 节）；旧 JSON 首次启动自动迁移，原文件改名留底。
- **网页缓存**：由 GeckoView 内核自己管（磁盘 + 内存，默认开启），不属于业务数据，也不进备份；清理入口排 0.3.2。

历史问题已清零：GitHub 授权（改走 gh CLI + PAT）、仓库/CI/Secrets/签名/GeckoView 接入/多语言资源全部就位。0.3.0-alpha01 已出包（mochi 依赖 + 胶囊工具栏 + 融球菜单 + 骨架屏），CI 47630910189 一次编译通过，证明 mochi 0.3.0 与本工程 Kotlin 2.4.21 / AGP 9.5.3 / Compose BOM 2026.12.00 二进制兼容。**当前硬卡点**：0.3.0 真机验收＝视觉不合格（原因见 23.1），转入 0.3.1 重做。

---

## 23. 0.3.1 视觉方案（v0.8.6 · 待你审）

### 23.0 这份方案从哪来

三个来源，按优先级排：

1. **你给的四张 mochi Demo 截图**——导航栏设置页、带图大卡片、底部面板、标签栏。这四张基本把要的样子讲完了，我的活是把它们翻译成浏览器的界面。
2. **Safari 的真实结构**——满屏网页、浮动地址条、右下角标签页、卡片式标签预览、从底上升的面板。
3. **我们自己的硬约束**——网页是 GeckoView 的原生渲染面，不能被录进离屏图层做玻璃取样。这条不能破，破了会崩。

每条规格后面我都写了"为什么"，你审的时候觉得哪条多余，直接砍。

### 23.1 上一版为什么难看（复盘，不再犯）

1. **只换容器，不换骨架**。底栏从五个图标换成 mochi 的工具栏，但页面结构（常驻顶栏、白底列表、整页面板）一行没动。组件是新的，骨架是旧的，拼起来更怪。
2. **配色只填了一半**。`lightColorScheme` 没写的槽位会回落到 Material 默认紫，于是出现淡紫胶囊压青色标题这种对撞。
3. **白胶囊压白底**。mochi 的按钮组在没有玻璃取样时会回退成纯色胶囊，颜色取自页面底色——而起始页底色也是它，等于看不见。

### 23.2 五条总原则

1. **先定骨架，再贴组件**。每块界面先把"哪里是底、哪里浮、分几层"画清楚，再选组件。
2. **一个界面只有一个"底"**。网页是一个底，起始页是一个底，抽屉是一个底；不允许三层底色叠在一起。
3. **玻璃只用在自家界面**。起始页、抽屉、菜单、弹窗可以真玻璃；压在网页上的东西一律纯色胶囊。
4. **能点的地方必须有回弹**。按下缩放、松手弹回、可打断，不许有"点了没反应"的死块。
5. **颜色只有一个来源**。全部走 mochi 主题（种子色 `#0E7C86`），Material 只做存量组件兜底，默认紫不许再出现。

### 23.3 底栏：悬浮胶囊 + 独立圆钮（本次重点）

**结构**

```
        ┌────────────────────────────┐        ╭──────╮
        │   ‹     ›     ☆     ⋯      │        │  ②   │
        └────────────────────────────┘        ╰──────╯
              主胶囊（四个按钮）                标签页圆钮
```

- 左边一个胶囊，装四个：**后退、前进、书签、菜单**。
- 右边隔开 8dp 一个**独立圆钮**：**标签页**，右上角红色数字角标。
- 为什么这么分：Safari 的右下角本来就是标签页；菜单放胶囊最右，不用再单开一个钮，也不占位置。

**尺寸**

| 项 | 值 |
|---|---|
| 胶囊高度 | 56dp |
| 胶囊圆角 | 28dp（连续曲率，不是普通圆角） |
| 胶囊左右边距 | 16dp |
| 距屏幕底部 | 8dp + 系统导航条安全区 |
| 胶囊与圆钮间距 | 8dp |
| 圆钮直径 | 56dp |
| 图标尺寸 | 24dp（线性，Ionicons） |
| 选中块 | 44×44，圆角 22 |
| 选中项文字 | 11sp，只在选中时出现 |

**四种状态**

1. **未选中**：只有图标，颜色是次要文字色。
2. **选中**（标签页圆钮按下、或当前在某个界面）：底下鼓出一块 44×44 的圆角块，图标和 11sp 文字一起变成强调色。文字只给选中项，其余不显示——就是 Demo 里"仅选中显示标签"那个开关表达的意思。
3. **不可用**（比如没有后退历史）：整体 30% 透明，点击无反应。
4. **按下**：缩到 0.96，松手弹回，配一次轻触感。

**角标**

直径 18dp，压在圆钮右上角（往外偏 2dp），红底 `#FF3B30` 白字 11sp，超过 99 显示 `99+`。

**动效**

- 指示块跟着手指位移，速度越快形变越明显（弹簧，可打断）。
- 切换按钮时指示块从旧位置滑到新位置，不瞬跳。

**降级**

网页区域不能做玻璃取样，所以底栏用**纯色胶囊**（浅色下接近白、深色下深灰），投影很淡。形变、回弹、触感全在，只少一层模糊。这是硬约束，不是省事。

**全屏浏览模式（你点名的，照 Safari"隐藏工具栏"做）**

- 入口：菜单 → "隐藏工具栏"；退出：轻点屏幕底部任意处，顶栏和底栏一起滑回来。
- 进入后：地址栏、底栏、进度条全隐，状态栏透明沉浸，只剩网页。
- 滚动时顶栏底栏自动收起/唤出也归这块管（v0.4 随手势一起）；v1 先做"手动进全屏 + 点底部唤回"。

**这一版先不做的事**

- **随滚动收起**：需要把网页滚动位置从内核回传到 Compose，做不好会抖。v1 固定常驻，v2 再和下拉刷新一起做。
- **按住滑选切换**：底栏只有四个按钮，滑选意义不大，先不做。

### 23.4 面板：从底部升起的抽屉（不是整页覆盖）

**为什么改**：现在点设置，整页被盖住，像跳到了另一个 App。iOS 的做法是网页还在后面，只是压暗、缩小、变圆角。

**规格**

- 组件：`MochiSheet`，停靠点两档：半屏（Medium）、全屏（Large）。设置/书签/历史/标签页从半屏起，关于页只有全屏。
- 顶部一根把手（grabber），往下拖能关，往上拖能拉满。
- 拉满时背后的网页缩到 0.94、顶部退回状态栏下、四角变圆，后面露黑底。
- 面板圆角 26dp，底色比页面底略亮一档。

**头部**

- 左：圆形关闭键，44dp 白底圆，中间一个 ✕。
- 中：标题居中，17sp 半粗。
- 右：圆形确认键，44dp 实心圆，中间一个 ✓。**只在需要"确认"的场景出现**（比如添加自定义搜索引擎），普通面板这里空着。
- 为什么用圆钮：这是 iOS 弹层的标志性细节，用文字按钮立刻就不像了。

**内容**

- 分组卡片：圆角 26，行高 ≥52，行间 0.5dp 细线（左端对齐文字起点）。
- 行首图标：28×28 圆角色块，里面白色线性图标。
- 行尾：值文字（15sp 次要色）＋ 淡灰箭头；开关是绿色胶囊；数字用步进器。
- 分组标题：17sp 半粗、次要色，缩进 16。
- 组下方说明：13sp 次要色，缩进 16。
- 面板底部留 24dp 空白，不贴边。

**五个面板各放什么（请重点审这一节）**

| 面板 | 停靠 | 内容 |
|---|---|---|
| 设置 | 半屏→全屏 | 搜索设置胶囊；搜索引擎（单选，选中打勾，自定义项带删除）；添加自定义引擎（弹确认圆钮）；重定向保护（三选一）；高级（跳数上限步进器、解包追踪开关）；每组下方一行灰字说明 |
| 书签 | 半屏→全屏 | 分组卡片，每行：图标块＋标题＋域名＋箭头，行尾垃圾桶；空的时候一行"还没有书签" |
| 历史 | 半屏→全屏 | 同上，头部右侧一个"清除"圆钮 |
| 标签页 | 半屏→全屏 | 见 23.6，卡片网格 |
| 菜单 | 半屏 | 三组行：浏览（新标签、新无痕标签、分享、复制链接）、页面（页面内查找、请求桌面网站、下载）、应用（设置、关于）；底部一行版本号灰字 |
| 关于 | 只有全屏 | 见 23.7 |

### 23.5 起始页

从上到下：

1. **大标题**：`Lumen`，34sp 半粗，左下对齐，上方留出状态栏。
2. **搜索胶囊**：高 52，圆角 26，浅灰底，左边放大镜，占位文字"搜索或输入网址"。点一下变成可输入的搜索条（复用顶部地址栏那套输入逻辑）。
3. **书签区**：小标题"书签"，下面**两列卡片**——每张卡片圆角 26，浅色底，中间一个 28dp 的站点首字母色块，底部一行名字（13sp，单行省略）。没有书签时显示一行虚线提示。
4. **最近访问**：小标题"最近"，下面一张分组卡片，每行＝图标块＋标题＋域名＋箭头，最多 6 行。
5. **底部**：给底栏让出 96dp 空间，不遮挡。

底色用浅灰（`groupedBackground`），不是纯白——纯白会让卡片和背景糊在一起，这是上一版显得"空"的原因之一。

### 23.6 标签页：卡片预览

- 两列网格，卡片比例 3:4，圆角 26，白底。
- 卡片上 2/3 是预览区，下 1/3 压一条半透明信息栏：标题（15sp，单行）＋ 域名（13sp，次要色）。
- 当前标签：卡片外圈加 2dp 强调色描边。
- 卡片右上角一个小圆形 ✕，用来关闭。
- 第一张固定是"新建标签页"的空卡片，中间一个 ＋。
- **预览图说明**：真正的网页缩略图要调用内核截屏接口，这一版先不做，预览区用**站点首字母的渐变色块**顶上；接口接通后无缝换成真截图（v0.4）。

**标签数量：改成"休眠制"，上限几百个（照 Edge）**

Edge 安卓能开几百个标签，靠的不是内存大，是**休眠**：只给眼前几个标签真开内核，其他全"睡着"，只留网址、标题、滚动位置这点数据。我们照做：

| 项 | 规矩 |
|---|---|
| 上限 | **500 个**（够用一辈子）；超过不让新开，提示先关几个 |
| 活跃内核 | 同时最多 **8 个**真开 GeckoSession（当前 + 最近用的） |
| 休眠 | 超出的自动休眠：只存网址/标题/滚动位置/预览色块，内核全关，占内存约几 KB |
| 唤醒 | 点开休眠标签 → 重新加载，标题网址秒显示、页面 1 秒内出来（加"正在恢复"骨架） |
| 不休眠 | 当前标签、正在播放音视频的标签、正在下载的标签 |
| 关闭 | 超 500 提示；用户可自己关。不再自动杀最老的标签——自动关别人开的页很烦 |

为什么不再自动关：老逻辑"超 12 关最老的"会静默丢页面，用户骂的就是这种。宁可休眠，不许偷关。

### 23.7 关于页

- 只有全屏一档，从底升起。
- 顶部：App 图标 104dp、`Lumen` 34sp 半粗、`流光` 17sp 强调色、一句副标题 13sp 灰、版本号 13sp 灰。
- 第一组"信息"：版本、内核（GeckoView 版本号）、包名、开源协议。
- 第二组"开源组件"：mochi-compose、GeckoView、Ionicons、Jetpack Compose，各带一句说明。
- 底部一行灰字：以 Apache-2.0 开源。

### 23.8 配色与字号（定死，不再改）

| 用途 | 值 |
|---|---|
| 种子色 | `#0E7C86`（流光青） |
| 页面底 | 浅灰分组底（浅色 `#F2F2F7` 附近，深色 `#000` 附近） |
| 卡片底 | 浅色纯白，深色 `#1C1C1E` |
| 选中/强调 | 主题 primary |
| 危险 | 系统红 |
| 大标题 | 34sp 半粗 |
| 行标题 | 17sp 常规 |
| 副标题 | 15sp |
| 脚注/说明 | 13sp |

所有颜色从 `MochiTheme.colorScheme` 取，Material 主题只在旧组件里兜底，新写的界面一律不许直接引 `MaterialTheme.colorScheme`。

### 23.9 百度百科"大字＋背景放大"（与视觉同版修）

**结论**：不是百度的问题。GeckoView 对没写 viewport 的页面按 980 CSS 像素的桌面视口排版（Chrome、Edge 同样是 980）。差别在第一帧的缩放：Chrome 在首绘前就算好"屏宽÷980"，我们首绘时还是 1.0 倍，于是把 980 宽页面的左上角放大给你看，等内核算完再缩回去。火狐自己早年也是这个毛病（Bugzilla 799530）。

**修法（两条一起上）**

1. 用 `GeckoRuntimeSettings.Builder.configFilePath()` 读一份内核配置，把桌面回退宽度设成屏幕宽度，让"第一帧"和"最终帧"是同一个宽度。**待验证**：`browser.viewport.desktopWidth` 这个老开关在 161 版内核上还认不认，先做实验包。
2. 揭幕时机从"首绘+450ms"改成"首绘后等视口稳定或页面停止加载，两者取先到"。

**不做**：把内核宽度改成 380。那会让所有老站点按 380 排版，宽表格横向溢出，比现在更糟。

### 23.10 Markdown（0.3.2，先立个项）

- 阅读：`.md` 当书进书架，走 EPUB 同一个导入入口；标题、列表、表格、代码块、引用都吃；代码块里识别 ```mermaid 交给 pele.run 渲图，失败退回显示源码。
- 编辑：`Tencent/cherry-markdown` 做内置编辑页（本地服务托管、内核里跑），新建/打开/保存回书架。
- 这一版不做云同步、不做协同。

### 23.11 验收清单（做完你照这个挑刺）

1. 底栏是不是一个浮起来的胶囊，而不是一条灰带？
2. 选中项有没有鼓出的圆角块和文字？
3. 标签页圆钮有没有红色数字角标？
4. 点设置是不是从底下升起来，网页还在后面、变暗变小？
5. 抽屉顶上有没有把手，能不能拖到全屏？
6. 抽屉头部是不是"左圆叉、中标题、右圆勾"？
7. 设置里的行是不是分组卡片、带彩色图标块和淡灰箭头？
8. 关于页是不是图标＋名字＋版本居中，下面是卡片，而不是弹窗？
9. 起始页是不是浅灰底＋卡片，而不是纯白一列字？
10. 打开百度百科，第一眼还会不会看到被放大的大字？

### 23.12 排期与风险

| 步骤 | 内容 | 预计 |
|---|---|---|
| 1 | 底栏换成悬浮胶囊＋圆钮，菜单改成抽屉（先只动壳子，出包给你看手感） | 一轮 |
| 2 | 抽屉框架 + 设置页 + 关于页 + 菜单项接线（分享/复制/查找/桌面版） | 一轮 |
| 3 | 起始页 + 书签/历史/标签页 | 一轮 |
| 4 | 五个功能洞接线：下载、上传、权限、全屏视频、新窗口（见第 24 节清单对应项） | 与 2、3 并行，多一轮 |
| 5 | 第一帧修复实验包（内核配置 + 揭幕时机） | 并行 |

**风险**

- 抽屉压着 GeckoView 时，背后的"缩小变卡片"效果可能因为原生渲染面参与不了变换而失效；保底方案是只压暗、不缩小。
- 标签页卡片缩略图这一版做不了真截图，先用色块。
- `MochiTabBar` 的玻璃版本不能用在网页上，只能用纯色版；纯色版的投影和层次要单独调，不然会显得平。

**这一版明确不做**：随滚动收起底栏、下拉刷新、标签页真缩略图、Markdown、云同步、扩展、阅读模式、PDF、自动填充（后四项排 0.4，见第 24.12 节）。

### 23.13 组件总纲：能接管的界面，一律 mochi（v0.9.8 立）

**铁律一句话：只要这块界面是我们画的，就必须是 mochi（iOS 26）的皮。Material 默认控件不许直接上屏。**

包括但不限于：地址栏、起始页、标签页、书签、历史、设置、关于、下载、日志、开发者工具、备份、错误页、空状态、Toast、对话框、底部抽屉、长按菜单、权限弹窗、进度提示。

**现有 Material 残留清点（0.3.0 代码里真实存在的）**：

| 位置 | 现在用的 | 换成 |
| --- | --- | --- |
| 顶部地址栏 | `Surface` + `BasicTextField` + `IconButton` | `MochiSearchBar` / 自绘胶囊 + `MochiIonicon` |
| 关于弹窗 | `AlertDialog` | `MochiDialog` / 居中卡片 |
| 设置页输入框 | `OutlinedTextField` | `MochiListRow` 内联编辑 / `MochiSearchBar` 风格输入 |
| 设置页开关 | Material `Switch` | `MochiSwitch`（绿色那套） |
| 设置页单选 | `RadioButton` + `TextButton` | `MochiListRow` + 右侧勾 |
| 页面加载进度 | `LinearProgressIndicator` | 自绘 2dp 细条，色走 `MochiTheme.colorScheme.primary` |
| 提示 | 系统 `Toast` | `MochiToast` |
| 面板列表 | `LazyColumn` + `Text` 手搓 | `MochiListCard` / `MochiListSection` / `MochiListRow` |
| 空列表 | 一行灰字 | `MochiEmptyState` |
| 骨架屏 | 自绘方块 | 保留自绘，但颜色/圆角走 mochi 色板 |

**唯一例外**：系统强制的五类（系统分享、系统文件选择器、输入法、文字选择手柄、画中画窗口），它们不是"页面"，改不了样式，只能跟着深浅色走。

**执行方式**：每做完一个页面，review 一遍"这上面还有没有 Material 默认控件"；有就算 bug，不算"以后再说"。

### 23.14 耗时操作：圆圈 + 进度条，别让人干等（v0.9.8 立）

**触发门槛**：

- 超过 300 毫秒：给即时反馈（按钮变成加载态）
- 超过 2 秒：必须弹进度弹窗
- 超过 10 秒：必须能取消

**弹窗长什么样**（照你说的，圆圈 + 下面一条进度条）：

```
┌─────────────────────────────┐
│                             │
│         ◯ 68%               │  ← MochiProgressRing 圆环 + 中间百分比
│                             │
│      正在打包数据 3/5        │  ← 阶段文案
│                             │
│  ▬▬▬▬▬▬▬▬▬▬▬░░░░░░░░░░       │  ← 横向细进度条（自绘，2dp，圆头）
│                             │
│         取消                │
└─────────────────────────────┘
```

- 圆环：确定进度给 0–1 的值；不确定（比如网络请求）给 `null`，自动变成转圈动画
- 横条：显示整件事的总进度，不是当前阶段的；阶段内部进度用圆环
- 文案：说人话，"正在加密 4/5"，不许只写"处理中"
- 取消：只在安全可取消的阶段出现（备份写文件前可取消，写文件中不让取消）

**进度必须是真的**：

- 每个阶段开始/结束推进一格，不做匀速假爬条
- 网络卡住就停在原地，文案换成"仍在处理，网络较慢"，不许假装在走
- 完成后弹窗自动关，给一句结果 + 「打开所在位置」

**备份/恢复的阶段划分（进度就按这个报）**：

| 阶段 | 文案 | 进度 | 可取消 |
| --- | --- | --- | --- |
| 1/5 | 正在收集数据 | 0–20% | 是 |
| 2/5 | 正在检查数据库 | 20–35% | 是 |
| 3/5 | 正在打包 | 35–60% | 是 |
| 4/5 | 正在加密 | 60–85% | 是 |
| 5/5 | 正在写入文件 | 85–100% | 否（写一半会坏） |

**恢复**同理：校验 → 解密 → 解压 → 关库 → 覆盖 → 重开，六步各报一次。

**其他要套这个弹窗的**：清除浏览数据、批量下载、导入小程序包、导出日志、生成 PDF（0.4）。

**尺寸与颜色**：圆环 56dp、线宽 5dp、色走 `MochiTheme.colorScheme.primary`；横条高 2dp、圆角 1dp；卡片圆角 26、宽度占屏 80%、背景纯色不用玻璃（弹窗压在网页上，玻璃会出问题）。

**排期**：0.3.1，跟备份功能一起做。

## 24. 功能基线：按最终清单逐项对（62 项，v0.8.8～v0.8.9）

这节以你给的最终清单为唯一基准：6 大模块 51 项，加摄像头两条（59、60），再加你刚点名的 WebRTC 一条（61），以及本地小程序（62，详见第 25 节），共 62 项。每项标 ★合格底线 / ☆好用加分 / △趋势合规，再对现有代码标"有 / 半 / 无"，并落到版本。

**现状一句话**：62 项里，现在真有 6 项、半有 5 项、**51 项是空的**。离你说的合格线差得远，这轮到 0.4 要一路补下去。

### 24.1 一、基础浏览与页面操作

| # | 能力 | 级别 | 现状 | 排期 |
|---|---|---|---|---|
| 1 | 地址栏与搜索合一、自动识别网址/关键词、搜索建议、多引擎切换 | ★ | 半（合一/自定义引擎/追踪解包有，搜索建议无） | 建议 0.4 |
| 2 | 多标签管理 + 返回浏览器恢复标签状态 | ★ | 半（标签有，杀进程全丢） | 恢复 0.3.2 |
| 3 | 标签增强：分组、预览、网格视图 | ☆ | 无 | 卡片网格 0.3.1，分组 0.4 |
| 4 | 书签：保存、整理、搜索 | ★ | 半（只能加删） | 0.3.2 |
| 5 | 历史：查看、搜索、管理 | ★ | 半（只能看清空） | 0.3.2 |
| 6 | 书签云同步 | ☆ | 无 | **不做**（你否过云同步） |
| 7 | 下载管理器：进行中/已完成、找得到文件 | ★ | 无 | **0.3.1 必补** |
| 8 | 下载增强：后台、断点续传、离线保存网页 | ☆ | 无 | 0.4 |
| 9 | 无痕模式，与普通会话数据真正隔离 | ★ | 无 | 0.3.2 |
| 10 | 网站权限逐一询问（含摄像头，见 59） | ★ | 无（一律默认拒） | **0.3.1 必补** |
| 11 | 页面内查找 | ★ | 无 | 0.3.1 |
| 12 | 桌面版切换 | ★ | 无（UA/视口锁死 mobile） | 0.3.1 |
| 13 | 滚动正常 + 回到顶部/底部 | △ | 半（滚动内核自带，无快捷跳转） | 快捷跳转 0.3.2 |
| 14 | 输入时页面重排、不遮输入框 | △ | 待测 | 0.3.1 验收项 |

### 24.2 二、页面内容深度处理

| # | 能力 | 级别 | 现状 | 排期 |
|---|---|---|---|---|
| 15 | 复制正文文字、复制链接 | ★ | 无 | 0.3.1（长按菜单） |
| 16 | 保存页面图片 | ★ | 无 | 0.3.1（长按存图，走下载通道） |
| 17 | 打印 / 导出 PDF | ★ | 无 | 0.4 |
| 18 | 网页翻译（整页/划词，☆自定义服务） | ★ | 无 | 0.4（翻译服务来源待定） |
| 19 | 多媒体加载失败显示错误占位 | ★ | 无 | 0.4 |
| 20 | 阅读模式 | ★ | 无 | 0.4 |
| 21 | 深色模式（☆跟系统联动） | ★ | 半（App 界面跟随系统，网页强制暗色无） | 网页暗色 0.4 |
| 22 | 字体缩放与双指缩放 | ★ | 无 | 字号 0.3.2，手势缩放 0.4 |

### 24.3 三、安全与隐私

| # | 能力 | 级别 | 现状 | 排期 |
|---|---|---|---|---|
| 23 | HTTPS 优先，HTTP 明确不安全提示（☆自动升级） | ★ | 半（内核有 https-first 能力待验证，无提示 UI） | 0.3.2 |
| 24 | 追踪器/广告拦截（☆默认开、可定制规则） | ★ | 无（内核 ETP 没开） | 0.3.2 |
| 25 | Cookie 三档：全允许/全阻止/只阻止第三方 | ★ | 无 | 0.3.2 |
| 26 | 安全浏览、反钓鱼警告 | ★ | 无（内核 Safe Browsing 接入方式待验证） | 0.3.2 起步 |
| 27 | 指纹防护（☆默认强防护） | ★ | 无 | 0.4：特色模式 + 随机模式（绝对自洽），详写 24.14 |
| 28 | 权限透明、最小化后台与自申请 | ★ | 无 | 与 10/59 同批 0.3.1 |
| 29 | 证书错误必须警告，不许静默加载 | ★ | 半（内核拦，界面是它自带的错误页） | 自定义错误页 0.3.2 |
| 30 | Do Not Track | ★ | 无 | 0.3.2（一个开关） |
| 31 | 默认搜索引擎可自选 | ★ | **有** | — |
| 32 | 数据清除颗粒度（历史/Cookie/缓存/表单分类型） | ★ | 无 | 0.3.2 |

### 24.4 四、性能与资源效率（这节是验收，不是功能）

| # | 指标 | 级别 | 怎么验 |
|---|---|---|---|
| 33 | 冷启动 < 1300ms | ★ | 中端机实测 3 次取中位数，写进验收 |
| 34 | 主流网络下页面加载不异常等待 | ★ | 常用站点实测 |
| 35 | 滑动/点击/输入无明显迟滞 | ★ | 主观体验 + Speedometer 跑分留档 |
| 36 | 内存 CPU 可控、不发热不被杀 | ★ | 标签改"休眠制"（23.6）：活跃标签保内核，后台标签休眠，上限提到几百个；真机开 100 标签看内存 |
| 37 | 流量不失控（☆广告拦截/懒加载/省流量） | ★ | 后台无异常流量；省流量 0.4 |
| 38 | 电池效率（☆标签休眠） | ☆ | 0.4 |

### 24.5 五、体验与无障碍

| # | 能力 | 级别 | 现状 | 排期 |
|---|---|---|---|---|
| 39 | 底部导航 + 手势前进后退 | ★ | 半（底栏要重做成悬浮胶囊 0.3.1，手势 0.4） | 见 23.3 |
| 40 | TalkBack 屏幕朗读兼容 | ★ | 待验（图标缺文字描述） | 0.3.1 补描述，0.3.2 全面过一遍 |
| 41 | 色彩滤镜、放大镜 | ☆ | 无 | 0.4 |
| 42 | 语音朗读页面 | ☆ | 无 | 0.4 |
| 43 | 字幕大小颜色调节 | ☆ | 无 | 0.4 |
| 44 | 缩放 + 字体 + 深色 + 阅读模式共同保可读 | ★ | 散在 20/21/22 | 随它们 |

### 24.6 六、生态集成、进阶与趋势

| # | 能力 | 级别 | 现状 | 排期 |
|---|---|---|---|---|
| 45 | 跨设备同步 | ☆ | 无 | **不做**（你否过云同步） |
| 46 | 扩展支持 | ☆ | 半（内核能装 AMO 扩展，无管理界面） | 管理 UI 0.4 评估 |
| 47 | 画中画、后台播放 | ☆ | 无 | 0.4 |
| 48 | AI 辅助 | ☆ | 无 | **不做** |
| 49 | 多窗口/分屏（大屏 3 窗口） | △ | 无 | 0.4 |
| 50 | 查看源码、控制台、自定义 UA | ☆ | 半（about:config 有） | 0.4 |
| 51 | 搜索与隐私组合成完整控制链 | ★ | 散在 23–32 | 随它们 |
| 62 | 本地小程序（HTML/zip 导入即用，见第 25 节） | ☆ | 无 | **0.5** |

### 24.7 59. 网站调用摄像头（getUserMedia）——单列补全

之前它藏在"权限"里，现在单列。规格：

1. 页面要摄像头时弹授权层：**仅本次 / 始终允许 / 拒绝**，按站点记忆，设置里随时撤销。
2. **只在 HTTPS 等安全上下文允许**，HTTP 页面一律不给，不许静默开。
3. 前后摄像头切换、分辨率等基本约束要支持；失败（没设备、被占用、权限拒）必须有明确提示，不能没反应。
4. 视频通话、拍照上传、录像、网页扫码都算正常场景；**无用户手势不得自动开**，防偷拍。
5. 页面关闭、切后台、无痕结束，立刻释放摄像头；使用中状态栏要有"正在使用摄像头"的指示。
6. 无痕和普通会话权限隔离，采集内容不落任何缓存/历史。
7. 被拒后不许反复骚扰弹窗，给入口去设置里重新授权。

### 24.8 60. 系统相机与扫码

1. 网页里的"拍照上传"走**系统文件选择器/系统相机**，浏览器不绕安卓权限模型。
2. 二维码/条形码扫描：扫完可开网址、复制信息、跳页，回来不丢当前页（0.4）。
3. 分清两条路：**网站要摄像头**走网页权限（59），**调系统相机拍照**走文件选择器/Intent——两条都不许静默越权。

### 24.9 61. WebRTC 专门设置（你刚点名的）

两条需求：**按网站禁用 WebRTC** + **专门的 WebRTC 设置项**。规格：

**全局设置页（0.3.2，"高级"里一组）**

| 设置项 | 取值 | 说明 |
|---|---|---|
| WebRTC 总开关 | 关 / 仅中继 / 全部允许 | 默认"仅中继"（防 IP 泄露又不影响通话）；"关"就是彻底禁用 WebRTC |
| 隐藏本地 IP | 开/关 | 只暴露公网中继地址，不漏内网 IP |
| 按网站禁用清单 | 站点列表 | 加进去的网站 WebRTC 整体禁用，通话按钮点了就提示"该网站的 WebRTC 已被禁用" |

**行为规矩**

1. 按站点记忆，点地址栏的小图标能看到当前站的状态，能改。
2. 无痕会话沿用规则但不写入记录。
3. 底层是内核的 peerconnection 开关（`media.peerconnection.enabled` 等一组 pref，**老 pref 在 161 内核上是否都还认，要先做实验验证**），用 runtime 配置文件设。
4. WebRTC 的摄像头/麦克风走 59 的授权层，两层都要过：站点被禁 → 直接拒；没禁 → 正常弹授权。

**排期**：0.3.2 做（它和 Cookie 控制、ETP、数据清除是一批的"隐私设置"）。

### 24.10 外部 App 唤起：完整规格（含你补的四个细节）

见上一版的三条接法（tel/mailto 这类、`intent://` 标准唤起、各家私有协议），再补四个细节：

1. **仅限用户手势触发**：页面脚本没被点击/触摸就绝不能拉起外部 App，杜绝"一打开就弹 App"。
2. **支持回退网址**：唤起失败或没装 App，回退到链接里指定的备用网址，不停在错误页。
3. **深度链接参数透传**：`intent://` 里的 extras 要原样传给目标 App，实现直达商品页这类精准跳转。
4. **应用链接验证**：已验证的 App Links 直接打开对应 App；没验证的先弹确认层。确认层显示目标 App 的名字和图标。
5. 其余规矩不变：跳前必问、失败必提示、安卓 11+ 清单里声明要查的包。

### 24.11 明确不做

云同步（45/6）、AI 辅助（48）、URL 黑白名单管控（管控场景不是个人浏览器的事）、NFC 启动、自建广告规则订阅。

### 24.12 合格线（照你的写死）+ 我们的差距

> 地址栏与搜索合一、多标签不丢状态、书签历史可管理、下载可追踪、无痕真实隔离、权限逐一询问、HTTPS 优先 + 基本恶意站点拦截、证书错误有警报、Cookie 可控、页面内查找和桌面版可用，启动加载不迟滞、内存 CPU 流量不失控，深色/阅读/字体缩放/TalkBack/颗粒化清除齐全。

**对照下来**：这条合格线里的东西，我们现在只有"地址栏搜索合一"和"搜索引擎可选"是达标的。全部补齐靠三个版本：

| 版本 | 内容 | 对应条目 |
|---|---|---|
| **0.3.1** | 视觉重做（23 节）+ 功能接线：下载、上传、权限（含摄像头 59）、全屏视频、新窗口、JS 弹窗、外部唤起（24.10）、分享/复制/保存图片/查找/桌面版 | 7、10、11、12、15、16、59 |
| **0.3.2** | 隐私与数据：无痕、会话恢复、ETP 拦截、Cookie 三档、HTTPS 提示、证书警告页、DNT、WebRTC 设置（24.9）、数据颗粒化清除、书签整理搜索、历史搜索、字号 | 2、4、5、9、22、23–25、29、30、32、61 |
| **0.4** | 体验补齐：阅读模式、翻译、打印 PDF、深色网页、手势、画中画、扫码、密码管理、深链默认浏览器、搜索建议、多窗口 | 1、8、17–21、27、38、41–43、46、47、49、50、60 |
| **0.5** | 本地小程序：HTML/zip 导入即用、本机服务、App 模式全屏、桌面快捷方式（第 25 节） | 新增 |

### 24.13 真机验收：15 步（照这个挑刺）

1. 搜词点三条结果——是不是新标签，原页还在？
2. 长按图片——保存/新标签打开/复制地址行不行？
3. 下载 pdf——有进度、找得到、能打开？
4. 传头像——文件选择器弹不弹？拍照上传走不走系统相机？
5. 打开地图站点点定位——弹"允许/拒绝"吗？
6. 打开一个视频通话/扫码网页要摄像头——弹授权吗？HTTP 页面是不是直接拒？
7. B 站视频点全屏——横过来没？
8. `tel:` 链接——跳拨号盘吗？没装的 `intent://` 链接——回退网址了吗？
9. 分享 / 复制链接——系统面板出吗？
10. 查找页面关键词——能上下跳、显示第几个吗？
11. 切桌面版——重排成桌面没？
12. 开无痕逛两个站退出——历史里没痕迹吗？
13. 设置里关掉 WebRTC 再进视频通话站——被拦并提示吗？
14. 清数据按类型勾——只清 Cookie 不清历史，做得到吗？
15. 杀进程重开——标签和当前页还在吗？

任何一步"点了没反应"都算不合格。

### 24.14 防指纹与防泄露规格（v0.9.1 定案）

**先讲原理：网站是怎么"看穿"你的**

浏览器暴露的这些信息，本来都是给网页正常干活用的：

| 信息 | 本来是干嘛的 | 怎么被拿来认人 |
|---|---|---|
| 屏幕分辨率/色深 | 网页排版用（响应式布局） | 和显卡型号拼起来，全球没几台一样的 |
| Canvas / WebGL | 画图、看显卡支不支持 3D | 同一台设备画同一张图，**像素结果永远一样**，等于盖了个章 |
| 字体列表 | 网页渲染文字要知道装了什么字体 | 装没装中文字体、装了哪几款，一下就分地区 |
| 语言/时区/区域 | 显示日期、翻译用 | 直接报家门 |
| UA/浏览器版本 | 网页按版本出兼容代码 | 认人的一块拼图 |
| WebRTC 本地 IP | 视频通话打洞用 | 绕过代理直接漏真实 IP |

单独每样都没害，但网站把几十样拼一起算个哈希，就是全球唯一的"指纹"。**换 Cookie、开无痕都没用**，因为这些值不是 Cookie 存的，是你机器和系统本身的。

**两条模式（24 节第 27 项的展开）**

1. **特色模式（默认）**：把可变项搅到"人群平均值"，让所有用户看起来一个样。
2. **随机模式（高级选项）**：每次启动 / 每个网站生成一套随机"人设"，网站每次看到的都不是同一个人。

**铁律：随机必须绝对自洽**

随机不是瞎随，**一套人设内部所有参数必须完全对得上**：

- 语言 ↔ 时区 ↔ 系统区域 ↔ 日期格式 ↔ 数字格式：一套的。英语（美国）就配 America/New_York 时区、MM/DD 日期格式；中文（中国）就配 Asia/Shanghai、YYYY/MM/DD。**绝不出现"时区纽约 + 语言中文"这种自曝组合**。
- 字体列表 ↔ 操作系统 ↔ 系统版本：报 Windows 就给 Windows 字体集，不许混进苹方。
- 屏幕分辨率 ↔ 设备型号 ↔ 显卡渲染结果：整套一起换，不许只换一半。
- **实现方式**：预置若干套"整人设"模板（每套都是真实存在的机型+地区组合），随机抽整套、整套替换，不做单参数乱拼。乱拼比不伪装还糟——等于脸上写着"我伪装过"。

**防泄露全家桶（跟随机配套，缺一不可）**

| 泄露口 | 堵法 | 排期 |
|---|---|---|
| WebRTC 漏真实 IP | 三档（关/仅中继/允许）+ 按网站黑名单（24.9）；关了之后个别要通话的站加白名单即可 | 0.3.2 |
| DNS 泄露 | 浏览器不做代理层的事：全局代理/VPN 是网络层的活，浏览器只做"泄露检测提醒"（体检里提示当前 DNS 出口和代理不一致） | 0.3.2（仅提醒） |
| 地理位置 | 默认拒，要就弹授权（59） | 0.3.1 |
| Referer 外泄 | 跨站只发域名不发全路径 | 0.3.2 |
| 剪贴板偷读 | 网页读剪贴板必须用户手势+授权 | 0.3.2 |
| 超链接偷标记（target=_blank 带 rel） | noreferrer 默认带上 | 0.3.2 |
| Canvas/WebGL 指纹 | 随机模式下给噪声（同一会话内稳定，跨会话变） | 0.4 |

**一致性体检（照镜子，不递假证）**

设置里给个"体检"页：检查语言/时区/区域/日期格式之间矛不矛盾，给一句结论（"你的时区和语言不一致，容易被针对"），**只提醒，用户自己去系统设置调**。浏览器不代调系统设置、不打包假国籍——那条线不跨。

**开关与设置项（v0.9.1 补）**

| 位置 | 内容 |
|---|---|
| 快捷开关 | 菜单抽屉里放"防指纹"一键开关（绿色胶囊），开=随机模式、关=特色模式；长按直接跳设置 |
| 设置 → 隐私 → 防指纹 | 模式三选一：**特色 / 随机 / 关**；随机粒度：每次启动换 / 每个网站换；总开关旁一行 13sp 灰字说明"当前人设：整套随机（自洽）" |
| 设置 → 隐私 → 防泄露 | WebRTC（关/仅中继/允许）、DNS 防泄露、Referer 收紧、剪贴板保护，各自独立开关 |
| 一致性体检 | 设置里一个入口，给结论页 |
| 无痕模式 | 自动用随机模式（更强一档），退出清干净 |

**说句实话：本地随机的天花板在哪（你点破的那件事）**

真正的指纹浏览器（AdsPower 那类）是**云端真机/虚拟机里跑浏览器**，硬件本身就换掉了，所以骗得彻底。本地 App 只能改"软件报出来的值"，有些**改不了或改了会露馅**的硬特征：

| 特征 | 能不能改 | 说明 |
|---|---|---|
| CPU 核心数、内存大小 | 部分 | 只能往低报，报高了 JS 一测就穿 |
| GPU 渲染细节 | 难 | 加噪声可以，但抗不过高精度检测；噪声太重又会拖卡 Canvas 性能 |
| 电池、蓝牙、传感器 | 不碰 | 这些权限本来就不给网页，堵住就是防 |
| 网络 IP 归属地 | 改不了 | 浏览器管不了网络出口；人设随机到"美国"而 IP 在国内，**照样穿帮** |

所以规矩定为：**人设只在与真实环境"可兼容"的范围内随机**，随机到的语言/时区可以是任意地区，但绝不去改 IP、不去伪造硬件指纹做不到的部分；网络出口是用户自己的事，浏览器只负责不偷漏（WebRTC/DNS 堵严）。宁可"认不出你是谁"，不造"必穿帮的假证"。

**明确不做**：固定假国籍包、批量身份管理、按平台自动切换"国家人设"。随机是为了让网站认不出你，不是为了让网站把你认成别人。

### 24.14.1 UA 不是指纹，单改它反而更穿帮（v0.9.15）

你把 UA 改成 Chrome，网页知道的只有一件事：**"这条 UA 说自己是 Chrome"**。它不知道你是不是真的 Chrome，接下来它会自己查。

#### 一改就露的五处馅

| 网页会查什么 | Chrome 的答案 | 我们改完 UA 后的答案 |
| --- | --- | --- |
| `navigator.vendor` | `"Google Inc."` | `""`（空） |
| `window.chrome` | 存在，带 `runtime`、`loadTimes` | `undefined` |
| `navigator.userAgentData.brands` | 有 `"Google Chrome"` | 没有这个 API（Gecko 不实现） |
| WebGL `UNMASKED_RENDERER` | `Adreno 750` / `Mali-G715` | `Mesa` / Gecko 的渲染器名 |
| Canvas 指纹哈希 | Chrome 的固定噪声模式 | Gecko 的完全不同的哈希 |
| 字体列表 | 安卓 Chrome 装的那批 | 安卓 Firefox 装的那批 |

**任何一家做风控的（Cloudflare、Akamai、DataDome）都会把这六项拼起来看**，一旦发现"UA 说 Chrome，但 `window.chrome` 不存在"，判定结果不是"这是 Chrome"，而是**"这是个伪装的机器人"**——比老实报 Firefox 还糟。

#### 两样我们压根改不了

1. **TLS 指纹（JA3 / JA4）**。浏览器跟服务器握手时，客户端发的第一个包（ClientHello）里有一串固定的密码套件顺序、扩展顺序、椭圆曲线顺序。Chrome 一套、Firefox 一套，**指纹库一比对就知道你是谁**。这个在 NSS/证书栈里，壳层碰不到。Cloudflare 免费版就在用。
2. **HTTP/2 帧指纹**。请求头的顺序、`SETTINGS` 帧的参数、`WINDOW_UPDATE` 的大小，Chrome 和 Firefox 各不相同。Akamai 管这个叫 "HTTP/2 fingerprint"，一样能认人。

**这两样加起来，比 UA 准得多。** 所以"改 UA 就伪装成 Chrome"这个想法，在握手阶段就已经破产了。

#### 那 UA 伪装还做不做

做，但目的要说清楚：

| 场景 | 改 UA 有用吗 | 怎么做 |
| --- | --- | --- |
| 老网站提示"请用 Chrome 访问" | **有用** | 只改 UA 字符串，骗过那一行 `indexOf("Chrome")` 判断 |
| 部分网盘的"浏览器不支持" | 有用 | 同上 |
| Cloudflare 人机验证 | **有害** | 改了反而触发"伪装"判定，不如不改 |
| Netflix / Disney+ | 没用 | 前面 29.5.3 说过，六层检测 |

**所以定位是"兼容性开关"，不是"隐身斗篷"。** 设置里那两项叫「伪装成 Chrome UA（兼容模式）」，附一行灰字："仅用于绕过网站的浏览器检测，不改变真实指纹"。

#### 真正要防指纹，走 24.14 那条路

不冒充别人，只让自己**认不出来**：

- Canvas / WebGL 加噪声（同一会话内稳定，换会话就变）
- 字体列表按固定白名单报，不多报
- 时区、语言、屏幕、硬件并发数保持内部自洽
- 堵住 WebRTC 泄露真实 IP、堵住 DNS 泄露

**宁可"认不出你是谁"，不造"必穿帮的假证"。** 这句话 24.14 就写着，现在再钉一次。

### 24.15 长按菜单规格（v0.9.1 补，照 Edge 逐项对）

长按不同东西弹不同菜单，从底部升起的小抽屉（mochi 风格，圆角 26），顶部带预览区。四种：

**① 长按链接**（顶部：圆形图标 + 标题 + 灰色网址）

- 在新标签页中打开
- 在无痕标签页中打开
- 预览页面（浮层看一眼，不跳走）
- 复制链接地址
- 复制链接文本
- **下载链接**（长按下载 = 走下载通道，不打开）
- 共享链接

**② 长按图片**（顶部：**大图预览**）

- 在新标签页中打开图片
- 预览图片（全屏看）
- 复制图片
- **下载图片** ← 你点名的，一键存图（走下载通道，落相册/下载目录）
- 共享图片

**③ 长按视频**（顶部：封面预览）

- 在新标签页中打开视频
- **下载视频** ← 直接下
- 复制视频地址
- 共享视频

**④ 长按文字**（选中文字后）

- 复制
- 全选
- 网页内搜索此词
- 分享所选文字

**规矩**：

1. 图片/视频的"下载"必须是**一行就点到**，不许藏二级菜单——这是你要的"最好直接下载"。
2. 下载走 24.4 ① 的下载通道：有进度、能打开、能分享。
3. 预览浮层：点空白关闭，图片可双指缩放。
4. 菜单项排列跟 Edge 一致：打开类在上、复制类在中、下载/共享在下；危险项（删除）不放这里。
5. 内核接口现成：`ContentDelegate.onContextMenu` 拿到的命中结果里自带图片地址/视频地址/链接地址/选中文字，不用自己探测。

**排期**：链接和文字菜单 0.3.1 随长按接线一起做；图片/视频菜单 0.3.1 一并做（下载通道反正要建）。

### 24.16 网页原生控件接管：不许弹 Android 原生（v0.9.5 定案）

**先把现状说清楚**：0.3.0 没接 `PromptDelegate`。网页里点 `<select>`、弹 `alert`、选日期，现在是 GeckoView 的默认表现——**Android 原生的列表对话框 / 系统选择器**。观感跟我们的界面完全两张皮。这就是你说的"气死"那种。

**定案：全部接管，用自己的样式画。**

GeckoView 把网页这些交互统一收在 `GeckoSession.PromptDelegate` 里，应用层可以接管。逐项对照：

| 网页里的东西 | 内核回调 | 我们画成什么 | 备注 |
| --- | --- | --- | --- |
| `<select>` 单选 | `onChoicePrompt`（SINGLE） | 底部抽屉列表，当前项打勾，点一下选中并收起 | 跟长按菜单同一个壳子 |
| `<select multiple>` | `onChoicePrompt`（MULTIPLE） | 同一个抽屉，多选打勾，右上「完成」 | |
| `alert` / `confirm` | `onButtonPrompt` | 自己的圆角对话框，主按钮填色、次按钮描边 | 文案原样显示，不截断 |
| `prompt()` 输入 | `onTextPrompt` | 自己带输入框的对话框，支持默认值和占位符 | |
| `<input type=color>` | `onColorPrompt` | 自绘色板 + 十六进制输入 | |
| `<input type=date/time>` | `onDateTimePrompt` | 0.3.1 先给系统选择器兜底，0.4 换滚轮 | 日期控件自绘工作量大，先不堵死 |
| 文件上传 | `onFilePrompt` | 先走系统 SAF 选文件 | **这个不能让**，见下 |
| HTTP 认证 | `onAuthPrompt` | 自己的账号密码框，显示来源域名 | 防钓鱼：域名必须显眼 |
| 弹窗拦截 | `onPopupPrompt` | 顶部提示条「拦截了一个弹窗 · 允许」 | 不弹原生对话框 |

**统一规格**：

- 全部走同一个底部抽屉组件（跟 24.15 长按菜单同壳），圆角 26，把手，背景纯色不用玻璃。
- 按钮弹窗这类必须"挡住页面"的，用居中卡片 + 遮罩，不用抽屉。
- 所有弹窗都要能被返回键关掉，关掉等于取消（返回 `PromptResponse.dismiss()`），不能让网页卡死等回调。
- 颜色、字号、间距走第 23.8 节那套定死的值，不再单独发明。

**让不出去的三样（说清楚，免得以后怪我）**：

1. **系统文件选择器本体**：`onFilePrompt` 我们能决定"要不要给"，但选文件那一步必须用系统 UI（SAF）。自己画一个文件浏览器等于要存储权限，还得自己处理各家的文件管理差异，不值。
2. **输入法键盘**：网页输入框弹的是系统输入法，样式改不了，只能跟着主题深浅色。
3. **长按选文字的手柄和放大镜**：这是系统文本选择层，不是网页也不是我们画的。

**排期**：并进 0.3.1 第④步功能接线，和长按菜单一起做。两套东西共用同一个抽屉壳，做一次省两遍。

### 24.17 UI 统一接管总则（v0.9.6 · 这条比单个功能重要）

**一句话：只要是浏览器为了完成网页交互而弹出来的东西，皮必须是我们的。**

不接管会怎样？两种下场，都难看：

1. **弹原生**：`<select>` 出来一个 Android 原生列表对话框，跟我们的界面两张皮。你看到就气死。
2. **静默失败**：GeckoView 的 delegate 不实现时，多数回调默认走"拒绝/忽略"。用户点上传文件，没反应；点允许定位，没反应；点弹出新窗口，没反应。这比原生弹窗更糟——用户以为浏览器坏了。

所以从 0.3.1 起立规矩：**每一个内核 delegate 都要显式实现**，不做也要给一句人话提示，不许留空。

**总表（24 项，谁画一目了然）**：

| # | 场景 | 内核/系统入口 | 谁画 | 排期 |
| --- | --- | --- | --- | --- |
| 1 | 长按链接/图片/视频/文字 | `ContentDelegate.onContextMenu` | 我们 | 0.3.1 |
| 2 | 下拉单选 / 多选 | `PromptDelegate.onChoicePrompt` | 我们 | 0.3.1 |
| 3 | alert / confirm | `PromptDelegate.onButtonPrompt` | 我们 | 0.3.1 |
| 4 | prompt 输入 | `PromptDelegate.onTextPrompt` | 我们 | 0.3.1 |
| 5 | 颜色选择 | `PromptDelegate.onColorPrompt` | 我们 | 0.3.1 |
| 6 | 日期 / 时间 | `PromptDelegate.onDateTimePrompt` | 我们先系统兜底，0.4 自绘 | 0.4 |
| 7 | HTTP 认证 | `PromptDelegate.onAuthPrompt` | 我们 | 0.3.1 |
| 8 | 弹窗拦截提示 | `PromptDelegate.onPopupPrompt` | 我们 | 0.3.1 |
| 9 | 文件上传 | `PromptDelegate.onFilePrompt` | 我们决定给不给，选择器走系统 | 0.3.1 |
| 10 | 定位/摄像头/麦克风/通知权限 | `PermissionDelegate` | 我们（按站记忆） | 0.3.1 |
| 11 | 网页要求开新窗口 | `NavigationDelegate.onNewSession` | 我们（新标签 or 拒绝） | 0.3.1 |
| 12 | 网页全屏视频 | `ContentDelegate.onFullScreen` | 我们（自绘全屏容器） | 0.3.1 |
| 13 | 下载开始/进度/完成 | `ContentDelegate.onExternalResponse` + 下载器 | 我们（页内提示 + 通知） | 0.3.1 |
| 14 | tel / mailto / intent:// 唤起 | `NavigationDelegate.onLoadRequest` | 我们（确认框） | 0.3.1 |
| 15 | 加载失败 / 证书错误 | `ProgressDelegate.onPageStop` / `onSecurityChange` | 我们（自绘错误页） | 0.3.1 |
| 16 | 网页崩溃 / 渲染进程挂掉 | `ContentDelegate.onCrash` | 我们（"页面崩溃，重新加载"） | 0.3.1 |
| 17 | 站点图标/标题变化 | `ContentDelegate.onTitleChange` | 我们（地址栏即时更新） | 0.3.1 |
| 18 | 阅读模式 / 桌面版切换 | 我们主动注入 | 我们 | 0.4 |
| 19 | 系统分享面板 | Android Sharesheet | **系统**（改不了） | 0.3.1 |
| 20 | 系统文件选择器本体 | SAF | **系统**（改不了） | 0.3.1 |
| 21 | 输入法键盘 | 系统 IME | **系统**（改不了） | — |
| 22 | 长按选文字的手柄/放大镜 | 系统文本选择层 | **系统**（改不了） | — |
| 23 | 画中画小窗 | 系统 PiP | **系统**（改不了） | 0.4 |
| 24 | 通知栏里的下载通知 | 系统通知 | 系统容器，**内容我们写** | 0.3.1 |

**让不出去的就这五类**：系统分享、系统文件选择器、输入法、文字选择手柄、画中画窗口。别的全是我们的活。

**自家页面同样统一**（这些本来就该是我们的，列出来防止以后偷懒用系统组件）：

起始页、标签页卡片、书签、历史、设置、关于、下载管理、运行日志、网络日志、网络请求、备份恢复、错误页、空状态、Toast 提示——全部 mochi 风格，圆角、字号、间距走 23.8 那套值。

**怎么落地（工程约束）**：

- 建一个 `BrowserUiHost`，所有内核回调先经过它，再由它调具体的面板/对话框；禁止在 delegate 里直接 `Toast` 或直接返回。
- 每个 delegate 方法必须有实现体，最差也得给个提示，不许空着。
- 弹窗类统一走两个壳：需要挡页面的用居中卡片（alert/confirm/认证/证书错误），不需要挡的用底部抽屉（选择列表/长按菜单/分享前的选项）。
- 验收时按这张表从上往下点一遍，24 项逐项打勾。

### 24.18 JS 弹窗与"密码门"：三件事分清楚（v0.9.7）

#### 一、JavaScript 弹窗：现在真弹不出来，必须修

**现状**：0.3.0 没实现 `PromptDelegate`。网页里 `alert("你好")` 一执行，内核等一个永远不会来的回答，**脚本就停在那儿**——页面按钮点了没反应，用户以为网站坏了。

**定案：三种全支持，用我们的居中卡片画。**

| 弹窗 | 内核回调 | 长什么样 | 返回值 |
| --- | --- | --- | --- |
| `alert(msg)` | `onButtonPrompt`（ALERT） | 标题=域名，正文=消息，一个「好」 | `PromptResponse.allow()` |
| `confirm(msg)` | `onButtonPrompt`（CONFIRM） | 「取消 / 确定」两个按钮 | 确定=`allow()`，取消=`dismiss()`（网页拿到 false） |
| `prompt(msg, default)` | `onTextPrompt` | 输入框预填默认值，「取消 / 确定」 | 确定=`TextPrompt.Response.allow(文本)`，取消=dismiss（网页拿到 null） |

**必须处理的细节**：

1. **"阻止此页面创建更多对话框"复选框**：内核给了 `checkBoxMessage` 就必须显示，勾了之后这一页同类型弹窗直接按取消处理。
2. **无手势弹窗**：页面一加载就自动弹的，先压住，等用户第一次触摸页面再弹；一连串自动弹窗直接拦掉，顶部提示"已阻止多个弹窗"。
3. **频率限制**：同一页面 3 秒内超过 3 个，后面的自动按取消处理。
4. **iframe 里的弹窗**：标题显示 iframe 的源域名，不能拿主站域名糊弄。
5. **离开页面确认**（`beforeunload`）：用同一套按钮弹窗，文案照内核给的原文，不自己编。
6. **绝不能让对话框无限堆叠**：同一时刻只允许一个，后面的排队。

**返回值的坑（写代码时注意）**：每个回调都必须 `GeckoResult.fromValue(...)` 给一个明确结果。返回 null 或者不 resolve，网页就永久卡死。这是"弹不出来"最常见的原因。

#### 二、HTTP 认证：对，这是浏览器自己弹的

有些网站（路由器后台、内网系统、旧的企业站点）打开就弹一个框要账号密码——**这是服务器返回 401 + `WWW-Authenticate`，浏览器负责弹窗，网页自己控制不了样式**。你印象没错。

内核入口是 `PromptDelegate.onAuthPrompt`，我们画成这样：

- 顶部一行大字：**正在访问的完整域名**（不是页面标题，防钓鱼）
- 下面一行：`realm` 原文（服务器给的说法，比如"Router Management"）
- 用户名 / 密码两个输入框，密码可切换明文
- 「取消 / 登录」
- 输错会重新弹，**连续 3 次失败就停手**，提示"认证失败，请检查账号密码"
- 代理认证（`AUTH_TYPE_PROXY`）同一套界面，标题改"代理服务器认证"
- 记住密码先不做，0.4 接本地密码库再开

#### 三、三种"输密码才能访问"，别混为一谈

| 形态 | 谁画的 | 我们能不能改样式 | 常见例子 |
| --- | --- | --- | --- |
| 网页自己的登录页 | 网页（HTML 表单） | 不能，也不该改 | 淘宝、GitHub、邮箱登录 |
| 服务器 401 Basic 认证 | **浏览器** | 能，就是我们的窗口 | 路由器后台、内网 OA、旧系统 |
| 网站用 `prompt()` 问密码 | 网页脚本 + 浏览器弹窗外壳 | 弹窗外壳是我们的，提示文案是网站的 | 少数老网站、临时口令页 |

判断方法很简单：**框里能不能看到网页的排版和 logo**。能看到就是网页自己画的；只有一个光秃秃的系统级小框，就是浏览器弹的。

另外还有一种：**客户端证书认证（mTLS）**，浏览器弹的是"选择一张证书"，排在 0.4 跟密码库一起做。

**排期**：三种 JS 弹窗 + HTTP 认证全部并进 0.3.1 第④步，跟权限弹窗、长按菜单共用同一套对话框/抽屉壳。

## 25. 本地小程序：导入即用，不打包不编译（v0.8.9 · 新方案）

### 25.1 一句话说清这是什么

把一个网页项目（一个 HTML 文件，或者一个 zip 压缩包）扔进流光，浏览器在手机本地开一个地址（只监听本机），这个项目就"跑起来"了。再给它建一个桌面快捷方式，点一下直接全屏进入，看起来、用起来就是一个 App。

**类比微信小程序**：不用装 APK、不用上架、不用编译。你写的是网页，跑的就是网页。TS、打包这些是做项目的人自己的事，浏览器只管"导入就能用"。

### 25.2 用户怎么用（四个动作）

1. **导入**：菜单 → 我的小程序 → 导入，支持单个 `.html` 文件或 `.zip` 压缩包。zip 自动解压，识别里面的 `index.html`。
2. **跑**：点一下就开。浏览器起一个本机地址（比如 `http://127.0.0.1:随机端口/`），页面从这里加载，资源（css/js/图片）全走本地，不联网也能用。
3. **加桌面**：长按小程序 → "添加到桌面"，生成一个带图标名字的快捷方式。
4. **全屏进 App**：点快捷方式直接进入全屏"App 模式"——没有地址栏、没有底栏，就是 App 的样子；从边缘内滑退出。浏览器里也能开，两种入口共用同一份数据。

### 25.3 技术方案（写给实现时看）

**① 本机 HTTP 服务**

- App 内嵌一个轻量静态服务器，绑定 `127.0.0.1`，随机端口，**只监听本机回环，绝不对外网开**。
- 每个小程序一个独立目录（应用私有目录下按 id 分），服务器只服务自己那个目录，路径穿越（`../`）一律拒。
- zip 解压时防路径穿越（解出来的路径必须落在目标目录内）、限制解压后总大小（防止解压炸弹）。

**② 加载方式**

- 内核直接访问本机地址。同源策略天然每个小程序一个端口 = 一个源，localStorage / Cookie / 缓存互不干扰，也和普通网页隔开。
- 不需要联网权限的项目断网可用；要联网的项目照常能发请求（跨域照网页的规矩来）。

**③ App 模式（全屏）——这条是死规矩：一点浏览器的影子都不能有**

- **没有顶栏、没有底栏、没有地址栏、没有进度条**，状态栏透明沉浸，页面铺满整屏。用户一眼看过去必须觉得"这就是个 App"，看不出是浏览器跑的。
- 左边缘右滑 = 返回；从屏幕底部上滑 = 回到系统桌面（跟普通 App 一样）。
- 进度加载用页面自己的样子（或顶部一根极细的线），不做任何浏览器控件。
- 网页全屏视频、权限弹窗（摄像头/麦克风等）沿用 24.7/24.8 的接线，App 模式里也一样要弹授权。

**④ 桌面快捷方式**

- 用系统的"固定快捷方式"（ShortcutManager）：图标、名字、点开直达某个小程序的 App 模式。
- 图标取项目里的图标（zip 里给 `icon.png` 或 manifest 就用它），没有就拿首页首字母色块。
- 卸载小程序时把对应快捷方式一并移除。

**⑤ 元数据（可选，向 PWA 靠）**

- 如果项目里带 `manifest.json`（名字、图标、主题色、入口），就直接读它，这是标准 PWA 的写法，现成的网页项目扔进来就对。
- 没有 manifest 也能跑：默认用文件名当名字、入口 `index.html`。

### 25.4 安全规矩（写死）

1. **只听本机**：绑定 127.0.0.1，不用 0.0.0.0，别的设备摸不到。
2. **每个小程序一个端口一个源**，数据隔离；小程序和正常浏览的网站互不相通。
3. **导入的东西当"陌生代码"看**：它要摄像头、麦克风、定位，照样走权限弹窗（59 那套），不会因为是"本地的"就放行。
4. **zip 解压防穿越、限大小**；解压前扫一遍清单。
5. **不在后台常驻**：没有小程序运行时，本机服务不起来；最后一个小程序关掉就停。
6. 删除小程序 = 删目录 + 停服务 + 清快捷方式 + 清它那份数据，不留渣。

### 25.5 管理界面

- 菜单里加一项"我的小程序"：卡片网格（图标＋名字＋来源），长按出菜单（打开、全屏打开、添加到桌面、重命名、删除、看它要过哪些权限）。
- 顶上一行"导入"按钮（文件 / zip）。
- 空状态给一句引导文案 + 一个示例包。

### 25.6 范围与排期

- **排 0.5**。理由：0.3.1（视觉 + 功能接线）和 0.3.2（隐私与数据）是合格线，不做完就是残次品；小程序是"加分大件"，放在合格线之后。
- **这一版做**：HTML/zip 导入、本机服务、App 模式全屏、桌面快捷方式、小程序管理页、数据隔离、manifest 读取。
- **这一版不做**：小程序商店/分享市场、小程序之间互调、在线加载远程小程序、TypeScript 直跑（这是项目作者自己编译的事）。

### 25.7 验收

1. 导入一个带 css/js/图片的 zip——离线断网还能跑吗？
2. 建快捷方式，点开——是不是直接全屏、没有地址栏？
3. 两个小程序同时开——数据（localStorage）互相看得见吗？必须看不见。
4. zip 里塞 `../../` 路径的文件——解压会不会跑出目录？必须跑不出。
5. 小程序要摄像头——弹授权吗？必须弹。
6. 删小程序——桌面图标、数据、服务是不是都没了？

## 26. Safari 功能全解：扒完了，这是照做清单（v0.9.0）

来源：Apple 官方支持文档（iPhone 的 Safari 设置、无痕浏览、标签页整理、干扰控制、阅读器）、Apple 官网 Safari 产品页、Apple iOS 26 新功能说明、WebKit 官方博客、iGeeksBlog / GuidingTech 等技巧帖。按七块整理，每块标：**照做 / 改着做 / 不做**。

### 26.1 框架与交互（对应我们的顶栏底栏）

| Safari 的做法 | 流光怎么办 |
|---|---|
| **隐藏工具栏 = 全屏浏览**：页面菜单里点"隐藏工具栏"，地址栏消失，点屏幕底部唤回 | **照做**，0.3.1（见 23.3） |
| iOS 26 悬浮圆角标签栏，三种布局可选：紧凑（默认）/ 底部 / 顶部 | **照做布局可选**：悬浮胶囊底栏是默认（23.3），"顶部地址栏"给个设置项，0.4 |
| 地址栏在底部，点一下升成输入态 | **照做**，0.3.1 起始页搜索胶囊 + 0.4 浏览页地址栏升态 |
| 长按标签按钮出快捷菜单（新建/关闭全部） | **照做**，0.3.2 |
| 双击屏幕顶端回顶部；长按滚动条可拖着快速翻页 | **改着做**：回顶部 0.3.2；滚动条拖拽 0.4 |
| 横屏自动铺满更多内容 | 系统行为，**验收项** |

### 26.2 标签页

| Safari 的做法 | 流光怎么办 |
|---|---|
| 标签页组（自建组、改名、组内固定标签置顶、跨组移动、拖动排序） | **照做**，0.4（0.3.1 只有卡片网格） |
| 长按标签页：固定/移动/关闭 | **照做**，0.4 |
| 标签页组分享给他人协作 | **不做**（要账号体系） |
| 关闭所有标签（长按菜单一键关） | **照做**，0.3.2 |
| 最近关闭的标签页（起始页入口） | **照做**，0.3.2 |
| 无痕组独立、底部滑动切换 | **照做**，0.3.2（和 24 节无痕一起） |
| 无痕页不用时用面容/指纹锁住 | **改着做**：用安卓指纹锁，0.4 |
| Safari 26：任何网站都能"作为 App 打开"，全屏、进 App 切换器 | **照做**！就是我们第 25 节小程序的线上版——"添加到桌面即 App 模式"，0.5 一起做 |

### 26.3 阅读与页面处理（页面菜单 = AA 那个钮，最值得抄的一块）

Safari 的页面菜单（地址栏左边那个 AA/页面图标）一个钮装下：**字号大小、阅读器、隐藏工具栏、请求桌面网站、网站设置、网页摘要、隐藏干扰项、翻译**。我们也做这么一个"页面菜单"，入口统一，不要散在各处。

| Safari 的做法 | 流光怎么办 |
|---|---|
| **阅读器**：去掉广告导航只留正文；可换字体/背景/字号；长文带**摘要和目录** | **改着做**：基础阅读器 0.4（正文提取），摘要目录 0.4 后段 |
| **自动使用阅读器**：可按网站设"每次自动进阅读器" | **照做**，0.4 |
| **隐藏干扰项**（Distraction Control）：点页面菜单→隐藏干扰项目→点页面上想藏的元素（cookie 弹窗、登录提示）→藏掉，可恢复 | **照做**，0.4（这个很爽且不难，注入 CSS 隐藏） |
| 字号大小（大小 A 按钮，逐级调） | **照做**，0.3.2 |
| 请求桌面网站（可按网站记） | **照做**，0.3.1 |
| 网页翻译（整页 + 图片里的字） | **改着做**：整页翻译 0.4；图片内文字翻译不做（要系统级 OCR） |
| 链接长按预览（不跳页先看一眼） | **照做**，0.4 |
| 快速备忘录：不离开浏览器记笔记 | **不做**（要做笔记 App 集成） |
| 图片内文字选择复制（实况文本） | **不做**（依赖系统 OCR，可 0.5 再评） |
| 打印/存 PDF | 0.4（已在 24 节第 17 项） |
| 离线保存网页到阅读列表，断网可看 | **改着做**："稍后读"列表 0.4（本地存档） |

### 26.4 起始页

Safari 起始页是可配置的卡片列表：**个人收藏、经常访问、建议、隐私报告（拦了多少追踪器）、阅读列表、最近关闭、iCloud 标签、背景图**。

| 流光怎么办 |
|---|
| **照做成可配置模块**（0.3.1 打底：书签卡 + 最近访问，见 23.5；0.3.2 加开关让用户自选显示哪些模块） |
| **隐私报告卡片"本应用已拦截 X 个追踪器"**——很提气，**照做** 0.3.2（ETP 开了就有数） |
| 起始页背景图（可用相册图）——**照做** 0.3.2 |
| 建议/Siri 推荐——**不做**（要行为分析，违背隐私定位） |

### 26.5 隐私与安全

| Safari 的做法 | 流光怎么办 |
|---|---|
| 阻止跨网站跟踪（默认限第三方 Cookie） | **照做**，0.3.2（对应 24 节 Cookie 三档，默认"仅阻止第三方"） |
| 隐藏 IP 地址（对已知追踪器，走双跳中继） | **不做**（要自建中继服务器）；用内核的"仅中继 WebRTC"替代部分效果 |
| 高级防指纹（iOS 26 起全浏览生效，混淆浏览器/设备数据） | **改着做**：内核指纹防护开关 0.4（24 节第 27 项） |
| 隐私报告（列出哪些站试图追踪你） | **照做**，0.3.2 |
| 无痕浏览 + 锁定 | 0.3.2 + 0.4（指纹锁） |
| 不安全网站警告、欺诈网站警告 | **照做**，0.3.2（证书警告页 + 恶意站点拦截，24 节 26/29） |
| 弹窗拦截（可按站允许） | **照做**，0.3.2 |

### 26.6 其他杂项

| Safari 的做法 | 流光怎么办 |
|---|---|
| 下载管理（选存 iCloud/本机、后台下载、拖拽文件） | **照做**核心，0.3.1（24 节第 7 项） |
| Safari 扩展（App Store 下载、跨设备同步扩展） | 0.4 评估（24 节第 46 项） |
| 桌面/移动版按网站记忆 | **照做**，0.3.1 |
| 网站设置面板（每站：阅读器自动开、桌面版、权限、缩放，一处管理） | **照做**，0.4（跟 59 权限记忆合并成"网站设置"） |
| 密码/通行密钥（iCloud 钥匙串） | 用安卓自动填充替代，0.4 |
| 多设备接力、iCloud 标签同步 | **不做**（云同步否过） |
| Apple 智能网页摘要 | **不做**（AI 不做） |

### 26.7 收拢成一句话

Safari 的骨架其实就三样：**底部悬浮栏 + 一个页面菜单 + 从底升起的面板**——这正好是我们 23 节已经定的方案，方向对了。要在 23 节基础上补的 Safari 味细节：

1. **页面菜单**（字号/阅读器/桌面版/全屏/网站设置/翻译一个钮收走）——0.3.1 菜单抽屉就是它的落点。
2. **全屏=隐藏工具栏**，点底部唤回——0.3.1。
3. **隐藏干扰项** + **阅读器**——0.4 双件套。
4. **标签页组** + **无痕锁**——0.3.2/0.4。
5. **任何网页"作为 App 打开"**——跟第 25 节小程序合流，0.5。

### 26.8 资料来源

- Apple 支持：iPhone 的 Safari 设置、无痕浏览、标签页整理、隐藏干扰项、阅读器（support.apple.com/zh-cn 各指南）
- Apple 官网 Safari 产品页（apple.com.cn/safari）
- Apple《iOS 26 新功能》官方 PDF：悬浮标签栏三布局、"添加到主屏幕=网页变 App"、全浏览防指纹、网页扩展打包
- WebKit 官方博客 Safari 26 特性
- iGeeksBlog「42 Safari Tips and Tricks」、GuidingTech「37 Cool Safari Tips」、Actualidad iPhone 隐藏功能帖

### 26.9 阅读模式：Safari 的灵魂，我们怎么做（v0.9.10 展开）

**先说结论：能做，而且不用自己造轮子。** GeckoView 自带火狐那套 Reader 引擎，内核直接吐现成的正文。

**内核给什么**：

- `ReaderModeController`：检测当前页能不能进阅读模式（`checkReaderMode()`），进（`activate()`）、退（`deactivate()`）
- 状态回调：`AVAILABLE`（可进）/ `ACTIVE`（已在阅读模式）/ `UNAVAILABLE`（这页不行）
- 内容回调：标题、摘要、站点名、阅读时长、正文 HTML——**排版提取是内核做的，不是我们爬**

**入口**：

地址栏右侧一个「≡」图标，只在 `AVAILABLE` 时点亮；不可用的页面灰着，不误导。点一下进阅读模式，再点退出。

**阅读视图长什么样**：

```
┌────────────────────────────┐
│ ←  站点名 · 8 分钟阅读      │  ← 顶栏，退出按钮在左
│                            │
│      文章大标题              │
│      副标题 / 摘要           │
│                            │
│   ┌──────────────────┐     │
│   │      配图         │     │  ← 图片自适应宽度，点击看大图
│   └──────────────────┘     │
│                            │
│   正文正文正文正文正文…      │  ← 行高 1.7，段间距 1em，两端对齐
│                            │
└────────────────────────────┘
        底部悬浮胶囊：
     A-  A+   背景   目录   分享
```

**五个能调的东西**：

| 项 | 规格 |
| --- | --- |
| 字号 | A- / A+ 五档（80%–160%），按站点记忆 |
| 背景 | 白 / 米黄 / 夜间三档，默认跟系统深浅色 |
| 字体 | 系统默认 / 衬线两档（0.4 先做系统默认） |
| 目录 | 长文按 h1–h3 生成，点章节跳转 |
| 图片 | 单击全屏查看，双指缩放 |

**必须处理的细节**：

1. **不是所有页面都能进**：首页、列表页、商品页内核会判 `UNAVAILABLE`，按钮灰掉，别硬进。
2. **进入时保留滚动位置**：退出阅读模式回到原网页的同一段，不能跳回顶部。
3. **夜间模式反色**：正文和图片都要处理，图片不能跟着反色（只调亮度）。
4. **按站记忆**：每站记住"字号 + 背景 + 是否自动进阅读模式"，存在 Room 里。
5. **阅读模式里点链接**：目标页能用阅读模式就继续用，不能用就退回普通网页。
6. **代码块和表格**：正文里的 `<pre>` 要能横向滚动，表格不能挤成一团。

**和 Safari 的差距（如实说）**：

- Safari 有"自动使用阅读器"按站点开关——**我们做**。
- Safari 的阅读器能处理更复杂的排版（多栏、图文混排）——**内核引擎水平接近，但个别站点会漏图**。
- Safari 能生成"网页摘要"——**不做**（不碰 AI 摘要）。

**排期**：0.4 第一项。0.3.1 先把 19 项 P0 清零，不插队——阅读模式是加分项，JS 弹窗和复制文字是及格线。

### 26.10 GPU 与 3D 渲染：能跑，而且默认开（v0.9.10）

**结论：支持调用 GPU，默认就是开着的，不用你手动开。**

GeckoView 的渲染走 Android 的 EGL/OpenGL ES（新版还会用 Vulkan 路径），网页里的 3D 内容直接吃 GPU。具体能力：

| 能力 | 支持情况 | 说明 |
| --- | --- | --- |
| **WebGL 1.0** | 支持，默认开 | Three.js、Babylon.js 这类库能跑 |
| **WebGL 2.0** | 支持，默认开 | 取决于设备 GLES 3.0+，中端机都有 |
| **Canvas 2D 硬件加速** | 支持 | 图表、小游戏不卡 |
| **CSS 3D 变换** | 支持 | 卡片翻转、3D 轮播 |
| **WebAssembly** | 支持 | Unity/Godot 导出的网页游戏能跑 |
| **视频硬解** | 支持 | H.264 全系；VP9/AV1 看设备 |
| **WebGPU** | 看内核版本 | 161 已有实验实现，需要 pref 开启；先探测再启用，不硬吹 |
| **DRM（Widevine）** | 有限 | Netflix 这类播不了，见 29.5 |

**我们的处理**：

1. **不为了省电关硬件加速**。有些浏览器默认关 WebGL 省电，我们不干——3D 是网页的一部分。
2. **加一个「图形能力」页**（开发者工具里），类似电脑上的 `chrome://gpu`：
   - 渲染器名称（GPU 型号 / 是否软件渲染）
   - WebGL 版本、最大纹理尺寸、最大渲染缓冲
   - WebGPU 是否可用
   - 视频解码能力
   - 一键复制检测结果（方便反馈问题）
3. **软件渲染回退要提示**：如果设备驱动被内核拉黑、退到软件渲染，页面上给一条"当前为软件渲染，3D 性能受限"，别让用户以为是手机坏了。
4. **别踩已知的坑**：GeckoView 是硬件渲染面，绝不能塞进任何离屏图层做玻璃取样（会把渲染进程搞崩），这条在 23.3 已经写死。

**能跑到什么程度**：Three.js 的常规场景（几千个面、带纹理）在中端机上 30–60fps；复杂场景（十万面以上、实时阴影）会掉帧。比 Chrome 略逊——Chrome 有 ANGLE 做图形层翻译，GeckoView 走原生 GL。但"能跑"和"跑不动"是两回事，我们是能跑那一档。

**验收**：打开 `webglreport.com` 和三个 Three.js 示例页，帧率和画面正常即通过。

---

## 27. 开发者工具 + 数据管理（v0.9.2 新增，你临时点名）

### 27.1 一句话

浏览器不能只会"看网页"，还得能"查问题、调接口、搬数据"。这一节四块：**运行日志、网络请求调试、网络日志页、备份与恢复**，入口统一挂在菜单的「开发者工具」下。

四块都是独立页面 + 独立数据，不碰底栏和网页渲染，所以不单开版本，直接并进 0.3.1 一起出包。

### 27.2 运行日志：把黑盒打开

现在出问题只能连电脑抓 logcat，普通用户根本做不到。改成应用内自己记一份：

| 项 | 规格 |
| --- | --- |
| 缓冲 | 4000 条环形，写满挤掉最老的，内存几 MB 封顶 |
| 级别 | D 调试 / I 信息 / W 警告 / E 错误 |
| 格式 | `15:32:07.418 I/Tab: 新建标签 #3 → about:blank` |
| 线程 | 后台线程写入统一投递主线程，避免 Compose 状态崩 |
| 双写 | 同时写 logcat 一份，adb 在场时两处都能看 |

**记什么（第一版就这些，宁多勿少）**：

- App 启动、内核初始化、内核版本
- 标签页：新建、关闭、切换、关闭全部
- 导航：开始加载哪个地址、加载结束成功/失败、标题变化、进度到 100
- 重定向守卫：拦了谁、什么原因（跳数超限 / 跨站）
- 下载：开始、完成、失败
- 网络请求：方法、地址、状态码、耗时（跟 27.4 同一份数据）
- 备份：开始、完成、字节数、恢复了哪些文件
- 异常：捕获到的 Throwable 连堆栈一起摊平

**页面能力**：级别筛选（全部 / 信息以上 / 警告以上 / 仅错误）、关键字搜索（内容 + 标签）、复制全部、清空、导出 `.log` 文件。

### 27.2.1 日志设置与自动清理（v0.9.4 补）

日志页右上角一个齿轮，点开从底部升起设置面板。面板分三组：

| 设置项 | 控件 | 说明 |
| --- | --- | --- |
| 记录日志 | 开关 | 总开关。关掉之后新日志一条不写，已有日志保留不删 |
| 永久保留 | 开关 | **打开 = 永远不删除**，下面的规则全部失效 |
| 保留天数 | 数值（点开选） | 默认 14 天；可选 7 / 14 / 30 / 90 天 / 不限 |
| 大小上限 | 数值（点开选） | 默认 200 MB；可选 50 / 100 / 200 / 500 MB / 不限 |

**清理规则（按你口述的写死）**：

1. 「永久保留」打开 → 永远不删，管你多少天多少 MB。
2. 「永久保留」关闭 → 按规则执行：
   - 先按时间删：早于"保留天数"的日志整条删掉；
   - 再看库大小：超过"大小上限"就从最老的开始删，删到上限的 80% 停手（留点余量，避免每写一条就触发一次）。
3. 「永久保留」关闭、但两个规则都设成"不限" → 不执行任何删除，日志当临时数据存着（你说的"只负责临时存储"）。

**红线**：

- 清理只对 `run_log`、`net_log` 两张表执行 DELETE，**绝不碰书签、历史、标签会话**。
- 清理走数据库事务，删一半失败会回滚，不会留下半截状态。
- 触发时机：启动时跑一次 + 每写满 200 条跑一次，不在每一条日志后面查库（省电）。

**默认值**：记录日志开、永久保留关、14 天、200 MB。

### 27.3 网络请求调试：手机上的小 Postman

你说得对，这是开发者的刚需——躺床上想试个接口，不用开电脑。

**请求侧**：

| 项 | 规格 |
| --- | --- |
| 方法 | GET / POST / PUT / PATCH / DELETE / HEAD / OPTIONS |
| 地址 | 不写协议自动补 `https://`，非法地址直接提示不发出 |
| 请求头 | 多行文本，一行一个 `Name: Value`，空行忽略 |
| 请求体 | 多行文本，配 Content-Type（默认 `application/json`，可改 `text/plain`、`application/x-www-form-urlencoded`） |
| 超时 | 连接 20 秒 / 读写 40 秒 |
| 重定向 | 自动跟随 |

**响应侧**：

- 状态码（2xx 绿、3xx 黄、4xx 橙、5xx 红、网络错误灰）+ 耗时（毫秒）+ 响应大小
- 响应头（可展开）
- 响应体预览，**上限 256KB**，超了截断并标注"只显示前 256KB"
- 一键复制响应体；一键把这次请求原样再发一遍
- 成功/失败都记进 27.4 的网络日志

**实现**：OkHttp（工程里本来就有，下载和网络探测在用），不引新库。请求在 IO 线程跑，结果回主线程渲染。

### 27.4 网络日志页：每条请求留痕

App 自己发的每个请求都落一条，跟 27.3 共用同一个记录器（OkHttp 层统一收口，以后新增的下载、更新检查自动带上）。

| 项 | 规格 |
| --- | --- |
| 容量 | 800 条，新的在最上面 |
| 列表行 | 时间 · 方法 · 状态码 · 耗时 · 域名+路径 · 大小 |
| 详情 | 完整 URL、请求头、响应头、响应体预览（4KB）、错误信息 |
| 过滤 | 全部 / 只看失败、关键字搜索 |
| 操作 | 清空、导出文本 |

**说明白一件事**：这里记不到网页内部的图片、脚本、XHR。GeckoView 有它自己的网络栈，不走 OkHttp；要抓那些得用内核的网络代理接口，属于另一套东西，而且抓全量流量对手机浏览器是负担。这一页的定位是"App 自己的后台请求账本"，不是网页抓包器。

### 27.5 备份与恢复：一个包把家搬走

**包里装什么**：

| 文件 | 内容 | 说明 |
| --- | --- | --- |
| `lumen.db` | 书签、历史、搜索引擎、运行日志、网络日志、标签会话 | 一个 SQLite 库管全部，见第 28 节 |
| `settings/lumen_settings.xml` | 设置（SharedPreferences 原文件） | 可选，默认带上 |
| `meta.json` | 版本号、备份时间、包含项、db 版本号 | 恢复时校验用 |

> 早期方案里是 `bookmarks.json` / `history.json` / `search_engines.json` 三个散文件，v0.9.3 起合并进 `lumen.db`。
> 设置保持原文件不动——它就是一份 XML，没必要塞进库里。

**两种格式**：

1. **普通备份 `.zip`**：就是上面这些文件的压缩包，任何解压软件都能打开，方便你自己翻。
2. **加密备份 `.lumbak`**：zip 整体走 **AES-256-GCM** 加密，密钥用 **PBKDF2WithHmacSHA256** 从密码派生（12 万轮、16 字节随机盐、12 字节随机 IV、128 位认证标签）。

加密包的文件结构：

```
"LUMENBAK" (9 字节) | 版本位 0x01 (1) | 盐长度 (1) | 盐 | IV 长度 (1) | IV | 密文
```

没有密码时，文件里连"这是个 zip"都看不出来；密码错，GCM 校验直接失败，不会解出半截脏数据。

**恢复**：

- 支持自动识别普通包 / 加密包，加密包要求输密码
- **只认白名单条目**（上表那几个），压缩包里塞 `../../` 之类的路径一律丢弃，防路径穿越
- 覆盖写回后：书签、历史、搜索引擎立即生效；设置类要重启应用（SharedPreferences 已被系统缓存），页面会明确提示

**文件选择**：走系统文件选择器（SAF），导出让你选存哪、恢复让你选读哪个，**不需要任何存储权限**。

**默认文件名**：`流光备份-2026-12-06-1530.zip` / `流光备份-2026-12-06-1530.lumbak`。

### 27.6 入口与信息架构

主菜单加一项「开发者工具」，点进去是二级列表：

```
开发者工具
├── 运行日志        实时时间线，查问题用
├── 网络请求        发 GET/POST，调接口
├── 网络日志        后台请求账本
└── 备份与恢复      导出 / 导入，可加密
```

子页面左上角返回，回到这个列表；列表再返回，回到浏览器。

### 27.7 边界：不做什么

- **不抓内核页面流量**：不做中间人解密，不做网页资源抓包。要抓包请用电脑上的 Charles / mitmproxy。
- **备份不含敏感凭据**：不放密码、Cookie 库、网页缓存、登录态。搬过去要重新登录，这是故意的。
- **密码不落盘**：加密备份的密码只在导出那一刻的内存里，不存、不记忆。
- **不上传**：备份包只写到你自己选的位置，App 不偷偷传任何地方。
- 不做云同步（你之前否过）。

### 27.8 验收清单（照这个挑刺）

1. 随便开个网页，进「运行日志」，能看到这条加载的完整时间线（开始 → 标题 → 结束）。
2. 网络请求页发一个 GET 到 `https://httpbin.org/get`，返回 200，响应体里能看到你的 IP 和 UA。
3. 发一个 POST JSON 到 `https://httpbin.org/post`，返回体里 `json` 字段和你填的一致。
4. 地址故意写成 `https://不存在的域名.xyz`，要给出错误提示，耗时合理（不是卡死）。
5. 进「网络日志」，刚才那几条都在，点开能看到请求头和响应头。
6. 导出普通备份 → 清应用数据 → 恢复 → 书签、历史、搜索引擎都回来。
7. 导出加密备份，恢复时输错密码：必须明确报"密码不对/文件损坏"，不能半成功。
8. 拿文本编辑器打开加密包：一堆乱码，看不到 JSON 字样。
9. 解压普通备份：只能看到 27.5 表里那几个文件，没有 cookie、没有密码。

### 27.9 排期与实现状态

- 版本：**0.3.1-alpha01 一起出**。
- 代码：日志总线、网络日志、请求客户端、备份引擎、四个页面已写完，正在接线和编译。
- 后续（0.3.2 再看）：常用请求收藏夹、请求历史回填、cURL 导入/导出、备份定时提醒。

---

## 28. 数据层：JSON 退场，换 Room/SQLite（v0.9.3 定案）

### 28.1 结论先说

**换。** 业务数据全部收进一个 SQLite 库 `lumen.db`，用 Room 管。备份时这个库整个打包进 zip，设置类保持原文件，不给你甩一个裸 db。

### 28.2 为什么 JSON 撑不住

| 场景 | JSON 做法 | 问题 |
| --- | --- | --- |
| 历史涨到几万条 | 每次写入把整个 List 序列化再覆盖 | 主线程卡顿、耗电、闪存磨损 |
| 搜索历史里的关键词 | 全量遍历内存列表 | 没有索引，数据越多越慢 |
| 后台线程写日志 | 多个线程改同一个 List | 互相覆盖，甚至崩 |
| 500 个休眠标签 | 每次改动整份重写 | 写放大严重 |
| 按时间段清历史 | 全量过滤再重写 | 做不了"只删最近一小时" |

Room 的价值不是"高级"，是**按行写、按条件查、有索引、有事务**。日志一条一条插进去，历史按时间倒序取前 50 条，都是数据库的本职。

### 28.3 表结构

一个库 `lumen.db`，六张表：

| 表 | 主键 | 字段 | 用途 |
| --- | --- | --- | --- |
| `bookmarks` | `url` | title, createdAt, sortOrder | 书签，url 天然去重 |
| `history` | id 自增 | url, title, visitedAt | 历史；url 建唯一索引，同一地址只留最新 |
| `engines` | `id` | name, queryUrl, suffix | 自定义搜索引擎（内置的不入库，写死在代码里） |
| `tabs` | `id` | url, title, position, lastActiveAt, sleeping | 标签会话；休眠标签只存这几列，几 KB |
| `run_log` | id 自增 | at, level, tag, message | 运行日志；`at` 建索引，按级别过滤 |
| `net_log` | id 自增 | at, method, url, status, millis, reqBytes, respBytes, error, reqHeaders, respHeaders, respPreview, source | 网络请求日志；`at` 建索引 |

设计取舍：

- **书签用 url 当主键**：现在的语义就是同一地址不重复收藏，天然主键，省一个自增 id。
- **历史 url 唯一索引 + `OnConflictStrategy.REPLACE`**：重复访问同一个地址就是更新时间戳，一条语句解决。
- **日志表定容量**：运行日志留最近 4000 条、网络日志留最近 800 条，插入后按 `COUNT(*)` 超了就删最老的。数据库不会无限长。
- **内置搜索引擎不入库**：它们是代码里的常量，入库反而多一份要同步的数据。

### 28.4 网页缓存到底有没有（先把这个误会解开）

**有，而且一直是开着的。**

GeckoView 是完整的内核，HTTP 缓存是它自己管的：磁盘缓存 + 内存缓存，默认开启，落在应用私有目录的 profile 里（`/data/data/com.lumen.browser/files/mozilla/…`）。网页第二次打开、图片、CSS、JS 都会走缓存，这部分我们没写过一行代码，也不需要写。

之前说"没有数据"，指的是 **书签、历史、设置这些业务数据**，跟网页缓存是两码事。

我们能控的是：

- 清缓存：`GeckoRuntime` 提供清理接口，0.3.2 做"清除浏览数据"时接上（缓存/历史/Cookie 分开勾）
- 无痕：无痕会话不落盘（0.3.2）
- 备份**不包含**网页缓存：体积几百 MB、换机没意义、还可能带隐私，明确排除

### 28.5 旧数据迁移（不能丢）

首次启动跑一次迁移：

1. 查 `PRAGMA user_version` 或一个 `migration_done` 标记，没跑过才继续
2. 读 `bookmarks.json` / `history.json` / `search_engines.json`
3. 批量插入数据库（一个事务）
4. 成功后把旧文件改名成 `.migrated.bak`，不删，留着兜底
5. 任何一步失败：事务回滚，标记不写，旧文件不动，下次启动重试

迁移只在第一次启动发生，几百毫秒的事，不用给用户看进度条。

### 28.6 备份怎么打（照你的要求）

**一个 zip，里面装：**

```
流光备份-2026-12-06-1530.zip
├── lumen.db                     ← 业务数据全在这一个文件里
├── settings/lumen_settings.xml  ← 设置保持原文件
└── meta.json                    ← 版本、时间、db 版本号、包含项
```

不给你一个裸 `.db`，因为单独一个 db 文件既没有版本信息也没有设置，恢复时还得问你"设置要不要"。

**拷 db 之前必须做一件事**：SQLite 开了 WAL 模式时，最新写入还在 `-wal` 文件里，直接拷主库会丢最后几条。所以导出流程是：

1. `PRAGMA wal_checkpoint(TRUNCATE)` —— 把 WAL 内容并回主库
2. 关掉数据库连接（或确保没有写事务）
3. 复制 `lumen.db`

**恢复流程**：

1. 先 `PRAGMA integrity_check` 校验包里的 db 是不是好的
2. 关库 → 覆盖 `lumen.db` → 重开
3. 设置文件覆盖后提示重启（SharedPreferences 有缓存）

**加密**：整个 zip 再走 AES-256-GCM，跟 27.5 的参数一致（PBKDF2 12 万轮、16 字节盐、12 字节 IV、128 位标签）。加密包后缀 `.lumbak`。

**版本兼容**：`meta.json` 里记 db 的 `user_version`。恢复时如果包里的版本比当前高，直接拒绝并提示"备份来自更新版本"；比当前低就走 Room 迁移。

### 28.7 依赖与构建（有个坑先说）

- Room `2.8.1`（工程里早写好了，一直没启用）
- 注解处理走 **KSP**
- **坑**：`libs.versions.toml` 里 KSP 写的是 `2.2.20-2.0.4`，那是配 Kotlin 2.2.20 的；工程用的是 Kotlin 2.4.21，版本对不上，编译会直接报错。按 Kotlin 官方说明，KSP 2.3.12 起支持 KGP 2.3.20–2.4.x，所以改成 **`2.3.15`**。
- Schema 导出到 `app/schemas/`，进仓库。以后改表结构必须能看到历史版本，不然写不出迁移。

### 28.8 验收清单

1. 加一个书签，杀进程再打开，书签还在。
2. 历史里塞 1000 条（或正常用几天），打开历史面板不卡、滚动顺。
3. 运行日志杀进程重开，上一次的日志还在（原来只在内存，现在落库）。
4. 网络日志同样，重开还在。
5. 导出备份，解压：里面有 `lumen.db`、`settings/lumen_settings.xml`、`meta.json`，没有 cookie、没有缓存。
6. 用任意 SQLite 工具打开 `lumen.db`，六张表都在，书签条数对得上。
7. 清应用数据后恢复备份，书签、历史、自定义搜索引擎全部回来；设置提示重启，重启后生效。
8. 恢复一个被改坏的 db：必须报"文件损坏"，不能把好数据覆盖掉。

### 28.9 排期

- 并进 **0.3.1**，跟开发者工具一起出包。
- 顺序：依赖配置 → 建库建表 → 迁移器 → 改三个 Store → 日志/网络日志落库 → 备份改 db 方案 → 编译出包。

---

## 29. 缺陷排查：不接就完蛋的地方（v0.9.9）

### 29.1 怎么查的

两条线交叉，不靠拍脑袋：

1. **把 GeckoView 的 delegate 全过一遍**——`ContentDelegate`、`NavigationDelegate`、`ProgressDelegate`、`PromptDelegate`、`PermissionDelegate`、`SelectionActionDelegate`、`ScrollDelegate`、`MediaDelegate`、`HistoryDelegate`。**每个没实现的方法问一句：不实现的话用户会遇到什么？**
2. **把用户从打开到关掉的全路径走一遍**——启动 → 输网址 → 加载 → 交互 → 下载/上传 → 切后台 → 转屏 → 回来 → 关掉 → 再打开。

判级标准：

- **P0 致命**：点了没反应、页面打不开、数据丢了、脚本卡死。用户会直接判"这浏览器是坏的"。
- **P1 严重**：能用但断层，比如没有复制、没有分享、PDF 只能下载。
- **P2 打磨**：不影响完成任务，只影响顺手程度。

### 29.2 P0 致命（19 项，必须全绿）

| # | 场景 | 不做的后果 | 内核入口 | 0.3.0 状态 | 排期 |
| --- | --- | --- | --- | --- | --- |
| 1 | **JS 弹窗 alert/confirm/prompt** | 脚本永久卡住，按钮全死 | `PromptDelegate` | 空 | 0.3.1 |
| 2 | **长按选文字后的复制菜单** | 长按网页文字没有任何菜单，**用户根本复制不了字** | `SelectionActionDelegate` | 空 | 0.3.1 |
| 3 | 文件上传 | 点"选择文件"没反应 | `PromptDelegate.onFilePrompt` | 空 | 0.3.1 |
| 4 | 下载 | 点下载链接没反应，或页面直接跳成乱码 | `ContentDelegate.onExternalResponse` | 空 | 0.3.1 |
| 5 | 定位/相机/麦克风权限 | 网站地图、扫码、视频通话全废 | `PermissionDelegate` | 空 | 0.3.1 |
| 6 | 新窗口 / `target=_blank` | 点链接没反应 | `NavigationDelegate.onNewSession` | 空 | 0.3.1 |
| 7 | 外部协议 tel/mailto/intent:// | 点电话号、支付宝、微信全没反应 | `NavigationDelegate.onLoadRequest` | 空 | 0.3.1 |
| 8 | 网页全屏视频 | 全屏按钮点了没反应 | `ContentDelegate.onFullScreen` | 空 | 0.3.1 |
| 9 | 长按链接/图片/视频 | 没有保存图片、没有新标签打开 | `ContentDelegate.onContextMenu` | 空 | 0.3.1 |
| 10 | HTTP 认证（401） | 路由器后台、内网系统进不去 | `PromptDelegate.onAuthPrompt` | 空 | 0.3.1 |
| 11 | 弹窗拦截（window.open） | 网站开新窗静默失败，用户不知道被拦了 | `PromptDelegate.onPopupPrompt` | 空 | 0.3.1 |
| 12 | 渲染进程崩溃 | 白屏，没有任何提示，用户以为手机坏了 | `ContentDelegate.onCrash` | 空 | 0.3.1 |
| 13 | 证书错误 | 危险站点直接进，或白屏无解释 | `NavigationDelegate.onLoadError` | 空 | 0.3.1 |
| 14 | 加载失败（断网/域名错） | 停在骨架屏干等 | `onLoadError` + `ProgressDelegate` | 半 | 0.3.1 |
| 15 | 返回键 | 按一下直接退出 App | `BackHandler` | **已做** | — |
| 16 | 转屏丢标签 | 横屏一下，所有标签没了 | 状态管理 | **有 bug** | 0.3.1 |
| 17 | 进程被杀后恢复 | 切出去回微信，回来全空 | `onSessionStateChange` + 持久化 | 空 | 0.3.1 |
| 18 | 页面内输入框被键盘挡住 | 打字看不见自己打什么 | `WindowInsets` + 滚动 | 半 | 0.3.1 |
| 19 | 首次加载白屏 | 打开网页一片白，几秒才出内容 | 已修（`coverUntilFirstPaint`） | **已做** | 验证 |

### 29.3 P1 严重（21 项）

| # | 场景 | 不做的后果 | 排期 |
| --- | --- | --- | --- |
| 1 | 页面内查找 | 长文章找不到关键词 | 0.3.1 |
| 2 | 桌面版网站切换 | 部分网站移动版功能残缺，切不了 | 0.3.1 |
| 3 | 分享当前页 | 只能自己看，发不出去 | 0.3.1 |
| 4 | 复制链接 | 只能手打地址 | 0.3.1 |
| 5 | 字号缩放 | 老人看不清 | 0.3.1 |
| 6 | PDF 链接 | 点了直接下载，不能预览 | 0.4 |
| 7 | 下载管理页 | 下完找不到文件在哪 | 0.3.1 |
| 8 | 下载通知（Android 13+ 要通知权限） | 后台下载完成没提示 | 0.3.1 |
| 9 | 断网提示 | 一直转圈，不知道是没网 | 0.3.1 |
| 10 | 打印 | 网页打不出来 | 0.4 |
| 11 | 添加到主屏幕（PWA） | 常用网站不能一键进 | 0.4 |
| 12 | 媒体播放通知 | 切走后不知道在放什么，也停不了 | 0.4 |
| 13 | 画中画 | 看视频切走就断 | 0.4 |
| 14 | 扫码 | 看到二维码只能截图再用别的 App | 0.4 |
| 15 | 自动填充 / 密码保存 | 每次登录手打 | 0.4 |
| 16 | 无痕浏览 | 隐私需求满足不了 | 0.3.2 |
| 17 | 清除浏览数据 | 缓存/历史/Cookie 清不掉 | 0.3.2 |
| 18 | 站点图标 | 标签页全是灰球，认不出 | 0.3.1 |
| 19 | 页面加载进度 | 不知道加载到哪了 | **已做** |
| 20 | 强制缩放（viewport 修复） | 百度百科那种大字 | 0.3.1 实验包 |
| 21 | 表单验证提示 | 提交了没反应，不知道哪填错 | 内核自带，验证即可 |

### 29.4 P2 打磨（12 项）

下拉刷新、手势前进后退、滚动收起地址栏、暗色网页强制、视频手势（亮度/音量）、横屏适配、分屏适配、长标题滚动、地址栏智能补全、历史搜索、书签排序、Tab 预览图。

### 29.5 内核本身做不到的（明确不承诺，别当 bug 报）

| 能力 | 现状 | 我们的处理 |
| --- | --- | --- |
| **DRM 流媒体**（Netflix、Spotify、部分付费视频） | 通过 Android MediaDrm 接入 Widevine，**默认关**，pref 可开 | 设置里给开关 + 设备等级检测，见 29.5.1；等级看手机是 L1 还是 L3 |
| **内置 PDF 预览** | GeckoView 不渲染 PDF | 走下载，0.4 用 pdf.js 在本地打开 |
| **Web Bluetooth / USB / NFC** | 不支持 | 网页调用时提示不支持 |
| **Payment Request API** | 不支持 | 网页支付走跳转，不用原生支付面板 |
| **部分 PWA 安装** | 只支持基础 manifest | 按 25 节自己的小程序方案走 |
| **Chrome 扩展** | 不支持，只认 XPI | 已有 CRX→XPI 转换器，转完再装 |
| **某些网站的 UA 检测** | 内核 UA 是 Firefox Android，个别站会拦 | 提供"伪装成 Chrome UA"开关（0.4） |

### 29.5.1 关于 Widevine L1：能开，但等级看手机（v0.9.12 更正）

**先认个错**：上一版写"做不到"是错的。GeckoView 不是没有 Widevine，是**默认关着**。

#### 火狐安卓版是怎么做的

Firefox for Android 走的是 **Android 系统的 `MediaDrm` API**，不是自己打包一个 CDM 二进制。内核里有两个开关：

```
media.eme.enabled = true                    // 打开 EME（加密媒体扩展）
media.mediadrm-widevinecdm.visible = true   // 让 Widevine CDM 可见可用
```

两个都打开，重启浏览器，就能播 Widevine 加密的内容。密钥由系统 MediaDrm 提供，**安全等级跟着设备走**：手机在 TEE 里烧了 L1 证书就是 L1，没有就是 L3。

这就是为什么有人说"火狐安卓能看 Netflix"，有人说"不能"——差别在 pref 开没开、设备是 L1 还是 L3。

#### 我们怎么做

本工程 `GeckoRuntimeSettings` 已经开了 `aboutConfigEnabled(true)`，所以这条路对我们同样通。做法：

1. **设置里加一个「DRM 内容播放」开关**，默认关。
2. 打开时写入上面两个 pref，并提示"需要重启浏览器生效"。
3. **同时检测设备等级**：用 `MediaDrm(WIDEVINE_UUID).getPropertyString(PROPERTY_SECURITY_LEVEL)` 查，显示"你的设备：L1（支持高清）/ L3（通常 480p）/ 不支持"。
4. 开关旁边写清楚隐私代价：CDM 运行时能拿到设备标识，版权方可能据此识别设备。
5. 播放失败时按真实原因提示，不糊弄：
   - 设备不支持 → "这台手机没有 Widevine"
   - 只有 L3 → "设备为 L3，该网站可能只给标清"
   - 网站拒绝 → "网站拒绝了此浏览器的播放请求"

#### L1 / L3 到底差在哪

| 等级 | 密钥放哪 | 能播什么 | 谁能给 |
| --- | --- | --- | --- |
| **L1** | 芯片 TEE 安全区 | Netflix 1080p/4K、Disney+ 高清 | 手机厂商在出厂时烧证书 |
| **L3** | 普通内存（软件解密） | 通常 480p，部分站点直接拒播 | 系统软件层就有 |
| 无 | — | 播不了 | 少数低端机/定制 ROM |

**我们控制不了等级**：这是手机出厂时定的，浏览器只能如实读取。旗舰机普遍 L1，中低端机很多只有 L3。

#### 现实预期（别抱太大希望，也别完全放弃）

- **技术上通了**：内核能解 Widevine，能播。
- **Netflix 认不认是另一回事**：它还会看 UA、CDM 版本、HDCP、设备认证。Firefox 系浏览器经常被它挡在门外。
- **B 站、YouTube、抖音**：本来就不依赖 Widevine L1，不受影响。
- 所以这个开关的定位是"能开就开，开不了别怪浏览器"，而不是"开了就能看 4K Netflix"。

### 29.5.2 为什么不上 WebView 双内核（v0.9.13）

你的思路是对的：**WebView 确实支持 Widevine**，而且比 GeckoView 更"原生"——它本身就是 Chromium，EME 实现成熟。但这条路走不通，原因是 Netflix 的门槛根本不在 Widevine。

#### 真正的门槛：VMP

Netflix 这类站点除了 Widevine，还要求播放器通过 **VMP（Verified Media Path，可信媒体路径）** 认证。这是 Google 发给"可信播放器"的一张证，防止有人拿到解密后的内容再录屏。

事实（Vuplex 官方文档原文意思）：

> 即使开启了 Widevine，部分流媒体站点仍然播不了，因为它们只允许通过 VMP 认证的播放器。**Netflix 就要求 VMP**。Android 上的系统 WebView（`android.webkit.WebView`）**不支持 Widevine VMP**。

再加一条：**WebView 的 UA 里带 `; wv`**，Netflix 一看这个标记就直接拒绝，连试都不试。

所以：

| 内核 | Widevine | VMP | Netflix 网页 |
| --- | --- | --- | --- |
| GeckoView | 支持（默认关，pref 可开） | 无 | 播不了 |
| Android WebView | 支持 | **官方不支持** | 播不了 |
| Chrome for Android | 支持 | **有**（Google 自己的） | 能播 |
| Brave Android | 支持（默认关，手动开） | 无 | 播不了 |

**只有 Google 自己的 Chrome 有 VMP。** 这也是为什么 Brave 在安卓上也得让用户手动开 Widevine，而且开了也未必能看 Netflix。

#### 换 WebView 的代价（顺便算笔账）

就算不谈 Netflix，把内核换掉意味着：

- 两套内核共存，APK 体积翻倍（GeckoView 已经 95MB）
- Cookie、历史、书签、密码要跨内核同步，做不到完全一致
- 扩展系统（XPI）只有 GeckoView 有，WebView 没有
- 指纹防护、ETP、Reader 引擎全部要重写
- 之前否掉"WebView 套壳"的理由依然成立：功能天花板低

**结论：换 WebView 解决不了 Netflix，还会把现有的一切推倒重来。不做。**

**那到底怎么才能看 Netflix？** 三条路，都不在我们手里：

1. 用 Chrome（Google 自家，有 VMP）
2. 用 Netflix 官方 App（最省事，我们负责唤起它）
3. 等 Mozilla 哪天拿到 VMP（目前没有计划）

我们的定位很清楚：**普通网页、非 VMP 的 DRM 站点，尽量支持；Netflix 这类，老老实实引导到 App。**

### 29.5.3 UA 我们确实能改，但它只过第一道门（v0.9.14）

**你说得对，UA 是壳层说了算。** GeckoView 有 `GeckoSessionSettings.userAgentOverride`，想写什么写什么：

```kotlin
session.settings.userAgentOverride =
    "Mozilla/5.0 (Linux; Android 15; SM-S928B) AppleWebKit/537.36 (KHTML, like Gecko) " +
    "Chrome/141.0.0.0 Mobile Safari/537.36"
```

设完之后，网页看到的就完全是一条 Chrome 的 UA，内核是 Gecko 这件事它不知道。

**但 Netflix 不是只看这一条字符串。** 它的检测是一条链：

| 层 | 它问什么 | 改 UA 能不能过 |
| --- | --- | --- |
| 1 | UA 里是不是支持的浏览器和版本 | **能** |
| 2 | `navigator.requestMediaKeySystemAccess()` 能不能拿到 Widevine | 改了 UA 反而更糟——它按 Chrome 的能力期望，我们给不出 |
| 3 | CDM 版本号对不对 | 不能 |
| 4 | **是不是 VMP 认证的播放器** | 不能（这是签名，不是字符串） |
| 5 | HDCP 版本够不够（外接屏） | 不能 |
| 6 | 设备/账号地区 | 不能 |

**实测也印证了这点**：Vivaldi 论坛上有人把 UA 改成 Chrome、甚至 Edge，Netflix 照样弹"你的浏览器不受支持"。改 UA 能骗过第一眼，骗不过第二眼。

**那我们还要不要做 UA 切换？要。** 因为大量普通网站（老政府站、学校系统、部分银行）只做第一层检测，一看到 `Firefox` 就提示"请使用 Chrome/Edge 访问"。这种站改个 UA 就能进，收益很实在。

所以 0.4 的功能清单里加两条：

1. **伪装成 Chrome UA**（全局开关，默认关，按站点记忆例外）
2. **请求桌面版网站**（0.3.1 已有，UA 和 viewport 一起切）

**别指望的**：Netflix、Disney+ 这类 VMP 站点，改 UA 只会让它更快拒绝——因为它以为在跟 Chrome 说话，结果能力对不上。

### 29.6 修复顺序

1. **先把 19 项 P0 清零**（0.3.1），一项不落。
2. 再补 P1 里 0.3.1 那批（查找、桌面版、分享、复制、字号、下载管理、断网提示、站点图标）。
3. 0.3.2 做隐私那批（无痕、清数据）。
4. 0.4 做 PDF、打印、PWA、媒体、扫码、密码。

### 29.7 出包前回归清单（15 步，每版照着点）

1. 打开一个网页，能正常显示，不白屏。
2. 网页弹 `alert`，能看到我们的对话框，点「好」脚本继续。
3. `confirm` 点取消，网页拿到 false（用测试页验证）。
4. 长按一段网页文字，能选中并出现复制菜单，复制成功。
5. 长按一张图片，能保存到相册/下载。
6. 点一个 `target=_blank` 链接，开新标签而不是没反应。
7. 点一个 `tel:` 链接，弹确认框。
8. 打开一个需要 HTTP 认证的地址，能输账号密码进去。
9. 视频网站点全屏，能横屏全屏播放，返回能退出。
10. 上传一张本地图片到网页表单，能选到文件。
11. 下载一个文件，通知栏有进度，下完能找到。
12. 网页请求定位，弹我们的授权框，拒绝后网站收到拒绝。
13. 断网后打开网页，给"网络不可用"的提示，不是干等。
14. 横屏再竖屏，标签还在。
15. 切到后台十分钟回来，页面还在原位置。

---

## 30. 版本路线图（v1.0-rc1 冻结）

方案聊到这儿，功能清单已经够长了。再往下加就得先排队，不然永远出不了包。这一节把顺序钉死。

### 30.1 现在在哪

| 项目 | 状态 |
| --- | --- |
| 方案文档 | v1.0-rc1，功能定义完整，不再新增章节（新增进 30.6 待排期池） |
| 已出包 | 0.3.0-alpha01（UI 不合格，已废） |
| 代码 | 0.3.1 改动已写完，**未编译验证** |
| 卡点 | Room + KSP 这条编译链第一次跑，是本版最大风险 |

### 30.2 0.3.1 —— 打地基（当前）

**目的**：把"能不能编译"这件事先解决，同时交底栏样式。

| 内容 | 状态 |
| --- | --- |
| 底栏改悬浮胶囊 + 独立圆钮（FloatingBar） | 代码完成 |
| Material 色槽补齐（堵紫色回落） | 代码完成 |
| Room 六张表（书签/历史/引擎/标签/运行日志/网络日志） | 代码完成 |
| 旧 JSON → Room 一次性迁移 | 代码完成 |
| 日志子系统底层（LogBus / NetLog / LogSettings / LogPruner / ApiClient / BackupManager） | 代码完成，**无 UI** |
| 编译验证 + 出包 | **待做** |

**这一版不包含**：任何新页面、任何新入口。装上去看到的界面跟 0.3.0 一样，只有底栏变了。

### 30.3 0.3.2 —— 开发者工具（下一版）

| 内容 | 为什么排这儿 |
| --- | --- |
| 开发者工具入口（菜单里） | 五个页面的门 |
| 运行日志页（分级、搜索、复制、清空） | 你点名要"详细一点" |
| 请求日志页（方法、状态、耗时、大小、请求/响应头） | 你点名要"单独一个页面" |
| API 调试页（GET/POST/PUT/DELETE、Header、Body、响应查看） | 你点名要的 OkHttp 调试 |
| 备份恢复页（普通 zip / 加密 zip、进度弹窗） | 你点名的备份导出 |
| 日志设置面板（右上角齿轮，四个开关） | 照你发的截图 |
| **JS 弹窗接管**（alert/confirm/prompt/beforeunload） | P0，不接就是废的 |
| **长按选字菜单**（SelectionActionDelegate） | P0，不接复制不了文字 |

**为什么 JS 弹窗排这里而不是更晚**：现在线上那个包，网页一弹 alert 就什么都不发生，脚本直接卡死。这是"能不能用"的问题，不是"好不好用"。

### 30.4 0.3.3 —— 扩展系统

| 内容 |
| --- |
| WebExtensionController 初始化 |
| AMO 网页直装（`extensionsWebAPIEnabled`） |
| 安装权限确认弹窗（mochi 风格） |
| 扩展管理页（列表、启停、卸载、详情） |
| 工具栏图标 + popup 承载（moz-extension:// 页面） |
| 本地 XPI 导入（仅签名包） |

### 30.5 当前排期（v1.0-rc9 重排，2026-12-06）

**0.4.0 —— UI 重构 + 下载（正在做，五步走完打 tag）**

进度（2026-12-06）：**五步全部完成，编译通过，已打 tag v0.4.0-rc1 出包。**

| # | 步骤 | 状态 |
| --- | --- | --- |
| 1 | 底栏减到 4 个动作 + 52dp | ✅ |
| 2 | PageMenu 分组卡片菜单 | ✅ |
| 3 | 起始页卡片流 + 隐私卡 | ✅ |
| 4 | 标签墙 2 列网格 + 底部三件套 | ✅ |
| 5 | 下载链路（断点续传 + 弹窗 10 条） | ✅ |

**已知限制**：请求桌面网站只占位（动态切 UA 要重建 GeckoSession，排 0.5）；下载任务列表页排 0.5。

| # | 步骤 | 内容 | 对应方案 |
| --- | --- | --- | --- |
| 1 | 底栏 | 减到 4 个动作（后退/前进/书签/菜单）+ 标签圆钮，点击区 52dp | 33.5 |
| 2 | 菜单 | 融球菜单从按钮长出，8 项 + 字号条，分组卡片 | 35.2 |
| 3 | 起始页 | 卡片流：收藏 4 列 / 隐私卡 / 最近访问 | 34.4 |
| 4 | 标签墙 | 2 列卡片 + 抬起阴影 + 底部居中 ＋/N Tabs/Done | 31.3 / 33.4 |
| 5 | 下载 | 弹窗 10 条规则 + 稳定性 8 条 + `.user.js` 走安装框 | 5.4.0 / 5.4.1 / 5.16 |

**0.5 —— 下载器完整版 + Cookie 导出**

| 内容 |
| --- |
| 多线程下载器完整版（8 连接 / 断点续传 / BT / 磁力） |
| 下载任务页 + 通知栏进度 |
| **Cookie 导出**（Netscape cookies.txt / JSON / 单站点） |
| 隐私报告（跟踪器计数 + 起始页卡片） |
| 标签页组 |

**0.6 —— 阅读体验**

| 内容 |
| --- |
| 阅读器（ReaderModeController + 34.4 的排版定稿） |
| 干扰元素消除（5.5.2） |
| 翻译入口 |
| 无痕模式 + 上锁 |

**0.7 —— 效率**

| 内容 |
| --- |
| 用户脚本库完整版（5.16 二期） |
| 网页变 App（TWA） |
| 密码管理器一期 |
| 防指纹 + UA 兼容 |

**0.8+ —— 待排期池（想到就记，不插队）**

- 视频嗅探与下载
- 网页抓取导出 Markdown
- PDF / EPUB 书架
- 扩展系统（XPI 安装 + AMO）
- DRM 开关（Widevine）
- 精选脚本商店
- 桌面版网站记忆
- CRX → XPI 转换器

### 30.6 版本号规则（2026-12-06 你定的，写死）

```
0.4.0-rc1 → rc2 → rc3 → 0.5.0-rc1 → rc2 → rc3 → 0.6.0-rc1 → rc2 → rc3
→ 0.7.0 … → 0.8.0 … → 0.9.0 … → 1.0.0
```

- 每个次版本 **固定三个 rc**（rc1 / rc2 / rc3），rc3 之后直接进下一个次版本，不搞 rc4。
- versionCode 每个 tag +1，绝不复用。
- Release 标题严格等于 `versionName`，否则 CI 拿不到更新日志。

### 30.7 每版的固定动作（2026-12-06 第二次改：只编一次）

**构建触发规则**：

| 动作 | 是否构建 |
| --- | --- |
| `git push` 到 main | **不构建**，只落代码 |
| 推 tag `v*` | **构建 + 出包**（唯一一次编译） |

**一个 rc 的流程**：

1. 写代码，想提几次提几次（不触发任何编译）
2. 攒够一个 rc 的量 → 改版本号 → 写 CHANGELOG → 改文档和 7 语言 README → commit
3. `git tag vX.Y.Z-rcn && git push origin vX.Y.Z-rcn` —— **这一下既验证又出包**
4. 绿了 → 下载 APK → 改名 → 交付
5. 红了 → 修 → 删旧 tag（`git tag -d` + `git push --delete`）→ 重打同一个 tag
6. 绝不再额外跑一次"验证构建"

**内容量要求**：一个 rc 至少装 3～5 个可感知的改动，杜绝"改个按钮也发一版"。

## 31. 0.4.0-rc1：UI 重构（先把壳子和网页的关系理顺）

### 31.1 你指出的问题，逐条认

| 你说的 | 我的判断 |
| --- | --- |
| 顶栏别放完整 URL，太乱 | 对。地址栏常态只该显示主域名，完整地址只在编辑时出现 |
| 点标签页，网页还在后面露着，像盖了块白板 | 对，而且是设计错误，不是样式问题——标签页被做成了"面板"，不是"另一个空间" |
| 网页和外壳不搭边，像两个东西拼的 | 对。根因是缺一套明确的层级规则，每块各画各的 |
| 项目还很垃圾，先把 UI 做好 | 接受。0.4.0-rc1 只做 UI，不加新功能 |

### 31.2 顶栏：常态只显示主域名

**规则**

| 状态 | 显示什么 | 例子 |
| --- | --- | --- |
| 常态（没点进输入框） | **主域名**（eTLD+1） | `baike.baidu.com` → `baidu.com` |
| 编辑态（点进输入框） | 完整 URL，光标全选 | `https://baike.baidu.com/item/韩国` |
| 起始页 | 空，显示"搜索或输入网址" | — |
| `about:` / `file:` | 原样短显示 | `about:blank` |

**为什么是 eTLD+1 而不是二级域名**

`baike.baidu.com` 和 `zhidao.baidu.com` 是同一个站，用户认的是 `baidu.com`。显示二级域名反而更长更乱。

例外：`www.` 前缀去掉；IP 地址原样显示；`localhost` 原样。

**实现要点**

- 用 `android.net.Uri.parse(url).host` 取主机名
- 去掉 `www.` 前缀
- 取最后两段（`a.b.c` → `b.c`），但遇到 `co.uk`、`com.cn`、`gov.cn` 这类复合后缀要取三段
- 内置一张常见复合后缀表（20 来条，够用），不引公共后缀库
- 编辑态切换：点输入框 → 显示完整 URL 并全选；失焦/提交 → 回到域名

**视觉**

- 域名文字居中（Safari 的做法），左侧锁图标，右侧刷新/书签
- 字号 15sp，域名用正文色，不加粗
- 输入框背景透明，只有点击时才浮出白色胶囊

### 31.3 标签页：从"面板"改成"独立空间"

**现在错在哪**

```
现状：网页 ──盖一块不透明白板──> 标签列表
      ↑ 白板没盖满/没转场，网页在后面露着
```

三个具体错误：

1. **它是"面板"，不是"空间"**：`PanelScaffold` 是个带标题栏的白底列表，跟网页没有关系。
2. **没有转场**：`when(panel)` 直接换，网页"啪"一下被盖住。
3. **底栏还在**：标签页里底栏那五个按钮不知道该干嘛，点一下更乱。

**正确做法（照 Safari / Chrome）**

```
点标签按钮
   ↓
整个网页缩成一张卡片，向中间收，同时背景变暗
   ↓
标签墙：2 列卡片网格，每张卡 = 网页缩略图 + 标题 + 域名 + 关闭钮
   ↓
点一张卡 → 卡片放大飞回全屏，网页接上；点"完成" → 全部收回
```

**关键细节**

| 项 | 规格 |
| --- | --- |
| 背景 | 网页模糊 + 压暗（`Color(0x99000000)`），不是纯白 |
| 卡片 | 宽高比 3:4，圆角 16dp，白色底，投影 12dp |
| 缩略图 | `GeckoSession.capturePixels()` 取最近一帧，失败用"标题首字 + 渐变色块"兜底 |
| 卡片内容 | 顶部缩略图，下面标题（最多两行）+ 域名（一行灰字） |
| 关闭钮 | 卡片右上角，直径 24dp 的半透明黑圆 + 白 ✕ |
| 当前标签 | 卡片外圈一圈 2dp 强调色描边 |
| 新建 | 网格第一张位置放"+"卡片（虚线边 + 灰加号） |
| 底栏 | 标签墙里隐藏原底栏，底部换一条：左"完成"、右"+ 新建" |
| 转场 | 缩放 + 淡入，280ms，`FastOutSlowInEasing`；卡片到全屏用共享元素 |
| 返回键 | 先退标签墙，不退网页 |

**性能红线**

- 缩略图只存内存，最多 10 张，超出的关掉重建
- `capturePixels` 在标签切走时抓一次，不要在标签墙打开时批量抓
- 标签墙打开时暂停其他标签的渲染（`GeckoSession.setActive(false)`）

### 31.4 四层页面层级总则（这次要把规矩立死）

以后任何界面，先问自己属于哪一层，再动手画。

| 层 | 内容 | 背景 | 转场 | 返回键 |
| --- | --- | --- | --- | --- |
| **L0 网页** | GeckoView | — | — | 网页内后退 |
| **L1 浮层** | 地址栏、底栏、进度条 | 半透明纯色 + 描边 + 投影 | 随滚动收起/唤出 | 不拦 |
| **L2 空间** | 标签墙、书签、历史、设置、下载 | 不透明页面（有自己的标题栏） | 缩放/推入，280ms | 退回 L0 |
| **L3 弹窗** | 权限确认、JS 弹窗、进度、菜单 | 遮罩 + 卡片 | 淡入 + 上浮 200ms | 关闭弹窗 |

**硬规则**

1. L2 必须是"换空间"，不是"盖白板"——要么推入、要么缩放，必须能看出"从哪来、回哪去"。
2. L2 打开时，L1 要么隐藏、要么换一套专用的（标签墙里的"完成/新建"）。
3. L3 永远压在 L2 之上，L2 不能被 L3 顶掉。
4. 任何界面不许出现"网页在后面露一半"的中间态。

### 31.5 底栏视觉重做（31.2 那版作废）

**上一版为什么丑**

纯白胶囊压在纯白页面上，只有一圈淡淡的影，等于没有边界。截图里看着像一张白纸贴在另一张白纸上。

**新规格**

| 项 | 浅色 | 深色 |
| --- | --- | --- |
| 填充 | `#F7FFFFFF`（97% 白，透出一点网页） | `#F22B3337` |
| 描边 | 0.8dp `#14000000` | 0.8dp `#1FFFFFFF` |
| 环境影 | 14dp `#12000000` | 14dp `#59000000` |
| 投影 | 14dp `#24000000` | 14dp `#7A000000` |
| 起始页底色 | `#F3F7F8`（微灰青，让白胶囊浮起来） | `background` |
| 图标 | `onSurface`，22dp | 同左 |
| 禁用 | 38% 透明 | 同左 |

**要点**

- 描边是让白胶囊"有边界"的关键，比加阴影有效
- 起始页必须不是纯白，否则白胶囊永远浮不起来
- 网页页面上做不到真玻璃（GeckoView 不能当取样源），97% 白 + 描边已经足够像

### 31.6 0.4.0-rc1 做什么、按什么顺序

**只做 UI，不加功能。** 顺序按"用户感知强度"排：

| 序 | 内容 | 为什么排这儿 |
| --- | --- | --- |
| 1 | 顶栏只显示主域名 | 一眼就看到，改动小，先给个甜头 |
| 2 | **输入态搜索页（31.8 全做）** | 跟顶栏是同一个地址栏的两面，连着做不用返工 |
| 3 | 底栏视觉（31.5 规格） | 上一版没边界，这版补描边 + 换底色 |
| 4 | 起始页重排（灰底 + 白卡片 + 分区） | 首页是第一印象 |
| 5 | **标签墙（31.3 全做）** | 最大的一块，也是"半成品感"的主要来源 |
| 6 | 书签/历史/设置三个面板统一成 L2 规格 | 现在的面板都是白底列表，太素 |
| 7 | 菜单抽屉换成 mochi 的 sheet | 现在是原生下拉，跟整体不搭 |
| 8 | 全局转场与返回键行为（31.4 落地） | 最后统一收口 |

**明确不做（留给 0.5）**：阅读模式、扩展、指纹、下载器、开发者工具页面。

### 31.8 输入态：点地址栏之后的搜索页（v1.0-rc3 补）

你发的这张图我看了，四块东西，逐块说清楚能不能做、怎么做。

**先划清一件事**：图最底下那排「符号 / 123 / ABC / 麦克风 / 写 / 前往」是**系统输入法**的键盘，不是浏览器的 UI。这块不用我们画，调用系统输入法就行。

#### 四块拆解

| 图上的部分 | 能不能做 | 怎么做 |
| --- | --- | --- |
| ① 顶部搜索框（放大镜 + 语音 + 扫码） | 能 | 地址栏聚焦后原地放大，左右加图标 |
| ② 当前页面卡片（"正在加载…" + 分享/阅读/编辑） | 能 | 取当前 tab 的 title/url/进度，画一张卡片 |
| ③ 快捷方式网格（收藏夹/Outlook/B站/AI） | 能 | Room 新建 `shortcuts` 表，用户可增删排序 |
| ④ 最近访问列表（时钟 + 标题 + 箭头） | 能 | 直接读 `history` 表最近 6 条 |

#### 交互流程

```
点地址栏
   ↓
整页切成「输入态」（不是只弹键盘）
   ↓
上面：搜索框（已聚焦，光标在末尾）
中间：快捷方式网格 + 最近访问
   ↓
输入文字 → 实时过滤历史/书签，显示匹配结果
   ↓
回车 → 加载；点某条 → 加载；点取消/返回 → 回到原来的网页
```

**关键点：是"整页切换"，不是"浮层"。** 这样键盘弹起来不会把网页挤扁，也不会出现"网页在后面露一半"的半成品感——正好符合 31.4 那条硬规则。

#### ① 搜索框

| 项 | 规格 |
| --- | --- |
| 位置 | 顶部，statusBarsPadding 之后，左右 16dp |
| 高度 | 48dp |
| 圆角 | 24dp（胶囊） |
| 背景 | 浅色纯白 + 0.8dp 描边；深色 `#2B3337` |
| 左图标 | 放大镜 20dp，`onSurfaceVariant` |
| 右图标 | 语音（点了调系统语音输入）、扫码（0.5 再做） |
| 文字 | 15sp，聚焦时全选原 URL |
| 取消 | 右侧「取消」文字按钮，点回网页 |

#### ② 当前页面卡片

| 项 | 规格 |
| --- | --- |
| 触发 | 只有当前 tab 有页面时才显示 |
| 内容 | 左：站点图标 20dp；中：标题（"正在加载…"或页面标题）+ 域名（蓝色）；右：分享 / 阅读模式 / 编辑 三个图标 |
| 高度 | 64dp，圆角 14dp，白底 + 描边 |
| 点击 | 整个卡片点一下 → 关掉输入态，回到网页 |
| 编辑图标 | 点了把 URL 填进搜索框 |

这张卡片的价值：让用户知道"我现在在哪个页面"，也能一键切回去。Via 这个设计很实用，抄。

#### ③ 快捷方式网格

| 项 | 规格 |
| --- | --- |
| 列数 | 5 列（一屏放得下 10 个，两行） |
| 单元 | 图标 56×56 圆角 16dp + 名字 12sp，最多 6 字 |
| 图标来源 | 用户手动选（`favicon` / 相册 / 内置色块 + 首字） |
| 数据 | 新表 `shortcuts`：id、title、url、iconType、iconValue、sortOrder |
| 编辑 | 长按单元 → 菜单：编辑 / 删除 / 移到前面；末尾固定一个"+"虚线格 |
| 默认 | 首次启动给 4 个：书签、历史、设置、关于（都是内部页） |

**为什么不直接用书签**：书签是"收藏的网页"，快捷方式是"常去的入口"，两者语义不同，混在一起用户会懵。分开存。

#### ④ 最近访问

| 项 | 规格 |
| --- | --- |
| 数据 | `history` 表按 `visitedAt DESC` 取 6 条，去重同域名 |
| 行高 | 56dp |
| 左 | 时钟图标 20dp，灰 |
| 中 | 标题 15sp，单行省略 |
| 右 | ↗ 箭头 18dp，灰 |
| 分组 | 白色卡片承载，圆角 14dp，行间 0.5dp 分隔线 |
| 空态 | "还没有浏览记录"，灰字居中 |

#### ⑤ 输入时的联想

输入文字后，列表切换成"匹配结果"：

- 优先匹配历史（标题或 URL 包含关键词）
- 其次书签
- 最后一条固定是"搜索「关键词」"，点了走当前搜索引擎
- 没有匹配就只留搜索那条

#### 跟 31.2 的关系

同一个地址栏，两个状态：

| 状态 | 显示 | 触发 |
| --- | --- | --- |
| 常态 | 主域名（`baidu.com`） | 默认 |
| 输入态 | 完整 URL + 整页搜索面板 | 点地址栏 |

不是两个控件，是一个控件的两种形态。

#### 新增数据表

```sql
CREATE TABLE shortcuts (
  id TEXT PRIMARY KEY,
  title TEXT NOT NULL,
  url TEXT NOT NULL,
  iconType TEXT NOT NULL DEFAULT 'letter',  -- letter | favicon | image
  iconValue TEXT NOT NULL DEFAULT '',
  sortOrder INTEGER NOT NULL DEFAULT 0
);
```

数据库版本从 1 升到 2，写 Migration（加表，不动旧表）。

#### 排进 0.4.0-rc1 的哪一步

插在「顶栏只显示主域名」之后、「底栏视觉」之前——因为它俩是同一个地址栏的两面，一起做才不会来回改。

### 31.9 视觉总纲（v1.0-rc4，所有界面的唯一标准）

你发的那张 Via 截图，我盯着看了很久。它好看不是因为配色高级，而是因为**整个 App 只用了一套规则**：一种圆角、一种描边、一种图标粗细、一种间距。我们之前的问题是每块单独调，凑在一起就乱。

这一节把这些规则写死，以后所有界面照抄，不许自由发挥。

#### 一、颜色（只有这几个，不许加新的）

| 用途 | 浅色 | 深色 |
| --- | --- | --- |
| 网页/内容底 | `#FFFFFF` | `#14191B` |
| 列表/面板底 | `#F3F6F7` | `#1B2225` |
| 卡片/浮层 | `#FFFFFF` | `#232B2F` |
| 描边 | `#E3E9EB` | `#333C40` |
| 主文字 | `#1A2022` | `#E8EEF0` |
| 次文字 | `#6B7679` | `#98A4A8` |
| 强调 | `#0E7C86` | `#6EE7F5` |
| 危险 | `#E5484D` | `#FF6369` |

**硬规矩**

1. 强调色只有一个，不许出现第二个彩色。图标默认全是文字色，只有"当前选中"才用强调色。
2. 不许用 Material 的 `primaryContainer`、`secondary`、`tertiary`——那些色槽一用就漏紫。
3. 任何两个相邻的面，要么有描边，要么有色差，**不许白压白**。

#### 二、圆角（只有三档）

| 用途 | 值 |
| --- | --- |
| 胶囊（地址栏、底栏、搜索框、按钮） | 全圆（高度的一半） |
| 卡片（列表、面板、弹窗） | 14dp |
| 小控件（标签、角标、缩略图） | 8dp |

**不许出现** 4dp、10dp、12dp、16dp、20dp、26dp 这些零散值。

#### 三、图标（一套，别混）

| 项 | 规格 |
| --- | --- |
| 来源 | Ionicons（mochi 自带），**统一用 outline 版**，不用 filled |
| 线宽 | 1.6（Ionicons outline 默认） |
| 尺寸 | 工具栏 22dp / 列表 20dp / 行尾 18dp / 角标 12sp |
| 颜色 | 默认主文字色；禁用时 38%；选中时强调色 |
| 不许 | Material Icons 的实心图标（`Icons.Filled.*`）混进来 |

> 现在我们顶栏还在用 Material 的 `Icons.Filled.Lock`、`Icons.Filled.Bookmark`，跟底栏的 Ionicons 混在一起，粗细都不一样——这就是"乱"的来源之一。

#### 四、间距（4 的倍数）

| 用途 | 值 |
| --- | --- |
| 页面左右边距 | 16dp |
| 卡片内边距 | 12dp / 16dp |
| 元素间距 | 8dp / 12dp |
| 分组间距 | 24dp |
| 顶栏距状态栏 | 8dp |

#### 五、顶栏（照 Via 重做）

```
┌──────────────────────────────────────────┐
│  🔒            cn.bing.com           ⟳   │
└──────────────────────────────────────────┘
```

| 项 | 规格 |
| --- | --- |
| 形态 | 白色胶囊，高 48dp，左右 16dp，距状态栏 8dp |
| 背景 | 纯白（不透明，网页会从下面滚过） |
| 描边 | 0.8dp `#E3E9EB` |
| 阴影 | 无（顶栏不浮，别加影） |
| 域名 | **居中**，15sp，主文字色，不加粗 |
| 左图标 | 锁 17dp，`onSurfaceVariant` |
| 右图标 | 刷新/停止 20dp，主文字色 |
| 书签 | **挪走**，底栏已有 |
| 编辑态 | 胶囊展开成输入框，左放大镜，右"取消"文字 |

**为什么居中**：左对齐时域名长短不一，视觉重心乱跳；居中后永远是稳定的一个点。

#### 六、底栏（保留悬浮，但按新规则收敛）

| 项 | 规格 |
| --- | --- |
| 形态 | 悬浮胶囊 + 独立圆钮（不变） |
| 高度 | 56dp |
| 填充 | 97% 白 / 深色 `#F22B3337` |
| 描边 | 0.8dp `#E3E9EB` / `#1FFFFFFF` |
| 阴影 | 14dp，环境影 7% / 投影 14% |
| 图标 | 22dp，Ionicons outline |
| 按钮数 | 后退 / 前进 / 刷新 / 书签 / 菜单 = 5 个 |
| 圆钮 | 标签页，56dp，同上描边与影 |

#### 七、列表（书签、历史、设置、标签墙共用）

```
┌─ 白卡片，圆角 14 ─────────────────┐
│  □  标题                     ↗   │  行高 56dp
├─ 0.5dp 分隔线 #E3E9EB ────────────┤
│  □  标题                     ↗   │
└──────────────────────────────────┘
```

| 项 | 规格 |
| --- | --- |
| 载体 | 白卡片，圆角 14dp，外距 16dp |
| 行高 | 56dp |
| 左图标 | 20dp，次文字色 |
| 标题 | 15sp，主文字，单行省略 |
| 副标题 | 12sp，次文字 |
| 行尾 | ↗ 或 ›，18dp，次文字色 |
| 分隔线 | 0.5dp，从左边距开始（不顶到卡片边） |
| 页面底 | `#F3F6F7`，不是纯白 |

**关键**：列表不能是"整页白底 + 每行 0 圆角"，那样最土。

#### 八、禁止清单（出现一条就返工）

1. 白底上放白卡片，没有描边也没有阴影
2. 同一屏出现两种图标风格（线性 + 实心混用）
3. 同一屏出现三种以上圆角
4. 用 Material 的紫、蓝、粉任何默认色
5. 弹窗用系统 `AlertDialog` 的原生样式
6. 面板"啪"一下出现，没有转场
7. 网页后面露一半

#### 九、验收方式

把界面截图缩到 30% 大小看——如果还能一眼看出"这是一套东西"，就过关；如果看着像几个 App 拼起来的，就返工。

### 31.7 验收清单（你自己照着点）

1. 打开百度百科，顶栏显示 `baidu.com`，不是一长串。
2. 点顶栏，完整地址出现且全选；点空白处，回到 `baidu.com`。
3. 底栏白胶囊在白色网页上也能看出边界（有描边和影）。
4. 起始页是浅灰底，搜索框是白胶囊，不是灰框。
5. 点标签按钮：网页缩成卡片飞到网格里，不是"啪"一下出现白板。
6. 标签墙是 2 列卡片，每张有缩略图/标题/域名/关闭钮。
7. 标签墙底部是"完成"和"+ 新建"，不是原来那五个按钮。
8. 点一张卡片，卡片放大回全屏，网页内容接上。
9. 标签墙打开时，后面看不到完整网页，是压暗的模糊。
10. 返回键：先退标签墙，再退网页。
11. 点地址栏，整页切成搜索态：搜索框 + 快捷方式 + 最近访问，不是只弹键盘。
12. 输入"百"字，列表变成匹配结果，最后一条是"搜索「百」"。
13. 点"取消"，回到原来的网页，页面没被挤扁。

---

## 32. Safari UI 解剖与 Lumen 的设计基调

你说"定个调，不能东一块西一块"。这一节就是那个调。

### 32.1 Safari 到底好在哪（三句话）

1. **内容优先**：工具栏会躲、会缩、会藏，永远给网页让路。
2. **控件是浮在内容上的**，不是切走一块地方。滚动时它变淡、变小，需要时回来。
3. **所有形状都是连续的**：胶囊不是"圆角矩形"，是曲率连续的超椭圆；图标、按钮、面板用同一套曲率。

我们之前的问题不是配色，是**没有这三条**：工具栏占死一行、面板盖住网页、圆角一会儿 10 一会儿 26。

### 32.2 iOS 26 Safari 有三套布局，我们选哪套

Apple 官方说明（iOS 26 新功能文档）：

> Safari 提供三种新的设计选项：**紧凑（Compact）、底部（Bottom）、顶部（Top）**。

| 布局 | 地址栏位置 | 适合谁 |
| --- | --- | --- |
| **Compact** | 底部，夹在返回和"⋯"之间，单行 | 单手操作，主流选择 |
| **Bottom** | 底部全宽 | 想要大点击区 |
| **Top** | 顶部 | 习惯桌面式 |

**我们的选择：不照抄任何一套，用「顶部胶囊 + 底部悬浮栏」双栏。**

理由：
- Compact 把地址栏和工具栏塞进一行，底部一条要装 6 个东西，中文域名一长就挤。
- 我们已经有底部悬浮胶囊（5 个按钮 + 标签圆钮），再往底部塞地址栏会打架。
- 顶部胶囊放域名，底部放动作，各司其职，这正是 Safari Top 布局的思路，但底部仍保留悬浮栏。

**这是我们的识别特征，不改。**

### 32.3 Liquid Glass 的四个物理特征，我们能复刻几个

Apple 的原话：

> Liquid Glass 结合了玻璃的光学质感与流动感……它实时反射和折射下方的内容，同时动态变形，帮助你把注意力集中在内容上。

拆成四条：

| 特征 | Safari 的做法 | 我们能不能 | 怎么做 |
| --- | --- | --- | --- |
| **① 实时折射/模糊** | 真玻璃，采样下方内容 | **部分能** | 纯 Compose 页面（起始页/标签墙/面板）能真采样；网页上的栏不能（GeckoView 禁止离屏录制，采了就崩渲染进程） |
| **② 动态变形** | 菜单展开时按钮长出来，栏收缩 | **能** | Compose 动画 + 共享元素，mochi 已有胶囊融球，直接用 |
| **③ 滚动收缩** | 向下滚缩小，向上滚展开 | **能** | 监听滚动，动画驱动栏高度/透明度 |
| **④ 光学边缘** | 边缘有高光、折射、色散 | **部分能** | 描边模拟高光边，色散做不了，放弃 |

**结论：四条里两条能全做，两条只能做"看起来像"。** 这不丢人——Android 上没有任何浏览器做得到真 Liquid Glass，因为系统没有这个 API。

### 32.4 设计基调：Lumen 的「半玻璃」体系

一句话：**能玻璃的地方用真玻璃，不能的地方用"参数对齐的假玻璃"，两者在视觉上必须是同一套东西。**

#### 三种材质，各有明确用途

| 材质 | 用在哪 | 参数 | 实现 |
| --- | --- | --- | --- |
| **A. 真玻璃** | 起始页上的搜索框、标签墙底部按钮、面板里的浮层 | 模糊 24dp + 饱和度 1.4 + 白色 72% | mochi `MochiGlass`，采样 Compose 内容 |
| **B. 半玻璃** | 网页上的顶栏、底栏 | 白色 97% + 0.8dp 描边 + 双层影 | 纯色 + alpha，不用采样 |
| **C. 实心** | 卡片、列表、弹窗 | 纯白 / 深灰 | 无透明 |

**规矩**：A 和 B 的圆角、高度、描边宽度必须完全一致，用户不该感觉到"这两个不是一套"。

#### 强调色只有一个

`#0E7C86`（青）。所有"选中、可点、重要"都用它，别的地方一律文字色。

#### 圆角只有三档

胶囊（全圆）/ 卡片 14dp / 小控件 8dp。

#### 图标只有一套

Ionicons outline，线宽 1.6，22/20/18 三档。

### 32.5 组件规格总表（所有界面照这张表）

| 组件 | 高度 | 圆角 | 材质 | 描边 | 影 |
| --- | --- | --- | --- | --- | --- |
| 顶栏胶囊 | 48dp | 全圆 | B | 0.8dp `#E3E9EB` | 无 |
| 底栏胶囊 | 56dp | 全圆 | B | 0.8dp `#E3E9EB` | 14dp |
| 标签圆钮 | 56dp | 全圆 | B | 0.8dp | 14dp |
| 搜索框（输入态） | 52dp | 全圆 | C | 0.8dp | 无 |
| 当前页卡片 | 64dp | 14dp | C | 0.8dp | 无 |
| 快捷方式图标 | 54dp | 16dp | C | 0.8dp | 无 |
| 列表卡片 | 自适应 | 14dp | C | 0.8dp | 无 |
| 标签卡 | 3:4 + 44dp | 14dp | C | 当前项 2dp 强调色 | 12dp |
| 弹窗 | 自适应 | 14dp | C | 无 | 24dp |

### 32.6 标签页（按你发的两张图重写）

你发的图是 Firefox 和另一款浏览器的标签墙，共同点很明确：**2 列卡片 + 顶部标题栏 + 当前项描边 + 底部大圆加号**。就照这个做。

#### 布局

```
┌────────────────────────────────────────┐
│  ┌──────────────────────────┐    ▦    │  ← 顶部：搜索胶囊 + 布局切换
│  │ 🔍 搜索选项卡             │         │
│  └──────────────────────────┘         │
├────────────────────────────────────────┤
│  ┌──────────┐    ┌──────────┐         │
│  │ ● 标题  ✕│    │ ● 标题  ✕│         │  ← 2 列卡片
│  ├──────────┤    ├──────────┤         │
│  │          │    │          │         │
│  │  缩略图   │    │  缩略图   │         │
│  │          │    │          │         │
│  └──────────┘    └──────────┘         │
│                                        │
│              ╭────╮                    │  ← 底部居中大圆加号
│              │ ＋ │                    │
│              ╰────╯                    │
└────────────────────────────────────────┘
```

#### 规格

| 项 | 值 |
| --- | --- |
| 页面底色 | `#F3F6F7` / 深色 `#14191B` |
| 顶部搜索 | 52dp 高胶囊，底色 `#E8EDEF`，左放大镜 18dp，占位"搜索选项卡" 17sp |
| 布局切换 | 右侧 44dp 圆钮，网格图标 |
| 网格 | 2 列，列间距 12dp，行间距 12dp，左右边距 16dp |
| 卡片宽度 | `(屏宽 - 32 - 12) / 2` |
| 卡片结构 | 标题栏 44dp + 缩略图 3:4 |
| 标题栏 | favicon 18dp + 标题 14sp 单行 + ✕ 20dp，左右 10dp |
| 卡片 | 白底，圆角 14dp，投影 12dp |
| 当前卡片 | 2dp 强调色描边，外扩 2dp（不是内缩） |
| 缩略图 | `capturePixels` 取一帧；没有就用"标题首字 + 站点色块" |
| 加号 | 64dp 圆，强调色填充，白 +，距底 24dp + 导航条安全区 |
| 转场 | 点卡片 → 放大回全屏，280ms；进标签墙 → 整页淡入 + 轻微缩小 |
| 顶栏底栏 | 标签墙里全部隐藏，不显示地址栏和悬浮栏 |

#### 交互

- 点卡片：切过去，标签墙淡出
- 点 ✕：关闭该标签（最后一个关闭 → 回起始页）
- 点 ＋：新标签，直接进输入态
- 长按卡片：弹出菜单（复制链接 / 关闭其他 / 加入书签）
- 下拉：露出搜索框焦点（以后做）
- 返回键：先关标签墙

#### 关闭动画

卡片缩小 + 淡出，后面卡片补位（200ms）。不能"唰"一下全没。

### 32.7 灵魂三条（判断任何界面合不合格）

1. **内容优先**：网页/列表是主角，工具栏是配角，配角不许抢戏。
2. **一个调子**：同一屏里所有圆角、描边、图标粗细必须来自同一套参数。
3. **不像拼的**：把截图缩到 30% 看，如果像两个 App 拼在一起，返工。

### 32.8 明确放弃的东西

| 放弃 | 原因 |
| --- | --- |
| 真 Liquid Glass 色散（彩虹边） | 系统无 API，做出来是假的 |
| 网页上的真模糊 | GeckoView 不能当取样源，采了就崩 |
| Safari 底部地址栏 | 跟我们的底部悬浮栏打架 |
| 3D 堆叠式标签（Safari 那种斜叠） | 手机上操作精度不够，卡片网格更实用 |

---

## 33. Safari 真机照片观察笔记

你提醒得对，我之前是凭记忆和二手描述在写，没看真图。这次把能找到的真实截图逐张看了。

### 33.1 看的哪些照片

| 来源 | 内容 |
| --- | --- |
| Apple 官方支持文档（`support.apple.com` iPhone 指南） | 搜索态：底部搜索框 + 键盘 + 建议列表 + 顶部 ×；标签页：卡片网格 + Private/N Tabs/Done |
| 9to5Mac《Safari gets the iOS 26 treatment》（2025-06-09） | iOS 26 三套布局对照图 + 点中心按钮长出菜单的实拍 |
| MacRumors《iOS 26 Liquid Glass Drama》 | iOS 26 beta 3 底部工具栏实拍（网页透色） |
| Apple 官方《New features available with iOS 26》PDF | 官方措辞：三套布局、标签栏滚动收缩、Liquid Glass 定义 |
| PhoneArena / Android Authority 上手文 | 网页 edge-to-edge、透明度过高影响可读性的批评 |

### 33.2 十条只有看照片才知道的细节

1. **Compact 布局的底部胶囊只装三个东西**：后退箭头、一个「页面菜单」按钮（书形图标）、标签数按钮。不是一排图标。
2. **地址栏不常驻**。Compact 下底部那条显示的是当前域名，点它才展开成输入框——跟我们做的"点开进输入态"是同一个思路。
3. **网页真的一直铺到屏幕最底部**，工具栏像一片玻璃浮在上面，网页的颜色和文字从玻璃里透出来、还会随滚动变形。
4. **点中心按钮，菜单从按钮位置长出来**：上面三个圆钮（分享 / 书签 / 所有标签），下面四行（新标签 / 新无痕 / 加入阅读列表 / 加书签）。这是 Liquid Glass 的"变形"，不是弹窗。
5. **滚动时整条工具栏缩小成一条细线**，往上滑再长回来。
6. **Top 布局**是顶部一条完整地址栏 + 底部一排五个图标（后退 / 前进 / 分享 / 书签 / 标签）。这个形态跟我们最接近。
7. **标签页是卡片网格**，顶部有 Profile 名（如 "Personal"），底部三个：＋、N Tabs、Done。
8. **当前标签卡片是"抬起"的效果**（阴影更重、略微放大），不是描边。
9. **搜索态**：整页压暗，左上或右上有个 ×，搜索框贴着键盘上方，下面是建议列表——不是整页白。
10. **所有圆角都是连续曲率**，胶囊不是普通圆角矩形，是曲率连续的超椭圆。

### 33.3 我们抄哪几条

| 照片里的做法 | 抄不抄 | 理由 |
| --- | --- | --- |
| 底部胶囊只放核心动作 | **抄** | 我们现在 5 个太挤 |
| 点中间按钮，菜单从按钮位置长出 | **抄** | mochi 的胶囊融球正好能做 |
| 网页铺到屏幕最底 | **抄**（已在做） | 悬浮栏 + navigationBarsPadding |
| 滚动时工具栏收缩 | **抄** | 排 0.4 |
| 点地址栏才进输入态 | **抄**（已做） | SearchOverlay |
| 标签卡"抬起"而非描边 | **折中** | 浅色下抬起不明显，保留 1.5dp 描边 + 加重阴影 |
| 真玻璃折射、网页随玻璃变形 | **不抄** | 网页上做不到（GeckoView 不能当取样源） |
| 顶部 Profile 名 | **不抄** | 我们没有多 Profile |

### 33.4 修正 32 节的三处错

| 32 节写的 | 照片里的真相 | 怎么改 |
| --- | --- | --- |
| "Compact 把地址栏和工具栏塞进一行，底部一条要装 6 个东西，中文域名一长就挤" | **错了**，只装 3 个，而且地址栏不常驻 | 仍然不选 Compact，但理由改成"我们要保留 5 个动作的直达性，不想藏进菜单" |
| "当前标签卡片：2dp 强调色描边" | 真机是**抬起**（阴影 + 微放大），没有描边 | 改成 1.5dp 描边 + 加重阴影，两者都用 |
| "标签墙底部：左完成、右新建" | 真机是**居中一条**：＋ / N Tabs / Done | 改成居中：左 ＋、中 N Tabs、右 Done |

### 33.5 顶栏 / 底栏最终形态（定稿）

看完照片，把重复的动作去掉：

**顶栏（48dp 胶囊）**

```
🔒            baidu.com            ⟳
```

左边锁、中间域名、右边刷新。刷新只放这一处。

**底栏（悬浮胶囊 + 独立圆钮）**

```
┌─────────────────────────┐        ╭────╮
│  ‹    ›    ☆    ⋯      │        │ 3  │
└─────────────────────────┘        ╰────╯
   后退 前进 书签 菜单                标签
```

**四个动作，不是五个。** 刷新已经搬到顶栏，底栏不再重复。这样每个按钮的点击区从 44dp 涨到 52dp，拇指更好按。

**菜单**：点 ⋯ 不是在原地弹一个系统下拉，而是从胶囊右侧长出 mochi 的融球菜单——照 Safari 照片里那个"从按钮长出来"的做法。

### 33.6 一句话总结这次看的收获

**Safari 的高级感不是靠装饰，是靠"少"和"整"**：底部只有三个东西、菜单藏在按钮里、圆角全一样、网页永远铺满。我们之前一直在"加"，方向反了。

---

## 33.7 面板必须是"独立空间"（0.4.0-rc1 的三个毛病，2026-12-06 你拍图指出）

装机一看就暴露的问题，逐条认：

| 毛病 | 根因 | 修法 |
| --- | --- | --- |
| 设置页打开时，顶栏和底栏还压在上面 | 面板画在网页区域里面（Box(weight(1f)) 内），只盖网页不盖壳 | **面板是独立空间**：提到最外层全屏渲染，盖住地址栏和底栏 |
| 设置页就是一长条白列表，radio 点右边，标题青色，没有分组 | 直接拿 Material 默认件堆的，没抄 iOS 设置的形制 | **照 iOS 设置重做**：灰底 + 白色圆角分组卡、行内缩进分割线、选中打勾（不是 radio）、行右 chevron、导航条"‹ 设置"居中 |
| 标签墙预览是首字母占位，空荡荡 | 没有真截图 | **capturePixels 抓真缩略图**（加载完成后抓一次），没抓到才用占位 |

**定死规矩：凡是全屏面板（标签墙/书签/历史/设置/下载任务），一律盖满整屏，包括顶栏底栏。** Safari 的标签总览和设置页都是独立空间，浏览器的壳在它们面前是不存在的——这一条就是"抄得像不像"的关键。

## 33.8 0.4.0-rc2：UI 重做方案（交你审，2026-12-06）

### 33.8.1 先认三个根因

rc1 丑，不是"颜色没调好"，是三条结构性错误：

1. **壳没脱**。面板画在网页区域里（`Box(Modifier.weight(1f))` 内部），所以设置页/标签页打开时，浏览器的顶栏胶囊和底栏胶囊还压在上面。Safari 的标签总览和设置页是接管整屏的独立空间，浏览器的壳在它们面前不存在。这一条不修，怎么调都像"浮在浏览器里的一张纸"。
2. **组件用错了**。mochi 里本来就有 iOS 26 全套：`MochiListSection` / `MochiListRow`（分组卡片、52dp 行高、行内缩进分割线、右侧打勾或行尾值）/ `MochiSwitch` / `MochiStepper` / `MochiSegmentedControl` / `MochiBackButton`（iOS 26 圆形返回）/ `MochiLargeTitleScaffold`（大标题跟手收起、吸顶）/ `MochiFloatingToolbar` + `MochiBarGroup`（底部一条胶囊）/ `MochiTabBar`（浮起胶囊 + 果冻选中块）。我却在用 Material3 的 `RadioButton`、`Switch`、`TextButton`、`HorizontalDivider` 手搓——圆点在右、行高矮、没有分组、标题是列表标题，全是安卓味。这就是"跟 Safari 有毛关系"的直接来源。
3. **没有真内容**。标签预览是首字母占位、起始页没有站点图标、收藏是灰方块加字母，一眼假。Safari 的"像"有一半来自真缩略图和真图标。

### 33.8.2 总结构：面板升为独立空间

```
Box（整屏）
├── 浏览器壳：AddressBar + GeckoView/StartPage + FloatingBar
├── 面板层（全屏，盖住壳，含自己的导航条和自己底栏）
│     TABS / BOOKMARKS / HISTORY / SETTINGS
├── 输入态 SearchOverlay（全屏）
└── 菜单层 PageMenu（浮层）
```

规矩：**面板打开时，屏幕上看不到浏览器的顶栏和底栏**。面板背景用 `MochiDefaults.groupedBackground()`（iOS 设置那种灰底），不是白底。

### 33.8.3 设置页（重灾区，整套换 mochi）

| 部位 | 用什么 | 长什么样 |
| --- | --- | --- |
| 导航条 | `MochiCompactTitleScaffold` + `MochiBackButton`（左上圆形‹）+ `MochiBarButton("完成")`（右上） | 标题"设置"居中偏左，灰底，无分割线，滚动时顶栏底色才浮现 |
| 分组 | `MochiListSection(header=…, footer=…)` | 白圆角卡（浅色）/深灰卡（深色），卡与卡之间 35dp |
| 行 | `MochiListRow(title, value, checked, chevron, trailing)` | 52dp 行高，文字 17，分割线从文字左边起、右端留 16 |
| 单选 | `checked = true` 打蓝色对勾 | **不是** radio 圆点，是行尾一个勾 |
| 开关 | `MochiSwitch` | 64×28 轨道、38×24 拇指，带果冻和触感 |
| 数字 | `MochiStepper` | 值 + 「−/+」一体按钮组，按住连发 |
| 操作行 | `MochiListButton` | 蓝色文字行，靠左 |

分组顺序（第一版就这些，别塞满）：

1. 搜索引擎：每个引擎一行（自定义引擎行尾带删除）+「添加搜索引擎」
2. 跳转保护：智能 / 严格 / 关闭（三行打勾）、最大跳转次数（行尾 Stepper）、解开跟踪参数（行尾 Switch）
3. 外观（rc2 先只读展示，改不了）：跟随系统
4. 关于：版本 / 内核 / 开源协议，行尾是值 + 箭头

### 33.8.4 底栏

换成 `MochiFloatingToolbar` + 两个 `MochiBarGroup`：

- 左组 4 项：`MochiBarGroupItem`（后退 / 前进 / 书签 / ⋯），44dp 点击区
- 右组 1 项：标签页，角标显示标签数
- 视觉：mochi 的 `barColors()` 纯色胶囊 + 1dp 描边 + 按压形变与发光（这两个效果不需要读屏幕，能用）
- **玻璃在这条上仍然用不了**：玻璃要拿底下网页当取样源，GeckoView 不能进 `mochiBackdropSource`，会崩渲染进程（rc1 之前实测过）。所以底栏是"玻璃质感替身"，不是真玻璃。这一条只限制底栏，不限制面板。

改完是一条完整的胶囊，不再出现"左边一根长白条 + 右边一个圆"这种两块白。

### 33.8.5 标签墙

- 卡片上部：**真缩略图**。`GeckoSession.capturePixels()`，在 `onPageStop` 成功后延迟 400ms 抓一次，按标签 id 存 Bitmap（内存里，最多 12 张，关标签就丢）。抓不到才退回首字母占位。
- 卡片下部：标题一行 + 行尾关闭圆钮
- 当前项：1.5dp 蓝描边 + 更深的投影；其余 0.8dp 淡边
- 底部：`MochiBarGroup`（＋ / N 个标签），顶部右上 `MochiBarButton("完成")`
- 网格 2 列，卡片比例 3:4 左右（缩略图 16:10 + 标题条），一屏至少看到 4 张

### 33.8.6 起始页

- **去掉"Lumen"青色大字**。Safari 起始页没有标题。
- 收藏：4 列圆角图标，有 favicon 显示 favicon，没有就"首字母 + 站点色底"
- 隐私报告：一条卡片（盾牌 + "过去七天挡住 N 个跟踪器"），不是大卡
- 最近访问：**改成 4 列图标网格**（像 Safari 的常访问），一屏 8 个，不再是大卡片竖着排——现在那种排法一屏只放得下 5 条，又空又长
- 顶部留出地址栏呼吸位，整体往下压 12dp

### 33.8.7 书签 / 历史

顺手换成 `MochiCompactTitleScaffold` + `MochiListSection` + `MochiListRow`，和设置页同一套语汇。现在每个面板一个样，也是"东一块西一块"的来源。

### 33.8.8 验收（自己先对着截图过）

- [ ] 设置页：灰底、白卡、行高 52、勾在右、返回在左上、完成在右上，和 iOS 设置并排看不出是两套系统
- [ ] 打开任何面板，屏幕上不出现浏览器顶栏或底栏
- [ ] 底栏是一条完整胶囊，不是一个长条加一个圆
- [ ] 标签卡能看到网页内容，不是字母
- [ ] 起始页一屏能看到 8 个站点，没有大标题字
- [ ] 深色模式下面板不是纯黑压纯黑，卡片有层次

### 33.8.9 节奏

- **0.4.0-rc2 = 只做 UI**，不加新功能。五个可感知改动：面板独立空间、设置页 iOS 化、底栏换 mochi 工具条、标签墙真缩略图、起始页重排。
- rc3 再装：下载任务列表页、桌面版网站（重建 session）、隐私报告真数据。
- 只编一次：代码改完打 `v0.4.0-rc2` 才构建出包。

## 33.9 加载网页的过渡：糊一下，不要白一下（2026-12-06 追加）

现在点链接，先白一大块再出内容，这是全 App 最掉价的一瞬间。Safari 从来不给你看白屏：旧页面先糊掉、退到后面，新页面从糊里清晰起来。

**做法**

1. 每次导航请求（`onLoadRequest`）时，先 `GeckoSession.capturePixels()` 把当前画面抓一张，存进 `BrowserUiState.lastShot`。抓的是跳转前的旧页面，此时它还在屏幕上。
2. 加载期间不画白底，把这它铺满（`ContentScale.Crop`），套 `Modifier.mochiBlur(continuous = true) { 半径 }`：
   - 一开始半径 0，随进度涨到 26dp，再叠一层 12% 的页面底色压一压
   - 顶部保留 2dp 细进度条
   - 不转圈、不白闪
3. 首帧到了以后（现有 `settled` 那 450ms 之后），模糊半径 260ms 收到 0、透明度淡到 1，真实网页从糊里出来。
4. 抓不到截图（冷启动、从起始页进）时，退化成「页面底色 + 一条进度条」，**绝不再出现整块白骨架**。
5. API 31 以下没有 RenderEffect，`mochiBlur` 自动不生效：退化成「截图放大 1.04 + 半透明底色」，仍然是糊的感觉，不是白屏。

`mochiBlur` 是给 Compose 内容加模糊的，不需要读屏幕，所以不受 GeckoView 不能当取样源那条限制——截图是我们自己抓的 Bitmap，安全。

## 34. Safari 用户视角调研

你说了两件事：多看看 Safari 的照片，多看看别人怎么评价它。这节两件都做了。

### 34.1 这一轮看到的新图

| 图 | 来源 | 看到什么 |
| --- | --- | --- |
| 起始页（简体 / 繁体 / 英文三版） | Apple 官方支持 `support.apple.com/zh-cn/guide/iphone/iphb3100d149` | 四列图标网格 + 隐私报告卡 + 阅读列表大卡 + **底部**搜索框 |
| 阅读器 | 同上 `iphdc30e3b86` + Tom's Guide | 白底、衬线大标题、窄栏、地址栏变成"可以使用阅读器"提示 |
| iOS 18 阅读器 | Cult of Mac | 顶部多了 AI 摘要卡 + 可折叠目录 |
| 标签组 × 3 | Apple 官方 `iph3028ebf68`、Cult of Mac、MacRumors | 卡片网格 + 底部分段控件（Private / 2 Tabs）+ ＋ / 列表 / Done |

### 34.2 五条这轮才看清的事

1. **起始页的搜索框在底部，不在顶部。** 我们一直把搜索框或地址栏放在上面，Safari 的起始页是"底下一条搜索框 + 右边一个圆钮进标签页"，整个上半屏全部留给内容。这一条直接影响 31.8 的输入态设计。

2. **起始页是一列纵向卡片**，从上到下：`Favorites`（四列图标，圆角方 + 两行小字）→ `Privacy Report`（盾牌图标 + "过去七天，Safari 帮你挡了 16 个跟踪器"）→ `Reading List`（左缩略图 + 右标题 + 灰 URL 的横条大卡）→ 其他设备的标签页。卡片之间留白很宽，不是密排。

3. **阅读器是"换了一套排版"，不是"把广告藏起来"。** 白底、衬线字体、大标题、窄栏、段间距大，地址栏缩成一条白条写"可以使用阅读器"。我们 26.9 只写了"用 ReaderModeController"，视觉一个字没定，这是个洞。

4. **标签组不是一锅粥。** 上面是卡片网格，下面一条分段的 `Private | 2 Tabs`，再下面三个动作：`＋`、列表图标（切组）、`Done`。切组是"点列表图标，从底部弹一个组列表"。比我们 31.3 写的"底部完成/新建"更清楚。

5. **全站只有一种蓝色。** 图标全是线框，没有一个填充色块。强调色只有系统蓝，其余全是灰阶。我们之前担心"太素"，现在看，素就是它的高级感来源。

### 34.3 苹果官方和网友说的优点，按"用户在不在乎"排序

**苹果自己说的**（apple.com/safari）：快（号称世界最快 JS 引擎）、省电（比 Chrome 多看 5 小时视频）、隐私（智能防跟踪 + 每周隐私报告）、安全（可疑网站拦截、每个标签独立进程、通行密钥）、阅读器、标签页组、扩展。

**网友和评测说的**（少数派《2023 年末再谈 Safari 竞争力》、Tom's Guide、Cult of Mac 等）：

1. **干净。** 没有开屏广告、没有新闻流、没有"猜你喜欢"。打开就是搜索框和你的收藏。这是被提得最多的一条。
2. **快、省电。** 尤其老机型，用 Chrome 烫手，Safari 不烫。
3. **看得见的隐私。** 不是一句"我们很安全"，是每周给你一个数字："上周帮你挡了 16 个跟踪器。"
4. **阅读器。** 一键把乱七八糟的新闻页变成干净文章。
5. **标签页组。** 工作一堆、旅游一堆、购物一堆，分开不打架。
6. **手势。** 双指合拢看所有标签、下拉刷新、边缘滑动前进后退。
7. **跟系统长在一起。** 密码自动填、分享、画中画、检测到视频自动前置居中。
8. **不打扰。** 不弹"要不要设为默认"、不推更新日志、不问你要不要登录。

### 34.4 我们能抄的三条（已经能做的）

**① 看得见的隐私卡**

Safari 最聪明的一招是把"隐私"变成一个可数的数字。GeckoView 有 `TrackingProtectionDelegate.onTrackerBlocked`，每挡一个加一，存到 Room，起始页显示"本周挡住 N 个跟踪器"。成本很低，情感价值很高。

**② 阅读器排版**

不能只是"调 ReaderModeController 打开"。要定死视觉：
- 背景 `#FFFFFF`，正文 `#1C1C1E`
- 标题用衬线体（Android 自带 `serif` 家族，或打包 Noto Serif SC）
- 正文 18sp / 行高 1.7 / 左右边距 24dp
- 顶部一条 44dp 白条，只放"退出阅读器"和一个字号按钮
- 首屏顶部显示文章标题 + 作者 + 时间，下面一条 1dp 分隔线

**③ 起始页改成卡片流**

现在是"快捷方式网格 + 最近访问列表"两块。改成 Safari 那种纵向卡片：
```
Favorites（4 列圆角图标）
Privacy Report（盾牌 + 数字）
最近访问（横条大卡 × 5）
阅读列表（如果有）
```
卡片间距 20dp，卡片内边距 16dp，圆角 16dp。

### 34.5 抄不了的三条，说清楚为什么

| 抄不了 | 原因 |
| --- | --- |
| iCloud 跨设备同步 | 你明确不做云同步 |
| 系统级密码填充 / 通行密钥 | 需要系统权限和 Google 服务，GeckoView 只能自己存密码 |
| 检测到视频自动前置居中 | 要注入 JS 读视频元素位置，YouTube 这类站还会拦住 |

### 34.6 一句话

**Safari 让人喜欢的不是功能多，是"该在的地方都在，不该出现的一个都没有"。**

我们前几版一直在加东西（加按钮、加卡片、加动画），方向是反的。看完这些图，正确的做法是：把底栏减到 4 个、起始页做成 3 张卡片、阅读器做干净、隐私给个数字。**少四样，比多四样有用。**

### 34.7 安卓上到底能还原多少（诚实评估）

你说"喜欢 Safari 但在安卓上体验不了"，这个表就是答案：

| Safari 的能力 | 安卓能还原几成 | 怎么做 | 排期 |
| --- | --- | --- | --- |
| 网页铺满 + 底部工具栏悬浮 | 九成 | Compose + navigationBarsPadding，已在做 | 0.4 |
| 起始页卡片流 | 九成 | Compose 排，背景可自定义图 | 0.4 |
| 阅读器 | 八成 | GeckoView ReaderModeController + 自定义排版 | 0.6 |
| 看得见的隐私报告 | 八成 | TrackingProtectionDelegate 计数 + Room | 0.5 |
| 标签页组 | 八成 | Room 存组，底部分段控件切 | 0.5 |
| 智能防跟踪 | 七成 | GeckoView 内置跟踪保护（Disconnect 列表），可加严格档 | 0.5 |
| 底部工具栏滚动收缩 | 七成 | Compose 手势 + 动画，能做到"缩小"但做不到 Liquid Glass 那种"变形" | 0.4 |
| 密码自动填充 | 六成 | Android Autofill Framework 接入，体验不如系统原生 | 0.7 |
| 手势（双指合拢看标签） | 八成 | Compose detectTransformGestures | 0.4 |
| 视频检测前置 | 三成 | 要注入 JS + 站点对抗，只对部分站有效 | 不做 |
| 通行密钥 | 五成 | Credential Manager API，国内站点基本不支持 | 0.9 |
| iCloud 同步 | 零 | 已否决 | 不做 |

**结论：能还原到"八成像"。差的这两成，一半是系统权限，一半是苹果的私有渲染。**

---

## 35. Safari 逐功能解剖

这一轮把 Safari 每个具体功能都拆到按钮级。图源：Android Police 的 `aA` 菜单实拍、AppleInsider 的 iOS 26 一年回顾、Apple 官方隐私报告页、iMore 扩展教程、Cult of Mac 翻译教程、Apple 官方"添加到主屏幕"文档。

### 35.1 这轮看的图

| 图 | 内容 |
| --- | --- |
| Android Police | `aA` 菜单完整展开（十几项 + 底部字号条） |
| AppleInsider | iOS 26 版 `aA` 菜单（分组卡片 + 蓝色 Show Reader） |
| Apple 官方 | 隐私报告总览（盾牌 + 65 个跟踪器 + 33% 网站） |
| browserhow | 隐私报告详情（97 个 / 85% / doubleclick.net 跨 53 站） |
| Apple 官方 | 无痕浏览（深色 + 手掌图标 + 底部 ＋ / N 个标签 / ✓） |
| lifewire | 分享菜单（人像排 + App 排 + 操作列表） |
| iMore / tidbits | 扩展菜单 + 管理扩展页（开关列表） |
| Cult of Mac / 环球时报实拍 | 翻译网站（菜单项 → 选语言 → 整页翻译） |
| Apple 官方 | 添加到主屏幕（分享列表里那一项） |
| midatlanticconsulting | 三套布局真实对比（深色 Google 页） |
| 设置页 | 三套布局的图示选择器（三个手机小图 + 单选） |
| 头条实拍 | 画中画（全屏左上角按钮 → 浮窗） |

### 35.2 页面菜单（`aA`）—— 17 项逐条

这是 Safari 最核心的一个界面，我们之前完全没写。真实结构从上到下（iOS 26）：

| # | 菜单项 | 中文 | 我们的做法 |
| --- | --- | --- | --- |
| 1 | Show Top Address Bar | 显示顶部地址栏 | 不做（我们固定顶部） |
| 2 | Hide Distracting Items | 隐藏干扰项 | **做**，0.6 |
| 3 | Manage Extensions | 管理扩展 | 0.8 有扩展后做 |
| 4 | （扩展列表，带图标和橙色警告三角） | — | 0.8 |
| 5 | **Privacy Report　20 Trackers Prevented** | 隐私报告：已阻止 20 个跟踪器 | **做**，0.5，右侧显示数字 |
| 6 | Website Settings | 网站设置（权限） | **做**，0.5 |
| 7 | Request Desktop Website | 请求桌面网站 | **做**，0.4，我们已有 UA 能力 |
| 8 | Hide Toolbar | 隐藏工具栏 | **做**，0.4 |
| 9 | Turn Off Content Blockers | 关闭内容拦截器 | **做**，0.5 |
| 10 | Listen to Page | 朗读页面 | 0.9（TTS） |
| 11 | Report Translation Issue | 报告翻译问题 | 不做 |
| 12 | Translate Website… | 翻译网站 | **做**，0.6 |
| 13 | **Show Reader**（蓝色胶囊，主按钮） | 显示阅读器 | **做**，0.6 |
| 14 | — | 底部字号条 `A ——●—— A` | **做**，0.4，做成 5 档 |

**三个关键结论：**

1. **菜单是分组卡片，不是一长条。** iOS 26 里分成 4 组，组间灰色间隙。我们做的时候必须分组，不能平铺 14 行。
2. **`Show Reader` 是唯一的蓝色按钮**，放在最下面，像"主行动"。说明阅读器是 Safari 最想让你用的功能。
3. **底部字号条是常驻的**，不是二级菜单。调字号是高频操作。

**我们的菜单定稿（8 项 + 字号条）：**

```
┌─────────────────────────────┐
│ 🌐 桌面版网站            ›  │
│ 🛡 隐私报告        已挡 128 │
│ 🔤 翻译网站              ›  │
│ 📖 隐藏干扰项               │
└─────────────────────────────┘
┌─────────────────────────────┐
│ ⚙ 网站设置               ›  │
│ 🚫 内容拦截          开 ›  │
└─────────────────────────────┘
┌─────────────────────────────┐
│      A ──●──── A            │
└─────────────────────────────┘
┌─────────────────────────────┐
│      📖 显示阅读器           │  ← 蓝色胶囊
└─────────────────────────────┘
```

### 35.3 隐私报告的三层结构

Safari 的隐私报告不是一张图，是三层：

**第一层：起始页卡片**
```
🛡  过去七天，Safari 帮你挡了 16 个跟踪器。
```

**第二层：总览（点进去）**
```
        隐私报告                    完成
🛡 Safari 阻止跟踪器跨网站跟踪你。
   显示更多

过去 30 天
┌──────────────┬──────────────┐
│ 已阻止的跟踪器 │ 联系过跟踪器的 │
│      97      │    网站 85%   │
└──────────────┴──────────────┘

最常遇到的跟踪器
doubleclick.net 已在 53 个网站上
试图建立你的资料
```

**第三层：明细分段**
```
  [ 网站 ]    [ 跟踪器 ]
当前网站
weather.com  ████████████ 39
rsi.ch       ████ 14
google.ch    █ 1
```

绿色进度条表示数量。**这个设计极简但极有说服力**：把抽象的"隐私保护"变成"39 个"。

我们怎么做：GeckoView 的 `TrackingProtectionDelegate.onTrackerBlocked(session, tracker, categories)` 每次回调加一，写 Room 表 `tracker_log(host, tracker_host, time)`，起始页和菜单各读一次聚合。

### 35.4 无痕浏览

- 整页**深灰黑**（不是纯黑），中间一个手掌图标
- 标题"无痕浏览"，下面两行说明
- 底部一条：`＋` / `无痕浏览　8 个标签` / `✓`（蓝色圆形对勾）
- 地址栏在无痕下变深色
- 闲置自动上锁，需要 Face ID 解锁
- 无痕标签不出现在历史、不同步、不参与自动填充
- 已装的扩展在无痕里自动关闭

**我们抄什么**：深色 + 手掌图标 + 底部三段（＋ / N 个标签 / 完成）这个结构直接搬。上锁做数字密码就行（安卓没有统一 Face ID）。

### 35.5 分享菜单的分组

从上到下四段：

1. **头部**：网页缩略图 + 标题 + 域名 + "选项 >"
2. **人像排**：AirDrop 到联系人（横向头像）
3. **App 排**：AirDrop / 信息 / 邮件 / 备忘录 / ...
4. **操作列表**（每行右边一个图标）：
   - 拷贝
   - 添加到阅读列表
   - 添加书签
   - 添加到个人收藏
   - 在页面上查找
   - 添加到主屏幕
   - 标记
   - 打印

**我们抄什么**：头部缩略图 + 操作列表两段。人像排和 App 排用安卓的 `ShareCompat` 系统分享替代，不自己画。

### 35.6 扩展管理

- 从 `aA` → 管理扩展进入
- 顶部搜索框
- 每个扩展一行：图标 + 名字 + 开关（绿/灰）
- 有权限问题的显示**橙色三角**，点进去要授权"一天"或"始终"
- 底部一个蓝色文字链接"更多扩展"

**我们的现实**：GeckoView 支持 WebExtension，但生态远不如 Safari。0.8 再碰，先记下这个界面长什么样。

### 35.7 翻译

- `aA` → 翻译网站 → 选目标语言（英/西/中/法/德/俄/葡）
- 整页替换翻译，不是盖一层
- 再点 → "显示原始网页"还原
- 有"报告翻译问题"

**我们怎么做**：GeckoView 没有内置翻译（Firefox 的翻译引擎是单独组件）。两条路：接第三方翻译 API（要 key、要钱），或本地小模型（体积大）。**0.6 再定，先把入口做出来，点进去说明"即将支持"。**

### 35.8 网页 App（iOS 26 新增）

分享 → 添加到主屏幕 → 打开"作为网页 App 打开" → 图标进桌面，**全屏无浏览器 UI，出现在任务切换器里，能收通知**。

**这个对我们太合适了**：安卓的 TWA（Trusted Web Activity）或直接用一个精简 Activity 装 GeckoView 就能做。0.7 做，是很讨喜的功能。

### 35.9 三套布局的真实差异（修正 32 节）

看了深色对比图才看清：

| | Top | Bottom | Compact（默认） |
| --- | --- | --- | --- |
| 地址栏位置 | 顶部 | 底部，全宽 | 底部，只占中间一小段 |
| 底部图标排 | 有（5 个） | 无（合并进地址栏） | 无 |
| 滚动行为 | 工具栏后退隐藏 | 整条收缩变窄 | 缩成一个点 |
| 网页可视高度 | 最少 | 中 | 最多 |

三套**都是浮动的、半透明的，网页从下面透出来**。Compact 在 iPadOS 26 和 macOS 26 上都没有，只有 iPhone 有。

**我们的定位不变**：走 Top（地址栏在上）+ 底部悬浮胶囊。理由是我们需要 5 个动作直达，Compact 藏太多。

### 35.10 Safari 的缺点（这轮也看了，防止我们抄错）

来自 BGR、Hacker News、App Store 评论、Wikipedia：

1. **更新绑死在系统上**——iOS 不更新，Safari 就不更新。
2. **不能换主题**，只能跟随系统深浅色；没有垂直标签；没有分屏。
3. **扩展生态弱**，App Store 里能用的就那么些。
4. **iPad 上标签总览卡**（有用户说 4fps）。
5. **长按链接的菜单时机很怪**，有时选中文字有时弹菜单。
6. **开发者工具远不如 Chrome**。
7. **后台标签不冻结**，开多了耗电吃内存。
8. **键盘弹出会挡住底部栏**（App Store 有人专门吐槽）。
9. **网页兼容性**：新标准跟进慢，开发者要额外适配。
10. **只有苹果设备能用**。

**这几条对我们都是"避开清单"**：
- 我们是独立 App，更新不受系统限制 → 这是优势，写进宣传
- 我们要做主题（至少跟随系统 + 手动切换）
- 后台标签要冻结（GeckoView 有 `setActive(false)`）
- **键盘弹出时底栏要跟着抬起来**（`imePadding`，我们已经做了，别丢）
- 标签墙性能要压住，不能像 Safari 那样卡

### 35.11 一句话总结这轮

**Safari 的"简单"是假象**：一个 `aA` 菜单里塞了 17 项功能，但它用分组卡片 + 一个蓝色主按钮 + 一条字号滑块，让它看起来像 4 件事。

**我们的差距不在功能，在"收纳"**。功能我们大多能做，做不出来的是这种收纳能力。

### 35.12 安卓上已有的"类 Safari"产品

搜"安卓 像 Safari 的浏览器"，出来两个：

- **Savannah Browser**：4MB，Google Play 上明说"UI inspired by Safari"，实际是个简陋套壳，功能极少。
- **Via**：1.5MB，极简，无新闻无推送，但它是"极简"不是"Safari"。

**说明一件事**：安卓上想要 Safari 那种质感的人不少，但没人真做出来过。要么是套壳，要么只是"简单"。**这正好是我们的位置**——GeckoView 真内核 + Safari 的收纳逻辑，市面上没有第二个。
