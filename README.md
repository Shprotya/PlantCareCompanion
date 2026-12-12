# Plant Care Companion

An Android app, built in Kotlin with Jetpack Compose, for tracking houseplants. It records each plant's room, watering interval, light needs, care history and growth photos. Every day it shows which plants need water and sends a reminder, the phone's light sensor works as a light meter for a plant's spot, and shaking the phone on a plant's page logs watering.

## Links

- **Clickable prototype (Figma, view only):** [Plant Care App – Wireframes](https://www.figma.com/design/256I1ttGK6QFw9wwfIKoVC/Plant-Care-App-%E2%80%93-Wireframes?node-id=0-1)
  - Open the **Prototype** view and choose a flow: *Portrait*, *Landscape*, *Dark mode* or *Dark landscape prototype*.
- **Report:** *To do*
- **Video:** *To do*

## Screenshots

| Home | Plant detail (dark) | Light meter | Settings (dark) |
| --- | --- | --- | --- |
| ![Home](docs/screenshots/home_portrait_light.png) | ![Plant detail in dark mode](docs/screenshots/plant_detail_portrait_dark.png) | ![Light meter](docs/screenshots/light_meter_portrait_light.png) | ![Settings in dark mode](docs/screenshots/settings_portrait_dark.png) |

| Plants in landscape | Plant detail in landscape (dark) |
| --- | --- |
| ![Plant list as a two-column grid](docs/screenshots/plant_list_landscape_light.png) | ![Plant detail in two panes](docs/screenshots/plant_detail_landscape_dark.png) |

## Screens

| Screen | Purpose | Room operation |
| --- | --- | --- |
| Home (start destination) | Plants due today, quick "Watered" action | Read, Update (last watered) |
| Plant list | All plants, search and filter by room | Read |
| Plant detail | Info, care history, photo timeline, shake to water | Read, Create (care log, watering), Delete (plant, log, photo) |
| Add / Edit plant | Form with validation | Create, Update |
| Camera | CameraX preview, front/back switch, capture | Create (photo record) |
| Light meter | Live lux reading, compared with the plant's need | Update (saves measured light) |
| Settings | Theme (System / Light / Dark), reminder time, "Run check now", shake to water on or off | DataStore |

The navigation bar has three tabs: Home, Plants and Settings. In landscape it becomes a navigation rail. The Light meter and Camera open from Plant detail. Deleting a plant shows a Snackbar with Undo.

## Features mapped to requirements

| Requirement | Where in the app | Status |
| --- | --- | --- |
| Material 3 screens and navigation | `ui/theme/`, `navigation/`, `ui/PlantCareApp.kt` (bar in portrait, rail in landscape) | Done |
| Room persistence and CRUD | `data/local/` (Plant, CareLog, PlantPhoto, DAOs), `data/PlantRepository.kt` | Done |
| ViewModel and StateFlow | `viewmodel/` (one ViewModel per screen, built by `AppViewModelProvider`) | Done |
| CameraX (preview, capture, display) | `ui/screens/CameraScreen.kt`, `ui/components/CameraPreview.kt`, photo timeline on Plant detail (Coil) | Done |
| Sensors: light meter, shake to water | `sensors/` (`callbackFlow` wrappers), `ui/screens/LightMeterScreen.kt`, Plant detail | Done |
| WorkManager daily watering check | `work/` (`WateringReminderWorker`, `ReminderScheduler`), Settings | Done |
| Portrait, landscape, light and dark themes | `ui/components/Orientation.kt` (one `isLandscape()` check), landscape layouts on every screen, theme choice in Settings | Done |
| Tests | 28 automated tests: unit (`src/test`), Room, worker and Compose UI (`src/androidTest`) | Done |

## Tech stack

- Kotlin, Jetpack Compose, Material 3 (Compose BOM 2026.02.01)
- Navigation Compose 2.9.0
- Lifecycle ViewModel Compose
- Room 2.7.2 (compiler through KSP)
- DataStore Preferences 1.1.7 for settings
- CameraX 1.4.2
- WorkManager 2.10.2
- Coil 2.7.0 for photos
- Material icons extended
- Tests: JUnit 4, kotlinx-coroutines-test, Room in-memory databases, work-testing, Compose UI test

## Build and run

- Minimum SDK 26, target SDK 37
- Built with Android Studio 2026.2.3 (build 262.10968.63), AGP 9.5, Kotlin 2.2, Gradle 9.6
- Clone the repo, open the `PlantCareCompanion` folder in Android Studio, let Gradle sync, then run the `app` configuration on an emulator or phone with Android 8.0 (API 26) or newer. It was developed and tested on a Pixel 5 emulator with API 30.
- Permissions the app asks for: camera (when you first open Add photo) and notifications (once at start, Android 13+ only). The app still works if you say no.

## Faking sensors and the camera in the emulator

- **Camera:** in the AVD settings set the back camera to *VirtualScene* (a 3D room you can move around in) and the front camera to *Emulated*.
- **Light sensor:** Extended Controls (`...`) → Virtual sensors → *Light*, move the slider. Or from a terminal: `adb emu sensor set light 5200`.
- **Shake:** Extended Controls → Virtual sensors → move the device quickly. Or hold a high acceleration for about a second: `adb emu sensor set acceleration 30:0:9.8`, then set it back with `adb emu sensor set acceleration 0:9.8:0`.
- **Watering reminder:** Settings → *Run check now* runs the same worker straight away. The daily check runs at the time chosen in Settings (09:00 by default).

## Running the tests

**Unit tests** (no emulator needed): form validation, watering dates, light levels, shake detection, and the Add/Edit ViewModel with fake DAOs.

```
./gradlew :app:testDebugUnitTest
```

**Instrumented tests** (start the emulator first): Room DAOs on an in-memory database, the watering worker, and Compose UI tests.

```
./gradlew :app:connectedDebugAndroidTest
```

In Android Studio you can also right-click `app/src/test` or `app/src/androidTest` and choose *Run tests*.

The UI flow tests (`AppFlowTest`) run against the app's own database. They name their plants "UI test plant …" and delete them afterwards. Note that `connectedDebugAndroidTest` uninstalls the app when it finishes, which clears its data. To keep your data, install both APKs (`installDebug installDebugAndroidTest`) and run `adb shell am instrument -w com.example.plantcarecompanion.test/androidx.test.runner.AndroidJUnitRunner` instead.

## Known limitations

- On a device without a light sensor the light meter shows a message instead of readings, and without an accelerometer the shake setting is turned off.
- Photos are kept in the app's private storage, so they are lost if the app is uninstalled.
- Some light sensors (including the emulator's) only report when the light changes, so the light meter can wait a moment for its first reading.
- The notification permission prompt (Android 13+) was not tested on a real Android 13 device; the test emulator runs Android 11.
- Plant identification from a photo (an optional extra in the project plan) was not built.
