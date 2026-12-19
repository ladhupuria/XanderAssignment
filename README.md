# Xander Bank – Retail Banking Android App

A simplified retail banking Android application built using **Kotlin and Jetpack Compose** as part of an Android developer assessment. The app includes mock authentication, customer information, account summaries, bottom navigation, theme customization and automated tests.

## Features

- **Splash Screen:** Branded splash screen with light and dark theme support.
- **Login:** Mock authentication with input validation, error handling and password visibility toggle.
- **Home:** Customer information and account summary with mocked banking accounts and USD balances.
- **Bottom Navigation:** Home, Payments, Cards and Profile sections.
- **Account Details:** Dedicated account details screen.
- **Profile:** Customer information, appearance settings and logout functionality.
- **Theme Support:** System default, Light and Dark modes with persistent preferences.
- **Session Management:** Maintains login state when reopening the application.
- **Error Handling:** Loading states, network errors, retry functionality and pull-to-refresh.
- **Testing:** Unit tests and Jetpack Compose UI tests.

## Tech Stack

| Category | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | Clean Architecture, MVVM |
| State Management | StateFlow, Kotlin Coroutines |
| Dependency Injection | Hilt |
| Networking | Retrofit, OkHttp |
| Serialization | Kotlinx Serialization |
| Navigation | Navigation Compose |
| Local Storage | SharedPreferences |
| Unit Testing | JUnit, MockK, Turbine |
| UI Testing | Compose UI Test |

## Project Structure

```text
com.example.xendertalent/
│
├── domain/
│   ├── model/          # Customer, Account and data models
│   ├── repository/     # Repository interfaces
│   └── usecase/        # Business logic and use cases
│
├── data/
│   ├── remote/         # Retrofit API services and DTOs
│   ├── repository/     # Repository implementations
│   └── session/        # Session and preference management
│
├── di/                 # Hilt dependency injection modules
│
└── ui/
    ├── navigation/     # Navigation routes and root NavHost
    ├── main/           # Main screen and bottom navigation
    ├── login/          # Login screen and ViewModel
    ├── home/           # Home dashboard and ViewModel
    ├── profile/        # Profile and appearance settings
    ├── account/        # Account details screen
    ├── placeholder/    # Payments and Cards screens
    ├── common/         # Shared UI components and utilities
    └── theme/          # Material 3 theme and styling
```

## Architecture

The application follows **Clean Architecture with MVVM** and unidirectional data flow.

- **Domain Layer:** Contains business models, repository interfaces and use cases.
- **Data Layer:** Handles API communication, repository implementations, mock data and session management.
- **Presentation Layer:** Uses Jetpack Compose, ViewModels and StateFlow to manage UI state.
- **Dependency Injection:** Hilt manages dependencies and repository bindings.

This separation keeps business logic independent of the UI and makes the application easier to maintain and test.

## API & Data

Customer information is fetched from the public [JSONPlaceholder Users API](https://jsonplaceholder.typicode.com/users).

- Customer details are retrieved through Retrofit.
- Banking account information uses mock data.
- Authentication uses mock credentials.
- Customer data is cached to avoid unnecessary API requests.

## Demo Credentials

| Field | Value |
|---|---|
| Username | `testuser` |
| Password | `Password123` |

## App Demo

[Watch the Xander Bank App Demo](https://github.com/user-attachments/assets/814bc919-5d8b-44ec-8ca2-202a49097082)

## Testing

The project includes unit tests for business logic, ViewModels, repositories and session management.

Run unit tests:

```bash
./gradlew testDebugUnitTest
```

Run Compose UI tests:

```bash
./gradlew connectedDebugAndroidTest
```

**Note:** UI tests require a connected Android device or emulator.

## Build & Run

### Requirements

- Android Studio compatible with AGP 9.2
- JDK 17+
- Android SDK 37
- Android device or emulator (API 24+)

### Clone the Repository

```bash
git clone https://github.com/ladhupuria/XanderAssignment.git
 ```

### Build the Application

```bash
./gradlew assembleDebug
```

### Install on Device

```bash
./gradlew installDebug
```

### Run Unit Tests

```bash
./gradlew testDebugUnitTest
```

Alternatively, open the project in Android Studio, sync Gradle and run the `app` configuration.

---

