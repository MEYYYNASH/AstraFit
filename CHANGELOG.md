# AstraFit Changelog

All notable changes to the **AstraFit** Android application are documented in this file.

## [1.0.0] - 2026-12-05
### Added
- **Phase 1 Foundation**: Jetpack Compose Material 3 UI with Dark (`#10120F`) and Light (`#F5F7F2`) themes and Neon Lime (`#B7F36B`) accents.
- **Navigation Architecture**: 5-tab bottom navigation (`Home`, `Activity`, `Map`, `Progress`, `Profile`) plus adaptive NavigationRail support on tablets/foldables.
- **Real GPS & Route Map Integration**: FusedLocationProviderClient real-time GPS distance, pace, speed, duration, and interactive route polyline canvas with Google Maps launching.
- **Strength & Gym Workout System**: Interactive exercise, sets, reps, and weight logger synced to cloud storage.
- **Cloud Persistence & Google Sign-In**: Zero-trust Firebase Firestore workout & profile synchronization authenticated with Jetpack Credential Manager.
- **High-Thinking AI Coach**: Personalized training analysis and recovery recommendations powered by Firebase AI Logic.
- **GitHub Releases & In-App Update System**: Automated `.github/workflows/android-ci.yml` and `.github/workflows/android-release.yml` workflows paired with `GitHubReleaseUpdater` in-app version checker.
