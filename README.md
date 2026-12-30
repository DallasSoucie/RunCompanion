# RunCompanion

Android app for runners: race finish times and goal paces, pace/speed conversion,
and treadmill incline to match a flat-ground target
(`Incline % = 22.2 × (target speed ÷ treadmill speed − 1)`).

## Install
Build the APK (below), copy it to your phone, open it, and allow "install unknown apps" when asked.

## Build
Requires JDK 17+ and the Android SDK (platform 35).
```bash
./gradlew assembleRelease        # app/build/outputs/apk/release/app-release.apk
./gradlew testDebugUnitTest      # formula tests + screenshot walk-through (writes screenshots/)
```
