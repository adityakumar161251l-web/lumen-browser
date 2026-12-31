package com.smartbrowser.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * High-performance AdGuard + uBlock Origin Filter-List Ad & Tracker Blocker (v1.0.85).
 * - O(labels) suffix lookup using thread-safe ConcurrentHashMap sets.
 * - Preloads curated offline AdGuard Mobile + EasyList + EasyPrivacy + Popunder rules from assets.
 * - Supports live online filter list updates (AdGuard Mobile & Peter Lowe ABP/hosts syntax).
 * - Never blocks critical user/CDN/media/Google Play/AdMob-native hosts.
 */
public class AdBlockEngine {

    public enum BlockType {
        NONE,
        AD,
        TRACKER
    }

    public interface UpdateCallback {
        void onComplete(int addedRules, int totalRules);
    }

    private static final String ASSET_FILTER_FILE = "adblock_filters.txt";
    private static final String ONLINE_CACHE_FILE = "adblock_online_filters.txt";
    private static final String PREF_NAME = "smart_adblock_lists_v1";
    private static final String PREF_NATIVE = "smart_native_prefs";
    private static final String KEY_LISTS_JSON = "lists_json";
    private static final String KEY_LAST_UPDATE_MS = "ab_last_update_ms";
    private static final String KEY_AUTO_UPDATE = "ab_auto_update_enabled";
    private static final String KEY_PARSER_VERSION = "ab_parser_version";
    private static final int PARSER_VERSION = 2;
    private static final long AUTO_UPDATE_INTERVAL_MS = 7L * 24L * 60L * 60L * 1000L;
    private static final int MAX_ONLINE_RULES = 50000;

    public static class FilterListItem {
        public String id;
        public String name;
        public String url;
        public boolean enabled;
        public boolean builtIn;
        public long sizeBytes;
        public long lastUpdatedMs;
        public int ruleCount;
    }

    private static final String[] BUILTIN_LISTS_ID = new String[] { "easylist", "adguard_mobile", "peter_lowe" };
    private static final String[] BUILTIN_LISTS_NAME = new String[] { "EasyList", "Mobile Ads Filter", "Peter Lowe Ad List" };
    private static final String[] BUILTIN_LISTS_URL = new String[] {
        "https://easylist-downloads.adblockplus.org/easylist.txt",
        "https://raw.githubusercontent.com/AdguardTeam/FiltersRegistry/master/filters/filter_11_Mobile/filter.txt",
        "https://pgl.yoyo.org/adservers/serverlist.php?hostformat=hosts&showintro=0&mimetype=plaintext"
    };

    // Exact domains that must NEVER be blocked globally as a whole domain (even if present in a list)
    private static final Set<String> SAFE_PROTECTED_HOSTS = new HashSet<>(Arrays.asList(
        "google.com", "google.co.in", "youtube.com", "youtu.be", "googlevideo.com",
        "ytimg.com", "ggpht.com", "googleapis.com", "gstatic.com", "googleusercontent.com",
        "aistudio.google.com", "gemini.google.com", "accounts.google.com", "play.google.com",
        "github.com", "raw.githubusercontent.com", "cloudflare.com", "wikipedia.org",
        "whatsapp.com", "instagram.com", "facebook.com", "x.com", "twitter.com",
        "linkedin.com", "pinterest.com", "tiktok.com", "amazon.in", "amazon.com",
        "amazon.co.uk", "amazon.de", "amazon.co.jp", "media-amazon.com", "ssl-images-amazon.com",
        "images-amazon.com", "flipkart.com", "flixcart.com", "myntra.com", "ajio.com",
        "meesho.com", "snapdeal.com", "nykaa.com", "zomato.com", "swiggy.com",
        "paytm.com", "phonepe.com", "upi.org", "npci.org.in", "razorpay.com", "cashfree.com",
        "cloudfront.net", "amazonaws.com", "s3.amazonaws.com", "execute-api.amazonaws.com",
        "akamaized.net", "akamaihd.net", "akamai.net", "fastly.net", "fastlylb.net",
        "edgesuite.net", "edgekey.net", "jsdelivr.net", "unpkg.com", "cdnjs.cloudflare.com",
        "fbcdn.net", "cdninstagram.com", "twimg.com", "pinimg.com", "shopify.com",
        "myshopify.com", "azureedge.net", "msecnd.net"
    ));

    // Domains whose subdomains purely host first-party site static assets/CSS/images (never third-party ad networks)
    private static final Set<String> SAFE_ASSET_SUBDOMAIN_PARENTS = new HashSet<>(Arrays.asList(
        "media-amazon.com", "ssl-images-amazon.com", "images-amazon.com",
        "flixcart.com", "fkapi.net", "gstatic.com", "googleusercontent.com",
        "ytimg.com", "ggpht.com", "fbcdn.net", "cdninstagram.com",
        "twimg.com", "pinimg.com", "jsdelivr.net", "unpkg.com",
        "cdnjs.cloudflare.com", "shopifycdn.com", "myshopify.com", "razorpay.com"
    ));

    // Only pure whole-domain ABP modifiers safe for host-set blocking (rejects $app=, $domain=, $script, $badfilter, etc.)
    private static final Set<String> ALLOWED_ABP_MODIFIERS = new HashSet<>(Arrays.asList(
        "third-party", "3p", "important", "all", "popup", "popunder", "document", "doc", "match-case"
    ));

    private static final Set<String> AD_HOSTS = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Set<String> TRACKER_HOSTS = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Set<String> BASE_AD_HOSTS = new HashSet<>();
    private static final Set<String> BASE_TRACKER_HOSTS = new HashSet<>();
    private static final AtomicBoolean initialized = new AtomicBoolean(false);
    private static final AtomicBoolean updating = new AtomicBoolean(false);
    private static final Set<String> activeSingleUpdates = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final java.util.concurrent.CopyOnWriteArrayList<Runnable> updateListeners = new java.util.concurrent.CopyOnWriteArrayList<>();
    private static volatile long lastAutoAttemptMs = 0L;

    static {
        AD_HOSTS.addAll(Arrays.asList(
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "googletagservices.com", "adservice.google.com",
            "pagead2.googlesyndication.com", "tpc.googlesyndication.com",
            "ads.youtube.com", "ad.doubleclick.net", "an.facebook.com",
            "ads-twitter.com", "static.ads-twitter.com",
            "taboola.com", "outbrain.com", "adnxs.com", "criteo.com", "criteo.net",
            "pubmatic.com", "rubiconproject.com", "openx.net", "casalemedia.com",
            "amazon-adsystem.com", "aax.amazon-adsystem.com", "fls-na.amazon.com",
            "mgid.com", "revcontent.com", "zedo.com", "popads.net", "popcash.net",
            "propellerads.com", "adcolony.com", "unityads.unity3d.com", "vungle.com",
            "applovin.com", "chartboost.com", "inmobi.com", "moatads.com",
            "advertising.com", "adroll.com", "bingads.microsoft.com",
            "media.net", "bidswitch.net", "smartadserver.com", "yieldmo.com",
            "sharethrough.com", "teads.tv", "spotxchange.com", "adform.net",
            "adsterra.com", "highperformanceformat.com", "exoclick.com",
            "hilltopads.net", "juicyads.com", "clickadu.com", "admaven.com",
            "adskeeper.co.uk", "doubleverify.com", "adsafeprotected.com",
            "adsrvr.org", "smartclip.net", "pub.network",
            "colombiaonline.com", "clmbtech.com", "ade.clmbtech.com", "popunder.net",
            "onclickads.net", "onclkds.com", "exosrv.com", "realsrv.com", "tsyndicate.com",
            "trafficjunky.net", "trafficfactory.biz", "adskeeper.com", "mgid.net",
            "outbrainimg.com", "taboola.net", "criteo.io", "c1exchange.com",
            "pubgalaxy.com", "ezoic.net", "ezojs.com", "mediavine.com", "adthrive.com",
            "raptive.com", "freestar.com", "nitropay.com", "snigelweb.com", "playwire.com",
            "kargo.com", "gumgum.com", "33across.com", "triplelift.com", "indexww.com",
            "sonobi.com", "sovrn.com", "lijit.com", "undertone.com", "connatix.com",
            "primis.tech", "anyclip.com", "adserver.adtech.de",
            "magsrv.com", "pemsrv.com", "stripchat.com", "stripst.com", "doppiocdn.com",
            "xhspot.com", "xlirdr.com", "go.xlirdr.com", "creative.xlirdr.com",
            "mnaspm.com", "trafficstars.com", "plugrush.com", "jads.co",
            "bongacams.com", "chaturbate.com", "livejasmin.com", "camsoda.com",
            "myfreecams.com", "cam4.com", "adtng.com", "rmhfrtnd.com", "sacdnssedge.com",
            "ero-advertising.com", "eroadvertising.com", "adxpansion.com", "etahub.com",
            "wpushsdk.com", "a-ads.com", "popmyads.com", "adspyglass.com",
            "twinrdengine.com", "syndication.exosrv.com", "syndication.realsrv.com",
            "s.magsrv.com", "s.pemsrv.com", "a.magsrv.com", "a.realsrv.com",
            "a.exosrv.com", "cdn.tsyndicate.com", "pxl-eu.tsyndicate.com",
            "xhpingcdn.com", "xhlive.com", "xlivrdr.com", "myavlive.com",
            "livehdcams.com", "jerkmate.com", "flirt4free.com", "adultadworld.com",
            "awempire.com", "exoclick.net", "juicyads.net", "clickaine.com",
            "galaksion.com", "richads.com", "pushground.com", "mondiad.com",
            "rollerads.com", "evadav.com", "bidvertiser.com", "traffichunt.com",
            "trafficjunky.com", "retarget.com", "rtbhouse.com"
        ));

        TRACKER_HOSTS.addAll(Arrays.asList(
            "google-analytics.com", "googletagmanager.com", "stats.g.doubleclick.net",
            "connect.facebook.net", "pixel.facebook.com", "analytics.twitter.com",
            "scorecardresearch.com", "quantserve.com", "hotjar.com", "mixpanel.com",
            "segment.io", "segment.com", "amplitude.com", "clarity.ms",
            "bat.bing.com", "branch.io", "appsflyer.com", "adjust.com", "kochava.com",
            "newrelic.com", "bam.nr-data.net", "fullstory.com", "heapanalytics.com",
            "sentry.io", "bugsnag.com", "omtrdc.net", "demdex.net",
            "chartbeat.com", "chartbeat.net", "parsely.com", "comscore.com",
            "krxd.net", "bluekai.com", "tapad.com", "rlcdn.com", "crwdcntrl.net"
        ));

        BASE_AD_HOSTS.addAll(AD_HOSTS);
        BASE_TRACKER_HOSTS.addAll(TRACKER_HOSTS);
    }

    /**
     * Loads offline curated AdGuard/uBlock asset list + any cached online filter list asynchronously.
     */
    public static boolean isGovExemptHost(String host) {
        if (host == null) return false;
        String h = host.toLowerCase(Locale.ROOT);
        return h.endsWith(".gov.in") || h.equals("gov.in") || h.endsWith(".nic.in") || h.equals("nic.in");
    }

    public static void addUpdateListener(Runnable listener) {
        if (listener != null) updateListeners.addIfAbsent(listener);
    }

    public static void removeUpdateListener(Runnable listener) {
        if (listener != null) updateListeners.remove(listener);
    }

    private static void notifyUpdateListeners() {
        for (Runnable r : updateListeners) {
            try { r.run(); } catch (Throwable ignored) {}
        }
    }

    public static boolean isUpdating() {
        return updating.get() || !activeSingleUpdates.isEmpty();
    }

    public static boolean isAutoUpdateEnabled(Context context) {
        if (context == null) return true;
        try {
            return context.getApplicationContext()
                .getSharedPreferences(PREF_NATIVE, Context.MODE_PRIVATE)
                .getBoolean(KEY_AUTO_UPDATE, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setAutoUpdateEnabled(Context context, boolean enabled) {
        if (context == null) return;
        try {
            context.getApplicationContext()
                .getSharedPreferences(PREF_NATIVE, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_AUTO_UPDATE, enabled).apply();
        } catch (Throwable ignored) {}
    }

    public static synchronized boolean hasAnyEnabledFilterList(Context context) {
        if (context == null) return false;
        for (FilterListItem it : getFilterLists(context)) {
            if (it.enabled) return true;
        }
        return false;
    }

    public static synchronized java.util.List<FilterListItem> getFilterLists(Context context) {
        java.util.ArrayList<FilterListItem> out = new java.util.ArrayList<>();
        if (context == null) return out;
        Context appCtx = context.getApplicationContext();
        SharedPreferences sp = appCtx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_LISTS_JSON, "");
        java.util.HashMap<String, FilterListItem> byId = new java.util.HashMap<>();
        boolean dirty = false;
        try {
            if (raw != null && !raw.isEmpty()) {
                JSONArray arr = new JSONArray(raw);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    FilterListItem it = new FilterListItem();
                    it.id = o.optString("id", "");
                    it.name = o.optString("name", "");
                    it.url = o.optString("url", "");
                    it.enabled = o.optBoolean("enabled", true);
                    it.builtIn = o.optBoolean("builtIn", false);
                    it.sizeBytes = o.optLong("sizeBytes", 0L);
                    it.lastUpdatedMs = o.optLong("lastUpdatedMs", 0L);
                    it.ruleCount = o.optInt("ruleCount", 0);
                    if (!it.id.isEmpty() && !it.url.isEmpty()) {
                        if ("adguard_mobile".equals(it.id) && !"Mobile Ads Filter".equals(it.name)) {
                            it.name = "Mobile Ads Filter";
                            dirty = true;
                        }
                        File cachedFile = new File(appCtx.getFilesDir(), "ab_list_" + it.id + ".txt");
                        if (cachedFile.exists() && cachedFile.length() > 0L) {
                            if (it.sizeBytes <= 0L) {
                                it.sizeBytes = cachedFile.length();
                                dirty = true;
                            }
                            if (it.ruleCount <= 0) {
                                int cnt = countDomainLines(cachedFile);
                                if (cnt > 0) {
                                    it.ruleCount = cnt;
                                    dirty = true;
                                }
                            }
                        }
                        out.add(it);
                        byId.put(it.id, it);
                    }
                }
            }
        } catch (Throwable ignored) {}
        for (int i = 0; i < BUILTIN_LISTS_ID.length; i++) {
            String bid = BUILTIN_LISTS_ID[i];
            if (!byId.containsKey(bid)) {
                FilterListItem it = new FilterListItem();
                it.id = bid;
                it.name = BUILTIN_LISTS_NAME[i];
                it.url = BUILTIN_LISTS_URL[i];
                it.enabled = true;
                it.builtIn = true;
                it.sizeBytes = 0L;
                it.lastUpdatedMs = 0L;
                it.ruleCount = 0;
                File cachedFile = new File(appCtx.getFilesDir(), "ab_list_" + bid + ".txt");
                if (cachedFile.exists() && cachedFile.length() > 0L) {
                    it.sizeBytes = cachedFile.length();
                    it.ruleCount = countDomainLines(cachedFile);
                    it.lastUpdatedMs = cachedFile.lastModified();
                }
                out.add(i <= out.size() ? i : out.size(), it);
                dirty = true;
            }
        }
        if (dirty) saveFilterLists(appCtx, out);
        return out;
    }

    private static int countDomainLines(File file) {
        int cnt = 0;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String t = line.trim();
                if (t.isEmpty() || t.charAt(0) == '#' || t.charAt(0) == '[') continue;
                cnt++;
            }
        } catch (Throwable ignored) {}
        return cnt;
    }

    private static synchronized void saveFilterLists(Context context, java.util.List<FilterListItem> list) {
        try {
            JSONArray arr = new JSONArray();
            for (FilterListItem it : list) {
                JSONObject o = new JSONObject();
                o.put("id", it.id);
                o.put("name", it.name);
                o.put("url", it.url);
                o.put("enabled", it.enabled);
                o.put("builtIn", it.builtIn);
                o.put("sizeBytes", it.sizeBytes);
                o.put("lastUpdatedMs", it.lastUpdatedMs);
                o.put("ruleCount", it.ruleCount);
                arr.put(o);
            }
            context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_LISTS_JSON, arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    public static synchronized FilterListItem addCustomFilterList(Context context, String name, String url) {
        if (context == null || url == null) return null;
        String cleanUrl = url.trim();
        if (!(cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://"))) return null;
        String cleanName = (name != null && !name.trim().isEmpty()) ? name.trim() : "Custom Filter";
        java.util.List<FilterListItem> lists = getFilterLists(context);
        FilterListItem it = new FilterListItem();
        it.id = "custom_" + System.currentTimeMillis();
        it.name = cleanName;
        it.url = cleanUrl;
        it.enabled = true;
        it.builtIn = false;
        lists.add(it);
        saveFilterLists(context, lists);
        return it;
    }

    public static synchronized boolean removeCustomFilterList(Context context, String id) {
        if (context == null || id == null) return false;
        Context appCtx = context.getApplicationContext();
        java.util.List<FilterListItem> lists = getFilterLists(appCtx);
        for (int i = 0; i < lists.size(); i++) {
            FilterListItem it = lists.get(i);
            if (id.equals(it.id) && !it.builtIn) {
                lists.remove(i);
                saveFilterLists(appCtx, lists);
                try { new File(appCtx.getFilesDir(), "ab_list_" + id + ".txt").delete(); } catch (Throwable ignored) {}
                reloadActiveFiltersAsync(appCtx);
                return true;
            }
        }
        return false;
    }

    public static synchronized void setFilterListEnabled(Context context, String id, boolean enabled) {
        if (context == null || id == null) return;
        Context appCtx = context.getApplicationContext();
        java.util.List<FilterListItem> lists = getFilterLists(appCtx);
        for (FilterListItem it : lists) {
            if (id.equals(it.id)) {
                it.enabled = enabled;
                break;
            }
        }
        saveFilterLists(appCtx, lists);
        reloadActiveFiltersAsync(appCtx);
    }

    private static void reloadActiveFiltersAsync(final Context appCtx) {
        if (appCtx == null) return;
        Thread t = new Thread(() -> reloadActiveFiltersSync(appCtx), "SmartAdBlockReload");
        t.setDaemon(true);
        t.start();
    }

    private static synchronized void reloadActiveFiltersSync(Context appCtx) {
        if (appCtx == null) return;
        Set<String> newAds = new HashSet<>(BASE_AD_HOSTS);
        Set<String> newTrackers = new HashSet<>(BASE_TRACKER_HOSTS);
        boolean anyOn = hasAnyEnabledFilterList(appCtx);
        if (anyOn) {
            try (InputStream is = appCtx.getAssets().open(ASSET_FILTER_FILE)) {
                parseFilterStreamToSets(is, null, newAds, newTrackers);
            } catch (Throwable ignored) {}
            try {
                File cached = new File(appCtx.getFilesDir(), ONLINE_CACHE_FILE);
                if (cached.exists() && cached.length() > 0) {
                    try (InputStream fis = new FileInputStream(cached)) {
                        parseFilterStreamToSets(fis, null, newAds, newTrackers);
                    }
                }
            } catch (Throwable ignored) {}
            try {
                for (FilterListItem it : getFilterLists(appCtx)) {
                    if (!it.enabled) continue;
                    File f = new File(appCtx.getFilesDir(), "ab_list_" + it.id + ".txt");
                    if (f.exists() && f.length() > 0) {
                        try (InputStream fis = new FileInputStream(f)) {
                            parseFilterStreamToSets(fis, null, newAds, newTrackers);
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        AD_HOSTS.addAll(newAds);
        AD_HOSTS.retainAll(newAds);
        TRACKER_HOSTS.addAll(newTrackers);
        TRACKER_HOSTS.retainAll(newTrackers);
    }

    public static void init(final Context context) {
        if (context == null || !initialized.compareAndSet(false, true)) return;
        final Context appCtx = context.getApplicationContext();
        Thread t = new Thread(() -> {
            reloadActiveFiltersSync(appCtx);
            maybeAutoUpdateFilters(appCtx, null);
        }, "SmartAdBlockInit");
        t.setDaemon(true);
        t.start();
    }

    public static int getTotalRuleCount() {
        return AD_HOSTS.size() + TRACKER_HOSTS.size();
    }

    public static int getActiveFilterRulesCount(Context context) {
        int listSum = 0;
        try {
            if (context != null) {
                for (FilterListItem it : getFilterLists(context)) {
                    if (it.enabled && it.ruleCount > 0) listSum += it.ruleCount;
                }
            }
        } catch (Throwable ignored) {}
        return Math.max(getTotalRuleCount(), listSum);
    }

    public static long getFilterTotalFileBytes(Context context) {
        long total = 0L;
        if (context == null) return 0L;
        Context appCtx = context.getApplicationContext();
        try (InputStream is = appCtx.getAssets().open(ASSET_FILTER_FILE)) {
            byte[] buf = new byte[4096];
            int r;
            while ((r = is.read(buf)) != -1) total += r;
        } catch (Throwable ignored) {}
        try {
            File cached = new File(appCtx.getFilesDir(), ONLINE_CACHE_FILE);
            if (cached.exists()) total += cached.length();
        } catch (Throwable ignored) {}
        try {
            for (FilterListItem it : getFilterLists(appCtx)) {
                if (!it.enabled) continue;
                File f = new File(appCtx.getFilesDir(), "ab_list_" + it.id + ".txt");
                if (f.exists()) total += f.length();
            }
        } catch (Throwable ignored) {}
        return total;
    }

    public static long getLastFilterUpdateMs(Context context) {
        if (context == null) return 0L;
        long latest = 0L;
        try {
            latest = context.getApplicationContext()
                .getSharedPreferences(PREF_NATIVE, Context.MODE_PRIVATE)
                .getLong(KEY_LAST_UPDATE_MS, 0L);
        } catch (Throwable ignored) {}
        try {
            for (FilterListItem it : getFilterLists(context)) {
                if (it.lastUpdatedMs > latest) latest = it.lastUpdatedMs;
            }
        } catch (Throwable ignored) {}
        return latest;
    }

    public static void markFilterUpdatedNow(Context context) {
        if (context == null) return;
        try {
            context.getApplicationContext()
                .getSharedPreferences(PREF_NATIVE, Context.MODE_PRIVATE)
                .edit().putLong(KEY_LAST_UPDATE_MS, System.currentTimeMillis()).apply();
        } catch (Throwable ignored) {}
    }

    public static String formatFilterSize(long bytes) {
        if (bytes <= 0L) return "00KB";
        if (bytes < 1024L) return bytes + "B";
        if (bytes < 10L * 1024L) return String.format(java.util.Locale.US, "%.1fKB", bytes / 1024.0);
        if (bytes < 1024L * 1024L) return Math.round(bytes / 1024.0) + "KB";
        return String.format(java.util.Locale.US, "%.2fMB", bytes / (1024.0 * 1024.0));
    }

    static boolean isSafeHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String h = host.toLowerCase(Locale.ROOT);
        return SAFE_PROTECTED_HOSTS.contains(h)
            || matchesSet(h, SAFE_ASSET_SUBDOMAIN_PARENTS)
            || isGovExemptHost(h);
    }

    /**
     * Parses plain domains, hosts-file lines (0.0.0.0/127.0.0.1/::1 domain),
     * and AdGuard / uBlock Origin ABP domain rules (||domain.com^).
     */
    private static int parseFilterStreamToSets(InputStream is, Set<String> collectOut, Set<String> adsOut, Set<String> trackersOut) {
        if (is == null) return 0;
        int added = 0;
        boolean inTrackers = false;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String raw;
            while ((raw = br.readLine()) != null) {
                String line = raw.trim();
                if (line.isEmpty()) continue;
                if (line.equalsIgnoreCase("[TRACKERS]")) {
                    inTrackers = true;
                    continue;
                }
                if (line.equalsIgnoreCase("[ADS]")) {
                    inTrackers = false;
                    continue;
                }
                char c0 = line.charAt(0);
                if (c0 == '#' || c0 == '!' || c0 == '[' || c0 == '@' || c0 == '/' || c0 == '.') continue;
                if (line.contains("##") || line.contains("#@#") || line.contains("#?#")
                        || line.contains("#$#") || line.contains("#%#")) continue;

                String dom = extractDomainFromRule(line);
                if (dom == null || isSafeHost(dom)) continue;

                if (collectOut != null && collectOut.size() < MAX_ONLINE_RULES) {
                    if (collectOut.add(dom)) added++;
                }
                Set<String> target = inTrackers ? trackersOut : adsOut;
                if (target != null && target.add(dom) && collectOut == null) {
                    added++;
                }
            }
        } catch (Throwable ignored) {}
        return added;
    }

    static String extractDomainFromRule(String line) {
        if (line == null) return null;
        String s = line.trim();
        if (s.isEmpty()) return null;
        char c0 = s.charAt(0);
        if (c0 == '#' || c0 == '!' || c0 == '[' || c0 == '@' || c0 == '/' || c0 == '.') return null;
        if (s.contains("##") || s.contains("#@#") || s.contains("#?#")
                || s.contains("#$#") || s.contains("#%#")) return null;

        // AdGuard / uBlock Origin ABP rule: ||example.com^ or ||example.com^$third-party
        if (s.startsWith("||")) {
            s = s.substring(2);
            int end = s.length();
            char delim = '\0';
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c == '^' || c == '$' || c == '/' || c == '*' || c == ' ' || c == ':') {
                    end = i;
                    delim = c;
                    break;
                }
            }
            // Reject path/wildcard/port-scoped rules like ||example.com/ads.js or ||example.com*
            if (delim == '/' || delim == '*' || delim == ' ' || delim == ':') return null;

            String tail = (end < s.length()) ? s.substring(end) : "";
            if (!tail.isEmpty()) {
                String opts;
                if (tail.startsWith("^")) {
                    String after = tail.substring(1);
                    if (!after.isEmpty()) {
                        // Reject path-after-caret rules like ||s3.amazonaws.com^*/secure.js or ||example.com^/ads
                        if (!after.startsWith("$")) return null;
                        opts = after.substring(1);
                    } else {
                        opts = "";
                    }
                } else if (tail.startsWith("$")) {
                    opts = tail.substring(1);
                } else {
                    return null;
                }
                if (!opts.isEmpty()) {
                    String[] parts = opts.split(",");
                    for (String part : parts) {
                        String opt = part.trim().toLowerCase(Locale.ROOT);
                        if (opt.isEmpty()) continue;
                        // Reject scoped/conditional modifiers ($app=, $domain=, $badfilter, $script, $image, etc.)
                        if (!ALLOWED_ABP_MODIFIERS.contains(opt)) return null;
                    }
                }
            }
            s = s.substring(0, end);
        } else if (s.startsWith("0.0.0.0") || s.startsWith("127.0.0.1")
                || s.startsWith("::1") || s.startsWith(":: ")) {
            // Hosts file format: 0.0.0.0 ads.example.com # optional comment
            int hashIdx = s.indexOf('#');
            if (hashIdx >= 0) s = s.substring(0, hashIdx).trim();
            String[] toks = s.split("\\s+");
            if (toks.length < 2) return null;
            s = toks[1];
        } else {
            // Plain domain line (supports optional trailing # comment in custom lists)
            int hashIdx = s.indexOf('#');
            if (hashIdx >= 0) s = s.substring(0, hashIdx).trim();
            if (s.contains(" ") || s.contains("/") || s.contains("*")
                    || s.contains("$") || s.contains(":")) return null;
        }

        s = s.toLowerCase(Locale.ROOT).trim();
        if (s.startsWith("www.")) s = s.substring(4);
        int dot = s.indexOf('.');
        if (dot <= 0 || dot >= s.length() - 2 || s.length() > 120) return null;
        if ("localhost".equals(s) || "localhost.localdomain".equals(s)
                || "0.0.0.0".equals(s) || "127.0.0.1".equals(s)) return null;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '.' || c == '-';
            if (!ok) return null;
        }
        return s;
    }

    private static HttpURLConnection openUrlFollowRedirects(String urlStr) throws Exception {
        String current = urlStr;
        for (int hop = 0; hop < 4; hop++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(22000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "SmartBrowser/2.2.14");
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) break;
                current = new URL(new URL(current), loc).toString();
                continue;
            }
            return conn;
        }
        return null;
    }

    private static long[] downloadSingleListSync(Context appCtx, FilterListItem it) {
        if (appCtx == null || it == null || it.url == null || it.url.isEmpty()) return null;
        Set<String> listDomains = new HashSet<>();
        HttpURLConnection conn = null;
        try {
            conn = openUrlFollowRedirects(it.url);
            if (conn != null && conn.getResponseCode() == 200) {
                try (InputStream is = conn.getInputStream()) {
                    parseFilterStreamToSets(is, listDomains, null, null);
                }
                if (!listDomains.isEmpty()) {
                    File outFile = new File(appCtx.getFilesDir(), "ab_list_" + it.id + ".txt");
                    try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8))) {
                        bw.write("# " + it.name + "\n[ADS]\n");
                        for (String d : listDomains) {
                            bw.write(d);
                            bw.newLine();
                        }
                    }
                    long now = System.currentTimeMillis();
                    return new long[]{ listDomains.size(), outFile.length(), now };
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    private static synchronized void applyDownloadResults(Context appCtx, java.util.Map<String, long[]> results) {
        if (appCtx == null || results == null || results.isEmpty()) return;
        java.util.List<FilterListItem> latest = getFilterLists(appCtx);
        for (FilterListItem it : latest) {
            long[] st = results.get(it.id);
            if (st != null) {
                it.ruleCount = (int) st[0];
                it.sizeBytes = st[1];
                it.lastUpdatedMs = st[2];
            }
        }
        saveFilterLists(appCtx, latest);
    }

    private static boolean needsParserMigration(Context appCtx) {
        if (appCtx == null) return false;
        try {
            return appCtx.getApplicationContext()
                .getSharedPreferences(PREF_NATIVE, Context.MODE_PRIVATE)
                .getInt(KEY_PARSER_VERSION, 0) < PARSER_VERSION;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void markParserVersionCurrent(Context appCtx) {
        if (appCtx == null) return;
        try {
            appCtx.getApplicationContext()
                .getSharedPreferences(PREF_NATIVE, Context.MODE_PRIVATE)
                .edit().putInt(KEY_PARSER_VERSION, PARSER_VERSION).apply();
        } catch (Throwable ignored) {}
    }

    /**
     * Checks install-time, parser-upgrade migration, & 7-day auto-update schedule.
     * Updates ALL filter lists (even disabled ones) when at least one filter list is enabled,
     * and skips auto-update completely when ALL filter lists are turned OFF.
     */
    public static void maybeAutoUpdateFilters(final Context context, final UpdateCallback cb) {
        if (context == null) return;
        final Context appCtx = context.getApplicationContext();
        if (!hasAnyEnabledFilterList(appCtx)) return;
        boolean parserUpgradeDue = needsParserMigration(appCtx);
        if (!parserUpgradeDue && !isAutoUpdateEnabled(appCtx)) return;
        long lastMs = getLastFilterUpdateMs(appCtx);
        long now = System.currentTimeMillis();
        boolean dueOnInstall = (lastMs <= 0L);
        boolean dueWeekly = (lastMs > 0L && (now - lastMs) >= AUTO_UPDATE_INTERVAL_MS);
        if (!parserUpgradeDue && !dueOnInstall && !dueWeekly) return;
        if (updating.get() || (now - lastAutoAttemptMs) < 15000L) return;
        lastAutoAttemptMs = now;
        updateOnlineFilters(appCtx, cb);
    }

    /**
     * Fetches fresh live EasyList + AdGuard Mobile + Peter Lowe + Custom filter lists in background.
     * Updates all lists (including currently paused lists) and reloads active sets for enabled lists only.
     */
    public static void updateOnlineFilters(final Context context, final UpdateCallback cb) {
        if (context == null) return;
        if (!updating.compareAndSet(false, true)) {
            if (cb != null) cb.onComplete(0, getTotalRuleCount());
            return;
        }
        final Context appCtx = context.getApplicationContext();
        notifyUpdateListeners();
        Thread t = new Thread(() -> {
            int totalAdded = 0;
            try {
                java.util.List<FilterListItem> lists = getFilterLists(appCtx);
                java.util.HashMap<String, long[]> results = new java.util.HashMap<>();
                for (FilterListItem it : lists) {
                    long[] st = downloadSingleListSync(appCtx, it);
                    if (st != null) {
                        results.put(it.id, st);
                        totalAdded += (int) st[0];
                    }
                }
                if (!results.isEmpty()) {
                    applyDownloadResults(appCtx, results);
                    markFilterUpdatedNow(appCtx);
                    markParserVersionCurrent(appCtx);
                    reloadActiveFiltersSync(appCtx);
                }
            } finally {
                updating.set(false);
                notifyUpdateListeners();
                if (cb != null) {
                    cb.onComplete(totalAdded, getTotalRuleCount());
                }
            }
        }, "SmartAdBlockUpdate");
        t.setDaemon(true);
        t.start();
    }

    /**
     * Immediately downloads & activates a newly added filter list regardless of 7-day timer.
     */
    public static void updateSingleFilterList(final Context context, final String listId, final UpdateCallback cb) {
        if (context == null || listId == null || listId.isEmpty()) return;
        if (!activeSingleUpdates.add(listId)) return;
        final Context appCtx = context.getApplicationContext();
        notifyUpdateListeners();
        Thread t = new Thread(() -> {
            int addedRules = 0;
            try {
                FilterListItem target = null;
                for (FilterListItem it : getFilterLists(appCtx)) {
                    if (listId.equals(it.id)) { target = it; break; }
                }
                if (target != null) {
                    long[] st = downloadSingleListSync(appCtx, target);
                    if (st != null) {
                        java.util.HashMap<String, long[]> res = new java.util.HashMap<>();
                        res.put(target.id, st);
                        applyDownloadResults(appCtx, res);
                        markFilterUpdatedNow(appCtx);
                        reloadActiveFiltersSync(appCtx);
                        addedRules = (int) st[0];
                    }
                }
            } finally {
                activeSingleUpdates.remove(listId);
                notifyUpdateListeners();
                if (cb != null) {
                    cb.onComplete(addedRules, getTotalRuleCount());
                }
            }
        }, "SmartAdBlockSingleUpdate");
        t.setDaemon(true);
        t.start();
    }

    /**
     * O(labels) HashSet lookup (typically 2-4 checks vs thousands of rules).
     */
    private static boolean matchesSet(String host, Set<String> set) {
        if (host == null || host.isEmpty()) return false;
        String candidate = host;
        while (true) {
            if (set.contains(candidate)) return true;
            int dot = candidate.indexOf('.');
            if (dot < 0 || dot + 1 >= candidate.length()) break;
            candidate = candidate.substring(dot + 1);
        }
        return false;
    }

    public static BlockType classify(String url, boolean blockAds, boolean blockTrackers) {
        if (url == null || url.isEmpty() || (!blockAds && !blockTrackers)) return BlockType.NONE;
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            if (host == null || host.isEmpty()) return BlockType.NONE;
            host = host.toLowerCase(Locale.ROOT);
            if (isSafeHost(host)) return BlockType.NONE;

            if (blockTrackers && matchesSet(host, TRACKER_HOSTS)) {
                return BlockType.TRACKER;
            }
            if (blockAds) {
                if (matchesSet(host, AD_HOSTS)) return BlockType.AD;
                String lower = url.toLowerCase(Locale.ROOT);
                boolean isMediaStream = lower.contains(".m3u8") || lower.contains(".m4s") || lower.contains(".ts?");
                if (lower.contains("/pagead/") || lower.contains("/adsense/")
                    || lower.contains("ad_break") || lower.contains("/ptracking")
                    || lower.contains("/api/stats/ads")
                    || lower.contains("/vast/") || lower.contains("/vast.xml") || lower.contains("/vast?")
                    || lower.contains("/preroll/") || lower.contains("/pre-roll/")
                    || lower.contains("/adserver/") || lower.contains("/adservice/")
                    || lower.contains("popunder") || lower.contains("stripchat")
                    || (!isMediaStream && (lower.contains("/banners/") || lower.contains("/cams-widget/") || lower.contains("/exoclick/")))) {
                    return BlockType.AD;
                }
            }
            return BlockType.NONE;
        } catch (Exception ignored) {
            return BlockType.NONE;
        }
    }

    public static boolean isBlocked(String url) {
        return classify(url, true, true) != BlockType.NONE;
    }

    public static String getCosmeticAdHideJs(boolean on) {
        if (!on) {
            return "(function(){" +
                "var s=document.getElementById('lumen_ad_cosmetic');if(s)s.remove();" +
                "window.__lumenAdSkip=false;" +
                "if(window.__lumenAdSkipTimer){clearInterval(window.__lumenAdSkipTimer);window.__lumenAdSkipTimer=null;}" +
                "})();";
        }
        String css =
            "ins.adsbygoogle,[id^='div-gpt-ad'],[id*='google_ads_iframe'],[data-ad-slot],[data-google-query-id]," +
            ".taboola-widget,#taboola-below-article-thumbnails,.OUTBRAIN,[id^='outbrain_widget'],.mgbox,.mgid-widget,.rc-wc-widget," +
            ".ad-container,.ad-banner,.sticky-ad,.ads-wrapper,.sponsored-post,[class*='colombia-ad']," +
            "ytd-ad-slot-renderer,ytm-promoted-sparkles-web-renderer,ytm-promoted-video-renderer," +
            "ytm-companion-ad-renderer,.ad-showing .ytp-ad-overlay-container,.ytp-ad-module .ytp-ad-overlay-slot," +
            "iframe[src*='stripchat' i],iframe[src*='magsrv' i],iframe[src*='pemsrv' i],iframe[src*='xlirdr' i]," +
            "iframe[src*='exosrv' i],iframe[src*='realsrv' i],iframe[src*='tsyndicate' i],iframe[src*='trafficjunky' i]," +
            "iframe[src*='trafficstars' i],iframe[src*='bongacams' i],iframe[src*='chaturbate' i],iframe[src*='livejasmin' i]," +
            "a[href*='stripchat' i],a[href*='xlirdr' i],a[href*='magsrv' i],a[href*='mnaspm' i]," +
            "a[href*='bongacams' i],a[href*='chaturbate' i],a[href*='livejasmin' i],a[href*='myavlive' i]," +
            "[data-role*='promo' i],[data-role*='banner' i],[data-role*='ad-slot' i]," +
            "[class*='native-ad' i],[class*='promo-banner' i],[class*='cam-widget' i],[class*='live-cams' i]," +
            "[class*='xh-spot' i],[id*='xh-spot' i],[class*='sponsor-box' i],[class*='under-player-ad' i]," +
            "[class*='vast-overlay' i],[class*='preroll-ad' i],[class*='video-ad-overlay' i]," +
            "[id^='ts_ad_'],[class^='ts_ad_'],[id^='exo-'],[class*='exo-native' i],[class*='juicyad' i]" +
            "{display:none!important;visibility:hidden!important;pointer-events:none!important;height:0!important;min-height:0!important;max-height:0!important;margin:0!important;padding:0!important;overflow:hidden!important;}";
        return "(function(){" +
            "var s=document.getElementById('lumen_ad_cosmetic');" +
            "if(!s){s=document.createElement('style');s.id='lumen_ad_cosmetic';s.textContent=\"" + css + "\";(document.head||document.documentElement).appendChild(s);}" +
            "if(!window.__lumenAdSkip){window.__lumenAdSkip=true;" +
            "if(window.__lumenAdSkipTimer){clearInterval(window.__lumenAdSkipTimer);}" +
            "var isYT=/youtube\\.com|youtu\\.be/i.test(location.hostname);" +
            "function hideBannerCards(){" +
            "try{var links=document.querySelectorAll('a[href*=\"stripchat\" i],a[href*=\"xlirdr\" i],a[href*=\"magsrv\" i],a[href*=\"mnaspm\" i],a[href*=\"bongacams\" i],a[href*=\"chaturbate\" i],a[href*=\"livejasmin\" i]');" +
            "for(var i=0;i<links.length;i++){var el=links[i];var p=el.closest('[class*=\"banner\" i],[class*=\"promo\" i],[class*=\"widget\" i],[class*=\"ad\" i],[data-role],aside,section');var t=p||el;if(t&&t.querySelectorAll('video.html5-main-video').length===0&&t.getBoundingClientRect().height<480){t.style.setProperty('display','none','important');}}}catch(e){}}" +
            "hideBannerCards();" +
            "function __sbClickEl(el){if(!el)return;try{el.click();}catch(e){}try{el.dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true,view:window}));}catch(e){}}" +
            "window.__lumenAdSkipTimer=setInterval(function(){if(!window.__lumenAdSkip)return;" +
            "if(isYT){" +
            "var skip=document.querySelector('.ytp-skip-ad-button,.ytp-ad-skip-button,.ytp-ad-skip-button-modern,.ytp-ad-skip-button-slot button,button[id^=\"skip-button\"],.ytp-skip-ad-button__text');" +
            "if(!skip){var bts=document.querySelectorAll('.ytp-ad-module button,.ytp-ad-player-overlay-layout button');for(var bi=0;bi<bts.length;bi++){var bt=bts[bi],tx=(bt.textContent||'').trim().toLowerCase();if(tx==='skip'||tx==='skip ad'||tx==='skip ads'){skip=bt;break;}}}" +
            "if(skip){__sbClickEl(skip.closest('button')||skip);}" +
            "var adShowing=document.querySelector('.ad-showing,.ad-interrupting,.ytp-ad-player-overlay-layout,.ytp-ad-module .ytp-ad-skip-button-slot');" +
            "var v=document.querySelector('video.html5-main-video, video');" +
            "if(adShowing&&v){if(!window.__lumenWasAd){window.__lumenWasAd=true;window.__lumenPreAdRate=(v.playbackRate&&v.playbackRate<=4)?v.playbackRate:1.0;}try{v.muted=true;if(v.readyState>=2){v.playbackRate=16;if(!window.__smartInPip&&isFinite(v.duration)&&v.duration>1.0&&v.duration<300&&v.currentTime<v.duration-0.4){v.currentTime=Math.max(0,v.duration-0.15);}}}catch(e){}}" +
            "else if(window.__lumenWasAd&&v){window.__lumenWasAd=false;var restoreRate=(typeof window.__lumenPreAdRate==='number'&&window.__lumenPreAdRate>=0.5&&window.__lumenPreAdRate<=3.0)?window.__lumenPreAdRate:1.0;window.__lumenPreAdRate=null;" +
            "var rRestore=function(){try{var v2=document.querySelector('video.html5-main-video, video');if(!v2||document.querySelector('.ad-showing,.ad-interrupting'))return;v2.muted=false;if(v2.volume<0.05)v2.volume=1.0;v2.playbackRate=restoreRate;if(v2.paused&&!v2.ended&&!window.__lumenManualPause){var p2=v2.play();if(p2&&p2.catch)p2.catch(function(){});}}catch(e){}};" +
            "rRestore();setTimeout(rRestore,300);setTimeout(rRestore,850);if(window.__smartEnsurePlaying){window.__smartEnsurePlaying(false);}}" +
            "}else{" +
            "var gSkip=document.querySelector('[class*=\"skip-ad\" i],[class*=\"skip_ad\" i],[class*=\"ad-skip\" i],button[data-role*=\"skip\" i],[class*=\"vast-skip\" i]');" +
            "if(gSkip&&gSkip.offsetParent!==null){__sbClickEl(gSkip);}" +
            "var adBox=document.querySelector('[class*=\"vast-ad\" i],[class*=\"preroll-ad\" i],[class*=\"ad-player\" i],[data-role*=\"ad-player\" i]');" +
            "if(adBox){var av=adBox.querySelector('video');if(av){try{av.muted=true;if(isFinite(av.duration)&&av.duration>0.5&&av.duration<=180){av.playbackRate=8;if(av.currentTime<av.duration-0.4)av.currentTime=Math.max(0,av.duration-0.2);}}catch(e){}}}" +
            "}},isYT?450:1200);" +
            "window.addEventListener('pagehide',function(){if(window.__lumenAdSkipTimer){clearInterval(window.__lumenAdSkipTimer);window.__lumenAdSkipTimer=null;}window.__lumenAdSkip=false;},{once:true});}" +
            "})();";
    }

    public static String getCookiePopupHideJs(boolean on) {
        if (!on) {
            return "(function(){var s=document.getElementById('lumen_cookie_hide');if(s)s.remove();})();";
        }
        String css =
            "#onetrust-consent-sdk,#onetrust-banner-sdk,.onetrust-pc-dark-filter," +
            "#CybotCookiebotDialog,#CybotCookiebotDialogBodyUnderlay," +
            ".fc-consent-root,.qc-cmp2-container,#didomi-host,.didomi-popup-backdrop," +
            "[id*='cookie-banner' i],[class*='cookie-banner' i],[id*='cookie-consent' i],[class*='cookie-consent' i]," +
            "[id*='cookieNotice' i],[class*='cookie-notice' i],[aria-label*='cookie consent' i]" +
            "{display:none!important;visibility:hidden!important;pointer-events:none!important;}" +
            "html,body{overflow:auto!important;}";
        return "(function(){var s=document.getElementById('lumen_cookie_hide');if(!s){s=document.createElement('style');s.id='lumen_cookie_hide';s.textContent=\"" +
            css + "\";(document.head||document.documentElement).appendChild(s);}})();";
    }
}
