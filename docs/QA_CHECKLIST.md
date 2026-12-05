# QA checklist

## Automated checks
- [ ] Android Gradle build completes.
- [ ] Debug APK artifact is uploaded by GitHub Actions.
- [ ] No Kotlin compilation errors.
- [ ] Manifest and resource processing complete.

## Samsung Galaxy A55 validation
- [ ] Install the debug APK on the device.
- [ ] Open it once from the app drawer.
- [ ] Set iOS Experience as the default Home app.
- [ ] Confirm Home returns to the launcher.
- [ ] Launch several installed apps from the home grid.
- [ ] Open the app library and search for an app.
- [ ] Confirm Android Back closes the app library.
- [ ] Change the dark palette and restart the launcher.
- [ ] Change the wallpaper palette and restart the launcher.
- [ ] Toggle compact icons and confirm the grid changes.
- [ ] Install or remove an app, return to the launcher, and confirm the app list refreshes.
- [ ] Confirm Samsung One UI Home can be selected again in Android Settings.

## Not yet device-verified

No physical Galaxy A55 test has been claimed. Visual spacing, gesture conflicts, icon rendering, battery impact, and Android 17 / One UI compatibility still require real-device validation.
