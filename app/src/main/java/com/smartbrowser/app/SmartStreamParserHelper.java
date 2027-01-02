package com.smartbrowser.app;

import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Pure-Java stream manifest parser, standard HLS AES-128 decryptor, DASH MPD
 * (BaseURL + SegmentTemplate + SegmentTimeline + SegmentList) parser, and strict
 * YouTube URL blocker shared across the downloader engine and unit tests.
 *
 * NOTE: DRM schemes (Widevine, PlayReady, FairPlay, SAMPLE-AES, CENC ContentProtection)
 * are strictly detected and rejected — never bypassed.
 */
public final class SmartStreamParserHelper {

    public static final int MAX_SEGMENTS = 10800;

    private SmartStreamParserHelper() {}

    // -------------------- Strict YouTube Blocker --------------------

    private static final String[] YOUTUBE_HOSTS = {
        "youtube.com",
        "youtu.be",
        "youtube-nocookie.com",
        "googlevideo.com",
        "ytimg.com",
        "youtubekids.com",
        "youtube.googleapis.com",
        "youtubei.googleapis.com",
        "yt.be"
    };

    /**
     * Strictly returns true for any YouTube domain or subdomain (including m., music.,
     * studio., tv., shorts, embed, youtube-nocookie.com, googlevideo.com, youtu.be, etc.)
     * while avoiding false positives on unrelated sites that merely mention "youtube".
     */
    public static boolean isBlockedYouTubeUrl(String rawUrl) {
        if (rawUrl == null) return false;
        String s = rawUrl.trim();
        if (s.isEmpty()) return false;
        String low = s.toLowerCase(Locale.US);

        // Extract host even when scheme is omitted (e.g., "youtu.be/abc" or "m.youtube.com/watch?v=x")
        String host = "";
        try {
            String candidate = (low.startsWith("http://") || low.startsWith("https://")) ? s : ("https://" + s);
            URI uri = URI.create(candidate);
            if (uri.getHost() != null) {
                host = uri.getHost().toLowerCase(Locale.US);
            }
        } catch (Throwable ignored) {}

        if (host.isEmpty()) {
            // Fallback for malformed URLs with stray characters
            String noScheme = low.replaceFirst("^[a-z][a-z0-9+.-]*://", "");
            int slash = noScheme.indexOf('/');
            int q = noScheme.indexOf('?');
            int h = noScheme.indexOf('#');
            int end = noScheme.length();
            if (slash >= 0 && slash < end) end = slash;
            if (q >= 0 && q < end) end = q;
            if (h >= 0 && h < end) end = h;
            host = noScheme.substring(0, end);
            int at = host.lastIndexOf('@');
            if (at >= 0) host = host.substring(at + 1);
            int colon = host.indexOf(':');
            if (colon >= 0) host = host.substring(0, colon);
        }

        // Strip trailing dot(s)
        while (host.endsWith(".")) host = host.substring(0, host.length() - 1);

        for (String blocked : YOUTUBE_HOSTS) {
            if (host.equals(blocked) || host.endsWith("." + blocked)) {
                return true;
            }
        }
        return false;
    }

    // -------------------- URL Resolution --------------------

    public static String resolveUrl(String baseUrl, String relativeOrAbs) {
        if (relativeOrAbs == null) return "";
        String t = relativeOrAbs.trim().replace("&amp;", "&");
        if (t.isEmpty()) return "";
        if (t.startsWith("http://") || t.startsWith("https://")) return t;
        if (t.startsWith("//")) {
            String scheme = (baseUrl != null && baseUrl.toLowerCase(Locale.US).startsWith("http://")) ? "http:" : "https:";
            return scheme + t;
        }
        if (baseUrl == null || baseUrl.isEmpty()) return t;
        try {
            return new URL(new URL(baseUrl), t).toString();
        } catch (Throwable ignored) {
            return t;
        }
    }

    // -------------------- HLS Models & Parsers --------------------

    public static final class HlsKey {
        public final String method;
        public final String uri;
        public final String ivHex; // nullable; explicit 0x... IV from playlist

        public HlsKey(String method, String uri, String ivHex) {
            this.method = method != null ? method.toUpperCase(Locale.US) : "NONE";
            this.uri = uri != null ? uri : "";
            this.ivHex = ivHex;
        }

        public boolean isAes128() {
            return "AES-128".equals(method) && !uri.isEmpty();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof HlsKey)) return false;
            HlsKey other = (HlsKey) o;
            return method.equals(other.method)
                && uri.equals(other.uri)
                && (ivHex == null ? other.ivHex == null : ivHex.equalsIgnoreCase(other.ivHex));
        }

        @Override
        public int hashCode() {
            int r = method.hashCode();
            r = 31 * r + uri.hashCode();
            r = 31 * r + (ivHex == null ? 0 : ivHex.toLowerCase(Locale.US).hashCode());
            return r;
        }
    }

    public static final class HlsInitMap {
        public final String url;
        public final long byteRangeStart;
        public final long byteRangeLength; // -1 if full resource
        public final HlsKey key;

        public HlsInitMap(String url, long byteRangeStart, long byteRangeLength, HlsKey key) {
            this.url = url;
            this.byteRangeStart = byteRangeStart;
            this.byteRangeLength = byteRangeLength;
            this.key = key;
        }
    }

    public static final class HlsSegment {
        public final String url;
        public final long byteRangeStart;
        public final long byteRangeLength; // -1 if full resource
        public final long sequenceNumber;
        public final HlsKey key; // null if unencrypted
        public final int initMapIndex; // -1 if none

        public HlsSegment(String url, long byteRangeStart, long byteRangeLength,
                          long sequenceNumber, HlsKey key, int initMapIndex) {
            this.url = url;
            this.byteRangeStart = byteRangeStart;
            this.byteRangeLength = byteRangeLength;
            this.sequenceNumber = sequenceNumber;
            this.key = key;
            this.initMapIndex = initMapIndex;
        }
    }

    public static final class HlsMediaPlaylist {
        public final List<HlsInitMap> initMaps;
        public final List<HlsSegment> segments;
        public final boolean isFmp4;
        public final boolean isLive;
        public final boolean hasUnsupportedDrm;
        public final boolean truncated;
        public final String errorReason;

        public HlsMediaPlaylist(List<HlsInitMap> initMaps, List<HlsSegment> segments,
                                boolean isFmp4, boolean isLive, boolean hasUnsupportedDrm,
                                boolean truncated, String errorReason) {
            this.initMaps = initMaps;
            this.segments = segments;
            this.isFmp4 = isFmp4;
            this.isLive = isLive;
            this.hasUnsupportedDrm = hasUnsupportedDrm;
            this.truncated = truncated;
            this.errorReason = errorReason != null ? errorReason : "";
        }
    }

    public static final class HlsAudioTrack {
        public final String groupId;
        public final String name;
        public final String language;
        public final String uri;
        public final boolean isDefault;
        public final boolean isAutoSelect;

        public HlsAudioTrack(String groupId, String name, String language, String uri,
                             boolean isDefault, boolean isAutoSelect) {
            this.groupId = groupId != null ? groupId : "";
            this.name = name != null ? name : "";
            this.language = language != null ? language : "";
            this.uri = uri != null ? uri : "";
            this.isDefault = isDefault;
            this.isAutoSelect = isAutoSelect;
        }
    }

    public static final class HlsVariant {
        public final String label;
        public final String url;
        public final String audioUrl; // nullable/empty if muxed inside video stream
        public final long bandwidth;
        public final int height;
        public final int width;

        public HlsVariant(String label, String url, String audioUrl, long bandwidth, int width, int height) {
            this.label = label;
            this.url = url;
            this.audioUrl = audioUrl != null ? audioUrl : "";
            this.bandwidth = bandwidth;
            this.width = width;
            this.height = height;
        }
    }

    public static final class HlsMasterPlaylist {
        public final List<HlsVariant> variants;
        public final List<HlsAudioTrack> audioTracks;
        public final boolean isMaster;
        public final boolean hasUnsupportedDrm;

        public HlsMasterPlaylist(List<HlsVariant> variants, List<HlsAudioTrack> audioTracks,
                                 boolean isMaster, boolean hasUnsupportedDrm) {
            this.variants = variants;
            this.audioTracks = audioTracks;
            this.isMaster = isMaster;
            this.hasUnsupportedDrm = hasUnsupportedDrm;
        }
    }

    private static final Pattern PAT_ATTR = Pattern.compile("([A-Z0-9-]+)=(\"([^\"]*)\"|[^,\\s]*)");

    public static Map<String, String> parseHlsAttributes(String attrList) {
        Map<String, String> map = new LinkedHashMap<>();
        if (attrList == null || attrList.isEmpty()) return map;
        Matcher m = PAT_ATTR.matcher(attrList);
        while (m.find()) {
            String key = m.group(1).toUpperCase(Locale.US);
            String val = m.group(3) != null ? m.group(3) : m.group(2);
            map.put(key, val != null ? val.trim() : "");
        }
        return map;
    }

    private static boolean isUnsupportedHlsDrmKey(Map<String, String> attrs) {
        String method = attrs.getOrDefault("METHOD", "").toUpperCase(Locale.US);
        if (method.isEmpty() || "NONE".equals(method)) return false;
        if (!"AES-128".equals(method)) {
            // SAMPLE-AES, SAMPLE-AES-CTR, SAMPLE-AES-CBC, etc. -> DRM / unsupported
            return true;
        }
        String keyFmt = attrs.getOrDefault("KEYFORMAT", "").toLowerCase(Locale.US);
        if (!keyFmt.isEmpty() && !"identity".equals(keyFmt)) {
            // FairPlay (com.apple.streamingkeydelivery), Widevine, PlayReady, etc.
            return true;
        }
        String uri = attrs.getOrDefault("URI", "").toLowerCase(Locale.US);
        return uri.startsWith("skd://") || uri.startsWith("data:text/plain;base64,") && keyFmt.contains("widevine");
    }

    /**
     * Parses an HLS master playlist including #EXT-X-MEDIA:TYPE=AUDIO alternate audio
     * renditions and pairs each video variant with the best matching audio playlist URL.
     */
    public static HlsMasterPlaylist parseHlsMaster(String text, String baseUrl) {
        List<HlsVariant> variants = new ArrayList<>();
        List<HlsAudioTrack> audioTracks = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return new HlsMasterPlaylist(variants, audioTracks, false, false);
        }
        boolean isMaster = text.contains("#EXT-X-STREAM-INF");
        boolean hasUnsupportedDrm = false;
        String[] lines = text.split("\\r?\\n");

        // Pass 1: collect audio tracks and DRM check
        for (String raw : lines) {
            String t = raw.trim();
            if (t.startsWith("#EXT-X-SESSION-KEY:")) {
                Map<String, String> a = parseHlsAttributes(t.substring("#EXT-X-SESSION-KEY:".length()));
                if (isUnsupportedHlsDrmKey(a)) hasUnsupportedDrm = true;
            } else if (t.startsWith("#EXT-X-KEY:")) {
                Map<String, String> a = parseHlsAttributes(t.substring("#EXT-X-KEY:".length()));
                if (isUnsupportedHlsDrmKey(a)) hasUnsupportedDrm = true;
            } else if (t.startsWith("#EXT-X-MEDIA:")) {
                Map<String, String> a = parseHlsAttributes(t.substring("#EXT-X-MEDIA:".length()));
                if ("AUDIO".equalsIgnoreCase(a.get("TYPE"))) {
                    String uri = a.get("URI");
                    if (uri != null && !uri.isEmpty()) {
                        audioTracks.add(new HlsAudioTrack(
                            a.get("GROUP-ID"),
                            a.get("NAME"),
                            a.get("LANGUAGE"),
                            resolveUrl(baseUrl, uri),
                            "YES".equalsIgnoreCase(a.get("DEFAULT")),
                            "YES".equalsIgnoreCase(a.get("AUTOSELECT"))
                        ));
                    }
                }
            }
        }

        if (!isMaster) {
            return new HlsMasterPlaylist(variants, audioTracks, false, hasUnsupportedDrm);
        }

        // Pass 2: collect video variants paired with audio group playlist if present
        long curBw = 0L;
        int curW = 0, curH = 0;
        String curAudioGroup = "";
        boolean expectUri = false;

        for (String raw : lines) {
            String t = raw.trim();
            if (t.startsWith("#EXT-X-STREAM-INF:")) {
                Map<String, String> a = parseHlsAttributes(t.substring("#EXT-X-STREAM-INF:".length()));
                curBw = 0L;
                curW = 0;
                curH = 0;
                curAudioGroup = a.getOrDefault("AUDIO", "");
                try {
                    String bwStr = a.get("BANDWIDTH");
                    if (bwStr == null || bwStr.isEmpty()) bwStr = a.get("AVERAGE-BANDWIDTH");
                    if (bwStr != null && !bwStr.isEmpty()) curBw = Long.parseLong(bwStr);
                } catch (Throwable ignored) {}
                String res = a.get("RESOLUTION");
                if (res != null && res.contains("x")) {
                    try {
                        String[] parts = res.toLowerCase(Locale.US).split("x");
                        curW = Integer.parseInt(parts[0].trim());
                        curH = Integer.parseInt(parts[1].trim());
                    } catch (Throwable ignored) {}
                }
                expectUri = true;
            } else if (expectUri && !t.isEmpty() && !t.startsWith("#")) {
                expectUri = false;
                String vUrl = resolveUrl(baseUrl, t);
                String audUrl = pickBestAudioForGroup(audioTracks, curAudioGroup);
                int shortSide = (curW > 0 && curH > 0) ? Math.min(curW, curH) : curH;
                String label;
                if (shortSide > 0) {
                    label = shortSide + "p" + (curBw > 0 ? (" (" + Math.max(1L, curBw / 1000L) + " kbps)") : "");
                } else if (curBw > 0) {
                    label = Math.max(1L, curBw / 1000L) + " kbps";
                } else {
                    label = "HLS Auto";
                }
                variants.add(new HlsVariant(label, vUrl, audUrl, curBw, curW, shortSide));
            }
        }

        Collections.sort(variants, new Comparator<HlsVariant>() {
            @Override
            public int compare(HlsVariant a, HlsVariant b) {
                if (a.height != b.height) return Integer.compare(b.height, a.height);
                return Long.compare(b.bandwidth, a.bandwidth);
            }
        });

        return new HlsMasterPlaylist(variants, audioTracks, true, hasUnsupportedDrm);
    }

    private static String pickBestAudioForGroup(List<HlsAudioTrack> tracks, String groupId) {
        if (tracks.isEmpty() || groupId == null || groupId.isEmpty()) return "";
        HlsAudioTrack fallback = null;
        HlsAudioTrack autoSel = null;
        for (HlsAudioTrack tr : tracks) {
            if (!groupId.equals(tr.groupId)) continue;
            if (tr.isDefault) return tr.uri;
            if (autoSel == null && tr.isAutoSelect) autoSel = tr;
            if (fallback == null) fallback = tr;
        }
        if (autoSel != null) return autoSel.uri;
        return fallback != null ? fallback.uri : "";
    }

    /**
     * Parses an HLS media playlist with support for:
     * - Unencrypted MPEG-TS / fMP4
     * - Standard RFC 8216 AES-128 (#EXT-X-KEY:METHOD=AES-128) with explicit or sequence IV
     * - Key rotation mid-playlist
     * - #EXT-X-MAP (with optional BYTERANGE)
     * - #EXT-X-BYTERANGE per segment
     * - Strict DRM detection (SAMPLE-AES / Widevine / FairPlay / PlayReady -> hasUnsupportedDrm=true)
     */
    public static HlsMediaPlaylist parseHlsMediaPlaylist(String text, String baseUrl) {
        List<HlsInitMap> initMaps = new ArrayList<>();
        List<HlsSegment> segments = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return new HlsMediaPlaylist(initMaps, segments, false, false, false, false, "Empty playlist");
        }

        long mediaSeq = 0L;
        long segIndex = 0L;
        HlsKey currentKey = null;
        int currentMapIdx = -1;
        boolean hasEndList = false;
        boolean hasUnsupportedDrm = false;
        boolean isFmp4 = false;
        boolean truncated = false;

        long pendingRangeLen = -1L;
        long pendingRangeStart = -1L;
        String lastByteRangeUrl = "";
        long lastByteRangeEnd = 0L;

        String[] lines = text.split("\\r?\\n");
        for (String raw : lines) {
            String t = raw.trim();
            if (t.isEmpty()) continue;

            if (t.startsWith("#EXT-X-MEDIA-SEQUENCE:")) {
                try {
                    mediaSeq = Long.parseLong(t.substring("#EXT-X-MEDIA-SEQUENCE:".length()).trim());
                } catch (Throwable ignored) {}
            } else if (t.equals("#EXT-X-ENDLIST")) {
                hasEndList = true;
            } else if (t.startsWith("#EXT-X-KEY:")) {
                Map<String, String> a = parseHlsAttributes(t.substring("#EXT-X-KEY:".length()));
                if (isUnsupportedHlsDrmKey(a)) {
                    hasUnsupportedDrm = true;
                    return new HlsMediaPlaylist(initMaps, segments, isFmp4, !hasEndList, true, false,
                        "DRM-protected stream (SAMPLE-AES/FairPlay/Widevine) cannot be downloaded");
                }
                String method = a.getOrDefault("METHOD", "NONE").toUpperCase(Locale.US);
                if ("NONE".equals(method)) {
                    currentKey = null;
                } else if ("AES-128".equals(method)) {
                    String keyUri = resolveUrl(baseUrl, a.get("URI"));
                    String ivHex = a.get("IV");
                    currentKey = new HlsKey("AES-128", keyUri, ivHex);
                }
            } else if (t.startsWith("#EXT-X-MAP:")) {
                Map<String, String> a = parseHlsAttributes(t.substring("#EXT-X-MAP:".length()));
                String mapUri = a.get("URI");
                if (mapUri != null && !mapUri.isEmpty()) {
                    long rStart = 0L;
                    long rLen = -1L;
                    String br = a.get("BYTERANGE");
                    if (br != null && !br.isEmpty()) {
                        long[] parsed = parseByteRange(br, 0L);
                        rLen = parsed[0];
                        rStart = parsed[1];
                    }
                    initMaps.add(new HlsInitMap(resolveUrl(baseUrl, mapUri), rStart, rLen, currentKey));
                    currentMapIdx = initMaps.size() - 1;
                    isFmp4 = true;
                }
            } else if (t.startsWith("#EXT-X-BYTERANGE:")) {
                String br = t.substring("#EXT-X-BYTERANGE:".length()).trim();
                long[] parsed = parseByteRange(br, -1L);
                pendingRangeLen = parsed[0];
                pendingRangeStart = parsed[1];
            } else if (!t.startsWith("#")) {
                if (segments.size() >= MAX_SEGMENTS) {
                    truncated = true;
                    break;
                }
                String segUrl = resolveUrl(baseUrl, t);
                long rStart = 0L;
                long rLen = -1L;
                if (pendingRangeLen > 0) {
                    rLen = pendingRangeLen;
                    if (pendingRangeStart >= 0) {
                        rStart = pendingRangeStart;
                    } else if (segUrl.equals(lastByteRangeUrl)) {
                        rStart = lastByteRangeEnd;
                    } else {
                        rStart = 0L;
                    }
                    lastByteRangeUrl = segUrl;
                    lastByteRangeEnd = rStart + rLen;
                    pendingRangeLen = -1L;
                    pendingRangeStart = -1L;
                }
                if (!isFmp4) {
                    String lowSeg = segUrl.toLowerCase(Locale.US);
                    if (lowSeg.contains(".m4s") || lowSeg.contains(".mp4") || lowSeg.contains(".cmfv") || lowSeg.contains(".cmfa")) {
                        isFmp4 = true;
                    }
                }
                segments.add(new HlsSegment(segUrl, rStart, rLen, mediaSeq + segIndex, currentKey, currentMapIdx));
                segIndex++;
            }
        }

        return new HlsMediaPlaylist(initMaps, segments, isFmp4, !hasEndList, hasUnsupportedDrm, truncated, "");
    }

    private static long[] parseByteRange(String raw, long defaultStart) {
        long len = -1L;
        long start = defaultStart;
        try {
            String s = raw.trim().replace("\"", "");
            int at = s.indexOf('@');
            if (at >= 0) {
                len = Long.parseLong(s.substring(0, at).trim());
                start = Long.parseLong(s.substring(at + 1).trim());
            } else {
                len = Long.parseLong(s);
            }
        } catch (Throwable ignored) {}
        return new long[]{ len, start };
    }

    // -------------------- Standard HLS AES-128 Decryption --------------------

    public static byte[] computeSequenceIv(long sequenceNumber) {
        byte[] iv = new byte[16];
        long v = sequenceNumber;
        for (int i = 15; i >= 8; i--) {
            iv[i] = (byte) (v & 0xFFL);
            v >>>= 8;
        }
        return iv;
    }

    public static byte[] parseHexIv(String ivAttr) {
        if (ivAttr == null) return null;
        String hex = ivAttr.trim();
        if (hex.startsWith("0x") || hex.startsWith("0X")) hex = hex.substring(2);
        if (hex.isEmpty() || !hex.matches("[0-9a-fA-F]+")) return null;
        // Left-pad to 32 hex chars (16 bytes)
        while (hex.length() < 32) hex = "0" + hex;
        if (hex.length() > 32) hex = hex.substring(hex.length() - 32);
        byte[] out = new byte[16];
        for (int i = 0; i < 16; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            out[i] = (byte) ((hi << 4) + lo);
        }
        return out;
    }

    public static byte[] decryptAes128Cbc(byte[] cipherData, byte[] keyBytes, byte[] ivBytes) throws Exception {
        if (cipherData == null || cipherData.length == 0) return new byte[0];
        if (keyBytes == null || keyBytes.length != 16) {
            throw new IllegalArgumentException("AES-128 key must be 16 bytes");
        }
        byte[] iv = (ivBytes != null && ivBytes.length == 16) ? ivBytes : new byte[16];
        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            return cipher.doFinal(cipherData);
        } catch (javax.crypto.BadPaddingException e) {
            // Some servers return PKCS7/zero-padded segments aligned to 16 bytes
            if (cipherData.length % 16 == 0) {
                Cipher cipherNoPad = Cipher.getInstance("AES/CBC/NoPadding");
                cipherNoPad.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
                return cipherNoPad.doFinal(cipherData);
            }
            throw e;
        }
    }

    // -------------------- DASH MPD Parser --------------------

    public static final class DashRepresentation {
        public final String id;
        public final boolean isAudio;
        public final String mimeType;
        public final String codecs;
        public final int width;
        public final int height;
        public final long bandwidth;
        public final boolean isSegmented;
        public final String directBaseUrl;    // populated when !isSegmented
        public final String initUrl;          // populated when isSegmented
        public final List<String> segmentUrls; // populated when isSegmented
        public final boolean truncated;

        public DashRepresentation(String id, boolean isAudio, String mimeType, String codecs,
                                  int width, int height, long bandwidth, boolean isSegmented,
                                  String directBaseUrl, String initUrl, List<String> segmentUrls,
                                  boolean truncated) {
            this.id = id != null ? id : "";
            this.isAudio = isAudio;
            this.mimeType = mimeType != null ? mimeType : "";
            this.codecs = codecs != null ? codecs : "";
            this.width = width;
            this.height = height;
            this.bandwidth = bandwidth;
            this.isSegmented = isSegmented;
            this.directBaseUrl = directBaseUrl != null ? directBaseUrl : "";
            this.initUrl = initUrl != null ? initUrl : "";
            this.segmentUrls = segmentUrls != null ? segmentUrls : Collections.<String>emptyList();
            this.truncated = truncated;
        }

        public String getQualityLabel() {
            if (isAudio) {
                return bandwidth > 0 ? ("Audio " + Math.max(1L, bandwidth / 1000L) + " kbps") : "Original Audio";
            }
            int shortSide = (width > 0 && height > 0) ? Math.min(width, height) : height;
            if (shortSide > 0) return shortSide + "p";
            if (bandwidth > 0) return Math.max(1L, bandwidth / 1000L) + " kbps";
            return "DASH Video";
        }
    }

    public static final class DashManifest {
        public final List<DashRepresentation> videos;
        public final List<DashRepresentation> audios;
        public final double durationSeconds;
        public final boolean hasDrm;

        public DashManifest(List<DashRepresentation> videos, List<DashRepresentation> audios,
                            double durationSeconds, boolean hasDrm) {
            this.videos = videos;
            this.audios = audios;
            this.durationSeconds = durationSeconds;
            this.hasDrm = hasDrm;
        }
    }

    private static final Pattern PAT_MPD_DRM = Pattern.compile(
        "<(?:[a-zA-Z0-9_]+:)?ContentProtection\\b([^>]*)(?:>|/>)",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PAT_XML_ATTR = Pattern.compile(
        "([a-zA-Z0-9_:-]+)\\s*=\\s*[\"']([^\"']*)[\"']"
    );
    private static final Pattern PAT_BASE_URL_DIRECT = Pattern.compile(
        "<BaseURL\\b[^>]*>([^<]+)</BaseURL>",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PAT_PERIOD = Pattern.compile(
        "<Period\\b([^>]*)>([\\s\\S]*?)</Period>",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PAT_ADAPTATION = Pattern.compile(
        "<AdaptationSet\\b([^>]*)>([\\s\\S]*?)</AdaptationSet>",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PAT_REP = Pattern.compile(
        "<Representation\\b([^>]*)>([\\s\\S]*?)</Representation>",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PAT_REP_SELF = Pattern.compile(
        "<Representation\\b([^>]*)/>",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PAT_SEG_TEMPLATE_BLOCK = Pattern.compile(
        "<SegmentTemplate\\b([^>]*)(?:>([\\s\\S]*?)</SegmentTemplate>|/>)",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PAT_SEG_LIST_BLOCK = Pattern.compile(
        "<SegmentList\\b([^>]*)>([\\s\\S]*?)</SegmentList>",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PAT_TIMELINE_S = Pattern.compile(
        "<S\\b([^>]*)/?>",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PAT_SEG_URL = Pattern.compile(
        "<SegmentURL\\b([^>]*)/?>",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PAT_INIT_TAG = Pattern.compile(
        "<Initialization\\b([^>]*)/?>",
        Pattern.CASE_INSENSITIVE
    );

    public static double parseIso8601Duration(String iso) {
        if (iso == null || iso.isEmpty()) return 0.0;
        Matcher m = Pattern.compile(
            "^P(?:(\\d+)D)?(?:T(?:(\\d+)H)?(?:(\\d+)M)?(?:([0-9.]+)S)?)?$",
            Pattern.CASE_INSENSITIVE
        ).matcher(iso.trim());
        if (!m.find()) return 0.0;
        double days = m.group(1) != null ? Double.parseDouble(m.group(1)) : 0.0;
        double hrs = m.group(2) != null ? Double.parseDouble(m.group(2)) : 0.0;
        double mins = m.group(3) != null ? Double.parseDouble(m.group(3)) : 0.0;
        double secs = m.group(4) != null ? Double.parseDouble(m.group(4)) : 0.0;
        return days * 86400.0 + hrs * 3600.0 + mins * 60.0 + secs;
    }

    private static Map<String, String> parseXmlAttrs(String attrStr) {
        Map<String, String> out = new LinkedHashMap<>();
        if (attrStr == null || attrStr.isEmpty()) return out;
        Matcher m = PAT_XML_ATTR.matcher(attrStr);
        while (m.find()) {
            out.put(m.group(1).toLowerCase(Locale.US), m.group(2).replace("&amp;", "&").trim());
        }
        return out;
    }

    private static boolean hasDrmContentProtection(String xmlFragment) {
        if (xmlFragment == null || xmlFragment.isEmpty()) return false;
        Matcher m = PAT_MPD_DRM.matcher(xmlFragment);
        while (m.find()) {
            String attrs = m.group(1).toLowerCase(Locale.US);
            // Widevine, PlayReady, FairPlay, ClearKey, or CENC/CBCS mp4protection
            if (attrs.contains("edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")
                || attrs.contains("9a04f079-9840-4286-ab92-e65be0885f95")
                || attrs.contains("94ce86fb-07ff-4f43-adb8-93d2fa968ca2")
                || attrs.contains("e2719d58-a985-b3c9-781a-b030af78d30e")
                || attrs.contains("mp4protection:2011")
                || attrs.contains("cenc")
                || attrs.contains("cbcs")
                || attrs.contains("widevine")
                || attrs.contains("playready")
                || attrs.contains("fairplay")) {
                return true;
            }
        }
        return false;
    }

    private static String extractDirectChildBaseUrl(String xmlBody, String parentBaseUrl) {
        if (xmlBody == null || xmlBody.isEmpty()) return parentBaseUrl;
        // Look only before the first <Period, <AdaptationSet, or <Representation so we don't grab a child's BaseURL
        int cut = xmlBody.length();
        for (String tag : new String[]{"<Period", "<AdaptationSet", "<Representation"}) {
            int idx = indexOfIgnoreCase(xmlBody, tag);
            if (idx >= 0 && idx < cut) cut = idx;
        }
        String head = xmlBody.substring(0, cut);
        Matcher bm = PAT_BASE_URL_DIRECT.matcher(head);
        if (bm.find()) {
            return resolveUrl(parentBaseUrl, bm.group(1));
        }
        return parentBaseUrl;
    }

    private static int indexOfIgnoreCase(String hay, String needle) {
        return hay.toLowerCase(Locale.US).indexOf(needle.toLowerCase(Locale.US));
    }

    private static String extractDirectChildTemplate(String xmlBody, Pattern blockPat, String stopTag) {
        if (xmlBody == null || xmlBody.isEmpty()) return null;
        int cut = xmlBody.length();
        if (stopTag != null) {
            int idx = indexOfIgnoreCase(xmlBody, stopTag);
            if (idx >= 0 && idx < cut) cut = idx;
        }
        String head = xmlBody.substring(0, cut);
        Matcher m = blockPat.matcher(head);
        if (m.find()) return m.group(0);
        return null;
    }

    public static DashManifest parseDashMpd(String mpdXml, String manifestUrl) {
        List<DashRepresentation> videos = new ArrayList<>();
        List<DashRepresentation> audios = new ArrayList<>();
        if (mpdXml == null || mpdXml.isEmpty()) {
            return new DashManifest(videos, audios, 0.0, false);
        }
        String xml = SmartVideoExtractHelper.decodeEscapedText(mpdXml);
        if (!xml.toLowerCase(Locale.US).contains("<representation")) {
            return new DashManifest(videos, audios, 0.0, false);
        }

        double mpdDur = 0.0;
        Matcher mpdTag = Pattern.compile("<MPD\\b([^>]*)>", Pattern.CASE_INSENSITIVE).matcher(xml);
        if (mpdTag.find()) {
            Map<String, String> mpdAttrs = parseXmlAttrs(mpdTag.group(1));
            mpdDur = parseIso8601Duration(mpdAttrs.get("mediapresentationduration"));
        }

        String mpdBase = extractDirectChildBaseUrl(xml, manifestUrl);
        boolean anyDrm = false;

        List<String[]> periods = new ArrayList<>();
        Matcher pm = PAT_PERIOD.matcher(xml);
        while (pm.find()) {
            periods.add(new String[]{ pm.group(1), pm.group(2) });
        }
        if (periods.isEmpty()) {
            // Partial MPD snippet embedded in JSON without <Period> wrapper
            periods.add(new String[]{ "", xml });
        }

        for (String[] p : periods) {
            Map<String, String> pAttrs = parseXmlAttrs(p[0]);
            double periodDur = parseIso8601Duration(pAttrs.get("duration"));
            double dur = periodDur > 0 ? periodDur : mpdDur;
            String pBase = extractDirectChildBaseUrl(p[1], mpdBase);
            String pSegTmpl = extractDirectChildTemplate(p[1], PAT_SEG_TEMPLATE_BLOCK, "<AdaptationSet");

            Matcher am = PAT_ADAPTATION.matcher(p[1]);
            boolean foundAdapt = false;
            while (am.find()) {
                foundAdapt = true;
                String aAttrStr = am.group(1);
                String aBody = am.group(2);
                if (hasDrmContentProtection(aBody)) {
                    anyDrm = true;
                    continue;
                }
                Map<String, String> aAttrs = parseXmlAttrs(aAttrStr);
                String aBase = extractDirectChildBaseUrl(aBody, pBase);
                String aSegTmpl = extractDirectChildTemplate(aBody, PAT_SEG_TEMPLATE_BLOCK, "<Representation");
                if (aSegTmpl == null) aSegTmpl = pSegTmpl;
                String aSegList = extractDirectChildTemplate(aBody, PAT_SEG_LIST_BLOCK, "<Representation");

                parseRepsInBody(aBody, aAttrs, aBase, aSegTmpl, aSegList, dur, videos, audios,
                    new boolean[]{ false }, anyDrm);
            }

            if (!foundAdapt) {
                boolean[] drmFlag = new boolean[]{ false };
                parseRepsInBody(p[1], Collections.<String, String>emptyMap(), pBase, pSegTmpl, null, dur, videos, audios, drmFlag, anyDrm);
                if (drmFlag[0]) anyDrm = true;
            }
        }

        Collections.sort(videos, new Comparator<DashRepresentation>() {
            @Override
            public int compare(DashRepresentation a, DashRepresentation b) {
                int ah = (a.width > 0 && a.height > 0) ? Math.min(a.width, a.height) : a.height;
                int bh = (b.width > 0 && b.height > 0) ? Math.min(b.width, b.height) : b.height;
                if (ah != bh) return Integer.compare(bh, ah);
                return Long.compare(b.bandwidth, a.bandwidth);
            }
        });
        Collections.sort(audios, new Comparator<DashRepresentation>() {
            @Override
            public int compare(DashRepresentation a, DashRepresentation b) {
                // Prefer AAC/mp4a for best Android MediaMuxer MP4 compatibility
                boolean aMp4a = a.codecs.toLowerCase(Locale.US).contains("mp4a");
                boolean bMp4a = b.codecs.toLowerCase(Locale.US).contains("mp4a");
                if (aMp4a != bMp4a) return aMp4a ? -1 : 1;
                return Long.compare(b.bandwidth, a.bandwidth);
            }
        });

        return new DashManifest(videos, audios, mpdDur, anyDrm);
    }

    private static void parseRepsInBody(String body, Map<String, String> parentAttrs, String parentBase,
                                        String parentSegTmpl, String parentSegList, double durSeconds,
                                        List<DashRepresentation> videos, List<DashRepresentation> audios,
                                        boolean[] drmFlag, boolean ignoredParentDrm) {
        Matcher rm = PAT_REP.matcher(body);
        while (rm.find()) {
            String rAttrStr = rm.group(1);
            String rBody = rm.group(2);
            if (hasDrmContentProtection(rBody)) {
                drmFlag[0] = true;
                continue;
            }
            addDashRepresentation(rAttrStr, rBody, parentAttrs, parentBase, parentSegTmpl, parentSegList, durSeconds, videos, audios);
        }
        // Self-closing <Representation .../> inheriting parent SegmentTemplate
        Matcher rsm = PAT_REP_SELF.matcher(body);
        while (rsm.find()) {
            addDashRepresentation(rsm.group(1), "", parentAttrs, parentBase, parentSegTmpl, parentSegList, durSeconds, videos, audios);
        }
    }

    private static void addDashRepresentation(String rAttrStr, String rBody, Map<String, String> parentAttrs,
                                              String parentBase, String parentSegTmpl, String parentSegList,
                                              double durSeconds,
                                              List<DashRepresentation> videos, List<DashRepresentation> audios) {
        Map<String, String> rAttrs = parseXmlAttrs(rAttrStr);
        String id = rAttrs.getOrDefault("id", "");
        String mime = rAttrs.getOrDefault("mimetype", parentAttrs.getOrDefault("mimetype", ""));
        String codecs = rAttrs.getOrDefault("codecs", parentAttrs.getOrDefault("codecs", ""));
        String contentType = rAttrs.getOrDefault("contenttype", parentAttrs.getOrDefault("contenttype", ""));
        int width = parseIntSafe(rAttrs.getOrDefault("width", parentAttrs.getOrDefault("width", "0")));
        int height = parseIntSafe(rAttrs.getOrDefault("height", parentAttrs.getOrDefault("height", "0")));
        long bandwidth = parseLongSafe(rAttrs.getOrDefault("bandwidth", parentAttrs.getOrDefault("bandwidth", "0")));

        String lowMime = mime.toLowerCase(Locale.US);
        String lowCodecs = codecs.toLowerCase(Locale.US);
        String lowCt = contentType.toLowerCase(Locale.US);
        boolean isAudio = lowMime.startsWith("audio/") || "audio".equals(lowCt)
            || (lowCodecs.contains("mp4a") && !lowMime.startsWith("video/"))
            || (lowCodecs.contains("opus") && !lowMime.startsWith("video/"))
            || (lowCodecs.contains("vorbis") && !lowMime.startsWith("video/"));

        String rBase = parentBase;
        Matcher bm = PAT_BASE_URL_DIRECT.matcher(rBody);
        boolean hasOwnBaseUrl = false;
        if (bm.find()) {
            rBase = resolveUrl(parentBase, bm.group(1));
            hasOwnBaseUrl = true;
        }

        // 1. Check SegmentTemplate (representation overrides parent)
        String segTmpl = extractDirectChildTemplate(rBody, PAT_SEG_TEMPLATE_BLOCK, null);
        if (segTmpl == null) segTmpl = parentSegTmpl;
        if (segTmpl != null) {
            DashRepresentation rep = expandSegmentTemplate(segTmpl, parentSegTmpl, id, isAudio, mime, codecs,
                width, height, bandwidth, rBase, durSeconds);
            if (rep != null) {
                if (isAudio) audios.add(rep);
                else videos.add(rep);
                return;
            }
        }

        // 2. Check SegmentList
        String segList = extractDirectChildTemplate(rBody, PAT_SEG_LIST_BLOCK, null);
        if (segList == null) segList = parentSegList;
        if (segList != null) {
            DashRepresentation rep = expandSegmentList(segList, id, isAudio, mime, codecs,
                width, height, bandwidth, rBase);
            if (rep != null) {
                if (isAudio) audios.add(rep);
                else videos.add(rep);
                return;
            }
        }

        // 3. Direct BaseURL representation
        if (hasOwnBaseUrl && rBase != null && rBase.startsWith("http")) {
            DashRepresentation rep = new DashRepresentation(id, isAudio, mime, codecs, width, height, bandwidth,
                false, rBase, "", Collections.<String>emptyList(), false);
            if (isAudio) audios.add(rep);
            else videos.add(rep);
        }
    }

    private static DashRepresentation expandSegmentTemplate(String tmplXml, String fallbackTmplXml,
                                                            String repId, boolean isAudio, String mime, String codecs,
                                                            int width, int height, long bandwidth,
                                                            String baseUrl, double durSeconds) {
        Map<String, String> attrs = new LinkedHashMap<>();
        String body = "";
        if (fallbackTmplXml != null && !fallbackTmplXml.equals(tmplXml)) {
            Matcher fm = PAT_SEG_TEMPLATE_BLOCK.matcher(fallbackTmplXml);
            if (fm.find()) {
                attrs.putAll(parseXmlAttrs(fm.group(1)));
                if (fm.group(2) != null) body = fm.group(2);
            }
        }
        Matcher m = PAT_SEG_TEMPLATE_BLOCK.matcher(tmplXml);
        if (!m.find()) return null;
        attrs.putAll(parseXmlAttrs(m.group(1)));
        if (m.group(2) != null && !m.group(2).isEmpty()) body = m.group(2);

        String initTmpl = attrs.getOrDefault("initialization", "");
        String mediaTmpl = attrs.getOrDefault("media", "");
        if (mediaTmpl.isEmpty()) return null;

        long timescale = parseLongSafe(attrs.getOrDefault("timescale", "1"));
        if (timescale <= 0) timescale = 1L;
        long startNum = parseLongSafe(attrs.getOrDefault("startnumber", "1"));
        long segDur = parseLongSafe(attrs.getOrDefault("duration", "0"));

        String initUrl = initTmpl.isEmpty() ? "" : resolveUrl(baseUrl, applyDashVars(initTmpl, repId, bandwidth, startNum, 0L));
        List<String> segUrls = new ArrayList<>();
        boolean truncated = false;

        if (body.toLowerCase(Locale.US).contains("<segmenttimeline")) {
            long curTime = 0L;
            long curNum = startNum;
            Matcher sm = PAT_TIMELINE_S.matcher(body);
            while (sm.find() && segUrls.size() < MAX_SEGMENTS) {
                Map<String, String> sa = parseXmlAttrs(sm.group(1));
                if (sa.containsKey("t")) {
                    curTime = parseLongSafe(sa.get("t"));
                }
                long d = parseLongSafe(sa.get("d"));
                long r = sa.containsKey("r") ? parseLongSafe(sa.get("r")) : 0L;
                if (d <= 0) continue;
                long count;
                if (r < 0) {
                    if (durSeconds > 0) {
                        double totalTicks = durSeconds * timescale;
                        count = Math.max(1L, (long) Math.ceil((totalTicks - curTime) / (double) d));
                    } else {
                        count = 1L;
                    }
                } else {
                    count = r + 1L;
                }
                for (long k = 0; k < count; k++) {
                    if (segUrls.size() >= MAX_SEGMENTS) {
                        truncated = true;
                        break;
                    }
                    String rel = applyDashVars(mediaTmpl, repId, bandwidth, curNum, curTime);
                    segUrls.add(resolveUrl(baseUrl, rel));
                    curTime += d;
                    curNum++;
                }
            }
        } else if (segDur > 0 && durSeconds > 0) {
            long totalTicks = (long) Math.ceil(durSeconds * timescale);
            long count = Math.max(1L, (long) Math.ceil(totalTicks / (double) segDur));
            if (count > MAX_SEGMENTS) {
                count = MAX_SEGMENTS;
                truncated = true;
            }
            for (long i = 0; i < count; i++) {
                long num = startNum + i;
                long time = i * segDur;
                String rel = applyDashVars(mediaTmpl, repId, bandwidth, num, time);
                segUrls.add(resolveUrl(baseUrl, rel));
            }
        }

        if (segUrls.isEmpty()) return null;
        return new DashRepresentation(repId, isAudio, mime, codecs, width, height, bandwidth,
            true, "", initUrl, segUrls, truncated);
    }

    private static DashRepresentation expandSegmentList(String listXml, String repId, boolean isAudio,
                                                        String mime, String codecs, int width, int height,
                                                        long bandwidth, String baseUrl) {
        String initUrl = "";
        Matcher im = PAT_INIT_TAG.matcher(listXml);
        if (im.find()) {
            Map<String, String> ia = parseXmlAttrs(im.group(1));
            String src = ia.getOrDefault("sourceurl", "");
            if (!src.isEmpty()) initUrl = resolveUrl(baseUrl, src);
        }
        List<String> segUrls = new ArrayList<>();
        boolean truncated = false;
        Matcher um = PAT_SEG_URL.matcher(listXml);
        while (um.find()) {
            if (segUrls.size() >= MAX_SEGMENTS) {
                truncated = true;
                break;
            }
            Map<String, String> ua = parseXmlAttrs(um.group(1));
            String med = ua.getOrDefault("media", "");
            if (!med.isEmpty()) segUrls.add(resolveUrl(baseUrl, med));
        }
        if (segUrls.isEmpty()) return null;
        return new DashRepresentation(repId, isAudio, mime, codecs, width, height, bandwidth,
            true, "", initUrl, segUrls, truncated);
    }

    private static final Pattern PAT_DASH_VAR = Pattern.compile("\\$(RepresentationID|Bandwidth|Number|Time)(%0(\\d+)d)?\\$");

    public static String applyDashVars(String template, String repId, long bandwidth, long number, long time) {
        if (template == null || template.indexOf('$') < 0) return template != null ? template : "";
        String t = template.replace("$$", "\u0001");
        Matcher m = PAT_DASH_VAR.matcher(t);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String var = m.group(1);
            String widthStr = m.group(3);
            String repl;
            if ("RepresentationID".equals(var)) {
                repl = repId != null ? repId : "";
            } else {
                long numVal = "Bandwidth".equals(var) ? bandwidth : ("Number".equals(var) ? number : time);
                if (widthStr != null && !widthStr.isEmpty()) {
                    int w = parseIntSafe(widthStr);
                    repl = String.format(Locale.US, "%0" + Math.max(1, Math.min(20, w)) + "d", numVal);
                } else {
                    repl = String.valueOf(numVal);
                }
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(repl));
        }
        m.appendTail(sb);
        return sb.toString().replace("\u0001", "$");
    }

    private static int parseIntSafe(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Throwable ignored) { return 0; }
    }

    private static long parseLongSafe(String s) {
        try { return Long.parseLong(s.trim()); } catch (Throwable ignored) { return 0L; }
    }
}
