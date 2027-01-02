package com.smartbrowser.app;

import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java video URL extraction, preview filtering, and loose URL matching helpers
 * shared between live-tab inspection, static HTML/player-JSON parsing, and hidden WebView capture.
 */
public final class SmartVideoExtractHelper {

    private SmartVideoExtractHelper() {}

    public static final class Candidate {
        public final String url;
        public final String label;
        public final boolean isHls;
        public final int score;

        public Candidate(String url, String label, boolean isHls, int score) {
            this.url = url;
            this.label = label;
            this.isHls = isHls;
            this.score = score;
        }
    }

    private static final Pattern PAT_PREVIEW_KEY = Pattern.compile(
        "(?:trailer|preview|hover|teaser|sprite|flipbook|placeholder|thumbvid|videothumb|pthumb|mthumb|animated)",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_PREVIEW_ATTR = Pattern.compile(
        "(?:class|id|data-role|aria-label)\\s*=\\s*[\"'][^\"']{0,60}(?:trailer|preview|hover|teaser|flipbook|thumb)[^\"']*[\"']",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_RESOLUTION_PATH = Pattern.compile(
        "(?:^|[/_.-])(2160|1440|1080|720|540|480|360|240)p?(?:$|[/_.-])",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_HLS_KEY_STRING = Pattern.compile(
        "\"(?:hls_url|hlsUrl|hls_playlist|hlsPlaylist|hls_manifest|hlsManifest|hls|manifest_url|manifestUrl|playlist_url|playlistUrl|m3u8_url|m3u8Url|stream_url|streamUrl)\"\\s*:\\s*\"((?:https?:)?//[^\"]+|/[^\"]+\\.m3u8[^\"]*)\"",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_HLS_BLOCK_URL = Pattern.compile(
        "\"hls\"\\s*:\\s*\\{(?:[^{}]{0,220}|\\{[^{}]{0,220}\\}){0,2}\"(?:url|src|file|h264|hevc|av1|default)\"\\s*:\\s*(?:\\{[^{}]{0,200}\"url\"\\s*:\\s*)?\"((?:https?:)?//[^\"]+|/[^\"]+\\.m3u8[^\"]*)\"",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_QUALITY_MAP_URL = Pattern.compile(
        "\"(2160p?|1440p?|1080p?|720p?|540p?|480p?|360p?|240p?)\"\\s*:\\s*\"((?:https?:)?//[^\"]+)\"",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_QUALITY_OBJ_URL = Pattern.compile(
        "\\{[^{}]{0,280}\"(?:quality|label|res|resolution|height)\"\\s*:\\s*\"?(\\d{3,4}p?)\"?[^{}]{0,280}\"(?:url|src|file)\"\\s*:\\s*\"((?:https?:)?//[^\"]+)\"",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_URL_THEN_QUALITY_OBJ = Pattern.compile(
        "\\{[^{}]{0,280}\"(?:url|src|file)\"\\s*:\\s*\"((?:https?:)?//[^\"]+)\"[^{}]{0,280}\"(?:quality|label|res|resolution|height)\"\\s*:\\s*\"?(\\d{3,4}p?)\"?",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_GENERIC_MEDIA_KV = Pattern.compile(
        "\"(?:url|src|file|fallback|video_url|videoUrl|video_src|mp4_url|mp4Url|mp4_hd|mp4_sd|hd_url|sd_url|hd_src|sd_src|file_url|fileUrl|media_url|mediaUrl|download_url|downloadUrl|contentUrl|playAddr|downloadAddr|playable_url_quality_hd|playable_url|video_alt_url[0-9]*|video_(?:2160|1440|1080|720|540|480|360)p|quality_(?:2160|1440|1080|720|540|480|360)p|video_high|video_low)\"\\s*:\\s*\"((?:https?:)?//[^\"]+)\"",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_HTML_VIDEO_SOURCE = Pattern.compile(
        "<(?:video|source)\\b[^>]{0,600}?(?:src|data-src)=[\"']((?:https?:)?//[^\"']+|/[^\"']+\\.(?:mp4|m3u8|webm|m4v)(?:\\?[^\"']*)?)[\"']",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_HTML_HLS_SOURCE = Pattern.compile(
        "<source\\b(?=[^>]{0,600}type=[\"']application/(?:vnd\\.apple\\.mpegurl|x-mpegurl)[\"'])[^>]{0,600}?(?:src|data-src)=[\"']((?:https?:)?//[^\"']+)[\"']",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_MPD_KEY_STRING = Pattern.compile(
        "\"(?:mpd_url|mpdUrl|dash_url|dashUrl|dash_manifest_url|dashManifestUrl)\"\\s*:\\s*\"((?:https?:)?//[^\"]+)\"",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_RAW_MPD_URL = Pattern.compile(
        "(https?://[^\\s\"'<>\\\\]+\\.mpd(?:\\?[^\\s\"'<>\\\\]*)?)",
        Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAT_RAW_MEDIA_URL = Pattern.compile(
        "(https?://[^\\s\"'<>\\\\]+\\.(?:m3u8|mp4|webm|m4v)(?:\\?[^\\s\"'<>\\\\]*)?)",
        Pattern.CASE_INSENSITIVE
    );

    public static String stripTrackingParamsAndFragment(String url) {
        if (url == null) return "";
        String s = url.trim();
        int hash = s.indexOf('#');
        if (hash >= 0) s = s.substring(0, hash);
        try {
            s = s.replaceAll("([?&])bytestart=\\d+&?", "$1")
                 .replaceAll("([?&])byteend=\\d+&?", "$1")
                 .replaceAll("([?&])range=[0-9-]+&?", "$1")
                 .replaceAll("([?&])utm_[a-zA-Z0-9_]+=[^&]*&?", "$1")
                 .replaceAll("([?&])(?:fbclid|igshid|igsh|mc_cid|mc_eid|si)=[^&]*&?", "$1");
            while (s.endsWith("?") || s.endsWith("&")) s = s.substring(0, s.length() - 1);
            s = s.replace("?&", "?").replace("&&", "&");
        } catch (Throwable ignored) {}
        return s;
    }

    /**
     * Loose match between a pasted link (often with ?utm_source=...&utm_medium=... from Share)
     * and the active browser tab URL (often clean or http/https redirected).
     */
    public static boolean urlsMatchLoosely(String urlA, String urlB) {
        if (urlA == null || urlB == null) return false;
        String ca = canonicalCompareKey(urlA);
        String cb = canonicalCompareKey(urlB);
        if (ca.isEmpty() || cb.isEmpty()) return false;
        if (ca.equals(cb)) return true;
        int qa = ca.indexOf('?');
        int qb = cb.indexOf('?');
        String baseA = qa >= 0 ? ca.substring(0, qa) : ca;
        String baseB = qb >= 0 ? cb.substring(0, qb) : cb;
        return baseA.equals(baseB) && (qa < 0 || qb < 0);
    }

    private static String canonicalCompareKey(String url) {
        String clean = stripTrackingParamsAndFragment(url);
        if (clean.isEmpty()) return "";
        try {
            URI u = URI.create(clean);
            String host = u.getHost();
            if (host == null || host.isEmpty()) return clean;
            host = host.toLowerCase(Locale.US);
            if (host.startsWith("www.")) host = host.substring(4);
            String path = u.getPath();
            if (path == null || path.isEmpty()) path = "/";
            if (path.length() > 1 && path.endsWith("/")) path = path.substring(0, path.length() - 1);
            String q = u.getRawQuery();
            return host + path + (q != null && !q.isEmpty() ? ("?" + q) : "");
        } catch (Throwable ignored) {
            return clean.replaceFirst("(?i)^https?://(?:www\\.)?", "").replaceAll("/+$", "");
        }
    }

    public static boolean isPreviewOrTrailerUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return false;
        String low = rawUrl.toLowerCase(Locale.US);
        String path = low;
        int h = path.indexOf('#');
        if (h >= 0) path = path.substring(0, h);
        int q = path.indexOf('?');
        if (q >= 0) path = path.substring(0, q);

        if (path.contains("/preview") || path.contains("/previews/") || path.contains("_preview")
            || path.contains("-preview") || path.contains(".preview") || path.contains("preview.")
            || path.contains("preview_") || path.contains("videopreview") || path.contains("video_preview")
            || path.contains("hovervid") || path.contains("/hover/") || path.contains("_hover")
            || path.contains("-hover") || path.contains("/thumb") || path.contains("/thumbs/")
            || path.contains("thumbnail") || path.contains("thumbvid") || path.contains("mthumb")
            || path.contains("pthumb") || path.contains("videothumb")
            || path.contains("sprite") || path.contains("storyboard") || path.contains("flipbook")
            || path.contains("/teaser") || path.contains("_teaser") || path.contains("-teaser")
            || path.contains("teaser.") || path.contains("/trailer") || path.contains("/trailers/")
            || path.contains("_trailer") || path.contains("-trailer") || path.contains("/sample/")
            || path.contains("_sample.") || path.contains("sample_") || path.contains("/promo/")
            || path.contains("_promo.") || path.contains("/scrub") || path.contains("mini_preview")
            || path.contains("_mini.") || path.contains("_anim.") || path.contains("/animated/")
            || path.contains("_tpl") || path.contains("-tpl") || path.contains(".tpl.") || path.contains("/tpl/")
            || path.contains("_t.mp4") || path.contains("-t.mp4") || path.contains("/t.mp4")
            || path.contains("_t1.mp4") || path.contains("_t2.mp4")
            || path.contains("_pre.mp4") || path.contains("-pre.mp4") || path.contains("_p.mp4")) {
            return true;
        }
        if (low.contains("preview=1") || low.contains("preview=true") || low.contains("is_preview=1")
            || low.contains("trailer=1") || low.contains("type=preview") || low.contains("clip=preview")
            || low.contains("role=preview")) {
            return true;
        }
        return path.matches(".*[-_/.](96|120|144|160|180)p[-_/.].*");
    }

    /**
     * Checks immediate owning JSON property/enclosing container keys or HTML container attributes
     * right before {@code idx}, stopping across prior JSON property values so unrelated fields
     * like {@code "poster":"img.jpg","url":"vid.mp4"} never trigger false positives.
     */
    public static boolean isPreviewContextBeforeKey(String text, int idx) {
        if (text == null || idx <= 0) return false;
        int start = Math.max(0, idx - 220);
        String prefix = text.substring(start, idx);
        int gt = prefix.lastIndexOf('>');
        if (gt >= 0 && prefix.length() - gt <= 40) {
            int lt = prefix.lastIndexOf('<', gt);
            if (lt >= 0 && PAT_PREVIEW_ATTR.matcher(prefix.substring(lt, gt + 1)).find()) {
                return true;
            }
        }
        StringBuilder chain = new StringBuilder();
        int depth = 0;
        int maxDepth = 0;
        boolean skipSiblings = false;
        boolean inQuote = false;
        int minStart = Math.max(0, prefix.length() - 180);
        for (int p = prefix.length() - 1; p >= minStart; p--) {
            char c = prefix.charAt(p);
            if (c == '"' && (p == 0 || prefix.charAt(p - 1) != '\\')) {
                inQuote = !inQuote;
                if (!skipSiblings && depth >= maxDepth) chain.append(c);
                continue;
            }
            if (inQuote) {
                if (!skipSiblings && depth >= maxDepth) chain.append(c);
                continue;
            }
            if (c == ';') break;
            if (c == '}' || c == ']') {
                depth--;
            } else if (c == '{' || c == '[') {
                depth++;
                if (depth > maxDepth) {
                    maxDepth = depth;
                    skipSiblings = false;
                }
            } else if (c == ',' && depth == maxDepth) {
                skipSiblings = true;
                continue;
            }
            if (!skipSiblings && depth >= maxDepth) {
                chain.append(c);
            }
        }
        String ownerSlice = chain.reverse().toString();
        return PAT_PREVIEW_KEY.matcher(ownerSlice).find();
    }

    public static String decodeEscapedText(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String s = raw;
        if (s.indexOf('\\') >= 0) {
            s = s.replace("\\/", "/")
                 .replace("\\u0026", "&").replace("\\u002F", "/").replace("\\u002f", "/")
                 .replace("\\u003C", "<").replace("\\u003c", "<")
                 .replace("\\u003E", ">").replace("\\u003e", ">")
                 .replace("\\u0022", "\"").replace("\\u0027", "'")
                 .replace("\\u003D", "=").replace("\\u003d", "=")
                 .replace("\\\"", "\"");
        }
        if (s.indexOf('&') >= 0) {
            s = s.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"");
        }
        return s;
    }

    public static String resolveUrlAgainst(String rawCand, String basePageUrl) {
        if (rawCand == null) return "";
        String c = rawCand.trim();
        if (c.isEmpty()) return "";
        if (c.startsWith("//")) {
            String scheme = (basePageUrl != null && basePageUrl.startsWith("http://")) ? "http:" : "https:";
            c = scheme + c;
        } else if (!c.startsWith("http://") && !c.startsWith("https://")) {
            if (basePageUrl == null || !basePageUrl.startsWith("http")) return "";
            try {
                c = new URL(new URL(basePageUrl), c).toString();
            } catch (Throwable ignored) {
                return "";
            }
        }
        return stripTrackingParamsAndFragment(c);
    }

    private static boolean isExcludedNonVideoUrl(String cleanUrl) {
        if (cleanUrl == null || cleanUrl.length() < 12) return true;
        if (SmartStreamParserHelper.isBlockedYouTubeUrl(cleanUrl)) return true;
        String low = cleanUrl.toLowerCase(Locale.US);
        if (low.contains(".m4s") || low.contains("/init-") || low.contains("/init_")
            || low.contains("/seg-") || low.contains("/chunk-") || low.contains("/frag-")) return true;
        String path = low;
        int q = path.indexOf('?');
        if (q >= 0) path = path.substring(0, q);
        if (path.endsWith(".jpg") || path.endsWith(".jpeg") || path.endsWith(".png")
            || path.endsWith(".webp") || path.endsWith(".gif") || path.endsWith(".heic")
            || path.endsWith(".avif") || path.endsWith(".svg") || path.endsWith(".ico")
            || path.endsWith(".css") || path.endsWith(".js") || path.endsWith(".json")
            || path.endsWith(".vtt") || path.endsWith(".srt")) {
            return true;
        }
        return isPreviewOrTrailerUrl(cleanUrl);
    }

    private static String normalizeResLabel(String rawLabel, String url) {
        if (rawLabel != null && !rawLabel.isEmpty()) {
            Matcher dm = Pattern.compile("(\\d{3,4})\\s*p", Pattern.CASE_INSENSITIVE).matcher(rawLabel);
            if (dm.find()) return dm.group(1) + "p";
            if (rawLabel.matches("\\d{3,4}")) return rawLabel + "p";
        }
        if (url != null) {
            String path = url;
            int q = path.indexOf('?');
            if (q >= 0) path = path.substring(0, q);
            Matcher pm = PAT_RESOLUTION_PATH.matcher(path);
            if (pm.find()) return pm.group(1) + "p";
        }
        return "";
    }

    private static void putBest(Map<String, Candidate> map, String url, String label, boolean isHls, int score) {
        if (isExcludedNonVideoUrl(url)) return;
        Candidate prev = map.get(url);
        if (prev == null || score > prev.score || (prev.label.isEmpty() && !label.isEmpty())) {
            map.put(url, new Candidate(url, label, isHls, score));
        }
    }

    /**
     * Extract HLS (.m3u8) and real MP4 player streams from HTML, inline JSON configs
     * (e.g. window.initials / xplayerSettings / VideoObject / VideoJS / JWPlayer), or JS snapshots,
     * while ignoring trailer / preview / hover / thumbnail URLs.
     */
    public static List<Candidate> extractStructuredPlayerMedia(String rawText, String basePageUrl) {
        Map<String, Candidate> map = new LinkedHashMap<>();
        if (rawText == null || rawText.isEmpty()) return new ArrayList<>();
        String text = decodeEscapedText(rawText);

        Matcher hm = PAT_HLS_KEY_STRING.matcher(text);
        while (hm.find() && map.size() < 24) {
            if (isPreviewContextBeforeKey(text, hm.start())) continue;
            String u = resolveUrlAgainst(hm.group(1), basePageUrl);
            if (!u.isEmpty()) {
                boolean isHls = u.toLowerCase(Locale.US).contains(".m3u8") || u.toLowerCase(Locale.US).contains("hls");
                if (isHls) putBest(map, u, "HLS Stream", true, 92);
            }
        }

        Matcher hbm = PAT_HLS_BLOCK_URL.matcher(text);
        while (hbm.find() && map.size() < 24) {
            if (isPreviewContextBeforeKey(text, hbm.start())) continue;
            String u = resolveUrlAgainst(hbm.group(1), basePageUrl);
            if (!u.isEmpty()) putBest(map, u, "HLS Stream", true, 92);
        }

        Matcher qmm = PAT_QUALITY_MAP_URL.matcher(text);
        while (qmm.find() && map.size() < 28) {
            if (isPreviewContextBeforeKey(text, qmm.start())) continue;
            String u = resolveUrlAgainst(qmm.group(2), basePageUrl);
            if (u.isEmpty()) continue;
            boolean isHls = u.toLowerCase(Locale.US).contains(".m3u8");
            String low = u.toLowerCase(Locale.US);
            if (!isHls && !low.contains(".mp4") && !low.contains(".webm") && !low.contains(".m4v") && !low.contains("mime=video")) continue;
            String lbl = normalizeResLabel(qmm.group(1), u);
            putBest(map, u, lbl, isHls, isHls ? 92 : 84);
        }

        Matcher qom = PAT_QUALITY_OBJ_URL.matcher(text);
        while (qom.find() && map.size() < 28) {
            if (isPreviewContextBeforeKey(text, qom.start())) continue;
            String u = resolveUrlAgainst(qom.group(2), basePageUrl);
            if (u.isEmpty()) continue;
            boolean isHls = u.toLowerCase(Locale.US).contains(".m3u8");
            String low = u.toLowerCase(Locale.US);
            if (!isHls && !low.contains(".mp4") && !low.contains(".webm") && !low.contains(".m4v") && !low.contains("mime=video")) continue;
            String lbl = normalizeResLabel(qom.group(1), u);
            putBest(map, u, lbl, isHls, isHls ? 92 : 86);
        }

        Matcher uqm = PAT_URL_THEN_QUALITY_OBJ.matcher(text);
        while (uqm.find() && map.size() < 28) {
            if (isPreviewContextBeforeKey(text, uqm.start())) continue;
            String u = resolveUrlAgainst(uqm.group(1), basePageUrl);
            if (u.isEmpty()) continue;
            boolean isHls = u.toLowerCase(Locale.US).contains(".m3u8");
            String low = u.toLowerCase(Locale.US);
            if (!isHls && !low.contains(".mp4") && !low.contains(".webm") && !low.contains(".m4v") && !low.contains("mime=video")) continue;
            String lbl = normalizeResLabel(uqm.group(2), u);
            putBest(map, u, lbl, isHls, isHls ? 92 : 86);
        }

        Matcher gkv = PAT_GENERIC_MEDIA_KV.matcher(text);
        while (gkv.find() && map.size() < 32) {
            if (isPreviewContextBeforeKey(text, gkv.start())) continue;
            String u = resolveUrlAgainst(gkv.group(1), basePageUrl);
            if (u.isEmpty()) continue;
            String low = u.toLowerCase(Locale.US);
            boolean isHls = low.contains(".m3u8");
            boolean isVid = isHls || low.contains(".mp4") || low.contains(".webm") || low.contains(".m4v") || low.contains("mime=video");
            if (!isVid) continue;
            String lbl = normalizeResLabel("", u);
            putBest(map, u, lbl, isHls, isHls ? 90 : 72);
        }

        Matcher hvs = PAT_HTML_VIDEO_SOURCE.matcher(text);
        while (hvs.find() && map.size() < 36) {
            if (isPreviewContextBeforeKey(text, hvs.start())) continue;
            String u = resolveUrlAgainst(hvs.group(1), basePageUrl);
            if (u.isEmpty()) continue;
            String low = u.toLowerCase(Locale.US);
            boolean isHls = low.contains(".m3u8");
            boolean isVid = isHls || low.contains(".mp4") || low.contains(".webm") || low.contains(".m4v") || low.contains("mime=video");
            if (!isVid) continue;
            String lbl = normalizeResLabel("", u);
            putBest(map, u, lbl, isHls, isHls ? 90 : 70);
        }

        Matcher hhs = PAT_HTML_HLS_SOURCE.matcher(text);
        while (hhs.find() && map.size() < 40) {
            if (isPreviewContextBeforeKey(text, hhs.start())) continue;
            String u = resolveUrlAgainst(hhs.group(1), basePageUrl);
            if (!u.isEmpty()) putBest(map, u, "HLS Stream", true, 90);
        }

        Matcher rm = PAT_RAW_MEDIA_URL.matcher(text);
        while (rm.find() && map.size() < 44) {
            if (isPreviewContextBeforeKey(text, rm.start())) continue;
            String u = resolveUrlAgainst(rm.group(1), basePageUrl);
            if (u.isEmpty()) continue;
            String low = u.toLowerCase(Locale.US);
            boolean isHls = low.contains(".m3u8");
            String lbl = normalizeResLabel("", u);
            putBest(map, u, lbl, isHls, isHls ? 86 : 35);
        }

        return new ArrayList<>(map.values());
    }

    /**
     * Extract non-YouTube DASH (.mpd) manifest URLs from HTML or inline player JSON configs.
     */
    public static List<String> extractMpdManifestUrls(String rawText, String basePageUrl) {
        Map<String, Boolean> map = new LinkedHashMap<>();
        if (rawText == null || rawText.isEmpty()) return new ArrayList<>();
        String text = decodeEscapedText(rawText);

        Matcher m1 = PAT_MPD_KEY_STRING.matcher(text);
        while (m1.find() && map.size() < 12) {
            if (isPreviewContextBeforeKey(text, m1.start())) continue;
            String u = resolveUrlAgainst(m1.group(1), basePageUrl);
            if (!u.isEmpty() && !SmartStreamParserHelper.isBlockedYouTubeUrl(u)
                && u.toLowerCase(Locale.US).contains(".mpd")) {
                map.put(u, Boolean.TRUE);
            }
        }
        Matcher m2 = PAT_RAW_MPD_URL.matcher(text);
        while (m2.find() && map.size() < 12) {
            if (isPreviewContextBeforeKey(text, m2.start())) continue;
            String u = resolveUrlAgainst(m2.group(1), basePageUrl);
            if (!u.isEmpty() && !SmartStreamParserHelper.isBlockedYouTubeUrl(u)) {
                map.put(u, Boolean.TRUE);
            }
        }
        return new ArrayList<>(map.keySet());
    }

    /**
     * Checks whether a probed HTTP Content-Type indicates a non-media error/document body.
     * Audio MIME types (audio/mpeg, audio/mp4, etc.) are only rejected for VIDEO rows.
     */
    public static boolean isBadMediaContentType(String contentType, boolean isAudioRow) {
        if (contentType == null) return false;
        String ct = contentType.trim().toLowerCase(Locale.US);
        if (ct.isEmpty()) return false;
        int semi = ct.indexOf(';');
        if (semi >= 0) ct = ct.substring(0, semi).trim();
        if (ct.startsWith("image/") || ct.startsWith("text/")) return true;
        if (ct.equals("application/json") || ct.equals("application/xml")
            || ct.equals("application/xhtml+xml") || ct.equals("application/javascript")
            || ct.equals("application/x-javascript")) {
            return true;
        }
        return !isAudioRow && ct.startsWith("audio/");
    }

    /**
     * Shortens redundant "Full HD (1080p)" / "HD (720p)" / "SD (480p)" wrappers for the CTA button
     * without stripping closing parentheses from labels like "720p (No WM)", "4K (2160p)", or "2K (1440p)".
     */
    public static String formatShortQualityLabel(String rawLabel, boolean isAudio, String audioExt) {
        if (isAudio) return audioExt != null ? audioExt : "Audio";
        if (rawLabel == null) return "Video";
        String s = rawLabel.trim();
        if (s.isEmpty()) return "Video";
        String[] prefixes = { "Full HD (", "HD (", "SD (" };
        for (String p : prefixes) {
            if (s.startsWith(p) && s.endsWith(")") && s.length() > p.length() + 1) {
                return s.substring(p.length(), s.length() - 1).trim();
            }
        }
        return s;
    }
}
