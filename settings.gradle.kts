pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        // GeckoView 预编译内核
        maven("https://maven.mozilla.org/maven2/")
    }
}

rootProject.name = "lumen-browser"
include(":app")
