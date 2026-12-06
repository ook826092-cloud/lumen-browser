# 更新日志

本文件是发布说明的唯一来源。每次发版，在**最上面**加一节，标题格式固定为：

```
## [版本号] - 日期
```

GitHub Actions 会用 `## [版本号]` 这一节的内容作为 Release 说明，所以：
**标题里的版本号必须和 `app/build.gradle.kts` 里的 `versionName` 完全一致**，否则 Release 说明会是空的。

---

## [0.1.0-alpha01] - 2026-12-06

第一个可以装的版本。目标只有一个：证明 GeckoView 这条路在 Android 上跑得通。

### 新增

- **GeckoView 内核接入**：用 Mozilla 官方预编译的 `geckoview-arm64-v8a`，不自己编内核
- **基础浏览**：地址栏、前进 / 后退 / 刷新 / 停止、加载进度、页面标题
- **Safari 风格底栏**：底部工具条 + 地址输入框，单手能摸到
- **扩展能力开关**：`extensionsWebAPIEnabled` 已打开，AMO 能识别这是"可安装扩展的浏览器"
- **CRX → XPI 转换器**（核心逻辑已完整，界面待接）
  - CRX2 / CRX3 容器剥离，含 protobuf 公钥提取
  - manifest 从 MV3 降到 MV2，Service Worker 换成事件页
  - `chrome.*` → `browser.*` 保守替换
  - 确定性扩展 ID 派生
  - A / B / C 三档兼容分级
- **站点解析器骨架**：抖音（出直链）、X（走 fxtwitter 镜像）、B 站（WBI 待补）、通用媒体嗅探
- **全领域模型**：下载任务、媒体条目、书架、抓取文档、扩展

### 构建

- `full` / `lite` 两个 flavor（M0 内容一致，M7 起 full 才开始带 yt-dlp）
- R8 混淆 + 资源裁剪 + native 库压缩
- v1 + v2 + v3 三套签名方案同时开启
- 只出 release，不出 debug

### 已知问题

- 还没有标签页管理，一次只能开一个页面
- 下载器还没接，点链接下载走系统
- 翻译、书架、抓取导出都只有模型和骨架，没有界面
- B 站解析器没实现 WBI 签名，出不了直链
