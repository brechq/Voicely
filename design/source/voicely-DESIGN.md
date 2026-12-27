# Voicely — Design System (`DESIGN.md`)

> On-device, offline Whisper voice-to-text & voice keyboard Android application inspired by `23rd/Scrib`.

## 1. Visual Theme & Atmosphere
Tactile Swiss-editorial voice utility: warm stone paper surfaces, crisp hairline borders, obsidian hardware-inspired accents for the Voice Keyboard (IME) and launcher icon, and Signal Red reserved exclusively for live recording state and active navigation focus. Clean status chrome with zero fake status badges, zero green dots, zero gradients, no neon glows, and no decorative emojis.

## 2. Color Palette & Roles

| Token Name | Hex | Role |
|---|---|---|
| Draft Board Canvas | `#E7E5E4` | Design canvas / presentation backdrop |
| Stone Canvas | `#F5F5F4` | Primary light app background |
| Card Surface | `#FFFFFF` | Elevated cards, transcript sheet, bottom nav, composer |
| Tonal Surface | `#EFECE9` | Metric/tier chips, phone spec strip, subtle pill buttons |
| Obsidian Ink / IME | `#141211` | Master app icon, Voice Keyboard (IME), primary CTAs, selected options |
| Dark Key Surface | `#292524` | IME utility chips, `123`, `Space`, `Delete`, punctuation keys |
| Primary Ink (Light) | `#0C0A09` | Headings, transcript body, active card borders |
| Muted Stone (Light) | `#57534E` | Secondary metadata, timestamps, inactive tabs |
| Primary Ink (Dark) | `#FAFAF9` | Primary text & icon glyphs on dark surfaces |
| Muted Stone (Dark) | `#A8A29E` | Secondary labels on dark IME chrome |
| Signal Red | `#DC2626` | Recording CTA, live waveform bars, active nav indicator |
| Signal Red Dark Tint | `#F87171` | Listening status text on Obsidian IME (`#141211`) |
| Hairline (Light) | `#0C0A091A` | 1px inside card borders & dividers |
| Hairline (Dark) | `#FFFFFF1A` | Subtle hardware ring & dividers on dark surfaces |

## 3. Typography Rules
Strictly **2 families** and **5 sizes**, max weight **600**, zero italics.

- **UI & Display**: `Inter` (`400`, `500`, `600`)
- **Technical Metadata / Timestamps / Tiers**: `Cascadia Mono` (`400`, `500`)

| Role | Family | Size | Weight | Line Height |
|---|---|---|---|---|
| Screen / Section Title | `Inter` | `24px` | `600` | `28px` |
| Brand & Card Header | `Inter` | `18px` | `600` | `24px` |
| Transcript & Primary Body | `Inter` | `15px` | `400` / `600` | `20–24px` |
| Buttons, Mono Specs & Timers | `Inter` / `Cascadia Mono` | `13px` | `400`–`600` | `16–20px` |
| Captions, Tiers & Bottom Nav | `Inter` / `Cascadia Mono` | `11px` | `400` / `500` | `14–16px` |

## 4. Component Stylings
- **Device Frame**: Android Material 3 frame, `390 × 844px`, `cornerRadius: 28px`, `clip: true`, single neutral drop shadow (`#0C0A0918`, offset `[0, 12]`, blur `28`).
- **Status Bar**: Clean minimal `9:41` timestamp (`Inter 13`, weight `500`) + centered Android punch-hole camera cutout (`16×16px`, `#141211`). No fake `OFFLINE` labels or drawn battery outlines.
- **Content Cards**: `#FFFFFF`, `1px` inside `#0C0A091A` border, `cornerRadius: 16–20px`, `12–20px` padding. Selected/installed tier card uses `#0C0A09` `1px` stroke.
- **Tier Badges (`LIGHT`, `BALANCED`, `HEAVY`)**: Compact monospace tags (`cornerRadius: 4px`, `padding: [4, 8, 4, 8]`). Selected tier uses `#141211` / `#FAFAF9`; others use `#EFECE9` / `#57534E`.
- **Language Search & Picker**: `44px` search input (`Search 99 languages`), selectable `Multilingual (Auto)` obsidian card with checkmark, and pill-shaped quick language chips (`English`, `Bahasa Melayu`, `Indonesian`, `Japanese`, `Mandarin`, `Spanish`, `Arabic`, `Korean`, `+91 more`).
- **Primary Record / Mic Orb**: Circular pill (`10000px` radius), `#DC2626` fill (`72×72px` in-app, `64×64px` in IME).
- **Voice Keyboard (IME) Keys**: `48px` minimum height, `8px` gap, `#292524` surface (`#FAFAF9` for `Done`), `cornerRadius: 12px`, clean model chip (`Whisper Small`) without status dots.
- **Material 3 Bottom Navigation Bar**: `80px` height, `#FFFFFF`, `1px` top hairline, **4 equal tabs** (`Record`, `Notes`, `Models`, `About`) with `56×28px` active pill indicator (`#FEE2E2` fill, `#DC2626` icon & label) + `108×4px` Android gesture handle. No `Rules` tab.

## 5. Layout Principles
- **Spacing Grid**: Strict `4px` base (`4 / 8 / 12 / 16 / 20 / 24px`).
- **Corner Radius Scale**: `4 / 8 / 12 / 16 / 20 / 32px` and full pill (`10000px`).
- **Auto Layout First**: All multi-child UI frames use Auto Layout (`horizontal` / `vertical`). Only fixed geometric marks (app icon capsules) use explicit coordinates.
- **Transparent Containers**: Grouping frames must set `fill: "none"` explicitly so parent backgrounds show through cleanly.

## 6. Depth & Elevation
Flat hairline hierarchy across all UI surfaces. Elevation shadows appear **only** on top-level device mockups (`#0C0A0918`, `[0, 12]`, `28px` blur) — zero colored shadows, zero inner glows.

## 7. Do's and Don'ts
- **Do** measure phone specs (`RAM`, `CPU`, `SPEED`) first and recommend 3 clear tiers: **Light**, **Balanced**, and **Heavy**.
- **Do** let users pick **Multilingual (Auto)** or search across all 99 supported languages before downloading models.
- **Do** offer additional model variations (`Whisper Tiny`, `Whisper Medium`, `SenseVoice Small`, `Parakeet TDT 0.6B`).
- **Do** keep Signal Red (`#DC2626`) scoped to active recording states and navigation focus.
- **Don't** include `OFFLINE` badges, drawn battery glyphs, green status dots, or a `Rules` tab.
- **Don't** use gradients, glassmorphism, or dark-neon/purple palettes.
- **Don't** use emojis as UI icons; use clean stroke vector icons (`1.75–2px` rounded caps).
- **Don't** use hype copy ("AI-powered"), exclamation marks, or trailing periods on short UI labels.

## 8. App Screens (Page 1 — `App Interface`)
1. **01 / Live Dictation** — Clean `Voicely` top bar, live transcript card with partial preview + `Copy` / `Save Note` / `Clear`, 28-bar waveform card, tactile recording dock (`Import Audio`, `Stop`, `EN`), 3-tab bottom nav (`Record`, `Notes`, `Models`).
2. **02 / Voice Keyboard (IME)** — Host chat thread with live dictated composer above docked obsidian keyboard (`Whisper Small` chip without dot, punctuation keys, waveform & mic orb, `123`, `Space`, `Delete`, `Done`, `Switch Keyboard`).
3. **03 / Model Setup (Specs & Language)** — `Device Benchmark` (`8 GB` RAM, `8 Cores` CPU, `High` speed, `Re-scan`, plain-English benchmark explanation), `Spoken Language` picker (`Search 99 languages`, selected `Multilingual (Auto)`, quick language chips + `+91 more`, and `Not sure which to choose?` helper card), and `View 3 Matched Models` CTA.
4. **04 / Local Models (Tiers & Variations)** — Measured phone spec strip (`Edit`) + language filter pill, `New here? How models work` plain-English guide card, 3 matched tier cards (`LIGHT` Whisper Base — fastest replies / older phones, `BALANCED` Whisper Small — recommended, `HEAVY` Large v3 Turbo — most accurate), and `MORE VARIATIONS` catalog (`Whisper Tiny`, `Whisper Medium`, `SenseVoice Small`, `Parakeet TDT 0.6B`).
5. **05 / Developer & Support** — Developer profile card (`brechq` / `@brechq · Android Developer`, circular cat avatar `dev-pfp.jpg`), `Support on SociaBuzz` donation CTA (clickable prototype link to `https://sociabuzz.com/brechq/tribe`), and `Open Source` card with GitHub Octocat button labeled `GitHub · Coming soon`.

## 9. App Icon & Brand Mark Guide (Page 2 — `App Icon & Tokens`)
**Acoustic V Monogram** (`App Icon - Master 512`):
- `512 × 512px`, `cornerRadius: 112px`, Obsidian `#141211` background with subtle `2px` `#FFFFFF1A` inner hardware ring (`472×472`, `r=96`).
- 5 vertically aligned rounded waveform capsules (`w=36`, pill radius) forming an open V around a Signal Red (`#DC2626`) center apex bar and recording dot (`28×28px`).
- Variants included: **Light Adaptive (`160px`)**, **Android Circle (`160px`)**, **Themed Monochrome (`160px`)**, density previews (`96/64/48px`), and **Wordmark Lockup**.

## Quick Reference
- **FigCraft File**: `voicely-app-design.figcraft`
- **Exported Assets**: `voicely-assets/voicely-icon-512.png`, `voicely-assets/voicely-icon.svg`, `voicely-assets/voicely-interface-overview.png`, `voicely-assets/dev-pfp.jpg`
- **Audit Result**: `100.0 / 100` (`0` high, `0` medium, `1` intentional low border-opacity finding on the active `BALANCED` card outline across `524` nodes)
