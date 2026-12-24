# EOZA STUDIO

Android music-studio prototype, built with Kotlin and Jetpack Compose.

## Design
- Dark interface with colorful neon accents.
- Offline-first product direction with optional connected features.
- Designed to keep the UI light on modest Android devices.
- Current minimum Android version: Android 8.0 (API 26).

## Build an APK
GitHub Actions builds a debug APK on every push to `main`, and can also be started manually from the Actions tab.

After a successful workflow run:
1. Open the repository's Actions tab.
2. Select the latest "Build EOZA STUDIO APK" run.
3. Download the `EOZA-STUDIO-debug` artifact.
4. Extract the ZIP and install the APK on an Android device.

## Current prototype status
This first version contains the navigation and UI foundations for Home, Studio, Vocal FX and Settings. The timeline and effect modules are visual placeholders. Microphone capture, multitrack playback, DSP effects, project persistence and export still need implementation.

## Planned milestones
1. Microphone recording and audio import.
2. Low-latency playback and multitrack synchronization.
3. Pitch correction, EQ, compressor, reverb and delay.
4. Local project saving and autosave.
5. WAV/MP3 export and performance testing.

The real-time audio callback must avoid disk I/O, blocking operations and memory allocations.


Build trigger refresh: 2026-12-24T23:15:22.271Z
