# Nutri Ai

Nutri Ai is an Android app concept for tracking nutrition, fasting, and daily wellness plans. It is built with Kotlin and Jetpack Compose, with a light-first glassmorphic visual style.

> **Project status:** Nutri is an Android prototype. Some local data flows use Room-backed repositories, while the broader screen experience still includes in-memory sample state. There is no production account service or cloud backend.

## Preview

![Nutrition screen](app/src/main/res/drawable/screen_nutrition.png)

## Features

- **Nutrition tracking:** daily calorie and macronutrient summaries, meal entries, and recipes.
- **Fasting:** fasting status and progress information.
- **Plan your day:** a daily agenda for organizing activities.
- **Auto Plan:** focus choices and suggested items that can be applied to a plan.
- **Insights:** wellness summaries with selectable time ranges.
- **Profile and settings:** profile, device, premium, and settings screens.

The current screens are backed by sample data. Account, settings, and backend integrations are not fully implemented.

## Tech Stack

<p>
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material%203-Design-6750A4?style=flat-square&logo=materialdesign&logoColor=white" alt="Material 3">
  <img src="https://img.shields.io/badge/Android%20Gradle%20Plugin-9.5.3-3DDC84?style=flat-square&logo=android&logoColor=white" alt="AGP">
  <img src="https://img.shields.io/badge/JDK-25-007396?style=flat-square&logo=openjdk&logoColor=white" alt="JDK">
</p>

> **Note:** This project focuses on a high-fidelity **Jetpack Compose UI/UX implementation**. It includes Room-backed local repositories for selected data and in-memory sample state for broader screens. Firebase Authentication, cloud sync, and AI integrations are not configured as production services.

- **UI Framework:** Kotlin & Jetpack Compose (Declarative UI)
- **Design System:** Material 3 with custom glassmorphic theme tokens
- **Architecture:** MVVM with reactive `StateFlow` and Repository pattern
- **Build System:** Android Gradle Plugin **9.5.3**, Gradle **9.6.0**
- **Compatibility:** Java source/target **11**, JDK **25**

## Requirements

- Android Studio with Android SDK Platform **37** installed
- JDK **25**
- An Android device or emulator running Android **9 (API 28)** or newer

The project uses the Gradle wrapper, so a separate Gradle installation is not required.

## Build and Run

From the project root in PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
```

To install and launch on a connected device or running emulator:

```powershell
.\gradlew.bat :app:installDebug
```

You can also open the project root in Android Studio, allow Gradle sync to finish, and run the `app` configuration.

## Tests

Run the local unit tests with:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Run instrumented tests on a connected device or emulator with:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

The checked-in tests are starter examples; feature-specific test coverage has not been added yet.

## Project Structure

```text
app/src/main/java/com/example/nutri/
├── data/
│   ├── local/          # Room database, entities, DAOs, and converters
│   ├── model/          # UI and domain-shaped data models
│   └── repository/     # Local repositories and sample UI-state repository
├── ui/
│   ├── components/     # Shared Compose components
│   ├── navigation/     # Navigation-related UI
│   ├── screens/        # Nutrition, planning, insights, profile, and other screens
│   └── theme/          # Compose theme and styling
└── MainActivity.kt     # App entry point
```

## Design System

See [design.md](design.md) for the full color palette, typography, surfaces, gradients, blur, and elevation specifications.

## Contributing and project policies

See [CONTRIBUTION.md](CONTRIBUTION.md) for setup and pull request guidance, [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) for community expectations, and [SECURITY.md](SECURITY.md) for private vulnerability reporting. Project guides are in [docs/](docs/README.md); changes are tracked in [CHANGELOG.md](CHANGELOG.md). Nutri is licensed under the [MIT License](LICENSE).

## App Configuration

| Setting | Value |
| --- | --- |
| Application ID | `com.example.nutri` |
| Minimum Android version | Android 9 (API 28) |
| Compile / target SDK | 37 / 37 |
| App version | 1.0 (version code 1) |

