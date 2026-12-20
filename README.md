# Carte Lunghe

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![Platform: Android](https://img.shields.io/badge/Platform-Android-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com)
[![AI-Assisted](https://img.shields.io/badge/Development-AI--Assisted-8A2BE2.svg)](#license)

An offline Android card game (Kotlin & Jetpack Compose) bringing the traditional **62-card Bolognese Tarocchino** to life in a warm walnut-wood osteria setting.

Inspired by the historic game championed in Bologna by Francesco Guccini, *Carte Lunghe* follows authentic Bolognese card order, partnership trick-taking rules, and historical card design.

## Game Modes

- **Quattro Scartate**: Classic 4-deal partnership match (one deal per dealer, counter-clockwise). Highest total score wins.
- **Ottocento**: Traditional Bolognese race to **800 points** (with automatic tiebreaker deal if tied).

## Key Features

- **Authentic 62-Card Bolognese Deck**:
  - 4 suits × 10 cards (Red suits: *Re > Regina > Cavallo > Fante > Asso > 6–10*; Black suits: *Re > Regina > Cavallo > Fante > 10–6 > Asso*).
  - 22 Trionfi (*Angelo > Mondo > Sole > Luna > 16–5 > 4 Mori* of equal rank where the first played wins the tie *> Bégato*, plus the special *Matto*).
  - Printed numerals appear **only** on Trionfi `5–16`, leaving *Bégato*, the four *Mori*, *Luna*, *Sole*, *Mondo*, *Angelo*, and *Matto* unnumbered.
- **Multi-Level Bot AI**:
  - **Easy**: Casual heuristic play.
  - **Medium**: Partner-aware strategy with remaining-trump counting.
  - **Hard (MC)**: Monte Carlo determinization with void-suit tracking, unbiased random sampling, and shared sample evaluation (CRN).
  - **Mixed**: Randomized distinct difficulty assigned to each AI seat every match.
- **Realistic Dealing & Table Pace**: `SecureRandom` Fisher-Yates shuffle, traditional player deck cut, animated counter-clockwise dealing with a **Skip** button, and selectable table pace (*Calm / Osteria / Fast*).
- **On-Demand Auto Move**: Ask the Monte Carlo Hard AI for a suggested/automatic cut, discard, or card play whenever you are unsure.
- **Osteria Atmosphere & Offline Audio**: Procedural walnut wood table, tall narrow ivory cards (*carte lunghe*), synthesized PCM audio (zero external audio files) with mute toggle, and toggleable ***Sapore d'osteria*** Bolognese speech bubbles with localized subtitles.
- **Languages**: Full **EN / FR / IT** interface selected on the opening screen, plus long-press card gloss tooltips.
- **Landscape & TV Friendly**: Forced landscape layout, single-row suit-grouped hand (no horizontal scrolling), and a dedicated **Exit App** button with confirmation dialog.
- **Verification & Easter Egg**:
  - Built-in Debug & Auto-Play drawer verifying the **99-point invariant** (62 cards = `93` points + `6` last-trick bonus = `99` every deal).
  - Tap the top-left card emblem **5 times** to inspect all seats' hands, assigned bot difficulties, and the deck's **SHA-256** audit fingerprint.

## Historical Notes

The Bolognese Tarocchino pack was shortened from 78 to 62 cards by removing numerals `2`, `3`, `4`, and `5` in each suit. In 1725 the four **Mori** (Moors) replaced the four Popes, and numerals `5–16` along with double-ended artwork appeared in the late 18th century. Five traditional games share this deck: *Ottocento*, *Mattazza*, *Millone*, *Terziglio*, and *Centocinquanta*.

## Building

Requirements: JDK 17+ and Android SDK (API 24–37).

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew :app:testDebugUnitTest
```

Release builds read signing credentials from environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) and do not require any API keys or internet permissions.

## Privacy

- **100% offline**: The app requests **no** Android permissions (not even `INTERNET`).
- No analytics, ads, trackers, or user accounts.

## License

This project is licensed under the **GNU General Public License v3.0 (GPLv3)** — see the [GNU GPL v3](https://www.gnu.org/licenses/gpl-3.0) terms for details.
