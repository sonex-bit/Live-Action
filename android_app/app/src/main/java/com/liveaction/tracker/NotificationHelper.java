package com.liveaction.tracker;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Build;

import java.util.Calendar;

public final class NotificationHelper {

    public static final String CHANNEL_REMINDERS = "liveaction_reminders";
    public static final String CHANNEL_BREATHING = "liveaction_breathing";
    public static final String CHANNEL_UPDATES = "liveaction_updates";

    public static final String EXTRA_TARGET_TAB = "target_tab";
    public static final String EXTRA_TARGET_SLIDE = "target_slide";
    public static final String EXTRA_REMINDER_KIND = "reminder_kind";

    public static final String KIND_SLEEP = "sleep";
    public static final String KIND_BREATH = "breath";

    private static final int REQ_SLEEP = 2101;
    private static final int REQ_BREATH = 2102;
    private static final String PREFS_NAME = "liveaction_native_prefs";

    private NotificationHelper() {}

    public static void ensureChannels(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        NotificationChannel reminders = new NotificationChannel(
                CHANNEL_REMINDERS,
                "Recordatorios diarios",
                NotificationManager.IMPORTANCE_HIGH
        );
        reminders.setDescription("Avisos nocturnos de descanso y registro diario en Live Action.");
        reminders.enableLights(true);
        reminders.setLightColor(Color.parseColor("#34D399"));
        reminders.enableVibration(true);
        nm.createNotificationChannel(reminders);

        NotificationChannel breathing = new NotificationChannel(
                CHANNEL_BREATHING,
                "Respirar 4-6 y pausas",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        breathing.setDescription("Pausas de respiración 4-6 y sesiones completadas.");
        breathing.enableVibration(true);
        nm.createNotificationChannel(breathing);

        NotificationChannel updates = new NotificationChannel(
                CHANNEL_UPDATES,
                "Avisos generales",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        updates.setDescription("Pruebas de notificación y avisos de la aplicación.");
        nm.createNotificationChannel(updates);
    }

    public static void showNotification(Context context, String title, String body, String channelId, String targetTab, int notifId) {
        showNotification(context, title, body, channelId, targetTab, -1, notifId);
    }

    public static void showNotification(Context context, String title, String body, String channelId, String targetTab, int targetSlide, int notifId) {
        ensureChannels(context);
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        String resolvedChannel = CHANNEL_REMINDERS;
        if (CHANNEL_BREATHING.equals(channelId) || CHANNEL_UPDATES.equals(channelId)) {
            resolvedChannel = channelId;
        }

        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (targetTab != null && !targetTab.isEmpty()) {
            launchIntent.putExtra(EXTRA_TARGET_TAB, targetTab);
        }
        if (targetSlide >= 0) {
            launchIntent.putExtra(EXTRA_TARGET_SLIDE, targetSlide);
        }

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent contentIntent = PendingIntent.getActivity(context, notifId, launchIntent, piFlags);

        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(context, resolvedChannel);
        } else {
            builder = new Notification.Builder(context);
            builder.setPriority(Notification.PRIORITY_HIGH);
            builder.setDefaults(Notification.DEFAULT_ALL);
        }

        builder.setSmallIcon(R.drawable.ic_stat_liveaction)
                .setContentTitle(title != null && !title.isEmpty() ? title : "Live Action")
                .setContentText(body != null ? body : "")
                .setStyle(new Notification.BigTextStyle().bigText(body != null ? body : ""))
                .setColor(Color.parseColor("#34D399"))
                .setAutoCancel(true)
                .setOnlyAlertOnce(false)
                .setContentIntent(contentIntent);

        try {
            Bitmap largeIcon = BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher);
            if (largeIcon != null) {
                builder.setLargeIcon(largeIcon);
            }
        } catch (Exception ignored) {}

        nm.notify(notifId, builder.build());
    }

    public static void saveAndScheduleSleep(Context context, boolean enabled, String hhmm) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String safeTime = normalizeHHMM(hhmm, "22:30");
        prefs.edit()
                .putBoolean("sleep_enabled", enabled)
                .putString("sleep_time", safeTime)
                .apply();
        scheduleDailyKind(context, KIND_SLEEP, REQ_SLEEP, enabled, safeTime);
    }

    public static void saveAndScheduleBreath(Context context, boolean enabled, String hhmm) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String safeTime = normalizeHHMM(hhmm, "15:30");
        prefs.edit()
                .putBoolean("breath_enabled", enabled)
                .putString("breath_time", safeTime)
                .apply();
        scheduleDailyKind(context, KIND_BREATH, REQ_BREATH, enabled, safeTime);
    }

    public static void rescheduleAllFromPrefs(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean sleepOn = prefs.getBoolean("sleep_enabled", false);
        String sleepTime = prefs.getString("sleep_time", "22:30");
        scheduleDailyKind(context, KIND_SLEEP, REQ_SLEEP, sleepOn, sleepTime);

        boolean breathOn = prefs.getBoolean("breath_enabled", false);
        String breathTime = prefs.getString("breath_time", "15:30");
        scheduleDailyKind(context, KIND_BREATH, REQ_BREATH, breathOn, breathTime);
    }

    private static void scheduleDailyKind(Context context, String kind, int reqCode, boolean enabled, String hhmm) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_REMINDER_KIND, kind);

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pi = PendingIntent.getBroadcast(context, reqCode, intent, piFlags);
        am.cancel(pi);

        if (!enabled) return;

        long triggerAtMillis = computeNextTriggerMillis(hhmm);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
            } else {
                am.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
            }
        } catch (Throwable ignored) {
            try {
                am.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
            } catch (Throwable ignoredInner) {}
        }
    }

    private static long computeNextTriggerMillis(String hhmm) {
        String safe = normalizeHHMM(hhmm, "22:30");
        String[] parts = safe.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (cal.getTimeInMillis() <= System.currentTimeMillis() + 5000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return cal.getTimeInMillis();
    }

    private static String normalizeHHMM(String raw, String fallback) {
        if (raw == null || !raw.matches("^\\d{2}:\\d{2}$")) return fallback;
        String[] p = raw.split(":");
        int h = Math.max(0, Math.min(23, Integer.parseInt(p[0])));
        int m = Math.max(0, Math.min(59, Integer.parseInt(p[1])));
        return String.format("%02d:%02d", h, m);
    }
}
