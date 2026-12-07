-keepattributes *Annotation*, InnerClasses, Signature
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.muslimhub.app.data.model.** { *; }
-keep,includedescriptorclasses class com.muslimhub.app.data.model.**$$serializer { *; }
-keepclassmembers class com.muslimhub.app.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.muslimhub.app.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.muslimhub.app.alarm.DhikrReminderWorker { *; }
