# Music

Ultra-clean native Android music player built from scratch in **Kotlin + Jetpack Compose + Media3**, tuned for the **Nothing Phone (4a)** (Snapdragon 7s Gen 4, 120Hz AMOLED, Android 17 / SDK 37) and **GOBOULT Z60** earbuds.

## Phase 1 Foundation

- **Architecture**: Clean multi-package layout (`ui/`, `player/`, `data/`, `theme/`, `di/`), **Hilt** DI with KSP, **Coil 3** downsampled artwork loading via `ContentResolver.loadThumbnail`, and **R8 full-mode** keep rules (`android.enableR8.fullMode=true`).
- **Instant Cold Launch**: Pure `#000000` frame-0 window, zero splash icon animation/delay (`values-v31/themes.xml`), async `MediaController` binding after first frame, and automatic highest display refresh rate (120Hz) selection.
- **Core Playback Engine**: Media3 `ExoPlayer` + `MediaSessionService` for local device audio (`MediaStore.Audio.Media` + `ContentObserver` + runtime permission handling), tuned `DefaultLoadControl` (`bufferForPlaybackMs = 1000`, `bufferForPlaybackAfterRebufferMs = 2000`), 128 MB bounded `SimpleCache`, and instant auto-pause on Bluetooth / earbud disconnect via `AudioDeviceCallback` + `setHandleAudioBecomingNoisy(true)`.
- **Apple Music–Style AMOLED Shell**: Pure `#000000` theme, floating translucent bottom dock (**Home**, **Library**, **Search**), floating squircle pill **MiniPlayer** with swipe-to-skip and progress strip, active output device pill (e.g., `GOBOULT Z60`), and crisp `HapticFeedbackType` cues.
- **CI/CD**: `.github/workflows/build-apk.yml` (`workflow_dispatch`, `arm64-v8a` only, `compileSdk 37.2` / `targetSdk 37`) builds the R8-minified release APK (safely falling back to debug signing when keystore secrets are unset) and publishes it to GitHub Releases.

## Local Build

```bash
./gradlew :app:assembleRelease
```

Optional signing environment variables: `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
