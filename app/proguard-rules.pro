# KajKhuji Android R8 Full Mode Rules (< 15 MB target APK/AAB)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.kajkhujibd.shared.model.**$$serializer { *; }
-keepclassmembers class com.kajkhujibd.shared.model.** { *** Companion; }

# Google Tink & SQLCipher
-keep class com.google.crypto.tink.** { *; }
-keep class net.zetetic.** { *; }
-dontwarn com.google.crypto.tink.**

# OkHttp & Ktor
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
