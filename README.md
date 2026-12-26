# Saavan Android

Android client skeleton for Saavan. Written in Kotlin.

## Current scope

One screen: phone OTP login.

- Enter a phone number and tap **Send OTP**.
- The app calls `POST /auth/otp/request` on the server.
- Enter the 6-digit OTP and tap **Verify OTP**.
- The app calls `POST /auth/otp/verify` and shows the returned session token.

The OTP is printed on the server console (console SMS sender), so look at the server log to read it during local testing.

## Server URL

The base URL is `API_BASE_URL` in `app/build.gradle.kts`:

- Emulator: `http://10.0.2.2:8081` (this is the host PC from the emulator). Default.
- Real phone on the same Wi-Fi: change it to `http://<PC-IP>:8081`.

Cleartext HTTP is allowed in the manifest for local development. Remove `usesCleartextTraffic="true"` before any real release.

## Dependencies

Only the Android framework and Kotlin stdlib. No third-party libraries. HTTP calls use `HttpURLConnection` and `org.json`.

## Build and run

1. Start the Spring server in `../saavan-server` on port 8081.
2. Open `saavan-android` in Android Studio.
3. Run the `app` configuration on an emulator or device. The Gradle wrapper is included (`./gradlew assembleDebug` on macOS/Linux, `gradlew.bat assembleDebug` on Windows).

Requires JDK 17, Android SDK Platform 35, and Android Gradle Plugin 8.7.3 (Gradle 8.10.2 is compatible).

## Layout

- `app/src/main/java/com/saavan/app/MainActivity.kt` - login screen logic.
- `app/src/main/java/com/saavan/app/AuthApi.kt` - calls to server OTP endpoints.
- `app/src/main/res/layout/activity_login.xml` - login screen layout.
- `app/src/main/AndroidManifest.xml` - app manifest.
