# BingeMode

> BingeMode is an Android app for discovering movies and TV shows, tracking TV episodes, and following upcoming movie releases.

[![License: AGPL v3](https://img.shields.io/badge/License-MIT-blue.svg)](https://www.gnu.org/licenses/agpl-3.0.html)
![Version](https://img.shields.io/github/v/release/jbuilds-g/BingeMode?logo=github&label=Release&cacheSeconds=3600)
![Platform: Android](https://img.shields.io/badge/Platform-Web%20%7C%20Extension-brightgreen)
![downloads](https://img.shields.io/github/downloads/jbuilds-g/BingeMode/total?logo=github&label=Downloads&cacheSeconds=3600)
![Stars](https://img.shields.io/github/stars/jbuilds-g/BingeMode)

---

## Install

BingeMode requires **Android 7.0 (API 24) or newer**. For a published version, download the universal APK from [GitHub Releases](https://github.com/jbuilds-g/BingeMode/releases). The [Android CI workflow](https://github.com/jbuilds-g/BingeMode/actions/workflows/android.yml) also builds a `BingeMode-universal` artifact.

---

## Features

- Browse trending, popular, top-rated, and upcoming titles, explore by genre, and search the TMDB catalog.
- Keep a TV library with season and episode checklists. Add shows from TMDB or create manual entries. Optional sequential auto-fill marks earlier episodes when you check a later one.
- Schedule automatic episode check-offs and get a notification with an Undo action.
- Follow movies with a verified future TMDB release date. BingeMode checks for date changes and can notify you when the listed release date arrives. Enable notifications to receive alerts.
- Browse title artwork and save or share images.
- Customize the Material 3 Expressive interface with light, dark, system, and AMOLED display modes, preset palettes, and Adaptive wallpaper colors on Android 12 and later.
- Save and restore your library, episode progress, and supported settings as a JSON file or text.
  
---

## TMDB setup

Discover, online title search, artwork, and movie release tracking need a TMDB API key. You can create manual TV entries and track episodes without one.

1. Open **Discover** and tap **Open TMDB API settings**.
2. Sign in to [TMDB](https://www.themoviedb.org/settings/api) and request a developer key if needed.
3. Copy **API Key (v3 auth)**, paste it into Discover, and tap **Save and discover**.

You can change or remove the key in **Settings → TMDB API key**.

Keep your API key private. Do not commit it to the repository.

---

## Data and backups

BingeMode stores your library and watch progress locally using Room. Open **Settings → Backup & restore** to save a JSON file, share backup text, or review a backup before restoring it. Confirming a restore replaces your current library and applies the supported settings included in the backup. BingeMode’s JSON backups exclude your TMDB API key.

---

## Build

BingeMode is built with Kotlin and Jetpack Compose. Open the project in Android Studio, sync Gradle, then run the **app** configuration on a device or emulator.

- **Build tools used by Android CI:** JDK 17 and Gradle 9.7.1
- **Android SDK:** Compile SDK 37.1, target SDK 36, minimum SDK 24
- **Application ID:** `com.jbuilds.bingemode`

With the required SDK and Gradle installed, run `gradle assembleDebug` to build debug APKs and `gradle test` to run unit tests.

---

## Contributing

BingeMode is under active development. Bug reports, feedback, and contributions are welcome.

---

## Third-party services

Movie and television metadata is provided through [The Movie Database (TMDB)](https://www.themoviedb.org/). BingeMode is not endorsed or certified by TMDB.

> [!NOTE]
> The core logic and application code were generated with **AI** under my supervision and direction.
