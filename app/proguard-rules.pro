# ============================================================
# Smart Browser ProGuard / R8 Keep Rules (v1.0.66+)
# ============================================================

# 1. Keep readable stack traces for Firebase Crashlytics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# 2. WebView @JavascriptInterface bridges (SmartErr, LumenBridge, etc.)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class com.smartbrowser.app.MainActivity$* {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.smartbrowser.app.MainActivity$LumenBridge { *; }

# 3. Manifest-declared Activity & Services
-keep public class com.smartbrowser.app.MainActivity { *; }
-keep public class com.smartbrowser.app.LumenDnsVpnService { *; }
-keep public class com.smartbrowser.app.BgMediaService { *; }
-keep public class com.smartbrowser.app.SmartDownloadService { *; }
-keep public class com.smartbrowser.app.SmartFirebaseMessagingService { *; }

# 4. State & Download data models
-keep class com.smartbrowser.app.SmartState$* { *; }
-keep class com.smartbrowser.app.SmartDownloadManager$DownloadItem { *; }

# 5. AndroidX WebKit & WebView compatibility
-keep class androidx.webkit.** { *; }
-dontwarn androidx.webkit.**

# 6. Google Mobile Ads, UMP Consent SDK, Firebase & ZXing
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.gms.**
-dontwarn com.google.android.ump.**
-dontwarn com.google.firebase.**
-dontwarn com.google.zxing.**
-dontwarn org.chromium.**
