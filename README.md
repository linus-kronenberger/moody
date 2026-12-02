This is a Kotlin Multiplatform (Compose Multiplatform) project targeting **Android** and **iOS**.

### Project Structure

* [/androidApp](./androidApp) contains the Android application entry point (`MainActivity`).
* [/iosApp](./iosApp) contains the iOS Xcode project entry point (`iOSApp.swift` / `ContentView.swift`), hosting the shared Compose UI via `MainViewController`.
* [/shared](./shared/src) contains the shared Kotlin & Compose Multiplatform code for Android and iOS:
  - [commonMain](./shared/src/commonMain/kotlin) – shared UI, domain logic, and resources.
  - [androidMain](./shared/src/androidMain/kotlin) – Android-specific implementations.
  - [iosMain](./shared/src/iosMain/kotlin) – iOS-specific implementations.
* [/testing_notebooks](./testing_notebooks) contains research notebooks, gold-standard datasets, and plots.

### Running the apps

- **Android app**: `./gradlew :androidApp:assembleDebug` (or run directly from Android Studio / IntelliJ IDEA)
- **iOS app**: open [/iosApp/iosApp.xcodeproj](./iosApp/iosApp.xcodeproj) in Xcode and run on a Simulator or device (or use the KMP plugin in Android Studio / IntelliJ IDEA).

### Running tests

- **Android unit tests**: `./gradlew :shared:testAndroidHostTest`
- **iOS simulator tests** (requires macOS + Xcode): `./gradlew :shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html) and [Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/).