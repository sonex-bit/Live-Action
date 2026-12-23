<p align="center">
  <img src="icon-192.png" width="104" alt="Live Action logo" />
</p>

<h1 align="center">Live Action v2.4.4</h1>

<p align="center">
  <strong>Mental recovery · Living Liquid Glass · Android APK + Apple PWA (100% local)</strong><br />
  Daily tracking for sleep, mental energy, stress/cortisol, 4-6 Breathing, and anti-stress habits.<br />
  <sub>No accounts, no mandatory cloud, and 100% offline-first from the very first launch.</sub>
</p>

<p align="center">
  <a href="https://github.com/sonex-bit/Live-Action/releases/latest">
    <img src="https://img.shields.io/github/v/release/sonex-bit/Live-Action?label=Download%20APK&color=10B981&labelColor=0B0D10&style=for-the-badge" alt="Latest release" />
  </a>
  <a href="https://github.com/sonex-bit/Live-Action/actions/workflows/build_apk.yml">
    <img src="https://github.com/sonex-bit/Live-Action/actions/workflows/build_apk.yml/badge.svg" alt="Build APK" />
  </a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-111827?style=flat-square" alt="Android" />
  <img src="https://img.shields.io/badge/iOS%20PWA-Safari-111827?style=flat-square" alt="iOS PWA" />
  <img src="https://img.shields.io/badge/Privacy-100%25%20local-059669?style=flat-square" alt="Local privacy" />
</p>

---

## Download & Installation

### Android (Native APK)
1. Open **[Releases → Latest version](https://github.com/sonex-bit/Live-Action/releases/latest)**.
2. Under **Assets**, tap **`Live-Action-v2.4.4.apk`** to install directly (no ZIP).
3. Open the downloaded file and tap **Install**.

### Apple iPhone / iPad (Installable PWA)
1. Open the Live Action web app in **Safari**.
2. Tap **Share → Add to Home Screen**.
3. Runs full-screen with a dedicated icon (`apple-touch-icon.png`) and full offline support.

<details>
<summary><strong>Verify Integrity (SHA-256)</strong></summary>

```bash
sha256sum -c Live-Action-v2.4.4.apk.sha256
```

</details>

---

## Key Features (v2.4.4)

* **Advanced Custom Push Notifications:** Create custom reminders by fixed time or repeating interval, choose active weekdays, set Quiet Hours, pick tones (Default, Soft, or Silent), use quick templates, and snooze reminders for **10 minutes** directly from notifications or reminder cards.
* **Direct OTA Web Patches:** Automatic updates via `patch.json`, Service Worker `skipWaiting`, and native Android `ota_www/` caching so web improvements roll out without rebuilding the APK.
* **Interactive Seasonal Snow Overlay:** One-time interactive snow canvas (`v2.4.3`) where snowflakes scatter on touch.
* **60 fps Fluidity & Magnetic Folders:** Drag stacked cards to attract and reorder them with local persistence (or smooth spring-back when alone), `requestAnimationFrame` dock dragging, and isolated card layout rendering.
* **Customizable Apple-Style Onboarding:** Guided setup covering profile (age, weight, sleep goal), live theme/accent/glass preview, interactive 3-tab demo (`Today`, `Charts`, `Table`), notification setup, and **Skip** option.
* **Apple Liquid Glass Design:** Frosted surfaces with hairline borders, spring motion curves, and a floating bottom dock with a sliding glass indicator pill.
* **Swipe-First Horizontal Navigation:** Swipe sideways across **Today**, **Charts**, and **Settings Vault** without long vertical scrolling.
* **Full Live Customization:** 3 themes (`Black OLED`, `Dusk`, `Light`), 5 accents, `Glass` / `OLED` modes, blur control, typography (`System` / `Editorial` / `Mono`), density (`Airy` / `Compact`), corner radius, text size, and motion (`Fluid` / `Reduced`).
* **100% Offline Live Simulator:** The *Energy vs. Cortisol* curve updates instantaneously as you adjust sliders using locally bundled `Chart.js v4.4.7`.
* **4-6 Breathing Session:** 10 cycles (4s inhale / 6s exhale) with phase-distinct haptics, optional audio cues, and keep-screen-awake (`Wake Lock` + native Android).
* **Precision Android Notifications:** Dedicated notification channels (`liveaction_reminders`, `liveaction_breathing`, `liveaction_silent`, `liveaction_updates`), `AlarmManager`/`BootReceiver` persistence, and deep links straight to **4-6 Breathing** or **Daily Log**.
* **3-Panel Settings Vault:** `Visual`, `Sleep & Alerts`, and `Vault` with shareable **7d Summary**, **JSON** backup/import, **CSV** export, and *Made by Alfa* ∞ signature.
* **Total Privacy:** No accounts, no tracking, and no external servers.

---

## Technical Specs

| Field | Detail |
| :--- | :--- |
| **Current version** | `v2.4.4` (`versionCode 13`) |
| **Operating system** | Android 7.0+ (API `24`–`34`) · iOS/iPadOS Safari PWA |
| **Package ID** | `com.liveaction.tracker` |
| **PWA Cache** | `live-action-v2.4.4` (includes local `chart.umd.min.js`) |
| **Privacy** | 100% local (`localStorage`), zero accounts or telemetry |
| **Release Pipeline** | GitHub Actions → Releases (`.apk`, `.sha256`, `update.json`) |

---

## Project Structure

* `index.html`, `chart.umd.min.js`, `manifest.json`, `patch.json`, `sw.js` — Offline-first main web app & OTA manifest
* `icon.svg`, `icon-192.png`, `icon-512.png`, `icon-maskable-512.png`, `apple-touch-icon.png` — Android and Apple icons
* `android_app/` — Native Android wrapper (`com.liveaction.tracker`, notifications, shortcuts, OTA loader, and Share Sheet)
* `.github/workflows/build_apk.yml` — QA gate, APK compilation, and automated GitHub Releases
* `CHANGELOG.md` and `docs/ACTUALIZACIONES.md` — Version history and release/OTA update guide

---

## Bug Reports & Feature Requests

* [Report a bug](https://github.com/sonex-bit/Live-Action/issues/new?template=bug_report.yml)
* [Request a feature](https://github.com/sonex-bit/Live-Action/issues/new?template=feature_request.yml)
