# Guía de Actualizaciones (`v1.0 → v2.0`)

## 1. Flujo para publicar v2.0
1. Crea rama aislada: `git pull --tags origin main && git checkout -b v2.0`
2. Sube `versionCode` / `versionName` en `android_app/app/build.gradle.kts` y `CACHE_NAME` en `sw.js`.
3. Prueba opcional (Pre-release sin pisar `v1.0`): `git tag -a v2.0.0-beta.1 -m "Beta 1" && git push origin v2.0.0-beta.1`
4. Lanzamiento oficial: `git checkout main && git merge v2.0 && git tag -a v2.0.0 -m "v2.0.0" && git push origin main --tags`

## 2. Firma persistente (Keystore) en Android
Nunca subas archivos `.jks` ni `.keystore` a Git. Genérala una vez en Termux:

```bash
pkg install openjdk-17
keytool -genkeypair -v -keystore ~/live-action-release.jks -alias liveaction -keyalg RSA -keysize 2048 -validity 10000
base64 -w 0 ~/live-action-release.jks > ~/live-action-release.b64
```

Crea estos 4 **Secrets** en GitHub (`Settings → Secrets and variables → Actions`):
* `ANDROID_KEYSTORE_BASE64`: contenido de `~/live-action-release.b64`
* `KEYSTORE_PASSWORD`: contraseña del keystore
* `KEY_ALIAS`: `liveaction`
* `KEY_PASSWORD`: contraseña de la clave

## 3. Verificador in-app con permiso del usuario (v2.0)
URL directa: `https://github.com/sonex-bit/Live-Action/releases/latest/download/update.json`

```javascript
const CURRENT_VERSION = "1.0.0";
const UPDATE_URL = "[https://github.com/sonex-bit/Live-Action/releases/latest/download/update.json](https://github.com/sonex-bit/Live-Action/releases/latest/download/update.json)";

function cmpVer(a, b) {
  const pa = String(a).replace(/^v/, "").split(".").map(Number);
  const pb = String(b).replace(/^v/, "").split(".").map(Number);
  for (let i = 0; i < 3; i++) {
    if ((pa[i] || 0) !== (pb[i] || 0)) return (pa[i] || 0) - (pb[i] || 0);
  }
  return 0;
}

async function checkForUpdate(onFound) {
  try {
    const r = await fetch(UPDATE_URL, { cache: "no-store" });
    if (!r.ok) return;
    const info = await r.json();
    if (!info.prerelease && cmpVer(info.version, CURRENT_VERSION) > 0) onFound(info);
  } catch (_) {}
}
```
