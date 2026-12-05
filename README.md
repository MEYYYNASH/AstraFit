# AstraFit — Complete Android Fitness Tracking Platform

AstraFit combines **Running**, **Gym Strength Training**, **Walking**, **Cycling**, **Live GPS Route Tracking**, **Google Maps Integration**, **AI Performance Coaching**, and an **In-App GitHub Release Update Checker** in a modern Kotlin + Jetpack Compose Android application.

## Project Configuration

| Setting | Value |
| :--- | :--- |
| **App Name** | AstraFit |
| **Application ID** | `com.meyastra.astrafit` |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose (Material 3) |
| **Architecture** | MVVM (`AstraFitViewModel` + `AstraFitRepository`) |
| **Minimum SDK** | API 26 (Android 8.0) |
| **Theme** | Dark (`#10120F`) + Light (`#F5F7F2`) with Neon Lime (`#B7F36B`) |

## Project Structure

```
com.meyastra.astrafit/
├── MainActivity.kt
├── AppCheckInit.kt
├── auth/
│   └── AuthManager.kt
├── data/
│   ├── AstraFitRepository.kt
│   └── models/
│       └── WorkoutModels.kt
├── ui/
│   ├── components/
│   │   ├── ActivityCard.kt
│   │   ├── StatCard.kt
│   │   └── BottomNavigation.kt
│   ├── screens/
│   │   ├── HomeScreen.kt
│   │   ├── ActivityScreen.kt
│   │   ├── MapScreen.kt
│   │   ├── ProgressScreen.kt
│   │   └── ProfileScreen.kt
│   └── theme/
│       └── AstraFitTheme.kt
├── updater/
│   ├── GitHubReleaseUpdater.kt
│   ├── ReleaseInfo.kt
│   └── UpdateDialog.kt
└── viewmodel/
    └── AstraFitViewModel.kt
```

## Publishing a New GitHub Release

```bash
git add .
git commit -m "Add new fitness features"
git push origin main

git tag v1.0.1
git push origin v1.0.1
```
