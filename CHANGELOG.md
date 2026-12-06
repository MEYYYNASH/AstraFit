# Changelog

All notable changes to **AstraFit** are documented in this file.

## [2.5.0] - 2026-12-06
### Visible Real Map Tiles in 3D Poster, Animated 3D Route Replay Video (`MP4`) & Photo (`PNG`) Gallery Export, and Telemetry Accuracy Upgrades
- **Real Map Tiles in 3D Story Poster & Video (`Street` / `Sat` / `Dark`)**: Upgraded `WorkoutPosterExporter` and `NativeSlippyMap` (`MapTileLoader.getCachedOrDisk` + `preloadMapTilesForPayload`) so the 3D Workout Story Poster and video frames render actual Web Mercator map tiles underneath the 3D 4-Zone Speed Heatmap route polyline (with a rich offline vector street/river/park fallback when offline) and an interactive **`Street` / `Sat` / `Dark`** map layer selector inside the preview dialog.
- **Save & Share Workout History as Video (`MP4`) or Photo (`PNG`)**: Built a hardware-accelerated Android `MediaCodec` (`video/avc` H.264 `720×960` @ `24 fps`) + `MediaMuxer` video encoder that renders a 4-second animated 3D route replay video (`.mp4`) with progressive 4-zone route drawing, a pulsing 3D head beacon, and a live floating telemetry HUD (`km · km/h`). Users can now **Save to Gallery** (`MediaStore` `Movies/AstraFit` or `Pictures/AstraFit`) or **Share** either **Photo (`PNG`)** or **Video (`MP4`)** from the Post-Workout Summary, the Map screen, `SavedRoutesHistorySheet`, and every recorded workout card in `ProgressScreen`.
- **Eliminated False `2 SPM` Cadence on High-Speed / Non-Stepping Sessions**: Gated `currentCadenceSpm` and `averageCadenceSpm` to verified hardware step sensor measurements within human walking/running cadence (`55..220 SPM`). When a session has no valid step cadence, the 6th poster stat card automatically displays **Energy Burned (`kcal`)** instead of an invalid low step rate.
- **2D-First Live Tracking Map & Focused Weekly Bar Chart**: Defaulted `MapScreen` to crisp `2D` top-down mode during live tracking so street names stay legible at a glance (automatically switching to `3D` perspective during Route Replay / Flyover), defaulted `WeeklyDistanceAndCaloriesBarChartCard` to clean single-metric **Distance** bars (with 1-tap `Calories` and `Both` chips), and removed the duplicate weekly chart from `HomeScreen`.

## [2.4.0] - 2026-12-06
### 3D Flyover Camera Replay, 3D Kilometer & `⚡ MAX` Speed Pins, Shareable 3D Story Poster, Live Cadence (`SPM`) & Metronome Pacer, and Bilingual Voice Coach
- **3D Flyover Camera Replay ("Strava-Style 3D Route Flyover" / កាមេរ៉ាហោះតាមផ្លូវ 3D)**: During route replay in 3D mode, the map camera now smoothly pans, zooms, and rotates its heading (`rotationZ` yaw + `52°` 3D pitch) along the moving GPS route head, complete with a floating 3D telemetry HUD pill (`km · km/h`) above the moving 3D beacon and a 1-tap `3D Flyover` toggle chip on the Map sheet.
- **Auto 3D Kilometer Split Pillars (`1km`, `2km`...) & Gold `⚡ MAX` Peak Speed Trophy Pin (បង្គោលគីឡូម៉ែត្រ និង `⚡ MAX` លើផែនទី 3D)**: Automatically computes cumulative Haversine distance and peak speed along GPS routes and renders elevated 3D milestone pillars (`1km`, `2km`, or mid-route split on short routes) plus a gold `⚡ MAX` peak speed trophy pin on the 3D map canvas and in an interactive milestone chip bar.
- **Shareable 3D Workout Story Poster Card (កាតរូបភាពសង្ខេបការហាត់ប្រាណ `1080×1440` PNG)**: Built `WorkoutPosterExporter` and `WorkoutPosterPreviewDialog` to render a high-resolution `1080×1440` 3D Speed Heatmap Story Poster card with the extruded 4-Zone route polyline, `⚡ MAX` speed badge, Distance, Duration, Avg/Max Speed, Pace, and Steps, shareable in 1 tap via Android `FileProvider` from both the Map screen and Post-Workout Summary screen.
- **Live Step Cadence (`SPM`) & Metronome Pacer (`160–180 BPM` / ឧបករណ៍កំណត់ចង្វាក់ជំហានរត់)**: Added real-time Step Cadence (`SPM`) calculation in `WorkoutTrackingEngine` and a **Live Cadence & Metronome Pacer Card** (`Off`, `160 SPM`, `170 SPM`, `180 SPM`) on the Live Speed Dashboard with acoustic beat ticks (`ToneGenerator`) and visual beat pulse.
- **Upgraded Khmer & English Voice Coach (`0.5 km` / `1.0 km` Splits + Ghost Pacer Lead/Behind Alerts)**: Upgraded `VoiceCoachManager` and `WorkoutTrackingEngine` to announce `0.5 km` and `1.0 km` splits alongside live Ghost Pacer lead/behind deltas (`+18m ahead` / `នាំមុខ Ghost Pacer +18m`), with a 1-tap bilingual **Voice Coach** preview button and live transcript banner.

## [2.3.2] - 2026-12-06
### Scrollable & Swipe-Collapsible Map Route Card
- **Vertically Scrollable & Pull-Down Collapsible Map Route Card**: Fixed the bottom Map route card (`live_map_telemetry_sheet`) so it never covers the map when Speed Heatmap, Ghost Pacer, and Replay Speed are all available. The middle options area now scrolls vertically inside a compact bounded viewport (`152dp` max height) and automatically collapses into a slim bottom bar when pulled down at the top, swiped down on the handle/header, or toggled via the header chevron button (`map_sheet_collapse_toggle`).

## [2.3.1] - 2026-12-06
### Floating Frosted Glass Navigation (No Background Bar)
- **Borderless Floating Glass Layout**: Redesigned the bottom navigation into two separate floating frosted glass shapes (`64dp` height) aligned on one center line, `12dp` apart and `16dp` from the screen edges above the system gesture area (`WindowInsets.navigationBars`), with zero full-width bar, container color, divider, or fade behind it so screen content visibly scrolls underneath:
  1. A long frosted glass pill (`64dp` height, fully rounded) holding 5 evenly spaced `46dp` circular icon-only tabs (`Home`, `Activity`, `Map`, `Progress`, `Profile`) that never overflow on narrow `360dp` screens.
  2. A separate `64dp` frosted glass circle on the right for the main `"+"` action using the `#08B4D4` cyan accent with spring press-and-release physics.
- **Frosted Glass Material & Adaptive Contrast**: Features ~50% translucent fill, saturation sheen, `1dp` light border, inner top specular highlight, and soft diffused shadow — bright white frosted glass with dark icons in Light theme, and deep blue-gray tinted glass with soft light icons in Dark theme.
- **Persistent Spring-Sliding Active Circle & 2px Outline Vector Icons**: A single solid `46dp` circle indicator (dark circle + white icon in light theme, white circle + dark icon in dark theme) slides continuously between tabs with a ~500ms springy ease-out curve (slight overshoot) without fading on/off. Built custom `24dp` outline vector icons with a consistent `2dp` stroke, press-shrink/active-scale micro-interactions, `12dp` fade-and-slide-up tab content transitions, reduced-motion compliance, and visible `#08B4D4` accessibility focus rings.

## [2.3.0] - 2026-12-05
### Ghost Pacer ("Race Yourself" / ប្រណាំងជាមួយខ្លួនឯង), 4-Zone Speed Heatmap Route Polyline, & In-App Release Notes
- **Ghost Pacer ("ប្រណាំងជាមួយខ្លួនឯង" លើផ្លូវ GPS ចាស់)**: Added pre-workout Ghost Pacer selection on both the Map and Live Speed Dashboard (`Off`, `Saved Route`, or Target Pace presets `4:30/km`, `5:00/km`, `6:00/km`). During active GPS workouts, AstraFit calculates real-time distance and time delta (`+18m លឿនជាងមុន (-6s)` / `-12m យឺតជាងមុន (+5s)`) displayed on the Live Speed Dashboard, the **Dynamic Island Navigation Dock**, and as **2 simultaneous moving dots** (Live Athlete + Ghost Pacer) racing along your route on the map.
- **4-Zone Speed Heatmap Route Polyline (ខ្សែផ្លូវ GPS ប្តូរពណ៌តាមល្បឿន)**: Upgraded GPS route rendering on the interactive map to color-code every segment by Speed Zone: **Blue (`#38BDF8`)** = Walking (ដើរ), **Green (`#22C55E`)** = Jogging (រត់តិចៗ), **Orange (`#F59E0B`)** = Running (រត់លឿន), and **Red (`#EF4444`)** = Sprint (រត់ស្ទុះអស់ល្បឿន), complete with an interactive legend & toggle pill.
- **In-App Release Notes in Check Update Card**: Added a localized English & Khmer **What's New in v2.3.0** release notes panel inside the Profile Updates card.

## [2.0.1] - 2026-12-05
### Dynamic Island Navigation Dock & Clean Map Route Card
- **Dynamic Island Navigation Dock**: Redesigned the floating bottom navigation bar into an adaptive morphing Dynamic Island dock with spring-animated active tab pills (icon + localized English/Khmer label) and a live expanding telemetry header strip whenever an active workout is running or paused (displaying a pulsing status dot, live timer, current speed, and 1-tap jump to the active session).
- **Decluttered Map Screen & Context-Aware Route Replay**: Hid the **Replay Speed (`0.2x – 1.0x`)** selector and **`Routes (0)`** pill when no GPS route has been recorded yet or during active live tracking, so new sessions present a clean, focused full-width **Start GPS Track** card. Replay speed controls and **Replay Route** automatically appear when inspecting a recorded or saved route.

## [2.0.0] - 2026-12-05
### Khmer System Language (`ភាសាខ្មែរ`), 18 Themes + Custom Studio, Route Replay Speed (`0.2x–1.0x`), & Workout Music Hub
- **Bilingual System Language (`English` / `ភាសាខ្មែរ`)**: Added instant, zero-restart in-app language switching in Profile across Navigation, Home, Live Speed Studio, Gym Logger, Map, Progress, and Settings.
- **18 Curated Themes + Custom Theme Studio (with Collapsible Show/Hide Gallery)**: Added 10 new curated Light & Dark themes (including *Angkor Gold*, *Khmer Emerald*, *Velocity Cobalt*, *Sakura Sprint*, *Solar Citrus*, *Lavender Pulse*, *Crimson Nitro*, *Cyber Gold OLED*, *Titanium Blue*, and *Neon Magenta*) plus a **Custom Theme Builder** (12 color swatches, `#RRGGBB` hex input, and Light / Carbon Dark / True OLED Black surface modes with automatic WCAG contrast protection). Defaults to a clean **Compact 4-Theme View** with a **Show All (19) / Hide Themes** toggle and **All / Light / Dark** filter tabs.
- **Slow-Motion & Custom Map Route Replay Speed (`0.2x – 1.0x`)**: Added route replay speed presets (`0.2x`, `0.5x`, `0.6x`, `0.8x`, `1.0x`) and a custom `0.2x–1.0x` slider on both the Map and Post-Workout Summary screens.
- **Universal Workout Music Controller & Favourite Power Songs Tracker**: Built a zero-permission system media transport dock (`Previous`, `Play/Pause`, `Next` via Android `AudioManager`) + 1-tap external music app launcher (Spotify, YouTube Music, Apple Music, Samsung Music, etc.) and a Room-backed **Saved Workout Power Songs** database (`FavoriteMusicTrackEntity`) that plays saved PR/sprint tracks directly in your installed music app.
- **Upgraded Gym Strength Logger**: Added live **Total Session Volume (`kg`)**, **Estimated 1RM (Epley formula)**, and 1-tap `-5kg / -2.5kg / +2.5kg / +5kg / +10kg` plate stepper chips.

## [1.6.0] - 2026-12-05
### Clean Athlete Home Redesign & Focused Training Pillars
- Removed the cluttered 19-tile lifestyle grid (`Work`, `Chores`, `Finances`, `Hobbies`, `Spirituality`, etc.) from the Home screen to eliminate visual overload and restore a crisp, sports-first hierarchy.
- Added a **1-Tap Quick-Start Sport Launcher** (`Running`, `Cycling`, `Walking`, `Gym`) directly on Home that launches straight into the chosen tracker or Gym logger.
- Upgraded the Home hero card to display live GPS speed and Top Speed PRs from your local Room workout history alongside a direct Map shortcut, plus real workout-activity indicator dots on the weekly calendar strip.
- Replaced generic lifestyle categories with 9 authentic **Athletic Training Pillars** (`Running`, `Cycling`, `Walking`, `Gym`, `Sprinting`, `Trail`, `HIIT`, `Mobility`, `Recovery`) — shown as a sleek compact chip bar on Home with an on-demand **Edit** bottom sheet and streamlined Step 1 onboarding.
- Added automatic legacy category sanitization so existing users upgrading from v1.5.0 immediately get a clean athletic focus set.
- Redesigned the **AstraFit app launcher icon** into a bold, text-free geometric electric-lime velocity **A** mark on matte obsidian, with full adaptive mipmap densities and Android 13+ Material You monochrome themed icon support.

## [1.5.0] - 2026-12-05
### Advanced Speed Tracking System
- Built a complete real GPS Speed Tracking Engine using `FusedLocationProviderClient` with accuracy gating, teleportation jump rejection, stationary jitter filtering, spike-protected Max Speed confirmation, and live GPS signal quality monitoring.
- Added the live Speed Dashboard with smooth animated speed readout (`km/h`, `mph`, `m/s`), current & average pace (`min/km`, `min/mile`), live Canvas speed graph, 4 customizable Speed Zones (Walking, Jogging, Running, Sprint) per activity, automatic Sprint Detection, kilometer splits, acceleration tracking, and speed consistency analysis.
- Added Room Database local storage (`WorkoutEntity`, `LocationPointEntity`, `SpeedZoneEntity`) for full workout history, GPS route tracks, and speed zone analytics.
- Added a dedicated GPS & Speed Settings screen (units, GPS accuracy preference, Auto-Pause, Keep Screen On, Text-to-Speech Voice Coach categories, sprint thresholds, and per-activity speed zone sliders), Gym Indoor Rest Timer, Discard Workout confirmation, and a shareable Post-Workout Summary screen.
- Added 4-step pre-install APK verification (file size, SHA-256 release checksum, package ID/version, signing certificate) in the GitHub Releases updater.

## [1.2.6] - 2026-12-05
### True Persistent Release Signing Across GitHub Builds
- Fixed the root cause of signature conflicts between GitHub Releases (`1.2.2` -> `1.2.4` -> `1.2.5`): AI Studio excludes `debug.keystore.base64` on GitHub push, which caused each workflow run to generate a new random key. The GitHub Actions workflow now persists the release signing keystore automatically across runs via GitHub Actions Cache + 90-day workflow artifact backup (with `KEYSTORE_BASE64` secret priority).
- Upgraded the in-app Updates card so if a signing mismatch is ever detected, it offers direct "Save in Browser" and "Uninstall Old Version First" actions.

## [1.2.5] - 2026-12-05
### Keyless Live GPS Route Preview & Release v1.2.5
- Embedded a 100% keyless interactive live GPS route map preview directly inside the Activity tracker card for Running, Cycling, and Walking (powered by OpenStreetMap & Esri Satellite with zero API keys required).
- Upgraded GPS route polylines and live sonar dots to dynamically match your active AstraFit theme (plus a dedicated high-contrast cyan trail for Cycling).

## [1.2.4] - 2026-12-05
### Release v1.2.4
- Bumped release version to `1.2.4` (`versionCode 10204`) with permanent consistent APK signing for seamless one-tap in-app updates.
- Includes 8 curated Light & Dark themes, the 2-step first-time Focus & Theme setup flow, and upgraded screen transition animations.

## [1.2.2] - 2026-12-05
### Permanent Update Signing, 8 Themes & First-Time Setup
- Fixed Android "App not installed as package conflicts with an existing package" errors by permanently aligning GitHub Release APK signing with the repository's consistent signing certificate and deterministic SemVer `versionCode` (`10202`).
- Added 8 curated Light & Dark themes (Lime Studio, Stoic Mono, Matcha Calm, Arctic Sky, Obsidian Lime, Midnight Cyan, Ember Carbon, Ultraviolet) with smooth animated color transitions across every screen.
- Added a 2-step first-time setup flow (Focus & Activities squircle selector + live 8-theme gallery) plus an interactive Theme Studio and setup replay button in Profile.

## [1.2.1] - 2026-12-05
### Stability, Background Tracking & Map History
- Added screen-off background GPS & hardware step tracking via Location Foreground Service with live notification controls, accuracy/jitter filtering, speed telemetry, and Auto-Pause.
- Added Douglas-Peucker + Encoded Polyline route compression so multi-hour rides save completely, clickable saved route history & replay across Home, Progress, and Map, plus standard `.gpx` route export.
- Fixed launch crash on APKs built without bundled Firebase config via safe startup guards and local offline storage fallback; hid the Sign Out button in offline mode.
- Hardened foreground notification icon with a monochrome vector drawable and aligned GitHub Releases auto-publishing with `MEYYYNASH/AstraFit`.

## [1.2.0] - 2026-12-05
### Redesign & Features
- Premium Material 3 redesign with soft off-white light surfaces, deep obsidian dark theme, `28dp` rounded cards, `#C6F24E` lime accent, pastel stat tiles (Mint, Peach, Lilac, Rose), single geometric font (`Plus Jakarta Sans`), and thin line icons with zero emojis.
- Floating dark bottom bar with a spring-driven sliding lime pill under the active icon and a lime `+` button opening a quick activity logger bottom sheet.
- Redesigned Home screen with week strip, today summary card, 4 animated pastel goal ring tiles, shimmer loading placeholders, and recent sessions feed.
- Native self-drawing GPS route animation on keyless OpenStreetMap & Esri satellite tiles (eliminating Carto API key errors).
- Upgraded Progress screen with animated weekly goal and category bars plus suggested AI Coach prompt chips.
- New dark Updates card in Profile featuring a circular version & download progress ring, Stable/Beta channel switch, GitHub Releases (`meyastra/AstraFit`) changelog & APK size inspection, streaming APK download, and direct Android package install.
- System-wide reduced-motion support respecting Android's `ANIMATOR_DURATION_SCALE`.

## [1.0.0] - 2026-12-05
- Initial AstraFit release with Firebase Cloud Firestore, Google Sign-In, live GPS tracking, Gym strength logger, and AI Coach.
