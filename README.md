# Nova Wallet

A modern Android digital wallet app built with **Jetpack Compose** and **Material 3** — designed to feel like a real fintech product, with animated insights, offline-safe data, and a clean MVVM architecture.

![Android](https://img.shields.io/badge/Android-24%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Jetpack%20Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-0EA5E9)
![Storage](https://img.shields.io/badge/Storage-Room%20(SQLite)-6C5CE7)

## Screenshots

| Landing | Dashboard | Activity & Insights | Payments |
|:---:|:---:|:---:|:---:|
| <img src="screenshots/landing%20page.jpg" alt="Landing screen" width="220"/> | <img src="screenshots/home%20page.jpg" alt="Dashboard" width="220"/> | <img src="screenshots/home%20activity%20section.jpg" alt="Dashboard activity and insights" width="220"/> | <img src="screenshots/payments%20screen.jpg" alt="Payments screen" width="220"/> |

| Received | My Cards | Profile |
|:---:|:---:|:---:|
| <img src="screenshots/recived%20screen.jpg" alt="Received screen" width="220"/> | <img src="screenshots/carts%20screen.jpg" alt="Cards screen" width="220"/> | <img src="screenshots/profile%20page.jpg" alt="Profile screen" width="220"/> |

## Highlights

- **Premium dark/light fintech UI** — custom Material 3 color system, gradient cards, and polished typography.
- **Animated dashboard** — rolling balance counter, animated cash-flow line chart, springy weekly spending bars, and category breakdown.
- **Real-feel transaction data** — deterministic, realistic seed data (salaries, merchants, peer transfers, refunds) persisted locally in Room.
- **Works offline** — all wallet data is stored in SQLite; network images degrade gracefully with placeholders when there is no connectivity.
- **Smooth navigation** — bottom navigation with screen transitions (slide/fade) and a dedicated send-money flow.
- **Send money flow** — pick a contact, enter an amount/note, and persist a new transaction to the local database with a success animation.

## Screens & Use Cases

| Screen | Purpose |
|---|---|
| **Landing / Welcome** | Branded onboarding with staggered entrance animations and feature highlights. |
| **Dashboard** | Total balance, monthly income vs. spending, weekly cash-flow chart, daily spend bars, top categories, and recent activity. |
| **Payments** | Full sent-payment history with category filter chips and per-transaction status/details. |
| **Received** | Incoming transfers from people, with total received summary and contact avatars. |
| **My Cards** | Swipeable card carousel with gradient + photo textures, card details, and monthly spend overview. |
| **Send Money** | Interactive transfer flow (contact picker, amount validation against balance, note) that writes a transaction to Room. |
| **Profile** | User profile with network avatar, account stats, dark-theme toggle, and live online/offline indicator. |

## Architecture

The app follows a pragmatic **MVVM** structure with a single source of truth in Room.

```mermaid
flowchart LR
    UI[Compose Screens] --> VM[ViewModels]
    VM -->|StateFlow| UI
    VM --> REPO[WalletRepository]
    REPO --> DAO[WalletDao]
    DAO --> DB[(Room / SQLite)]
    UI --> IMG[Coil Image Loader]
    IMG --> NET[(Network Images)]
    IMG -. offline fallback .-> PH[Placeholder / Icon]
```

### Layers

- **UI (`ui/`)** — Jetpack Compose screens, reusable components, and Material 3 theme.
- **State (`ui/viewmodels/`)** — `ViewModel`s expose UI state as `StateFlow`; business-facing values (balance, stats, chart series, category totals) are derived from repository flows.
- **Data (`data/`)** — Room entities/DAO/database, seed generator, and a repository that mediates access and first-run seeding.
- **Utilities (`util/`)** — formatting helpers and a `ConnectivityManager`-backed connectivity observer (best-effort, no-crash).

## Project Structure

```text
app/src/main/java/com/example/walletapp/
├── MainActivity.kt                 # Edge-to-edge entry point, theme + app bootstrap
├── data/
│   ├── local/
│   │   ├── Entities.kt             # Transaction/Card/Profile Room entities
│   │   ├── WalletDao.kt            # Queries + reactive Flow streams
│   │   ├── WalletDatabase.kt       # Room database singleton
│   │   └── SeedData.kt             # Realistic deterministic seed data
│   └── repo/
│       └── WalletRepository.kt     # Data access + seeding + send-money action
├── ui/
│   ├── components/                 # Charts, transaction rows, category badges, network image
│   ├── nav/WalletNavGraph.kt       # Routes, bottom bar, transitions, FAB
│   ├── screens/
│   │   ├── landing/                # Welcome screen
│   │   ├── dashboard/              # Balance, charts, stats, recent activity
│   │   ├── payments/               # Sent history + filters
│   │   ├── received/               # Incoming transfers
│   │   ├── cards/                  # Card carousel
│   │   ├── send/                   # Send money flow
│   │   └── profile/                # Profile + settings + connectivity status
│   ├── theme/                      # Color, Type, Theme (Material 3)
│   └── viewmodels/ViewModels.kt    # Screen ViewModels + factory
└── util/
    ├── Connectivity.kt             # Offline/online state observer
    └── Format.kt                   # Money/date formatting
```

## Data Model

| Entity | Key fields | Notes |
|---|---|---|
| `transactions` | title, subtitle, category, amount (cents), type (`SENT`/`RECEIVED`), timestamp, avatarUrl, status | Drives dashboard, payments, received, and charts. |
| `cards` | holder, last4, expiry, network, themeIndex, monthly limit | Displayed in the card carousel. |
| `profile` | name, email, phone, avatarUrl, memberSince, city | Single-row profile used across the app. |

> Amounts are stored as integer cents (`Long`) to avoid floating-point rounding issues.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3, Compose Navigation
- **Architecture:** MVVM, Kotlin Coroutines, `StateFlow`
- **Persistence:** Room (SQLite)
- **Images:** Coil (async loading with crossfade + offline-safe fallbacks)
- **Charts:** Custom Canvas-based animated line/bar charts (no chart library dependency)
- **Build:** Gradle (Kotlin DSL), KSP, AGP 9.x

## Offline & Network Behavior

- The app **does not depend on the network** for core functionality — transactions, cards, and profile are local Room data.
- Remote avatar/card texture images are loaded via Coil; when offline or a request fails, the UI falls back to themed placeholders/icons (no crashes).
- The profile screen surfaces the current connectivity state (`Online` / `Offline · cached data`) using a lightweight `ConnectivityManager` observer.

## Getting Started

### Prerequisites

- Android Studio (recent) or Android SDK + JDK 17+
- Android SDK platform matching the project `compileSdk`

### Build & Run

```bash
# Build a debug APK
./gradlew assembleDebug

# Install on a connected device/emulator
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Or open the project in Android Studio and run the `app` configuration on a device/emulator (API 24+).

## Design Notes

- **Material 3 first:** color roles, surfaces, and components follow Material 3 conventions with a custom fintech palette.
- **Motion with purpose:** navigation transitions, chart draw animations, springy bars, and staggered landing elements add clarity and polish without blocking interaction.
- **Single source of truth:** balance and insights are computed from persisted transactions, so UI stays consistent after actions like sending money.

