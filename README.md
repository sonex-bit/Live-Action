# Live Action [v1.0] — Recuperación Mental (PWA + APK)

Aplicación minimalista B&N OLED para seguimiento diario de sueño, energía mental, estrés/cortisol y hábitos antiestrés.

## Contenido del proyecto
- `index.html` / `Live-Action-1.0.html` — App web completa (Fases 1–6: B&N OLED, Orca monospace, 3 gráficos Chart.js monocromáticos, navegación inferior Android-first y optimización de batería).
- `manifest.json`, `sw.js`, `icon-192.png`, `icon-512.png`, `icon-maskable-512.png`, `icon.svg` — Archivos PWA offline-first.
- `android_app/` — Contenedor nativo Android WebView en Java (cero dependencias externas).
- `.github/workflows/build_apk.yml` — Compilación automática del archivo `.apk` en GitHub Actions.

## Opción 1: APK automático con GitHub Actions
1. Sube esta carpeta a tu repositorio `https://github.com/sonex-bit/Live-Action.git`.
2. Ve a la pestaña **Actions** en GitHub.
3. Abre la ejecución más reciente (tarda ~2 minutos).
4. En **Artifacts**, descarga **Live-Action-APK**, descomprime el ZIP e instala `app-debug.apk`.

## Opción 2: GitHub Pages + PWABuilder
1. En GitHub: **Settings → Pages → Source: Deploy from a branch → main / (root) → Save**.
2. Tu URL será `https://sonex-bit.github.io/Live-Action/`.
3. Pégala en https://www.pwabuilder.com/ → **Package for stores → Android → Generate Package**.

## Prueba local rápida en Termux
```bash
python3 -m http.server 8080
```
Abre `http://127.0.0.1:8080` en tu navegador.
