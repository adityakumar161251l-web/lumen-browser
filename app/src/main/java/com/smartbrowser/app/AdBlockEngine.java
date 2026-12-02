package com.smartbrowser.app;

import android.net.Uri;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * High-performance Ad & Tracker Blocker (V35).
 * Uses O(1) dot-split suffix lookup instead of linear O(N) scanning across every network request,
 * and ensures cosmetic auto-skip intervals are cleanly cleared on disable or pagehide.
 */
public class AdBlockEngine {

    public enum BlockType {
        NONE,
        AD,
        TRACKER
    }

    private static final Set<String> AD_HOSTS = new HashSet<>(Arrays.asList(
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
        "adsrvr.org", "smartclip.net", "pub.network"
    ));

    private static final Set<String> TRACKER_HOSTS = new HashSet<>(Arrays.asList(
        "google-analytics.com", "googletagmanager.com", "stats.g.doubleclick.net",
        "connect.facebook.net", "pixel.facebook.com", "analytics.twitter.com",
        "scorecardresearch.com", "quantserve.com", "hotjar.com", "mixpanel.com",
        "segment.io", "segment.com", "amplitude.com", "clarity.ms",
        "bat.bing.com", "branch.io", "appsflyer.com", "adjust.com", "kochava.com",
        "newrelic.com", "bam.nr-data.net", "fullstory.com", "heapanalytics.com",
        "sentry.io", "bugsnag.com", "omtrdc.net", "demdex.net"
    ));

    /**
     * O(labels) HashSet lookup (typically 2-4 checks vs 60+ string allocations per request).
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

            if (blockTrackers && matchesSet(host, TRACKER_HOSTS)) {
                return BlockType.TRACKER;
            }
            if (blockAds) {
                if (matchesSet(host, AD_HOSTS)) return BlockType.AD;
                String lower = url.toLowerCase(Locale.ROOT);
                if (lower.contains("/pagead/") || lower.contains("/adsense/")
                    || lower.contains("ad_break") || lower.contains("/ptracking")
                    || lower.contains("/api/stats/ads")) {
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
            "ins.adsbygoogle,[id^='div-gpt-ad'],.taboola-widget,.OUTBRAIN,.mgbox," +
            "ytd-ad-slot-renderer,ytm-promoted-sparkles-web-renderer,ytm-promoted-video-renderer," +
            "ytm-companion-ad-renderer,.ad-showing .ytp-ad-overlay-container,.ytp-ad-module .ytp-ad-overlay-slot" +
            "{display:none!important;visibility:hidden!important;}";
        return "(function(){" +
            "var s=document.getElementById('lumen_ad_cosmetic');" +
            "if(!s){s=document.createElement('style');s.id='lumen_ad_cosmetic';s.textContent=\"" + css + "\";(document.head||document.documentElement).appendChild(s);}" +
            "if(!window.__lumenAdSkip){window.__lumenAdSkip=true;" +
            "if(window.__lumenAdSkipTimer){clearInterval(window.__lumenAdSkipTimer);}" +
            "window.__lumenAdSkipTimer=setInterval(function(){if(!window.__lumenAdSkip||document.hidden)return;" +
            "var skip=document.querySelector('.ytp-skip-ad-button,.ytp-ad-skip-button,.ytp-ad-skip-button-modern');" +
            "if(skip){try{skip.click();}catch(e){}}" +
            "var adPlayer=document.querySelector('.ad-showing video');" +
            "if(adPlayer&&isFinite(adPlayer.duration)&&adPlayer.duration>0){try{adPlayer.muted=true;adPlayer.currentTime=adPlayer.duration;}catch(e){}}" +
            "},850);" +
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
