# Moreshows TV Android

A simple Android WebView app for https://moreshows.org/.

## Build without Android Studio
1. Upload the contents of this folder to the root of your GitHub repository (keep the `app/` and `.github/` folders).
2. Open **Actions** → **Build Moreshows TV APK** → **Run workflow**.
3. When the run succeeds, download **MoreshowsTV-debug-apk** under Artifacts.
4. Extract the artifact ZIP to get `app-debug.apk`.

The APK is a debug build. The app displays the official website inside Android WebView; it does not provide an independent content API or bypass site authentication/subscriptions.
