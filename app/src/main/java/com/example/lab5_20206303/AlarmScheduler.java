package com.example.lab5_20206303;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

public class AlarmScheduler {

    public static void scheduleEvent(Context context, Event event) {
        long triggerAt = event.getNotificationTriggerMillis();
        if (triggerAt < System.currentTimeMillis()) {
            if (!event.isAnnual()) {
                return;
            }
            triggerAt = event.getNextOccurrenceDateTime().plusYears(1)
                    .minusDays(event.getLeadDays())
                    .atZone(java.time.ZoneId.systemDefault())
                    .toInstant().toEpochMilli();
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pendingIntent = createPendingIntent(context, event);
        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        }
    }

    public static void cancelEvent(Context context, Event event) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pendingIntent = createPendingIntent(context, event);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }

    static PendingIntent createPendingIntent(Context context, Event event) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra(NotificationReceiver.EXTRA_EVENT_ID, event.getId());
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getBroadcast(context, event.getId().hashCode(), intent, flags);
    }
}
