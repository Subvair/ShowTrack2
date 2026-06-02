-keep class com.example.domain.model.** { *; }
-keep class com.example.data.remote.dto.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
# AppMetrica
-keep class io.appmetrica.analytics.** { *; }
# VK SDK
-keep class com.vk.** { *; }
# Yandex
-keep class com.yandex.** { *; }
