# FitDaily
1. Unzip, then in Android Studio choose Open and select the FitDaily folder.
2. Let Gradle sync (needs internet and SDK 34).
3. Run on a real phone and allow "Physical activity". Emulators usually have no step sensor.

Limits: steps update when the app is open. Steps walked earlier the same day are picked up on reopening,
but those between midnight and the first open are not counted.
