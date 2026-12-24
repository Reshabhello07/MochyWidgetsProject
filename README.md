# Mochy Widgets Project

A small Kotlin Android app with a home screen lyric widget. It reads the active song title and playback position through Android's notification listener and media session APIs, then looks up synced or plain lyrics from LRCLIB.

## Install and try

1. Install the APK from the repository's **Releases** page.
2. Open Mochy Widgets and tap **Allow playback access**.
3. Enable its notification access in Android Settings.
4. Add **Lyrics** from your launcher's widget picker and start a song in Mochy.

The first version is intentionally simple: one resizable widget, current song title, and the lyric line matching the playback position when synced lyrics are available. Plain lyrics use a basic fallback display.

## How it connects to Mochy

The current Mochy module API can provide lyrics to Mochy, but it does not expose a live callback that sends the active song and its selected lyrics to a separate app. This prototype uses Android's media session for playback metadata and position, then looks up lyrics by song and artist. It does not install as a Mochy `.mochyymodule` package.

Mochy already includes its own lyric widgets. A future version can use a Mochy-side module or app change if the goal is to display the exact lyrics selected inside Mochy.

## Build

Use Android Studio or run `./gradlew :app:assembleDebug` with JDK 21 and Android SDK 35. GitHub Actions builds the debug APK and attaches it to the **latest** prerelease.

Mochy is an independent open source project by realidkroo: https://github.com/realidkroo/Mochy-Music. This companion project is not affiliated with or endorsed by Mochy Music.
