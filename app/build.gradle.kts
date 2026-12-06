plugins {
    // AGP 9 自带 Kotlin 支持，不再单独应用 kotlin-android
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.lumen.browser"
    // Android 37 起平台有小版本，Compose 1.13 要求 >= 37.1，直接顶到 37.2
    compileSdk = 37
    compileSdkMinor = 2
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.lumen.browser"
        minSdk = 26
        // Android 17（API 37）：裁剪行为、16KB 页、edge-to-edge 强制都由这个目标版本生效
        targetSdk = 37
        versionCode = 12
        versionName = "0.3.1-alpha01"

        vectorDrawables.useSupportLibrary = true

        // 只出 arm64-v8a 单 ABI。GeckoView 本来只接 arm64，
        // 包里出现的 armeabi-v7a / x86 / x86_64 全是某个 AndroidX 依赖顺手带进来的小库，
        // 留着只会让安装器误判成"四合一包"，还白占体积。
        ndk {
            abiFilters += listOf("arm64-v8a")
        }

        buildConfigField("String", "GECKO_VERSION", "\"${libs.versions.geckoview.get()}\"")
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
        // full：主发行版。M0 与 lite 内容一致，M7 起叠加 Chaquopy + yt-dlp 长尾兜底。
        create("full") {
            dimension = "engine"
            isDefault = true
        }
        // lite：不带宽带兜底引擎，体积最小，给低配机和敏感用户。
        create("lite") {
            dimension = "engine"
            applicationIdSuffix = ".lite"
            versionNameSuffix = "-lite"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasKeystore) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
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
}

ksp {
    // 表结构快照进仓库：以后改表必须能看到历史版本，才写得出迁移
    arg("room.schemaLocation", "$projectDir/schemas")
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

    // —— mochi：iOS 26 液态玻璃组件库（主题/工具栏/菜单/骨架屏）——
    implementation(libs.mochi.compose)
    implementation(libs.mochi.icons)


    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // —— 协程 / 序列化 ——
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    // —— 内核：GeckoView（arm64-v8a 单 ABI）——
    implementation(libs.geckoview.arm64)

    // —— 网络 ——
    implementation(libs.okhttp)

    // —— HTML 解析（站点解析器 / 网页抓取）——
    implementation(libs.jsoup)

    // —— 数据库：Room / SQLite ——
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // —— 测试 ——
    testImplementation("junit:junit:4.13.2")
}
