# Shimeji

An anti-phone-usage Android app. The more you use your phone, the more pixel-art cats invade your screen. Put it down and they leave.

## How It Works

- Cats appear as overlays on top of all your apps
- +1 cat every few seconds while the screen is on
- Cats are removed proportionally when you put the phone down
- When you unlock your phone, cats are sleeping — tap to wake them
- Cats walk, sleep, paw, meow, hiss, drool, yawn, lick, and itch

## Screenshots

*Coming soon*

## Features

- **13 cat breeds** with runtime palette swapping (one sprite set, infinite colors)
- **8-direction movement** with 52 unique animations
- **Behavior FSM** — cats walk, stop, perform random idle actions, rest at screen edges
- **Collision avoidance** — cats push away from each other
- **Screen time tracking** — daily total, hourly breakdown, per-app usage
- **Daily goal** with progress ring and streak tracking
- **4-tab UI** — Home, Stats, Cats collection, Settings
- **Persistent settings** via DataStore
- **Paywall** (dummy) — ready for RevenueCat integration

## Tech Stack

- Kotlin + Jetpack Compose + Material 3
- Android WindowManager overlay with custom Canvas rendering
- 60fps sprite animation engine with nearest-neighbor scaling
- UsageStatsManager for screen time data
- Jetpack Navigation Compose
- DataStore Preferences

## Building

Open in Android Studio and run on an emulator or device (min SDK 24).

Requires permissions:
- **Overlay** (draw over other apps)
- **Usage Access** (screen time stats)

## Project Structure

```
app/src/main/java/com/example/myapplication/
├── MainActivity.kt
├── data/
│   ├── billing/ProManager.kt
│   ├── preferences/UserPreferences.kt
│   ├── AppUsage.kt, HourSlot.kt, ScreenTimeRepository.kt
├── overlay/
│   ├── CatAnimations.kt       # Sprite loader with breed recoloring
│   ├── CatOverlayView.kt      # Canvas renderer + behavior FSM
│   ├── CatPalette.kt          # 13 breed color definitions
│   ├── CatState.kt            # Per-cat state + direction enums
│   └── SpriteSheet.kt         # PNG strip loader + palette swap
├── service/
│   └── OverlayService.kt      # Foreground service, screen on/off
└── ui/
    ├── components/             # PaywallSheet, SpriteAnimation
    ├── navigation/             # Bottom nav + NavHost
    ├── screens/                # Home, Stats, Cats, Settings
    └── theme/                  # Colors, Theme, Typography
```

## License

All rights reserved.
