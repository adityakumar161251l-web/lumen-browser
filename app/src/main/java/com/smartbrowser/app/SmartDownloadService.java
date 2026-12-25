package com.smartbrowser.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;

import java.util.List;

/**
 * Smart Browser v70 — Foreground Download Service with Chrome-style Live Notification
 * Shows real-time speed, progress bar, ETA, Pause/Cancel actions, and Completion alert.
 */
public class SmartDownloadService extends Service {

    public static final String ACTION_START  = "com.smartbrowser.app.DL_START";
    public static final String ACTION_UPDATE = "com.smartbrowser.app.DL_UPDATE";
    public static final String ACTION_PAUSE  = "com.smartbrowser.app.DL_PAUSE";
    public static final String ACTION_CANCEL = "com.smartbrowser.app.DL_CANCEL";
    public static final String EXTRA_DL_ID   = "dl_id";

    private static final String CH_PROGRESS  = "smart_dl_progress_v1";
    private static final String CH_COMPLETE  = "smart_dl_complete_v1";
    private static final int NOTIF_PROGRESS_ID = 7001;

    private boolean foregroundStarted = false;
    private long lastNotifMs = 0L;

    public static void notifyProgress(Context ctx) {
        try {
            SmartDownloadManager dm = SmartDownloadManager.getInstance(ctx);
            Intent i = new Intent(ctx, SmartDownloadService.class);
            i.setAction(ACTION_UPDATE);
            if (dm.getActiveCount() > 0) {
                if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i);
                else ctx.startService(i);
            } else {
                ctx.startService(i);
            }
        } catch (Throwable ignored) {}
    }

    public static void notifyCompleted(Context ctx, SmartDownloadManager.DownloadItem item) {
        try {
            ensureChannels(ctx);
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;

            Intent openIntent = new Intent(ctx, MainActivity.class);
            openIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            openIntent.putExtra("open_downloads", true);
            openIntent.putExtra("open_download_id", item.id);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
            PendingIntent pi = PendingIntent.getActivity(ctx, item.id.hashCode(), openIntent, flags);

            Notification.Builder b = (Build.VERSION.SDK_INT >= 26)
                    ? new Notification.Builder(ctx, CH_COMPLETE)
                    : new Notification.Builder(ctx);
            b.setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle(item.fileName)
                    .setContentText("Download complete · " + SmartDownloadManager.formatSize(Math.max(item.totalBytes, item.downloadedBytes)))
                    .setAutoCancel(true)
                    .setContentIntent(pi);

            nm.notify(7100 + Math.abs(item.id.hashCode() % 900), b.build());
            notifyProgress(ctx);
        } catch (Throwable ignored) {}
    }

    private static void ensureChannels(Context ctx) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (nm.getNotificationChannel(CH_PROGRESS) == null) {
                NotificationChannel ch = new NotificationChannel(CH_PROGRESS, "Active Downloads", NotificationManager.IMPORTANCE_LOW);
                ch.setDescription("Live download progress and speed");
                ch.setShowBadge(false);
                nm.createNotificationChannel(ch);
            }
            if (nm.getNotificationChannel(CH_COMPLETE) == null) {
                NotificationChannel ch2 = new NotificationChannel(CH_COMPLETE, "Completed Downloads", NotificationManager.IMPORTANCE_DEFAULT);
                ch2.setDescription("Notifications when downloads finish");
                nm.createNotificationChannel(ch2);
            }
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ensureChannels(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : ACTION_START;
        SmartDownloadManager dm = SmartDownloadManager.getInstance(this);

        if (ACTION_PAUSE.equals(action)) {
            String id = intent.getStringExtra(EXTRA_DL_ID);
            if (id != null && !id.isEmpty()) {
                dm.pause(id);
            } else {
                for (SmartDownloadManager.DownloadItem it : dm.getAllItems()) {
                    if (it.status == SmartDownloadManager.STATUS_RUNNING) dm.pause(it.id);
                }
            }
        } else if (ACTION_CANCEL.equals(action)) {
            String id = intent.getStringExtra(EXTRA_DL_ID);
            if (id != null && !id.isEmpty()) {
                dm.cancel(id);
            } else {
                for (SmartDownloadManager.DownloadItem it : dm.getAllItems()) {
                    if (it.status == SmartDownloadManager.STATUS_RUNNING) dm.cancel(it.id);
                }
            }
        }

        int active = dm.getActiveCount();
        if (active <= 0) {
            if (foregroundStarted) {
                try {
                    if (Build.VERSION.SDK_INT >= 24) stopForeground(STOP_FOREGROUND_REMOVE);
                    else stopForeground(true);
                } catch (Throwable ignored) {}
                foregroundStarted = false;
            }
            stopSelf();
            return START_NOT_STICKY;
        }

        long now = System.currentTimeMillis();
        if (foregroundStarted && ACTION_UPDATE.equals(action) && (now - lastNotifMs < 450L)) {
            return START_NOT_STICKY;
        }
        lastNotifMs = now;

        Notification notif = buildProgressNotification(dm);
        if (!foregroundStarted) {
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    startForeground(NOTIF_PROGRESS_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
                } else {
                    startForeground(NOTIF_PROGRESS_ID, notif);
                }
                foregroundStarted = true;
            } catch (Throwable e) {
                try {
                    startForeground(NOTIF_PROGRESS_ID, notif);
                    foregroundStarted = true;
                } catch (Throwable ignored) {}
            }
        } else {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.notify(NOTIF_PROGRESS_ID, notif);
        }

        return START_NOT_STICKY;
    }

    private Notification buildProgressNotification(SmartDownloadManager dm) {
        List<SmartDownloadManager.DownloadItem> all = dm.getAllItems();
        SmartDownloadManager.DownloadItem first = null;
        int activeCount = 0;
        long totalDown = 0;
        long totalSize = 0;
        boolean hasKnownTotal = true;

        for (SmartDownloadManager.DownloadItem it : all) {
            if (it.status == SmartDownloadManager.STATUS_RUNNING) {
                if (first == null) first = it;
                activeCount++;
                totalDown += it.downloadedBytes;
                if (it.totalBytes > 0) totalSize += it.totalBytes;
                else hasKnownTotal = false;
            }
        }

        String title;
        String sub;
        int pct = 0;
        boolean indeterminate = !hasKnownTotal || totalSize <= 0;
        long speed = dm.getTotalActiveSpeedBytesPerSec();
        long eta = dm.getTotalEtaSeconds();

        if (activeCount == 1 && first != null) {
            title = first.fileName;
            pct = first.getProgressPercent();
            indeterminate = first.totalBytes <= 0;
            StringBuilder sb = new StringBuilder();
            if (!indeterminate) sb.append(pct).append("% · ");
            sb.append(SmartDownloadManager.formatSpeed(speed));
            sb.append(" · ").append(SmartDownloadManager.formatSize(first.downloadedBytes));
            if (first.totalBytes > 0) sb.append("/").append(SmartDownloadManager.formatSize(first.totalBytes));
            if (eta > 0) sb.append(" · ").append(SmartDownloadManager.formatEta(eta)).append(" left");
            sub = sb.toString();
        } else {
            title = "Downloading " + activeCount + " files";
            if (!indeterminate && totalSize > 0) pct = (int) Math.min(100L, (totalDown * 100L) / totalSize);
            sub = SmartDownloadManager.formatSpeed(speed) + " · " + SmartDownloadManager.formatSize(totalDown)
                    + (eta > 0 ? (" · " + SmartDownloadManager.formatEta(eta) + " left") : "");
        }

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);

        Intent openAct = new Intent(this, MainActivity.class);
        openAct.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        openAct.putExtra("open_downloads", true);
        PendingIntent contentPi = PendingIntent.getActivity(this, 7001, openAct, piFlags);

        Intent pauseInt = new Intent(this, SmartDownloadService.class);
        pauseInt.setAction(ACTION_PAUSE);
        if (activeCount == 1 && first != null) pauseInt.putExtra(EXTRA_DL_ID, first.id);
        PendingIntent pausePi = PendingIntent.getService(this, 7002, pauseInt, piFlags);

        Intent cancelInt = new Intent(this, SmartDownloadService.class);
        cancelInt.setAction(ACTION_CANCEL);
        if (activeCount == 1 && first != null) cancelInt.putExtra(EXTRA_DL_ID, first.id);
        PendingIntent cancelPi = PendingIntent.getService(this, 7003, cancelInt, piFlags);

        Notification.Builder b = (Build.VERSION.SDK_INT >= 26)
                ? new Notification.Builder(this, CH_PROGRESS)
                : new Notification.Builder(this);

        b.setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(title)
                .setContentText(sub)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setProgress(100, pct, indeterminate)
                .setContentIntent(contentPi)
                .addAction(new Notification.Action.Builder(null, "Pause", pausePi).build())
                .addAction(new Notification.Action.Builder(null, "Cancel", cancelPi).build());

        return b.build();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
