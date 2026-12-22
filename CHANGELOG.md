# Changelog

Seguimos [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y [Semantic Versioning](https://semver.org/lang/es/).

## [2.4.2] — Carpetas magnéticas, Bienvenida personalizable y Flash sutil
- **Bienvenida tipo iPhone con personalización:** Nuevo paso **Tu estilo** dentro de la guía inicial para elegir tema, acento y cristal con vista previa en vivo, conservando perfil, demo de 3 pestañas y avisos, con entrada más fluida.
- **Lógica magnética en carpetas y tarjetas:** Cuando hay tarjetas apiladas arriba o abajo (como *Hábitos* y *Nota mental*), al arrastrar se atraen, se redistribuyen con animación FLIP a 60 fps y guardan su orden; si no hay elementos arriba ni abajo, regresan suavemente a su lugar con rebote elástico.
- **Flash sutil en el logotipo:** Destello especular breve en el emblema al cambiar entre temas *Black*, *Noche* y *Claro*.
- **Detalle navideño temporal:** Pequeño pompón rojo y verde sobre la cabecera hasta el 23 de diciembre a las 13:00 (hora local), ocultándose automáticamente después.
- **Optimización extrema a 60 fps:** Arrastre de la barra inferior en `requestAnimationFrame` sin recalcular geometría por evento, cacheo de indicadores de deslizamiento, `content-visibility: auto` en el historial y limpieza de estilos sin uso.

## [2.4.1] — Fluidez total, iconos sin parpadeo y Parches OTA directos
- **Cero parpadeo en iconos (`flick` resuelto):** Eliminadas las capas con composición `xor` sobre `backdrop-filter`, animaciones de opacidad/escala en pestañas activas y filtros de desenfoque infinitos que forzaban repintado de SVG en WebView; todos los iconos permanecen estables en capa GPU dedicada.
- **Arrastre y desplazamiento más fluidos:** Movimiento de ventanas Liquid Glass agrupado por `requestAnimationFrame`, aislamiento de cálculo de layout por tarjeta (`contain: layout style`) y limpieza de bucles repetidos en preferencias visuales.
- **Parches directos sin recompilar APK (OTA):** Nuevo `patch.json`, activación automática en `sw.js` (`skipWaiting`) y descargador nativo en `MainActivity.java` (`ota_www/`) que actualiza la app directo cuando publicas mejoras web sin pasar por GitHub Releases.
- **Android APK (`versionCode 10`):** Puente nativo OTA y activos sincronizados a `2.4.1` (`live-action-v2.4.1`).

## [2.4.0] — Ventanas móviles Liquid Glass, Bienvenida Apple y UI limpia
- **Ventanas móviles Liquid Glass:** Todas las tarjetas, paneles de avisos, modales, bienvenida y la mini-barra de respiración se pueden agarrar por su asa superior y mover libremente por cualquier zona de la pantalla con brillo especular dinámico, botón `Centrar` o doble toque para volver a su sitio.
- **Bienvenida inicial estilo Apple:** Flujo guiado al iniciar v2.4.0 (con opción **Omitir**, **Atrás** / **Siguiente** / **Empezar a usar**) que explica la app, solicita **edad**, **peso** y **meta de sueño**, muestra una vista previa interactiva de las **3 pestañas** (`Hoy`, `Gráficos`, `Tabla`) y configura **notificaciones**. Reabrible desde **Ajustes → Perfil y Avisos → Ver guía**.
- **Limpieza de redundancias:** Eliminados textos repetidos, indicadores innecesarios y ruido visual para una experiencia más clara, directa y consistente.
- **Android APK (`versionCode 9`):** Puente nativo y activos sincronizados a `2.4.0` (`live-action-v2.4.0`).

## [2.3.2] — Filosofía Apple, Dock deslizable fluido y Firma Alfa
- **Toque Apple HIG:** Superficies Liquid Glass con mayor saturación/esmerilado, bordes finos (`0.5px`), curvas elásticas tipo spring, tipografía del sistema más nítida y espaciado respirable.
- **Barra inferior con cápsula deslizante fluida:** Nueva cápsula de cristal (`dock-indicator`) que se desliza suavemente al tocar **Hoy**, **Gráficos** o **Tabla** y también sigue el dedo al arrastrar horizontalmente con respuesta háptica sutil.
- **Personalización ampliada en Ajustes:** Vista previa en vivo arriba del panel **Visual**, iconos agrupados tipo iOS en cada fila y nuevos controles de **Tipografía** (`Sistema` / `Editorial` / `Mono`), **Espaciado** (`Amplio` / `Compacto`) y **Movimiento** (`Fluido` / `Reducido`).
- **Firma de autor:** Pie minimalista en **Ajustes** con **`Hecho por Alfa`** y el emblema del infinito en negro mate.
- **Android APK (`versionCode 7`):** Activos web sincronizados y puente nativo actualizado a `2.3.2`.

## [2.3.1] — Pulido total, Offline real y Simulador en vivo
- **Simulador en vivo:** La curva *Energía vs. Cortisol* y los controles del simulador ahora viven juntos en el mismo panel para ver cada cambio al instante.
- **Gráficas 100% offline desde el primer arranque:** `Chart.js v4.4.7` (`chart.umd.min.js`) incluido localmente en el proyecto y en el APK.
- **Primera experiencia guiada y lectura diaria:** Botones rápidos (`Primer registro` / `Ver ejemplo (5d)`) cuando no hay datos, estados vacíos claros en gráficas/tabla y consejo contextual bajo el porcentaje diario.
- **Respiración 4-6 mejorada:** Pantalla siempre encendida durante la sesión (`Wake Lock` + `setKeepScreenOn` nativo Android) y vibración diferenciada en cada cambio de *Inhala* a *Exhala*.
- **Notificaciones Android precisas:** `ReminderReceiver` abre directamente el slide de **Respirar 4-6** o **Registro diario** según el aviso.
- **Consistencia y compartible:** Umbral de fatiga unificado (`< 48%`), calibración real con edad y peso, resumen semanal compartible (`Resumen 7d`), corrección de referencia residual al abrir Ajustes y `README.md` actualizado.

## [2.3.0] — 100% Local y Privado (Sin cuentas)
- **Sin cuentas ni nube obligatoria:** Se eliminó el registro e inicio de sesión con Google/Firebase para simplificar el uso inmediato y garantizar privacidad 100% local offline-first.
- **Bóveda directa en 3 paneles:** Ajustes reorganizados en `Visual`, `Sueño y Avisos` y `Bóveda` con respaldo rápido en JSON/CSV y compartir nativo (`Android Share Sheet` / `Web Share`).
- **Android APK (`versionCode 5`):** Atajo `Bóveda` actualizado al nuevo índice y puente nativo optimizado sin configuraciones externas.

## [2.2.0] — Swipe-First, Liquid Glass Vivo y Apple PWA
- **Navegación horizontal sólida (sin scroll largo):** En **Hoy**, **Gráficos** y **Bóveda de Ajustes**, desliza lateralmente entre tarjetas/paneles (`Resumen`, `Registro`, `Respirar 4-6`, `Hábitos`, `Gráficos`, `Simulador`) con transiciones fluidas y sincronización automática con los chips superiores.
- **Liquid Glass vivo y personalización completa:** Nuevo dock inferior con brillo especular animado y halo adaptable al acento elegido; **3 temas** (`Black OLED`, `Crepuscular`, `Normal`) y **5 colores de acento** (`Esmeralda`, `Cian`, `Ámbar`, `Violeta`, `Mono`), además de modo `OLED Plano` de ultra bajo consumo.
- **Iconografía minimalista renovada:** Iconos vectoriales uniformes en toda la interfaz, barra inferior y launcher adaptativo + `apple-touch-icon.png` (180x180) para iPhone/iPad.
- **Bóveda de Ajustes simplificada y perfil calibrable:** Edad, peso y metas editables de forma intuitiva, compartir respaldos con el menú nativo (`Android Share Sheet` / `Web Share`), atajos del ícono en Android (`shortcuts.xml`) y pausa automática en segundo plano para máxima duración de batería.

## [2.1.0] — APK Premium y Notificaciones Nativas
- Permiso `POST_NOTIFICATIONS` (Android 13+), canales dedicados, programación persistente con `AlarmManager`/`BootReceiver`, Adaptive Icons y puente háptico.

## [2.0.0] — Liquid Glass OLED
- Rediseño Liquid Glass OLED (`Black` / `Normal`), dock flotante, mini-barra continua de respiración y verificador in-app con `update.json`.

## [1.0.0] — Portada y Releases directos
- CI/CD `.github/workflows/build_apk.yml`, B&N OLED y PWA (`live-action-v1.0.0`).
