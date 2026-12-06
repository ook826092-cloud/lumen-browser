# Lumen R8 规则
# 目标：能混淆的业务代码尽量混淆；内核、JNI、反射入口原样保留。

# 保留行号，崩溃栈可读（不保留局部变量名）
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# 注解、泛型签名、内部类：R8 默认会处理，这里显式保留防止反射读不到
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# ---------- GeckoView ----------
# GeckoView 大量通过 JNI / 反射拿类和方法，整包保留最稳。
# 这部分体积本来就大，混淆收益有限， stability 优先。
-keep class org.mozilla.geckoview.** { *; }
-keep class org.mozilla.gecko.** { *; }
-keep class org.mozilla.components.** { *; }
-dontwarn org.mozilla.**

# GeckoView 的委托接口由 native 侧回调，方法名不能被改
-keep interface org.mozilla.geckoview.GeckoSession$* { *; }
-keep class * implements org.mozilla.geckoview.GeckoSession$ContentDelegate { *; }
-keep class * implements org.mozilla.geckoview.GeckoSession$NavigationDelegate { *; }
-keep class * implements org.mozilla.geckoview.GeckoSession$ProgressDelegate { *; }
-keep class * implements org.mozilla.geckoview.GeckoSession$PermissionDelegate { *; }
-keep class * implements org.mozilla.geckoview.GeckoRuntime$Delegate { *; }
-keep class * implements org.mozilla.geckoview.WebExtensionController$PromptDelegate { *; }
-keep class * implements org.mozilla.geckoview.WebExtensionController$AddonManagerDelegate { *; }

# ---------- OkHttp / Okio ----------
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# ---------- Kotlin 协程 ----------
# 协程内部有 ServiceLoader 和调试名，保留元数据避免奇怪崩溃
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**

# ---------- 序列化（后续接 kotlinx.serialization 时用得上） ----------
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# ---------- 日志 ----------
# release 包删掉 Verbose/Debug 日志，减少体积和泄露面
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
