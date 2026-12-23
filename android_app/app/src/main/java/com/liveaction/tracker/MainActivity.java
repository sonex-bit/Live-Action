package com.liveaction.tracker;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends Activity {

    private static final int REQ_POST_NOTIFICATIONS = 401;
    private static final String BUNDLED_URL = "file:///android_asset/www/index.html";
    private static final String BUNDLED_VERSION = "2.4.5";
    private static final int NATIVE_VERSION_CODE = 14;
    private static final String PREFS_NAME = "liveaction_native_prefs";
    private static final String KEY_OTA_VERSION = "ota_version";
    private static final String KEY_OTA_NATIVE_CODE = "ota_native_code";
    private static final String[] DEFAULT_OTA_ORIGINS = new String[]{
            "https://raw.githubusercontent.com/sonex-bit/Live-Action/main"
    };
    private static final String[] OTA_FILES = new String[]{
            "index.html",
            "chart.umd.min.js",
            "manifest.json"
    };

    private WebView webView;
    private String pendingTabFromIntent = null;
    private Integer pendingSlideFromIntent = null;
    private boolean loadFallbackTried = false;
    private final AtomicBoolean otaChecking = new AtomicBoolean(false);

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            NotificationHelper.ensureChannels(this);
            NotificationHelper.rescheduleAllFromPrefs(this);
        } catch (Throwable ignored) {}

        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request != null ? request.getUrl() : null;
                if (uri == null) return false;
                String scheme = uri.getScheme();
                if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
                    try {
                        Intent external = new Intent(Intent.ACTION_VIEW, uri);
                        startActivity(external);
                    } catch (Exception ignored) {}
                    return true;
                }
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (pendingTabFromIntent != null && !pendingTabFromIntent.isEmpty()) {
                    dispatchTabToWeb(pendingTabFromIntent, pendingSlideFromIntent);
                    pendingTabFromIntent = null;
                    pendingSlideFromIntent = null;
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request != null && request.isForMainFrame() && !loadFallbackTried) {
                    loadFallbackTried = true;
                    clearOtaDirectory();
                    view.post(() -> view.loadUrl(BUNDLED_URL));
                }
            }

            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                if (view != null) {
                    try { view.destroy(); } catch (Throwable ignored) {}
                }
                webView = null;
                recreate();
                return true;
            }
        });
        webView.setWebChromeClient(new WebChromeClient());

        setContentView(webView);
        applySystemBars("#000000", false);

        String baseStartUrl = resolveInitialStartUrl();
        String startUrl = appendIntentParams(baseStartUrl, getIntent());
        webView.loadUrl(startUrl);
    }

    private String resolveInitialStartUrl() {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String otaVersion = prefs.getString(KEY_OTA_VERSION, "");
            int otaNativeCode = prefs.getInt(KEY_OTA_NATIVE_CODE, 0);
            File otaDir = new File(getFilesDir(), "ota_www");
            File otaIndex = new File(otaDir, "index.html");
            File otaChart = new File(otaDir, "chart.umd.min.js");

            if (otaVersion != null && !otaVersion.isEmpty()
                    && otaNativeCode >= NATIVE_VERSION_CODE
                    && compareSemver(otaVersion, BUNDLED_VERSION) > 0
                    && otaIndex.exists() && otaIndex.length() > 4096
                    && otaChart.exists() && otaChart.length() > 4096) {
                return Uri.fromFile(otaIndex).toString();
            }

            if (otaDir.exists() && compareSemver(BUNDLED_VERSION, otaVersion) >= 0) {
                clearOtaDirectory();
            }
        } catch (Throwable ignored) {}
        return BUNDLED_URL;
    }

    private String getActiveVersion() {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String otaVersion = prefs.getString(KEY_OTA_VERSION, "");
            File otaIndex = new File(new File(getFilesDir(), "ota_www"), "index.html");
            if (otaVersion != null && !otaVersion.isEmpty() && otaIndex.exists() && compareSemver(otaVersion, BUNDLED_VERSION) > 0) {
                return otaVersion;
            }
        } catch (Throwable ignored) {}
        return BUNDLED_VERSION;
    }

    private String appendIntentParams(String baseUrl, Intent intent) {
        String tabExtra = extractTabExtra(intent);
        Integer slideExtra = extractSlideExtra(intent);
        if (tabExtra != null && !tabExtra.isEmpty()) {
            String url = baseUrl + "?tab=" + Uri.encode(tabExtra);
            if (slideExtra != null) {
                url += "&slide=" + slideExtra;
            }
            return url;
        }
        return baseUrl;
    }

    private void clearOtaDirectory() {
        deleteRecursive(new File(getFilesDir(), "ota_www"));
        deleteRecursive(new File(getFilesDir(), "ota_tmp"));
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_OTA_VERSION)
                .remove(KEY_OTA_NATIVE_CODE)
                .apply();
    }

    private static void deleteRecursive(File target) {
        if (target == null || !target.exists()) return;
        File[] children = target.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteRecursive(child);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        target.delete();
    }

    private static int compareSemver(String a, String b) {
        if (a == null) a = "";
        if (b == null) b = "";
        String[] pa = a.trim().replaceAll("^v", "").split("\\.");
        String[] pb = b.trim().replaceAll("^v", "").split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = i < pa.length ? parseIntSafe(pa[i]) : 0;
            int vb = i < pb.length ? parseIntSafe(pb[i]) : 0;
            if (va != vb) return va > vb ? 1 : -1;
        }
        return 0;
    }

    private static int parseIntSafe(String raw) {
        try {
            String digits = raw.replaceAll("[^0-9].*$", "");
            return digits.isEmpty() ? 0 : Integer.parseInt(digits);
        } catch (Exception ignored) {
            return 0;
        }
    }

    private byte[] fetchHttpsBytes(String urlStr) throws Exception {
        if (urlStr == null || !urlStr.startsWith("https://")) {
            throw new SecurityException("Only HTTPS URLs permitted");
        }
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setConnectTimeout(6000);
        conn.setReadTimeout(9000);
        conn.setRequestMethod("GET");
        conn.setUseCaches(false);
        conn.setRequestProperty("Cache-Control", "no-cache");
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new RuntimeException("HTTP " + code);
            }
            try (InputStream in = new BufferedInputStream(conn.getInputStream());
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
                return out.toByteArray();
            }
        } finally {
            conn.disconnect();
        }
    }

    private void notifyOtaStatus(final String status, final String version, final boolean silent) {
        if (webView == null) return;
        final String safeStatus = status.replace("'", "");
        final String safeVer = version != null ? version.replace("'", "") : "";
        final String js = "if (typeof window.__onOtaStatus === 'function') { window.__onOtaStatus('" + safeStatus + "', '" + safeVer + "', " + silent + "); }";
        webView.post(() -> {
            if (webView != null) webView.evaluateJavascript(js, null);
        });
    }

    private void runOtaCheckAsync(final boolean silent) {
        if (!otaChecking.compareAndSet(false, true)) return;
        new Thread(() -> {
            boolean networkWorked = false;
            boolean serverResponded = false;
            String activeVer = getActiveVersion();
            try {
                String cacheBust = "?t=" + System.currentTimeMillis();
                for (String origin : DEFAULT_OTA_ORIGINS) {
                    try {
                        byte[] patchBytes = fetchHttpsBytes(origin + "/patch.json" + cacheBust);
                        serverResponded = true;
                        networkWorked = true;
                        JSONObject patch = new JSONObject(new String(patchBytes, StandardCharsets.UTF_8));
                        String remoteVer = patch.optString("version", "").trim();
                        int minNativeCode = patch.optInt("minNativeCode", 1);

                        if (remoteVer.isEmpty() || minNativeCode > NATIVE_VERSION_CODE) {
                            continue;
                        }
                        if (compareSemver(remoteVer, activeVer) <= 0) {
                            notifyOtaStatus("uptodate", activeVer, silent);
                            return;
                        }

                        File tmpDir = new File(getFilesDir(), "ota_tmp");
                        deleteRecursive(tmpDir);
                        if (!tmpDir.mkdirs() && !tmpDir.isDirectory()) {
                            continue;
                        }

                        boolean allDownloaded = true;
                        for (String fileName : OTA_FILES) {
                            byte[] fileBytes = fetchHttpsBytes(origin + "/" + fileName + cacheBust);
                            if ("index.html".equals(fileName)) {
                                String htmlHead = new String(fileBytes, 0, Math.min(fileBytes.length, 4096), StandardCharsets.UTF_8);
                                if (fileBytes.length < 4096 || !htmlHead.contains("<!DOCTYPE html>") || !htmlHead.contains("<title>Live Action")) {
                                    allDownloaded = false;
                                    break;
                                }
                            }
                            try (FileOutputStream fos = new FileOutputStream(new File(tmpDir, fileName))) {
                                fos.write(fileBytes);
                            }
                        }

                        if (!allDownloaded) {
                            deleteRecursive(tmpDir);
                            continue;
                        }

                        File otaDir = new File(getFilesDir(), "ota_www");
                        deleteRecursive(otaDir);
                        if (!tmpDir.renameTo(otaDir)) {
                            deleteRecursive(tmpDir);
                            continue;
                        }

                        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                .edit()
                                .putString(KEY_OTA_VERSION, remoteVer)
                                .putInt(KEY_OTA_NATIVE_CODE, NATIVE_VERSION_CODE)
                                .apply();

                        try {
                            NotificationHelper.showNotification(
                                    MainActivity.this,
                                    "Parche v" + remoteVer + " disponible",
                                    "Toca para aplicar la actualización sin perder tus datos.",
                                    NotificationHelper.CHANNEL_UPDATES,
                                    "ajustes",
                                    3901
                            );
                        } catch (Throwable ignoredNotif) {}

                        notifyOtaStatus("ready", remoteVer, silent);
                        return;
                    } catch (Throwable err) {
                        String msg = err.getMessage();
                        if (msg != null && msg.startsWith("HTTP ")) {
                            serverResponded = true;
                        }
                    }
                }

                String finalStatus = networkWorked ? "uptodate" : (serverResponded ? "no_channel" : "error");
                notifyOtaStatus(finalStatus, activeVer, silent);
            } finally {
                otaChecking.set(false);
            }
        }, "LiveAction-OTA").start();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String tabExtra = extractTabExtra(intent);
        Integer slideExtra = extractSlideExtra(intent);
        if (tabExtra != null && !tabExtra.isEmpty()) {
            if (webView != null) {
                dispatchTabToWeb(tabExtra, slideExtra);
            } else {
                pendingTabFromIntent = tabExtra;
                pendingSlideFromIntent = slideExtra;
            }
        }
    }

    private String extractTabExtra(Intent intent) {
        if (intent == null) return null;
        String tab = intent.getStringExtra(NotificationHelper.EXTRA_TARGET_TAB);
        if (tab == null) return null;
        if ("hoy".equals(tab) || "graficos".equals(tab) || "tabla".equals(tab) || "ajustes".equals(tab)) {
            return tab;
        }
        return null;
    }

    private Integer extractSlideExtra(Intent intent) {
        if (intent == null || intent.getExtras() == null) return null;
        Object raw = intent.getExtras().get(NotificationHelper.EXTRA_TARGET_SLIDE);
        if (raw instanceof Integer) {
            int val = (Integer) raw;
            return (val >= 0 && val <= 3) ? val : null;
        }
        if (raw instanceof String) {
            try {
                int val = Integer.parseInt(((String) raw).trim());
                return (val >= 0 && val <= 3) ? val : null;
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }

    private void dispatchTabToWeb(final String tab, final Integer slide) {
        if (webView == null) return;
        final String slideArg = slide != null ? String.valueOf(slide) : "undefined";
        final String js = "if (typeof window.__onAndroidOpenTab === 'function') { window.__onAndroidOpenTab('" + tab + "', " + slideArg + "); }";
        webView.post(() -> webView.evaluateJavascript(js, null));
    }

    private void applySystemBars(String hexColor, boolean isLight) {
        int color = Color.BLACK;
        try {
            color = Color.parseColor(hexColor);
        } catch (Exception ignored) {}

        try {
            Window window = getWindow();
            if (window == null) return;
            window.setStatusBarColor(color);
            window.setNavigationBarColor(color);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (window.peekDecorView() == null) return;
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(isLight ? mask : 0, mask);
                }
            } else {
                View decor = window.getDecorView();
                if (decor == null) return;
                int flags = decor.getSystemUiVisibility();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (isLight) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    if (isLight) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decor.setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {}
    }

    private String resolvePermissionState() {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        boolean channelEnabled = nm == null || nm.areNotificationsEnabled();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            int perm = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS);
            if (perm == PackageManager.PERMISSION_GRANTED) {
                return channelEnabled ? "granted" : "denied";
            }
            boolean asked = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getBoolean("notif_asked", false);
            if (asked && !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                return "denied";
            }
            return "prompt";
        }
        return channelEnabled ? "granted" : "denied";
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_POST_NOTIFICATIONS && webView != null) {
            getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("notif_asked", true)
                    .apply();
            final String state = (grantResults != null && grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) ? "granted" : resolvePermissionState();
            webView.post(() -> webView.evaluateJavascript(
                    "if (typeof window.__onAndroidNotifPermission === 'function') { window.__onAndroidNotifPermission('" + state + "'); }",
                    null
            ));
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        if (webView != null) {
            try {
                webView.evaluateJavascript("if (typeof window.__onAppLifecycle === 'function') { window.__onAppLifecycle('pause'); }", null);
                webView.onPause();
            } catch (Throwable ignored) {}
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            try {
                webView.onResume();
                webView.evaluateJavascript("if (typeof window.__onAppLifecycle === 'function') { window.__onAppLifecycle('resume'); }", null);
            } catch (Throwable ignored) {}
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    public final class AndroidBridge {

        @JavascriptInterface
        public boolean isNativeApp() {
            return true;
        }

        @JavascriptInterface
        public String getAppVersion() {
            return getActiveVersion();
        }

        @JavascriptInterface
        public void checkAndApplyOtaPatch(final boolean silent) {
            runOtaCheckAsync(silent);
        }

        @JavascriptInterface
        public void reloadOtaBundle() {
            runOnUiThread(() -> {
                if (webView == null) return;
                loadFallbackTried = false;
                webView.loadUrl(resolveInitialStartUrl());
            });
        }

        @JavascriptInterface
        public void setSystemBars(final String hexColor, final boolean isLight) {
            runOnUiThread(() -> applySystemBars(hexColor, isLight));
        }

        @JavascriptInterface
        public String getNotificationPermissionState() {
            return resolvePermissionState();
        }

        @JavascriptInterface
        public void requestNotificationPermission() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                        if (webView != null) {
                            webView.evaluateJavascript(
                                    "if (typeof window.__onAndroidNotifPermission === 'function') { window.__onAndroidNotifPermission('granted'); }",
                                    null
                            );
                        }
                    } else {
                        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_POST_NOTIFICATIONS);
                    }
                } else {
                    String st = resolvePermissionState();
                    if (webView != null) {
                        webView.evaluateJavascript(
                                "if (typeof window.__onAndroidNotifPermission === 'function') { window.__onAndroidNotifPermission('" + st + "'); }",
                                null
                        );
                    }
                }
            });
        }

        @JavascriptInterface
        public void openNotificationSettings() {
            runOnUiThread(() -> {
                try {
                    Intent intent = new Intent();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        intent.setAction(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                        intent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                    } else {
                        intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        intent.setData(Uri.fromParts("package", getPackageName(), null));
                    }
                    startActivity(intent);
                } catch (Exception ignored) {}
            });
        }

        @JavascriptInterface
        public void showNotification(final String title, final String body, final String channelId, final String targetTab) {
            runOnUiThread(() -> {
                int notifId = (int) (System.currentTimeMillis() & 0x7FFF) + 3200;
                NotificationHelper.showNotification(MainActivity.this, title, body, channelId, targetTab, notifId);
            });
        }

        @JavascriptInterface
        public void scheduleSleepReminder(final boolean enabled, final String hhmm) {
            NotificationHelper.saveAndScheduleSleep(MainActivity.this, enabled, hhmm);
        }

        @JavascriptInterface
        public void scheduleBreathReminder(final boolean enabled, final String hhmm) {
            NotificationHelper.saveAndScheduleBreath(MainActivity.this, enabled, hhmm);
        }

        @JavascriptInterface
        public void syncCustomReminders(final String jsonPayload) {
            NotificationHelper.saveAndSyncCustomReminders(MainActivity.this, jsonPayload);
        }

        @JavascriptInterface
        public void cancelAllReminders() {
            NotificationHelper.cancelAllAlarmsAndPrefs(MainActivity.this);
        }

        @JavascriptInterface
        public void hapticTick(final String kind) {
            runOnUiThread(() -> {
                if (webView == null) return;
                if ("success".equals(kind) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    webView.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                } else if ("medium".equals(kind)) {
                    webView.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
                } else {
                    webView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                }
            });
        }

        @JavascriptInterface
        public void shareText(final String title, final String filename, final String content) {
            runOnUiThread(() -> {
                try {
                    Intent sendIntent = new Intent(Intent.ACTION_SEND);
                    sendIntent.setType("text/plain");
                    sendIntent.putExtra(Intent.EXTRA_SUBJECT, filename != null && !filename.isEmpty() ? filename : "Live Action Respaldo");
                    sendIntent.putExtra(Intent.EXTRA_TEXT, content != null ? content : "");
                    Intent chooser = Intent.createChooser(sendIntent, title != null && !title.isEmpty() ? title : "Compartir");
                    startActivity(chooser);
                } catch (Exception ignored) {}
            });
        }

        @JavascriptInterface
        public void setKeepScreenOn(final boolean keepOn) {
            runOnUiThread(() -> {
                if (webView != null) {
                    webView.setKeepScreenOn(keepOn);
                }
            });
        }
    }
}
