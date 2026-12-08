package com.example.dailypromise;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String type = intent.getStringExtra("reminder_type");
        if (type == null) return;
        NotificationHelper.show(context, type);
        // Schedule the next day's reminder; this runs even when the app UI is closed.
        String time = context.getSharedPreferences("daily_reminders", Context.MODE_PRIVATE).getString(type, null);
        if (time != null) AlarmScheduler.scheduleDaily(context, type, time);
    }
}
