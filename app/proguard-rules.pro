# BasCevir R8 / ProGuard rules

# ML Kit Translate & Text Recognition
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Keep DataStore proto classes
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Keep Kotlin metadata and coroutines
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes *Annotation*

# Keep app domain models for reflection-free clarity
-keep class com.bascevir.app.core.model.** { *; }
-keep class com.bascevir.app.core.update.ReleaseInfo { *; }
