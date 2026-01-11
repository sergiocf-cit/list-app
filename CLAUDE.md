# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Android URL shortener app built with Jetpack Compose and Kotlin. Uses a remote API (https://url-shortener-server.onrender.com/) to shorten URLs and displays history in-memory.

## Build and Development Commands

### Build and Run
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

**Pattern:** MVVM with unidirectional data flow using Kotlin StateFlow

### Layers
1. **Presentation** (`presentation/`): Jetpack Compose UI screens
2. **ViewModel** (`MainViewModel.kt`): Manages UI state (`UiState`) and user input via StateFlow
3. **Repository** (`repository/`): Data layer with in-memory history storage
4. **Model** (`model/`): Data classes for API requests/responses and domain models
5. **DI** (`di/AppDI.kt`): Koin dependency injection module

### Key Dependencies
- **Koin**: Dependency injection (version 3.5.0)
- **Retrofit**: HTTP client (version 3.0.0) with Gson converter
- **Jetpack Compose**: UI framework with Material3

### Data Flow
1. User input → `MainViewModel.onUrlChanged()`
2. Submit → `MainViewModel.shortenUrl()` → `UrlRepository.shortenUrl()`
3. API call via Retrofit → `UrlShortenerApi.createAlias()`
4. Success → Update in-memory history → Emit new `UiState` via StateFlow
5. UI observes StateFlow and recomposes

### Project Configuration
- **Namespace**: `com.sergio.listapp`
- **Min/Target SDK**: 36
- **Compile SDK**: 36
- **Java Version**: 11
- **Kotlin JVM Target**: 11
