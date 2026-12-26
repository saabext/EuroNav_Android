# EuroNav Android Installer (.apk) Project

Native Android Studio / Kotlin project configured specifically for *Euro Truck Simulator 2* LAN telemetry:
- Cleartext local Wi-Fi WebSocket permissions (`ws://192.168.x.x:25555/telemetry`) enabled via `network_security_config.xml`
- Native OkHttp WebSocket client (`TelemetrySocketClient.kt`) with automatic ping/keepalive
- Full-screen immersive cab mode with `FLAG_KEEP_SCREEN_ON`

## Option A — Build APK Automatically on GitHub (No Android Studio Needed)
1. Copy the built web dashboard `dist/` folder into `app/src/main/assets/www/` (or set `companionUrl` in `MainActivity.kt` to your hosted EuroNav URL).
2. Push this folder to GitHub and open the **Actions** tab → run **Build Android Installer (.apk)**.
3. Download `app-debug.apk` (installable directly on Android after enabling *Install unknown apps*).

## Option B — Build Locally in Android Studio
1. Open this folder in **Android Studio Hedgehog / Ladybug+**.
2. Wait for Gradle Sync to finish.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Transfer `app/build/outputs/apk/debug/app-debug.apk` to your Android phone and tap to install.
