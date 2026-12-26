# Saavan Android

Android client skeleton for Saavan. Written in Kotlin.

## Current scope

One screen: phone OTP login with secure session storage.

- Enter a phone number and tap **Send OTP**. Calls `POST /auth/otp/request`.
- Enter the 6-digit OTP and tap **Verify OTP**. Calls `POST /auth/otp/verify` and gets an access token (15 minutes) and a refresh token.
- Tokens are saved encrypted with AES-256-GCM using a key in the Android Keystore (`SecureTokenStore.kt`). Tokens are never logged.
- **Logout** calls `POST /auth/logout`, which revokes the refresh token family on the server, then clears local tokens.

The OTP appears in the server console during local development only when the server starts with `SAAVAN_SMS_SHOW_OTP=true`.

## Server URL

`API_BASE_URL` is set in `app/build.gradle.kts`:

- Debug: `http://10.0.2.2:8081` (the host PC from the emulator). Debug builds allow cleartext HTTP only for `10.0.2.2` and `localhost`.
- Release: `https://music.example.com` placeholder. Change it to your real HTTPS domain. Release builds allow HTTPS only.

## Security settings

- `res/xml/network_security_config.xml`: cleartext off, system trust anchors only. Debug override is in `src/debug/res/xml/`.
- `android:allowBackup="false"` and `android:fullBackupContent="false"` so tokens are not backed up.
- Only `MainActivity` is exported; it is the launcher activity. No WebView is used.
- Release build: R8 minify and resource shrinking on (`proguard-rules.pro`), debug configs removed.
- Release signing: create `keystore.properties` in the repo root (gitignored) with `storeFile`, `storePassword`, `keyAlias`, `keyPassword`. Without it, `assembleRelease` produces an unsigned APK. Never commit the keystore or its passwords.
- Integrity checks and Play Integrity API are not added yet; backend authorization is the real control.

## Build and run

1. Start the Spring server in `../saavan-server` on port 8081 (see its `SECURITY.md`).
2. Open `saavan-android` in Android Studio and run the `app` configuration, or run:
   - `gradlew.bat assembleDebug`
   - `gradlew.bat assembleRelease`
3. Requires JDK 17 and Android SDK Platform 35 (Android Gradle Plugin 8.7.3, Gradle 8.10.2).

## Layout

- `app/src/main/java/com/saavan/app/MainActivity.kt` - login and logout screen logic.
- `app/src/main/java/com/saavan/app/AuthApi.kt` - calls to server OTP, refresh and logout endpoints.
- `app/src/main/java/com/saavan/app/SecureTokenStore.kt` - Keystore-encrypted token storage.
- `app/src/main/res/layout/activity_login.xml` - login screen layout.
- `app/src/main/AndroidManifest.xml` - app manifest.
