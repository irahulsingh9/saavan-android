# Saavan Music — Android App (v4.3.0)

Saavan Music is a Jetpack Compose Android app for browsing songs, podcasts, lyrics and playlists, backed by `https://saavan-server.onrender.com`.

## Screens (18)

Splash, Login, Sign Up, Privacy, Categories, Home, Search, Now Playing, Lyrics, Library, Podcasts, Profile, Personal Info, Settings, Preferences, Help, Logout, Delete Account — all wired in `AppNav.kt`.

## Dual-API resilience

Every feature has a primary and secondary path so one failing API does not break the app:

- **Network**: OkHttp retry interceptor on GET (timeouts, 429, 5xx) plus optional backup server (`-Psaavan.backupApiBaseUrl` / `BuildConfig.BACKUP_API_BASE_URL`).
- **Catalog search**: `/api/catalog/search` (JioSaavn + iTunes + Deezer fallback) → `/api/catalog/itunes/search` → `/api/catalog/deezer/search` → direct iTunes Search API (`itunes.apple.com`) on-device.
- **Playback**: ordered URL candidates (server stream → official 30-second preview → server preview proxy → backup server proxy) with automatic ExoPlayer error recovery; if a track is only available on licensed platforms, one-tap deep links to JioSaavn, YouTube, Spotify, Amazon Music and Apple Music are shown.
- **Lyrics**: LRCLIB primary (synced/plain) → lyrics.ovh secondary → offline fallback lines.
- **Podcasts**: iTunes Search API RSS audio with JioSaavn/YouTube podcast metadata fallback.

Full-length premium songs from JioSaavn, YouTube, Spotify and Amazon Music are **not** decrypted or re-hosted; they open on their licensed platforms or play through a configured licensed gateway (`SAAVAN_SAAVN_API_BASE` on the server).

## Build

```bash
./gradlew assembleDebug
```

Requires JDK 17 and Android SDK platform 35. Signed release builds use `keystore.properties` (gitignored) and the `Release APK` GitHub Actions workflow with repository secrets `SAAVAN_KEYSTORE_BASE64`, `SAAVAN_KEYSTORE_PASSWORD`, `SAAVAN_KEY_ALIAS`, `SAAVAN_KEY_PASSWORD`.

## Legal

Saavan is an independent app and is not affiliated with JioSaavn, YouTube, Spotify or Amazon Music.
