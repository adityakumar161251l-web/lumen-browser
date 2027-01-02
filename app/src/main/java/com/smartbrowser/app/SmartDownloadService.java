package com.smartbrowser.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;

import java.io.File;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;

/**
 * Smart Browser — Foreground Download Service with Chrome-style System Notifications
 * Supports all 4 states: Downloading (ETA in header + clean size), Paused (Resume/Cancel),
 * Completed (1-line filename + media thumbnail), and Failed (Retry/Cancel).
 */
public class SmartDownloadService extends Service {

    public static final String ACTION_START  = "com.smartbrowser.app.DL_START";
    public static final String ACTION_UPDATE = "com.smartbrowser.app.DL_UPDATE";
    public static final String ACTION_PAUSE  = "com.smartbrowser.app.DL_PAUSE";
    public static final String ACTION_RESUME = "com.smartbrowser.app.DL_RESUME";
    public static final String ACTION_CANCEL = "com.smartbrowser.app.DL_CANCEL";
    public static final String EXTRA_DL_ID   = "dl_id";

    private static final String CH_PROGRESS  = "smart_dl_progress_v1";
    private static final String CH_COMPLETE  = "smart_dl_complete_v2";
    private static final int NOTIF_PROGRESS_ID = 7001;

    private boolean foregroundStarted = false;
    private long lastNotifMs = 0L;

    private static int itemNotifId(String id) {
        return 7100 + Math.abs((id != null ? id.hashCode() : 0) % 900);
    }

    private static String formatNotifFileName(String raw) {
        if (raw == null) return "Download";
        String name = raw.trim();
        if (name.length() <= 30) return name;
        int dot = name.lastIndexOf('.');
        if (dot > 0 && dot >= name.length() - 6 && dot < name.length() - 1) {
            String ext = name.substring(dot); // e.g. ".jpeg"
            int keep = Math.max(10, 26 - ext.length());
            if (keep < dot) {
                return name.substring(0, keep) + "..." + ext;
            }
        }
        return name.substring(0, 27) + "...";
    }

    private static String formatChromeEta(long sec) {
        if (sec <= 0) return "";
        if (sec < 60) return sec + (sec == 1 ? " sec left" : " secs left");
        long mins = (sec + 30) / 60;
        if (mins < 60) return mins + (mins == 1 ? " min left" : " mins left");
        long hrs = mins / 60;
        long rem = mins % 60;
        return rem > 0 ? (hrs + "h " + rem + "m left") : (hrs + (hrs == 1 ? " hr left" : " hrs left"));
    }

    private static Bitmap loadMediaThumbnail(Context ctx, SmartDownloadManager.DownloadItem item) {
        if (ctx == null || item == null || item.savedUri == null || item.savedUri.isEmpty()) return null;
        String mime = item.mimeType != null ? item.mimeType.toLowerCase(Locale.US) : "";
        String fn = item.fileName != null ? item.fileName.toLowerCase(Locale.US) : "";
        boolean isImg = mime.startsWith("image/") || fn.endsWith(".jpg") || fn.endsWith(".jpeg") || fn.endsWith(".png") || fn.endsWith(".webp");
        boolean isVid = mime.startsWith("video/") || fn.endsWith(".mp4") || fn.endsWith(".mkv") || fn.endsWith(".webm");
        if (!isImg && !isVid) return null;

        try {
            Uri uri = item.savedUri.startsWith("content://") || item.savedUri.startsWith("file://")
                    ? Uri.parse(item.savedUri)
                    : Uri.fromFile(new File(item.savedUri));
            Bitmap bmp = null;
            if (isImg) {
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                    if (is != null) BitmapFactory.decodeStream(is, null, bounds);
                }
                if (bounds.outWidth > 0 && bounds.outHeight > 0) {
                    int sample = 1;
                    int target = 160;
                    while ((bounds.outWidth / (sample * 2)) >= target && (bounds.outHeight / (sample * 2)) >= target) {
                        sample *= 2;
                    }
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = sample;
                    try (InputStream is2 = ctx.getContentResolver().openInputStream(uri)) {
                        if (is2 != null) bmp = BitmapFactory.decodeStream(is2, null, opts);
                    }
                }
            } else {
                MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                try {
                    mmr.setDataSource(ctx, uri);
                    bmp = mmr.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                } finally {
                    try { mmr.release(); } catch (Throwable ignored) {}
                }
            }
            if (bmp != null) {
                int w = bmp.getWidth(), h = bmp.getHeight();
                int side = Math.min(w, h);
                Bitmap sq = Bitmap.createBitmap(bmp, Math.max(0, (w - side) / 2), Math.max(0, (h - side) / 2), side, side);
                Bitmap scaled = Bitmap.createScaledBitmap(sq, 128, 128, true);
                if (sq != bmp && sq != scaled) sq.recycle();
                if (bmp != scaled) bmp.recycle();
                return scaled;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static void cancelItemNotification(Context ctx, String id) {
        if (ctx == null || id == null || id.isEmpty()) return;
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(itemNotifId(id));
        } catch (Throwable ignored) {}
    }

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

    public static void notifyPaused(Context ctx, SmartDownloadManager.DownloadItem item) {
        if (ctx == null || item == null) return;
        try {
            ensureChannels(ctx);
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;

            int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
            int reqBase = Math.abs(item.id.hashCode() % 10000);

            Intent openIntent = new Intent(ctx, MainActivity.class);
            openIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            openIntent.putExtra("open_downloads", true);
            openIntent.putExtra("open_download_id", item.id);
            PendingIntent contentPi = PendingIntent.getActivity(ctx, 10000 + reqBase, openIntent, piFlags);

            Intent resumeInt = new Intent(ctx, SmartDownloadService.class);
            resumeInt.setAction(ACTION_RESUME);
            resumeInt.putExtra(EXTRA_DL_ID, item.id);
            PendingIntent resumePi = PendingIntent.getService(ctx, 20000 + reqBase, resumeInt, piFlags);

            Intent cancelInt = new Intent(ctx, SmartDownloadService.class);
            cancelInt.setAction(ACTION_CANCEL);
            cancelInt.putExtra(EXTRA_DL_ID, item.id);
            PendingIntent cancelPi = PendingIntent.getService(ctx, 30000 + reqBase, cancelInt, piFlags);

            Notification.Builder b = (Build.VERSION.SDK_INT >= 26)
                    ? new Notification.Builder(ctx, CH_COMPLETE)
                    : new Notification.Builder(ctx);
            b.setSmallIcon(android.R.drawable.ic_media_pause)
                    .setContentTitle(formatNotifFileName(item.fileName))
                    .setContentText("Download paused")
                    .setOngoing(false)
                    .setAutoCancel(false)
                    .setOnlyAlertOnce(true)
                    .setContentIntent(contentPi)
                    .addAction(new Notification.Action.Builder(null, "Resume", resumePi).build())
                    .addAction(new Notification.Action.Builder(null, "Cancel", cancelPi).build());

            nm.notify(itemNotifId(item.id), b.build());
        } catch (Throwable ignored) {}
    }

    public static void notifyFailed(Context ctx, SmartDownloadManager.DownloadItem item) {
        if (ctx == null || item == null) return;
        try {
            ensureChannels(ctx);
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;

            int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
            int reqBase = Math.abs(item.id.hashCode() % 10000);

            Intent openIntent = new Intent(ctx, MainActivity.class);
            openIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            openIntent.putExtra("open_downloads", true);
            openIntent.putExtra("open_download_id", item.id);
            PendingIntent contentPi = PendingIntent.getActivity(ctx, 40000 + reqBase, openIntent, piFlags);

            Intent retryInt = new Intent(ctx, SmartDownloadService.class);
            retryInt.setAction(ACTION_RESUME);
            retryInt.putExtra(EXTRA_DL_ID, item.id);
            PendingIntent retryPi = PendingIntent.getService(ctx, 50000 + reqBase, retryInt, piFlags);

            Intent cancelInt = new Intent(ctx, SmartDownloadService.class);
            cancelInt.setAction(ACTION_CANCEL);
            cancelInt.putExtra(EXTRA_DL_ID, item.id);
            PendingIntent cancelPi = PendingIntent.getService(ctx, 60000 + reqBase, cancelInt, piFlags);

            Notification.Builder b = (Build.VERSION.SDK_INT >= 26)
                    ? new Notification.Builder(ctx, CH_COMPLETE)
                    : new Notification.Builder(ctx);
            b.setSmallIcon(android.R.drawable.stat_notify_error)
                    .setContentTitle(formatNotifFileName(item.fileName))
                    .setContentText("Download failed")
                    .setOngoing(false)
                    .setAutoCancel(true)
                    .setOnlyAlertOnce(true)
                    .setContentIntent(contentPi)
                    .addAction(new Notification.Action.Builder(null, "Retry", retryPi).build())
                    .addAction(new Notification.Action.Builder(null, "Cancel", cancelPi).build());

            nm.notify(itemNotifId(item.id), b.build());
        } catch (Throwable ignored) {}
    }

    public static void notifyCompleted(Context ctx, SmartDownloadManager.DownloadItem item) {
        if (ctx == null || item == null) return;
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
                    .setContentTitle(formatNotifFileName(item.fileName))
                    .setContentText("Download complete · " + SmartDownloadManager.formatSize(Math.max(item.totalBytes, item.downloadedBytes)))
                    .setAutoCancel(true)
                    .setContentIntent(pi);

            Bitmap thumb = loadMediaThumbnail(ctx, item);
            if (thumb != null) {
                b.setLargeIcon(thumb);
            }

            nm.notify(itemNotifId(item.id), b.build());
            notifyProgress(ctx);
        } catch (Throwable ignored) {}
    }

    private static void ensureChannels(Context ctx) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (nm.getNotificationChannel(CH_PROGRESS) == null) {
                NotificationChannel ch = new NotificationChannel(CH_PROGRESS, "Active Downloads", NotificationManager.IMPORTANCE_LOW);
                ch.setDescription("Live download progress");
                ch.setShowBadge(false);
                nm.createNotificationChannel(ch);
            }
            if (nm.getNotificationChannel(CH_COMPLETE) == null) {
                NotificationChannel ch2 = new NotificationChannel(CH_COMPLETE, "Download Updates", NotificationManager.IMPORTANCE_LOW);
                ch2.setDescription("Completed, paused, and failed downloads");
                ch2.setShowBadge(false);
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
        } else if (ACTION_RESUME.equals(action)) {
            String id = intent.getStringExtra(EXTRA_DL_ID);
            if (id != null && !id.isEmpty()) {
                cancelItemNotification(this, id);
                dm.resume(id);
            }
        } else if (ACTION_CANCEL.equals(action)) {
            String id = intent.getStringExtra(EXTRA_DL_ID);
            if (id != null && !id.isEmpty()) {
                cancelItemNotification(this, id);
                dm.cancel(id);
            } else {
                for (SmartDownloadManager.DownloadItem it : dm.getAllItems()) {
                    if (it.status == SmartDownloadManager.STATUS_RUNNING) {
                        cancelItemNotification(this, it.id);
                        dm.cancel(it.id);
                    }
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
        String body;
        int pct = 0;
        boolean indeterminate = !hasKnownTotal || totalSize <= 0;
        long eta = dm.getTotalEtaSeconds();

        if (activeCount == 1 && first != null) {
            title = formatNotifFileName(first.fileName);
            pct = first.getProgressPercent();
            indeterminate = first.totalBytes <= 0;
            body = SmartDownloadManager.formatSize(first.downloadedBytes)
                    + (first.totalBytes > 0 ? ("/" + SmartDownloadManager.formatSize(first.totalBytes)) : "");
        } else {
            title = "Downloading " + activeCount + " files";
            if (!indeterminate && totalSize > 0) pct = (int) Math.min(100L, (totalDown * 100L) / totalSize);
            body = SmartDownloadManager.formatSize(totalDown)
                    + (!indeterminate && totalSize > 0 ? ("/" + SmartDownloadManager.formatSize(totalSize)) : "");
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

        String etaSub = formatChromeEta(eta);
        if (!etaSub.isEmpty()) {
            b.setSubText(etaSub);
        }

        b.setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(title)
                .setContentText(body)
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
