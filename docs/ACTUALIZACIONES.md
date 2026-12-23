# Release & Update Guide (`v2.4.x` + OTA Patches)

## 1. Publishing a New Full Release (APK + PWA)
1. Sync your local branch: `git pull --tags origin main`
2. Bump the version consistently across:
   - `package.json` (`version`)
   - `index.html` (`APP_VERSION`, `ONBOARDING_SERIES`, `SW_CACHE_NAME`, `<title>`, meta tags, and footer)
   - `sw.js` (`CACHE_NAME` and `GET_VERSION` response)
   - `patch.json` (`version`, `notes`, and `minNativeCode` if native Android changes are required)
   - `android_app/app/build.gradle.kts` (`versionCode` and `versionName`)
   - `android_app/app/src/main/java/com/liveaction/tracker/MainActivity.java` (`BUNDLED_VERSION` and `NATIVE_VERSION_CODE`)
   - `README.md` and `CHANGELOG.md`
3. Copy the updated web assets into `android_app/app/src/main/assets/www/` (`index.html`, `sw.js`, `manifest.json`, `patch.json`, `chart.umd.min.js`, and icons).
4. Push to `main` or tag a release (`git tag -a v2.4.5 -m "v2.4.5" && git push origin main --tags`). GitHub Actions (`.github/workflows/build_apk.yml`) validates HTML/JS/manifest, builds the signed APK, and publishes `.apk`, `.sha256`, and `update.json` to **GitHub Releases**.
   - Optional pre-release test without replacing `Latest`: `git tag -a v2.4.5-beta.1 -m "Beta 1" && git push origin v2.4.5-beta.1`

## 2. Publishing a Direct Web / OTA Patch (No APK Rebuild Needed)
For web-only improvements compatible with the current native `versionCode`:
1. Update `index.html`, `sw.js`, and `patch.json` (set `minNativeCode` to the minimum compatible Android `versionCode`, e.g. `9` or `13`).
2. Sync the updated files to `android_app/app/src/main/assets/www/` as well so the repo stays consistent.
3. Add `[skip apk]` in the commit message if you want to skip rebuilding the APK in CI, and publish the updated web files.
4. Both the PWA (`PATCH_URLS` + `sw.js`) and the Android app (`MainActivity.java` `DEFAULT_OTA_ORIGINS` → `ota_www/`) will detect the higher `version` in `patch.json` and apply it automatically.

## 3. Persistent Android Signing Keystore
Never commit `.jks` or `.keystore` files to Git. Generate one once locally or in Termux:

```bash
pkg install openjdk-17
keytool -genkeypair -v -keystore ~/live-action-release.jks -alias liveaction -keyalg RSA -keysize 2048 -validity 10000
base64 -w 0 ~/live-action-release.jks > ~/live-action-release.b64
```

Configure these 4 **Repository Secrets** in GitHub (`Settings → Secrets and variables → Actions`):
* `ANDROID_KEYSTORE_BASE64`: contents of `~/live-action-release.b64`
* `KEYSTORE_PASSWORD`: keystore password
* `KEY_ALIAS`: `liveaction`
* `KEY_PASSWORD`: key password

## 4. In-App Update Checks (`patch.json` & `update.json`)
- **OTA web patch manifest (`patch.json`):** Checked from `./patch.json`, the live web origin, and `https://raw.githubusercontent.com/sonex-bit/Live-Action/main/patch.json`.
- **Full APK release manifest (`update.json`):** Checked from `https://github.com/sonex-bit/Live-Action/releases/latest/download/update.json`.

```javascript
const CURRENT_VERSION = "2.4.4";
const UPDATE_URL = "https://github.com/sonex-bit/Live-Action/releases/latest/download/update.json";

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
