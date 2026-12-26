# --- General R8 Full Mode Metadata ---
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions,SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# --- Hilt & Dagger ---
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keep @dagger.hilt.android.HiltAndroidApp class * extends android.app.Application { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }
-keep @dagger.hilt.internal.GeneratedEntryPoint interface * { *; }
-keep @dagger.hilt.InstallIn interface * { *; }
-keep @dagger.Module class * { *; }
-keepclasseswithmembers class * {
    @dagger.hilt.android.lifecycle.HiltViewModel <init>(...);
}
-keepclasseswithmembers class * {
    @javax.inject.Inject <init>(...);
}
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-dontwarn dagger.hilt.internal.**
-dontwarn javax.annotation.**

# --- AndroidX Media3 (ExoPlayer + MediaSession + SimpleCache) ---
-keep class androidx.media3.session.MediaSessionService { *; }
-keep class * extends androidx.media3.session.MediaSessionService { *; }
-keep class androidx.media3.exoplayer.ExoPlayer { *; }
-keep class androidx.media3.exoplayer.DefaultLoadControl { *; }
-keep class androidx.media3.datasource.cache.** { *; }
-keep class androidx.media3.database.** { *; }
-keepclassmembers class androidx.media3.** {
    public <init>(...);
}
-dontwarn androidx.media3.decoder.**
-dontwarn androidx.media3.exoplayer.dash.**
-dontwarn androidx.media3.exoplayer.hls.**
-dontwarn androidx.media3.exoplayer.rtsp.**
-dontwarn androidx.media3.exoplayer.smoothstreaming.**
-dontwarn org.checkerframework.**
-dontwarn com.google.errorprone.annotations.**

# --- Guava ListenableFuture (used by MediaController.Builder) ---
-keep class com.google.common.util.concurrent.ListenableFuture { *; }
-dontwarn com.google.common.util.concurrent.**
-dontwarn com.google.j2objc.annotations.**

# --- Coil 3 ---
-keep class coil3.** { *; }
-keep class * implements coil3.fetch.Fetcher$Factory { *; }
-dontwarn coil3.network.**

# --- Kotlin Coroutines ---
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.debug.**

# --- Compose ---
-keep class com.siddhu.music.data.model.** { *; }
-keep class com.siddhu.music.player.PlaybackUiState { *; }
