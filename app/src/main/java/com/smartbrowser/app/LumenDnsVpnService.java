package com.smartbrowser.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.net.VpnService;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.system.OsConstants;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Real App-Only Encrypted DNS (DNS-over-HTTPS, RFC 8484) — V35 Crash-Free Edition.
 * - Android 14–17 safe: passes ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE on API >= 34.
 * - Implements onRevoke() to stop cleanly if another VPN takes over.
 * - Closes TUN FileInputStream/FileOutputStream cleanly in try-with-resources.
 * - Uses bounded ThreadPoolExecutor with DiscardOldestPolicy so DNS bursts cannot exhaust RAM.
 */
public class LumenDnsVpnService extends VpnService {

    public static final String ACTION_START  = "com.smartbrowser.app.DNS_VPN_START";
    public static final String ACTION_STOP   = "com.smartbrowser.app.DNS_VPN_STOP";
    public static final String EXTRA_DOH_URL = "doh_url";
    public static final String EXTRA_NAME    = "dns_name";

    private static final String CHANNEL_ID = "lumen_app_dns";
    private static final int NOTIF_ID = 4202;

    private static volatile boolean running = false;
    private static volatile String activeDohUrl = "";
    private static volatile String activeDohHost = "";
    private static volatile String activeName = "Off";
    private static final AtomicInteger resolvedCount = new AtomicInteger(0);

    private ParcelFileDescriptor tunInterface;
    private Thread readerThread;
    private ExecutorService pool;

    public static boolean isRunning() { return running; }
    public static int getResolvedCount() { return resolvedCount.get(); }
    public static String getActiveName() { return activeName; }

    private static String normalizeDohUrl(String url) {
        if (url == null) return "";
        String u = url.trim();
        String low = u.toLowerCase(Locale.ROOT);
        if (low.contains("opendns.com") && !low.contains("doh.opendns.com")) {
            return "https://doh.opendns.com/dns-query";
        }
        if (low.contains("cloudflare-dns.com") || low.equals("https://1.1.1.1") || low.equals("https://1.1.1.1/")) {
            return "https://1.1.1.1/dns-query";
        }
        if (low.equals("https://dns.google") || low.equals("https://dns.google/")) {
            return "https://8.8.8.8/dns-query";
        }
        return u;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopVpn();
            return START_NOT_STICKY;
        }
        String rawUrl = intent != null ? intent.getStringExtra(EXTRA_DOH_URL) : null;
        String name = intent != null ? intent.getStringExtra(EXTRA_NAME) : "Secure DNS";
        String url = normalizeDohUrl(rawUrl);
        if (url.isEmpty() || !url.startsWith("https://")) {
            stopVpn();
            return START_NOT_STICKY;
        }
        activeDohUrl = url;
        try {
            activeDohHost = new URL(url).getHost().toLowerCase(Locale.ROOT);
        } catch (Exception e) {
            activeDohHost = "";
        }
        activeName = (name != null && !name.isEmpty()) ? name : "Secure DNS";

        if (!running) {
            startVpn();
        } else {
            updateNotification();
            MainActivity.notifyDnsStatusChanged(true, activeName, resolvedCount.get());
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onRevoke() {
        stopVpn();
        super.onRevoke();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Smart Browser Secure DNS", NotificationManager.IMPORTANCE_MIN
                );
                ch.setShowBadge(false);
                nm.createNotificationChannel(ch);
            }
        }
    }

    private Notification buildNotif() {
        createChannel();
        Intent open = new Intent(this, MainActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(
            this, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        Notification.Builder nb = (Build.VERSION.SDK_INT >= 26)
            ? new Notification.Builder(this, CHANNEL_ID)
            : new Notification.Builder(this);
        return nb.setContentTitle("Smart Browser Secure DNS: " + activeName)
            .setContentText("App-only DoH active (other apps unaffected)")
            .setSmallIcon(R.drawable.ic_stat_smart_browser)
            .setContentIntent(pi)
            .setOngoing(true)
            .build();
    }

    private void updateNotification() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null) nm.notify(NOTIF_ID, buildNotif());
        } catch (Throwable ignored) {}
    }

    private void startVpn() {
        try {
            Builder b = new Builder();
            b.setSession("Smart Browser Secure DNS");
            b.setMtu(1500);
            b.allowFamily(OsConstants.AF_INET);
            b.addAddress("10.120.0.1", 32);
            b.addDnsServer("10.120.0.2");
            b.addRoute("10.120.0.2", 32);
            try {
                b.addAllowedApplication(getPackageName());
            } catch (Exception e) {
                android.util.Log.e("LumenDnsVpn", "App-only VPN allowlist failed; aborting fail-closed", e);
                stopSelf();
                return;
            }

            tunInterface = b.establish();
            if (tunInterface == null) {
                stopSelf();
                return;
            }
            running = true;
            Notification notif = buildNotif();
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else {
                startForeground(NOTIF_ID, notif);
            }
            pool = new ThreadPoolExecutor(
                2, 6, 30L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(48),
                new ThreadPoolExecutor.DiscardOldestPolicy()
            );
            readerThread = new Thread(this::runTunnelLoop, "LumenDnsTun");
            readerThread.start();
            MainActivity.notifyDnsStatusChanged(true, activeName, resolvedCount.get());
        } catch (Throwable e) {
            stopVpn();
        }
    }

    private void runTunnelLoop() {
        final ParcelFileDescriptor pfd = tunInterface;
        if (pfd == null) return;
        try (FileInputStream in = new FileInputStream(pfd.getFileDescriptor());
             FileOutputStream out = new FileOutputStream(pfd.getFileDescriptor())) {
            byte[] buf = new byte[4096];
            while (running && !Thread.currentThread().isInterrupted()) {
                int len = in.read(buf);
                if (len < 0) break;
                if (len <= 28) continue;

                int version = (buf[0] >> 4) & 0x0F;
                if (version != 4) continue;
                int ihl = (buf[0] & 0x0F) * 4;
                int proto = buf[9] & 0xFF;
                if (proto != 17 || len < ihl + 8) continue;

                int dstPort = ((buf[ihl + 2] & 0xFF) << 8) | (buf[ihl + 3] & 0xFF);
                if (dstPort != 53) continue;

                final byte[] reqPacket = new byte[len];
                System.arraycopy(buf, 0, reqPacket, 0, len);
                final int ipHdrLen = ihl;

                ExecutorService currentPool = pool;
                if (currentPool != null && !currentPool.isShutdown()) {
                    currentPool.execute(() -> handleDnsPacket(reqPacket, ipHdrLen, out));
                }
            }
        } catch (Throwable ignored) {
            // Expected when TUN fd is closed during stopVpn()
        }
    }

    private static String extractDnsQname(byte[] dns) {
        if (dns == null || dns.length < 13) return "";
        StringBuilder sb = new StringBuilder();
        int idx = 12;
        while (idx < dns.length) {
            int labelLen = dns[idx] & 0xFF;
            if (labelLen == 0) break;
            if ((labelLen & 0xC0) != 0 || idx + 1 + labelLen > dns.length) break;
            if (sb.length() > 0) sb.append('.');
            for (int i = 0; i < labelLen; i++) {
                sb.append((char) (dns[idx + 1 + i] & 0xFF));
            }
            idx += 1 + labelLen;
        }
        return sb.toString().toLowerCase(Locale.ROOT);
    }

    private void handleDnsPacket(byte[] reqPacket, int ihl, FileOutputStream out) {
        if (!running) return;
        try {
            int udpLen = ((reqPacket[ihl + 4] & 0xFF) << 8) | (reqPacket[ihl + 5] & 0xFF);
            int dnsLen = udpLen - 8;
            if (dnsLen <= 0 || ihl + 8 + dnsLen > reqPacket.length) return;

            byte[] dnsQuery = new byte[dnsLen];
            System.arraycopy(reqPacket, ihl + 8, dnsQuery, 0, dnsLen);

            String qname = extractDnsQname(dnsQuery);
            boolean isBootstrap = !activeDohHost.isEmpty()
                && (qname.equals(activeDohHost) || qname.endsWith("." + activeDohHost));

            byte[] dnsResp;
            if (isBootstrap) {
                dnsResp = queryDoh("https://1.1.1.1/dns-query", dnsQuery);
                if (dnsResp == null || dnsResp.length == 0) {
                    dnsResp = queryDoh("https://8.8.8.8/dns-query", dnsQuery);
                }
            } else {
                dnsResp = queryDoh(activeDohUrl, dnsQuery);
            }

            if (!running || dnsResp == null || dnsResp.length == 0) return;

            byte[] respPacket = buildIpv4UdpResponse(reqPacket, ihl, dnsResp);
            synchronized (out) {
                if (running) {
                    out.write(respPacket);
                    out.flush();
                }
            }
            if (!isBootstrap) {
                int cnt = resolvedCount.incrementAndGet();
                MainActivity.notifyDnsStatusChanged(true, activeName, cnt);
            }
        } catch (Throwable ignored) {}
    }

    private byte[] queryDoh(String dohUrl, byte[] dnsWire) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(dohUrl).openConnection(java.net.Proxy.NO_PROXY);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/dns-message");
            conn.setRequestProperty("Accept", "application/dns-message");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(dnsWire);
            }
            if (conn.getResponseCode() == 200) {
                try (InputStream is = conn.getInputStream();
                     ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    byte[] tmp = new byte[2048];
                    int n;
                    while ((n = is.read(tmp)) > 0) baos.write(tmp, 0, n);
                    return baos.toByteArray();
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        return null;
    }

    private byte[] buildIpv4UdpResponse(byte[] req, int reqIhl, byte[] dnsPayload) {
        int ipHdrLen = 20;
        int udpLen = 8 + dnsPayload.length;
        int totalLen = ipHdrLen + udpLen;
        byte[] pkt = new byte[totalLen];

        pkt[0] = 0x45;
        pkt[1] = 0x00;
        pkt[2] = (byte) ((totalLen >> 8) & 0xFF);
        pkt[3] = (byte) (totalLen & 0xFF);
        pkt[4] = req[4];
        pkt[5] = req[5];
        pkt[6] = 0x40;
        pkt[7] = 0x00;
        pkt[8] = 64;
        pkt[9] = 17;
        pkt[10] = 0;
        pkt[11] = 0;
        System.arraycopy(req, 16, pkt, 12, 4);
        System.arraycopy(req, 12, pkt, 16, 4);

        int sum = 0;
        for (int i = 0; i < ipHdrLen; i += 2) {
            sum += ((pkt[i] & 0xFF) << 8) | (pkt[i + 1] & 0xFF);
        }
        while ((sum >> 16) != 0) sum = (sum & 0xFFFF) + (sum >> 16);
        int checksum = ~sum & 0xFFFF;
        pkt[10] = (byte) ((checksum >> 8) & 0xFF);
        pkt[11] = (byte) (checksum & 0xFF);

        pkt[20] = req[reqIhl + 2];
        pkt[21] = req[reqIhl + 3];
        pkt[22] = req[reqIhl];
        pkt[23] = req[reqIhl + 1];
        pkt[24] = (byte) ((udpLen >> 8) & 0xFF);
        pkt[25] = (byte) (udpLen & 0xFF);
        pkt[26] = 0;
        pkt[27] = 0;

        System.arraycopy(dnsPayload, 0, pkt, 28, dnsPayload.length);
        return pkt;
    }

    @SuppressWarnings("deprecation")
    private synchronized void stopVpn() {
        running = false;
        activeName = "Off";
        if (readerThread != null) {
            readerThread.interrupt();
            readerThread = null;
        }
        try {
            if (tunInterface != null) {
                tunInterface.close();
                tunInterface = null;
            }
        } catch (Throwable ignored) {}
        if (pool != null) {
            pool.shutdownNow();
            pool = null;
        }
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                stopForeground(STOP_FOREGROUND_REMOVE);
            } else {
                stopForeground(true);
            }
        } catch (Throwable ignored) {}
        MainActivity.notifyDnsStatusChanged(false, "Off", resolvedCount.get());
        stopSelf();
    }

    @Override
    public void onDestroy() {
        stopVpn();
        super.onDestroy();
    }
}
