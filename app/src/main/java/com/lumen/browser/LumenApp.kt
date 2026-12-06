package com.lumen.browser

import android.app.Application
import com.lumen.browser.core.db.LegacyMigration
import com.lumen.browser.core.diag.LogBus
import com.lumen.browser.core.diag.NetLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * 应用入口。
 *
 * 只干两件事：把日志总线接到数据库，把旧 JSON 数据搬进 Room。
 * 其余业务初始化都留在各自的 Store 里，别往这儿堆。
 */
class LumenApp : Application() {

    override fun onCreate() {
        super.onCreate()
        LogBus.init(this)
        NetLog.init(this)
        // 一次性迁移；失败不写标记，下次启动重试，原文件不动
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { LegacyMigration.runIfNeeded(this@LumenApp) }
        }
    }
}
