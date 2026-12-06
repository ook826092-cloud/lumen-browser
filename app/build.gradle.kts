import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.lumen.browser"
    compileSdk = 37
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.lumen.browser"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-alpha01"

        vectorDrawables.useSupportLibrary = true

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

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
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

    // —— 测试 ——
    testImplementation("junit:junit:4.13.2")
}
