package com.liveaction.tracker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String kind = intent != null ? intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_KIND) : null;

        if (NotificationHelper.KIND_BREATH.equals(kind)) {
            NotificationHelper.showNotification(
                    context,
                    "Pausa Respirar 4-6",
                    "Tómate 1 minuto 40 segundos para bajar el cortisol y recuperar claridad.",
                    NotificationHelper.CHANNEL_BREATHING,
                    "hoy",
                    2,
                    3102
            );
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

        // Re-schedule next day's reminder automatically
        NotificationHelper.rescheduleAllFromPrefs(context);
    }
}
