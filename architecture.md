# Digital Chowk - Technical Architecture

## Architecture Overview

Digital Chowk is a **native Android application** built with Kotlin, designed as an offline-first platform connecting daily wage workers with local customers in Nepal.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                   Presentation Layer                        │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              Android Activities (Kotlin)             │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌────────────┐  │   │
│  │  │    Worker    │  │   Customer   │  │  Settings  │  │   │
│  │  │  Activities  │  │  Activities  │  │ Activities │  │   │
│  │  └──────────────┘  └──────────────┘  └────────────┘  │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌────────────┐  │   │
│  │  │    Voice     │  │   Profile    │  │   Review   │  │   │
│  │  │  Onboarding  │  │    Edit      │  │   Dialog   │  │   │
│  │  └──────────────┘  └──────────────┘  └────────────┘  │   │
│  └──────────────────────────────────────────────────────┘   │
│                     UI: XML Layouts                         │
└─────────────────────────────────────────────────────────────┘
                            ↕ Direct Access
┌─────────────────────────────────────────────────────────────┐
│                      Data Layer                             │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐       │
│  │   Worker     │  │   Review     │  │  Profile     │       │
│  │  Repository  │  │   Manager    │  │  Manager     │       │
│  └──────────────┘  └──────────────┘  └──────────────┘       │
│  ┌──────────────┐  ┌──────────────┐                         │
│  │ Preferences  │  │   Locale     │                         │
│  │   Manager    │  │   Helper     │                         │
│  └──────────────┘  └──────────────┘                         │
└─────────────────────────────────────────────────────────────┘
                            ↕ JSON Serialization
┌─────────────────────────────────────────────────────────────┐
│                   Local Persistence                         │
│  ┌──────────────────────────────────────────────────────┐   │
│  │           SharedPreferences + Gson                   │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌────────────┐  │   │
│  │  │   Workers    │  │   Reviews    │  │   User     │  │   │
│  │  │    Data      │  │    Data      │  │  Prefs     │  │   │
│  │  └──────────────┘  └──────────────┘  └────────────┘  │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            ↕ SDK Calls
┌─────────────────────────────────────────────────────────────┐
│                    External Services                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐       │
│  │  ML Kit      │  │ Google Maps  │  │   Android    │       │
│  │ Translation  │  │     SDK      │  │Speech-to-Text│       │
│  └──────────────┘  └──────────────┘  └──────────────┘       │
└─────────────────────────────────────────────────────────────┘
```

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Kotlin |
| Min SDK | API 21 (Android 5.0) |
| Target SDK | API 34 (Android 14) |
| UI | XML Layouts |
| Architecture | Activity-based with Repository Pattern |
| Local Storage | SharedPreferences + Gson |
| Maps | Google Maps SDK |
| Translation | Google ML Kit Translation |

## Key Components

### Activities (22 total)
- `SplashActivity` - App entry point
- `LanguageSelectionActivity` - Nepali/English selection
- `RoleSelectionActivity` - Worker or Customer role
- `VoiceOnboardingActivity` - Voice-first profile creation
- `WorkerDashboardActivity` - Worker's home screen
- `CustomerHomeActivity` - Customer's home screen
- `CategoriesActivity` - Browse worker categories
- `WorkerListActivity` - List workers by skill
- `WorkerDetailActivity` - View worker profile
- `WorkerProfileEditActivity` - Edit worker profile
- `SettingsActivity` - App settings

### Data Managers (Singleton Objects)
- `WorkerRepository` - CRUD operations for worker profiles
- `ReviewManager` - Ratings and reviews system
- `ProfileManager` - Current user's profile
- `PreferencesManager` - App preferences
- `LocaleHelper` - Language switching
- `TranslationHelper` - ML Kit translation wrapper

### Data Models
- `WorkerProfile` - Worker data (name, skills, location, rating, etc.)
- `Review` - Customer review data
- `Category` - Service categories

## Data Flow

```
User Action → Activity → Repository/Manager → SharedPreferences
                                   ↓
                            Gson JSON Storage
                                   ↓
                          Local Device Storage
```

## Offline-First Design

The app is **fully offline-capable**:
- All worker profiles stored locally
- No backend server dependency
- Sample data included for demo
- Works on low bandwidth networks

## Localization

- **English** (default)
- **Nepali** (नेपाली)
- Runtime language switching via `LocaleHelper`
