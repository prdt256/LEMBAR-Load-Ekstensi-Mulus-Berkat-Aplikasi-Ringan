# ProGuard rules for Lembar - Comic Reader App

# Keep Kotlin metadata
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Keep Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Keep Coil
-keep class coil.** { *; }
-dontwarn coil.**

# Keep OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Keep data model classes
-keep class com.lembar.app.ui.model.** { *; }

# Keep Android components
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
