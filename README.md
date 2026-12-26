# EuroNav Android Installer (.apk) Project

Ready-to-build native Android Studio / Kotlin project with the **complete standalone EuroNav GPS interface pre-bundled** at `app/src/main/assets/www/index.html`:
- Zero external asset dependencies — full GPS map, multi-stop route planner, truck status, and drive simulator run offline directly from `file:///android_asset/www/index.html`
- Cleartext local Wi-Fi WebSocket permissions (`ws://192.168.x.x:25555/telemetry`) enabled via `network_security_config.xml`
- Native OkHttp WebSocket client (`TelemetrySocketClient.kt`) with keepalive & error reporting
- Full-screen immersive cab mode with `FLAG_KEEP_SCREEN_ON`

## Option A — Build APK Automatically on GitHub (Zero Local Tools)
1. Push this folder to GitHub (everything including `app/src/main/assets/www/index.html` is already in place).
2. Open the **Actions** tab → run **Build Android Installer (.apk)**.
3. Download `app-debug.apk` and install on your Android device.

## Option B — Build Locally in Android Studio
1. Open this folder in **Android Studio**.
2. Wait for Gradle Sync to finish.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Install `app/build/outputs/apk/debug/app-debug.apk` on your Android phone.
