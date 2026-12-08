package com.example.dailypromise;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Calendar;

public final class AlarmScheduler {
    private static final String PREFS = "daily_reminders";
    private AlarmScheduler() {}

    static int requestCode(String type) { return 7100 + Math.abs(type.hashCode() % 1000); }

    public static void scheduleDaily(Context context, String type, String time) {
        String[] parts = time.split(":");
        int hour, minute;
        try { hour = Integer.parseInt(parts[0]); minute = Integer.parseInt(parts[1]); }
        catch (Exception e) { return; }
        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) return;

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(type, time).apply();
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, hour);
        next.set(Calendar.MINUTE, minute);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (!next.after(Calendar.getInstance())) next.add(Calendar.DAY_OF_YEAR, 1);

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("reminder_type", type);
        PendingIntent pi = PendingIntent.getBroadcast(context, requestCode(type), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= 31 && manager.canScheduleExactAlarms()) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pi);
        } else if (Build.VERSION.SDK_INT >= 23) {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pi);
        } else {
            manager.set(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pi);
        }
    }

    public static void scheduleAll(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        for (String type : new String[]{"exercise", "bed", "sleep"}) {
            String time = prefs.getString(type, null);
            if (time != null) scheduleDaily(context, type, time);
        }
    }

    public static void cancel(Context context, String type) {
        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(context, requestCode(type), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        manager.cancel(pi);
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(type).apply();
    }
}
