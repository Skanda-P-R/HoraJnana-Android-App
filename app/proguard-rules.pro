# -------------------------------------------------------------------------
# HoraJnana ProGuard / R8 Optimization Keep Rules
# -------------------------------------------------------------------------

# Preserve all Backend DTOs and Data Models to prevent JSON deserialization failure
-keep class com.hora.jnana.models.** { *; }
-keepclassmembers class com.hora.jnana.models.** { *; }

-keep class com.hora.jnana.api.models.** { *; }
-keepclassmembers class com.hora.jnana.api.models.** { *; }

-keep class com.hora.jnana.ui.screens.PanchangaState { *; }
-keep class com.hora.jnana.ui.screens.LimbSubItem { *; }

# Preserve Moshi annotations, adapter factories, and reflection
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-keepclassmembers class * {
    @com.squareup.moshi.* <fields>;
    @com.squareup.moshi.* <methods>;
}
-keep class com.squareup.moshi.** { *; }
-keep interface com.squareup.moshi.** { *; }

# Keep Kotlin reflection metadata required by Moshi KotlinJsonAdapterFactory
-keep class kotlin.reflect.** { *; }
-keep class kotlin.Metadata { *; }

# Keep Retrofit API interfaces
-keep interface com.hora.jnana.api.** { *; }
-keepclassmembers interface com.hora.jnana.api.** { *; }

# -------------------------------------------------------------------------
# WorkManager & Room Internal Database Protection
# -------------------------------------------------------------------------
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomDatabase$Callback
-keep class androidx.work.impl.** { *; }
-keep class androidx.work.impl.background.** { *; }
-keep class androidx.work.impl.diagnostics.** { *; }
-keep class * implements androidx.work.Configuration$Provider { *; }
-dontwarn androidx.work.impl.**

# Keep WorkManager InputMergers (instantiated via reflection)
-keep class * extends androidx.work.InputMerger {
    public <init>();
}
-keep class androidx.work.OverwritingInputMerger {
    public <init>();
}
-keep class androidx.work.ArrayCreatingInputMerger {
    public <init>();
}

# Keep WorkManager workers (instantiated via reflection)
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class com.hora.jnana.workers.** { *; }
-keepclassmembers class com.hora.jnana.workers.** {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# -------------------------------------------------------------------------
# AndroidX Startup Protection
# -------------------------------------------------------------------------
-keep class androidx.startup.** { *; }
-keep class * implements androidx.startup.Initializer { *; }
-keep class androidx.work.WorkManagerInitializer { *; }

# -------------------------------------------------------------------------
# DataStore & Glance App Widget Protection
# -------------------------------------------------------------------------
-keep class androidx.datastore.** { *; }
-keep class androidx.glance.** { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget {
    public <init>();
}
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    public <init>();
}
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}
-keep class com.hora.jnana.widgets.** { *; }
-keepclassmembers class com.hora.jnana.widgets.** { *; }

# -------------------------------------------------------------------------
# Security Crypto & Google Play Services Protection
# -------------------------------------------------------------------------
-keep class androidx.security.crypto.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Keep ViewModelFactory and ViewModels
-keep class com.hora.jnana.ui.screens.ViewModelFactory { *; }
-keep class com.hora.jnana.ui.**ViewModel { *; }

# Suppress warnings for optional third-party library dependencies
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-dontwarn com.squareup.moshi.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
