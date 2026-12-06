import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.lumen.browser"
    compileSdk = 36
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.lumen.browser"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-alpha01"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true

        resourceConfigurations += listOf("en", "zh", "zh-rCN", "zh-rTW", "ja", "ko", "ru", "es", "pt", "de", "fr")
    }

    // —— 正式签名：从环境变量读取（CI 用 Secrets，本地导出同名变量）。
    //    keystore 不进仓库，避免公开仓库泄露签名。
    val keystorePath = System.getenv("KEYSTORE_PATH").orEmpty()
    val hasKeystore = keystorePath.isNotEmpty()

    signingConfigs {
        if (hasKeystore) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")

                // 三种签名方案同时开启，兼容不同 Android 版本与安装器
                enableV1Signing = true   // JAR 签名，Android 6 及以下唯一方案
                enableV2Signing = true   // APK Signature Scheme v2，Android 7+
                enableV3Signing = true   // v3，Android 9+，支持密钥轮换
                enableV4Signing = false  // v4 仅用于增量安装，普通分发不需要
            }
        }
    }

    flavorDimensions += "engine"

    productFlavors {
        // lite：核心浏览器 + 嗅探 + 原生解析器。不带 Python / yt-dlp，体积最小。
        create("lite") {
            dimension = "engine"
            applicationIdSuffix = ".lite"
            versionNameSuffix = "-lite"
            isDefault = true
        }
        // full：在 lite 之上叠加 Chaquopy + CPython + yt-dlp，做长尾站点兜底。
        create("full") {
            dimension = "engine"
        }
    }

    buildTypes {
        release {
            // R8 混淆 + 资源裁剪
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            ndk { debugSymbolLevel = "SYMBOL_TABLE" }
            if (hasKeystore) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf("-opt-in=kotlin.RequiresOptIn")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/DEPENDENCIES"
            excludes += "/META-INF/LICENSE*"
            excludes += "/META-INF/NOTICE*"
        }
        // SO 压缩：native 库以压缩形式放进 APK，安装时由系统解压。
        // 代价是安装后占用略增、首次启动多一次解压，换来更小的下载体积。
        jniLibs {
            useLegacyPackaging = true
        }
    }

    sourceSets {
        getByName("main") {
            // parser-lab 的实验性解析器（只看效果、不打包进 release）
            // assets 里放 PDF.js、字体、许可证声明、翻译语言包清单
            assets.srcDirs("src/main/assets")
        }
    }
}

dependencies {
    // —— Compose（BOM 统一版本）——
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)
    implementation(libs.compose.runtime)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // —— 协程 / 序列化 ——
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    // —— 依赖注入 / 持久化 ——
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.datastore.preferences)

    // —— UI ——
    implementation(libs.miuix.ui)
    implementation(libs.miuix.glass)
    implementation(libs.miuix.blur)
    implementation(libs.miuix.material)
    implementation(libs.miuix.squircle)
    implementation(libs.coil.compose)

    // —— 内核：GeckoView（arm64-v8a 单 ABI）——
    implementation(libs.geckoview.arm64)

    // —— 媒体播放 ——
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.exoplayer.dash)
    implementation(libs.media3.ui)
    implementation(libs.media3.session)

    // —— 网络 ——
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    // —— 解析 / 抓取 ——
    implementation(libs.jsoup)

    // —— 导出：Markdown / PDF / DOCX / EPUB ——
    implementation(libs.pdfbox.android)
    implementation(libs.markwon.core)
    implementation(libs.markwon.ext.tables)
    implementation(libs.markdown.renderer.m3)
    implementation(libs.readium.shared)
    implementation(libs.readium.streamer)
    implementation(libs.readium.navigator)

    // —— 下载 / BT ——
    implementation(libs.jlibtorrent.android)

    // —— 本地服务 / 播放列表 ——
    implementation(libs.nanohttpd)
    implementation(libs.open.m3u8)

    // —— 扫码 ——
    implementation(libs.zxing.embedded)

    // —— 测试 ——
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
