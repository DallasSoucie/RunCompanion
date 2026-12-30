# RunCompanion – design (approved 2026-12-30)

## Intent
Personal Android app for runners: convert paces/speeds, predict race times or required paces,
and find the treadmill incline that matches a flat-ground target. Delivered as an installable APK.

## Screens (bottom nav: Race / Convert / Treadmill; km|mi toggle in header, shared)
- **Race**: segmented Pace→Time / Time→Pace.
  - Pace→Time: enter pace (m:ss per unit) → 5K, 10K, Half (21.0975 km), Marathon (42.195 km), editable custom distance.
  - Time→Pace: pick distance (same set + custom), enter time (h:mm:ss) → required pace in both units.
- **Convert**: four editable cards mph, km/h, min/km, min/mi; editing one updates the rest. Common-pace chips (unit-dependent: 4:30/5:00/6:00 per km, 7:00/8:00/9:00 per mi).
- **Treadmill**: target flat speed+pace (linked), treadmill speed+pace (linked). Big teal panel: incline %, with formula shown
  `22.2 × (target ÷ treadmill − 1)`. Treadmill ≥ target → 0% + "Run it flat" note. > 15% → warning.

## Rules
- Times rounded to nearest second (half-up). Paces as m:ss. Speeds 2 dp on Convert, 1 dp on Treadmill. Incline 1 dp.
- Unit choice + last entries persisted (SharedPreferences). Offline, no ads/accounts.
- Look: dark (#262A30 bg, #343A42 cards), teal accent (#5FB0A5), per mockups.

## Approaches
1. **Kotlin + Jetpack Compose (chosen)** – current Android standard, matches mockups easily.
2. Kotlin + XML Views – older, more boilerplate.
3. Cross-platform (Flutter/React Native) – extra toolchain, no benefit for an Android-only personal app.

## How
Single-module Gradle project, pure-Kotlin `calc` package with JUnit tests for all formulas; Compose UI on top.
Debug-signed APK (sideload) – builder's call.
