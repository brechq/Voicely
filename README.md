# Voicely

Native Android offline voice-to-text application with an integrated Obsidian system Voice Keyboard (`InputMethodService`), powered by on-device `whisper.cpp` GGML inference.

- **Package**: `com.brechq.voicely`
- **Minimum SDK**: Android 8.0 (API 26) · **Target SDK**: Android 15 (API 35) · **Compile SDK**: API 36
- **Developer**: `brechq` (`@brechq`) · [Support on SociaBuzz](https://sociabuzz.com/brechq/tribe)

---

## Architecture & Module Layout

Multi-module Gradle Kotlin DSL project with strict separation between UI, design tokens, persistence, audio capture, model management, and native Whisper inference:

```
Voicely/
├── app/                # MainActivity, 4-tab NavHost, Screens, ViewModels, VoicelyInputMethodService, icons
├── core/
│   ├── design/         # Voicely colors, bundled Inter & Cascadia Mono fonts, tokens, stroke icons, components
│   ├── data/           # Room Notes database (NoteEntity, NoteDao, NotesRepository) & Preferences DataStore
│   ├── audio/          # AudioRecord 16 kHz mono PCM16 capture, RMS waveform, WAV writer, MediaCodec importer
│   ├── models/         # Verified GGML model catalog, 99 Whisper languages, RAM/CPU profiler & benchmark, OkHttp downloader
│   └── whisper/        # SpeechTranscriptionEngine, ABI-guarded WhisperAndroidEngine, LiveDictationCoordinator
├── assets/             # Original supplied brand icons & developer avatar (preserved)
└── design/             # Original design specs, reference PNG & FigCraft source (preserved)
```

---

## Design System & Visual Fidelity

Follows `design/source/voicely-DESIGN.md` and `design/references/voicely-interface-overview.png`:

- **Stone Canvas**: `#F5F5F4` · **Card Surface**: `#FFFFFF` · **Tonal Surface**: `#EFECE9`
- **Obsidian (IME & Icon)**: `#141211` · **Dark Key Surface**: `#292524`
- **Primary Ink**: `#0C0A09` · **Muted Stone**: `#57534E` · **Signal Red**: `#DC2626`
- **Typography**: Bundled offline SIL OFL `Inter` (`400`, `500`, `600`) and `Cascadia Mono` (`400`, `600`/`Medium`)
- **Bottom Navigation**: 4 equal tabs — **Record**, **Notes**, **Models**, **About**
- Flat 1dp hairline borders, rounded cards, stroke vector icons, zero gradients, zero neon glows, zero decorative emojis

---

## Setup & Build Instructions

### Prerequisites
- Android Studio (latest stable) or JDK 17–21 + Android SDK Platform 36 & Build-Tools 35/36
- Physical `arm64-v8a` Android 8.0+ device recommended for live native Whisper inference (zero NDK required)

### Build from CLI
```powershell
# Assemble debug APK
.\gradlew.bat assembleDebug

# Run all JVM unit tests
.\gradlew.bat testDebugUnitTest

# Run Android Lint across all modules
.\gradlew.bat lintDebug
```

Debug APK output:
`app/build/outputs/apk/debug/app-debug.apk`

---

## Model Installation Instructions

All models download directly from Hugging Face (`ggerganov/whisper.cpp`) on **user action only** into app-private storage (`filesDir/models/`). Open the **Models** tab in Voicely and tap **Download** / **Get**. Tap **Edit** on the device spec strip or the language pill to open **Model Setup** (RAM/CPU scan, bounded compute benchmark, and 99-language search).

### Verified Model Catalog

| Tier | Model | File | Verified Size | Format | Status |
|---|---|---|---|---|---|
| `LIGHT` | Whisper Base | `ggml-base-q5_1.bin` | **59.7 MB** (`60 MB`) | GGML Q5_1 | Downloadable & Runnable |
| `BALANCED` | Whisper Small | `ggml-small-q5_1.bin` | **190.1 MB** (`190 MB`) | GGML Q5_1 | Downloadable & Runnable |
| `HEAVY` | Large v3 Turbo | `ggml-large-v3-turbo-q5_0.bin` | **574.0 MB** (`574 MB`) | GGML Q5_0 | Downloadable & Runnable |
| Variation | Whisper Tiny | `ggml-tiny-q5_1.bin` | **32.2 MB** (`32 MB`) | GGML Q5_1 | Downloadable & Runnable |
| Variation | Whisper Medium | `ggml-medium-q5_0.bin` | **539.2 MB** (`539 MB`) | GGML Q5_0 | Downloadable & Runnable |
| Variation | SenseVoice Small | — | 158 MB | ONNX Int8 | Unavailable (ONNX runtime not bundled) |
| Variation | Parakeet TDT 0.6B | — | 640 MB | ONNX Int8 | Unavailable (ONNX runtime not bundled) |

*Note: Exact Hugging Face byte sizes differ slightly from the static design mockup (for example, `ggml-large-v3-turbo-q5_0.bin` is 574.0 MB rather than 466 MB). Voicely displays accurate verified sizes so download progress and storage checks match actual transfers.*

---

## Voice Keyboard Activation Instructions

1. Install **Voicely** and download at least one Whisper model in the **Models** tab.
2. Open the **Record** tab and grant **Microphone** permission once.
3. On your Android device, go to **Settings → System → Keyboard → On-screen keyboard** (wording varies slightly by OEM).
4. Enable **Voicely Voice Keyboard**.
5. Focus any text input field (messaging, notes, email, etc.).
6. Tap the keyboard switcher icon (bottom bar) or **Switch Keyboard** on your current keyboard, and select **Voicely Voice Keyboard**.
7. Tap the Signal Red microphone orb to dictate. Use **.,?!** to reveal punctuation keys, **123** for the numeric/symbol keypad, **Space**, hold-to-repeat **Delete**, **Done**, and **Switch Keyboard** to return to another IME.

---

## Privacy & Offline Guarantees

- **No accounts, no analytics, no cloud transcription, and no telemetry**
- `INTERNET` permission is used solely for user-initiated GGML model downloads from `https://huggingface.co/ggerganov/whisper.cpp/`
- `android:usesCleartextTraffic="false"` and `android:allowBackup="false"`
- Microphone capture stops automatically when the app moves to the background or when the IME closes
- Voice dictation pauses automatically inside password and PIN fields (`EditorInfo.inputType`)

---

## Automated Verification Results

Run via `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug` (AGP `8.13.2`, Kotlin `2.3.21`, Gradle `8.13`):

- **Build**: `assembleDebug` succeeded — `app/build/outputs/apk/debug/app-debug.apk` (**18.00 MB**, includes `lib/arm64-v8a/libwhisper.so`, `libc++_shared.so`, and all 5 bundled `.ttf` fonts)
- **Unit Tests**: **15 / 15 passed** (`0` failures, `0` errors)
  - `WavFileWriterTest` (1 test)
  - `WaveformAnalyzerTest` (2 tests)
  - `DeviceProfilerTest` (3 tests)
  - `ModelCatalogTest` (2 tests)
  - `WhisperLanguagesTest` (2 tests)
  - `LiveDictationCoordinatorTest` (2 tests)
  - `SensitiveFieldDetectorTest` (2 tests)
  - `NotesViewModelTest` (1 test)
- **Android Lint**: **0 errors** across all 6 modules (`:core:audio`, `:core:data`, `:core:models`, `:core:whisper`: 0 warnings; `:core:design`: 2 minor `ModifierParameter` warnings; `:app`: non-blocking dependency update hints)

---

## Known Limitations & Hardware Verification

1. **Native ABI (`arm64-v8a` only)**: The bundled `dev.ffmpegkit-maintained:whisper-android:1.0.0` AAR includes `libwhisper.so` for `arm64-v8a`. Non-ARM64 devices and `x86_64` emulators can browse all screens, manage notes, and test UI states, while transcription gracefully reports the unsupported ABI instead of crashing.
2. **ONNX Catalog Engines**: `SenseVoice Small` and `Parakeet TDT 0.6B` require a separate ONNX runtime (such as `sherpa-onnx`) and are clearly labeled **Unavailable** with an explanation dialog.
3. **Partial Transcript Cadence**: `whisper-android:1.0.0` transcribes WAV files rather than exposing a per-token native streaming callback. Live partial text is produced via speech-energy-gated sliding-window snapshots (~3 seconds) followed by a full final pass when recording stops.
4. **Device Testing**: No physical Android device or AVD emulator was connected in the build environment; live microphone capture, IME insertion across third-party apps, and Whisper inference throughput should be manually verified on an `arm64-v8a` Android phone.
