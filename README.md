# iOS Experience

An Android launcher for Samsung Galaxy A55, inspired by the visual language of modern iPhone home screens. This is an independent Android app: it does not replace Android or One UI, does not require root, and does not install a custom ROM.

> **Naming:** “iOS 27” is the requested visual direction. This project is not an official Apple product and does not claim access to unreleased Apple software. All project UI and icon artwork are independently implemented.

## Implemented in the current MVP

- Android HOME launcher entry, selectable as the default Home app.
- Installed-app discovery using Android's launcher activity API.
- Launch apps from the home grid, dock, and app library.
- Searchable app library.
- Date and greeting header.
- Widget-style cards.
- Glass-inspired dock and translucent cards.
- Original adaptive launcher icon.
- Settings screen with persistent dark palette and compact icon options.
- Safe display insets for modern Android screens.
- GitHub Actions workflow for debug APK builds.

## Project structure

```
app/
  src/main/
    AndroidManifest.xml
    java/com/haramm/ios_experience/MainActivity.kt
    res/
      drawable/
      mipmap-anydpi-v26/
      values/
.github/workflows/android.yml
```

## Requirements

- Android Studio with Android Gradle Plugin 8.9.1 support
- JDK 17
- Android SDK 35
- Android 8.0 (API 26) or newer

## Build

Open the repository in Android Studio and allow Gradle sync. Then run the `app` configuration.

From a terminal with Gradle 8.11.1 installed:

```bash
gradle assembleDebug
```

APK output:

`app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions is configured to build the debug APK on pushes and pull requests to `main`. The APK is uploaded as a workflow artifact when the build succeeds.

## Install and activate

1. Build and install the debug APK.
2. Press the Android Home button.
3. Choose **iOS Experience** as the Home app.
4. To return to Samsung One UI Home, change the default Home app in Android Settings.

## Android platform boundaries

A normal third-party app cannot replace Samsung's secure system lock screen, fully replace the notification shade / Quick Settings, or silently control other apps. This launcher provides its own home screen and app library; Android and One UI continue to own system security, notifications, permissions, and privileged UI.

## Roadmap

- [ ] Customizable widget placement and sizes
- [ ] User-selected wallpaper and color palettes
- [ ] Favorite-app editing and dock customization
- [ ] More launcher animations and gesture navigation
- [ ] App folders and category groups
- [ ] Accessibility and large-text refinements
- [ ] Device testing and verified release APK

## Repository scope

This repository is independent. No other repositories or apps are modified.
