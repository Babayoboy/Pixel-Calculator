# Pixel Calculator (Kotlin / Android)

An Android Studio project using Kotlin and Android's native views. It has a sage and dark pixel-inspired calculator with basic arithmetic, a two-entry history, memory keys, percentage, sign toggle, and a theme switch.

## Open and build

Open this folder in Android Studio, allow Gradle sync to finish, then use **Build → Build APK(s)**. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

The project targets Android 8.0 (API 26) and newer. It uses Android SDK 36 and does not require the Rust toolchain or Android NDK.

You can also build from a terminal in this folder with:

```sh
./gradlew assembleDebug
```
