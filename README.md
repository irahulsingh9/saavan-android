# Saavan Android

Android client skeleton for Saavan. Written in Kotlin.

## Current scope

One screen: phone OTP login with secure session storage and automatic token refresh.

- Enter a phone number and tap **Send OTP**. Calls `POST /auth/otp/request`.
- Enter the 6-digit OTP and tap **Verify OTP**. Calls `POST /auth/otp/verify` and gets an access token (15 minutes) and a refresh token.
- Tokens are saved encrypted with AES-256-GCM using a key in the Android Keystore (`SecureTokenStore.kt`). Tokens are never logged.
- **Logout** calls `POST /auth/logout`, which revokes the refresh token family on the server, then clears local tokens.
- `SessionManager.kt` keeps the 15-minute access token fresh: it refreshes the token 60 seconds before expiry and retries one time on a 401. Use `session.get(path)` / `session.post(path, body)` for all authenticated API calls (for example `session.post("/music/plays", body)`).

The OTP appears in the server console during local development only when the server starts with `SAAVAN_SMS_SHOW_OTP=true`.

## Server URL

`API_BASE_URL` comes from `app/build.gradle.kts`. Set values per machine in `local.properties` (repo root, gitignored):

- Debug: default `http://10.0.2.2:8081` (the host PC from the emulator). Override with `saavan.debugApiBaseUrl=...`. Debug builds allow cleartext HTTP only for `10.0.2.2` and `localhost`.
- Release: set `saavan.releaseApiBaseUrl=https://your-real-domain` in `local.properties` (or env `SAAVAN_RELEASE_API_BASE_URL`). Without it the placeholder `https://music.example.com` is used. Release builds allow HTTPS only.

## Security settings

- `res/xml/network_security_config.xml`: cleartext off, system trust anchors only. Debug override is in `src/debug/res/xml/`.
- `android:allowBackup="false"` and `android:fullBackupContent="false"` so tokens are not backed up.
- Only `MainActivity` is exported; it is the launcher activity. No WebView is used.
- Release build: R8 minify and resource shrinking on (`proguard-rules.pro`), debug configs removed.
- Release signing: a local upload key is generated at `keystore/saavan-release.jks` with credentials in `keystore.properties` (both gitignored). **Back up both files offline now.** If you lose them, you cannot publish updates to the same app listing. Never commit the keystore or its passwords. Without `keystore.properties`, `assembleRelease` produces an unsigned APK.
- Integrity checks and Play Integrity API are not added yet; backend authorization is the real control.

## Download and install (GitHub Releases)

Users download the app from the repository's **Releases** page (no Play Store needed):

1. Open the latest release and download `saavan-<version>.apk`.
2. On the phone, allow "Install unknown apps" for the browser or file manager.
3. Open the APK and install it. The APK is signed, so updates from a newer release install over the old app.

To publish a release from this machine:

```
git tag v0.1.0
git push origin v0.1.0
```

The GitHub Actions workflow (`.github/workflows/release.yml`) builds the signed release APK, verifies the signature and creates the GitHub Release with the APK attached.

Before the first automated release, add the repository settings (GitHub -> Settings -> Secrets and variables -> Actions):

- Variable `SAAVAN_RELEASE_API_BASE_URL`: your HTTPS API URL (for example `https://music.yourdomain.com`).
- Secret `SAAVAN_KEYSTORE_BASE64`: base64 text of `keystore/saavan-release.jks`. Create it in Git Bash with `base64 -w0 keystore/saavan-release.jks`.
- Secret `SAAVAN_KEYSTORE_PASSWORD`: value of `storePassword` in `keystore.properties`.
- Secret `SAAVAN_KEY_ALIAS`: `saavan`.
- Secret `SAAVAN_KEY_PASSWORD`: value of `keyPassword` in `keystore.properties`.

Never put these values in a file in this repo.

## Build and run

1. Start the Spring server in `../saavan-server` on port 8081 (see its `SECURITY.md`).
2. Open `saavan-android` in Android Studio and run the `app` configuration, or run:
   - `gradlew.bat assembleDebug`
   - `gradlew.bat assembleRelease`
3. Requires JDK 17 and Android SDK Platform 35 (Android Gradle Plugin 8.7.3, Gradle 8.10.2).

## Layout

- `app/src/main/java/com/saavan/app/MainActivity.kt` - login and logout screen logic.
- `app/src/main/java/com/saavan/app/AuthApi.kt` - calls to server endpoints (OTP, refresh, logout, authenticated GET/POST).
- `app/src/main/java/com/saavan/app/SessionManager.kt` - session owner with automatic access-token refresh and 401 retry.
- `app/src/main/java/com/saavan/app/SecureTokenStore.kt` - Keystore-encrypted token storage.
- `app/src/main/res/layout/activity_login.xml` - login screen layout.
- `app/src/main/AndroidManifest.xml` - app manifest.
