# Plant Care Companion

An Android app, built in Kotlin with Jetpack Compose, for tracking houseplants. It records each plant's room, watering interval, light needs, care history and growth photos. Every day it shows which plants need water, and the phone's light sensor works as a light meter for a plant's spot.

## Links

- **Clickable prototype (Figma, view only):** [Plant Care App – Wireframes](https://www.figma.com/design/256I1ttGK6QFw9wwfIKoVC/Plant-Care-App-%E2%80%93-Wireframes?node-id=0-1)
  - Open the **Prototype** view and choose a flow: *Portrait prototype* or *Landscape prototype*.
- **Report:** *To do*
- **Video:** *To do*

## Screens

| Screen | Purpose | Room operation |
| --- | --- | --- |
| Home (start destination) | Plants due today, quick "Watered" action | Read, Update (last watered) |
| Plant list | All plants, search and filter by room | Read, Delete (swipe or menu) |
| Plant detail | Info, care history, photo timeline | Read, Create (care log), Delete |
| Add / Edit plant | Form with validation | Create, Update |
| Camera | CameraX preview and capture | Create (photo record) |
| Light meter | Live lux reading, compared with the plant's need | Update (saves measured light) |
| Settings | Theme, reminder time, notifications on or off | DataStore |

The navigation bar has three tabs: Home, Plants and Settings. In landscape it becomes a navigation rail. The Light meter and Camera open from Plant detail.

## Features mapped to requirements

*To do: fill in as each phase is built.*

| Requirement | Where in the app | Status |
| --- | --- | --- |
| Material 3 screens and navigation | | Not started |
| Room persistence and CRUD | | Not started |
| ViewModel and StateFlow | | Not started |
| CameraX (preview, capture, display) | | Not started |
| Sensors: light meter, shake to water | | Not started |
| WorkManager daily watering check | | Not started |
| Portrait, landscape, light and dark themes | | Not started |
| Tests | | Not started |

## Tech stack

- Kotlin, Jetpack Compose, Material 3 (Compose BOM 2026.02.01)
- Navigation Compose 2.9.0
- Lifecycle ViewModel Compose
- Room 2.7.2 (compiler through KSP)
- CameraX 1.4.2
- WorkManager 2.10.2
- Coil 2.7.0 for photos
- Material icons extended

## Build and run

- Minimum SDK 26, target SDK 37
- Android Studio: *To do: add the version used*
- Clone the repo, open the `PlantCareCompanion` folder in Android Studio, let Gradle sync, then run the `app` configuration on an emulator (Pixel, API 34 or newer).

## Faking sensors and the camera in the emulator

*To do.* Plan: Extended Controls → Virtual sensors for the light sensor and the accelerometer, and Extended Controls → Camera → VirtualScene for the back camera.

## Running the tests

*To do.*

## Known limitations

*To do.*
