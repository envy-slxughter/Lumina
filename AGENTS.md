# Project notes

## App
Sonora — offline Android music player. Kotlin, Compose Material 3, Media3
(`MediaSessionService` + ExoPlayer), Room, Hilt, Coil. Package `dev.freecode.sonora`.
No `INTERNET` permission; artwork comes from embedded pictures or the MediaStore art provider.

## Architecture decisions
- Layers: `data/model` → `data/mediastore` + `data/local` (Room) → `data/repository` →
  `ui/viewmodel` → `ui/screens`. `playback/` owns the service and a singleton
  `PlaybackConnection` that mirrors a MediaController into `PlayerUiState`.
- Smart playlists (Favorites / Recently added / Most played) use negative ids in
  `SmartPlaylists` so they never collide with Room playlist rows.
- Sleep timer is a Media3 custom session command handled inside the service, so it keeps
  working after the UI is gone. `-1` means "pause at end of track".
- Play counts are recorded in `PlaybackService.onMediaItemTransition`, not in the UI.
- Sorting uses explicitly typed comparators (`compareBy<Song>`) because Kotlin cannot infer
  the type inside `when` branches.

## Build environment (this sandbox)
- No JDK/Android SDK preinstalled. Toolchain lives outside the project at
  `~/.cache/android-build` (JDK 17, Gradle 8.9, SDK 35 + build-tools 35.0.0).
- Java networking needs `JAVA_TOOL_OPTIONS=-Djava.net.preferIPv6Addresses=true`, otherwise
  `sdkmanager` reports "Network is unreachable" while curl works.
- `local.properties` points `sdk.dir` at that cache and is gitignored.
- The VM has 4 GB RAM of which only ~1.2 GB is free while the workspace agent runs, so the
  JVM gets OOM-killed at dex time unless it is capped. Working `gradle.properties`:

  ```
  org.gradle.jvmargs=-Xmx800m -XX:MaxMetaspaceSize=384m -XX:ReservedCodeCacheSize=64m \
    -XX:+UseSerialGC -XX:TieredStopAtLevel=1
  org.gradle.workers.max=1
  kotlin.compiler.execution.strategy=in-process
  ```

  Build command used:
  `gradle assembleDebug --no-daemon --console=plain`
- Do not `pkill -f gradle`/`pkill java` broadly in this sandbox: the pattern can match the
  tool wrapper's own process and kill the shell.
- `app/build` is ~250 MB and exceeds the project storage limit, so it is deleted after each
  build; the APK is copied to `artifacts/` (21 MB).

## Verified
- `assembleDebug` → BUILD SUCCESSFUL, APK 21 MB at `artifacts/sonora-debug.apk`.
- `aapt2 dump badging`: package `dev.freecode.sonora`, minSdk 26, targetSdk 35,
  READ_MEDIA_AUDIO, READ_EXTERNAL_STORAGE (max 32), POST_NOTIFICATIONS,
  FOREGROUND_SERVICE(_MEDIA_PLAYBACK), WAKE_LOCK. No INTERNET permission.
- `aapt2 dump xmltree`: launcher activity, `PlaybackService` with
  `foregroundServiceType=mediaPlayback`, MediaSessionService intent filter and
  MediaButtonReceiver declared.
- Not verified at runtime: playback, permission prompt, artwork tinting, drag-to-reorder,
  lyrics scrolling. Those need a device or emulator.
