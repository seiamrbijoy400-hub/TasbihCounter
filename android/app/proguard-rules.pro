# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Keep kotlinx.serialization descriptors & serializers intact
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class bd.orgs.tasbihonline.app.domain.model.**$$serializer { *; }
-keepclassmembers class bd.orgs.tasbihonline.app.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class bd.orgs.tasbihonline.app.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
