package com.liveaction.tracker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import org.json.JSONObject;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String customRuleId = intent != null ? intent.getStringExtra(NotificationHelper.EXTRA_CUSTOM_RULE_ID) : null;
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
                    NotificationHelper.showNotification(context, title, body, channelId, tab, notifId);
                }
            }
            NotificationHelper.rescheduleAllFromPrefs(context);
            return;
        }

        String kind = intent != null ? intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_KIND) : null;

        if (NotificationHelper.KIND_BREATH.equals(kind)) {
            if (!NotificationHelper.isWithinQuietHours(context)) {
                NotificationHelper.showNotification(
                        context,
                        "Pausa Respirar 4-6",
                        "Tómate 1 minuto 40 segundos para bajar el cortisol y recuperar claridad.",
                        NotificationHelper.CHANNEL_BREATHING,
                        "hoy",
                        2,
                        3102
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
                    3101
            );
        }

        // Re-schedule next day's and custom reminders automatically
        NotificationHelper.rescheduleAllFromPrefs(context);
    }
}
