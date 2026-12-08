package com.example.dailypromise;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

public final class NotificationHelper {
    private static final String CHANNEL = "daily_promise_reminders";
    private NotificationHelper() {}

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "하루 약속 알림", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("운동과 수면 습관을 위한 매일 알림");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    public static void show(Context context, String type) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        String title, message;
        switch (type) {
            case "exercise": title = "운동할 시간이에요"; message = "오늘의 운동 약속을 확인해 보세요. 무리하지 말고 꾸준히!"; break;
            case "bed": title = "잠잘 준비를 해요"; message = "하루를 정리하고 편안하게 잠들 준비를 해보세요."; break;
            case "sleep": title = "취침 시간이에요"; message = "오늘도 수고했어요. 편안한 밤 보내세요."; break;
            default: title = "나만의 하루 약속"; message = "오늘의 약속을 확인해 보세요.";
        }
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent tap = PendingIntent.getActivity(context, 8800 + Math.abs(type.hashCode() % 1000), open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL)
                : new Notification.Builder(context);
        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title).setContentText(message).setStyle(new Notification.BigTextStyle().bigText(message))
                .setAutoCancel(true).setContentIntent(tap);
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify(8100 + Math.abs(type.hashCode() % 1000), builder.build());
    }
}
