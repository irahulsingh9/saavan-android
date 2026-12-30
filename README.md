# Saavan Android

Free, open-source Android client for the self-hosted Saavan server. Written in Kotlin.

## Current scope

- Phone + OTP login, encrypted session storage and automatic token refresh.
- Music playback via Media3 ExoPlayer in a foreground service with play/pause/stop notification controls.
- 64 MiB on-device audio cache (`SimpleCache` + `CacheDataSource`) with Range support, 12s connect / 20s read timeouts, and ExoPlayer load retry/backoff. Signed audio URLs are short-lived and never logged.
- Tracks list, profile, library, settings, virtual assistant, privacy policy and account deletion screens.

- Enter a phone number and tap **Send OTP**. Calls `POST /auth/otp/request`.
- Enter the 6-digit OTP and tap **Verify OTP**. Calls `POST /auth/otp/verify` and gets an access token (15 minutes) and a refresh token.
- Tokens are saved encrypted with AES-256-GCM using a key in the Android Keystore (`SecureTokenStore.kt`). Tokens are never logged.
- **Logout** calls `POST /auth/logout`, which revokes the refresh token family on the server, then clears local tokens.
- `SessionManager.kt` keeps the 15-minute access token fresh: it refreshes the token 60 seconds before expiry and retries one time on a 401. Use `session.get(path)` / `session.post(path, body)` for all authenticated API calls (for example `session.post("/music/plays", body)`).
- `AuthApi.kt` sends a persisted `X-Device-Id`, uses 12s connect / 20s read timeouts, and retries idempotent GETs up to 4 times with exponential backoff (400ms, 800ms, 1200ms + jitter) on network errors, 429 and 5xx. Non-idempotent POSTs are never auto-retried.
- `SecureTokenStore.kt` uses a non-exportable AES-256-GCM Android Keystore key with a random IV per write and a version prefix (`v2`). To rotate keys, bump `KEY_VERSION` and `KEY_ALIAS` together; legacy ciphertext is discarded on next launch and the user signs in again.
- `PlaybackService.kt` is a foreground service (`foregroundServiceType="mediaPlayback"`) with notification play/pause/stop controls so audio survives backgrounding and slow networks.

The OTP appears in the server console during local development only when the server starts with `SAAVAN_SMS_SHOW_OTP=true`.

## Server URL (no domain needed)

Saavan is self-hosted. You do not need to buy a domain. On the login screen there is a **Server link** box. Paste your server link there and it is saved on the device.

**Shared default link for all users:** the app reads `app-config.json` from this repo (`serverUrl`) on first run. Put the public server link there (for example a Render `https://....onrender.com` link). All users then see the same link, and it can be changed later without a new APK. Users can still type their own server link. On the login screen, **About Saavan** shows the app description and GitHub links.

Free way to get an HTTPS link from a computer where the server runs:

1. Start the Spring server in `../saavan-server` on port 8081.
2. On the same computer run `scripts/run/start-free-tunnel.ps1` from `saavan-server` (uses Cloudflare quick tunnel: free, no account, no domain).
3. Copy the `https://....trycloudflare.com` link it prints into the app's Server link box.

Notes:
- A quick tunnel link changes each time you restart the script. Paste the new link in the app; the app clears the old login when the server link changes.
- Release builds allow `https://` links only. Debug builds also allow local `http://`.
- Build-time default is optional: set `saavan.debugApiBaseUrl` for debug (default `http://10.0.2.2:8081`, the host PC from the emulator) or `saavan.releaseApiBaseUrl` for release in `local.properties` (gitignored). The user can still change the link in the app.

## Security settings

- `res/xml/network_security_config.xml`: cleartext off, system trust anchors only. Debug override is in `src/debug/res/xml/`.
- `android:allowBackup="false"` and `android:fullBackupContent="false"` so tokens are not backed up.
- Only `SplashActivity` is exported; it is the launcher activity. No WebView is used.
- Release build: R8 minify and resource shrinking on (`proguard-rules.pro`), debug configs removed.
- Release signing: a local upload key is generated at `keystore/saavan-release.jks` with credentials in `keystore.properties` (both gitignored). **Back up both files offline now.** If you lose them, you cannot publish updates to the same app listing. Never commit the keystore or its passwords. Without `keystore.properties`, `assembleRelease` produces an unsigned APK.
- Rules: no hardcoded API keys, tokens, passwords or encryption keys in source, resources, Git history, or APK. Release signing is verified with `apksigner` before publishing; run `../saavan-server/scripts/verify-no-secrets.ps1 -ApkPath <path-to-apk>` to scan source, git history and APK bytes.
- Integrity checks and Play Integrity API are not added yet; backend authorization is the real control.

## Download and install (zero-cost distribution)

Primary distribution is the official website, **not GitHub**:

1. Visit `https://saavan-server.onrender.com`, scroll to **Get Saavan Music**, and tap the download button.
2. The APK is locked server-side until **31 Dec 2026, 11:59 PM IST**; `/api/download/status` provides the countdown and `/downloads/saavan-app.apk` returns `403` before unlock.
3. After unlock, install the signed APK (allow "Install unknown apps" for your browser if prompted), then sign in with your phone number and the server link (`https://saavan-server.onrender.com` is the shared default from `app-config.json`).

GitHub Releases (`.github/workflows/release.yml`, triggered by a `v*` tag) and F-Droid are zero-cost alternatives; the Play Store requires a $25 fee and rights/branding review.

### Publish a new website APK from this machine

1. Set JDK 17 and Android SDK Platform 35 (Android Gradle Plugin 8.7.3, Gradle 8.10.2).
2. Ensure the gitignored `keystore.properties` and `keystore/saavan-release.jks` are present (back them up offline).
3. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
4. Build and verify signing:

```
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
apksigner verify --print-certs app\build\outputs\apk\release\app-release.apk
```

5. Scan for secrets:

```
powershell -ExecutionPolicy Bypass -File ..\saavan-server\scripts\verify-no-secrets.ps1 -ApkPath app\build\outputs\apk\release\app-release.apk
```

6. Copy `app/build/outputs/apk/release/app-release.apk` to `../saavan-server/server-spring/src/main/resources/static/downloads/saavan-app.apk`, commit and push both repos. Render auto-deploys the server and the website APK stays behind the server-side gate.

For GitHub Actions releases, add repository secrets `SAAVAN_KEYSTORE_BASE64` (`base64 -w0 keystore/saavan-release.jks`), `SAAVAN_KEYSTORE_PASSWORD`, `SAAVAN_KEY_ALIAS` and `SAAVAN_KEY_PASSWORD`. Never commit these values.

## Build and run

1. Start the Spring server in `../saavan-server` on port 8081 (see `README.md` / `.env.example`).
2. Open `saavan-android` in Android Studio and run `app`, or use the Gradle commands above.
3. Requires JDK 17 and Android SDK Platform 35.

## Layout

- `app/src/main/java/com/saavan/app/MainActivity.kt` - login and logout screen logic.
- `app/src/main/java/com/saavan/app/TracksActivity.kt` - tracks list and playback UI.
- `app/src/main/java/com/saavan/app/PlaybackService.kt` - Media3 ExoPlayer foreground service, disk cache and notification controls.
- `app/src/main/java/com/saavan/app/ServerConfig.kt` - saves and validates the server link entered by the user.
- `app/src/main/java/com/saavan/app/AuthApi.kt` - HTTP client with timeouts, `X-Device-Id` and exponential backoff.
- `app/src/main/java/com/saavan/app/SessionManager.kt` - session owner with automatic access-token refresh and 401 retry.
- `app/src/main/java/com/saavan/app/SecureTokenStore.kt` - Keystore-encrypted token storage with key versioning.
- `app/src/main/AndroidManifest.xml` - app manifest (permissions and foreground service).

## Description

Saavan is a free, open-source Android music client for the self-hosted Saavan server. It is written in Kotlin. The app connects to your own server link and plays your music. No Play Store needed: install the signed APK from the official Saavan website after the 31 Dec 2026 unlock.

Permanent server link for all users: https://saavan-server.onrender.com

## Features

Live now:
- Phone + OTP login.
- Encrypted token storage (AES-256-GCM with Android Keystore).
- Automatic access-token refresh and 401 retry.
- Server link box: paste or change your server link; link change clears the old session.
- Shared default server link fetched from a public config file on first run.
- About Saavan dialog with description, features and GitHub links.
- Logout with server-side refresh-token family revocation.

Live now (continued):
- Background playback with notification controls and on-device audio cache.
- Library, playlists and settings screens.
- Website APK distribution with server-side unlock countdown.

## FAQ

Q: Do I need to buy a domain?
A: No. Use the free Render link or a Cloudflare quick tunnel.

Q: Where do I download the app?
A: From the official Saavan website (`https://saavan-server.onrender.com`). The APK is locked until 31 Dec 2026, 11:59 PM IST, with a live countdown. Allow "Install unknown apps" on your phone.

Q: How do I change the server link?
A: Open the Server link box on the login screen, enter the new link, and save. The app clears the old login when the link changes.

Q: Is my data sent to any third party?
A: No. The app talks only to your own server.

Q: Which licenses apply?
A: Multiple open-source licenses are included under licenses/. Primary license is MIT.

## Developer

Developer: Rahul Singh
GitHub: https://github.com/irahulsingh9

## Licenses

This repository includes the following open-source licenses under licenses/:
AGPL-3.0, Apache-2.0, BSD-2-Clause, BSD-3-Clause, BSL-1.0, CC0-1.0, EPL-2.0, GPL-2.0, GPL-3.0, LGPL-2.1, LGPL-3.0, MIT, MPL-2.0, Unlicense.

All licenses are primary: you may choose any one of them (see LICENSE and licenses/).
