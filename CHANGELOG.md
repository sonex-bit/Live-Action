# Changelog

Follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.4.4] — Custom Push Reminders, Quiet Hours & 10-Min Snooze
- **Custom push reminder system:** Added full reminder rules supporting fixed times or repeating intervals inside a time window, active weekday selection, quick templates, and category indicators.
- **Quiet Hours & Silent channel:** Added configurable Quiet Hours (`quietHoursEnabled`, `quietStart`, `quietEnd`) and a dedicated low-importance silent Android channel (`liveaction_silent`) plus soft/default tones.
- **10-minute Snooze (`+10 min`):** Added notification snooze action (`sw.js` `notificationclick` + in-app `notif-snooze-bar` countdown) and per-card `+10 min` button.
- **Android APK (`versionCode 13`):** Added native custom rule scheduling, quiet-hour checks, and silent channel handling in `NotificationHelper.java` and `ReminderReceiver.java`; synced web assets to `live-action-v2.4.4`.

## [2.4.3] — Interactive Seasonal Snow Overlay
- **One-time interactive snow canvas:** Added a full-screen interactive snow overlay (`SNOW_SEASON_VERSION = '2.4.3'`) where tapping disintegrates falling snowflakes into shards, shown once per season until Dec 23, 13:00 local time.
- **Android APK (`versionCode 12`):** Synced web assets and service worker cache to `2.4.3`.

## [2.4.2] — Magnetic Folders, Customizable Onboarding & Subtle Logo Flash
- **iPhone-style customizable onboarding:** Added the **Your Style** step inside the onboarding flow to pick theme, accent, and glass mode with live preview alongside profile setup, 3-tab interactive demo, and notification permissions.
- **Magnetic folder & card snapping:** Stacked cards (such as *Habits* and *Mental Note*) attract, reorder with 60 fps FLIP animation, and persist order locally; standalone cards smoothly bounce back to position.
- **Subtle logo flash:** Brief specular shimmer on the brand emblem when switching between *Black*, *Dusk*, and *Light* themes.
- **Seasonal detail:** Temporary red-and-green pom-pom badge over the header until Dec 23 at 13:00 local time, auto-hiding afterward.
- **60 fps performance optimization:** `requestAnimationFrame`-throttled dock dragging without per-event geometry recalculation, cached swipe indicators, `content-visibility: auto` in history, and CSS cleanup.

## [2.4.1] — Total Fluidity, Flicker-Free Icons & Direct OTA Patches
- **Zero icon flicker (`flick` fixed):** Removed `xor` compositing layers over `backdrop-filter`, active-tab opacity/scale animations, and infinite blur filters that triggered SVG repaints in WebView; icons stay pinned on dedicated GPU layers.
- **Smoother drag & scroll:** Liquid Glass window dragging batched via `requestAnimationFrame`, per-card layout containment (`contain: layout style`), and deduplicated visual preference loops.
- **Direct OTA patches without rebuilding APK:** Added `patch.json`, automatic `sw.js` activation (`skipWaiting`), and native downloader in `MainActivity.java` (`ota_www/`) to apply web updates directly.
- **Android APK (`versionCode 10`):** Native OTA bridge and assets synced to `2.4.1` (`live-action-v2.4.1`).

## [2.4.0] — Movable Liquid Glass Windows, Apple Onboarding & Clean UI
- **Movable Liquid Glass windows:** Grab any card, alert panel, modal, onboarding sheet, or breathing mini-bar by its top handle to move it freely across the screen with dynamic specular highlights, `Center` reset button, or double-tap reset.
- **Apple-style onboarding:** Guided launch flow (with **Skip**, **Back** / **Next** / **Get Started**) explaining the app, collecting **age**, **weight**, and **sleep goal**, previewing the **3 tabs** (`Today`, `Charts`, `Table`), and configuring **notifications**. Reopenable from **Settings → Profile & Alerts → View guide**.
- **Redundancy cleanup:** Removed duplicate labels, unnecessary indicators, and visual clutter for a sharper, cleaner experience.
- **Android APK (`versionCode 9`):** Native bridge and assets synced to `2.4.0` (`live-action-v2.4.0`).

## [2.3.2] — Apple Philosophy, Fluid Sliding Dock & Alfa Signature
- **Apple HIG polish:** Higher-saturation frosted Liquid Glass surfaces, hairline (`0.5px`) borders, spring animations, crisper system typography, and breathable spacing.
- **Fluid sliding dock pill:** New glass capsule (`dock-indicator`) that glides smoothly when tapping **Today**, **Charts**, or **Table** and tracks horizontal finger drags with subtle haptic feedback.
- **Expanded Settings customization:** Live preview above **Visual**, iOS-style grouped row icons, and controls for **Typography** (`System` / `Editorial` / `Mono`), **Density** (`Airy` / `Compact`), and **Motion** (`Fluid` / `Reduced`).
- **Author signature:** Minimalist footer in **Settings** featuring **`Hecho por Alfa`** and the matte-black infinity emblem.
- **Android APK (`versionCode 7`):** Web assets synced and native bridge updated to `2.3.2`.

## [2.3.1] — Total Polish, True Offline & Live Simulator
- **Live simulator:** The *Energy vs. Cortisol* curve and simulator sliders now live together in the same panel for instant feedback.
- **100% offline charts from first launch:** `Chart.js v4.4.7` (`chart.umd.min.js`) bundled locally in both the web app and APK.
- **Guided first-run & daily insights:** Quick actions (`First entry` / `View sample (5d)`) when empty, clean empty states in charts/table, and actionable daily advice under the readiness score.
- **Improved 4-6 Breathing:** Screen stays awake during sessions (`Wake Lock` + native Android `setKeepScreenOn`) with distinct haptic cues between *Inhale* and *Exhale*.
- **Precise Android notifications:** `ReminderReceiver` opens directly to the **4-6 Breathing** or **Daily Log** slide based on the reminder.
- **Consistency & sharing:** Unified fatigue threshold (`< 48%`), age/weight calibration, shareable 7-day summary (`7d Summary`), residual Settings reference fix, and updated `README.md`.

## [2.3.0] — 100% Local & Private (No Accounts)
- **No accounts or mandatory cloud:** Removed Google/Firebase sign-in for instant access and 100% local offline-first privacy.
- **3-panel direct Vault:** Settings reorganized into `Visual`, `Sleep & Alerts`, and `Vault` with fast JSON/CSV backup and native sharing (`Android Share Sheet` / `Web Share`).
- **Android APK (`versionCode 5`):** Updated `Vault` launcher shortcut and streamlined native bridge without external configuration.

## [2.2.0] — Swipe-First, Living Liquid Glass & Apple PWA
- **Solid horizontal navigation:** Swipe laterally across **Today**, **Charts**, and **Settings Vault** cards/panels with smooth transitions and top chip sync.
- **Living Liquid Glass & full theming:** Specular animated dock with accent-adaptive glow, **3 themes** (`Black OLED`, `Dusk`, `Light`), **5 accents**, and ultra-low-power `Flat OLED` mode.
- **Minimalist iconography:** Unified vector icons across UI, bottom dock, adaptive Android launcher icons, and `apple-touch-icon.png` (180x180) for iPhone/iPad.
- **Simplified Settings & calibratable profile:** Editable age, weight, and goals, native Share Sheet backups, Android `shortcuts.xml`, and automatic background pause for battery efficiency.

## [2.1.0] — Premium APK & Native Notifications
- `POST_NOTIFICATIONS` permission (Android 13+), dedicated notification channels, persistent scheduling via `AlarmManager`/`BootReceiver`, Adaptive Icons, and haptic bridge.

## [2.0.0] — Liquid Glass OLED
- Liquid Glass OLED redesign (`Black` / `Light`), floating dock, continuous breathing mini-bar, and in-app updater using `update.json`.

## [1.0.0] — Initial Release & Direct Builds
- CI/CD `.github/workflows/build_apk.yml`, B&N OLED theme, and offline PWA (`live-action-v1.0.0`).
