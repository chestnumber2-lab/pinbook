# Pinbook

A location record book. Tap **Pin this spot** to save your GPS location with the time, accuracy and place name, plus an optional note, tags and photo. Search later by text, date, distance or "has photo". Everything stays on your phone; export JSON (with photos), CSV or GPX for backup.

- **Web app (PWA):** https://chestnumber2-lab.github.io/pinbook/ — open in Chrome on Android and choose *Add to Home screen*.
- **Android APK:** [Releases → latest → Pinbook.apk](https://github.com/chestnumber2-lab/pinbook/releases/latest)

## Layout

| Path | What it is |
|---|---|
| `web/` | The app itself (plain HTML/JS, Leaflet + OpenStreetMap, IndexedDB) |
| `.github/workflows/pages.yml` | Publishes `web/` to GitHub Pages on every push |
| `.github/workflows/android.yml` | Wraps `web/` with Capacitor and builds `Pinbook.apk` on every push |
| `assets/` | Source images for the Android icon and splash screen |
| `android-config/debug.keystore` | Fixed signing key so each new APK installs over the previous one |

## Notes

- The APK is a debug-signed build for sideloading. For the Play Store, create a private release key and keep it in GitHub Secrets instead.
- Map tiles and place names come from OpenStreetMap's free servers, fine for personal use. Switch to a paid provider (e.g. MapTiler) before wide release.
