# One OS

An independent Android launcher for Samsung Galaxy A55, designed around an original One OS visual identity. It is a normal Android application: no root, no custom ROM, and no replacement of Samsung's protected system interfaces.

## Current features

- Selectable Android HOME launcher
- Installed-app discovery and launching
- Home screen, dock, and searchable app library
- Date header and widget-style cards
- Persistent dark palette, compact icon mode, and wallpaper palettes
- Original One OS adaptive launcher icon
- GitHub Actions debug APK workflow

## Build

Open the project in Android Studio with JDK 17 and Android SDK 35. Run the app configuration, or use Gradle 8.11.1:

```bash
gradle assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Install

1. Install the debug APK.
2. Press Home and select **One OS** as the default Home app.
3. To restore Samsung One UI Home, change the default Home app in Android Settings.

## Platform limitations

One OS is a launcher, not a second firmware. Without privileged system access it cannot replace Samsung's secure lock screen, notification shade, or system Quick Settings. Android and One UI continue to manage those features, permissions, and security.

## Project scope

This repository is independent. No other repositories or apps are modified.
