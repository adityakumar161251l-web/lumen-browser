package com.smartbrowser.app;

import java.util.Locale;

/**
 * Pure Java security & domain-matching utilities (v1.0.74 Step 5).
 * Free of Android framework dependencies so every rule is verified by JUnit tests.
 */
public final class SmartSecurityUtils {
    private SmartSecurityUtils() {}

    public static String normalizeHost(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toLowerCase(Locale.US);
        int schemeIdx = s.indexOf("://");
        if (schemeIdx >= 0) s = s.substring(schemeIdx + 3);
        int slash = s.indexOf('/');
        if (slash >= 0) s = s.substring(0, slash);
        int query = s.indexOf('?');
        if (query >= 0) s = s.substring(0, query);
        int hash = s.indexOf('#');
        if (hash >= 0) s = s.substring(0, hash);
        int at = s.lastIndexOf('@');
        if (at >= 0) s = s.substring(at + 1);
        int colon = s.indexOf(':');
        if (colon >= 0) s = s.substring(0, colon);
        if (s.startsWith("www.")) s = s.substring(4);
        while (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        return s;
    }

    public static boolean isPublicOrSharedSuffix(String host) {
        if (host == null || host.isEmpty()) return true;
        int dot = host.indexOf('.');
        if (dot <= 0) return true; // bare TLD
        String h = host.toLowerCase(Locale.US);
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

    /**
     * Exact host or subdomain of saved host only — never reverse-matches parent or sibling sites.
     */
    public static boolean isHostMatchForPassword(String currentRawHost, String savedRawHost) {
        String h = normalizeHost(currentRawHost);
        String ph = normalizeHost(savedRawHost);
        if (h.isEmpty() || ph.isEmpty()) return false;
        if (ph.equals(h)) return true;
        if (isPublicOrSharedSuffix(ph)) return false;
        return h.endsWith("." + ph);
    }

    /**
     * Userscript host match — rejects lookalikes like google.com.evil.site.
     */
    public static boolean isUserscriptHostMatch(String rawUrlHost, String rawMatch) {
        String host = normalizeHost(rawUrlHost);
        String match = rawMatch != null ? rawMatch.trim().toLowerCase(Locale.US) : "*";
        if (match.isEmpty() || "*".equals(match)) return true;
        String mClean = normalizeHost(match.replaceFirst("^\\*\\.", ""));
        return !host.isEmpty() && !mClean.isEmpty() && (host.equals(mClean) || host.endsWith("." + mClean));
    }

    /**
     * Safe web URL check (blocks javascript:, file:, content:, intent:, data:).
     */
    public static boolean isHttpOrHttpsUrl(String url) {
        if (url == null) return false;
        String u = url.trim().toLowerCase(Locale.US);
        return u.startsWith("https://") || u.startsWith("http://");
    }

    /**
     * Validates an intent:// fallback URL or AI API base URL (HTTPS required except localhost).
     */
    public static boolean isSecureAiBaseUrl(String url) {
        if (url == null || url.trim().isEmpty()) return true;
        String u = url.trim().toLowerCase(Locale.US);
        return u.startsWith("https://")
            || u.startsWith("http://localhost")
            || u.startsWith("http://127.0.0.1");
    }

    /** Generates a random 16-byte hex salt for PIN hashing. */
    public static String generatePinSalt() {
        byte[] bytes = new byte[16];
        new java.security.SecureRandom().nextBytes(bytes);
        return toHex(bytes);
    }

    /** Hashes a lock PIN with SHA-256 + salt (1000 rounds for fast offline-safe stretching). */
    public static String hashPin(String pin, String salt) {
        if (pin == null || salt == null) return "";
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] data = (salt + ":" + pin.trim()).getBytes(java.nio.charset.StandardCharsets.UTF_8);
            for (int i = 0; i < 1000; i++) {
                md.reset();
                data = md.digest(data);
            }
            return toHex(data);
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Constant-time verification of a PIN against a stored salted SHA-256 hash. */
    public static boolean verifyPinHash(String enteredPin, String salt, String expectedHash) {
        if (enteredPin == null || salt == null || expectedHash == null || expectedHash.isEmpty()) return false;
        String actual = hashPin(enteredPin, salt);
        if (actual.length() != expectedHash.length()) return false;
        int diff = 0;
        for (int i = 0; i < actual.length(); i++) {
            diff |= actual.charAt(i) ^ expectedHash.charAt(i);
        }
        return diff == 0;
    }

    private static String toHex(byte[] bytes) {
        char[] hex = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = hex[v >>> 4];
            out[i * 2 + 1] = hex[v & 0x0F];
        }
        return new String(out);
    }
}
