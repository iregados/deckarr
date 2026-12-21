# Deckarr

Deckarr is a modern media management app built with Kotlin Multiplatform and Compose Multiplatform.
Currently targeting Android, it provides a clean experience for managing and discovering movies,
series, and downloads.

### You Will Need

- Radarr: For manging movies
- Sonarr: For managing series
- qBittorrent or Transmission: For managing downloads
- Bazarr: For managing subtitles

## Screenshots

| <img src="screenshots/screenshot_1.png" width="150"/> | <img src="screenshots/screenshot_2.png" width="150"/> | <img src="screenshots/screenshot_3.png" width="150"/> | <img src="screenshots/screenshot_4.png" width="150"/> | <img src="screenshots/screenshot_5.png" width="150"/> |
|:-----------------------------------------------------:|:-----------------------------------------------------:|:-----------------------------------------------------:|:-----------------------------------------------------:|:-----------------------------------------------------:|
|                        Movies                         |                        Series                         |                       Downloads                       |                     Movies Detail                     |                     Series Detail                     |

## Downloading Releases

You can download the latest APK from [this repo](https://github.com/iregados/deckarr/releases).

## Features

- Manage movies (**Radarr**) and series (**Sonarr**)
- Discover recommended, trending, and popular titles, cast, similar titles, and person details
  (**TMDB**)
- Search and add movies and series
- Manage torrent downloads (**qBittorrent** and **Transmission**)
- Search and download movie and episode subtitles (**Bazarr**)
- Material 3 UI with light and dark themes

## Project Structure

- `:androidApp` — Android application entry point
- `:core` — Shared theme, repositories, DataStore preferences, DI, and reusable UI components
- `:api:*` — Standalone API clients (`common`, `radarr`, `sonarr`, `bazarr`, `qbittorrent`,
  `transmission`, `tmdb`)
- `:feature:*` — Feature modules (`movies`, `series`, `subtitles`, `person`, `search`, `downloads`,
  `settings`, `navigation`)
- `build-logic` — Shared Gradle convention plugins

## Getting Started

### Prerequisites

- Android Studio (latest version recommended)
- Android SDK 37.2 (min SDK 26)
- JDK 21 or higher

### TMDB API Key Setup

Deckarr uses the [TMDB API](https://www.themoviedb.org/settings/api) for movie and series discovery
(Recommended, Trending, Popular), cast, similar titles, and person details.

1. Create a free account on [TMDB](https://www.themoviedb.org/) and open **Settings → API**.
2. Copy your **API Read Access Token** (the long Bearer token — not the short API Key).
3. Create a `secrets.properties` file in the project root directory (next to `settings.gradle.kts`),
   or set the `TMDB_ACCESS_TOKEN` environment variable:

```properties
tmdb.accessToken=YOUR_TMDB_READ_ACCESS_TOKEN
```

4. Sync Gradle and build the project.

> `secrets.properties` is listed in `.gitignore` and will not be committed to Git. The app still
> compiles without this file, but TMDB-powered discovery, cast, and person details will not load.

### Building the APK

To build the release APK locally:

```bash
./gradlew :androidApp:assembleRelease
```

### Installing the APK

1. Copy the APK to your Android device.
2. Enable "Install from unknown sources" in your device settings.
3. Tap the APK file to install.

## Contributing

Contributions are welcome! Please open issues or submit pull requests for improvements and bug
fixes.

## License

This project is licensed under the GPL-3.0 License. See the [LICENSE](LICENSE) file for details.

## Contact

For questions or support, [mail me](mailto:iregados1@gmail.com).
