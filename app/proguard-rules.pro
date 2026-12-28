# ============================================================
# Smart Browser ProGuard / R8 Keep Rules (v1.0.67+ / AGP 9 Safe)
# ============================================================

# 1. Keep readable stack traces for Firebase Crashlytics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# 2. Keep all Android components & their constructors (AGP 9 R8 no longer keeps <init> implicitly)
-keep public class * extends android.app.Activity { public <init>(...); }
-keep public class * extends android.app.Service { public <init>(...); }
-keep public class * extends android.content.BroadcastReceiver { public <init>(...); }
-keep public class * extends android.content.ContentProvider { public <init>(...); }
-keep public class * extends android.view.View { public <init>(...); }

# 3. Keep Smart Browser classes, inner Views, bridges, and data models
-keep class com.smartbrowser.app.** { *; }
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# 4. AGP 9 R8 Fix: Firebase ComponentRegistrars, Crashlytics, Remote Config, Analytics, Messaging
-keep class * implements com.google.firebase.components.ComponentRegistrar {
    <init>(...);
    *;
}
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# 5. AGP 9 R8 Fix: Google Mobile Ads (AdMob), UMP Consent SDK & Play Services
-keep class com.google.android.gms.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.gms.**
-dontwarn com.google.android.ump.**

# 6. AGP 9 R8 Fix: AndroidX Startup Initializers, WorkManager & WebKit
-keep class * implements androidx.startup.Initializer {
    <init>(...);
    *;
}
-keep class androidx.startup.** { *; }
-keep class androidx.work.** { *; }
-keep class * extends androidx.work.ListenableWorker {
    <init>(...);
    *;
}
-keep class androidx.webkit.** { *; }
-dontwarn androidx.startup.**
-dontwarn androidx.work.**
-dontwarn androidx.webkit.**

# 7. ZXing & Chromium warnings
-dontwarn com.google.zxing.**
-dontwarn org.chromium.**

-dontwarn dev.chrisbanes.haze.**
