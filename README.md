# URL Shortener Android App

A modern Android application for shortening URLs, built with Jetpack Compose and Kotlin. This app provides a clean, Material Design 3 interface for creating shortened URLs and viewing your shortening history.

## Features

- Shorten long URLs with a single tap
- View history of previously shortened URLs
- Modern UI built with Jetpack Compose
- Material Design 3 theming
- Clean MVVM architecture
- In-memory history storage

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material3
- **Architecture**: MVVM with unidirectional data flow
- **State Management**: Kotlin StateFlow
- **Dependency Injection**: Koin 3.5.0
- **Networking**: Retrofit 2.9.0 with Gson
- **Backend API**: [url-shortener-server.onrender.com](https://url-shortener-server.onrender.com/)

## Prerequisites

- Android Studio Hedgehog or newer
- JDK 11 or higher
- Android SDK with API level 36
- Android device or emulator running Android API 36+

## Getting Started

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd list-app
```

2. Open the project in Android Studio

3. Sync Gradle dependencies

4. Build and run:
```bash
./gradlew assembleDebug
./gradlew installDebug
```

Or use Android Studio's Run button.

## Development Commands

### Build
```bash
./gradlew assembleDebug           # Build debug APK
./gradlew assembleRelease         # Build release APK
./gradlew installDebug            # Install debug APK to connected device
```

### Testing
```bash
./gradlew test                    # Run unit tests
./gradlew connectedAndroidTest    # Run instrumented tests (requires device/emulator)
```

### Code Quality
```bash
./gradlew lint                    # Run Android lint checks
./gradlew clean                   # Clean build artifacts
```

## Architecture

This project follows the **MVVM (Model-View-ViewModel)** pattern with unidirectional data flow using Kotlin StateFlow.

### Project Structure

```
app/src/main/java/com/sergio/listapp/
├── di/                    # Dependency injection (Koin modules)
├── model/                 # Data models and API models
├── presentation/          # UI layer (Compose screens)
├── repository/            # Data layer (API calls, storage)
└── MainViewModel.kt       # ViewModel for state management
```

### Architecture Layers

1. **Presentation Layer** (`presentation/`)
   - Jetpack Compose UI components
   - Observes StateFlow from ViewModel
   - Handles user interactions

2. **ViewModel Layer** (`MainViewModel.kt`)
   - Manages UI state through `UiState` data class
   - Exposes StateFlow for UI observation
   - Handles business logic and user actions

3. **Repository Layer** (`repository/`)
   - Manages data operations
   - API communication via Retrofit
   - In-memory history storage

4. **Model Layer** (`model/`)
   - Data classes for API requests/responses
   - Domain models

5. **Dependency Injection** (`di/AppDI.kt`)
   - Koin modules for dependency management

### Data Flow

```
User Input → ViewModel → Repository → API
    ↑                                   ↓
    ←─── StateFlow ←─── UiState ←──────┘
```

1. User enters URL → `MainViewModel.onUrlChanged()`
2. User submits → `MainViewModel.shortenUrl()` → `UrlRepository.shortenUrl()`
3. Repository makes API call via `UrlShortenerApi.createAlias()`
4. On success → Update in-memory history → Emit new `UiState`
5. UI observes StateFlow and recomposes automatically

## Configuration

- **Package**: `com.sergio.listapp`
- **Min SDK**: 36
- **Target SDK**: 36
- **Compile SDK**: 36
- **Java Version**: 11
- **Kotlin JVM Target**: 11

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is available for educational and personal use.
