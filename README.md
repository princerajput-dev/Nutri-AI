# Nutri Ai

Nutri Ai is an Android app concept for tracking nutrition, fasting, and daily wellness plans. It is built with Kotlin and Jetpack Compose, with a light-first glassmorphic visual style.

> **Project status:** The app currently uses an in-memory fake repository and sample data. Screens demonstrate the product experience; data is not persisted to a live backend.

## Preview

Add or upload screenshots and other preview assets under `assets/preview/`, then add Markdown image references below. Keep filenames simple (for example, `nutrition-screen.png`) and use one image per screen you want to showcase.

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

- Kotlin **2.2.10**
- Jetpack Compose and Material 3
- Android Gradle Plugin **9.5.3**
- Gradle Wrapper **9.6.0**
- JDK **25** for the configured Gradle daemon; Java source/target compatibility is **11**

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
│   ├── model/          # UI and domain-shaped data models
│   └── repository/     # Repository contract and in-memory fake data
├── ui/
│   ├── components/     # Shared Compose components
│   ├── navigation/     # Navigation-related UI
│   ├── screens/        # Nutrition, planning, insights, profile, and other screens
│   └── theme/          # Compose theme and styling
└── MainActivity.kt     # App entry point
```

## Design System

See [design.md](design.md) for the full color palette, typography, surfaces, gradients, blur, and elevation specifications.

## App Configuration

| Setting | Value |
| --- | --- |
| Application ID | `com.example.nutri` |
| Minimum Android version | Android 9 (API 28) |
| Compile / target SDK | 37 / 37 |
| App version | 1.0 (version code 1) |

