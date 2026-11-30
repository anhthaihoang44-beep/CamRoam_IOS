# Keep serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.camroam.roamcam.data.model.**$$serializer { *; }
-keepclassmembers class com.camroam.roamcam.data.model.** { *** Companion; }
-keepclasseswithmembers class com.camroam.roamcam.data.model.** { kotlinx.serialization.KSerializer serializer(...); }
