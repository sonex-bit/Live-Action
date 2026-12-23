package com.liveaction.tracker;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import org.json.JSONObject;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        // Handle "Posponer 10 min" directly from notification action even when the app is closed
        if (NotificationHelper.ACTION_SNOOZE.equals(intent.getAction())) {
            int notifId = intent.getIntExtra(NotificationHelper.EXTRA_SNOOZE_NOTIF_ID, -1);
            if (notifId >= 0) {
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) nm.cancel(notifId);
            }
            String title = intent.getStringExtra(NotificationHelper.EXTRA_SNOOZE_TITLE);
            String body = intent.getStringExtra(NotificationHelper.EXTRA_SNOOZE_BODY);
            String channelId = intent.getStringExtra(NotificationHelper.EXTRA_SNOOZE_CHANNEL);
            String tab = intent.getStringExtra(NotificationHelper.EXTRA_SNOOZE_TAB);
            int slide = intent.getIntExtra(NotificationHelper.EXTRA_SNOOZE_SLIDE, -1);
            NotificationHelper.scheduleSnooze(context, title, body, channelId, tab, slide, NotificationHelper.SNOOZE_MINUTES);
            return;
        }

        // Fire a snoozed notification
        if (intent.getBooleanExtra(NotificationHelper.EXTRA_IS_SNOOZED, false)) {
            NotificationHelper.clearPendingSnooze(context);
            String title = intent.getStringExtra(NotificationHelper.EXTRA_SNOOZE_TITLE);
            String body = intent.getStringExtra(NotificationHelper.EXTRA_SNOOZE_BODY);
            String channelId = intent.getStringExtra(NotificationHelper.EXTRA_SNOOZE_CHANNEL);
            String tab = intent.getStringExtra(NotificationHelper.EXTRA_SNOOZE_TAB);
            int slide = intent.getIntExtra(NotificationHelper.EXTRA_SNOOZE_SLIDE, -1);
            NotificationHelper.showNotification(
                    context,
                    title != null && !title.isEmpty() ? title : "Recordatorio · Live Action",
                    body != null && !body.isEmpty() ? body : "Tu recordatorio pospuesto está listo.",
                    channelId != null ? channelId : NotificationHelper.CHANNEL_REMINDERS,
                    tab != null ? tab : "hoy",
                    slide,
                    3199,
                    true
            );
            return;
        }

        String customRuleId = intent.getStringExtra(NotificationHelper.EXTRA_CUSTOM_RULE_ID);
        if (customRuleId != null && !customRuleId.isEmpty()) {
            JSONObject rule = NotificationHelper.findCustomRuleById(context, customRuleId);
            if (rule != null && rule.optBoolean("enabled", false) && NotificationHelper.isRuleActiveToday(rule)) {
                String kind = rule.optString("kind", "habit");
                boolean suppressForQuiet = ("habit".equals(kind) || "break".equals(kind))
                        && NotificationHelper.isWithinQuietHours(context);
                if (!suppressForQuiet) {
                    String title = rule.optString("title", "Recordatorio · Live Action");
                    String body = rule.optString("body", "Tómate un momento para tu hábito.");
                    String tab = rule.optString("targetTab", "hoy");
                    String channelId = NotificationHelper.channelForRule(rule);
                    int notifId = 4100 + Math.abs(customRuleId.hashCode() % 800);
                    NotificationHelper.showNotification(context, title, body, channelId, tab, -1, notifId, true);
                }
            }
            NotificationHelper.rescheduleAllFromPrefs(context);
            return;
        }

        String kind = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_KIND);

        if (NotificationHelper.KIND_BREATH.equals(kind)) {
            if (!NotificationHelper.isWithinQuietHours(context)) {
                NotificationHelper.showNotification(
                        context,
                        "Pausa Respirar 4-6",
                        "Tómate 1 minuto 40 segundos para bajar tu estrés percibido y recuperar claridad.",
                        NotificationHelper.CHANNEL_BREATHING,
                        "hoy",
                        2,
                        3102,
                        true
                );
            }
        } else {
            NotificationHelper.showNotification(
                    context,
                    "Hora de descansar · Live Action",
                    "Registra tu día, haz tu descarga mental y prepara tu sueño para recuperar energía.",
                    NotificationHelper.CHANNEL_REMINDERS,
                    "hoy",
                    1,
                    3101,
                    true
            );
        }

        // Re-schedule next day's and custom reminders automatically
        NotificationHelper.rescheduleAllFromPrefs(context);
    }
}
