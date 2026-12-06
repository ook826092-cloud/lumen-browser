package com.lumen.browser.core.crx

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/**
 * manifest.json 映射：Chrome MV2/MV3 → Firefox WebExtension。
 *
 * 差异点（MDN "Chrome incompatibilities"）：
 *  - MV3 的 `background.service_worker` → MV2 的 `background.scripts`
 *  - MV3 的 `host_permissions` → MV2 的 `permissions`
 *  - MV3 的 `action` → MV2 的 `browser_action`
 *  - MV3 的 `web_accessible_resources: [{resources, matches}]` → MV2 的 `["*"]`
 *  - 必须补 `browser_specific_settings.gecko.id`，否则 AMO 不收
 *  - `minimum_chrome_version` 直接删，Firefox 不认
 */
object ManifestMapper {

    internal fun map(src: JsonObject, info: ContainerInfo): Pair<JsonObject, List<String>> {
        val warnings = mutableListOf<String>()
        val out = buildJsonObject {
            // —— 基础字段照抄 ——
            for (key in listOf("name", "version", "description", "author", "homepage_url", "icons")) {
                src[key]?.let { put(key, it) }
            }

            // —— manifest_version 统一降到 2，GeckoView 兼容面最大 ——
            val mv = src["manifest_version"]?.jsonPrimitive?.content?.toIntOrNull() ?: 3
            put("manifest_version", 2)
            if (mv == 3) {
                warnings += "manifest_version 3 → 2：Service Worker 背景页需人工复测"
            }

            // —— 权限合并 ——
            val perms = mutableListOf<JsonElement>()
            src["permissions"]?.jsonArray?.forEach { perms += it }
            src["host_permissions"]?.jsonArray?.forEach {
                perms += it
                warnings += "host_permissions 合并进 permissions（MV3→MV2）"
            }
            src["optional_permissions"]?.jsonArray?.forEach { /* 保留到下面 */ }
            if (perms.isNotEmpty()) put("permissions", JsonArray(perms))

            src["optional_permissions"]?.let { put("optional_permissions", it) }
            src["content_security_policy"]?.let { put("content_security_policy", it) }

            // —— 背景脚本：service_worker → scripts ——
            src["background"]?.jsonObject?.let { bg ->
                when {
                    bg.containsKey("service_worker") -> {
                        val sw = bg["service_worker"]?.jsonPrimitive?.contentOrNull() ?: "background.js"
                        put("background", buildJsonObject {
                            put("scripts", JsonArray(listOf(JsonPrimitive(sw))))
                            put("persistent", JsonPrimitive(false))
                        })
                        warnings += "background.service_worker → background.scripts($sw)：事件页写法，需复测"
                    }
                    bg.containsKey("scripts") -> put("background", bg)
                    else -> put("background", bg)
                }
            }

            // —— action / browser_action / page_action ——
            src["action"]?.let {
                put("browser_action", it)
                warnings += "action → browser_action（MV3→MV2）"
            }
            src["browser_action"]?.let { put("browser_action", it) }
            src["page_action"]?.let { put("page_action", it) }

            // —— options / devtools ——
            src["options_ui"]?.let { put("options_ui", it) }
            src["options_page"]?.let { put("options_page", it) }
            src["devtools_page"]?.let { put("devtools_page", it) }

            // —— 内容脚本 ——
            src["content_scripts"]?.let { put("content_scripts", it) }

            // —— web_accessible_resources ——
            src["web_accessible_resources"]?.let { war ->
                val normalized = normalizeWar(war)
                if (normalized != war) warnings += "web_accessible_resources 格式 MV3 → MV2"
                put("web_accessible_resources", normalized)
            }

            // —— 命令 / 快捷键 ——
            src["commands"]?.let { put("commands", it) }

            // —— 未识别字段原样保留，便于排查 ——
            for ((k, v) in src) {
                if (k !in HANDLED_KEYS && k != "minimum_chrome_version") {
                    put(k, v)
                }
            }
            if (src.containsKey("minimum_chrome_version")) {
                warnings += "移除 minimum_chrome_version（Firefox 不识别）"
            }

            // —— 必须补 gecko id ——
            put("browser_specific_settings", buildJsonObject {
                put("gecko", buildJsonObject {
                    put("id", JsonPrimitive(ExtensionId.of(info.publicKeyPem, src)))
                    put("strict_min_version", JsonPrimitive("115.0"))
                })
            })
        }
        return out to warnings
    }

    /** 上面已经显式映射过的字段，剩下的才原样带过来 */
    private val HANDLED_KEYS = setOf(
        "name", "version", "description", "author", "homepage_url", "icons", "manifest_version",
        "permissions", "optional_permissions", "content_security_policy", "background",
        "action", "browser_action", "page_action", "options_ui", "options_page", "devtools_page",
        "content_scripts", "web_accessible_resources", "commands", "browser_specific_settings",
    )

    /** MV3 `[{resources:[...], matches:[...]}]` → MV2 `["*"]`（宽松但能跑） */
    private fun normalizeWar(war: JsonElement): JsonElement {
        val arr = war as? JsonArray ?: return war
        if (arr.isEmpty()) return war
        val first = arr.first()
        if (first is JsonPrimitive) return war  // 已经是 MV2 格式
        // MV3 格式：取所有 resources 平铺
        val flat = mutableListOf<JsonElement>()
        arr.forEach { item ->
            val obj = item as? JsonObject ?: return@forEach
            obj["resources"]?.jsonArray?.forEach { flat += it }
        }
        return JsonArray(flat.ifEmpty { listOf(JsonPrimitive("*")) })
    }

    private fun JsonPrimitive.contentOrNull(): String? =
        if (this.isString) this.content else null
}

internal fun JsonObject.readStringList(key: String): List<String> {
    val arr = this[key] as? JsonArray ?: return emptyList()
    return arr.mapNotNull { (it as? JsonPrimitive)?.content }
}
