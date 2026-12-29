# Nutri

A Kotlin and Jetpack Compose Android app for exploring nutrition tracking, fasting, and daily wellness planning.

![Nutrition screen preview](app/src/main/res/drawable/screen_nutrition.png)

> **Project status:** Nutri is an active prototype. Selected meal, goal, water, and agenda data use local Room repositories. Several screens still use in-memory sample state. Authentication, cloud sync, and production AI services are not configured.

## What’s inside

- Nutrition overview with calories, macros, and meal experiences
- Fasting progress UI
- Daily agenda and Auto Plan flows
- Insights, profile, and settings screens
- Material 3 styling with a custom light glass visual system

## Built with

- Kotlin
- Jetpack Compose and Material 3
- AndroidX Lifecycle and ViewModel
- Room for selected local data
- Gradle Kotlin DSL and the Gradle wrapper

## Run locally

### Requirements

- Android Studio with Android SDK Platform 37
- JDK 25
- Android 9 (API 28) or newer device or emulator

Open the project root in Android Studio and let Gradle sync. To build from PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
```

Install the debug app on a connected device or running emulator:

```powershell
.\gradlew.bat :app:installDebug
```

## Checks

Run local unit tests:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Run instrumented tests with a connected device or emulator:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

## Project layout

```text
app/src/main/java/com/example/nutri/
├── data/
│   ├── local/       Room database, entities, DAOs, and converters
│   ├── model/       App data models
│   └── repository/  Local repositories and sample UI state
├── ui/
│   ├── components/  Shared Compose components
│   ├── navigation/  App navigation UI
│   ├── screens/     Feature screens
│   ├── theme/       Colors, typography, and theme
│   └── viewmodel/   Screen state and actions
├── MainActivity.kt
└── NutriApplication.kt
```

The app uses a small application container to provide Room-backed repositories. The broader screen repository also has a sample in-memory implementation; see [the architecture guide](docs/architecture.md) for how these paths fit together.

## Project guides

- [Design system](design.md)
- [Architecture and data flow](docs/architecture.md)
- [Contributing](CONTRIBUTION.md)
- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Security policy](SECURITY.md)
- [Changelog](CHANGELOG.md)

## License

Nutri is available under the [MIT License](LICENSE).

### 📫 Connect With Me

<p align="left">
  <a href="https://www.linkedin.com/in/princerajput-dev" target="_blank"><img src="https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white"/></a>
  <a href="mailto:princerajput.dev@gmail.com"><img src="https://img.shields.io/badge/Email-D14836?style=for-the-badge&logo=gmail&logoColor=white"/></a>
</p>

[![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Prince-AppDev)

