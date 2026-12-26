# Music Player Pro — Android GitHub project

## Included in this build
- Neon HTML interface, ten vivid accent palettes, black/white background, Croatian/German/English UI.
- Android Kotlin WebView host and oversized launcher artwork in density-specific mipmap folders plus adaptive icon resources.
- Native Android multi-file audio picker.
- Media3 ExoPlayer + MediaSessionService for background audio/radio playback and Android media notification/lock-screen media session integration.
- Radio Browser live station catalogue with country filter, search, station names/icons where provided, and real resolved stream URLs.
- GitHub Actions workflow to build a debug APK.

## Build APK
1. Create a GitHub repository.
2. Upload all contents of this ZIP's `MusicPlayerPro_GitHub` folder to repository root.
3. Open Actions and run **Build Music Player Pro APK**, or push to `main`.
4. Download the `Music-Player-Pro-APK` artifact from the completed workflow.

## Notes
- Radio catalogue requires internet and uses the public Radio Browser API; stream availability depends on each station/provider.
- Some stations may block playback or not provide artwork/metadata.
- Android 13+ media permission is declared; the app uses Android's document picker for user-selected audio and persists URI access.
- This is a functional development build, not a fully QA-tested Play Store release. Test on a real device, especially notification/lock-screen behavior and streams.
- Persistent favorites/playlists, embedded album-art extraction, Bluetooth hardware key handling, and richer now-playing metadata are still follow-up work.
