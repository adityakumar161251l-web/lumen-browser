package com.smartbrowser.app;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Smart Browser v70 — 100% Native Chrome/Opera-style In-App Download Engine
 * Supports multi-file background downloads, HTTP Range Pause/Resume, real-time speed/ETA,
 * public Downloads folder saving (MediaStore API 29+ & legacy API 26-28), and UI/Service callbacks.
 */
public class SmartDownloadManager {

    public static final int STATUS_RUNNING   = 1;
    public static final int STATUS_PAUSED    = 2;
    public static final int STATUS_COMPLETED = 3;
    public static final int STATUS_FAILED    = 4;
    public static final int STATUS_CANCELLED = 5;

    public interface Listener {
        void onDownloadsUpdated();
        void onDownloadStarted(DownloadItem item);
        void onDownloadCompleted(DownloadItem item);
        void onDownloadFailed(DownloadItem item, String reason);
    }

    public static class DownloadItem {
        public String id;
        public String url;
        public String userAgent;
        public String cookies;
        public String referer;
        public String mimeType;
        public String fileName;
        public long downloadedBytes;
        public long totalBytes;
        public long speedBytesPerSec;
        public long etaSeconds = -1;
        public int status;
        public long createdAt;
        public long completedAt;
        public String tempPath;
        public String savedUri;
        public String errorMsg = "";

        public volatile boolean pauseRequested = false;
        public volatile boolean cancelRequested = false;

        public int getProgressPercent() {
            if (status == STATUS_COMPLETED) return 100;
            if (totalBytes <= 0) return 0;
            int p = (int) ((downloadedBytes * 100L) / totalBytes);
            return Math.max(0, Math.min(100, p));
        }

        public JSONObject toJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("id", id);
                o.put("url", url);
                o.put("userAgent", userAgent != null ? userAgent : "");
                o.put("cookies", cookies != null ? cookies : "");
                o.put("referer", referer != null ? referer : "");
                o.put("mimeType", mimeType != null ? mimeType : "*/*");
                o.put("fileName", fileName);
                o.put("downloadedBytes", downloadedBytes);
                o.put("totalBytes", totalBytes);
                o.put("status", status);
                o.put("createdAt", createdAt);
                o.put("completedAt", completedAt);
                o.put("tempPath", tempPath != null ? tempPath : "");
                o.put("savedUri", savedUri != null ? savedUri : "");
                o.put("errorMsg", errorMsg != null ? errorMsg : "");
            } catch (Exception ignored) {}
            return o;
        }

        public static DownloadItem fromJson(JSONObject o) {
            DownloadItem it = new DownloadItem();
            it.id = o.optString("id", UUID.randomUUID().toString());
            it.url = o.optString("url", "");
            it.userAgent = o.optString("userAgent", "");
            it.cookies = o.optString("cookies", "");
            it.referer = o.optString("referer", "");
            it.mimeType = o.optString("mimeType", "*/*");
            it.fileName = o.optString("fileName", "download.bin");
            it.downloadedBytes = o.optLong("downloadedBytes", 0L);
            it.totalBytes = o.optLong("totalBytes", -1L);
            it.status = o.optInt("status", STATUS_PAUSED);
            // If app was killed while running, restore as paused so user can resume cleanly
            if (it.status == STATUS_RUNNING) it.status = STATUS_PAUSED;
            it.createdAt = o.optLong("createdAt", System.currentTimeMillis());
            it.completedAt = o.optLong("completedAt", 0L);
            it.tempPath = o.optString("tempPath", "");
            it.savedUri = o.optString("savedUri", "");
            it.errorMsg = o.optString("errorMsg", "");
            return it;
        }
    }

    private static final String PREFS_NAME = "smart_downloads_v1";
    private static final String KEY_ITEMS  = "items_json";
    private static final String KEY_FAST_DL = "fast_download_multi_conn";

    private static volatile SmartDownloadManager instance;

    private final Context appCtx;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService pool = Executors.newFixedThreadPool(4);
    private final List<DownloadItem> items = Collections.synchronizedList(new ArrayList<>());
    private final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();

    private SmartDownloadManager(Context ctx) {
        this.appCtx = ctx.getApplicationContext();
        loadPersisted();
    }

    public static SmartDownloadManager getInstance(Context ctx) {
        if (instance == null) {
            synchronized (SmartDownloadManager.class) {
                if (instance == null) {
                    instance = new SmartDownloadManager(ctx);
                }
            }
        }
        return instance;
    }

    public void addListener(Listener l) {
        if (l != null && !listeners.contains(l)) listeners.add(l);
    }

    public void removeListener(Listener l) {
        if (l != null) listeners.remove(l);
    }

    public boolean isFastDownloadEnabled() {
        try {
            return appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_FAST_DL, false);
        } catch (Throwable ignored) { return false; }
    }

    public void setFastDownloadEnabled(boolean enabled) {
        try {
            appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_FAST_DL, enabled).apply();
        } catch (Throwable ignored) {}
    }

    public List<DownloadItem> getAllItems() {
        synchronized (items) {
            return new ArrayList<>(items);
        }
    }

    public DownloadItem getById(String id) {
        if (id == null) return null;
        synchronized (items) {
            for (DownloadItem it : items) {
                if (id.equals(it.id)) return it;
            }
        }
        return null;
    }

    public int getActiveCount() {
        int c = 0;
        synchronized (items) {
            for (DownloadItem it : items) {
                if (it.status == STATUS_RUNNING) c++;
            }
        }
        return c;
    }

    public long getTotalActiveSpeedBytesPerSec() {
        long sum = 0;
        synchronized (items) {
            for (DownloadItem it : items) {
                if (it.status == STATUS_RUNNING) sum += Math.max(0L, it.speedBytesPerSec);
            }
        }
        return sum;
    }

    public long getTotalEtaSeconds() {
        long speed = getTotalActiveSpeedBytesPerSec();
        if (speed <= 0) return -1L;
        long rem = 0;
        boolean known = false;
        synchronized (items) {
            for (DownloadItem it : items) {
                if (it.status == STATUS_RUNNING && it.totalBytes > it.downloadedBytes) {
                    rem += (it.totalBytes - it.downloadedBytes);
                    known = true;
                }
            }
        }
        if (!known || rem <= 0) return -1L;
        return Math.max(1L, rem / speed);
    }

    public long getTotalCompletedBytes() {
        long sum = 0;
        synchronized (items) {
            for (DownloadItem it : items) {
                if (it.status == STATUS_COMPLETED) {
                    sum += Math.max(it.totalBytes, it.downloadedBytes);
                }
            }
        }
        return sum;
    }

    public DownloadItem enqueue(String url, String userAgent, String cookies, String mimeType, String rawFileName, long contentLength) {
        return enqueue(url, userAgent, cookies, mimeType, rawFileName, contentLength, "");
    }

    public DownloadItem enqueue(String url, String userAgent, String cookies, String mimeType, String rawFileName, long contentLength, String referer) {
        if (SmartStreamParserHelper.isBlockedYouTubeUrl(url) || SmartStreamParserHelper.isBlockedYouTubeUrl(referer)) {
            mainHandler.post(() -> {
                try {
                    Toast.makeText(appCtx, "YouTube video downloads are not supported", Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {}
            });
            return null;
        }
        String safeName = sanitizeFileName(rawFileName);
        safeName = makeUniqueFileName(safeName);

        DownloadItem item = new DownloadItem();
        item.id = UUID.randomUUID().toString();
        item.url = url;
        item.userAgent = userAgent != null ? userAgent : "";
        item.cookies = cookies != null ? cookies : "";
        item.referer = referer != null ? referer : "";
        item.mimeType = (mimeType != null && !mimeType.isEmpty()) ? mimeType : guessMimeFromName(safeName);
        item.fileName = safeName;
        item.downloadedBytes = 0L;
        item.totalBytes = contentLength > 0 ? contentLength : -1L;
        item.status = STATUS_RUNNING;
        item.createdAt = System.currentTimeMillis();

        File tmpDir = new File(appCtx.getExternalFilesDir(null), "dl_temp");
        if (!tmpDir.exists()) tmpDir.mkdirs();
        item.tempPath = new File(tmpDir, item.id + ".part").getAbsolutePath();

        synchronized (items) {
            items.add(0, item);
        }
        savePersisted();
        startForegroundServiceSafe();
        notifyStarted(item);
        notifyUpdated();
        submitWorker(item);
        return item;
    }

    public DownloadItem beginExternalStreamDownload(String url, String rawFileName, String mimeType) {
        try {
            String safeName = makeUniqueFileName(sanitizeFileName(rawFileName));
            String safeMime = (mimeType != null && !mimeType.isEmpty()) ? mimeType : "video/mp4";
            DownloadItem item = new DownloadItem();
            item.id = UUID.randomUUID().toString();
            item.url = url != null ? url : "";
            item.userAgent = "";
            item.cookies = "";
            item.mimeType = safeMime;
            item.fileName = safeName;
            item.downloadedBytes = 0L;
            item.totalBytes = -1L;
            item.speedBytesPerSec = 0L;
            item.etaSeconds = -1L;
            item.status = STATUS_RUNNING;
            item.createdAt = System.currentTimeMillis();
            item.completedAt = 0L;
            item.tempPath = "";
            item.savedUri = "";
            item.errorMsg = "";
            synchronized (items) {
                items.add(0, item);
            }
            savePersisted();
            startForegroundServiceSafe();
            notifyUpdated();
            SmartDownloadService.notifyProgress(appCtx);
            return item;
        } catch (Throwable e) {
            return null;
        }
    }

    public void updateExternalStreamProgress(DownloadItem item, long downloadedBytes, long estimatedTotalBytes, long speedBytesPerSec, long etaSeconds) {
        if (item == null || item.cancelRequested) return;
        item.downloadedBytes = Math.max(0L, downloadedBytes);
        item.totalBytes = estimatedTotalBytes > 0 ? Math.max(estimatedTotalBytes, downloadedBytes) : -1L;
        item.speedBytesPerSec = Math.max(0L, speedBytesPerSec);
        item.etaSeconds = etaSeconds;
        item.status = STATUS_RUNNING;
        notifyUpdated();
        SmartDownloadService.notifyProgress(appCtx);
    }

    public void finishExternalStreamDownload(DownloadItem item, File srcFile, String mimeType) {
        if (item == null || srcFile == null || !srcFile.exists()) return;
        try {
            String safeMime = (mimeType != null && !mimeType.isEmpty()) ? mimeType : item.mimeType;
            String savedUri = publishToPublicDownloads(srcFile, item.fileName, safeMime);
            long len = srcFile.length();
            try { srcFile.delete(); } catch (Throwable ignored) {}
            item.mimeType = safeMime;
            item.downloadedBytes = len;
            item.totalBytes = len;
            item.speedBytesPerSec = 0L;
            item.etaSeconds = 0L;
            item.status = STATUS_COMPLETED;
            item.completedAt = System.currentTimeMillis();
            item.savedUri = savedUri;
            item.errorMsg = "";
            savePersisted();
            notifyUpdated();
            notifyCompleted(item);
            SmartDownloadService.notifyCompleted(appCtx, item);
        } catch (Throwable e) {
            failExternalStreamDownload(item, "Could not save video file");
        }
    }

    public void failExternalStreamDownload(DownloadItem item, String errorMsg) {
        if (item == null) return;
        if (item.cancelRequested || item.status == STATUS_CANCELLED) {
            item.status = STATUS_CANCELLED;
        } else {
            item.status = STATUS_FAILED;
            item.errorMsg = errorMsg != null ? errorMsg : "Download failed";
        }
        item.speedBytesPerSec = 0L;
        item.etaSeconds = -1L;
        savePersisted();
        notifyUpdated();
        if (item.status == STATUS_FAILED) SmartDownloadService.notifyFailed(appCtx, item);
        SmartDownloadService.notifyProgress(appCtx);
    }

    public DownloadItem registerSavedOfflineFile(File srcFile, String rawFileName, String mimeType) {
        try {
            if (srcFile == null || !srcFile.exists()) return null;
            String safeName = makeUniqueFileName(sanitizeFileName(rawFileName));
            String safeMime = (mimeType != null && !mimeType.isEmpty()) ? mimeType : "multipart/related";
            String savedUri = publishToPublicDownloads(srcFile, safeName, safeMime);
            long len = srcFile.length();
            try { srcFile.delete(); } catch (Throwable ignored) {}

            DownloadItem item = new DownloadItem();
            item.id = UUID.randomUUID().toString();
            item.url = savedUri;
            item.userAgent = "";
            item.cookies = "";
            item.mimeType = safeMime;
            item.fileName = safeName;
            item.downloadedBytes = len;
            item.totalBytes = len;
            item.speedBytesPerSec = 0L;
            item.etaSeconds = 0L;
            item.status = STATUS_COMPLETED;
            item.createdAt = System.currentTimeMillis();
            item.completedAt = item.createdAt;
            item.tempPath = "";
            item.savedUri = savedUri;
            item.errorMsg = "";

            synchronized (items) {
                items.add(0, item);
            }
            savePersisted();
            notifyUpdated();
            notifyCompleted(item);
            SmartDownloadService.notifyCompleted(appCtx, item);
            return item;
        } catch (Throwable e) {
            return null;
        }
    }

    public void pause(String id) {
        DownloadItem it = getById(id);
        if (it == null) return;
        if (it.status == STATUS_RUNNING) {
            it.pauseRequested = true;
            it.speedBytesPerSec = 0;
            it.etaSeconds = -1;
            it.status = STATUS_PAUSED;
            savePersisted();
            notifyUpdated();
            SmartDownloadService.notifyPaused(appCtx, it);
            SmartDownloadService.notifyProgress(appCtx);
        }
    }

    public void resume(String id) {
        DownloadItem it = getById(id);
        if (it == null) return;
        if (it.status == STATUS_PAUSED || it.status == STATUS_FAILED || it.status == STATUS_CANCELLED) {
            it.pauseRequested = false;
            it.cancelRequested = false;
            it.errorMsg = "";
            it.status = STATUS_RUNNING;
            SmartDownloadService.cancelItemNotification(appCtx, id);
            savePersisted();
            startForegroundServiceSafe();
            notifyUpdated();
            submitWorker(it);
        }
    }

    public void cancel(String id) {
        DownloadItem it = getById(id);
        if (it == null) return;
        it.cancelRequested = true;
        it.pauseRequested = false;
        it.speedBytesPerSec = 0;
        it.etaSeconds = -1;
        it.status = STATUS_CANCELLED;
        deleteTempFile(it);
        SmartDownloadService.cancelItemNotification(appCtx, id);
        savePersisted();
        notifyUpdated();
        SmartDownloadService.notifyProgress(appCtx);
    }

    public void delete(String id) {
        DownloadItem target = null;
        synchronized (items) {
            for (int i = 0; i < items.size(); i++) {
                if (id.equals(items.get(i).id)) {
                    target = items.remove(i);
                    break;
                }
            }
        }
        if (target != null) {
            target.cancelRequested = true;
            deleteTempFile(target);
            if (target.savedUri != null && !target.savedUri.isEmpty()) {
                try {
                    if (target.savedUri.startsWith("content://")) {
                        appCtx.getContentResolver().delete(Uri.parse(target.savedUri), null, null);
                    } else {
                        File f = new File(target.savedUri);
                        if (f.exists()) f.delete();
                    }
                } catch (Throwable ignored) {}
            }
            savePersisted();
            notifyUpdated();
            SmartDownloadService.notifyProgress(appCtx);
        }
    }

    public void clearCompleted() {
        synchronized (items) {
            for (int i = items.size() - 1; i >= 0; i--) {
                int st = items.get(i).status;
                if (st == STATUS_COMPLETED || st == STATUS_CANCELLED || st == STATUS_FAILED) {
                    deleteTempFile(items.get(i));
                    items.remove(i);
                }
            }
        }
        savePersisted();
        notifyUpdated();
    }

    public void clearAll() {
        synchronized (items) {
            for (DownloadItem it : items) {
                it.cancelRequested = true;
                deleteTempFile(it);
            }
            items.clear();
        }
        savePersisted();
        notifyUpdated();
        SmartDownloadService.notifyProgress(appCtx);
    }

    private void deleteTempFile(DownloadItem it) {
        if (it != null && it.tempPath != null && !it.tempPath.isEmpty()) {
            try {
                File f = new File(it.tempPath);
                if (f.exists()) f.delete();
                File meta = new File(it.tempPath + ".meta");
                if (meta.exists()) meta.delete();
            } catch (Throwable ignored) {}
        }
    }

    private void startForegroundServiceSafe() {
        try {
            Intent svc = new Intent(appCtx, SmartDownloadService.class);
            svc.setAction(SmartDownloadService.ACTION_START);
            if (Build.VERSION.SDK_INT >= 26) {
                appCtx.startForegroundService(svc);
            } else {
                appCtx.startService(svc);
            }
        } catch (Throwable ignored) {}
    }

    private void submitWorker(final DownloadItem item) {
        pool.execute(() -> runDownload(item));
    }

    private boolean isSingleStreamPreferredHost(String url) {
        if (url == null) return false;
        String low = url.toLowerCase(Locale.US);
        return low.contains("cdninstagram.com") || low.contains("fbcdn.net")
            || low.contains("tiktokcdn") || low.contains("byteoversea")
            || low.contains("twimg.com") || low.contains("xhcdn")
            || low.contains("xhamster") || low.contains("xvideos")
            || low.contains("pornhub") || low.contains("phncdn");
    }

    private String resolveCookiesForHop(String hopUrl, String fallbackCookies) {
        try {
            String ck = android.webkit.CookieManager.getInstance().getCookie(hopUrl);
            if (ck != null && !ck.isEmpty()) return ck;
        } catch (Throwable ignored) {}
        return fallbackCookies != null ? fallbackCookies : "";
    }

    private String extractOriginForUrl(String rawUrl) {
        try {
            URL u = new URL(rawUrl);
            int p = u.getPort();
            return u.getProtocol() + "://" + u.getHost() + (p > 0 ? ":" + p : "") + "/";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private HttpURLConnection openDownloadConn(String targetUrl, DownloadItem item, long rangeStart, String refererToSend, boolean followRedirects) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(targetUrl).openConnection();
        c.setInstanceFollowRedirects(followRedirects);
        c.setConnectTimeout(20000);
        c.setReadTimeout(25000);
        c.setRequestProperty("Accept", "*/*");
        String ua = (item.userAgent != null && !item.userAgent.isEmpty())
            ? item.userAgent
            : "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36";
        c.setRequestProperty("User-Agent", ua);
        String ck = resolveCookiesForHop(targetUrl, item.cookies);
        if (!ck.isEmpty()) c.setRequestProperty("Cookie", ck);
        if (refererToSend != null && refererToSend.startsWith("http")) {
            c.setRequestProperty("Referer", refererToSend);
        }
        if (rangeStart > 0) {
            c.setRequestProperty("Range", "bytes=" + rangeStart + "-");
        }
        c.connect();
        return c;
    }

    private String formatHttpFailure(int code) {
        if (code == 403) return "HTTP 403 (link expired or blocked)";
        if (code == 404) return "HTTP 404 (file not found)";
        if (code == 410) return "HTTP 410 (link expired)";
        if (code == 416) return "HTTP 416 (range rejected)";
        return "HTTP " + code;
    }

    private void runDownload(DownloadItem item) {
        HttpURLConnection conn = null;
        InputStream in = null;
        FileOutputStream fos = null;
        try {
            File partFile = new File(item.tempPath);
            File parent = partFile.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();

            File metaFile = new File(item.tempPath + ".meta");
            boolean hasMultiResumeMeta = metaFile.exists() && partFile.exists() && item.totalBytes > 0 && partFile.length() == item.totalBytes;
            long existingLen = (!hasMultiResumeMeta && partFile.exists()) ? partFile.length() : 0L;
            String currentUrl = item.url;
            String activeRef = (item.referer != null && item.referer.startsWith("http")) ? item.referer : "";

            // Follow redirects manually (up to 6 hops) so headers/Range stay intact
            int code = -1;
            boolean retried416 = false;
            boolean retried403 = false;
            for (int hop = 0; hop < 8; hop++) {
                if (item.pauseRequested || item.cancelRequested) break;
                conn = openDownloadConn(currentUrl, item, existingLen, activeRef, false);
                code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_PERM
                        || code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_SEE_OTHER
                        || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    URL baseU = new URL(currentUrl);
                    conn.disconnect();
                    conn = null;
                    if (loc == null || loc.isEmpty()) break;
                    currentUrl = new URL(baseU, loc).toString();
                    continue;
                }
                if (code == 416 && existingLen > 0 && !retried416) {
                    retried416 = true;
                    conn.disconnect();
                    conn = null;
                    existingLen = 0L;
                    try { if (partFile.exists()) partFile.delete(); } catch (Throwable ignored) {}
                    continue;
                }
                if ((code == 403 || code == 401) && !retried403) {
                    retried403 = true;
                    conn.disconnect();
                    conn = null;
                    activeRef = activeRef.isEmpty() ? extractOriginForUrl(currentUrl) : "";
                    continue;
                }
                break;
            }

            if (item.cancelRequested) {
                item.status = STATUS_CANCELLED;
                item.speedBytesPerSec = 0;
                deleteTempFile(item);
                savePersisted();
                notifyUpdated();
                SmartDownloadService.notifyProgress(appCtx);
                return;
            }
            if (item.pauseRequested) {
                item.status = STATUS_PAUSED;
                item.speedBytesPerSec = 0;
                savePersisted();
                notifyUpdated();
                SmartDownloadService.notifyProgress(appCtx);
                return;
            }

            if (conn == null || (code != 200 && code != 206)) {
                throw new Exception(formatHttpFailure(code));
            }

            boolean append = (code == 206 && existingLen > 0);
            long contentLen = conn.getContentLengthLong();
            if (append) {
                if (contentLen > 0) item.totalBytes = existingLen + contentLen;
                item.downloadedBytes = existingLen;
            } else {
                existingLen = 0L;
                item.downloadedBytes = 0L;
                if (contentLen > 0) item.totalBytes = contentLen;
            }

            String ct = conn.getContentType();
            if (ct != null && !ct.isEmpty()) {
                int semi = ct.indexOf(';');
                String cleanCt = (semi > 0 ? ct.substring(0, semi).trim() : ct.trim()).toLowerCase(Locale.US);
                boolean isGeneric = item.mimeType == null || item.mimeType.isEmpty() || "*/*".equals(item.mimeType) || "application/octet-stream".equals(item.mimeType);
                boolean isRealMediaCt = cleanCt.startsWith("video/") || cleanCt.startsWith("audio/") || cleanCt.startsWith("image/") || cleanCt.equals("application/pdf");
                if (isGeneric || (isRealMediaCt && !cleanCt.equalsIgnoreCase(item.mimeType))) {
                    item.mimeType = cleanCt;
                }
            }
            if (item.mimeType == null || item.mimeType.isEmpty() || "*/*".equals(item.mimeType) || "application/octet-stream".equals(item.mimeType)) {
                String guessed = guessMimeFromName(item.fileName);
                if (!"*/*".equals(guessed)) item.mimeType = guessed;
            }

            String acceptRanges = conn.getHeaderField("Accept-Ranges");
            long multiTotalLen = hasMultiResumeMeta ? item.totalBytes : contentLen;
            boolean allowMultiHost = !isSingleStreamPreferredHost(currentUrl);
            boolean canMulti = allowMultiHost && ((hasMultiResumeMeta && code == 200)
                    || (isFastDownloadEnabled()
                    && !append
                    && code == 200
                    && contentLen >= (2L * 1024L * 1024L)
                    && acceptRanges != null
                    && acceptRanges.toLowerCase(Locale.US).contains("bytes")));

            if (canMulti) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
                conn = null;
                boolean multiOk = runMultiConnectionDownload(item, currentUrl, partFile, multiTotalLen);
                if (item.cancelRequested || item.pauseRequested) {
                    if (item.cancelRequested) {
                        item.status = STATUS_CANCELLED;
                        deleteTempFile(item);
                    } else {
                        item.status = STATUS_PAUSED;
                        // Keep partFile + .meta so Resume continues from exact chunk offsets!
                    }
                    item.speedBytesPerSec = 0;
                    item.etaSeconds = -1;
                    savePersisted();
                    notifyUpdated();
                    SmartDownloadService.notifyProgress(appCtx);
                    return;
                }
                if (multiOk && partFile.exists() && partFile.length() > 0L) {
                    String finalUri = publishToPublicDownloads(partFile, item.fileName, item.mimeType);
                    if (item.totalBytes <= 0) item.totalBytes = item.downloadedBytes;
                    item.savedUri = finalUri;
                    item.speedBytesPerSec = 0;
                    item.etaSeconds = 0;
                    item.completedAt = System.currentTimeMillis();
                    item.status = STATUS_COMPLETED;
                    deleteTempFile(item);
                    savePersisted();
                    notifyUpdated();
                    notifyCompleted(item);
                    SmartDownloadService.notifyCompleted(appCtx, item);
                    return;
                }
                // Seamless fallback to single-stream download if server rejected parallel Range requests
                deleteTempFile(item);
                append = false;
                existingLen = 0L;
                item.downloadedBytes = 0L;
                conn = openDownloadConn(currentUrl, item, 0L, activeRef, true);
                int fCode = conn.getResponseCode();
                if (fCode == 403 || fCode == 401) {
                    conn.disconnect();
                    String altRef = activeRef.isEmpty() ? extractOriginForUrl(currentUrl) : "";
                    conn = openDownloadConn(currentUrl, item, 0L, altRef, true);
                    fCode = conn.getResponseCode();
                }
                if (fCode != 200 && fCode != 206) throw new Exception(formatHttpFailure(fCode));
                long fLen = conn.getContentLengthLong();
                if (fLen > 0) item.totalBytes = fLen;
            }

            int bufSize = isFastDownloadEnabled() ? 65536 : 16384;
            in = new BufferedInputStream(conn.getInputStream(), bufSize);
            fos = new FileOutputStream(partFile, append);

            byte[] buf = new byte[bufSize];
            long lastTickTime = System.currentTimeMillis();
            long bytesSinceTick = 0L;
            double emaSpeed = 0.0;

            int n;
            while ((n = in.read(buf)) != -1) {
                if (item.cancelRequested || item.pauseRequested) break;
                fos.write(buf, 0, n);
                item.downloadedBytes += n;
                bytesSinceTick += n;

                long now = System.currentTimeMillis();
                long dt = now - lastTickTime;
                if (dt >= 400L) {
                    double instSpeed = (bytesSinceTick * 1000.0) / Math.max(1L, dt);
                    if (bytesSinceTick == 0L) {
                        emaSpeed = emaSpeed * 0.45;
                        if (emaSpeed < 2048.0) emaSpeed = 0.0;
                    } else {
                        emaSpeed = (emaSpeed <= 0.0) ? instSpeed : (emaSpeed * 0.55 + instSpeed * 0.45);
                    }
                    item.speedBytesPerSec = (long) emaSpeed;
                    if (item.totalBytes > item.downloadedBytes && item.speedBytesPerSec > 0) {
                        item.etaSeconds = Math.max(1L, (item.totalBytes - item.downloadedBytes) / item.speedBytesPerSec);
                    } else {
                        item.etaSeconds = -1L;
                    }
                    lastTickTime = now;
                    bytesSinceTick = 0L;
                    notifyUpdated();
                    SmartDownloadService.notifyProgress(appCtx);
                }
            }
            fos.flush();
            fos.close();
            fos = null;
            in.close();
            in = null;
            conn.disconnect();
            conn = null;

            if (item.cancelRequested) {
                item.status = STATUS_CANCELLED;
                item.speedBytesPerSec = 0;
                item.etaSeconds = -1;
                deleteTempFile(item);
                savePersisted();
                notifyUpdated();
                SmartDownloadService.notifyProgress(appCtx);
                return;
            }
            if (item.pauseRequested) {
                item.status = STATUS_PAUSED;
                item.speedBytesPerSec = 0;
                item.etaSeconds = -1;
                savePersisted();
                notifyUpdated();
                SmartDownloadService.notifyProgress(appCtx);
                return;
            }
            if (!partFile.exists() || partFile.length() <= 0L) {
                throw new Exception("Empty response (0 B)");
            }

            // Copy finished temp file into public Downloads folder
            String finalUri = publishToPublicDownloads(partFile, item.fileName, item.mimeType);
            if (item.totalBytes <= 0) item.totalBytes = item.downloadedBytes;
            item.savedUri = finalUri;
            item.speedBytesPerSec = 0;
            item.etaSeconds = 0;
            item.completedAt = System.currentTimeMillis();
            item.status = STATUS_COMPLETED;
            deleteTempFile(item);
            savePersisted();
            notifyUpdated();
            notifyCompleted(item);
            SmartDownloadService.notifyCompleted(appCtx, item);
        } catch (Throwable e) {
            if (item.cancelRequested) {
                item.status = STATUS_CANCELLED;
                deleteTempFile(item);
            } else if (item.pauseRequested) {
                item.status = STATUS_PAUSED;
            } else {
                item.status = STATUS_FAILED;
                item.errorMsg = e.getMessage() != null ? e.getMessage() : "Download error";
                notifyFailed(item, item.errorMsg);
                SmartDownloadService.notifyFailed(appCtx, item);
            }
            item.speedBytesPerSec = 0;
            item.etaSeconds = -1;
            savePersisted();
            notifyUpdated();
            SmartDownloadService.notifyProgress(appCtx);
        } finally {
            try { if (fos != null) fos.close(); } catch (Throwable ignored) {}
            try { if (in != null) in.close(); } catch (Throwable ignored) {}
            try { if (conn != null) conn.disconnect(); } catch (Throwable ignored) {}
        }
    }

    private void writeChunkMeta(File metaFile, long totalLen, long[] chunkPos, long[] chunkEnd) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(totalLen).append("\n");
            for (int i = 0; i < chunkPos.length; i++) {
                sb.append(chunkPos[i]).append(",").append(chunkEnd[i]).append("\n");
            }
            try (FileOutputStream out = new FileOutputStream(metaFile, false)) {
                out.write(sb.toString().getBytes("UTF-8"));
            }
        } catch (Throwable ignored) {}
    }

    private boolean runMultiConnectionDownload(final DownloadItem item, final String resolvedUrl, final File partFile, final long totalLen) {
        final int threads = 4;
        final File metaFile = new File(partFile.getPath() + ".meta");
        final long[] chunkPos = new long[threads];
        final long[] chunkEnd = new long[threads];
        long resumedBytes = 0L;
        boolean loadedMeta = false;

        if (metaFile.exists() && partFile.exists() && partFile.length() == totalLen) {
            try {
                java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(metaFile));
                String first = br.readLine();
                long savedTotal = first != null ? Long.parseLong(first.trim()) : -1L;
                if (savedTotal == totalLen) {
                    long chunkSize = totalLen / threads;
                    boolean ok = true;
                    for (int i = 0; i < threads; i++) {
                        String ln = br.readLine();
                        if (ln == null || !ln.contains(",")) { ok = false; break; }
                        String[] p = ln.trim().split(",");
                        long pos = Long.parseLong(p[0]);
                        long end = Long.parseLong(p[1]);
                        long origStart = i * chunkSize;
                        if (pos < origStart || pos > end + 1L) { ok = false; break; }
                        chunkPos[i] = pos;
                        chunkEnd[i] = end;
                        resumedBytes += (pos - origStart);
                    }
                    loadedMeta = ok;
                }
                br.close();
            } catch (Throwable ignored) { loadedMeta = false; }
        }

        if (!loadedMeta) {
            resumedBytes = 0L;
            long chunkSize = totalLen / threads;
            for (int i = 0; i < threads; i++) {
                chunkPos[i] = i * chunkSize;
                chunkEnd[i] = (i == threads - 1) ? (totalLen - 1L) : ((i + 1) * chunkSize - 1L);
            }
        }

        final java.util.concurrent.atomic.AtomicLong totalRead = new java.util.concurrent.atomic.AtomicLong(resumedBytes);
        final java.util.concurrent.atomic.AtomicLong tickRead = new java.util.concurrent.atomic.AtomicLong(0L);
        final java.util.concurrent.atomic.AtomicBoolean failed = new java.util.concurrent.atomic.AtomicBoolean(false);
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(threads);
        ExecutorService chunkPool = Executors.newFixedThreadPool(threads);
        try {
            if (!loadedMeta) {
                try (java.io.RandomAccessFile rafInit = new java.io.RandomAccessFile(partFile, "rw")) {
                    rafInit.setLength(totalLen);
                }
                writeChunkMeta(metaFile, totalLen, chunkPos, chunkEnd);
            }
            for (int i = 0; i < threads; i++) {
                final int idx = i;
                final long start = chunkPos[idx];
                final long end = chunkEnd[idx];
                chunkPool.execute(() -> {
                    HttpURLConnection c = null;
                    InputStream cis = null;
                    java.io.RandomAccessFile raf = null;
                    try {
                        if (start > end) return; // Chunk already completed before pause
                        URL u = new URL(resolvedUrl);
                        c = (HttpURLConnection) u.openConnection();
                        c.setInstanceFollowRedirects(true);
                        c.setConnectTimeout(20000);
                        c.setReadTimeout(25000);
                        if (item.userAgent != null && !item.userAgent.isEmpty()) c.setRequestProperty("User-Agent", item.userAgent);
                        if (item.cookies != null && !item.cookies.isEmpty()) c.setRequestProperty("Cookie", item.cookies);
                        if (item.referer != null && !item.referer.isEmpty() && item.referer.startsWith("http")) c.setRequestProperty("Referer", item.referer);
                        c.setRequestProperty("Range", "bytes=" + start + "-" + end);
                        c.connect();
                        if (c.getResponseCode() != 206) {
                            failed.set(true);
                            return;
                        }
                        cis = new BufferedInputStream(c.getInputStream(), 32768);
                        raf = new java.io.RandomAccessFile(partFile, "rw");
                        raf.seek(start);
                        byte[] b = new byte[32768];
                        int r;
                        long cur = start;
                        while ((r = cis.read(b)) != -1) {
                            if (failed.get() || item.cancelRequested || item.pauseRequested) break;
                            long remaining = (end - cur) + 1L;
                            int toWrite = (int) Math.min(r, remaining);
                            if (toWrite <= 0) break;
                            raf.write(b, 0, toWrite);
                            cur += toWrite;
                            chunkPos[idx] = cur;
                            totalRead.addAndGet(toWrite);
                            tickRead.addAndGet(toWrite);
                            if (cur > end) break;
                        }
                    } catch (Throwable t) {
                        failed.set(true);
                    } finally {
                        try { if (raf != null) raf.close(); } catch (Throwable ignored) {}
                        try { if (cis != null) cis.close(); } catch (Throwable ignored) {}
                        try { if (c != null) c.disconnect(); } catch (Throwable ignored) {}
                        latch.countDown();
                    }
                });
            }

            long lastTick = System.currentTimeMillis();
            int tickCount = 0;
            double emaSpeed = 0.0;
            while (latch.getCount() > 0) {
                try { Thread.sleep(400L); } catch (InterruptedException ignored) {}
                long now = System.currentTimeMillis();
                long dt = Math.max(1L, now - lastTick);
                long delta = tickRead.getAndSet(0L);
                double inst = (delta * 1000.0) / dt;
                if (delta == 0L) {
                    emaSpeed = emaSpeed * 0.45;
                    if (emaSpeed < 2048.0) emaSpeed = 0.0;
                } else {
                    emaSpeed = (emaSpeed <= 0.0) ? inst : (emaSpeed * 0.55 + inst * 0.45);
                }
                item.downloadedBytes = Math.min(totalLen, totalRead.get());
                item.speedBytesPerSec = (long) emaSpeed;
                if (item.totalBytes > item.downloadedBytes && item.speedBytesPerSec > 0) {
                    item.etaSeconds = Math.max(1L, (item.totalBytes - item.downloadedBytes) / item.speedBytesPerSec);
                } else {
                    item.etaSeconds = -1L;
                }
                lastTick = now;
                if (++tickCount % 5 == 0) {
                    writeChunkMeta(metaFile, totalLen, chunkPos, chunkEnd);
                }
                notifyUpdated();
                SmartDownloadService.notifyProgress(appCtx);
                if (failed.get() || item.cancelRequested || item.pauseRequested) break;
            }
            try { latch.await(15, java.util.concurrent.TimeUnit.SECONDS); } catch (Throwable ignored) {}
            writeChunkMeta(metaFile, totalLen, chunkPos, chunkEnd);
            item.downloadedBytes = Math.min(totalLen, totalRead.get());
            return !failed.get() && !item.cancelRequested && !item.pauseRequested && totalRead.get() >= totalLen;
        } catch (Throwable t) {
            return false;
        } finally {
            chunkPool.shutdownNow();
        }
    }

    private String publishToPublicDownloads(File srcFile, String fileName, String mimeType) throws Exception {
        String safeMime = (mimeType != null && !mimeType.isEmpty() && !"*/*".equals(mimeType))
                ? mimeType : "application/octet-stream";
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = appCtx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Downloads.MIME_TYPE, safeMime);
            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            cv.put(MediaStore.Downloads.IS_PENDING, 1);
            Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("Cannot create file in Downloads");
            try (InputStream is = new FileInputStream(srcFile);
                 OutputStream os = cr.openOutputStream(uri)) {
                if (os == null) throw new Exception("Cannot open output stream");
                byte[] buf = new byte[32768];
                int n;
                while ((n = is.read(buf)) != -1) os.write(buf, 0, n);
                os.flush();
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Downloads.IS_PENDING, 0);
            cr.update(uri, done, null, null);
            return uri.toString();
        } else {
            File dlDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (dlDir != null && !dlDir.exists()) dlDir.mkdirs();
            File dst = new File(dlDir, fileName);
            try (InputStream is = new FileInputStream(srcFile);
                 OutputStream os = new FileOutputStream(dst)) {
                byte[] buf = new byte[32768];
                int n;
                while ((n = is.read(buf)) != -1) os.write(buf, 0, n);
                os.flush();
            }
            return dst.getAbsolutePath();
        }
    }

    public void openFile(Context ctx, DownloadItem item) {
        if (item == null || item.savedUri == null || item.savedUri.isEmpty()) {
            Toast.makeText(ctx, "File not ready yet", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Uri uri = item.savedUri.startsWith("content://")
                    ? Uri.parse(item.savedUri)
                    : Uri.fromFile(new File(item.savedUri));
            String mime = (item.mimeType != null && !item.mimeType.isEmpty()) ? item.mimeType : "*/*";
            String extMime = guessMimeFromName(item.fileName);
            if (!"*/*".equals(extMime) && ("*/*".equals(mime) || "application/octet-stream".equals(mime) || (extMime.startsWith("video/") && !mime.startsWith("video/")) || (extMime.startsWith("audio/") && !mime.startsWith("audio/")))) {
                mime = extMime;
            }
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mime);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Throwable e) {
            try {
                Intent fallback = new Intent(android.app.DownloadManager.ACTION_VIEW_DOWNLOADS);
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(fallback);
            } catch (Throwable ignored) {
                Toast.makeText(ctx, "No app found to open " + item.fileName, Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void shareFile(Context ctx, DownloadItem item) {
        if (item == null || item.savedUri == null || item.savedUri.isEmpty()) return;
        try {
            Uri uri = item.savedUri.startsWith("content://")
                    ? Uri.parse(item.savedUri)
                    : Uri.fromFile(new File(item.savedUri));
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType((item.mimeType != null && !item.mimeType.isEmpty()) ? item.mimeType : "*/*");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            Intent chooser = Intent.createChooser(send, "Share " + item.fileName);
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(chooser);
        } catch (Throwable e) {
            Toast.makeText(ctx, "Unable to share file", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadPersisted() {
        try {
            SharedPreferences sp = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String raw = sp.getString(KEY_ITEMS, "[]");
            JSONArray arr = new JSONArray(raw);
            synchronized (items) {
                items.clear();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o != null) items.add(DownloadItem.fromJson(o));
                }
            }
        } catch (Throwable ignored) {}
    }

    private void savePersisted() {
        try {
            JSONArray arr = new JSONArray();
            synchronized (items) {
                int lim = Math.min(items.size(), 200);
                for (int i = 0; i < lim; i++) arr.put(items.get(i).toJson());
            }
            SharedPreferences sp = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            sp.edit().putString(KEY_ITEMS, arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    private void notifyUpdated() {
        mainHandler.post(() -> {
            for (Listener l : listeners) {
                try { l.onDownloadsUpdated(); } catch (Throwable ignored) {}
            }
        });
    }

    private void notifyStarted(DownloadItem it) {
        mainHandler.post(() -> {
            for (Listener l : listeners) {
                try { l.onDownloadStarted(it); } catch (Throwable ignored) {}
            }
        });
    }

    private void notifyCompleted(DownloadItem it) {
        mainHandler.post(() -> {
            for (Listener l : listeners) {
                try { l.onDownloadCompleted(it); } catch (Throwable ignored) {}
            }
        });
    }

    private void notifyFailed(DownloadItem it, String err) {
        mainHandler.post(() -> {
            for (Listener l : listeners) {
                try { l.onDownloadFailed(it, err); } catch (Throwable ignored) {}
            }
        });
    }

    private String sanitizeFileName(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "download_" + (System.currentTimeMillis() % 100000) + ".bin";
        String s = raw.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
        if (s.length() > 110) {
            int dot = s.lastIndexOf('.');
            String ext = (dot > 0 && dot > s.length() - 12) ? s.substring(dot) : "";
            s = s.substring(0, 100) + ext;
        }
        return s;
    }

    private String makeUniqueFileName(String name) {
        synchronized (items) {
            boolean exists = false;
            for (DownloadItem it : items) {
                if (name.equalsIgnoreCase(it.fileName)) { exists = true; break; }
            }
            if (!exists) return name;
            int dot = name.lastIndexOf('.');
            String base = dot > 0 ? name.substring(0, dot) : name;
            String ext = dot > 0 ? name.substring(dot) : "";
            for (int i = 1; i < 999; i++) {
                String cand = base + " (" + i + ")" + ext;
                boolean clash = false;
                for (DownloadItem it : items) {
                    if (cand.equalsIgnoreCase(it.fileName)) { clash = true; break; }
                }
                if (!clash) return cand;
            }
        }
        return name;
    }

    public static String guessMimeFromName(String name) {
        if (name == null) return "*/*";
        int dot = name.lastIndexOf('.');
        if (dot > 0 && dot < name.length() - 1) {
            String ext = name.substring(dot + 1).toLowerCase(Locale.US);
            String m = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
            if (m != null && !m.isEmpty()) return m;
        }
        return "*/*";
    }

    public static String getCategory(DownloadItem it) {
        if (it == null) return "other";
        String m = it.mimeType != null ? it.mimeType.toLowerCase(Locale.US) : "";
        String n = it.fileName != null ? it.fileName.toLowerCase(Locale.US) : "";
        if (m.startsWith("video/") || n.endsWith(".mp4") || n.endsWith(".mkv") || n.endsWith(".webm") || n.endsWith(".mov")) return "video";
        if (m.startsWith("audio/") || n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".wav") || n.endsWith(".ogg") || n.endsWith(".flac")) return "audio";
        if (m.startsWith("image/") || n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp") || n.endsWith(".gif")) return "image";
        if (n.endsWith(".apk") || n.endsWith(".xapk") || n.endsWith(".apks") || n.endsWith(".aab") || m.contains("android.package-archive") || m.contains("vnd.android.package")) return "apk";
        if (m.contains("pdf") || m.contains("document") || m.contains("text") || m.contains("multipart/related") || n.endsWith(".mht") || n.endsWith(".mhtml") || n.endsWith(".pdf") || n.endsWith(".doc") || n.endsWith(".docx") || n.endsWith(".xls") || n.endsWith(".xlsx") || n.endsWith(".ppt") || n.endsWith(".zip") || n.endsWith(".rar")) return "doc";
        return "other";
    }

    public static String formatSize(long bytes) {
        if (bytes < 0) return "--";
        if (bytes < 1024L) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb);
        double gb = mb / 1024.0;
        return String.format(Locale.US, "%.2f GB", gb);
    }

    public static String formatSpeed(long bps) {
        if (bps <= 0) return "0 KB/s";
        double kb = bps / 1024.0;
        if (kb < 1024.0) return String.format(Locale.US, "%.0f KB/s", kb);
        double mb = kb / 1024.0;
        return String.format(Locale.US, "%.1f MB/s", mb);
    }

    public static String formatEta(long sec) {
        if (sec < 0) return "--";
        if (sec < 60) return sec + "s";
        long mins = sec / 60;
        long s = sec % 60;
        if (mins < 60) return mins + "m " + s + "s";
        long hrs = mins / 60;
        long m = mins % 60;
        return hrs + "h " + m + "m";
    }

    public static String formatRelativeTime(long ts) {
        if (ts <= 0) return "Just now";
        long diff = Math.max(0L, (System.currentTimeMillis() - ts) / 1000L);
        if (diff < 60) return "Just now";
        if (diff < 3600) return (diff / 60) + "m";
        if (diff < 86400) return (diff / 3600) + "h";
        return (diff / 86400) + "d";
    }
}
