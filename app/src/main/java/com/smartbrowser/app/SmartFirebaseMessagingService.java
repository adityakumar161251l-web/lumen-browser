package com.smartbrowser.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import java.util.Map;

public class SmartFirebaseMessagingService extends FirebaseMessagingService {
    private static final String CHANNEL_ID = "smart_browser_push";

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        try {
            getSharedPreferences("smart_browser_prefs", MODE_PRIVATE)
                .edit().putString("fcm_token", token != null ? token : "").apply();
        } catch (Throwable ignored) {}
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        try {
            String title = "Smart Browser";
            String body = "";
            String clickUrl = "";

            if (remoteMessage.getNotification() != null) {
                if (remoteMessage.getNotification().getTitle() != null && !remoteMessage.getNotification().getTitle().isEmpty()) {
                    title = remoteMessage.getNotification().getTitle();
                }
                if (remoteMessage.getNotification().getBody() != null) {
                    body = remoteMessage.getNotification().getBody();
                }
            }
            Map<String, String> data = remoteMessage.getData();
            if (data != null && !data.isEmpty()) {
                if (data.containsKey("title") && data.get("title") != null && !data.get("title").isEmpty()) {
                    title = data.get("title");
                }
                if (data.containsKey("body") && data.get("body") != null && !data.get("body").isEmpty()) {
                    body = data.get("body");
                }
                if (data.containsKey("url") && data.get("url") != null) {
                    clickUrl = data.get("url").trim();
                }
            }
            if (body == null || body.isEmpty()) return;

            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;

            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Smart Browser Updates", NotificationManager.IMPORTANCE_DEFAULT);
                ch.setDescription("App updates and important notifications");
                nm.createNotificationChannel(ch);
            }

            Intent launchIntent;
            if (!clickUrl.isEmpty() && (clickUrl.startsWith("http://") || clickUrl.startsWith("https://"))) {
                launchIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(clickUrl), this, MainActivity.class);
            } else {
                launchIntent = new Intent(this, MainActivity.class);
            }
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) piFlags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = PendingIntent.getActivity(this, (int) (System.currentTimeMillis() & 0x7fff), launchIntent, piFlags);

            Notification.Builder nb = (Build.VERSION.SDK_INT >= 26)
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);

            if (Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return;
            }
            nb.setSmallIcon(R.drawable.ic_stat_smart_browser)
              .setContentTitle(title)
              .setContentText(body)
              .setStyle(new Notification.BigTextStyle().bigText(body))
              .setAutoCancel(true)
              .setContentIntent(pi);

            nm.notify((int) (System.currentTimeMillis() & 0x7fffffff), nb.build());
        } catch (Throwable ignored) {}
    }
}
