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

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

public final class NotificationHelper {

    public static final String CHANNEL_REMINDERS = "liveaction_reminders";
    public static final String CHANNEL_BREATHING = "liveaction_breathing";
    public static final String CHANNEL_UPDATES = "liveaction_updates";
    public static final String CHANNEL_SILENT = "liveaction_silent";

    public static final String ACTION_SNOOZE = "com.liveaction.tracker.ACTION_SNOOZE";
    public static final String EXTRA_TARGET_TAB = "target_tab";
    public static final String EXTRA_TARGET_SLIDE = "target_slide";
    public static final String EXTRA_REMINDER_KIND = "reminder_kind";
    public static final String EXTRA_CUSTOM_RULE_ID = "custom_rule_id";
    public static final String EXTRA_IS_SNOOZED = "is_snoozed";
    public static final String EXTRA_SNOOZE_TITLE = "snooze_title";
    public static final String EXTRA_SNOOZE_BODY = "snooze_body";
    public static final String EXTRA_SNOOZE_CHANNEL = "snooze_channel";
    public static final String EXTRA_SNOOZE_TAB = "snooze_tab";
    public static final String EXTRA_SNOOZE_SLIDE = "snooze_slide";
    public static final String EXTRA_SNOOZE_NOTIF_ID = "snooze_notif_id";

    public static final String KIND_SLEEP = "sleep";
    public static final String KIND_BREATH = "breath";
    public static final int SNOOZE_MINUTES = 10;

    private static final int REQ_SLEEP = 2101;
    private static final int REQ_BREATH = 2102;
    private static final int REQ_SNOOZE = 2199;
    private static final int REQ_CUSTOM_BASE = 4000;
    private static final int REQ_SNOOZE_ACTION_BASE = 5100;
    private static final int MAX_CUSTOM_RULES = 20;

    private static final String PREFS_NAME = "liveaction_native_prefs";
    private static final String KEY_CUSTOM_RULES_JSON = "custom_rules_json";
    private static final String KEY_QUIET_ENABLED = "quiet_enabled";
    private static final String KEY_QUIET_START = "quiet_start";
    private static final String KEY_QUIET_END = "quiet_end";
    private static final String KEY_SNOOZE_JSON = "pending_snooze_json";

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
        breathing.setDescription("Pausas de respiración 4-6 y descansos programados.");
        breathing.enableVibration(true);
        nm.createNotificationChannel(breathing);

        NotificationChannel silent = new NotificationChannel(
                CHANNEL_SILENT,
                "Recordatorios silenciosos",
                NotificationManager.IMPORTANCE_LOW
        );
        silent.setDescription("Recordatorios discretos sin sonido ni vibración.");
        silent.setSound(null, null);
        silent.enableVibration(false);
        nm.createNotificationChannel(silent);

        NotificationChannel updates = new NotificationChannel(
                CHANNEL_UPDATES,
                "Avisos generales",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        updates.setDescription("Pruebas de notificación y avisos de la aplicación.");
        nm.createNotificationChannel(updates);
    }

    public static void showNotification(Context context, String title, String body, String channelId, String targetTab, int notifId) {
        showNotification(context, title, body, channelId, targetTab, -1, notifId, !CHANNEL_UPDATES.equals(channelId));
    }

    public static void showNotification(Context context, String title, String body, String channelId, String targetTab, int targetSlide, int notifId) {
        showNotification(context, title, body, channelId, targetTab, targetSlide, notifId, !CHANNEL_UPDATES.equals(channelId));
    }

    public static void showNotification(Context context, String title, String body, String channelId, String targetTab, int targetSlide, int notifId, boolean withSnoozeAction) {
        ensureChannels(context);
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        String resolvedChannel = CHANNEL_REMINDERS;
        if (CHANNEL_BREATHING.equals(channelId) || CHANNEL_UPDATES.equals(channelId) || CHANNEL_SILENT.equals(channelId)) {
            resolvedChannel = channelId;
        }
        boolean isSilent = CHANNEL_SILENT.equals(resolvedChannel);
        String safeTitle = title != null && !title.isEmpty() ? title : "Live Action";
        String safeBody = body != null ? body : "";
        String safeTab = targetTab != null && !targetTab.isEmpty() ? targetTab : "hoy";

        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        launchIntent.putExtra(EXTRA_TARGET_TAB, safeTab);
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
            if (isSilent) {
                builder.setPriority(Notification.PRIORITY_LOW);
                builder.setDefaults(0);
            } else {
                builder.setPriority(Notification.PRIORITY_HIGH);
                builder.setDefaults(Notification.DEFAULT_ALL);
            }
        }

        builder.setSmallIcon(R.drawable.ic_stat_liveaction)
                .setContentTitle(safeTitle)
                .setContentText(safeBody)
                .setStyle(new Notification.BigTextStyle().bigText(safeBody))
                .setColor(Color.parseColor("#34D399"))
                .setAutoCancel(true)
                .setOnlyAlertOnce(isSilent)
                .setContentIntent(contentIntent);

        if (withSnoozeAction) {
            Intent snoozeIntent = new Intent(context, ReminderReceiver.class);
            snoozeIntent.setAction(ACTION_SNOOZE);
            snoozeIntent.putExtra(EXTRA_SNOOZE_TITLE, safeTitle);
            snoozeIntent.putExtra(EXTRA_SNOOZE_BODY, safeBody);
            snoozeIntent.putExtra(EXTRA_SNOOZE_CHANNEL, resolvedChannel);
            snoozeIntent.putExtra(EXTRA_SNOOZE_TAB, safeTab);
            snoozeIntent.putExtra(EXTRA_SNOOZE_SLIDE, targetSlide);
            snoozeIntent.putExtra(EXTRA_SNOOZE_NOTIF_ID, notifId);
            PendingIntent snoozePi = PendingIntent.getBroadcast(
                    context,
                    REQ_SNOOZE_ACTION_BASE + Math.abs(notifId % 700),
                    snoozeIntent,
                    piFlags
            );
            Notification.Action snoozeAction = new Notification.Action.Builder(
                    R.drawable.ic_stat_liveaction,
                    "Posponer 10 min",
                    snoozePi
            ).build();
            builder.addAction(snoozeAction);
        }

        try {
            Bitmap largeIcon = BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher);
            if (largeIcon != null) {
                builder.setLargeIcon(largeIcon);
            }
        } catch (Exception ignored) {}

        nm.notify(notifId, builder.build());
    }

    public static void scheduleSnooze(Context context, String title, String body, String channelId, String targetTab, int targetSlide, int minutes) {
        int waitMin = Math.max(1, Math.min(120, minutes));
        long triggerAtMs = System.currentTimeMillis() + (waitMin * 60L * 1000L);
        String safeTitle = title != null && !title.isEmpty() ? title : "Recordatorio · Live Action";
        String safeBody = body != null ? body : "Tu recordatorio pospuesto está listo.";
        String safeChannel = channelId != null && !channelId.isEmpty() ? channelId : CHANNEL_REMINDERS;
        String safeTab = targetTab != null && !targetTab.isEmpty() ? targetTab : "hoy";

        try {
            JSONObject obj = new JSONObject();
            obj.put("at", triggerAtMs);
            obj.put("title", safeTitle);
            obj.put("body", safeBody);
            obj.put("channelId", safeChannel);
            obj.put("tab", safeTab);
            obj.put("slide", targetSlide);
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_SNOOZE_JSON, obj.toString())
                    .apply();
        } catch (Throwable ignored) {}

        scheduleSnoozeAlarmInternal(context, triggerAtMs, safeTitle, safeBody, safeChannel, safeTab, targetSlide);
    }

    private static void scheduleSnoozeAlarmInternal(Context context, long triggerAtMs, String title, String body, String channelId, String targetTab, int targetSlide) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent fireIntent = new Intent(context, ReminderReceiver.class);
        fireIntent.putExtra(EXTRA_IS_SNOOZED, true);
        fireIntent.putExtra(EXTRA_SNOOZE_TITLE, title);
        fireIntent.putExtra(EXTRA_SNOOZE_BODY, body);
        fireIntent.putExtra(EXTRA_SNOOZE_CHANNEL, channelId);
        fireIntent.putExtra(EXTRA_SNOOZE_TAB, targetTab);
        fireIntent.putExtra(EXTRA_SNOOZE_SLIDE, targetSlide);

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pi = PendingIntent.getBroadcast(context, REQ_SNOOZE, fireIntent, piFlags);
        am.cancel(pi);
        setAlarmSafe(am, triggerAtMs, pi);
    }

    public static void clearPendingSnooze(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_SNOOZE_JSON)
                .apply();
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(context, REQ_SNOOZE, intent, piFlags);
        am.cancel(pi);
    }

    public static void saveAndScheduleSleep(Context context, boolean enabled, String hhmm) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (!enabled || hhmm == null || hhmm.trim().isEmpty()) {
            prefs.edit()
                    .putBoolean("sleep_enabled", false)
                    .remove("sleep_time")
                    .apply();
            scheduleDailyKind(context, KIND_SLEEP, REQ_SLEEP, false, "22:30");
            return;
        }
        String safeTime = normalizeHHMM(hhmm, "22:30");
        prefs.edit()
                .putBoolean("sleep_enabled", true)
                .putString("sleep_time", safeTime)
                .apply();
        scheduleDailyKind(context, KIND_SLEEP, REQ_SLEEP, true, safeTime);
    }

    public static void saveAndScheduleBreath(Context context, boolean enabled, String hhmm) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (!enabled || hhmm == null || hhmm.trim().isEmpty()) {
            prefs.edit()
                    .putBoolean("breath_enabled", false)
                    .remove("breath_time")
                    .apply();
            scheduleDailyKind(context, KIND_BREATH, REQ_BREATH, false, "15:30");
            return;
        }
        String safeTime = normalizeHHMM(hhmm, "15:30");
        prefs.edit()
                .putBoolean("breath_enabled", true)
                .putString("breath_time", safeTime)
                .apply();
        scheduleDailyKind(context, KIND_BREATH, REQ_BREATH, true, safeTime);
    }

    public static void saveAndSyncCustomReminders(Context context, String jsonPayload) {
        if (jsonPayload == null || jsonPayload.isEmpty()) return;
        try {
            JSONObject obj = new JSONObject(jsonPayload);
            boolean quietEnabled = obj.optBoolean("quietEnabled", true);
            String quietStart = normalizeHHMM(obj.optString("quietStart", "23:00"), "23:00");
            String quietEnd = normalizeHHMM(obj.optString("quietEnd", "07:30"), "07:30");
            JSONArray rules = obj.optJSONArray("rules");
            String rulesStr = rules != null ? rules.toString() : "[]";

            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit()
                    .putBoolean(KEY_QUIET_ENABLED, quietEnabled)
                    .putString(KEY_QUIET_START, quietStart)
                    .putString(KEY_QUIET_END, quietEnd)
                    .putString(KEY_CUSTOM_RULES_JSON, rulesStr)
                    .apply();

            cancelAllCustomRules(context);
            if (rules != null) {
                int count = Math.min(rules.length(), MAX_CUSTOM_RULES);
                for (int i = 0; i < count; i++) {
                    JSONObject r = rules.optJSONObject(i);
                    if (r != null) {
                        scheduleCustomRule(context, r, i);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void cancelAllAlarmsAndPrefs(Context context) {
        scheduleDailyKind(context, KIND_SLEEP, REQ_SLEEP, false, "22:30");
        scheduleDailyKind(context, KIND_BREATH, REQ_BREATH, false, "15:30");
        cancelAllCustomRules(context);
        clearPendingSnooze(context);
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove("sleep_enabled")
                .remove("sleep_time")
                .remove("breath_enabled")
                .remove("breath_time")
                .remove(KEY_CUSTOM_RULES_JSON)
                .remove(KEY_QUIET_ENABLED)
                .remove(KEY_QUIET_START)
                .remove(KEY_QUIET_END)
                .remove(KEY_SNOOZE_JSON)
                .apply();
    }

    public static JSONObject findCustomRuleById(Context context, String ruleId) {
        if (ruleId == null || ruleId.isEmpty()) return null;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            JSONArray rules = new JSONArray(prefs.getString(KEY_CUSTOM_RULES_JSON, "[]"));
            for (int i = 0; i < Math.min(rules.length(), MAX_CUSTOM_RULES); i++) {
                JSONObject r = rules.optJSONObject(i);
                if (r != null && ruleId.equals(r.optString("id", ""))) {
                    return r;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static boolean isWithinQuietHours(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (!prefs.getBoolean(KEY_QUIET_ENABLED, true)) return false;
        String start = normalizeHHMM(prefs.getString(KEY_QUIET_START, "23:00"), "23:00");
        String end = normalizeHHMM(prefs.getString(KEY_QUIET_END, "07:30"), "07:30");
        int startMin = toMinutes(start);
        int endMin = toMinutes(end);
        if (startMin == endMin) return false;
        Calendar now = Calendar.getInstance();
        int nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        if (startMin < endMin) return nowMin >= startMin && nowMin < endMin;
        // Handles quiet hours crossing midnight (e.g. 23:00 -> 07:30)
        return nowMin >= startMin || nowMin < endMin;
    }

    public static boolean isRuleActiveToday(JSONObject rule) {
        JSONArray days = rule.optJSONArray("days");
        if (days == null || days.length() == 0) return true;
        int jsDow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1; // Sun=0..Sat=6
        for (int i = 0; i < days.length(); i++) {
            if (days.optInt(i, -1) == jsDow) return true;
        }
        return false;
    }

    public static String channelForRule(JSONObject rule) {
        String tone = rule.optString("tone", "default");
        String kind = rule.optString("kind", "habit");
        if ("silent".equals(tone)) return CHANNEL_SILENT;
        if ("break".equals(kind)) return CHANNEL_BREATHING;
        return CHANNEL_REMINDERS;
    }

    public static void rescheduleAllFromPrefs(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean sleepOn = prefs.getBoolean("sleep_enabled", false);
        String sleepTime = prefs.getString("sleep_time", "");
        scheduleDailyKind(context, KIND_SLEEP, REQ_SLEEP, sleepOn && !sleepTime.isEmpty(), sleepTime);

        boolean breathOn = prefs.getBoolean("breath_enabled", false);
        String breathTime = prefs.getString("breath_time", "");
        scheduleDailyKind(context, KIND_BREATH, REQ_BREATH, breathOn && !breathTime.isEmpty(), breathTime);

        cancelAllCustomRules(context);
        try {
            JSONArray rules = new JSONArray(prefs.getString(KEY_CUSTOM_RULES_JSON, "[]"));
            int count = Math.min(rules.length(), MAX_CUSTOM_RULES);
            for (int i = 0; i < count; i++) {
                JSONObject r = rules.optJSONObject(i);
                if (r != null) scheduleCustomRule(context, r, i);
            }
        } catch (Throwable ignored) {}

        // Reschedule pending snooze if still in the future (survives reboot / process death)
        try {
            String snzRaw = prefs.getString(KEY_SNOOZE_JSON, "");
            if (snzRaw != null && !snzRaw.isEmpty()) {
                JSONObject snz = new JSONObject(snzRaw);
                long at = snz.optLong("at", 0L);
                if (at > System.currentTimeMillis() + 5000L) {
                    scheduleSnoozeAlarmInternal(
                            context,
                            at,
                            snz.optString("title", "Recordatorio · Live Action"),
                            snz.optString("body", "Tu recordatorio pospuesto está listo."),
                            snz.optString("channelId", CHANNEL_REMINDERS),
                            snz.optString("tab", "hoy"),
                            snz.optInt("slide", -1)
                    );
                } else {
                    prefs.edit().remove(KEY_SNOOZE_JSON).apply();
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void cancelAllCustomRules(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        for (int i = 0; i < MAX_CUSTOM_RULES; i++) {
            Intent intent = new Intent(context, ReminderReceiver.class);
            PendingIntent pi = PendingIntent.getBroadcast(context, REQ_CUSTOM_BASE + i, intent, piFlags);
            am.cancel(pi);
        }
    }

    private static void scheduleCustomRule(Context context, JSONObject rule, int idx) {
        if (!rule.optBoolean("enabled", false)) return;
        String id = rule.optString("id", "");
        if (id.isEmpty()) return;

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        long triggerAtMillis = computeNextCustomTriggerMillis(rule);
        if (triggerAtMillis <= 0L) return;

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_CUSTOM_RULE_ID, id);

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pi = PendingIntent.getBroadcast(context, REQ_CUSTOM_BASE + idx, intent, piFlags);
        setAlarmSafe(am, triggerAtMillis, pi);
    }

    private static long computeNextCustomTriggerMillis(JSONObject rule) {
        String mode = rule.optString("mode", "fixed");
        JSONArray daysArr = rule.optJSONArray("days");
        boolean[] allowed = new boolean[7];
        boolean anyDay = false;
        if (daysArr != null) {
            for (int i = 0; i < daysArr.length(); i++) {
                int d = daysArr.optInt(i, -1);
                if (d >= 0 && d <= 6) {
                    allowed[d] = true;
                    anyDay = true;
                }
            }
        }
        if (!anyDay) {
            for (int i = 0; i < 7; i++) allowed[i] = true;
        }

        long nowMs = System.currentTimeMillis();
        if ("interval".equals(mode)) {
            int step = rule.optInt("intervalMin", 60);
            if (step < 15) step = 60;
            String ws = normalizeHHMM(rule.optString("windowStart", "09:00"), "09:00");
            String we = normalizeHHMM(rule.optString("windowEnd", "19:00"), "19:00");
            int startMin = toMinutes(ws);
            int endMin = toMinutes(we);
            if (startMin == endMin) return computeNextFixedDayMillis(ws, allowed, nowMs);

            for (int dayOffset = 0; dayOffset <= 7; dayOffset++) {
                Calendar dayCal = Calendar.getInstance();
                dayCal.add(Calendar.DAY_OF_YEAR, dayOffset);
                int jsDow = dayCal.get(Calendar.DAY_OF_WEEK) - 1;
                if (!allowed[jsDow]) continue;

                int span = startMin < endMin ? (endMin - startMin) : ((1440 - startMin) + endMin);
                for (int elapsed = 0; elapsed <= span; elapsed += step) {
                    int m = (startMin + elapsed) % 1440;
                    Calendar cand = (Calendar) dayCal.clone();
                    if (startMin > endMin && startMin + elapsed >= 1440) {
                        cand.add(Calendar.DAY_OF_YEAR, 1);
                    }
                    cand.set(Calendar.HOUR_OF_DAY, m / 60);
                    cand.set(Calendar.MINUTE, m % 60);
                    cand.set(Calendar.SECOND, 0);
                    cand.set(Calendar.MILLISECOND, 0);
                    if (cand.getTimeInMillis() > nowMs + 10000L) {
                        return cand.getTimeInMillis();
                    }
                }
            }
            return -1L;
        }

        String time = normalizeHHMM(rule.optString("time", "10:00"), "10:00");
        return computeNextFixedDayMillis(time, allowed, nowMs);
    }

    private static long computeNextFixedDayMillis(String hhmm, boolean[] allowed, long nowMs) {
        String[] parts = normalizeHHMM(hhmm, "10:00").split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        for (int dayOffset = 0; dayOffset <= 7; dayOffset++) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, dayOffset);
            int jsDow = cal.get(Calendar.DAY_OF_WEEK) - 1;
            if (!allowed[jsDow]) continue;
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            if (cal.getTimeInMillis() > nowMs + 10000L) {
                return cal.getTimeInMillis();
            }
        }
        return -1L;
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

        if (!enabled || hhmm == null || hhmm.trim().isEmpty()) return;

        setAlarmSafe(am, computeNextTriggerMillis(hhmm), pi);
    }

    private static void setAlarmSafe(AlarmManager am, long triggerAtMillis, PendingIntent pi) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                boolean canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms();
                if (canExact) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
                }
            } else {
                am.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
            }
        } catch (Throwable ignored) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
                } else {
                    am.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
                }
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

    private static int toMinutes(String hhmm) {
        String[] p = normalizeHHMM(hhmm, "00:00").split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    private static String normalizeHHMM(String raw, String fallback) {
        if (raw == null || !raw.matches("^\\d{2}:\\d{2}$")) return fallback;
        String[] p = raw.split(":");
        int h = Math.max(0, Math.min(23, Integer.parseInt(p[0])));
        int m = Math.max(0, Math.min(59, Integer.parseInt(p[1])));
        return String.format("%02d:%02d", h, m);
    }
}
