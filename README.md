<p align="center">
  <img src="icon-192.png" width="104" alt="Live Action logo" />
</p>

<h1 align="center">Live Action v2.4.1</h1>

<p align="center">
  <strong>Recuperación mental · Liquid Glass vivo · Android APK + Apple PWA (100% local)</strong><br />
  Seguimiento diario de sueño, energía mental, estrés/cortisol, Respirar 4-6 y hábitos antiestrés.<br />
  <sub>Sin cuentas, sin nube obligatoria y 100% offline-first desde el primer arranque.</sub>
</p>

<p align="center">
  <a href="https://github.com/sonex-bit/Live-Action/releases/latest">
    <img src="https://img.shields.io/github/v/release/sonex-bit/Live-Action?label=Descargar%20APK&color=10B981&labelColor=0B0D10&style=for-the-badge" alt="Última versión" />
  </a>
  <a href="https://github.com/sonex-bit/Live-Action/actions/workflows/build_apk.yml">
    <img src="https://github.com/sonex-bit/Live-Action/actions/workflows/build_apk.yml/badge.svg" alt="Build APK" />
  </a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-111827?style=flat-square" alt="Android" />
  <img src="https://img.shields.io/badge/iOS%20PWA-Safari-111827?style=flat-square" alt="iOS PWA" />
  <img src="https://img.shields.io/badge/Privacidad-100%25%20local-059669?style=flat-square" alt="Privacidad local" />
</p>

---

## Descarga e instalación

### Android (APK nativo)
1. Abre **[Releases → Última versión](https://github.com/sonex-bit/Live-Action/releases/latest)**.
2. En **Assets**, toca **`Live-Action-v2.4.1.apk`** para instalar directo (sin ZIP).
3. Abre el archivo descargado y pulsa **Instalar**.

### Apple iPhone / iPad (PWA instalable)
1. Abre la web de Live Action en **Safari**.
2. Toca **Compartir → Añadir a pantalla de inicio**.
3. Funciona a pantalla completa con ícono dedicado (`apple-touch-icon.png`) y soporte offline.

<details>
<summary><strong>Verificar integridad (SHA-256)</strong></summary>

```bash
sha256sum -c Live-Action-v2.4.1.apk.sha256
```

</details>

---

## Características principales (v2.4.1)

* **Fluidez sin parpadeo y parches OTA directos:** Iconos estables en capa GPU sin *flick* al tocar o cambiar de pestaña, arrastre a 60 fps (`requestAnimationFrame`) y actualizaciones automáticas vía `patch.json` sin recompilar APK.
* **Ventanas móviles Liquid Glass:** Arrastra libremente cualquier tarjeta o panel por su barra superior con brillo especular vivo y reubicación rápida con un toque.
* **Bienvenida inicial estilo Apple:** Guía de inicio con perfil (edad, peso y meta de sueño), ejemplo interactivo de 3 pestañas (`Hoy`, `Gráficos`, `Tabla`), avisos y botón **Omitir**.
* **Filosofía Apple Liquid Glass:** superficies esmeriladas con bordes finos, curvas *spring* y dock inferior con cápsula deslizante fluida (al tocar o arrastrar con el dedo).
* **Navegación lateral sólida (swipe-first):** desliza horizontalmente en **Hoy**, **Gráficos** y **Bóveda de Ajustes** sin scroll vertical largo.
* **Personalización completa con vista previa en vivo:** 3 temas (`Black OLED`, `Noche`, `Claro`), 5 acentos, `Glass` / `OLED`, desenfoque, **Tipografía** (`Sistema` / `Editorial` / `Mono`), **Espaciado** (`Amplio` / `Compacto`), bordes, tamaño de texto y **Movimiento** (`Fluido` / `Reducido`).
* **Simulador en vivo 100% offline:** la curva *Energía vs. Cortisol* se actualiza al instante al mover los sliders gracias a `Chart.js v4.4.7` incluido localmente.
* **Lectura diaria inteligente:** consejo breve y accionable bajo tu porcentaje de disponibilidad mental, además de bienvenida guiada si aún no tienes registros.
* **Respirar 4-6 mejorado:** 10 ciclos (4 s inhalar / 6 s exhalar) con vibración diferenciada en cada fase, audio opcional y pantalla siempre encendida (`Wake Lock` + nativo Android).
* **Notificaciones nativas Android precisas:** canales dedicados, `AlarmManager`/`BootReceiver` y acceso directo exacto al slide de **Respirar 4-6** o **Registro diario**.
* **Bóveda de Ajustes en 3 paneles:** `Visual`, `Sueño y Avisos` y `Bóveda` con **Resumen 7d compartible**, respaldo/importación **JSON**, exportación **CSV** y firma *Hecho por Alfa* ∞.
* **Privacidad total:** sin registro, sin rastreo y sin servidores externos.

---

## Ficha técnica

| Campo | Detalle |
| :--- | :--- |
| **Versión actual** | `v2.4.1` (`versionCode 10`) |
| **Sistema operativo** | Android 7.0+ (API `24`–`34`) · iOS/iPadOS Safari PWA |
| **Package ID** | `com.liveaction.tracker` |
| **Caché PWA** | `live-action-v2.4.1` (incluye `chart.umd.min.js`) |
| **Privacidad** | 100% local (`localStorage`), sin cuentas ni telemetría |
| **Publicación** | GitHub Actions → Releases (`.apk`, `.sha256`, `update.json`) |

---

## Estructura del proyecto

* `index.html`, `chart.umd.min.js`, `manifest.json`, `sw.js` — App principal offline-first
* `icon.svg`, `icon-192.png`, `icon-512.png`, `icon-maskable-512.png`, `apple-touch-icon.png` — Íconos Android y Apple
* `android_app/` — Contenedor Android nativo (`com.liveaction.tracker`, notificaciones, atajos y Share Sheet)
* `.github/workflows/build_apk.yml` — Compuerta QA, compilación APK y Releases automáticos
* `CHANGELOG.md` y `docs/ACTUALIZACIONES.md` — Historial de versiones y guía de actualización

---

## Reportes y sugerencias

* [Reportar un error](https://github.com/sonex-bit/Live-Action/issues/new?template=bug_report.yml)
* [Proponer una mejora](https://github.com/sonex-bit/Live-Action/issues/new?template=feature_request.yml)
