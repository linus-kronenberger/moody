# Moody

Kotlin Multiplatform (**Compose Multiplatform**) Habit Tracker targeting **Android** and **iOS** — completely local-first, without an extra backend.

## Features

- **Routinen anlegen**: Neue Routinen mit Titel, Symbol und Glas-Akzentfarbe hinzufügen (inkl. Live-Vorschau).
- **Wochen-Tracking (Montag – Sonntag)**: Zeigt für jede Routine die aktuelle Woche (`Mo` bis `So`) und wie oft sie angeklickt/erledigt wurde (`X× diese Woche`), sowohl per Tages-Bubble als auch per `+1`-Schnellaktion.
- **Wochenübersicht**: Balkendiagramm der täglichen Check-ins (`Mo – So`) sowie Routinen-Übersicht mit Löschfunktion.
- **Liquid Glass Design**: Plattformoptimiertes UI mit **Liquid Glass** (transluzente Glasflächen, spekulare Kanten-Highlights, Ambient-Mesh-Hintergrund und schwebende Tab-Kapsel) auf iOS sowie Material-3-Expressive-Adaption mit Glas-Akzenten auf Android.
- **Lokale Persistenz**: Speichert Routinen und Check-ins lokal (`filesDir` JSON auf Android, `NSUserDefaults` auf iOS).

## Screenshots

| View | iOS (Liquid Glass) | Android (Material 3 + Glass) |
| :--- | :---: | :---: |
| **Routinen (Mo – So)** | ![iOS Routinen](./docs/screenshots/ios_routines.png) | ![Android Routinen](./docs/screenshots/android_routines.png) |
| **Neue Routine** | ![iOS Neue Routine](./docs/screenshots/ios_add_routine.png) | ![Android Neue Routine](./docs/screenshots/android_add_routine.png) |
| **Wochenübersicht (Mo – So)** | ![iOS Wochenübersicht](./docs/screenshots/ios_weekly_stats.png) | ![Android Wochenübersicht](./docs/screenshots/android_weekly_stats.png) |

## Project Structure

* [/androidApp](./androidApp) – Android application entry point (`MainActivity`).
* [/iosApp](./iosApp) – iOS Xcode project (`iOSApp.swift` / `ContentView.swift`), hosting the shared Compose UI via `MainViewController`.
* [/shared](./shared/src) – Shared Kotlin & Compose Multiplatform code for Android and iOS:
  - [commonMain](./shared/src/commonMain/kotlin) – Habit domain logic, Monday–Sunday calendar, Liquid Glass UI system, and screens.
  - [androidMain](./shared/src/androidMain/kotlin) – Android platform style, calendar, and local JSON file persistence.
  - [iosMain](./shared/src/iosMain/kotlin) – iOS platform style, `NSCalendar`, and `NSUserDefaults` persistence.
* [/testing_notebooks](./testing_notebooks) – Research notebooks, gold-standard datasets, and plots.

## Running the apps

- **Android app**: `./gradlew :androidApp:assembleDebug` (or run directly from Android Studio / IntelliJ IDEA)
- **iOS app**: open [/iosApp/iosApp.xcodeproj](./iosApp/iosApp.xcodeproj) in Xcode and run on a Simulator or device.

## Running tests & regenerating screenshots

- **Android unit tests & screenshot rendering**: `./gradlew :shared:testAndroidHostTest`
- **iOS simulator tests** (requires macOS + Xcode): `./gradlew :shared:iosSimulatorArm64Test`