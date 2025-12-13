# Digital Chok - Android App

## Overview
Digital Chok is a native Android application built with Kotlin, designed to connect daily wage earners with local customers in Nepal. It focuses on accessibility through a "Voice-First" design and low-bandwidth optimization.

## Tech Stack
- **Language:** Kotlin
- **Minimum SDK:** API 21 (Android 5.0 Lollipop) to cover older devices.
- **Architecture:** MVVM (Model-View-ViewModel)
- **UI:** Jetpack Compose (for modern, reactive UI) or XML (for legacy support if needed). *Note: This project uses XML layouts for broad compatibility in this initial scaffold.*
- **Local Database:** Room (SQLite abstraction) for offline caching.
- **Networking:** Retrofit.

## Project Structure
```
digital_chok/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/nepal/digitalchok/
│   │   │   │   ├── MainActivity.kt       # Entry point
│   │   │   │   ├── WorkerProfile.kt      # Data model
│   │   │   │   └── ...
│   │   │   ├── res/
│   │   │   │   ├── layout/               # XML UI definitions
│   │   │   │   └── values/               # Strings (Nepali/English), Colors
│   │   │   └── AndroidManifest.xml       # App permissions and components
│   └── build.gradle.kts                  # Module-level build config
├── settings.gradle.kts                   # Project-level settings
└── IMPACT_AND_VISION.md                  # Problem statement and goals
```

## Setup Instructions
1. **Prerequisites:**
   - Android Studio Hedgehog or later.
   - JDK 17.
2. **Open Project:**
   - Open Android Studio -> Open -> Select the `digital_chok` folder.
3. **Sync:**
   - Allow Gradle to sync dependencies.
4. **Run:**
   - Connect an Android device or start an Emulator.
   - Click "Run" (Green Play button).

## Key Features to Implement
1. **Voice Onboarding:** Record audio for name and skills.
2. **Map View:** Display workers on a map using Google Maps SDK or OpenStreetMap (Osmdroid).
3. **Offline Mode:** Cache worker data so the app works with spotty Ncell/NTC data.

## Development Guidelines
- **Language:** All code must be in Kotlin.
- **Comments:** extensive comments explaining the "Why" for junior developers.
- **Localization:** All strings must be in `strings.xml` to support switching between Nepali and English.
