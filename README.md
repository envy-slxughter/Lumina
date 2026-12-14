# Lumina — local offline Android music player

Kotlin + Jetpack Compose (Material 3 / Material You, dynamic color) music player for
local audio files. No network permission is requested; the library is built from
MediaStore and playback runs through a Media3 `MediaSessionService`.

## Stack

| Area | Choice |
|---|---|
| UI | Jetpack Compose, Material 3, dynamic color (Android 12+), fallback palette below |
| Architecture | MVVM + Clean-ish layers: `data/model`, `data/mediastore`, `data/local`, `data/repository`, `playback`, `ui` |
| Audio | Media3 ExoPlayer + MediaSessionService (notification, lock screen, audio focus, noisy handling) |
| Library | `MediaStore.Audio` (MP3, FLAC, WAV, OGG, M4A) |
| Persistence | Room: custom playlists, playlist order, favorites, play counts |
| Images | Coil + custom `EmbeddedArtFetcher` (reads embedded art directly from the audio file) |
| DI | Hilt |

## Project layout

```
app/src/main/java/com/lumina/music/
├── MainActivity.kt            permission gate + theme entry
├── LuminaApp.kt               @HiltAndroidApp, Coil image loader
├── data/
│   ├── model/Models.kt        Song, Album, Artist, Playlist, LibrarySort, RepeatMode
│   ├── mediastore/            MediaStore query + runtime permission check
│   ├── local/                 Room entities, DAOs, database
│   ├── lyrics/                LRC / embedded lyrics parser + repository
│   └── repository/            MusicRepository, PlaylistRepository (+ impls)
├── playback/
│   ├── PlaybackService.kt     MediaSessionService, sleep timer custom command
│   ├── PlaybackConnection.kt  MediaController bridge -> StateFlow
│   └── PlayerUiState.kt       playback + queue UI model
├── di/AppModule.kt
└── ui/
    ├── MainScreen.kt          tabs, detail routes, sheets, dialogs
    ├── components/            AlbumArt, SongRow, MiniPlayer, WavySeekBar
    ├── screens/               Songs, Albums, Artists, Playlists, Album/Artist/Playlist detail,
    │                          Search, NowPlaying, QueueSheet, Dialogs
    ├── theme/Theme.kt
    ├── util/Format.kt
    └── viewmodel/             LibraryViewModel, PlayerViewModel
```

## Feature map

- **Songs** — alphabetical list, letter fast-scroller, duration, artist, art, favourite toggle,
  track menu (play next / add to queue / add to playlist), refresh, sort by title, artist,
  album, date added or duration.
- **Albums** — 2-column grid with artwork, title, artist; tap opens the album with Play/Shuffle.
- **Artists** — list with album/song counts; detail shows the artist's albums and songs.
- **Playlists** — Favorites, Recently added, Most played (smart, computed from Room stats) plus
  user playlists with create / rename / delete / add / remove.
- **Now Playing** — swiping up the mini-player opens a full-screen view tinted by the artwork
  (Palette), morphing play/pause, shuffle, repeat off/all/one, wavy seek bar, favourite,
  queue sheet, sleep timer, lyrics toggle.
- **Queue** — bottom sheet, long-press drag to reorder, tap to jump, remove.
- **Lyrics** — synced LRC or plain text, auto-scroll, tap a line to seek; sidecar `.lrc` fallback.
- **Sleep timer** — 15/30/45/60 min or end of track, sent to the service as a custom session
  command so it survives the UI closing.
- **Permissions** — `READ_MEDIA_AUDIO` on Android 13+, `READ_EXTERNAL_STORAGE` on 12 and below,
  `POST_NOTIFICATIONS` for the media notification, with a friendly gate screen.

## Build

```sh
./gradlew assembleDebug        # needs JDK 17 + Android SDK 35
./gradlew installDebug         # to a connected device/emulator
```

A verified build of the current source is included at `artifacts/lumina-debug.apk` (21 MB).
Install it with `adb install artifacts/lumina-debug.apk`, or open the project in Android
Studio and press Run.

On machines with little free RAM the Gradle JVM can be OOM-killed while dexing. The repo's
`gradle.properties` caps the build at 800 MB heap, one worker and in-process Kotlin
compilation; raise `-Xmx` if you have memory to spare.

## Notes / limitations

- No network permission: artwork comes from embedded pictures or the MediaStore art provider,
  never from a remote service.
- `.lrc` sidecars next to a track are readable only where scoped storage still exposes the
  folder; embedded lyrics tags are the primary source.
- Gapless playback uses ExoPlayer's default audio sink; FLAC/MP3 gapless depends on the file's
  encoder delay metadata.
- Sort by "album" in the Songs tab groups consecutive tracks, but is a flat list (no sticky
  album headers yet).


  under the GNU GENERAL PUBLIC LICENSE 3.0

