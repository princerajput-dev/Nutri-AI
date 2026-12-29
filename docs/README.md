# Nutri documentation

These notes explain how Nutri is structured and where contributors should start. They describe the current repository, not a promise that every planned integration is already implemented.

## Guides

- [Architecture and data flow](architecture.md) — app startup, UI state, local storage, and the sample repository.
- [Design system](../design.md) — colors, typography, surfaces, spacing, and visual effects.

## Current project boundary

Nutri is an Android prototype. The UI includes nutrition, planning, fasting, insights, and profile experiences. Room-backed repositories exist for meals, goals, water, and agenda data; the wider screen model also has a fake repository with sample state. There is no production authentication or cloud sync in the current app container.

When documenting or implementing a feature, distinguish what runs today from what the code comments describe as a future integration.
