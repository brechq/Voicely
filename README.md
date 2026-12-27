<div align="center">

<img src="assets/icons/voicely-icon-512.png" alt="Voicely App Icon" width="112" />

<h1>Voicely</h1>

<p><strong>On-device offline voice-to-text for Android.</strong></p>

<p>
  <a href="https://voicely-six.vercel.app">
    <img src="https://img.shields.io/badge/demo-live%20on%20Vercel-141211?style=flat-square&labelColor=57534E" alt="Live Demo on Vercel" />
  </a>
  <a href="https://github.com/brechq/Voicely/releases/latest">
    <img src="https://img.shields.io/github/v/release/brechq/Voicely?style=flat-square&label=release&color=141211&labelColor=57534E" alt="Latest Release" />
  </a>
  <a href="https://github.com/brechq/Voicely/releases/download/v1.0.1/Voicely-v1.0.1-debug.apk">
    <img src="https://img.shields.io/badge/APK-v1.0.1%20%C2%B7%2018%20MB-DC2626?style=flat-square&labelColor=141211" alt="Download APK" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/license-Apache--2.0-57534E?style=flat-square&labelColor=141211" alt="License Apache-2.0" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-57534E?style=flat-square&labelColor=141211" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/engine-whisper.cpp%20(arm64)-57534E?style=flat-square&labelColor=141211" alt="whisper.cpp arm64" />
  <a href="https://sociabuzz.com/brechq/tribe">
    <img src="https://img.shields.io/badge/support-SociaBuzz-141211?style=flat-square&labelColor=57534E" alt="Support on SociaBuzz" />
  </a>
</p>

<p>
  <a href="https://voicely-six.vercel.app">Live Demo</a> &nbsp;·&nbsp;
  <a href="#interface">Interface</a> &nbsp;·&nbsp;
  <a href="#features">Features</a> &nbsp;·&nbsp;
  <a href="#models">Models</a> &nbsp;·&nbsp;
  <a href="#voice-keyboard">Voice Keyboard</a> &nbsp;·&nbsp;
  <a href="#architecture">Architecture</a> &nbsp;·&nbsp;
  <a href="#install--build">Build</a> &nbsp;·&nbsp;
  <a href="#developer">Developer</a>
</p>

</div>

---

## Interface

<div align="center">
  <img src="design/references/voicely-interface-overview.png" alt="Voicely Interface Overview — Live Dictation, Voice Keyboard IME, Model Setup, Local Models, and Developer screens" width="100%" />
</div>

<br />

| Screen | Role | Highlights |
| :--- | :--- | :--- |
| **01 · Live Dictation** | Primary recording surface | Live transcript card with partial preview, 28-bar waveform, timer, `Copy`, `Save Note`, `Clear`, audio import, and language selector |
| **02 · Voice Keyboard (IME)** | Android system keyboard | Obsidian `#141211` panel, model badge, collapsible `.,?!` strip, 22-bar waveform, Signal Red mic orb, `123` keypad, `Space`, `Delete`, `Done`, `Switch Keyboard` |
| **03 · Model Setup** | Hardware & language setup | Real RAM/CPU detection, bounded compute benchmark, `Re-scan`, `Multilingual (Auto)`, searchable 99-language picker, and quick chips |
| **04 · Local Models** | On-device model manager | Recommended tiers (`LIGHT`, `BALANCED`, `HEAVY`), extra catalog variations, streaming download progress, cancellation, selection, and removal |
| **05 · Developer & Support** | About & open source | `brechq` profile, **Support on SociaBuzz** action, and **View on GitHub** (`Apache-2.0`) |

---

## Features

<table>
  <tr>
    <td width="50%" valign="top">
      <strong>Live Dictation</strong><br />
      Captures 16 kHz mono PCM16 audio via <code>AudioRecord</code>, updates speech-gated partial previews every ~3 seconds, and runs a full final Whisper pass on stop.
    </td>
    <td width="50%" valign="top">
      <strong>Offline Audio Import</strong><br />
      Decodes <code>WAV</code>, <code>MP3</code>, <code>M4A</code>, <code>AAC</code>, <code>OGG</code>, and <code>FLAC</code> via Android SAF + <code>MediaExtractor</code> / <code>MediaCodec</code>, resampled locally to 16 kHz mono WAV.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <strong>System Voice Keyboard</strong><br />
      Built with <code>InputMethodService</code> + Jetpack Compose. Inserts partial composing text and finalized transcripts into any focused input field. Pauses automatically on password/PIN fields.
    </td>
    <td width="50%" valign="top">
      <strong>Local Notes Manager</strong><br />
      Persists saved transcripts in Room with creation timestamps, language/model metadata, live search, edit modal sheet, one-tap copy, and delete confirmation.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <strong>Device Benchmark &amp; 99 Languages</strong><br />
      Profiles RAM, CPU cores, and ABI with a bounded FP32 matrix benchmark. Supports <code>Multilingual (Auto)</code> and searchable selection across all 99 Whisper languages.
    </td>
    <td width="50%" valign="top">
      <strong>Offline &amp; Private by Design</strong><br />
      No accounts, no cloud transcription, no telemetry, <code>usesCleartextTraffic="false"</code>, and <code>allowBackup="false"</code>. Network access is used solely for user-initiated model downloads.
    </td>
  </tr>
</table>

---

## Models

Models are **not** bundled inside the APK. When you tap **Download** or **Get** in the **Models** tab, quantized GGML weights are streamed directly from [`ggerganov/whisper.cpp`](https://huggingface.co/ggerganov/whisper.cpp) on Hugging Face into app-private storage (`filesDir/models/`).

| Tier | Model | Artifact | Verified Size | Format | Status |
| :--- | :--- | :--- | :---: | :---: | :--- |
| `LIGHT` | **Whisper Base** | `ggml-base-q5_1.bin` | `59.7 MB` | GGML Q5_1 | Downloadable & Runnable |
| `BALANCED` | **Whisper Small** | `ggml-small-q5_1.bin` | `190.1 MB` | GGML Q5_1 | Downloadable & Runnable |
| `HEAVY` | **Large v3 Turbo** | `ggml-large-v3-turbo-q5_0.bin` | `574.0 MB` | GGML Q5_0 | Downloadable & Runnable |
| Variation | **Whisper Tiny** | `ggml-tiny-q5_1.bin` | `32.2 MB` | GGML Q5_1 | Downloadable & Runnable |
| Variation | **Whisper Medium** | `ggml-medium-q5_0.bin` | `539.2 MB` | GGML Q5_0 | Downloadable & Runnable |
| Variation | SenseVoice Small | — | `158 MB` | ONNX Int8 | Unavailable (requires ONNX runtime) |
| Variation | Parakeet TDT 0.6B | — | `640 MB` | ONNX Int8 | Unavailable (requires ONNX runtime) |

<sub>Actual Hugging Face byte sizes are displayed in-app (for example, <code>ggml-large-v3-turbo-q5_0.bin</code> is 574.0 MB) so download progress and storage checks match actual bytes transferred.</sub>

---

## Voice Keyboard

1. Install **Voicely** and download at least one Whisper model from the **Models** tab.
2. Open the **Record** tab once and grant **Microphone** permission.
3. Navigate to **Settings → System → Keyboard → On-screen keyboard** (labels vary by OEM) and enable **Voicely Voice Keyboard**.
4. Focus any text input field, open the system keyboard switcher, and choose **Voicely Voice Keyboard**.
5. Tap the Signal Red mic orb to dictate. Toggle **`.,?!`** for punctuation, **`123`** for numbers/symbols, hold **Delete** to repeat, tap **Done** to trigger the editor action, or tap **Switch Keyboard** to return to another IME.

---

## Architecture

```mermaid
graph TD
    App[":app · Screens, Navigation, ViewModels, IME Service"]
    Design[":core:design · Tokens, Bundled Fonts, Icons, Components"]
    Data[":core:data · Room Notes DB & Preferences DataStore"]
    Audio[":core:audio · AudioRecord, RMS, WAV Writer, MediaCodec Import"]
    Whisper[":core:whisper · WhisperAndroidEngine & LiveDictationCoordinator"]
    Models[":core:models · Catalog, 99 Languages, Profiler, OkHttp Downloader"]

    App --> Design
    App --> Data
    App --> Audio
    App --> Whisper
    App --> Models
    Whisper --> Audio
    Whisper --> Models
```

| Module | Purpose |
| :--- | :--- |
| `:app` | `MainActivity`, 4-tab `NavHost` (`Record`, `Notes`, `Models`, `About`), `ModelSetup`, `VoicelyInputMethodService`, adaptive launcher icons |
| `:core:design` | Colors, bundled `Inter` & `Cascadia Mono` TTFs, 5-size typography, spacing/radius tokens, stroke `ImageVector` icons, reusable UI components |
| `:core:data` | Room database (`NoteEntity`, `NoteDao`, `NotesRepository`) and Preferences DataStore (`PreferencesRepository`) |
| `:core:audio` | `MicrophoneRecorder`, `WaveformAnalyzer`, `WavFileWriter`, and offline `AudioFileImporter` |
| `:core:models` | `ModelCatalog`, `WhisperLanguages` (99 languages + `auto`), `DeviceProfiler`, and `ModelManager` |
| `:core:whisper` | ABI-guarded `dev.ffmpegkit-maintained:whisper-android:1.0.0` wrapper and speech-gated partial/final transcription coordinator |

---

## Design System

Tactile Swiss-editorial voice utility — flat hairline borders, rounded cards, clean stroke icons, zero gradients, zero neon glows, and zero decorative emojis. Full specification in [`design/source/voicely-DESIGN.md`](design/source/voicely-DESIGN.md).

| Token | Hex | Role |
| :--- | :---: | :--- |
| Stone Canvas | `#F5F5F4` | Primary light app background |
| Card Surface | `#FFFFFF` | Cards, transcript sheet, bottom navigation |
| Tonal Surface | `#EFECE9` | Chips, spec strip, subtle tonal actions |
| Obsidian | `#141211` | Voice keyboard (IME), app icon, primary CTAs |
| Primary Ink | `#0C0A09` | Headings, body text, selected card stroke |
| Muted Stone | `#57534E` | Secondary metadata and inactive tabs |
| Signal Red | `#DC2626` | Recording orb, active waveform, active tab indicator |

Typography: bundled offline SIL OFL **Inter** (`400`, `500`, `600`) for UI and **Cascadia Mono** (`400`, `600`) for timestamps, tier badges, and technical metadata.

---

## Install & Build

### Download APK
Grab the latest prebuilt APK from [**GitHub Releases (`v1.0.1`)**](https://github.com/brechq/Voicely/releases/latest) (requires an `arm64-v8a` Android 8.0+ device for native Whisper inference).

### Build from Source
**Prerequisites**: Android Studio (latest stable) or JDK 17–21 with Android SDK Platform 36 and Build-Tools 35/36. No NDK required.

```bash
# Clone the repository
git clone https://github.com/brechq/Voicely.git
cd Voicely

# Assemble debug APK (app/build/outputs/apk/debug/app-debug.apk)
./gradlew assembleDebug

# Run all JVM unit tests
./gradlew testDebugUnitTest

# Run Android Lint across all modules
./gradlew lintDebug
```

<sub>On Windows PowerShell, use <code>.\gradlew.bat</code> in place of <code>./gradlew</code>.</sub>

---

<details>
<summary><strong>Verification Results &amp; Known Limitations</strong></summary>

### Automated Verification (`v1.0.1`)
- **Build**: `assembleDebug` — `BUILD SUCCESSFUL` (`18.00 MB`, includes `lib/arm64-v8a/libwhisper.so`, `libc++_shared.so`, and all 5 bundled `.ttf` fonts)
- **Unit Tests**: **15 / 15 passed** across 8 suites (`WavFileWriterTest`, `WaveformAnalyzerTest`, `DeviceProfilerTest`, `ModelCatalogTest`, `WhisperLanguagesTest`, `LiveDictationCoordinatorTest`, `SensitiveFieldDetectorTest`, `NotesViewModelTest`)
- **Android Lint**: **0 errors** across all 6 modules

### Known Limitations
1. **`arm64-v8a` native runtime**: `dev.ffmpegkit-maintained:whisper-android:1.0.0` ships `libwhisper.so` for `arm64-v8a` only. Non-ARM64 devices and `x86_64` emulators gracefully display an unsupported-ABI notice rather than crashing.
2. **ONNX catalog entries**: `SenseVoice Small` and `Parakeet TDT 0.6B` require a separate ONNX runtime (such as `sherpa-onnx`) and are clearly labeled *Unavailable*.
3. **Partial transcript cadence**: Live partial text uses periodic speech-gated snapshots (~3s) followed by a full final pass on stop because `whisper-android:1.0.0` transcribes WAV files rather than exposing a per-token streaming callback.
4. **Manual hardware testing**: Verify live microphone capture and third-party IME insertion on a physical `arm64-v8a` Android phone.

</details>

---

## Developer

<table>
  <tr>
    <td width="84" align="center">
      <img src="assets/images/dev-pfp.jpg" alt="brechq avatar" width="64" height="64" />
    </td>
    <td>
      <strong>brechq</strong> (<code>@brechq</code>) · Android Developer<br />
      Voicely is free and open source under the <a href="LICENSE">Apache-2.0 License</a>.<br />
      <a href="https://sociabuzz.com/brechq/tribe">Support on SociaBuzz</a> &nbsp;·&nbsp;
      <a href="CHANGELOG.md">Changelog</a> &nbsp;·&nbsp;
      <a href="THIRD_PARTY_LICENSES.md">Third-Party Licenses</a>
    </td>
  </tr>
</table>
