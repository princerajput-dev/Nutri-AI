# Architecture and data flow

## Application startup

The Android application starts in `MainActivity`, which hosts the Compose app in `ui/Nutri.kt`. `NutriApplication` owns a lightweight `AppContainer`; the container creates the Room database and exposes local repositories.

## Main areas

- `ui/screens/` contains the feature screens.
- `ui/components/`, `ui/theme/`, and `ui/navigation/` contain shared presentation, styling, and navigation code.
- `ui/viewmodel/` owns screen state and actions for the nutrition and planning flows.
- `data/model/` contains app-facing data models.
- `data/local/` contains the Room database, entities, DAOs, converters, and schema history.
- `data/repository/` contains repository contracts and implementations.

## Persistence and sample state

The app container wires Room implementations for meals, nutrition goals, water, and agenda items. A separate `FakeNutriRepository` supplies realistic in-memory sample state for the broader `NutriRepository` screen contract. Treat these as distinct paths: Room-backed local records do not mean every screen is already connected to persistent storage.

The current container uses a fixed local user identifier. Authentication and cloud synchronization are not configured as production services. Repository comments mentioning Firebase or AI describe possible future work, not existing integrations.

## Change guidance

- Keep composables focused on rendering state and forwarding user actions.
- Put screen behavior in the existing ViewModel/repository boundary where that flow already uses one.
- When adding persisted fields, update the Room entity, DAO or repository as needed, and add a migration. Keep exported schema files in `app/schemas/`.
- Update UI tests or unit tests for behavior changes when suitable test coverage exists.
- Update [README](../README.md), [design notes](../design.md), or this guide when a change alters documented behavior or structure.
