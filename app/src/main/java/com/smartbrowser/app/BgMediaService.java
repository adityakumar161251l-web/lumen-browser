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
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

/**
 * Crash-safe Background Media Service (v1.0.84 Pro).
 * Safely handles API 33+ STOP_FOREGROUND_REMOVE, guards startForeground against
 * Android 12+ ForegroundServiceStartNotAllowedException, manages AudioFocus and
 * headphone disconnect (ACTION_AUDIO_BECOMING_NOISY), and cleanly releases
 * MediaSession and WakeLock on destroy.
 */
public class BgMediaService extends Service {

    public static final String ACTION_START      = "com.smartbrowser.app.BG_MEDIA_START";
    public static final String ACTION_STOP       = "com.smartbrowser.app.BG_MEDIA_STOP";
    public static final String ACTION_PLAY_PAUSE = "com.smartbrowser.app.BG_MEDIA_PLAY_PAUSE";
    public static final String ACTION_PREV       = "com.smartbrowser.app.BG_MEDIA_PREV";
    public static final String ACTION_NEXT       = "com.smartbrowser.app.BG_MEDIA_NEXT";
    public static final String EXTRA_TITLE       = "title";

    public static volatile boolean isRunning = false;

    private static final String CHANNEL_ID = "lumen_bg_media_v2";
    private static final int NOTIF_ID = 4101;

    private PowerManager.WakeLock wakeLock;
    private MediaSession mediaSession;
    private AudioManager audioManager;
    private AudioFocusRequest audioFocusRequest;
    private boolean hasAudioFocus = false;
    private boolean pausedByFocusLoss = false;
    private boolean noisyReceiverRegistered = false;
    private String currentTitle = "Smart Browser";
    private boolean isPlaying = true;
    private boolean foregroundActive = false;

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
        if (focusChange == AudioManager.AUDIOFOCUS_LOSS
                || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            if (isPlaying) {
                pausedByFocusLoss = (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT);
                isPlaying = false;
                MainActivity.handleNotificationMediaAction("pause");
                updateNotification();
            }
            if (focusChange == AudioManager.AUDIOFOCUS_LOSS) {
                hasAudioFocus = false;
            }
        } else if (focusChange == AudioManager.AUDIOFOCUS_GAIN) {
            hasAudioFocus = true;
            if (pausedByFocusLoss) {
                pausedByFocusLoss = false;
                isPlaying = true;
                MainActivity.handleNotificationMediaAction("play");
                updateNotification();
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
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
        if (audioManager == null || hasAudioFocus) return;
        try {
            int res;
            if (Build.VERSION.SDK_INT >= 26) {
                if (audioFocusRequest == null) {
                    AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build();
                    audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                        .setAudioAttributes(attrs)
                        .setAcceptsDelayedFocusGain(true)
                        .setOnAudioFocusChangeListener(focusListener)
                        .build();
                }
                res = audioManager.requestAudioFocus(audioFocusRequest);
            } else {
                res = audioManager.requestAudioFocus(
                    focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
            }
            hasAudioFocus = (res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED);
        } catch (Throwable ignored) {}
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
                public void onStop() {
                    MainActivity.handleNotificationMediaAction("stop");
                    stopSelfService();
                }
            });
            mediaSession.setActive(true);
        } catch (Throwable ignored) {}
    }

    private void updateMediaSessionState() {
        if (mediaSession == null) return;
        try {
            mediaSession.setMetadata(new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, currentTitle)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, "Smart Browser · Background Play")
                .build());
            long actions = PlaybackState.ACTION_PLAY
                | PlaybackState.ACTION_PAUSE
                | PlaybackState.ACTION_PLAY_PAUSE
                | PlaybackState.ACTION_SKIP_TO_NEXT
                | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                | PlaybackState.ACTION_STOP;
            mediaSession.setPlaybackState(new PlaybackState.Builder()
                .setActions(actions)
                .setState(isPlaying ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED,
                    PlaybackState.PLAYBACK_POSITION_UNKNOWN, isPlaying ? 1.0f : 0.0f)
                .build());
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
          .setContentText(isPlaying ? "Playing in background" : "Paused · Tap Play to resume")
          .setSmallIcon(R.drawable.ic_stat_smart_browser)
          .setContentIntent(openPi)
          .setOngoing(true)
          .setVisibility(Notification.VISIBILITY_PUBLIC)
          .addAction(new Notification.Action.Builder(
              android.R.drawable.ic_media_previous, "Prev", actionPi(ACTION_PREV, 1)).build())
          .addAction(new Notification.Action.Builder(
              playPauseIcon, playPauseLabel, actionPi(ACTION_PLAY_PAUSE, 2)).build())
          .addAction(new Notification.Action.Builder(
              android.R.drawable.ic_media_next, "Next", actionPi(ACTION_NEXT, 3)).build())
          .addAction(new Notification.Action.Builder(
              android.R.drawable.ic_menu_close_clear_cancel, "Stop", actionPi(ACTION_STOP, 4)).build());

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

        if (intent != null && intent.getStringExtra(EXTRA_TITLE) != null) {
            String t = intent.getStringExtra(EXTRA_TITLE).trim();
            if (!t.isEmpty()) currentTitle = t;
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
            // Safely prevent crash on Android 12+ background start restrictions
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
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
