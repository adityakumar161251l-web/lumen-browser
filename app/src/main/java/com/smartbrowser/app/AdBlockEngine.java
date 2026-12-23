package com.smartbrowser.app;

import android.net.Uri;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * High-performance Ad & Tracker Blocker (v1.0.85 Pro).
 * Uses O(labels) dot-split suffix lookup instead of linear O(N) scanning across every network request,
 * expands coverage for adult/live-cam/popunder/mirror ad networks, adds safe cosmetic hiding and
 * lightweight non-YouTube pre-roll skip/mute support, and cleans up intervals on disable/pagehide.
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
        "primis.tech", "anyclip.com", "adserver.adtech.de",
        // Adult / live-cam / mirror / popunder / redirect ad networks (v1.0.85)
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
     * O(labels) HashSet lookup (typically 2-4 checks vs 100+ string allocations per request).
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
                // Safe ad/VAST/promo path checks (avoid breaking genuine .m3u8/.mp4 video streams)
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
            "ins.adsbygoogle,[id^='div-gpt-ad'],[id*='google_ads_iframe'],.taboola-widget,.OUTBRAIN,.mgbox,.mgid-widget," +
            ".ad-container,.ad-banner,.sticky-ad,.ads-wrapper,[class*='colombia-ad']," +
            "ytd-ad-slot-renderer,ytm-promoted-sparkles-web-renderer,ytm-promoted-video-renderer," +
            "ytm-companion-ad-renderer,.ad-showing .ytp-ad-overlay-container,.ytp-ad-module .ytp-ad-overlay-slot," +
            // Adult / live-cam / native promo widgets (xHamster, Stripchat, mirror sites)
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
            "window.__lumenAdSkipTimer=setInterval(function(){if(!window.__lumenAdSkip)return;" +
            "if(isYT){" +
            "var skip=document.querySelector('.ytp-skip-ad-button,.ytp-ad-skip-button,.ytp-ad-skip-button-modern,.ytp-ad-skip-button-slot button');" +
            "if(skip){try{skip.click();}catch(e){}}" +
            "var adShowing=document.querySelector('.ad-showing,.ad-interrupting');" +
            "var v=document.querySelector('video.html5-main-video, video');" +
            "if(adShowing&&v){window.__lumenWasAd=true;try{v.muted=true;v.playbackRate=16;if(isFinite(v.duration)&&v.duration>0.4){v.currentTime=Math.max(0,v.duration-0.15);}}catch(e){}}" +
            "else if(window.__lumenWasAd&&v){window.__lumenWasAd=false;try{v.muted=false;v.playbackRate=1;var rPlay=function(){try{var v2=document.querySelector('video.html5-main-video, video');if(v2&&v2.paused&&!v2.ended&&!window.__lumenManualPause&&!document.querySelector('.ad-showing,.ad-interrupting')){v2.muted=false;v2.playbackRate=1;var p2=v2.play();if(p2&&p2.catch)p2.catch(function(){});}}catch(e){}};rPlay();setTimeout(rPlay,350);setTimeout(rPlay,900);}catch(e){}}" +
            "}else{" +
            // Lightweight non-YT pre-roll skip/mute guard (never touches main content video)
            "var gSkip=document.querySelector('[class*=\"skip-ad\" i],[class*=\"skip_ad\" i],[class*=\"ad-skip\" i],button[data-role*=\"skip\" i],[class*=\"vast-skip\" i]');" +
            "if(gSkip&&gSkip.offsetParent!==null){try{gSkip.click();}catch(e){}}" +
            "var adBox=document.querySelector('[class*=\"vast-ad\" i],[class*=\"preroll-ad\" i],[class*=\"ad-player\" i],[data-role*=\"ad-player\" i]');" +
            "if(adBox){var av=adBox.querySelector('video');if(av){try{av.muted=true;if(isFinite(av.duration)&&av.duration>0.5&&av.duration<=180){av.playbackRate=8;if(av.currentTime<av.duration-0.4)av.currentTime=Math.max(0,av.duration-0.2);}}catch(e){}}}" +
            "}},1200);" +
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
