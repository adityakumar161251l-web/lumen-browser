package com.smartbrowser.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Rich Background Media Service (v1.0.92).
 * Features live MediaSession seekbar (duration + position + onSeekTo),
 * async video thumbnail / album artwork loading for Android 13+ tinted media cards,
 * real video title & channel/site subtitle, custom Stop action, WakeLock keepalive,
 * and multi-app audio compatibility (no competing AudioFocus grab).
 */
public class BgMediaService extends Service {

    public static final String ACTION_START         = "com.smartbrowser.app.BG_MEDIA_START";
    public static final String ACTION_PIP_KEEPALIVE = "com.smartbrowser.app.BG_MEDIA_PIP_KEEPALIVE";
    public static final String ACTION_STOP          = "com.smartbrowser.app.BG_MEDIA_STOP";
    public static final String ACTION_PLAY_PAUSE    = "com.smartbrowser.app.BG_MEDIA_PLAY_PAUSE";
    public static final String ACTION_PREV          = "com.smartbrowser.app.BG_MEDIA_PREV";
    public static final String ACTION_NEXT          = "com.smartbrowser.app.BG_MEDIA_NEXT";
    public static final String CUSTOM_ACTION_STOP   = "com.smartbrowser.app.CUSTOM_STOP";

    public static final String EXTRA_TITLE    = "title";
    public static final String EXTRA_ARTIST   = "artist";
    public static final String EXTRA_ARTWORK  = "artwork";
    public static final String EXTRA_DURATION = "duration";
    public static final String EXTRA_POSITION = "position";

    public static volatile boolean isRunning = false;
    public static volatile boolean pipModeActive = false;
    private static volatile BgMediaService activeInstance = null;

    private static final String CHANNEL_ID = "lumen_bg_media_v2";
    private static final int NOTIF_ID = 4101;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService artExecutor = Executors.newSingleThreadExecutor();

    private PowerManager.WakeLock wakeLock;
    private MediaSession mediaSession;
    private AudioManager audioManager;
    private AudioFocusRequest audioFocusRequest;
    private boolean hasAudioFocus = false;
    private boolean pausedByFocusLoss = false;
    private boolean noisyReceiverRegistered = false;
    private boolean foregroundActive = false;

    private String currentTitle = "Smart Browser";
    private String currentArtist = "Smart Browser · Background Play";
    private String currentArtworkUrl = "";
    private String loadingArtworkUrl = "";
    private Bitmap currentArtworkBitmap = null;
    private long currentDurationMs = -1L;
    private long currentPositionMs = 0L;
    private boolean isPlaying = true;
    private long lastNotifPushMs = 0L;

    public static void updateMetadata(
            String title,
            String artist,
            String artworkUrl,
            long durationMs,
            long positionMs,
            boolean playing
    ) {
        BgMediaService svc = activeInstance;
        if (svc == null || !isRunning) return;
        svc.applyMetadataUpdate(title, artist, artworkUrl, durationMs, positionMs, playing);
    }

    private final BroadcastReceiver becomingNoisyReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) {
                if (isPlaying) {
                    isPlaying = false;
                    pausedByFocusLoss = false;
                    MainActivity.handleNotificationMediaAction("pause");
                    updateNotification();
                }
            }
        }
    };

    private final AudioManager.OnAudioFocusChangeListener focusListener = focusChange -> {
        // Intentionally unused: Chromium WebView manages native audio output,
        // and user prefers uninterrupted multi-app audio playback.
    };

    @Override
    public void onCreate() {
        super.onCreate();
        activeInstance = this;
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        createChannel();
        initMediaSession();
        registerNoisyReceiver();
    }

    private void registerNoisyReceiver() {
        if (noisyReceiverRegistered) return;
        try {
            IntentFilter flt = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(becomingNoisyReceiver, flt, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(becomingNoisyReceiver, flt);
            }
            noisyReceiverRegistered = true;
        } catch (Throwable ignored) {}
    }

    private void unregisterNoisyReceiver() {
        if (!noisyReceiverRegistered) return;
        try { unregisterReceiver(becomingNoisyReceiver); } catch (Throwable ignored) {}
        noisyReceiverRegistered = false;
    }

    private void requestAudioFocus() {
        // Intentionally no-op for multi-app audio compatibility and zero WebView self-conflict.
        hasAudioFocus = false;
    }

    private void abandonAudioFocus() {
        if (audioManager == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 26 && audioFocusRequest != null) {
                audioManager.abandonAudioFocusRequest(audioFocusRequest);
            } else {
                audioManager.abandonAudioFocus(focusListener);
            }
        } catch (Throwable ignored) {}
        hasAudioFocus = false;
        pausedByFocusLoss = false;
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    "Background Media Controls",
                    NotificationManager.IMPORTANCE_LOW
                );
                ch.setDescription("Controls YouTube and web audio playing in the background");
                ch.setShowBadge(false);
                ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
                nm.createNotificationChannel(ch);
            }
        }
    }

    private void initMediaSession() {
        try {
            mediaSession = new MediaSession(this, "SmartBrowserBgMedia");
            mediaSession.setCallback(new MediaSession.Callback() {
                @Override
                public void onPlay() {
                    pausedByFocusLoss = false;
                    isPlaying = true;
                    requestAudioFocus();
                    MainActivity.handleNotificationMediaAction("play");
                    updateNotification();
                }

                @Override
                public void onPause() {
                    pausedByFocusLoss = false;
                    isPlaying = false;
                    if (mediaSession != null) mediaSession.setActive(true);
                    MainActivity.handleNotificationMediaAction("pause");
                    updateNotification();
                }

                @Override
                public void onSkipToNext() {
                    MainActivity.handleNotificationMediaAction("next");
                }

                @Override
                public void onSkipToPrevious() {
                    MainActivity.handleNotificationMediaAction("prev");
                }

                @Override
                public void onSeekTo(long pos) {
                    currentPositionMs = Math.max(0L, pos);
                    updateMediaSessionState();
                    MainActivity.handleNotificationSeekTo(currentPositionMs);
                }

                @Override
                public void onCustomAction(String action, Bundle extras) {
                    if (CUSTOM_ACTION_STOP.equals(action)) {
                        MainActivity.handleNotificationMediaAction("stop");
                        stopSelfService();
                    }
                }

                @Override
                public void onStop() {
                    MainActivity.handleNotificationMediaAction("stop");
                    stopSelfService();
                }
            });
            mediaSession.setActive(true);
        } catch (Throwable ignored) {}
    }

    private void applyMetadataUpdate(
            final String title,
            final String artist,
            final String artworkUrl,
            final long durationMs,
            final long positionMs,
            final boolean playing
    ) {
        mainHandler.post(() -> {
            if (!isRunning) return;
            boolean changed = false;
            if (title != null) {
                String t = title.trim();
                if (!t.isEmpty() && !t.equals(currentTitle)) {
                    currentTitle = t;
                    changed = true;
                }
            }
            if (artist != null) {
                String a = artist.trim();
                if (!a.isEmpty() && !a.equals(currentArtist)) {
                    currentArtist = a;
                    changed = true;
                }
            }
            if (durationMs > 0 && Math.abs(durationMs - currentDurationMs) > 1500L) {
                currentDurationMs = durationMs;
                changed = true;
            }
            if (positionMs >= 0) {
                currentPositionMs = positionMs;
            }
            if (isPlaying != playing) {
                isPlaying = playing;
                changed = true;
            }
            String cleanArt = artworkUrl != null ? artworkUrl.trim() : "";
            if (!cleanArt.isEmpty() && !cleanArt.equals(currentArtworkUrl) && !cleanArt.equals(loadingArtworkUrl)) {
                fetchArtworkAsync(cleanArt);
            }
            long now = System.currentTimeMillis();
            if (changed || (now - lastNotifPushMs) >= 3500L) {
                lastNotifPushMs = now;
                updateNotification();
            } else {
                updateMediaSessionState();
            }
        });
    }

    private void fetchArtworkAsync(final String urlStr) {
        if (urlStr == null || !(urlStr.startsWith("http://") || urlStr.startsWith("https://"))) return;
        loadingArtworkUrl = urlStr;
        artExecutor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL u = new URL(urlStr);
                conn = (HttpURLConnection) u.openConnection();
                conn.setConnectTimeout(4000);
                conn.setReadTimeout(5000);
                conn.setInstanceFollowRedirects(true);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/128.0 Mobile Safari/537.36");
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) return;
                InputStream is = conn.getInputStream();
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                int total = 0;
                while ((n = is.read(buf)) > 0) {
                    total += n;
                    if (total > 2 * 1024 * 1024) return;
                    bos.write(buf, 0, n);
                }
                is.close();
                byte[] data = bos.toByteArray();
                Bitmap raw = BitmapFactory.decodeByteArray(data, 0, data.length);
                if (raw == null) return;
                Bitmap scaled = raw;
                int maxDim = 384;
                if (raw.getWidth() > maxDim || raw.getHeight() > maxDim) {
                    float r = Math.min((float) maxDim / raw.getWidth(), (float) maxDim / raw.getHeight());
                    int nw = Math.max(1, Math.round(raw.getWidth() * r));
                    int nh = Math.max(1, Math.round(raw.getHeight() * r));
                    scaled = Bitmap.createScaledBitmap(raw, nw, nh, true);
                    if (scaled != raw) raw.recycle();
                }
                final Bitmap finalBmp = scaled;
                mainHandler.post(() -> {
                    if (!isRunning) {
                        try { finalBmp.recycle(); } catch (Throwable ignored) {}
                        return;
                    }
                    Bitmap old = currentArtworkBitmap;
                    currentArtworkBitmap = finalBmp;
                    currentArtworkUrl = urlStr;
                    loadingArtworkUrl = "";
                    updateNotification();
                    if (old != null && old != finalBmp && !old.isRecycled()) {
                        try { old.recycle(); } catch (Throwable ignored) {}
                    }
                });
            } catch (Throwable ignored) {
                mainHandler.post(() -> {
                    if (urlStr.equals(loadingArtworkUrl)) loadingArtworkUrl = "";
                });
            } finally {
                if (conn != null) {
                    try { conn.disconnect(); } catch (Throwable ignored) {}
                }
            }
        });
    }

    private void updateMediaSessionState() {
        if (mediaSession == null) return;
        try {
            MediaMetadata.Builder mb = new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, currentTitle)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, currentArtist);
            if (currentDurationMs > 0) {
                mb.putLong(MediaMetadata.METADATA_KEY_DURATION, currentDurationMs);
            }
            if (currentArtworkBitmap != null && !currentArtworkBitmap.isRecycled()) {
                mb.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, currentArtworkBitmap);
            }
            mediaSession.setMetadata(mb.build());

            long actions = PlaybackState.ACTION_PLAY
                | PlaybackState.ACTION_PAUSE
                | PlaybackState.ACTION_PLAY_PAUSE
                | PlaybackState.ACTION_SKIP_TO_NEXT
                | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                | PlaybackState.ACTION_STOP;
            if (currentDurationMs > 0) {
                actions |= PlaybackState.ACTION_SEEK_TO;
            }
            long pos = (currentDurationMs > 0 && currentPositionMs >= 0)
                ? currentPositionMs
                : PlaybackState.PLAYBACK_POSITION_UNKNOWN;

            PlaybackState.Builder pb = new PlaybackState.Builder()
                .setActions(actions)
                .setState(
                    isPlaying ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED,
                    pos,
                    isPlaying ? 1.0f : 0.0f
                )
                .addCustomAction(new PlaybackState.CustomAction.Builder(
                    CUSTOM_ACTION_STOP,
                    "Stop",
                    android.R.drawable.ic_menu_close_clear_cancel
                ).build());

            mediaSession.setPlaybackState(pb.build());
        } catch (Throwable ignored) {}
    }

    private PendingIntent actionPi(String action, int reqCode) {
        Intent i = new Intent(this, BgMediaService.class);
        i.setAction(action);
        return PendingIntent.getService(
            this, reqCode, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private Notification buildNotification() {
        updateMediaSessionState();

        Intent openIntent = new Intent(this, MainActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(
            this, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        int playPauseIcon = isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play;
        String playPauseLabel = isPlaying ? "Pause" : "Play";

        Notification.Builder nb = (Build.VERSION.SDK_INT >= 26)
            ? new Notification.Builder(this, CHANNEL_ID)
            : new Notification.Builder(this);

        nb.setContentTitle(currentTitle)
          .setContentText(currentArtist)
          .setSubText(isPlaying ? "Background Play" : "Paused")
          .setSmallIcon(R.drawable.ic_stat_smart_browser)
          .setContentIntent(openPi)
          .setOngoing(true)
          .setColor(0xFF1E3A8A)
          .setVisibility(Notification.VISIBILITY_PUBLIC)
          .addAction(new Notification.Action.Builder(
              android.R.drawable.ic_media_previous, "Prev", actionPi(ACTION_PREV, 1)).build())
          .addAction(new Notification.Action.Builder(
              playPauseIcon, playPauseLabel, actionPi(ACTION_PLAY_PAUSE, 2)).build())
          .addAction(new Notification.Action.Builder(
              android.R.drawable.ic_media_next, "Next", actionPi(ACTION_NEXT, 3)).build())
          .addAction(new Notification.Action.Builder(
              android.R.drawable.ic_menu_close_clear_cancel, "Stop", actionPi(ACTION_STOP, 4)).build());

        if (Build.VERSION.SDK_INT >= 26) {
            nb.setColorized(true);
        }
        if (currentArtworkBitmap != null && !currentArtworkBitmap.isRecycled()) {
            nb.setLargeIcon(currentArtworkBitmap);
        }

        if (mediaSession != null) {
            nb.setStyle(new Notification.MediaStyle()
                .setMediaSession(mediaSession.getSessionToken())
                .setShowActionsInCompactView(0, 1, 2));
        }
        return nb.build();
    }

    private void updateNotification() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null) nm.notify(NOTIF_ID, buildNotification());
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("deprecation")
    private void stopSelfService() {
        isRunning = false;
        abandonAudioFocus();
        unregisterNoisyReceiver();
        releaseWakeLock();
        if (mediaSession != null) {
            try { mediaSession.setActive(false); } catch (Throwable ignored) {}
        }
        if (foregroundActive) {
            foregroundActive = false;
            try {
                if (Build.VERSION.SDK_INT >= 24) {
                    stopForeground(STOP_FOREGROUND_REMOVE);
                } else {
                    stopForeground(true);
                }
            } catch (Throwable ignored) {}
        }
        stopSelf();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String act = intent != null ? intent.getAction() : ACTION_START;

        if (ACTION_STOP.equals(act)) {
            MainActivity.handleNotificationMediaAction("stop");
            stopSelfService();
            return START_NOT_STICKY;
        }
        if (ACTION_PLAY_PAUSE.equals(act)) {
            isPlaying = !isPlaying;
            pausedByFocusLoss = false;
            if (isPlaying) requestAudioFocus();
            MainActivity.handleNotificationMediaAction(isPlaying ? "play" : "pause");
            updateNotification();
            return START_NOT_STICKY;
        }
        if (ACTION_PREV.equals(act)) {
            MainActivity.handleNotificationMediaAction("prev");
            return START_NOT_STICKY;
        }
        if (ACTION_NEXT.equals(act)) {
            MainActivity.handleNotificationMediaAction("next");
            return START_NOT_STICKY;
        }

        if (intent != null) {
            String t = intent.getStringExtra(EXTRA_TITLE);
            if (t != null && !t.trim().isEmpty()) currentTitle = t.trim();
            String a = intent.getStringExtra(EXTRA_ARTIST);
            if (a != null && !a.trim().isEmpty()) currentArtist = a.trim();
            long dur = intent.getLongExtra(EXTRA_DURATION, -1L);
            if (dur > 0) currentDurationMs = dur;
            long pos = intent.getLongExtra(EXTRA_POSITION, -1L);
            if (pos >= 0) currentPositionMs = pos;
            String art = intent.getStringExtra(EXTRA_ARTWORK);
            if (art != null && !art.trim().isEmpty() && !art.trim().equals(currentArtworkUrl) && !art.trim().equals(loadingArtworkUrl)) {
                fetchArtworkAsync(art.trim());
            }
        }
        if (ACTION_PIP_KEEPALIVE.equals(act)) {
            pipModeActive = true;
        } else if (ACTION_START.equals(act)) {
            pipModeActive = false;
        }
        isPlaying = true;
        pausedByFocusLoss = false;

        try {
            Notification notif = buildNotification();
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            } else {
                startForeground(NOTIF_ID, notif);
            }
            foregroundActive = true;
            isRunning = true;
            registerNoisyReceiver();
            requestAudioFocus();
            acquireWakeLock();
        } catch (Throwable ignored) {
            stopSelfService();
            return START_NOT_STICKY;
        }

        return START_NOT_STICKY;
    }

    private void acquireWakeLock() {
        try {
            if (wakeLock == null) {
                PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
                if (pm != null) {
                    wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SmartBrowser::BgMedia");
                    wakeLock.setReferenceCounted(false);
                }
            }
            if (wakeLock != null && !wakeLock.isHeld()) {
                wakeLock.acquire(2 * 60 * 60 * 1000L);
            }
        } catch (Throwable ignored) {}
    }

    private void releaseWakeLock() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }
        } catch (Throwable ignored) {}
        wakeLock = null;
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        pipModeActive = false;
        if (activeInstance == this) activeInstance = null;
        abandonAudioFocus();
        unregisterNoisyReceiver();
        releaseWakeLock();
        if (mediaSession != null) {
            try {
                mediaSession.setActive(false);
                mediaSession.release();
            } catch (Throwable ignored) {}
            mediaSession = null;
        }
        try { artExecutor.shutdownNow(); } catch (Throwable ignored) {}
        if (currentArtworkBitmap != null && !currentArtworkBitmap.isRecycled()) {
            try { currentArtworkBitmap.recycle(); } catch (Throwable ignored) {}
        }
        currentArtworkBitmap = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
