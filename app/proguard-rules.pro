-keep class com.megabyte11.hypersuck.core.shizuku.ShellUserService { *; }
-keep class com.megabyte11.hypersuck.shizuku.IShellService { *; }
-keep class com.megabyte11.hypersuck.shizuku.IShellService$* { *; }
-keep class rikka.shizuku.** { *; }
-dontwarn rikka.shizuku.**
-keep class org.lsposed.hiddenapibypass.** { *; }
-dontwarn org.lsposed.hiddenapibypass.**
-keep class com.megabyte11.hypersuck.core.shizuku.ShizukuPackageManager { *; }

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.megabyte11.hypersuck.core.backup.**$$serializer { *; }
-keepclassmembers class com.megabyte11.hypersuck.core.backup.** {
    *** Companion;
}
-keepclasseswithmembers class com.megabyte11.hypersuck.core.backup.** {
    kotlinx.serialization.KSerializer serializer(...);
}
