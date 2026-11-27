# MindCore Contacts X ProGuard / R8 keep rules

# Keep Room database implementations, DAOs, and entities
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Keep Kotlinx Serialization models and generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.mindcorecontactsx.**$$serializer { *; }
-keepclassmembers class com.mindcorecontactsx.** {
    *** Companion;
}
-keepclasseswithmembers class com.mindcorecontactsx.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep AndroidX Biometric and Security Crypto reflection entry points
-keep class androidx.biometric.** { *; }
-keep class androidx.security.crypto.** { *; }
