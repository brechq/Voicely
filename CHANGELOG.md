# Changelog

All notable changes to **Voicely** are documented in this file.

## [v1.0.2] — 2026-12-27

### Changed

- **Cleaner Dictation-Only Build**
  - Removed unused system keyboard service code, manifest registration, XML configuration, strings, and references for a smaller, more focused offline voice-to-text app
  - Updated the visual interface overview (`design/references/voicely-overview.png`) and `README.md` with the 4-screen layout and GitDiagram architecture badge
- **Repository Cleanup**
  - Removed the temporary web demo (`web/`), Vercel links, and repository homepage URL
- **Version Bump**
  - Updated `versionName` to `1.0.2` and `versionCode` to `3`

### Verification

- `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug` succeeded (`13 / 13` unit tests passing, `0` lint errors)

### Artifact Checksum (`Voicely-v1.0.2-debug.apk`)

- **Size**: `17,950,038` bytes (`17.95 MB`)
- **SHA-256**: `893BDF54AE7B39374599B615762591E50707FCB6D16C3FA32265AF5B3BD5FE2F`

---

## [v1.0.1] — 2026-12-27

### Changed

- **Open Source GitHub Link (`About` tab)**
  - Enabled the **View on GitHub** button pointing to [`https://github.com/brechq/Voicely`](https://github.com/brechq/Voicely) with `ActivityNotFoundException` fallback snackbar handling
  - Updated the Open Source card badge from *Coming soon* to **Apache-2.0** and refreshed the description copy
- **Version Bump**
  - Updated `versionName` to `1.0.1` and `versionCode` to `2`

### Artifact Checksum (`Voicely-v1.0.1-debug.apk`)

- **Size**: `18,000,941` bytes (`18.00 MB`)
- **SHA-256**: `85D6B0E4CBAFD44EB09ECD210E24D7B6FD20992DC76D8ABF2D05FC7A9C5CCAEA`

---

## [v1.0.0] — 2026-12-27

Initial open-source release of **Voicely**, a native Android offline voice-to-text application powered by on-device `whisper.cpp` GGML inference.

### Added

- **Live Dictation (`Record` tab)**
  - Real 16 kHz mono PCM16 microphone capture (`AudioRecord`) with speech-gated ~3-second sliding-window partial transcription and full final pass on stop
  - Live 28-bar waveform visualization respecting Android reduced-motion settings and live recording timer
  - Offline audio file import (`WAV`, `MP3`, `M4A`, `AAC`, `OGG`, `FLAC`) via Android Storage Access Framework (`MediaExtractor` + `MediaCodec` resampled to 16 kHz mono WAV)
  - Copy transcript, compact Save Note bookmark button, Clear transcript, and quick language switcher sheet
  - Runtime `RECORD_AUDIO` permission flow (request, denied/settings prompt) and lifecycle-aware teardown on background
- **Model Setup & Device Benchmark**
  - Detects device RAM, CPU cores, and ABI; runs a bounded FP32 matrix-multiply compute benchmark with working `Re-scan`
  - Multilingual Auto detection plus searchable picker covering all **99 Whisper supported languages** and 8 quick chips (`English`, `Bahasa Melayu`, `Indonesian`, `Japanese`, `Mandarin`, `Spanish`, `Arabic`, `Korean`)
- **Local Models Manager (`Models` tab)**
  - Recommended tiers backed by verified Hugging Face `ggerganov/whisper.cpp` GGML artifacts:
    - `LIGHT`: **Whisper Base** (`ggml-base-q5_1.bin`, 59.7 MB)
    - `BALANCED`: **Whisper Small** (`ggml-small-q5_1.bin`, 190.1 MB)
    - `HEAVY`: **Large v3 Turbo** (`ggml-large-v3-turbo-q5_0.bin`, 574.0 MB)
  - Additional downloadable variations: **Whisper Tiny** (32.2 MB) and **Whisper Medium** (539.2 MB)
  - Streaming OkHttp downloads with live progress, cancellation, storage-space check, atomic installation to app-private storage, model selection, and removal confirmation
  - Transparently marks **SenseVoice Small** and **Parakeet TDT 0.6B** as *Unavailable* (ONNX runtime not bundled) with info dialog
- **Notes Manager (`Notes` tab)**
  - Offline Room persistence for saved transcripts with creation timestamps, language/model metadata, live search, edit bottom sheet, one-tap copy, delete confirmation dialog, and empty states
- **About (`About` tab)**
  - Developer profile (`brechq` / `@brechq · Android Developer`) with supplied avatar, **Support on SociaBuzz** button (`https://sociabuzz.com/brechq/tribe`), and **Open Source** card
- **Design System & Architecture**
  - Multi-module Gradle Kotlin DSL project (`:app`, `:core:design`, `:core:data`, `:core:audio`, `:core:models`, `:core:whisper`)
  - Exact Swiss-editorial tokens (`#F5F5F4`, `#FFFFFF`, `#EFECE9`, `#141211`, `#0C0A09`, `#57534E`, `#DC2626`) with bundled offline SIL OFL `Inter` (`400/500/600`) and `Cascadia Mono` (`400/600`) fonts
  - Adaptive launcher icons, monochrome themed icon, and legacy mipmap PNGs generated from official Voicely SVG/PNG brand assets
  - Unit tests across audio, model catalog, device profiler, language search, dictation coordinator, and notes management

### Privacy & Offline Design

- No accounts, no cloud transcription, no telemetry, and no external transmission of audio or transcripts
- `android:usesCleartextTraffic="false"` and `android:allowBackup="false"`
- `INTERNET` permission is used strictly for user-initiated model downloads from `https://huggingface.co/ggerganov/whisper.cpp/`

### Known Limitations

- The bundled `dev.ffmpegkit-maintained:whisper-android:1.0.0` runtime ships `libwhisper.so` for `arm64-v8a` only (non-ARM64 devices/emulators gracefully display an unsupported-ABI notice).
- `SenseVoice Small` and `Parakeet TDT 0.6B` require a separate ONNX runtime integration and are currently unavailable.
- Live partial results use periodic speech-gated snapshots (~3s) rather than token-level native streaming.
- No physical Android device or emulator was attached in the build environment; on-device mic capture should be verified manually on an `arm64-v8a` phone.
