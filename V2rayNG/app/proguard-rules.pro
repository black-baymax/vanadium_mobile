# Preserve generic signatures, enclosing method info, and annotations needed by Gson & Kotlin reflection
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# App DTOs & enums serialized via Gson / Java Serializable
-keep class com.v2ray.ang.dto.** { *; }
-keep class com.v2ray.ang.enums.** { *; }

# Native core Go / Xray JNI bindings (also bundled via libv2ray.aar consumer rules)
-keep class go.** { *; }
-keep class libv2ray.** { *; }
-keep class * implements libv2ray.CoreCallbackHandler { *; }
-keep class * implements libv2ray.ProcessFinder { *; }

# HEV tun2socks JNI FindClass + RegisterNatives methods in TProxyService
-keep class com.v2ray.ang.service.TProxyService {
    static native <methods>;
}

# MMKV native static initialization
-keep class com.tencent.mmkv.** { *; }

# AndroidX ProfileInstaller startup verifier
-keep class androidx.profileinstaller.** { *; }