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

- Secret `SAAVAN_KEYSTORE_BASE64`: base64 text of `keystore/saavan-release.jks`. Create it in Git Bash with `base64 -w0 keystore/saavan-release.jks`.
- Secret `SAAVAN_KEYSTORE_PASSWORD`: value of `storePassword` in `keystore.properties`.
- Secret `SAAVAN_KEY_ALIAS`: `saavan`.
- Secret `SAAVAN_KEY_PASSWORD`: value of `keyPassword` in `keystore.properties`.

No API URL variable is needed: the user enters the server link in the app.

Never put these values in a file in this repo.

## Build and run

1. Start the Spring server in `../saavan-server` on port 8081 (see its `SECURITY.md`).
2. Open `saavan-android` in Android Studio and run the `app` configuration, or run:
   - `gradlew.bat assembleDebug`
   - `gradlew.bat assembleRelease`
3. Requires JDK 17 and Android SDK Platform 35 (Android Gradle Plugin 8.7.3, Gradle 8.10.2).

## Layout

- `app/src/main/java/com/saavan/app/MainActivity.kt` - login and logout screen logic.
- `app/src/main/java/com/saavan/app/ServerConfig.kt` - saves and validates the server link entered by the user.
- `app/src/main/java/com/saavan/app/AuthApi.kt` - calls to server endpoints (OTP, refresh, logout, authenticated GET/POST).
- `app/src/main/java/com/saavan/app/SessionManager.kt` - session owner with automatic access-token refresh and 401 retry.
- `app/src/main/java/com/saavan/app/SecureTokenStore.kt` - Keystore-encrypted token storage.
- `app/src/main/res/layout/activity_login.xml` - login screen layout.
- `app/src/main/AndroidManifest.xml` - app manifest.

## Description

Saavan is a free, open-source Android music client for the self-hosted Saavan server. It is written in Kotlin. The app connects to your own server link and plays your music. No Play Store needed: install the signed APK from GitHub Releases.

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

Coming soon:
- Full music player (play/pause/seek/queue).
- Library, playlists and search.
- Offline download.
- Release on GitHub Releases.

## FAQ

Q: Do I need to buy a domain?
A: No. Use the free Render link or a Cloudflare quick tunnel.

Q: Where do I download the app?
A: From the GitHub Releases page of this repository. Allow "Install unknown apps" on your phone.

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
