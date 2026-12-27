# Third-Party Licenses & Attributions

Voicely is licensed under the **Apache License 2.0** (see [LICENSE](LICENSE)). The following third-party libraries and bundled font assets are used under their respective licenses:

## Bundled Font Assets

| Asset | Files | Author / Copyright | License |
|---|---|---|---|
| **Inter** (v4.1) | `core/design/src/main/res/font/inter_*.ttf` | Rasmus Andersson & The Inter Project Authors | [SIL Open Font License 1.1](https://openfontlicense.org/) |
| **Cascadia Mono** (v2407.24) | `core/design/src/main/res/font/cascadia_mono_*.ttf` | Microsoft Corporation | [SIL Open Font License 1.1](https://openfontlicense.org/) |

## On-Device Inference Runtime & Libraries

| Dependency | Artifact | License |
|---|---|---|
| **whisper-android** (`whisper.cpp` prebuilt AAR) | `dev.ffmpegkit-maintained:whisper-android:1.0.0` | MIT License |
| **AndroidX Core, Activity, Navigation, Lifecycle, SavedState** | `androidx.*` | Apache License 2.0 |
| **Jetpack Compose & Material 3** | `androidx.compose.*` (`compose-bom:2026.03.01`) | Apache License 2.0 |
| **AndroidX Room** | `androidx.room:*:2.8.5` | Apache License 2.0 |
| **AndroidX DataStore Preferences** | `androidx.datastore:datastore-preferences:1.2.1` | Apache License 2.0 |
| **Kotlin & Kotlinx Coroutines** | `org.jetbrains.kotlin*` | Apache License 2.0 |
| **OkHttp** | `com.squareup.okhttp3:okhttp:4.12.0` | Apache License 2.0 |

## Downloadable Models (Fetched on User Action Only)

Voicely does **not** bundle speech model weights inside the APK. When the user initiates a download, quantized GGML Whisper weights are fetched directly from [`ggerganov/whisper.cpp`](https://huggingface.co/ggerganov/whisper.cpp) on Hugging Face (derived from OpenAI Whisper, **MIT License**).
