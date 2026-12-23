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
        "adsrvr.org", "smartclip.net", "pub.network",
        "colombiaonline.com", "clmbtech.com", "ade.clmbtech.com", "popunder.net",
        "onclickads.net", "onclkds.com", "exosrv.com", "realsrv.com", "tsyndicate.com",
        "trafficjunky.net", "trafficfactory.biz", "adskeeper.com", "mgid.net",
        "outbrainimg.com", "taboola.net", "criteo.io", "c1exchange.com",
        "pubgalaxy.com", "ezoic.net", "ezojs.com", "mediavine.com", "adthrive.com",
        "raptive.com", "freestar.com", "nitropay.com", "snigelweb.com", "playwire.com",
        "kargo.com", "gumgum.com", "33across.com", "triplelift.com", "indexww.com",
        "sonobi.com", "sovrn.com", "lijit.com", "undertone.com", "connatix.com",
        "primis.tech", "anyclip.com", "adserver.adtech.de"
    ));

    private static final Set<String> TRACKER_HOSTS = new HashSet<>(Arrays.asList(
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
            "ins.adsbygoogle,[id^='div-gpt-ad'],[id*='google_ads_iframe'],.taboola-widget,.OUTBRAIN,.mgbox,.mgid-widget," +
            ".ad-container,.ad-banner,.sticky-ad,.ads-wrapper,[class*='colombia-ad']," +
            "ytd-ad-slot-renderer,ytm-promoted-sparkles-web-renderer,ytm-promoted-video-renderer," +
            "ytm-companion-ad-renderer,.ad-showing .ytp-ad-overlay-container,.ytp-ad-module .ytp-ad-overlay-slot" +
            "{display:none!important;visibility:hidden!important;}";
        return "(function(){" +
            "var s=document.getElementById('lumen_ad_cosmetic');" +
            "if(!s){s=document.createElement('style');s.id='lumen_ad_cosmetic';s.textContent=\"" + css + "\";(document.head||document.documentElement).appendChild(s);}" +
            "if(!window.__lumenAdSkip){window.__lumenAdSkip=true;" +
            "if(window.__lumenAdSkipTimer){clearInterval(window.__lumenAdSkipTimer);}" +
            "window.__lumenAdSkipTimer=setInterval(function(){if(!window.__lumenAdSkip)return;" +
            "var skip=document.querySelector('.ytp-skip-ad-button,.ytp-ad-skip-button,.ytp-ad-skip-button-modern,.ytp-ad-skip-button-slot button');" +
            "if(skip){try{skip.click();}catch(e){}}" +
            "var adShowing=document.querySelector('.ad-showing,.ad-interrupting');" +
            "var v=document.querySelector('video.html5-main-video, video');" +
            "if(adShowing&&v){window.__lumenWasAd=true;try{v.muted=true;v.playbackRate=16;if(isFinite(v.duration)&&v.duration>0.4){v.currentTime=Math.max(0,v.duration-0.15);}}catch(e){}}" +
            "else if(window.__lumenWasAd&&v){window.__lumenWasAd=false;try{v.muted=false;v.playbackRate=1;var rPlay=function(){try{var v2=document.querySelector('video.html5-main-video, video');if(v2&&v2.paused&&!v2.ended&&!window.__lumenManualPause&&!document.querySelector('.ad-showing,.ad-interrupting')){v2.muted=false;v2.playbackRate=1;var p2=v2.play();if(p2&&p2.catch)p2.catch(function(){});}}catch(e){}};rPlay();setTimeout(rPlay,350);setTimeout(rPlay,900);}catch(e){}}" +
            "},600);" +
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
