# Login System — Android

A production-ready authentication module for Android, built with **Kotlin 2.0**,
**Jetpack Compose**, **Material 3**, and a **Clean Architecture + MVVM** stack. It
demonstrates the modern Android auth surface end-to-end: email/password,
Google Sign-In via the **Credential Manager API**, biometric unlock, and JWT
management with transparent auto-refresh.

> Screenshots are placeholders — drop your captures into `docs/screenshots/`.

| Login | Register | Biometric | Profile |
| :---: | :------: | :-------: | :-----: |
| ![Login](docs/screenshots/login.png) | ![Register](docs/screenshots/register.png) | ![Biometric](docs/screenshots/biometric.png) | ![Profile](docs/screenshots/profile.png) |

---

## Features

- **Email / password** registration and login with real-time form validation
- **Google Sign-In** through the Credential Manager API (replaces the deprecated `GoogleSignIn` client)
- **Biometric authentication** (fingerprint / face) with graceful fallback
- **JWT management** — encrypted token storage + automatic 401 refresh with single-flight concurrency control
- **Forgot / reset password** with app-link deep-link handling
- **Remember me / silent auto-login** on startup
- **Profile** management (editable name, avatar upload, change password, delete account)
- **Onboarding** carousel shown once
- **Material 3** with dynamic color (Material You) and a manual dark/light toggle
- Loading, empty, and error states throughout

---

## Architecture

Clean Architecture with an MVVM presentation layer. Dependencies point inward:
`presentation → domain ← data`. The `domain` layer knows nothing about Android,
Retrofit, or DataStore.

```mermaid
flowchart TD
    subgraph Presentation
        UI[Compose Screens]
        VM[ViewModels<br/>StateFlow + one-shot events]
    end
    subgraph Domain
        UC[Use Cases]
        REPOI[AuthRepository interface]
        MODEL[Entities: User, AuthToken]
    end
    subgraph Data
        REPO[AuthRepositoryImpl]
        REMOTE[AuthRemoteDataSource<br/>Retrofit + OkHttp]
        LOCAL[TokenDataStore encrypted<br/>UserPreferences DataStore]
    end

    UI --> VM --> UC --> REPOI
    REPO -.implements.-> REPOI
    UC --> MODEL
    REPO --> REMOTE
    REPO --> LOCAL
```

### Token refresh flow

```mermaid
sequenceDiagram
    participant App
    participant OkHttp
    participant Authenticator as TokenAuthenticator
    participant API

    App->>OkHttp: request (Bearer access)
    OkHttp->>API: GET /users/me
    API-->>OkHttp: 401 Unauthorized
    OkHttp->>Authenticator: authenticate()
    Note over Authenticator: synchronized — only one<br/>refresh across concurrent 401s
    Authenticator->>API: POST /auth/refresh (refresh token)
    alt refresh ok
        API-->>Authenticator: new token pair
        Authenticator-->>OkHttp: retry with new access
        OkHttp->>API: GET /users/me
        API-->>App: 200 OK
    else refresh failed
        Authenticator->>Authenticator: clear tokens + notify session expired
        Note over App: routed back to Login
    end
```

### Package structure

```
com.example.loginsystem
├── di/                     Hilt modules (AppModule, NetworkModule, AuthModule)
├── data/
│   ├── remote/             AuthApi, AuthRemoteDataSource, dto/, safeApiCall
│   ├── local/              TokenDataStore (encrypted), UserPreferences (DataStore)
│   └── repository/         AuthRepositoryImpl
├── domain/
│   ├── model/              User, AuthToken, AuthSession
│   ├── repository/         AuthRepository
│   └── usecase/            Login, Register, RefreshToken, GoogleSignIn, …
├── presentation/
│   ├── login/ register/ forgotpassword/ resetpassword/
│   ├── home/ profile/ settings/ changepassword/ onboarding/
│   └── navigation/         Routes, NavGraph
└── core/
    ├── network/            AuthInterceptor, TokenAuthenticator, SessionExpiredNotifier
    ├── auth/               BiometricAuthenticator, GoogleCredentialAuthenticator
    ├── ui/                 theme/, components/
    ├── util/               Validators, DataResult, AppError, UiText
    └── di/                 Qualifiers, dispatchers
```

---

## Setup

### 1. Requirements
- Android Studio Koala+ / JDK 17
- Android SDK 34, min SDK 24

Create a `local.properties` at the repo root pointing at your SDK (Android Studio
does this automatically):

```
sdk.dir=/path/to/Android/sdk
```

> **Gradle wrapper:** open the project in Android Studio once (it provisions the
> wrapper), or run `gradle wrapper --gradle-version 8.9` if you have a system
> Gradle. The binary `gradle-wrapper.jar` is intentionally not committed here.

### 2. Configuration (`BuildConfig` fields)

The app reads two values, overridable in `local.properties` (preferred, untracked)
or `gradle.properties`:

```
API_BASE_URL=https://your-api.example.com/
GOOGLE_WEB_CLIENT_ID=1234567890-abc.apps.googleusercontent.com
```

- `API_BASE_URL` — base URL of your auth backend (trailing slash required).
- `GOOGLE_WEB_CLIENT_ID` — the **Web** OAuth 2.0 client ID from the
  [Google Cloud Console](https://console.cloud.google.com/apis/credentials).
  Credential Manager exchanges this for a Google ID token.

### 3. Google / Firebase (optional)

If you also use Firebase services, place `google-services.json` in `app/`. A
template is provided at [`app/google-services.json.template`](app/google-services.json.template).
The file is git-ignored. Note that **Credential Manager itself only needs the web
client ID above** — Firebase is not required for Google Sign-In here.

### 4. Backend contract

The app expects a REST API. Key endpoints:

| Method | Path | Body | Returns |
| ------ | ---- | ---- | ------- |
| POST | `/auth/login` | `{email, password}` | `{access_token, refresh_token, user}` |
| POST | `/auth/register` | `{name, email, password}` | `{access_token, refresh_token, user}` |
| POST | `/auth/oauth/google` | `{id_token}` | `{access_token, refresh_token, user}` |
| POST | `/auth/refresh` | `{refresh_token}` | `{access_token, refresh_token, user?}` |
| POST | `/auth/forgot-password` | `{email}` | `{message}` |
| POST | `/auth/reset-password` | `{token, new_password}` | `{message}` |
| GET  | `/users/me` | — | `UserDto` |
| PATCH| `/users/me` | `{name}` | `UserDto` |
| POST | `/users/me/avatar` | multipart `avatar` | `UserDto` |
| DELETE | `/users/me` | — | `{message}` |

---

## Build & run

```bash
./gradlew assembleDebug        # build
./gradlew installDebug         # install on a connected device/emulator
```

### Build variants
- **debug** — `applicationIdSuffix .debug`, HTTP body logging on.
- **release** — R8 minify + resource shrink, logging off.

---

## Testing

```bash
./gradlew test                 # JVM unit tests (JUnit5 + MockK + Turbine)
./gradlew connectedAndroidTest # Compose UI tests on a device/emulator
```

Coverage includes validators, use cases, the repository, the API-call mapper,
and the login ViewModel state machine, plus Compose UI tests for form
validation. Target is **>80%** on the domain and presentation layers.

---

## Code quality

```bash
./gradlew ktlintCheck          # style
./gradlew detekt               # static analysis (config/detekt/detekt.yml)
```

---

## License

MIT — see `LICENSE`.
