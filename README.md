# Carte Lunghe

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![Platform: Android](https://img.shields.io/badge/Platform-Android-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com)
[![AI-Assisted](https://img.shields.io/badge/Development-AI--Assisted-8A2BE2.svg)](#license)

An offline Android card game (Kotlin & Jetpack Compose) bringing the traditional **62-card Bolognese Tarocchino** to smartphone landscape in a warm walnut-wood table setting.

Inspired by the historic game championed in Bologna by Francesco Guccini, *Carte Lunghe* follows authentic Bolognese card order, partnership trick-taking rules, and official scoring.

## Screenshots

<p align="center">
  <img src="docs/screenshots/carte_lunghe_gameplay.png" alt="Gameplay" width="48%" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/carte_lunghe_modes.png" alt="Mode Picker" width="48%" />
</p>

## Game Modes

Both modes follow the **exact same official Bolognese rules and scoring** (pair-counting `87 + 6 = 93`, *Matto* 1-card exchange, contingent dealer *monte*, *Cricche*/*Criccone*/*Sequenze*, and rounding each deal total to the nearest `5`):

- **Quattro Scartate**: Classic 4-deal partnership match (one deal per dealer, counter-clockwise). Highest rounded total wins.
- **Ottocento**: Traditional Bolognese race to **800 points**, including immediate win on initial declaration (*chiusura sull'accuso*) in counter-clockwise turn order.

## Key Features

- **Authentic 62-Card Bolognese Deck**:
  - 4 suits × 10 cards (Red suits: *Re > Regina > Cavallo > Fante > Asso > 6–10*; Black suits: *Re > Regina > Cavallo > Fante > 10–6 > Asso*).
  - 22 Trionfi (*Angelo > Mondo > Sole > Luna > 16–5 > 4 Mori* of equal rank where the **last** played wins the tie *> Bégato*, plus the special *Matto* visually separated on the left).
  - Printed numerals appear **only** on Trionfi `5–16`.
- **Two Vector Card Styles (0 KB extra assets)**:
  - **Mamluk / Bolognese**: Stylized Topkapi-inspired emblems with **long, straight, smooth ceremonial batons (*Bastoni lisci*)**, curved scimitar *Spade*, gilded chalice *Coppe*, and dinar medallion *Denari*.
  - **French+**: Classic French suits (`♥ ♦ ♠ ♣`) with bold color-coded French-Tarot-style bottom name banners. Switchable anytime during play via the top-right toggle regardless of difficulty.
  - Designed for **smartphone landscape `2:1` cards** with always-visible left-aligned stacked corner indices and mini suit emblems.
- **Official Rules & Scoring**:
  - **Pair counting (`87 + 6 = 93`)**: 20 special honors (`Angelo/Mondo/Bégato/Matto/4 Re = 5`, `Regine = 4`, `Cavalli = 3`, `Fanti = 2`) paired with *cartacce* + 22 remaining *cartacce* (`11 pts`) = **`87` pts** + **`+6`** last trick = **`93` pts**, rounded to the nearest `5`.
  - **Scambio del Matto**: *Matto* stays with its owner, who owes 1 *cartaccia* if the opposing team won the trick.
  - **Dealer's *monte*** (*scartata*): Protects the 4 *Re* and 4 *Tarocchi*; awarded to the dealer's team only if they win at least 1 trick (*cappotto* hands it to opponents).
  - **Cricche, Criccone & Sequenze**: Hand declarations before trick 1 and captured trick combinations (*Cricche* `18/36, 17/34, 14/28, 13/26, 12/24`, doubled with 3+; *Sequenze* `10` for 3, `+5` each extra, doubled with 3+), with *Bégato* and *Matto* as *contatori* that substitute and boost valid *Sequenze* (while counting naturally in the *Tarocchi* *cricca*).
- **Multi-Level Bot AI**:
  - **Easy**: Casual play.
  - **Medium**: Partner-aware strategy with remaining-trump counting.
  - **Hard**: Lookahead simulation respecting known void suits and real pair-counting weights.
  - **Mixed**: Randomized distinct difficulty assigned to each AI seat every match.
- **Realistic Dealing & On-Demand Auto Move**: `SecureRandom` Fisher-Yates shuffle, interactive player deck cut, animated counter-clockwise dealing in traditional **packets of 5** with **Skip**, selectable table pace (*Calm / Normal / Fast*), and an on-demand **Auto Move** button during your turn.
- **Warm Tabletop Atmosphere & Offline Audio**: Procedural walnut wood table, synthesized PCM audio with mute toggle, full **EN / FR / IT** interface, and a 62-card **Card Atlas** + official **Accademia del Tarocchino Bolognese** link inside the Rules & History modal.
- **Secret Table Peek**: Tap the top-left card emblem **5 times** to inspect all seats' hands, assigned bot difficulties, and the deck's **SHA-256** audit fingerprint.

## Historical Notes

The Bolognese Tarocchino pack was shortened from 78 to 62 cards by removing numerals `2`, `3`, `4`, and `5` in each suit. In 1725 the four **Mori** (Moors) replaced the four Popes, and numerals `5–16` along with double-ended artwork appeared in the late 18th century.

## Building

Requirements: JDK 17+ and Android SDK (API 24–37).

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew :app:testDebugUnitTest
```

## Privacy

- **100% offline**: Requests **no** Android permissions (not even `INTERNET`).
- No analytics, ads, trackers, or user accounts.

## License

This project is licensed under the **GNU General Public License v3.0 (GPLv3)** — see the [GNU GPL v3](https://www.gnu.org/licenses/gpl-3.0) terms for details.
