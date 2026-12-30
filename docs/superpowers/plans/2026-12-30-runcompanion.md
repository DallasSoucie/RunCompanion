# RunCompanion Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Sideloadable Android APK with Race, Convert and Treadmill calculators.
**Architecture:** Pure-Kotlin calculation layer (`calc/`) fully unit-tested; Jetpack Compose UI (`ui/`) with one ViewModel-free state holder per screen, persisted via SharedPreferences.
**Tech Stack:** Kotlin 2.x, AGP 8.x, Compose BOM, Material3, JUnit4. minSdk 26, targetSdk 35.
**Spec:** `docs/superpowers/specs/2026-12-30-runcompanion-design.md`

## Global Constraints
- Package `com.runcompanion`; app name "RunCompanion".
- Distances: 5K=5.0, 10K=10.0, Half=21.0975, Marathon=42.195 km; 1 mi = 1.609344 km.
- Incline = 22.2 × (target speed ÷ treadmill speed − 1); clamp < 0 to 0; warn > 15.
- Rounding: seconds half-up; incline 1 dp.
- Colors: bg #262A30, card #343A42, field #22262B, accent #5FB0A5.

## Review Focus
1. Empty / partial input ("5:", "", "abc") → no crash, results show "—". Test: `parsePace` returns null.
2. Seconds ≥ 60 ("5:75") → rejected (null). Test in Task 1.
3. Zero speed/pace → no divide-by-zero; outputs "—". Test: `incline(12.0, 0.0)` = null.
4. Rounding carry (59.6 s → next minute, "8:03" not "8:02:60"). Test: `formatPace(479.6)` = "8:00".
5. Unit switch mid-entry keeps the same physical pace (5:00/km → 8:03/mi). Test in Task 1 conversions.

---

### Task 1: Calculation core
**Files:** Create `app/src/main/java/com/runcompanion/calc/RunMath.kt`; Test `app/src/test/java/com/runcompanion/calc/RunMathTest.kt`
**Produces:** `enum class Unit { KM, MI }`; `object RunMath { parsePace(String): Double?` (sec/unit, "m:ss" or "m"); `parseDuration(String): Double?` ("h:mm:ss"/"m:ss"); `formatPace(sec: Double): String`; `formatDuration(sec: Double): String` (h:mm:ss when ≥1 h else m:ss); `paceToSpeed(secPerUnit): Double` (units/h); `speedToPace(unitsPerH): Double`; `convertPace(sec, from: Unit, to: Unit)`; `convertSpeed(v, from, to)`; `finishTime(secPerKm, km)`; `requiredPace(sec, km)` (sec/km); `incline(targetSpeed, treadmillSpeed): Double?` `}`
- [ ] Tests: finishTime(300, 21.0975) formats "1:45:29"; marathon "3:30:59"; convertPace(300,KM,MI) formats "8:03"; paceToSpeed(300)=12.0; 12 km/h→7.46 mph (2dp); incline(12.0,11.0) rounds 2.0; incline(11.0,12.0)=0.0; Review Focus 1–4.
- [ ] Run `./gradlew testDebugUnitTest` → FAIL, implement, → PASS.

### Task 2: Project scaffold + theme + nav shell
**Files:** `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml`, `MainActivity.kt`, `ui/Theme.kt`, `ui/Components.kt` (Card, NumberField, Segmented, UnitToggle), `ui/Prefs.kt`.
- [ ] Header "RunCompanion" + km/mi toggle; bottom nav Race/Convert/Treadmill with icons. `./gradlew assembleDebug` succeeds.

### Task 3: Race screen — `ui/RaceScreen.kt` (per spec). Task 4: Convert screen — `ui/ConvertScreen.kt`. Task 5: Treadmill screen — `ui/TreadmillScreen.kt`.
- [ ] Each built on RunMath only; verify by `assembleDebug` + UI check in emulator/screenshot if available.

### Task 6: Release APK
- [ ] Build debug-signed APK, copy to `/home/user/RunCompanion/RunCompanion.apk`.
