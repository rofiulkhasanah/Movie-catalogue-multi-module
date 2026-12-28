# Movie Catalog

A native Android app, written in Kotlin, that browses movies from [TMDB](https://www.themoviedb.org/).

## Features

- List of official movie genres, with pull to refresh
- Movies by genre with endless scrolling
- Movie detail: rating, genres, release date, runtime and overview
- YouTube trailer played in the app, with an "open in YouTube" button when it cannot be embedded
- User reviews: a preview on the detail screen and a full list with endless scrolling
- Loading, empty and error states, with retry on errors
- Light and dark theme
- Scroll position is restored after process death on the movie list, review list and detail screen

## Setup

You need:

- Android Studio with support for Android Gradle Plugin 9.5
- JDK 17 or newer
- Android SDK Platform 37.2
- A device or emulator with Android 7.0 (API 24) or newer
- A TMDB **API Read Access Token**, found in your TMDB account under Settings > API

Add the token to `local.properties` in the project root. The file is ignored by Git.

```properties
TMDB_ACCESS_TOKEN=your_read_access_token
```

Then build and install:

```bash
./gradlew :app:installDebug
```

Without a token the app still builds, but TMDB rejects every request.

## Architecture

Clean Architecture with MVVM, split into modules, using a single Activity with multiple Fragments.

| Module | Contents | Depends on |
|---|---|---|
| `:app` | `MainActivity`, routes, navigation graph, `Navigator` implementation | all modules |
| `:feature:genre`, `:feature:movies`, `:feature:detail` | Fragments, ViewModels, UI | `:core:domain`, `:core:ui` |
| `:core:ui` | Theme, shared composables, custom views, `Navigator` interface | `:core:domain` |
| `:core:data` | Retrofit service, DTOs, mappers, paging sources, repositories | `:core:domain` |
| `:core:domain` | Models, repository interfaces, use cases, `AppError` | none |

- Features do not depend on each other or on `:core:data`.
- DTOs stay inside `:core:data`.
- `:core:domain` is a pure Kotlin module. It uses `paging-common` for `PagingData`, a deliberate trade-off that avoids a second paging abstraction.
- The genre, movie and review lists use Jetpack Compose. The detail screen uses XML with ViewBinding and `CoordinatorLayout`.

## Libraries

| Purpose | Library |
|---|---|
| Dependency injection | Hilt |
| Networking | Retrofit, OkHttp, kotlinx.serialization |
| Asynchronous work | Coroutines and Flow |
| Pagination | Paging 3 |
| Navigation | Navigation Component with type-safe routes |
| Images | Coil |
| Trailer | android-youtube-player |
| Testing | JUnit 4, MockK, Truth, MockWebServer |

Versions are in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Error handling

`:core:data` maps every failure to an `AppError`, and the UI picks the message for it: no connection, timeout, invalid API configuration, not found, too many requests, server error or unknown error.

- On the detail screen, the movie information, trailer and reviews load separately, so one failure does not hide the other sections.
- When a later page fails, the loaded items stay and a retry button appears at the bottom of the list.

## Known limitations

- Rotating the detail screen keeps the scroll offset, so a different section can come into view.
- After process death, a list that was scrolled far down loads its pages one after another before it appears.

## Checks

```bash
# Unit tests
./gradlew :core:domain:test testDebugUnitTest

# Lint
./gradlew :app:lintDebug
```

## Attribution

Movie data and images come from [TMDB](https://www.themoviedb.org).

This product uses the TMDB API but is not endorsed or certified by TMDB.
