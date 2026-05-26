package com.example.lab5_20206303;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationReceiver extends BroadcastReceiver {

    public static final String EXTRA_EVENT_ID = "event_id";

    @Override
    public void onReceive(Context context, Intent intent) {
        String eventId = intent.getStringExtra(EXTRA_EVENT_ID);
        if (eventId == null) {
            return;
        }

        EventStore store = new EventStore(context);
        Event event = store.getById(eventId);
        if (event == null) {
            return;
        }

        NotificationHelper.createChannels(context);
        String channelId = event.isAnnual()
                ? NotificationHelper.CHANNEL_ANNUAL
                : NotificationHelper.CHANNEL_ONCE;

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        int flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            flags |= android.app.PendingIntent.FLAG_IMMUTABLE;
        }
        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(
                context, event.getId().hashCode(), openIntent, flags);

        String contentText = context.getString(R.string.notification_date, event.getDisplayDate());

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(event.getName())
                .setContentText(contentText)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(event.isAnnual() ? NotificationCompat.PRIORITY_HIGH : NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat.from(context).notify(event.getId().hashCode(), builder.build());

        if (event.isAnnual()) {
            AlarmScheduler.scheduleEvent(context, event);
        }
    }
}
