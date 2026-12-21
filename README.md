<p align="center">
  <img src="icon-192.png" width="104" alt="Live Action logo" />
</p>

<h1 align="center">Live Action [v1.0]</h1>

<p align="center">
  <strong>Recuperación mental · B&amp;N OLED · Android APK + PWA Offline-First</strong><br />
  Seguimiento diario de sueño, energía mental, estrés/cortisol y hábitos antiestrés con datos 100% locales.<br />
  <sub>Parte del ecosistema <strong>Proyectos Alfa</strong></sub>
</p>

<p align="center">
  <a href="https://github.com/sonex-bit/Live-Action/releases/latest">
    <img src="https://img.shields.io/github/v/release/sonex-bit/Live-Action?label=Descargar%20APK&color=000000&labelColor=111111&style=for-the-badge" alt="Última versión" />
  </a>
  <a href="https://github.com/sonex-bit/Live-Action/actions/workflows/build_apk.yml">
    <img src="https://github.com/sonex-bit/Live-Action/actions/workflows/build_apk.yml/badge.svg" alt="Build APK" />
  </a>
  <img src="https://img.shields.io/badge/Android-Android%207.0%2B-222222?style=flat-square" alt="Android" />
  <img src="https://img.shields.io/badge/PWA-Offline--First-444444?style=flat-square" alt="PWA Offline-First" />
</p>

---

## Descarga e instalación

> [!TIP]
> **Instalación directa (sin ZIP):** descarga el `.apk` desde **Releases**, no desde *Actions*.

1. Abre **[Releases → Última versión](https://github.com/sonex-bit/Live-Action/releases/latest)**.
2. Baja a **Assets** y toca **`Live-Action-v1.0.0.apk`**.
3. Abre el archivo descargado y pulsa **Instalar** *(si Android lo pide, habilita fuentes desconocidas)*.

<details>
<summary><strong>Verificar integridad (SHA-256)</strong></summary>

```bash
sha256sum -c Live-Action-v1.0.0.apk.sha256
```

</details>

---

## Características

* **HOY:** registro diario de sueño, energía mental, estrés/cortisol, **Respirar 4-6** (10 ciclos, 1 Hz, audio opcional) y **Descarga mental**.
* **GRÁFICOS:** 3 gráficos monocromáticos **Chart.js v4.4.7** (`chart-main`, `chart-sleep`, `chart-consistency`) y simulador configurable.
* **TABLA y METAS:** búsqueda con *debounce* (`250 ms`), controles `≥ 44px`, respaldo **CSV/JSON** y claves `localStorage` compatibles.
* **Batería y CPU (Fase 5):** estética **B&N OLED** (`#000000`/`#ffffff`), tipografía monoespaciada `tabular-nums`, sin animaciones pesadas y limpieza de timers/listeners.
* **Offline-First (Fase 6):** `manifest.json` (`standalone`, `portrait-primary`) y Service Worker `sw.js` (`live-action-v1.0.0`).

---

## Ficha técnica

| Campo | Detalle |
| :--- | :--- |
| **Versión actual** | `v1.0.0` (`versionCode 1`) |
| **Sistema operativo** | Android 7.0+ (API mínima `24`, objetivo `34`, compilado `34`) |
| **Package ID** | `com.liveaction.tracker` |
| **Caché PWA** | `live-action-v1.0.0` |
| **Privacidad** | 100% local (`localStorage`), sin cuentas ni telemetría |
| **Publicación** | GitHub Actions → Releases (`.apk`, `.sha256`, `update.json`) |

---

## APK vs PWA

| Característica | APK Android (Releases) | PWA Web (Navegador) |
| :--- | :--- | :--- |
| **Instalación** | 1 toque desde `Releases` | *Añadir a pantalla de inicio* (GitHub Pages) |
| **Uso offline** | Nativo desde el primer arranque | Tras abrirla una vez con internet |
| **Actualizaciones** | Manual o vía `update.json` (v2.0) | Automática mediante `sw.js` |

---

## Actualizaciones y hoja de ruta

> [!IMPORTANT]
> Antes de actualizar manualmente, exporta tu respaldo desde **METAS → Exportar JSON**.

* **Última versión:** `https://github.com/sonex-bit/Live-Action/releases/latest`
* **Manifiesto v2.0:** `https://github.com/sonex-bit/Live-Action/releases/latest/download/update.json`
* **Guía completa (`v1.0 → v2.0` + keystore):** [`docs/ACTUALIZACIONES.md`](docs/ACTUALIZACIONES.md)
* **v2.0 (rama `v2.0`):** verificador in-app con permiso del usuario y firma persistente Release.

---

## Estructura y soporte

* `index.html` / `Live-Action-1.0.html` — App principal (Fases 1–6)
* `manifest.json`, `sw.js`, `icon-*.png`, `icon.svg` — Recursos PWA e íconos OLED
* `android_app/` — Contenedor Android WebView (`com.liveaction.tracker`)
* `.github/workflows/build_apk.yml` — QA + APK + Releases + `update.json`
* `docs/ACTUALIZACIONES.md` y `CHANGELOG.md` — Guías y control de cambios
* **Reportes:** [Error](https://github.com/sonex-bit/Live-Action/issues/new?template=bug_report.yml) · [Propuesta v2.0](https://github.com/sonex-bit/Live-Action/issues/new?template=feature_request.yml)

## Proyectos Alfa

| Proyecto | Estado | Descripción |
| :--- | :--- | :--- |
| **[Live Action](https://github.com/sonex-bit/Live-Action)** | `v1.0` Estable | Tracker B&N OLED de recuperación mental, sueño y estrés |
| **NFC Security Block** | En desarrollo | Seguridad y auditoría para etiquetas NFC |
| **Hotpon Insurgencia** | En desarrollo | Auditoría de interfaces, enlace local y ahorro de cuota |
