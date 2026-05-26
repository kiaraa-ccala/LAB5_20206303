package com.example.lab5_20206303;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

public class NotificationHelper {

    public static final String CHANNEL_ANNUAL = "events_annual";
    public static final String CHANNEL_ONCE = "events_once";

    public static void createChannels(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }

        NotificationChannel annualChannel = new NotificationChannel(
                CHANNEL_ANNUAL,
                context.getString(R.string.channel_annual_name),
                NotificationManager.IMPORTANCE_HIGH
        );
        annualChannel.setDescription(context.getString(R.string.channel_annual_desc));

        NotificationChannel onceChannel = new NotificationChannel(
                CHANNEL_ONCE,
                context.getString(R.string.channel_once_name),
                NotificationManager.IMPORTANCE_DEFAULT
        );
        onceChannel.setDescription(context.getString(R.string.channel_once_desc));

        manager.createNotificationChannel(annualChannel);
        manager.createNotificationChannel(onceChannel);
    }
}
