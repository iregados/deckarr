# Exemplars

Open the closest match before writing; these files define the patterns the skill describes.

| Building | Read |
| --- | --- |
| Tabbed screen with pager, polling and snackbar | `feature/downloads/src/commonMain/.../DownloadsViewModel.kt`, `DownloadsState.kt`, `DownloadsEvent.kt`, `androidMain/.../DownloadsScreen.kt`, `components/DownloadsPager.kt` |
| Detail screen with a nav argument | `feature/movies/src/androidMain/.../movie_detail/MovieDetailScreen.kt` and `.../movie_detail/navigation/movieDetailEntry.kt`, `.../movie_detail/navigation/keys/MovieDetailKey.kt` |
| Dialog that mutates server state | `feature/movies/src/androidMain/.../movie_detail/components/AddMovieDialog.kt`, `RemoveMovieDialog.kt`, `feature/downloads/src/androidMain/.../components/RemoveTorrentDialog.kt` |
| Feature Koin module | `feature/movies/src/commonMain/.../di/moviesModule.kt` |
| Nav registration and tab chrome | `feature/navigation/src/androidMain/.../main/MainNavigationRoot.kt`, `feature/navigation/src/androidMain/.../shell/MainShellNavigationSceneDecorator.kt` (`topLevelChrome`) |
| Repository with cached `StateFlow` and `ApiResult` | `core/src/commonMain/.../data/repository/RadarrRepositoryImpl.kt`, interface in `core/src/commonMain/.../domain/RadarrRepository.kt` |
| Repository bindings | `core/src/commonMain/.../di/repositoryModule.kt`, `core/src/commonMain/.../di/apiModule.kt` |
| One API method | `api/radarr/src/commonMain/.../methods/getMovies.kt`, `addMovie.kt`, `api/bazarr/src/commonMain/.../methods/searchMovieSubtitles.kt`, `downloadMovieSubtitle.kt` |
| Service API class and config | `api/common/src/commonMain/.../BaseApi.kt`, `api/radarr/src/commonMain/.../RadarrApi.kt`, `dto/RadarrApiConfig.kt`, `api/bazarr/src/commonMain/.../BazarrApi.kt` (form-POST helpers), `api/qbittorrent/src/commonMain/.../QBitTorrentApi.kt` |
| Shared UI building blocks | `core/src/androidMain/.../components/CustomAsyncImage.kt`, `DeckarrButton.kt`, `DeckarrButtonStyle.kt`, `SmartSnackBar.kt`, `EmptyListPlaceholder.kt`, `MediaListSkeleton.kt`, `MovieCard.kt`, `SeriesCard.kt`, `ReleaseSearchContent.kt`, `MediaGridListScreen.kt` |
| ID/filter-based list nav key | `feature/movies/src/commonMain/.../movies_list/navigation/keys/MoviesListKey.kt`, `MoviesListSource.kt`, `MoviesListViewModel.kt` |
| Notifications | `core/src/commonMain/.../util/dto/Notification.kt`, `core/src/commonMain/.../util/extension/notificationFlow.kt` |
| Persistence | `core/src/commonMain/.../data/dao/DataStoreDao.kt`, `core/src/commonMain/.../domain/util/SettingsKeys.kt` |
| App entry and Koin start | `androidApp/src/main/kotlin/com/iregados/deckarr/MainApplication.kt` |
| Module build scripts | `feature/downloads/build.gradle.kts`, `api/radarr/build.gradle.kts`, `build-logic/convention/src/main/kotlin/com/iregados/deckarr/convention/` |

`feature:series`, `feature:subtitles` (Bazarr subtitle search/download), `feature:search`,
`feature:person`, `feature:settings` and `feature:image_viewer` follow the same layout as
`feature:movies`; when a request touches one of them, read that module instead of moving code
between modules.
