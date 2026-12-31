package com.smartbrowser.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * 100% Pure Native Android State Manager for Smart Browser (v86).
 * Backed by SharedPreferences + lightweight JSON for instant cold launch and low RAM.
 * Includes Native Password Manager, UI Style (Android/iOS), Home Layout (Chrome/Smart),
 * Home Card Style (Solid/Transparent), and Chrome-style Auto Dark Mode preferences.
 */
public class SmartState {

    public static class TabItem {
        public String id;
        public boolean onHome = true;
        public String url = "";
        public String title = "Start Page";
        public String parentTabId = "";
        public long lastActiveAt = System.currentTimeMillis();

        public TabItem(String id) {
            this.id = id;
            this.lastActiveAt = System.currentTimeMillis();
        }
    }

    public static class LinkItem {
        public String title;
        public String url;
        public long ts;

        public LinkItem(String title, String url, long ts) {
            this.title = title == null ? "" : title;
            this.url = url == null ? "" : url;
            this.ts = ts;
        }
    }

    public static class PasswordItem {
        public String id;
        public String host;
        public String username;
        public String password;
        public long ts;

        public PasswordItem(String id, String host, String username, String password, long ts) {
            this.id = id == null ? String.valueOf(ts) : id;
            this.host = host == null ? "" : host;
            this.username = username == null ? "" : username;
            this.password = password == null ? "" : password;
            this.ts = ts;
        }
    }

    private static final String PREF_NAME = "smart_native_state_v1";
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String VAULT_KEY_ALIAS = "smart_browser_vault_v1";
    private static final String VAULT_CIPHER_TRANSFORM = "AES/GCM/NoPadding";
    private static final String VAULT_ENC_PREFIX = "ENCv1:";
    private static final int GCM_IV_LEN = 12;
    private static final int GCM_TAG_BITS = 128;
    private final SharedPreferences prefs;
    private boolean vaultHardwareEncrypted = false;

    public boolean isVaultHardwareEncrypted() {
        return vaultHardwareEncrypted;
    }

    private SecretKey getOrCreateVaultKey() throws Exception {
        KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
        ks.load(null);
        if (ks.containsAlias(VAULT_KEY_ALIAS)) {
            KeyStore.Entry entry = ks.getEntry(VAULT_KEY_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                VAULT_KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
        )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build();
        kg.init(spec);
        return kg.generateKey();
    }

    private String encryptVaultString(String plain) {
        if (plain == null || plain.isEmpty()) return "";
        try {
            SecretKey key = getOrCreateVaultKey();
            Cipher cipher = Cipher.getInstance(VAULT_CIPHER_TRANSFORM);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] iv = cipher.getIV();
            byte[] ct = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] combined = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(ct, 0, combined, iv.length, ct.length);
            vaultHardwareEncrypted = true;
            return VAULT_ENC_PREFIX + Base64.encodeToString(combined, Base64.NO_WRAP);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private String decryptVaultString(String stored) {
        if (stored == null || stored.isEmpty()) return "";
        if (!stored.startsWith(VAULT_ENC_PREFIX)) return null;
        try {
            byte[] combined = Base64.decode(stored.substring(VAULT_ENC_PREFIX.length()), Base64.NO_WRAP);
            if (combined == null || combined.length <= GCM_IV_LEN) return null;
            byte[] iv = new byte[GCM_IV_LEN];
            byte[] ct = new byte[combined.length - GCM_IV_LEN];
            System.arraycopy(combined, 0, iv, 0, GCM_IV_LEN);
            System.arraycopy(combined, GCM_IV_LEN, ct, 0, ct.length);
            SecretKey key = getOrCreateVaultKey();
            Cipher cipher = Cipher.getInstance(VAULT_CIPHER_TRANSFORM);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] plain = cipher.doFinal(ct);
            vaultHardwareEncrypted = true;
            return new String(plain, StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void savePinEncrypted(SharedPreferences.Editor ed, String pin) {
        if (pin == null || pin.isEmpty()) {
            ed.remove("pin_enc_v1").remove("pinCode");
            return;
        }
        String enc = encryptVaultString(pin);
        if (enc != null && !enc.isEmpty()) {
            ed.putString("pin_enc_v1", enc).remove("pinCode");
        } else {
            android.util.Log.w("SmartState", "Keystore unavailable; refusing plaintext PIN storage");
        }
    }

    public final List<TabItem> normalTabs = new ArrayList<>();
    public final List<TabItem> incTabs = new ArrayList<>();
    public final List<LinkItem> closedTabs = new ArrayList<>();
    public final List<LinkItem> bookmarks = new ArrayList<>();
    public final List<LinkItem> history = new ArrayList<>();
    public final List<PasswordItem> passwords = new ArrayList<>();

    public String activeNormalTabId = "1";
    public String activeIncTabId = "";
    public boolean activeIncognito = false;
    private int nextTabSeq = 2;

    // Persistent settings
    public String theme = "auto";           // "auto" (System Default), "light", "dark"
    public String uiStyle = "ios";          // "android" (Eye-Comfort Material), "ios" (Liquid Glass)
    public String homeLayout = "smart";     // "chrome" (Chrome Home), "smart" (Smart Home)
    public String homeCardStyle = "transparent"; // "solid", "transparent"
    public String wallpaper = "art_aurora";
    public String wpAuto = "off";
    public String engine = "google";
    public String customEngineUrl = "";
    public boolean topSearchBar = false;
    public boolean floatBallMode = false;
    public boolean bgPlay = true;
    public boolean desktopMode = false;
    public boolean adBlock = true;
    public boolean forceDark = false;
    public boolean dontSaveHistory = true;
    public int zoomPercent = 100;
    public boolean forceZoom = false;
    public boolean showMenuZoom = true;
    public boolean readerEnabled = false;
    public int readerFontSize = 17;
    public String readerTheme = "light";
    public boolean zapperEnabled = false;
    public String dnsMode = "off";
    public String pinCode = "";
    public static final int MAX_BLOCKED_COUNT = 10_000;
    public int blockedCount = 0;
    public int adsBlockedCount = 0;
    public int trackersBlockedCount = 0;

    public static String formatShieldPillCount(int count) {
        int safe = Math.max(0, Math.min(MAX_BLOCKED_COUNT, count));
        if (safe <= 999) return String.valueOf(safe);
        int tenths = safe / 100;
        if (tenths % 10 == 0) return (tenths / 10) + "K";
        return (tenths / 10) + "." + (tenths % 10) + "K";
    }

    public static String formatFullBlockedCount(int count) {
        int safe = Math.max(0, Math.min(MAX_BLOCKED_COUNT, count));
        return java.text.NumberFormat.getIntegerInstance(java.util.Locale.US).format(safe);
    }

    /**
     * Advances (total, ads, trackers) up to MAX_BLOCKED_COUNT (10,000) and automatically resets
     * all three counters back to 0 once blocking continues past 10,000.
     */
    public static int[] computeNextBlockedCounters(
            int curTotal, int curAds, int curTrackers,
            int addTotal, int addAds, int addTrackers) {
        int t = Math.max(0, curTotal);
        int a = Math.max(0, curAds);
        int tr = Math.max(0, curTrackers);
        if (t > MAX_BLOCKED_COUNT) {
            return new int[]{ 0, 0, 0 };
        }
        if (addTotal <= 0) {
            return new int[]{ t, a, tr };
        }
        if (t >= MAX_BLOCKED_COUNT) {
            return new int[]{ 0, 0, 0 };
        }
        long next = (long) t + addTotal;
        if (next >= MAX_BLOCKED_COUNT) {
            int remaining = MAX_BLOCKED_COUNT - t;
            int adsStep = Math.min(Math.max(0, addAds), remaining);
            int trkStep = Math.min(Math.max(0, addTrackers), Math.max(0, remaining - adsStep));
            return new int[]{ MAX_BLOCKED_COUNT, a + adsStep, tr + trkStep };
        }
        return new int[]{ (int) next, a + Math.max(0, addAds), tr + Math.max(0, addTrackers) };
    }

    public synchronized void recordBlockedCounts(int addTotal, int addAds, int addTrackers) {
        int[] next = computeNextBlockedCounters(
            blockedCount, adsBlockedCount, trackersBlockedCount, addTotal, addAds, addTrackers);
        blockedCount = next[0];
        adsBlockedCount = next[1];
        trackersBlockedCount = next[2];
        prefs.edit()
            .putInt("blockedCount", blockedCount)
            .putInt("adsBlockedCount", adsBlockedCount)
            .putInt("trackersBlockedCount", trackersBlockedCount)
            .apply();
    }

    public final JSONObject sitePerms = new JSONObject();

    public SmartState(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        load();
    }

    private void load() {
        theme = prefs.getString("theme", "auto");
        uiStyle = prefs.getString("uiStyle", "ios");
        homeLayout = prefs.getString("homeLayout", "smart");
        homeCardStyle = prefs.getString("homeCardStyle", "transparent");
        wallpaper = prefs.getString("wallpaper", "art_aurora");
        wpAuto = prefs.getString("wpAuto", "off");
        engine = prefs.getString("engine", "google");
        customEngineUrl = prefs.getString("customEngineUrl", "");
        topSearchBar = prefs.getBoolean("topSearchBar", false);
        floatBallMode = prefs.getBoolean("floatBallMode", false);
        bgPlay = prefs.getBoolean("bgPlay", true);
        desktopMode = prefs.getBoolean("desktopMode", false);
        adBlock = prefs.getBoolean("adBlock", true);
        forceDark = prefs.getBoolean("forceDark", false);
        dontSaveHistory = prefs.getBoolean("dontSaveHistory", true);
        zoomPercent = prefs.getInt("zoomPercent", 100);
        forceZoom = prefs.getBoolean("forceZoom", false);
        showMenuZoom = prefs.getBoolean("showMenuZoom", true);
        dnsMode = prefs.getString("dnsMode", "off");
        String encPin = prefs.getString("pin_enc_v1", "");
        if (!encPin.isEmpty()) {
            String decPin = decryptVaultString(encPin);
            pinCode = decPin != null ? decPin : "";
        } else {
            pinCode = prefs.getString("pinCode", "");
            if (!pinCode.isEmpty()) {
                SharedPreferences.Editor pinEd = prefs.edit();
                savePinEncrypted(pinEd, pinCode);
                pinEd.apply();
            }
        }
        blockedCount = prefs.getInt("blockedCount", 0);
        adsBlockedCount = prefs.getInt("adsBlockedCount", 0);
        trackersBlockedCount = prefs.getInt("trackersBlockedCount", 0);
        if (blockedCount < 0 || blockedCount > MAX_BLOCKED_COUNT) {
            blockedCount = 0;
            adsBlockedCount = 0;
            trackersBlockedCount = 0;
            prefs.edit()
                .putInt("blockedCount", 0)
                .putInt("adsBlockedCount", 0)
                .putInt("trackersBlockedCount", 0)
                .apply();
        }
        nextTabSeq = prefs.getInt("nextTabSeq", 2);
        activeNormalTabId = prefs.getString("activeNormalTabId", "1");

        // Load site permissions
        try {
            String sp = prefs.getString("sitePerms", "");
            if (!sp.isEmpty()) {
                JSONObject o = new JSONObject(sp);
                java.util.Iterator<String> it = o.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    sitePerms.put(k, o.optString(k));
                }
            }
        } catch (Throwable ignored) {}

        // Load normal tabs & auto-close tabs inactive for 7+ days (v94)
        normalTabs.clear();
        boolean prunedExpired = false;
        long nowMs = System.currentTimeMillis();
        long sevenDaysMs = 7L * 24L * 60L * 60L * 1000L;
        try {
            String tj = prefs.getString("normalTabs", "");
            if (!tj.isEmpty()) {
                JSONArray arr = new JSONArray(tj);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    TabItem t = new TabItem(o.optString("id", String.valueOf(i + 1)));
                    t.onHome = o.optBoolean("onHome", true);
                    t.url = o.optString("url", "");
                    t.title = o.optString("title", "Start Page");
                    t.lastActiveAt = o.optLong("lastActiveAt", nowMs);
                    if (!t.onHome && t.lastActiveAt > 0 && (nowMs - t.lastActiveAt) > sevenDaysMs) {
                        prunedExpired = true;
                        continue;
                    }
                    normalTabs.add(t);
                }
            }
        } catch (Throwable ignored) {}
        if (prunedExpired) saveTabs();
        if (normalTabs.isEmpty()) {
            TabItem first = new TabItem("1");
            normalTabs.add(first);
            activeNormalTabId = first.id;
        }
        if (findTab(normalTabs, activeNormalTabId) == null) {
            activeNormalTabId = normalTabs.get(0).id;
        }

        // Load bookmarks (seed 4 defaults on very first run)
        bookmarks.clear();
        boolean seeded = prefs.getBoolean("bmSeeded", false);
        try {
            String bj = prefs.getString("bookmarks", "");
            if (!bj.isEmpty()) {
                JSONArray arr = new JSONArray(bj);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o != null && !o.optString("url", "").isEmpty()) {
                        bookmarks.add(new LinkItem(o.optString("title", ""), o.optString("url", ""), o.optLong("ts", 0L)));
                    }
                }
            } else if (!seeded) {
                long now = System.currentTimeMillis();
                bookmarks.add(new LinkItem("Google", "https://www.google.com", now));
                bookmarks.add(new LinkItem("Wikipedia", "https://en.m.wikipedia.org", now - 1));
                bookmarks.add(new LinkItem("YouTube", "https://m.youtube.com", now - 2));
                bookmarks.add(new LinkItem("GitHub", "https://github.com", now - 3));
                prefs.edit().putBoolean("bmSeeded", true).apply();
                saveBookmarks();
            }
        } catch (Throwable ignored) {}

        // Load history
        history.clear();
        try {
            String hj = prefs.getString("history", "");
            if (!hj.isEmpty()) {
                JSONArray arr = new JSONArray(hj);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o != null && !o.optString("url", "").isEmpty()) {
                        history.add(new LinkItem(o.optString("title", ""), o.optString("url", ""), o.optLong("ts", 0L)));
                    }
                }
            }
        } catch (Throwable ignored) {}

        // Load saved passwords (Hardware-Backed Android Keystore AES-256-GCM + auto-migration from legacy Base64)
        passwords.clear();
        try {
            String pj = null;
            boolean migratedFromLegacy = false;
            String encV1 = prefs.getString("pw_vault_enc_v1", "");
            if (!encV1.isEmpty()) {
                pj = decryptVaultString(encV1);
            } else {
                String legacyB64 = prefs.getString("pw_vault_b64", "");
                if (!legacyB64.isEmpty()) {
                    byte[] raw = Base64.decode(legacyB64, Base64.NO_WRAP);
                    pj = new String(raw, StandardCharsets.UTF_8);
                    migratedFromLegacy = true;
                } else {
                    // Verify keystore readiness for UI badge even when vault is empty
                    try {
                        if (getOrCreateVaultKey() != null) vaultHardwareEncrypted = true;
                    } catch (Throwable ignoredKey) {}
                }
            }
            if (pj != null && !pj.isEmpty()) {
                JSONArray arr = new JSONArray(pj);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o != null && !o.optString("host", "").isEmpty()) {
                        passwords.add(new PasswordItem(
                            o.optString("id", String.valueOf(i + 1)),
                            o.optString("host", ""),
                            o.optString("user", ""),
                            o.optString("pass", ""),
                            o.optLong("ts", 0L)
                        ));
                    }
                }
                if (migratedFromLegacy) {
                    savePasswords();
                }
            }
        } catch (Throwable ignored) {}
    }

    public void saveSettings() {
        SharedPreferences.Editor ed = prefs.edit()
            .putString("theme", theme)
            .putString("uiStyle", uiStyle)
            .putString("homeLayout", homeLayout)
            .putString("homeCardStyle", homeCardStyle)
            .putString("wallpaper", wallpaper)
            .putString("wpAuto", wpAuto)
            .putString("engine", engine)
            .putString("customEngineUrl", customEngineUrl)
            .putBoolean("topSearchBar", topSearchBar)
            .putBoolean("floatBallMode", floatBallMode)
            .putBoolean("bgPlay", bgPlay)
            .putBoolean("desktopMode", desktopMode)
            .putBoolean("adBlock", adBlock)
            .putBoolean("forceDark", forceDark)
            .putBoolean("dontSaveHistory", dontSaveHistory)
            .putInt("zoomPercent", zoomPercent)
            .putBoolean("forceZoom", forceZoom)
            .putBoolean("showMenuZoom", showMenuZoom)
            .putString("dnsMode", dnsMode)
            .putInt("blockedCount", blockedCount)
            .putInt("adsBlockedCount", adsBlockedCount)
            .putInt("trackersBlockedCount", trackersBlockedCount)
            .putString("sitePerms", sitePerms.toString());
        savePinEncrypted(ed, pinCode);
        ed.apply();
    }

    public void savePasswords() {
        try {
            JSONArray arr = new JSONArray();
            for (PasswordItem p : passwords) {
                JSONObject o = new JSONObject();
                o.put("id", p.id);
                o.put("host", p.host);
                o.put("user", p.username);
                o.put("pass", p.password);
                o.put("ts", p.ts);
                arr.put(o);
            }
            String rawJson = arr.toString();
            String enc = encryptVaultString(rawJson);
            if (enc != null && !enc.isEmpty()) {
                prefs.edit().putString("pw_vault_enc_v1", enc).remove("pw_vault_b64").apply();
            } else {
                android.util.Log.w("SmartState", "Keystore unavailable; refusing unencrypted password vault write");
            }
        } catch (Throwable ignored) {}
    }

    public String normalizeHost(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toLowerCase();
        if (s.startsWith("http://") || s.startsWith("https://")) {
            s = extractHost(s).toLowerCase();
        }
        if (s.startsWith("www.")) s = s.substring(4);
        return s;
    }

    public boolean saveOrUpdatePassword(String rawHost, String username, String password) {
        String host = normalizeHost(rawHost);
        String user = username == null ? "" : username.trim();
        String pass = password == null ? "" : password;
        if (host.isEmpty() || pass.isEmpty()) return false;
        long now = System.currentTimeMillis();
        for (PasswordItem p : passwords) {
            if (host.equalsIgnoreCase(p.host) && user.equalsIgnoreCase(p.username)) {
                p.password = pass;
                p.ts = now;
                savePasswords();
                return true;
            }
        }
        passwords.add(0, new PasswordItem("pw_" + now + "_" + passwords.size(), host, user, pass, now));
        savePasswords();
        return true;
    }

    public void deletePassword(String id) {
        if (id == null) return;
        for (int i = passwords.size() - 1; i >= 0; i--) {
            if (id.equals(passwords.get(i).id)) passwords.remove(i);
        }
        savePasswords();
    }

    public String encryptSecret(String plain) {
        if (plain == null || plain.isEmpty()) return "";
        String enc = encryptVaultString(plain);
        return enc != null ? enc : "";
    }

    public String decryptSecret(String enc) {
        if (enc == null || enc.isEmpty()) return "";
        String dec = decryptVaultString(enc);
        return dec != null ? dec : "";
    }

    private static boolean isPublicOrSharedSuffix(String host) {
        if (host == null || host.isEmpty()) return true;
        int dot = host.indexOf('.');
        if (dot <= 0) return true; // bare TLD
        String h = host.toLowerCase(java.util.Locale.US);
        String[] shared = new String[]{
            "co.uk", "org.uk", "ac.uk", "gov.uk",
            "co.in", "org.in", "net.in", "gov.in", "ac.in", "nic.in",
            "com.au", "com.br", "co.jp", "co.kr", "com.sg", "com.cn",
            "github.io", "gitlab.io", "vercel.app", "netlify.app",
            "blogspot.com", "pages.dev", "herokuapp.com", "firebaseapp.com",
            "web.app", "azurewebsites.net", "cloudfront.net", "amazonaws.com"
        };
        for (String s : shared) {
            if (h.equals(s)) return true;
        }
        return false;
    }

    public boolean isHostMatchForPassword(String currentRawHost, String savedRawHost) {
        return SmartSecurityUtils.isHostMatchForPassword(currentRawHost, savedRawHost);
    }

    public List<PasswordItem> getPasswordsForHost(String rawHost) {
        List<PasswordItem> out = new ArrayList<>();
        String h = normalizeHost(rawHost);
        if (h.isEmpty()) return out;
        for (PasswordItem p : passwords) {
            if (isHostMatchForPassword(h, p.host)) {
                out.add(p);
            }
        }
        return out;
    }

    public void saveTabs() {
        try {
            JSONArray arr = new JSONArray();
            for (TabItem t : normalTabs) {
                JSONObject o = new JSONObject();
                o.put("id", t.id);
                o.put("onHome", t.onHome);
                o.put("url", t.url);
                o.put("title", t.title);
                o.put("lastActiveAt", t.lastActiveAt > 0 ? t.lastActiveAt : System.currentTimeMillis());
                arr.put(o);
            }
            prefs.edit()
                .putString("normalTabs", arr.toString())
                .putString("activeNormalTabId", activeNormalTabId)
                .putInt("nextTabSeq", nextTabSeq)
                .apply();
        } catch (Throwable ignored) {}
    }

    public void saveBookmarks() {
        try {
            JSONArray arr = new JSONArray();
            for (LinkItem b : bookmarks) {
                JSONObject o = new JSONObject();
                o.put("title", b.title);
                o.put("url", b.url);
                o.put("ts", b.ts);
                arr.put(o);
            }
            prefs.edit().putString("bookmarks", arr.toString()).putBoolean("bmSeeded", true).apply();
        } catch (Throwable ignored) {}
    }

    public void saveHistory() {
        try {
            JSONArray arr = new JSONArray();
            int limit = Math.min(history.size(), 250);
            for (int i = 0; i < limit; i++) {
                LinkItem h = history.get(i);
                JSONObject o = new JSONObject();
                o.put("title", h.title);
                o.put("url", h.url);
                o.put("ts", h.ts);
                arr.put(o);
            }
            prefs.edit().putString("history", arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    public TabItem findTab(List<TabItem> list, String id) {
        if (id == null) return null;
        for (TabItem t : list) {
            if (id.equals(t.id)) return t;
        }
        return null;
    }

    public TabItem getActiveTab() {
        if (activeIncognito) {
            if (incTabs.isEmpty()) {
                return createTab(true);
            }
            TabItem t = findTab(incTabs, activeIncTabId);
            if (t == null) {
                t = incTabs.get(0);
                activeIncTabId = t.id;
            }
            return t;
        } else {
            if (normalTabs.isEmpty()) {
                return createTab(false);
            }
            TabItem t = findTab(normalTabs, activeNormalTabId);
            if (t == null) {
                t = normalTabs.get(0);
                activeNormalTabId = t.id;
            }
            return t;
        }
    }

    public String getActiveTabKey() {
        TabItem t = getActiveTab();
        return (activeIncognito ? "inc_" : "reg_") + t.id;
    }

    public TabItem createTab(boolean inc) {
        String id = String.valueOf(nextTabSeq++);
        TabItem t = new TabItem(id);
        if (inc) {
            incTabs.add(t);
            activeIncognito = true;
            activeIncTabId = id;
        } else {
            normalTabs.add(t);
            activeIncognito = false;
            activeNormalTabId = id;
            saveTabs();
        }
        return t;
    }

    public void recordHistory(String url, String title) {
        if (activeIncognito || dontSaveHistory || url == null || url.isEmpty() || url.startsWith("about:")) return;
        for (int i = history.size() - 1; i >= 0; i--) {
            if (url.equals(history.get(i).url)) {
                history.remove(i);
            }
        }
        String cleanTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : extractHost(url);
        history.add(0, new LinkItem(cleanTitle, url, System.currentTimeMillis()));
        while (history.size() > 250) history.remove(history.size() - 1);
        saveHistory();
    }

    public boolean addBookmark(String url, String title) {
        if (url == null || url.isEmpty()) return false;
        for (LinkItem b : bookmarks) {
            if (url.equals(b.url)) return false;
        }
        String cleanTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : extractHost(url);
        bookmarks.add(0, new LinkItem(cleanTitle, url, System.currentTimeMillis()));
        saveBookmarks();
        return true;
    }

    public void removeBookmark(String url) {
        if (url == null) return;
        for (int i = bookmarks.size() - 1; i >= 0; i--) {
            if (url.equals(bookmarks.get(i).url)) bookmarks.remove(i);
        }
        saveBookmarks();
    }

    public String extractHost(String url) {
        if (url == null || url.isEmpty()) return "Start Page";
        try {
            String h = Uri.parse(url).getHost();
            if (h != null && !h.isEmpty()) {
                return h.startsWith("www.") ? h.substring(4) : h;
            }
        } catch (Throwable ignored) {}
        return url.length() > 30 ? url.substring(0, 30) : url;
    }

    public String buildSearchUrl(String raw) {
        if (raw == null) return "https://www.google.com";
        String q = raw.trim();
        if (q.isEmpty()) return "https://www.google.com";
        if (q.startsWith("http://") || q.startsWith("https://") || q.startsWith("file://") || q.startsWith("content://")) {
            return q;
        }
        if (!q.contains(" ") && q.contains(".") && !q.startsWith(".") && !q.endsWith(".")) {
            return "https://" + q;
        }
        String enc;
        try { enc = URLEncoder.encode(q, "UTF-8"); } catch (Throwable e) { enc = Uri.encode(q); }
        String eng = engine == null ? "google" : engine.toLowerCase();
        if ("custom".equals(eng) && customEngineUrl != null && !customEngineUrl.isEmpty()) {
            if (customEngineUrl.contains("%s")) return customEngineUrl.replace("%s", enc);
            return customEngineUrl + enc;
        }
        if ("bing".equals(eng)) return "https://www.bing.com/search?q=" + enc;
        if ("ddg".equals(eng) || "duckduckgo".equals(eng)) return "https://duckduckgo.com/?q=" + enc;
        if ("yahoo".equals(eng)) return "https://search.yahoo.com/search?p=" + enc;
        if ("brave".equals(eng)) return "https://search.brave.com/search?q=" + enc;
        if ("ecosia".equals(eng)) return "https://www.ecosia.org/search?q=" + enc;
        return "https://www.google.com/search?q=" + enc;
    }

    public boolean isDarkEffective(boolean systemDark) {
        if ("dark".equals(theme)) return true;
        if ("light".equals(theme)) return false;
        return systemDark;
    }

    public String toMenuJson(boolean dark, int dlCount) {
        try {
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            o.put("inc", activeIncognito);
            o.put("ad", adBlock);
            o.put("blocked", blockedCount);
            o.put("desk", desktopMode);
            o.put("fdark", forceDark);
            o.put("reader", readerEnabled);
            o.put("zap", zapperEnabled);
            o.put("flt", floatBallMode);
            o.put("zoom", zoomPercent);
            o.put("bm", String.valueOf(bookmarks.size()));
            o.put("hist", String.valueOf(history.size()));
            o.put("dl", String.valueOf(dlCount));
            o.put("pw", String.valueOf(passwords.size()));
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toTabsJson(boolean dark) {
        try {
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            o.put("incognito", activeIncognito);
            JSONArray norm = new JSONArray();
            for (TabItem t : normalTabs) {
                JSONObject it = new JSONObject();
                it.put("id", t.id);
                it.put("title", t.onHome ? "Start Page" : (t.title.isEmpty() ? extractHost(t.url) : t.title));
                it.put("host", t.onHome ? "Start Page" : extractHost(t.url));
                it.put("active", !activeIncognito && t.id.equals(activeNormalTabId));
                norm.put(it);
            }
            JSONArray inc = new JSONArray();
            for (TabItem t : incTabs) {
                JSONObject it = new JSONObject();
                it.put("id", t.id);
                it.put("title", t.onHome ? "Private Tab" : (t.title.isEmpty() ? extractHost(t.url) : t.title));
                it.put("host", t.onHome ? "Private Tab" : extractHost(t.url));
                it.put("active", activeIncognito && t.id.equals(activeIncTabId));
                inc.put(it);
            }
            o.put("normal", norm);
            o.put("inc", inc);
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toBookmarksJson(boolean dark) {
        try {
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            JSONArray arr = new JSONArray();
            for (LinkItem b : bookmarks) {
                JSONObject it = new JSONObject();
                it.put("title", b.title.isEmpty() ? extractHost(b.url) : b.title);
                it.put("url", b.url);
                it.put("host", extractHost(b.url));
                arr.put(it);
            }
            o.put("items", arr);
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toHistoryJson(boolean dark) {
        try {
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            o.put("dontSave", dontSaveHistory);
            JSONArray arr = new JSONArray();
            for (LinkItem h : history) {
                JSONObject it = new JSONObject();
                it.put("title", h.title.isEmpty() ? extractHost(h.url) : h.title);
                it.put("url", h.url);
                it.put("host", extractHost(h.url));
                arr.put(it);
            }
            o.put("items", arr);
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toSimpleDarkJson(boolean dark) {
        try {
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toWallpaperJson(boolean dark) {
        try {
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            o.put("theme", theme);
            o.put("wallpaper", wallpaper);
            o.put("wpAuto", wpAuto);
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toSettingsJson(boolean dark) {
        try {
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            o.put("theme", theme);
            o.put("uiStyle", uiStyle);
            o.put("homeLayout", homeLayout);
            o.put("homeCardStyle", homeCardStyle);
            o.put("pwCount", passwords.size());
            o.put("engine", engine);
            o.put("topBar", topSearchBar);
            o.put("flt", floatBallMode);
            o.put("bgMedia", bgPlay);
            o.put("desk", desktopMode);
            o.put("ad", adBlock);
            o.put("fdark", forceDark);
            o.put("dontSave", dontSaveHistory);
            o.put("zoom", zoomPercent);
            o.put("fzoom", forceZoom);
            o.put("showMenuZoom", showMenuZoom);
            o.put("dns", dnsMode);
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toToolbarJson(boolean dark) {
        try {
            TabItem cur = getActiveTab();
            JSONObject o = new JSONObject();
            o.put("onHome", cur.onHome);
            o.put("dark", dark);
            o.put("inc", activeIncognito);
            o.put("topBar", topSearchBar);
            o.put("url", cur.onHome ? "" : cur.url);
            o.put("tabCount", activeIncognito ? Math.max(1, incTabs.size()) : Math.max(1, normalTabs.size()));
            o.put("blocked", blockedCount);
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toDnsJson(boolean dark) {
        try {
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            o.put("dns", dnsMode);
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toPinJson(boolean dark) {
        try {
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            o.put("hasPin", pinCode != null && pinCode.length() == 4);
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toClearDataJson(boolean dark, int dlCount) {
        try {
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            o.put("hist", history.size() + " items");
            o.put("dl", dlCount + " items");
            o.put("tabs", normalTabs.size() + " tabs");
            o.put("bm", bookmarks.size() + " saved");
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }

    public String toShareJson(boolean dark) {
        try {
            TabItem cur = getActiveTab();
            JSONObject o = new JSONObject();
            o.put("dark", dark);
            o.put("title", cur.onHome ? "Smart Browser" : cur.title);
            o.put("url", cur.onHome ? "https://www.google.com" : cur.url);
            return o.toString();
        } catch (Throwable e) { return "{}"; }
    }
}
