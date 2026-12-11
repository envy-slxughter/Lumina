# Keep Media3 session/controller classes referenced by reflection-free defaults.
-dontwarn org.jetbrains.annotations.**

# Room and Hilt generated code is handled by their own consumer rules.
-keep class dev.freecode.sonora.playback.PlaybackService { *; }
