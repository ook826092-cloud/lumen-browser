package com.lumen.browser.browser

import android.content.Context
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings

/**
 * GeckoRuntime 是进程级单例，一个 App 只能有一个。
 *
 * 这里打开的几个开关：
 *  - [GeckoRuntimeSettings.Builder.extensionsWebAPIEnabled]：把 `navigator.mozAddonManager`
 *    暴露给网页。打开后 AMO 商店会认出这是"可安装扩展的浏览器"，直接渲染"添加到浏览器"按钮。
 *    这不是劫持，Firefox for Android 就是这么做的。
 *  - [GeckoRuntimeSettings.Builder.aboutConfigEnabled]：开发者能进 about:config。
 */
object Gecko {

    @Volatile
    private var instance: GeckoRuntime? = null

    fun runtime(context: Context): GeckoRuntime =
        instance ?: synchronized(this) {
            instance ?: GeckoRuntime.create(
                context.applicationContext,
                GeckoRuntimeSettings.Builder()
                    .aboutConfigEnabled(true)
                    .extensionsWebAPIEnabled(true)
                    .javaScriptEnabled(true)
                    // 关掉字体膨胀：否则 CSS 未到达时内核会先按桌面排版放大文字，
                    // 样式一到又缩回去，视觉上就是"字突然变大再正常"。
                    .fontInflation(false)
                    .automaticFontSizeAdjustment(false)
                    .build()
            ).also { instance = it }
        }
}
