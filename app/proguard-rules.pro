-keepattributes *Annotation*
-keepclassmembers class * {
    @dagger.hilt.* <methods>;
}

# Anthropic Java SDK
-keep class com.anthropic.** { *; }
-dontwarn com.anthropic.**
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**
-keep class okio.** { *; }
-dontwarn okio.**
-keep class com.fasterxml.jackson.** { *; }
-dontwarn com.fasterxml.jackson.**
-keepnames class com.fasterxml.jackson.** { *; }
