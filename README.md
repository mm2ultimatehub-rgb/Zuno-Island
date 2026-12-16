# Zuno Island

Standalone Android Dynamic Island-style overlay built with Kotlin and Jetpack Compose.

## Initial features
- Floating island overlay using Android application-overlay windows.
- Explicit overlay permission flow.
- Notification access onboarding and listener service.
- Expand/collapse interaction.
- Dark turquoise visual system.
- GitHub Actions Android CI workflow.

## Requirements
- Android Studio, JDK 17, Android SDK 35
- Gradle 8.11.1

## Build
Open the project in Android Studio and run the app configuration. Or generate the wrapper with Gradle 8.11.1 and run `gradle assembleDebug`.

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Permissions and privacy
Overlay and notification access are optional and are enabled by the user in Android Settings. The app does not request accessibility, contacts, SMS, microphone, or location access.

## Roadmap
Media-session controls, richer notification previews, call state, Bluetooth accessories, charging state, device testing, and signed release packaging are subsequent milestones. This starter must pass CI and physical-device testing before being called production-ready.
