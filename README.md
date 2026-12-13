# BingeMode

BingeMode is an Android app for discovering movies and TV shows, keeping a watchlist, and tracking episode progress.

> **Development status:** BingeMode is actively being developed. The app and its features may be incomplete, change over time, or contain bugs.

## Features

- Discover movies and TV shows with curated feeds.
- Search for movies and series using TMDB.
- Keep a personal watchlist.
- Track watched episodes and season progress.
- Configure scheduled auto-checks for shows.
- Receive notifications for supported reminders and automation.
- Customize the app's appearance and display preferences.
- Export and import backups of your show list and supported settings.

## TMDB setup

Discover needs a TMDB API key. You can still track shows manually without one.

1. Open **Discover** and tap **Open TMDB API settings**.
2. Sign in to [TMDB](https://www.themoviedb.org/settings/api) and request a developer key if needed.
3. Copy **API Key (v3 auth)**, paste it into Discover, and tap **Save and discover**.

You can change or remove the key in **Settings**.

Keep your API key private. Do not commit it to the repository.

## Build

BingeMode is an Android project built with Kotlin and Jetpack Compose.

1. Clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync and install any required Android SDK components.
4. Select the **app** run configuration and run it on an Android device or emulator.

### Project requirements

- Android minimum SDK: **24**
- Compile SDK: **36**
- Target SDK: **36**
- Application ID: `com.jbuilds.bingemode`

## Tech stack

- Kotlin
- Jetpack Compose and Material 3
- AndroidX Navigation
- Room for local database storage
- Retrofit and OkHttp for network requests
- Moshi for JSON serialization
- Coil for image loading
- Kotlin Coroutines and Flow

## Data and backups

Show and episode-tracking data is stored locally using Room. BingeMode also provides backup export and import in Settings. Keep your own backup copies when moving between devices or reinstalling the app.

## Contributing

BingeMode is under active development. Bug reports, feedback, and contributions are welcome. Please check the current implementation before assuming a feature or behavior is finalized.

## Third-party services

Movie and television metadata is provided through [The Movie Database (TMDB)](https://www.themoviedb.org/). BingeMode is not endorsed or certified by TMDB.

> [!NOTE]
> The core logic and application code were generated with **AI** under my supervision and direction.
