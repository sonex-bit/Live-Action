package com.liveaction.tracker;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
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

public class MainActivity extends Activity {

    private static final int REQ_POST_NOTIFICATIONS = 401;
    private static final String BASE_URL = "file:///android_asset/www/index.html";

    private WebView webView;
    private String pendingTabFromIntent = null;
    private Integer pendingSlideFromIntent = null;
    private boolean loadFallbackTried = false;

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
                    view.post(() -> view.loadUrl(BASE_URL));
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

        String startUrl = BASE_URL;
        String tabExtra = extractTabExtra(getIntent());
        Integer slideExtra = extractSlideExtra(getIntent());
        if (tabExtra != null && !tabExtra.isEmpty()) {
            startUrl = BASE_URL + "?tab=" + Uri.encode(tabExtra);
            if (slideExtra != null) {
                startUrl += "&slide=" + slideExtra;
            }
        }
        webView.loadUrl(startUrl);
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
            boolean asked = getSharedPreferences("liveaction_native_prefs", Context.MODE_PRIVATE)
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
            getSharedPreferences("liveaction_native_prefs", Context.MODE_PRIVATE)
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
            return "2.3.2";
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
