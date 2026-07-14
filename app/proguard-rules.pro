# FFmpegKit
-keep class com.arthenica.ffmpegkit.** { *; }
-keep class com.arthenica.smartexception.** { *; }
-dontwarn com.arthenica.ffmpegkit.**

# Native/JNI classes
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep RIFE processor entry points
-keep class com.frameinterpolator.data.local.RIFEProcessor { *; }

# Keep Kotlin metadata for DataStore and enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep DataStore/Preferences keys (optional safety)
-keep class com.frameinterpolator.data.repository.AppPreferencesRepository { *; }

# Jetpack Compose & Navigation
-keepnames class com.frameinterpolator.presentation.screen.* { *; }
-keepnames class com.frameinterpolator.presentation.component.* { *; }
-keepnames class com.frameinterpolator.presentation.viewmodel.* { *; }
-keepnames class androidx.navigation.** { *; }

# ViewModel constructors used by compose viewModel()
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(android.app.Application);
}

# Keep coroutines suspend functions
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}

# Preserve line numbers for crash reporting
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
