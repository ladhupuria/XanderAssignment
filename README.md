# Xander Bank – Retail Banking Android Assessment

A simplified retail banking app built with Kotlin and Jetpack Compose. It covers the splash screen, mock login, an account summary backed by the public [JSONPlaceholder Users API](https://jsonplaceholder.typicode.com/users), bottom navigation, and unit and UI tests.

> This is not a production banking app. Authentication is mocked, and no credentials are persisted.

**Demo credentials:** `testuser` / `Password123`

## Features

| Area | What's implemented |
|------|--------------------|
| Splash | AndroidX `core-splashscreen` (the Android 12+ SplashScreen API, backported to API 24) with a branded vector logo, light and dark backgrounds, and a fade-out exit animation. It uses no separate splash Activity and adds no artificial delay. |
| Login | Username and password fields, required-field validation with inline errors, an invalid-credentials message, a loading state, a password visibility toggle, IME actions, and autofill hints. |
| Home | Welcome card showing the customer's name, username and email (the first user returned by `GET /users`). It also shows three mocked accounts with type, masked number and balance in US dollars, a loading indicator, a full-screen error with **Try again**, and pull to refresh. |
| Bottom navigation | Home, Payments (placeholder), Cards (placeholder) and Profile. The selected tab is highlighted. Each tab's state and ViewModel are saved and restored when you switch, and Back from any tab returns to Home. |
| Profile | Full customer information, an **Appearance** radio group (System default / Light / Dark, saved in SharedPreferences), and **Log out** (behind a confirmation dialog), which clears the session and cached customer and returns to Login with the back stack cleared. |
| Bonus | Logout, pull to refresh, account details screen, error recovery (retry), persistent session management (reopening the app goes straight to Home until you log out), dark mode with an in-app theme picker, accessibility labels, and Compose UI tests. |

## Architecture

The app uses Clean Architecture layering with MVVM and unidirectional data flow, kept in a single module and split by package:

```
com.example.xendertalent
├── domain/            Pure Kotlin: no Android or framework types
│   ├── model/         Customer, Account, DataResult, DataError
│   ├── repository/    AuthRepository, SessionManager, CustomerRepository, AccountRepository (interfaces)
│   └── usecase/       LoginUseCase (validation + auth), LogoutUseCase
├── data/
│   ├── remote/        Retrofit UsersApi, DTOs, DTO → domain mapping
│   ├── repository/    CustomerRepositoryImpl (network + in-memory cache), MockAccountRepository, MockAuthRepository
│   └── session/       PreferencesSessionManager (persisted mock session)
├── di/                Hilt modules (network, repository bindings, IO dispatcher)
└── ui/
    ├── navigation/    Type-safe routes + root NavHost
    ├── main/          Bottom-navigation shell with a nested NavHost
    ├── login/ home/ profile/ account/ placeholder/
    ├── common/        Shared loading/error/placeholder views and formatting
    └── theme/         Material 3 light-green brand theme (light/dark)
```

**Data flow:** Compose screen → ViewModel (`StateFlow<UiState>`) → use case or repository interface → data source.

The key decisions:

- **Stateless screens.** Each feature has a `XxxRoute` composable that connects to the ViewModel and a stateless `XxxScreen` that only renders a `UiState`. Screens can be previewed and UI-tested without Hilt or a network.
- **Immutable UI state.** Each ViewModel exposes one immutable `data class` through `StateFlow`, and the UI collects it with `collectAsStateWithLifecycle`.
- **Typed errors.** Repositories return `DataResult<T>` rather than throwing. Network and HTTP failures map to a `DataError` enum, and the UI maps that to a localised message, so the domain layer never touches Android resources.
- **No repeated API requests.** `CustomerRepositoryImpl` caches the customer in memory behind a `Mutex`, so Home and Profile share one request. Tab state is kept with `saveState`/`restoreState`, so switching tabs never recreates `HomeViewModel` or refetches. Only pull to refresh and retry force a network call.
- **Navigation.** The root graph is `Login → Main → AccountDetails`. Main contains its own NavHost for the four tabs, so the bottom bar only exists after login and Account Details opens full-screen above it. Login is popped from the back stack after a successful login, and Main is popped on logout.
- **Mock data isolation.** Accounts and authentication live behind the same repository interfaces a real backend would use. Replacing them with real implementations only means changing the Hilt bindings.

## Technology choices

| Area | Choice | Why |
|------|--------|-----|
| Language | Kotlin 2.3 | Required, and uses AGP 9's built-in Kotlin support |
| UI | Jetpack Compose + Material 3 | Declarative, state-driven UI that's easy to test, with dark theme support built in |
| Architecture | Clean Architecture + MVVM | Clear separation of concerns, a testable domain layer, and the pattern Google recommends |
| State | `StateFlow` | Coroutine-native and lifecycle-aware via `collectAsStateWithLifecycle` |
| DI | Hilt (KSP) | Standard on Android, checked at compile time, with ViewModel integration |
| Networking | Retrofit 3 + OkHttp + kotlinx.serialization | A mature, typed HTTP client. kotlinx.serialization is reflection-free and Kotlin-first. |
| Async | Coroutines; IO dispatcher injected | Structured concurrency, with tests that control time and dispatchers |
| Navigation | Navigation Compose 2.10, type-safe `@Serializable` routes | Compile-time-safe arguments and standard back stack behaviour |
| Splash | `androidx.core:core-splashscreen` | The officially recommended approach on every API level |
| Testing | JUnit 4, MockK, kotlinx-coroutines-test, Turbine, Compose UI Test | Fakes for collaborators we own, MockK for the Retrofit interface, and Turbine for asserting `StateFlow` emissions |

## Tests

Run the unit tests with `./gradlew testDebugUnitTest`. There are 26 tests, and all pass.

| Test class | What it covers |
|------------|----------------|
| `LoginUseCaseTest` | Valid credentials succeed. Wrong or case-mismatched passwords give `InvalidCredentials`. Empty fields give per-field `REQUIRED` errors without calling the repository. The username is trimmed. |
| `LoginViewModelTest` | Loading, success, invalid-credential and validation states. Editing a field clears its error, and the password is cleared after login. |
| `CustomerRepositoryImplTest` (MockK) | Maps the first user correctly, caches results, honours force refresh, and maps IOException, HTTP 500 and empty-list failures to the right `DataError`. Failures aren't cached, and clearing the cache triggers a new request. |
| `HomeViewModelTest` (fakes + Turbine) | Loading followed by content, the error state, retry after failure, pull to refresh forcing a network call, and a failed refresh keeping the existing data. |
| `MockAuthRepositoryTest` | A session starts only on successful login, and logout clears it. |

Run the Compose UI tests with `./gradlew connectedDebugAndroidTest`; they need a device or emulator. `LoginScreenTest` checks text entry and the login click, that validation and credential errors are shown, and that the button is disabled while loading.

## Build and run

**Requirements:** Android Studio (a recent version that supports AGP 9.2), JDK 17+ (the bundled JBR works), and **Android SDK platform 37**. The current AndroidX libraries require compileSdk 37, and Android Studio will offer to install it. The minimum supported device is API 24.

```bash
git clone <repo-url>
cd MyApplication
./gradlew assembleDebug          # build
./gradlew installDebug           # install on a connected device/emulator
./gradlew testDebugUnitTest      # unit tests
```

Or open the project in Android Studio and run the `app` configuration.

## Known limitations

- **Mock authentication.** Credentials are hard-coded in `MockAuthRepository` and checked locally. Passwords are never stored or logged, and only the username is kept in the session.
- **Mock session persistence.** Only the username is saved, in private SharedPreferences (app backup is disabled), so reopening the app goes straight to Home until you log out. The password is never stored. A real app would store a server-issued token encrypted with the Android Keystore and expire it.
- **Mock account data.** JSONPlaceholder has no banking data, so accounts, balances and account details come from `MockAccountRepository`. There's no transaction history.
- **The first API user is the "logged-in" customer**, whatever username was typed.
- **Customer cache is memory-only.** There's no offline persistence such as Room, so the first load after a cold start needs a network connection.
- **Single Gradle module.** The layering would map directly onto `:core:domain`, `:core:data` and `:feature:*` modules if the app grew.
- **Payments and Cards are placeholders.** R8/minification is disabled for this demo, and `material-icons-extended` increases the debug APK size.
