# Architecture Overview - HoraJnana

This document describes the high-level design and package structure of the HoraJnana Android app.

## Project Structure

The app follows a standard Android Clean Architecture approach with a focus on simplicity and native Jetpack Compose patterns.

- `api/`: Contains the Retrofit interface (`HoraApiService`) for consuming the Flask REST backend.
- `repository/`: The `HoraRepository` handles all data fetching and coordination between the network and the local cache (`CacheManager`).
- `models/`: Kotlin data classes representing the backend JSON responses.
- `ui/`:
    - `theme/`:
        - `Color.kt`: Curated Observatory Light/Dark color schemes (`green`, `purple`, `yellow`, `blue`, `red`), luminance-aware custom RGB theme derivation, and `LocalCelestialColors` semantic surface/border tokens.
        - `Type.kt`: Typography scales using bundled `Plus Jakarta Sans` (English), `Noto Sans Kannada` (Kannada), and `JetBrains Mono` (`HoraMonoStyle` with tabular numerals).
        - `Theme.kt`: `HoraJnanaTheme` applying dynamic scheme, typography, shapes (`HoraShapes`), and edge-to-edge bar contrast.
    - `screens/`:
        - `ObservatoryAppShell.kt` & `CommonUi.kt`: Adaptive navigation shell (bottom navigation bar on compact widths, persistent left rail sidebar on wide displays) and shared Observatory surfaces/pills/tabs (`ObservatoryTopBar`, `ObservatoryCard`, `SectionHeaderRow`, `DetailRow`, `PillBadge`, `SegmentedTabBar`).
        - `HomeScreen`: Central Bento grid navigation, Current Hora hero card, Panchanga summary, and root-level interactive `TutorialOverlay`.
        - `PanchangaDetailScreen`: Detailed limbs with pill date control and two-column responsive grid.
        - `HoraDetailScreen`: Instant/historical Hora timeline and orbital hero readout.
        - `SolarCelestialScreen`: Human-friendly celestial events and Sun/Moon Rasi positions.
        - `MuhurtaScreen`: Interval timing dashboard with highlighted Abhijit Muhurta.
        - `TransitKundaliScreen`: Real-time chart visualization (`KundaliUiComponents.kt`).
        - `BirthKundaliScreen`: Janma Kundali generation form and multi-tab chart viewer.
        - `MatchMakingScreen`: Guna Milan compatibility tool.
        - `LocationsScreen`: Advanced registry with A-Z index, search bar, and multi-select.
        - `SettingsScreen`: App configuration, preset themes, and collapsible RGB color-wheel theme picker.
        - `LoginScreen`, `LocationPermissionScreen`, `PrivacyPolicyScreen`, & `LicensesScreen`: Auth onboarding, coarse-location request, privacy policy, and open-source/font attributions.
    - `components/`:
        - `SavedKundaliComponents`: Reusable UI for profile selection, searching, and adding new astrological profiles.
    - `navigation/`: (Integrated in `MainActivity`) Logic for switching between screens.
- `widgets/`: Implementation of Home Screen widgets using Jetpack Glance.
- `workers/`: `WorkManager` tasks for background data synchronization.
- `utils/`: 
    - `TranslationUtils`: UI label translations.
    - `WidgetUtils`: Helpers for triggering widget refreshes.
    - `EncryptionUtils`: AES-based encryption for local file protection.

## Core Design Principles

### 1. Robust Data Layer
The repository is designed to be "Offline-First" where possible.
- **Caching**: Every successful JSON fetch is saved to internal storage.
- **Vault System**: Astrological profiles can be saved to the local file system. These files are encrypted at rest using `EncryptionUtils`.
- **Centralized Profile Manager**: A shared UI component (`SavedKundalisDialog`) handles all profile interactions (Select, Add, Search, Delete). This ensures a consistent user experience and data integrity across the Birth Kundali and Match Making screens.
- **Progressive Data Loading**: The architecture supports "partial profiles" (Name, DOB, TOB, POB only). When a partial profile is selected in the Birth Kundali screen, the ViewModel detects the missing data and automatically initiates the required API calls to fetch full details.
- **Vault Browser**: Discovers and indexes saved kundalis by pre-fetching lightweight metadata for instant searching and sorting.
- **Performance Optimization**: Uses a centralized, shared `Moshi` instance and lazy ViewModel initialization to minimize reflection overhead and ensure near-instant app startup.
- **Error Handling**: If a network fetch fails, the app returns the last cached version along with a timestamp and the error message to the UI.

### 2. Localization (Kannada Support)
Since astrological content is often preferred in regional languages, the app includes a comprehensive translation layer:
- **Server-Side Translation**: Primary data values (Limbs, Planets, Rasis) are translated by the backend via the `lang` parameter.
- **UI Translation**: Static UI labels (Headings, Buttons, etc.) are handled by `TranslationUtils` in the app.
- **Language Persistence**: User language choice is saved in `DataStore` and shared between the app UI and the widgets.

### 3. Background Synchronization
- **WorkManager**: A periodic worker runs every 15 minutes to refresh data and keep widgets accurate.
- **Immediate Sync**: Manual refreshes in the app dashboard trigger an immediate update to the Home Screen widgets using `WidgetUtils`.

## Testing Strategy
- **Unit Tests**: Planned for `TranslationUtils` and `HoraRepository` parsing logic.
- **UI Tests**: Compose-based tests for screen navigation.
