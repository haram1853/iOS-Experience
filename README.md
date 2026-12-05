# iOS Experience

An Android launcher for Samsung Galaxy A55, inspired by the visual language of modern iPhone home screens. This is an independent app; it does not replace Android, modify One UI, or require root.

> **Design note:** “iOS 27” is treated as a visual direction, not an official Apple SDK or a claim to reproduce unreleased software. The project uses original assets and its own implementation.

## Current MVP
- Settable Android home launcher (HOME role / launcher intent).
- Installed-app discovery through Android's launcher activity list.
- Searchable app drawer.
- App launch from the home screen and drawer.
- Adaptive dark glass-inspired visual style.
- Date header, widget-style cards, and configurable favorite dock (initial defaults).
- Android system lock screen and security remain in control.

## Requirements
- Android Studio Ladybug or newer
- JDK 17
- Android SDK 35
- Android 8.0 (API 26) or newer

## Build
Open this repository in Android Studio and let Gradle sync, then run the `app` configuration.

Or build from a terminal with:
```bash
./gradlew assembleDebug
```

The debug APK is produced at:
`app/build/outputs/apk/debug/app-debug.apk`

## Install and activate
1. Install the debug APK.
2. Press the Home button.
3. Choose **iOS Experience** as the home app.
4. To return to One UI Home, change the default Home app in Android Settings.

## Important Android limitations
A normal third-party app cannot replace Samsung's system lock screen, fully replace the notification shade / Quick Settings, or imitate privileged system functions without platform privileges. This launcher provides its own home screen and app drawer; system security and system UI stay with Android/One UI.

## Repository scope
This project is independent. No other repositories or apps are modified.
