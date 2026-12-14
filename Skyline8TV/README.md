# Skyline 8 – OTT live streaming app (Android)

A native Android app (Kotlin, Jetpack Compose, Media3/ExoPlayer) for the fictional TV station **Skyline 8**.

**Features**
- Live HLS playback with LIVE badge, buffering spinner and retry on error
- Channel list: Skyline 8, News, Sports, Kids
- "Now playing / Up next" guide (a rotating 30-minute demo schedule)
- Landscape = immersive full-screen, screen stays on while watching
- Pauses when the app goes to the background

## Build the APK

### Option A – Android Studio
1. Open this folder in Android Studio (Koala or newer).
2. Let Gradle sync, then **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
3. Output: `app/build/outputs/apk/debug/app-debug.apk`

### Option B – Command line
Requires JDK 17 and the Android SDK (`ANDROID_HOME` set):

```
./gradlew assembleDebug
```

### Option C – GitHub Actions (no local setup)
Push this folder to a GitHub repo. The workflow in `.github/workflows/build-apk.yml`
builds the APK; download it from the run's **Artifacts** section.

## Use your own streams
Edit `app/src/main/java/com/example/skyline8/Channels.kt` and replace each `url` with your
live `.m3u8` (HLS) endpoint. The URLs included are public test streams, so they are
placeholders. Use HTTPS (cleartext HTTP is blocked by default on modern Android).

## Before publishing to Google Play
- Change `applicationId` in `app/build.gradle.kts`
- Create your own release keystore (the release build currently uses the debug key)
- Replace the placeholder streams and launcher icon
