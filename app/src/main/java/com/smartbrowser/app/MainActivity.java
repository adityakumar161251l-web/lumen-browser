package com.smartbrowser.app;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.VideoOptions;
import com.google.android.gms.ads.nativead.AdChoicesView;
import com.google.android.gms.ads.nativead.MediaView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdOptions;
import com.google.android.gms.ads.nativead.NativeAdView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.ViewOutlineProvider;
import android.text.TextUtils;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import android.net.Uri;
import android.net.VpnService;
import android.net.http.SslCertificate;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class MainActivity extends Activity {

    private static final String DESKTOP_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    private int maxLiveTabs = 4;
    private boolean isLowRamDevice = false;
    private static final int REQ_FILE_CHOOSER = 1001;
    private static final int REQ_VOICE_SEARCH = 1002;
    private static final int REQ_VPN_DNS      = 1003;
    private String pendingDohUrl = "";
    private String pendingDnsName = "";
    private static final int REQ_PERM_GEO     = 2001;
    private static final int REQ_PERM_MEDIA   = 2002;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ExecutorService suggestionExecutor;
    private final AtomicInteger suggestionSeq = new AtomicInteger(0);
    private ViewTreeObserver.OnPreDrawListener preDrawGate = null;
    private ConnectivityManager connectivityManager = null;
    private ConnectivityManager.NetworkCallback networkCallback = null;
    private volatile boolean isNetworkOnline = true;

    private FrameLayout rootLayout;
    // Smart Browser Full-Bleed Edge-to-Edge AdMob Native Advanced Ad (Google Test Unit ID)
    private static final String ADMOB_NATIVE_TEST_UNIT_ID = "ca-app-pub-3940256099942544/2247696110";
    private static final String ADMOB_INTERSTITIAL_TEST_UNIT_ID = "ca-app-pub-3940256099942544/1033173712";
    private InterstitialAd smartInterstitialAd = null;
    private String lastShortsUrl = "";
    private int shortsSwipeCount = 0;
    private int nextShortsAdTarget = 15;
    private long lastShortsAdShownAtMs = 0L;
    private volatile boolean suppressNextBgPlayOnBack = false;

    // 15-Country Multi-Region Engine (South Asia + High-eCPM Global + Fallback)
    // {code, name, emoji, flagCode, city, lat, lon, mkt1Name, mkt1Sym, mkt2Name, mkt2Sym, newsRss, newsSrc, googleGl, ytPlCh, ytMvCh, shortsPl1, shortsPl2}
    private static final String[][] COUNTRY_PROFILES = new String[][]{
        {"IN", "India",          "\uD83C\uDDEE\uD83C\uDDF3", "in", "New Delhi", "28.6139", "77.2090", "NIFTY 50", "%5ENSEI",   "SENSEX",  "%5EBSESN",  "https://timesofindia.indiatimes.com/rssfeedstopstories.cms",                 "Times of India",  "IN", "UCq-Fj5jknLsUf-MWSy4_brA", "UC07J2Vs5OYLgLIQVPB2vwhQ", "UUSHbFfulMFypw9oJ4PqAH2USw", "UUSHOQmJtNxOWUMQ5f8U8NOAyA"},
        {"PK", "Pakistan",       "\uD83C\uDDF5\uD83C\uDDF0", "pk", "Islamabad", "33.6844", "73.0479", "KSE 100",  "%5EKSE",    "S&P 500", "%5EGSPC",   "https://www.dawn.com/feeds/home",                                            "Dawn News",       "PK", "UC4JCksJF76g_MdzPVBJoC3Q", "UC25Ntv5hqL-B4V3C9e2d8Tw", "UUSH4JCksJF76g_MdzPVBJoC3Q", "UUSHFFbwnve3yF62-tVXkTyHqg"},
        {"BD", "Bangladesh",     "\uD83C\uDDE7\uD83C\uDDE9", "bd", "Dhaka",     "23.8103", "90.4125", "S&P 500",  "%5EGSPC",   "NIFTY 50","%5ENSEI",   "https://www.thedailystar.net/frontpage/rss.xml",                             "The Daily Star",  "BD", "UCq-Fj5jknLsUf-MWSy4_brA", "UC07J2Vs5OYLgLIQVPB2vwhQ", "UUSHFFbwnve3yF62-tVXkTyHqg", "UUSHq-Fj5jknLsUf-MWSy4_brA"},
        {"NP", "Nepal",          "\uD83C\uDDF3\uD83C\uDDF5", "np", "Kathmandu", "27.7172", "85.3240", "NIFTY 50", "%5ENSEI",   "S&P 500", "%5EGSPC",   "https://english.onlinekhabar.com/feed",                                      "OnlineKhabar",    "NP", "UCq-Fj5jknLsUf-MWSy4_brA", "UC07J2Vs5OYLgLIQVPB2vwhQ", "UUSHbFfulMFypw9oJ4PqAH2USw", "UUSHq-Fj5jknLsUf-MWSy4_brA"},
        {"LK", "Sri Lanka",      "\uD83C\uDDF1\uD83C\uDDF0", "lk", "Colombo",   "6.9271",  "79.8612", "FTSE 100", "%5EFTSE",   "S&P 500", "%5EGSPC",   "http://www.adaderana.lk/rss.php",                                            "Ada Derana",      "LK", "UCq-Fj5jknLsUf-MWSy4_brA", "UC07J2Vs5OYLgLIQVPB2vwhQ", "UUSHFFbwnve3yF62-tVXkTyHqg", "UUSH-HEBjd4vEvhDfPMzvt76Eg"},
        {"BT", "Bhutan",         "\uD83C\uDDE7\uD83C\uDDF9", "bt", "Thimphu",   "27.4728", "89.6393", "NIFTY 50", "%5ENSEI",   "S&P 500", "%5EGSPC",   "https://feeds.bbci.co.uk/news/world/asia/rss.xml",                           "BBC Asia",        "BT", "UCq-Fj5jknLsUf-MWSy4_brA", "UC07J2Vs5OYLgLIQVPB2vwhQ", "UUSHFFbwnve3yF62-tVXkTyHqg", "UUSH-HEBjd4vEvhDfPMzvt76Eg"},
        {"MV", "Maldives",       "\uD83C\uDDF2\uD83C\uDDFB", "mv", "Male",      "4.1755",  "73.5093", "S&P 500",  "%5EGSPC",   "FTSE 100","%5EFTSE",   "https://edition.mv/rss",                                                     "The Edition MV",  "MV", "UCq-Fj5jknLsUf-MWSy4_brA", "UC07J2Vs5OYLgLIQVPB2vwhQ", "UUSHFFbwnve3yF62-tVXkTyHqg", "UUSH-HEBjd4vEvhDfPMzvt76Eg"},
        {"MM", "Myanmar",        "\uD83C\uDDF2\uD83C\uDDF2", "mm", "Yangon",    "16.8661", "96.1951", "STI",      "%5ESTI",    "S&P 500", "%5EGSPC",   "https://feeds.bbci.co.uk/news/world/asia/rss.xml",                           "BBC Asia",        "MM", "UCq-Fj5jknLsUf-MWSy4_brA", "UC-9-kyTW8ZkZNDHQJ6FgpwQ", "UUSHFFbwnve3yF62-tVXkTyHqg", "UUSH-HEBjd4vEvhDfPMzvt76Eg"},
        {"US", "United States",  "\uD83C\uDDFA\uD83C\uDDF8", "us", "New York",  "40.7128", "-74.0060","S&P 500",  "%5EGSPC",   "NASDAQ",  "%5EIXIC",   "https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml",                  "NY Times",        "US", "UCX6OQ3DkcsbYNE6H8uQQuVA", "UCRijo3ddMTht_IHyNSNXpNQ", "UUSHX6OQ3DkcsbYNE6H8uQQuVA", "UUSHRijo3ddMTht_IHyNSNXpNQ"},
        {"GB", "United Kingdom", "\uD83C\uDDEC\uD83C\uDDE7", "gb", "London",    "51.5074", "-0.1278", "FTSE 100", "%5EFTSE",   "S&P 500", "%5EGSPC",   "https://feeds.bbci.co.uk/news/uk/rss.xml",                                   "BBC UK",          "GB", "UC16niRr50-MSBwiO3YDb3RA", "UCX6OQ3DkcsbYNE6H8uQQuVA", "UUSH16niRr50-MSBwiO3YDb3RA", "UUSHX6OQ3DkcsbYNE6H8uQQuVA"},
        {"AU", "Australia",      "\uD83C\uDDE6\uD83C\uDDFA", "au", "Sydney",    "-33.8688","151.2093","ASX 200",  "%5EAXJO",   "S&P 500", "%5EGSPC",   "https://www.abc.net.au/news/feed/2942460/rss.xml",                           "ABC Australia",   "AU", "UCVgO39Bk5sMo66-6o6Spn6Q", "UCX6OQ3DkcsbYNE6H8uQQuVA", "UUSHVgO39Bk5sMo66-6o6Spn6Q", "UUSHX6OQ3DkcsbYNE6H8uQQuVA"},
        {"CA", "Canada",         "\uD83C\uDDE8\uD83C\uDDE6", "ca", "Toronto",   "43.6532", "-79.3832","TSX",      "%5EGSPTSE", "S&P 500", "%5EGSPC",   "https://www.cbc.ca/webfeed/rss/rss-topstories",                              "CBC News",        "CA", "UCuFFtHWoLl5fauMMD5Ww2jA", "UCX6OQ3DkcsbYNE6H8uQQuVA", "UUSHuFFtHWoLl5fauMMD5Ww2jA", "UUSHX6OQ3DkcsbYNE6H8uQQuVA"},
        {"AE", "UAE",            "\uD83C\uDDE6\uD83C\uDDEA", "ae", "Dubai",     "25.2048", "55.2708", "S&P 500",  "%5EGSPC",   "GOLD",    "GC%3DF",    "https://feeds.bbci.co.uk/news/world/middle_east/rss.xml",                    "BBC Middle East", "AE", "UCq-Fj5jknLsUf-MWSy4_brA", "UCX6OQ3DkcsbYNE6H8uQQuVA", "UUSHX6OQ3DkcsbYNE6H8uQQuVA", "UUSHOQmJtNxOWUMQ5f8U8NOAyA"},
        {"SG", "Singapore",      "\uD83C\uDDF8\uD83C\uDDEC", "sg", "Singapore", "1.3521",  "103.8198","STI",      "%5ESTI",    "S&P 500", "%5EGSPC",   "https://www.channelnewsasia.com/api/v1/rss-outbound-feed?_format=xml",       "CNA Singapore",   "SG", "UC83jt4dlz1Gjl5_njQvsFVw", "UCX6OQ3DkcsbYNE6H8uQQuVA", "UUSH83jt4dlz1Gjl5_njQvsFVw", "UUSHX6OQ3DkcsbYNE6H8uQQuVA"},
        {"GLOBAL", "Global",     "\uD83C\uDF0D",             "",   "London",    "51.5074", "-0.1278", "S&P 500",  "%5EGSPC",   "FTSE 100","%5EFTSE",   "https://feeds.bbci.co.uk/news/world/rss.xml",                                "BBC World",       "US", "UCX6OQ3DkcsbYNE6H8uQQuVA", "UC16niRr50-MSBwiO3YDb3RA", "UUSHX6OQ3DkcsbYNE6H8uQQuVA", "UUSH16niRr50-MSBwiO3YDb3RA"}
    };
    private String activeCountryCode = "GLOBAL";
    private boolean userManuallySetCountry = false;
    private volatile String liveIpTimezoneId = "";
    private TextView nhHeaderFlagEmojiTv = null;
    private android.widget.ImageView nhHeaderFlagIv = null;
    private TextView nhQpViewAllTv = null;
    private View nhYdHeadView = null, nhYdHsvView = null;
    private View nhTrHdrView = null, nhTrHsvView = null;
    private View nhRdHdrView = null, nhWtHdrView = null, nhWtHsvView = null, nhHubView = null;
    private TextView nhFestBadgeTv = null, nhFestFooterTv = null;
    private TextView nhThisDayBadgeTv = null, nhThisDayFooterTv = null;
    private TextView nhGoldBadgeTv = null, nhGoldFooterTv = null;
    private View nhCountryLoadingOverlay = null;
    private android.app.Dialog nhCountryLoadingDlg = null;
    private TextView nhCountryLoadingTv = null;
    private View nhOnboardingOverlay = null;
    private volatile int pendingCountryTasks = 0;
    private NativeAd smartNativeAd = null;
    private TouchPassAdContainer smartNativeAdView = null;
    private MediaView smartMediaView = null;
    private LinearLayout smartAdFooter = null;
    private TextView smartAdHeadline = null;
    private TextView smartAdBody = null;
    private Button smartAdCta = null;
    private View smartAdBorderOverlay = null;
    private final Rect smartAdClipRect = new Rect();
    private float smartMediaAspectRatio = 1.77f;
    private boolean smartAdLoaded = false;
    private boolean smartAdLastDark = false;

    private FrameLayout contentHost;
    private FrameLayout fullscreenHost;
    private SmartState smartState;
    private final LumenBridge nativeBridge = new LumenBridge();
    private WebView activeContentWebView;
    private String activeTabKey = "reg_1";
    private String mobileUa = "";

    private final LinkedHashMap<String, WebView> tabWebViews = new LinkedHashMap<>(8, 0.75f, true);
    private final Set<String> sessionMediaAllowedOrigins = new HashSet<>();

    private boolean adBlockEnabled = true;
    private boolean blockTrackers = true;
    private boolean blockPopups = true;
    private boolean forceDarkEnabled = false;
    private boolean desktopMode = false;
    private boolean forceZoomEnabled = false;
    private int pageZoomPercent = 100;
    private boolean incognitoMode = false;
    private boolean wasIncognito = false;
    private boolean zapperEnabled = false;
    private boolean readerEnabled = false;
    private int readerFontSize = 15;
    private boolean readerSepia = false;
    private String readerTheme = "light";
    private static WeakReference<MainActivity> currentInstanceRef = null;
    private boolean bgPlayEnabled = true;

    private static MainActivity getActiveInstance() {
        MainActivity inst = currentInstanceRef != null ? currentInstanceRef.get() : null;
        if (inst == null || inst.isFinishing() || inst.isDestroyed()) return null;
        return inst;
    }

    private void evalUiJs(final String js) {
        // v85: 100% Pure Native — Hidden WebView removed completely.
    }

    private class BgWebView extends WebView {
        public BgWebView(Context ctx) {
            super(ctx);
        }
        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            if (bgPlayEnabled && !onHomeScreen && visibility != View.VISIBLE) {
                super.onWindowVisibilityChanged(View.VISIBLE);
                return;
            }
            super.onWindowVisibilityChanged(visibility);
        }
    }

    public static void notifyDnsStatusChanged(final boolean active, final String name, final int count) {
        MainActivity inst = getActiveInstance();
        if (inst != null) {
            inst.evalUiJs(
                "window.onNativeDnsStatus && window.onNativeDnsStatus(" +
                    active + "," + JSONObject.quote(name == null ? "" : name) + "," + count + ")"
            );
        }
    }

    private void launchDnsVpnService(String dohUrl, String name) {
        try {
            Intent i = new Intent(this, LumenDnsVpnService.class);
            i.setAction(LumenDnsVpnService.ACTION_START);
            i.putExtra(LumenDnsVpnService.EXTRA_DOH_URL, dohUrl);
            i.putExtra(LumenDnsVpnService.EXTRA_NAME, name);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i);
            else startService(i);
        } catch (Exception e) {
            Toast.makeText(this, "Could not start App-Only DNS", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopDnsVpnService() {
        try {
            Intent i = new Intent(this, LumenDnsVpnService.class);
            i.setAction(LumenDnsVpnService.ACTION_STOP);
            startService(i);
        } catch (Exception ignored) {}
    }

    public static void handleNotificationMediaAction(String action) {
        MainActivity inst = getActiveInstance();
        if (inst != null) {
            inst.runMediaActionOnActiveWebView(action);
        }
    }

    private void runMediaActionOnActiveWebView(String action) {
        runOnUiThread(() -> {
            if (activeContentWebView == null || onHomeScreen) return;
            String js;
            if ("play".equals(action)) {
                js = "(function(){var m=document.querySelector('video,audio');if(m){try{m.play();}catch(e){}}})();";
            } else if ("pause".equals(action)) {
                js = "(function(){var m=document.querySelector('video,audio');if(m){try{m.pause();}catch(e){}}})();";
            } else if ("playpause".equals(action)) {
                js = "(function(){var m=document.querySelector('video,audio');if(m){if(m.paused)m.play();else m.pause();}})();";
            } else if ("next".equals(action)) {
                js = "(function(){var b=document.querySelector('.ytp-next-button,[aria-label*=\"Next\" i]');if(b){b.click();return;}var m=document.querySelector('video,audio');if(m&&isFinite(m.currentTime))m.currentTime+=15;})();";
            } else if ("prev".equals(action)) {
                js = "(function(){var b=document.querySelector('.ytp-prev-button,[aria-label*=\"Previous\" i]');if(b){b.click();return;}var m=document.querySelector('video,audio');if(m&&isFinite(m.currentTime))m.currentTime=Math.max(0,m.currentTime-15);})();";
            } else {
                js = "(function(){document.querySelectorAll('video,audio').forEach(function(m){try{m.pause();}catch(e){}});})();";
            }
            activeContentWebView.evaluateJavascript(js, null);
        });
    }
    private boolean onHomeScreen = true;
    private JSONObject sitePerms = new JSONObject();

    // Cached UI-thread values so @JavascriptInterface never touches WebView off UI thread
    private volatile String cachedSslJson = "";
    private volatile boolean cachedCanGoBack = false;
    private volatile String activePageTitle = "Smart Browser";

    // Fullscreen video state
    private View customFullscreenView = null;
    private WebChromeClient.CustomViewCallback customViewCallback = null;

    // File upload & runtime permission callbacks
    private ValueCallback<Uri[]> fileUploadCallback = null;
    private GeolocationPermissions.Callback pendingGeoCallback = null;
    private String pendingGeoOrigin = null;
    private PermissionRequest pendingMediaRequest = null;
    private List<String> pendingMediaGrantList = null;

    // Insets & dynamic dock sizing
    private int statusInsetPx = 0;
    private int navInsetPx = 0;
    private int imeInsetPx = 0;
    private int dockHeightDp = 126;
    private int topBarHeightDp = 0;
    private volatile boolean topBarHidden = false;
    private volatile long ignoreScrollUntilMs = 0L;
    private android.app.Dialog activeNativeMenuDialog = null;
    private android.widget.LinearLayout nativeDockWrap = null;
    private android.widget.LinearLayout nativeDockCard = null;
    private android.widget.LinearLayout nativeOmniPill = null;
    private FrameLayout nativeOmniHost = null;
    private View nativeOmniProgress = null;
    private FrameLayout nativeTopBarHost = null;
    private View nativeTopProgress = null;
    private android.widget.EditText nativeDockInput = null;
    private FrameLayout nativeDockMicBtn = null;
    private NativeBrandLogoView nativeDockGLogo = null;
    private NativeLineIconView nativeDockGlobeIcon = null;
    private String nativeSearchEngine = "google";
    private String nativeCurrentPageUrl = "";
    private FrameLayout nativeDockReloadBtn = null;
    private FrameLayout nativeDockSwapBtn = null;
    private android.widget.LinearLayout nativeTopPill = null;
    private FrameLayout nativeTopHomeBtn = null;
    private FrameLayout nativeTopSiteBtn = null;
    private FrameLayout nativeTopReloadBtn = null;
    private FrameLayout nativeTopPlusBtn = null;
    private FrameLayout nativeTopTabsBtn = null;
    private TextView nativeTopTabsCountTv = null;
    private FrameLayout nativeTopMenuBtn = null;
    private android.widget.LinearLayout chromeDlSnackbar = null;
    private Runnable chromeDlSnackbarHide = null;
    private SmartDownloadManager.Listener globalDownloadListener = null;
    private static final int REQ_PERM_NOTIF = 1009;
    private static final int REQ_IMPORT_BOOKMARKS = 1010;
    private boolean nativeToolbarIncognito = false;
    private boolean biometricUnlockedThisSession = false;
    private boolean incognitoUnlockedThisSession = false;
    private boolean prevIncognitoStateForLock = false;
    private FrameLayout nativeLockCurtain = null;
    private final java.util.HashSet<String> tempAllowHttpHosts = new java.util.HashSet<>();
    private String lastHttpsUpgradedUrl = "";
    private android.widget.LinearLayout nativeSuggestOverlay = null;
    private Runnable pendingSuggestTask = null;
    private int suggestSeq = 0;
    private long lastBackgroundedMs = 0L;
    private TextView nativeTabsCountTv = null;
    private NativeLineIconView nativeDockBackIcon = null;
    private NativeLineIconView nativeDockFwdIcon = null;
    private android.widget.LinearLayout nativeTopBar = null;
    private android.widget.EditText nativeTopInput = null;
    private boolean nativeToolbarDark = false;
    private boolean nativeToolbarTopMode = false;
    private boolean nativeToolbarOnHome = true;
    private boolean nativeToolbarHidden = false;
    private boolean nativeToolbarUpdatingInput = false;
    private FrameLayout nativeHomeRoot = null;
    private android.widget.ImageView nativeHomeBgImg = null;
    private android.widget.ScrollView nativeHomeHost = null;
    private android.widget.LinearLayout nativeHomeCol = null;
    private String nativeActiveWpId = "art_html_glass";
    private String nativeWpAutoMode = "off";
    private String nativeWpBlurMode = "off";
    private View nativeHomeBlurOverlay = null;
    private int nativeNetWpBatch = 0;
    private boolean nativeWpEffectiveDark = false;
    private int nativeWpAccentColor = Color.parseColor("#4C4ACA");
    private int nativeWpCardBgColor = Color.argb(174, 255, 255, 255);
    private int nativeWpPillBgColor = Color.argb(170, 255, 255, 255);
    private int nativeWpBorderColor = Color.argb(235, 255, 255, 255);
    private int nativeWpBackdropColor = Color.parseColor("#EEF3FC");
    private FrameLayout nativeHomeAdSlot = null;
    private View nativeHomeAdFallback = null;
    private TextView nhGreetTv = null, nhShieldCntTv = null;
    private TextView nhFestTitleTv = null, nhFestSubTv = null;
    private TextView nhMktMainTv = null, nhMktSubTv = null, nhMktPctTv = null, nhMktToggleBtn = null;
    private boolean nhMktUsMode = false;
    private double nhMktNifty = 0, nhMktSensex = 0, nhMktSp500 = 0, nhMktNasdaq = 0;
    private TextView nhTimeTv = null, nhAmPmTv = null, nhDateTv = null, nhWxTv = null;
    private TextView nhWxCityTv = null, nhWxDayPctTv = null, nhWxCondTv = null, nhWxHiLoTv = null;
    private TextView nhCricTitleTv = null, nhCricSubTv = null;
    private TextView nhCricT1Badge = null, nhCricT1Name = null, nhCricT1Score = null;
    private TextView nhCricT2Badge = null, nhCricT2Name = null, nhCricT2Score = null;
    private TextView nhCricStatusTv = null, nhCricCountPill = null, nhCricHdrTv = null;
    private android.widget.ImageView nhCricT1Logo = null, nhCricT2Logo = null;
    private final java.util.ArrayList<String[]> nhCricketMatches = new java.util.ArrayList<>();
    private int nhCricketIdx = 0;
    private boolean nhCricketFromSportskeeda = false;
    private boolean nhSkFetchInFlight = false;
    private WebView nhSkHiddenWebView = null;
    private final Runnable cricketTicker = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            if (onHomeScreen && nhCricCard != null && nhCricketMatches.size() > 1 && nativeHomeRoot != null && nativeHomeRoot.getVisibility() == View.VISIBLE) {
                nhCricketIdx = (nhCricketIdx + 1) % nhCricketMatches.size();
                nhCricCard.animate().alpha(0.55f).setDuration(150).withEndAction(() -> {
                    bindCricketMatchAt(nhCricketIdx);
                    nhCricCard.animate().alpha(1f).setDuration(200).start();
                }).start();
            }
            mainHandler.postDelayed(this, 8000L);
        }
    };
    private View nhCricCard = null;
    private View nhFestCard = null, nhMktCard = null, nhTimeCard = null, nhThisDayCard = null, nhGoldCard = null;
    private android.widget.LinearLayout nativeFindBar = null;
    private android.widget.EditText nativeFindInput = null;
    private TextView nativeFindCountTv = null;
    private TextView nhThisDayYearTv = null, nhThisDayTitleTv = null;
    private TextView nhGoldTv = null, nhSilverTv = null;
    private android.widget.LinearLayout nhTrendRow = null;
    private android.widget.LinearLayout nhWatchRow = null;
    private android.widget.LinearLayout nhQpRow = null;
    private android.widget.LinearLayout nhChromeSection;
    private android.widget.LinearLayout nhChromeQpRow;
    private TextView nhChromeLogoTv;
    private android.widget.LinearLayout nhSmartHeaderPill;
    private android.widget.LinearLayout nhSmartQpCard;
    private android.widget.HorizontalScrollView nhSmartPillHsv;
    private android.widget.LinearLayout nativeZapperBar;
    private String lastPwPromptKey = "";
    private boolean nhNewsEn = true;
    private boolean nhNewsHi = true;
    private int nhDominantColor = Color.parseColor("#4F46E5");
    private final java.util.ArrayList<String[]> nhCachedNews = new java.util.ArrayList<>();
    private final java.util.ArrayList<String[]> nhCachedVideos = new java.util.ArrayList<>();
    private android.widget.LinearLayout nhNewsList = null;
    private String nhActiveCat = "foryou";
    private Runnable nhSyncCats = null;
    private final java.util.LinkedHashSet<String> nhInterests = new java.util.LinkedHashSet<>(
        java.util.Arrays.asList("Tech", "Finance", "India"));
    private final android.util.LruCache<String, android.graphics.Bitmap> nativeImgCache =
        new android.util.LruCache<String, android.graphics.Bitmap>(160);
    private ExecutorService imageExecutor = null;
    private android.widget.LinearLayout nhCatRow = null;
    private final java.util.ArrayList<String[]> nhWebStories = new java.util.ArrayList<>();
    private volatile boolean floatModeActive = false;
    private volatile boolean currentDarkUi = false;
    private final android.graphics.RectF floatBallRectDp = new android.graphics.RectF();
    private FrameLayout nativeFloatBall = null;
    private android.widget.ImageView nativeFloatIcon = null;
    private View nativeFloatDot = null;
    private final Runnable floatFadeRunnable = () -> {
        if (nativeFloatBall != null && nativeFloatBall.getVisibility() == View.VISIBLE) {
            nativeFloatBall.animate().alpha(0.36f).setDuration(300).start();
        }
    };
    private int lastTopDp = 28;
    private int lastBottomDp = 16;
    private int lastImeDp = 0;
    private boolean lastDarkIcons = false;
    private long backgroundedAtMs = 0;
    private int bootBgColor = 0xFFEEF2FB;
    private volatile boolean uiFirstFrameReady = false;
    private volatile boolean hasActiveAudibleMedia = false;
    private final java.util.Set<WebView> clearHistoryPending = new java.util.HashSet<>();
    private FrameLayout loadingScrim = null;
    private Runnable loadingScrimTimeout = null;

    private void enableEdgeToEdge() {
        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
            | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        if (Build.VERSION.SDK_INT >= 29) {
            window.setStatusBarContrastEnforced(false);
            window.setNavigationBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(lp);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
        } else {
            applyLegacySystemUiFlags(lastDarkIcons);
        }
    }

    @SuppressWarnings("deprecation")
    private void applyLegacySystemUiFlags(boolean darkIcons) {
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (darkIcons) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        }
        getWindow().getDecorView().setSystemUiVisibility(flags);
    }

    private void setSystemBarIconsDark(boolean darkIcons) {
        lastDarkIcons = darkIcons;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController ctrl = getWindow().getInsetsController();
            if (ctrl != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                ctrl.setSystemBarsAppearance(darkIcons ? mask : 0, mask);
            }
        } else {
            applyLegacySystemUiFlags(darkIcons);
        }
    }

    private void pushSafeInsetsToWeb() {
        String js = "document.documentElement.style.setProperty('--safe-top','" + lastTopDp + "px');"
            + "document.documentElement.style.setProperty('--safe-bottom','" + lastBottomDp + "px');"
            + "document.documentElement.style.setProperty('--ime-bottom','" + lastImeDp + "px');";
        // v85: 100% Native layout insets (no hidden WebView)
    }

    private boolean lastOverlayFullscreen = true;

    private void updateContentHostMargins() {
        if (contentHost == null) return;
        FrameLayout.LayoutParams clp = (FrameLayout.LayoutParams) contentHost.getLayoutParams();
        boolean showTopOnWeb = !onHomeScreen && (nativeToolbarTopMode || topBarHeightDp > 0) && !floatModeActive && !topBarHidden;
        clp.topMargin = showTopOnWeb ? (statusInsetPx + dp(56)) : statusInsetPx;
        if (imeInsetPx > 0) {
            clp.bottomMargin = imeInsetPx;
        } else {
            clp.bottomMargin = 0;
        }
        contentHost.setLayoutParams(clp);
        if (nativeHomeCol != null) {
            nativeHomeCol.setPadding(dpToPx(14), statusInsetPx + dpToPx(12), dpToPx(14), Math.max(dpToPx(150), navInsetPx + dpToPx(140)));
        }
        styleNativeToolbar();
        updateNativeToolbarLayout();
        updateUiWebViewBounds();
    }

    /** v53: bringToFront() removes + re-adds the child (full relayout/invalidate). Only do it when it is not already on top. */
    private static void bringToFrontIfNeeded(View v) {
        if (v == null) return;
        android.view.ViewParent p = v.getParent();
        if (p instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) p;
            if (g.indexOfChild(v) == g.getChildCount() - 1) return;
        }
        v.bringToFront();
    }

    private void updateUiWebViewBounds() {
        if (contentHost == null) return;
        if (!onHomeScreen && floatModeActive) {
            bringToFrontIfNeeded(contentHost);
            if (nativeFloatBall != null) {
                boolean wasHidden = nativeFloatBall.getVisibility() != View.VISIBLE;
                if (rootLayout.getWidth() > 0 && rootLayout.getHeight() > 0) {
                    FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) nativeFloatBall.getLayoutParams();
                    int maxW = Math.max(dp(60), rootLayout.getWidth() - dp(58));
                    int maxH = Math.max(dp(120), rootLayout.getHeight() - navInsetPx - dp(62));
                    int nl = Math.max(dp(8), Math.min(maxW, flp.leftMargin));
                    int nt = Math.max(statusInsetPx + dp(8), Math.min(maxH, flp.topMargin));
                    if (nl != flp.leftMargin || nt != flp.topMargin) {
                        flp.leftMargin = nl;
                        flp.topMargin = nt;
                        nativeFloatBall.setLayoutParams(flp);
                    }
                }
                if (wasHidden) nativeFloatBall.setVisibility(View.VISIBLE);
                bringToFrontIfNeeded(nativeFloatBall);
                if (wasHidden) resetNativeFloatFade();
            }
        } else {
            if (nativeFloatBall != null && nativeFloatBall.getVisibility() != View.GONE) {
                nativeFloatBall.setVisibility(View.GONE);
            }
            if (!onHomeScreen) bringToFrontIfNeeded(contentHost);
        }
        if (nativeHomeRoot != null) {
            nativeHomeRoot.setVisibility(onHomeScreen ? View.VISIBLE : View.GONE);
            if (onHomeScreen) bringToFrontIfNeeded(nativeHomeRoot);
        }
        if (nativeDockWrap != null && nativeDockWrap.getVisibility() == View.VISIBLE) {
            bringToFrontIfNeeded(nativeDockWrap);
        }
        if (nativeTopBarHost != null && nativeTopBarHost.getVisibility() == View.VISIBLE) {
            bringToFrontIfNeeded(nativeTopBarHost);
        }
        if (customFullscreenView != null && fullscreenHost != null) {
            bringToFrontIfNeeded(fullscreenHost);
        }
    }

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enableEdgeToEdge();

        // Adaptive memory tier for smooth crash-free performance on both 2GB and 16GB phones
        try {
            ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
            if (am != null) {
                ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
                am.getMemoryInfo(mi);
                long totalGb = mi.totalMem / (1024L * 1024L * 1024L);
                isLowRamDevice = am.isLowRamDevice() || totalGb <= 3;
                if (isLowRamDevice) maxLiveTabs = 3;
                else if (totalGb <= 5) maxLiveTabs = 4;
                else maxLiveTabs = 6;
            }
        } catch (Throwable ignored) {}

        suggestionExecutor = Executors.newFixedThreadPool(2);
        imageExecutor = Executors.newFixedThreadPool(6);
        setupNetworkMonitor();

        String savedTheme = getSharedPreferences("lumen_prefs", MODE_PRIVATE).getString("theme", "auto");
        boolean bootDark = "dark".equals(savedTheme) || ("auto".equals(savedTheme) && isSystemDarkModeInternal());
        bootBgColor = Color.parseColor(bootDark ? "#0D111C" : "#EEF2FB");

        rootLayout = new FrameLayout(this);
        rootLayout.setBackgroundColor(bootBgColor);
        setContentView(rootLayout);
        initSmartNativeAd();
        enableEdgeToEdge();
        try { setSystemBarIconsDark(!bootDark); } catch (Throwable ignored) {}

        // v55: Instant 0ms Native Launch (no blank-screen preDrawGate delay!)
        uiFirstFrameReady = true;

        // 1. Live Chromium WebView host container (holds per-tab WebViews)
        contentHost = new FrameLayout(this);
        FrameLayout.LayoutParams contentLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        );
        contentLp.bottomMargin = dp(dockHeightDp);
        contentHost.setLayoutParams(contentLp);
        contentHost.setVisibility(View.GONE);
        rootLayout.addView(contentHost);

        loadingScrim = new FrameLayout(this);
        loadingScrim.setBackgroundColor(bootBgColor);
        loadingScrim.setVisibility(View.GONE);
        contentHost.addView(loadingScrim, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 2. v85: 100% Pure Native State Engine (Zero Hidden WebView!)
        smartState = new SmartState(this);

        // 3. Fullscreen video container (on top when playing fullscreen video)
        fullscreenHost = new FrameLayout(this);
        fullscreenHost.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        fullscreenHost.setBackgroundColor(Color.BLACK);
        fullscreenHost.setVisibility(View.GONE);
        rootLayout.addView(fullscreenHost);
        setupNativeFloatBall();
        mainHandler.post(this::triggerBiometricLockIfNeeded);

        // Capture default mobile UA cheaply without creating a second WebView on cold start
        try { mobileUa = WebSettings.getDefaultUserAgent(this).replace("; wv", ""); } catch (Exception ignored) {}

        rootLayout.setOnApplyWindowInsetsListener((v, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets sys = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                );
                android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime());
                statusInsetPx = sys.top;
                navInsetPx = sys.bottom;
                imeInsetPx = Math.max(0, ime.bottom);
            } else {
                statusInsetPx = insets.getSystemWindowInsetTop();
                navInsetPx = insets.getSystemWindowInsetBottom();
                imeInsetPx = 0;
            }
            float d = getResources().getDisplayMetrics().density;
            lastTopDp = Math.max(20, Math.round(statusInsetPx / d));
            lastBottomDp = Math.max(12, Math.round(navInsetPx / d));
            lastImeDp = Math.max(0, Math.round(imeInsetPx / d));

            updateContentHostMargins();
            pushSafeInsetsToWeb();
            return insets;
        });

        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                this::handleBackAction
            );
        }

        currentInstanceRef = new WeakReference<>(this);
        // v55: Mount Native Home Screen + Bottom Dock IMMEDIATELY on Frame 1 (0ms blank screen!)
        nativeToolbarDark = bootDark;
        ensureNativeToolbarViews();
        ensureNativeHomeScreen();
        styleNativeHomeScreen();
        styleNativeToolbar();
        if (nativeHomeRoot != null) {
            nativeHomeRoot.setVisibility(View.VISIBLE);
            bringToFrontIfNeeded(nativeHomeRoot);
        }
        if (nativeDockWrap != null) {
            nativeDockWrap.setVisibility(View.VISIBLE);
            bringToFrontIfNeeded(nativeDockWrap);
        }
        bootstrapPureNativeState();
        handleIncomingIntent(getIntent(), false);
    }

    private void setupNetworkMonitor() {
        try {
            connectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            isNetworkOnline = checkNetworkOnline();
            if (connectivityManager != null) {
                networkCallback = new ConnectivityManager.NetworkCallback() {
                    @Override
                    public void onAvailable(Network network) {
                        isNetworkOnline = true;
                        updateActiveCacheMode();
                        evalUiJs("window.onNativeNetworkChanged && window.onNativeNetworkChanged(true)");
                    }

                    @Override
                    public void onLost(Network network) {
                        mainHandler.postDelayed(() -> {
                            boolean nowOnline = checkNetworkOnline();
                            isNetworkOnline = nowOnline;
                            updateActiveCacheMode();
                            evalUiJs("window.onNativeNetworkChanged && window.onNativeNetworkChanged(" + nowOnline + ")");
                        }, 300);
                    }
                };
                NetworkRequest req = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build();
                connectivityManager.registerNetworkCallback(req, networkCallback);
            }
        } catch (Throwable ignored) {}
    }

    private boolean checkNetworkOnline() {
        try {
            if (connectivityManager == null) return true;
            Network active = connectivityManager.getActiveNetwork();
            if (active == null) return false;
            NetworkCapabilities caps = connectivityManager.getNetworkCapabilities(active);
            return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Throwable ignored) {
            return true;
        }
    }

    private void updateActiveCacheMode() {
        mainHandler.post(() -> {
            if (isFinishing() || isDestroyed()) return;
            int mode = incognitoMode
                ? WebSettings.LOAD_NO_CACHE
                : (isNetworkOnline ? WebSettings.LOAD_DEFAULT : WebSettings.LOAD_CACHE_ELSE_NETWORK);
            for (WebView wv : tabWebViews.values()) {
                try { wv.getSettings().setCacheMode(mode); } catch (Throwable ignored) {}
            }
        });
    }

    private void destroyWebViewSafely(WebView wv) {
        if (wv == null) return;
        try {
            wv.stopLoading();
            wv.setOnScrollChangeListener(null);
            wv.setOnLongClickListener(null);
            wv.setDownloadListener(null);
            wv.setFindListener(null);
            wv.setWebChromeClient(null);
            wv.setWebViewClient(new WebViewClient());
            wv.loadUrl("about:blank");
            wv.clearHistory();
            wv.removeAllViews();
            ViewGroup parent = (ViewGroup) wv.getParent();
            if (parent != null) parent.removeView(wv);
            wv.destroy();
        } catch (Throwable ignored) {}
    }

    private void trimBackgroundTabs(int keepCount) {
        if (tabWebViews.size() <= keepCount) return;
        List<String> keysToEvict = new ArrayList<>();
        for (String k : tabWebViews.keySet()) {
            if (!k.equals(activeTabKey)) {
                keysToEvict.add(k);
                if (tabWebViews.size() - keysToEvict.size() <= keepCount) break;
            }
        }
        for (String k : keysToEvict) {
            WebView evicted = tabWebViews.remove(k);
            if (evicted != null) {
                clearHistoryPending.remove(evicted);
                destroyWebViewSafely(evicted);
            }
        }
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_RUNNING_CRITICAL || level >= TRIM_MEMORY_BACKGROUND) {
            trimBackgroundTabs(1);
        } else if (level >= TRIM_MEMORY_RUNNING_LOW) {
            trimBackgroundTabs(isLowRamDevice ? 1 : 2);
        }
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        trimBackgroundTabs(1);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingIntent(intent, false);
    }

    private void handleIncomingIntent(Intent intent, boolean delayed) {
        if (intent == null) return;
        if (intent.getBooleanExtra("open_downloads", false)) {
            intent.removeExtra("open_downloads");
            Runnable r = () -> openNativeDownloadsDialog("{}");
            if (delayed) mainHandler.postDelayed(r, 550);
            else mainHandler.post(r);
            return;
        }
        if (intent.getData() != null) {
            final String url = intent.getDataString();
            if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                mainHandler.post(() -> navigateNative(url));
            }
        }
    }

    private boolean isSystemDarkModeInternal() {
        int night = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return night == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        final boolean sysDark = (newConfig.uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
            == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        if (smartState != null && "auto".equals(smartState.theme)) {
            applyThemeNative(sysDark);
        }
    }

    private void showLoadingCover(boolean show) {
        if (loadingScrim == null) return;
        if (loadingScrimTimeout != null) {
            loadingScrim.removeCallbacks(loadingScrimTimeout);
            loadingScrimTimeout = null;
        }
        if (show) {
            loadingScrim.animate().cancel();
            loadingScrim.setAlpha(1f);
            loadingScrim.setBackgroundColor(bootBgColor);
            loadingScrim.setVisibility(View.VISIBLE);
            loadingScrim.bringToFront();
            
            loadingScrimTimeout = () -> showLoadingCover(false);
            loadingScrim.postDelayed(loadingScrimTimeout, 1400);
        } else if (loadingScrim.getVisibility() == View.VISIBLE) {
            loadingScrim.animate().alpha(0f).setDuration(140).withEndAction(() -> {
                if (loadingScrim != null) {
                    loadingScrim.setVisibility(View.GONE);
                    loadingScrim.setAlpha(1f);
                }
            }).start();
        }
    }

    private void updateLoadingBar(int progress) {
        final int p = Math.max(0, Math.min(100, progress));
        Runnable applyBar = () -> {
            View[] bars = new View[]{ nativeOmniProgress, nativeTopProgress };
            for (View bar : bars) {
                if (bar == null) continue;
                bar.animate().cancel();
                if (p <= 0 || onHomeScreen) {
                    bar.setVisibility(View.GONE);
                    bar.setScaleX(0f);
                    bar.setAlpha(0f);
                } else if (p >= 100) {
                    bar.setVisibility(View.VISIBLE);
                    bar.setPivotX(0f);
                    bar.animate().scaleX(1f).setDuration(140).withEndAction(() ->
                        bar.animate().alpha(0f).setDuration(260).withEndAction(() -> {
                            bar.setVisibility(View.GONE);
                            bar.setScaleX(0f);
                        }).start()
                    ).start();
                } else {
                    if (bar.getVisibility() != View.VISIBLE) {
                        bar.setVisibility(View.VISIBLE);
                        bar.setPivotX(0f);
                        bar.setScaleX(0.08f);
                        bar.setAlpha(1f);
                    } else {
                        bar.setAlpha(1f);
                    }
                    float target = Math.max(0.10f, Math.min(0.95f, p / 100f));
                    bar.setPivotX(0f);
                    bar.animate().scaleX(target).setDuration(180).start();
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) applyBar.run();
        else mainHandler.post(applyBar);
    }
    private void styleNativeFloatBall() {
        if (nativeFloatBall == null || nativeFloatIcon == null) return;
        int accent = currentDarkUi ? 0xFF60A5FA : 0xFF0A84FF;
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        bg.setColor(currentDarkUi ? 0xF2181E2E : 0xF2FFFFFF);
        bg.setStroke(dp(1), currentDarkUi ? 0x2EFFFFFF : 0x1A0F172A);
        nativeFloatBall.setBackground(bg);
        nativeFloatIcon.setColorFilter(accent);
        if (nativeFloatDot != null) {
            android.graphics.drawable.GradientDrawable dotBg = new android.graphics.drawable.GradientDrawable();
            dotBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            dotBg.setColor(accent);
            nativeFloatDot.setBackground(dotBg);
        }
    }

    private void resetNativeFloatFade() {
        if (nativeFloatBall == null) return;
        nativeFloatBall.removeCallbacks(floatFadeRunnable);
        nativeFloatBall.animate().cancel();
        nativeFloatBall.setAlpha(1.0f);
        nativeFloatBall.postDelayed(floatFadeRunnable, 4000);
    }

    private void setupNativeFloatBall() {
        int size = dp(50);
        nativeFloatBall = new FrameLayout(this);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
        android.content.SharedPreferences prefs = getSharedPreferences("lumen_prefs", MODE_PRIVATE);
        int savedX = prefs.getInt("float_x", dp(16));
        int savedY = prefs.getInt("float_y", dp(420));
        lp.leftMargin = savedX;
        lp.topMargin = savedY;
        nativeFloatBall.setLayoutParams(lp);
        nativeFloatBall.setElevation(dp(8));
        nativeFloatBall.setVisibility(View.GONE);

        nativeFloatIcon = new android.widget.ImageView(this);
        nativeFloatIcon.setImageResource(R.drawable.ic_float_compass);
        nativeFloatIcon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(dp(28), dp(28), android.view.Gravity.CENTER);
        nativeFloatBall.addView(nativeFloatIcon, ilp);

        styleNativeFloatBall();

        nativeFloatBall.setOnTouchListener(new View.OnTouchListener() {
            float dX, dY, startX, startY;
            boolean moved;
            @Override
            public boolean onTouch(View v, android.view.MotionEvent ev) {
                switch (ev.getActionMasked()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        resetNativeFloatFade();
                        FrameLayout.LayoutParams curLp = (FrameLayout.LayoutParams) v.getLayoutParams();
                        dX = curLp.leftMargin - ev.getRawX();
                        dY = curLp.topMargin - ev.getRawY();
                        startX = ev.getRawX();
                        startY = ev.getRawY();
                        moved = false;
                        return true;
                    case android.view.MotionEvent.ACTION_MOVE:
                        if (Math.abs(ev.getRawX() - startX) > dp(5) || Math.abs(ev.getRawY() - startY) > dp(5)) {
                            moved = true;
                        }
                        int maxW = Math.max(dp(60), rootLayout.getWidth() - v.getWidth() - dp(8));
                        int maxH = Math.max(dp(120), rootLayout.getHeight() - v.getHeight() - navInsetPx - dp(12));
                        int nx = Math.max(dp(8), Math.min(maxW, Math.round(ev.getRawX() + dX)));
                        int ny = Math.max(statusInsetPx + dp(8), Math.min(maxH, Math.round(ev.getRawY() + dY)));
                        FrameLayout.LayoutParams moveLp = (FrameLayout.LayoutParams) v.getLayoutParams();
                        moveLp.leftMargin = nx;
                        moveLp.topMargin = ny;
                        v.setLayoutParams(moveLp);
                        return true;
                    case android.view.MotionEvent.ACTION_UP:
                        resetNativeFloatFade();
                        FrameLayout.LayoutParams endLp = (FrameLayout.LayoutParams) v.getLayoutParams();
                        getSharedPreferences("lumen_prefs", MODE_PRIVATE).edit()
                            .putInt("float_x", endLp.leftMargin)
                            .putInt("float_y", endLp.topMargin)
                            .apply();
                        if (!moved) {
                            lastOverlayFullscreen = false;
                            updateUiWebViewBounds();
                            emitToolbarAction("menu", "");
                        }
                        return true;
                }
                return false;
            }
        });
        rootLayout.addView(nativeFloatBall);
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        // Auto Picture-in-Picture when a fullscreen video is playing
        if (customFullscreenView != null && Build.VERSION.SDK_INT >= 26) {
            enterPipModeNow();
        }
    }

    private void enterPipModeNow() {
        if (Build.VERSION.SDK_INT < 26) {
            Toast.makeText(this, "PiP requires Android 8+", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            android.app.PictureInPictureParams.Builder b = new android.app.PictureInPictureParams.Builder();
            b.setAspectRatio(new android.util.Rational(16, 9));
            enterPictureInPictureMode(b.build());
        } catch (Throwable e) {
            Toast.makeText(this, "Picture-in-Picture unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private void showNativeLockCurtain(boolean show) {
        try {
            if (rootLayout == null) return;
            if (show) {
                if (nativeLockCurtain == null) {
                    nativeLockCurtain = new FrameLayout(this);
                    nativeLockCurtain.setBackgroundColor(Color.parseColor("#0B0B0D"));
                    nativeLockCurtain.setClickable(true);
                    nativeLockCurtain.setFocusable(true);
                    android.widget.LinearLayout col = new android.widget.LinearLayout(this);
                    col.setOrientation(android.widget.LinearLayout.VERTICAL);
                    col.setGravity(android.view.Gravity.CENTER);
                    TextView ttl = new TextView(this);
                    ttl.setText("Smart Browser Locked");
                    ttl.setTextColor(Color.WHITE);
                    ttl.setTextSize(19f);
                    ttl.setTypeface(null, android.graphics.Typeface.BOLD);
                    ttl.setGravity(android.view.Gravity.CENTER);
                    TextView sub = new TextView(this);
                    sub.setText("Tap to unlock with Biometrics");
                    sub.setTextColor(Color.parseColor("#A1A1AA"));
                    sub.setTextSize(13f);
                    sub.setPadding(0, dpToPx(8), 0, 0);
                    sub.setGravity(android.view.Gravity.CENTER);
                    col.addView(ttl);
                    col.addView(sub);
                    nativeLockCurtain.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, android.view.Gravity.CENTER));
                    nativeLockCurtain.setOnClickListener(v -> {
                        biometricUnlockedThisSession = false;
                        triggerBiometricLockIfNeeded();
                    });
                    rootLayout.addView(nativeLockCurtain, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                }
                nativeLockCurtain.setVisibility(View.VISIBLE);
                bringToFrontIfNeeded(nativeLockCurtain);
            } else if (nativeLockCurtain != null) {
                nativeLockCurtain.setVisibility(View.GONE);
            }
        } catch (Throwable ignored) {}
    }

    private void triggerBiometricLockIfNeeded() {
        try {
            android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            boolean bioOn = sp.getBoolean("biometric_lock", false);
            if (!bioOn) { showNativeLockCurtain(false); return; }
            if (biometricUnlockedThisSession) { showNativeLockCurtain(false); return; }
            if (Build.VERSION.SDK_INT < 28) { showNativeLockCurtain(false); return; }

            showNativeLockCurtain(true);
            biometricUnlockedThisSession = true; // prevent re-entrancy while prompt is open
            android.hardware.biometrics.BiometricPrompt prompt = new android.hardware.biometrics.BiometricPrompt.Builder(this)
                .setTitle("Unlock Smart Browser")
                .setSubtitle("Use Fingerprint or Face to unlock")
                .setNegativeButton("Cancel", getMainExecutor(), (d, w) -> {
                    biometricUnlockedThisSession = false;
                    moveTaskToBack(true);
                })
                .build();
            prompt.authenticate(new android.os.CancellationSignal(), getMainExecutor(),
                new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                    @Override public void onAuthenticationSucceeded(android.hardware.biometrics.BiometricPrompt.AuthenticationResult result) {
                        biometricUnlockedThisSession = true;
                        showNativeLockCurtain(false);
                    }
                    @Override public void onAuthenticationError(int errorCode, CharSequence errString) {
                        biometricUnlockedThisSession = false;
                        if (errorCode != android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS
                                && errorCode != android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_HW_NOT_PRESENT) {
                            moveTaskToBack(true);
                        } else {
                            biometricUnlockedThisSession = true;
                            showNativeLockCurtain(false);
                        }
                    }
                });
        } catch (Throwable ignored) {
            biometricUnlockedThisSession = true;
            showNativeLockCurtain(false);
        }
    }

    private void triggerIncognitoLockPromptIfNeeded() {
        try {
            android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            boolean incLockOn = sp.getBoolean("incognito_lock_enabled", false);
            if (!incLockOn || !nativeToolbarIncognito || incognitoUnlockedThisSession) return;
            final String savedPin = sp.getString("incognito_lock_pin", "");
            final boolean allowBio = sp.getBoolean("incognito_lock_bio", true);
            if (savedPin.isEmpty() && !allowBio) return;

            final boolean isDark = nativeToolbarDark || nativeToolbarIncognito;
            final android.app.Dialog lockDlg = new android.app.Dialog(this, android.R.style.Theme_NoTitleBar);
            lockDlg.setCancelable(false);
            lockDlg.setCanceledOnTouchOutside(false);

            android.widget.LinearLayout root = new android.widget.LinearLayout(this);
            root.setOrientation(android.widget.LinearLayout.VERTICAL);
            root.setGravity(android.view.Gravity.CENTER);
            root.setBackgroundColor(Color.parseColor("#0D0B14"));
            root.setPadding(dpToPx(28), dpToPx(28), dpToPx(28), dpToPx(28));

            FrameLayout badge = makeIconBox("incognito_hat", Color.parseColor("#C084FC"), Color.argb(46, 168, 85, 247), 64, 32, 20);
            root.addView(badge, new android.widget.LinearLayout.LayoutParams(dpToPx(64), dpToPx(64)));

            TextView ttl = new TextView(this);
            ttl.setText("Incognito Locked");
            ttl.setTextColor(Color.WHITE);
            ttl.setTextSize(21f);
            ttl.setTypeface(null, android.graphics.Typeface.BOLD);
            ttl.setPadding(0, dpToPx(16), 0, dpToPx(6));
            root.addView(ttl);

            TextView sub = new TextView(this);
            sub.setText(savedPin.isEmpty() ? "Verify with Biometrics to open Incognito" : "Enter your Incognito PIN or use Biometrics");
            sub.setTextColor(Color.parseColor("#A1A1AA"));
            sub.setTextSize(13f);
            sub.setGravity(android.view.Gravity.CENTER);
            sub.setPadding(0, 0, 0, dpToPx(20));
            root.addView(sub);

            final android.widget.EditText pinEt = new android.widget.EditText(this);
            if (!savedPin.isEmpty()) {
                pinEt.setHint("Enter PIN / Password");
                pinEt.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
                pinEt.setTextColor(Color.WHITE);
                pinEt.setHintTextColor(Color.parseColor("#71717A"));
                pinEt.setTextSize(16f);
                pinEt.setGravity(android.view.Gravity.CENTER);
                pinEt.setBackground(makeRoundBg(Color.parseColor("#1B1726"), 16, Color.argb(90, 168, 85, 247), 1));
                pinEt.setPadding(dpToPx(16), dpToPx(13), dpToPx(16), dpToPx(13));
                android.widget.LinearLayout.LayoutParams pLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pLp.bottomMargin = dpToPx(12);
                root.addView(pinEt, pLp);

                TextView unlockBtn = new TextView(this);
                unlockBtn.setText("Unlock Incognito");
                unlockBtn.setTextColor(Color.WHITE);
                unlockBtn.setTextSize(14.5f);
                unlockBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                unlockBtn.setGravity(android.view.Gravity.CENTER);
                unlockBtn.setBackground(makeLiquidAccentPill(Color.parseColor("#A855F7"), Color.parseColor("#7C3AED"), 99));
                unlockBtn.setPadding(dpToPx(18), dpToPx(13), dpToPx(18), dpToPx(13));
                unlockBtn.setOnClickListener(v -> {
                    String entered = pinEt.getText().toString().trim();
                    if (savedPin.equals(entered)) {
                        hideSoftKeyboard(pinEt);
                        incognitoUnlockedThisSession = true;
                        lockDlg.dismiss();
                    } else {
                        Toast.makeText(MainActivity.this, "Incorrect PIN / Password", Toast.LENGTH_SHORT).show();
                        pinEt.setText("");
                    }
                });
                android.widget.LinearLayout.LayoutParams uLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                uLp.bottomMargin = dpToPx(10);
                root.addView(unlockBtn, uLp);
            }

            final Runnable launchBio = () -> {
                if (Build.VERSION.SDK_INT < 28) return;
                try {
                    android.hardware.biometrics.BiometricPrompt bp = new android.hardware.biometrics.BiometricPrompt.Builder(MainActivity.this)
                        .setTitle("Unlock Incognito")
                        .setSubtitle("Verify Fingerprint or Face")
                        .setNegativeButton("Use PIN", getMainExecutor(), (d, w) -> {})
                        .build();
                    bp.authenticate(new android.os.CancellationSignal(), getMainExecutor(),
                        new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                            @Override public void onAuthenticationSucceeded(android.hardware.biometrics.BiometricPrompt.AuthenticationResult result) {
                                incognitoUnlockedThisSession = true;
                                try { lockDlg.dismiss(); } catch (Throwable ignored) {}
                            }
                        });
                } catch (Throwable ignored) {}
            };

            if (allowBio && Build.VERSION.SDK_INT >= 28) {
                TextView bioBtn = new TextView(this);
                bioBtn.setText("Unlock with Fingerprint / Face");
                bioBtn.setTextColor(Color.parseColor("#D8B4FE"));
                bioBtn.setTextSize(13.5f);
                bioBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                bioBtn.setGravity(android.view.Gravity.CENTER);
                bioBtn.setBackground(makeRoundBg(Color.argb(38, 168, 85, 247), 99, Color.argb(90, 168, 85, 247), 1));
                bioBtn.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12));
                bioBtn.setOnClickListener(v -> launchBio.run());
                android.widget.LinearLayout.LayoutParams bLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bLp.bottomMargin = dpToPx(12);
                root.addView(bioBtn, bLp);
            }

            TextView exitBtn = new TextView(this);
            exitBtn.setText("Leave Incognito Mode");
            exitBtn.setTextColor(Color.parseColor("#94A3B8"));
            exitBtn.setTextSize(13f);
            exitBtn.setGravity(android.view.Gravity.CENTER);
            exitBtn.setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(10));
            exitBtn.setOnClickListener(v -> {
                hideSoftKeyboard(pinEt);
                lockDlg.dismiss();
                emitMenuAction("mIncognito", 0);
            });
            root.addView(exitBtn);

            lockDlg.setContentView(root);
            if (lockDlg.getWindow() != null) {
                lockDlg.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                lockDlg.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.parseColor("#0D0B14")));
            }
            lockDlg.show();
            if (allowBio && savedPin.isEmpty()) mainHandler.postDelayed(launchBio, 180);
        } catch (Throwable ignored) {}
    }

    @Override
    protected void onPause() {
        super.onPause();
        backgroundedAtMs = System.currentTimeMillis();
        lastBackgroundedMs = backgroundedAtMs;
        biometricUnlockedThisSession = false;
        incognitoUnlockedThisSession = false;
        mainHandler.removeCallbacks(gameCoverTicker);
        mainHandler.removeCallbacks(shortsCoverTicker);
        mainHandler.removeCallbacks(liveClockTicker);
        mainHandler.removeCallbacks(cricketTicker);
        String curUrl = "";
        try {
            if (activeContentWebView != null && activeContentWebView.getUrl() != null) {
                curUrl = activeContentWebView.getUrl().toLowerCase();
            }
        } catch (Throwable ignored) {}
        boolean isMediaSite = curUrl.contains("youtube.com") || curUrl.contains("youtu.be")
            || curUrl.contains("music.youtube") || curUrl.contains("soundcloud.com")
            || curUrl.contains("jiosaavn.com") || curUrl.contains("gaana.com")
            || curUrl.contains("wynk.in") || curUrl.contains("spotify.com");

        if (!suppressNextBgPlayOnBack && bgPlayEnabled && !onHomeScreen && activeContentWebView != null && (hasActiveAudibleMedia || isMediaSite)) {
            // Keep WebView timers + YouTube/Music media playing in background with Android Media Notification
            activeContentWebView.resumeTimers();
            activeContentWebView.onResume();
            startBgService(activePageTitle);
            final WebView bgWv = activeContentWebView;
            Runnable kickPlay = () -> {
                if (bgPlayEnabled && bgWv != null) {
                    bgWv.evaluateJavascript(
                        "(function(){var els=document.querySelectorAll('video,audio');for(var i=0;i<els.length;i++){var m=els[i];if(m&&m.paused&&m.currentTime>0&&!m.ended){try{m.play();}catch(e){}}}})();",
                        null
                    );
                }
            };
            bgWv.postDelayed(kickPlay, 220);
            bgWv.postDelayed(kickPlay, 750);
        } else {
            suppressNextBgPlayOnBack = false;
        stopBgService();
            for (WebView wv : tabWebViews.values()) {
                wv.onPause();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        stopBgService();
        // v82: Immediate Biometric Lock & Incognito Lock (0s delay!)
        if (lastBackgroundedMs > 0) {
            triggerBiometricLockIfNeeded();
            if (nativeToolbarIncognito) triggerIncognitoLockPromptIfNeeded();
        }
        mainHandler.removeCallbacks(liveClockTicker);
        mainHandler.postDelayed(liveClockTicker, 1000L);
        for (WebView wv : tabWebViews.values()) {
            wv.onResume();
        }
        if (backgroundedAtMs > 0 && (System.currentTimeMillis() - backgroundedAtMs) > 5000) {
            syncNativeUiNow();
        }
    }

    @Override
    protected void onDestroy() {
        if (currentInstanceRef != null && currentInstanceRef.get() == this) {
            currentInstanceRef.clear();
            currentInstanceRef = null;
        }
        mainHandler.removeCallbacksAndMessages(null);
        destroyHiddenSkWebView();
        if (rootLayout != null && preDrawGate != null && rootLayout.getViewTreeObserver().isAlive()) {
            rootLayout.getViewTreeObserver().removeOnPreDrawListener(preDrawGate);
            preDrawGate = null;
        }
        if (nativeFloatBall != null) {
            nativeFloatBall.removeCallbacks(floatFadeRunnable);
            nativeFloatBall.animate().cancel();
        }
        if (loadingScrim != null) {
            if (loadingScrimTimeout != null) {
                loadingScrim.removeCallbacks(loadingScrimTimeout);
                loadingScrimTimeout = null;
            }
            loadingScrim.animate().cancel();
        }
        if (connectivityManager != null && networkCallback != null) {
            try { connectivityManager.unregisterNetworkCallback(networkCallback); } catch (Throwable ignored) {}
            networkCallback = null;
        }
        if (suggestionExecutor != null) {
            suggestionExecutor.shutdownNow();
            suggestionExecutor = null;
        }
        if (imageExecutor != null) {
            imageExecutor.shutdownNow();
            imageExecutor = null;
        }
        if (fileUploadCallback != null) {
            try { fileUploadCallback.onReceiveValue(null); } catch (Throwable ignored) {}
            fileUploadCallback = null;
        }
        if (pendingGeoCallback != null) {
            try { pendingGeoCallback.invoke(pendingGeoOrigin, false, false); } catch (Throwable ignored) {}
            pendingGeoCallback = null;
            pendingGeoOrigin = null;
        }
        if (pendingMediaRequest != null) {
            try { pendingMediaRequest.deny(); } catch (Throwable ignored) {}
            pendingMediaRequest = null;
            pendingMediaGrantList = null;
        }
        stopBgService();
        stopDnsVpnService();
        clearHistoryPending.clear();
        activeContentWebView = null;
        for (WebView wv : new ArrayList<>(tabWebViews.values())) {
            destroyWebViewSafely(wv);
        }
        tabWebViews.clear();
        // v85: no hidden uiWebView to destroy
        if (globalDownloadListener != null) {
            try { SmartDownloadManager.getInstance(this).removeListener(globalDownloadListener); } catch (Throwable ignored) {}
            globalDownloadListener = null;
        }
        super.onDestroy();
    }

    private void startBgService(String title) {
        try {
            Intent i = new Intent(this, BgMediaService.class);
            i.setAction(BgMediaService.ACTION_START);
            i.putExtra(BgMediaService.EXTRA_TITLE, title != null && !title.isEmpty() ? title : "Smart Browser");
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(i);
            } else {
                startService(i);
            }
        } catch (Exception ignored) {}
    }

    private void stopBgService() {
        try {
            Intent i = new Intent(this, BgMediaService.class);
            i.setAction(BgMediaService.ACTION_STOP);
            startService(i);
        } catch (Exception ignored) {}
    }

    private long lastBackPressMs = 0;

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        handleBackAction();
    }

    private void clearSearchBarFocus() {
        try {
            if (rootLayout != null) {
                rootLayout.setFocusable(true);
                rootLayout.setFocusableInTouchMode(true);
                rootLayout.requestFocus();
            }
            if (nativeTopInput != null) {
                nativeTopInput.setCursorVisible(false);
                nativeTopInput.clearFocus();
                hideSoftKeyboard(nativeTopInput);
            }
            if (nativeDockInput != null) {
                nativeDockInput.setCursorVisible(false);
                nativeDockInput.clearFocus();
                hideSoftKeyboard(nativeDockInput);
            }
        } catch (Throwable ignored) {}
    }

    private void handleBackAction() {
        if ((nativeTopInput != null && nativeTopInput.hasFocus()) || (nativeDockInput != null && nativeDockInput.hasFocus())) {
            clearSearchBarFocus();
            return;
        }
        if (customFullscreenView != null) {
            exitFullscreenVideo();
            return;
        }
        if (!onHomeScreen && activeContentWebView != null) {
            if (activeContentWebView.canGoBack()) {
                activeContentWebView.goBack();
            } else {
                pauseAllWebMediaNow();
                try { activeContentWebView.loadUrl("about:blank"); } catch (Throwable ignored) {}
                goHomeNative();
            }
            return;
        }
        // Stop all media/background audio when exiting via Back button
        suppressNextBgPlayOnBack = true;
        pauseAllWebMediaNow();
        moveTaskToBack(true);
    }

    private void pauseAllWebMediaNow() {
        try {
            hasActiveAudibleMedia = false;
            stopBgService();
            final String pauseJs = "(function(){try{var els=document.querySelectorAll('video,audio');for(var i=0;i<els.length;i++){try{els[i].pause();}catch(e){}}}catch(e){}})();";
            for (WebView wv : tabWebViews.values()) {
                if (wv != null) {
                    try { wv.evaluateJavascript(pauseJs, null); } catch (Throwable ignored) {}
                }
            }
            if (activeContentWebView != null) {
                try { activeContentWebView.evaluateJavascript(pauseJs, null); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    private void exitFullscreenVideo() {
        if (customFullscreenView != null) {
            fullscreenHost.removeView(customFullscreenView);
            customFullscreenView = null;
        }
        fullscreenHost.setVisibility(View.GONE);
        if (customViewCallback != null) {
            try { customViewCallback.onCustomViewHidden(); } catch (Exception ignored) {}
            customViewCallback = null;
        }
        enableEdgeToEdge();
        setSystemBarIconsDark(lastDarkIcons);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private WebView getOrCreateTabWebView(String tabKey) {
        if (tabKey == null || tabKey.isEmpty()) tabKey = "reg_1";
        WebView existing = tabWebViews.get(tabKey);
        if (existing != null) {
            return existing;
        }

        // Evict least-recently-used tab WebView if pool exceeds adaptive maxLiveTabs
        if (tabWebViews.size() >= maxLiveTabs) {
            String oldestKey = null;
            for (String k : tabWebViews.keySet()) {
                if (!k.equals(activeTabKey)) {
                    oldestKey = k;
                    break;
                }
            }
            if (oldestKey != null) {
                WebView old = tabWebViews.remove(oldestKey);
                if (old != null) {
                    clearHistoryPending.remove(old);
                    destroyWebViewSafely(old);
                }
            }
        }

        WebView wv = new BgWebView(this);
        wv.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        wv.setVisibility(View.GONE);
        configureContentWebView(wv, tabKey);
        contentHost.addView(wv);
        tabWebViews.put(tabKey, wv);
        return wv;
    }

    private void switchActiveWebView(String tabKey) {
        WebView target = getOrCreateTabWebView(tabKey);
        activeTabKey = tabKey;
        activeContentWebView = target;
        try {
            target.onResume();
            target.resumeTimers();
        } catch (Throwable ignored) {}
        for (Map.Entry<String, WebView> entry : tabWebViews.entrySet()) {
            entry.getValue().setVisibility(entry.getKey().equals(tabKey) ? View.VISIBLE : View.GONE);
        }
        applySettingsToWebView(target);
        pushNavState(target);
        if (loadingScrim != null && loadingScrim.getVisibility() == View.VISIBLE) loadingScrim.bringToFront();
    }

    private void applySettingsToWebView(WebView wv) {
        if (wv == null) return;
        WebSettings s = wv.getSettings();
        s.setTextZoom(Math.max(50, Math.min(200, pageZoomPercent)));
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        String desiredUa = resolveActiveUserAgent();
        if (desiredUa != null && !desiredUa.isEmpty() && !desiredUa.equals(s.getUserAgentString())) {
            s.setUserAgentString(desiredUa);
        }
        boolean jsAllow = !"block".equals(sitePerms.optString("javascript", "allow"));
        s.setJavaScriptEnabled(jsAllow);
        boolean autoplayBlock = "block".equals(sitePerms.optString("autoplay", "allow"));
        s.setMediaPlaybackRequiresUserGesture(autoplayBlock);
        boolean popupsAllow = "allow".equals(sitePerms.optString("popups", "block"));
        s.setJavaScriptCanOpenWindowsAutomatically(popupsAllow);
        boolean thirdParty = "allow".equals(sitePerms.optString("cookies", "block"));
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, thirdParty);
        s.setCacheMode(incognitoMode
            ? WebSettings.LOAD_NO_CACHE
            : (isNetworkOnline ? WebSettings.LOAD_DEFAULT : WebSettings.LOAD_CACHE_ELSE_NETWORK));
    }

    private void pushNavState(WebView view) {
        if (view != activeContentWebView) return;
        cachedCanGoBack = view.canGoBack();
        boolean canFwd = view.canGoForward();
        String url = view.getUrl();
        String title = view.getTitle();
        if (title != null && !title.isEmpty()) activePageTitle = title;
        cacheSslCert(view);

        onNativeNavStateDirect(url, title, cachedCanGoBack, canFwd);
    }

    private void cacheSslCert(WebView view) {
        try {
            SslCertificate cert = view.getCertificate();
            if (cert == null) {
                cachedSslJson = "";
                return;
            }
            JSONObject o = new JSONObject();
            o.put("cn", cert.getIssuedTo() != null ? cert.getIssuedTo().getCName() : "");
            o.put("org", cert.getIssuedTo() != null ? cert.getIssuedTo().getOName() : "");
            String issuerO = cert.getIssuedBy() != null ? cert.getIssuedBy().getOName() : "";
            String issuerCn = cert.getIssuedBy() != null ? cert.getIssuedBy().getCName() : "";
            o.put("issuer", !issuerO.isEmpty() ? issuerO : issuerCn);
            o.put("issuerCn", issuerCn);
            o.put("validFrom", cert.getValidNotBeforeDate() != null ? cert.getValidNotBeforeDate().toString() : "");
            o.put("validUntil", cert.getValidNotAfterDate() != null ? cert.getValidNotAfterDate().toString() : "");
            if (Build.VERSION.SDK_INT >= 29) {
                java.security.cert.X509Certificate x509 = cert.getX509Certificate();
                if (x509 != null) {
                    byte[] ser = x509.getSerialNumber().toByteArray();
                    StringBuilder sbSer = new StringBuilder();
                    for (int i = 0; i < ser.length; i++) {
                        if (i > 0) sbSer.append(":");
                        sbSer.append(String.format("%02X", ser[i]));
                    }
                    o.put("serial", sbSer.toString());
                    byte[] digest = java.security.MessageDigest.getInstance("SHA-256").digest(x509.getEncoded());
                    StringBuilder sbSha = new StringBuilder();
                    for (int i = 0; i < digest.length; i++) {
                        if (i > 0) sbSha.append(":");
                        sbSha.append(String.format("%02X", digest[i]));
                    }
                    o.put("sha256", sbSha.toString());
                }
            }
            cachedSslJson = o.toString();
        } catch (Exception e) {
            cachedSslJson = "";
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureContentWebView(WebView wv, final String tabKey) {
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setGeolocationEnabled(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        wv.setBackgroundColor(Color.WHITE);
        syncWebViewColorScheme(wv);
        if (mobileUa.isEmpty()) {
            mobileUa = s.getUserAgentString().replace("; wv", "");
        }
        s.setUserAgentString(desktopMode ? DESKTOP_UA : mobileUa);

        wv.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (wv == activeContentWebView && !onHomeScreen && !floatModeActive) {
                long now = System.currentTimeMillis();
                if (now < ignoreScrollUntilMs) return;
                int dy = scrollY - oldScrollY;
                if (!topBarHidden && dy > dp(16) && scrollY > dp(48)) {
                    ignoreScrollUntilMs = now + 450L;
                    setNativeToolbarHidden(true);
                } else if (topBarHidden && (dy < -dp(14) || scrollY <= dp(6))) {
                    ignoreScrollUntilMs = now + 450L;
                    setNativeToolbarHidden(false);
                }
            }
        });

        wv.setFindListener((activeMatchOrdinal, numberOfMatches, isDoneCounting) -> {
            if (wv == activeContentWebView && isDoneCounting) {
                int current = numberOfMatches > 0 ? (activeMatchOrdinal + 1) : 0;
                if (nativeFindCountTv != null) nativeFindCountTv.setText(current + "/" + numberOfMatches);
            }
        });

        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (request == null || request.getUrl() == null) return false;
                Uri uri = request.getUrl();
                String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase() : "";
                if ("http".equals(scheme)) {
                    android.content.SharedPreferences hsp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
                    String host = uri.getHost() != null ? uri.getHost().toLowerCase() : "";
                    if (hsp.getBoolean("https_only_mode", false) && !tempAllowHttpHosts.contains(host)) {
                        String upgraded = "https://" + uri.toString().substring(7);
                        lastHttpsUpgradedUrl = upgraded;
                        view.loadUrl(upgraded);
                        return true;
                    }
                    return false;
                }
                if ("https".equals(scheme) || "about".equals(scheme)) {
                    return false;
                }
                if ("intent".equals(scheme)) {
                    try {
                        Intent intent = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME);
                        if (intent != null) {
                            if (intent.resolveActivity(getPackageManager()) != null) {
                                startActivity(intent);
                                return true;
                            }
                            String fallback = intent.getStringExtra("browser_fallback_url");
                            if (fallback != null && !fallback.isEmpty()) {
                                view.loadUrl(fallback);
                                return true;
                            }
                        }
                    } catch (Exception ignored) {}
                    return true;
                }
                // External schemes: mailto, tel, sms, whatsapp, upi, market, etc.
                try {
                    Intent ext = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(ext);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "No app found to open link", Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                if (adBlockEnabled && !isCurrentSiteAdWhitelisted() && request != null && request.getUrl() != null) {
                    String url = request.getUrl().toString();
                    AdBlockEngine.BlockType type = AdBlockEngine.classify(url, true, blockTrackers);
                    if (type != AdBlockEngine.BlockType.NONE) {
                        final String host = request.getUrl().getHost();
                        runOnUiThread(() -> {
                            if (smartState != null) {
                                smartState.blockedCount++;
                                if (nhShieldCntTv != null) nhShieldCntTv.setText(String.valueOf(smartState.blockedCount));
                            }
                        });
                        return new WebResourceResponse("text/plain", "utf-8",
                            new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8)));
                    }
                }
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                if (view == activeContentWebView) {
                    hasActiveAudibleMedia = false;
                    updateLoadingBar(12);
                }
            }

            @Override
            public void onPageCommitVisible(WebView view, String url) {
                super.onPageCommitVisible(view, url);
                if (clearHistoryPending.remove(view)) {
                    try { view.clearHistory(); } catch (Throwable ignored) {}
                    pushNavState(view);
                }
                if (view == activeContentWebView) {
                    showLoadingCover(false);
                }
            }

            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                super.doUpdateVisitedHistory(view, url, isReload);
                if (!isReload && url != null && url.contains("youtube.com/shorts/")) {
                    if (!url.equals(lastShortsUrl)) {
                        lastShortsUrl = url;
                        shortsSwipeCount++;
                        long nowMs = System.currentTimeMillis();
                        if (shortsSwipeCount >= nextShortsAdTarget && (nowMs - lastShortsAdShownAtMs) >= 180000L) {
                            shortsSwipeCount = 0;
                            lastShortsAdShownAtMs = nowMs;
                            nextShortsAdTarget = 15 + new java.util.Random().nextInt(6); // 15-20 videos + 3m cooldown
                            runOnUiThread(() -> showInterstitialOnShortsSwipe());
                        }
                    }
                }
                pushNavState(view);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                pushNavState(view);
                if (view == activeContentWebView) {
                    String title = view.getTitle();
                    onNativePageFinishedDirect(url, title);
                }
                syncWebViewColorScheme(view);
                if (forceDarkEnabled) injectForceDark(view, true);
                if (zapperEnabled) injectZapper(view, true);
                injectPasswordManagerHook(view, url);
                if (adBlockEnabled) view.evaluateJavascript(AdBlockEngine.getCosmeticAdHideJs(true), null);
                if (blockPopups) view.evaluateJavascript(AdBlockEngine.getCookiePopupHideJs(true), null);
                if (bgPlayEnabled) injectBgPlayKeepAlive(view);
                injectNotificationPermission(view);
                if (forceZoomEnabled) injectForceZoom(view);
                final WebView capWv = view;
                final String capKey = tabKey;
                view.postDelayed(() -> captureTabThumbnail(capWv, capKey), 450);
                if (view == activeContentWebView) {
                    showLoadingCover(false);
                    updateLoadingBar(100);
                }
                if (readerEnabled && view == activeContentWebView) {
                    injectReaderMode(view, true, readerFontSize, readerTheme);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request == null || !request.isForMainFrame()) return;
                if (view == activeContentWebView) {
                    showLoadingCover(false);
                    updateLoadingBar(100);
                    evalUiJs("window.onNativeLoadProgress && window.onNativeLoadProgress(100)");
                }
                final String failingUrl = request.getUrl() != null ? request.getUrl().toString() : "";
                final String desc = (Build.VERSION.SDK_INT >= 23 && error != null && error.getDescription() != null)
                    ? error.getDescription().toString()
                    : "No internet connection";
                boolean httpsOnlyOn = getSharedPreferences("smart_native_prefs", MODE_PRIVATE).getBoolean("https_only_mode", false);
                boolean isHttpsUpgradeFail = httpsOnlyOn && failingUrl.startsWith("https://") && (
                    failingUrl.equals(lastHttpsUpgradedUrl)
                    || desc.contains("ERR_CONNECTION_REFUSED")
                    || desc.contains("ERR_SSL")
                    || desc.contains("ERR_CERT")
                    || desc.contains("ERR_CONNECTION_RESET")
                    || desc.contains("ERR_EMPTY_RESPONSE")
                );
                final String bg = currentDarkUi ? "#0D0D0F" : "#EEF2FB";
                final String card = currentDarkUi ? "rgba(24,24,27,0.96)" : "rgba(255,255,255,0.96)";
                final String fg = currentDarkUi ? "#F8FAFC" : "#0F172A";
                final String muted = currentDarkUi ? "#A1A1AA" : "#64748B";
                final String safeUrl = failingUrl.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
                final String safeDesc = desc.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                final String jsUrl = failingUrl.replace("\\", "\\\\").replace("'", "\\'");
                String bodyHtml;
                if (isHttpsUpgradeFail) {
                    bodyHtml = "<div class='card'><div class='ico' style='background:rgba(245,158,11,.16);color:#F59E0B;'>🔒</div>"
                        + "<h2>HTTP-Only Website Blocked</h2>"
                        + "<p>This website does not support secure <b>HTTPS</b>, so <b>HTTPS-Only Mode</b> blocked it.</p>"
                        + "<p style='font-size:12.5px;margin-top:6px;'><b>How to fix:</b> Tap <b>Continue to HTTP</b> below to open this site once, or disable <b>HTTPS-Only Mode</b> in <b>Settings → Privacy &amp; Power</b>.</p>"
                        + "<p class='url'>" + safeUrl + "</p>"
                        + "<div class='row'>"
                        + "<button class='sec' onclick=\"if(window.SmartErr)SmartErr.goBack();else history.back();\">Go Back</button>"
                        + "<button class='pri' style='background:#F59E0B;' onclick=\"if(window.SmartErr)SmartErr.continueHttp('" + jsUrl + "');\">Continue to HTTP</button>"
                        + "</div></div>";
                } else {
                    bodyHtml = "<div class='card'><div class='ico'>⚡</div><h2>You're Offline</h2>"
                        + "<p>" + safeDesc + "</p><p class='url'>" + safeUrl + "</p>"
                        + "<div class='row'>"
                        + "<button class='sec' onclick=\"if(window.SmartErr)SmartErr.goBack();else history.back();\">Go Back</button>"
                        + "<button class='pri' onclick=\"if(window.SmartErr)SmartErr.retry('" + jsUrl + "');else location.reload();\">Retry</button>"
                        + "</div></div>";
                }
                String html = "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
                    + "<style>body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;padding:24px;box-sizing:border-box;"
                    + "font-family:-apple-system,system-ui,sans-serif;background:" + bg + ";color:" + fg + ";}"
                    + ".card{max-width:350px;width:100%;padding:26px 22px;border-radius:24px;background:" + card + ";"
                    + "box-shadow:0 18px 42px rgba(0,0,0,.18);text-align:center;}"
                    + ".ico{width:54px;height:54px;margin:0 auto 14px;border-radius:16px;background:rgba(10,132,255,.14);color:#0A84FF;"
                    + "display:grid;place-items:center;font-size:24px;font-weight:700;}"
                    + "h2{margin:0 0 8px;font-size:19px;}p{margin:0 0 6px;font-size:13.5px;color:" + muted + ";line-height:1.5;word-break:break-word;}"
                    + ".url{font-size:11.5px;opacity:.75;margin:10px 0 18px;}"
                    + ".row{display:flex;gap:10px;justify-content:center;}"
                    + "button{border:0;border-radius:14px;padding:11px 16px;font-size:13.5px;font-weight:650;cursor:pointer;}"
                    + ".pri{background:#0A84FF;color:#fff;flex:1;}"
                    + ".sec{background:rgba(127,127,127,.18);color:" + fg + ";}</style></head><body>"
                    + bodyHtml + "</body></html>";
                try {
                    view.loadDataWithBaseURL("about:smart-error", html, "text/html", "utf-8", null);
                } catch (Throwable ignored) {}
            }

            @Override
            public boolean onRenderProcessGone(WebView view, android.webkit.RenderProcessGoneDetail detail) {
                if (view != null) {
                    tabWebViews.values().remove(view);
                    destroyWebViewSafely(view);
                    if (view == activeContentWebView) {
                        activeContentWebView = null;
                        goHomeNative();
                    }
                }
                return true;
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
                if (view == activeContentWebView) {
                    updateLoadingBar(newProgress);
                    if (newProgress >= 55) showLoadingCover(false);
                }
            }
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                if ("block".equals(sitePerms.optString("popups", "block")) && !isUserGesture) {
                    return false;
                }
                final WebView temp = new WebView(MainActivity.this);
                final boolean[] destroyed = new boolean[]{ false };
                final Runnable cleanup = () -> {
                    if (!destroyed[0]) {
                        destroyed[0] = true;
                        destroyWebViewSafely(temp);
                    }
                };
                temp.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                        if (req != null && req.getUrl() != null) {
                            String target = req.getUrl().toString();
                            evalUiJs(
                                "window.openUrlInNewTabFromNative && window.openUrlInNewTabFromNative(" +
                                    JSONObject.quote(target) + ")"
                            );
                        }
                        mainHandler.removeCallbacks(cleanup);
                        mainHandler.post(cleanup);
                        return true;
                    }
                });
                mainHandler.postDelayed(cleanup, 5000);
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(temp);
                resultMsg.sendToTarget();
                return true;
            }

            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                if (fileUploadCallback != null) {
                    fileUploadCallback.onReceiveValue(null);
                }
                fileUploadCallback = filePathCallback;
                try {
                    Intent intent = fileChooserParams.createIntent();
                    startActivityForResult(intent, REQ_FILE_CHOOSER);
                    return true;
                } catch (Exception e) {
                    fileUploadCallback = null;
                    Toast.makeText(MainActivity.this, "Cannot open file chooser", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }

            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customFullscreenView != null) {
                    exitFullscreenVideo();
                }
                customFullscreenView = view;
                customViewCallback = callback;
                fullscreenHost.addView(view, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ));
                fullscreenHost.setVisibility(View.VISIBLE);
                fullscreenHost.bringToFront();
                if (Build.VERSION.SDK_INT >= 30) {
                    WindowInsetsController ctrl = getWindow().getInsetsController();
                    if (ctrl != null) {
                        ctrl.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                        ctrl.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    }
                } else {
                    getWindow().getDecorView().setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    );
                }
            }

            @Override
            public void onHideCustomView() {
                exitFullscreenVideo();
            }

            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                String locPerm = sitePerms.optString("location", "ask");
                if ("block".equals(locPerm)) {
                    callback.invoke(origin, false, false);
                    return;
                }
                Runnable grantWithRuntime = () -> {
                    if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        callback.invoke(origin, true, false);
                    } else {
                        pendingGeoOrigin = origin;
                        pendingGeoCallback = callback;
                        requestPermissions(new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        }, REQ_PERM_GEO);
                    }
                };
                if ("allow".equals(locPerm)) {
                    grantWithRuntime.run();
                } else {
                    new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Location Permission")
                        .setMessage("Allow " + origin + " to access your location?")
                        .setPositiveButton("Allow", (d, w) -> grantWithRuntime.run())
                        .setNegativeButton("Block", (d, w) -> callback.invoke(origin, false, false))
                        .setOnCancelListener(d -> callback.invoke(origin, false, false))
                        .show();
                }
            }

            @Override
            public void onPermissionRequest(PermissionRequest request) {
                runOnUiThread(() -> handleWebMediaPermission(request));
            }
        });

        wv.setOnLongClickListener(v -> {
            WebView.HitTestResult hit = wv.getHitTestResult();
            if (hit == null) return false;
            int type = hit.getType();
            String extra = hit.getExtra();
            if (type == WebView.HitTestResult.IMAGE_TYPE
                || type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE
                || type == WebView.HitTestResult.SRC_ANCHOR_TYPE) {
                Handler h = new Handler(Looper.getMainLooper()) {
                    @Override
                    public void handleMessage(Message msg) {
                        Bundle b = msg.getData();
                        String href = b != null ? b.getString("url", "") : "";
                        String src = b != null ? b.getString("src", "") : "";
                        String title = b != null ? b.getString("title", "") : "";
                        if ((type == WebView.HitTestResult.IMAGE_TYPE || type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE)
                            && (src == null || src.isEmpty())) {
                            src = extra != null ? extra : "";
                        }
                        if (type == WebView.HitTestResult.SRC_ANCHOR_TYPE && (href == null || href.isEmpty())) {
                            href = extra != null ? extra : "";
                        }
                        String menuType = (src != null && !src.isEmpty()) ? "image" : "link";
                        if (menuType.equals("link") && (href == null || href.isEmpty())) return;
                        showNativeContextMenuDialog(menuType, src == null ? "" : src, href == null ? "" : href, title == null ? "" : title);
                    }
                };
                wv.requestFocusNodeHref(h.obtainMessage());
                return true;
            }
            return false;
        });

        try {
            wv.addJavascriptInterface(new Object() {
                @JavascriptInterface public void goBack() {
                    runOnUiThread(() -> handleBackAction());
                }
                @JavascriptInterface public void retry(final String u) {
                    runOnUiThread(() -> {
                        if (activeContentWebView != null && u != null && !u.isEmpty()) activeContentWebView.loadUrl(u);
                    });
                }
                @JavascriptInterface public void onCredentialsCaptured(final String host, final String user, final String pass) {
                    runOnUiThread(() -> handleCapturedCredentials(host, user, pass));
                }
                @JavascriptInterface public void continueHttp(final String httpsUrl) {
                    runOnUiThread(() -> {
                        try {
                            String httpUrl = (httpsUrl != null && httpsUrl.startsWith("https://"))
                                ? ("http://" + httpsUrl.substring(8)) : httpsUrl;
                            Uri u = Uri.parse(httpUrl);
                            if (u.getHost() != null) tempAllowHttpHosts.add(u.getHost().toLowerCase());
                            if (activeContentWebView != null && httpUrl != null) activeContentWebView.loadUrl(httpUrl);
                        } catch (Throwable ignored) {}
                    });
                }
            }, "SmartErr");
        } catch (Throwable ignored) {}

        wv.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            String fileName = resolveSmartDownloadFileName(url, contentDisposition, mimeType);
            String fixedMime = (mimeType == null || mimeType.isEmpty() || "application/octet-stream".equalsIgnoreCase(mimeType))
                ? SmartDownloadManager.guessMimeFromName(fileName) : mimeType;
            String sizeLabel = contentLength > 0
                ? SmartDownloadManager.formatSize(contentLength)
                : "Downloading";
            enqueueDownload(url, userAgent, fixedMime, fileName, sizeLabel, contentLength);
        });
    }

    private void handleWebMediaPermission(PermissionRequest request) {
        String camPerm = sitePerms.optString("camera", "ask");
        String micPerm = sitePerms.optString("microphone", "ask");
        String originKey = request.getOrigin() != null ? request.getOrigin().toString() : "site";
        boolean alreadyAllowedThisSession = sessionMediaAllowedOrigins.contains(originKey);

        List<String> toGrant = new ArrayList<>();
        List<String> needRuntime = new ArrayList<>();
        boolean needAsk = false;

        for (String res : request.getResources()) {
            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(res)) {
                if ("block".equals(camPerm)) continue;
                toGrant.add(res);
                if (!"allow".equals(camPerm) && !alreadyAllowedThisSession) needAsk = true;
                if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    needRuntime.add(Manifest.permission.CAMERA);
                }
            } else if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(res)) {
                if ("block".equals(micPerm)) continue;
                toGrant.add(res);
                if (!"allow".equals(micPerm) && !alreadyAllowedThisSession) needAsk = true;
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    needRuntime.add(Manifest.permission.RECORD_AUDIO);
                }
            } else if (PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID.equals(res)) {
                toGrant.add(res);
            }
        }

        if (toGrant.isEmpty()) {
            request.deny();
            return;
        }

        Runnable proceed = () -> {
            sessionMediaAllowedOrigins.add(originKey);
            if (needRuntime.isEmpty()) {
                try {
                    request.grant(toGrant.toArray(new String[0]));
                } catch (Exception ignored) {}
            } else {
                pendingMediaRequest = request;
                pendingMediaGrantList = toGrant;
                requestPermissions(needRuntime.toArray(new String[0]), REQ_PERM_MEDIA);
            }
        };

        if (needAsk) {
            new AlertDialog.Builder(this)
                .setTitle("Site Permission")
                .setMessage("Allow " + originKey + " to use Microphone / Camera?")
                .setPositiveButton("Allow", (d, w) -> proceed.run())
                .setNegativeButton("Block", (d, w) -> request.deny())
                .setOnCancelListener(d -> request.deny())
                .show();
        } else {
            proceed.run();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERM_GEO && pendingGeoCallback != null) {
            boolean granted = false;
            for (int r : grantResults) {
                if (r == PackageManager.PERMISSION_GRANTED) { granted = true; break; }
            }
            pendingGeoCallback.invoke(pendingGeoOrigin, granted, false);
            pendingGeoCallback = null;
            pendingGeoOrigin = null;
        } else if (requestCode == REQ_PERM_MEDIA && pendingMediaRequest != null) {
            boolean allGranted = grantResults.length > 0;
            for (int r : grantResults) {
                if (r != PackageManager.PERMISSION_GRANTED) { allGranted = false; break; }
            }
            if (allGranted && pendingMediaGrantList != null) {
                pendingMediaRequest.grant(pendingMediaGrantList.toArray(new String[0]));
            } else {
                pendingMediaRequest.deny();
            }
            pendingMediaRequest = null;
            pendingMediaGrantList = null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_FILE_CHOOSER) {
            if (fileUploadCallback != null) {
                Uri[] results = null;
                if (resultCode == RESULT_OK && data != null) {
                    ClipData clip = data.getClipData();
                    if (clip != null && clip.getItemCount() > 0) {
                        results = new Uri[clip.getItemCount()];
                        for (int i = 0; i < clip.getItemCount(); i++) {
                            results[i] = clip.getItemAt(i).getUri();
                        }
                    } else if (data.getData() != null) {
                        results = new Uri[]{ data.getData() };
                    }
                }
                fileUploadCallback.onReceiveValue(results);
                fileUploadCallback = null;
            }
        } else if (requestCode == REQ_VPN_DNS) {
            if (resultCode == RESULT_OK && pendingDohUrl != null && pendingDohUrl.startsWith("https://")) {
                launchDnsVpnService(pendingDohUrl, pendingDnsName);
            } else {
                notifyDnsStatusChanged(false, "Off", LumenDnsVpnService.getResolvedCount());
                Toast.makeText(this, "VPN permission needed for App-Only DNS", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQ_IMPORT_BOOKMARKS) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                importBookmarksFromHtmlUri(data.getData());
            }
        } else if (requestCode == REQ_VOICE_SEARCH) {
            if (resultCode == RESULT_OK && data != null) {
                ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (matches != null && !matches.isEmpty()) {
                    final String spoken = matches.get(0);
                    navigateNative(spoken);
                }
            }
        }
    }

    private void ensureGlobalDownloadListener() {
        if (globalDownloadListener != null) return;
        globalDownloadListener = new SmartDownloadManager.Listener() {
            @Override public void onDownloadsUpdated() {}
            @Override public void onDownloadStarted(SmartDownloadManager.DownloadItem item) {
                showChromeDownloadBar("Downloading " + item.fileName, "Details", Color.parseColor("#0A84FF"),
                    v -> openNativeDownloadsDialog("{}"));
            }
            @Override public void onDownloadCompleted(SmartDownloadManager.DownloadItem item) {
                showChromeDownloadBar("Downloaded " + item.fileName, "Open", Color.parseColor("#10B981"),
                    v -> openDownloadedItemSmart(item));
            }
            @Override public void onDownloadFailed(SmartDownloadManager.DownloadItem item, String reason) {
                showChromeDownloadBar("Failed: " + item.fileName, "Details", Color.parseColor("#EF4444"),
                    v -> openNativeDownloadsDialog("{}"));
            }
        };
        SmartDownloadManager.getInstance(this).addListener(globalDownloadListener);
    }

    private void showChromeDownloadBar(String message, String actionText, int actionColor, View.OnClickListener actionClick) {
        runOnUiThread(() -> {
            try {
                if (rootLayout == null) return;
                if (chromeDlSnackbar != null) {
                    if (chromeDlSnackbarHide != null) mainHandler.removeCallbacks(chromeDlSnackbarHide);
                    try { rootLayout.removeView(chromeDlSnackbar); } catch (Throwable ignored) {}
                    chromeDlSnackbar = null;
                }
                boolean dark = nativeToolbarDark;
                int bg = dark ? Color.parseColor("#1E293B") : Color.parseColor("#FFFFFF");
                int stroke = dark ? Color.argb(40, 255, 255, 255) : Color.argb(30, 15, 23, 42);
                int ink = dark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");

                android.widget.LinearLayout bar = new android.widget.LinearLayout(this);
                bar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                bar.setGravity(android.view.Gravity.CENTER_VERTICAL);
                bar.setBackground(makeRoundBg(bg, 18, stroke, 1));
                bar.setPadding(dpToPx(14), dpToPx(11), dpToPx(12), dpToPx(11));
                if (Build.VERSION.SDK_INT >= 21) bar.setElevation(dpToPx(8));

                FrameLayout ic = makeIconBox("download", actionColor, Color.argb(28, Color.red(actionColor), Color.green(actionColor), Color.blue(actionColor)), 30, 15, 99);
                android.widget.LinearLayout.LayoutParams icLp = new android.widget.LinearLayout.LayoutParams(dpToPx(30), dpToPx(30));
                icLp.rightMargin = dpToPx(10);
                bar.addView(ic, icLp);

                TextView msgTv = new TextView(this);
                msgTv.setText(message);
                msgTv.setTextColor(ink);
                msgTv.setTextSize(13f);
                msgTv.setTypeface(null, android.graphics.Typeface.BOLD);
                msgTv.setSingleLine(true);
                msgTv.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
                bar.addView(msgTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView actTv = new TextView(this);
                actTv.setText(actionText);
                actTv.setTextColor(actionColor);
                actTv.setTextSize(13f);
                actTv.setTypeface(null, android.graphics.Typeface.BOLD);
                actTv.setPadding(dpToPx(10), dpToPx(4), dpToPx(4), dpToPx(4));
                actTv.setOnClickListener(v -> {
                    try { rootLayout.removeView(bar); } catch (Throwable ignored) {}
                    chromeDlSnackbar = null;
                    if (actionClick != null) actionClick.onClick(v);
                });
                bar.addView(actTv);

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = android.view.Gravity.BOTTOM;
                lp.leftMargin = dpToPx(14);
                lp.rightMargin = dpToPx(14);
                lp.bottomMargin = nativeToolbarTopMode
                    ? Math.max(dpToPx(18), navInsetPx + dpToPx(12))
                    : Math.max(dpToPx(126), navInsetPx + dpToPx(118));
                chromeDlSnackbar = bar;
                bar.setAlpha(0f);
                bar.setTranslationY(dpToPx(18));
                rootLayout.addView(bar, lp);
                bar.animate().alpha(1f).translationY(0f).setDuration(220).start();

                chromeDlSnackbarHide = () -> {
                    if (chromeDlSnackbar == bar) {
                        bar.animate().alpha(0f).translationY(dpToPx(16)).setDuration(200).withEndAction(() -> {
                            try { rootLayout.removeView(bar); } catch (Throwable ignored) {}
                            if (chromeDlSnackbar == bar) chromeDlSnackbar = null;
                        }).start();
                    }
                };
                mainHandler.postDelayed(chromeDlSnackbarHide, 4800L);
            } catch (Throwable ignored) {}
        });
    }

    private void enqueueDownload(String url, String userAgent, String mimeType, String fileName, String sizeLabel) {
        enqueueDownload(url, userAgent, mimeType, fileName, sizeLabel, -1L);
    }

    private void enqueueDownload(String url, String userAgent, String mimeType, String fileName, String sizeLabel, long contentLength) {
        try {
            ensureGlobalDownloadListener();
            if (Build.VERSION.SDK_INT >= 33) {
                if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    try {
                        requestPermissions(new String[]{ android.Manifest.permission.POST_NOTIFICATIONS }, REQ_PERM_NOTIF);
                    } catch (Throwable ignored) {}
                }
            }
            String cookies = "";
            try { cookies = CookieManager.getInstance().getCookie(url); } catch (Throwable ignored) {}
            SmartDownloadManager.DownloadItem item = SmartDownloadManager.getInstance(this)
                .enqueue(url, userAgent, cookies, mimeType, fileName, contentLength);
            String ref = "smart:" + item.id;
            // v85: SmartDownloadManager already tracks all downloads natively
        } catch (Exception e) {
            Toast.makeText(this, "Download failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateUiOverlayBounds(boolean fullscreen) {
        lastOverlayFullscreen = fullscreen;
        updateUiWebViewBounds();
    }

    private void captureTabThumbnail(WebView wv, final String tabKey) {
        if (isFinishing() || isDestroyed() || wv == null || tabKey == null || wv.getWidth() <= 0 || wv.getHeight() <= 0) return;
        Bitmap bmp = null;
        try {
            int srcW = wv.getWidth();
            int srcH = Math.min(wv.getHeight(), (int) (srcW * 1.15f));
            int dstW = isLowRamDevice ? 190 : 240;
            int dstH = Math.max(130, (int) (dstW * ((float) srcH / srcW)));
            bmp = Bitmap.createBitmap(dstW, dstH, Bitmap.Config.RGB_565);
            Canvas canvas = new Canvas(bmp);
            canvas.drawColor(Color.WHITE);
            float scale = (float) dstW / srcW;
            canvas.scale(scale, scale);
            canvas.translate(-wv.getScrollX(), -wv.getScrollY());
            wv.draw(canvas);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, isLowRamDevice ? 54 : 62, baos);
            String b64 = "data:image/jpeg;base64," + Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
            evalUiJs(
                "window.onNativeTabThumb && window.onNativeTabThumb(" +
                    JSONObject.quote(tabKey) + "," + JSONObject.quote(b64) + ")"
            );
        } catch (Throwable ignored) {
        } finally {
            if (bmp != null && !bmp.isRecycled()) {
                bmp.recycle();
            }
        }
    }

    private void injectBgPlayKeepAlive(WebView wv) {
        if (wv == null) return;
        String js =
            "(function(){if(window.__lumenBgKeep)return;window.__lumenBgKeep=true;" +
            "try{Object.defineProperty(document,'hidden',{get:function(){return false;},configurable:true});" +
            "Object.defineProperty(document,'visibilityState',{get:function(){return 'visible';},configurable:true});}catch(e){}" +
            "document.addEventListener('visibilitychange',function(e){e.stopImmediatePropagation();},true);" +
            "window.addEventListener('visibilitychange',function(e){e.stopImmediatePropagation();},true);" +
            "document.addEventListener('webkitvisibilitychange',function(e){e.stopImmediatePropagation();},true);" +
            "function __chkAud(){try{var els=document.querySelectorAll('video,audio'),ok=false;" +
            "for(var i=0;i<els.length;i++){var m=els[i];if(!m.paused&&!m.ended&&!m.muted&&m.volume>0.01&&m.readyState>=2){ok=true;break;}}" +
            "if(window.LumenNative&&window.LumenNative.setMediaPlayingState)window.LumenNative.setMediaPlayingState(ok);}catch(e){}}" +
            "['play','playing','pause','ended','volumechange','emptied'].forEach(function(ev){" +
            "document.addEventListener(ev,__chkAud,true);});" +
            "if(window.__lumenBgTimer){clearInterval(window.__lumenBgTimer);}" +
            "window.__lumenBgTimer=setInterval(__chkAud,2000);" +
            "window.addEventListener('pagehide',function(){if(window.__lumenBgTimer){clearInterval(window.__lumenBgTimer);window.__lumenBgTimer=null;}window.__lumenBgKeep=false;},{once:true});" +
            "})();";
        wv.evaluateJavascript(js, null);
    }

    private void injectNotificationPermission(WebView wv) {
        if (wv == null) return;
        String perm = sitePerms.optString("notifications", "ask");
        String jsPerm = "block".equals(perm) ? "denied" : ("allow".equals(perm) ? "granted" : "default");
        String js =
            "(function(){try{" +
            "window.__lumenNotifPerm='" + jsPerm + "';" +
            "var _LN=function(title,opts){" +
            "  if(window.__lumenNotifPerm!=='granted')return;" +
            "  var b=(opts&&opts.body)?String(opts.body):'';" +
            "  if(window.LumenNative&&window.LumenNative.showWebNotification){" +
            "    window.LumenNative.showWebNotification(String(title||'Notification'),b,location.hostname||'');" +
            "  }" +
            "};" +
            "Object.defineProperty(_LN,'permission',{get:function(){return window.__lumenNotifPerm;},configurable:true});" +
            "_LN.requestPermission=function(cb){" +
            "  if(window.__lumenNotifPerm==='granted'||window.__lumenNotifPerm==='denied'){" +
            "    if(cb)try{cb(window.__lumenNotifPerm);}catch(e){}" +
            "    return Promise.resolve(window.__lumenNotifPerm);" +
            "  }" +
            "  return new Promise(function(res){" +
            "    window.__lumenNotifResolve=function(p){window.__lumenNotifPerm=p;if(cb)try{cb(p);}catch(e){}res(p);};" +
            "    if(window.LumenNative&&window.LumenNative.requestWebNotificationPermission){" +
            "      window.LumenNative.requestWebNotificationPermission(location.hostname||'this site');" +
            "    }else{window.__lumenNotifResolve('denied');}" +
            "  });" +
            "};" +
            "window.Notification=_LN;" +
            "}catch(e){}})();";
        wv.evaluateJavascript(js, null);
    }

    private void syncWebViewColorScheme(WebView wv) {
        if (wv == null) return;
        try {
            boolean appDark = isCurrentDark();
            WebSettings s = wv.getSettings();
            if (Build.VERSION.SDK_INT >= 33) {
                // Only allow algorithmic darkening when user explicitly enables Force Dark
                s.setAlgorithmicDarkeningAllowed(forceDarkEnabled);
            } else if (Build.VERSION.SDK_INT >= 29) {
                s.setForceDark(forceDarkEnabled ? WebSettings.FORCE_DARK_ON : WebSettings.FORCE_DARK_OFF);
            }
            wv.setBackgroundColor(appDark ? Color.parseColor("#1F1F1F") : Color.WHITE);
            String scheme = appDark ? "dark" : "light";
            String js = "(function(){try{" +
                "document.documentElement.style.colorScheme='" + scheme + "';" +
                "var m=document.querySelector('meta[name=\"color-scheme\"]');" +
                "if(!m){m=document.createElement('meta');m.name='color-scheme';(document.head||document.documentElement).appendChild(m);}" +
                "m.content='" + scheme + "';" +
                "}catch(e){}})();";
            wv.evaluateJavascript(js, null);
        } catch (Throwable ignored) {}
    }

    private void syncAllWebViewsColorScheme() {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                android.app.UiModeManager umm = (android.app.UiModeManager) getSystemService(Context.UI_MODE_SERVICE);
                if (umm != null && smartState != null) {
                    int mode = android.app.UiModeManager.MODE_NIGHT_AUTO;
                    if ("dark".equals(smartState.theme)) mode = android.app.UiModeManager.MODE_NIGHT_YES;
                    else if ("light".equals(smartState.theme)) mode = android.app.UiModeManager.MODE_NIGHT_NO;
                    umm.setApplicationNightMode(mode);
                }
            }
        } catch (Throwable ignored) {}
        try {
            for (WebView wv : tabWebViews.values()) {
                syncWebViewColorScheme(wv);
            }
        } catch (Throwable ignored) {}
    }

    private void injectForceDark(WebView wv, boolean on) {
        if (wv == null) return;
        if (Build.VERSION.SDK_INT >= 33) {
            try { wv.getSettings().setAlgorithmicDarkeningAllowed(on); } catch (Throwable ignored) {}
        } else if (Build.VERSION.SDK_INT >= 29) {
            try { wv.getSettings().setForceDark(on ? WebSettings.FORCE_DARK_ON : WebSettings.FORCE_DARK_OFF); } catch (Throwable ignored) {}
        }
        String js = on
            ? "(function(){try{" +
              "var bg=getComputedStyle(document.body||document.documentElement).backgroundColor||'';" +
              "var m=bg.match(/rgba?\\((\\d+),\\s*(\\d+),\\s*(\\d+)(?:,\\s*([\\d.]+))?\\)/);" +
              "if(m){var a=m[4]!==undefined?parseFloat(m[4]):1;var lum=(0.299*+m[1]+0.587*+m[2]+0.114*+m[3]);if(a>0.5&&lum<85){var ex=document.getElementById('lumen_dark');if(ex)ex.remove();return;}}" +
              "var s=document.getElementById('lumen_dark');if(!s){s=document.createElement('style');s.id='lumen_dark';s.textContent='html{filter:invert(1) hue-rotate(180deg)!important;background:#121212!important}img,video,picture,svg,iframe,canvas{filter:invert(1) hue-rotate(180deg)!important}';(document.head||document.documentElement).appendChild(s);}" +
              "}catch(e){}})();"
            : "(function(){var s=document.getElementById('lumen_dark');if(s)s.remove();})();";
        wv.evaluateJavascript(js, null);
    }

    private void injectZapper(WebView wv, boolean on) {
        if (wv == null) return;
        String js = on
            ? "(function(){" +
              "window._lzapStack=window._lzapStack||[];" +
              "var hl=document.getElementById('lumen_zap_hl');" +
              "if(!hl){hl=document.createElement('div');hl.id='lumen_zap_hl';hl.style.cssText='position:fixed;pointer-events:none;z-index:2147483646;border:2px dashed #f59e0b;background:rgba(245,158,11,0.16);border-radius:8px;display:none;transition:all .1s ease;';document.documentElement.appendChild(hl);}" +
              "if(window._lzap)return;" +
              "function pickTarget(el){" +
              "  if(!el||el===document.body||el===document.documentElement||el.id==='lumen_zap_hl')return null;" +
              "  var cur=el;" +
              "  while(cur&&cur.parentElement&&cur.parentElement!==document.body&&cur.parentElement!==document.documentElement){" +
              "    var r=cur.getBoundingClientRect();" +
              "    if(r.width>=36&&r.height>=24)break;" +
              "    cur=cur.parentElement;" +
              "  }" +
              "  if(!cur||cur===document.body||cur===document.documentElement)return null;" +
              "  var rect=cur.getBoundingClientRect();" +
              "  if(rect.width>window.innerWidth*0.98&&rect.height>window.innerHeight*0.92)return null;" +
              "  return cur;" +
              "}" +
              "function showHl(el){" +
              "  var t=pickTarget(el);" +
              "  if(!t){hl.style.display='none';return;}" +
              "  var r=t.getBoundingClientRect();" +
              "  hl.style.display='block';hl.style.left=r.left+'px';hl.style.top=r.top+'px';hl.style.width=r.width+'px';hl.style.height=r.height+'px';" +
              "}" +
              "window._lzapHover=function(e){showHl(e.target);};" +
              "window._lzap=function(e){" +
              "  e.preventDefault();e.stopPropagation();e.stopImmediatePropagation();" +
              "  var t=pickTarget(e.target);" +
              "  if(!t)return;" +
              "  hl.style.display='none';" +
              "  window._lzapStack.push({el:t,disp:t.style.display,op:t.style.opacity,tr:t.style.transition});" +
              "  t.style.transition='opacity .16s ease,transform .16s ease';t.style.opacity='0';" +
              "  setTimeout(function(){t.style.display='none';},150);" +
              "};" +
              "document.addEventListener('pointerdown',window._lzapHover,true);" +
              "document.addEventListener('mouseover',window._lzapHover,true);" +
              "document.addEventListener('click',window._lzap,true);" +
              "})();"
            : "(function(){" +
              "if(window._lzap){document.removeEventListener('click',window._lzap,true);window._lzap=null;}" +
              "if(window._lzapHover){document.removeEventListener('pointerdown',window._lzapHover,true);document.removeEventListener('mouseover',window._lzapHover,true);window._lzapHover=null;}" +
              "var hl=document.getElementById('lumen_zap_hl');if(hl)hl.remove();" +
              "})();";
        wv.evaluateJavascript(js, null);
    }

    private void undoNativeZapper(WebView wv) {
        if (wv == null) return;
        String js =
            "(function(){" +
            "if(!window._lzapStack||!window._lzapStack.length)return 0;" +
            "var item=window._lzapStack.pop();" +
            "if(item&&item.el){item.el.style.display=item.disp||'';item.el.style.opacity=item.op||'';item.el.style.transition=item.tr||'';}" +
            "return window._lzapStack.length;" +
            "})();";
        wv.evaluateJavascript(js, null);
    }

    private void resetNativeZapper(WebView wv) {
        if (wv == null) return;
        String js =
            "(function(){" +
            "if(!window._lzapStack)return;" +
            "while(window._lzapStack.length){" +
            "  var item=window._lzapStack.pop();" +
            "  if(item&&item.el){item.el.style.display=item.disp||'';item.el.style.opacity=item.op||'';item.el.style.transition=item.tr||'';}" +
            "}" +
            "})();";
        wv.evaluateJavascript(js, null);
    }

    private void injectForceZoom(WebView wv) {
        if (wv == null) return;
        String js = "(function(){var m=document.querySelector('meta[name=\"viewport\"]');" +
            "if(!m){m=document.createElement('meta');m.name='viewport';document.head.appendChild(m);}" +
            "m.setAttribute('content','width=device-width,initial-scale=1,maximum-scale=5,user-scalable=yes');})();";
        wv.evaluateJavascript(js, null);
    }

    private void injectReaderMode(WebView wv, boolean on, int fontSize, String themeMode) {
        if (wv == null) return;
        if (!on) {
            wv.evaluateJavascript(
                "(function(){var r=document.getElementById('lumen_reader_overlay');if(r)r.remove();document.body.style.overflow='';document.documentElement.style.overflow='';})();",
                null
            );
            return;
        }
        String mode = themeMode != null ? themeMode : (readerSepia ? "sepia" : "light");
        String bg = "dark".equals(mode) ? "#11151D" : ("sepia".equals(mode) ? "#F4ECD8" : "#FAFBFD");
        String fg = "dark".equals(mode) ? "#E2E8F0" : ("sepia".equals(mode) ? "#3B2F23" : "#181D27");
        String muted = "dark".equals(mode) ? "#94A3B8" : ("sepia".equals(mode) ? "#7A644B" : "#64748B");
        String border = "dark".equals(mode) ? "rgba(255,255,255,0.12)" : ("sepia".equals(mode) ? "rgba(92,68,42,0.18)" : "rgba(15,23,42,0.10)");
        int safeFont = Math.max(12, Math.min(24, fontSize));
        String js =
            "(function(){" +
            "var curUrl=location.href;" +
            "var ov=document.getElementById('lumen_reader_overlay');" +
            "if(ov && ov.getAttribute('data-url')!==curUrl){ov.remove();ov=null;}" +
            "if(!ov){" +
            "  var esc=function(s){return String(s||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');};" +
            "  var badSel='nav,header,footer,aside,script,style,noscript,form,iframe,button,.nav,.menu,.sidebar,.comments,.ad,.ads,[role=\"navigation\"],[aria-hidden=\"true\"]';" +
            "  var cands=Array.from(document.querySelectorAll('article,main,[role=\"main\"],.article-body,.post-content,.entry-content,section,div'));" +
            "  var best=null,bestScore=0;" +
            "  for(var i=0;i<cands.length;i++){" +
            "    var c=cands[i];if(c.closest(badSel))continue;" +
            "    var ps=c.querySelectorAll('p');if(ps.length<2)continue;" +
            "    var score=0;for(var j=0;j<ps.length;j++){var t=(ps[j].innerText||'').trim();if(t.length>40)score+=t.length;}" +
            "    var tag=c.tagName.toLowerCase();if(tag==='article'||tag==='main')score*=1.4;" +
            "    if(score>bestScore){bestScore=score;best=c;}" +
            "  }" +
            "  var root=best||document.querySelector('article,main,[role=\"main\"]')||document.body;" +
            "  var nodes=Array.from(root.querySelectorAll('h1,h2,h3,h4,p,blockquote,li,pre,img'));" +
            "  var seen=new Set(),blocks=[],words=0;" +
            "  for(var k=0;k<nodes.length&&blocks.length<180;k++){" +
            "    var el=nodes[k];if(el.closest(badSel))continue;" +
            "    var tag=el.tagName.toLowerCase();" +
            "    if(tag==='img'){" +
            "      var src=el.currentSrc||el.src||'';var nw=el.naturalWidth||el.width||0;" +
            "      if(src&&src.indexOf('http')===0&&nw>=220&&!seen.has(src)){" +
            "        seen.add(src);blocks.push('<figure style=\"margin:18px 0\"><img src=\"'+esc(src)+'\" style=\"max-width:100%;height:auto;border-radius:12px;display:block;margin:0 auto\"></figure>');" +
            "      }continue;" +
            "    }" +
            "    if(el.offsetParent===null&&tag!=='h1')continue;" +
            "    var txt=(el.innerText||'').replace(/\\s+/g,' ').trim();" +
            "    if(txt.length<(tag[0]==='h'?8:24)||seen.has(txt))continue;" +
            "    seen.add(txt);words+=txt.split(' ').length;" +
            "    if(tag==='h1'||tag==='h2')blocks.push('<h2 style=\"font-size:1.28em;line-height:1.3;margin:22px 0 10px;font-weight:700\">'+esc(txt)+'</h2>');" +
            "    else if(tag==='h3'||tag==='h4')blocks.push('<h3 style=\"font-size:1.1em;line-height:1.35;margin:18px 0 8px;font-weight:700\">'+esc(txt)+'</h3>');" +
            "    else if(tag==='blockquote')blocks.push('<blockquote style=\"margin:16px 0;padding:10px 14px;border-left:3px solid #0A84FF;opacity:.9;font-style:italic\">'+esc(txt)+'</blockquote>');" +
            "    else if(tag==='pre')blocks.push('<pre style=\"overflow-x:auto;padding:12px;border-radius:10px;background:rgba(127,127,127,.14);font-size:.85em;line-height:1.5\">'+esc(txt)+'</pre>');" +
            "    else if(tag==='li')blocks.push('<p style=\"margin:0 0 10px;padding-left:14px\">• '+esc(txt)+'</p>');" +
            "    else blocks.push('<p style=\"margin:0 0 15px\">'+esc(txt)+'</p>');" +
            "  }" +
            "  var mins=Math.max(1,Math.round(words/210));" +
            "  var host=esc(location.hostname.replace(/^www\\./,''));" +
            "  var h1El=document.querySelector('article h1,main h1,h1');" +
            "  var titleTxt=esc((h1El&&h1El.innerText.trim())||document.title||'Reader View');" +
            "  var bodyHtml=blocks.length?blocks.join(''):'<p style=\"opacity:.75\">No readable article text detected on this page.</p>';" +
            "  ov=document.createElement('div');ov.id='lumen_reader_overlay';ov.setAttribute('data-url',curUrl);" +
            "  ov.style.cssText='position:fixed;inset:0;z-index:2147483647;overflow-y:auto;-webkit-overflow-scrolling:touch;padding:max(24px,env(safe-area-inset-top)) 20px 88px;font-family:Georgia,\"Iowan Old Style\",serif;line-height:1.78;box-sizing:border-box;transition:background .22s ease,color .22s ease;';" +
            "  ov.innerHTML='<article style=\"max-width:660px;margin:0 auto\">'" +
            "    +'<div id=\"lumen_rdr_meta\" style=\"font-family:-apple-system,system-ui,sans-serif;font-size:12px;font-weight:600;margin-bottom:8px;letter-spacing:.2px\">'+host+' · '+mins+' min read</div>'" +
            "    +'<h1 style=\"font-size:1.55em;line-height:1.25;margin:0 0 16px;padding-bottom:14px;border-bottom:1px solid '+'" + border + "'+';font-weight:700\">'+titleTxt+'</h1>'" +
            "    +bodyHtml+'</article>';" +
            "  document.body.appendChild(ov);document.body.style.overflow='hidden';document.documentElement.style.overflow='hidden';" +
            "}" +
            "ov.style.background='" + bg + "';ov.style.color='" + fg + "';ov.style.fontSize='" + safeFont + "px';" +
            "var meta=document.getElementById('lumen_rdr_meta');if(meta)meta.style.color='" + muted + "';" +
            "})();";
        wv.evaluateJavascript(js, null);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private class TouchPassAdContainer extends FrameLayout {
        TouchPassAdContainer(android.content.Context ctx) { super(ctx); }
    }

    private void loadSmartInterstitialAd() {
        try {
            InterstitialAd.load(this, ADMOB_INTERSTITIAL_TEST_UNIT_ID, new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(InterstitialAd ad) {
                        smartInterstitialAd = ad;
                    }
                    @Override
                    public void onAdFailedToLoad(LoadAdError err) {
                        smartInterstitialAd = null;
                    }
                });
        } catch (Throwable ignored) {}
    }

    private void showInterstitialOnShortsSwipe() {
        try {
            if (smartInterstitialAd != null) {
                if (activeContentWebView != null) {
                    try { activeContentWebView.evaluateJavascript("(function(){document.querySelectorAll('video,audio').forEach(function(m){try{m.pause();}catch(e){}});})();", null); } catch (Throwable ignored) {}
                }
                InterstitialAd ad = smartInterstitialAd;
                smartInterstitialAd = null;
                ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        loadSmartInterstitialAd();
                    }
                    @Override
                    public void onAdFailedToShowFullScreenContent(AdError adError) {
                        loadSmartInterstitialAd();
                    }
                });
                ad.show(MainActivity.this);
            } else {
                loadSmartInterstitialAd();
            }
        } catch (Throwable ignored) {}
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void initSmartNativeAd() {
        try {
            MobileAds.initialize(this, status -> { loadSmartNativeAd(); loadSmartInterstitialAd(); });
        } catch (Throwable ignored) {}
    }

    private void loadSmartNativeAd() {
        try {
            AdLoader adLoader = new AdLoader.Builder(this, ADMOB_NATIVE_TEST_UNIT_ID)
                .forNativeAd(ad -> {
                    if (isDestroyed() || isFinishing()) {
                        ad.destroy();
                        return;
                    }
                    if (smartNativeAd != null) {
                        smartNativeAd.destroy();
                    }
                    smartNativeAd = ad;
                    runOnUiThread(() -> bindSmartNativeAdView(ad));
                })
                .withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError error) {
                        smartAdLoaded = false;
                        runOnUiThread(() -> {
                            if (nativeHomeAdSlot != null) nativeHomeAdSlot.setVisibility(View.GONE);
                        });
                    }
                })
                .withNativeAdOptions(new NativeAdOptions.Builder()
                    .setMediaAspectRatio(NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_LANDSCAPE)
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .setVideoOptions(new VideoOptions.Builder().setStartMuted(true).build())
                    .build())
                .build();
            adLoader.loadAd(new AdRequest.Builder().build());
        } catch (Throwable ignored) {}
    }

    private void bindSmartNativeAdView(NativeAd ad) {
        try {
            if (smartNativeAdView != null && smartNativeAdView.getParent() != null) {
                ((android.view.ViewGroup) smartNativeAdView.getParent()).removeView(smartNativeAdView);
            }

            TouchPassAdContainer container = new TouchPassAdContainer(this);
            container.setVisibility(View.GONE);
            container.setClipToPadding(true);
            container.setClipChildren(true);
            final int radiusPx = dpToPx(12);
            final int borderPadPx = Math.max(3, Math.round(1.8f * getResources().getDisplayMetrics().density));
            if (Build.VERSION.SDK_INT >= 21) container.setElevation(0f);
            final int innerRadiusPx = Math.max(0, radiusPx - borderPadPx);
            container.setPadding(borderPadPx, borderPadPx, borderPadPx, borderPadPx);
            container.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
                }
            });
            container.setClipToOutline(true);

            NativeAdView adView = new NativeAdView(this);
            adView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            adView.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), innerRadiusPx);
                }
            });
            adView.setClipToOutline(true);

            LinearLayout cardCol = new LinearLayout(this);
            cardCol.setOrientation(LinearLayout.VERTICAL);
            cardCol.setBackgroundColor(Color.WHITE);
            cardCol.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

            FrameLayout mediaWrap = new FrameLayout(this);
            LinearLayout.LayoutParams mediaWrapLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
            mediaWrap.setLayoutParams(mediaWrapLp);
            mediaWrap.setBackgroundColor(Color.parseColor("#0F172A"));

            MediaView mediaView = new MediaView(this);
            mediaView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            mediaView.setImageScaleType(ImageView.ScaleType.CENTER_CROP);
            if (ad.getMediaContent() != null) {
                mediaView.setMediaContent(ad.getMediaContent());
                float ar = ad.getMediaContent().getAspectRatio();
                if (ar > 0.6f && ar < 3.0f) smartMediaAspectRatio = ar;
            }
            mediaWrap.addView(mediaView);
            adView.setMediaView(mediaView);
            smartMediaView = mediaView;

            TextView sponsoredBadge = new TextView(this);
            sponsoredBadge.setText("Sponsored");
            sponsoredBadge.setTextSize(11f);
            sponsoredBadge.setTextColor(Color.WHITE);
            sponsoredBadge.setTypeface(Typeface.DEFAULT_BOLD);
            sponsoredBadge.setPadding(dpToPx(10), dpToPx(4), dpToPx(10), dpToPx(4));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(Color.argb(184, 15, 23, 42));
            badgeBg.setCornerRadius(dpToPx(99));
            badgeBg.setStroke(dpToPx(1), Color.argb(64, 255, 255, 255));
            sponsoredBadge.setBackground(badgeBg);
            FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            badgeLp.gravity = Gravity.TOP | Gravity.START;
            badgeLp.setMargins(dpToPx(10), dpToPx(10), 0, 0);
            mediaWrap.addView(sponsoredBadge, badgeLp);

            AdChoicesView adChoices = new AdChoicesView(this);
            FrameLayout.LayoutParams acLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            acLp.gravity = Gravity.TOP | Gravity.END;
            acLp.setMargins(0, dpToPx(8), dpToPx(8), 0);
            mediaWrap.addView(adChoices, acLp);
            adView.setAdChoicesView(adChoices);

            cardCol.addView(mediaWrap);

            LinearLayout footer = new LinearLayout(this);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            footer.setGravity(Gravity.CENTER_VERTICAL);
            footer.setPadding(dpToPx(14), dpToPx(11), dpToPx(14), dpToPx(11));
            footer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(66)));

            LinearLayout textCol = new LinearLayout(this);
            textCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            textLp.setMarginEnd(dpToPx(10));
            textCol.setLayoutParams(textLp);

            TextView headline = new TextView(this);
            headline.setText(ad.getHeadline() != null ? ad.getHeadline() : "Sponsored");
            headline.setTextSize(14.5f);
            headline.setTypeface(Typeface.DEFAULT_BOLD);
            headline.setSingleLine(true);
            headline.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(headline);
            adView.setHeadlineView(headline);
            smartAdHeadline = headline;

            TextView body = new TextView(this);
            String sub = ad.getBody() != null ? ad.getBody() : (ad.getAdvertiser() != null ? ad.getAdvertiser() : "Learn more");
            body.setText(sub);
            body.setTextSize(12f);
            body.setSingleLine(true);
            body.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(body);
            adView.setBodyView(body);
            smartAdBody = body;

            footer.addView(textCol);

            Button cta = new Button(this);
            cta.setAllCaps(true);
            cta.setText(ad.getCallToAction() != null ? ad.getCallToAction() : "INSTALL");
            cta.setTextSize(12f);
            cta.setTypeface(Typeface.DEFAULT_BOLD);
            cta.setTextColor(Color.WHITE);
            cta.setMinHeight(0);
            cta.setMinimumHeight(0);
            cta.setMinWidth(0);
            cta.setMinimumWidth(0);
            cta.setPadding(dpToPx(18), dpToPx(9), dpToPx(18), dpToPx(9));
            GradientDrawable ctaBg = new GradientDrawable();
            ctaBg.setColor(Color.parseColor("#4F46E5"));
            ctaBg.setCornerRadius(dpToPx(99));
            cta.setBackground(ctaBg);
            footer.addView(cta);
            adView.setCallToActionView(cta);
            smartAdCta = cta;

            cardCol.addView(footer);
            smartAdFooter = footer;

            adView.addView(cardCol);

            // Solid outer white frame is provided by container padding + rounded background (never clipped by MediaView)
            adView.setNativeAd(ad);
            container.addView(adView);
            smartAdBorderOverlay = null;
            container.setLayerType(View.LAYER_TYPE_HARDWARE, null);

            smartNativeAdView = container;
            smartAdLoaded = true;
            applySmartAdTheme(smartAdLastDark);

            if (nativeHomeAdSlot != null) {
                if (nativeHomeAdSlot != null) nativeHomeAdSlot.setVisibility(View.VISIBLE);
                if (nativeHomeAdFallback != null) nativeHomeAdFallback.setVisibility(View.GONE);
                int mediaDp0 = Math.max(165, Math.min(220, Math.round(350f / smartMediaAspectRatio)));
                int totalDp0 = mediaDp0 + 66;
                container.setVisibility(View.VISIBLE);
                container.setAlpha(0f);
                container.setTranslationX(0f);
                container.setTranslationY(0f);
                if (Build.VERSION.SDK_INT >= 18) container.setClipBounds(null);
                nativeHomeAdSlot.addView(container, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, dpToPx(totalDp0)));
                container.animate().alpha(1f).setDuration(240).start();
            } else {
                rootLayout.addView(container, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, dpToPx(256)));
            }

            int mediaDp = Math.max(165, Math.min(220, Math.round(350f / smartMediaAspectRatio)));
            // v85: Native Ad card is embedded directly in Native Home ScrollView
        } catch (Throwable ignored) {}
    }

    private void applySmartAdTheme(boolean isDark) {
        smartAdLastDark = isDark;
        if (smartAdFooter == null || smartAdHeadline == null || smartAdBody == null) return;
        boolean amoled = isDark && isAmoledBlackEnabled();
        int adDarkBg = amoled ? Color.parseColor("#08080A") : Color.parseColor("#161618");
        if (isDark) {
            smartAdFooter.setBackgroundColor(adDarkBg);
            smartAdHeadline.setTextColor(Color.parseColor("#F8FAFC"));
            smartAdBody.setTextColor(Color.parseColor("#A1A1AA"));
        } else {
            smartAdFooter.setBackgroundColor(Color.WHITE);
            smartAdHeadline.setTextColor(Color.parseColor("#0F172A"));
            smartAdBody.setTextColor(Color.parseColor("#475569"));
        }
        if (smartNativeAdView != null) {
            GradientDrawable frameBg = new GradientDrawable();
            frameBg.setColor(isDark ? adDarkBg : Color.WHITE);
            frameBg.setCornerRadius(dpToPx(12));
            if (isDark) frameBg.setStroke(Math.max(1, dpToPx(1)), amoled ? Color.argb(38, 255, 255, 255) : Color.argb(24, 255, 255, 255));
            smartNativeAdView.setBackground(frameBg);
            if (Build.VERSION.SDK_INT >= 21) smartNativeAdView.setElevation(0f);
        }
    }

    private android.app.Dialog activeNativeTabsDialog = null;

    private android.graphics.drawable.GradientDrawable makeRoundBg(int fillColor, int radiusDp, int strokeColor, int strokeDp) {
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(dpToPx(radiusDp));
        if (strokeDp > 0 && strokeColor != 0) {
            gd.setStroke(Math.max(1, dpToPx(strokeDp)), strokeColor);
        }
        return gd;
    }

    private android.graphics.drawable.GradientDrawable makeTopRoundBg(int fillColor, int radiusDp, int strokeColor) {
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setColor(fillColor);
        float r = dpToPx(radiusDp);
        gd.setCornerRadii(new float[]{ r, r, r, r, 0, 0, 0, 0 });
        if (strokeColor != 0) {
            gd.setStroke(Math.max(1, dpToPx(1)), strokeColor);
        }
        return gd;
    }

    /** v74 Multi-Layer Liquid Glass Surface with Top Specular Highlight & Optical Depth */
    private android.graphics.drawable.LayerDrawable makeLiquidGlassSurface(int topFill, int bottomFill, int radiusDp, int strokeColor, int strokeDp, int topSpecularColor) {
        android.graphics.drawable.GradientDrawable base = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ topFill, bottomFill });
        float r = dpToPx(radiusDp);
        base.setCornerRadius(r);
        if (strokeDp > 0 && strokeColor != 0) {
            base.setStroke(Math.max(1, dpToPx(strokeDp)), strokeColor);
        }

        android.graphics.drawable.GradientDrawable sheen = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ topSpecularColor, Color.TRANSPARENT, Color.TRANSPARENT });
        float innerR = Math.max(0f, r - dpToPx(1));
        sheen.setCornerRadius(innerR);

        android.graphics.drawable.LayerDrawable ld = new android.graphics.drawable.LayerDrawable(
            new android.graphics.drawable.Drawable[]{ base, sheen });
        int inset = Math.max(1, dpToPx(1));
        ld.setLayerInset(1, inset, inset, inset, inset);
        return ld;
    }

    private boolean isAndroidUiStyle() {
        return smartState != null && "android".equals(smartState.uiStyle);
    }

    private boolean isChromeHomeLayout() {
        return smartState != null && "chrome".equals(smartState.homeLayout);
    }

    private boolean isHomeCardsSolid() {
        return smartState != null && "solid".equals(smartState.homeCardStyle);
    }

    /** v86 Adaptive Card Surface: Android Eye-Comfort Matte (#FFFFFF/#28292A) or iOS Liquid Glass */
    private android.graphics.drawable.Drawable makeLiquidGlassCard(boolean isDark, int radiusDp) {
        boolean amoled = isDark && isAmoledBlackEnabled();
        if (isAndroidUiStyle()) {
            int bg = isDark ? (amoled ? Color.parseColor("#0E0E11") : Color.parseColor("#242629")) : Color.parseColor("#FFFFFF");
            int rim = isDark ? (amoled ? Color.parseColor("#2E3036") : Color.parseColor("#3F434A")) : Color.parseColor("#C9D1DC");
            return makeRoundBg(bg, radiusDp, rim, 1);
        }
        return makeLiquidGlassSurface(
            isDark ? (amoled ? Color.argb(244, 14, 14, 16) : Color.argb(236, 30, 30, 34)) : Color.argb(248, 255, 255, 255),
            isDark ? (amoled ? Color.argb(248, 8, 8, 10)   : Color.argb(242, 22, 22, 25)) : Color.argb(240, 244, 248, 255),
            radiusDp,
            isDark ? (amoled ? Color.argb(44, 255, 255, 255) : Color.argb(38, 255, 255, 255)) : Color.argb(250, 255, 255, 255),
            1,
            isDark ? Color.argb(28, 255, 255, 255) : Color.argb(145, 255, 255, 255));
    }

    /** v80 Selected / Highlighted Liquid Glass Card with Accent Luminous Glow */
    private android.graphics.drawable.Drawable makeLiquidGlassCardSelected(boolean isDark, int radiusDp, int accentColor) {
        boolean amoled = isDark && isAmoledBlackEnabled();
        int baseVal = amoled ? 12 : 24;
        int topWash = isDark
            ? Color.argb(242, Math.min(255, baseVal + Color.red(accentColor) / 8), Math.min(255, baseVal + Color.green(accentColor) / 8), Math.min(255, baseVal + Color.blue(accentColor) / 8))
            : Color.argb(248, 238, 245, 255);
        int botWash = isDark
            ? (amoled ? Color.argb(248, 8, 8, 10) : Color.argb(244, 20, 20, 24))
            : Color.argb(244, 226, 238, 255);
        int rimCol = Color.argb(isDark ? 190 : 180, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor));
        return makeLiquidGlassSurface(
            topWash, botWash, radiusDp, rimCol, 2,
            isDark ? Color.argb(38, 255, 255, 255) : Color.argb(170, 255, 255, 255));
    }

    /** v86 Floating Sheet Container: Android Eye-Comfort Matte (#F8F9FA/#1F1F1F) or iOS Liquid Glass */
    private android.graphics.drawable.Drawable makeLiquidSheetSurface(boolean isDark, int radiusDp) {
        boolean amoled = isDark && isAmoledBlackEnabled();
        if (isAndroidUiStyle()) {
            int bg = isDark ? (amoled ? Color.parseColor("#000000") : Color.parseColor("#141517")) : Color.parseColor("#E6EAEF");
            int rim = isDark ? Color.parseColor("#3C4043") : Color.parseColor("#C5CCD6");
            return makeRoundBg(bg, radiusDp, rim, 1);
        }
        return makeLiquidGlassSurface(
            isDark ? (amoled ? Color.argb(252, 8, 8, 10)  : Color.argb(248, 20, 21, 24)) : Color.argb(252, 234, 239, 246),
            isDark ? (amoled ? Color.argb(254, 0, 0, 0)   : Color.argb(250, 13, 14, 17)) : Color.argb(250, 222, 229, 240),
            radiusDp,
            isDark ? (amoled ? Color.argb(52, 255, 255, 255) : Color.argb(46, 255, 255, 255)) : Color.argb(252, 255, 255, 255),
            1,
            isDark ? Color.argb(32, 255, 255, 255) : Color.argb(175, 255, 255, 255));
    }

    /** v80 Full-Screen Ambient Liquid Glass Canvas (Country Onboarding, Downloads, Full Views) */
    private android.graphics.drawable.GradientDrawable makeLiquidBackdrop(boolean isDark) {
        boolean amoled = isDark && isAmoledBlackEnabled();
        return new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
            isDark
                ? (amoled
                    ? new int[]{ Color.parseColor("#000000"), Color.parseColor("#050506"), Color.parseColor("#000000") }
                    : new int[]{ Color.parseColor("#0E0E10"), Color.parseColor("#161619"), Color.parseColor("#101012") })
                : new int[]{ Color.parseColor("#E6EEFB"), Color.parseColor("#F3F6FD"), Color.parseColor("#E3EAF7") });
    }

    /** v74 Glossy Liquid Gradient Pill CTA with Specular Top Highlight */
    private android.graphics.drawable.Drawable makeLiquidAccentPill(int topCol, int botCol, int radiusDp) {
        return makeLiquidGlassSurface(
            topCol, botCol, radiusDp,
            Color.argb(95, 255, 255, 255), 1,
            Color.argb(85, 255, 255, 255));
    }

    /** Crisp anti-aliased Android Canvas Vector Line Icons (SF-Symbols / iOS style, zero emojis!) */
    private class NativeLineIconView extends View {
        private final String kind;
        private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint fillP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        NativeLineIconView(android.content.Context ctx, String kind, int color, float strokeDp) {
            super(ctx);
            this.kind = kind;
            p.setColor(color);
            p.setStyle(android.graphics.Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(2f, strokeDp * getResources().getDisplayMetrics().density));
            p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
            fillP.setColor(color);
            fillP.setStyle(android.graphics.Paint.Style.FILL);
        }

        @Override
        protected void onDraw(android.graphics.Canvas c) {
            super.onDraw(c);
            float w = getWidth(), h = getHeight();
            float s = Math.min(w, h) / 24f;
            float ox = (w - 24f * s) * 0.5f;
            float oy = (h - 24f * s) * 0.5f;
            c.save();
            c.translate(ox, oy);
            android.graphics.Path path = new android.graphics.Path();
            switch (kind) {
                case "plus":
                    c.drawLine(12*s, 5*s, 12*s, 19*s, p);
                    c.drawLine(5*s, 12*s, 19*s, 12*s, p);
                    break;
                case "shield":
                    path.moveTo(12*s, 3*s);
                    path.lineTo(19*s, 6*s);
                    path.lineTo(19*s, 12*s);
                    path.cubicTo(19*s, 16.5f*s, 16*s, 19.6f*s, 12*s, 21*s);
                    path.cubicTo(8*s, 19.6f*s, 5*s, 16.5f*s, 5*s, 12*s);
                    path.lineTo(5*s, 6*s);
                    path.close();
                    c.drawPath(path, p);
                    break;
                case "bookmark":
                    path.moveTo(7*s, 4*s);
                    path.lineTo(17*s, 4*s);
                    path.lineTo(17*s, 20*s);
                    path.lineTo(12*s, 16*s);
                    path.lineTo(7*s, 20*s);
                    path.close();
                    c.drawPath(path, p);
                    break;
                case "clock":
                    c.drawCircle(12*s, 12*s, 8.5f*s, p);
                    c.drawLine(12*s, 7.5f*s, 12*s, 12*s, p);
                    c.drawLine(12*s, 12*s, 15.2f*s, 14*s, p);
                    break;
                case "download":
                    c.drawLine(12*s, 4*s, 12*s, 15*s, p);
                    c.drawLine(8*s, 11.5f*s, 12*s, 15.5f*s, p);
                    c.drawLine(16*s, 11.5f*s, 12*s, 15.5f*s, p);
                    c.drawLine(5*s, 19*s, 19*s, 19*s, p);
                    break;
                case "compass":
                    c.drawCircle(12*s, 12*s, 8.5f*s, p);
                    path.moveTo(15.8f*s, 8.2f*s);
                    path.lineTo(13.8f*s, 13.8f*s);
                    path.lineTo(8.2f*s, 15.8f*s);
                    path.lineTo(10.2f*s, 10.2f*s);
                    path.close();
                    c.drawPath(path, fillP);
                    break;
                case "search":
                    c.drawCircle(11*s, 11*s, 6.5f*s, p);
                    c.drawLine(16*s, 16*s, 20*s, 20*s, p);
                    break;
                case "book":
                    c.drawRect(4*s, 6*s, 11.5f*s, 18.5f*s, p);
                    c.drawRect(12.5f*s, 6*s, 20*s, 18.5f*s, p);
                    break;
                case "monitor":
                    c.drawRoundRect(new android.graphics.RectF(3.5f*s, 4.5f*s, 20.5f*s, 15.5f*s), 2f*s, 2f*s, p);
                    c.drawLine(12*s, 15.5f*s, 12*s, 19.5f*s, p);
                    c.drawLine(8*s, 19.5f*s, 16*s, 19.5f*s, p);
                    break;
                case "moon":
                    path.moveTo(19.5f*s, 13.5f*s);
                    path.cubicTo(18.2f*s, 17.6f*s, 14.3f*s, 20.5f*s, 10f*s, 20*s);
                    path.cubicTo(5.6f*s, 19.5f*s, 2.8f*s, 15.6f*s, 3.5f*s, 11.2f*s);
                    path.cubicTo(4.1f*s, 7.2f*s, 7.4f*s, 4.2f*s, 11.4f*s, 4*s);
                    path.cubicTo(9.4f*s, 7.4f*s, 10.4f*s, 11.8f*s, 13.8f*s, 13.7f*s);
                    path.cubicTo(15.6f*s, 14.7f*s, 17.7f*s, 14.6f*s, 19.5f*s, 13.5f*s);
                    path.close();
                    c.drawPath(path, p);
                    break;
                case "bolt":
                    path.moveTo(13*s, 3*s);
                    path.lineTo(5*s, 13.5f*s);
                    path.lineTo(11.5f*s, 13.5f*s);
                    path.lineTo(10.5f*s, 21*s);
                    path.lineTo(19*s, 10.5f*s);
                    path.lineTo(12.5f*s, 10.5f*s);
                    path.close();
                    c.drawPath(path, p);
                    break;
                case "image":
                    c.drawRoundRect(new android.graphics.RectF(3.5f*s, 4*s, 20.5f*s, 20*s), 3f*s, 3f*s, p);
                    c.drawCircle(8.5f*s, 9*s, 1.5f*s, fillP);
                    path.moveTo(4.5f*s, 19*s);
                    path.lineTo(14.5f*s, 10.5f*s);
                    path.lineTo(20*s, 16*s);
                    c.drawPath(path, p);
                    break;
                case "trash":
                    c.drawLine(4*s, 6.5f*s, 20*s, 6.5f*s, p);
                    c.drawLine(9*s, 4*s, 15*s, 4*s, p);
                    c.drawLine(6.5f*s, 6.5f*s, 7.5f*s, 19.5f*s, p);
                    c.drawLine(17.5f*s, 6.5f*s, 16.5f*s, 19.5f*s, p);
                    c.drawLine(7.5f*s, 19.5f*s, 16.5f*s, 19.5f*s, p);
                    break;
                case "gear":
                    c.drawCircle(12*s, 12*s, 3.4f*s, p);
                    c.drawCircle(12*s, 12*s, 7.2f*s, p);
                    for (int a = 0; a < 360; a += 45) {
                        double rad = Math.toRadians(a);
                        float x1 = (float)(12 + 7.2 * Math.cos(rad)) * s;
                        float y1 = (float)(12 + 7.2 * Math.sin(rad)) * s;
                        float x2 = (float)(12 + 9.4 * Math.cos(rad)) * s;
                        float y2 = (float)(12 + 9.4 * Math.sin(rad)) * s;
                        c.drawLine(x1, y1, x2, y2, p);
                    }
                    break;
                case "close":
                    c.drawLine(7*s, 7*s, 17*s, 17*s, p);
                    c.drawLine(17*s, 7*s, 7*s, 17*s, p);
                    break;
                case "globe":
                    c.drawCircle(12*s, 12*s, 8.5f*s, p);
                    c.drawLine(3.5f*s, 12*s, 20.5f*s, 12*s, p);
                    c.drawOval(new android.graphics.RectF(8.5f*s, 3.5f*s, 15.5f*s, 20.5f*s), p);
                    break;
                case "back":
                    c.drawLine(15*s, 5.5f*s, 8.5f*s, 12*s, p);
                    c.drawLine(8.5f*s, 12*s, 15*s, 18.5f*s, p);
                    break;
                case "fwd":
                    c.drawLine(9*s, 5.5f*s, 15.5f*s, 12*s, p);
                    c.drawLine(15.5f*s, 12*s, 9*s, 18.5f*s, p);
                    break;
                case "share":
                    c.drawLine(12*s, 3.5f*s, 12*s, 14.5f*s, p);
                    c.drawLine(8.5f*s, 7*s, 12*s, 3.5f*s, p);
                    c.drawLine(15.5f*s, 7*s, 12*s, 3.5f*s, p);
                    path.moveTo(6*s, 11*s);
                    path.lineTo(6*s, 19.5f*s);
                    path.lineTo(18*s, 19.5f*s);
                    path.lineTo(18*s, 11*s);
                    c.drawPath(path, p);
                    break;
                case "home":
                    path.moveTo(4.5f*s, 11.5f*s);
                    path.lineTo(12*s, 4.5f*s);
                    path.lineTo(19.5f*s, 11.5f*s);
                    c.drawPath(path, p);
                    path.reset();
                    path.moveTo(6.5f*s, 10.5f*s);
                    path.lineTo(6.5f*s, 19.5f*s);
                    path.lineTo(17.5f*s, 19.5f*s);
                    path.lineTo(17.5f*s, 10.5f*s);
                    c.drawPath(path, p);
                    break;
                case "dots_v":
                    fillP.setColor(p.getColor());
                    c.drawCircle(12f*s, 5.5f*s, 1.8f*s, fillP);
                    c.drawCircle(12f*s, 12f*s, 1.8f*s, fillP);
                    c.drawCircle(12f*s, 18.5f*s, 1.8f*s, fillP);
                    break;
                case "pause":
                    fillP.setColor(p.getColor());
                    c.drawRoundRect(new android.graphics.RectF(6.5f*s, 5f*s, 10.2f*s, 19f*s), 1.3f*s, 1.3f*s, fillP);
                    c.drawRoundRect(new android.graphics.RectF(13.8f*s, 5f*s, 17.5f*s, 19f*s), 1.3f*s, 1.3f*s, fillP);
                    break;
                case "home_filled":
                    fillP.setColor(p.getColor());
                    path.moveTo(12f*s, 3.5f*s);
                    path.lineTo(3.5f*s, 10.8f*s);
                    path.lineTo(6f*s, 10.8f*s);
                    path.lineTo(6f*s, 20f*s);
                    path.lineTo(10.2f*s, 20f*s);
                    path.lineTo(10.2f*s, 14.5f*s);
                    path.lineTo(13.8f*s, 14.5f*s);
                    path.lineTo(13.8f*s, 20f*s);
                    path.lineTo(18f*s, 20f*s);
                    path.lineTo(18f*s, 10.8f*s);
                    path.lineTo(20.5f*s, 10.8f*s);
                    path.close();
                    c.drawPath(path, fillP);
                    break;
                case "file_doc":
                    c.drawRoundRect(new android.graphics.RectF(5.5f*s, 3.5f*s, 18.5f*s, 20.5f*s), 2f*s, 2f*s, p);
                    c.drawLine(8.5f*s, 8.5f*s, 15.5f*s, 8.5f*s, p);
                    c.drawLine(8.5f*s, 12.2f*s, 15.5f*s, 12.2f*s, p);
                    c.drawLine(8.5f*s, 15.8f*s, 13f*s, 15.8f*s, p);
                    break;
                case "file_apk":
                    c.drawRoundRect(new android.graphics.RectF(5f*s, 8f*s, 19f*s, 19.5f*s), 2.5f*s, 2.5f*s, p);
                    c.drawLine(8.5f*s, 4.5f*s, 10.2f*s, 7.5f*s, p);
                    c.drawLine(15.5f*s, 4.5f*s, 13.8f*s, 7.5f*s, p);
                    fillP.setColor(p.getColor());
                    c.drawCircle(9.5f*s, 12.5f*s, 1.1f*s, fillP);
                    c.drawCircle(14.5f*s, 12.5f*s, 1.1f*s, fillP);
                    break;
                case "menu":
                    c.drawLine(4.5f*s, 7*s, 19.5f*s, 7*s, p);
                    c.drawLine(4.5f*s, 12*s, 19.5f*s, 12*s, p);
                    c.drawLine(4.5f*s, 17*s, 14.5f*s, 17*s, p);
                    break;
                case "reload":
                    c.drawArc(new android.graphics.RectF(5*s, 5*s, 19*s, 19*s), 40f, 290f, false, p);
                    c.drawLine(16.5f*s, 4.5f*s, 19*s, 8.5f*s, p);
                    c.drawLine(15f*s, 8.5f*s, 19*s, 8.5f*s, p);
                    break;
                case "swap":
                    c.drawLine(12*s, 5*s, 12*s, 19*s, p);
                    c.drawLine(8.5f*s, 8.5f*s, 12*s, 5*s, p);
                    c.drawLine(15.5f*s, 8.5f*s, 12*s, 5*s, p);
                    c.drawLine(8.5f*s, 15.5f*s, 12*s, 19*s, p);
                    c.drawLine(15.5f*s, 15.5f*s, 12*s, 19*s, p);
                    break;
                case "mic":
                    c.drawRoundRect(new android.graphics.RectF(9*s, 3.5f*s, 15*s, 13.5f*s), 3f*s, 3f*s, p);
                    c.drawArc(new android.graphics.RectF(6*s, 7*s, 18*s, 16.5f*s), 0f, 180f, false, p);
                    c.drawLine(12*s, 16.5f*s, 12*s, 20.5f*s, p);
                    c.drawLine(9*s, 20.5f*s, 15*s, 20.5f*s, p);
                    break;
                case "tabs_stack":
                    c.drawRoundRect(new android.graphics.RectF(4.5f*s, 7.5f*s, 16.5f*s, 19.5f*s), 2.8f*s, 2.8f*s, p);
                    path.moveTo(8.5f*s, 7.5f*s);
                    path.lineTo(8.5f*s, 5.8f*s);
                    path.quadTo(8.5f*s, 4.2f*s, 10.2f*s, 4.2f*s);
                    path.lineTo(18.2f*s, 4.2f*s);
                    path.quadTo(19.8f*s, 4.2f*s, 19.8f*s, 5.8f*s);
                    path.lineTo(19.8f*s, 14.5f*s);
                    path.quadTo(19.8f*s, 16f*s, 18.2f*s, 16f*s);
                    path.lineTo(16.5f*s, 16f*s);
                    c.drawPath(path, p);
                    break;
                case "trend_up":
                    path.moveTo(3.5f*s, 16.5f*s);
                    path.lineTo(9.5f*s, 10.5f*s);
                    path.lineTo(13.5f*s, 14.5f*s);
                    path.lineTo(20.5f*s, 7.5f*s);
                    c.drawPath(path, p);
                    c.drawLine(15.5f*s, 7.5f*s, 20.5f*s, 7.5f*s, p);
                    c.drawLine(20.5f*s, 7.5f*s, 20.5f*s, 12.5f*s, p);
                    break;
                case "sun":
                    c.drawCircle(12*s, 12*s, 4.2f*s, p);
                    for (int a = 0; a < 360; a += 45) {
                        double rad = Math.toRadians(a);
                        float x1 = (float)(12 + 6.6 * Math.cos(rad)) * s;
                        float y1 = (float)(12 + 6.6 * Math.sin(rad)) * s;
                        float x2 = (float)(12 + 9.2 * Math.cos(rad)) * s;
                        float y2 = (float)(12 + 9.2 * Math.sin(rad)) * s;
                        c.drawLine(x1, y1, x2, y2, p);
                    }
                    break;
                case "sun_filled":
                    c.drawCircle(12*s, 12*s, 4.8f*s, fillP);
                    for (int a = 0; a < 360; a += 45) {
                        double rad = Math.toRadians(a);
                        float x1 = (float)(12 + 7.2 * Math.cos(rad)) * s;
                        float y1 = (float)(12 + 7.2 * Math.sin(rad)) * s;
                        float x2 = (float)(12 + 9.8 * Math.cos(rad)) * s;
                        float y2 = (float)(12 + 9.8 * Math.sin(rad)) * s;
                        c.drawLine(x1, y1, x2, y2, p);
                    }
                    break;
                case "scores_plus":
                    c.drawCircle(12*s, 12*s, 8.2f*s, p);
                    c.drawLine(12*s, 8.2f*s, 12*s, 15.8f*s, p);
                    c.drawLine(8.2f*s, 12*s, 15.8f*s, 12*s, p);
                    break;
                case "shield_check":
                    path.moveTo(12*s, 2.8f*s);
                    path.lineTo(19.5f*s, 5.8f*s);
                    path.lineTo(19.5f*s, 12*s);
                    path.cubicTo(19.5f*s, 16.8f*s, 16.3f*s, 20f*s, 12*s, 21.4f*s);
                    path.cubicTo(7.7f*s, 20f*s, 4.5f*s, 16.8f*s, 4.5f*s, 12*s);
                    path.lineTo(4.5f*s, 5.8f*s);
                    path.close();
                    c.drawPath(path, fillP);
                    android.graphics.Paint chkP = new android.graphics.Paint(p);
                    chkP.setColor(Color.WHITE);
                    chkP.setStrokeWidth(Math.max(2f, 2.2f * s));
                    c.drawLine(8.5f*s, 12.2f*s, 11f*s, 14.8f*s, chkP);
                    c.drawLine(11f*s, 14.8f*s, 15.8f*s, 9.6f*s, chkP);
                    break;
                case "play_filled":
                    path.moveTo(8.5f*s, 6.2f*s);
                    path.lineTo(18.5f*s, 12*s);
                    path.lineTo(8.5f*s, 17.8f*s);
                    path.close();
                    c.drawPath(path, fillP);
                    break;
                case "wave":
                    path.moveTo(3.5f*s, 15.5f*s);
                    path.cubicTo(7*s, 10*s, 11*s, 6.5f*s, 16*s, 8.5f*s);
                    path.cubicTo(13*s, 9.5f*s, 12*s, 12.5f*s, 15.5f*s, 13.5f*s);
                    path.cubicTo(17.5f*s, 14f*s, 19.5f*s, 13.5f*s, 20.5f*s, 12.8f*s);
                    path.cubicTo(19f*s, 17.2f*s, 14.5f*s, 18.8f*s, 9.5f*s, 18.5f*s);
                    path.cubicTo(6.5f*s, 18.3f*s, 4.5f*s, 17f*s, 3.5f*s, 15.5f*s);
                    path.close();
                    c.drawPath(path, fillP);
                    break;
                case "newspaper":
                    c.drawRoundRect(new android.graphics.RectF(4*s, 5*s, 20*s, 19*s), 2f*s, 2f*s, p);
                    c.drawLine(7*s, 9*s, 17*s, 9*s, p);
                    c.drawLine(7*s, 12.5f*s, 12*s, 12.5f*s, p);
                    c.drawLine(7*s, 15.8f*s, 12*s, 15.8f*s, p);
                    c.drawRect(14*s, 12*s, 17.2f*s, 16f*s, fillP);
                    break;
                case "menu_compass":
                    c.drawCircle(12*s, 12*s, 8.6f*s, p);
                    path.moveTo(15.6f*s, 8.4f*s);
                    path.lineTo(13.7f*s, 13.7f*s);
                    path.lineTo(8.4f*s, 15.6f*s);
                    path.lineTo(10.3f*s, 10.3f*s);
                    path.close();
                    c.drawPath(path, p);
                    break;
                case "menu_book":
                    c.drawRoundRect(new android.graphics.RectF(4.8f*s, 6.2f*s, 19.2f*s, 17.8f*s), 2f*s, 2f*s, p);
                    c.drawLine(12*s, 6.2f*s, 12*s, 17.8f*s, p);
                    break;
                case "menu_gear":
                    c.drawCircle(12*s, 12*s, 3.6f*s, p);
                    for (int a = 0; a < 360; a += 45) {
                        double rad = Math.toRadians(a);
                        float x1 = (float)(12 + 6.4 * Math.cos(rad)) * s;
                        float y1 = (float)(12 + 6.4 * Math.sin(rad)) * s;
                        float x2 = (float)(12 + 9.2 * Math.cos(rad)) * s;
                        float y2 = (float)(12 + 9.2 * Math.sin(rad)) * s;
                        c.drawLine(x1, y1, x2, y2, p);
                    }
                    break;
                case "lock":
                    c.drawRoundRect(new android.graphics.RectF(5.5f*s, 10.5f*s, 18.5f*s, 20f*s), 2.5f*s, 2.5f*s, p);
                    c.drawArc(new android.graphics.RectF(8.2f*s, 4.5f*s, 15.8f*s, 12.2f*s), 180f, 180f, false, p);
                    c.drawLine(8.2f*s, 8.4f*s, 8.2f*s, 10.5f*s, p);
                    c.drawLine(15.8f*s, 8.4f*s, 15.8f*s, 10.5f*s, p);
                    break;
                case "cookie":
                    c.drawCircle(12*s, 12*s, 8.5f*s, p);
                    c.drawCircle(9.2f*s, 9.5f*s, 1.15f*s, fillP);
                    c.drawCircle(14.8f*s, 9.2f*s, 1.15f*s, fillP);
                    c.drawCircle(9.8f*s, 14.8f*s, 1.15f*s, fillP);
                    c.drawCircle(14.5f*s, 14.5f*s, 1.15f*s, fillP);
                    break;
                case "copy":
                    c.drawRoundRect(new android.graphics.RectF(8.5f*s, 8.5f*s, 19.5f*s, 19.5f*s), 2.4f*s, 2.4f*s, p);
                    path.moveTo(15.5f*s, 8.5f*s);
                    path.lineTo(15.5f*s, 6.2f*s);
                    path.quadTo(15.5f*s, 4.5f*s, 13.8f*s, 4.5f*s);
                    path.lineTo(6.2f*s, 4.5f*s);
                    path.quadTo(4.5f*s, 4.5f*s, 4.5f*s, 6.2f*s);
                    path.lineTo(4.5f*s, 13.8f*s);
                    path.quadTo(4.5f*s, 15.5f*s, 6.2f*s, 15.5f*s);
                    path.lineTo(8.5f*s, 15.5f*s);
                    c.drawPath(path, p);
                    break;
                case "share_nodes":
                    c.drawCircle(17.5f*s, 6*s, 2.4f*s, p);
                    c.drawCircle(6.5f*s, 12*s, 2.4f*s, p);
                    c.drawCircle(17.5f*s, 18*s, 2.4f*s, p);
                    c.drawLine(8.7f*s, 10.8f*s, 15.3f*s, 7.2f*s, p);
                    c.drawLine(8.7f*s, 13.2f*s, 15.3f*s, 16.8f*s, p);
                    break;
                case "zoom_in":
                    c.drawCircle(11*s, 11*s, 6.6f*s, p);
                    c.drawLine(15.8f*s, 15.8f*s, 20f*s, 20f*s, p);
                    c.drawLine(11*s, 8.2f*s, 11*s, 13.8f*s, p);
                    c.drawLine(8.2f*s, 11*s, 13.8f*s, 11*s, p);
                    break;
                case "expand":
                    c.drawLine(14.5f*s, 5.5f*s, 18.5f*s, 5.5f*s, p);
                    c.drawLine(18.5f*s, 5.5f*s, 18.5f*s, 9.5f*s, p);
                    c.drawLine(18.5f*s, 5.5f*s, 13.5f*s, 10.5f*s, p);
                    c.drawLine(9.5f*s, 18.5f*s, 5.5f*s, 18.5f*s, p);
                    c.drawLine(5.5f*s, 18.5f*s, 5.5f*s, 14.5f*s, p);
                    c.drawLine(5.5f*s, 18.5f*s, 10.5f*s, 13.5f*s, p);
                    break;
                case "music":
                    c.drawCircle(8*s, 17.2f*s, 2.5f*s, p);
                    c.drawCircle(17*s, 15.4f*s, 2.5f*s, p);
                    c.drawLine(10.4f*s, 17f*s, 10.4f*s, 6.8f*s, p);
                    c.drawLine(19.4f*s, 15.2f*s, 19.4f*s, 5f*s, p);
                    c.drawLine(10.4f*s, 6.8f*s, 19.4f*s, 5f*s, p);
                    break;
                case "incognito_hat":
                    c.drawLine(4.5f*s, 12.2f*s, 19.5f*s, 12.2f*s, p);
                    path.moveTo(7f*s, 12.2f*s);
                    path.lineTo(8.5f*s, 6.5f*s);
                    path.lineTo(15.5f*s, 6.5f*s);
                    path.lineTo(17f*s, 12.2f*s);
                    c.drawPath(path, p);
                    c.drawCircle(8.6f*s, 16.5f*s, 2.3f*s, p);
                    c.drawCircle(15.4f*s, 16.5f*s, 2.3f*s, p);
                    c.drawLine(10.9f*s, 16.5f*s, 13.1f*s, 16.5f*s, p);
                    break;
                case "tab_square":
                    c.drawRoundRect(new android.graphics.RectF(5.5f*s, 5.5f*s, 18.5f*s, 18.5f*s), 3.2f*s, 3.2f*s, p);
                    break;
                case "sparkle":
                    path.moveTo(12*s, 3.2f*s);
                    path.quadTo(12.8f*s, 11.2f*s, 20.8f*s, 12*s);
                    path.quadTo(12.8f*s, 12.8f*s, 12*s, 20.8f*s);
                    path.quadTo(11.2f*s, 12.8f*s, 3.2f*s, 12*s);
                    path.quadTo(11.2f*s, 11.2f*s, 12*s, 3.2f*s);
                    path.close();
                    c.drawPath(path, fillP);
                    break;
                case "contrast_half":
                    c.drawCircle(12*s, 12*s, 7.6f*s, p);
                    path.addArc(new android.graphics.RectF(4.4f*s, 4.4f*s, 19.6f*s, 19.6f*s), 90f, 180f);
                    path.close();
                    c.drawPath(path, fillP);
                    break;
                case "currency":
                    c.drawCircle(12*s, 12*s, 8.2f*s, p);
                    c.drawLine(12*s, 6.8f*s, 12*s, 17.2f*s, p);
                    c.drawLine(9*s, 9.2f*s, 15*s, 9.2f*s, p);
                    c.drawLine(9*s, 12.2f*s, 15*s, 12.2f*s, p);
                    c.drawLine(9.5f*s, 12.2f*s, 14.2f*s, 16.5f*s, p);
                    break;
                case "sliders":
                    c.drawLine(4*s, 7*s, 20*s, 7*s, p);
                    c.drawCircle(9*s, 7*s, 2.1f*s, fillP);
                    c.drawLine(4*s, 12*s, 20*s, 12*s, p);
                    c.drawCircle(15*s, 12*s, 2.1f*s, fillP);
                    c.drawLine(4*s, 17*s, 20*s, 17*s, p);
                    c.drawCircle(10*s, 17*s, 2.1f*s, fillP);
                    break;
            }
            c.restore();
        }
    }

    /** Authentic Canvas-drawn Brand Logos (4-color Google G, YouTube, Wikipedia, Amazon, Instagram, X, GitHub) */
    private class NativeBrandLogoView extends View {
        private final String brand;
        private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        NativeBrandLogoView(android.content.Context ctx, String brand) {
            super(ctx);
            this.brand = brand;
        }

        @Override
        protected void onDraw(android.graphics.Canvas c) {
            super.onDraw(c);
            float w = getWidth(), h = getHeight();
            float s = Math.min(w, h) / 24f;
            float ox = (w - 24f * s) * 0.5f;
            float oy = (h - 24f * s) * 0.5f;
            c.save();
            c.translate(ox, oy);

            if ("google_g".equals(brand)) {
                android.graphics.RectF oval = new android.graphics.RectF(4.2f*s, 4.2f*s, 19.8f*s, 19.8f*s);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(3.3f * s);
                p.setStrokeCap(android.graphics.Paint.Cap.BUTT);
                p.setColor(Color.parseColor("#EA4335")); // Red top-left
                c.drawArc(oval, 205f, 110f, false, p);
                p.setColor(Color.parseColor("#FBBC05")); // Yellow left
                c.drawArc(oval, 140f, 68f, false, p);
                p.setColor(Color.parseColor("#34A853")); // Green bottom
                c.drawArc(oval, 45f, 98f, false, p);
                p.setColor(Color.parseColor("#4285F4")); // Blue right
                c.drawArc(oval, -5f, 54f, false, p);
                p.setStyle(android.graphics.Paint.Style.FILL);
                c.drawRect(12f*s, 10.6f*s, 20.5f*s, 13.7f*s, p);
            } else if ("youtube".equals(brand)) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(Color.parseColor("#FF0000"));
                c.drawRoundRect(new android.graphics.RectF(2.5f*s, 5.2f*s, 21.5f*s, 18.8f*s), 4.2f*s, 4.2f*s, p);
                p.setColor(Color.WHITE);
                android.graphics.Path tri = new android.graphics.Path();
                tri.moveTo(10f*s, 8.8f*s);
                tri.lineTo(16.2f*s, 12f*s);
                tri.lineTo(10f*s, 15.2f*s);
                tri.close();
                c.drawPath(tri, p);
            } else if ("wikipedia".equals(brand)) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(Color.parseColor("#F1F5F9"));
                c.drawCircle(12*s, 12*s, 9.5f*s, p);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(1f*s);
                p.setColor(Color.parseColor("#CBD5E1"));
                c.drawCircle(12*s, 12*s, 9.5f*s, p);
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(Color.parseColor("#1E293B"));
                p.setTypeface(android.graphics.Typeface.SERIF);
                p.setTextSize(12.5f * s);
                p.setTextAlign(android.graphics.Paint.Align.CENTER);
                c.drawText("W", 12*s, 16.5f*s, p);
            } else if ("amazon".equals(brand)) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(nativeWpEffectiveDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#111827"));
                p.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD));
                p.setTextSize(15.5f * s);
                p.setTextAlign(android.graphics.Paint.Align.CENTER);
                c.drawText("a", 12*s, 14.5f*s, p);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setColor(Color.parseColor("#FF9900"));
                p.setStrokeWidth(1.9f * s);
                p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                android.graphics.Path sm = new android.graphics.Path();
                sm.moveTo(5.8f*s, 17f*s);
                sm.quadTo(12*s, 20.5f*s, 18.2f*s, 16.8f*s);
                c.drawPath(sm, p);
                c.drawLine(16.6f*s, 16.3f*s, 18.6f*s, 16.6f*s, p);
                c.drawLine(18.6f*s, 16.6f*s, 17.6f*s, 18.7f*s, p);
            } else if ("instagram".equals(brand)) {
                android.graphics.Shader sh = new android.graphics.LinearGradient(
                    3*s, 21*s, 21*s, 3*s,
                    new int[]{ Color.parseColor("#FEDA75"), Color.parseColor("#FA7E1E"), Color.parseColor("#D62976"), Color.parseColor("#962FBF"), Color.parseColor("#4F5BD5") },
                    null, android.graphics.Shader.TileMode.CLAMP);
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setShader(sh);
                c.drawRoundRect(new android.graphics.RectF(3f*s, 3f*s, 21f*s, 21f*s), 5.5f*s, 5.5f*s, p);
                p.setShader(null);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setColor(Color.WHITE);
                p.setStrokeWidth(1.7f * s);
                c.drawRoundRect(new android.graphics.RectF(6.2f*s, 6.2f*s, 17.8f*s, 17.8f*s), 3.3f*s, 3.3f*s, p);
                c.drawCircle(12*s, 12*s, 2.8f*s, p);
                p.setStyle(android.graphics.Paint.Style.FILL);
                c.drawCircle(15.6f*s, 8.4f*s, 0.95f*s, p);
            } else if ("x".equals(brand)) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(Color.parseColor("#0F172A"));
                c.drawRoundRect(new android.graphics.RectF(3f*s, 3f*s, 21f*s, 21f*s), 5f*s, 5f*s, p);
                // Authentic X double-bar diagonal + crossing stroke
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setColor(Color.WHITE);
                p.setStrokeWidth(1.35f * s);
                p.setStrokeCap(android.graphics.Paint.Cap.SQUARE);
                android.graphics.Path xp = new android.graphics.Path();
                xp.moveTo(6.6f*s, 6.8f*s);
                xp.lineTo(9.4f*s, 6.8f*s);
                xp.lineTo(17.4f*s, 17.2f*s);
                xp.lineTo(14.6f*s, 17.2f*s);
                xp.close();
                c.drawPath(xp, p);
                p.setStrokeWidth(1.65f * s);
                c.drawLine(16.8f*s, 6.8f*s, 7.2f*s, 17.2f*s, p);
            } else if ("github".equals(brand)) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(Color.parseColor("#181717"));
                c.drawCircle(12*s, 12*s, 9.2f*s, p);
                p.setColor(Color.WHITE);
                // Minimalist crisp Octocat head + ears + body silhouette
                c.drawCircle(12*s, 11.4f*s, 4.6f*s, p);
                android.graphics.Path ears = new android.graphics.Path();
                ears.moveTo(8.2f*s, 9.6f*s); ears.lineTo(8.5f*s, 6.4f*s); ears.lineTo(10.8f*s, 7.8f*s); ears.close();
                ears.moveTo(15.8f*s, 9.6f*s); ears.lineTo(15.5f*s, 6.4f*s); ears.lineTo(13.2f*s, 7.8f*s); ears.close();
                c.drawPath(ears, p);
                c.drawRoundRect(new android.graphics.RectF(9.3f*s, 15.2f*s, 14.7f*s, 20.6f*s), 2.2f*s, 2.2f*s, p);
                p.setColor(Color.parseColor("#181717"));
                c.drawCircle(10.5f*s, 11.4f*s, 0.85f*s, p);
                c.drawCircle(13.5f*s, 11.4f*s, 0.85f*s, p);
            } else if ("ddg".equals(brand)) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(Color.parseColor("#DE5833"));
                c.drawCircle(12*s, 12*s, 9.6f*s, p);
                p.setColor(Color.WHITE);
                c.drawCircle(12*s, 12.4f*s, 5.8f*s, p);
                p.setColor(Color.parseColor("#F59E0B"));
                c.drawRoundRect(new android.graphics.RectF(10.2f*s, 12.8f*s, 17.5f*s, 15.6f*s), 1.4f*s, 1.4f*s, p);
                p.setColor(Color.parseColor("#0F172A"));
                c.drawCircle(10.4f*s, 10.6f*s, 0.95f*s, p);
                c.drawCircle(13.4f*s, 10.6f*s, 0.95f*s, p);
                p.setColor(Color.parseColor("#22C55E"));
                c.drawRoundRect(new android.graphics.RectF(9.5f*s, 17f*s, 14.5f*s, 19.2f*s), 1f*s, 1f*s, p);
            } else if ("bing".equals(brand)) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(Color.parseColor("#008373"));
                android.graphics.Path bp = new android.graphics.Path();
                bp.moveTo(6.5f*s, 4f*s);
                bp.lineTo(10.4f*s, 5.4f*s);
                bp.lineTo(10.4f*s, 15.8f*s);
                bp.lineTo(15.2f*s, 13.1f*s);
                bp.lineTo(12.6f*s, 11.8f*s);
                bp.lineTo(11.6f*s, 8.8f*s);
                bp.lineTo(18.6f*s, 11.2f*s);
                bp.lineTo(18.6f*s, 15.2f*s);
                bp.lineTo(10.4f*s, 20f*s);
                bp.lineTo(6.5f*s, 17.8f*s);
                bp.close();
                c.drawPath(bp, p);
            } else if ("brave".equals(brand)) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(Color.parseColor("#FB542B"));
                android.graphics.Path lp = new android.graphics.Path();
                lp.moveTo(6.2f*s, 5.5f*s);
                lp.lineTo(12*s, 3.8f*s);
                lp.lineTo(17.8f*s, 5.5f*s);
                lp.lineTo(19.2f*s, 10.2f*s);
                lp.lineTo(16.8f*s, 17.2f*s);
                lp.lineTo(12*s, 20.5f*s);
                lp.lineTo(7.2f*s, 17.2f*s);
                lp.lineTo(4.8f*s, 10.2f*s);
                lp.close();
                c.drawPath(lp, p);
                p.setColor(Color.WHITE);
                android.graphics.Path face = new android.graphics.Path();
                face.moveTo(8.5f*s, 9.2f*s);
                face.lineTo(12*s, 7.6f*s);
                face.lineTo(15.5f*s, 9.2f*s);
                face.lineTo(14.5f*s, 14.5f*s);
                face.lineTo(12*s, 16.4f*s);
                face.lineTo(9.5f*s, 14.5f*s);
                face.close();
                c.drawPath(face, p);
                p.setColor(Color.parseColor("#FB542B"));
                c.drawCircle(10.5f*s, 11.2f*s, 0.85f*s, p);
                c.drawCircle(13.5f*s, 11.2f*s, 0.85f*s, p);
            } else if ("ecosia".equals(brand)) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(Color.parseColor("#16A34A"));
                c.drawCircle(12*s, 12*s, 9.4f*s, p);
                p.setColor(Color.WHITE);
                c.drawCircle(12*s, 10.2f*s, 4.2f*s, p);
                c.drawRect(11.1f*s, 13.8f*s, 12.9f*s, 18.2f*s, p);
                p.setColor(Color.parseColor("#16A34A"));
                c.drawCircle(12*s, 10.4f*s, 1.6f*s, p);
            }
            c.restore();
        }
    }

    private FrameLayout makeIconBox(String kind, int iconColor, int bgColor, int boxDp, int iconDp, int radiusDp) {
        FrameLayout box = new FrameLayout(this);
        box.setBackground(makeRoundBg(bgColor, radiusDp, 0, 0));
        NativeLineIconView iv = new NativeLineIconView(this, kind, iconColor, 1.9f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dpToPx(iconDp), dpToPx(iconDp));
        lp.gravity = android.view.Gravity.CENTER;
        box.addView(iv, lp);
        box.setLayoutParams(new android.widget.LinearLayout.LayoutParams(dpToPx(boxDp), dpToPx(boxDp)));
        return box;
    }

    private void emitMenuAction(String action, int val) {
        handleNativeMenuAction(action, val);
    }

    private void emitTabsAction(String action, String arg) {
        handleNativeTabsAction(action, arg);
    }

    // =====================================================================
    // v42: PIXEL-MATCHED 100% NATIVE MENU (glass sheet) — designed on a 450-unit-wide grid
    // and scaled to the real screen width, so it looks identical on every phone.
    // =====================================================================
    private float mS = 1f; // screen px per design unit (screenWidthPx / 450)

    private int mp(float u) { return Math.round(u * mS); }

    private void mText(TextView t, float u) {
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, u * mS);
        t.setIncludeFontPadding(false);
    }

    private android.graphics.drawable.GradientDrawable mBg(int fill, float radiusU, int stroke, float strokeU) {
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(radiusU * mS);
        if (stroke != 0 && strokeU > 0) gd.setStroke(Math.max(1, mp(strokeU)), stroke);
        return gd;
    }

    private android.widget.LinearLayout.LayoutParams mLp(int w, int h, float l, float t, float r, float b) {
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(w, h);
        lp.setMargins(mp(l), mp(t), mp(r), mp(b));
        return lp;
    }

    private FrameLayout mIconBox(String kind, int iconColor, android.graphics.drawable.Drawable bg,
                                 float boxU, float iconU, float iconStrokeU) {
        FrameLayout box = new FrameLayout(this);
        box.setBackground(bg);
        NativeLineIconView iv = new NativeLineIconView(this, kind, iconColor,
            (iconStrokeU * mS) / getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(mp(iconU), mp(iconU));
        lp.gravity = android.view.Gravity.CENTER;
        box.addView(iv, lp);
        box.setLayoutParams(new android.widget.LinearLayout.LayoutParams(mp(boxU), mp(boxU)));
        return box;
    }

    /** Smooth custom zoom slider (50..200, step 5) that matches the glass design. */
    private class MenuZoomSlider extends View {
        private int val = 100;
        private final int vMin = 50, vMax = 200, vStep = 5;
        private final android.graphics.Paint pt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final int trackFill, trackStroke;
        private java.util.function.IntConsumer onUser;
        private final android.graphics.RectF rf = new android.graphics.RectF();

        MenuZoomSlider(android.content.Context c, int trackFill, int trackStroke) {
            super(c);
            this.trackFill = trackFill;
            this.trackStroke = trackStroke;
        }
        void setValue(int v) { val = Math.max(vMin, Math.min(vMax, v)); invalidate(); }
        void setOnUser(java.util.function.IntConsumer cb) { onUser = cb; }

        @Override protected void onMeasure(int wSpec, int hSpec) {
            setMeasuredDimension(View.MeasureSpec.getSize(wSpec), mp(26));
        }

        @Override protected void onDraw(android.graphics.Canvas c) {
            float w = getWidth(), h = getHeight(), cy = h / 2f;
            float th = mS * 7.5f, r = mS * 7.5f;
            float frac = (val - vMin) / (float) (vMax - vMin);
            float tx = r + frac * (w - 2 * r);
            rf.set(0, cy - th / 2f, w, cy + th / 2f);
            pt.setStyle(android.graphics.Paint.Style.FILL);
            pt.setColor(trackFill);
            c.drawRoundRect(rf, th / 2f, th / 2f, pt);
            pt.setStyle(android.graphics.Paint.Style.STROKE);
            pt.setStrokeWidth(Math.max(1f, mS * 0.8f));
            pt.setColor(trackStroke);
            rf.inset(pt.getStrokeWidth() / 2f, pt.getStrokeWidth() / 2f);
            c.drawRoundRect(rf, th / 2f, th / 2f, pt);
            // filled part
            pt.setStyle(android.graphics.Paint.Style.FILL);
            pt.setColor(Color.parseColor("#0A84FF"));
            rf.set(0, cy - th / 2f, tx, cy + th / 2f);
            c.drawRoundRect(rf, th / 2f, th / 2f, pt);
            // thumb
            pt.setColor(Color.argb(40, 10, 60, 140));
            c.drawCircle(tx, cy + mS * 0.8f, r + mS * 0.6f, pt);
            pt.setColor(Color.parseColor("#0A84FF"));
            c.drawCircle(tx, cy, r, pt);
        }

        @Override public boolean onTouchEvent(android.view.MotionEvent e) {
            int a = e.getActionMasked();
            if (a == android.view.MotionEvent.ACTION_DOWN || a == android.view.MotionEvent.ACTION_MOVE) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                float r = mS * 7.5f;
                float frac = (e.getX() - r) / Math.max(1f, (getWidth() - 2 * r));
                frac = Math.max(0f, Math.min(1f, frac));
                int nv = vMin + Math.round(frac * (vMax - vMin) / vStep) * vStep;
                if (nv != val) {
                    val = nv;
                    invalidate();
                    if (onUser != null) onUser.accept(val);
                }
                return true;
            }
            return a == android.view.MotionEvent.ACTION_UP || a == android.view.MotionEvent.ACTION_CANCEL;
        }
    }

    private void openNativeMenuDialog(String stateJson) {
        try {
            if (activeNativeMenuDialog != null && activeNativeMenuDialog.isShowing()) {
                activeNativeMenuDialog.dismiss();
            }
            android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
            mS = dm.widthPixels / 450f;

            org.json.JSONObject st = new org.json.JSONObject(stateJson != null && !stateJson.isEmpty() ? stateJson : "{}");
            final boolean isDark  = st.optBoolean("dark", smartAdLastDark);
            final String bmCnt    = st.optString("bm", "0");
            final String histCnt  = st.optString("hist", "0");
            final String dlCnt    = st.optString("dl", "0");
            final boolean fltOn   = st.optBoolean("flt", false);
            final boolean incOn   = st.optBoolean("inc", false);
            final boolean rdrOn   = st.optBoolean("reader", false);
            final boolean dskOn   = st.optBoolean("desk", false);
            final boolean fdkOn   = st.optBoolean("fdark", false);
            final boolean zapOn   = st.optBoolean("zap", false);
            final boolean[] adOn  = new boolean[]{ st.optBoolean("ad", true) };
            final int[] zoomVal   = new int[]{ Math.max(50, Math.min(200, st.optInt("zoom", 100))) };

            final boolean androidUi = isAndroidUiStyle();
            final int blockedCnt  = st.optInt("blocked", smartState != null ? smartState.blockedCount : 0);
            final int blue        = getActiveAccentColor(isDark);
            final int ink1        = androidUi
                ? (isDark ? Color.parseColor("#E3E3E3") : Color.parseColor("#1F1F1F"))
                : (isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A"));
            final int ink2        = androidUi
                ? (isDark ? Color.parseColor("#9AA0A6") : Color.parseColor("#5F6368"))
                : (isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569"));
            final int glassFill   = androidUi
                ? (isDark ? Color.parseColor("#242629") : Color.parseColor("#FFFFFF"))
                : (isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255));
            final int glassStroke = androidUi
                ? (isDark ? Color.parseColor("#3F434A") : Color.parseColor("#C7CFD9"))
                : (isDark ? Color.argb(46, 255, 255, 255) : Color.argb(190, 198, 208, 222));
            final int activeFill  = Color.argb(31, 10, 132, 255);
            final int podFill     = isDark ? Color.argb(23, 255, 255, 255) : Color.argb(14, 15, 23, 42);
            final int podStroke   = isDark ? Color.argb(31, 255, 255, 255) : Color.argb(184, 255, 255, 255);
            final int btnFill     = isDark ? Color.argb(26, 255, 255, 255) : Color.argb(15, 15, 23, 42);
            final int pctFill     = isDark ? Color.argb(26, 255, 255, 255) : Color.argb(24, 15, 23, 42);
            final int pctInk      = isDark ? Color.parseColor("#60A5FA") : blue;

            final android.app.Dialog dlg = new android.app.Dialog(this);
            dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            dlg.setCancelable(true);
            dlg.setCanceledOnTouchOutside(true);

            // ---------- Glass sheet ----------
            android.widget.LinearLayout sheet = new android.widget.LinearLayout(this);
            sheet.setOrientation(android.widget.LinearLayout.VERTICAL);
            sheet.setBackground(makeLiquidSheetSurface(isDark, 30));
            sheet.setPadding(mp(20.8f), mp(12.5f), mp(20.8f), mp(30f));
            applyLiquidElevation(sheet, 14, isDark ? Color.argb(125, 0, 0, 0) : Color.argb(48, 15, 23, 42));

            // Grabber
            View grabber = new View(this);
            grabber.setBackground(mBg(isDark ? Color.argb(70, 255, 255, 255) : Color.argb(60, 71, 85, 105), 3f, 0, 0));
            android.widget.LinearLayout.LayoutParams glp = mLp(mp(42.5f), mp(5f), 0, 0, 0, 18.3f);
            glp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
            sheet.addView(grabber, glp);

            // Header: Menu + Done
            android.widget.LinearLayout head = new android.widget.LinearLayout(this);
            head.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            head.setGravity(android.view.Gravity.CENTER_VERTICAL);

            TextView titleTv = new TextView(this);
            titleTv.setText("Menu");
            titleTv.setTextColor(ink1);
            mText(titleTv, 19.5f);
            titleTv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            if (Build.VERSION.SDK_INT >= 21) titleTv.setLetterSpacing(-0.03f);
            head.addView(titleTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView doneBtn = new TextView(this);
            doneBtn.setText("Done");
            doneBtn.setTextColor(pctInk);
            mText(doneBtn, 14f);
            doneBtn.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            doneBtn.setGravity(android.view.Gravity.CENTER);
            doneBtn.setBackground(mBg(isDark ? Color.argb(30, 255, 255, 255) : Color.parseColor("#DEE2E8"), 16f,
                isDark ? Color.argb(31, 255, 255, 255) : Color.argb(150, 255, 255, 255), 0.8f));
            doneBtn.setOnClickListener(v -> dlg.dismiss());
            head.addView(doneBtn, new android.widget.LinearLayout.LayoutParams(mp(60f), mp(32f)));
            sheet.addView(head, mLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 13.3f));

            View hdrDiv = new View(this);
            hdrDiv.setBackgroundColor(isDark ? Color.argb(31, 255, 255, 255) : Color.parseColor("#DEE0E6"));
            sheet.addView(hdrDiv, mLp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, mp(0.85f)), -2f, 0, -2f, 13.7f));

            // Scrollable body (capped so the sheet never exceeds the screen)
            final int maxBodyH = dm.heightPixels - mp(190);
            android.widget.ScrollView sv = new android.widget.ScrollView(this) {
                @Override protected void onMeasure(int w, int h) {
                    super.onMeasure(w, View.MeasureSpec.makeMeasureSpec(maxBodyH, View.MeasureSpec.AT_MOST));
                }
            };
            sv.setVerticalScrollBarEnabled(false);
            sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            sv.setClipToPadding(false);
            sv.setClipChildren(false);
            android.widget.LinearLayout body = new android.widget.LinearLayout(this);
            body.setOrientation(android.widget.LinearLayout.VERTICAL);
            body.setClipChildren(false);
            body.setPadding(0, 0, 0, mp(4f));

            // ---------- Row 1: hero duo ----------
            android.widget.LinearLayout heroRow = new android.widget.LinearLayout(this);
            heroRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            heroRow.setClipChildren(false);
            heroRow.addView(mMakeHero("plus", 1.9f, "New Tab", "Fresh start page",
                Color.parseColor("#2B95FF"), Color.parseColor("#0A84FF"), Color.argb(150, 10, 132, 255),
                v -> { dlg.dismiss(); emitMenuAction("mNewTab", 0); }),
                new android.widget.LinearLayout.LayoutParams(0, mp(65f), 1f));
            heroRow.addView(mMakeHero("shield", 1.7f, incOn ? "Exit Incognito" : "Incognito", "Zero local trace",
                Color.parseColor("#8B5CF6"), Color.parseColor("#5B21B6"), Color.argb(150, 109, 40, 217),
                v -> { dlg.dismiss(); emitMenuAction("mIncognito", 0); }),
                mLp(0, mp(65f), 10f, 0, 0, 0));
            ((android.widget.LinearLayout.LayoutParams) heroRow.getChildAt(1).getLayoutParams()).weight = 1f;
            body.addView(heroRow, mLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10f));

            // ---------- Row 2: library (4 cards) ----------
            android.widget.LinearLayout libRow = new android.widget.LinearLayout(this);
            libRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            String[][] libDefs = new String[][]{
                {"bookmark", "Bookmarks", bmCnt,   "#F59E0B", "mSaved"},
                {"clock",    "History",   histCnt, "#8B5CF6", "mHistory"},
                {"download", "Downloads", dlCnt,   "#10B981", "mDownloads"},
                {"compass",  "Floating",  fltOn ? "On" : "Off", "#0EA5E9", "mFloatBall"}
            };
            for (int i = 0; i < libDefs.length; i++) {
                final String act = libDefs[i][4];
                boolean active = (i == 3 && fltOn);
                android.widget.LinearLayout tile = new android.widget.LinearLayout(this);
                tile.setOrientation(android.widget.LinearLayout.VERTICAL);
                tile.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
                tile.setBackground(mBg(active ? activeFill : glassFill, 18f, active ? blue : glassStroke, active ? 1.3f : 1f));
                tile.setPadding(mp(2f), mp(10f), mp(2f), mp(8f));

                int tint = Color.parseColor(libDefs[i][3]);
                int tintBg = Color.argb(isDark ? 52 : 46, Color.red(tint), Color.green(tint), Color.blue(tint));
                FrameLayout ico = mIconBox(libDefs[i][0], tint,
                    mBg(tintBg, 11.5f, isDark ? Color.argb(31, 255, 255, 255) : Color.argb(140, 255, 255, 255), 1f),
                    34f, 16f, 1.4f);
                tile.addView(ico);

                TextView lb = new TextView(this);
                lb.setText(libDefs[i][1]);
                lb.setTextColor(ink1);
                mText(lb, 10.5f);
                lb.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                lb.setGravity(android.view.Gravity.CENTER);
                lb.setSingleLine(true);
                tile.addView(lb, mLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 5f, 0, 0));

                TextView cnt = new TextView(this);
                cnt.setText(libDefs[i][2]);
                cnt.setTextColor(ink2);
                mText(cnt, 9.8f);
                cnt.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                cnt.setGravity(android.view.Gravity.CENTER);
                tile.addView(cnt, mLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 2.5f, 0, 0));

                tile.setOnClickListener(v -> { dlg.dismiss(); emitMenuAction(act, 0); });
                libRow.addView(tile, mLp(0, ViewGroup.LayoutParams.WRAP_CONTENT, i > 0 ? 8f : 0f, 0, 0, 0));
                ((android.widget.LinearLayout.LayoutParams) tile.getLayoutParams()).weight = 1f;
            }
            body.addView(libRow, mLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10.8f));

            // ---------- Compact 3-Column Tool Grid (15544.png style: 12 compact icon-above-label tiles!) ----------
            int accTileFill = Color.argb(isDark ? 42 : 24, Color.red(blue), Color.green(blue), Color.blue(blue));
            Object[][] tools = new Object[][]{
                {"bolt",        "Zapper Mode",   zapOn,   "mZapper"},
                {"lock",        "Passwords",     false,   "mPasswords"},
                {"sliders",     "Customise",     false,   "mCustomise"},
                {"monitor",     "Desktop",       dskOn,   "mDesktopSite"},
                {"book",        "Reader",        rdrOn,   "mReader"},
                {"moon",        "Force Dark",    fdkOn,   "mForceDark"},
                {"search",      "Find Page",     false,   "mFind"},
                {"globe",       "Translate",     false,   "native_translate"},
                {"sparkle",     "AI Assistant",  false,   "native_ai"},
                {"download",    "Save Page",     false,   "native_save_page"},
                {"file_doc",    "Save PDF",      false,   "native_pdf"},
                {"play_filled", "PiP Video",     false,   "native_pip"}
            };
            for (int r = 0; r < 4; r++) {
                android.widget.LinearLayout tr = new android.widget.LinearLayout(this);
                tr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                for (int c = 0; c < 3; c++) {
                    Object[] td = tools[r * 3 + c];
                    final String act = (String) td[3];
                    boolean isOn = (Boolean) td[2];
                    android.widget.LinearLayout tc = new android.widget.LinearLayout(this);
                    tc.setOrientation(android.widget.LinearLayout.VERTICAL);
                    tc.setGravity(android.view.Gravity.CENTER);
                    tc.setBackground(mBg(isOn ? accTileFill : glassFill, 16f, isOn ? blue : glassStroke, isOn ? 1.3f : 1f));
                    tc.setPadding(mp(6f), mp(10f), mp(6f), mp(9f));

                    FrameLayout tIco = mIconBox((String) td[0], isOn ? blue : ink1, null, 22f, 18f, 1.5f);
                    tc.addView(tIco);

                    TextView t1 = new TextView(this);
                    t1.setText((String) td[1]);
                    t1.setTextColor(isOn ? blue : ink1);
                    mText(t1, 11.2f);
                    t1.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                    t1.setGravity(android.view.Gravity.CENTER);
                    t1.setSingleLine(true);
                    t1.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    tc.addView(t1, mLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 5f, 0, 0));

                    tc.setOnClickListener(v -> {
                        dlg.dismiss();
                        if ("native_pdf".equals(act)) saveCurrentPageAsPdf();
                        else if ("native_translate".equals(act)) translateCurrentPage();
                        else if ("native_pip".equals(act)) enterPipModeNow();
                        else if ("native_persite".equals(act)) openPerSiteSettingsDialog();
                        else if ("native_ai".equals(act)) openNativeAiChatDialog();
                        else if ("native_save_page".equals(act)) saveCurrentPageOfflineMht();
                        else if ("mShare".equals(act)) emitToolbarAction("share", "");
                        else emitMenuAction(act, 0);
                    });
                    tr.addView(tc, mLp(0, ViewGroup.LayoutParams.WRAP_CONTENT, c > 0 ? 7.5f : 0f, 0, 0, 0));
                    ((android.widget.LinearLayout.LayoutParams) tc.getLayoutParams()).weight = 1f;
                }
                body.addView(tr, mLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, r < 3 ? 7.5f : 10.4f));
            }

            // ---------- Row 6: Zoom ----------
            android.widget.LinearLayout zoomRow = new android.widget.LinearLayout(this);
            zoomRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            zoomRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            zoomRow.setBackground(mBg(glassFill, 18f, glassStroke, 1f));
            zoomRow.setPadding(mp(13.5f), mp(10f), mp(13.5f), mp(10f));

            TextView zLbl = new TextView(this);
            zLbl.setText("Zoom");
            zLbl.setTextColor(ink1);
            mText(zLbl, 12.8f);
            zLbl.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            zoomRow.addView(zLbl);

            final TextView zDec = mZoomBtn("\u2212", ink1, btnFill, podStroke);
            zoomRow.addView(zDec, mLp(mp(28f), mp(28f), 10.5f, 0, 0, 0));

            final MenuZoomSlider zSlider = new MenuZoomSlider(this,
                isDark ? Color.argb(40, 255, 255, 255) : Color.parseColor("#EFEFEF"),
                isDark ? Color.argb(70, 255, 255, 255) : Color.parseColor("#BDBDBD"));
            zSlider.setValue(zoomVal[0]);
            zoomRow.addView(zSlider, mLp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 10.5f, 0, 10.5f, 0));
            ((android.widget.LinearLayout.LayoutParams) zSlider.getLayoutParams()).weight = 1f;

            final TextView zInc = mZoomBtn("+", ink1, btnFill, podStroke);
            zoomRow.addView(zInc, new android.widget.LinearLayout.LayoutParams(mp(28f), mp(28f)));

            final TextView zPct = new TextView(this);
            zPct.setText(zoomVal[0] + "%");
            zPct.setTextColor(pctInk);
            mText(zPct, 11.8f);
            zPct.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            zPct.setGravity(android.view.Gravity.CENTER);
            zPct.setBackground(mBg(pctFill, 10f, 0, 0));
            zPct.setPadding(mp(9f), mp(5.5f), mp(9f), mp(5.5f));
            zoomRow.addView(zPct, mLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 8.5f, 0, 0, 0));

            Runnable pushZoom = () -> {
                zPct.setText(zoomVal[0] + "%");
                zSlider.setValue(zoomVal[0]);
                emitMenuAction("setZoom", zoomVal[0]);
            };
            zDec.setOnClickListener(v -> { zoomVal[0] = Math.max(50, zoomVal[0] - 10); pushZoom.run(); });
            zInc.setOnClickListener(v -> { zoomVal[0] = Math.min(200, zoomVal[0] + 10); pushZoom.run(); });
            zPct.setOnClickListener(v -> { zoomVal[0] = 100; pushZoom.run(); });
            zSlider.setOnUser(val -> {
                zoomVal[0] = val;
                zPct.setText(val + "%");
                emitMenuAction("setZoom", val);
            });
            body.addView(zoomRow, mLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10.4f));

            // ---------- Row 7 (v88): Classic Ad Shield Card (15543.png exact match!) ----------
            android.widget.LinearLayout adCapRow = new android.widget.LinearLayout(this);
            adCapRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            adCapRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            adCapRow.setBackground(mBg(glassFill, 18f, glassStroke, 1.1f));
            adCapRow.setPadding(mp(12f), mp(10f), mp(12f), mp(10f));

            FrameLayout adIcoBox = mIconBox("shield", Color.WHITE,
                mBg(Color.parseColor("#22C55E"), 12f, 0, 0),
                36f, 18f, 1.8f);
            adCapRow.addView(adIcoBox);

            android.widget.LinearLayout adTxtCol = new android.widget.LinearLayout(this);
            adTxtCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView adT1 = new TextView(this);
            adT1.setText("Ad Shield");
            adT1.setTextColor(ink1);
            mText(adT1, 13.6f);
            adT1.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            TextView adT2 = new TextView(this);
            adT2.setText("Block ads & trackers everywhere");
            adT2.setTextColor(ink2);
            mText(adT2, 10.8f);
            adTxtCol.addView(adT1);
            adTxtCol.addView(adT2);
            adCapRow.addView(adTxtCol, mLp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 11f, 0, 8f, 0));
            ((android.widget.LinearLayout.LayoutParams) adTxtCol.getLayoutParams()).weight = 1f;

            FrameLayout adSw = makeIosLiquidSwitch(isDark, adOn[0], on -> {
                adOn[0] = on;
                emitMenuAction("mAdBlock", 0);
            });
            adCapRow.addView(adSw, new android.widget.LinearLayout.LayoutParams(dpToPx(54), dpToPx(32)));
            adCapRow.setOnClickListener(v -> adSw.performClick());
            body.addView(adCapRow, mLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10.4f));

            // ---------- Row 8: footer duo ----------
            android.widget.LinearLayout footRow = new android.widget.LinearLayout(this);
            footRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            footRow.addView(mFootBtn("trash", "Clear Data", Color.parseColor("#EF4444"),
                Color.argb(isDark ? 40 : 31, 239, 68, 68), Color.argb(isDark ? 60 : 46, 239, 68, 68),
                v -> { dlg.dismiss(); emitMenuAction("mClearData", 0); }),
                new android.widget.LinearLayout.LayoutParams(0, mp(43.5f), 1f));
            footRow.addView(mFootBtn("gear", "All Settings", ink1,
                isDark ? Color.argb(26, 255, 255, 255) : Color.argb(18, 15, 23, 42),
                isDark ? Color.argb(36, 255, 255, 255) : Color.argb(199, 255, 255, 255),
                v -> { dlg.dismiss(); emitMenuAction("mSettings", 0); }),
                mLp(0, mp(43.5f), 8.3f, 0, 0, 0));
            ((android.widget.LinearLayout.LayoutParams) footRow.getChildAt(1).getLayoutParams()).weight = 1f;
            body.addView(footRow);

            sv.addView(body);
            sheet.addView(sv);

            // ---------- Floating wrapper (side / bottom margins) ----------
            FrameLayout wrap = new FrameLayout(this);
            wrap.setBackgroundColor(Color.TRANSPARENT);
            wrap.setClipChildren(false);
            wrap.setClipToPadding(false);
            wrap.setPadding(mp(12f), mp(8f), mp(12f), mp(24f));
            wrap.addView(sheet, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            dlg.setContentView(wrap);
            android.view.Window win = dlg.getWindow();
            if (win != null) {
                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
                win.setGravity(android.view.Gravity.BOTTOM);
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                win.setDimAmount(0.42f);
                win.getAttributes().windowAnimations = android.R.style.Animation_InputMethod;
            }
            activeNativeMenuDialog = dlg;
            dlg.show();
        } catch (Throwable ignored) {}
    }

    private android.widget.LinearLayout mMakeHero(String iconKind, float iconStrokeU, String title, String sub,
                                                  int c1, int c2, int glow, View.OnClickListener onClick) {
        android.widget.LinearLayout card = new android.widget.LinearLayout(this);
        card.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        card.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{ c1, c2 });
        bg.setCornerRadius(mS * 21f);
        card.setBackground(bg);
        card.setPadding(mp(14.5f), 0, mp(10f), 0);
        if (Build.VERSION.SDK_INT >= 21) {
            card.setElevation(mS * 7f);
            if (Build.VERSION.SDK_INT >= 28) {
                card.setOutlineSpotShadowColor(glow);
                card.setOutlineAmbientShadowColor(Color.TRANSPARENT);
            }
        }

        FrameLayout ico = mIconBox(iconKind, Color.WHITE,
            mBg(Color.argb(51, 255, 255, 255), 13f, Color.argb(72, 255, 255, 255), 1f), 38f, 20f, iconStrokeU);
        card.addView(ico, mLp(mp(38f), mp(38f), 0, 0, 11f, 0));

        android.widget.LinearLayout col = new android.widget.LinearLayout(this);
        col.setOrientation(android.widget.LinearLayout.VERTICAL);
        TextView t1 = new TextView(this);
        t1.setText(title);
        t1.setTextColor(Color.WHITE);
        mText(t1, 14f);
        t1.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= 21) t1.setLetterSpacing(-0.015f);
        t1.setSingleLine(true);
        col.addView(t1);
        TextView t2 = new TextView(this);
        t2.setText(sub);
        t2.setTextColor(Color.argb(224, 255, 255, 255));
        mText(t2, 11f);
        t2.setSingleLine(true);
        col.addView(t2, mLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 3f, 0, 0));
        card.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        card.setOnClickListener(onClick);
        return card;
    }

    private TextView mZoomBtn(String glyph, int ink, int fill, int stroke) {
        TextView b = new TextView(this);
        b.setText(glyph);
        b.setTextColor(ink);
        mText(b, 17f);
        b.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        b.setGravity(android.view.Gravity.CENTER);
        b.setBackground(mBg(fill, 9f, stroke, 1f));
        return b;
    }

    private android.widget.LinearLayout mFootBtn(String iconKind, String label, int fg, int fill, int stroke,
                                                 View.OnClickListener onClick) {
        android.widget.LinearLayout pill = new android.widget.LinearLayout(this);
        pill.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        pill.setGravity(android.view.Gravity.CENTER);
        pill.setBackground(mBg(fill, 17f, stroke, 1f));
        NativeLineIconView iv = new NativeLineIconView(this, iconKind, fg,
            (1.4f * mS) / getResources().getDisplayMetrics().density);
        pill.addView(iv, mLp(mp(16f), mp(16f), 0, 0, 7f, 0));
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(fg);
        mText(tv, 13f);
        tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        pill.addView(tv);
        pill.setOnClickListener(onClick);
        return pill;
    }



    private void applyLiquidElevation(View v, int dp, int shadowColor) {
        if (Build.VERSION.SDK_INT >= 21) {
            v.setElevation(dpToPx(dp));
            if (Build.VERSION.SDK_INT >= 28 && shadowColor != 0) {
                v.setOutlineAmbientShadowColor(shadowColor);
                v.setOutlineSpotShadowColor(shadowColor);
            }
        }
    }

    private android.graphics.drawable.GradientDrawable makeBlueSeekThumb() {
        android.graphics.drawable.GradientDrawable zThumb = new android.graphics.drawable.GradientDrawable();
        zThumb.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        zThumb.setColor(Color.parseColor("#0A84FF"));
        zThumb.setSize(dpToPx(18), dpToPx(18));
        return zThumb;
    }

    private FrameLayout makeGradientIconBox(String iconKind, String c1Hex, String c2Hex, int boxDp, int iconDp, int radiusDp, int shadowColor) {
        FrameLayout box = new FrameLayout(this);
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
            new int[]{ Color.parseColor(c1Hex), Color.parseColor(c2Hex) });
        gd.setCornerRadius(dpToPx(radiusDp));
        box.setBackground(gd);
        applyLiquidElevation(box, 3, shadowColor);
        NativeLineIconView iv = new NativeLineIconView(this, iconKind, Color.WHITE, 1.9f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dpToPx(iconDp), dpToPx(iconDp));
        lp.gravity = android.view.Gravity.CENTER;
        box.addView(iv, lp);
        return box;
    }

    private FrameLayout makeIosLiquidSwitch(boolean isDark, boolean initialOn, java.util.function.Consumer<Boolean> onToggle) {
        final boolean[] st = new boolean[]{ initialOn };
        final FrameLayout track = new FrameLayout(this);
        final View thumb = new View(this);
        thumb.setBackground(makeRoundBg(Color.WHITE, 99, 0, 0));
        if (Build.VERSION.SDK_INT >= 21) thumb.setElevation(dpToPx(2));
        final FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(dpToPx(26), dpToPx(26));
        tlp.gravity = android.view.Gravity.CENTER_VERTICAL;
        track.addView(thumb, tlp);

        Runnable sync = () -> {
            track.setBackground(makeRoundBg(st[0]
                ? Color.parseColor("#22C55E")
                : (isDark ? Color.parseColor("#334155") : Color.parseColor("#CBD5E1")), 99, 0, 0));
            applyLiquidElevation(track, st[0] ? 3 : 0, st[0] ? Color.argb(90, 34, 197, 94) : 0);
            tlp.leftMargin = dpToPx(st[0] ? 25 : 3);
            thumb.setLayoutParams(tlp);
        };
        sync.run();

        track.setOnClickListener(v -> {
            st[0] = !st[0];
            sync.run();
            if (onToggle != null) onToggle.accept(st[0]);
        });
        return track;
    }

    private android.graphics.drawable.LayerDrawable makeMenuZoomSeekBarDrawable(boolean isDark) {
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(isDark ? Color.parseColor("#2A3347") : Color.parseColor("#E5E7EB"));
        bg.setCornerRadius(dpToPx(99));
        bg.setStroke(Math.max(1, dpToPx(1)), isDark ? Color.argb(40, 255, 255, 255) : Color.parseColor("#CBD5E1"));

        android.graphics.drawable.GradientDrawable fill = new android.graphics.drawable.GradientDrawable();
        fill.setColor(Color.parseColor("#0A84FF"));
        fill.setCornerRadius(dpToPx(99));
        android.graphics.drawable.ClipDrawable clip = new android.graphics.drawable.ClipDrawable(
            fill, android.view.Gravity.START, android.graphics.drawable.ClipDrawable.HORIZONTAL);

        android.graphics.drawable.LayerDrawable layer = new android.graphics.drawable.LayerDrawable(
            new android.graphics.drawable.Drawable[]{ bg, clip });
        layer.setId(0, android.R.id.background);
        layer.setId(1, android.R.id.progress);
        if (Build.VERSION.SDK_INT >= 23) {
            int trackH = dpToPx(6);
            layer.setLayerHeight(0, trackH);
            layer.setLayerHeight(1, trackH);
            layer.setLayerGravity(0, android.view.Gravity.CENTER_VERTICAL);
            layer.setLayerGravity(1, android.view.Gravity.CENTER_VERTICAL);
        }
        return layer;
    }

    private android.widget.LinearLayout makeFooterPill(String iconKind, String label, int fgColor, int bgColor, int strokeColor, View.OnClickListener onClick) {
        android.widget.LinearLayout pill = new android.widget.LinearLayout(this);
        pill.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        pill.setGravity(android.view.Gravity.CENTER);
        pill.setBackground(makeRoundBg(bgColor, 18, strokeColor, strokeColor != 0 ? 1 : 0));
        pill.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));

        NativeLineIconView iv = new NativeLineIconView(this, iconKind, fgColor, 1.9f);
        android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(16), dpToPx(16));
        ilp.rightMargin = dpToPx(7);
        pill.addView(iv, ilp);

        TextView tv = new TextView(this);
        tv.setText(label); tv.setTextColor(fgColor); tv.setTextSize(13f); tv.setTypeface(null, android.graphics.Typeface.BOLD);
        pill.addView(tv);
        pill.setOnClickListener(onClick);
        return pill;
    }

    /** 100% Native Android iOS Liquid Glass Tabs Switcher Dialog (Exact Screenshot Match!) */
    private void openNativeTabsDialog(String tabsJson) {
        try {
            if (activeNativeTabsDialog != null && activeNativeTabsDialog.isShowing()) {
                activeNativeTabsDialog.dismiss();
            }
            org.json.JSONObject root = new org.json.JSONObject(tabsJson != null && !tabsJson.isEmpty() ? tabsJson : "{}");
            final boolean isDark = root.optBoolean("dark", smartAdLastDark);
            final boolean isInc  = root.optBoolean("incognito", false);
            final org.json.JSONArray normalTabs = root.optJSONArray("normal");
            final org.json.JSONArray incTabs    = root.optJSONArray("inc");
            final boolean[] showInc = new boolean[]{ isInc };
            final String[] queryStr = new String[]{ "" };

            final int normCount   = normalTabs != null ? normalTabs.length() : 0;
            final int incCount    = incTabs != null ? incTabs.length() : 0;
            final int sheetBg     = isDark ? Color.parseColor("#131824") : Color.parseColor("#F4F6FB");
            final int sheetBorder = isDark ? Color.argb(46, 255, 255, 255) : Color.argb(245, 255, 255, 255);
            final int cardBg      = isDark ? Color.parseColor("#18181B") : Color.WHITE;
            final int cardStroke  = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(235, 255, 255, 255);
            final int activeStrk  = getActiveAccentColor(isDark);
            final int ink1        = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2        = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");
            final int pillBg      = isDark ? Color.parseColor("#252E42") : Color.parseColor("#E6EAF0");
            final int softShadow  = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(34, 15, 23, 42);

            final android.app.Dialog dlg = new android.app.Dialog(this);
            dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            dlg.setCancelable(true);
            dlg.setCanceledOnTouchOutside(true);

            android.widget.LinearLayout sheet = new android.widget.LinearLayout(this);
            sheet.setOrientation(android.widget.LinearLayout.VERTICAL);
            sheet.setClipChildren(false);
            sheet.setClipToPadding(false);
            sheet.setBackground(makeLiquidSheetSurface(isDark, 32));
            sheet.setPadding(dpToPx(16), dpToPx(10), dpToPx(16), dpToPx(14));
            applyLiquidElevation(sheet, 14, isDark ? Color.argb(120, 0, 0, 0) : Color.argb(46, 15, 23, 42));

            View grabber = new View(this);
            grabber.setBackground(makeRoundBg(isDark ? Color.argb(72, 255, 255, 255) : Color.parseColor("#C7CCD6"), 99, 0, 0));
            android.widget.LinearLayout.LayoutParams glp = new android.widget.LinearLayout.LayoutParams(dpToPx(40), dpToPx(4));
            glp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
            glp.bottomMargin = dpToPx(12);
            sheet.addView(grabber, glp);

            // Header: Tabs + blue circle count badge + blush-rose Close All pill
            android.widget.LinearLayout head = new android.widget.LinearLayout(this);
            head.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            head.setGravity(android.view.Gravity.CENTER_VERTICAL);
            head.setPadding(dpToPx(2), 0, dpToPx(2), dpToPx(12));

            TextView titleTv = new TextView(this);
            titleTv.setText("Tabs");
            titleTv.setTextColor(ink1);
            titleTv.setTextSize(20f);
            titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
            head.addView(titleTv);

            final TextView cntBadge = new TextView(this);
            cntBadge.setText(String.valueOf(showInc[0] ? incCount : normCount));
            cntBadge.setTextColor(Color.parseColor("#0A84FF"));
            cntBadge.setTextSize(12.5f);
            cntBadge.setTypeface(null, android.graphics.Typeface.BOLD);
            cntBadge.setGravity(android.view.Gravity.CENTER);
            cntBadge.setBackground(makeRoundBg(isDark ? Color.argb(46, 10, 132, 255) : Color.parseColor("#DCEEFF"), 99, 0, 0));
            android.widget.LinearLayout.LayoutParams cbLp = new android.widget.LinearLayout.LayoutParams(dpToPx(26), dpToPx(26));
            cbLp.leftMargin = dpToPx(8);
            head.addView(cntBadge, cbLp);

            head.addView(new View(this), new android.widget.LinearLayout.LayoutParams(0, 1, 1f));

            TextView reopenBtn = new TextView(this);
            reopenBtn.setText("↺ Reopen");
            reopenBtn.setTextColor(activeStrk);
            reopenBtn.setTextSize(12.5f);
            reopenBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            reopenBtn.setBackground(makeRoundBg(Color.argb(isDark ? 36 : 22, Color.red(activeStrk), Color.green(activeStrk), Color.blue(activeStrk)), 99, 0, 0));
            reopenBtn.setPadding(dpToPx(12), dpToPx(7), dpToPx(12), dpToPx(7));
            reopenBtn.setOnClickListener(v -> { dlg.dismiss(); emitToolbarAction("reopenClosedTab", ""); });
            android.widget.LinearLayout.LayoutParams rbLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rbLp.rightMargin = dpToPx(8);
            head.addView(reopenBtn, rbLp);

            TextView closeAllBtn = new TextView(this);
            closeAllBtn.setText("Close All");
            closeAllBtn.setTextColor(Color.parseColor("#EF4444"));
            closeAllBtn.setTextSize(13f);
            closeAllBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            closeAllBtn.setBackground(makeRoundBg(
                isDark ? Color.argb(42, 239, 68, 68) : Color.parseColor("#FFF1F2"),
                99,
                isDark ? Color.argb(72, 239, 68, 68) : Color.parseColor("#FECDD3"), 1));
            closeAllBtn.setPadding(dpToPx(15), dpToPx(7), dpToPx(15), dpToPx(7));
            closeAllBtn.setOnClickListener(v -> {
                dlg.dismiss();
                emitTabsAction(showInc[0] ? "closeAllInc" : "closeAllNorm", "");
            });
            head.addView(closeAllBtn);
            sheet.addView(head);

            // Search tabs rounded pill bar
            android.widget.LinearLayout searchBar = new android.widget.LinearLayout(this);
            searchBar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            searchBar.setGravity(android.view.Gravity.CENTER_VERTICAL);
            searchBar.setBackground(makeRoundBg(cardBg, 18, isDark ? Color.argb(28, 255, 255, 255) : Color.parseColor("#E5E9F0"), 1));
            searchBar.setPadding(dpToPx(12), dpToPx(4), dpToPx(12), dpToPx(4));
            NativeLineIconView sIco = new NativeLineIconView(this, "search", ink2, 1.9f);
            android.widget.LinearLayout.LayoutParams sIcoLp = new android.widget.LinearLayout.LayoutParams(dpToPx(17), dpToPx(17));
            sIcoLp.rightMargin = dpToPx(9);
            searchBar.addView(sIco, sIcoLp);

            final android.widget.EditText searchEt = new android.widget.EditText(this);
            searchEt.setHint("Search tabs");
            searchEt.setTextColor(ink1);
            searchEt.setHintTextColor(ink2);
            searchEt.setTextSize(13.5f);
            searchEt.setSingleLine(true);
            searchEt.setBackground(null);
            searchEt.setPadding(0, dpToPx(7), 0, dpToPx(7));
            searchBar.addView(searchEt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            android.widget.LinearLayout.LayoutParams sbLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sbLp.bottomMargin = dpToPx(14);
            sheet.addView(searchBar, sbLp);

            // Scrollable 2-col Tab Preview Cards
            android.widget.ScrollView sv = new android.widget.ScrollView(this);
            sv.setVerticalScrollBarEnabled(false);
            sv.setClipChildren(false);
            sv.setClipToPadding(false);
            final android.widget.LinearLayout gridHost = new android.widget.LinearLayout(this);
            gridHost.setOrientation(android.widget.LinearLayout.VERTICAL);
            gridHost.setClipChildren(false);
            gridHost.setClipToPadding(false);
            sv.addView(gridHost);
            android.widget.LinearLayout.LayoutParams svLp = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(240));
            svLp.bottomMargin = dpToPx(14);
            sheet.addView(sv, svLp);

            // Bottom Docked Row: [Regular 2 | Incognito 0] + blue [+] + [Done]
            android.widget.LinearLayout bot = new android.widget.LinearLayout(this);
            bot.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            bot.setGravity(android.view.Gravity.CENTER_VERTICAL);

            android.widget.LinearLayout seg = new android.widget.LinearLayout(this);
            seg.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            seg.setBackground(makeRoundBg(pillBg, 18, isDark ? Color.argb(24, 255, 255, 255) : Color.parseColor("#DDE3EC"), 1));
            seg.setPadding(dpToPx(3), dpToPx(3), dpToPx(3), dpToPx(3));

            final android.widget.LinearLayout segNorm = new android.widget.LinearLayout(this);
            segNorm.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            segNorm.setGravity(android.view.Gravity.CENTER);
            segNorm.setPadding(dpToPx(10), dpToPx(9), dpToPx(10), dpToPx(9));
            final NativeLineIconView normIv = new NativeLineIconView(this, "tab_square", activeStrk, 1.9f);
            android.widget.LinearLayout.LayoutParams niLp = new android.widget.LinearLayout.LayoutParams(dpToPx(15), dpToPx(15));
            niLp.rightMargin = dpToPx(6);
            segNorm.addView(normIv, niLp);
            final TextView segNormTv = new TextView(this);
            segNormTv.setText("Regular  " + normCount);
            segNormTv.setTextSize(12.2f); segNormTv.setTypeface(null, android.graphics.Typeface.BOLD); segNormTv.setSingleLine(true);
            segNorm.addView(segNormTv);

            final android.widget.LinearLayout segInc = new android.widget.LinearLayout(this);
            segInc.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            segInc.setGravity(android.view.Gravity.CENTER);
            segInc.setPadding(dpToPx(10), dpToPx(9), dpToPx(10), dpToPx(9));
            final NativeLineIconView incIv = new NativeLineIconView(this, "incognito_hat", ink2, 1.8f);
            android.widget.LinearLayout.LayoutParams iiLp = new android.widget.LinearLayout.LayoutParams(dpToPx(16), dpToPx(16));
            iiLp.rightMargin = dpToPx(5);
            segInc.addView(incIv, iiLp);
            final TextView segIncTv = new TextView(this);
            segIncTv.setText("Incognito  " + incCount);
            segIncTv.setTextSize(12.2f); segIncTv.setTypeface(null, android.graphics.Typeface.BOLD); segIncTv.setSingleLine(true);
            segInc.addView(segIncTv);

            seg.addView(segNorm, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            seg.addView(segInc, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            bot.addView(seg, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            FrameLayout addBtn = makeGradientIconBox("plus", "#1DA1FF", "#0A7BFF", 44, 20, 15, Color.argb(95, 10, 132, 255));
            addBtn.setOnClickListener(v -> {
                dlg.dismiss();
                emitTabsAction(showInc[0] ? "newInc" : "newNorm", "");
            });
            android.widget.LinearLayout.LayoutParams abLp = new android.widget.LinearLayout.LayoutParams(dpToPx(44), dpToPx(44));
            abLp.leftMargin = dpToPx(8);
            abLp.rightMargin = dpToPx(8);
            bot.addView(addBtn, abLp);

            TextView doneBtn = new TextView(this);
            doneBtn.setText("Done");
            doneBtn.setTextColor(ink1);
            doneBtn.setTextSize(13.2f);
            doneBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            doneBtn.setGravity(android.view.Gravity.CENTER);
            doneBtn.setBackground(makeRoundBg(pillBg, 15, isDark ? Color.argb(26, 255, 255, 255) : Color.WHITE, 1));
            doneBtn.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12));
            doneBtn.setOnClickListener(v -> dlg.dismiss());
            bot.addView(doneBtn);
            sheet.addView(bot);

            Runnable renderTabsList = () -> {
                boolean incMode = showInc[0];
                cntBadge.setText(String.valueOf(incMode ? incCount : normCount));
                segNorm.setBackground(!incMode ? makeRoundBg(cardBg, 15, 0, 0) : null);
                applyLiquidElevation(segNorm, !incMode ? 2 : 0, softShadow);
                segNormTv.setTextColor(!incMode ? activeStrk : ink2);
                segInc.setBackground(incMode ? makeRoundBg(Color.parseColor("#7C3AED"), 15, 0, 0) : null);
                segIncTv.setTextColor(incMode ? Color.WHITE : ink2);

                gridHost.removeAllViews();
                org.json.JSONArray arr = incMode ? incTabs : normalTabs;
                java.util.ArrayList<org.json.JSONObject> filtered = new java.util.ArrayList<>();
                String q = queryStr[0].toLowerCase(java.util.Locale.US);
                int total = arr != null ? arr.length() : 0;
                for (int i = 0; i < total; i++) {
                    org.json.JSONObject t = arr.optJSONObject(i);
                    if (t == null) continue;
                    String tt = t.optString("title", "Start Page");
                    String hh = t.optString("host", "Home");
                    if (q.isEmpty() || tt.toLowerCase(java.util.Locale.US).contains(q) || hh.toLowerCase(java.util.Locale.US).contains(q)) {
                        filtered.add(t);
                    }
                }
                int count = filtered.size();
                if (count == 0) {
                    TextView emp = new TextView(this);
                    emp.setText(incMode ? "No Incognito tabs open.\nTap + below to open one." : "No matching tabs.");
                    emp.setTextColor(ink2); emp.setTextSize(13.5f); emp.setGravity(android.view.Gravity.CENTER);
                    emp.setPadding(dpToPx(20), dpToPx(64), dpToPx(20), dpToPx(64));
                    gridHost.addView(emp);
                    return;
                }
                for (int i = 0; i < count; i += 2) {
                    android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                    row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                    row.setClipChildren(false);
                    row.setClipToPadding(false);
                    android.widget.LinearLayout.LayoutParams rlp = new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rlp.bottomMargin = dpToPx(10);

                    for (int c = 0; c < 2; c++) {
                        int idx = i + c;
                        if (idx >= count) {
                            row.addView(new View(this), new android.widget.LinearLayout.LayoutParams(0, 1, 1f));
                            continue;
                        }
                        org.json.JSONObject t = filtered.get(idx);
                        final String tid   = t.optString("id", "");
                        final String title = t.optString("title", "Start Page");
                        final String host  = t.optString("host", "Smart Home");
                        final boolean act  = t.optBoolean("active", false);
                        final boolean isHome = title.toLowerCase(java.util.Locale.US).contains("start page") || host.toLowerCase(java.util.Locale.US).contains("home");

                        android.widget.LinearLayout card = new android.widget.LinearLayout(this);
                        card.setOrientation(android.widget.LinearLayout.VERTICAL);
                        card.setBackground(makeRoundBg(cardBg, 22, act ? activeStrk : cardStroke, act ? 2 : 1));
                        applyLiquidElevation(card, act ? 5 : 3, act ? Color.argb(72, 10, 132, 255) : softShadow);

                        // Upper soft preview surface with centered white rounded icon card
                        FrameLayout previewArea = new FrameLayout(this);
                        previewArea.setBackground(makeRoundBg(isDark ? Color.parseColor("#232C42") : Color.parseColor("#EEF2FB"), 18, 0, 0));
                        FrameLayout centerBadge = new FrameLayout(this);
                        centerBadge.setBackground(makeRoundBg(isDark ? Color.parseColor("#182032") : Color.WHITE, 14, 0, 0));
                        applyLiquidElevation(centerBadge, 2, softShadow);
                        if (isHome) {
                            NativeLineIconView cIv = new NativeLineIconView(this, "menu_compass", activeStrk, 2f);
                            FrameLayout.LayoutParams cIvLp = new FrameLayout.LayoutParams(dpToPx(22), dpToPx(22));
                            cIvLp.gravity = android.view.Gravity.CENTER;
                            centerBadge.addView(cIv, cIvLp);
                        } else {
                            TextView mono = new TextView(this);
                            String ch = host.length() > 0 ? host.substring(0, 1).toUpperCase(java.util.Locale.US) : "W";
                            mono.setText(ch); mono.setTextColor(ink1); mono.setTextSize(18f);
                            mono.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
                            mono.setGravity(android.view.Gravity.CENTER);
                            centerBadge.addView(mono, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                        }
                        FrameLayout.LayoutParams cbCenterLp = new FrameLayout.LayoutParams(dpToPx(46), dpToPx(46));
                        cbCenterLp.gravity = android.view.Gravity.CENTER;
                        previewArea.addView(centerBadge, cbCenterLp);
                        android.widget.LinearLayout.LayoutParams pLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(112));
                        pLp.setMargins(dpToPx(4), dpToPx(4), dpToPx(4), 0);
                        card.addView(previewArea, pLp);

                        // Lower info footer strip: icon + title/host + circular close X
                        android.widget.LinearLayout foot = new android.widget.LinearLayout(this);
                        foot.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                        foot.setGravity(android.view.Gravity.CENTER_VERTICAL);
                        foot.setPadding(dpToPx(10), dpToPx(9), dpToPx(9), dpToPx(10));

                        if (isHome) {
                            NativeLineIconView sBadge = new NativeLineIconView(this, "menu_compass", activeStrk, 1.9f);
                            android.widget.LinearLayout.LayoutParams sbIcoLp = new android.widget.LinearLayout.LayoutParams(dpToPx(16), dpToPx(16));
                            sbIcoLp.rightMargin = dpToPx(7);
                            foot.addView(sBadge, sbIcoLp);
                        } else {
                            TextView sMono = new TextView(this);
                            String ch = host.length() > 0 ? host.substring(0, 1).toUpperCase(java.util.Locale.US) : "W";
                            sMono.setText(ch); sMono.setTextColor(ink1); sMono.setTextSize(12.5f);
                            sMono.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
                            sMono.setGravity(android.view.Gravity.CENTER);
                            android.widget.LinearLayout.LayoutParams sbIcoLp = new android.widget.LinearLayout.LayoutParams(dpToPx(18), dpToPx(18));
                            sbIcoLp.rightMargin = dpToPx(6);
                            foot.addView(sMono, sbIcoLp);
                        }

                        android.widget.LinearLayout txtCol = new android.widget.LinearLayout(this);
                        txtCol.setOrientation(android.widget.LinearLayout.VERTICAL);
                        TextView titleT = new TextView(this);
                        titleT.setText(title); titleT.setTextColor(ink1); titleT.setTextSize(12.2f);
                        titleT.setTypeface(null, android.graphics.Typeface.BOLD); titleT.setSingleLine(true);
                        titleT.setEllipsize(android.text.TextUtils.TruncateAt.END);
                        TextView hostTv = new TextView(this);
                        hostTv.setText(host); hostTv.setTextColor(ink2); hostTv.setTextSize(10.3f);
                        hostTv.setSingleLine(true); hostTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                        txtCol.addView(titleT); txtCol.addView(hostTv);
                        foot.addView(txtCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                        FrameLayout xBtn = makeIconBox("close", ink2, pillBg, 24, 11, 99);
                        xBtn.setOnClickListener(v -> {
                            dlg.dismiss();
                            emitTabsAction(showInc[0] ? "closeInc" : "closeNorm", tid);
                        });
                        android.widget.LinearLayout.LayoutParams xLp = new android.widget.LinearLayout.LayoutParams(dpToPx(24), dpToPx(24));
                        xLp.leftMargin = dpToPx(4);
                        foot.addView(xBtn, xLp);
                        card.addView(foot);

                        card.setOnClickListener(v -> {
                            dlg.dismiss();
                            emitTabsAction(showInc[0] ? "selectInc" : "selectNorm", tid);
                        });
                        android.widget.LinearLayout.LayoutParams clp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        if (c == 1) clp.leftMargin = dpToPx(10);
                        row.addView(card, clp);
                    }
                    gridHost.addView(row, rlp);
                }
            };
            renderTabsList.run();
            segNorm.setOnClickListener(v -> { showInc[0] = false; renderTabsList.run(); });
            segInc.setOnClickListener(v -> { showInc[0] = true; renderTabsList.run(); });
            searchEt.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    queryStr[0] = s != null ? s.toString().trim() : "";
                    renderTabsList.run();
                }
                @Override public void afterTextChanged(android.text.Editable s) {}
            });

            dlg.setContentView(wrapFloatingSheet(sheet));
            android.view.Window win = dlg.getWindow();
            if (win != null) {
                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
                win.setGravity(android.view.Gravity.BOTTOM);
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                win.setDimAmount(0.42f);
                win.getAttributes().windowAnimations = android.R.style.Animation_InputMethod;
            }
            activeNativeTabsDialog = dlg;
            dlg.show();
        } catch (Throwable ignored) {}
    }

    private android.app.Dialog activeNativeSheetDialog = null;

    private void emitSheetAction(String action, String arg) {
        handleNativeSheetAction(action, arg);
    }

    private android.app.Dialog createBaseNativeSheet(boolean isDark, String title, String rightBtnTxt, int rightBtnColor, View.OnClickListener onRightClick, android.widget.LinearLayout[] outBody) {
        return createLiquidNativeSheet(isDark, title, rightBtnTxt, rightBtnColor, onRightClick, "Done", false, 0.72f, outBody);
    }

    private android.app.Dialog createLiquidNativeSheet(boolean isDark, String title, String rightBtnTxt, int rightBtnColor, View.OnClickListener onRightClick, String doneLabel, boolean blueDonePill, float maxHeightRatio, android.widget.LinearLayout[] outBody) {
        if (activeNativeSheetDialog != null && activeNativeSheetDialog.isShowing()) {
            try { activeNativeSheetDialog.dismiss(); } catch (Throwable ignored) {}
        }
        final int sheetBg     = isDark ? Color.parseColor("#131824") : Color.parseColor("#F4F6FB");
        final int sheetBorder = isDark ? Color.argb(46, 255, 255, 255) : Color.argb(245, 255, 255, 255);
        final int ink1        = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
        final int pillBg      = isDark ? Color.parseColor("#252E42") : Color.parseColor("#E6EAF0");
        final int softShadow  = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(36, 15, 23, 42);

        final android.app.Dialog dlg = new android.app.Dialog(this);
        dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dlg.setCancelable(true);
        dlg.setCanceledOnTouchOutside(true);

        android.widget.LinearLayout sheet = new android.widget.LinearLayout(this);
        sheet.setOrientation(android.widget.LinearLayout.VERTICAL);
        sheet.setClipChildren(true);
        sheet.setClipToPadding(true);
        sheet.setBackground(makeLiquidSheetSurface(isDark, 32));
        sheet.setPadding(dpToPx(16), dpToPx(10), dpToPx(16), dpToPx(16));
        if (Build.VERSION.SDK_INT >= 21) {
            sheet.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(32));
                }
            });
            sheet.setClipToOutline(true);
        }
        applyLiquidElevation(sheet, 14, isDark ? Color.argb(120, 0, 0, 0) : Color.argb(46, 15, 23, 42));

        View grabber = new View(this);
        grabber.setBackground(makeRoundBg(isDark ? Color.argb(72, 255, 255, 255) : Color.parseColor("#C7CCD6"), 99, 0, 0));
        android.widget.LinearLayout.LayoutParams glp = new android.widget.LinearLayout.LayoutParams(dpToPx(40), dpToPx(4));
        glp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        glp.bottomMargin = dpToPx(10);
        sheet.addView(grabber, glp);

        android.widget.LinearLayout head = new android.widget.LinearLayout(this);
        head.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        head.setGravity(android.view.Gravity.CENTER_VERTICAL);
        head.setPadding(dpToPx(2), 0, dpToPx(2), dpToPx(12));

        TextView titleTv = new TextView(this);
        titleTv.setText(title);
        titleTv.setTextColor(ink1);
        titleTv.setTextSize(20f);
        titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
        head.addView(titleTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (rightBtnTxt != null && !rightBtnTxt.isEmpty()) {
            TextView rBtn = new TextView(this);
            rBtn.setText(rightBtnTxt);
            rBtn.setTextColor(rightBtnColor);
            rBtn.setTextSize(13f);
            rBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            rBtn.setBackground(makeRoundBg(pillBg, 99, 0, 0));
            rBtn.setPadding(dpToPx(14), dpToPx(7), dpToPx(14), dpToPx(7));
            if (onRightClick != null) rBtn.setOnClickListener(onRightClick);
            android.widget.LinearLayout.LayoutParams rlp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.rightMargin = dpToPx(8);
            head.addView(rBtn, rlp);
        }

        TextView doneBtn = new TextView(this);
        doneBtn.setText(doneLabel != null ? doneLabel : "Done");
        doneBtn.setTextSize(13.5f);
        doneBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        if (blueDonePill) {
            doneBtn.setTextColor(Color.WHITE);
            android.graphics.drawable.GradientDrawable blueBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[]{ Color.parseColor("#1DA1FF"), Color.parseColor("#0A7BFF") });
            blueBg.setCornerRadius(dpToPx(99));
            doneBtn.setBackground(blueBg);
            applyLiquidElevation(doneBtn, 4, Color.argb(95, 10, 132, 255));
        } else {
            doneBtn.setTextColor(isDark ? Color.parseColor("#93C5FD") : Color.parseColor("#007AFF"));
            doneBtn.setBackground(makeLiquidGlassSurface(
                isDark ? Color.argb(220, 42, 54, 80) : Color.argb(245, 238, 243, 251),
                isDark ? Color.argb(230, 31, 41, 62) : Color.argb(245, 224, 232, 245),
                99, isDark ? Color.argb(45, 255, 255, 255) : Color.argb(240, 255, 255, 255), 1,
                isDark ? Color.argb(34, 255, 255, 255) : Color.argb(150, 255, 255, 255)));
            applyLiquidElevation(doneBtn, 2, softShadow);
        }
        doneBtn.setPadding(dpToPx(16), dpToPx(7), dpToPx(16), dpToPx(7));
        doneBtn.setOnClickListener(v -> dlg.dismiss());
        head.addView(doneBtn);
        sheet.addView(head);

        View hdrDiv = new View(this);
        hdrDiv.setBackgroundColor(isDark ? Color.argb(26, 255, 255, 255) : Color.argb(20, 15, 23, 42));
        android.widget.LinearLayout.LayoutParams hdLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        hdLp.bottomMargin = dpToPx(14);
        sheet.addView(hdrDiv, hdLp);

        android.widget.LinearLayout body = new android.widget.LinearLayout(this);
        body.setOrientation(android.widget.LinearLayout.VERTICAL);
        body.setClipChildren(true);
        body.setClipToPadding(true);
        body.setPadding(dpToPx(1), dpToPx(2), dpToPx(1), dpToPx(4));

        if (maxHeightRatio > 0f) {
            final int maxH = Math.round(getResources().getDisplayMetrics().heightPixels * maxHeightRatio);
            android.widget.ScrollView sv = new android.widget.ScrollView(this) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    super.onMeasure(widthMeasureSpec, View.MeasureSpec.makeMeasureSpec(maxH, View.MeasureSpec.AT_MOST));
                }
            };
            sv.setVerticalScrollBarEnabled(false);
            sv.setClipChildren(true);
            sv.setClipToPadding(true);
            sv.setVerticalFadingEdgeEnabled(false);
            sv.addView(body);
            sheet.addView(sv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            sheet.addView(body, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        dlg.setContentView(wrapFloatingSheet(sheet));
        android.view.Window win = dlg.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            win.setGravity(android.view.Gravity.BOTTOM);
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            win.setDimAmount(0.42f);
            win.getAttributes().windowAnimations = android.R.style.Animation_InputMethod;
        }
        outBody[0] = body;
        activeNativeSheetDialog = dlg;
        return dlg;
    }

    /** Wraps any Native Bottom Sheet into a Floating Detached 4-Corner iOS Liquid Glass Card */
    private FrameLayout wrapFloatingSheet(View sheet) {
        FrameLayout wrap = new FrameLayout(this);
        wrap.setBackgroundColor(Color.TRANSPARENT);
        wrap.setClipChildren(false);
        wrap.setClipToPadding(false);
        int sidePx = dpToPx(10);
        int botPx  = dpToPx(12);
        wrap.setPadding(sidePx, dpToPx(8), sidePx, botPx);
        wrap.addView(sheet, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return wrap;
    }

    private android.widget.LinearLayout makeGroupedCardContainer(boolean isDark) {
        final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
        final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
        final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);
        android.widget.LinearLayout grp = new android.widget.LinearLayout(this);
        grp.setOrientation(android.widget.LinearLayout.VERTICAL);
        grp.setBackground(makeLiquidGlassCard(isDark, 24));
        applyLiquidElevation(grp, 5, isDark ? Color.argb(95, 0, 0, 0) : Color.argb(34, 15, 23, 42));
        return grp;
    }

    private View makeGroupedDivider(boolean isDark) {
        View d = new View(this);
        d.setBackgroundColor(isDark ? Color.argb(22, 255, 255, 255) : Color.argb(16, 15, 23, 42));
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = dpToPx(16);
        lp.rightMargin = dpToPx(16);
        d.setLayoutParams(lp);
        return d;
    }

    private android.widget.LinearLayout makeNativeSwitchRow(boolean isDark, String title, String sub, boolean initialOn, java.util.function.Consumer<Boolean> onToggle) {
        final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
        final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
        final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
        final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
        final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);

        android.widget.LinearLayout row = new android.widget.LinearLayout(this);
        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setBackground(makeLiquidGlassCard(isDark, 22));
        row.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
        applyLiquidElevation(row, 4, isDark ? Color.argb(95, 0, 0, 0) : Color.argb(34, 15, 23, 42));

        android.widget.LinearLayout txt = new android.widget.LinearLayout(this);
        txt.setOrientation(android.widget.LinearLayout.VERTICAL);
        TextView t1 = new TextView(this);
        t1.setText(title); t1.setTextColor(ink1); t1.setTextSize(13.8f);
        t1.setTypeface(null, android.graphics.Typeface.BOLD);
        txt.addView(t1);
        if (sub != null && !sub.isEmpty()) {
            TextView t2 = new TextView(this);
            t2.setText(sub); t2.setTextColor(ink2); t2.setTextSize(11.2f);
            t2.setPadding(0, dpToPx(1), 0, 0);
            txt.addView(t2);
        }
        row.addView(txt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout track = makeIosLiquidSwitch(isDark, initialOn, onToggle);
        row.setOnClickListener(v -> track.performClick());
        row.addView(track, new android.widget.LinearLayout.LayoutParams(dpToPx(54), dpToPx(32)));
        return row;
    }

    private android.widget.LinearLayout makeGroupedIconSwitchRow(boolean isDark, String iconKind, String c1Hex, String c2Hex, String title, String sub, boolean initialOn, java.util.function.Consumer<Boolean> onToggle) {
        final int ink1 = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
        final int ink2 = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");

        android.widget.LinearLayout row = new android.widget.LinearLayout(this);
        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));

        int accCol = getActiveAccentColor(isDark);
        int softGlassBg = Color.argb(isDark ? 36 : 24, Color.red(accCol), Color.green(accCol), Color.blue(accCol));
        FrameLayout ico = makeIconBox(iconKind, accCol, softGlassBg, 38, 19, 12);
        android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(38), dpToPx(38));
        ilp.rightMargin = dpToPx(12);
        row.addView(ico, ilp);

        android.widget.LinearLayout txt = new android.widget.LinearLayout(this);
        txt.setOrientation(android.widget.LinearLayout.VERTICAL);
        TextView t1 = new TextView(this);
        t1.setText(title); t1.setTextColor(ink1); t1.setTextSize(13.8f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
        txt.addView(t1);
        if (sub != null && !sub.isEmpty()) {
            TextView t2 = new TextView(this);
            t2.setText(sub); t2.setTextColor(ink2); t2.setTextSize(11.2f); t2.setPadding(0, dpToPx(1), 0, 0);
            txt.addView(t2);
        }
        row.addView(txt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout track = makeIosLiquidSwitch(isDark, initialOn, onToggle);
        row.setOnClickListener(v -> track.performClick());
        android.widget.LinearLayout.LayoutParams swLp = new android.widget.LinearLayout.LayoutParams(dpToPx(54), dpToPx(32));
        swLp.leftMargin = dpToPx(8);
        row.addView(track, swLp);
        return row;
    }

    private android.widget.LinearLayout makeGroupedIconNavRow(boolean isDark, String iconKind, String c1Hex, String c2Hex, String title, String sub, int titleColorOverride, boolean useGoogleBadge, View.OnClickListener onClick) {
        final int ink1 = titleColorOverride != 0 ? titleColorOverride : (isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A"));
        final int ink2 = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");

        android.widget.LinearLayout row = new android.widget.LinearLayout(this);
        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));

        FrameLayout ico;
        if (useGoogleBadge) {
            int accCol = getActiveAccentColor(isDark);
            int softGlassBg = Color.argb(isDark ? 36 : 24, Color.red(accCol), Color.green(accCol), Color.blue(accCol));
            ico = new FrameLayout(this);
            ico.setBackground(makeRoundBg(softGlassBg, 12, 0, 0));
            String letter = (sub != null && !sub.trim().isEmpty())
                ? sub.trim().substring(0, 1).toUpperCase(java.util.Locale.US) : "G";
            TextView letTv = new TextView(this);
            letTv.setText(letter);
            letTv.setTextColor(accCol);
            letTv.setTextSize(18f);
            letTv.setTypeface(null, android.graphics.Typeface.BOLD);
            letTv.setGravity(android.view.Gravity.CENTER);
            ico.addView(letTv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            int accCol = titleColorOverride != 0 ? titleColorOverride : getActiveAccentColor(isDark);
            int softGlassBg = Color.argb(isDark ? 36 : 24, Color.red(accCol), Color.green(accCol), Color.blue(accCol));
            ico = makeIconBox(iconKind, accCol, softGlassBg, 38, 19, 12);
        }
        android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(38), dpToPx(38));
        ilp.rightMargin = dpToPx(12);
        row.addView(ico, ilp);

        android.widget.LinearLayout col = new android.widget.LinearLayout(this);
        col.setOrientation(android.widget.LinearLayout.VERTICAL);
        TextView t1 = new TextView(this);
        t1.setText(title); t1.setTextColor(ink1); t1.setTextSize(13.8f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
        TextView t2 = new TextView(this);
        t2.setText(sub); t2.setTextColor(ink2); t2.setTextSize(11.2f);
        t2.setSingleLine(true); t2.setEllipsize(android.text.TextUtils.TruncateAt.END); t2.setPadding(0, dpToPx(1), 0, 0);
        col.addView(t1); col.addView(t2);
        row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arr = new TextView(this);
        arr.setText("›"); arr.setTextColor(ink2); arr.setTextSize(20f);
        row.addView(arr);
        row.setOnClickListener(onClick);
        return row;
    }

    private android.widget.LinearLayout makeNativeSegPicker(boolean isDark, String[] labels, String[] keys, String activeKey, java.util.function.Consumer<String> onSelect) {
        final int pillBg     = isDark ? Color.parseColor("#1E2638") : Color.parseColor("#ECEFF4");
        final int actBg      = isDark ? Color.parseColor("#2B3856") : Color.WHITE;
        final int actInk     = isDark ? Color.parseColor("#93C5FD") : Color.parseColor("#007AFF");
        final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#334155");
        final int softShadow = isDark ? Color.argb(60, 0, 0, 0) : Color.argb(28, 15, 23, 42);

        android.widget.LinearLayout bar = new android.widget.LinearLayout(this);
        bar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        bar.setBackground(makeRoundBg(pillBg, 99, isDark ? Color.argb(24, 255, 255, 255) : Color.parseColor("#DFE4EC"), 1));
        bar.setPadding(dpToPx(3), dpToPx(3), dpToPx(3), dpToPx(3));

        final TextView[] btns = new TextView[labels.length];
        final String[] cur = new String[]{ activeKey };
        Runnable sync = () -> {
            for (int i = 0; i < btns.length; i++) {
                boolean on = keys[i].equals(cur[0]);
                btns[i].setBackground(on ? makeRoundBg(actBg, 99, 0, 0) : null);
                applyLiquidElevation(btns[i], on ? 2 : 0, softShadow);
                btns[i].setTextColor(on ? actInk : ink2);
            }
        };
        for (int i = 0; i < labels.length; i++) {
            final String k = keys[i];
            TextView tv = new TextView(this);
            tv.setText(labels[i]);
            tv.setTextSize(11.6f);
            tv.setSingleLine(true);
            tv.setMaxLines(1);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setPadding(dpToPx(6), dpToPx(7), dpToPx(6), dpToPx(7));
            tv.setOnClickListener(v -> {
                cur[0] = k;
                sync.run();
                if (onSelect != null) onSelect.accept(k);
            });
            btns[i] = tv;
            bar.addView(tv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        sync.run();
        return bar;
    }

    private TextView makeSectionHdr(boolean isDark, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569"));
        tv.setTextSize(11f);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        if (Build.VERSION.SDK_INT >= 21) tv.setLetterSpacing(0.06f);
        tv.setPadding(dpToPx(6), dpToPx(12), dpToPx(4), dpToPx(7));
        return tv;
    }

    /** 1. Native Bookmarks Sheet (iOS Liquid Glass 20dp Cards) */
    private void openNativeBookmarksDialog(String json) {
        try {
            org.json.JSONObject obj = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            final boolean isDark = obj.optBoolean("dark", smartAdLastDark);
            final org.json.JSONArray items = obj.optJSONArray("items");
            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int pillBg     = isDark ? Color.parseColor("#252E42") : Color.parseColor("#E6EAF0");
            final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createBaseNativeSheet(isDark, "Bookmarks", null, 0, null, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            // v72: Bookmarks HTML Import & Export bar (Chrome/Brave compatible)
            android.widget.LinearLayout ioRow = new android.widget.LinearLayout(this);
            ioRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            int accB = getActiveAccentColor(isDark);
            TextView impBtn = new TextView(this);
            impBtn.setText("Import HTML"); impBtn.setTextColor(accB); impBtn.setTextSize(12.5f); impBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            impBtn.setGravity(android.view.Gravity.CENTER);
            impBtn.setBackground(makeRoundBg(Color.argb(isDark ? 36 : 22, Color.red(accB), Color.green(accB), Color.blue(accB)), 14, 0, 0));
            impBtn.setPadding(dpToPx(12), dpToPx(9), dpToPx(12), dpToPx(9));
            impBtn.setOnClickListener(v -> {
                dlg.dismiss();
                try {
                    Intent pi = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    pi.addCategory(Intent.CATEGORY_OPENABLE);
                    pi.setType("text/html");
                    startActivityForResult(pi, REQ_IMPORT_BOOKMARKS);
                } catch (Throwable e) { Toast.makeText(MainActivity.this, "File picker unavailable", Toast.LENGTH_SHORT).show(); }
            });
            android.widget.LinearLayout.LayoutParams iLp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            iLp.rightMargin = dpToPx(8);
            ioRow.addView(impBtn, iLp);
            TextView expBtn = new TextView(this);
            expBtn.setText("Export HTML"); expBtn.setTextColor(ink1); expBtn.setTextSize(12.5f); expBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            expBtn.setGravity(android.view.Gravity.CENTER);
            expBtn.setBackground(makeLiquidGlassCard(isDark, 14));
            applyLiquidElevation(expBtn, 2, softShadow);
            expBtn.setPadding(dpToPx(12), dpToPx(9), dpToPx(12), dpToPx(9));
            expBtn.setOnClickListener(v -> exportBookmarksHtml(items));
            ioRow.addView(expBtn, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            addSpacedRow(body, ioRow);

            int n = items != null ? items.length() : 0;
            if (n == 0) {
                TextView emp = new TextView(this);
                emp.setText("No bookmarks saved yet.");
                emp.setTextColor(ink2); emp.setTextSize(13.5f); emp.setGravity(android.view.Gravity.CENTER);
                emp.setPadding(0, dpToPx(60), 0, dpToPx(60));
                body.addView(emp);
            } else {
                for (int i = 0; i < n; i++) {
                    org.json.JSONObject it = items.optJSONObject(i);
                    if (it == null) continue;
                    final String url = it.optString("url", "");
                    final String title = it.optString("title", url);
                    android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                    row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                    row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    row.setBackground(makeLiquidGlassCard(isDark, 20));
                    row.setPadding(dpToPx(12), dpToPx(11), dpToPx(12), dpToPx(11));
                    applyLiquidElevation(row, 4, softShadow);

                    FrameLayout ico = makeIconBox("bookmark", Color.parseColor("#D97706"),
                        isDark ? Color.argb(46, 217, 119, 6) : Color.parseColor("#FEF3C7"), 38, 19, 12);
                    android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(38), dpToPx(38));
                    ilp.rightMargin = dpToPx(11);
                    row.addView(ico, ilp);

                    android.widget.LinearLayout col = new android.widget.LinearLayout(this);
                    col.setOrientation(android.widget.LinearLayout.VERTICAL);
                    TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(ink1); t1.setTextSize(13.5f); t1.setTypeface(null, android.graphics.Typeface.BOLD); t1.setSingleLine(true); t1.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    TextView t2 = new TextView(this); t2.setText(url); t2.setTextColor(ink2); t2.setTextSize(11f); t2.setSingleLine(true); t2.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    col.addView(t1); col.addView(t2);
                    row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                    FrameLayout del = makeIconBox("close", ink2, pillBg, 28, 12, 99);
                    del.setOnClickListener(v -> { dlg.dismiss(); emitSheetAction("delBookmark", url); });
                    row.addView(del);

                    row.setOnClickListener(v -> { dlg.dismiss(); emitSheetAction("openUrl", url); });
                    addSpacedRow(body, row);
                }
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 2. Native History Sheet (iOS Liquid Glass 20dp Cards + Don't Save History Toggle) */
    private void openNativeHistoryDialog(String json) {
        try {
            org.json.JSONObject obj = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            final boolean isDark = obj.optBoolean("dark", smartAdLastDark);
            final boolean dontSave = obj.optBoolean("dontSave", true);
            final org.json.JSONArray items = obj.optJSONArray("items");
            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog[] dlgRef = new android.app.Dialog[1];
            final android.app.Dialog dlg = createBaseNativeSheet(isDark, "History", "Clear", Color.parseColor("#EF4444"),
                v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); emitSheetAction("clearHistory", ""); }, bodyRef);
            dlgRef[0] = dlg;
            android.widget.LinearLayout body = bodyRef[0];

            android.widget.LinearLayout swRow = makeNativeSwitchRow(isDark, "Don't Save History", "Pause saving visited websites", dontSave,
                on -> emitSheetAction("setDontSaveHistory", on ? "1" : "0"));
            android.widget.LinearLayout.LayoutParams swLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            swLp.bottomMargin = dpToPx(12);
            body.addView(swRow, swLp);

            int n = items != null ? items.length() : 0;
            if (n == 0) {
                TextView emp = new TextView(this);
                emp.setText(dontSave ? "History saving is paused.\nVisited pages are not stored." : "No browsing history yet.");
                emp.setTextColor(ink2); emp.setTextSize(13.2f); emp.setGravity(android.view.Gravity.CENTER);
                emp.setPadding(0, dpToPx(50), 0, dpToPx(50));
                body.addView(emp);
            } else {
                for (int i = 0; i < Math.min(n, 40); i++) {
                    org.json.JSONObject it = items.optJSONObject(i);
                    if (it == null) continue;
                    final String url = it.optString("url", "");
                    final String title = it.optString("title", url);
                    android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                    row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                    row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    row.setBackground(makeLiquidGlassCard(isDark, 20));
                    row.setPadding(dpToPx(12), dpToPx(11), dpToPx(12), dpToPx(11));
                    applyLiquidElevation(row, 4, softShadow);

                    FrameLayout ico = makeIconBox("clock", Color.parseColor("#7C3AED"),
                        isDark ? Color.argb(46, 139, 92, 246) : Color.parseColor("#EDE9FE"), 36, 18, 12);
                    android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(36), dpToPx(36));
                    ilp.rightMargin = dpToPx(11);
                    row.addView(ico, ilp);

                    android.widget.LinearLayout col = new android.widget.LinearLayout(this);
                    col.setOrientation(android.widget.LinearLayout.VERTICAL);
                    TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(ink1); t1.setTextSize(13.2f); t1.setTypeface(null, android.graphics.Typeface.BOLD); t1.setSingleLine(true); t1.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    TextView t2 = new TextView(this); t2.setText(url); t2.setTextColor(ink2); t2.setTextSize(10.8f); t2.setSingleLine(true); t2.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    col.addView(t1); col.addView(t2);
                    row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                    row.setOnClickListener(v -> { dlg.dismiss(); emitSheetAction("openUrl", url); });
                    addSpacedRow(body, row);
                }
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** Custom Opera-style Speedometer Gauge View (exact 15312.png match) */
    private static class SpeedGaugeView extends View {
        private float targetRatio = 0f; // 0..1
        private float currentRatio = 0f;
        private boolean isDark = false;
        private final android.graphics.Paint trackP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint arcP   = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint needleP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.RectF oval = new android.graphics.RectF();

        public SpeedGaugeView(android.content.Context ctx, boolean dark) {
            super(ctx);
            this.isDark = dark;
            trackP.setStyle(android.graphics.Paint.Style.STROKE);
            trackP.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            arcP.setStyle(android.graphics.Paint.Style.STROKE);
            arcP.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            needleP.setStyle(android.graphics.Paint.Style.FILL);
            needleP.setColor(Color.parseColor("#EF4444"));
        }

        public void setSpeedBytesPerSec(long bps) {
            // Smooth curved scale: 0 -> 0.0, 500KB/s -> ~0.32, 2MB/s -> ~0.58, 5MB/s -> ~0.78, 15MB/s+ -> 1.0
            if (bps <= 0) {
                targetRatio = 0f;
            } else {
                double mb = bps / (1024.0 * 1024.0);
                double r = Math.log10(1.0 + mb * 3.5) / Math.log10(1.0 + 18.0 * 3.5);
                targetRatio = (float) Math.max(0.06, Math.min(1.0, r));
            }
            invalidate();
        }

        @Override
        protected void onDraw(android.graphics.Canvas c) {
            super.onDraw(c);
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;

            if (Math.abs(currentRatio - targetRatio) > 0.008f) {
                currentRatio += (targetRatio - currentRatio) * 0.28f;
                postInvalidateOnAnimation();
            } else {
                currentRatio = targetRatio;
            }

            float strokeW = Math.min(w, h) * 0.145f;
            trackP.setStrokeWidth(strokeW);
            trackP.setColor(isDark ? Color.parseColor("#253047") : Color.parseColor("#EEF2F6"));
            arcP.setStrokeWidth(strokeW);

            float pad = strokeW * 0.7f;
            float size = Math.min(w - pad * 2f, (h - pad) * 1.85f);
            float cx = w * 0.5f;
            float cy = h * 0.86f;
            float rad = size * 0.5f;
            oval.set(cx - rad, cy - rad, cx + rad, cy + rad);

            // 180-degree semicircle track (180 -> 360)
            c.drawArc(oval, 180f, 180f, false, trackP);

            // Green-to-emerald gradient progress arc
            if (currentRatio > 0.01f) {
                android.graphics.LinearGradient grad = new android.graphics.LinearGradient(
                    oval.left, cy, oval.right, cy,
                    new int[]{ Color.parseColor("#84CC16"), Color.parseColor("#22C55E"), Color.parseColor("#10B981") },
                    null, android.graphics.Shader.TileMode.CLAMP);
                arcP.setShader(grad);
                c.drawArc(oval, 180f, 180f * currentRatio, false, arcP);
            }

            // Red tapered needle pointing to current speed angle
            float angleDeg = 180f + (180f * currentRatio);
            double radAng = Math.toRadians(angleDeg);
            float tipLen = rad * 0.68f;
            float tipX = cx + (float) (Math.cos(radAng) * tipLen);
            float tipY = cy + (float) (Math.sin(radAng) * tipLen);
            float baseR = strokeW * 0.38f;
            double perp = radAng + Math.PI / 2.0;
            float bx1 = cx + (float) (Math.cos(perp) * baseR);
            float by1 = cy + (float) (Math.sin(perp) * baseR);
            float bx2 = cx - (float) (Math.cos(perp) * baseR);
            float by2 = cy - (float) (Math.sin(perp) * baseR);

            android.graphics.Path np = new android.graphics.Path();
            np.moveTo(bx1, by1);
            np.lineTo(tipX, tipY);
            np.lineTo(bx2, by2);
            np.close();
            c.drawPath(np, needleP);
            c.drawCircle(cx, cy, baseR, needleP);
        }
    }

    /** Circular Progress Ring around Pause/Play icon (exact 15312.png card match) */
    private static class CircularRingView extends View {
        private int progress = 0;
        private boolean isDark = false;
        private int ringColor = Color.parseColor("#22C55E");
        private final android.graphics.Paint bgP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint fgP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.RectF oval = new android.graphics.RectF();

        public CircularRingView(android.content.Context ctx, boolean dark, int color) {
            super(ctx);
            this.isDark = dark;
            this.ringColor = color;
            bgP.setStyle(android.graphics.Paint.Style.STROKE);
            fgP.setStyle(android.graphics.Paint.Style.STROKE);
            fgP.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        }

        public void setProgress(int p) {
            this.progress = Math.max(0, Math.min(100, p));
            invalidate();
        }

        @Override
        protected void onDraw(android.graphics.Canvas c) {
            super.onDraw(c);
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float sw = Math.max(3f, w * 0.095f);
            bgP.setStrokeWidth(sw);
            bgP.setColor(isDark ? Color.parseColor("#2A354D") : Color.parseColor("#E2E8F0"));
            fgP.setStrokeWidth(sw);
            fgP.setColor(ringColor);
            float pad = sw * 0.6f;
            oval.set(pad, pad, w - pad, h - pad);
            c.drawOval(oval, bgP);
            if (progress > 0) {
                c.drawArc(oval, -90f, 360f * (progress / 100f), false, fgP);
            }
        }
    }

    /** 3. Native Downloads Page (Chrome + Opera Speedometer Design — 15312.png) */
    private void openNativeDownloadsDialog(String json) {
        try {
            ensureGlobalDownloadListener();
            org.json.JSONObject obj = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            final boolean isDark = obj.optBoolean("dark", nativeToolbarDark);
            final int bgCol      = isDark ? Color.parseColor("#0D0D0F") : Color.parseColor("#E6EEFB");
            final int cardBg     = isDark ? Color.parseColor("#1B2438") : Color.parseColor("#F8FAFF");
            final int cardStroke = isDark ? Color.argb(30, 255, 255, 255) : Color.argb(18, 15, 23, 42);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#111827");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#6B7280");
            final int accent     = Color.parseColor("#2563EB");

            final android.app.Dialog dlg = new android.app.Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
            if (dlg.getWindow() != null) {
                dlg.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                dlg.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                dlg.getWindow().setStatusBarColor(bgCol);
                dlg.getWindow().setNavigationBarColor(bgCol);
                if (Build.VERSION.SDK_INT >= 23) {
                    View decor = dlg.getWindow().getDecorView();
                    int flags = decor.getSystemUiVisibility();
                    if (!isDark) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    decor.setSystemUiVisibility(flags);
                }
            }

            android.widget.LinearLayout root = new android.widget.LinearLayout(this);
            root.setOrientation(android.widget.LinearLayout.VERTICAL);
            root.setBackground(makeLiquidBackdrop(isDark));
            root.setPadding(0, statusInsetPx, 0, Math.max(dpToPx(8), navInsetPx));

            // 1. Top Header Bar: [←]  Downloads   [⋮]  [🔍]
            android.widget.LinearLayout hdr = new android.widget.LinearLayout(this);
            hdr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            hdr.setGravity(android.view.Gravity.CENTER_VERTICAL);
            hdr.setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(8));

            FrameLayout backBtn = makeIconBox("back", ink1, Color.TRANSPARENT, 40, 20, 99);
            backBtn.setOnClickListener(v -> dlg.dismiss());
            hdr.addView(backBtn);

            TextView titleTv = new TextView(this);
            titleTv.setText("Downloads");
            titleTv.setTextColor(ink1);
            titleTv.setTextSize(19.5f);
            titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
            titleTv.setPadding(dpToPx(10), 0, 0, 0);
            hdr.addView(titleTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final android.widget.EditText searchEt = new android.widget.EditText(this);
            searchEt.setHint("Search downloads...");
            searchEt.setHintTextColor(ink2);
            searchEt.setTextColor(ink1);
            searchEt.setTextSize(14f);
            searchEt.setSingleLine(true);
            searchEt.setBackground(makeRoundBg(cardBg, 16, cardStroke, 1));
            searchEt.setPadding(dpToPx(14), dpToPx(9), dpToPx(14), dpToPx(9));
            searchEt.setVisibility(View.GONE);

            FrameLayout moreBtn = makeIconBox("dots_v", ink1, Color.TRANSPARENT, 38, 19, 99);
            moreBtn.setOnClickListener(v -> {
                android.widget.PopupMenu pm = new android.widget.PopupMenu(MainActivity.this, moreBtn);
                pm.getMenu().add(0, 1, 0, "Clear Completed");
                pm.getMenu().add(0, 2, 1, "Clear All Downloads");
                pm.setOnMenuItemClickListener(mi -> {
                    if (mi.getItemId() == 1) SmartDownloadManager.getInstance(MainActivity.this).clearCompleted();
                    else if (mi.getItemId() == 2) SmartDownloadManager.getInstance(MainActivity.this).clearAll();
                    return true;
                });
                pm.show();
            });
            hdr.addView(moreBtn);

            FrameLayout searchBtn = makeIconBox("search", ink1, Color.TRANSPARENT, 38, 19, 99);
            searchBtn.setOnClickListener(v -> {
                boolean show = searchEt.getVisibility() != View.VISIBLE;
                searchEt.setVisibility(show ? View.VISIBLE : View.GONE);
                if (!show) searchEt.setText("");
                else searchEt.requestFocus();
            });
            hdr.addView(searchBtn);
            root.addView(hdr);

            android.widget.LinearLayout.LayoutParams sLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sLp.setMargins(dpToPx(16), 0, dpToPx(16), dpToPx(8));
            root.addView(searchEt, sLp);

            // Scrollable Body
            android.widget.ScrollView sv = new android.widget.ScrollView(this);
            sv.setVerticalScrollBarEnabled(false);
            android.widget.LinearLayout body = new android.widget.LinearLayout(this);
            body.setOrientation(android.widget.LinearLayout.VERTICAL);
            body.setPadding(dpToPx(16), dpToPx(6), dpToPx(16), dpToPx(24));

            // 2. Speedometer Hero Row: [Speed]  [SpeedGaugeView]  [Time left]
            android.widget.LinearLayout gaugeRow = new android.widget.LinearLayout(this);
            gaugeRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            gaugeRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            gaugeRow.setBackground(makeLiquidGlassCard(isDark, 24));
            gaugeRow.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
            applyLiquidElevation(gaugeRow, 6, isDark ? Color.argb(105, 0, 0, 0) : Color.argb(36, 15, 23, 42));

            android.widget.LinearLayout speedCol = new android.widget.LinearLayout(this);
            speedCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView spLbl = new TextView(this); spLbl.setText("Speed"); spLbl.setTextColor(ink2); spLbl.setTextSize(12f);
            final TextView spVal = new TextView(this); spVal.setText("0 KB/s"); spVal.setTextColor(ink1); spVal.setTextSize(15.5f); spVal.setTypeface(null, android.graphics.Typeface.BOLD);
            speedCol.addView(spLbl); speedCol.addView(spVal);
            gaugeRow.addView(speedCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final SpeedGaugeView gaugeView = new SpeedGaugeView(this, isDark);
            gaugeRow.addView(gaugeView, new android.widget.LinearLayout.LayoutParams(dpToPx(132), dpToPx(74)));

            android.widget.LinearLayout etaCol = new android.widget.LinearLayout(this);
            etaCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            etaCol.setGravity(android.view.Gravity.END);
            TextView etaLbl = new TextView(this); etaLbl.setText("Time left"); etaLbl.setTextColor(ink2); etaLbl.setTextSize(12f); etaLbl.setGravity(android.view.Gravity.END);
            final TextView etaVal = new TextView(this); etaVal.setText("--"); etaVal.setTextColor(ink1); etaVal.setTextSize(15.5f); etaVal.setTypeface(null, android.graphics.Typeface.BOLD); etaVal.setGravity(android.view.Gravity.END);
            etaCol.addView(etaLbl); etaCol.addView(etaVal);
            gaugeRow.addView(etaCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            android.widget.LinearLayout.LayoutParams gRowLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            gRowLp.bottomMargin = dpToPx(16);
            body.addView(gaugeRow, gRowLp);

            // 3. Recent downloads section (Horizontal Cards like 15312.png)
            final TextView recentHdr = new TextView(this);
            recentHdr.setText("Recent downloads");
            recentHdr.setTextColor(ink2);
            recentHdr.setTextSize(13f);
            recentHdr.setTypeface(null, android.graphics.Typeface.BOLD);
            recentHdr.setPadding(0, dpToPx(2), 0, dpToPx(10));
            body.addView(recentHdr);

            final android.widget.HorizontalScrollView recentHsv = new android.widget.HorizontalScrollView(this);
            recentHsv.setHorizontalScrollBarEnabled(false);
            final android.widget.LinearLayout recentRow = new android.widget.LinearLayout(this);
            recentRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            recentHsv.addView(recentRow);
            android.widget.LinearLayout.LayoutParams rhLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rhLp.bottomMargin = dpToPx(18);
            body.addView(recentHsv, rhLp);

            // 4. All downloads summary row
            android.widget.LinearLayout allRow = new android.widget.LinearLayout(this);
            allRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            allRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            allRow.setPadding(dpToPx(2), dpToPx(8), dpToPx(2), dpToPx(12));

            FrameLayout allIc = makeIconBox("download", accent, isDark ? Color.argb(46, 37, 99, 235) : Color.parseColor("#DBEAFE"), 42, 20, 12);
            android.widget.LinearLayout.LayoutParams aicLp = new android.widget.LinearLayout.LayoutParams(dpToPx(42), dpToPx(42));
            aicLp.rightMargin = dpToPx(14);
            allRow.addView(allIc, aicLp);

            android.widget.LinearLayout allCol = new android.widget.LinearLayout(this);
            allCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView allT1 = new TextView(this); allT1.setText("All downloads"); allT1.setTextColor(ink1); allT1.setTextSize(15f); allT1.setTypeface(null, android.graphics.Typeface.BOLD);
            final TextView allT2 = new TextView(this); allT2.setText("0 files · 0 B"); allT2.setTextColor(ink2); allT2.setTextSize(12.2f);
            allCol.addView(allT1); allCol.addView(allT2);
            allRow.addView(allCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            body.addView(allRow);

            // 5. Categories Filter Chips
            TextView catHdr = new TextView(this);
            catHdr.setText("Categories");
            catHdr.setTextColor(ink2);
            catHdr.setTextSize(13f);
            catHdr.setTypeface(null, android.graphics.Typeface.BOLD);
            catHdr.setPadding(0, dpToPx(4), 0, dpToPx(8));
            body.addView(catHdr);

            final String[] selectedCat = new String[]{"all"};
            final String[][] catDefs = new String[][]{
                {"all", "All"}, {"video", "Videos"}, {"audio", "Audio"},
                {"image", "Images"}, {"doc", "Docs"}, {"apk", "Apps"}, {"other", "Other"}
            };
            android.widget.HorizontalScrollView catHsv = new android.widget.HorizontalScrollView(this);
            catHsv.setHorizontalScrollBarEnabled(false);
            final android.widget.LinearLayout catRow = new android.widget.LinearLayout(this);
            catRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            catHsv.addView(catRow);
            android.widget.LinearLayout.LayoutParams chLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chLp.bottomMargin = dpToPx(14);
            body.addView(catHsv, chLp);

            // 6. Full Downloads List Container
            final android.widget.LinearLayout listContainer = new android.widget.LinearLayout(this);
            listContainer.setOrientation(android.widget.LinearLayout.VERTICAL);
            body.addView(listContainer);

            sv.addView(body);
            root.addView(sv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            dlg.setContentView(root);

            final Runnable[] refreshRef = new Runnable[1];

            final Runnable renderCats = () -> {
                catRow.removeAllViews();
                for (String[] cd : catDefs) {
                    final String key = cd[0];
                    boolean sel = key.equals(selectedCat[0]);
                    TextView chip = new TextView(MainActivity.this);
                    chip.setText(cd[1]);
                    chip.setTextSize(12.5f);
                    chip.setTypeface(null, android.graphics.Typeface.BOLD);
                    chip.setTextColor(sel ? Color.WHITE : ink2);
                    chip.setBackground(sel ? makeLiquidAccentPill(Color.parseColor("#3B82F6"), Color.parseColor("#2563EB"), 99) : makeLiquidGlassCard(isDark, 99));
                    applyLiquidElevation(chip, sel ? 4 : 2, sel ? Color.argb(80, 37, 99, 235) : (isDark ? Color.argb(70, 0, 0, 0) : Color.argb(24, 15, 23, 42)));
                    chip.setPadding(dpToPx(14), dpToPx(7), dpToPx(14), dpToPx(7));
                    android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.rightMargin = dpToPx(8);
                    chip.setOnClickListener(v -> {
                        selectedCat[0] = key;
                        if (refreshRef[0] != null) refreshRef[0].run();
                    });
                    catRow.addView(chip, lp);
                }
            };

            final java.util.function.BiConsumer<View, SmartDownloadManager.DownloadItem> showItemMenu = (anchor, item) -> {
                android.widget.PopupMenu pm = new android.widget.PopupMenu(MainActivity.this, anchor);
                if (item.status == SmartDownloadManager.STATUS_RUNNING) {
                    pm.getMenu().add(0, 1, 0, "Pause");
                    pm.getMenu().add(0, 2, 1, "Cancel");
                } else if (item.status == SmartDownloadManager.STATUS_PAUSED) {
                    pm.getMenu().add(0, 3, 0, "Resume");
                    pm.getMenu().add(0, 2, 1, "Cancel");
                } else if (item.status == SmartDownloadManager.STATUS_COMPLETED) {
                    pm.getMenu().add(0, 4, 0, "Open");
                    pm.getMenu().add(0, 5, 1, "Share");
                } else {
                    pm.getMenu().add(0, 3, 0, "Retry");
                }
                pm.getMenu().add(0, 6, 9, "Delete");
                pm.setOnMenuItemClickListener(mi -> {
                    SmartDownloadManager mgr = SmartDownloadManager.getInstance(MainActivity.this);
                    int id = mi.getItemId();
                    if (id == 1) mgr.pause(item.id);
                    else if (id == 2) mgr.cancel(item.id);
                    else if (id == 3) mgr.resume(item.id);
                    else if (id == 4) openDownloadedItemSmart(item);
                    else if (id == 5) mgr.shareFile(MainActivity.this, item);
                    else if (id == 6) mgr.delete(item.id);
                    return true;
                });
                pm.show();
            };

            refreshRef[0] = () -> {
                try {
                    renderCats.run();
                    SmartDownloadManager mgr = SmartDownloadManager.getInstance(MainActivity.this);
                    java.util.List<SmartDownloadManager.DownloadItem> all = mgr.getAllItems();
                    long activeSpeed = mgr.getTotalActiveSpeedBytesPerSec();
                    long activeEta = mgr.getTotalEtaSeconds();
                    spVal.setText(SmartDownloadManager.formatSpeed(activeSpeed));
                    etaVal.setText(activeEta > 0 ? SmartDownloadManager.formatEta(activeEta) : "--");
                    gaugeView.setSpeedBytesPerSec(activeSpeed);

                    long totalAllBytes = 0;
                    for (SmartDownloadManager.DownloadItem it : all) {
                        totalAllBytes += Math.max(it.totalBytes, it.downloadedBytes);
                    }
                    allT2.setText(all.size() + " files · " + SmartDownloadManager.formatSize(totalAllBytes));

                    // Recent horizontal cards (top 6)
                    recentRow.removeAllViews();
                    if (all.isEmpty()) {
                        recentHdr.setVisibility(View.GONE);
                        recentHsv.setVisibility(View.GONE);
                    } else {
                        recentHdr.setVisibility(View.VISIBLE);
                        recentHsv.setVisibility(View.VISIBLE);
                        int rLim = Math.min(all.size(), 6);
                        for (int i = 0; i < rLim; i++) {
                            final SmartDownloadManager.DownloadItem it = all.get(i);
                            android.widget.LinearLayout card = new android.widget.LinearLayout(MainActivity.this);
                            card.setOrientation(android.widget.LinearLayout.VERTICAL);
                            card.setBackground(makeLiquidGlassCard(isDark, 20));
                            card.setPadding(dpToPx(13), dpToPx(12), dpToPx(11), dpToPx(12));
                            applyLiquidElevation(card, 5, isDark ? Color.argb(90, 0, 0, 0) : Color.argb(30, 15, 23, 42));

                            android.widget.LinearLayout top = new android.widget.LinearLayout(MainActivity.this);
                            top.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                            top.setGravity(android.view.Gravity.CENTER_VERTICAL);

                            boolean activeOrPaused = (it.status == SmartDownloadManager.STATUS_RUNNING || it.status == SmartDownloadManager.STATUS_PAUSED);
                            if (activeOrPaused) {
                                FrameLayout ringWrap = new FrameLayout(MainActivity.this);
                                CircularRingView ring = new CircularRingView(MainActivity.this, isDark,
                                    it.status == SmartDownloadManager.STATUS_RUNNING ? Color.parseColor("#22C55E") : Color.parseColor("#F59E0B"));
                                ring.setProgress(it.getProgressPercent());
                                ringWrap.addView(ring, new FrameLayout.LayoutParams(dpToPx(36), dpToPx(36)));
                                NativeLineIconView stIc = new NativeLineIconView(MainActivity.this,
                                    it.status == SmartDownloadManager.STATUS_RUNNING ? "pause" : "play_filled", ink1, 1.8f);
                                FrameLayout.LayoutParams icLp = new FrameLayout.LayoutParams(dpToPx(16), dpToPx(16));
                                icLp.gravity = android.view.Gravity.CENTER;
                                ringWrap.addView(stIc, icLp);
                                ringWrap.setOnClickListener(v -> {
                                    if (it.status == SmartDownloadManager.STATUS_RUNNING) mgr.pause(it.id);
                                    else mgr.resume(it.id);
                                });
                                top.addView(ringWrap, new android.widget.LinearLayout.LayoutParams(dpToPx(36), dpToPx(36)));

                                TextView pctTv = new TextView(MainActivity.this);
                                pctTv.setText(it.totalBytes > 0 ? (it.getProgressPercent() + "%") : (it.status == SmartDownloadManager.STATUS_PAUSED ? "Paused" : "…"));
                                pctTv.setTextColor(ink1); pctTv.setTextSize(13f); pctTv.setTypeface(null, android.graphics.Typeface.BOLD);
                                pctTv.setPadding(dpToPx(8), 0, 0, 0);
                                top.addView(pctTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                            } else {
                                String cat = SmartDownloadManager.getCategory(it);
                                String icName = "video".equals(cat) ? "play_filled" : ("audio".equals(cat) ? "music" : ("image".equals(cat) ? "image" : ("doc".equals(cat) ? "file_doc" : ("apk".equals(cat) ? "file_apk" : "download"))));
                                int icCol = "video".equals(cat) ? Color.parseColor("#2563EB") : ("audio".equals(cat) ? Color.parseColor("#F59E0B") : ("image".equals(cat) ? Color.parseColor("#14B8A6") : ("doc".equals(cat) ? Color.parseColor("#EF4444") : ("apk".equals(cat) ? Color.parseColor("#10B981") : Color.parseColor("#2563EB")))));
                                FrameLayout fic = makeIconBox(icName, icCol, Color.argb(30, Color.red(icCol), Color.green(icCol), Color.blue(icCol)), 34, 17, 10);
                                top.addView(fic);
                                View sp = new View(MainActivity.this);
                                top.addView(sp, new android.widget.LinearLayout.LayoutParams(0, 1, 1f));
                            }

                            FrameLayout cMore = makeIconBox("dots_v", ink2, Color.TRANSPARENT, 26, 15, 99);
                            cMore.setOnClickListener(v -> showItemMenu.accept(cMore, it));
                            top.addView(cMore);
                            card.addView(top);

                            TextView fnTv = new TextView(MainActivity.this);
                            fnTv.setText(it.fileName);
                            fnTv.setTextColor(ink1);
                            fnTv.setTextSize(13f);
                            fnTv.setTypeface(null, android.graphics.Typeface.BOLD);
                            fnTv.setSingleLine(true);
                            fnTv.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
                            fnTv.setPadding(0, dpToPx(10), 0, dpToPx(2));
                            card.addView(fnTv);

                            TextView subTv = new TextView(MainActivity.this);
                            if (activeOrPaused) {
                                String s = SmartDownloadManager.formatSize(it.downloadedBytes)
                                    + (it.totalBytes > 0 ? ("/" + SmartDownloadManager.formatSize(it.totalBytes)) : "");
                                subTv.setText(s);
                            } else if (it.status == SmartDownloadManager.STATUS_COMPLETED) {
                                subTv.setText(SmartDownloadManager.formatSize(Math.max(it.totalBytes, it.downloadedBytes))
                                    + " · " + SmartDownloadManager.formatRelativeTime(it.completedAt > 0 ? it.completedAt : it.createdAt));
                            } else {
                                subTv.setText(it.status == SmartDownloadManager.STATUS_FAILED ? "Failed · Tap to retry" : "Cancelled");
                            }
                            subTv.setTextColor(ink2);
                            subTv.setTextSize(11.3f);
                            subTv.setSingleLine(true);
                            card.addView(subTv);

                            card.setOnClickListener(v -> {
                                if (it.status == SmartDownloadManager.STATUS_COMPLETED) { dlg.dismiss(); openDownloadedItemSmart(it); }
                                else if (it.status == SmartDownloadManager.STATUS_RUNNING) mgr.pause(it.id);
                                else mgr.resume(it.id);
                            });

                            android.widget.LinearLayout.LayoutParams cLp = new android.widget.LinearLayout.LayoutParams(dpToPx(164), ViewGroup.LayoutParams.WRAP_CONTENT);
                            cLp.rightMargin = dpToPx(10);
                            recentRow.addView(card, cLp);
                        }
                    }

                    // Filtered vertical list (15318.png style: File-Type Icon + Progress Bar + Pause/Play + Direct Delete + Menu)
                    listContainer.removeAllViews();
                    String q = searchEt.getText().toString().trim().toLowerCase(java.util.Locale.US);
                    int shown = 0;
                    for (final SmartDownloadManager.DownloadItem it : all) {
                        if (!"all".equals(selectedCat[0]) && !selectedCat[0].equals(SmartDownloadManager.getCategory(it))) continue;
                        if (!q.isEmpty() && !it.fileName.toLowerCase(java.util.Locale.US).contains(q)) continue;
                        shown++;

                        android.widget.LinearLayout row = new android.widget.LinearLayout(MainActivity.this);
                        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                        row.setBackground(makeLiquidGlassCard(isDark, 20));
                        row.setPadding(dpToPx(13), dpToPx(12), dpToPx(10), dpToPx(12));
                        applyLiquidElevation(row, 4, isDark ? Color.argb(90, 0, 0, 0) : Color.argb(30, 15, 23, 42));

                        boolean isRun = it.status == SmartDownloadManager.STATUS_RUNNING;
                        boolean isPause = it.status == SmartDownloadManager.STATUS_PAUSED;

                        // File-type icon on the left (15318.png: Audio=Yellow, Video=Blue, Image=Teal, Doc=Red, APK=Green)
                        String cat = SmartDownloadManager.getCategory(it);
                        String icKind = "download";
                        int icCol = Color.parseColor("#2563EB");
                        if ("video".equals(cat))      { icKind = "play_filled"; icCol = Color.parseColor("#2563EB"); }
                        else if ("audio".equals(cat)) { icKind = "music";       icCol = Color.parseColor("#F59E0B"); }
                        else if ("image".equals(cat)) { icKind = "image";       icCol = Color.parseColor("#14B8A6"); }
                        else if ("doc".equals(cat))   { icKind = "file_doc";    icCol = Color.parseColor("#EF4444"); }
                        else if ("apk".equals(cat))   { icKind = "file_apk";    icCol = Color.parseColor("#10B981"); }
                        FrameLayout ic = makeIconBox(icKind, icCol, Color.argb(34, Color.red(icCol), Color.green(icCol), Color.blue(icCol)), 40, 19, 99);
                        android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(40), dpToPx(40));
                        ilp.rightMargin = dpToPx(11);
                        row.addView(ic, ilp);

                        android.widget.LinearLayout col = new android.widget.LinearLayout(MainActivity.this);
                        col.setOrientation(android.widget.LinearLayout.VERTICAL);
                        TextView t1 = new TextView(MainActivity.this);
                        t1.setText(it.fileName);
                        t1.setTextColor(ink1); t1.setTextSize(13.5f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
                        t1.setSingleLine(true); t1.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);

                        String meta;
                        if (isRun) {
                            meta = (it.totalBytes > 0 ? (it.getProgressPercent() + "% · ") : "")
                                + SmartDownloadManager.formatSpeed(it.speedBytesPerSec) + " · "
                                + SmartDownloadManager.formatSize(it.downloadedBytes)
                                + (it.totalBytes > 0 ? (" / " + SmartDownloadManager.formatSize(it.totalBytes)) : "");
                        } else if (isPause) {
                            meta = "Paused · " + SmartDownloadManager.formatSize(it.downloadedBytes)
                                + (it.totalBytes > 0 ? (" / " + SmartDownloadManager.formatSize(it.totalBytes)) : "");
                        } else if (it.status == SmartDownloadManager.STATUS_COMPLETED) {
                            meta = SmartDownloadManager.formatSize(Math.max(it.totalBytes, it.downloadedBytes))
                                + " · " + SmartDownloadManager.formatRelativeTime(it.completedAt > 0 ? it.completedAt : it.createdAt);
                        } else if (it.status == SmartDownloadManager.STATUS_FAILED) {
                            meta = "Failed (" + (it.errorMsg != null && !it.errorMsg.isEmpty() ? it.errorMsg : "Network error") + ")";
                        } else {
                            meta = "Cancelled";
                        }
                        TextView t2 = new TextView(MainActivity.this);
                        t2.setText(meta); t2.setTextColor(ink2); t2.setTextSize(11.3f); t2.setSingleLine(true);
                        col.addView(t1); col.addView(t2);

                        // Thin horizontal progress bar under active/paused downloads (exact 15318.png look!)
                        if (isRun || isPause) {
                            android.widget.ProgressBar pb = new android.widget.ProgressBar(MainActivity.this, null, android.R.attr.progressBarStyleHorizontal);
                            pb.setMax(100);
                            pb.setIndeterminate(it.totalBytes <= 0 && isRun);
                            pb.setProgress(it.getProgressPercent());
                            if (Build.VERSION.SDK_INT >= 21) {
                                pb.setProgressTintList(android.content.res.ColorStateList.valueOf(isRun ? Color.parseColor("#22C55E") : Color.parseColor("#F59E0B")));
                                pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(isDark ? Color.parseColor("#2A354D") : Color.parseColor("#E2E8F0")));
                            }
                            android.widget.LinearLayout.LayoutParams pbLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(5));
                            pbLp.topMargin = dpToPx(5);
                            col.addView(pb, pbLp);
                        }
                        row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                        // Crisp Pause/Resume button on active/paused/failed rows
                        if (isRun || isPause || it.status == SmartDownloadManager.STATUS_FAILED) {
                            int prCol = isRun ? ink1 : Color.parseColor("#22C55E");
                            FrameLayout prBtn = makeIconBox(isRun ? "pause" : "play_filled", prCol,
                                isDark ? Color.argb(30, 255, 255, 255) : Color.argb(14, 15, 23, 42), 34, 16, 99);
                            prBtn.setOnClickListener(v -> {
                                if (isRun) mgr.pause(it.id);
                                else mgr.resume(it.id);
                            });
                            android.widget.LinearLayout.LayoutParams prLp = new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(34));
                            prLp.leftMargin = dpToPx(6);
                            row.addView(prBtn, prLp);
                        }

                        // Direct Delete (trash) button right on every download row!
                        FrameLayout delBtn = makeIconBox("trash", Color.parseColor("#EF4444"),
                            Color.argb(24, 239, 68, 68), 34, 16, 99);
                        delBtn.setOnClickListener(v -> mgr.delete(it.id));
                        android.widget.LinearLayout.LayoutParams dlLp = new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(34));
                        dlLp.leftMargin = dpToPx(6);
                        row.addView(delBtn, dlLp);

                        FrameLayout rMore = makeIconBox("dots_v", ink2, Color.TRANSPARENT, 30, 16, 99);
                        rMore.setOnClickListener(v -> showItemMenu.accept(rMore, it));
                        row.addView(rMore);

                        row.setOnClickListener(v -> {
                            if (it.status == SmartDownloadManager.STATUS_COMPLETED) { dlg.dismiss(); openDownloadedItemSmart(it); }
                            else if (isRun) mgr.pause(it.id);
                            else mgr.resume(it.id);
                        });

                        android.widget.LinearLayout.LayoutParams rowLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        rowLp.bottomMargin = dpToPx(8);
                        listContainer.addView(row, rowLp);
                    }

                    if (shown == 0) {
                        TextView emp = new TextView(MainActivity.this);
                        emp.setText(all.isEmpty() ? "No downloads yet.\nFiles you download will appear here with live speed & pause/resume." : "No matching downloads.");
                        emp.setTextColor(ink2); emp.setTextSize(13.2f); emp.setGravity(android.view.Gravity.CENTER);
                        emp.setPadding(dpToPx(20), dpToPx(42), dpToPx(20), dpToPx(42));
                        listContainer.addView(emp);
                    }
                } catch (Throwable ignored) {}
            };

            searchEt.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) { if (refreshRef[0] != null) refreshRef[0].run(); }
                @Override public void afterTextChanged(android.text.Editable s) {}
            });

            final SmartDownloadManager.Listener uiListener = new SmartDownloadManager.Listener() {
                @Override public void onDownloadsUpdated() { if (dlg.isShowing() && refreshRef[0] != null) refreshRef[0].run(); }
                @Override public void onDownloadStarted(SmartDownloadManager.DownloadItem item) { onDownloadsUpdated(); }
                @Override public void onDownloadCompleted(SmartDownloadManager.DownloadItem item) { onDownloadsUpdated(); }
                @Override public void onDownloadFailed(SmartDownloadManager.DownloadItem item, String reason) { onDownloadsUpdated(); }
            };
            SmartDownloadManager.getInstance(this).addListener(uiListener);
            dlg.setOnDismissListener(d -> SmartDownloadManager.getInstance(MainActivity.this).removeListener(uiListener));

            refreshRef[0].run();
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 4. Native Wallpaper Studio (Exact Screenshot Match: Next ↻, Blue Done, 3-Col Portrait Cards, 1080p + ↓, Rose Reset New 6) */
    private void openNativeWallpaperDialog(String json) {
        try {
            org.json.JSONObject obj = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            final boolean isDark  = obj.optBoolean("dark", nativeToolbarDark);
            final String themeM   = obj.optString("theme", "auto");
            final int cardStroke  = isDark ? Color.argb(30, 255, 255, 255) : Color.argb(28, 15, 23, 42);
            final int accentCol   = Color.parseColor("#0A84FF");

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog[] dlgRef = new android.app.Dialog[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Wallpaper", "Next ↻",
                isDark ? Color.parseColor("#93C5FD") : accentCol,
                v -> {
                    String nxt = getNextNativeWallpaperId(nativeActiveWpId);
                    applyNativeWallpaper(nxt, true);
                    emitSheetAction("selectWallpaper", nxt);
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                    openNativeWallpaperDialog(json);
                }, "Done", true, 0.78f, bodyRef);
            dlgRef[0] = dlg;
            android.widget.LinearLayout body = bodyRef[0];

            body.addView(makeSectionHdr(isDark, "APPEARANCE (DAY / NIGHT / SYSTEM)"));
            body.addView(makeNativeSegPicker(isDark,
                new String[]{"Day", "Night", "Auto (System)"},
                new String[]{"light", "dark", "auto"}, themeM,
                m -> emitSheetAction("setThemeMode", m)));

            body.addView(makeSectionHdr(isDark, "AUTO CHANGE WALLPAPER"));
            body.addView(makeNativeSegPicker(isDark,
                new String[]{"Auto Off", "Every Hour", "Every Open"},
                new String[]{"off", "hourly", "every_open"}, nativeWpAutoMode,
                m -> {
                    nativeWpAutoMode = m;
                    try { getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit().putString("wp_auto", m).apply(); } catch (Throwable ignored) {}
                    emitSheetAction("setWpAuto", m);
                }));

            body.addView(makeSectionHdr(isDark, "HOMEPAGE WALLPAPER BLUR"));
            body.addView(makeNativeSegPicker(isDark,
                new String[]{"Off", "Medium", "Max"},
                new String[]{"off", "medium", "max"}, nativeWpBlurMode,
                b -> {
                    nativeWpBlurMode = b;
                    try { getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit().putString("wp_blur", b).apply(); } catch (Throwable ignored) {}
                    applyNativeWallpaperBlur();
                }));

            // 6 WALLPAPERS (OFFLINE) — 3-Column Tall Portrait Cards
            body.addView(makeSectionHdr(isDark, "6 WALLPAPERS (OFFLINE)"));
            addNativeWpGrid3(body, NATIVE_ART_WPS, false, cardStroke, accentCol, dlg);

            // 6 COLOUR GRADIENTS — 3-Column Tall Portrait Cards
            body.addView(makeSectionHdr(isDark, "6 COLOUR GRADIENTS"));
            addNativeWpGrid3(body, NATIVE_GRAD_WPS, false, cardStroke, accentCol, dlg);

            // 6 INTERNET WALLPAPERS (1080P) + Rose-bordered Reset New 6 pill
            android.widget.LinearLayout netHdr = new android.widget.LinearLayout(this);
            netHdr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            netHdr.setGravity(android.view.Gravity.CENTER_VERTICAL);
            netHdr.setPadding(dpToPx(6), dpToPx(14), dpToPx(2), dpToPx(8));
            TextView netLbl = new TextView(this);
            netLbl.setText("6 INTERNET WALLPAPERS (1080P)");
            netLbl.setTextColor(isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569"));
            netLbl.setTextSize(11f);
            netLbl.setTypeface(null, android.graphics.Typeface.BOLD);
            if (Build.VERSION.SDK_INT >= 21) netLbl.setLetterSpacing(0.05f);
            netHdr.addView(netLbl, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView resetBtn = new TextView(this);
            resetBtn.setText("↻ Reset New 6");
            resetBtn.setTextColor(Color.parseColor("#E11D48"));
            resetBtn.setTextSize(12f);
            resetBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            resetBtn.setBackground(makeRoundBg(
                isDark ? Color.argb(42, 225, 29, 72) : Color.parseColor("#FFF1F2"),
                99,
                isDark ? Color.argb(72, 225, 29, 72) : Color.parseColor("#FECDD3"), 1));
            resetBtn.setPadding(dpToPx(12), dpToPx(6), dpToPx(12), dpToPx(6));
            netHdr.addView(resetBtn);
            body.addView(netHdr);

            final android.widget.LinearLayout netGridHolder = new android.widget.LinearLayout(this);
            netGridHolder.setOrientation(android.widget.LinearLayout.VERTICAL);
            body.addView(netGridHolder);

            Runnable renderNetBatch = () -> {
                netGridHolder.removeAllViews();
                int start = (nativeNetWpBatch % 3) * 6;
                String[][] slice = new String[6][];
                for (int k = 0; k < 6; k++) slice[k] = NATIVE_NET_WPS[(start + k) % NATIVE_NET_WPS.length];
                addNativeWpGrid3(netGridHolder, slice, true, cardStroke, accentCol, dlg);
            };
            renderNetBatch.run();
            resetBtn.setOnClickListener(v -> {
                nativeNetWpBatch = (nativeNetWpBatch + 1) % 3;
                try { getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit().putInt("wp_batch", nativeNetWpBatch).apply(); } catch (Throwable ignored) {}
                renderNetBatch.run();
            });

            dlg.show();
        } catch (Throwable ignored) {}
    }

    private void addNativeWpGrid3(android.widget.LinearLayout parent, String[][] items, boolean isNet, int cardStroke, int accentCol, final android.app.Dialog dlg) {
        for (int i = 0; i < items.length; i += 3) {
            android.widget.LinearLayout row = new android.widget.LinearLayout(this);
            row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            android.widget.LinearLayout.LayoutParams rlp = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dpToPx(10);

            for (int c = 0; c < 3; c++) {
                int idx = i + c;
                if (idx >= items.length) {
                    row.addView(new View(this), new android.widget.LinearLayout.LayoutParams(0, 1, 1f));
                    continue;
                }
                final String[] w = items[idx];
                final String wid = w[0];
                final String wname = w[1];
                boolean isAct = wid.equals(nativeActiveWpId);

                FrameLayout tile = new FrameLayout(this);
                android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                    isNet ? new int[]{ Color.parseColor(w[2]), Color.parseColor(w[3]) }
                          : new int[]{ Color.parseColor(w[2]), Color.parseColor(w[3]), Color.parseColor(w[4]) });
                gd.setCornerRadius(dpToPx(18));
                gd.setStroke(dpToPx(isAct ? 2 : 1), isAct ? accentCol : cardStroke);
                tile.setBackground(gd);
                if (Build.VERSION.SDK_INT >= 21) {
                    tile.setOutlineProvider(new ViewOutlineProvider() {
                        @Override public void getOutline(View view, Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(18));
                        }
                    });
                    tile.setClipToOutline(true);
                }

                if (isNet) {
                    android.widget.ImageView iv = new android.widget.ImageView(this);
                    iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                    iv.setVisibility(View.GONE);
                    tile.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    String thumbUrl = w[4].replace("w=1080&h=2400", "w=360&h=640");
                    loadImageAsync(thumbUrl, iv);

                    // Top-left 1080p pill badge
                    TextView hdTag = new TextView(this);
                    hdTag.setText("1080p"); hdTag.setTextColor(Color.WHITE); hdTag.setTextSize(9.5f);
                    hdTag.setTypeface(null, android.graphics.Typeface.BOLD);
                    hdTag.setBackground(makeRoundBg(Color.argb(150, 15, 23, 42), 99, 0, 0));
                    hdTag.setPadding(dpToPx(7), dpToPx(2), dpToPx(7), dpToPx(2));
                    FrameLayout.LayoutParams hdLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    hdLp.gravity = android.view.Gravity.TOP | android.view.Gravity.START;
                    hdLp.topMargin = dpToPx(7); hdLp.leftMargin = dpToPx(7);
                    tile.addView(hdTag, hdLp);

                    // Top-right dark frosted download circle badge
                    TextView dlBadge = new TextView(this);
                    dlBadge.setText("↓"); dlBadge.setTextColor(Color.WHITE); dlBadge.setTextSize(11f);
                    dlBadge.setTypeface(null, android.graphics.Typeface.BOLD);
                    dlBadge.setGravity(android.view.Gravity.CENTER);
                    dlBadge.setBackground(makeRoundBg(Color.argb(150, 15, 23, 42), 99, 0, 0));
                    FrameLayout.LayoutParams dlLp = new FrameLayout.LayoutParams(dpToPx(22), dpToPx(22));
                    dlLp.gravity = android.view.Gravity.TOP | android.view.Gravity.END;
                    dlLp.topMargin = dpToPx(6); dlLp.rightMargin = dpToPx(6);
                    tile.addView(dlBadge, dlLp);
                }

                // Bottom gradient scrim + centered white caption
                android.graphics.drawable.GradientDrawable scrim = new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{ Color.TRANSPARENT, Color.argb(190, 10, 14, 24) });
                TextView cap = new TextView(this);
                cap.setText(wname);
                cap.setTextColor(Color.WHITE);
                cap.setTextSize(10.8f);
                cap.setTypeface(null, android.graphics.Typeface.BOLD);
                cap.setGravity(android.view.Gravity.CENTER);
                cap.setSingleLine(true);
                cap.setEllipsize(android.text.TextUtils.TruncateAt.END);
                cap.setBackground(scrim);
                cap.setPadding(dpToPx(6), dpToPx(14), dpToPx(6), dpToPx(7));
                FrameLayout.LayoutParams capLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                capLp.gravity = android.view.Gravity.BOTTOM;
                tile.addView(cap, capLp);

                tile.setOnClickListener(v -> {
                    applyNativeWallpaper(wid, true);
                    emitSheetAction("selectWallpaper", wid);
                    dlg.dismiss();
                });

                android.widget.LinearLayout.LayoutParams clp = new android.widget.LinearLayout.LayoutParams(0, dpToPx(124), 1f);
                if (c > 0) clp.leftMargin = dpToPx(9);
                row.addView(tile, clp);
            }
            parent.addView(row, rlp);
        }
    }

    /** 5. Native Settings Sheet (Exact iOS Liquid Glass Grouped Cards Match!) */
    private void openNativeSettingsDialog(String json) {
        try {
            org.json.JSONObject st = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            final boolean isDark    = st.optBoolean("dark", nativeToolbarDark);
            final String themeM     = st.optString("theme", "auto");
            final String engine     = st.optString("engine", "google");
            final boolean topBar    = st.optBoolean("topBar", false);
            final boolean fltOn     = st.optBoolean("flt", false);
            final boolean bgMedia   = st.optBoolean("bgMedia", true);
            final boolean desk      = st.optBoolean("desk", false);
            final boolean adOn      = st.optBoolean("ad", true);
            final boolean dontSave  = st.optBoolean("dontSave", true);
            final boolean fDark     = st.optBoolean("fdark", forceDarkEnabled);
            final boolean fZoom     = st.optBoolean("fzoom", forceZoomEnabled);
            final boolean showMenuZ = st.optBoolean("showMenuZoom", true);
            final int curZoom       = Math.max(50, Math.min(200, st.optInt("zoom", pageZoomPercent)));
            final String curDns     = st.optString("dns", "off");

            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Settings", null, 0, null, "Done", false, 0.78f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            // Grouped Card 1: Appearance Mode (inline Light | Dark | Auto) + Wallpaper
            android.widget.LinearLayout grp1 = makeGroupedCardContainer(isDark);
            android.widget.LinearLayout appRow = new android.widget.LinearLayout(this);
            appRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            appRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            appRow.setPadding(dpToPx(14), dpToPx(13), dpToPx(12), dpToPx(13));

            android.widget.LinearLayout appCol = new android.widget.LinearLayout(this);
            appCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView appT1 = new TextView(this);
            appT1.setText("Appearance Mode"); appT1.setTextColor(ink1); appT1.setTextSize(13.8f); appT1.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView appT2 = new TextView(this);
            appT2.setText("System Default, Light, or Dark"); appT2.setTextColor(ink2); appT2.setTextSize(11f); appT2.setPadding(0, dpToPx(1), 0, 0);
            appCol.addView(appT1); appCol.addView(appT2);
            appRow.addView(appCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            android.widget.LinearLayout themeSeg = makeNativeSegPicker(isDark,
                new String[]{"System", "Light", "Dark"},
                new String[]{"auto", "light", "dark"}, themeM,
                m -> emitSheetAction("setThemeMode", m));
            appRow.addView(themeSeg, new android.widget.LinearLayout.LayoutParams(dpToPx(176), ViewGroup.LayoutParams.WRAP_CONTENT));
            grp1.addView(appRow);
            grp1.addView(makeGroupedDivider(isDark));

            String wpSub = getNativeWallpaperName(nativeActiveWpId) + " · " + ("off".equals(nativeWpAutoMode) ? "Auto Off" : nativeWpAutoMode) + " · 1080p";
            grp1.addView(makeGroupedIconNavRow(isDark, "image", "#8B5CF6", "#7C3AED", "Wallpaper", wpSub, 0, false,
                v -> { dlg.dismiss(); emitSheetAction("openWallpaper", ""); }));
            grp1.addView(makeGroupedDivider(isDark));
            String custSub = (isAndroidUiStyle() ? "Android Style" : "iOS Glass") + " · " + (isChromeHomeLayout() ? "Chrome Home" : "Smart Home") + " · " + (isHomeCardsSolid() ? "Solid Cards" : "Transparent");
            grp1.addView(makeGroupedIconNavRow(isDark, "sliders", "#6366F1", "#4F46E5", "Customisation", custSub, 0, false,
                v -> { dlg.dismiss(); openNativeCustomisationDialog(isDark, topBar, fltOn, showMenuZ); }));
            addSpacedRow(body, grp1);

            // Section 2: SEARCH & DNS
            body.addView(makeSectionHdr(isDark, "SEARCH & DNS"));
            nativeSearchEngine = engine;
            android.content.SharedPreferences v82Sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            String engLabel = "Google";
            if ("ddg".equals(engine)) engLabel = "DuckDuckGo";
            else if ("bing".equals(engine)) engLabel = "Bing";
            else if ("brave".equals(engine)) engLabel = "Brave";
            else if ("ecosia".equals(engine)) engLabel = "Ecosia";
            else if (engine != null && !"google".equals(engine) && !engine.isEmpty()) {
                String cName = v82Sp.getString("custom_engine_name", "");
                engLabel = !cName.isEmpty() ? cName : engine;
            }
            String dnsLabel = "off".equals(curDns) ? "Off (System Default)" : ("Encrypted DoH · " + curDns);

            android.widget.LinearLayout grp2 = makeGroupedCardContainer(isDark);
            grp2.addView(makeGroupedIconNavRow(isDark, "search", "#0A84FF", "#006EE6", "Search Engine & Custom", engLabel, 0, true,
                v -> { dlg.dismiss(); openNativeSearchEngineDialog(); }));
            grp2.addView(makeGroupedDivider(isDark));
            grp2.addView(makeGroupedIconSwitchRow(isDark, "globe", "#0EA5E9", "#0284C7", "Show Full Link (URL)", "Display complete webpage URL in address bar",
                v82Sp.getBoolean("show_full_url", false),
                on -> {
                    v82Sp.edit().putBoolean("show_full_url", on).apply();
                    refreshAddressBarUrlText();
                }));
            grp2.addView(makeGroupedDivider(isDark));
            grp2.addView(makeGroupedIconNavRow(isDark, "globe", "#0EA5E9", "#0284C7", "Secure DNS", dnsLabel, 0, false,
                v -> { dlg.dismiss(); emitSheetAction("openDns", ""); }));
            addSpacedRow(body, grp2);

            // Section 3: ZOOM & MEDIA
            body.addView(makeSectionHdr(isDark, "ZOOM & MEDIA"));
            android.widget.LinearLayout zoomCard = new android.widget.LinearLayout(this);
            zoomCard.setOrientation(android.widget.LinearLayout.VERTICAL);
            zoomCard.setBackground(makeLiquidGlassCard(isDark, 24));
            zoomCard.setPadding(dpToPx(15), dpToPx(14), dpToPx(15), dpToPx(13));
            applyLiquidElevation(zoomCard, 5, isDark ? Color.argb(95, 0, 0, 0) : Color.argb(34, 15, 23, 42));

            android.widget.LinearLayout zHead = new android.widget.LinearLayout(this);
            zHead.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            zHead.setGravity(android.view.Gravity.CENTER_VERTICAL);
            TextView zTitle = new TextView(this);
            zTitle.setText("Default Page Zoom");
            zTitle.setTextColor(ink1); zTitle.setTextSize(14f); zTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            zHead.addView(zTitle, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final TextView zValTv = new TextView(this);
            zValTv.setText(curZoom + "%");
            zValTv.setTextColor(Color.parseColor("#007AFF"));
            zValTv.setTextSize(12.5f); zValTv.setTypeface(null, android.graphics.Typeface.BOLD);
            zValTv.setBackground(makeRoundBg(isDark ? Color.argb(46, 10, 132, 255) : Color.parseColor("#E0F0FF"), 99, 0, 0));
            zValTv.setPadding(dpToPx(11), dpToPx(4), dpToPx(11), dpToPx(4));
            android.widget.LinearLayout.LayoutParams zvLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            zvLp.rightMargin = dpToPx(8);
            zHead.addView(zValTv, zvLp);

            TextView zReset = new TextView(this);
            zReset.setText("Reset");
            zReset.setTextColor(Color.parseColor("#007AFF"));
            zReset.setTextSize(12.5f); zReset.setTypeface(null, android.graphics.Typeface.BOLD);
            zReset.setBackground(makeRoundBg(isDark ? Color.parseColor("#252E42") : Color.parseColor("#E8ECF2"), 99, 0, 0));
            zReset.setPadding(dpToPx(13), dpToPx(5), dpToPx(13), dpToPx(5));
            zHead.addView(zReset);
            zoomCard.addView(zHead);

            final android.widget.SeekBar zSeek = new android.widget.SeekBar(this);
            zSeek.setMax(30);
            zSeek.setProgress((curZoom - 50) / 5);
            zSeek.setPadding(dpToPx(8), dpToPx(14), dpToPx(8), dpToPx(6));
            if (Build.VERSION.SDK_INT >= 21) zSeek.setSplitTrack(false);
            zSeek.setProgressDrawable(makeMenuZoomSeekBarDrawable(isDark));
            zSeek.setThumb(makeBlueSeekThumb());
            zSeek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(android.widget.SeekBar sb, int p, boolean fromUser) {
                    int pct = 50 + p * 5;
                    zValTv.setText(pct + "%");
                    if (fromUser) {
                        pageZoomPercent = pct;
                        if (activeContentWebView != null) {
                            try { activeContentWebView.getSettings().setTextZoom(pct); } catch (Throwable ignored) {}
                        }
                        emitMenuAction("setZoom", pct);
                    }
                }
                @Override public void onStartTrackingTouch(android.widget.SeekBar sb) {}
                @Override public void onStopTrackingTouch(android.widget.SeekBar sb) {}
            });
            zReset.setOnClickListener(v -> {
                zSeek.setProgress(10);
                zValTv.setText("100%");
                pageZoomPercent = 100;
                if (activeContentWebView != null) {
                    try { activeContentWebView.getSettings().setTextZoom(100); } catch (Throwable ignored) {}
                }
                emitMenuAction("setZoom", 100);
            });
            zoomCard.addView(zSeek);

            android.widget.LinearLayout scaleRow = new android.widget.LinearLayout(this);
            scaleRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            scaleRow.setPadding(dpToPx(4), dpToPx(2), dpToPx(4), 0);
            String[] ticks = new String[]{"50%", "100%", "150%", "200%"};
            for (int i = 0; i < ticks.length; i++) {
                TextView tk = new TextView(this);
                tk.setText(ticks[i]); tk.setTextColor(ink2); tk.setTextSize(10.8f); tk.setTypeface(null, android.graphics.Typeface.BOLD);
                tk.setGravity(i == 0 ? android.view.Gravity.START : (i == ticks.length - 1 ? android.view.Gravity.END : android.view.Gravity.CENTER));
                scaleRow.addView(tk, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            zoomCard.addView(scaleRow);
            addSpacedRow(body, zoomCard);

            android.widget.LinearLayout grp3 = makeGroupedCardContainer(isDark);

            grp3.addView(makeGroupedIconSwitchRow(isDark, "expand", "#8B5CF6", "#7C3AED", "Force Enable Zoom", "Override site zoom restrictions", fZoom,
                on -> { forceZoomEnabled = on; if (on && activeContentWebView != null) injectForceZoom(activeContentWebView); emitSheetAction("setForceZoom", on ? "1" : "0"); }));
            grp3.addView(makeGroupedDivider(isDark));
            grp3.addView(makeGroupedIconSwitchRow(isDark, "music", "#F43F5E", "#DB2777", "Background Video / Audio Play", "Keep playing with Android Notification", bgMedia,
                on -> emitSheetAction("setBgMedia", on ? "1" : "0")));
            addSpacedRow(body, grp3);

            // Section 4: PRIVACY & POWER
            body.addView(makeSectionHdr(isDark, "PRIVACY & POWER"));
            android.widget.LinearLayout grp4 = makeGroupedCardContainer(isDark);
            int pwCnt = smartState != null ? smartState.passwords.size() : 0;
            grp4.addView(makeGroupedIconNavRow(isDark, "lock", "#10B981", "#059669", "Password Manager", pwCnt == 0 ? "Save & autofill website logins" : (pwCnt + " saved logins · Manage & copy"), 0, false,
                v -> { dlg.dismiss(); openNativePasswordManagerDialog(isDark); }));
            grp4.addView(makeGroupedDivider(isDark));
            grp4.addView(makeGroupedIconNavRow(isDark, "lock", "#1DA1FF", "#0A7BFF", "Site Settings & Permissions", "App & Site Permissions · Camera, Mic, JS & Cookies", 0, false,
                v -> { dlg.dismiss(); openNativeSitePermissionsDialog(); }));
            grp4.addView(makeGroupedDivider(isDark));
            grp4.addView(makeGroupedIconSwitchRow(isDark, "shield", "#22C55E", "#10B981", "Ad Shield", "Block intrusive ads & trackers", adOn,
                on -> emitSheetAction("setAdBlock", on ? "1" : "0")));
            grp4.addView(makeGroupedDivider(isDark));
            grp4.addView(makeGroupedIconSwitchRow(isDark, "clock", "#8B5CF6", "#6D28D9", "Don't Save History", "Pause saving browsing history (Default ON)", dontSave,
                on -> emitSheetAction("setDontSaveHistory", on ? "1" : "0")));
            grp4.addView(makeGroupedDivider(isDark));

            android.content.SharedPreferences v72Sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            grp4.addView(makeGroupedIconSwitchRow(isDark, "lock", "#10B981", "#059669", "HTTPS-Only Mode", "Auto-upgrade http:// links to secure https://", v72Sp.getBoolean("https_only_mode", false),
                on -> v72Sp.edit().putBoolean("https_only_mode", on).apply()));
            grp4.addView(makeGroupedDivider(isDark));
            grp4.addView(makeGroupedIconSwitchRow(isDark, "shield", "#6366F1", "#4F46E5", "Biometric Lock (Fingerprint / Face)", "Lock immediately on launch & return", v72Sp.getBoolean("biometric_lock", false),
                on -> v72Sp.edit().putBoolean("biometric_lock", on).apply()));
            grp4.addView(makeGroupedDivider(isDark));
            boolean incLockOn = v72Sp.getBoolean("incognito_lock_enabled", false);
            String incLockSub = incLockOn
                ? (v72Sp.getBoolean("incognito_lock_bio", true) ? "ON · Biometric & PIN/Password" : "ON · PIN/Password")
                : "Lock Incognito with Biometric or PIN";
            grp4.addView(makeGroupedIconNavRow(isDark, "incognito_hat", "#A855F7", "#7C3AED", "Incognito Lock", incLockSub, 0, false,
                v -> { dlg.dismiss(); openNativeIncognitoLockDialog(isDark); }));
            grp4.addView(makeGroupedDivider(isDark));
            grp4.addView(makeGroupedIconSwitchRow(isDark, "moon", "#6366F1", "#4338CA", "Force Web Dark Mode (AMOLED)", "Darken all web pages manually", fDark,
                on -> { forceDarkEnabled = on; emitMenuAction("mForceDark", 0); }));
            grp4.addView(makeGroupedDivider(isDark));
            String uaPreset = v72Sp.getString("ua_preset", "default");
            String uaSub = "default".equals(uaPreset) ? "Android Default"
                : ("desktop".equals(uaPreset) ? "Desktop (Windows Chrome)"
                : ("iphone".equals(uaPreset) ? "iPhone (Safari)"
                : ("ipad".equals(uaPreset) ? "iPad (Safari)" : "Custom User Agent")));
            grp4.addView(makeGroupedIconNavRow(isDark, "monitor", "#64748B", "#475569", "User Agent", uaSub, 0, false,
                v -> { dlg.dismiss(); openNativeUserAgentDialog(isDark); }));
            grp4.addView(makeGroupedDivider(isDark));
            grp4.addView(makeGroupedIconNavRow(isDark, "download", "#0EA5E9", "#0284C7", "Download Page", "Save current webpage offline (.mht)", 0, false,
                v -> { dlg.dismiss(); saveCurrentPageOfflineMht(); }));
            grp4.addView(makeGroupedDivider(isDark));
            String aiProv = v72Sp.getString("ai_provider_name", "");
            String aiKey  = v72Sp.getString("ai_api_key", "");
            String aiModel = v72Sp.getString("ai_active_model", "");
            String aiSub = (aiKey.isEmpty() || aiModel.isEmpty()) ? "Not configured · Tap to set Provider, URL & Key" : ((aiProv.isEmpty() ? "AI" : aiProv) + " · " + aiModel);
            grp4.addView(makeGroupedIconNavRow(isDark, "sparkle", "#8B5CF6", "#6D28D9", "AI", aiSub, 0, false,
                v -> { dlg.dismiss(); openNativeAiSettingsDialog(isDark); }));
            addSpacedRow(body, grp4);

            // Section 5: SHORTCUTS & DATA
            body.addView(makeSectionHdr(isDark, "SHORTCUTS & DATA"));
            android.widget.LinearLayout grp5 = makeGroupedCardContainer(isDark);
            grp5.addView(makeGroupedIconNavRow(isDark, "trash", "#F43F5E", "#DC2626", "Delete Browsing Data", "History, cookies, downloads, tabs & bookmarks", Color.parseColor("#EF4444"), false,
                v -> { dlg.dismiss(); emitSheetAction("openClearData", ""); }));
            addSpacedRow(body, grp5);

            TextView ver = new TextView(this);
            ver.setText("Smart Browser v89 · 100% Pure Native Engine");
            ver.setTextColor(ink2); ver.setTextSize(11f); ver.setGravity(android.view.Gravity.CENTER);
            ver.setPadding(0, dpToPx(12), 0, dpToPx(8));
            body.addView(ver);

            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 5b. Native Customisation Sheet (Search Bar Style Picker + Layout Options — 15309.png) */
    private void openNativeCustomisationDialog(final boolean isDark, final boolean initialTopBar, final boolean initialFlt, final boolean initialShowMenuZ) {
        try {
            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int accent     = Color.parseColor("#0A84FF");

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Customisation", null, 0, null, "Done", false, 0.72f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            // 0A. UI & Colour Style (Android Eye-Comfort Material vs iOS Liquid Glass)
            body.addView(makeSectionHdr(isDark, "UI & COLOUR STYLE"));
            android.widget.LinearLayout uiStyleRow = new android.widget.LinearLayout(this);
            uiStyleRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            String curUiStyle = smartState != null ? smartState.uiStyle : "ios";
            String[][] uiDefs = new String[][]{
                {"android", "Android Style", "Eye-Comfort Matte"},
                {"ios",     "iOS Style",     "Liquid Glass"}
            };
            int curActC0 = getActiveAccentColor(isDark);
            for (int ui = 0; ui < uiDefs.length; ui++) {
                final String uk = uiDefs[ui][0];
                final String uLbl = uiDefs[ui][1];
                boolean sel = uk.equals(curUiStyle);
                android.widget.LinearLayout uc = new android.widget.LinearLayout(this);
                uc.setOrientation(android.widget.LinearLayout.VERTICAL);
                uc.setGravity(android.view.Gravity.CENTER);
                uc.setBackground(makeRoundBg(sel ? Color.argb(isDark ? 42 : 24, Color.red(curActC0), Color.green(curActC0), Color.blue(curActC0)) : cardBg, 16, sel ? curActC0 : cardStroke, sel ? 2 : 1));
                uc.setPadding(dpToPx(10), dpToPx(12), dpToPx(10), dpToPx(12));
                TextView ut1 = new TextView(this); ut1.setText((sel ? "✓ " : "") + uiDefs[ui][1]); ut1.setTextColor(sel ? curActC0 : ink1); ut1.setTextSize(13.2f); ut1.setTypeface(null, android.graphics.Typeface.BOLD); ut1.setGravity(android.view.Gravity.CENTER);
                TextView ut2 = new TextView(this); ut2.setText(uiDefs[ui][2]); ut2.setTextColor(ink2); ut2.setTextSize(10.8f); ut2.setGravity(android.view.Gravity.CENTER);
                uc.addView(ut1); uc.addView(ut2);
                uc.setOnClickListener(v -> {
                    emitSheetAction("setUiStyle", uk);
                    Toast.makeText(MainActivity.this, "UI Style: " + uLbl, Toast.LENGTH_SHORT).show();
                    dlg.dismiss();
                    openNativeCustomisationDialog(isDark, initialTopBar, initialFlt, initialShowMenuZ);
                });
                android.widget.LinearLayout.LayoutParams uLp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (ui > 0) uLp.leftMargin = dpToPx(8);
                uiStyleRow.addView(uc, uLp);
            }
            addSpacedRow(body, uiStyleRow);

            // 0B. Home Page Layout (Chrome Home vs Smart Home)
            body.addView(makeSectionHdr(isDark, "HOME PAGE LAYOUT"));
            android.widget.LinearLayout hlRow = new android.widget.LinearLayout(this);
            hlRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            String curHomeL = smartState != null ? smartState.homeLayout : "smart";
            String[][] hlDefs = new String[][]{
                {"chrome", "Chrome Home", "Clean Search + Shortcuts"},
                {"smart",  "Smart Home",  "Your Day Dashboard"}
            };
            for (int hi = 0; hi < hlDefs.length; hi++) {
                final String hk = hlDefs[hi][0];
                final String hLbl = hlDefs[hi][1];
                boolean sel = hk.equals(curHomeL);
                android.widget.LinearLayout hc = new android.widget.LinearLayout(this);
                hc.setOrientation(android.widget.LinearLayout.VERTICAL);
                hc.setGravity(android.view.Gravity.CENTER);
                hc.setBackground(makeRoundBg(sel ? Color.argb(isDark ? 42 : 24, Color.red(curActC0), Color.green(curActC0), Color.blue(curActC0)) : cardBg, 16, sel ? curActC0 : cardStroke, sel ? 2 : 1));
                hc.setPadding(dpToPx(10), dpToPx(12), dpToPx(10), dpToPx(12));
                TextView ht1 = new TextView(this); ht1.setText((sel ? "✓ " : "") + hlDefs[hi][1]); ht1.setTextColor(sel ? curActC0 : ink1); ht1.setTextSize(13.2f); ht1.setTypeface(null, android.graphics.Typeface.BOLD); ht1.setGravity(android.view.Gravity.CENTER);
                TextView ht2 = new TextView(this); ht2.setText(hlDefs[hi][2]); ht2.setTextColor(ink2); ht2.setTextSize(10.8f); ht2.setGravity(android.view.Gravity.CENTER);
                hc.addView(ht1); hc.addView(ht2);
                hc.setOnClickListener(v -> {
                    emitSheetAction("setHomeLayout", hk);
                    Toast.makeText(MainActivity.this, "Home Layout: " + hLbl, Toast.LENGTH_SHORT).show();
                    dlg.dismiss();
                    openNativeCustomisationDialog(isDark, initialTopBar, initialFlt, initialShowMenuZ);
                });
                android.widget.LinearLayout.LayoutParams hLp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (hi > 0) hLp.leftMargin = dpToPx(8);
                hlRow.addView(hc, hLp);
            }
            addSpacedRow(body, hlRow);

            // 0C. Home Cards Appearance (Solid vs Transparent)
            body.addView(makeSectionHdr(isDark, "HOME CARDS APPEARANCE"));
            android.widget.LinearLayout hcRow = new android.widget.LinearLayout(this);
            hcRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            String curCardS = smartState != null ? smartState.homeCardStyle : "transparent";
            String[][] hcDefs = new String[][]{
                {"solid",       "Solid Cards",       "Clean opaque cards"},
                {"transparent", "Transparent Cards", "Frosted glass look"}
            };
            for (int ci = 0; ci < hcDefs.length; ci++) {
                final String ck = hcDefs[ci][0];
                final String cLbl = hcDefs[ci][1];
                boolean sel = ck.equals(curCardS);
                android.widget.LinearLayout cc = new android.widget.LinearLayout(this);
                cc.setOrientation(android.widget.LinearLayout.VERTICAL);
                cc.setGravity(android.view.Gravity.CENTER);
                cc.setBackground(makeRoundBg(sel ? Color.argb(isDark ? 42 : 24, Color.red(curActC0), Color.green(curActC0), Color.blue(curActC0)) : cardBg, 16, sel ? curActC0 : cardStroke, sel ? 2 : 1));
                cc.setPadding(dpToPx(10), dpToPx(12), dpToPx(10), dpToPx(12));
                TextView ct1 = new TextView(this); ct1.setText((sel ? "✓ " : "") + hcDefs[ci][1]); ct1.setTextColor(sel ? curActC0 : ink1); ct1.setTextSize(13.2f); ct1.setTypeface(null, android.graphics.Typeface.BOLD); ct1.setGravity(android.view.Gravity.CENTER);
                TextView ct2 = new TextView(this); ct2.setText(hcDefs[ci][2]); ct2.setTextColor(ink2); ct2.setTextSize(10.8f); ct2.setGravity(android.view.Gravity.CENTER);
                cc.addView(ct1); cc.addView(ct2);
                cc.setOnClickListener(v -> {
                    emitSheetAction("setHomeCardStyle", ck);
                    Toast.makeText(MainActivity.this, cLbl, Toast.LENGTH_SHORT).show();
                    dlg.dismiss();
                    openNativeCustomisationDialog(isDark, initialTopBar, initialFlt, initialShowMenuZ);
                });
                android.widget.LinearLayout.LayoutParams cLp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (ci > 0) cLp.leftMargin = dpToPx(8);
                hcRow.addView(cc, cLp);
            }
            addSpacedRow(body, hcRow);

            // 1. Global Accent Theme Picker (Material You + 6 Palettes)
            body.addView(makeSectionHdr(isDark, "ACCENT COLOUR THEME"));
            android.widget.HorizontalScrollView accHsv = new android.widget.HorizontalScrollView(this);
            accHsv.setHorizontalScrollBarEnabled(false);
            android.widget.LinearLayout accRow = new android.widget.LinearLayout(this);
            accRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            String[][] accDefs = new String[][]{
                {"dynamic", "Dynamic", "#3B82F6"},
                {"ocean",   "Ocean",   "#0A84FF"},
                {"emerald", "Emerald", "#10B981"},
                {"coral",   "Coral",   "#F97316"},
                {"violet",  "Violet",  "#6366F1"},
                {"rose",    "Rose",    "#EC4899"},
                {"mono",    "Mono",    "#334155"}
            };
            String curAcc = getAccentThemeKey();
            for (final String[] ad : accDefs) {
                boolean sel = ad[0].equals(curAcc);
                int swCol = Color.parseColor(ad[2]);
                TextView pill = new TextView(this);
                pill.setText((sel ? "✓ " : "") + ad[1]);
                pill.setTextSize(12.2f);
                pill.setTypeface(null, android.graphics.Typeface.BOLD);
                pill.setTextColor(sel ? Color.WHITE : ink1);
                pill.setBackground(makeRoundBg(sel ? swCol : cardBg, 99, sel ? 0 : swCol, sel ? 0 : 1));
                pill.setPadding(dpToPx(13), dpToPx(8), dpToPx(13), dpToPx(8));
                pill.setOnClickListener(v -> {
                    setAccentThemeKey(ad[0]);
                    Toast.makeText(MainActivity.this, "Accent: " + ad[1], Toast.LENGTH_SHORT).show();
                    dlg.dismiss();
                    openNativeCustomisationDialog(isDark, initialTopBar, initialFlt, initialShowMenuZ);
                });
                android.widget.LinearLayout.LayoutParams pLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pLp.rightMargin = dpToPx(8);
                accRow.addView(pill, pLp);
            }
            accHsv.addView(accRow);
            addSpacedRow(body, accHsv);

            // 2. True AMOLED Pure Black UI Switch
            android.widget.LinearLayout amoGrp = makeGroupedCardContainer(isDark);
            amoGrp.addView(makeGroupedIconSwitchRow(isDark, "moon", "#000000", "#111827", "True AMOLED Pure Black", "Pure #000000 OLED dark surfaces & glass borders", isAmoledBlackEnabled(),
                on -> {
                    setAmoledBlackEnabled(on);
                    Toast.makeText(MainActivity.this, on ? "True AMOLED Black ON" : "Standard Dark Mode ON", Toast.LENGTH_SHORT).show();
                }));
            addSpacedRow(body, amoGrp);

            // 3. Home Screen 3 Layout Presets (Minimal / Balanced / Full Portal)
            body.addView(makeSectionHdr(isDark, "HOME SCREEN PRESET"));
            android.content.SharedPreferences pSp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            String curPreset = pSp.getString("home_preset", "full");
            android.widget.LinearLayout preRow = new android.widget.LinearLayout(this);
            preRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            String[][] preDefs = new String[][]{
                {"minimal",  "Minimal",  "Clean Focus"},
                {"balanced", "Balanced", "+ Your Day"},
                {"full",     "Full",     "All Feeds"}
            };
            int curActCol = getActiveAccentColor(isDark);
            for (int pi = 0; pi < preDefs.length; pi++) {
                final String pk = preDefs[pi][0];
                final String pLabel = preDefs[pi][1];
                boolean sel = pk.equals(curPreset);
                android.widget.LinearLayout pc = new android.widget.LinearLayout(this);
                pc.setOrientation(android.widget.LinearLayout.VERTICAL);
                pc.setGravity(android.view.Gravity.CENTER);
                pc.setBackground(makeRoundBg(sel ? Color.argb(isDark ? 42 : 24, Color.red(curActCol), Color.green(curActCol), Color.blue(curActCol)) : cardBg, 16, sel ? curActCol : cardStroke, sel ? 2 : 1));
                pc.setPadding(dpToPx(8), dpToPx(11), dpToPx(8), dpToPx(11));
                TextView pt1 = new TextView(this); pt1.setText(preDefs[pi][1]); pt1.setTextColor(sel ? curActCol : ink1); pt1.setTextSize(13f); pt1.setTypeface(null, android.graphics.Typeface.BOLD); pt1.setGravity(android.view.Gravity.CENTER);
                TextView pt2 = new TextView(this); pt2.setText(preDefs[pi][2]); pt2.setTextColor(ink2); pt2.setTextSize(10.5f); pt2.setGravity(android.view.Gravity.CENTER);
                pc.addView(pt1); pc.addView(pt2);
                pc.setOnClickListener(v -> {
                    boolean yd = !"minimal".equals(pk);
                    boolean feed = "full".equals(pk);
                    pSp.edit().putString("home_preset", pk)
                        .putBoolean("sec_yd", yd).putBoolean("sec_tr", feed)
                        .putBoolean("sec_rd", feed).putBoolean("sec_wt", feed).apply();
                    applyHomeSectionVisibility();
                    Toast.makeText(MainActivity.this, "Home Preset: " + pLabel, Toast.LENGTH_SHORT).show();
                    dlg.dismiss();
                    openNativeCustomisationDialog(isDark, initialTopBar, initialFlt, initialShowMenuZ);
                });
                android.widget.LinearLayout.LayoutParams pcLp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (pi > 0) pcLp.leftMargin = dpToPx(8);
                preRow.addView(pc, pcLp);
            }
            addSpacedRow(body, preRow);

            body.addView(makeSectionHdr(isDark, "SEARCH BAR LAYOUT"));

            final boolean[] curTop = new boolean[]{ initialTopBar };
            final android.widget.LinearLayout[] cardBottomRef = new android.widget.LinearLayout[1];
            final android.widget.LinearLayout[] cardTopRef    = new android.widget.LinearLayout[1];
            final TextView[] chkBottomRef = new TextView[1];
            final TextView[] chkTopRef    = new TextView[1];

            final Runnable syncCards = () -> {
                boolean isTop = curTop[0];
                int activeAcc = getActiveAccentColor(isDark);
                int accShadow = Color.argb(68, Color.red(activeAcc), Color.green(activeAcc), Color.blue(activeAcc));
                if (cardBottomRef[0] != null) {
                    cardBottomRef[0].setBackground(!isTop ? makeLiquidGlassCardSelected(isDark, 22, activeAcc) : makeLiquidGlassCard(isDark, 22));
                    applyLiquidElevation(cardBottomRef[0], !isTop ? 6 : 3, !isTop ? accShadow : Color.argb(28, 15, 23, 42));
                    chkBottomRef[0].setText(!isTop ? "✓ Selected" : "Select");
                    chkBottomRef[0].setTextColor(!isTop ? Color.WHITE : ink2);
                    chkBottomRef[0].setBackground(!isTop ? makeLiquidAccentPill(activeAcc, activeAcc, 99) : makeRoundBg(isDark ? Color.parseColor("#242428") : Color.parseColor("#E6ECF5"), 99, 0, 0));
                }
                if (cardTopRef[0] != null) {
                    cardTopRef[0].setBackground(isTop ? makeLiquidGlassCardSelected(isDark, 22, activeAcc) : makeLiquidGlassCard(isDark, 22));
                    applyLiquidElevation(cardTopRef[0], isTop ? 6 : 3, isTop ? accShadow : Color.argb(28, 15, 23, 42));
                    chkTopRef[0].setText(isTop ? "✓ Selected" : "Select");
                    chkTopRef[0].setTextColor(isTop ? Color.WHITE : ink2);
                    chkTopRef[0].setBackground(isTop ? makeLiquidAccentPill(activeAcc, activeAcc, 99) : makeRoundBg(isDark ? Color.parseColor("#242428") : Color.parseColor("#E6ECF5"), 99, 0, 0));
                }
            };

            final java.util.function.Consumer<Boolean> applyMode = (topOn) -> {
                curTop[0] = topOn;
                nativeToolbarTopMode = topOn;
                topBarHeightDp = topOn ? 56 : 0;
                emitSheetAction("setTopBar", topOn ? "1" : "0");
                updateContentHostMargins();
                syncCards.run();
            };

            // Option 1: Main Bottom Dock
            android.widget.LinearLayout cBot = new android.widget.LinearLayout(this);
            cBot.setOrientation(android.widget.LinearLayout.VERTICAL);
            cBot.setPadding(dpToPx(14), dpToPx(13), dpToPx(14), dpToPx(13));
            android.widget.LinearLayout bTop = new android.widget.LinearLayout(this);
            bTop.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            bTop.setGravity(android.view.Gravity.CENTER_VERTICAL);
            android.widget.LinearLayout bTxt = new android.widget.LinearLayout(this);
            bTxt.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView bT1 = new TextView(this); bT1.setText("Main Bottom Dock"); bT1.setTextColor(ink1); bT1.setTextSize(14.5f); bT1.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView bT2 = new TextView(this); bT2.setText("Floating Liquid Glass search bar & nav at the bottom"); bT2.setTextColor(ink2); bT2.setTextSize(11.5f);
            bTxt.addView(bT1); bTxt.addView(bT2);
            bTop.addView(bTxt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView bChk = new TextView(this); bChk.setTextSize(11.5f); bChk.setTypeface(null, android.graphics.Typeface.BOLD); bChk.setPadding(dpToPx(11), dpToPx(5), dpToPx(11), dpToPx(5));
            bTop.addView(bChk);
            cBot.addView(bTop);

            // Mini visual preview of Bottom Dock
            android.widget.LinearLayout bPrev = new android.widget.LinearLayout(this);
            bPrev.setOrientation(android.widget.LinearLayout.VERTICAL);
            bPrev.setBackground(makeRoundBg(isDark ? Color.parseColor("#131A29") : Color.parseColor("#F1F5F9"), 12, 0, 0));
            bPrev.setPadding(dpToPx(10), dpToPx(8), dpToPx(10), dpToPx(8));
            TextView bPill = new TextView(this);
            bPill.setText("G   Search Google or enter website");
            bPill.setTextColor(ink2); bPill.setTextSize(10.5f);
            bPill.setBackground(makeRoundBg(isDark ? Color.parseColor("#222B3E") : Color.WHITE, 99, 0, 0));
            bPill.setPadding(dpToPx(10), dpToPx(5), dpToPx(10), dpToPx(5));
            bPrev.addView(bPill);
            TextView bNav = new TextView(this);
            bNav.setText("‹       ›       ↑       ⌂       ▢       ≡");
            bNav.setTextColor(ink2); bNav.setTextSize(11f); bNav.setGravity(android.view.Gravity.CENTER);
            bNav.setPadding(0, dpToPx(5), 0, 0);
            bPrev.addView(bNav);
            android.widget.LinearLayout.LayoutParams bpLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bpLp.topMargin = dpToPx(10);
            cBot.addView(bPrev, bpLp);
            cBot.setOnClickListener(v -> applyMode.accept(false));
            cardBottomRef[0] = cBot; chkBottomRef[0] = bChk;
            addSpacedRow(body, cBot);

            // Option 2: Compact Single-Row Top Bar (15309.png)
            android.widget.LinearLayout cTop = new android.widget.LinearLayout(this);
            cTop.setOrientation(android.widget.LinearLayout.VERTICAL);
            cTop.setPadding(dpToPx(14), dpToPx(13), dpToPx(14), dpToPx(13));
            android.widget.LinearLayout tTop = new android.widget.LinearLayout(this);
            tTop.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            tTop.setGravity(android.view.Gravity.CENTER_VERTICAL);
            android.widget.LinearLayout tTxt = new android.widget.LinearLayout(this);
            tTxt.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView tT1 = new TextView(this); tT1.setText("Compact Top Search Bar"); tT1.setTextColor(ink1); tT1.setTextSize(14.5f); tT1.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView tT2 = new TextView(this); tT2.setText("Single top row: Home, URL, New Tab, Tabs & Menu (no bottom dock)"); tT2.setTextColor(ink2); tT2.setTextSize(11.5f);
            tTxt.addView(tT1); tTxt.addView(tT2);
            tTop.addView(tTxt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView tChk = new TextView(this); tChk.setTextSize(11.5f); tChk.setTypeface(null, android.graphics.Typeface.BOLD); tChk.setPadding(dpToPx(11), dpToPx(5), dpToPx(11), dpToPx(5));
            tTop.addView(tChk);
            cTop.addView(tTop);

            // Mini visual preview matching 15309.png
            android.widget.LinearLayout tPrev = new android.widget.LinearLayout(this);
            tPrev.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            tPrev.setGravity(android.view.Gravity.CENTER_VERTICAL);
            tPrev.setBackground(makeRoundBg(isDark ? Color.parseColor("#131A29") : Color.parseColor("#F1F5F9"), 12, 0, 0));
            tPrev.setPadding(dpToPx(8), dpToPx(7), dpToPx(8), dpToPx(7));
            TextView tpHome = new TextView(this); tpHome.setText("⌂"); tpHome.setTextColor(ink1); tpHome.setTextSize(11f); tpHome.setGravity(android.view.Gravity.CENTER);
            tpHome.setBackground(makeRoundBg(isDark ? Color.parseColor("#222B3E") : Color.WHITE, 99, 0, 0));
            tPrev.addView(tpHome, new android.widget.LinearLayout.LayoutParams(dpToPx(24), dpToPx(24)));
            TextView tpUrl = new TextView(this); tpUrl.setText("  example.com"); tpUrl.setTextColor(ink2); tpUrl.setTextSize(10.5f);
            tpUrl.setBackground(makeRoundBg(isDark ? Color.parseColor("#222B3E") : Color.WHITE, 99, 0, 0));
            tpUrl.setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4));
            android.widget.LinearLayout.LayoutParams tuLp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tuLp.leftMargin = dpToPx(6); tuLp.rightMargin = dpToPx(6);
            tPrev.addView(tpUrl, tuLp);
            TextView tpPlus = new TextView(this); tpPlus.setText("+"); tpPlus.setTextColor(ink1); tpPlus.setTextSize(12f); tpPlus.setGravity(android.view.Gravity.CENTER);
            tpPlus.setBackground(makeRoundBg(isDark ? Color.parseColor("#222B3E") : Color.WHITE, 99, 0, 0));
            tPrev.addView(tpPlus, new android.widget.LinearLayout.LayoutParams(dpToPx(24), dpToPx(24)));
            TextView tpTab = new TextView(this); tpTab.setText("2"); tpTab.setTextColor(ink1); tpTab.setTextSize(10f); tpTab.setTypeface(null, android.graphics.Typeface.BOLD); tpTab.setGravity(android.view.Gravity.CENTER);
            tpTab.setBackground(makeRoundBg(isDark ? Color.parseColor("#222B3E") : Color.WHITE, 99, 0, 0));
            android.widget.LinearLayout.LayoutParams ttLp = new android.widget.LinearLayout.LayoutParams(dpToPx(24), dpToPx(24));
            ttLp.leftMargin = dpToPx(4); ttLp.rightMargin = dpToPx(4);
            tPrev.addView(tpTab, ttLp);
            TextView tpMenu = new TextView(this); tpMenu.setText("⋮"); tpMenu.setTextColor(ink1); tpMenu.setTextSize(12f); tpMenu.setGravity(android.view.Gravity.CENTER);
            tpMenu.setBackground(makeRoundBg(isDark ? Color.parseColor("#222B3E") : Color.WHITE, 99, 0, 0));
            tPrev.addView(tpMenu, new android.widget.LinearLayout.LayoutParams(dpToPx(24), dpToPx(24)));
            android.widget.LinearLayout.LayoutParams tpLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tpLp.topMargin = dpToPx(10);
            cTop.addView(tPrev, tpLp);
            cTop.setOnClickListener(v -> applyMode.accept(true));
            cardTopRef[0] = cTop; chkTopRef[0] = tChk;
            addSpacedRow(body, cTop);

            syncCards.run();

            // Quick Customisation Extras
            body.addView(makeSectionHdr(isDark, "MORE CUSTOMISATION"));
            android.widget.LinearLayout extraGrp = makeGroupedCardContainer(isDark);
            extraGrp.addView(makeGroupedIconSwitchRow(isDark, "menu_compass", "#06B6D4", "#0284C7", "Floating Ball Mode", "One-handed floating button on websites", initialFlt,
                on -> emitSheetAction("setFloatBall", on ? "1" : "0")));
            extraGrp.addView(makeGroupedDivider(isDark));
            extraGrp.addView(makeGroupedIconSwitchRow(isDark, "zoom_in", "#1DA1FF", "#0A7BFF", "Show Zoom in Main Menu", "Quick zoom bar inside Menu", initialShowMenuZ,
                on -> emitSheetAction("setShowMenuZoom", on ? "1" : "0")));
            extraGrp.addView(makeGroupedDivider(isDark));
            extraGrp.addView(makeGroupedIconNavRow(isDark, "sun", "#F59E0B", "#D97706", "Home Sections & Your Day", "Toggle Your Day, Trending, Read & Watch", 0, false,
                v -> { dlg.dismiss(); emitSheetAction("openYourDay", ""); }));
            extraGrp.addView(makeGroupedDivider(isDark));
            extraGrp.addView(makeGroupedIconNavRow(isDark, "image", "#8B5CF6", "#7C3AED", "Wallpaper Studio", "Customize background & auto-refresh", 0, false,
                v -> { dlg.dismiss(); emitSheetAction("openWallpaper", ""); }));
            addSpacedRow(body, extraGrp);

            dlg.show();
        } catch (Throwable ignored) {}
    }

    private android.widget.LinearLayout makeIconSettingsNavRow(boolean isDark, String iconKind, String iconHex, String title, String sub, int cardBg, int cardStroke, int ink1, int ink2, View.OnClickListener onClick) {
        final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);
        android.widget.LinearLayout row = new android.widget.LinearLayout(this);
        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setBackground(makeLiquidGlassCard(isDark, 22));
        row.setPadding(dpToPx(13), dpToPx(12), dpToPx(14), dpToPx(12));
        applyLiquidElevation(row, 4, isDark ? Color.argb(95, 0, 0, 0) : Color.argb(34, 15, 23, 42));

        int tint = Color.parseColor(iconHex);
        FrameLayout ico = makeIconBox(iconKind, Color.WHITE, tint, 38, 19, 12);
        android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(38), dpToPx(38));
        ilp.rightMargin = dpToPx(12);
        row.addView(ico, ilp);

        android.widget.LinearLayout col = new android.widget.LinearLayout(this);
        col.setOrientation(android.widget.LinearLayout.VERTICAL);
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(ink1); t1.setTextSize(13.8f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(ink2); t2.setTextSize(11.2f);
        t2.setSingleLine(true); t2.setEllipsize(android.text.TextUtils.TruncateAt.END);
        col.addView(t1); col.addView(t2);
        row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arr = new TextView(this);
        arr.setText("›"); arr.setTextColor(ink2); arr.setTextSize(20);
        row.addView(arr);
        row.setOnClickListener(onClick);
        return row;
    }

    private void addSpacedRow(android.widget.LinearLayout parent, View child) {
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dpToPx(9);
        parent.addView(child, lp);
    }

    private android.widget.LinearLayout makeSettingsNavRow(boolean isDark, String title, String sub, int cardBg, int cardStroke, int ink1, int ink2, View.OnClickListener onClick) {
        final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);
        android.widget.LinearLayout row = new android.widget.LinearLayout(this);
        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setBackground(makeLiquidGlassCard(isDark, 22));
        row.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
        applyLiquidElevation(row, 4, isDark ? Color.argb(95, 0, 0, 0) : Color.argb(34, 15, 23, 42));

        android.widget.LinearLayout col = new android.widget.LinearLayout(this);
        col.setOrientation(android.widget.LinearLayout.VERTICAL);
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(ink1); t1.setTextSize(13.8f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(ink2); t2.setTextSize(11.2f);
        col.addView(t1); col.addView(t2);
        row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arr = new TextView(this);
        arr.setText("›"); arr.setTextColor(ink2); arr.setTextSize(20);
        row.addView(arr);
        row.setOnClickListener(onClick);
        return row;
    }

    private void emitToolbarAction(String action, String arg) {
        handleNativeToolbarAction(action, arg);
    }

    private void ensureNativeToolbarViews() {
        if (nativeDockWrap != null || rootLayout == null) return;

        // 1. Native Single-Row Chrome-Style Top Bar: clean borderless icons + sleek omnibox pill
        nativeTopBar = new android.widget.LinearLayout(this);
        nativeTopBar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        nativeTopBar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        nativeTopBar.setVisibility(View.VISIBLE);
        nativeTopBar.setPadding(dpToPx(4), dpToPx(6), dpToPx(4), dpToPx(6));

        nativeTopHomeBtn = makeIconBox("home_filled", Color.parseColor("#1F2937"), Color.TRANSPARENT, 36, 19, 99);
        nativeTopHomeBtn.setOnClickListener(v -> emitToolbarAction("home", ""));
        android.widget.LinearLayout.LayoutParams thLp = new android.widget.LinearLayout.LayoutParams(dpToPx(36), dpToPx(38));
        thLp.rightMargin = dpToPx(4);
        nativeTopBar.addView(nativeTopHomeBtn, thLp);

        nativeTopPill = new android.widget.LinearLayout(this);
        nativeTopPill.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        nativeTopPill.setGravity(android.view.Gravity.CENTER_VERTICAL);
        nativeTopPill.setPadding(dpToPx(10), 0, dpToPx(8), 0);

        nativeTopSiteBtn = makeIconBox("file_doc", Color.parseColor("#374151"), Color.TRANSPARENT, 28, 16, 99);
        nativeTopSiteBtn.setOnClickListener(v -> {
            if (nativeToolbarOnHome) openNativeSearchEngineDialog();
            else openNativeSiteInfoDialog();
        });
        nativeTopPill.addView(nativeTopSiteBtn);

        nativeTopInput = new android.widget.EditText(this) {
            @Override public boolean onKeyPreIme(int keyCode, android.view.KeyEvent event) {
                if (keyCode == android.view.KeyEvent.KEYCODE_BACK && event != null && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                    clearSearchBarFocus();
                    return false;
                }
                return super.onKeyPreIme(keyCode, event);
            }
        };
        nativeTopInput.setHint("Search or enter website");
        nativeTopInput.setSingleLine(true);
        nativeTopInput.setBackground(null);
        nativeTopInput.setTextSize(14.5f);
        nativeTopInput.setCursorVisible(false);
        nativeTopInput.setOnFocusChangeListener((v, hasFocus) -> {
            ((android.widget.EditText) v).setCursorVisible(hasFocus);
            if (!hasFocus) hideSoftKeyboard(v);
        });
        nativeTopInput.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);
        nativeTopInput.setPadding(dpToPx(5), dpToPx(7), dpToPx(5), dpToPx(7));
        nativeTopInput.setOnEditorActionListener((tv, actId, ev) -> {
            String q = tv.getText().toString().trim();
            if (!q.isEmpty()) {
                clearSearchBarFocus();
                emitToolbarAction("navigate", q);
            }
            return true;
        });
        attachSearchSuggestionsWatcher(nativeTopInput, true);
        nativeTopPill.addView(nativeTopInput, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        nativeTopReloadBtn = makeIconBox("reload", Color.parseColor("#64748B"), Color.TRANSPARENT, 28, 15, 99);
        nativeTopReloadBtn.setOnClickListener(v -> emitToolbarAction("reload", ""));
        nativeTopPill.addView(nativeTopReloadBtn);

        android.widget.LinearLayout.LayoutParams pillLp = new android.widget.LinearLayout.LayoutParams(0, dpToPx(40), 1f);
        pillLp.rightMargin = dpToPx(4);
        nativeTopBar.addView(nativeTopPill, pillLp);
        attachAddressBarGestures(nativeTopPill);

        nativeTopPlusBtn = makeIconBox("plus", Color.parseColor("#1E293B"), Color.TRANSPARENT, 34, 18, 99);
        nativeTopPlusBtn.setOnClickListener(v -> emitToolbarAction("newTab", ""));
        android.widget.LinearLayout.LayoutParams tpBtnLp = new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(38));
        tpBtnLp.rightMargin = dpToPx(2);
        nativeTopBar.addView(nativeTopPlusBtn, tpBtnLp);

        nativeTopTabsBtn = new FrameLayout(this);
        nativeTopTabsCountTv = new TextView(this);
        nativeTopTabsCountTv.setText("1");
        nativeTopTabsCountTv.setTextSize(11f);
        nativeTopTabsCountTv.setTypeface(null, android.graphics.Typeface.BOLD);
        nativeTopTabsCountTv.setGravity(android.view.Gravity.CENTER);
        FrameLayout.LayoutParams tctLp = new FrameLayout.LayoutParams(dpToPx(20), dpToPx(20));
        tctLp.gravity = android.view.Gravity.CENTER;
        nativeTopTabsBtn.addView(nativeTopTabsCountTv, tctLp);
        nativeTopTabsBtn.setOnClickListener(v -> emitToolbarAction("tabs", ""));
        android.widget.LinearLayout.LayoutParams ttBtnLp = new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(38));
        ttBtnLp.rightMargin = dpToPx(2);
        nativeTopBar.addView(nativeTopTabsBtn, ttBtnLp);

        nativeTopMenuBtn = makeIconBox("dots_v", Color.parseColor("#1E293B"), Color.TRANSPARENT, 34, 19, 99);
        nativeTopMenuBtn.setOnClickListener(v -> emitToolbarAction("menu", ""));
        nativeTopBar.addView(nativeTopMenuBtn, new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(38)));

        nativeTopBarHost = new FrameLayout(this);
        nativeTopBarHost.setVisibility(View.GONE);
        nativeTopBarHost.setClickable(true);
        nativeTopBarHost.setFocusable(true);
        if (Build.VERSION.SDK_INT >= 21) nativeTopBarHost.setElevation(dpToPx(6));
        nativeTopBarHost.addView(nativeTopBar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        nativeTopProgress = new View(this);
        android.graphics.drawable.GradientDrawable topProgBg = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{ Color.parseColor("#38BDF8"), Color.parseColor("#0A84FF"), Color.parseColor("#6366F1") });
        nativeTopProgress.setBackground(topProgBg);
        nativeTopProgress.setVisibility(View.GONE);
        FrameLayout.LayoutParams tpLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(3));
        tpLp.gravity = android.view.Gravity.BOTTOM;
        nativeTopBarHost.addView(nativeTopProgress, tpLp);

        FrameLayout.LayoutParams topLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(56));
        topLp.gravity = android.view.Gravity.TOP;
        topLp.topMargin = statusInsetPx;
        rootLayout.addView(nativeTopBarHost, topLp);

        // 2. Native Bottom Dock Container (Floating Liquid Glass pill by default, Flat Opera bar in Top-Bar mode)
        nativeDockWrap = new android.widget.LinearLayout(this);
        nativeDockWrap.setOrientation(android.widget.LinearLayout.VERTICAL);

        nativeDockCard = new android.widget.LinearLayout(this);
        nativeDockCard.setOrientation(android.widget.LinearLayout.VERTICAL);

        // 2a. Omnibox Pill inside Floating Dock (hidden in Opera Top-Bar mode)
        nativeOmniPill = new android.widget.LinearLayout(this);
        nativeOmniPill.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        nativeOmniPill.setGravity(android.view.Gravity.CENTER_VERTICAL);
        nativeOmniPill.setPadding(dpToPx(6), dpToPx(4), dpToPx(8), dpToPx(4));

        // Authentic 4-color Google G (on Home -> Search Engine Picker) / Blue Globe (on Webpage -> Site Info!)
        FrameLayout gPod = new FrameLayout(this);
        gPod.setBackground(makeRoundBg(Color.WHITE, 99, Color.argb(18, 15, 23, 42), 1));
        if (Build.VERSION.SDK_INT >= 21) gPod.setElevation(dpToPx(1));

        nativeDockGLogo = new NativeBrandLogoView(this, "google_g");
        FrameLayout.LayoutParams gLogoLp = new FrameLayout.LayoutParams(dpToPx(21), dpToPx(21));
        gLogoLp.gravity = android.view.Gravity.CENTER;
        gPod.addView(nativeDockGLogo, gLogoLp);

        nativeDockGlobeIcon = new NativeLineIconView(this, "globe", Color.parseColor("#0A84FF"), 1.9f);
        nativeDockGlobeIcon.setVisibility(View.GONE);
        FrameLayout.LayoutParams glLp = new FrameLayout.LayoutParams(dpToPx(19), dpToPx(19));
        glLp.gravity = android.view.Gravity.CENTER;
        gPod.addView(nativeDockGlobeIcon, glLp);

        gPod.setOnClickListener(v -> {
            if (nativeToolbarOnHome) openNativeSearchEngineDialog();
            else openNativeSiteInfoDialog();
        });
        android.widget.LinearLayout.LayoutParams gPodLp = new android.widget.LinearLayout.LayoutParams(dpToPx(36), dpToPx(36));
        gPodLp.rightMargin = dpToPx(8);
        nativeOmniPill.addView(gPod, gPodLp);

        nativeDockInput = new android.widget.EditText(this) {
            @Override public boolean onKeyPreIme(int keyCode, android.view.KeyEvent event) {
                if (keyCode == android.view.KeyEvent.KEYCODE_BACK && event != null && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                    clearSearchBarFocus();
                    return false;
                }
                return super.onKeyPreIme(keyCode, event);
            }
        };
        nativeDockInput.setHint("Search Google or enter website");
        nativeDockInput.setSingleLine(true);
        nativeDockInput.setBackground(null);
        nativeDockInput.setTextSize(14f);
        nativeDockInput.setCursorVisible(false);
        nativeDockInput.setOnFocusChangeListener((v, hasFocus) -> {
            ((android.widget.EditText) v).setCursorVisible(hasFocus);
            if (!hasFocus) hideSoftKeyboard(v);
        });
        nativeDockInput.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);
        nativeDockInput.setPadding(dpToPx(4), dpToPx(8), dpToPx(6), dpToPx(8));
        nativeDockInput.setOnEditorActionListener((tv, actId, ev) -> {
            String q = tv.getText().toString().trim();
            if (!q.isEmpty()) {
                clearSearchBarFocus();
                emitToolbarAction("navigate", q);
            }
            return true;
        });
        attachSearchSuggestionsWatcher(nativeDockInput, false);
        nativeOmniPill.addView(nativeDockInput, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        nativeDockMicBtn = makeIconBox("mic", Color.parseColor("#475569"), Color.TRANSPARENT, 34, 18, 99);
        nativeDockMicBtn.setOnClickListener(v -> new LumenBridge().startVoiceSearch());
        nativeOmniPill.addView(nativeDockMicBtn);

        nativeDockReloadBtn = makeIconBox("reload", Color.parseColor("#64748B"), Color.TRANSPARENT, 32, 16, 99);
        nativeDockReloadBtn.setOnClickListener(v -> emitToolbarAction("reload", ""));
        nativeOmniPill.addView(nativeDockReloadBtn);

        // v70: Swap button removed from Main Bottom Dock (switch layout via Settings -> Customisation)

        nativeOmniHost = new FrameLayout(this);
        if (Build.VERSION.SDK_INT >= 21) {
            nativeOmniHost.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(24));
                }
            });
            nativeOmniHost.setClipToOutline(true);
        }
        nativeOmniHost.addView(nativeOmniPill, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        nativeOmniProgress = new View(this);
        android.graphics.drawable.GradientDrawable omniProgBg = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{ Color.parseColor("#38BDF8"), Color.parseColor("#0A84FF"), Color.parseColor("#6366F1") });
        nativeOmniProgress.setBackground(omniProgBg);
        nativeOmniProgress.setVisibility(View.GONE);
        FrameLayout.LayoutParams opLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(3));
        opLp.gravity = android.view.Gravity.BOTTOM;
        nativeOmniHost.addView(nativeOmniProgress, opLp);

        android.widget.LinearLayout.LayoutParams omniLp = new android.widget.LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(48));
        omniLp.bottomMargin = dpToPx(6);
        nativeDockCard.addView(nativeOmniHost, omniLp);
        attachAddressBarGestures(nativeOmniPill);

        // 2b. 6-Button Action Row (Back, Forward, Share, Home, Tabs Stack, Menu)
        android.widget.LinearLayout navRow = new android.widget.LinearLayout(this);
        navRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        navRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

        FrameLayout backBtn = makeNavBtn("back", v -> emitToolbarAction("back", ""));
        backBtn.setOnLongClickListener(v -> { emitMenuAction("mHistory", 0); return true; });
        nativeDockBackIcon = (NativeLineIconView) backBtn.getChildAt(0);
        navRow.addView(backBtn, new android.widget.LinearLayout.LayoutParams(0, dpToPx(42), 1f));

        FrameLayout fwdBtn = makeNavBtn("fwd", v -> emitToolbarAction("forward", ""));
        fwdBtn.setOnLongClickListener(v -> { emitMenuAction("mHistory", 0); return true; });
        nativeDockFwdIcon = (NativeLineIconView) fwdBtn.getChildAt(0);
        navRow.addView(fwdBtn, new android.widget.LinearLayout.LayoutParams(0, dpToPx(42), 1f));

        navRow.addView(makeNavBtn("share", v -> openNativeShareDialog("{}")), new android.widget.LinearLayout.LayoutParams(0, dpToPx(42), 1f));
        FrameLayout homeBtn = makeNavBtn("home", v -> emitToolbarAction("home", ""));
        homeBtn.setOnLongClickListener(v -> { emitMenuAction("mCustomise", 0); return true; });
        navRow.addView(homeBtn, new android.widget.LinearLayout.LayoutParams(0, dpToPx(42), 1f));

        // Stacked Tabs icon button (matches Liquid Glass screenshot)
        FrameLayout tabsBtn = makeNavBtn("tabs_stack", v -> emitToolbarAction("tabs", ""));
        tabsBtn.setOnLongClickListener(v -> { showTabsQuickLongPressMenu(); return true; });
        nativeTabsCountTv = new TextView(this);
        nativeTabsCountTv.setText("1");
        nativeTabsCountTv.setVisibility(View.GONE);
        tabsBtn.addView(nativeTabsCountTv);
        navRow.addView(tabsBtn, new android.widget.LinearLayout.LayoutParams(0, dpToPx(42), 1f));

        navRow.addView(makeNavBtn("menu", v -> emitToolbarAction("menu", "")), new android.widget.LinearLayout.LayoutParams(0, dpToPx(42), 1f));

        nativeDockCard.addView(navRow, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(42)));
        nativeDockWrap.addView(nativeDockCard, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout.LayoutParams dockLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dockLp.gravity = android.view.Gravity.BOTTOM;
        rootLayout.addView(nativeDockWrap, dockLp);

        styleNativeToolbar();
        updateNativeToolbarLayout();
    }

    private FrameLayout makeNavBtn(String iconKind, View.OnClickListener onClick) {
        FrameLayout f = new FrameLayout(this);
        NativeLineIconView iv = new NativeLineIconView(this, iconKind, Color.parseColor("#334155"), 1.9f);
        iv.setTag("navIcon");
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dpToPx(20), dpToPx(20));
        lp.gravity = android.view.Gravity.CENTER;
        f.addView(iv, lp);
        f.setOnClickListener(onClick);
        return f;
    }

    private void hideSoftKeyboard(View v) {
        try {
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
        } catch (Throwable ignored) {}
    }

    private void styleNativeToolbar() {
        if (nativeDockWrap == null) return;
        boolean dark = nativeToolbarDark || nativeToolbarIncognito;
        boolean inc = nativeToolbarIncognito;
        boolean amoled = dark && isAmoledBlackEnabled() && !inc;
        boolean androidUi = isAndroidUiStyle() && !inc;
        boolean compactTop = !nativeToolbarOnHome && nativeToolbarTopMode;
        boolean effDark = dark || (nativeToolbarOnHome && nativeWpEffectiveDark);
        int ink1      = androidUi
            ? (effDark ? Color.parseColor("#E3E3E3") : Color.parseColor("#1F1F1F"))
            : (effDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#111827"));
        int ink2      = androidUi
            ? (effDark ? Color.parseColor("#9AA0A6") : Color.parseColor("#5F6368"))
            : (effDark ? Color.parseColor("#94A3B8") : Color.parseColor("#5B6472"));

        // 1. Compact Top Search Bar — Clean Modern Chrome-Style Bar (borderless icons + smooth omnibox pill)
        if (nativeTopBar != null) {
            int tbInk1 = dark ? Color.parseColor("#ECEFF4") : Color.parseColor("#1F1F1F");
            int tbInk2 = dark ? Color.parseColor("#9AA0A6") : Color.parseColor("#5F6368");

            int barBg = inc ? Color.parseColor("#1A1328")
                : (dark ? (amoled ? Color.BLACK : Color.parseColor("#1B1C1E")) : Color.parseColor("#FFFFFF"));
            int barDivider = inc ? Color.parseColor("#352652")
                : (dark ? Color.parseColor("#2E3035") : Color.parseColor("#E3E6EC"));
            int pillBg = inc ? Color.parseColor("#2B2042")
                : (dark ? (amoled ? Color.parseColor("#18191C") : Color.parseColor("#2A2C30")) : Color.parseColor("#F1F3F4"));

            android.graphics.drawable.GradientDrawable solidBar = new android.graphics.drawable.GradientDrawable();
            solidBar.setColor(barBg);
            android.graphics.drawable.GradientDrawable bottomLine = new android.graphics.drawable.GradientDrawable();
            bottomLine.setColor(Color.TRANSPARENT);
            bottomLine.setStroke(Math.max(1, dpToPx(1)), barDivider);
            android.graphics.drawable.LayerDrawable topBarBg = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{ solidBar, bottomLine });
            int neg = -dpToPx(2);
            topBarBg.setLayerInset(1, neg, neg, neg, 0);
            nativeTopBar.setBackground(topBarBg);

            if (nativeTopPill != null) {
                nativeTopPill.setBackground(makeRoundBg(pillBg, 99, Color.TRANSPARENT, 0));
                if (Build.VERSION.SDK_INT >= 21) nativeTopPill.setElevation(0f);
            }
            if (nativeTopInput != null) {
                nativeTopInput.setTextColor(tbInk1);
                nativeTopInput.setHintTextColor(tbInk2);
            }
            FrameLayout[] topBtns = new FrameLayout[]{ nativeTopHomeBtn, nativeTopPlusBtn, nativeTopMenuBtn };
            for (FrameLayout fb : topBtns) {
                if (fb == null) continue;
                fb.setBackground(null);
                if (Build.VERSION.SDK_INT >= 21) fb.setElevation(0f);
                if (fb.getChildCount() > 0 && fb.getChildAt(0) instanceof NativeLineIconView) {
                    NativeLineIconView iv = (NativeLineIconView) fb.getChildAt(0);
                    iv.p.setColor(tbInk1);
                    iv.fillP.setColor(tbInk1);
                    iv.invalidate();
                }
            }
            if (nativeTopTabsBtn != null) {
                nativeTopTabsBtn.setBackground(null);
                if (Build.VERSION.SDK_INT >= 21) nativeTopTabsBtn.setElevation(0f);
            }
            if (nativeTopTabsCountTv != null) {
                int tabBoxCol = inc ? Color.parseColor("#C4B5FD") : tbInk1;
                nativeTopTabsCountTv.setTextColor(tbInk1);
                nativeTopTabsCountTv.setBackground(makeRoundBg(Color.TRANSPARENT, 5, tabBoxCol, 2));
            }
            if (nativeTopSiteBtn != null && nativeTopSiteBtn.getChildCount() > 0 && nativeTopSiteBtn.getChildAt(0) instanceof NativeLineIconView) {
                NativeLineIconView sv = (NativeLineIconView) nativeTopSiteBtn.getChildAt(0);
                sv.p.setColor(tbInk1);
                sv.invalidate();
            }
            if (nativeTopReloadBtn != null) {
                nativeTopReloadBtn.setVisibility(nativeToolbarOnHome ? View.GONE : View.VISIBLE);
                if (nativeTopReloadBtn.getChildCount() > 0 && nativeTopReloadBtn.getChildAt(0) instanceof NativeLineIconView) {
                    NativeLineIconView rv = (NativeLineIconView) nativeTopReloadBtn.getChildAt(0);
                    rv.p.setColor(tbInk2);
                    rv.invalidate();
                }
            }
        }

        // 2. Main Bottom Dock Search Bar — Liquid Glass Style (matches Screenshot 3: floating frosted
        //    glass card with luminous top sheen, soft cool-silver recessed search capsule, elevated white G orb)
        if (nativeDockCard != null && !compactTop) {
            int veilSolid = effDark ? (amoled ? Color.argb(242, 0, 0, 0) : Color.argb(234, 12, 12, 14)) : Color.argb(232, Color.red(nativeWpBackdropColor), Color.green(nativeWpBackdropColor), Color.blue(nativeWpBackdropColor));
            int veilMid   = effDark ? (amoled ? Color.argb(155, 0, 0, 0) : Color.argb(145, 12, 12, 14)) : Color.argb(145, Color.red(nativeWpBackdropColor), Color.green(nativeWpBackdropColor), Color.blue(nativeWpBackdropColor));
            android.graphics.drawable.GradientDrawable dockVeil = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{ Color.TRANSPARENT, veilMid, veilSolid, veilSolid });
            nativeDockWrap.setBackground(dockVeil);
            nativeDockWrap.setPadding(dpToPx(12), dpToPx(14), dpToPx(12), Math.max(dpToPx(10), navInsetPx + dpToPx(6)));

            if (androidUi) {
                int dBg = effDark ? (amoled ? Color.BLACK : Color.parseColor("#1F1F1F")) : Color.parseColor("#FFFFFF");
                int dRim = effDark ? Color.parseColor("#3C4043") : Color.parseColor("#E2E5E9");
                nativeDockCard.setBackground(makeRoundBg(dBg, 28, dRim, 1));
                nativeDockCard.setPadding(dpToPx(12), dpToPx(11), dpToPx(12), dpToPx(8));
                applyLiquidElevation(nativeDockCard, 6, effDark ? Color.argb(90, 0, 0, 0) : Color.argb(28, 15, 23, 42));
            } else {
                int dockTop  = inc ? Color.argb(246, 30, 21, 52)  : (amoled ? Color.argb(252, 8, 8, 10)   : (effDark ? Color.argb(240, 24, 24, 27) : Color.argb(248, 255, 255, 255)));
                int dockBot  = inc ? Color.argb(248, 19, 13, 34)  : (amoled ? Color.argb(255, 0, 0, 0)    : (effDark ? Color.argb(246, 16, 16, 19) : Color.argb(242, 245, 248, 254)));
                int dockRim  = inc ? Color.argb(150, 168, 85, 247): (effDark ? Color.argb(46, 255, 255, 255) : Color.argb(252, 255, 255, 255));
                int dockSpec = effDark ? Color.argb(32, 255, 255, 255) : Color.argb(210, 255, 255, 255);
                nativeDockCard.setBackground(makeLiquidGlassSurface(dockTop, dockBot, 28, dockRim, 1, dockSpec));
                nativeDockCard.setPadding(dpToPx(12), dpToPx(11), dpToPx(12), dpToPx(8));
                applyLiquidElevation(nativeDockCard, 10, effDark ? Color.argb(120, 0, 0, 0) : Color.argb(46, 15, 23, 42));
            }
        }
        if (nativeOmniPill != null) {
            if (androidUi) {
                int oBg = effDark ? (amoled ? Color.parseColor("#141417") : Color.parseColor("#28292A")) : Color.parseColor("#F1F3F4");
                int oRim = effDark ? Color.parseColor("#3C4043") : Color.parseColor("#E2E5E9");
                nativeOmniPill.setBackground(makeRoundBg(oBg, 24, oRim, 1));
            } else {
                int omniTop  = inc ? Color.argb(242, 43, 30, 74)  : (amoled ? Color.argb(250, 18, 18, 20) : (effDark ? Color.argb(242, 34, 34, 38) : Color.argb(235, 226, 231, 239)));
                int omniBot  = inc ? Color.argb(246, 33, 22, 58)  : (amoled ? Color.argb(252, 12, 12, 14) : (effDark ? Color.argb(246, 26, 26, 30) : Color.argb(240, 219, 225, 235)));
                int omniRim  = inc ? Color.argb(115, 192, 132, 252) : (effDark ? Color.argb(42, 255, 255, 255) : Color.argb(175, 255, 255, 255));
                int omniSpec = effDark ? Color.argb(28, 255, 255, 255) : Color.argb(115, 255, 255, 255);
                nativeOmniPill.setBackground(makeLiquidGlassSurface(omniTop, omniBot, 24, omniRim, 1, omniSpec));
            }
            nativeOmniPill.setVisibility(View.VISIBLE);
            if (nativeOmniHost != null) nativeOmniHost.setVisibility(View.VISIBLE);
            if (nativeOmniPill.getChildCount() > 0 && nativeOmniPill.getChildAt(0) instanceof FrameLayout) {
                FrameLayout gPod = (FrameLayout) nativeOmniPill.getChildAt(0);
                gPod.setBackground(makeLiquidGlassSurface(
                    Color.argb(255, 255, 255, 255), Color.argb(250, 246, 249, 255),
                    99, Color.argb(240, 255, 255, 255), 1, Color.argb(210, 255, 255, 255)));
                applyLiquidElevation(gPod, 3, Color.argb(38, 15, 23, 42));
            }
        }
        if (nativeDockInput != null) {
            nativeDockInput.setTextColor(ink1);
            nativeDockInput.setHintTextColor(inc ? Color.parseColor("#C4B5FD") : ink2);
            nativeDockInput.setHint(inc ? "Private Incognito search…" : "Search Google or enter website");
        }
        if (nativeDockMicBtn != null) {
            nativeDockMicBtn.setVisibility(nativeToolbarOnHome ? View.VISIBLE : View.GONE);
            if (nativeDockMicBtn.getChildCount() > 0 && nativeDockMicBtn.getChildAt(0) instanceof NativeLineIconView) {
                NativeLineIconView mv = (NativeLineIconView) nativeDockMicBtn.getChildAt(0);
                mv.p.setColor(effDark ? Color.parseColor("#CBD5E1") : Color.parseColor("#334155"));
                mv.invalidate();
            }
        }
        if (nativeDockGLogo != null) nativeDockGLogo.setVisibility(nativeToolbarOnHome ? View.VISIBLE : View.GONE);
        if (nativeDockGlobeIcon != null) nativeDockGlobeIcon.setVisibility(nativeToolbarOnHome ? View.GONE : View.VISIBLE);
        if (nativeDockReloadBtn != null) nativeDockReloadBtn.setVisibility(nativeToolbarOnHome ? View.GONE : View.VISIBLE);
        if (nativeDockSwapBtn != null) nativeDockSwapBtn.setVisibility(View.GONE);

        int mutedNav = effDark ? Color.parseColor("#475569") : Color.parseColor("#94A3B8");
        if (nativeDockCard != null && nativeDockCard.getChildCount() > 1) {
            View nr = nativeDockCard.getChildAt(1);
            if (nr instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) nr;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View ch = g.getChildAt(i);
                    if (ch instanceof ViewGroup && ((ViewGroup) ch).getChildCount() > 0) {
                        View sub = ((ViewGroup) ch).getChildAt(0);
                        if (sub instanceof NativeLineIconView) {
                            int cUse = (nativeToolbarOnHome && (sub == nativeDockBackIcon || sub == nativeDockFwdIcon)) ? mutedNav : ink1;
                            ((NativeLineIconView) sub).p.setColor(cUse);
                            ((NativeLineIconView) sub).fillP.setColor(cUse);
                            sub.invalidate();
                        }
                    }
                }
            }
        }
    }

    private void updateNativeToolbarLayout() {
        if (nativeDockWrap == null) return;
        // Compact Top Bar shows ONLY on websites; Home page always keeps Main Bottom Dock!
        boolean compactTop = !nativeToolbarOnHome && nativeToolbarTopMode;
        boolean hideForFloat = !nativeToolbarOnHome && floatModeActive;

        if (nativeTopBarHost != null) {
            FrameLayout.LayoutParams tlp = (FrameLayout.LayoutParams) nativeTopBarHost.getLayoutParams();
            tlp.topMargin = statusInsetPx;
            nativeTopBarHost.setLayoutParams(tlp);
            nativeTopBarHost.setVisibility((compactTop && !hideForFloat) ? View.VISIBLE : View.GONE);
            if (compactTop && !hideForFloat) bringToFrontIfNeeded(nativeTopBarHost);
        }
        FrameLayout.LayoutParams dlp = (FrameLayout.LayoutParams) nativeDockWrap.getLayoutParams();
        dlp.bottomMargin = imeInsetPx > 0 ? imeInsetPx : 0;
        nativeDockWrap.setLayoutParams(dlp);
        nativeDockWrap.setVisibility((!compactTop && !hideForFloat) ? View.VISIBLE : View.GONE);
        if (!compactTop && !hideForFloat) bringToFrontIfNeeded(nativeDockWrap);
    }

    private void setNativeToolbarHidden(boolean hide) {
        if (nativeToolbarOnHome) hide = false;
        if (nativeToolbarHidden == hide) return;
        nativeToolbarHidden = hide;
        topBarHidden = hide;
        if (nativeDockWrap != null) {
            float ty = hide ? (nativeDockWrap.getHeight() + dpToPx(36)) : 0f;
            nativeDockWrap.animate().translationY(ty).alpha(hide ? 0f : 1f).setDuration(190).start();
        }
        if (nativeTopBarHost != null && nativeTopBarHost.getVisibility() == View.VISIBLE) {
            float ty = hide ? -(nativeTopBarHost.getHeight() + statusInsetPx + dpToPx(12)) : 0f;
            nativeTopBarHost.animate().translationY(ty).alpha(hide ? 0f : 1f).setDuration(190).start();
        }
        if (topBarHeightDp > 0) {
            updateContentHostMargins();
        }
    }

    private void applyNativeToolbarState(String json) {
        try {
            ensureNativeToolbarViews();
            org.json.JSONObject st = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            nativeToolbarOnHome  = st.optBoolean("onHome", true);
            nativeToolbarDark    = st.optBoolean("dark", false);
            boolean newInc = st.optBoolean("inc", false);
            if (!newInc && prevIncognitoStateForLock) {
                incognitoUnlockedThisSession = false;
            }
            nativeToolbarIncognito = newInc;
            if (newInc && !prevIncognitoStateForLock) {
                mainHandler.post(this::triggerIncognitoLockPromptIfNeeded);
            }
            prevIncognitoStateForLock = newInc;
            boolean prevTopM = nativeToolbarTopMode;
            nativeToolbarTopMode = st.optBoolean("topBar", false);
            topBarHeightDp = (!nativeToolbarOnHome && nativeToolbarTopMode) ? 56 : 0;
            if (prevTopM != nativeToolbarTopMode) updateContentHostMargins();
            String url           = st.optString("url", "");
            nativeCurrentPageUrl = url;
            int tabCount         = st.optInt("tabCount", 1);

            String tabCntStr = String.valueOf(Math.max(1, tabCount));
            if (nativeTabsCountTv != null) nativeTabsCountTv.setText(tabCntStr);
            if (nativeTopTabsCountTv != null) nativeTopTabsCountTv.setText(tabCntStr);
            boolean showFull = getSharedPreferences("smart_native_prefs", MODE_PRIVATE).getBoolean("show_full_url", false);
            String disp = nativeToolbarOnHome ? "" : (showFull ? url : url.replaceFirst("^https?://(www\\.|m\\.)?", ""));
            if (!showFull && disp.endsWith("/")) disp = disp.substring(0, disp.length() - 1);
            if (!nativeToolbarUpdatingInput) {
                nativeToolbarUpdatingInput = true;
                if (nativeDockInput != null && !nativeDockInput.hasFocus()) nativeDockInput.setText(disp);
                if (nativeTopInput != null && !nativeTopInput.hasFocus()) nativeTopInput.setText(disp);
                nativeToolbarUpdatingInput = false;
            }
            if (nativeToolbarOnHome) setNativeToolbarHidden(false);
            ensureNativeHomeScreen();
            styleNativeHomeScreen();
            if (nativeHomeRoot != null) {
                nativeHomeRoot.setVisibility(nativeToolbarOnHome ? View.VISIBLE : View.GONE);
                if (nativeToolbarOnHome) bringToFrontIfNeeded(nativeHomeRoot);
            }
            if (nhShieldCntTv != null) nhShieldCntTv.setText(String.valueOf(st.optInt("blocked", 0)));
            styleNativeToolbar();
            updateNativeToolbarLayout();
            bringToFrontIfNeeded(nativeDockWrap);
            if (nativeTopBarHost != null && nativeTopBarHost.getVisibility() == View.VISIBLE) bringToFrontIfNeeded(nativeTopBarHost);
        } catch (Throwable ignored) {}
    }

    private File getImgDiskCacheFile(String url) {
        File dir = new File(getCacheDir(), "img_cache_v48");
        if (!dir.exists()) dir.mkdirs();
        String key = Integer.toHexString(url.hashCode()) + "_" + Math.abs(url.length()) + ".png";
        return new File(dir, key);
    }

    private String nativeGameAssetPath = null;
    private android.widget.ImageView nhGameCoverIv = null;
    private final Runnable gameCoverTicker = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            if (onHomeScreen && nhGameCoverIv != null && nativeHomeRoot != null && nativeHomeRoot.getVisibility() == View.VISIBLE) {
                final String nextAsset = advanceOfflineGameCoverAsset();
                nhGameCoverIv.animate().alpha(0.35f).setDuration(180).withEndAction(() -> {
                    loadImageAsync(nextAsset, nhGameCoverIv);
                    nhGameCoverIv.animate().alpha(1f).setDuration(220).start();
                }).start();
            }
            mainHandler.postDelayed(this, 12000L);
        }
    };

    private final java.util.ArrayList<String[]> nhShortsPool = new java.util.ArrayList<>();
    private android.widget.ImageView nhShortsCoverIv = null;
    private View nhShortsCardView = null;
    private int nhShortsPoolIdx = 0;
    private final Runnable shortsCoverTicker = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            if (onHomeScreen && nhShortsCoverIv != null && !nhShortsPool.isEmpty() && nativeHomeRoot != null && nativeHomeRoot.getVisibility() == View.VISIBLE) {
                nhShortsPoolIdx = (nhShortsPoolIdx + 1) % nhShortsPool.size();
                final String[] item = nhShortsPool.get(nhShortsPoolIdx);
                nhShortsCoverIv.animate().alpha(0.35f).setDuration(180).withEndAction(() -> {
                    loadImageAsync(item[0], nhShortsCoverIv);
                    if (nhShortsCardView != null) {
                        nhShortsCardView.setOnClickListener(v -> emitToolbarAction("navigate", item[1]));
                    }
                    nhShortsCoverIv.animate().alpha(1f).setDuration(220).start();
                }).start();
            }
            mainHandler.postDelayed(this, 20000L);
        }
    };

    private final Runnable liveClockTicker = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            if (onHomeScreen && nhTimeTv != null) {
                java.util.Date nowD = new java.util.Date();
                java.util.TimeZone tz = (liveIpTimezoneId != null && !liveIpTimezoneId.isEmpty())
                    ? java.util.TimeZone.getTimeZone(liveIpTimezoneId)
                    : java.util.TimeZone.getDefault();
                java.text.SimpleDateFormat fTime = new java.text.SimpleDateFormat("h:mm:ss", java.util.Locale.US);
                java.text.SimpleDateFormat fAmPm = new java.text.SimpleDateFormat("a", java.util.Locale.US);
                java.text.SimpleDateFormat fDate = new java.text.SimpleDateFormat("EEEE, d MMM", java.util.Locale.US);
                fTime.setTimeZone(tz); fAmPm.setTimeZone(tz); fDate.setTimeZone(tz);
                nhTimeTv.setText(fTime.format(nowD));
                if (nhAmPmTv != null) nhAmPmTv.setText(" " + fAmPm.format(nowD));
                if (nhDateTv != null) nhDateTv.setText(fDate.format(nowD));
                if (nhWxDayPctTv != null) {
                    java.util.Calendar nowC = java.util.Calendar.getInstance(tz);
                    int pctDay = Math.max(1, Math.min(99, Math.round(((nowC.get(java.util.Calendar.HOUR_OF_DAY) * 60 + nowC.get(java.util.Calendar.MINUTE)) / 1440f) * 100f)));
                    nhWxDayPctTv.setText(pctDay + "% day");
                }
            }
            mainHandler.postDelayed(this, 1000L);
        }
    };

    private String advanceOfflineGameCoverAsset() {
        try {
            android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            int idx = sp.getInt("game_cover_idx", 0);
            int next = (idx % 27) + 1;
            sp.edit().putInt("game_cover_idx", next).apply();
            nativeGameAssetPath = String.format(java.util.Locale.US, "asset://games/game_%02d.webp", next);
        } catch (Throwable ignored) {
            nativeGameAssetPath = "asset://games/game_01.webp";
        }
        return nativeGameAssetPath;
    }

    private String getOfflineGameCoverAsset() {
        if (nativeGameAssetPath == null) {
            return advanceOfflineGameCoverAsset();
        }
        return nativeGameAssetPath;
    }

    private void loadAssetImage(final String assetPath, final android.widget.ImageView target) {
        if (assetPath == null || assetPath.isEmpty() || target == null) return;
        String key = "asset://" + assetPath;
        android.graphics.Bitmap cached = nativeImgCache.get(key);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            target.setVisibility(View.VISIBLE);
            return;
        }
        try (java.io.InputStream is = getAssets().open(assetPath)) {
            android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeStream(is);
            if (bmp != null) {
                nativeImgCache.put(key, bmp);
                target.setImageBitmap(bmp);
                target.setVisibility(View.VISIBLE);
            }
        } catch (Throwable ignored) {}
    }

    private android.graphics.Bitmap cropShortsLandscapeIfNeeded(android.graphics.Bitmap bmp, android.widget.ImageView target) {
        if (bmp == null || target == null || target != nhShortsCoverIv) return bmp;
        int w = bmp.getWidth(), h = bmp.getHeight();
        if (w > h && h > 40) {
            int side = Math.min(w, Math.round(h * 0.56f));
            if (side >= 40) {
                int x = Math.max(0, (w - side) / 2);
                int y = Math.max(0, (h - side) / 2);
                try {
                    return android.graphics.Bitmap.createBitmap(bmp, x, y, side, side);
                } catch (Throwable ignored) {}
            }
        }
        return bmp;
    }

    private void loadImageAsync(final String url, final android.widget.ImageView target) {
        if (url != null && url.startsWith("asset://")) {
            loadAssetImage(url.substring(8), target);
            return;
        }
        if (url == null || url.isEmpty() || target == null) return;
        android.graphics.Bitmap cached = nativeImgCache.get(url);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cropShortsLandscapeIfNeeded(cached, target));
            target.setVisibility(View.VISIBLE);
            return;
        }
        ExecutorService pool = (imageExecutor != null && !imageExecutor.isShutdown()) ? imageExecutor : suggestionExecutor;
        if (pool == null || pool.isShutdown()) return;
        pool.execute(() -> {
            try {
                // 1. Check permanent disk cache first (instant & works offline!)
                File cacheFile = getImgDiskCacheFile(url);
                if (cacheFile.exists() && cacheFile.length() > 64) {
                    android.graphics.Bitmap diskBmp = android.graphics.BitmapFactory.decodeFile(cacheFile.getAbsolutePath());
                    if (diskBmp != null) {
                        nativeImgCache.put(url, diskBmp);
                        final android.graphics.Bitmap showDisk = cropShortsLandscapeIfNeeded(diskBmp, target);
                        runOnUiThread(() -> {
                            target.setImageBitmap(showDisk);
                            target.setVisibility(View.VISIBLE);
                        });
                        return;
                    }
                }
                // 2. Download once and save to disk + RAM cache
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                conn.setInstanceFollowRedirects(true);
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36");
                conn.setRequestProperty("Accept", "image/jpeg,image/png,image/webp,*/*");
                try (java.io.InputStream is = conn.getInputStream()) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int r;
                    while ((r = is.read(buf)) != -1) baos.write(buf, 0, r);
                    byte[] bytes = baos.toByteArray();
                    android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    boolean isYtTinyPlaceholder = (bmp != null && url.contains("ytimg.com")
                        && (url.endsWith("/maxresdefault.jpg") || url.endsWith("/hq720.jpg") || url.endsWith("/sddefault.jpg"))
                        && bmp.getWidth() <= 130 && bmp.getHeight() <= 100);
                    if (bmp != null && !isYtTinyPlaceholder) {
                        nativeImgCache.put(url, bmp);
                        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(cacheFile)) {
                            fos.write(bytes);
                        } catch (Throwable ignored) {}
                        final android.graphics.Bitmap showBmp = cropShortsLandscapeIfNeeded(bmp, target);
                        runOnUiThread(() -> {
                            target.setImageBitmap(showBmp);
                            target.setVisibility(View.VISIBLE);
                        });
                    } else if (isYtTinyPlaceholder) {
                        throw new java.io.IOException("YT 120x90 placeholder");
                    }
                } finally {
                    conn.disconnect();
                }
            } catch (Throwable ignored) {
                String nextFb = null;
                if (url.endsWith("/maxresdefault.jpg")) nextFb = url.replace("/maxresdefault.jpg", "/hq720.jpg");
                else if (url.endsWith("/oardefault.jpg")) nextFb = url.replace("/oardefault.jpg", "/hq720.jpg");
                else if (url.endsWith("/hq720.jpg")) nextFb = url.replace("/hq720.jpg", "/mqdefault.jpg");
                if (nextFb != null) {
                    final String fbUrl = nextFb;
                    runOnUiThread(() -> loadImageAsync(fbUrl, target));
                }
            }
        });
    }

    private void loadNewsPhotoWithFallback(final String imgUrl, final String articleUrl, final android.widget.ImageView target) {
        if (target == null) return;
        if (imgUrl != null && !imgUrl.isEmpty()) {
            loadImageAsync(imgUrl, target);
            return;
        }
        if (articleUrl == null || !articleUrl.startsWith("http")) return;
        ExecutorService pool = (imageExecutor != null && !imageExecutor.isShutdown()) ? imageExecutor : suggestionExecutor;
        if (pool == null || pool.isShutdown()) return;
        pool.execute(() -> {
            try {
                String html = httpGetText(articleUrl, 4500);
                String og = "";
                Matcher m1 = Pattern.compile("<meta[^>]+(?:property|name)=[\"'](?:og:image|twitter:image)[\"'][^>]+content=[\"'](https?://[^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
                if (m1.find()) og = m1.group(1).trim();
                if (og.isEmpty()) {
                    Matcher m2 = Pattern.compile("<meta[^>]+content=[\"'](https?://[^\"']+)[\"'][^>]+(?:property|name)=[\"'](?:og:image|twitter:image)[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
                    if (m2.find()) og = m2.group(1).trim();
                }
                if (!og.isEmpty()) {
                    final String fOg = og.replace("&amp;", "&");
                    runOnUiThread(() -> loadImageAsync(fOg, target));
                }
            } catch (Throwable ignored) {}
        });
    }

    private void ensureNativeHomeScreen() {
        if (nativeHomeHost != null || rootLayout == null) return;

        nativeHomeHost = new android.widget.ScrollView(this);
        nativeHomeHost.setVerticalScrollBarEnabled(false);
        nativeHomeHost.setFillViewport(true);

        nativeHomeCol = new android.widget.LinearLayout(this);
        nativeHomeCol.setOrientation(android.widget.LinearLayout.VERTICAL);
        int initTop = statusInsetPx > 0 ? statusInsetPx : dpToPx(34);
        nativeHomeCol.setPadding(dpToPx(14), initTop + dpToPx(12), dpToPx(14), Math.max(dpToPx(150), navInsetPx + dpToPx(140)));

        // 0. CHROME HOME SECTION (shown when Home Layout == "chrome")
        nhChromeSection = buildChromeHomeSection();
        addHomeBlock(nhChromeSection, 14);

        // 1. Top Floating Liquid Glass Header Pill (Avatar + Greeting + Smart Browser + Green Shield + Wallpaper)
        android.widget.LinearLayout hdr = new android.widget.LinearLayout(this);
        nhSmartHeaderPill = hdr;
        hdr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        hdr.setGravity(android.view.Gravity.CENTER_VERTICAL);
        hdr.setTag("nhHeaderPill");
        hdr.setPadding(dpToPx(10), dpToPx(9), dpToPx(12), dpToPx(9));
        if (Build.VERSION.SDK_INT >= 21) hdr.setElevation(0f);

        initActiveCountryFromPrefs();
        FrameLayout flagBtn = new FrameLayout(this);
        flagBtn.setTag("nhAccentBg");
        flagBtn.setBackground(makeRoundBg(Color.parseColor("#4C4ACA"), 99, 0, 0));
        if (Build.VERSION.SDK_INT >= 21) {
            flagBtn.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            flagBtn.setClipToOutline(true);
        }
        nhHeaderFlagEmojiTv = new TextView(this);
        nhHeaderFlagEmojiTv.setTextSize(18f);
        nhHeaderFlagEmojiTv.setGravity(android.view.Gravity.CENTER);
        flagBtn.addView(nhHeaderFlagEmojiTv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        nhHeaderFlagIv = new android.widget.ImageView(this);
        nhHeaderFlagIv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        nhHeaderFlagIv.setVisibility(View.GONE);
        flagBtn.addView(nhHeaderFlagIv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        updateHeaderCountryFlag();
        flagBtn.setOnClickListener(v -> openNativeCountryPickerDialog());
        android.widget.LinearLayout.LayoutParams avLp = new android.widget.LinearLayout.LayoutParams(dpToPx(36), dpToPx(36));
        avLp.rightMargin = dpToPx(11);
        hdr.addView(flagBtn, avLp);

        android.widget.LinearLayout titleCol = new android.widget.LinearLayout(this);
        titleCol.setOrientation(android.widget.LinearLayout.VERTICAL);
        nhGreetTv = new TextView(this);
        nhGreetTv.setText(getNativeGreeting());
        nhGreetTv.setTextSize(11.5f);
        nhGreetTv.setTag("nhInk2");
        TextView brandTv = new TextView(this);
        brandTv.setText("Smart Browser");
        brandTv.setTextSize(15f);
        brandTv.setTypeface(null, android.graphics.Typeface.BOLD);
        brandTv.setTag("nhInk1");
        titleCol.addView(nhGreetTv);
        titleCol.addView(brandTv);
        hdr.addView(titleCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Green Shield Check + count
        android.widget.LinearLayout shPill = new android.widget.LinearLayout(this);
        shPill.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        shPill.setGravity(android.view.Gravity.CENTER_VERTICAL);
        shPill.setPadding(dpToPx(8), dpToPx(5), dpToPx(8), dpToPx(5));
        NativeLineIconView shIco = new NativeLineIconView(this, "shield_check", Color.parseColor("#16A34A"), 1.8f);
        android.widget.LinearLayout.LayoutParams sLp = new android.widget.LinearLayout.LayoutParams(dpToPx(18), dpToPx(18));
        sLp.rightMargin = dpToPx(6);
        shPill.addView(shIco, sLp);
        nhShieldCntTv = new TextView(this);
        nhShieldCntTv.setText("0");
        nhShieldCntTv.setTextSize(13f);
        nhShieldCntTv.setTypeface(null, android.graphics.Typeface.BOLD);
        nhShieldCntTv.setTag("nhInk1");
        shPill.addView(nhShieldCntTv);
        shPill.setOnClickListener(v -> emitToolbarAction("menu", ""));
        android.widget.LinearLayout.LayoutParams spLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spLp.rightMargin = dpToPx(10);
        hdr.addView(shPill, spLp);

        // 2 Circular Frosted Action Buttons matching 14717.jpg (Sparkle = Change Wallpaper, Contrast = Day/Night)
        FrameLayout wpCycleBtn = makeIconBox("sparkle", Color.parseColor("#1E293B"), Color.argb(235, 255, 255, 255), 34, 17, 99);
        wpCycleBtn.setTag("nhHdrCircleBtn");
        if (wpCycleBtn.getChildCount() > 0) wpCycleBtn.getChildAt(0).setTag("nhIconInk");
        wpCycleBtn.setOnClickListener(v -> {
            String nxt = getNextNativeWallpaperId(nativeActiveWpId);
            applyNativeWallpaper(nxt, true);
            emitSheetAction("selectWallpaper", nxt);
            android.widget.Toast.makeText(MainActivity.this, "Wallpaper: " + getNativeWallpaperName(nxt), android.widget.Toast.LENGTH_SHORT).show();
        });
        wpCycleBtn.setOnLongClickListener(v -> { emitSheetAction("openWallpaper", ""); return true; });
        android.widget.LinearLayout.LayoutParams wcLp = new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(34));
        wcLp.rightMargin = dpToPx(7);
        hdr.addView(wpCycleBtn, wcLp);

        FrameLayout modeBtn = makeIconBox("contrast_half", Color.parseColor("#1E293B"), Color.argb(235, 255, 255, 255), 34, 16, 99);
        modeBtn.setTag("nhHdrCircleBtn");
        if (modeBtn.getChildCount() > 0) modeBtn.getChildAt(0).setTag("nhIconInk");
        modeBtn.setOnClickListener(v -> {
            String nextMode = nativeToolbarDark ? "light" : "dark";
            nativeToolbarDark = !nativeToolbarDark;
            emitSheetAction("setThemeMode", nextMode);
            styleNativeHomeScreen();
            styleNativeToolbar();
        });
        hdr.addView(modeBtn, new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(34)));

        addHomeBlock(hdr, 14);

        // 2. QUICK PAGES Card (Exact v25 11:02 Airy Frosted Glass Style + 48dp Frosted Tiles + View All)
        android.widget.LinearLayout qpCard = new android.widget.LinearLayout(this);
        nhSmartQpCard = qpCard;
        qpCard.setOrientation(android.widget.LinearLayout.VERTICAL);
        qpCard.setTag("nhGlassCard");
        qpCard.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(18));
        if (Build.VERSION.SDK_INT >= 21) qpCard.setElevation(0f);

        android.widget.LinearLayout qpHead = new android.widget.LinearLayout(this);
        qpHead.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        qpHead.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView qpKicker = new TextView(this);
        qpKicker.setText("QUICK PAGES");
        qpKicker.setTextSize(11f);
        qpKicker.setTypeface(null, android.graphics.Typeface.BOLD);
        if (Build.VERSION.SDK_INT >= 21) qpKicker.setLetterSpacing(0.06f);
        qpKicker.setTag("nhInk2");
        qpHead.addView(qpKicker, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        nhQpViewAllTv = new TextView(this);
        nhQpViewAllTv.setText("View All");
        nhQpViewAllTv.setTag("nhAccentTxt");
        nhQpViewAllTv.setTextColor(Color.parseColor("#4C4ACA"));
        nhQpViewAllTv.setTextSize(12.2f);
        nhQpViewAllTv.setTypeface(null, android.graphics.Typeface.BOLD);
        nhQpViewAllTv.setPadding(dpToPx(14), dpToPx(8), dpToPx(4), dpToPx(8));
        nhQpViewAllTv.setOnClickListener(v -> openNativeQuickPagesDialog());
        nhQpViewAllTv.setVisibility("IN".equals(activeCountryCode) ? View.VISIBLE : View.GONE);
        qpHead.addView(nhQpViewAllTv);
        android.widget.LinearLayout.LayoutParams qhLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qhLp.bottomMargin = dpToPx(16);
        qpCard.addView(qpHead, qhLp);

        android.widget.HorizontalScrollView qpHsv = new android.widget.HorizontalScrollView(this);
        qpHsv.setHorizontalScrollBarEnabled(false);
        nhQpRow = new android.widget.LinearLayout(this);
        nhQpRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        nhQpRow.setPadding(dpToPx(2), dpToPx(2), dpToPx(2), dpToPx(4));
        rebuildNativeQuickPagesRow();
        qpHsv.addView(nhQpRow);
        qpCard.addView(qpHsv);
        addHomeBlock(qpCard, 14);

        // 3. Quick Action Pills (Shorts, Markets, Weather, Scores) with Crisp Colored Vector Icons
        android.widget.HorizontalScrollView pillHsv = new android.widget.HorizontalScrollView(this);
        nhSmartPillHsv = pillHsv;
        pillHsv.setHorizontalScrollBarEnabled(false);
        android.widget.LinearLayout pillRow = new android.widget.LinearLayout(this);
        pillRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        pillRow.setPadding(dpToPx(1), dpToPx(2), dpToPx(1), dpToPx(4));
        String[][] pills = new String[][]{
            {"currency",    "#0EA5E9", "Currency","https://www.google.com/search?q=currency+converter"},
            {"trend_up",    "#10B981", "Markets", "https://www.google.com/finance"},
            {"sun",         "#0EA5E9", "Weather", "https://www.google.com/search?q=weather"},
            {"scores_plus", "#7C3AED", "Scores",  "https://m.cricbuzz.com/"}
        };
        for (int i = 0; i < pills.length; i++) {
            final String icoK = pills[i][0];
            final String icoC = pills[i][1];
            final String txt  = pills[i][2];
            final String u    = pills[i][3];

            android.widget.LinearLayout p = new android.widget.LinearLayout(this);
            p.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            p.setGravity(android.view.Gravity.CENTER_VERTICAL);
            p.setTag("nhPill");
            p.setPadding(dpToPx(13), dpToPx(8), dpToPx(14), dpToPx(8));
            if (Build.VERSION.SDK_INT >= 21) p.setElevation(0f);

            NativeLineIconView iv = new NativeLineIconView(this, icoK, Color.parseColor(icoC), 1.65f);
            android.widget.LinearLayout.LayoutParams ivLp = new android.widget.LinearLayout.LayoutParams(dpToPx(15), dpToPx(15));
            ivLp.rightMargin = dpToPx(6);
            p.addView(iv, ivLp);

            TextView tv = new TextView(this);
            tv.setText(txt);
            tv.setTextSize(12.2f);
            tv.setTag("nhInk1");
            p.addView(tv);

            p.setOnClickListener(v -> emitToolbarAction("navigate", u));
            android.widget.LinearLayout.LayoutParams plp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) plp.leftMargin = dpToPx(8);
            pillRow.addView(p, plp);
        }
        pillHsv.addView(pillRow);
        addHomeBlock(pillHsv, 12);

        // 4. EMBEDDED ADMOB NATIVE AD SLOT (Directly inside ScrollView -> true 120Hz native scroll, NEVER hides!)
        nativeHomeAdSlot = new FrameLayout(this);
        android.widget.LinearLayout adFb = new android.widget.LinearLayout(this);
        adFb.setOrientation(android.widget.LinearLayout.VERTICAL);
        adFb.setGravity(android.view.Gravity.CENTER);
        adFb.setTag("nhGlassCard");
        adFb.setBackground(makeRoundBg(Color.argb(174, 255, 255, 255), 20, Color.argb(230, 255, 255, 255), 1));
        adFb.setPadding(dpToPx(16), dpToPx(24), dpToPx(16), dpToPx(24));
        android.widget.ProgressBar adSpin = new android.widget.ProgressBar(this);
        adFb.addView(adSpin, new android.widget.LinearLayout.LayoutParams(dpToPx(26), dpToPx(26)));
        TextView fbT1 = new TextView(this);
        fbT1.setText("Sponsored");
        fbT1.setTag("nhInk2");
        fbT1.setTextSize(12.5f);
        fbT1.setPadding(0, dpToPx(8), 0, 0);
        adFb.addView(fbT1);
        adFb.setClickable(false);
        adFb.setFocusable(false);
        nativeHomeAdFallback = adFb;
        nativeHomeAdSlot.addView(adFb, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(220)));
        mainHandler.postDelayed(() -> {
            if (!smartAdLoaded && nativeHomeAdSlot != null) {
                nativeHomeAdSlot.setVisibility(View.GONE);
            }
        }, 3500L);

        // If AdMob already loaded before Native Home mounted, move it straight in!
        if (smartNativeAdView != null) {
            if (smartNativeAdView.getParent() instanceof ViewGroup) {
                ((ViewGroup) smartNativeAdView.getParent()).removeView(smartNativeAdView);
            }
            nativeHomeAdFallback.setVisibility(View.GONE);
            int mediaDp0 = Math.max(165, Math.min(220, Math.round(350f / smartMediaAspectRatio)));
            smartNativeAdView.setVisibility(View.VISIBLE);
            smartNativeAdView.setTranslationX(0f);
            smartNativeAdView.setTranslationY(0f);
            if (Build.VERSION.SDK_INT >= 18) smartNativeAdView.setClipBounds(null);
            nativeHomeAdSlot.addView(smartNativeAdView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(mediaDp0 + 66)));
        }
        addHomeBlock(nativeHomeAdSlot, 16);

        // 5. "Your Day" — 6 Rich Automatic Live Cards Carousel (Time+Weather first, Live Cricket second, matching screenshot!)
        android.widget.LinearLayout ydHead = new android.widget.LinearLayout(this);
        ydHead.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        ydHead.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView ydTitle = new TextView(this);
        ydTitle.setText("Your Day");
        ydTitle.setTextSize(19.5f); ydTitle.setTypeface(null, android.graphics.Typeface.BOLD); ydTitle.setTag("nhInk1");
        ydHead.addView(ydTitle, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView ydCust = new TextView(this);
        ydCust.setText("Customize");
        ydCust.setTag("nhAccentTxt");
        ydCust.setTextColor(Color.parseColor("#4C4ACA")); ydCust.setTextSize(13f); ydCust.setTypeface(null, android.graphics.Typeface.BOLD);
        ydCust.setPadding(dpToPx(14), dpToPx(8), dpToPx(4), dpToPx(8));
        ydCust.setOnClickListener(v -> emitSheetAction("openYourDay", ""));
        ydHead.addView(ydCust);
        nhYdHeadView = ydHead;
        addHomeBlock(ydHead, 10);

        android.widget.HorizontalScrollView ydHsv = new android.widget.HorizontalScrollView(this);
        nhYdHsvView = ydHsv;
        ydHsv.setHorizontalScrollBarEnabled(false);
        android.widget.LinearLayout ydRow = new android.widget.LinearLayout(this);
        ydRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        ydRow.setPadding(0, dpToPx(2), 0, dpToPx(4));

        // Card 1: Rich Time & Weather Card (Purple-Indigo gradient matching screenshot!)
        nhTimeCard = buildNativeTimeWeatherCard();
        ydRow.addView(nhTimeCard, dayCardLp(false));

        // Card 2: Clean Sportskeeda-Style 2-Row Auto-Rotating Cricket Scoreboard Card!
        nhCricCard = buildNativeSportskeedaCricketCard();
        ydRow.addView(nhCricCard, dayCardLp(true));

        // Card 3: Authentic White Liquid Glass Live Market Card (with IN / US Toggle!)
        nhMktCard = buildNativeMarketCard();
        ydRow.addView(nhMktCard, dayCardLp(true));

        // Card 4: Today Festival
        TextView[] outF = new TextView[4];
        nhFestCard = makeNativeDayCard("Today Festival", "Today", "Calendar", "Festivals & Special Days", "View Calendar", "#B45309", "#EA580C",
            "https://www.timeanddate.com/holidays/", outF);
        nhFestTitleTv = outF[0]; nhFestSubTv = outF[1]; nhFestBadgeTv = outF[2]; nhFestFooterTv = outF[3];
        ydRow.addView(nhFestCard, dayCardLp(true));

        // Card 5: This Day (Country-aware: Hindi for IN, English for Global/Others)
        TextView[] outH = new TextView[4];
        nhThisDayCard = makeNativeDayCard("On This Day", "History", "Today in History", "Notable historical event", "Read more", "#581C87", "#7E22CE",
            "https://en.wikipedia.org/wiki/Portal:Current_events", outH);
        nhThisDayTitleTv = outH[0]; nhThisDayYearTv = outH[1]; nhThisDayBadgeTv = outH[2]; nhThisDayFooterTv = outH[3];
        ydRow.addView(nhThisDayCard, dayCardLp(true));

        // Card 6: Silver & Gold
        TextView[] outG = new TextView[4];
        nhGoldCard = makeNativeDayCard("Silver & Gold", "Live", "24K Gold · Loading…", "Silver · Loading…", "Check Live Rates", "#713F12", "#CA8A04",
            "https://www.goodreturns.in/gold-rates/", outG);
        nhGoldTv = outG[0]; nhSilverTv = outG[1]; nhGoldBadgeTv = outG[2]; nhGoldFooterTv = outG[3];
        ydRow.addView(nhGoldCard, dayCardLp(true));

        ydHsv.addView(ydRow);
        addHomeBlock(ydHsv, 14);

        // 6. Unified White Glass News, Trending & Watch Hub Card (Exact match to screenshots 2 & 3!)
        android.widget.LinearLayout hub = new android.widget.LinearLayout(this);
        hub.setOrientation(android.widget.LinearLayout.VERTICAL);
        hub.setTag("nhHubCard");
        nhHubView = hub;
        hub.setPadding(dpToPx(15), dpToPx(15), dpToPx(15), dpToPx(16));
        if (Build.VERSION.SDK_INT >= 21) hub.setElevation(dpToPx(3));

        // Dynamic Left-Right Scrollable Category Pills (For You + Active Interests Only + ✦ Interests)
        android.widget.HorizontalScrollView catHsv = new android.widget.HorizontalScrollView(this);
        catHsv.setHorizontalScrollBarEnabled(false);
        nhCatRow = new android.widget.LinearLayout(this);
        nhCatRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        nhSyncCats = this::rebuildHomeCategoryPills;
        rebuildHomeCategoryPills();
        catHsv.addView(nhCatRow);
        android.widget.LinearLayout.LayoutParams chLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chLp.bottomMargin = dpToPx(16);
        hub.addView(catHsv, chLp);

        // TRENDING Header
        android.widget.LinearLayout trHdr = new android.widget.LinearLayout(this);
        trHdr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        trHdr.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView trK = new TextView(this);
        trK.setText("TRENDING"); trK.setTextSize(11.5f); trK.setTypeface(null, android.graphics.Typeface.BOLD);
        if (Build.VERSION.SDK_INT >= 21) trK.setLetterSpacing(0.06f);
        trK.setTag("nhInk2");
        trHdr.addView(trK, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        // Clean header (no 'Live' text)
        android.widget.LinearLayout.LayoutParams thLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        thLp.bottomMargin = dpToPx(10);
        nhTrHdrView = trHdr;
        hub.addView(trHdr, thLp);

        // Trending Horizontal Row (2.58 cards per screen, CLEAN photos with ZERO text/badge overlay!)
        android.widget.HorizontalScrollView trHsv = new android.widget.HorizontalScrollView(this);
        nhTrHsvView = trHsv;
        trHsv.setHorizontalScrollBarEnabled(false);
        nhTrendRow = new android.widget.LinearLayout(this);
        nhTrendRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        trHsv.addView(nhTrendRow);
        android.widget.LinearLayout.LayoutParams trLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.bottomMargin = dpToPx(18);
        hub.addView(trHsv, trLp);
        populateDefaultNativeTrending();

        // READ / Top Headlines Header
        android.widget.LinearLayout rdHdr = new android.widget.LinearLayout(this);
        rdHdr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        rdHdr.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView rdK = new TextView(this);
        rdK.setText("READ"); rdK.setTextSize(11.5f); rdK.setTypeface(null, android.graphics.Typeface.BOLD);
        if (Build.VERSION.SDK_INT >= 21) rdK.setLetterSpacing(0.06f);
        rdK.setTag("nhInk2");
        rdHdr.addView(rdK, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView rdAll = new TextView(this);
        rdAll.setTag("nhAccentTxt");
        rdAll.setText("Top Headlines"); rdAll.setTextColor(Color.parseColor("#4C4ACA")); rdAll.setTextSize(12f); rdAll.setTypeface(null, android.graphics.Typeface.BOLD);
        rdAll.setPadding(dpToPx(14), dpToPx(8), dpToPx(4), dpToPx(8));
        rdAll.setOnClickListener(v -> openNativeReadHubDialog());
        rdHdr.addView(rdAll);
        android.widget.LinearLayout.LayoutParams rhLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rhLp.bottomMargin = dpToPx(6);
        nhRdHdrView = rdHdr;
        hub.addView(rdHdr, rhLp);

        nhNewsList = new android.widget.LinearLayout(this);
        nhNewsList.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.widget.LinearLayout.LayoutParams nlLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlLp.bottomMargin = dpToPx(18);
        hub.addView(nhNewsList, nlLp);

        // WATCH Section (Matches screenshot 3!)
        android.widget.LinearLayout wtHdr = new android.widget.LinearLayout(this);
        wtHdr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        wtHdr.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView wtK = new TextView(this);
        wtK.setText("WATCH"); wtK.setTextSize(11.5f); wtK.setTypeface(null, android.graphics.Typeface.BOLD);
        if (Build.VERSION.SDK_INT >= 21) wtK.setLetterSpacing(0.06f);
        wtK.setTag("nhInk2");
        wtHdr.addView(wtK, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView wtAll = new TextView(this);
        wtAll.setTag("nhAccentTxt");
        wtAll.setText("View All"); wtAll.setTextColor(Color.parseColor("#4C4ACA")); wtAll.setTextSize(12f); wtAll.setTypeface(null, android.graphics.Typeface.BOLD);
        wtAll.setPadding(dpToPx(14), dpToPx(8), dpToPx(4), dpToPx(8));
        wtAll.setOnClickListener(v -> openNativeWatchHubDialog());
        wtHdr.addView(wtAll);
        android.widget.LinearLayout.LayoutParams whLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        whLp.bottomMargin = dpToPx(10);
        nhWtHdrView = wtHdr;
        hub.addView(wtHdr, whLp);

        android.widget.HorizontalScrollView wtHsv = new android.widget.HorizontalScrollView(this);
        nhWtHsvView = wtHsv;
        wtHsv.setHorizontalScrollBarEnabled(false);
        nhWatchRow = new android.widget.LinearLayout(this);
        nhWatchRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        wtHsv.addView(nhWatchRow);
        hub.addView(wtHsv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        renderHomeWatchCarousel(null);

        addHomeBlock(hub, 12);

        nativeHomeHost.setBackgroundColor(Color.TRANSPARENT);
        nativeHomeHost.addView(nativeHomeCol, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        nativeHomeRoot = new FrameLayout(this);
        nativeHomeBgImg = new android.widget.ImageView(this);
        nativeHomeBgImg.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        nativeHomeBgImg.setVisibility(View.GONE);
        nativeHomeRoot.addView(nativeHomeBgImg, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        nativeHomeBlurOverlay = new View(this);
        nativeHomeBlurOverlay.setVisibility(View.GONE);
        nativeHomeRoot.addView(nativeHomeBlurOverlay, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        nativeHomeRoot.addView(nativeHomeHost, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        applyHomeSectionVisibility();
        mountCountryLoadingOverlay();
        maybeShowFirstTimeCountryOnboarding();

        // Load saved Native Wallpaper preference
        try {
            android.content.SharedPreferences wpSp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            nativeActiveWpId = wpSp.getString("wp_id", "art_html_glass");
            nativeWpAutoMode = wpSp.getString("wp_auto", "off");
            nativeNetWpBatch = wpSp.getInt("wp_batch", 0);
            nativeWpBlurMode = wpSp.getString("wp_blur", "off");
            nhNewsEn = wpSp.getBoolean("news_en", true);
            nhNewsHi = wpSp.getBoolean("news_hi", true);
            if ("every_open".equals(nativeWpAutoMode)) {
                nativeActiveWpId = getNextNativeWallpaperId(nativeActiveWpId);
                wpSp.edit().putString("wp_id", nativeActiveWpId).apply();
            }
        } catch (Throwable ignored) {}

        rootLayout.addView(nativeHomeRoot, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Restore cached Weather, Market, Your Day, Trending + Watch instantly (0ms offline-safe!)
        try {
            android.content.SharedPreferences csp = getSharedPreferences("smart_native_cache", MODE_PRIVATE);
            String cTz = csp.getString("wx_tz", "");
            if (cTz != null && !cTz.isEmpty()) liveIpTimezoneId = cTz;
            String cCity = csp.getString("wx_city", "");
            int cTemp = csp.getInt("wx_temp", Integer.MIN_VALUE);
            int cHi   = csp.getInt("wx_hi", Integer.MIN_VALUE);
            int cLo   = csp.getInt("wx_lo", Integer.MIN_VALUE);
            int cCode = csp.getInt("wx_code", 0);
            if (!cCity.isEmpty() && nhWxCityTv != null) nhWxCityTv.setText(cCity);
            if (cTemp != Integer.MIN_VALUE && nhWxTv != null) nhWxTv.setText(cTemp + "°");
            if (nhWxCondTv != null && !cCity.isEmpty()) nhWxCondTv.setText(weatherCodeLabel(cCode));
            if (cHi != Integer.MIN_VALUE && cLo != Integer.MIN_VALUE && nhWxHiLoTv != null) nhWxHiLoTv.setText("H:" + cHi + "° · L:" + cLo + "°");

            double cNifty = Double.longBitsToDouble(csp.getLong("mkt_nifty", 0L));
            double cSensex = Double.longBitsToDouble(csp.getLong("mkt_sensex", 0L));
            double cSp500 = Double.longBitsToDouble(csp.getLong("mkt_sp500", 0L));
            double cNasdaq = Double.longBitsToDouble(csp.getLong("mkt_nasdaq", 0L));
            if (cNifty > 0) nhMktNifty = cNifty;
            if (cSensex > 0) nhMktSensex = cSensex;
            if (cSp500 > 0) nhMktSp500 = cSp500;
            if (cNasdaq > 0) nhMktNasdaq = cNasdaq;
            if (cNifty > 0 || cSensex > 0) renderNativeMarketValues();

            String cachedYd = csp.getString("yourday_json", "");
            if (cachedYd != null && cachedYd.length() > 20) updateNativeHomeYourDay(cachedYd);

            String cachedTr = csp.getString("trending_json", "");
            if (cachedTr != null && cachedTr.length() > 20) updateNativeHomeTrending(cachedTr);
        } catch (Throwable ignored) {}
        mainHandler.removeCallbacks(gameCoverTicker);
        mainHandler.postDelayed(gameCoverTicker, 12000L);

        // Kick off live Native data fetches (Weather, Markets, Your Day Auto Cards, Trending Photos, News)
        loadNativeHomeWeather();
        loadNativeHomeMarkets();
        loadNativeHomeNews("foryou");
        if (suggestionExecutor != null) {
            suggestionExecutor.execute(() -> {
                try {
                    new LumenBridge().fetchYourDayAutoData();
                    new LumenBridge().fetchTrendingGallery();
                } catch (Throwable ignored) {}
            });
        }
    }

    private android.widget.LinearLayout buildNativeTimeWeatherCard() {
        android.widget.LinearLayout card = new android.widget.LinearLayout(this);
        card.setOrientation(android.widget.LinearLayout.VERTICAL);
        card.setTag("nhDayGlassCard");
        card.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
        if (Build.VERSION.SDK_INT >= 21) card.setElevation(dpToPx(3));

        // Top row: Soft tinted City pill + % day pill (Live Market Glass Style!)
        android.widget.LinearLayout top = new android.widget.LinearLayout(this);
        top.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        top.setGravity(android.view.Gravity.CENTER_VERTICAL);

        nhWxCityTv = new TextView(this);
        nhWxCityTv.setText("Local Weather");
        nhWxCityTv.setTextColor(Color.parseColor("#0284C7"));
        nhWxCityTv.setTextSize(11f);
        nhWxCityTv.setTypeface(null, android.graphics.Typeface.BOLD);
        nhWxCityTv.setBackground(makeRoundBg(Color.argb(30, 14, 165, 233), 99, 0, 0));
        nhWxCityTv.setPadding(dpToPx(10), dpToPx(3), dpToPx(10), dpToPx(3));
        top.addView(nhWxCityTv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        top.addView(new View(this), new android.widget.LinearLayout.LayoutParams(0, 1, 1f));

        java.util.Calendar nowC = java.util.Calendar.getInstance();
        int pctDay = Math.max(1, Math.min(99, Math.round(((nowC.get(java.util.Calendar.HOUR_OF_DAY) * 60 + nowC.get(java.util.Calendar.MINUTE)) / 1440f) * 100f)));
        nhWxDayPctTv = new TextView(this);
        nhWxDayPctTv.setText(pctDay + "% day");
        nhWxDayPctTv.setTextColor(Color.parseColor("#4F46E5"));
        nhWxDayPctTv.setTextSize(11f);
        nhWxDayPctTv.setTypeface(null, android.graphics.Typeface.BOLD);
        nhWxDayPctTv.setBackground(makeRoundBg(Color.argb(26, 79, 70, 229), 99, 0, 0));
        nhWxDayPctTv.setPadding(dpToPx(9), dpToPx(3), dpToPx(9), dpToPx(3));
        top.addView(nhWxDayPctTv);
        card.addView(top);

        // Middle row: Time + Date + Condition on left, Sun + Temp Glass Pod on right
        android.widget.LinearLayout mid = new android.widget.LinearLayout(this);
        mid.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        mid.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.widget.LinearLayout.LayoutParams midLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        midLp.topMargin = dpToPx(6);
        midLp.bottomMargin = dpToPx(6);

        android.widget.LinearLayout leftCol = new android.widget.LinearLayout(this);
        leftCol.setOrientation(android.widget.LinearLayout.VERTICAL);

        android.widget.LinearLayout timeRow = new android.widget.LinearLayout(this);
        timeRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        timeRow.setGravity(android.view.Gravity.BOTTOM);

        java.util.Date nowD = new java.util.Date();
        String timeStr = new java.text.SimpleDateFormat("h:mm:ss", java.util.Locale.US).format(nowD);
        String amPmStr = new java.text.SimpleDateFormat("a", java.util.Locale.US).format(nowD);
        String dateStr = new java.text.SimpleDateFormat("EEEE, d MMM", java.util.Locale.US).format(nowD);

        nhTimeTv = new TextView(this);
        nhTimeTv.setText(timeStr);
        nhTimeTv.setTag("nhInk1");
        nhTimeTv.setTextSize(21.5f);
        if (Build.VERSION.SDK_INT >= 21) nhTimeTv.setFontFeatureSettings("tnum");
        nhTimeTv.setTypeface(null, android.graphics.Typeface.BOLD);
        timeRow.addView(nhTimeTv);

        nhAmPmTv = new TextView(this);
        nhAmPmTv.setText(" " + amPmStr);
        nhAmPmTv.setTag("nhInk2");
        nhAmPmTv.setTextSize(12.5f);
        nhAmPmTv.setTypeface(null, android.graphics.Typeface.BOLD);
        nhAmPmTv.setPadding(0, 0, 0, dpToPx(3));
        timeRow.addView(nhAmPmTv);
        leftCol.addView(timeRow);

        nhDateTv = new TextView(this);
        nhDateTv.setText(dateStr);
        nhDateTv.setTag("nhInk2");
        nhDateTv.setTextSize(12.2f);
        nhDateTv.setPadding(0, dpToPx(2), 0, 0);
        leftCol.addView(nhDateTv);

        mid.addView(leftCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        android.widget.LinearLayout wxBox = new android.widget.LinearLayout(this);
        wxBox.setOrientation(android.widget.LinearLayout.VERTICAL);
        wxBox.setGravity(android.view.Gravity.CENTER);
        wxBox.setBackground(makeRoundBg(Color.argb(30, 14, 165, 233), 14, Color.argb(48, 14, 165, 233), 1));
        wxBox.setPadding(dpToPx(8), dpToPx(6), dpToPx(8), dpToPx(6));

        NativeLineIconView sunIco = new NativeLineIconView(this, "sun_filled", Color.parseColor("#F59E0B"), 1.9f);
        wxBox.addView(sunIco, new android.widget.LinearLayout.LayoutParams(dpToPx(22), dpToPx(22)));

        nhWxTv = new TextView(this);
        nhWxTv.setText("--°");
        nhWxTv.setTag("nhInk1");
        nhWxTv.setTextSize(13.5f);
        nhWxTv.setTypeface(null, android.graphics.Typeface.BOLD);
        nhWxTv.setPadding(0, dpToPx(2), 0, 0);
        wxBox.addView(nhWxTv);

        mid.addView(wxBox, new android.widget.LinearLayout.LayoutParams(dpToPx(56), dpToPx(56)));
        card.addView(mid, midLp);

        View div = new View(this);
        div.setTag("nhDivider");
        div.setBackgroundColor(Color.argb(24, 15, 23, 42));
        android.widget.LinearLayout.LayoutParams divLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        divLp.bottomMargin = dpToPx(9);
        card.addView(div, divLp);

        android.widget.LinearLayout foot = new android.widget.LinearLayout(this);
        foot.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        foot.setGravity(android.view.Gravity.CENTER_VERTICAL);

        nhWxCondTv = new TextView(this);
        nhWxCondTv.setText("Clear Sky");
        nhWxCondTv.setTextColor(Color.parseColor("#4F46E5"));
        nhWxCondTv.setTag("nhAccentTxt");
        nhWxCondTv.setTextSize(12.2f);
        nhWxCondTv.setTypeface(null, android.graphics.Typeface.BOLD);
        foot.addView(nhWxCondTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        nhWxHiLoTv = new TextView(this);
        nhWxHiLoTv.setText("H:--° · L:--°");
        nhWxHiLoTv.setTag("nhInk2");
        nhWxHiLoTv.setTextSize(11.5f);
        nhWxHiLoTv.setTypeface(null, android.graphics.Typeface.BOLD);
        foot.addView(nhWxHiLoTv);
        card.addView(foot);

        card.setOnClickListener(v -> emitToolbarAction("navigate", "https://www.google.com/search?q=weather"));
        return card;
    }

    /** Exact Sportskeeda Featured Cricket Card Layout:
     *  Top: "1st Test · NZ vs AUS" (bold format + muted teams) + [Upcoming / Live / Result] pill
     *  Mid: Country Flag + Short Code + Date/Score (row 1), Country Flag + Short Code + Time/Score (row 2)
     *  Bot: "Venue: Perth Stadium" or live toss/result line
     *  Auto-rotates every 8 seconds across featured international matches. */
    private android.widget.LinearLayout buildNativeSportskeedaCricketCard() {
        android.widget.LinearLayout card = new android.widget.LinearLayout(this);
        card.setOrientation(android.widget.LinearLayout.VERTICAL);
        card.setTag("nhDayGlassCard");
        card.setPadding(dpToPx(15), dpToPx(13), dpToPx(15), dpToPx(13));
        if (Build.VERSION.SDK_INT >= 21) card.setElevation(dpToPx(3));

        // Top row: Match Header ("1st Test · NZ vs AUS") + Status Pill ("Upcoming" / "Live" / "Result")
        android.widget.LinearLayout top = new android.widget.LinearLayout(this);
        top.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        top.setGravity(android.view.Gravity.CENTER_VERTICAL);

        nhCricHdrTv = new TextView(this);
        nhCricHdrTv.setText("1st Test · NZ vs AUS");
        nhCricHdrTv.setTag("nhInk2");
        nhCricHdrTv.setTextSize(11.6f);
        nhCricHdrTv.setSingleLine(true); nhCricHdrTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        android.widget.LinearLayout.LayoutParams hLp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hLp.rightMargin = dpToPx(8);
        top.addView(nhCricHdrTv, hLp);

        nhCricCountPill = new TextView(this);
        nhCricCountPill.setText("Upcoming");
        nhCricCountPill.setTextColor(Color.parseColor("#2563EB"));
        nhCricCountPill.setTextSize(10.8f); nhCricCountPill.setTypeface(null, android.graphics.Typeface.BOLD);
        nhCricCountPill.setBackground(makeRoundBg(Color.argb(26, 37, 99, 235), 99, 0, 0));
        nhCricCountPill.setPadding(dpToPx(10), dpToPx(3), dpToPx(10), dpToPx(3));
        top.addView(nhCricCountPill);
        card.addView(top);

        // Middle: 2 Exact Sportskeeda Team Rows (Country Flag + Short Team Code + Right Date/Time or Score)
        android.widget.LinearLayout mid = new android.widget.LinearLayout(this);
        mid.setOrientation(android.widget.LinearLayout.VERTICAL);
        mid.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.widget.LinearLayout.LayoutParams mLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        mLp.topMargin = dpToPx(8); mLp.bottomMargin = dpToPx(8);

        android.widget.ImageView[] logos = new android.widget.ImageView[2];
        TextView[] r1 = addCricketTeamRow(mid, "AU", "#2563EB", "AUS", "Wed, Dec 9", false, logos, 0);
        nhCricT1Badge = r1[0]; nhCricT1Name = r1[1]; nhCricT1Score = r1[2]; nhCricT1Logo = logos[0];

        TextView[] r2 = addCricketTeamRow(mid, "NZ", "#059669", "NZ", "7:50 AM", true, logos, 1);
        nhCricT2Badge = r2[0]; nhCricT2Name = r2[1]; nhCricT2Score = r2[2]; nhCricT2Logo = logos[1];
        card.addView(mid, mLp);

        // Bottom: Exact Sportskeeda Venue / Toss / Result line
        nhCricStatusTv = new TextView(this);
        nhCricStatusTv.setText("Venue: Perth Stadium");
        nhCricStatusTv.setTag("nhInk2");
        nhCricStatusTv.setTextSize(11.6f);
        nhCricStatusTv.setSingleLine(true); nhCricStatusTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        card.addView(nhCricStatusTv);

        card.setOnClickListener(v -> emitToolbarAction("navigate", "https://www.sportskeeda.com/"));

        // Immediately hydrate from cached matches (or clean featured defaults) so flags & 8s rotation work right away
        hydrateInitialCricketMatches();
        return card;
    }

    private void hydrateInitialCricketMatches() {
        try {
            String cached = getSharedPreferences("smart_browser_prefs", MODE_PRIVATE).getString("nh_cricket_cache", "");
            if (cached != null && cached.startsWith("[")) {
                org.json.JSONArray arr = new org.json.JSONArray(cached);
                if (arr.length() > 0) {
                    nhCricketMatches.clear();
                    for (int i = 0; i < arr.length(); i++) {
                        org.json.JSONObject mo = arr.optJSONObject(i);
                        if (mo != null) {
                            nhCricketMatches.add(new String[]{
                                mo.optString("t1", "AUS"), mo.optString("s1", ""),
                                mo.optString("t2", "NZ"), mo.optString("s2", ""),
                                mo.optString("st", "Venue: Perth Stadium"), mo.optString("url", "https://www.sportskeeda.com/cricket"),
                                mo.optString("hdr", "1st Test · NZ vs AUS"), mo.optString("pill", "Upcoming"),
                                mo.optString("l1", ""), mo.optString("l2", "")
                            });
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        if (nhCricketMatches.isEmpty()) {
            nhCricketMatches.add(new String[]{
                "AUS", "Wed, Dec 9", "NZ", "7:50 AM",
                "Venue: Perth Stadium", "https://www.sportskeeda.com/cricket",
                "1st Test · NZ vs AUS", "Upcoming",
                "https://flagcdn.com/w80/au.png", "https://flagcdn.com/w80/nz.png"
            });
            nhCricketMatches.add(new String[]{
                "SA", "Mon, Dec 7", "BAN", "5:00 PM",
                "Venue: Newlands", "https://www.sportskeeda.com/cricket",
                "3rd ODI · BAN vs SA", "Upcoming",
                "https://flagcdn.com/w80/za.png", "https://flagcdn.com/w80/bd.png"
            });
        }
        nhCricketIdx = 0;
        bindCricketMatchAt(0);
        mainHandler.removeCallbacks(cricketTicker);
        if (nhCricketMatches.size() > 1) {
            mainHandler.postDelayed(cricketTicker, 8000L);
        }
        mainHandler.postDelayed(this::fetchSportskeedaFeaturedInHiddenWebView, 900L);
    }

    /** Loads https://www.sportskeeda.com/cricket in a lightweight 1px hidden WebView so its
     *  client-side JS renders the EXACT Featured match cards, extracts them from the DOM,
     *  caches them, updates the native cricket card, and immediately destroys the WebView. */
    private void fetchSportskeedaFeaturedInHiddenWebView() {
        if (isFinishing() || isDestroyed() || nhSkFetchInFlight) return;
        nhSkFetchInFlight = true;
        try {
            destroyHiddenSkWebView();
            final WebView wv = new WebView(this);
            nhSkHiddenWebView = wv;
            WebSettings ws = wv.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setDomStorageEnabled(true);
            ws.setLoadsImagesAutomatically(false);
            ws.setBlockNetworkImage(true);
            ws.setCacheMode(WebSettings.LOAD_DEFAULT);
            ws.setUserAgentString("Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36");

            final boolean[] finished = new boolean[]{ false };
            final int[] attempts = new int[]{ 0 };

            final String extractJs =
                "(function(){" +
                "try{" +
                "var out=[];var seen={};" +
                "var links=document.querySelectorAll('a[href*=\"/live-cricket-score/\"]');" +
                "for(var i=0;i<links.length && out.length<8;i++){" +
                "var a=links[i];var href=a.getAttribute('href')||'';" +
                "if(!href || seen[href]) continue;" +
                "var raw=(a.innerText||'').replace(/\\u00a0/g,' ').trim();" +
                "if(raw.length<18) continue;" +
                "var lines=[];" +
                "raw.split(/\\r?\\n/).forEach(function(l){var t=l.trim();if(t && t!=='·' && t!=='•') lines.push(t);});" +
                "if(lines.length<4) continue;" +
                "var pillIdx=-1;var pill='';" +
                "for(var j=0;j<lines.length;j++){" +
                "if(/^(Upcoming|Live|Result|Stumps|Tea|Lunch|Innings Break|Delayed|Abandoned|No Result)$/i.test(lines[j])){pillIdx=j;pill=lines[j];break;}" +
                "}" +
                "if(pillIdx<0) continue;" +
                "seen[href]=1;" +
                "var imgs=[];" +
                "a.querySelectorAll('img').forEach(function(im){" +
                "var u=im.getAttribute('data-src')||im.getAttribute('src')||'';" +
                "if(u && u.indexOf('http')===0 && u.indexOf('pixel')<0 && u.indexOf('spacer')<0 && imgs.length<2) imgs.push(u);" +
                "});" +
                "var hdr=lines.slice(0,pillIdx).join(' · ').replace(/\\s*·\\s*·\\s*/g,' · ').trim();" +
                "var bodyEnd=lines.length-1;" +
                "var bot=lines[bodyEnd]||'';" +
                "if(bodyEnd>pillIdx+2 && /^(Mon|Tue|Wed|Thu|Fri|Sat|Sun),\\s+[A-Z][a-z]+\\s+\\d+$/.test(bot)){" +
                "bodyEnd--;bot=lines[bodyEnd]||'';" +
                "}" +
                "if(bot.indexOf('Venue:')>=0){" +
                "var vIdx=bot.indexOf('Venue:');" +
                "var vRest=bot.substring(vIdx);" +
                "var v2=vRest.indexOf('Venue:',6);" +
                "if(v2>0) vRest=vRest.substring(0,v2).trim();" +
                "bot=vRest.trim();" +
                "}" +
                "var rawMid=lines.slice(pillIdx+1,bodyEnd);" +
                "var mid=[];" +
                "for(var k=0;k<rawMid.length;k++){" +
                "var tk=rawMid[k];" +
                "if(/^[0-9.]+\\s*ov$/i.test(tk) && mid.length>0){mid[mid.length-1]=mid[mid.length-1]+' ('+tk+')';}" +
                "else{mid.push(tk);}" +
                "}" +
                "if(mid.length<2) continue;" +
                "var t1='',s1='',t2='',s2='';" +
                "if(/^Upcoming$/i.test(pill)){" +
                "var dTok='',tmTok='',tms=[];" +
                "for(var m=0;m<mid.length;m++){" +
                "var x=mid[m];" +
                "if(!tmTok && /\\d{1,2}:\\d{2}\\s*(AM|PM)/i.test(x)){tmTok=x;}" +
                "else if(!dTok && /(Tomorrow|Today|Mon|Tue|Wed|Thu|Fri|Sat|Sun)/i.test(x)){dTok=x;}" +
                "else{tms.push(x);}" +
                "}" +
                "t1=tms[0]||mid[0]||'';t2=tms[1]||mid[1]||'';s1=dTok;s2=tmTok;" +
                "}else{" +
                "var isSc1=/(\\d|Yet to bat)/i.test(mid[1]||'');" +
                "if(mid.length>=4 && isSc1){t1=mid[0];s1=mid[1];t2=mid[2];s2=mid[3];}" +
                "else if(mid.length>=4){t1=mid[0];t2=mid[1];s1=mid[2];s2=mid[3];}" +
                "else if(mid.length===3){t1=mid[0];t2=mid[1];s1=mid[2];s2='';}" +
                "else{t1=mid[0];t2=mid[1];}" +
                "}" +
                "var fullUrl=href.indexOf('http')===0?href:('https://www.sportskeeda.com'+href);" +
                "out.push({t1:t1,s1:s1,t2:t2,s2:s2,st:bot,url:fullUrl,hdr:hdr,pill:pill,l1:imgs[0]||'',l2:imgs[1]||''});" +
                "}" +
                "return JSON.stringify(out);" +
                "}catch(e){return '[]';}" +
                "})();";

            final Runnable[] pollTask = new Runnable[1];
            pollTask[0] = () -> {
                if (finished[0] || isFinishing() || isDestroyed() || nhSkHiddenWebView != wv) return;
                attempts[0]++;
                wv.evaluateJavascript(extractJs, val -> {
                    if (finished[0] || isFinishing() || isDestroyed()) return;
                    try {
                        if (val != null && !val.equals("null") && val.length() > 10) {
                            String unquoted = new org.json.JSONTokener(val).nextValue().toString();
                            org.json.JSONArray arr = new org.json.JSONArray(unquoted);
                            if (arr.length() > 0) {
                                finished[0] = true;
                                nhCricketFromSportskeeda = true;
                                applySportskeedaMatchesArray(arr);
                                destroyHiddenSkWebView();
                                return;
                            }
                        }
                    } catch (Throwable ignored) {}
                    if (attempts[0] < 5) {
                        mainHandler.postDelayed(pollTask[0], 1200L);
                    } else {
                        finished[0] = true;
                        destroyHiddenSkWebView();
                    }
                });
            };

            wv.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    if (!finished[0]) {
                        mainHandler.postDelayed(pollTask[0], 1200L);
                    }
                }
            });

            // Hard safety timeout: destroy hidden WebView after 12s max
            mainHandler.postDelayed(() -> {
                if (!finished[0]) {
                    finished[0] = true;
                    destroyHiddenSkWebView();
                }
            }, 12000L);

            wv.loadUrl("https://www.sportskeeda.com/cricket");
        } catch (Throwable ignored) {
            nhSkFetchInFlight = false;
            destroyHiddenSkWebView();
        }
    }

    private void destroyHiddenSkWebView() {
        nhSkFetchInFlight = false;
        if (nhSkHiddenWebView != null) {
            try {
                nhSkHiddenWebView.stopLoading();
                nhSkHiddenWebView.setWebViewClient(null);
                nhSkHiddenWebView.removeAllViews();
                nhSkHiddenWebView.destroy();
            } catch (Throwable ignored) {}
            nhSkHiddenWebView = null;
        }
    }

    private void applySportskeedaMatchesArray(org.json.JSONArray mArr) {
        if (mArr == null || mArr.length() == 0) return;
        nhCricketMatches.clear();
        for (int i = 0; i < mArr.length(); i++) {
            org.json.JSONObject mo = mArr.optJSONObject(i);
            if (mo != null) {
                nhCricketMatches.add(new String[]{
                    mo.optString("t1", "AUS"), mo.optString("s1", ""),
                    mo.optString("t2", "NZ"), mo.optString("s2", ""),
                    mo.optString("st", "Venue: TBA"), mo.optString("url", "https://www.sportskeeda.com/cricket"),
                    mo.optString("hdr", "Cricket · Featured"), mo.optString("pill", "Upcoming"),
                    mo.optString("l1", ""), mo.optString("l2", "")
                });
            }
        }
        try {
            getSharedPreferences("smart_browser_prefs", MODE_PRIVATE).edit()
                .putString("nh_cricket_cache", mArr.toString()).apply();
        } catch (Throwable ignored) {}
        nhCricketIdx = 0;
        bindCricketMatchAt(0);
        mainHandler.removeCallbacks(cricketTicker);
        if (nhCricketMatches.size() > 1) {
            mainHandler.postDelayed(cricketTicker, 8000L);
        }
    }

    private TextView[] addCricketTeamRow(android.widget.LinearLayout parent, String code, String badgeHex, String name, String score, boolean topMargin, android.widget.ImageView[] outLogos, int logoSlot) {
        android.widget.LinearLayout row = new android.widget.LinearLayout(this);
        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);

        FrameLayout logoWrap = new FrameLayout(this);
        TextView badge = new TextView(this);
        badge.setText(code); badge.setTextColor(Color.WHITE); badge.setTextSize(10f);
        badge.setTypeface(null, android.graphics.Typeface.BOLD); badge.setGravity(android.view.Gravity.CENTER);
        badge.setIncludeFontPadding(false);
        badge.setBackground(makeRoundBg(Color.parseColor(badgeHex), 4, 0, 0));
        logoWrap.addView(badge, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        android.widget.ImageView iv = new android.widget.ImageView(this);
        iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        if (Build.VERSION.SDK_INT >= 21) {
            logoWrap.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(3));
                }
            });
            logoWrap.setClipToOutline(true);
        }
        iv.setVisibility(View.GONE);
        logoWrap.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        outLogos[logoSlot] = iv;

        android.widget.LinearLayout.LayoutParams bLp = new android.widget.LinearLayout.LayoutParams(dpToPx(28), dpToPx(20));
        bLp.rightMargin = dpToPx(10);
        row.addView(logoWrap, bLp);

        TextView nameTv = new TextView(this);
        nameTv.setText(name); nameTv.setTag("nhInk1"); nameTv.setTextSize(14.5f);
        nameTv.setTypeface(null, android.graphics.Typeface.BOLD); nameTv.setSingleLine(true);
        nameTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        row.addView(nameTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView scoreTv = new TextView(this);
        scoreTv.setText(score); scoreTv.setTag("nhInk1"); scoreTv.setTextSize(13.5f);
        scoreTv.setTypeface(null, android.graphics.Typeface.BOLD); scoreTv.setSingleLine(true);
        scoreTv.setGravity(android.view.Gravity.END);
        scoreTv.setPadding(dpToPx(8), 0, 0, 0);
        row.addView(scoreTv);

        android.widget.LinearLayout.LayoutParams rLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (topMargin) rLp.topMargin = dpToPx(8);
        parent.addView(row, rLp);
        return new TextView[]{ badge, nameTv, scoreTv };
    }

    private void loadCricketFlagAsync(final String url, final android.widget.ImageView target) {
        if (url == null || url.isEmpty() || target == null) return;
        target.setTag(url);
        android.graphics.Bitmap cached = nativeImgCache.get(url);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            target.setVisibility(View.VISIBLE);
            return;
        }
        ExecutorService pool = (imageExecutor != null && !imageExecutor.isShutdown()) ? imageExecutor : suggestionExecutor;
        if (pool == null || pool.isShutdown()) return;
        pool.execute(() -> {
            try {
                File cacheFile = getImgDiskCacheFile(url);
                if (cacheFile.exists() && cacheFile.length() > 64) {
                    android.graphics.Bitmap diskBmp = android.graphics.BitmapFactory.decodeFile(cacheFile.getAbsolutePath());
                    if (diskBmp != null) {
                        nativeImgCache.put(url, diskBmp);
                        runOnUiThread(() -> {
                            if (url.equals(target.getTag())) {
                                target.setImageBitmap(diskBmp);
                                target.setVisibility(View.VISIBLE);
                            }
                        });
                        return;
                    }
                }
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                conn.setInstanceFollowRedirects(true);
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36");
                conn.setRequestProperty("Accept", "image/png,image/webp,image/jpeg,*/*");
                try (java.io.InputStream is = conn.getInputStream()) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int r;
                    while ((r = is.read(buf)) != -1) baos.write(buf, 0, r);
                    byte[] bytes = baos.toByteArray();
                    android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    if (bmp != null) {
                        nativeImgCache.put(url, bmp);
                        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(cacheFile)) {
                            fos.write(bytes);
                        } catch (Throwable ignored) {}
                        runOnUiThread(() -> {
                            if (url.equals(target.getTag())) {
                                target.setImageBitmap(bmp);
                                target.setVisibility(View.VISIBLE);
                            }
                        });
                    }
                } finally {
                    conn.disconnect();
                }
            } catch (Throwable ignored) {}
        });
    }

    private void applyCricketFlagBadge(TextView badge, android.widget.ImageView logoIv, String teamName, String remoteLogoUrl, String fallbackHex) {
        String emoji = getCricketTeamFlagEmoji(teamName);
        if (badge != null) {
            if (!emoji.isEmpty()) {
                badge.setText(emoji);
                badge.setTextSize(17.5f);
                badge.setBackground(null);
                badge.setTypeface(null, android.graphics.Typeface.NORMAL);
            } else {
                badge.setText(shortTeamCode(teamName));
                badge.setTextSize(9.5f);
                badge.setTextColor(Color.WHITE);
                badge.setTypeface(null, android.graphics.Typeface.BOLD);
                badge.setBackground(makeRoundBg(Color.parseColor(fallbackHex), 4, 0, 0));
            }
        }
        if (logoIv != null) {
            logoIv.setVisibility(View.GONE);
            logoIv.setTag(null);
            String flagUrl = getCricketTeamFlagUrl(teamName);
            String targetUrl = !flagUrl.isEmpty() ? flagUrl : (remoteLogoUrl != null && remoteLogoUrl.startsWith("http") ? remoteLogoUrl : "");
            if (!targetUrl.isEmpty()) loadCricketFlagAsync(targetUrl, logoIv);
        }
    }

    private void bindCricketMatchAt(int idx) {
        if (nhCricketMatches.isEmpty() || idx < 0 || idx >= nhCricketMatches.size()) return;
        final String[] m = nhCricketMatches.get(idx);
        // m = {t1, s1, t2, s2, bottomInfo, url, header, statePill, logo1, logo2}
        boolean dark = nativeWpEffectiveDark;
        int inkPrimary = dark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
        int inkMuted   = dark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");

        String hdrRaw = (m.length > 6 && !m[6].isEmpty()) ? m[6] : "Cricket · Featured";
        if (nhCricHdrTv != null) {
            int dotPos = hdrRaw.indexOf("·");
            if (dotPos > 0) {
                android.text.SpannableString sp = new android.text.SpannableString(hdrRaw);
                sp.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, dotPos, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sp.setSpan(new android.text.style.ForegroundColorSpan(inkPrimary), 0, dotPos, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sp.setSpan(new android.text.style.ForegroundColorSpan(inkMuted), dotPos, hdrRaw.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                nhCricHdrTv.setText(sp);
            } else {
                nhCricHdrTv.setTypeface(null, android.graphics.Typeface.BOLD);
                nhCricHdrTv.setTextColor(inkPrimary);
                nhCricHdrTv.setText(hdrRaw);
            }
        }

        String pillTxt = (m.length > 7 && !m[7].isEmpty()) ? m[7] : "Upcoming";
        boolean isUpcoming = "Upcoming".equalsIgnoreCase(pillTxt);
        if (nhCricCountPill != null) {
            nhCricCountPill.setText(pillTxt);
            int pCol = "Live".equalsIgnoreCase(pillTxt) ? Color.parseColor("#DC2626")
                     : (isUpcoming ? Color.parseColor("#2563EB") : Color.parseColor("#475569"));
            nhCricCountPill.setTextColor(pCol);
            nhCricCountPill.setBackground(makeRoundBg(Color.argb(26, Color.red(pCol), Color.green(pCol), Color.blue(pCol)), 99, 0, 0));
        }

        if (nhCricT1Name != null) nhCricT1Name.setText(m[0]);
        if (nhCricT1Score != null) {
            nhCricT1Score.setText(m[1]);
            if (isUpcoming) {
                nhCricT1Score.setTextSize(12.2f);
                nhCricT1Score.setTypeface(null, android.graphics.Typeface.NORMAL);
                nhCricT1Score.setTextColor(inkMuted);
            } else {
                nhCricT1Score.setTextSize(13.5f);
                nhCricT1Score.setTypeface(null, android.graphics.Typeface.BOLD);
                nhCricT1Score.setTextColor(inkPrimary);
            }
        }
        applyCricketFlagBadge(nhCricT1Badge, nhCricT1Logo, m[0], m.length > 8 ? m[8] : "", "#2563EB");

        if (nhCricT2Name != null) nhCricT2Name.setText(m[2]);
        if (nhCricT2Score != null) {
            nhCricT2Score.setText(m[3]);
            if (isUpcoming) {
                nhCricT2Score.setTextSize(14.5f);
                nhCricT2Score.setTypeface(null, android.graphics.Typeface.BOLD);
                nhCricT2Score.setTextColor(inkPrimary);
            } else {
                nhCricT2Score.setTextSize(13.5f);
                nhCricT2Score.setTypeface(null, android.graphics.Typeface.BOLD);
                nhCricT2Score.setTextColor(inkPrimary);
            }
        }
        applyCricketFlagBadge(nhCricT2Badge, nhCricT2Logo, m[2], m.length > 9 ? m[9] : "", "#059669");

        if (nhCricStatusTv != null) nhCricStatusTv.setText(m[4] != null && !m[4].isEmpty() ? m[4] : "Venue: TBA");
        if (nhCricCard != null) nhCricCard.setOnClickListener(v -> emitToolbarAction("navigate", "https://www.sportskeeda.com/"));
    }

    /** Instant offline Country Flag Emoji for any International Cricket team */
    private String getCricketTeamFlagEmoji(String team) {
        if (team == null) return "";
        String s = team.trim().toUpperCase(java.util.Locale.US);
        if (s.equals("IND") || s.startsWith("IND-") || s.startsWith("IND ") || s.contains("INDIA")) return "\uD83C\uDDEE\uD83C\uDDF3";
        if (s.equals("AUS") || s.startsWith("AUS-") || s.startsWith("AUS ") || s.contains("AUSTRALIA")) return "\uD83C\uDDE6\uD83C\uDDFA";
        if (s.equals("NZ")  || s.startsWith("NZ-")  || s.startsWith("NZ ")  || s.contains("NEW ZEALAND")) return "\uD83C\uDDF3\uD83C\uDDFF";
        if (s.equals("SA")  || s.equals("RSA") || s.startsWith("SA-") || s.startsWith("SA ") || s.contains("SOUTH AFRICA")) return "\uD83C\uDDFF\uD83C\uDDE6";
        if (s.equals("ENG") || s.startsWith("ENG-") || s.startsWith("ENG ") || s.contains("ENGLAND")) return "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC65\uDB40\uDC6E\uDB40\uDC67\uDB40\uDC7F";
        if (s.equals("PAK") || s.startsWith("PAK-") || s.startsWith("PAK ") || s.contains("PAKISTAN")) return "\uD83C\uDDF5\uD83C\uDDF0";
        if (s.equals("SL")  || s.startsWith("SL-")  || s.startsWith("SL ")  || s.contains("SRI LANKA")) return "\uD83C\uDDF1\uD83C\uDDF0";
        if (s.equals("BAN") || s.startsWith("BAN-") || s.startsWith("BAN ") || s.contains("BANGLADESH")) return "\uD83C\uDDE7\uD83C\uDDE9";
        if (s.equals("AFG") || s.startsWith("AFG-") || s.contains("AFGHANISTAN")) return "\uD83C\uDDE6\uD83C\uDDEB";
        if (s.equals("IRE") || s.startsWith("IRE-") || s.contains("IRELAND")) return "\uD83C\uDDEE\uD83C\uDDEA";
        if (s.equals("ZIM") || s.startsWith("ZIM-") || s.contains("ZIMBABWE")) return "\uD83C\uDDFF\uD83C\uDDFC";
        if (s.equals("NED") || s.startsWith("NED-") || s.contains("NETHERLANDS")) return "\uD83C\uDDF3\uD83C\uDDF1";
        if (s.equals("SCO") || s.startsWith("SCO-") || s.contains("SCOTLAND")) return "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC73\uDB40\uDC63\uDB40\uDC74\uDB40\uDC7F";
        if (s.equals("UAE") || s.contains("EMIRATES")) return "\uD83C\uDDE6\uD83C\uDDEA";
        if (s.equals("NEP") || s.startsWith("NEP ") || s.contains("NEPAL")) return "\uD83C\uDDF3\uD83C\uDDF5";
        if (s.equals("USA") || s.contains("UNITED STATES")) return "\uD83C\uDDFA\uD83C\uDDF8";
        if (s.equals("WI")  || s.startsWith("WI-")  || s.contains("WEST INDIES")) return "\uD83C\uDDEF\uD83C\uDDF2";
        if (s.equals("NAM") || s.contains("NAMIBIA")) return "\uD83C\uDDF3\uD83C\uDDE6";
        if (s.equals("OMN") || s.contains("OMAN")) return "\uD83C\uDDF4\uD83C\uDDF2";
        if (s.equals("CAN") || s.contains("CANADA")) return "\uD83C\uDDE8\uD83C\uDDE6";
        if (s.equals("ITA") || s.contains("ITALY")) return "\uD83C\uDDEE\uD83C\uDDF9";
        if (s.equals("UGA") || s.contains("UGANDA")) return "\uD83C\uDDFA\uD83C\uDDEC";
        if (s.equals("KUW") || s.contains("KUWAIT")) return "\uD83C\uDDF0\uD83C\uDDFC";
        if (s.equals("BHU") || s.contains("BHUTAN")) return "\uD83C\uDDE7\uD83C\uDDF9";
        if (s.equals("BHR") || s.contains("BAHRAIN")) return "\uD83C\uDDE7\uD83C\uDDED";
        if (s.equals("THA") || s.contains("THAILAND")) return "\uD83C\uDDF9\uD83C\uDDED";
        if (s.equals("MDV") || s.contains("MALDIVES")) return "\uD83C\uDDF2\uD83C\uDDFB";
        if (s.equals("SGP") || s.equals("SIN") || s.contains("SINGAPORE")) return "\uD83C\uDDF8\uD83C\uDDEC";
        if (s.equals("JER") || s.equals("JSY") || s.contains("JERSEY")) return "\uD83C\uDDEF\uD83C\uDDEA";
        if (s.equals("HK")  || s.contains("HONG KONG")) return "\uD83C\uDDED\uD83C\uDDF0";
        if (s.equals("NSW") || s.equals("WA") || s.equals("QLD") || s.equals("VIC") || s.equals("TAS")) return "\uD83C\uDDE6\uD83C\uDDFA";
        return "";
    }

    /** Maps any International Cricket Team name/code to a crisp HD Country Flag PNG */
    private String getCricketTeamFlagUrl(String team) {
        if (team == null) return "";
        String s = team.trim().toUpperCase(java.util.Locale.US);
        if (s.equals("IND") || s.startsWith("IND-") || s.startsWith("IND ") || s.contains("INDIA")) return "https://flagcdn.com/w80/in.png";
        if (s.equals("AUS") || s.startsWith("AUS-") || s.startsWith("AUS ") || s.contains("AUSTRALIA")) return "https://flagcdn.com/w80/au.png";
        if (s.equals("NZ")  || s.startsWith("NZ-")  || s.startsWith("NZ ")  || s.contains("NEW ZEALAND")) return "https://flagcdn.com/w80/nz.png";
        if (s.equals("SA")  || s.equals("RSA") || s.startsWith("SA-") || s.startsWith("SA ") || s.contains("SOUTH AFRICA")) return "https://flagcdn.com/w80/za.png";
        if (s.equals("ENG") || s.startsWith("ENG-") || s.startsWith("ENG ") || s.contains("ENGLAND")) return "https://flagcdn.com/w80/gb-eng.png";
        if (s.equals("PAK") || s.startsWith("PAK-") || s.startsWith("PAK ") || s.contains("PAKISTAN")) return "https://flagcdn.com/w80/pk.png";
        if (s.equals("SL")  || s.startsWith("SL-")  || s.startsWith("SL ")  || s.contains("SRI LANKA")) return "https://flagcdn.com/w80/lk.png";
        if (s.equals("BAN") || s.startsWith("BAN-") || s.startsWith("BAN ") || s.contains("BANGLADESH")) return "https://flagcdn.com/w80/bd.png";
        if (s.equals("AFG") || s.startsWith("AFG-") || s.contains("AFGHANISTAN")) return "https://flagcdn.com/w80/af.png";
        if (s.equals("IRE") || s.startsWith("IRE-") || s.contains("IRELAND")) return "https://flagcdn.com/w80/ie.png";
        if (s.equals("ZIM") || s.startsWith("ZIM-") || s.contains("ZIMBABWE")) return "https://flagcdn.com/w80/zw.png";
        if (s.equals("NED") || s.startsWith("NED-") || s.contains("NETHERLANDS")) return "https://flagcdn.com/w80/nl.png";
        if (s.equals("SCO") || s.startsWith("SCO-") || s.contains("SCOTLAND")) return "https://flagcdn.com/w80/gb-sct.png";
        if (s.equals("UAE") || s.contains("EMIRATES")) return "https://flagcdn.com/w80/ae.png";
        if (s.equals("NEP") || s.startsWith("NEP ") || s.contains("NEPAL")) return "https://flagcdn.com/w80/np.png";
        if (s.equals("USA") || s.contains("UNITED STATES")) return "https://flagcdn.com/w80/us.png";
        if (s.equals("WI")  || s.startsWith("WI-")  || s.contains("WEST INDIES")) return "https://flagcdn.com/w80/jm.png";
        if (s.equals("NAM") || s.contains("NAMIBIA")) return "https://flagcdn.com/w80/na.png";
        if (s.equals("OMN") || s.contains("OMAN")) return "https://flagcdn.com/w80/om.png";
        if (s.equals("CAN") || s.contains("CANADA")) return "https://flagcdn.com/w80/ca.png";
        if (s.equals("ITA") || s.contains("ITALY")) return "https://flagcdn.com/w80/it.png";
        if (s.equals("UGA") || s.contains("UGANDA")) return "https://flagcdn.com/w80/ug.png";
        if (s.equals("KUW") || s.contains("KUWAIT")) return "https://flagcdn.com/w80/kw.png";
        if (s.equals("BHU") || s.contains("BHUTAN")) return "https://flagcdn.com/w80/bt.png";
        if (s.equals("BHR") || s.contains("BAHRAIN")) return "https://flagcdn.com/w80/bh.png";
        if (s.equals("THA") || s.contains("THAILAND")) return "https://flagcdn.com/w80/th.png";
        if (s.equals("MDV") || s.contains("MALDIVES")) return "https://flagcdn.com/w80/mv.png";
        if (s.equals("SGP") || s.equals("SIN") || s.contains("SINGAPORE")) return "https://flagcdn.com/w80/sg.png";
        if (s.equals("JER") || s.equals("JSY") || s.contains("JERSEY")) return "https://flagcdn.com/w80/je.png";
        if (s.equals("HK")  || s.contains("HONG KONG")) return "https://flagcdn.com/w80/hk.png";
        if (s.equals("NSW") || s.equals("WA") || s.equals("QLD") || s.equals("VIC") || s.equals("TAS")) return "https://flagcdn.com/w80/au.png";
        return "";
    }

    private boolean isInternationalCricketTeam(String team) {
        if (team == null || team.trim().isEmpty()) return false;
        String s = team.trim().toUpperCase(java.util.Locale.US);
        if (s.equals("NSW") || s.equals("WA") || s.equals("QLD") || s.equals("VIC") || s.equals("TAS")) return false;
        return !getCricketTeamFlagEmoji(team).isEmpty();
    }

    private String shortTeamLabel(String name) {
        if (name == null || name.trim().isEmpty()) return "TBA";
        String n = name.trim();
        String low = n.toLowerCase(java.util.Locale.US);
        if (low.contains("india women")) return "IND-W";
        if (low.contains("south africa women")) return "SA-W";
        if (low.contains("australia women")) return "AUS-W";
        if (low.contains("england women")) return "ENG-W";
        if (low.contains("new zealand women")) return "NZ-W";
        if (low.contains("sri lanka women")) return "SL-W";
        if (low.contains("pakistan women")) return "PAK-W";
        if (low.contains("west indies women")) return "WI-W";
        if (low.contains("bangladesh women")) return "BAN-W";
        if (low.equals("india")) return "IND";
        if (low.equals("australia")) return "AUS";
        if (low.equals("england")) return "ENG";
        if (low.equals("south africa")) return "SA";
        if (low.equals("new zealand")) return "NZ";
        if (low.equals("pakistan")) return "PAK";
        if (low.equals("sri lanka")) return "SL";
        if (low.equals("west indies")) return "WI";
        if (low.equals("bangladesh")) return "BAN";
        if (low.equals("afghanistan")) return "AFG";
        if (low.equals("ireland")) return "IRE";
        if (low.equals("zimbabwe")) return "ZIM";
        if (low.equals("netherlands")) return "NED";
        if (low.equals("scotland")) return "SCO";
        if (low.equals("nepal")) return "NEP";
        if (low.equals("namibia")) return "NAM";
        if (low.equals("oman")) return "OMN";
        if (low.equals("canada")) return "CAN";
        if (low.equals("italy")) return "ITA";
        if (low.equals("uganda")) return "UGA";
        if (low.equals("kuwait")) return "KUW";
        if (low.equals("united arab emirates")) return "UAE";
        if (low.equals("united states") || low.equals("u.s.a.")) return "USA";
        if (low.contains("new south wales")) return "NSW";
        if (low.contains("western australia")) return "WA";
        if (low.contains("queensland")) return "QLD";
        if (low.contains("victoria")) return "VIC";
        if (low.contains("tasmania")) return "TAS";
        if (n.length() <= 6) return n;
        String[] w = n.split("\\s+");
        if (w.length >= 2) {
            StringBuilder sb = new StringBuilder();
            for (String x : w) if (!x.isEmpty() && sb.length() < 4) sb.append(Character.toUpperCase(x.charAt(0)));
            return sb.toString();
        }
        return n.substring(0, Math.min(6, n.length()));
    }

    private String shortTeamCode(String name) {
        if (name == null || name.isEmpty()) return "CR";
        String[] w = name.trim().split("\\s+");
        if (w.length >= 2) return (w[0].substring(0, 1) + w[1].substring(0, 1)).toUpperCase(java.util.Locale.US);
        return name.substring(0, Math.min(2, name.length())).toUpperCase(java.util.Locale.US);
    }

    private String[] splitTeamAndScore(String raw) {
        if (raw == null || raw.trim().isEmpty()) return new String[]{ "TBA", "Yet to bat" };
        String s = raw.trim();
        Matcher m = Pattern.compile("^(.*?)\\s+(\\d+(?:/\\d+)?(?:\\s*&\\s*\\d+(?:/\\d+)?)?.*)$").matcher(s);
        if (m.find()) {
            String t = m.group(1).trim();
            String sc = m.group(2).trim();
            if (t.length() > 14) t = t.substring(0, 13).trim() + "…";
            if (sc.length() > 14) sc = sc.substring(0, 13).trim();
            return new String[]{ t, sc };
        }
        if (s.length() > 14) s = s.substring(0, 13).trim() + "…";
        return new String[]{ s, "Yet to bat" };
    }

    private String getHindiMonthName(int month1) {
        String[] m = new String[]{ "", "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर" };
        return (month1 >= 1 && month1 <= 12) ? m[month1] : "दिसंबर";
    }

    private String getHindiTodayWikiUrl() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int m = cal.get(java.util.Calendar.MONTH) + 1;
        int d = cal.get(java.util.Calendar.DAY_OF_MONTH);
        try {
            return "https://hi.m.wikipedia.org/wiki/" + java.net.URLEncoder.encode(d + "_" + getHindiMonthName(m), "UTF-8");
        } catch (Throwable ignored) {
            return "https://hi.m.wikipedia.org/";
        }
    }

    private String[] getIndianFestivalToday(int month1, int day1) {
        String key = month1 + "-" + day1;
        java.util.HashMap<String, String> map = new java.util.HashMap<>();
        map.put("1-1", "New Year's Day");
        map.put("1-14", "Makar Sankranti / Pongal");
        map.put("1-26", "Republic Day (भारत)");
        map.put("3-8", "International Women's Day");
        map.put("4-14", "Ambedkar Jayanti");
        map.put("5-1", "Maharashtra & Labour Day");
        map.put("6-21", "International Yoga Day");
        map.put("8-15", "Independence Day (स्वतंत्रता दिवस)");
        map.put("9-5", "Teachers' Day (शिक्षक दिवस)");
        map.put("9-14", "Hindi Diwas (हिंदी दिवस)");
        map.put("10-2", "Gandhi Jayanti");
        map.put("10-31", "National Unity Day");
        map.put("11-14", "Children's Day (बाल दिवस)");
        map.put("11-26", "Constitution Day (संविधान दिवस)");
        map.put("12-4", "Indian Navy Day");
        map.put("12-6", "Mahaparinirvan Diwas");
        map.put("12-7", "Armed Forces Flag Day");
        map.put("12-16", "Vijay Diwas");
        map.put("12-23", "Kisan Diwas");
        map.put("12-25", "Christmas Day");
        String dateLabel = day1 + " " + getHindiMonthName(month1) + " · भारतीय पंचांग";
        if (map.containsKey(key)) return new String[]{ map.get(key), dateLabel };
        return new String[]{ day1 + " " + getHindiMonthName(month1), "आज का पंचांग व शुभ मुहूर्त" };
    }

    private android.widget.LinearLayout buildNativeMarketCard() {
        android.widget.LinearLayout card = new android.widget.LinearLayout(this);
        card.setOrientation(android.widget.LinearLayout.VERTICAL);
        card.setTag("nhGlassCard");
        card.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
        if (Build.VERSION.SDK_INT >= 21) card.setElevation(dpToPx(3));

        android.widget.LinearLayout top = new android.widget.LinearLayout(this);
        top.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        top.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView pill = new TextView(this);
        pill.setText("Live Market");
        pill.setTextColor(Color.parseColor("#047857"));
        pill.setTextSize(11f);
        pill.setTypeface(null, android.graphics.Typeface.BOLD);
        pill.setBackground(makeRoundBg(Color.argb(32, 16, 185, 129), 99, 0, 0));
        pill.setPadding(dpToPx(10), dpToPx(3), dpToPx(10), dpToPx(3));
        top.addView(pill);

        View sp = new View(this);
        top.addView(sp, new android.widget.LinearLayout.LayoutParams(0, 1, 1f));

        nhMktToggleBtn = new TextView(this);
        nhMktToggleBtn.setText("IN ⇄ US");
        nhMktToggleBtn.setTextColor(Color.parseColor("#4F46E5"));
        nhMktToggleBtn.setTextSize(11f);
        nhMktToggleBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        nhMktToggleBtn.setBackground(makeRoundBg(Color.argb(26, 79, 70, 229), 99, 0, 0));
        nhMktToggleBtn.setPadding(dpToPx(9), dpToPx(3), dpToPx(9), dpToPx(3));
        nhMktToggleBtn.setOnClickListener(v -> {
            nhMktUsMode = !nhMktUsMode;
            renderNativeMarketValues();
        });
        top.addView(nhMktToggleBtn);
        card.addView(top);

        android.widget.LinearLayout mid = new android.widget.LinearLayout(this);
        mid.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        mid.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.widget.LinearLayout.LayoutParams midLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        midLp.topMargin = dpToPx(6);
        midLp.bottomMargin = dpToPx(6);

        android.widget.LinearLayout col = new android.widget.LinearLayout(this);
        col.setOrientation(android.widget.LinearLayout.VERTICAL);

        nhMktMainTv = new TextView(this);
        nhMktMainTv.setText("NIFTY 50 · --");
        nhMktMainTv.setTextSize(17f);
        nhMktMainTv.setTypeface(null, android.graphics.Typeface.BOLD);
        nhMktMainTv.setTag("nhInk1");
        nhMktMainTv.setSingleLine(true);
        col.addView(nhMktMainTv);

        nhMktSubTv = new TextView(this);
        nhMktSubTv.setText("SENSEX · Loading…");
        nhMktSubTv.setTextSize(12.2f);
        nhMktSubTv.setTag("nhInk2");
        nhMktSubTv.setSingleLine(true);
        nhMktSubTv.setPadding(0, dpToPx(3), 0, 0);
        col.addView(nhMktSubTv);

        mid.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        NativeLineIconView trIco = new NativeLineIconView(this, "trend_up", Color.parseColor("#10B981"), 2.2f);
        mid.addView(trIco, new android.widget.LinearLayout.LayoutParams(dpToPx(28), dpToPx(28)));
        card.addView(mid, midLp);

        View div = new View(this);
        div.setBackgroundColor(Color.argb(24, 15, 23, 42));
        android.widget.LinearLayout.LayoutParams divLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        divLp.bottomMargin = dpToPx(9);
        card.addView(div, divLp);

        android.widget.LinearLayout foot = new android.widget.LinearLayout(this);
        foot.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        TextView ft = new TextView(this);
        ft.setText("Check Market Updates");
        ft.setTextColor(Color.parseColor("#4F46E5"));
        ft.setTextSize(12.2f);
        ft.setTypeface(null, android.graphics.Typeface.BOLD);
        foot.addView(ft, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView ar = new TextView(this);
        ar.setText("›");
        ar.setTextColor(Color.parseColor("#4F46E5"));
        ar.setTextSize(14f);
        ar.setTypeface(null, android.graphics.Typeface.BOLD);
        foot.addView(ar);
        card.addView(foot);

        card.setOnClickListener(v -> emitToolbarAction("navigate", "https://www.google.com/finance"));
        return card;
    }

    private void renderNativeMarketValues() {
        if (nhMktMainTv == null || nhMktSubTv == null) return;
        String[] cp = getActiveCountryProfile();
        if (nhMktToggleBtn != null) {
            String cc = "GLOBAL".equals(cp[0]) ? "GL" : cp[0];
            nhMktToggleBtn.setText("US".equals(cc) ? "US ⇄ GL" : (cc + " ⇄ US"));
        }
        if (nhMktUsMode) {
            nhMktMainTv.setText(nhMktSp500 > 0 ? ("S&P 500 · " + String.format(java.util.Locale.US, "%,.0f", nhMktSp500)) : "S&P 500 · Live");
            nhMktSubTv.setText(nhMktNasdaq > 0 ? ("NASDAQ · " + String.format(java.util.Locale.US, "%,.0f", nhMktNasdaq)) : "NASDAQ · Loading…");
        } else {
            String n1 = cp[7], n2 = cp[9];
            nhMktMainTv.setText(nhMktNifty > 0 ? (n1 + " · " + String.format(java.util.Locale.US, "%,.0f", nhMktNifty)) : (n1 + " · Live"));
            nhMktSubTv.setText(nhMktSensex > 0 ? (n2 + " · " + String.format(java.util.Locale.US, "%,.0f", nhMktSensex)) : (n2 + " · Loading…"));
        }
    }

    private String getNativeGreeting() {
        int h = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (h < 12) return "Good Morning";
        if (h < 17) return "Good Afternoon";
        return "Good Evening";
    }

    private void addHomeBlock(View v, int bottomDp) {
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dpToPx(bottomDp);
        nativeHomeCol.addView(v, lp);
    }

    private android.widget.LinearLayout.LayoutParams dayCardLp(boolean marginLeft) {
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(dpToPx(268), dpToPx(170));
        if (marginLeft) lp.leftMargin = dpToPx(12);
        return lp;
    }

    private android.widget.LinearLayout makeNativeDayCard(String badge, String meta, String title, String sub, String footerLabel, String c1, String c2, final String url, TextView[] outRefs) {
        android.widget.LinearLayout card = new android.widget.LinearLayout(this);
        card.setOrientation(android.widget.LinearLayout.VERTICAL);
        card.setTag("nhDayGlassCard");
        card.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
        if (Build.VERSION.SDK_INT >= 21) card.setElevation(dpToPx(3));

        int accentC = Color.parseColor(c2);
        int softTint = Color.argb(30, Color.red(accentC), Color.green(accentC), Color.blue(accentC));

        android.widget.LinearLayout top = new android.widget.LinearLayout(this);
        top.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        top.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView bTv = new TextView(this);
        bTv.setText(badge);
        bTv.setTextColor(accentC); bTv.setTextSize(11f); bTv.setTypeface(null, android.graphics.Typeface.BOLD);
        bTv.setBackground(makeRoundBg(softTint, 99, 0, 0));
        bTv.setPadding(dpToPx(10), dpToPx(3), dpToPx(10), dpToPx(3));
        top.addView(bTv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        top.addView(new View(this), new android.widget.LinearLayout.LayoutParams(0, 1, 1f));

        TextView mTv = new TextView(this);
        mTv.setText(meta.replace("● Live", "Scorecard"));
        mTv.setTextColor(Color.parseColor("#4F46E5"));
        mTv.setTextSize(11f);
        mTv.setTypeface(null, android.graphics.Typeface.BOLD);
        mTv.setBackground(makeRoundBg(Color.argb(26, 79, 70, 229), 99, 0, 0));
        mTv.setPadding(dpToPx(9), dpToPx(3), dpToPx(9), dpToPx(3));
        top.addView(mTv);
        card.addView(top);

        android.widget.LinearLayout mid = new android.widget.LinearLayout(this);
        mid.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        mid.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.widget.LinearLayout.LayoutParams midLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        midLp.topMargin = dpToPx(6);
        midLp.bottomMargin = dpToPx(6);

        android.widget.LinearLayout col = new android.widget.LinearLayout(this);
        col.setOrientation(android.widget.LinearLayout.VERTICAL);

        TextView tTv = new TextView(this);
        tTv.setText(title);
        tTv.setTag("nhInk1");
        tTv.setTextSize(16f); tTv.setTypeface(null, android.graphics.Typeface.BOLD);
        tTv.setMaxLines(2); tTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        col.addView(tTv);

        TextView sTv = new TextView(this);
        sTv.setText(sub);
        sTv.setTag("nhInk2");
        sTv.setTextSize(12f);
        sTv.setMaxLines(2); sTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        sTv.setPadding(0, dpToPx(3), 0, 0);
        col.addView(sTv);
        mid.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String icoKind = "scores_plus";
        if (badge.contains("Festival")) icoKind = "sparkle";
        else if (badge.contains("History") || badge.contains("This Day")) icoKind = "clock";
        else if (badge.contains("Gold")) icoKind = "currency";
        NativeLineIconView rIco = new NativeLineIconView(this, icoKind, accentC, 2.0f);
        android.widget.LinearLayout.LayoutParams riLp = new android.widget.LinearLayout.LayoutParams(dpToPx(26), dpToPx(26));
        riLp.leftMargin = dpToPx(8);
        mid.addView(rIco, riLp);
        card.addView(mid, midLp);

        View div = new View(this);
        div.setTag("nhDivider");
        div.setBackgroundColor(Color.argb(24, 15, 23, 42));
        android.widget.LinearLayout.LayoutParams divLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        divLp.bottomMargin = dpToPx(9);
        card.addView(div, divLp);

        android.widget.LinearLayout foot = new android.widget.LinearLayout(this);
        foot.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        TextView fTv = new TextView(this);
        fTv.setText(footerLabel);
        fTv.setTag("nhAccentTxt");
        fTv.setTextColor(Color.parseColor("#4F46E5")); fTv.setTextSize(12.2f); fTv.setTypeface(null, android.graphics.Typeface.BOLD);
        foot.addView(fTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView arTv = new TextView(this);
        arTv.setText("›");
        arTv.setTag("nhAccentTxt");
        arTv.setTextColor(Color.parseColor("#4F46E5")); arTv.setTextSize(14f); arTv.setTypeface(null, android.graphics.Typeface.BOLD);
        foot.addView(arTv);
        card.addView(foot);

        card.setOnClickListener(v -> emitToolbarAction("navigate", url));
        if (outRefs != null && outRefs.length >= 2) { outRefs[0] = tTv; outRefs[1] = sTv; if (outRefs.length >= 4) { outRefs[2] = bTv; outRefs[3] = fTv; } }
        return card;
    }

    private void populateDefaultNativeTrending() {
        String[][] defs = new String[][]{
            {"", "Photo Gallery", "#EC4899", "", "https://www.movietalkies.com/photo-gallery"},
            {"", "Free Games",    "#3B82F6", getOfflineGameCoverAsset(), "GAMES_INTERSTITIAL"},
            {"", "Shorts",        "#F43F5E", "https://i.ytimg.com/vi/5X60xmwKCRs/oardefault.jpg", "https://m.youtube.com/shorts/5X60xmwKCRs"},
            {"", "Pinterest",     "#E60023", "", "https://in.pinterest.com/ideas/"},
            {"", "Celeb Pics",    "#8B5CF6", "", "https://www.movietalkies.com/photo-gallery"},
            {"", "Free Movie",    "#F59E0B", "", "https://m.youtube.com/feed/storefront?bp=ogUCKAY%3D"},
            {"", "Playlist",      "#10B981", "", "https://m.youtube.com/results?search_query=trending+hindi+songs+playlist"}
        };
        renderNativeTrendingCards(defs);
    }

    private void renderNativeTrendingCards(String[][] cards) {
        if (nhTrendRow == null) return;
        nhTrendRow.removeAllViews();
        int screenW = getResources().getDisplayMetrics().widthPixels - dpToPx(58);
        int sqSize = Math.max(dpToPx(112), Math.min(dpToPx(144), (int)((screenW - dpToPx(22)) / 2.58f)));
        int boxH = sqSize; // Exact 1:1 Square

        for (int i = 0; i < cards.length; i++) {
            final String label = cards[i][1];
            final String color = cards[i][2];
            final String imgU  = cards[i][3];
            final String navU  = cards[i][4];

            android.widget.LinearLayout col = new android.widget.LinearLayout(this);
            col.setOrientation(android.widget.LinearLayout.VERTICAL);

            FrameLayout box = new FrameLayout(this);
            box.setBackground(makeRoundBg(Color.parseColor(color), 16, 0, 0));
            box.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(16));
                }
            });
            box.setClipToOutline(true);

            android.widget.ImageView iv = new android.widget.ImageView(this);
            iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            iv.setVisibility(View.GONE);
            box.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            if ("GAMES_INTERSTITIAL".equals(navU)) nhGameCoverIv = iv;
            if ("Shorts".equals(label)) {
                nhShortsCoverIv = iv;
                nhShortsCardView = col;
                iv.setScaleX(1.0f);
                iv.setScaleY(1.0f);
            }
            if (imgU != null && !imgU.isEmpty()) loadImageAsync(imgU, iv);

            // Clean photo box: NO text or badge overlay on top of Trending photos!
            col.addView(box, new android.widget.LinearLayout.LayoutParams(sqSize, boxH));

            TextView lblTv = new TextView(this);
            lblTv.setText(label);
            lblTv.setTag("nhInk1");
            lblTv.setTextSize(12.2f); lblTv.setTypeface(null, android.graphics.Typeface.BOLD);
            lblTv.setTextColor(nativeWpEffectiveDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A"));
            lblTv.setSingleLine(true); lblTv.setPadding(dpToPx(2), dpToPx(7), 0, 0);
            col.addView(lblTv);

            col.setOnClickListener(v -> {
                if ("GAMES_INTERSTITIAL".equals(navU)) {
                    new LumenBridge().showInterstitialAndOpen("https://www.crazygames.com/");
                } else {
                    emitToolbarAction("navigate", navU);
                }
            });
            android.widget.LinearLayout.LayoutParams clp = new android.widget.LinearLayout.LayoutParams(sqSize, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) clp.leftMargin = dpToPx(11);
            nhTrendRow.addView(col, clp);
        }
    }

    private void updateNativeHomeYourDay(String json) {
        try {
            org.json.JSONObject d = new org.json.JSONObject(json);
            String fTitle = d.optString("festTitle", "");
            String fSub   = d.optString("festSub", "");
            if (!fTitle.isEmpty() && nhFestTitleTv != null) nhFestTitleTv.setText(fTitle);
            if (!fSub.isEmpty() && nhFestSubTv != null) nhFestSubTv.setText(fSub);

            org.json.JSONArray mArr = d.optJSONArray("cricketMatches");
            boolean isRssFallback = (mArr != null && mArr.length() > 0 && "Live Scorecard · Tap for details".equals(mArr.optJSONObject(0) != null ? mArr.optJSONObject(0).optString("st", "") : ""));
            if (mArr != null && mArr.length() > 0 && !nhCricketFromSportskeeda && !(isRssFallback && !nhCricketMatches.isEmpty())) {
                nhCricketMatches.clear();
                for (int i = 0; i < mArr.length(); i++) {
                    org.json.JSONObject mo = mArr.optJSONObject(i);
                    if (mo != null) {
                        nhCricketMatches.add(new String[]{
                            mo.optString("t1", "AUS"), mo.optString("s1", ""),
                            mo.optString("t2", "NZ"), mo.optString("s2", ""),
                            mo.optString("st", "Venue: TBA"), mo.optString("url", "https://www.sportskeeda.com/cricket"),
                            mo.optString("hdr", "Cricket · Featured"), mo.optString("pill", "Upcoming"),
                            mo.optString("l1", ""), mo.optString("l2", "")
                        });
                    }
                }
                try {
                    getSharedPreferences("smart_browser_prefs", MODE_PRIVATE).edit()
                        .putString("nh_cricket_cache", mArr.toString()).apply();
                } catch (Throwable ignored) {}
                nhCricketIdx = 0;
                bindCricketMatchAt(0);
                mainHandler.removeCallbacks(cricketTicker);
                if (nhCricketMatches.size() > 1) {
                    mainHandler.postDelayed(cricketTicker, 8000L);
                }
            }

            boolean isInNow = "IN".equals(activeCountryCode);
            if (nhFestBadgeTv != null) nhFestBadgeTv.setText(isInNow ? "Today Festival" : "Holidays & Days");
            if (nhThisDayBadgeTv != null) nhThisDayBadgeTv.setText(isInNow ? "आज का इतिहास" : "On This Day");
            if (nhThisDayFooterTv != null) nhThisDayFooterTv.setText(isInNow ? "पूरा पढ़ें (हिंदी)" : "Read more (English)");
            if (nhGoldBadgeTv != null) nhGoldBadgeTv.setText("Silver & Gold");
            if (nhGoldFooterTv != null) nhGoldFooterTv.setText(isInNow ? "Check City Gold Rates" : "Check Live Metal Rates");
            String y = d.optString("thisDayYear", "");
            String t = d.optString("thisDayText", "");
            if (!t.isEmpty() && nhThisDayTitleTv != null) nhThisDayTitleTv.setText(t);
            if (!y.isEmpty() && nhThisDayYearTv != null) nhThisDayYearTv.setText(y + (isInNow ? " · आज का इतिहास" : " · On This Day"));
            String g = d.optString("gold10g", "");
            String s = d.optString("silver1kg", "");
            if (!g.isEmpty() && nhGoldTv != null) nhGoldTv.setText(g.contains("Gold") ? g : ("24K Gold · ₹" + g + "/10g"));
            if (!s.isEmpty() && nhSilverTv != null) nhSilverTv.setText(s.contains("Silver") ? s : ("Silver · ₹" + s + "/kg"));
        } catch (Throwable ignored) {}
    }

    private void updateNativeHomeTrending(String json) {
        try {
            org.json.JSONObject d = new org.json.JSONObject(json);
            org.json.JSONArray gals = d.optJSONArray("galleries");
            org.json.JSONArray shs  = d.optJSONArray("shorts");
            org.json.JSONArray pins = d.optJSONArray("pinterest");
            org.json.JSONArray mvs  = d.optJSONArray("movies");
            org.json.JSONArray pls  = d.optJSONArray("playlists");

            String g0Img = (gals != null && gals.length() > 0) ? gals.optJSONObject(0).optString("img", "") : "";
            String g0Url = (gals != null && gals.length() > 0) ? gals.optJSONObject(0).optString("url", "https://www.movietalkies.com/photo-gallery") : "https://www.movietalkies.com/photo-gallery";
            String g1Img = (gals != null && gals.length() > 1) ? gals.optJSONObject(1).optString("img", g0Img) : g0Img;
            nhShortsPool.clear();
            if (shs != null) {
                for (int si = 0; si < shs.length(); si++) {
                    org.json.JSONObject so = shs.optJSONObject(si);
                    if (so != null) {
                        String uImg = so.optString("img", "");
                        String uLnk = so.optString("url", "https://m.youtube.com/shorts/");
                        if (!uImg.isEmpty()) nhShortsPool.add(new String[]{ uImg, uLnk });
                    }
                }
            }
            if (nhShortsPool.isEmpty()) {
                String[] fbIds = new String[]{ "5X60xmwKCRs", "scnX6ha3sVU", "YYm1RWm7mPg", "jYXZPpvEaa4", "n403JXX7RXQ" };
                for (String fid : fbIds) {
                    nhShortsPool.add(new String[]{ "https://i.ytimg.com/vi/" + fid + "/oardefault.jpg", "https://m.youtube.com/shorts/" + fid });
                }
            }
            int shIdx = 0;
            if (shs != null && shs.length() > 1) {
                try {
                    android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
                    int prev = sp.getInt("shorts_cover_idx", -1);
                    shIdx = (prev + 1) % shs.length();
                    sp.edit().putInt("shorts_cover_idx", shIdx).apply();
                } catch (Throwable ignored) {}
            }
            nhShortsPoolIdx = shIdx % Math.max(1, nhShortsPool.size());
            String s0Img = (shs  != null && shs.length() > shIdx) ? shs.optJSONObject(shIdx).optString("img", "") : "";
            String s0Url = (shs  != null && shs.length() > shIdx) ? shs.optJSONObject(shIdx).optString("url", "https://m.youtube.com/shorts/") : "https://m.youtube.com/shorts/";
            String p0Img = (pins != null && pins.length() > 0) ? pins.optJSONObject(0).optString("img", "") : "";
            String m0Img = (mvs  != null && mvs.length() > 0)  ? mvs.optJSONObject(0).optString("img", "").replace("/mqdefault.jpg", "/maxresdefault.jpg").replace("/hqdefault.jpg", "/maxresdefault.jpg") : "";
            String m0Url = (mvs  != null && mvs.length() > 0)  ? mvs.optJSONObject(0).optString("url", "https://m.youtube.com/feed/storefront?bp=ogUCKAY%3D") : "https://m.youtube.com/feed/storefront?bp=ogUCKAY%3D";
            String l0Img = (pls  != null && pls.length() > 0)  ? pls.optJSONObject(0).optString("img", "").replace("/mqdefault.jpg", "/maxresdefault.jpg").replace("/hqdefault.jpg", "/maxresdefault.jpg") : "";
            String l0Url = (pls  != null && pls.length() > 0)  ? pls.optJSONObject(0).optString("url", "https://m.youtube.com/results?search_query=trending+hindi+songs+playlist") : "https://m.youtube.com/results?search_query=trending+hindi+songs+playlist";

            String[][] cards = new String[][]{
                {"", "Photo Gallery", "#EC4899", g0Img, g0Url},
                {"", "Free Games",    "#3B82F6", getOfflineGameCoverAsset(), "GAMES_INTERSTITIAL"},
                {"", "Shorts",        "#F43F5E", s0Img, s0Url},
                {"", "Pinterest",     "#E60023", p0Img, "https://in.pinterest.com/ideas/"},
                {"", "Celeb Pics",    "#8B5CF6", g1Img, "https://www.movietalkies.com/photo-gallery"},
                {"", "Free Movie",    "#F59E0B", m0Img, m0Url},
                {"", "Playlist",      "#10B981", l0Img, l0Url}
            };
            renderNativeTrendingCards(cards);
            // Populate Left-Right Slideable Home Watch Carousel + cache for Watch Hub (Full HD thumbnails)
            java.util.ArrayList<String[]> vids = new java.util.ArrayList<>();
            if (pls != null) {
                for (int k = 0; k < pls.length(); k++) {
                    org.json.JSONObject o = pls.optJSONObject(k);
                    if (o != null) {
                        String hdImg = o.optString("img", "").replace("/mqdefault.jpg", "/maxresdefault.jpg").replace("/hqdefault.jpg", "/maxresdefault.jpg");
                        vids.add(new String[]{ o.optString("title", "YouTube Video"), hdImg, o.optString("url", "https://m.youtube.com"), "Songs" });
                    }
                }
            }
            if (mvs != null) {
                for (int k = 0; k < mvs.length(); k++) {
                    org.json.JSONObject o = mvs.optJSONObject(k);
                    if (o != null) {
                        String hdImg = o.optString("img", "").replace("/mqdefault.jpg", "/maxresdefault.jpg").replace("/hqdefault.jpg", "/maxresdefault.jpg");
                        vids.add(new String[]{ o.optString("title", "YouTube Video"), hdImg, o.optString("url", "https://m.youtube.com"), "Entertainment" });
                    }
                }
            }
            if (!vids.isEmpty()) {
                nhCachedVideos.clear();
                nhCachedVideos.addAll(vids);
                renderHomeWatchCarousel(vids);
            }
        } catch (Throwable ignored) {}
    }

    private String weatherCodeLabel(int code) {
        if (code == 0) return "Clear Sky";
        if (code <= 3) return "Partly Cloudy";
        if (code <= 48) return "Foggy";
        if (code <= 67) return "Rainy";
        if (code <= 77) return "Snow";
        if (code <= 82) return "Showers";
        return "Thunderstorm";
    }

    private void loadNativeHomeWeather() {
        if (suggestionExecutor == null) return;
        suggestionExecutor.execute(() -> {
            // Always use Live IP Location & Timezone regardless of selected App Country
            String city = "Local";
            double lat = 25.5941, lon = 85.1376;
            String tzId = "";
            try {
                String geo = httpGetText("https://get.geojs.io/v1/ip/geo.json", 5000);
                if (geo != null && geo.contains("{")) {
                    org.json.JSONObject g = new org.json.JSONObject(geo);
                    String c = g.optString("city", "").trim();
                    if (!c.isEmpty()) city = c;
                    String tz = g.optString("timezone", "").trim();
                    if (!tz.isEmpty()) tzId = tz;
                    double la = g.optDouble("latitude", Double.NaN);
                    double lo = g.optDouble("longitude", Double.NaN);
                    if (!Double.isNaN(la) && !Double.isNaN(lo)) { lat = la; lon = lo; }
                }
            } catch (Throwable ignored) {}
            if (!tzId.isEmpty()) liveIpTimezoneId = tzId;

            int tempC = Integer.MIN_VALUE, hiC = Integer.MIN_VALUE, loC = Integer.MIN_VALUE, wCode = 0;
            try {
                String wxUrl = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
                    + "&current_weather=true&daily=temperature_2m_max,temperature_2m_min&timezone=auto";
                String wx = httpGetText(wxUrl, 5000);
                if (wx != null && wx.contains("{")) {
                    org.json.JSONObject w = new org.json.JSONObject(wx);
                    org.json.JSONObject cw = w.optJSONObject("current_weather");
                    if (cw != null) {
                        tempC = (int) Math.round(cw.optDouble("temperature", 24.0));
                        wCode = cw.optInt("weathercode", 0);
                    }
                    org.json.JSONObject dl = w.optJSONObject("daily");
                    if (dl != null) {
                        org.json.JSONArray mx = dl.optJSONArray("temperature_2m_max");
                        org.json.JSONArray mn = dl.optJSONArray("temperature_2m_min");
                        if (mx != null && mx.length() > 0) hiC = (int) Math.round(mx.optDouble(0, 26.0));
                        if (mn != null && mn.length() > 0) loC = (int) Math.round(mn.optDouble(0, 14.0));
                    }
                }
            } catch (Throwable ignored) {}

            final String fCity = city;
            final int fTemp = tempC, fHi = hiC, fLo = loC, fCode = wCode;
            if (fTemp != Integer.MIN_VALUE) {
                try {
                    getSharedPreferences("smart_native_cache", MODE_PRIVATE).edit()
                        .putString("wx_city", fCity)
                        .putInt("wx_temp", fTemp)
                        .putInt("wx_hi", fHi)
                        .putInt("wx_lo", fLo)
                        .putInt("wx_code", fCode)
                        .putString("wx_tz", liveIpTimezoneId)
                        .apply();
                } catch (Throwable ignored) {}
            }
            runOnUiThread(() -> {
                if (nhWxCityTv != null) nhWxCityTv.setText(fCity);
                if (fTemp != Integer.MIN_VALUE && nhWxTv != null) nhWxTv.setText(fTemp + "°");
                if (nhWxCondTv != null) nhWxCondTv.setText(weatherCodeLabel(fCode));
                if (fHi != Integer.MIN_VALUE && fLo != Integer.MIN_VALUE && nhWxHiLoTv != null) {
                    nhWxHiLoTv.setText("H:" + fHi + "° · L:" + fLo + "°");
                }
            });
        });
    }

    private void loadNativeHomeMarkets() {
        if (suggestionExecutor == null) return;
        final String[] cp = getActiveCountryProfile();
        suggestionExecutor.execute(() -> {
            double nifty = fetchYahooPrice(cp[8]);
            double sensex = fetchYahooPrice(cp[10]);
            double sp500 = fetchYahooPrice("%5EGSPC");
            double nasdaq = fetchYahooPrice("%5EIXIC");
            if (nifty > 0 || sensex > 0) {
                try {
                    android.content.SharedPreferences.Editor ed = getSharedPreferences("smart_native_cache", MODE_PRIVATE).edit();
                    if (nifty > 0) ed.putLong("mkt_nifty", Double.doubleToRawLongBits(nifty));
                    if (sensex > 0) ed.putLong("mkt_sensex", Double.doubleToRawLongBits(sensex));
                    if (sp500 > 0) ed.putLong("mkt_sp500", Double.doubleToRawLongBits(sp500));
                    if (nasdaq > 0) ed.putLong("mkt_nasdaq", Double.doubleToRawLongBits(nasdaq));
                    ed.apply();
                } catch (Throwable ignored) {}
            }
            runOnUiThread(() -> {
                if (nifty > 0) nhMktNifty = nifty;
                if (sensex > 0) nhMktSensex = sensex;
                if (sp500 > 0) nhMktSp500 = sp500;
                if (nasdaq > 0) nhMktNasdaq = nasdaq;
                renderNativeMarketValues();
            });
            markCountryTaskDone();
        });
    }

    private void initActiveCountryFromPrefs() {
        try {
            android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            String saved = sp.getString("country_code", "");
            if (saved != null && !saved.isEmpty()) {
                activeCountryCode = saved;
                userManuallySetCountry = sp.getBoolean("country_manual", false);
                return;
            }
            activeCountryCode = "GLOBAL";
        } catch (Throwable ignored) {
            activeCountryCode = "GLOBAL";
        }
    }

    private String[] getActiveCountryProfile() {
        for (String[] cp : COUNTRY_PROFILES) {
            if (cp[0].equals(activeCountryCode)) return cp;
        }
        return COUNTRY_PROFILES[COUNTRY_PROFILES.length - 1];
    }

    private void updateHeaderCountryFlag() {
        String[] cp = getActiveCountryProfile();
        if (nhHeaderFlagEmojiTv != null) {
            nhHeaderFlagEmojiTv.setText(cp[2]);
            nhHeaderFlagEmojiTv.setVisibility(View.VISIBLE);
        }
        if (nhHeaderFlagIv != null) {
            if (cp[3] != null && !cp[3].isEmpty()) {
                nhHeaderFlagIv.setImageDrawable(null);
                nhHeaderFlagIv.setVisibility(View.GONE);
                loadImageAsync("https://flagcdn.com/w80/" + cp[3] + ".png", nhHeaderFlagIv);
            } else {
                nhHeaderFlagIv.setImageDrawable(null);
                nhHeaderFlagIv.setVisibility(View.GONE);
            }
        }
        if (nhQpViewAllTv != null) {
            nhQpViewAllTv.setVisibility("IN".equals(cp[0]) ? View.VISIBLE : View.GONE);
        }
    }

    private void applyHomeSectionVisibility() {
        try {
            android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            boolean showYd = sp.getBoolean("sec_yd", true);
            boolean showTr = sp.getBoolean("sec_tr", true);
            boolean showRd = sp.getBoolean("sec_rd", true);
            boolean showWt = sp.getBoolean("sec_wt", true);
            if (nhYdHeadView != null) nhYdHeadView.setVisibility(showYd ? View.VISIBLE : View.GONE);
            if (nhYdHsvView != null) nhYdHsvView.setVisibility(showYd ? View.VISIBLE : View.GONE);
            if (nhTrHdrView != null) nhTrHdrView.setVisibility(showTr ? View.VISIBLE : View.GONE);
            if (nhTrHsvView != null) nhTrHsvView.setVisibility(showTr ? View.VISIBLE : View.GONE);
            if (nhRdHdrView != null) nhRdHdrView.setVisibility(showRd ? View.VISIBLE : View.GONE);
            if (nhNewsList != null) nhNewsList.setVisibility(showRd ? View.VISIBLE : View.GONE);
            if (nhWtHdrView != null) nhWtHdrView.setVisibility(showWt ? View.VISIBLE : View.GONE);
            if (nhWtHsvView != null) nhWtHsvView.setVisibility(showWt ? View.VISIBLE : View.GONE);
            if (nhHubView != null) nhHubView.setVisibility((showTr || showRd || showWt) ? View.VISIBLE : View.GONE);
        } catch (Throwable ignored) {}
    }

    private void mountCountryLoadingOverlay() {
        // Loading dialog is shown dynamically via showCountryLoadingDialog() so it covers the entire screen including the Search Bar.
    }

    private void showCountryLoadingDialog(String msg) {
        try {
            dismissCountryLoadingDialog();
            android.app.Dialog d = new android.app.Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
            d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            d.setCancelable(false);
            d.setCanceledOnTouchOutside(false);

            android.widget.LinearLayout ov = new android.widget.LinearLayout(this);
            ov.setOrientation(android.widget.LinearLayout.VERTICAL);
            ov.setGravity(android.view.Gravity.CENTER);
            ov.setBackgroundColor(Color.argb(185, 10, 15, 30));

            android.widget.LinearLayout box = new android.widget.LinearLayout(this);
            box.setOrientation(android.widget.LinearLayout.VERTICAL);
            box.setGravity(android.view.Gravity.CENTER);
            box.setMinimumWidth(dpToPx(200));
            box.setPadding(dpToPx(28), dpToPx(24), dpToPx(28), dpToPx(24));
            box.setBackground(makeRoundBg(Color.parseColor("#161F33"), 22, Color.argb(55, 255, 255, 255), 1));

            android.widget.ProgressBar pb = new android.widget.ProgressBar(this);
            box.addView(pb, new android.widget.LinearLayout.LayoutParams(dpToPx(36), dpToPx(36)));

            nhCountryLoadingTv = new TextView(this);
            nhCountryLoadingTv.setText(msg);
            nhCountryLoadingTv.setTextColor(Color.WHITE);
            nhCountryLoadingTv.setTextSize(15f);
            nhCountryLoadingTv.setSingleLine(true);
            nhCountryLoadingTv.setGravity(android.view.Gravity.CENTER);
            nhCountryLoadingTv.setTypeface(null, android.graphics.Typeface.BOLD);
            nhCountryLoadingTv.setPadding(0, dpToPx(14), 0, 0);
            box.addView(nhCountryLoadingTv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            ov.addView(box, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            d.setContentView(ov);
            android.view.Window w = d.getWindow();
            if (w != null) {
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            }
            nhCountryLoadingDlg = d;
            if (!isFinishing() && !isDestroyed()) d.show();
        } catch (Throwable ignored) {}
    }

    private void dismissCountryLoadingDialog() {
        try {
            if (nhCountryLoadingDlg != null) {
                if (nhCountryLoadingDlg.isShowing()) nhCountryLoadingDlg.dismiss();
                nhCountryLoadingDlg = null;
            }
        } catch (Throwable ignored) {}
    }

    private void markCountryTaskDone() {
        runOnUiThread(() -> {
            if (pendingCountryTasks > 0) pendingCountryTasks--;
            if (pendingCountryTasks <= 0) {
                dismissCountryLoadingDialog();
            }
        });
    }

    private void maybeShowFirstTimeCountryOnboarding() {
        try {
            android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            if (sp.getBoolean("country_confirmed", false)) return;
        } catch (Throwable ignored) { return; }

        final boolean dk = false; // v82: Always crisp, clean White Native Country Selection!
        final int accentCol = getActiveAccentColor(false);
        final int softShadow = Color.argb(20, 15, 23, 42);
        final int activeShadow = Color.argb(56, Color.red(accentCol), Color.green(accentCol), Color.blue(accentCol));
        final String[] pickedCode = new String[]{ "GLOBAL" };
        final java.util.ArrayList<View> rowViews = new java.util.ArrayList<>();
        final java.util.ArrayList<TextView> chkViews = new java.util.ArrayList<>();
        final java.util.ArrayList<TextView> nameViews = new java.util.ArrayList<>();

        final android.app.Dialog dlg = new android.app.Dialog(this, android.R.style.Theme_NoTitleBar);
        dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dlg.setCancelable(false);
        dlg.setCanceledOnTouchOutside(false);

        android.widget.LinearLayout root = new android.widget.LinearLayout(this);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#FFFFFF"));
        root.setClipChildren(true);
        root.setClipToPadding(true);
        int safeTopPx = Math.max(statusInsetPx, dpToPx(36)) + dpToPx(14);
        int safeBotPx = Math.max(navInsetPx, dpToPx(24)) + dpToPx(16);
        root.setPadding(dpToPx(18), safeTopPx, dpToPx(18), safeBotPx);

        // Luminous Liquid Glass Header Block
        android.widget.LinearLayout hdrRow = new android.widget.LinearLayout(this);
        hdrRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        hdrRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        FrameLayout globePod = makeGradientIconBox("globe", "#38BDF8", "#2563EB", 44, 22, 15, Color.argb(95, 37, 99, 235));
        android.widget.LinearLayout.LayoutParams gpLp = new android.widget.LinearLayout.LayoutParams(dpToPx(44), dpToPx(44));
        gpLp.rightMargin = dpToPx(12);
        hdrRow.addView(globePod, gpLp);

        android.widget.LinearLayout hdrTxt = new android.widget.LinearLayout(this);
        hdrTxt.setOrientation(android.widget.LinearLayout.VERTICAL);
        TextView titleTv = new TextView(this);
        titleTv.setText("Choose Your Country");
        titleTv.setTextColor(dk ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A"));
        titleTv.setTextSize(23f);
        titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
        TextView subHdr = new TextView(this);
        subHdr.setText("Tailors live weather, news, markets & local feeds");
        subHdr.setTextColor(dk ? Color.parseColor("#94A3B8") : Color.parseColor("#475569"));
        subHdr.setTextSize(12.8f);
        subHdr.setPadding(0, dpToPx(2), 0, 0);
        hdrTxt.addView(titleTv);
        hdrTxt.addView(subHdr);
        hdrRow.addView(hdrTxt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        android.widget.LinearLayout.LayoutParams hrLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hrLp.bottomMargin = dpToPx(14);
        root.addView(hdrRow, hrLp);

        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sv.setClipToPadding(true);
        sv.setClipChildren(true);
        android.widget.LinearLayout listCol = new android.widget.LinearLayout(this);
        listCol.setOrientation(android.widget.LinearLayout.VERTICAL);
        listCol.setPadding(dpToPx(2), dpToPx(4), dpToPx(2), dpToPx(10));

        Runnable refreshRows = () -> {
            for (int i = 0; i < COUNTRY_PROFILES.length; i++) {
                boolean s = COUNTRY_PROFILES[i][0].equals(pickedCode[0]);
                rowViews.get(i).setBackground(s
                    ? makeRoundBg(Color.argb(24, Color.red(accentCol), Color.green(accentCol), Color.blue(accentCol)), 18, accentCol, 2)
                    : makeRoundBg(Color.parseColor("#F8FAFC"), 18, Color.parseColor("#E2E8F0"), 1));
                chkViews.get(i).setVisibility(s ? View.VISIBLE : View.INVISIBLE);
                nameViews.get(i).setTextColor(s ? accentCol : Color.parseColor("#0F172A"));
            }
        };

        for (int i = 0; i < COUNTRY_PROFILES.length; i++) {
            final String[] cp = COUNTRY_PROFILES[i];
            if (i == 0) listCol.addView(makeSectionHdr(dk, "SOUTH ASIA & NEIGHBORS"));
            if (i == 8) listCol.addView(makeSectionHdr(dk, "GLOBAL REGIONS"));

            android.widget.LinearLayout row = new android.widget.LinearLayout(this);
            row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(dpToPx(14), dpToPx(13), dpToPx(14), dpToPx(13));

            FrameLayout flagBox = new FrameLayout(this);
            flagBox.setBackground(makeLiquidGlassSurface(
                dk ? Color.parseColor("#2A354D") : Color.parseColor("#FFFFFF"),
                dk ? Color.parseColor("#1F283B") : Color.parseColor("#E6ECF5"),
                10, dk ? Color.argb(46, 255, 255, 255) : Color.argb(245, 255, 255, 255), 1,
                Color.argb(110, 255, 255, 255)));
            applyLiquidElevation(flagBox, 2, softShadow);
            if (Build.VERSION.SDK_INT >= 21) {
                flagBox.setOutlineProvider(new ViewOutlineProvider() {
                    @Override public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(10));
                    }
                });
                flagBox.setClipToOutline(true);
            }
            TextView flTv = new TextView(this);
            flTv.setText(cp[2]);
            flTv.setTextColor(dk ? Color.WHITE : Color.BLACK);
            flTv.setTextSize(18f);
            flTv.setGravity(android.view.Gravity.CENTER);
            flagBox.addView(flTv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            if (cp[3] != null && !cp[3].isEmpty()) {
                android.widget.ImageView fIv = new android.widget.ImageView(this);
                fIv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                fIv.setVisibility(View.GONE);
                flagBox.addView(fIv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                loadImageAsync("https://flagcdn.com/w80/" + cp[3] + ".png", fIv);
            }
            android.widget.LinearLayout.LayoutParams fbLp = new android.widget.LinearLayout.LayoutParams(dpToPx(40), dpToPx(28));
            fbLp.rightMargin = dpToPx(13);
            row.addView(flagBox, fbLp);

            android.widget.LinearLayout txtCol = new android.widget.LinearLayout(this);
            txtCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView nameTv = new TextView(this);
            nameTv.setText(cp[1]);
            nameTv.setTextColor(dk ? Color.WHITE : Color.parseColor("#0F172A"));
            nameTv.setTextSize(15f);
            nameTv.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView subTv = new TextView(this);
            subTv.setText(cp[4] + " \u00B7 " + cp[7]);
            subTv.setTextColor(dk ? Color.parseColor("#94A3B8") : Color.parseColor("#475569"));
            subTv.setTextSize(11.8f);
            subTv.setPadding(0, dpToPx(1), 0, 0);
            txtCol.addView(nameTv);
            txtCol.addView(subTv);
            row.addView(txtCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView chk = new TextView(this);
            chk.setText("\u2713");
            chk.setTextColor(Color.WHITE);
            chk.setTextSize(13f);
            chk.setTypeface(null, android.graphics.Typeface.BOLD);
            chk.setGravity(android.view.Gravity.CENTER);
            chk.setBackground(makeLiquidAccentPill(Color.parseColor("#3B82F6"), Color.parseColor("#2563EB"), 99));
            applyLiquidElevation(chk, 3, activeShadow);
            row.addView(chk, new android.widget.LinearLayout.LayoutParams(dpToPx(28), dpToPx(28)));

            rowViews.add(row);
            chkViews.add(chk);
            nameViews.add(nameTv);
            row.setOnClickListener(v -> {
                pickedCode[0] = cp[0];
                refreshRows.run();
            });
            android.widget.LinearLayout.LayoutParams rlp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dpToPx(10);
            listCol.addView(row, rlp);
        }
        refreshRows.run();
        sv.addView(listCol);
        root.addView(sv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView confirmBtn = new TextView(this);
        confirmBtn.setText("Confirm & Continue");
        confirmBtn.setTextColor(Color.WHITE);
        confirmBtn.setTextSize(15.5f);
        confirmBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        confirmBtn.setGravity(android.view.Gravity.CENTER);
        confirmBtn.setPadding(dpToPx(18), dpToPx(15), dpToPx(18), dpToPx(15));
        confirmBtn.setBackground(makeLiquidAccentPill(Color.parseColor("#3B82F6"), Color.parseColor("#2563EB"), 20));
        applyLiquidElevation(confirmBtn, 8, activeShadow);
        android.widget.LinearLayout.LayoutParams blp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dpToPx(14);
        confirmBtn.setOnClickListener(v -> {
            try {
                getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit()
                    .putBoolean("country_confirmed", true).apply();
            } catch (Throwable ignored) {}
            try { dlg.dismiss(); } catch (Throwable ignored) {}
            applySelectedCountry(pickedCode[0]);
        });
        root.addView(confirmBtn, blp);

        dlg.setContentView(root);
        android.view.Window win = dlg.getWindow();
        if (win != null) {
            int barCol = dk ? Color.parseColor("#0D0D0F") : Color.parseColor("#E6EEFB");
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(barCol));
            if (Build.VERSION.SDK_INT >= 21) {
                win.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                win.setStatusBarColor(barCol);
                win.setNavigationBarColor(dk ? Color.parseColor("#0D0D0F") : Color.parseColor("#E3EAF7"));
            }
            if (Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController ic = win.getInsetsController();
                if (ic != null) {
                    int fl = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                           | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    ic.setSystemBarsAppearance(dk ? 0 : fl, fl);
                }
            } else if (Build.VERSION.SDK_INT >= 23) {
                win.getDecorView().setSystemUiVisibility(dk ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }
        mainHandler.post(() -> {
            try { if (!isFinishing() && !isDestroyed()) dlg.show(); } catch (Throwable ignored) {}
        });

        // Auto-detect IP Country via geojs.io (defaults to GLOBAL if unmapped or offline)
        if (suggestionExecutor != null) {
            suggestionExecutor.execute(() -> {
                String detected = "GLOBAL";
                try {
                    String geo = httpGetText("https://get.geojs.io/v1/ip/geo.json", 4000);
                    if (geo != null && geo.contains("{")) {
                        org.json.JSONObject g = new org.json.JSONObject(geo);
                        String cc = g.optString("country_code", "").trim().toUpperCase(java.util.Locale.US);
                        for (String[] cp : COUNTRY_PROFILES) {
                            if (cp[0].equals(cc)) { detected = cc; break; }
                        }
                    }
                } catch (Throwable ignored) {}
                final String fDet = detected;
                runOnUiThread(() -> {
                    if (dlg.isShowing()) {
                        pickedCode[0] = fDet;
                        refreshRows.run();
                    }
                });
            });
        }
    }

    private void openNativeCountryPickerDialog() {
        try {
            final boolean dk = nativeToolbarDark || nativeWpEffectiveDark;
            final int accentCol = getActiveAccentColor(dk);
            final int softShadow = dk ? Color.argb(95, 0, 0, 0) : Color.argb(30, 15, 23, 42);
            final int activeShadow = Color.argb(dk ? 120 : 72, Color.red(accentCol), Color.green(accentCol), Color.blue(accentCol));
            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createBaseNativeSheet(false, "Select Country / Region", null, 0, null, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            body.addView(makeSectionHdr(dk, "SOUTH ASIA & NEIGHBORS"));
            for (int i = 0; i < COUNTRY_PROFILES.length; i++) {
                if (i == 8) body.addView(makeSectionHdr(dk, "GLOBAL REGIONS"));
                final String[] cp = COUNTRY_PROFILES[i];
                final boolean sel = cp[0].equals(activeCountryCode);

                android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setPadding(dpToPx(14), dpToPx(13), dpToPx(14), dpToPx(13));
                row.setBackground(sel
                    ? makeLiquidGlassCardSelected(dk, 20, accentCol)
                    : makeLiquidGlassCard(dk, 20));
                applyLiquidElevation(row, sel ? 6 : 3, sel ? activeShadow : softShadow);

                FrameLayout flagBox = new FrameLayout(this);
                flagBox.setBackground(makeLiquidGlassSurface(
                    dk ? Color.parseColor("#2A354D") : Color.parseColor("#FFFFFF"),
                    dk ? Color.parseColor("#1F283B") : Color.parseColor("#E6ECF5"),
                    10, dk ? Color.argb(46, 255, 255, 255) : Color.argb(245, 255, 255, 255), 1,
                    Color.argb(110, 255, 255, 255)));
                applyLiquidElevation(flagBox, 2, softShadow);
                if (Build.VERSION.SDK_INT >= 21) {
                    flagBox.setOutlineProvider(new ViewOutlineProvider() {
                        @Override public void getOutline(View view, Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(10));
                        }
                    });
                    flagBox.setClipToOutline(true);
                }
                TextView flTv = new TextView(this);
                flTv.setText(cp[2]);
                flTv.setTextColor(dk ? Color.WHITE : Color.BLACK);
                flTv.setTextSize(17.5f);
                flTv.setGravity(android.view.Gravity.CENTER);
                flagBox.addView(flTv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                if (cp[3] != null && !cp[3].isEmpty()) {
                    android.widget.ImageView fIv = new android.widget.ImageView(this);
                    fIv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                    fIv.setVisibility(View.GONE);
                    flagBox.addView(fIv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    loadImageAsync("https://flagcdn.com/w80/" + cp[3] + ".png", fIv);
                }
                android.widget.LinearLayout.LayoutParams fbLp = new android.widget.LinearLayout.LayoutParams(dpToPx(38), dpToPx(26));
                fbLp.rightMargin = dpToPx(12);
                row.addView(flagBox, fbLp);

                android.widget.LinearLayout txtCol = new android.widget.LinearLayout(this);
                txtCol.setOrientation(android.widget.LinearLayout.VERTICAL);
                TextView nameTv = new TextView(this);
                nameTv.setText(cp[1]);
                nameTv.setTextColor(sel
                    ? (dk ? Color.parseColor("#93C5FD") : Color.parseColor("#1D4ED8"))
                    : (dk ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A")));
                nameTv.setTextSize(15f);
                nameTv.setTypeface(null, android.graphics.Typeface.BOLD);
                TextView subTv = new TextView(this);
                subTv.setText(cp[4] + " \u00B7 " + cp[7] + " \u00B7 " + cp[12]);
                subTv.setTextColor(dk ? Color.parseColor("#94A3B8") : Color.parseColor("#475569"));
                subTv.setTextSize(11.8f);
                subTv.setSingleLine(true);
                txtCol.addView(nameTv);
                txtCol.addView(subTv);
                row.addView(txtCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (sel) {
                    TextView chk = new TextView(this);
                    chk.setText("\u2713");
                    chk.setTextColor(Color.WHITE);
                    chk.setTextSize(12.5f);
                    chk.setTypeface(null, android.graphics.Typeface.BOLD);
                    chk.setGravity(android.view.Gravity.CENTER);
                    chk.setBackground(makeLiquidAccentPill(Color.parseColor("#3B82F6"), Color.parseColor("#2563EB"), 99));
                    applyLiquidElevation(chk, 3, activeShadow);
                    row.addView(chk, new android.widget.LinearLayout.LayoutParams(dpToPx(26), dpToPx(26)));
                }

                row.setOnClickListener(v -> {
                    dlg.dismiss();
                    if (!cp[0].equals(activeCountryCode)) {
                        applySelectedCountry(cp[0]);
                    }
                });
                addSpacedRow(body, row);
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    private void applySelectedCountry(String code) {
        activeCountryCode = code;
        userManuallySetCountry = true;
        try {
            getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit()
                .putString("country_code", activeCountryCode)
                .putBoolean("country_manual", true)
                .apply();
            getSharedPreferences("smart_native_cache", MODE_PRIVATE).edit().clear().apply();
        } catch (Throwable ignored) {}

        updateHeaderCountryFlag();
        nhMktUsMode = false;
        nhMktNifty = 0; nhMktSensex = 0; nhMktSp500 = 0; nhMktNasdaq = 0;
        renderNativeMarketValues();
        nhCachedNews.clear();
        nhCachedVideos.clear();

        String[] cp = getActiveCountryProfile();
        pendingCountryTasks = 4;
        showCountryLoadingDialog("Loading " + cp[1] + "\u2026");
        mainHandler.postDelayed(() -> {
            pendingCountryTasks = 0;
            dismissCountryLoadingDialog();
        }, 8500L);

        // Refresh ALL Home Cards (Live IP Weather, Country Markets, News, Your Day, Trending, Watch)
        loadNativeHomeWeather();
        loadNativeHomeMarkets();
        loadNativeHomeNews(nhActiveCat);
        new LumenBridge().fetchYourDayAutoData();
        new LumenBridge().fetchTrendingGallery();
    }

    private void openNativeInterestsDialog() {
        try {
            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createBaseNativeSheet(nativeToolbarDark, "Your Interests", null, 0, null, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];
            String[] topics = new String[]{ "Tech", "Finance", "India", "Cricket", "World", "Science", "Entertainment", "Business" };
            for (final String tp : topics) {
                boolean isOn = nhInterests.contains(tp);
                addSpacedRow(body, makeNativeSwitchRow(nativeToolbarDark, tp, "Show in For You headlines", isOn, on -> {
                    if (on) nhInterests.add(tp);
                    else if (nhInterests.size() > 1) nhInterests.remove(tp);
                    if (!"foryou".equals(nhActiveCat)) {
                        boolean stillActive = false;
                        for (String s : nhInterests) if (s.toLowerCase(java.util.Locale.US).equals(nhActiveCat)) stillActive = true;
                        if (!stillActive) nhActiveCat = "foryou";
                    }
                    rebuildHomeCategoryPills();
                    loadNativeHomeNews(nhActiveCat);
                }));
            }


            dlg.show();
        } catch (Throwable ignored) {}
    }

    private java.util.ArrayList<String[]> parseRssWithPhotos(String feedUrl, String defaultSource, int limit) {
        java.util.ArrayList<String[]> out = new java.util.ArrayList<>();
        try {
            String xml = httpGetText(feedUrl, 5500);
            Matcher itemM = Pattern.compile("<item>(.*?)</item>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE).matcher(xml);
            while (itemM.find() && out.size() < limit) {
                String blk = itemM.group(1);
                Matcher tm = Pattern.compile("<title>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</title>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE).matcher(blk);
                Matcher lm = Pattern.compile("<link>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</link>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE).matcher(blk);
                String rawT = tm.find() ? tm.group(1).replaceAll("<[^>]+>", "").trim() : "";
                if (!rawT.isEmpty()) {
                    try {
                        rawT = android.text.Html.fromHtml(rawT, android.text.Html.FROM_HTML_MODE_LEGACY).toString().trim();
                    } catch (Throwable ignored) {}
                }
                String link = lm.find() ? lm.group(1).trim() : "";
                if (rawT.isEmpty() || !link.startsWith("http")) continue;

                String img = "";
                String decodedBlk = blk.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&");
                Matcher m0 = Pattern.compile("<(?:StoryImage|fullimage|thumbimage|image)[^>]*>(?:<!\\[CDATA\\[)?\\s*(https?://[^<\\s\\]]+)", Pattern.CASE_INSENSITIVE).matcher(decodedBlk);
                if (m0.find()) img = m0.group(1).trim();
                if (img.isEmpty()) {
                    Matcher m1 = Pattern.compile("<media:content[^>]+url=[\"'](https?://[^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(decodedBlk);
                    if (m1.find()) img = m1.group(1).trim();
                }
                if (img.isEmpty()) {
                    Matcher m2 = Pattern.compile("<media:thumbnail[^>]+url=[\"'](https?://[^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(decodedBlk);
                    if (m2.find()) img = m2.group(1).trim();
                }
                if (img.isEmpty()) {
                    Matcher m3 = Pattern.compile("<enclosure[^>]+url=[\"'](https?://[^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(decodedBlk);
                    if (m3.find()) img = m3.group(1).trim();
                }
                if (img.isEmpty()) {
                    Matcher m4 = Pattern.compile("<img[^>]+src=[\"'](https?://[^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(decodedBlk);
                    if (m4.find()) img = m4.group(1).trim();
                }
                img = img.replace("&amp;", "&");
                if (img.contains("ichef.bbci.co.uk") && img.contains("/240/")) img = img.replace("/240/", "/624/");
                String src = defaultSource;
                int dashIdx = rawT.lastIndexOf(" - ");
                if (dashIdx > 8 && dashIdx < rawT.length() - 3) {
                    src = rawT.substring(dashIdx + 3).trim();
                    rawT = rawT.substring(0, dashIdx).trim();
                }
                out.add(new String[]{ rawT, src, link, img });
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private void saveNewsToDiskCache(String cat, java.util.List<String[]> items) {
        if (items == null || items.isEmpty()) return;
        try {
            org.json.JSONArray arr = new org.json.JSONArray();
            int n = Math.min(20, items.size());
            for (int i = 0; i < n; i++) {
                String[] it = items.get(i);
                org.json.JSONObject o = new org.json.JSONObject();
                o.put("t", it[0]); o.put("s", it[1]); o.put("u", it[2]); o.put("i", it.length > 3 ? it[3] : "");
                arr.put(o);
            }
            android.content.SharedPreferences.Editor ed = getSharedPreferences("smart_native_cache", MODE_PRIVATE).edit();
            ed.putString("news_" + cat, arr.toString());
            ed.putString("news_last_any", arr.toString());
            ed.apply();
        } catch (Throwable ignored) {}
    }

    private java.util.ArrayList<String[]> loadNewsFromDiskCache(String cat) {
        java.util.ArrayList<String[]> out = new java.util.ArrayList<>();
        try {
            android.content.SharedPreferences sp = getSharedPreferences("smart_native_cache", MODE_PRIVATE);
            String raw = sp.getString("news_" + cat, "");
            if (raw.isEmpty()) raw = sp.getString("news_last_any", "");
            if (!raw.isEmpty()) {
                org.json.JSONArray arr = new org.json.JSONArray(raw);
                for (int i = 0; i < arr.length(); i++) {
                    org.json.JSONObject o = arr.optJSONObject(i);
                    if (o != null) out.add(new String[]{ o.optString("t", ""), o.optString("s", "News"), o.optString("u", ""), o.optString("i", "") });
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private void renderHomeNewsList(final java.util.List<String[]> list) {
        if (nhNewsList == null || list == null || list.isEmpty()) return;
        nhNewsList.removeAllViews();
        boolean dk = nativeWpEffectiveDark;
        int ink1 = dk ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
        int ink2 = dk ? Color.parseColor("#CBD5E1") : Color.parseColor("#64748B");
        int divC = dk ? Color.argb(32, 255, 255, 255) : Color.argb(20, 15, 23, 42);
        int showCount = Math.min(4, list.size());
        for (int i = 0; i < showCount; i++) {
            final String[] it = list.get(i);
            android.widget.LinearLayout row = new android.widget.LinearLayout(MainActivity.this);
            row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(0, dpToPx(12), 0, dpToPx(12));

            android.widget.LinearLayout txtCol = new android.widget.LinearLayout(MainActivity.this);
            txtCol.setOrientation(android.widget.LinearLayout.VERTICAL);

            TextView tv = new TextView(MainActivity.this);
            tv.setText(it[0]);
            tv.setTag("nhInk1");
            tv.setTextColor(ink1);
            tv.setTextSize(14f);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            tv.setMaxLines(2);
            tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            txtCol.addView(tv);

            TextView meta = new TextView(MainActivity.this);
            meta.setText(it[1]);
            meta.setTag("nhInk2");
            meta.setTextColor(ink2);
            meta.setTextSize(12f);
            meta.setSingleLine(true);
            meta.setPadding(0, dpToPx(5), 0, 0);
            txtCol.addView(meta);

            android.widget.LinearLayout.LayoutParams tLp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tLp.rightMargin = dpToPx(12);
            row.addView(txtCol, tLp);

            FrameLayout thumb = new FrameLayout(MainActivity.this);
            thumb.setTag("nhNewsThumbSoft");
            thumb.setBackground(makeRoundBg(dk ? Color.parseColor("#252E42") : Color.parseColor("#E5E7EB"), 14, 0, 0));
            if (Build.VERSION.SDK_INT >= 21) {
                thumb.setOutlineProvider(new ViewOutlineProvider() {
                    @Override public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(14));
                    }
                });
                thumb.setClipToOutline(true);
            }
            NativeLineIconView np = new NativeLineIconView(MainActivity.this, "newspaper", dk ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"), 1.6f);
            FrameLayout.LayoutParams nlp = new FrameLayout.LayoutParams(dpToPx(24), dpToPx(24));
            nlp.gravity = android.view.Gravity.CENTER;
            thumb.addView(np, nlp);

            android.widget.ImageView photoIv = new android.widget.ImageView(MainActivity.this);
            photoIv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            photoIv.setVisibility(View.GONE);
            thumb.addView(photoIv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            loadNewsPhotoWithFallback(it.length > 3 ? it[3] : "", it[2], photoIv);

            row.addView(thumb, new android.widget.LinearLayout.LayoutParams(dpToPx(64), dpToPx(64)));
            row.setOnClickListener(v -> emitToolbarAction("navigate", it[2]));
            nhNewsList.addView(row);
            if (i < showCount - 1) {
                View d = new View(MainActivity.this);
                d.setTag("nhDivider");
                d.setBackgroundColor(divC);
                nhNewsList.addView(d, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
            }
        }
    }

    private void loadNativeHomeNews(final String cat) {
        if (nhNewsList == null) return;
        // 1. Show cached news IMMEDIATELY (0ms, works even completely offline!)
        java.util.ArrayList<String[]> diskCached = loadNewsFromDiskCache(cat);
        if (!diskCached.isEmpty()) {
            nhCachedNews.clear();
            nhCachedNews.addAll(diskCached);
            renderHomeNewsList(diskCached);
        }
        if (suggestionExecutor == null) return;
        suggestionExecutor.execute(() -> {
            final java.util.ArrayList<String[]> enList = new java.util.ArrayList<>();
            final java.util.ArrayList<String[]> hiList = new java.util.ArrayList<>();

            String[] cp = getActiveCountryProfile();
            String cc = cp[0];
            boolean isIndia = "IN".equals(cc);
            // 1. Always load English news for the selected region
            String enFeed = cp[11];
            String enSrc  = cp[12];
            if ("tech".equals(cat)) { enFeed = isIndia ? "https://feeds.feedburner.com/gadgets360-latest" : "https://www.theverge.com/rss/index.xml"; enSrc = isIndia ? "Gadgets 360" : "The Verge"; }
            else if ("finance".equals(cat) || "business".equals(cat)) { enFeed = isIndia ? "https://timesofindia.indiatimes.com/rssfeeds/1898055.cms" : "https://feeds.bbci.co.uk/news/business/rss.xml"; enSrc = isIndia ? "TOI Business" : "BBC Business"; }
            else if ("world".equals(cat)) { enFeed = "https://feeds.bbci.co.uk/news/world/rss.xml"; enSrc = "BBC World"; }
            else if ("india".equals(cat)) { enFeed = isIndia ? "https://timesofindia.indiatimes.com/rssfeeds/-2128936835.cms" : cp[11]; enSrc = isIndia ? "Times of India" : cp[12]; }
            else if ("cricket".equals(cat)) { enFeed = "https://timesofindia.indiatimes.com/rssfeeds/4719148.cms"; enSrc = "Sports News"; }
            else if ("science".equals(cat)) { enFeed = "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml"; enSrc = "BBC Science"; }
            else if ("entertainment".equals(cat)) { enFeed = isIndia ? "https://timesofindia.indiatimes.com/rssfeeds/1081479906.cms" : "https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml"; enSrc = isIndia ? "TOI Entertainment" : "BBC Entertainment"; }
            enList.addAll(parseRssWithPhotos(enFeed, enSrc, 10));
            if (enList.size() < 4) {
                String gl = cp[13];
                enList.addAll(parseRssWithPhotos("https://news.google.com/rss?hl=en-" + gl + "&gl=" + gl + "&ceid=" + gl + ":en", cp[1] + " News", 8));
            }

            // 2. Automatically load Regional Language news based on selected Country
            if (isIndia) {
                String hiFeed = "https://navbharattimes.indiatimes.com/rssfeedsdefault.cms";
                String hiSrc  = "नवभारत टाइम्स";
                if ("tech".equals(cat)) { hiFeed = "https://navbharattimes.indiatimes.com/tech/rssfeedsection/2027848.cms"; hiSrc = "NBT टेक"; }
                else if ("finance".equals(cat) || "business".equals(cat)) { hiFeed = "https://navbharattimes.indiatimes.com/business/rssfeedsection/2279786.cms"; hiSrc = "NBT बिज़नेस"; }
                else if ("world".equals(cat)) { hiFeed = "https://feeds.bbci.co.uk/hindi/international/rss.xml"; hiSrc = "BBC हिंदी"; }
                else if ("india".equals(cat)) { hiFeed = "https://feeds.bbci.co.uk/hindi/india/rss.xml"; hiSrc = "BBC हिंदी"; }
                else if ("cricket".equals(cat)) { hiFeed = "https://navbharattimes.indiatimes.com/sports/cricket/rssfeedsection/2279793.cms"; hiSrc = "NBT क्रिकेट"; }
                else if ("science".equals(cat)) { hiFeed = "https://feeds.bbci.co.uk/hindi/science/rss.xml"; hiSrc = "BBC विज्ञान"; }
                else if ("entertainment".equals(cat)) { hiFeed = "https://navbharattimes.indiatimes.com/movie-masti/rssfeedsection/2279796.cms"; hiSrc = "NBT मनोरंजन"; }
                hiList.addAll(parseRssWithPhotos(hiFeed, hiSrc, 10));
                if (hiList.size() < 4) {
                    hiList.addAll(parseRssWithPhotos("https://feeds.bbci.co.uk/hindi/rss.xml", "BBC हिंदी", 8));
                }
            } else if ("PK".equals(cc)) {
                hiList.addAll(parseRssWithPhotos("https://feeds.bbci.co.uk/urdu/rss.xml", "BBC Urdu", 10));
            } else if ("BD".equals(cc)) {
                hiList.addAll(parseRssWithPhotos("https://feeds.bbci.co.uk/bengali/rss.xml", "BBC Bangla", 10));
            } else if ("NP".equals(cc)) {
                hiList.addAll(parseRssWithPhotos("https://feeds.bbci.co.uk/nepali/rss.xml", "BBC नेपाली", 10));
            } else if ("LK".equals(cc)) {
                hiList.addAll(parseRssWithPhotos("https://feeds.bbci.co.uk/sinhala/rss.xml", "BBC Sinhala", 10));
            } else if ("MM".equals(cc)) {
                hiList.addAll(parseRssWithPhotos("https://feeds.bbci.co.uk/burmese/rss.xml", "BBC Burmese", 10));
            } else if ("AE".equals(cc)) {
                hiList.addAll(parseRssWithPhotos("https://feeds.bbci.co.uk/arabic/rss.xml", "BBC Arabic", 10));
            }

            // Interleave Hindi & English when both ON so user gets balanced bilingual feed
            final java.util.ArrayList<String[]> merged = new java.util.ArrayList<>();
            int maxN = Math.max(enList.size(), hiList.size());
            for (int i = 0; i < maxN; i++) {
                if (i < enList.size()) merged.add(enList.get(i));
                if (i < hiList.size()) merged.add(hiList.get(i));
            }
            if (merged.isEmpty()) {
                merged.addAll(parseRssWithPhotos("https://news.google.com/rss?hl=en-IN&gl=IN&ceid=IN:en", "Top News", 8));
            }

            if (merged.isEmpty()) {
                markCountryTaskDone();
                return;
            }
            saveNewsToDiskCache(cat, merged);
            markCountryTaskDone();
            runOnUiThread(() -> {
                nhCachedNews.clear();
                nhCachedNews.addAll(merged);
                renderHomeNewsList(merged);
            });
        });
    }

    /** Exact v25 3-Orb Luminous Radial Light Liquid Glass Drawable (120Hz Native Canvas!) */
    private android.graphics.drawable.Drawable makeV25LiquidGlassBg(boolean dark) {
        return new android.graphics.drawable.Drawable() {
            private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            @Override
            public void draw(android.graphics.Canvas c) {
                android.graphics.Rect b = getBounds();
                float w = b.width(), h = b.height();
                if (w <= 0 || h <= 0) return;
                paint.setShader(null);
                paint.setColor(dark ? Color.parseColor("#060913") : Color.parseColor("#F4F7FC"));
                c.drawRect(b, paint);

                paint.setShader(new android.graphics.RadialGradient(
                    w * 0.14f, h * 0.07f, Math.max(w, h) * 0.52f,
                    dark ? Color.argb(78, 79, 70, 229) : Color.argb(72, 56, 152, 255),
                    Color.TRANSPARENT, android.graphics.Shader.TileMode.CLAMP));
                c.drawRect(b, paint);

                paint.setShader(new android.graphics.RadialGradient(
                    w * 0.92f, h * 0.32f, Math.max(w, h) * 0.48f,
                    dark ? Color.argb(68, 124, 58, 237) : Color.argb(58, 99, 102, 241),
                    Color.TRANSPARENT, android.graphics.Shader.TileMode.CLAMP));
                c.drawRect(b, paint);

                paint.setShader(new android.graphics.RadialGradient(
                    w * 0.14f, h * 0.78f, Math.max(w, h) * 0.46f,
                    dark ? Color.argb(52, 6, 182, 212) : Color.argb(50, 0, 112, 235),
                    Color.TRANSPARENT, android.graphics.Shader.TileMode.CLAMP));
                c.drawRect(b, paint);
                paint.setShader(null);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.OPAQUE; }
        };
    }

    // 12 System Wallpapers (6 Offline Art + 6 Colour Gradients) with tailored Adaptive Palette:
    // {id, name, grad1, grad2, grad3, isDarkTone("1"/"0"), accentHex, tintCardHex, backdropHex}
    private static final String[][] NATIVE_ART_WPS = new String[][]{
        {"art_html_glass", "Liquid Glass",  "#DCEBFA", "#EEF2FC", "#E6EAFA", "0", "#4C4ACA", "#FFFFFF", "#EEF3FC"},
        {"art_rose_prism", "Rose Prism",    "#FBCFE8", "#FAF5FF", "#FED7AA", "0", "#DB2777", "#FFF5F8", "#FCEEF5"},
        {"art_mint_aura",  "Emerald Mist",  "#CCFBF1", "#F0FDF4", "#E0E7FF", "0", "#059669", "#F2FDF9", "#ECFAF5"},
        {"art_aurora",     "Aurora Glass",  "#A78BFA", "#60A5FA", "#F9A8D4", "0", "#4F46E5", "#F8F6FF", "#ECE9FE"},
        {"art_dusk",       "Pure Black",    "#000000", "#000000", "#000000", "1", "#FFFFFF", "#000000", "#000000"},
        {"art_waves",      "Silk Waves",    "#0EA5E9", "#2563EB", "#4F46E5", "1", "#7DD3FC", "#0F294D", "#0E2242"}
    };

    private static final String[][] NATIVE_GRAD_WPS = new String[][]{
        {"grad_rose",     "Sunset Rose",    "#FF9A9E", "#FAD0C4", "#FBC2EB", "0", "#E11D48", "#FFF5F6", "#FDE8EC"},
        {"grad_ocean",    "Deep Ocean",     "#0F2027", "#203A43", "#2C5364", "1", "#38BDF8", "#102833", "#0E222B"},
        {"grad_lavender", "Lavender Silk",  "#E0C3FC", "#B8C6FB", "#8EC5FC", "0", "#6D28D9", "#F7F3FF", "#EDE8FE"},
        {"grad_emerald",  "Emerald Glow",   "#134E5E", "#3D7E6E", "#71B280", "1", "#6EE7B7", "#12383E", "#103136"},
        {"grad_amber",    "Warm Amber",     "#F6D365", "#F9B975", "#FDA085", "0", "#D97706", "#FFFBEB", "#FEF3C7"},
        {"grad_slate",    "Midnight Slate", "#141E30", "#243B55", "#4B1248", "1", "#A78BFA", "#162033", "#121B2B"}
    };

    // 18 HD 1080p Internet Wallpapers with tone metadata + live Bitmap pixel luminance adaptation!
    // {id, name, fb1, fb2, url, tone("light"/"dark")}
    private static final String[][] NATIVE_NET_WPS = new String[][]{
        {"net_01", "Alpine Peaks",    "#1E3C72", "#2A5298", "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=1080&h=2400&fit=crop&q=90&auto=format", "light"},
        {"net_02", "Northern Lights", "#0F2027", "#2C5364", "https://images.unsplash.com/photo-1531366936337-7c912a4589a7?w=1080&h=2400&fit=crop&q=90&auto=format", "dark"},
        {"net_03", "Ocean Coast",     "#2193B0", "#6DD5ED", "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=1080&h=2400&fit=crop&q=90&auto=format", "light"},
        {"net_04", "Misty Pines",     "#134E5E", "#71B280", "https://images.unsplash.com/photo-1448375240586-882707db888b?w=1080&h=2400&fit=crop&q=90&auto=format", "dark"},
        {"net_05", "Golden Dunes",    "#C94B4B", "#4B134F", "https://images.unsplash.com/photo-1509316975850-ff9c5deb0cd9?w=1080&h=2400&fit=crop&q=90&auto=format", "light"},
        {"net_06", "Mirror Lake",     "#373B44", "#4286F4", "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=1080&h=2400&fit=crop&q=90&auto=format", "dark"},
        {"net_07", "Neon Skyline",    "#141E30", "#243B55", "https://images.unsplash.com/photo-1519501025264-65ba15a82390?w=1080&h=2400&fit=crop&q=90&auto=format", "dark"},
        {"net_08", "Autumn Trail",    "#CB356B", "#BD3F32", "https://images.unsplash.com/photo-1507041957456-9c397ce39c97?w=1080&h=2400&fit=crop&q=90&auto=format", "dark"},
        {"net_09", "Snowy Ridge",     "#2C3E50", "#3498DB", "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=1080&h=2400&fit=crop&q=90&auto=format", "light"},
        {"net_10", "Emerald Valley",  "#11998E", "#38EF7D", "https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=1080&h=2400&fit=crop&q=90&auto=format", "light"},
        {"net_11", "Starry Canyon",   "#090D1A", "#312E81", "https://images.unsplash.com/photo-1419242902214-272b3f66ee7a?w=1080&h=2400&fit=crop&q=90&auto=format", "dark"},
        {"net_12", "Coral Sunset",    "#FF5F6D", "#FFC371", "https://images.unsplash.com/photo-1495616811223-4d98c6e9c869?w=1080&h=2400&fit=crop&q=90&auto=format", "light"},
        {"net_13", "Waterfall Mist",  "#1F4037", "#99F2C8", "https://images.unsplash.com/photo-1433086966358-54859d0ed716?w=1080&h=2400&fit=crop&q=90&auto=format", "dark"},
        {"net_14", "Cloud Sea",       "#3A7BD5", "#3A6073", "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?w=1080&h=2400&fit=crop&q=90&auto=format", "light"},
        {"net_15", "Sakura Bloom",    "#F8B500", "#FCEABB", "https://images.unsplash.com/photo-1522383225653-ed111181a951?w=1080&h=2400&fit=crop&q=90&auto=format", "light"},
        {"net_16", "Blue Glacier",    "#005C97", "#363795", "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?w=1080&h=2400&fit=crop&q=90&auto=format", "light"},
        {"net_17", "Calm Fjord",      "#134E5E", "#71B280", "https://images.unsplash.com/photo-1469474968028-56623f02e42e?w=1080&h=2400&fit=crop&q=90&auto=format", "dark"},
        {"net_18", "Tokyo Glow",      "#232526", "#414345", "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?w=1080&h=2400&fit=crop&q=90&auto=format", "dark"}
    };

    private String getNativeWallpaperName(String id) {
        for (String[] w : NATIVE_ART_WPS) if (w[0].equals(id)) return w[1];
        for (String[] w : NATIVE_GRAD_WPS) if (w[0].equals(id)) return w[1];
        for (String[] w : NATIVE_NET_WPS) if (w[0].equals(id)) return w[1];
        return "Liquid Glass";
    }

    private String getNextNativeWallpaperId(String cur) {
        java.util.ArrayList<String> all = new java.util.ArrayList<>();
        for (String[] w : NATIVE_ART_WPS) all.add(w[0]);
        for (String[] w : NATIVE_GRAD_WPS) all.add(w[0]);
        for (String[] w : NATIVE_NET_WPS) all.add(w[0]);
        int idx = all.indexOf(cur);
        return all.get((idx + 1) % all.size());
    }

    private void loadAdaptiveInternetWallpaper(final String url, final android.widget.ImageView target, final String expectedWpId) {
        if (url == null || url.isEmpty() || target == null) return;
        android.graphics.Bitmap cached = nativeImgCache.get(url);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            target.setVisibility(View.VISIBLE);
            applyAdaptiveBitmapPalette(cached, expectedWpId);
            return;
        }
        if (suggestionExecutor == null) return;
        suggestionExecutor.execute(() -> {
            try {
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(7000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14)");
                try (java.io.InputStream is = conn.getInputStream()) {
                    final android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeStream(is);
                    if (bmp != null) {
                        nativeImgCache.put(url, bmp);
                        runOnUiThread(() -> {
                            if (expectedWpId.equals(nativeActiveWpId)) {
                                target.setImageBitmap(bmp);
                                target.setVisibility(View.VISIBLE);
                                applyAdaptiveBitmapPalette(bmp, expectedWpId);
                            }
                        });
                    }
                } finally { conn.disconnect(); }
            } catch (Throwable ignored) {}
        });
    }

    /** Fast 16x16 Bitmap pixel sampler for Adaptive Internet Wallpaper Liquid Glass colors! */
    private void applyAdaptiveBitmapPalette(android.graphics.Bitmap bmp, String expectedWpId) {
        if (bmp == null || bmp.isRecycled() || !expectedWpId.equals(nativeActiveWpId)) return;
        try {
            int w = bmp.getWidth(), h = bmp.getHeight();
            long rSum = 0, gSum = 0, bSum = 0, cnt = 0;
            int stepX = Math.max(1, w / 16), stepY = Math.max(1, h / 16);
            for (int y = 0; y < h; y += stepY) {
                for (int x = 0; x < w; x += stepX) {
                    int px = bmp.getPixel(x, y);
                    rSum += Color.red(px);
                    gSum += Color.green(px);
                    bSum += Color.blue(px);
                    cnt++;
                }
            }
            if (cnt == 0) return;
            int avgR = (int)(rSum / cnt), avgG = (int)(gSum / cnt), avgB = (int)(bSum / cnt);
            double lum = (0.299 * avgR + 0.587 * avgG + 0.114 * avgB);
            boolean photoDark = nativeToolbarDark;
            nhDominantColor = Color.rgb(avgR, avgG, avgB);
            nativeWpEffectiveDark = photoDark;
            if (photoDark) {
                int rD = Math.max(14, Math.min(42, avgR / 3));
                int gD = Math.max(18, Math.min(48, avgG / 3));
                int bD = Math.max(28, Math.min(64, avgB / 3));
                nativeWpCardBgColor = Color.argb(176, rD, gD, bD);
                nativeWpPillBgColor = Color.argb(172, rD, gD, bD);
                nativeWpBorderColor = Color.argb(66, 255, 255, 255);
                nativeWpAccentColor = Color.parseColor("#93C5FD");
                nativeWpBackdropColor = Color.rgb(rD, gD, bD);
            } else {
                int rL = Math.min(255, (avgR + 255 * 3) / 4);
                int gL = Math.min(255, (avgG + 255 * 3) / 4);
                int bL = Math.min(255, (avgB + 255 * 3) / 4);
                nativeWpCardBgColor = Color.argb(178, rL, gL, bL);
                nativeWpPillBgColor = Color.argb(174, rL, gL, bL);
                nativeWpBorderColor = Color.argb(232, 255, 255, 255);
                nativeWpAccentColor = Color.parseColor("#4C4ACA");
                nativeWpBackdropColor = Color.rgb(rL, gL, bL);
            }
            applyCurrentHomeGlassPalette();
            styleNativeToolbar();
        } catch (Throwable ignored) {}
    }

    private void applyNativeWallpaper(String wpId, boolean persist) {
        if (wpId != null && !wpId.isEmpty()) nativeActiveWpId = wpId;
        if (persist) {
            try {
                getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit()
                    .putString("wp_id", nativeActiveWpId).apply();
            } catch (Throwable ignored) {}
        }
        if (nativeHomeRoot == null) return;

        // Clear any previous color filter on background image
        if (nativeHomeBgImg != null) nativeHomeBgImg.clearColorFilter();

        // v86: Chrome Home or Android Eye-Comfort Matte uses clean solid background without busy photo wallpaper
        if (isChromeHomeLayout() || isAndroidUiStyle()) {
            if (nativeHomeBgImg != null) nativeHomeBgImg.setVisibility(View.GONE);
            boolean dark = nativeToolbarDark;
            boolean amoled = dark && isAmoledBlackEnabled();
            nativeWpEffectiveDark = dark;
            int bgCol = dark ? (amoled ? Color.BLACK : Color.parseColor("#141517")) : Color.parseColor("#E6EAEF");
            nativeHomeRoot.setBackgroundColor(bgCol);
            configureSystemWpPalette(dark, "#0A84FF", dark ? "#242629" : "#FFFFFF", dark ? "#141517" : "#E6EAEF");
            applyHomeLayoutVisibility();
            applyCurrentHomeGlassPalette();
            styleNativeToolbar();
            return;
        }
        applyHomeLayoutVisibility();

        // 1. Check 6 Offline Art Wallpapers
        for (String[] w : NATIVE_ART_WPS) {
            if (w[0].equals(nativeActiveWpId)) {
                if (nativeHomeBgImg != null) nativeHomeBgImg.setVisibility(View.GONE);
                boolean dark = nativeToolbarDark;
                nativeWpEffectiveDark = dark;
                if ("art_html_glass".equals(w[0])) {
                    nativeHomeRoot.setBackground(makeV25LiquidGlassBg(nativeToolbarDark));
                } else {
                    int c1 = Color.parseColor(w[2]), c2 = Color.parseColor(w[3]), c3 = Color.parseColor(w[4]);
                    if (nativeToolbarDark && "0".equals(w[5])) {
                        // Optimize light wallpapers smoothly for Night Mode
                        c1 = darkenColor(c1, 0.24f); c2 = darkenColor(c2, 0.20f); c3 = darkenColor(c3, 0.24f);
                    }
                    nativeHomeRoot.setBackground(new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{ c1, c2, c3 }));
                }
                configureSystemWpPalette(dark, w[6], w[7], w[8]);
                applyCurrentHomeGlassPalette();
                styleNativeToolbar();
                return;
            }
        }

        // 2. Check 6 Colour Gradients
        for (String[] w : NATIVE_GRAD_WPS) {
            if (w[0].equals(nativeActiveWpId)) {
                if (nativeHomeBgImg != null) nativeHomeBgImg.setVisibility(View.GONE);
                boolean dark = nativeToolbarDark;
                nativeWpEffectiveDark = dark;
                int c1 = Color.parseColor(w[2]), c2 = Color.parseColor(w[3]), c3 = Color.parseColor(w[4]);
                if (nativeToolbarDark && "0".equals(w[5])) {
                    c1 = darkenColor(c1, 0.24f); c2 = darkenColor(c2, 0.20f); c3 = darkenColor(c3, 0.24f);
                }
                nativeHomeRoot.setBackground(new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{ c1, c2, c3 }));
                configureSystemWpPalette(dark, w[6], w[7], w[8]);
                applyCurrentHomeGlassPalette();
                styleNativeToolbar();
                return;
            }
        }

        // 3. Check 18 Adaptive Internet Wallpapers
        for (String[] w : NATIVE_NET_WPS) {
            if (w[0].equals(nativeActiveWpId)) {
                boolean dark = nativeToolbarDark;
                nativeWpEffectiveDark = dark;
                nativeHomeRoot.setBackground(new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                    new int[]{ Color.parseColor(w[2]), Color.parseColor(w[3]) }));
                configureSystemWpPalette(dark, dark ? "#93C5FD" : "#4C4ACA", dark ? "#141D2E" : "#FFFFFF", dark ? "#101726" : "#EEF3FC");
                applyCurrentHomeGlassPalette();
                styleNativeToolbar();
                if (nativeHomeBgImg != null) {
                    if (nativeToolbarDark) {
                        nativeHomeBgImg.setColorFilter(Color.argb(115, 11, 16, 29), android.graphics.PorterDuff.Mode.SRC_ATOP);
                    }
                    nativeHomeBgImg.setImageDrawable(null);
                    nativeHomeBgImg.setVisibility(View.GONE);
                    loadAdaptiveInternetWallpaper(w[4], nativeHomeBgImg, w[0]);
                }
                return;
            }
        }

        // Fallback to Liquid Glass
        if (nativeHomeBgImg != null) nativeHomeBgImg.setVisibility(View.GONE);
        nativeWpEffectiveDark = nativeToolbarDark;
        nativeHomeRoot.setBackground(makeV25LiquidGlassBg(nativeToolbarDark));
        configureSystemWpPalette(nativeToolbarDark, "#4C4ACA", "#FFFFFF", "#EEF3FC");
        applyCurrentHomeGlassPalette();
        styleNativeToolbar();
    }

    private int darkenColor(int color, float factor) {
        return Color.rgb(
            Math.max(10, Math.round(Color.red(color) * factor)),
            Math.max(14, Math.round(Color.green(color) * factor)),
            Math.max(24, Math.round(Color.blue(color) * factor)));
    }


    // =========================================================================
    // SMART BROWSER v72: ACCENT THEME ENGINE, AMOLED, PER-SITE, PDF, TRANSLATE, BOOKMARKS HTML
    // =========================================================================
    private String getAccentThemeKey() {
        return getSharedPreferences("smart_native_prefs", MODE_PRIVATE).getString("accent_theme", "ocean");
    }

    private void setAccentThemeKey(String key) {
        getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit().putString("accent_theme", key).apply();
        applyNativeWallpaper(nativeActiveWpId, false);
        styleNativeToolbar();
    }

    private boolean isAmoledBlackEnabled() {
        return getSharedPreferences("smart_native_prefs", MODE_PRIVATE).getBoolean("amoled_black", false);
    }

    private void setAmoledBlackEnabled(boolean on) {
        getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit().putBoolean("amoled_black", on).apply();
        applyNativeWallpaper(nativeActiveWpId, false);
        styleNativeToolbar();
    }

    private int getActiveAccentColor(boolean dark) {
        if (nativeToolbarIncognito) return Color.parseColor("#A855F7");
        String k = getAccentThemeKey();
        if ("dynamic".equals(k) && Build.VERSION.SDK_INT >= 31) {
            try {
                return getColor(dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600);
            } catch (Throwable ignored) {}
        }
        switch (k) {
            case "emerald": return Color.parseColor(dark ? "#34D399" : "#10B981");
            case "coral":   return Color.parseColor(dark ? "#FB923C" : "#F97316");
            case "violet":  return Color.parseColor(dark ? "#818CF8" : "#6366F1");
            case "rose":    return Color.parseColor(dark ? "#F472B6" : "#EC4899");
            case "mono":    return Color.parseColor(dark ? "#E2E8F0" : "#1F2937");
            case "ocean":
            default:        return Color.parseColor(dark ? "#60A5FA" : "#0A84FF");
        }
    }

    private String getActiveAccentName() {
        switch (getAccentThemeKey()) {
            case "dynamic": return "Material You";
            case "emerald": return "Emerald";
            case "coral":   return "Sunset Coral";
            case "violet":  return "Violet";
            case "rose":    return "Rose";
            case "mono":    return "Monochrome";
            default:        return "Ocean Blue";
        }
    }

    private String getCurrentHostKey() {
        try {
            if (nativeCurrentPageUrl == null || nativeCurrentPageUrl.isEmpty()) return "";
            String h = Uri.parse(nativeCurrentPageUrl).getHost();
            return h != null ? h.toLowerCase(java.util.Locale.US).replaceFirst("^www\\.", "") : "";
        } catch (Throwable e) { return ""; }
    }

    private org.json.JSONObject getPerSiteMap() {
        try {
            String raw = getSharedPreferences("smart_native_prefs", MODE_PRIVATE).getString("per_site_prefs_json", "{}");
            return new org.json.JSONObject(raw);
        } catch (Throwable e) { return new org.json.JSONObject(); }
    }

    private void savePerSitePref(String host, String key, Object val) {
        if (host == null || host.isEmpty()) return;
        try {
            org.json.JSONObject all = getPerSiteMap();
            org.json.JSONObject site = all.optJSONObject(host);
            if (site == null) site = new org.json.JSONObject();
            site.put(key, val);
            all.put(host, site);
            getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit().putString("per_site_prefs_json", all.toString()).apply();
        } catch (Throwable ignored) {}
    }

    private boolean isCurrentSiteAdWhitelisted() {
        String h = getCurrentHostKey();
        if (h.isEmpty()) return false;
        org.json.JSONObject s = getPerSiteMap().optJSONObject(h);
        return s != null && s.optBoolean("ad_whitelist", false);
    }

    private void openPerSiteSettingsDialog() {
        final String host = getCurrentHostKey();
        if (host.isEmpty() || nativeToolbarOnHome) {
            Toast.makeText(this, "Open a website first to customize site settings", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            final boolean isDark = nativeToolbarDark;
            org.json.JSONObject site = getPerSiteMap().optJSONObject(host);
            if (site == null) site = new org.json.JSONObject();
            boolean whitelisted = site.optBoolean("ad_whitelist", false);
            int siteZoom = site.optInt("zoom", pageZoomPercent);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, host, null, 0, null, "Done", false, 0.58f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            body.addView(makeSectionHdr(isDark, "PER-SITE CONTROLS"));
            android.widget.LinearLayout grp = makeGroupedCardContainer(isDark);
            grp.addView(makeGroupedIconSwitchRow(isDark, "shield", "#10B981", "#059669", "Allow Ads on This Site", "Whitelist " + host + " from Ad Shield", whitelisted, on -> {
                savePerSitePref(host, "ad_whitelist", on);
                Toast.makeText(this, on ? ("Ad Shield paused for " + host) : ("Ad Shield active for " + host), Toast.LENGTH_SHORT).show();
                if (activeContentWebView != null) activeContentWebView.reload();
            }));
            grp.addView(makeGroupedDivider(isDark));
            grp.addView(makeGroupedIconNavRow(isDark, "zoom_in", "#0A84FF", "#006EE6", "Site Text Zoom (" + siteZoom + "%)", "Tap to cycle 90% · 100% · 115% · 130%", 0, false, v -> {
                int nextZ = siteZoom < 100 ? 100 : (siteZoom < 115 ? 115 : (siteZoom < 130 ? 130 : 90));
                savePerSitePref(host, "zoom", nextZ);
                if (activeContentWebView != null) {
                    try { activeContentWebView.getSettings().setTextZoom(nextZ); } catch (Throwable ignored) {}
                }
                Toast.makeText(this, host + " zoom: " + nextZ + "%", Toast.LENGTH_SHORT).show();
                dlg.dismiss();
            }));
            addSpacedRow(body, grp);
            dlg.show();
        } catch (Throwable ignored) {}
    }

    private void saveCurrentPageAsPdf() {
        if (nativeToolbarOnHome || activeContentWebView == null) {
            Toast.makeText(this, "Open a website first to save as PDF", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            android.print.PrintManager pm = (android.print.PrintManager) getSystemService(android.content.Context.PRINT_SERVICE);
            if (pm == null) return;
            String title = activeContentWebView.getTitle();
            if (title == null || title.trim().isEmpty()) title = "SmartBrowser_Page";
            String jobName = title.replaceAll("[^a-zA-Z0-9._ -]", "_");
            android.print.PrintDocumentAdapter adapter = activeContentWebView.createPrintDocumentAdapter(jobName);
            pm.print(jobName, adapter, new android.print.PrintAttributes.Builder().build());
        } catch (Throwable e) {
            Toast.makeText(this, "Unable to export PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void translateCurrentPage() {
        if (nativeToolbarOnHome || activeContentWebView == null || nativeCurrentPageUrl == null || !nativeCurrentPageUrl.startsWith("http")) {
            Toast.makeText(this, "Open a website first to translate", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            final boolean isDark = nativeToolbarDark || nativeToolbarIncognito;
            final int ink1 = isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
            final int ink2 = isDark ? Color.parseColor("#A1A1AA") : Color.parseColor("#475569");
            final int acc  = getActiveAccentColor(isDark);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Translate Page", null, 0, null, "Close", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            // Restore Original Page button
            TextView origBtn = new TextView(this);
            origBtn.setText("↺  Restore Original Language");
            origBtn.setTextColor(acc);
            origBtn.setTextSize(13.5f);
            origBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            origBtn.setGravity(android.view.Gravity.CENTER);
            origBtn.setBackground(makeRoundBg(Color.argb(isDark ? 36 : 22, Color.red(acc), Color.green(acc), Color.blue(acc)), 16, acc, 1));
            origBtn.setPadding(dpToPx(14), dpToPx(11), dpToPx(14), dpToPx(11));
            origBtn.setOnClickListener(v -> {
                dlg.dismiss();
                if (activeContentWebView != null) {
                    activeContentWebView.evaluateJavascript(
                        "(function(){if(!window.__sbOrigNodes)return;for(var i=0;i<window.__sbOrigNodes.length;i++){try{window.__sbOrigNodes[i].n.nodeValue=window.__sbOrigNodes[i].t;}catch(e){}}window.__sbOrigNodes=null;})();",
                        null);
                    Toast.makeText(MainActivity.this, "Restored original page", Toast.LENGTH_SHORT).show();
                }
            });
            addSpacedRow(body, origBtn);

            final String[][] langs = new String[][]{
                {"hi", "हिन्दी (Hindi)"},
                {"en", "English"},
                {"bn", "বাংলা (Bengali)"},
                {"ta", "தமிழ் (Tamil)"},
                {"te", "తెలుగు (Telugu)"},
                {"mr", "मराठी (Marathi)"},
                {"gu", "ગુજરાતી (Gujarati)"},
                {"ur", "اردو (Urdu)"},
                {"pa", "ਪੰਜਾਬੀ (Punjabi)"},
                {"kn", "ಕನ್ನಡ (Kannada)"},
                {"ml", "മലയാളം (Malayalam)"},
                {"ne", "नेपाली (Nepali)"},
                {"ar", "العربية (Arabic)"},
                {"es", "Español (Spanish)"},
                {"fr", "Français (French)"},
                {"de", "Deutsch (German)"},
                {"pt", "Português (Portuguese)"},
                {"ru", "Русский (Russian)"},
                {"ja", "日本語 (Japanese)"},
                {"ko", "한국어 (Korean)"},
                {"zh-CN", "中文 (Chinese)"}
            };

            android.widget.LinearLayout grp = makeGroupedCardContainer(isDark);
            for (int i = 0; i < langs.length; i++) {
                final String code = langs[i][0];
                final String name = langs[i][1];
                android.widget.LinearLayout r = new android.widget.LinearLayout(this);
                r.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                r.setGravity(android.view.Gravity.CENTER_VERTICAL);
                r.setPadding(dpToPx(15), dpToPx(12), dpToPx(15), dpToPx(12));
                TextView tv = new TextView(this);
                tv.setText(name);
                tv.setTextColor(ink1);
                tv.setTextSize(14f);
                tv.setTypeface(null, android.graphics.Typeface.BOLD);
                r.addView(tv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView cd = new TextView(this);
                cd.setText(code.toUpperCase(java.util.Locale.US));
                cd.setTextColor(ink2);
                cd.setTextSize(11.5f);
                r.addView(cd);
                r.setOnClickListener(v -> {
                    dlg.dismiss();
                    runInPageTranslation(code, name);
                });
                grp.addView(r);
                if (i < langs.length - 1) grp.addView(makeGroupedDivider(isDark));
            }
            addSpacedRow(body, grp);
            dlg.show();
        } catch (Throwable ignored) {}
    }

    private void runInPageTranslation(final String targetLang, final String langLabel) {
        final WebView wv = activeContentWebView;
        if (wv == null) return;
        Toast.makeText(this, "Translating to " + langLabel + "…", Toast.LENGTH_SHORT).show();
        String extractJs = "(function(){"
            + "if(window.__sbOrigNodes){for(var k=0;k<window.__sbOrigNodes.length;k++){try{window.__sbOrigNodes[k].n.nodeValue=window.__sbOrigNodes[k].t;}catch(e){}}}"
            + "var out=[],nodes=[];"
            + "var w=document.createTreeWalker(document.body||document.documentElement,NodeFilter.SHOW_TEXT,null,false);"
            + "var nd;while((nd=w.nextNode())&&nodes.length<180){"
            + "var p=nd.parentNode;if(!p)continue;var tag=p.nodeName;"
            + "if(tag==='SCRIPT'||tag==='STYLE'||tag==='NOSCRIPT'||tag==='TEXTAREA'||tag==='CODE'||tag==='PRE')continue;"
            + "var s=(nd.nodeValue||'').trim();if(s.length<2||s.length>450)continue;"
            + "nodes.push({n:nd,t:nd.nodeValue});out.push(s);"
            + "}window.__sbOrigNodes=nodes;return JSON.stringify(out);})();";
        wv.evaluateJavascript(extractJs, rawJson -> {
            if (rawJson == null || "null".equals(rawJson)) return;
            new Thread(() -> {
                try {
                    String unquoted = new org.json.JSONTokener(rawJson).nextValue().toString();
                    org.json.JSONArray arr = new org.json.JSONArray(unquoted);
                    int n = arr.length();
                    if (n == 0) return;
                    final String[] translated = new String[n];
                    int idx = 0;
                    while (idx < n) {
                        StringBuilder batch = new StringBuilder();
                        int start = idx;
                        while (idx < n && (batch.length() + arr.optString(idx, "").length()) < 1400 && (idx - start) < 18) {
                            if (idx > start) batch.append("\n||SB_SEP||\n");
                            batch.append(arr.optString(idx, "").replace("\n", " "));
                            idx++;
                        }
                        String urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl="
                            + java.net.URLEncoder.encode(targetLang, "UTF-8")
                            + "&dt=t&q=" + java.net.URLEncoder.encode(batch.toString(), "UTF-8");
                        java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(urlStr).openConnection();
                        conn.setConnectTimeout(7000);
                        conn.setReadTimeout(7000);
                        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                        java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream(), "UTF-8"));
                        StringBuilder resp = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) resp.append(line);
                        br.close();
                        conn.disconnect();
                        org.json.JSONArray rootArr = new org.json.JSONArray(resp.toString());
                        org.json.JSONArray segs = rootArr.optJSONArray(0);
                        StringBuilder joined = new StringBuilder();
                        if (segs != null) {
                            for (int s = 0; s < segs.length(); s++) {
                                org.json.JSONArray seg = segs.optJSONArray(s);
                                if (seg != null && !seg.isNull(0)) joined.append(seg.optString(0, ""));
                            }
                        }
                        String[] parts = joined.toString().split("\\s*\\|\\|SB_SEP\\|\\|\\s*", -1);
                        for (int j = start; j < idx; j++) {
                            int pi = j - start;
                            translated[j] = (pi < parts.length && !parts[pi].trim().isEmpty()) ? parts[pi].trim() : arr.optString(j, "");
                        }
                    }
                    org.json.JSONArray outArr = new org.json.JSONArray();
                    for (String t : translated) outArr.put(t != null ? t : "");
                    final String applyPayload = outArr.toString();
                    runOnUiThread(() -> {
                        if (wv != null) {
                            wv.evaluateJavascript(
                                "(function(arr){if(!window.__sbOrigNodes)return;for(var i=0;i<arr.length&&i<window.__sbOrigNodes.length;i++){try{if(arr[i])window.__sbOrigNodes[i].n.nodeValue=arr[i];}catch(e){}}})(" + applyPayload + ");",
                                null);
                        }
                    });
                } catch (Throwable e) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Translation failed — check connection", Toast.LENGTH_SHORT).show());
                }
            }).start();
        });
    }

    private String resolveActiveUserAgent() {
        android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
        String preset = sp.getString("ua_preset", "default");
        if (desktopMode || "desktop".equals(preset)) return DESKTOP_UA;
        if ("iphone".equals(preset)) return "Mozilla/5.0 (iPhone; CPU iPhone OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Mobile/15E148 Safari/604.1";
        if ("ipad".equals(preset)) return "Mozilla/5.0 (iPad; CPU OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Mobile/15E148 Safari/604.1";
        if ("custom".equals(preset)) {
            String cu = sp.getString("ua_custom", "").trim();
            if (!cu.isEmpty()) return cu;
        }
        return mobileUa;
    }

    private void refreshAddressBarUrlText() {
        boolean showFull = getSharedPreferences("smart_native_prefs", MODE_PRIVATE).getBoolean("show_full_url", false);
        String url = nativeCurrentPageUrl != null ? nativeCurrentPageUrl : "";
        String disp = nativeToolbarOnHome ? "" : (showFull ? url : url.replaceFirst("^https?://(www\\.|m\\.)?", ""));
        if (!showFull && disp.endsWith("/")) disp = disp.substring(0, disp.length() - 1);
        nativeToolbarUpdatingInput = true;
        if (nativeDockInput != null && !nativeDockInput.hasFocus()) nativeDockInput.setText(disp);
        if (nativeTopInput != null && !nativeTopInput.hasFocus()) nativeTopInput.setText(disp);
        nativeToolbarUpdatingInput = false;
    }

    private String resolveSmartDownloadFileName(String url, String contentDisposition, String mimeType) {
        String name = null;
        if (contentDisposition != null && !contentDisposition.isEmpty()) {
            try {
                java.util.regex.Matcher mUtf = java.util.regex.Pattern.compile("filename\\*=UTF-8''([^;]+)", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(contentDisposition);
                if (mUtf.find()) {
                    name = java.net.URLDecoder.decode(mUtf.group(1).trim(), "UTF-8");
                } else {
                    java.util.regex.Matcher mStd = java.util.regex.Pattern.compile("filename=\"?([^\";]+)\"?", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(contentDisposition);
                    if (mStd.find()) name = mStd.group(1).trim();
                }
            } catch (Throwable ignored) {}
        }
        if (name == null || name.isEmpty()) {
            name = URLUtil.guessFileName(url, contentDisposition, mimeType);
        }
        if (name != null && name.toLowerCase(java.util.Locale.US).endsWith(".bin")) {
            String lowUrl = url != null ? url.toLowerCase(java.util.Locale.US) : "";
            String lowCd = contentDisposition != null ? contentDisposition.toLowerCase(java.util.Locale.US) : "";
            String lowMime = mimeType != null ? mimeType.toLowerCase(java.util.Locale.US) : "";
            String[] knownExts = new String[]{".xapk", ".apks", ".apk", ".pdf", ".mp4", ".mkv", ".mp3", ".zip", ".rar", ".jpg", ".png", ".webp"};
            String matched = null;
            for (String ext : knownExts) {
                if (lowCd.contains(ext) || lowUrl.contains(ext)) { matched = ext; break; }
            }
            if (matched == null && (lowMime.contains("android.package-archive") || lowMime.contains("vnd.android.package"))) {
                matched = ".apk";
            }
            if (matched != null) {
                name = name.substring(0, name.length() - 4) + matched;
            }
        }
        return name != null ? name : "download.bin";
    }

    private void attachSearchSuggestionsWatcher(final android.widget.EditText et, final boolean isTopBar) {
        if (et == null) return;
        et.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) mainHandler.postDelayed(this::hideSearchSuggestionsOverlay, 160);
        });
        et.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                if (nativeToolbarUpdatingInput || !et.hasFocus()) return;
                final String q = s != null ? s.toString().trim() : "";
                if (pendingSuggestTask != null) mainHandler.removeCallbacks(pendingSuggestTask);
                if (q.length() < 2 || q.startsWith("http://") || q.startsWith("https://")) {
                    hideSearchSuggestionsOverlay();
                    return;
                }
                final int seq = ++suggestSeq;
                pendingSuggestTask = () -> fetchOnlineSuggestions(q, seq, et, isTopBar);
                mainHandler.postDelayed(pendingSuggestTask, 180);
            }
        });
    }

    private void fetchOnlineSuggestions(final String q, final int seq, final android.widget.EditText et, final boolean isTopBar) {
        new Thread(() -> {
            try {
                String urlStr = "https://suggestqueries.google.com/complete/search?client=firefox&q=" + java.net.URLEncoder.encode(q, "UTF-8");
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(urlStr).openConnection();
                conn.setConnectTimeout(3500);
                conn.setReadTimeout(3500);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                conn.disconnect();
                org.json.JSONArray rootArr = new org.json.JSONArray(sb.toString());
                org.json.JSONArray sugArr = rootArr.optJSONArray(1);
                if (sugArr == null || sugArr.length() == 0) {
                    runOnUiThread(this::hideSearchSuggestionsOverlay);
                    return;
                }
                final java.util.ArrayList<String> list = new java.util.ArrayList<>();
                for (int i = 0; i < Math.min(6, sugArr.length()); i++) {
                    String item = sugArr.optString(i, "").trim();
                    if (!item.isEmpty()) list.add(item);
                }
                runOnUiThread(() -> {
                    if (seq != suggestSeq || !et.hasFocus()) return;
                    showSearchSuggestionsOverlay(list, et, isTopBar);
                });
            } catch (Throwable ignored) {}
        }).start();
    }

    private void showSearchSuggestionsOverlay(final java.util.List<String> list, final android.widget.EditText et, final boolean isTopBar) {
        try {
            if (rootLayout == null || list == null || list.isEmpty()) { hideSearchSuggestionsOverlay(); return; }
            boolean isDark = nativeToolbarDark || nativeToolbarIncognito;
            int ink1 = isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
            int ink2 = isDark ? Color.parseColor("#A1A1AA") : Color.parseColor("#64748B");

            if (nativeSuggestOverlay == null) {
                nativeSuggestOverlay = new android.widget.LinearLayout(this);
                nativeSuggestOverlay.setOrientation(android.widget.LinearLayout.VERTICAL);
                rootLayout.addView(nativeSuggestOverlay);
            }
            nativeSuggestOverlay.removeAllViews();
            nativeSuggestOverlay.setBackground(makeLiquidSheetSurface(isDark, 20));
            nativeSuggestOverlay.setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6));
            applyLiquidElevation(nativeSuggestOverlay, 12, isDark ? Color.argb(140, 0, 0, 0) : Color.argb(50, 15, 23, 42));

            for (int i = 0; i < list.size(); i++) {
                final String sug = list.get(i);
                android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setPadding(dpToPx(12), dpToPx(10), dpToPx(10), dpToPx(10));

                FrameLayout ic = makeIconBox("search", ink2, Color.TRANSPARENT, 24, 15, 99);
                android.widget.LinearLayout.LayoutParams icLp = new android.widget.LinearLayout.LayoutParams(dpToPx(24), dpToPx(24));
                icLp.rightMargin = dpToPx(10);
                row.addView(ic, icLp);

                TextView tv = new TextView(this);
                tv.setText(sug);
                tv.setTextColor(ink1);
                tv.setTextSize(14f);
                tv.setSingleLine(true);
                tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                row.addView(tv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView fillBtn = new TextView(this);
                fillBtn.setText("↖");
                fillBtn.setTextColor(ink2);
                fillBtn.setTextSize(16f);
                fillBtn.setPadding(dpToPx(10), dpToPx(4), dpToPx(6), dpToPx(4));
                fillBtn.setOnClickListener(v -> {
                    et.setText(sug);
                    et.setSelection(sug.length());
                });
                row.addView(fillBtn);

                row.setOnClickListener(v -> {
                    hideSearchSuggestionsOverlay();
                    hideSoftKeyboard(et);
                    et.clearFocus();
                    emitToolbarAction("navigate", sug);
                });
                nativeSuggestOverlay.addView(row);
                if (i < list.size() - 1) nativeSuggestOverlay.addView(makeGroupedDivider(isDark));
            }

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = dpToPx(14);
            lp.rightMargin = dpToPx(14);
            if (isTopBar) {
                lp.gravity = android.view.Gravity.TOP;
                lp.topMargin = statusInsetPx + dpToPx(60);
            } else {
                lp.gravity = android.view.Gravity.BOTTOM;
                int dockH = (nativeDockWrap != null && nativeDockWrap.getHeight() > 0) ? nativeDockWrap.getHeight() : dpToPx(124);
                lp.bottomMargin = Math.max(imeInsetPx, 0) + dockH + dpToPx(6);
            }
            nativeSuggestOverlay.setLayoutParams(lp);
            nativeSuggestOverlay.setVisibility(View.VISIBLE);
            bringToFrontIfNeeded(nativeSuggestOverlay);
        } catch (Throwable ignored) {}
    }

    private void hideSearchSuggestionsOverlay() {
        if (nativeSuggestOverlay != null) {
            nativeSuggestOverlay.setVisibility(View.GONE);
        }
    }

    private void saveCurrentPageOfflineMht() {
        if (nativeToolbarOnHome || activeContentWebView == null || nativeCurrentPageUrl == null || !nativeCurrentPageUrl.startsWith("http")) {
            Toast.makeText(this, "Open a website first to download page", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String rawTitle = (activePageTitle != null && !activePageTitle.trim().isEmpty()) ? activePageTitle.trim() : "Webpage";
            String safeName = rawTitle.replaceAll("[\\/:*?\"<>|]", " ").replaceAll("\\s+", " ").trim();
            if (safeName.length() > 54) safeName = safeName.substring(0, 54).trim();
            if (safeName.isEmpty()) safeName = "Webpage";
            final String displayFileName = safeName + ".mht";

            java.io.File tmpDir = new java.io.File(getCacheDir(), "mht_tmp");
            if (!tmpDir.exists()) tmpDir.mkdirs();
            final java.io.File tmpFile = new java.io.File(tmpDir, "page_" + System.currentTimeMillis() + ".mht");

            Toast.makeText(this, "Saving page offline…", Toast.LENGTH_SHORT).show();
            activeContentWebView.saveWebArchive(tmpFile.getAbsolutePath(), false, value -> {
                if (value != null && !value.isEmpty()) {
                    new Thread(() -> {
                        SmartDownloadManager.DownloadItem saved = SmartDownloadManager
                            .getInstance(MainActivity.this)
                            .registerSavedOfflineFile(new java.io.File(value), displayFileName, "multipart/related");
                        runOnUiThread(() -> {
                            if (saved != null) {
                                Toast.makeText(MainActivity.this, "Saved to Downloads: " + saved.fileName, Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(MainActivity.this, "Unable to save page to Downloads", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }).start();
                } else {
                    Toast.makeText(MainActivity.this, "Unable to save page offline", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Throwable e) {
            Toast.makeText(this, "Unable to save page offline", Toast.LENGTH_SHORT).show();
        }
    }

    private void openDownloadedItemSmart(SmartDownloadManager.DownloadItem item) {
        if (item == null || item.savedUri == null || item.savedUri.isEmpty()) {
            Toast.makeText(this, "File not ready yet", Toast.LENGTH_SHORT).show();
            return;
        }
        String fn = item.fileName != null ? item.fileName.toLowerCase(java.util.Locale.US) : "";
        if (fn.endsWith(".mht") || fn.endsWith(".mhtml")) {
            try {
                if (activeContentWebView != null) {
                    activeContentWebView.getSettings().setAllowContentAccess(true);
                    activeContentWebView.getSettings().setAllowFileAccess(true);
                    String targetUri = item.savedUri.startsWith("content://") ? item.savedUri : ("file://" + item.savedUri);
                    activeContentWebView.loadUrl(targetUri);
                    nativeToolbarOnHome = false;
                    if (nativeHomeRoot != null) nativeHomeRoot.setVisibility(View.GONE);
                    styleNativeToolbar();
                    updateNativeToolbarLayout();
                    Toast.makeText(this, "Opened offline page: " + item.fileName, Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (Throwable ignored) {}
        }
        SmartDownloadManager.getInstance(this).openFile(this, item);
    }

    private void openNativeUserAgentDialog(final boolean isDark) {
        try {
            final android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            final String curPreset = sp.getString("ua_preset", "default");
            final String curCustom = sp.getString("ua_custom", "");
            final int ink1 = isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
            final int ink2 = isDark ? Color.parseColor("#A1A1AA") : Color.parseColor("#475569");
            final int acc  = getActiveAccentColor(isDark);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "User Agent", null, 0, null, "Done", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            final String[][] presets = new String[][]{
                {"default", "Android Default", "Standard mobile browser UA"},
                {"desktop", "Desktop (Windows Chrome)", "Request full PC websites"},
                {"iphone",  "iPhone (Safari)", "iOS 17 Mobile Safari"},
                {"ipad",    "iPad (Safari)", "iPadOS Tablet Safari"}
            };

            android.widget.LinearLayout grp = makeGroupedCardContainer(isDark);
            for (int i = 0; i < presets.length; i++) {
                final String key = presets[i][0];
                final String lbl = presets[i][1];
                boolean sel = key.equals(curPreset);
                android.widget.LinearLayout r = new android.widget.LinearLayout(this);
                r.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                r.setGravity(android.view.Gravity.CENTER_VERTICAL);
                r.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
                android.widget.LinearLayout col = new android.widget.LinearLayout(this);
                col.setOrientation(android.widget.LinearLayout.VERTICAL);
                TextView t1 = new TextView(this); t1.setText(lbl); t1.setTextColor(sel ? acc : ink1); t1.setTextSize(14f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
                TextView t2 = new TextView(this); t2.setText(presets[i][2]); t2.setTextColor(ink2); t2.setTextSize(11.5f);
                col.addView(t1); col.addView(t2);
                r.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                if (sel) {
                    TextView ck = new TextView(this); ck.setText("✓"); ck.setTextColor(acc); ck.setTextSize(16f); ck.setTypeface(null, android.graphics.Typeface.BOLD);
                    r.addView(ck);
                }
                r.setOnClickListener(v -> {
                    sp.edit().putString("ua_preset", key).apply();
                    desktopMode = "desktop".equals(key);
                    for (WebView wv : tabWebViews.values()) applySettingsToWebView(wv);
                    if (activeContentWebView != null) {
                        applySettingsToWebView(activeContentWebView);
                        if (!nativeToolbarOnHome) activeContentWebView.reload();
                    }
                    Toast.makeText(MainActivity.this, "User Agent: " + lbl, Toast.LENGTH_SHORT).show();
                    dlg.dismiss();
                });
                grp.addView(r);
                if (i < presets.length - 1) grp.addView(makeGroupedDivider(isDark));
            }
            addSpacedRow(body, grp);

            body.addView(makeSectionHdr(isDark, "CUSTOM USER AGENT"));
            final android.widget.EditText cuEt = new android.widget.EditText(this);
            cuEt.setHint("Enter custom User-Agent string…");
            cuEt.setText(curCustom);
            cuEt.setTextColor(ink1); cuEt.setHintTextColor(ink2); cuEt.setTextSize(13f);
            cuEt.setBackground(makeLiquidGlassCard(isDark, 16));
            cuEt.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            addSpacedRow(body, cuEt);

            TextView saveCu = new TextView(this);
            saveCu.setText("Apply Custom User Agent");
            saveCu.setTextColor(Color.WHITE); saveCu.setTextSize(14f); saveCu.setTypeface(null, android.graphics.Typeface.BOLD);
            saveCu.setGravity(android.view.Gravity.CENTER);
            saveCu.setBackground(makeLiquidAccentPill(acc, acc, 99));
            saveCu.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            saveCu.setOnClickListener(v -> {
                String cu = cuEt.getText().toString().trim();
                if (cu.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Enter a User Agent string first", Toast.LENGTH_SHORT).show();
                    return;
                }
                sp.edit().putString("ua_preset", "custom").putString("ua_custom", cu).apply();
                desktopMode = false;
                for (WebView wv : tabWebViews.values()) applySettingsToWebView(wv);
                if (activeContentWebView != null) {
                    applySettingsToWebView(activeContentWebView);
                    if (!nativeToolbarOnHome) activeContentWebView.reload();
                }
                Toast.makeText(MainActivity.this, "Custom User Agent applied", Toast.LENGTH_SHORT).show();
                dlg.dismiss();
            });
            addSpacedRow(body, saveCu);
            dlg.show();
        } catch (Throwable ignored) {}
    }

    private void openNativeIncognitoLockDialog(final boolean isDark) {
        try {
            final android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            final int ink1 = isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
            final int ink2 = isDark ? Color.parseColor("#A1A1AA") : Color.parseColor("#475569");
            final int acc  = getActiveAccentColor(isDark);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Incognito Lock", null, 0, null, "Done", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            android.widget.LinearLayout swGrp = makeGroupedCardContainer(isDark);
            swGrp.addView(makeGroupedIconSwitchRow(isDark, "incognito_hat", "#A855F7", "#7C3AED", "Enable Incognito Lock", "Ask PIN or Biometric when re-entering Incognito",
                sp.getBoolean("incognito_lock_enabled", false),
                on -> {
                    sp.edit().putBoolean("incognito_lock_enabled", on).apply();
                    if (!on) incognitoUnlockedThisSession = true;
                }));
            swGrp.addView(makeGroupedDivider(isDark));
            swGrp.addView(makeGroupedIconSwitchRow(isDark, "shield", "#6366F1", "#4F46E5", "Allow Biometric Unlock", "Unlock Incognito with Fingerprint / Face",
                sp.getBoolean("incognito_lock_bio", true),
                on -> sp.edit().putBoolean("incognito_lock_bio", on).apply()));
            addSpacedRow(body, swGrp);

            body.addView(makeSectionHdr(isDark, "INCOGNITO PIN / PASSWORD"));
            final android.widget.EditText pinEt = new android.widget.EditText(this);
            String existing = sp.getString("incognito_lock_pin", "");
            pinEt.setHint(existing.isEmpty() ? "Set 4+ digit PIN or Password" : "Enter new PIN / Password to change");
            pinEt.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
            pinEt.setTextColor(ink1); pinEt.setHintTextColor(ink2); pinEt.setTextSize(15f);
            pinEt.setBackground(makeLiquidGlassCard(isDark, 16));
            pinEt.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            addSpacedRow(body, pinEt);

            TextView saveBtn = new TextView(this);
            saveBtn.setText("Save PIN / Password & Enable");
            saveBtn.setTextColor(Color.WHITE); saveBtn.setTextSize(14f); saveBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            saveBtn.setGravity(android.view.Gravity.CENTER);
            saveBtn.setBackground(makeLiquidAccentPill(acc, acc, 99));
            saveBtn.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            saveBtn.setOnClickListener(v -> {
                String p = pinEt.getText().toString().trim();
                if (p.length() < 4) {
                    Toast.makeText(MainActivity.this, "Enter at least 4 characters / digits", Toast.LENGTH_SHORT).show();
                    return;
                }
                hideSoftKeyboard(pinEt);
                sp.edit().putString("incognito_lock_pin", p).putBoolean("incognito_lock_enabled", true).apply();
                incognitoUnlockedThisSession = false;
                Toast.makeText(MainActivity.this, "Incognito Lock saved & enabled", Toast.LENGTH_SHORT).show();
                dlg.dismiss();
            });
            addSpacedRow(body, saveBtn);

            if (!existing.isEmpty()) {
                TextView clrBtn = new TextView(this);
                clrBtn.setText("Remove PIN / Password");
                clrBtn.setTextColor(Color.parseColor("#EF4444")); clrBtn.setTextSize(13.5f); clrBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                clrBtn.setGravity(android.view.Gravity.CENTER);
                clrBtn.setBackground(makeRoundBg(isDark ? Color.argb(38, 239, 68, 68) : Color.parseColor("#FFF1F2"), 99, Color.argb(72, 239, 68, 68), 1));
                clrBtn.setPadding(dpToPx(12), dpToPx(11), dpToPx(12), dpToPx(11));
                clrBtn.setOnClickListener(v -> {
                    sp.edit().remove("incognito_lock_pin").apply();
                    Toast.makeText(MainActivity.this, "Incognito PIN removed", Toast.LENGTH_SHORT).show();
                    dlg.dismiss();
                });
                addSpacedRow(body, clrBtn);
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    private void openNativeAiSettingsDialog(final boolean isDark) {
        try {
            final android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            final int ink1 = isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
            final int ink2 = isDark ? Color.parseColor("#A1A1AA") : Color.parseColor("#475569");
            final int acc  = getActiveAccentColor(isDark);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "AI Configuration", null, 0, null, "Close", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            // Provider Name (empty by default, clear label & hint)
            body.addView(makeSectionHdr(isDark, "PROVIDER NAME"));
            final android.widget.EditText nameEt = new android.widget.EditText(this);
            nameEt.setHint("Enter provider name (e.g. Gemini, ChatGPT, Groq)");
            nameEt.setText(sp.getString("ai_provider_name", ""));
            nameEt.setTextColor(ink1); nameEt.setHintTextColor(ink2); nameEt.setTextSize(13.8f); nameEt.setSingleLine(true);
            nameEt.setBackground(makeLiquidGlassCard(isDark, 16));
            nameEt.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            addSpacedRow(body, nameEt);

            // API Base URL
            body.addView(makeSectionHdr(isDark, "API BASE URL (OPENAI COMPATIBLE)"));
            final android.widget.EditText urlEt = new android.widget.EditText(this);
            urlEt.setHint("e.g. https://generativelanguage.googleapis.com/v1beta/openai");
            urlEt.setText(sp.getString("ai_base_url", ""));
            urlEt.setTextColor(ink1); urlEt.setHintTextColor(ink2); urlEt.setTextSize(13.2f); urlEt.setSingleLine(true);
            urlEt.setBackground(makeLiquidGlassCard(isDark, 16));
            urlEt.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            addSpacedRow(body, urlEt);

            // API Key row with show/hide eye toggle
            body.addView(makeSectionHdr(isDark, "API KEY"));
            android.widget.LinearLayout keyRow = new android.widget.LinearLayout(this);
            keyRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            keyRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            keyRow.setBackground(makeLiquidGlassCard(isDark, 16));
            keyRow.setPadding(dpToPx(14), dpToPx(4), dpToPx(10), dpToPx(4));
            final android.widget.EditText keyEt = new android.widget.EditText(this);
            keyEt.setHint("Paste your API key here (key only, not cURL)");
            keyEt.setText(sp.getString("ai_api_key", ""));
            keyEt.setTextColor(ink1); keyEt.setHintTextColor(ink2); keyEt.setTextSize(13.5f); keyEt.setSingleLine(true);
            keyEt.setBackground(null);
            keyEt.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
            keyRow.addView(keyEt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            final boolean[] keyVis = new boolean[]{ false };
            TextView eyeBtn = new TextView(this);
            eyeBtn.setText("Show"); eyeBtn.setTextColor(acc); eyeBtn.setTextSize(12f); eyeBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            eyeBtn.setPadding(dpToPx(8), dpToPx(8), dpToPx(6), dpToPx(8));
            eyeBtn.setOnClickListener(v -> {
                keyVis[0] = !keyVis[0];
                keyEt.setInputType(keyVis[0]
                    ? (android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)
                    : (android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD));
                eyeBtn.setText(keyVis[0] ? "Hide" : "Show");
                keyEt.setSelection(keyEt.getText().length());
            });
            keyRow.addView(eyeBtn);
            addSpacedRow(body, keyRow);

            // Model IDs list (empty by default — no outdated presets!)
            body.addView(makeSectionHdr(isDark, "MODEL ID (TYPE & TAP + TO ADD)"));
            final java.util.ArrayList<String> models = new java.util.ArrayList<>();
            String rawModels = sp.getString("ai_models_csv", "");
            for (String m : rawModels.split(",")) {
                if (!m.trim().isEmpty()) models.add(m.trim());
            }
            final String[] activeModel = new String[]{ sp.getString("ai_active_model", models.isEmpty() ? "" : models.get(0)) };

            android.widget.LinearLayout addModRow = new android.widget.LinearLayout(this);
            addModRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            addModRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            addModRow.setBackground(makeLiquidGlassCard(isDark, 16));
            addModRow.setPadding(dpToPx(14), dpToPx(4), dpToPx(8), dpToPx(4));
            final android.widget.EditText modEt = new android.widget.EditText(this);
            modEt.setHint("e.g. gemini-3.5-flash-lite, gpt-4.1-mini");
            modEt.setTextColor(ink1); modEt.setHintTextColor(ink2); modEt.setTextSize(13.5f); modEt.setSingleLine(true);
            modEt.setBackground(null);
            addModRow.addView(modEt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView plusMod = new TextView(this);
            plusMod.setText("+"); plusMod.setTextColor(acc); plusMod.setTextSize(22f); plusMod.setTypeface(null, android.graphics.Typeface.BOLD);
            plusMod.setPadding(dpToPx(10), dpToPx(4), dpToPx(10), dpToPx(4));
            addModRow.addView(plusMod);
            addSpacedRow(body, addModRow);

            final android.widget.LinearLayout modListCol = new android.widget.LinearLayout(this);
            modListCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            addSpacedRow(body, modListCol);

            final Runnable[] renderModelsRef = new Runnable[1];
            renderModelsRef[0] = () -> {
                modListCol.removeAllViews();
                if (models.isEmpty()) {
                    TextView emptyTv = new TextView(MainActivity.this);
                    emptyTv.setText("No model added yet — type a Model ID above and tap +");
                    emptyTv.setTextColor(ink2); emptyTv.setTextSize(12f);
                    emptyTv.setPadding(dpToPx(6), dpToPx(4), dpToPx(6), dpToPx(4));
                    modListCol.addView(emptyTv);
                    return;
                }
                for (int i = 0; i < models.size(); i++) {
                    final String mid = models.get(i);
                    boolean sel = mid.equals(activeModel[0]);
                    android.widget.LinearLayout mr = new android.widget.LinearLayout(MainActivity.this);
                    mr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                    mr.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    mr.setBackground(sel ? makeLiquidGlassCardSelected(isDark, 14, acc) : makeLiquidGlassCard(isDark, 14));
                    mr.setPadding(dpToPx(14), dpToPx(10), dpToPx(10), dpToPx(10));
                    TextView mt = new TextView(MainActivity.this);
                    mt.setText((sel ? "✓  " : "") + mid);
                    mt.setTextColor(sel ? acc : ink1); mt.setTextSize(13.5f); mt.setTypeface(null, android.graphics.Typeface.BOLD);
                    mr.addView(mt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    TextView delX = new TextView(MainActivity.this);
                    delX.setText("×"); delX.setTextColor(ink2); delX.setTextSize(18f); delX.setPadding(dpToPx(10), dpToPx(2), dpToPx(6), dpToPx(2));
                    delX.setOnClickListener(v -> {
                        models.remove(mid);
                        if (mid.equals(activeModel[0])) activeModel[0] = models.isEmpty() ? "" : models.get(0);
                        renderModelsRef[0].run();
                    });
                    mr.addView(delX);
                    mr.setOnClickListener(v -> { activeModel[0] = mid; renderModelsRef[0].run(); });
                    android.widget.LinearLayout.LayoutParams mlp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    mlp.bottomMargin = dpToPx(6);
                    modListCol.addView(mr, mlp);
                }
            };
            renderModelsRef[0].run();

            plusMod.setOnClickListener(v -> {
                String nm = modEt.getText().toString().trim();
                if (!nm.isEmpty() && !models.contains(nm)) {
                    models.add(0, nm);
                    activeModel[0] = nm;
                    modEt.setText("");
                    renderModelsRef[0].run();
                }
            });

            // VALIDATE + SAVE row
            android.widget.LinearLayout actRow = new android.widget.LinearLayout(this);
            actRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            TextView valBtn = new TextView(this);
            valBtn.setText("VALIDATE"); valBtn.setTextColor(acc); valBtn.setTextSize(13.5f); valBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            valBtn.setGravity(android.view.Gravity.CENTER);
            valBtn.setBackground(makeRoundBg(Color.argb(isDark ? 36 : 22, Color.red(acc), Color.green(acc), Color.blue(acc)), 99, acc, 1));
            valBtn.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            final Runnable commitPendingModel = () -> {
                String nm = modEt.getText().toString().trim();
                if (!nm.isEmpty()) {
                    if (!models.contains(nm)) models.add(0, nm);
                    activeModel[0] = nm;
                    modEt.setText("");
                    renderModelsRef[0].run();
                }
            };
            valBtn.setOnClickListener(v -> {
                commitPendingModel.run();
                final String bu = urlEt.getText().toString().trim().replaceAll("/+$", "");
                final String ak = keyEt.getText().toString().trim();
                if (bu.isEmpty() || ak.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Enter Base URL & API Key first", Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(MainActivity.this, "Validating API key…", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    try {
                        java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(bu + "/models").openConnection();
                        c.setConnectTimeout(6000); c.setReadTimeout(6000);
                        c.setRequestProperty("Authorization", "Bearer " + ak);
                        int code = c.getResponseCode();
                        c.disconnect();
                        runOnUiThread(() -> Toast.makeText(MainActivity.this,
                            (code >= 200 && code < 300) ? "API Key valid! (" + code + ")" : "Validation HTTP " + code,
                            Toast.LENGTH_SHORT).show());
                    } catch (Throwable e) {
                        runOnUiThread(() -> Toast.makeText(MainActivity.this, "Connection error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    }
                }).start();
            });
            android.widget.LinearLayout.LayoutParams vLp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            vLp.rightMargin = dpToPx(8);
            actRow.addView(valBtn, vLp);

            TextView saveBtn = new TextView(this);
            saveBtn.setText("SAVE"); saveBtn.setTextColor(Color.WHITE); saveBtn.setTextSize(13.5f); saveBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            saveBtn.setGravity(android.view.Gravity.CENTER);
            saveBtn.setBackground(makeLiquidAccentPill(acc, acc, 99));
            saveBtn.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            saveBtn.setOnClickListener(v -> {
                commitPendingModel.run();
                StringBuilder csv = new StringBuilder();
                for (int i = 0; i < models.size(); i++) {
                    if (i > 0) csv.append(",");
                    csv.append(models.get(i));
                }
                sp.edit()
                    .putString("ai_provider_name", nameEt.getText().toString().trim())
                    .putString("ai_base_url", urlEt.getText().toString().trim())
                    .putString("ai_api_key", keyEt.getText().toString().trim())
                    .putString("ai_models_csv", csv.toString())
                    .putString("ai_active_model", activeModel[0])
                    .apply();
                Toast.makeText(MainActivity.this, "AI Settings saved (" + activeModel[0] + ")", Toast.LENGTH_SHORT).show();
                dlg.dismiss();
            });
            actRow.addView(saveBtn, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            addSpacedRow(body, actRow);

            TextView openChatBtn = new TextView(this);
            openChatBtn.setText("Open AI Chat / Page Summarizer →");
            openChatBtn.setTextColor(ink2); openChatBtn.setTextSize(13f); openChatBtn.setGravity(android.view.Gravity.CENTER);
            openChatBtn.setPadding(dpToPx(10), dpToPx(10), dpToPx(10), dpToPx(6));
            openChatBtn.setOnClickListener(v -> { dlg.dismiss(); openNativeAiChatDialog(); });
            body.addView(openChatBtn);

            dlg.show();
        } catch (Throwable ignored) {}
    }

    private CharSequence renderAiMarkdown(String md) {
        if (md == null) return "";
        try {
            String esc = md.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            // Headings ### / ## / #
            esc = esc.replaceAll("(?m)^#{1,3}\\s+(.+)$", "<b>$1</b>");
            // Bullet lines (* or -)
            esc = esc.replaceAll("(?m)^\\s*[\\*\\-]\\s+", "&bull;&nbsp;");
            // Bold **text**
            esc = esc.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
            // Italic *text*
            esc = esc.replaceAll("(?<!\\*)\\*([^\\*\\n]+?)\\*(?!\\*)", "<i>$1</i>");
            // Inline code `text`
            esc = esc.replaceAll("`([^`]+)`", "<tt>$1</tt>");
            // Newlines
            esc = esc.replace("\r\n", "<br>").replace("\n", "<br>");
            if (Build.VERSION.SDK_INT >= 24) {
                return android.text.Html.fromHtml(esc, android.text.Html.FROM_HTML_MODE_LEGACY);
            }
            return android.text.Html.fromHtml(esc);
        } catch (Throwable e) {
            return md;
        }
    }

    private void openNativeAiChatDialog() {
        try {
            final android.content.SharedPreferences sp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            final String apiKey = sp.getString("ai_api_key", "").trim();
            final String baseUrl = sp.getString("ai_base_url", "").trim().replaceAll("/+$", "");
            final String model = sp.getString("ai_active_model", "").trim();
            final String provRaw = sp.getString("ai_provider_name", "").trim();
            final String prov = provRaw.isEmpty() ? "AI" : provRaw;
            final boolean isDark = nativeToolbarDark || nativeToolbarIncognito;
            if (apiKey.isEmpty() || baseUrl.isEmpty() || model.isEmpty()) {
                Toast.makeText(this, "Configure Base URL, API Key & Model ID first", Toast.LENGTH_SHORT).show();
                openNativeAiSettingsDialog(isDark);
                return;
            }
            final int ink1 = isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
            final int ink2 = isDark ? Color.parseColor("#A1A1AA") : Color.parseColor("#475569");
            final int acc  = getActiveAccentColor(isDark);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog[] dlgHolder = new android.app.Dialog[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, prov + " · " + model, "Setup", acc, v -> {
                if (dlgHolder[0] != null) dlgHolder[0].dismiss();
                openNativeAiSettingsDialog(isDark);
            }, "Close", false, 0f, bodyRef);
            dlgHolder[0] = dlg;
            android.widget.LinearLayout body = bodyRef[0];

            final TextView outTv = new TextView(this);
            outTv.setText("Ask anything or tap 'Summarize Page' below.");
            outTv.setTextColor(ink1); outTv.setTextSize(13.5f); outTv.setLineSpacing(dpToPx(3), 1f);
            outTv.setBackground(makeLiquidGlassCard(isDark, 16));
            outTv.setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14));
            outTv.setTextIsSelectable(true);
            addSpacedRow(body, outTv);

            final java.util.function.Consumer<String> sendPrompt = (promptText) -> {
                outTv.setText("Thinking…");
                new Thread(() -> {
                    try {
                        org.json.JSONObject req = new org.json.JSONObject();
                        req.put("model", model);
                        org.json.JSONArray msgs = new org.json.JSONArray();
                        org.json.JSONObject m1 = new org.json.JSONObject();
                        m1.put("role", "user");
                        m1.put("content", promptText);
                        msgs.put(m1);
                        req.put("messages", msgs);

                        java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(baseUrl + "/chat/completions").openConnection();
                        conn.setRequestMethod("POST");
                        conn.setConnectTimeout(15000); conn.setReadTimeout(25000);
                        conn.setDoOutput(true);
                        conn.setRequestProperty("Content-Type", "application/json");
                        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
                        java.io.OutputStream os = conn.getOutputStream();
                        os.write(req.toString().getBytes("UTF-8"));
                        os.flush(); os.close();

                        int rc = conn.getResponseCode();
                        java.io.InputStream is = (rc >= 200 && rc < 300) ? conn.getInputStream() : conn.getErrorStream();
                        java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(is, "UTF-8"));
                        StringBuilder resp = new StringBuilder();
                        String ln;
                        while ((ln = br.readLine()) != null) resp.append(ln);
                        br.close(); conn.disconnect();

                        String ans;
                        if (rc >= 200 && rc < 300) {
                            org.json.JSONObject jo = new org.json.JSONObject(resp.toString());
                            ans = jo.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content", "No reply");
                        } else {
                            ans = "API Error (" + rc + "): " + resp.toString();
                        }
                        final String finalAns = ans;
                        runOnUiThread(() -> outTv.setText(renderAiMarkdown(finalAns)));
                    } catch (Throwable e) {
                        final String err = "Request failed: " + e.getMessage();
                        runOnUiThread(() -> outTv.setText(err));
                    }
                }).start();
            };

            if (!nativeToolbarOnHome && activeContentWebView != null) {
                TextView sumBtn = new TextView(this);
                sumBtn.setText("✨ Summarize Current Page");
                sumBtn.setTextColor(acc); sumBtn.setTextSize(13.5f); sumBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                sumBtn.setGravity(android.view.Gravity.CENTER);
                sumBtn.setBackground(makeRoundBg(Color.argb(isDark ? 36 : 22, Color.red(acc), Color.green(acc), Color.blue(acc)), 99, acc, 1));
                sumBtn.setPadding(dpToPx(14), dpToPx(10), dpToPx(14), dpToPx(10));
                sumBtn.setOnClickListener(v -> {
                    outTv.setText("Reading page…");
                    activeContentWebView.evaluateJavascript("(function(){return (document.body?document.body.innerText:'').slice(0,5000);})()", raw -> {
                        try {
                            String txt = new org.json.JSONTokener(raw).nextValue().toString();
                            sendPrompt.accept("Summarize this webpage clearly in concise bullet points:\n\n" + txt);
                        } catch (Throwable ignored) { outTv.setText("Could not read page text."); }
                    });
                });
                addSpacedRow(body, sumBtn);
            }

            final android.widget.EditText qEt = new android.widget.EditText(this);
            qEt.setHint("Ask " + prov + "…");
            qEt.setTextColor(ink1); qEt.setHintTextColor(ink2); qEt.setTextSize(14f);
            qEt.setBackground(makeLiquidGlassCard(isDark, 16));
            qEt.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            addSpacedRow(body, qEt);

            TextView sendBtn = new TextView(this);
            sendBtn.setText("Send");
            sendBtn.setTextColor(Color.WHITE); sendBtn.setTextSize(14f); sendBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            sendBtn.setGravity(android.view.Gravity.CENTER);
            sendBtn.setBackground(makeLiquidAccentPill(acc, acc, 99));
            sendBtn.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            sendBtn.setOnClickListener(v -> {
                String q = qEt.getText().toString().trim();
                if (!q.isEmpty()) {
                    hideSoftKeyboard(qEt);
                    qEt.setText("");
                    sendPrompt.accept(q);
                }
            });
            addSpacedRow(body, sendBtn);
            dlg.show();
        } catch (Throwable ignored) {}
    }

    private void exportBookmarksHtml(org.json.JSONArray items) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE NETSCAPE-Bookmark-file-1>\n");
            sb.append("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">\n");
            sb.append("<TITLE>Smart Browser Bookmarks</TITLE>\n<H1>Bookmarks</H1>\n<DL><p>\n");
            int n = items != null ? items.length() : 0;
            for (int i = 0; i < n; i++) {
                org.json.JSONObject it = items.optJSONObject(i);
                if (it == null) continue;
                String u = it.optString("url", "");
                String t = it.optString("title", u).replace("<", "&lt;").replace(">", "&gt;");
                if (!u.isEmpty()) sb.append("    <DT><A HREF=\"").append(u).append("\">").append(t).append("</A>\n");
            }
            sb.append("</DL><p>\n");
            byte[] data = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            String fname = "SmartBrowser_Bookmarks.html";
            if (Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues cv = new android.content.ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, fname);
                cv.put(MediaStore.Downloads.MIME_TYPE, "text/html");
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri != null) {
                    try (java.io.OutputStream os = getContentResolver().openOutputStream(uri)) {
                        if (os != null) os.write(data);
                    }
                }
            } else {
                File f = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fname);
                try (java.io.FileOutputStream fos = new java.io.FileOutputStream(f)) { fos.write(data); }
            }
            Toast.makeText(this, "Exported " + n + " bookmarks to Downloads/" + fname, Toast.LENGTH_LONG).show();
        } catch (Throwable e) {
            Toast.makeText(this, "Bookmark export failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void importBookmarksFromHtmlUri(Uri uri) {
        new Thread(() -> {
            try (java.io.InputStream is = getContentResolver().openInputStream(uri)) {
                if (is == null) return;
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[8192]; int r;
                while ((r = is.read(buf)) != -1) bos.write(buf, 0, r);
                String html = new String(bos.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
                java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                    "<a\\s+[^>]*href\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>([^<]*)</a>",
                    java.util.regex.Pattern.CASE_INSENSITIVE).matcher(html);
                org.json.JSONArray arr = new org.json.JSONArray();
                while (m.find() && arr.length() < 500) {
                    String u = m.group(1);
                    String t = m.group(2) != null ? m.group(2).trim() : u;
                    if (u != null && (u.startsWith("http://") || u.startsWith("https://"))) {
                        org.json.JSONObject o = new org.json.JSONObject();
                        o.put("url", u);
                        o.put("title", t.isEmpty() ? u : t);
                        arr.put(o);
                    }
                }
                final String payload = arr.toString();
                runOnUiThread(() -> emitSheetAction("importBookmarksJson", payload));
            } catch (Throwable e) {
                runOnUiThread(() -> Toast.makeText(this, "Could not read HTML bookmarks file", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void attachAddressBarGestures(View target) {
        if (target == null) return;
        final float[] downXY = new float[2];
        final boolean[] handled = new boolean[1];
        final int thresh = dpToPx(46);
        target.setOnTouchListener((v, ev) -> {
            int act = ev.getActionMasked();
            if (act == android.view.MotionEvent.ACTION_DOWN) {
                downXY[0] = ev.getRawX();
                downXY[1] = ev.getRawY();
                handled[0] = false;
            } else if (act == android.view.MotionEvent.ACTION_UP && !handled[0]) {
                float dx = ev.getRawX() - downXY[0];
                float dy = ev.getRawY() - downXY[1];
                if (Math.abs(dx) > thresh && Math.abs(dx) > Math.abs(dy) * 1.4f) {
                    handled[0] = true;
                    v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                    emitToolbarAction(dx < 0 ? "nextTab" : "prevTab", "");
                    return true;
                } else if (dy < -thresh && Math.abs(dy) > Math.abs(dx) * 1.4f) {
                    handled[0] = true;
                    v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                    emitToolbarAction("tabs", "");
                    return true;
                }
            }
            return false;
        });
    }

    private void configureSystemWpPalette(boolean dark, String accentHex, String tintHex, String backdropHex) {
        int dynAccent = getActiveAccentColor(dark);
        nhDominantColor = dynAccent;
        boolean amoled = dark && isAmoledBlackEnabled();
        boolean solid = isHomeCardsSolid();
        boolean androidUi = isAndroidUiStyle();
        if (dark) {
            if (solid) {
                nativeWpCardBgColor   = amoled ? Color.parseColor("#0E0E11") : (androidUi ? Color.parseColor("#242629") : Color.parseColor("#1E1F23"));
                nativeWpPillBgColor   = amoled ? Color.parseColor("#18181C") : (androidUi ? Color.parseColor("#2E3136") : Color.parseColor("#282A30"));
                nativeWpBorderColor   = amoled ? Color.parseColor("#2E3036") : Color.parseColor("#3F434A");
            } else {
                nativeWpCardBgColor   = amoled ? Color.argb(195, 10, 10, 13) : (androidUi ? Color.argb(200, 36, 38, 41) : Color.argb(188, 22, 23, 27));
                nativeWpPillBgColor   = amoled ? Color.argb(205, 18, 18, 22) : (androidUi ? Color.argb(208, 46, 49, 54) : Color.argb(196, 32, 34, 40));
                nativeWpBorderColor   = amoled ? Color.argb(52, 255, 255, 255) : Color.argb(46, 255, 255, 255);
            }
            nativeWpAccentColor   = dynAccent;
            nativeWpBackdropColor = amoled ? Color.BLACK : (androidUi ? Color.parseColor("#141517") : Color.parseColor("#0D0D0F"));
        } else {
            if (solid) {
                nativeWpCardBgColor   = Color.parseColor("#FFFFFF");
                nativeWpPillBgColor   = Color.parseColor("#FFFFFF");
                nativeWpBorderColor   = Color.parseColor("#C9D1DC");
            } else {
                nativeWpCardBgColor   = Color.argb(186, 255, 255, 255);
                nativeWpPillBgColor   = Color.argb(182, 255, 255, 255);
                nativeWpBorderColor   = Color.argb(190, 198, 208, 222);
            }
            nativeWpAccentColor   = dynAccent;
            nativeWpBackdropColor = androidUi ? Color.parseColor("#E6EAEF") : Color.parseColor("#E5ECF7");
        }
    }

    private void styleNativeHomeScreen() {
        if (nativeHomeRoot == null || nativeHomeCol == null) return;
        applyNativeWallpaper(nativeActiveWpId, false);
    }

    private void updateSystemStatusBarForTone(boolean darkSurface) {
        try {
            android.view.Window w = getWindow();
            if (w == null) return;
            if (Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController ctrl = w.getInsetsController();
                if (ctrl != null) {
                    int flags = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                              | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    ctrl.setSystemBarsAppearance(darkSurface ? 0 : flags, flags);
                }
            } else if (Build.VERSION.SDK_INT >= 23) {
                View dec = w.getDecorView();
                int vis = dec.getSystemUiVisibility();
                if (darkSurface) vis &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                else vis |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                dec.setSystemUiVisibility(vis);
            }
        } catch (Throwable ignored) {}
    }

    private void applyCurrentHomeGlassPalette() {
        if (nativeHomeCol == null) return;
        boolean dark = nativeWpEffectiveDark;
        boolean androidUi = isAndroidUiStyle();
        int ink1 = androidUi
            ? (dark ? Color.parseColor("#E3E3E3") : Color.parseColor("#1F1F1F"))
            : (dark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A"));
        int ink2 = androidUi
            ? (dark ? Color.parseColor("#9AA0A6") : Color.parseColor("#5F6368"))
            : (dark ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        updateChromeHomeLogoText();
        restyleTree(nativeHomeCol, nativeWpCardBgColor, nativeWpBorderColor, nativeWpPillBgColor, ink1, ink2);
        applyAdaptiveYourDayCards();
        applyNativeWallpaperBlur();
        if (nhSyncCats != null) nhSyncCats.run();
        applySmartAdTheme(dark);
        if (nativeToolbarOnHome) updateSystemStatusBarForTone(dark);
    }

    private void restyleTree(View v, int cardBg, int cardStrk, int pillBg, int ink1, int ink2) {
        Object tag = v.getTag();
        boolean dark = nativeWpEffectiveDark;
        boolean amoled = dark && isAmoledBlackEnabled();
        boolean solid = isHomeCardsSolid();
        int darkRim = solid ? (amoled ? Color.parseColor("#27272A") : Color.parseColor("#3C4043"))
                            : (amoled ? Color.argb(38, 255, 255, 255) : Color.argb(26, 255, 255, 255));
        if ("nhHeaderPill".equals(tag)) {
            v.setBackground(makeRoundBg(cardBg, 28, dark ? darkRim : cardStrk, 1));
        } else if ("nhHdrCircleBtn".equals(tag)) {
            v.setBackground(makeRoundBg(pillBg, 99, dark ? darkRim : cardStrk, 1));
        } else if ("nhGlassCard".equals(tag)) {
            v.setBackground(makeRoundBg(cardBg, 14, dark ? darkRim : cardStrk, 1));
        } else if ("nhHubCard".equals(tag)) {
            v.setBackground(makeRoundBg(cardBg, 16, dark ? darkRim : cardStrk, 1));
        } else if ("nhQpTile".equals(tag)) {
            v.setBackground(makeRoundBg(pillBg, 13, dark ? darkRim : cardStrk, 1));
        } else if ("nhChromeSearchBar".equals(tag)) {
            v.setBackground(makeRoundBg(cardBg, 99, dark ? darkRim : cardStrk, 1));
        } else if ("nhChromeCircle".equals(tag)) {
            v.setBackground(makeRoundBg(pillBg, 99, dark ? darkRim : cardStrk, 1));
        } else if ("nhNewsThumbSoft".equals(tag)) {
            v.setBackground(makeRoundBg(dark ? (amoled ? Color.parseColor("#111114") : Color.parseColor("#222226")) : Color.parseColor("#E5E7EB"), 14, 0, 0));
        } else if ("nhDivider".equals(tag)) {
            v.setBackgroundColor(dark ? Color.argb(24, 255, 255, 255) : Color.argb(20, 15, 23, 42));
        } else if ("nhCatChip".equals(tag)) {
            int chipBg = dark ? (amoled ? Color.argb(246, 16, 16, 19) : Color.argb(236, 30, 30, 34)) : Color.parseColor("#F1F5F9");
            v.setBackground(makeRoundBg(chipBg, 99, dark ? darkRim : 0, dark ? 1 : 0));
            if (v instanceof TextView) ((TextView) v).setTextColor(dark ? Color.parseColor("#E4E4E7") : Color.parseColor("#334155"));
        } else if ("nhPill".equals(tag)) {
            v.setBackground(makeRoundBg(pillBg, 99, dark ? 0 : cardStrk, dark ? 0 : 1));
        } else if ("nhPillBtn".equals(tag)) {
            v.setBackground(makeRoundBg(pillBg, 99, dark ? 0 : cardStrk, dark ? 0 : 1));
            if (v instanceof TextView) ((TextView) v).setTextColor(ink1);
        } else if ("nhAccentBg".equals(tag)) {
            int avBg = dark ? Color.parseColor("#6366F1") : nativeWpAccentColor;
            v.setBackground(makeRoundBg(avBg, 99, 0, 0));
        } else if ("nhAccentTxt".equals(tag) && v instanceof TextView) {
            ((TextView) v).setTextColor(nativeWpAccentColor);
        } else if ("nhInk1".equals(tag) && v instanceof TextView) {
            ((TextView) v).setTextColor(ink1);
        } else if ("nhInk2".equals(tag) && v instanceof TextView) {
            ((TextView) v).setTextColor(ink2);
        } else if ("nhIconInk".equals(tag) && v instanceof NativeLineIconView) {
            int ic = dark ? Color.parseColor("#E2E8F0") : Color.parseColor("#334155");
            ((NativeLineIconView) v).p.setColor(ic);
            ((NativeLineIconView) v).fillP.setColor(ic);
            v.invalidate();
        } else if ("nhIconInk2".equals(tag) && v instanceof NativeLineIconView) {
            int ic = dark ? Color.parseColor("#CBD5E1") : Color.parseColor("#64748B");
            ((NativeLineIconView) v).p.setColor(ic);
            ((NativeLineIconView) v).fillP.setColor(ic);
            v.invalidate();
        }
        if (v instanceof NativeBrandLogoView) {
            v.invalidate();
        }

        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) restyleTree(g.getChildAt(i), cardBg, cardStrk, pillBg, ink1, ink2);
        }
    }

    /** Dynamic Left-Right Scrollable Category Pills matching ONLY active Your Interests */
    private void rebuildHomeCategoryPills() {
        if (nhCatRow == null) return;
        nhCatRow.removeAllViews();
        boolean dk = nativeWpEffectiveDark;

        java.util.ArrayList<String[]> pills = new java.util.ArrayList<>();
        pills.add(new String[]{ "foryou", "For You" });
        for (String topic : nhInterests) {
            pills.add(new String[]{ topic.toLowerCase(java.util.Locale.US), topic });
        }

        for (int i = 0; i < pills.size(); i++) {
            final String ck = pills.get(i)[0];
            final String label = pills.get(i)[1];
            boolean act = ck.equals(nhActiveCat);
            TextView cb = new TextView(this);
            cb.setText(label);
            cb.setTextSize(12.5f);
            cb.setTypeface(null, android.graphics.Typeface.BOLD);
            cb.setPadding(dpToPx(15), dpToPx(7), dpToPx(15), dpToPx(7));
            if (act) {
                cb.setBackground(makeRoundBg(dk ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A"), 99, 0, 0));
                cb.setTextColor(dk ? Color.parseColor("#0F172A") : Color.WHITE);
            } else {
                cb.setBackground(makeRoundBg(dk ? Color.argb(180, 37, 46, 66) : Color.parseColor("#F1F5F9"), 99, 0, 0));
                cb.setTextColor(dk ? Color.parseColor("#E2E8F0") : Color.parseColor("#334155"));
            }
            cb.setOnClickListener(v -> {
                nhActiveCat = ck;
                rebuildHomeCategoryPills();
                loadNativeHomeNews(ck);
            });
            android.widget.LinearLayout.LayoutParams clp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) clp.leftMargin = dpToPx(7);
            nhCatRow.addView(cb, clp);
        }

        // ✦ Interests pill always at the end
        TextView intBtn = new TextView(this);
        intBtn.setText("✦ Interests");
        intBtn.setTextSize(12.5f);
        intBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        intBtn.setBackground(makeRoundBg(dk ? Color.argb(180, 37, 46, 66) : Color.parseColor("#F1F5F9"), 99, 0, 0));
        intBtn.setTextColor(dk ? Color.parseColor("#E2E8F0") : Color.parseColor("#334155"));
        intBtn.setPadding(dpToPx(14), dpToPx(7), dpToPx(14), dpToPx(7));
        intBtn.setOnClickListener(v -> openNativeInterestsDialog());
        android.widget.LinearLayout.LayoutParams intLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        intLp.leftMargin = dpToPx(7);
        nhCatRow.addView(intBtn, intLp);
    }

    /** 100% Native Full-Screen Tap-to-Next Visual Web Story Viewer (Real Story Experience, NOT a plain blog!) */
    private void openNativeStoryViewerDialog(final java.util.List<String[]> stories, int startIndex, final android.app.Dialog parentReadDlg) {
        try {
            if (stories == null || stories.isEmpty()) return;
            final int total = Math.min(8, stories.size());
            final int[] curIdx = new int[]{ Math.max(0, Math.min(total - 1, startIndex)) };

            final android.app.Dialog dlg = new android.app.Dialog(this, android.R.style.Theme_NoTitleBar_Fullscreen);
            dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

            FrameLayout root = new FrameLayout(this);
            root.setBackgroundColor(Color.parseColor("#0B0E14"));

            final android.widget.ImageView bgIv = new android.widget.ImageView(this);
            bgIv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            root.addView(bgIv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Top + Bottom dark gradient scrims for crisp readability
            View scrim = new View(this);
            scrim.setBackground(new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{ Color.argb(175, 8, 12, 22), Color.argb(30, 8, 12, 22), Color.argb(235, 8, 12, 22) }));
            root.addView(scrim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Tap left = Previous story, Tap right = Next story
            android.widget.LinearLayout tapZones = new android.widget.LinearLayout(this);
            tapZones.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            View leftZone = new View(this);
            View rightZone = new View(this);
            tapZones.addView(leftZone, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            tapZones.addView(rightZone, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 2f));
            root.addView(tapZones, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Top Progress Bars + Close button
            android.widget.LinearLayout topWrap = new android.widget.LinearLayout(this);
            topWrap.setOrientation(android.widget.LinearLayout.VERTICAL);
            topWrap.setPadding(dpToPx(12), statusInsetPx + dpToPx(10), dpToPx(12), 0);

            final android.widget.LinearLayout progRow = new android.widget.LinearLayout(this);
            progRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            final View[] segs = new View[total];
            for (int i = 0; i < total; i++) {
                View seg = new View(this);
                android.widget.LinearLayout.LayoutParams sLp = new android.widget.LinearLayout.LayoutParams(0, dpToPx(3), 1f);
                if (i > 0) sLp.leftMargin = dpToPx(4);
                progRow.addView(seg, sLp);
                segs[i] = seg;
            }
            topWrap.addView(progRow);

            android.widget.LinearLayout hdrRow = new android.widget.LinearLayout(this);
            hdrRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            hdrRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            hdrRow.setPadding(dpToPx(2), dpToPx(12), 0, 0);

            final TextView srcTv = new TextView(this);
            srcTv.setTextColor(Color.WHITE); srcTv.setTextSize(13f); srcTv.setTypeface(null, android.graphics.Typeface.BOLD);
            hdrRow.addView(srcTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            FrameLayout closeBtn = makeIconBox("close", Color.WHITE, Color.argb(120, 15, 23, 42), 34, 16, 99);
            closeBtn.setOnClickListener(v -> dlg.dismiss());
            hdrRow.addView(closeBtn);
            topWrap.addView(hdrRow);

            FrameLayout.LayoutParams topLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            topLp.gravity = android.view.Gravity.TOP;
            root.addView(topWrap, topLp);

            // Bottom Story Caption + Read More pill
            android.widget.LinearLayout botWrap = new android.widget.LinearLayout(this);
            botWrap.setOrientation(android.widget.LinearLayout.VERTICAL);
            botWrap.setPadding(dpToPx(18), dpToPx(16), dpToPx(18), Math.max(dpToPx(26), navInsetPx + dpToPx(18)));

            final TextView capTv = new TextView(this);
            capTv.setTextColor(Color.WHITE); capTv.setTextSize(20f); capTv.setTypeface(null, android.graphics.Typeface.BOLD);
            capTv.setMaxLines(4);
            botWrap.addView(capTv);

            android.widget.LinearLayout actRow = new android.widget.LinearLayout(this);
            actRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            actRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            actRow.setPadding(0, dpToPx(16), 0, 0);

            final TextView readBtn = new TextView(this);
            readBtn.setText("Read Full Story ↗");
            readBtn.setTextColor(Color.parseColor("#0F172A")); readBtn.setTextSize(13f); readBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            readBtn.setBackground(makeRoundBg(Color.WHITE, 99, 0, 0));
            readBtn.setPadding(dpToPx(18), dpToPx(10), dpToPx(18), dpToPx(10));
            actRow.addView(readBtn);

            actRow.addView(new View(this), new android.widget.LinearLayout.LayoutParams(0, 1, 1f));

            final FrameLayout shareBtn = makeIconBox("share_nodes", Color.WHITE, Color.argb(120, 255, 255, 255), 40, 18, 99);
            actRow.addView(shareBtn);
            botWrap.addView(actRow);

            FrameLayout.LayoutParams botLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            botLp.gravity = android.view.Gravity.BOTTOM;
            root.addView(botWrap, botLp);

            Runnable renderSlide = () -> {
                String[] st = stories.get(curIdx[0]);
                for (int i = 0; i < total; i++) {
                    segs[i].setBackground(makeRoundBg(i <= curIdx[0] ? Color.WHITE : Color.argb(90, 255, 255, 255), 99, 0, 0));
                }
                srcTv.setText("Web Story · " + st[1] + "  (" + (curIdx[0] + 1) + "/" + total + ")");
                capTv.setText(st[0]);
                bgIv.setImageDrawable(null);
                bgIv.setVisibility(View.GONE);
                loadNewsPhotoWithFallback(st.length > 3 ? st[3] : "", st[2], bgIv);
                readBtn.setOnClickListener(v -> {
                    dlg.dismiss();
                    if (parentReadDlg != null && parentReadDlg.isShowing()) parentReadDlg.dismiss();
                    emitToolbarAction("navigate", st[2]);
                });
                shareBtn.setOnClickListener(v -> new LumenBridge().shareText(st[0], st[2]));
            };
            renderSlide.run();

            leftZone.setOnClickListener(v -> {
                if (curIdx[0] > 0) { curIdx[0]--; renderSlide.run(); }
            });
            rightZone.setOnClickListener(v -> {
                if (curIdx[0] < total - 1) { curIdx[0]++; renderSlide.run(); }
                else dlg.dismiss();
            });

            dlg.setContentView(root);
            android.view.Window win = dlg.getWindow();
            if (win != null) {
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.parseColor("#0B0E14")));
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** Real GPU Hardware RenderEffect Blur (API 31+) + Frosted Scrim for Homepage Wallpaper */
    private void applyNativeWallpaperBlur() {
        try {
            float radDp = 0f;
            int scrimAlpha = 0;
            if ("medium".equals(nativeWpBlurMode)) {
                radDp = 12f;
                scrimAlpha = 48;
            } else if ("max".equals(nativeWpBlurMode)) {
                radDp = 28f;
                scrimAlpha = 96;
            }
            if (nativeHomeBgImg != null) {
                if (Build.VERSION.SDK_INT >= 31) {
                    if (radDp > 0f) {
                        float px = radDp * getResources().getDisplayMetrics().density;
                        nativeHomeBgImg.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                            px, px, android.graphics.Shader.TileMode.CLAMP));
                    } else {
                        nativeHomeBgImg.setRenderEffect(null);
                    }
                }
            }
            if (nativeHomeBlurOverlay != null) {
                if (scrimAlpha > 0) {
                    int baseCol = nativeWpEffectiveDark ? Color.argb(scrimAlpha, 12, 18, 34) : Color.argb(scrimAlpha, 245, 248, 255);
                    nativeHomeBlurOverlay.setBackgroundColor(baseCol);
                    nativeHomeBlurOverlay.setVisibility(View.VISIBLE);
                } else {
                    nativeHomeBlurOverlay.setVisibility(View.GONE);
                }
            }
        } catch (Throwable ignored) {}
    }

    /** v86: Solid or Transparent Adaptive Style for ALL 6 Your Day cards */
    private void applyAdaptiveYourDayCards() {
        try {
            View[] cards = new View[]{ nhTimeCard, nhCricCard, nhMktCard, nhFestCard, nhThisDayCard, nhGoldCard };
            int cardBg = nativeWpCardBgColor;
            int cardRim = nativeWpBorderColor;
            for (View cv : cards) {
                if (cv != null) {
                    cv.setBackground(makeRoundBg(cardBg, 22, cardRim, 1));
                }
            }
        } catch (Throwable ignored) {}
    }

    /** Left-Right Slideable Home Watch Carousel (zero 'Live' text!) */
    private void renderHomeWatchCarousel(java.util.List<String[]> videos) {
        if (nhWatchRow == null) return;
        nhWatchRow.removeAllViews();
        java.util.List<String[]> list = (videos != null && !videos.isEmpty()) ? videos : java.util.Arrays.asList(
            new String[]{ "Trending Music & Videos on YouTube", "", "https://m.youtube.com/feed/trending", "YouTube" },
            new String[]{ "Explore Entertainment & Movies", "", "https://m.youtube.com/feed/storefront?bp=ogUCKAY%3D", "YouTube" }
        );
        int cardW = Math.min(dpToPx(308), getResources().getDisplayMetrics().widthPixels - dpToPx(64));
        int showN = Math.min(8, list.size());
        for (int i = 0; i < showN; i++) {
            final String[] v = list.get(i);
            FrameLayout card = new FrameLayout(this);
            android.graphics.drawable.GradientDrawable grad = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[]{ Color.parseColor("#1E293B"), Color.parseColor("#1E3A5F"), Color.parseColor("#1D4ED8") });
            grad.setCornerRadius(dpToPx(18));
            card.setBackground(grad);
            if (Build.VERSION.SDK_INT >= 21) {
                card.setOutlineProvider(new ViewOutlineProvider() {
                    @Override public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(18));
                    }
                });
                card.setClipToOutline(true);
            }

            android.widget.ImageView iv = new android.widget.ImageView(this);
            iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            iv.setVisibility(View.GONE);
            card.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            if (v[1] != null && !v[1].isEmpty()) loadImageAsync(v[1], iv);

            View scrim = new View(this);
            scrim.setBackground(new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{ Color.argb(30, 15, 23, 42), Color.argb(215, 15, 23, 42) }));
            card.addView(scrim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            TextView badge = new TextView(this);
            badge.setText("YouTube");
            badge.setTextColor(Color.WHITE); badge.setTextSize(10.5f); badge.setTypeface(null, android.graphics.Typeface.BOLD);
            badge.setBackground(makeRoundBg(Color.argb(155, 15, 23, 42), 99, 0, 0));
            badge.setPadding(dpToPx(9), dpToPx(3), dpToPx(9), dpToPx(3));
            FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bLp.gravity = android.view.Gravity.TOP | android.view.Gravity.END;
            bLp.topMargin = dpToPx(10); bLp.rightMargin = dpToPx(10);
            card.addView(badge, bLp);

            android.widget.LinearLayout foot = new android.widget.LinearLayout(this);
            foot.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            foot.setGravity(android.view.Gravity.CENTER_VERTICAL);
            foot.setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(12));

            TextView titleTv = new TextView(this);
            titleTv.setText(v[0]);
            titleTv.setTextColor(Color.WHITE); titleTv.setTextSize(13f); titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
            titleTv.setMaxLines(2); titleTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            foot.addView(titleTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            FrameLayout.LayoutParams fLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            fLp.gravity = android.view.Gravity.BOTTOM;
            card.addView(foot, fLp);
            card.setOnClickListener(view -> emitToolbarAction("navigate", v[2]));

            android.widget.LinearLayout.LayoutParams cLp = new android.widget.LinearLayout.LayoutParams(cardW, dpToPx(176));
            if (i > 0) cLp.leftMargin = dpToPx(10);
            nhWatchRow.addView(card, cLp);
        }
    }

    /** Load & Save Custom User Quick Pages */
    private java.util.ArrayList<String[]> getUserQuickPages() {
        java.util.ArrayList<String[]> list = new java.util.ArrayList<>();
        try {
            String raw = getSharedPreferences("smart_native_prefs", MODE_PRIVATE).getString("user_quick_pages", "");
            if (!raw.isEmpty()) {
                org.json.JSONArray arr = new org.json.JSONArray(raw);
                for (int i = 0; i < arr.length(); i++) {
                    org.json.JSONObject o = arr.optJSONObject(i);
                    if (o != null) list.add(new String[]{ o.optString("brand", ""), o.optString("name", "Site"), o.optString("url", "https://google.com") });
                }
            }
        } catch (Throwable ignored) {}
        if (list.isEmpty()) {
            list.add(new String[]{"wikipedia", "Wikipedia", "https://en.m.wikipedia.org/"});
            list.add(new String[]{"amazon",    "Amazon",    "https://www.amazon.in/"});
            list.add(new String[]{"instagram", "Instagram", "https://www.instagram.com/"});
            list.add(new String[]{"x",         "X",         "https://x.com/"});
            list.add(new String[]{"github",    "GitHub",    "https://github.com/"});
            list.add(new String[]{"youtube",   "YouTube",   "https://m.youtube.com/"});
            list.add(new String[]{"google_g",  "Google",    "https://www.google.com/"});
        }
        return list;
    }

    private void saveUserQuickPages(java.util.List<String[]> list) {
        try {
            org.json.JSONArray arr = new org.json.JSONArray();
            for (String[] it : list) {
                org.json.JSONObject o = new org.json.JSONObject();
                o.put("brand", it[0]); o.put("name", it[1]); o.put("url", it[2]);
                arr.put(o);
            }
            getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit().putString("user_quick_pages", arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    private void pinSiteToQuickPages(String name, String url) {
        java.util.ArrayList<String[]> list = getUserQuickPages();
        for (String[] it : list) {
            if (it[2].equalsIgnoreCase(url)) {
                android.widget.Toast.makeText(this, name + " is already in Quick Pages", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
        }
        list.add(0, new String[]{ "", name, url });
        saveUserQuickPages(list);
        rebuildNativeQuickPagesRow();
        android.widget.Toast.makeText(this, "Added " + name + " to Quick Pages", android.widget.Toast.LENGTH_SHORT).show();
    }

    private void rebuildNativeQuickPagesRow() {
        if (nhQpRow == null) return;
        nhQpRow.removeAllViews();
        boolean dark = nativeWpEffectiveDark;
        int ink1 = dark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
        java.util.ArrayList<String[]> qPages = getUserQuickPages();
        for (int i = 0; i < qPages.size(); i++) {
            final String brandKey = qPages.get(i)[0];
            final String label = qPages.get(i)[1];
            final String url = qPages.get(i)[2];
            android.widget.LinearLayout item = new android.widget.LinearLayout(this);
            item.setOrientation(android.widget.LinearLayout.VERTICAL);
            item.setGravity(android.view.Gravity.CENTER_HORIZONTAL);

            FrameLayout tile = new FrameLayout(this);
            tile.setTag("nhQpTile");
            tile.setBackground(makeRoundBg(dark ? Color.argb(200, 30, 41, 59) : Color.argb(218, 255, 255, 255), 12,
                dark ? Color.argb(48, 255, 255, 255) : Color.argb(242, 255, 255, 255), 1));
            if (Build.VERSION.SDK_INT >= 21) tile.setElevation(dpToPx(2));

            if (brandKey != null && !brandKey.isEmpty()) {
                NativeBrandLogoView logo = new NativeBrandLogoView(this, brandKey);
                FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(dpToPx(28), dpToPx(28));
                llp.gravity = android.view.Gravity.CENTER;
                tile.addView(logo, llp);
            } else {
                TextView mono = new TextView(this);
                mono.setText(label.length() > 0 ? label.substring(0, 1).toUpperCase(java.util.Locale.US) : "W");
                mono.setTextColor(nativeWpAccentColor); mono.setTextSize(17f); mono.setTypeface(null, android.graphics.Typeface.BOLD);
                mono.setGravity(android.view.Gravity.CENTER);
                tile.addView(mono, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                android.widget.ImageView favIv = new android.widget.ImageView(this);
                favIv.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                favIv.setVisibility(View.GONE);
                FrameLayout.LayoutParams fLp = new FrameLayout.LayoutParams(dpToPx(28), dpToPx(28));
                fLp.gravity = android.view.Gravity.CENTER;
                tile.addView(favIv, fLp);
                try {
                    String host = Uri.parse(url).getHost();
                    if (host != null && !host.isEmpty()) {
                        loadImageAsync("https://www.google.com/s2/favicons?domain=" + host + "&sz=128", favIv);
                    }
                } catch (Throwable ignored) {}
            }
            item.addView(tile, new android.widget.LinearLayout.LayoutParams(dpToPx(48), dpToPx(48)));

            TextView lbl = new TextView(this);
            lbl.setText(label);
            lbl.setTextSize(11.5f);
            lbl.setTextColor(ink1);
            lbl.setTag("nhInk1");
            lbl.setGravity(android.view.Gravity.CENTER);
            lbl.setSingleLine(true);
            lbl.setEllipsize(android.text.TextUtils.TruncateAt.END);
            lbl.setPadding(0, dpToPx(8), 0, 0);
            item.addView(lbl);
            item.setOnClickListener(v -> emitToolbarAction("navigate", url));
            item.setOnLongClickListener(v -> { showQuickPageLongPressMenu(label, url); return true; });

            android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(62), ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) ilp.leftMargin = dpToPx(8);
            nhQpRow.addView(item, ilp);
        }
        // '+' Add Custom Quick Page tile at the end
        android.widget.LinearLayout addCol = new android.widget.LinearLayout(this);
        addCol.setOrientation(android.widget.LinearLayout.VERTICAL);
        addCol.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        FrameLayout addTile = new FrameLayout(this);
        addTile.setTag("nhQpTile");
        addTile.setBackground(makeRoundBg(dark ? Color.argb(200, 30, 41, 59) : Color.argb(218, 255, 255, 255), 12,
            dark ? Color.argb(48, 255, 255, 255) : Color.argb(242, 255, 255, 255), 1));
        if (Build.VERSION.SDK_INT >= 21) addTile.setElevation(dpToPx(2));
        TextView plusTv = new TextView(this);
        plusTv.setText("+");
        plusTv.setTextColor(nativeWpAccentColor);
        plusTv.setTextSize(22f);
        plusTv.setTypeface(null, android.graphics.Typeface.BOLD);
        plusTv.setGravity(android.view.Gravity.CENTER);
        addTile.addView(plusTv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        addCol.addView(addTile, new android.widget.LinearLayout.LayoutParams(dpToPx(48), dpToPx(48)));
        TextView addLbl = new TextView(this);
        addLbl.setText("Add");
        addLbl.setTextSize(11.5f);
        addLbl.setTextColor(ink1);
        addLbl.setTag("nhInk1");
        addLbl.setGravity(android.view.Gravity.CENTER);
        addLbl.setPadding(0, dpToPx(8), 0, 0);
        addCol.addView(addLbl);
        addCol.setOnClickListener(v -> openAddQuickPageDialog(null));
        rebuildChromeQuickShortcutsRow();
        android.widget.LinearLayout.LayoutParams aLp = new android.widget.LinearLayout.LayoutParams(dpToPx(62), ViewGroup.LayoutParams.WRAP_CONTENT);
        aLp.leftMargin = dpToPx(8);
        nhQpRow.addView(addCol, aLp);
    }

    /** Full-Screen 100% Native Quick Pages Directory (14718–14722 Exact Style!) */
    private void openNativeQuickPagesDialog() {
        try {
            final boolean isDark = nativeToolbarDark;
            final int bgCol  = isDark ? Color.parseColor("#060913") : Color.parseColor("#F4F6FB");
            final int cardBg = isDark ? Color.parseColor("#12192B") : Color.WHITE;
            final int ink1   = isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
            final int ink2   = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");

            final android.app.Dialog dlg = new android.app.Dialog(this, android.R.style.Theme_NoTitleBar);
            dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

            android.widget.LinearLayout root = new android.widget.LinearLayout(this);
            root.setOrientation(android.widget.LinearLayout.VERTICAL);
            root.setBackground(makeLiquidBackdrop(isDark));
            root.setPadding(0, statusInsetPx, 0, navInsetPx);

            // Top Bar: < Quick pages
            android.widget.LinearLayout top = new android.widget.LinearLayout(this);
            top.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            top.setGravity(android.view.Gravity.CENTER_VERTICAL);
            top.setPadding(dpToPx(10), dpToPx(12), dpToPx(14), dpToPx(12));

            FrameLayout backBtn = makeIconBox("back", ink1, Color.TRANSPARENT, 38, 22, 99);
            backBtn.setOnClickListener(v -> dlg.dismiss());
            top.addView(backBtn);

            TextView titleTv = new TextView(this);
            titleTv.setText("Quick pages");
            titleTv.setTextColor(ink1); titleTv.setTextSize(19f); titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
            titleTv.setPadding(dpToPx(8), 0, 0, 0);
            top.addView(titleTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            root.addView(top);

            android.widget.ScrollView sv = new android.widget.ScrollView(this);
            sv.setVerticalScrollBarEnabled(false);
            final android.widget.LinearLayout body = new android.widget.LinearLayout(this);
            body.setOrientation(android.widget.LinearLayout.VERTICAL);
            body.setPadding(dpToPx(14), dpToPx(4), dpToPx(14), dpToPx(24));

            // MY PAGES section
            body.addView(makeSectionHdr(isDark, "MY PAGES (LONG-PRESS TO REMOVE)"));
            final android.widget.LinearLayout myGridHost = new android.widget.LinearLayout(this);
            myGridHost.setOrientation(android.widget.LinearLayout.VERTICAL);
            body.addView(myGridHost);

            Runnable renderMyPages = () -> {
                myGridHost.removeAllViews();
                java.util.ArrayList<String[]> mine = getUserQuickPages();
                int totalItems = mine.size() + 1; // +1 for Add new
                for (int r = 0; r < totalItems; r += 5) {
                    android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                    row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                    android.widget.LinearLayout.LayoutParams rlp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rlp.bottomMargin = dpToPx(14);
                    for (int c = 0; c < 5; c++) {
                        int idx = r + c;
                        if (idx >= totalItems) {
                            row.addView(new View(this), new android.widget.LinearLayout.LayoutParams(0, 1, 1f));
                            continue;
                        }
                        if (idx == 0) {
                            // Teal + Add new button (14718.png)
                            android.widget.LinearLayout cell = new android.widget.LinearLayout(this);
                            cell.setOrientation(android.widget.LinearLayout.VERTICAL);
                            cell.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
                            FrameLayout cir = makeIconBox("plus", Color.parseColor("#0F172A"), Color.parseColor("#5EEAD4"), 48, 22, 99);
                            cell.addView(cir);
                            TextView lb = new TextView(this);
                            lb.setText("Add new"); lb.setTextColor(ink1); lb.setTextSize(11f); lb.setGravity(android.view.Gravity.CENTER);
                            lb.setSingleLine(true); lb.setPadding(0, dpToPx(6), 0, 0);
                            cell.addView(lb);
                            cell.setOnClickListener(v -> openAddQuickPageDialog(dlg));
                            row.addView(cell, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        } else {
                            final int uIdx = idx - 1;
                            final String[] it = mine.get(uIdx);
                            row.addView(makeQuickDirCircleCell(it[1], it[2], "#0A84FF", cardBg, ink1,
                                v -> { dlg.dismiss(); emitToolbarAction("navigate", it[2]); },
                                v -> {
                                    java.util.ArrayList<String[]> cur = getUserQuickPages();
                                    if (cur.size() > 1 && uIdx < cur.size()) {
                                        cur.remove(uIdx);
                                        saveUserQuickPages(cur);
                                        rebuildNativeQuickPagesRow();
                                        android.widget.Toast.makeText(MainActivity.this, "Removed " + it[1], android.widget.Toast.LENGTH_SHORT).show();
                                        dlg.dismiss();
                                        openNativeQuickPagesDialog();
                                    }
                                    return true;
                                }), new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        }
                    }
                    myGridHost.addView(row, rlp);
                }
            };
            renderMyPages.run();

            View div = new View(this);
            div.setBackgroundColor(isDark ? Color.argb(30, 255, 255, 255) : Color.argb(20, 15, 23, 42));
            android.widget.LinearLayout.LayoutParams dLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            dLp.topMargin = dpToPx(6); dLp.bottomMargin = dpToPx(12);
            body.addView(div, dLp);

            body.addView(makeSectionHdr(isDark, "PAGES FOR YOU (LONG-PRESS TO PIN)"));

            // All 12 Categories from Screenshots 14718–14722!
            Object[][] cats = new Object[][]{
                {"Jobs", "#10B981", new String[][]{
                    {"LinkedIn", "https://www.linkedin.com/jobs"}, {"Sarkari Result", "https://www.sarkariresult.com/"},
                    {"Naukri", "https://www.naukri.com/"}, {"Internshala", "https://internshala.com/"},
                    {"IIM Jobs", "https://www.iimjobs.com/"}, {"Indeed", "https://in.indeed.com/"},
                    {"Foundit", "https://www.foundit.in/"}, {"Hirist", "https://www.hirist.tech/"},
                    {"Shine", "https://www.shine.com/"}, {"Freshersworld", "https://www.freshersworld.com/"}
                }},
                {"Indian Government", "#F59E0B", new String[][]{
                    {"India.gov", "https://www.india.gov.in/"}, {"MyGov", "https://www.mygov.in/"},
                    {"Passport", "https://www.passportindia.gov.in/"}, {"Income Tax", "https://www.incometax.gov.in/"},
                    {"UPSC", "https://upsc.gov.in/"}, {"PM India", "https://www.pmindia.gov.in/"},
                    {"UIDAI", "https://uidai.gov.in/"}, {"ISRO", "https://www.isro.gov.in/"},
                    {"DigiLocker", "https://www.digilocker.gov.in/"}, {"UMANG", "https://web.umang.gov.in/"}
                }},
                {"Entertainment", "#EC4899", new String[][]{
                    {"YouTube", "https://m.youtube.com/"}, {"MX Player", "https://www.mxplayer.in/"},
                    {"Zee5", "https://www.zee5.com/"}, {"JioSaavn", "https://www.jiosaavn.com/"},
                    {"Gaana", "https://gaana.com/"}, {"SunNXT", "https://www.sunnxt.com/"},
                    {"Hungama", "https://www.hungama.com/"}, {"Spotify", "https://open.spotify.com/"},
                    {"SonyLIV", "https://www.sonyliv.com/"}, {"Hotstar", "https://www.hotstar.com/"}
                }},
                {"Sports", "#0EA5E9", new String[][]{
                    {"Cricbuzz", "https://m.cricbuzz.com/"}, {"ESPNcricinfo", "https://www.espncricinfo.com/"},
                    {"Dream11", "https://www.dream11.com/"}, {"NDTV Sports", "https://sports.ndtv.com/"},
                    {"Sportskeeda", "https://www.sportskeeda.com/"}, {"NBA", "https://www.nba.com/"},
                    {"MARCA", "https://www.marca.com/"}, {"Yahoo Sports", "https://sports.yahoo.com/"},
                    {"BBC Sport", "https://www.bbc.com/sport"}, {"FIFA", "https://www.fifa.com/"}
                }},
                {"News TV Live", "#EF4444", new String[][]{
                    {"AajTak", "https://www.aajtak.in/"}, {"ABP News", "https://www.abplive.com/"},
                    {"News18", "https://www.news18.com/"}, {"Republic TV", "https://www.republicworld.com/"},
                    {"Times Now", "https://www.timesnownews.com/"}, {"CNBC TV18", "https://www.cnbctv18.com/"},
                    {"Zee News", "https://zeenews.india.com/"}, {"India TV", "https://www.indiatvnews.com/"},
                    {"News24", "https://news24online.com/"}, {"NDTV", "https://www.ndtv.com/"}
                }},
                {"Shopping", "#F97316", new String[][]{
                    {"Amazon", "https://www.amazon.in/"}, {"Flipkart", "https://www.flipkart.com/"},
                    {"Myntra", "https://www.myntra.com/"}, {"JioMart", "https://www.jiomart.com/"},
                    {"Ajio", "https://www.ajio.com/"}, {"Nykaa", "https://www.nykaa.com/"},
                    {"Snapdeal", "https://www.snapdeal.com/"}, {"OLX", "https://www.olx.in/"},
                    {"Meesho", "https://www.meesho.com/"}, {"Bewakoof", "https://www.bewakoof.com/"}
                }},
                {"Social", "#6366F1", new String[][]{
                    {"Facebook", "https://m.facebook.com/"}, {"X", "https://x.com/"},
                    {"LinkedIn", "https://www.linkedin.com/"}, {"Instagram", "https://www.instagram.com/"},
                    {"Pinterest", "https://in.pinterest.com/"}, {"Quora", "https://www.quora.com/"},
                    {"Reddit", "https://www.reddit.com/"}, {"Medium", "https://medium.com/"},
                    {"Tumblr", "https://www.tumblr.com/"}, {"Threads", "https://www.threads.net/"}
                }},
                {"Banking", "#2563EB", new String[][]{
                    {"SBI", "https://www.onlinesbi.sbi/"}, {"HDFC Bank", "https://www.hdfcbank.com/"},
                    {"Axis Bank", "https://www.axisbank.com/"}, {"ICICI Bank", "https://www.icicibank.com/"},
                    {"BankBazaar", "https://www.bankbazaar.com/"}, {"Paytm", "https://paytm.com/"},
                    {"Canara Bank", "https://canarabank.com/"}, {"PhonePe", "https://www.phonepe.com/"},
                    {"Groww", "https://groww.in/"}, {"Zerodha", "https://zerodha.com/"}
                }},
                {"Booking", "#DC2626", new String[][]{
                    {"IRCTC", "https://www.irctc.co.in/"}, {"RedBus", "https://www.redbus.in/"},
                    {"BookMyShow", "https://in.bookmyshow.com/"}, {"MakeMyTrip", "https://www.makemytrip.com/"},
                    {"OYO", "https://www.oyorooms.com/"}, {"Yatra", "https://www.yatra.com/"},
                    {"AbhiBus", "https://www.abhibus.com/"}, {"Airbnb", "https://www.airbnb.co.in/"},
                    {"Trivago", "https://www.trivago.in/"}, {"Ixigo", "https://www.ixigo.com/"}
                }},
                {"Games", "#22C55E", new String[][]{
                    {"CrazyGames", "https://www.crazygames.com/"}, {"Gamezop", "https://www.gamezop.com/"},
                    {"Poki", "https://poki.com/"}, {"JioGames", "https://jiogames.com/"},
                    {"A Games", "https://www.agame.com/"}, {"Chess.com", "https://www.chess.com/"},
                    {"Addicting", "https://www.addictinggames.com/"}, {"Miniclip", "https://www.miniclip.com/"},
                    {"Lichess", "https://lichess.org/"}, {"2048", "https://play2048.co/"}
                }},
                {"News", "#0284C7", new String[][]{
                    {"Times of India", "https://timesofindia.indiatimes.com/"}, {"Hindustan Times", "https://www.hindustantimes.com/"},
                    {"Dailyhunt", "https://m.dailyhunt.in/"}, {"NDTV", "https://www.ndtv.com/"},
                    {"BBC News", "https://www.bbc.com/news"}, {"CNN", "https://edition.cnn.com/"},
                    {"Indian Express", "https://indianexpress.com/"}, {"Mint", "https://www.livemint.com/"},
                    {"Amar Ujala", "https://www.amarujala.com/"}, {"Dainik Bhaskar", "https://www.bhaskar.com/"}
                }},
                {"Travel", "#14B8A6", new String[][]{
                    {"Tripadvisor", "https://www.tripadvisor.in/"}, {"Incredible India", "https://www.incredibleindia.gov.in/"},
                    {"Goibibo", "https://www.goibibo.com/"}, {"Cleartrip", "https://www.cleartrip.com/"},
                    {"Travelguru", "https://www.travelguru.com/"}, {"Rough Guides", "https://www.roughguides.com/"},
                    {"TourHQ", "https://www.tourhq.com/"}, {"Skyscanner", "https://www.skyscanner.co.in/"},
                    {"EaseMyTrip", "https://www.easemytrip.com/"}, {"Agoda", "https://www.agoda.com/"}
                }},
                {"AI & Tools", "#8B5CF6", new String[][]{
                    {"ChatGPT", "https://chatgpt.com/"}, {"Gemini", "https://gemini.google.com/"},
                    {"Perplexity", "https://www.perplexity.ai/"}, {"Claude", "https://claude.ai/"},
                    {"Canva", "https://www.canva.com/"}, {"Translate", "https://translate.google.com/"},
                    {"Google Maps", "https://maps.google.com/"}, {"Google Drive", "https://drive.google.com/"},
                    {"Remove.bg", "https://www.remove.bg/"}, {"ILovePDF", "https://www.ilovepdf.com/"}
                }},
                {"Education & Exams", "#3B82F6", new String[][]{
                    {"NCERT", "https://ncert.nic.in/"}, {"SWAYAM", "https://swayam.gov.in/"},
                    {"Khan Academy", "https://www.khanacademy.org/"}, {"GeeksforGeeks", "https://www.geeksforgeeks.org/"},
                    {"W3Schools", "https://www.w3schools.com/"}, {"Stack Overflow", "https://stackoverflow.com/"},
                    {"Physics Wallah", "https://www.pw.live/"}, {"Unacademy", "https://unacademy.com/"},
                    {"Coursera", "https://www.coursera.org/"}, {"Wikipedia", "https://en.m.wikipedia.org/"}
                }}
            };

            for (Object[] cat : cats) {
                String cTitle = (String) cat[0];
                String cHex   = (String) cat[1];
                String[][] sites = (String[][]) cat[2];

                TextView ch = new TextView(this);
                ch.setText(cTitle);
                ch.setTextColor(ink1); ch.setTextSize(16.5f); ch.setTypeface(null, android.graphics.Typeface.BOLD);
                ch.setPadding(dpToPx(2), dpToPx(12), 0, dpToPx(12));
                body.addView(ch);

                for (int r = 0; r < sites.length; r += 5) {
                    android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                    row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                    android.widget.LinearLayout.LayoutParams rlp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rlp.bottomMargin = dpToPx(14);
                    for (int c = 0; c < 5; c++) {
                        int idx = r + c;
                        if (idx >= sites.length) {
                            row.addView(new View(this), new android.widget.LinearLayout.LayoutParams(0, 1, 1f));
                            continue;
                        }
                        final String sName = sites[idx][0];
                        final String sUrl  = sites[idx][1];
                        row.addView(makeQuickDirCircleCell(sName, sUrl, cHex, cardBg, ink1,
                            v -> { dlg.dismiss(); emitToolbarAction("navigate", sUrl); },
                            v -> { pinSiteToQuickPages(sName, sUrl); return true; }),
                            new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    }
                    body.addView(row, rlp);
                }
            }

            sv.addView(body);
            root.addView(sv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            dlg.setContentView(root);
            android.view.Window win = dlg.getWindow();
            if (win != null) {
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(bgCol));
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    private android.widget.LinearLayout makeQuickDirCircleCell(String name, String url, String fallbackHex, int cardBg, int ink1, View.OnClickListener onClick, View.OnLongClickListener onLongClick) {
        android.widget.LinearLayout cell = new android.widget.LinearLayout(this);
        cell.setOrientation(android.widget.LinearLayout.VERTICAL);
        cell.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        cell.setPadding(dpToPx(2), 0, dpToPx(2), 0);

        FrameLayout circle = new FrameLayout(this);
        circle.setBackground(makeRoundBg(Color.WHITE, 99, Color.argb(30, 15, 23, 42), 1));
        if (Build.VERSION.SDK_INT >= 21) {
            circle.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            circle.setClipToOutline(true);
        }

        TextView mono = new TextView(this);
        mono.setText(name.length() > 0 ? name.substring(0, 1).toUpperCase(java.util.Locale.US) : "W");
        mono.setTextColor(Color.parseColor(fallbackHex)); mono.setTextSize(17f); mono.setTypeface(null, android.graphics.Typeface.BOLD);
        mono.setGravity(android.view.Gravity.CENTER);
        circle.addView(mono, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        android.widget.ImageView iv = new android.widget.ImageView(this);
        iv.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        iv.setPadding(dpToPx(9), dpToPx(9), dpToPx(9), dpToPx(9));
        iv.setVisibility(View.GONE);
        circle.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        try {
            String host = Uri.parse(url).getHost();
            if (host != null && !host.isEmpty()) {
                loadImageAsync("https://www.google.com/s2/favicons?domain=" + host + "&sz=128", iv);
            }
        } catch (Throwable ignored) {}

        cell.addView(circle, new android.widget.LinearLayout.LayoutParams(dpToPx(48), dpToPx(48)));

        TextView lb = new TextView(this);
        lb.setText(name); lb.setTextColor(ink1); lb.setTextSize(10.8f); lb.setGravity(android.view.Gravity.CENTER);
        lb.setSingleLine(true); lb.setEllipsize(android.text.TextUtils.TruncateAt.END);
        lb.setPadding(0, dpToPx(6), 0, 0);
        cell.addView(lb, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        cell.setOnClickListener(onClick);
        if (onLongClick != null) cell.setOnLongClickListener(onLongClick);
        return cell;
    }

    private void openAddQuickPageDialog(final android.app.Dialog parentDirDlg) {
        try {
            final boolean isDark = nativeToolbarDark;
            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.parseColor("#CBD5E1");
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Add Quick Page", null, 0, null, "Cancel", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            final android.widget.EditText nameEt = new android.widget.EditText(this);
            nameEt.setHint("Site Name (e.g. Flipkart)");
            nameEt.setTextColor(ink1); nameEt.setHintTextColor(ink2); nameEt.setTextSize(14f); nameEt.setSingleLine(true);
            nameEt.setBackground(makeRoundBg(cardBg, 16, cardStroke, 1));
            nameEt.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            addSpacedRow(body, nameEt);

            final android.widget.EditText urlEt = new android.widget.EditText(this);
            urlEt.setHint("https://www.flipkart.com");
            urlEt.setTextColor(ink1); urlEt.setHintTextColor(ink2); urlEt.setTextSize(14f); urlEt.setSingleLine(true);
            urlEt.setBackground(makeRoundBg(cardBg, 16, cardStroke, 1));
            urlEt.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            addSpacedRow(body, urlEt);

            TextView saveBtn = new TextView(this);
            saveBtn.setText("Add to Quick Pages"); saveBtn.setTextColor(Color.WHITE); saveBtn.setTextSize(14f); saveBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            saveBtn.setGravity(android.view.Gravity.CENTER);
            saveBtn.setBackground(makeRoundBg(Color.parseColor("#0A84FF"), 99, 0, 0));
            saveBtn.setPadding(dpToPx(14), dpToPx(13), dpToPx(14), dpToPx(13));
            saveBtn.setOnClickListener(v -> {
                String n = nameEt.getText().toString().trim();
                String u = urlEt.getText().toString().trim();
                if (!u.startsWith("http://") && !u.startsWith("https://")) u = "https://" + u;
                if (n.isEmpty()) n = u.replaceFirst("^https?://(www\\.)?", "").split("/")[0];
                hideSoftKeyboard(urlEt);
                pinSiteToQuickPages(n, u);
                dlg.dismiss();
                if (parentDirDlg != null && parentDirDlg.isShowing()) {
                    parentDirDlg.dismiss();
                    openNativeQuickPagesDialog();
                }
            });
            addSpacedRow(body, saveBtn);
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** Reusable 100% Native Inline AdMob Native Ad Card for Read & Watch Hubs */
    private void loadInlineAdMobNativeCard(final FrameLayout slot, final boolean isDark) {
        try {
            AdLoader loader = new AdLoader.Builder(this, ADMOB_NATIVE_TEST_UNIT_ID)
                .forNativeAd(ad -> {
                    if (isFinishing() || isDestroyed()) { ad.destroy(); return; }
                    runOnUiThread(() -> {
                        try {
                            slot.removeAllViews();
                            NativeAdView adView = new NativeAdView(MainActivity.this);
                            adView.setBackground(makeRoundBg(isDark ? Color.parseColor("#161D2E") : Color.WHITE, 16,
                                isDark ? Color.argb(30, 255, 255, 255) : Color.argb(24, 15, 23, 42), 1));
                            if (Build.VERSION.SDK_INT >= 21) {
                                adView.setOutlineProvider(new ViewOutlineProvider() {
                                    @Override public void getOutline(View view, Outline outline) {
                                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(16));
                                    }
                                });
                                adView.setClipToOutline(true);
                            }

                            android.widget.LinearLayout col = new android.widget.LinearLayout(MainActivity.this);
                            col.setOrientation(android.widget.LinearLayout.VERTICAL);

                            MediaView mv = new MediaView(MainActivity.this);
                            if (ad.getMediaContent() != null) mv.setMediaContent(ad.getMediaContent());
                            col.addView(mv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(170)));
                            adView.setMediaView(mv);

                            android.widget.LinearLayout foot = new android.widget.LinearLayout(MainActivity.this);
                            foot.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                            foot.setGravity(android.view.Gravity.CENTER_VERTICAL);
                            foot.setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(10));

                            android.widget.LinearLayout txt = new android.widget.LinearLayout(MainActivity.this);
                            txt.setOrientation(android.widget.LinearLayout.VERTICAL);
                            TextView hl = new TextView(MainActivity.this);
                            hl.setText(ad.getHeadline() != null ? ad.getHeadline() : "Sponsored");
                            hl.setTextColor(isDark ? Color.WHITE : Color.parseColor("#0F172A"));
                            hl.setTextSize(13.8f); hl.setTypeface(null, android.graphics.Typeface.BOLD); hl.setSingleLine(true);
                            TextView bd = new TextView(MainActivity.this);
                            bd.setText("Sponsored · " + (ad.getBody() != null ? ad.getBody() : "Learn more"));
                            bd.setTextColor(isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569"));
                            bd.setTextSize(11.5f); bd.setSingleLine(true);
                            txt.addView(hl); txt.addView(bd);
                            foot.addView(txt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                            adView.setHeadlineView(hl); adView.setBodyView(bd);

                            Button cta = new Button(MainActivity.this);
                            cta.setText(ad.getCallToAction() != null ? ad.getCallToAction() : "OPEN");
                            cta.setTextColor(Color.WHITE); cta.setTextSize(11.5f); cta.setTypeface(null, android.graphics.Typeface.BOLD);
                            cta.setMinHeight(0); cta.setMinimumHeight(0); cta.setMinWidth(0); cta.setMinimumWidth(0);
                            cta.setPadding(dpToPx(14), dpToPx(7), dpToPx(14), dpToPx(7));
                            cta.setBackground(makeRoundBg(Color.parseColor("#0A84FF"), 99, 0, 0));
                            foot.addView(cta);
                            adView.setCallToActionView(cta);

                            col.addView(foot);
                            adView.addView(col);
                            adView.setNativeAd(ad);
                            slot.addView(adView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                            slot.setVisibility(View.VISIBLE);
                        } catch (Throwable ignored) {}
                    });
                })
                .withNativeAdOptions(new NativeAdOptions.Builder().setVideoOptions(new VideoOptions.Builder().setStartMuted(true).build()).build())
                .build();
            loader.loadAd(new AdRequest.Builder().build());
        } catch (Throwable ignored) {}
    }

    /** 100% Native JioSphere-Style Full Read Hub (14728–14729 + Inline AdMob!) */
    private void openNativeReadHubDialog() {
        try {
            final boolean isDark = nativeToolbarDark;
            final int bgCol  = isDark ? Color.parseColor("#0B0E14") : Color.parseColor("#F4F6FB");
            final int cardBg = isDark ? Color.parseColor("#161B26") : Color.WHITE;
            final int ink1   = isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
            final int ink2   = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");

            final android.app.Dialog dlg = new android.app.Dialog(this, android.R.style.Theme_NoTitleBar);
            dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

            android.widget.LinearLayout root = new android.widget.LinearLayout(this);
            root.setOrientation(android.widget.LinearLayout.VERTICAL);
            root.setBackground(makeLiquidBackdrop(isDark));
            root.setPadding(0, statusInsetPx, 0, navInsetPx);

            // Top bar: < Read + Filter
            android.widget.LinearLayout top = new android.widget.LinearLayout(this);
            top.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            top.setGravity(android.view.Gravity.CENTER_VERTICAL);
            top.setPadding(dpToPx(10), dpToPx(12), dpToPx(12), dpToPx(10));

            FrameLayout backBtn = makeIconBox("back", ink1, Color.TRANSPARENT, 38, 22, 99);
            backBtn.setOnClickListener(v -> dlg.dismiss());
            top.addView(backBtn);

            TextView titleTv = new TextView(this);
            titleTv.setText("Read"); titleTv.setTextColor(ink1); titleTv.setTextSize(19f); titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
            titleTv.setPadding(dpToPx(8), 0, 0, 0);
            top.addView(titleTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            FrameLayout fltBtn = makeIconBox("sliders", ink1, Color.TRANSPARENT, 38, 20, 99);
            fltBtn.setOnClickListener(v -> { dlg.dismiss(); openNativeInterestsDialog(); });
            top.addView(fltBtn);
            root.addView(top);

            android.widget.ScrollView sv = new android.widget.ScrollView(this);
            sv.setVerticalScrollBarEnabled(false);
            android.widget.LinearLayout body = new android.widget.LinearLayout(this);
            body.setOrientation(android.widget.LinearLayout.VERTICAL);
            body.setPadding(dpToPx(14), dpToPx(4), dpToPx(14), dpToPx(26));

            java.util.ArrayList<String[]> news = new java.util.ArrayList<>(nhCachedNews);
            if (news.isEmpty()) news.addAll(loadNewsFromDiskCache(nhActiveCat));

            // 1. Top News Featured Hero Carousel
            TextView h1 = new TextView(this);
            h1.setText("Top News"); h1.setTextColor(ink1); h1.setTextSize(17.5f); h1.setTypeface(null, android.graphics.Typeface.BOLD);
            h1.setPadding(0, dpToPx(4), 0, dpToPx(10));
            body.addView(h1);

            android.widget.HorizontalScrollView heroHsv = new android.widget.HorizontalScrollView(this);
            heroHsv.setHorizontalScrollBarEnabled(false);
            android.widget.LinearLayout heroRow = new android.widget.LinearLayout(this);
            heroRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            int heroW = getResources().getDisplayMetrics().widthPixels - dpToPx(44);
            int heroN = Math.min(5, news.size());
            for (int i = 0; i < heroN; i++) {
                final String[] it = news.get(i);
                android.widget.LinearLayout hc = new android.widget.LinearLayout(this);
                hc.setOrientation(android.widget.LinearLayout.VERTICAL);

                FrameLayout imgBox = new FrameLayout(this);
                imgBox.setBackground(makeRoundBg(cardBg, 18, 0, 0));
                if (Build.VERSION.SDK_INT >= 21) {
                    imgBox.setOutlineProvider(new ViewOutlineProvider() {
                        @Override public void getOutline(View view, Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(18));
                        }
                    });
                    imgBox.setClipToOutline(true);
                }
                android.widget.ImageView iv = new android.widget.ImageView(this);
                iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                imgBox.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                loadNewsPhotoWithFallback(it.length > 3 ? it[3] : "", it[2], iv);
                hc.addView(imgBox, new android.widget.LinearLayout.LayoutParams(heroW, dpToPx(188)));

                TextView ht = new TextView(this);
                ht.setText(it[0]); ht.setTextColor(ink1); ht.setTextSize(14.5f); ht.setTypeface(null, android.graphics.Typeface.BOLD);
                ht.setMaxLines(2); ht.setEllipsize(android.text.TextUtils.TruncateAt.END);
                ht.setPadding(dpToPx(2), dpToPx(10), dpToPx(2), dpToPx(4));
                hc.addView(ht);

                android.widget.LinearLayout metaRow = new android.widget.LinearLayout(this);
                metaRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                metaRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
                TextView hm = new TextView(this);
                hm.setText(it[1]); hm.setTextColor(ink2); hm.setTextSize(12f);
                metaRow.addView(hm, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                FrameLayout sh = makeIconBox("share_nodes", Color.parseColor("#38BDF8"), Color.TRANSPARENT, 30, 16, 99);
                sh.setOnClickListener(v -> new LumenBridge().shareText(it[0], it[2]));
                metaRow.addView(sh);
                hc.addView(metaRow);

                hc.setOnClickListener(v -> { dlg.dismiss(); emitToolbarAction("navigate", it[2]); });
                android.widget.LinearLayout.LayoutParams hLp = new android.widget.LinearLayout.LayoutParams(heroW, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) hLp.leftMargin = dpToPx(12);
                heroRow.addView(hc, hLp);
            }
            heroHsv.addView(heroRow);
            body.addView(heroHsv);

            // Indicator Dots
            android.widget.LinearLayout dots = new android.widget.LinearLayout(this);
            dots.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            dots.setGravity(android.view.Gravity.CENTER);
            dots.setPadding(0, dpToPx(12), 0, dpToPx(16));
            for (int d = 0; d < Math.max(1, heroN); d++) {
                View dot = new View(this);
                dot.setBackground(makeRoundBg(d == 0 ? Color.parseColor("#2DD4BF") : ink2, 99, 0, 0));
                android.widget.LinearLayout.LayoutParams dLp = new android.widget.LinearLayout.LayoutParams(dpToPx(d == 0 ? 22 : 6), dpToPx(6));
                if (d > 0) dLp.leftMargin = dpToPx(6);
                dots.addView(dot, dLp);
            }
            body.addView(dots);

            // 2. Web Stories Horizontal Portrait Row (14728.png)
            TextView wsH = new TextView(this);
            wsH.setText("Web stories"); wsH.setTextColor(ink1); wsH.setTextSize(16.5f); wsH.setTypeface(null, android.graphics.Typeface.BOLD);
            wsH.setPadding(0, dpToPx(2), 0, dpToPx(10));
            body.addView(wsH);

            android.widget.HorizontalScrollView wsHsv = new android.widget.HorizontalScrollView(this);
            wsHsv.setHorizontalScrollBarEnabled(false);
            android.widget.LinearLayout wsRow = new android.widget.LinearLayout(this);
            wsRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            int wsStart = Math.min(2, news.size());
            int wsEnd   = Math.min(wsStart + 6, news.size());
            for (int i = wsStart; i < wsEnd; i++) {
                final String[] it = news.get(i);
                FrameLayout sc = new FrameLayout(this);
                sc.setBackground(makeRoundBg(cardBg, 16, 0, 0));
                if (Build.VERSION.SDK_INT >= 21) {
                    sc.setOutlineProvider(new ViewOutlineProvider() {
                        @Override public void getOutline(View view, Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(16));
                        }
                    });
                    sc.setClipToOutline(true);
                }
                android.widget.ImageView iv = new android.widget.ImageView(this);
                iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                sc.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                loadNewsPhotoWithFallback(it.length > 3 ? it[3] : "", it[2], iv);

                View scrim = new View(this);
                scrim.setBackground(new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{ Color.TRANSPARENT, Color.argb(215, 10, 14, 24) }));
                sc.addView(scrim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                TextView cap = new TextView(this);
                cap.setText(it[0]); cap.setTextColor(Color.WHITE); cap.setTextSize(11.5f); cap.setTypeface(null, android.graphics.Typeface.BOLD);
                cap.setMaxLines(3); cap.setEllipsize(android.text.TextUtils.TruncateAt.END);
                cap.setPadding(dpToPx(9), dpToPx(8), dpToPx(9), dpToPx(10));
                FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cLp.gravity = android.view.Gravity.BOTTOM;
                sc.addView(cap, cLp);

                final int storyIdx = i;
                sc.setOnClickListener(v -> openNativeStoryViewerDialog(news, storyIdx, dlg));
                android.widget.LinearLayout.LayoutParams sLp = new android.widget.LinearLayout.LayoutParams(dpToPx(134), dpToPx(198));
                if (i > wsStart) sLp.leftMargin = dpToPx(10);
                wsRow.addView(sc, sLp);
            }
            wsHsv.addView(wsRow);
            body.addView(wsHsv);

            // 3. Headlines List with Inline Native AdMob Card (14729.png)
            TextView lh = new TextView(this);
            lh.setText("Latest Headlines"); lh.setTextColor(ink1); lh.setTextSize(16.5f); lh.setTypeface(null, android.graphics.Typeface.BOLD);
            lh.setPadding(0, dpToPx(18), 0, dpToPx(8));
            body.addView(lh);

            for (int i = 0; i < news.size(); i++) {
                final String[] it = news.get(i);
                if (i == 2) {
                    FrameLayout adSlot = new FrameLayout(this);
                    adSlot.setVisibility(View.GONE);
                    android.widget.LinearLayout.LayoutParams aLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    aLp.topMargin = dpToPx(8); aLp.bottomMargin = dpToPx(12);
                    body.addView(adSlot, aLp);
                    loadInlineAdMobNativeCard(adSlot, isDark);
                }
                android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setPadding(0, dpToPx(10), 0, dpToPx(10));

                FrameLayout thumb = new FrameLayout(this);
                thumb.setBackground(makeRoundBg(cardBg, 14, 0, 0));
                if (Build.VERSION.SDK_INT >= 21) {
                    thumb.setOutlineProvider(new ViewOutlineProvider() {
                        @Override public void getOutline(View view, Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(14));
                        }
                    });
                    thumb.setClipToOutline(true);
                }
                android.widget.ImageView iv = new android.widget.ImageView(this);
                iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                thumb.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                loadNewsPhotoWithFallback(it.length > 3 ? it[3] : "", it[2], iv);
                android.widget.LinearLayout.LayoutParams thLp = new android.widget.LinearLayout.LayoutParams(dpToPx(84), dpToPx(66));
                thLp.rightMargin = dpToPx(12);
                row.addView(thumb, thLp);

                android.widget.LinearLayout col = new android.widget.LinearLayout(this);
                col.setOrientation(android.widget.LinearLayout.VERTICAL);
                TextView t1 = new TextView(this);
                t1.setText(it[0]); t1.setTextColor(ink1); t1.setTextSize(14f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
                t1.setMaxLines(3); t1.setEllipsize(android.text.TextUtils.TruncateAt.END);
                col.addView(t1);

                android.widget.LinearLayout mr = new android.widget.LinearLayout(this);
                mr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                mr.setGravity(android.view.Gravity.CENTER_VERTICAL);
                mr.setPadding(0, dpToPx(4), 0, 0);
                TextView t2 = new TextView(this);
                t2.setText(it[1]); t2.setTextColor(ink2); t2.setTextSize(11.5f);
                mr.addView(t2, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                FrameLayout sh = makeIconBox("share_nodes", Color.parseColor("#38BDF8"), Color.TRANSPARENT, 26, 14, 99);
                sh.setOnClickListener(v -> new LumenBridge().shareText(it[0], it[2]));
                mr.addView(sh);
                col.addView(mr);

                row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.setOnClickListener(v -> { dlg.dismiss(); emitToolbarAction("navigate", it[2]); });
                body.addView(row);
            }

            sv.addView(body);
            root.addView(sv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            dlg.setContentView(root);
            android.view.Window win = dlg.getWindow();
            if (win != null) {
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(bgCol));
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 100% Native JioSphere-Style Full Watch Hub (14725–14727 + Inline AdMob!) */
    private void openNativeWatchHubDialog() {
        try {
            final boolean isDark = nativeToolbarDark;
            final int bgCol  = isDark ? Color.parseColor("#0B0E14") : Color.parseColor("#F4F6FB");
            final int cardBg = isDark ? Color.parseColor("#161B26") : Color.WHITE;
            final int ink1   = isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
            final int ink2   = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");

            final android.app.Dialog dlg = new android.app.Dialog(this, android.R.style.Theme_NoTitleBar);
            dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

            android.widget.LinearLayout root = new android.widget.LinearLayout(this);
            root.setOrientation(android.widget.LinearLayout.VERTICAL);
            root.setBackground(makeLiquidBackdrop(isDark));
            root.setPadding(0, statusInsetPx, 0, navInsetPx);

            // Top bar: < Watch + Filter
            android.widget.LinearLayout top = new android.widget.LinearLayout(this);
            top.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            top.setGravity(android.view.Gravity.CENTER_VERTICAL);
            top.setPadding(dpToPx(10), dpToPx(12), dpToPx(12), dpToPx(10));

            FrameLayout backBtn = makeIconBox("back", ink1, Color.TRANSPARENT, 38, 22, 99);
            backBtn.setOnClickListener(v -> dlg.dismiss());
            top.addView(backBtn);

            TextView titleTv = new TextView(this);
            titleTv.setText("Watch"); titleTv.setTextColor(ink1); titleTv.setTextSize(19f); titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
            titleTv.setPadding(dpToPx(8), 0, 0, 0);
            top.addView(titleTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            // Clean top bar (no top-right filter icon)
            root.addView(top);

            android.widget.ScrollView sv = new android.widget.ScrollView(this);
            sv.setVerticalScrollBarEnabled(false);
            android.widget.LinearLayout body = new android.widget.LinearLayout(this);
            body.setOrientation(android.widget.LinearLayout.VERTICAL);
            body.setPadding(dpToPx(14), dpToPx(4), dpToPx(14), dpToPx(26));

            java.util.ArrayList<String[]> vids = new java.util.ArrayList<>(nhCachedVideos);

            // 1. Trending Video Carousel (14725.png)
            TextView h1 = new TextView(this);
            h1.setText("Trending"); h1.setTextColor(ink1); h1.setTextSize(17.5f); h1.setTypeface(null, android.graphics.Typeface.BOLD);
            h1.setPadding(0, dpToPx(4), 0, dpToPx(10));
            body.addView(h1);

            android.widget.HorizontalScrollView trHsv = new android.widget.HorizontalScrollView(this);
            trHsv.setHorizontalScrollBarEnabled(false);
            android.widget.LinearLayout trRow = new android.widget.LinearLayout(this);
            trRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            int heroW = getResources().getDisplayMetrics().widthPixels - dpToPx(40);
            int heroN = Math.min(5, vids.size());
            for (int i = 0; i < heroN; i++) {
                final String[] v = vids.get(i);
                FrameLayout vc = new FrameLayout(this);
                vc.setBackground(makeRoundBg(cardBg, 18, 0, 0));
                if (Build.VERSION.SDK_INT >= 21) {
                    vc.setOutlineProvider(new ViewOutlineProvider() {
                        @Override public void getOutline(View view, Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(18));
                        }
                    });
                    vc.setClipToOutline(true);
                }
                android.widget.ImageView iv = new android.widget.ImageView(this);
                iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                vc.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                if (v[1] != null && !v[1].isEmpty()) loadImageAsync(v[1], iv);

                vc.setOnClickListener(view -> { dlg.dismiss(); emitToolbarAction("navigate", v[2]); });
                android.widget.LinearLayout.LayoutParams vLp = new android.widget.LinearLayout.LayoutParams(heroW, dpToPx(194));
                if (i > 0) vLp.leftMargin = dpToPx(12);
                trRow.addView(vc, vLp);
            }
            trHsv.addView(trRow);
            body.addView(trHsv);

            // Indicator Dots
            android.widget.LinearLayout dots = new android.widget.LinearLayout(this);
            dots.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            dots.setGravity(android.view.Gravity.CENTER);
            dots.setPadding(0, dpToPx(12), 0, dpToPx(16));
            for (int d = 0; d < Math.max(1, heroN); d++) {
                View dot = new View(this);
                dot.setBackground(makeRoundBg(d == 0 ? Color.parseColor("#2DD4BF") : ink2, 99, 0, 0));
                android.widget.LinearLayout.LayoutParams dLp = new android.widget.LinearLayout.LayoutParams(dpToPx(d == 0 ? 22 : 6), dpToPx(6));
                if (d > 0) dLp.leftMargin = dpToPx(6);
                dots.addView(dot, dLp);
            }
            body.addView(dots);

            // 2. Songs & Entertainment Sections with Full-Width 16:9 Cards + Inline AdMob Ads!
            String[] sections = new String[]{ "Songs", "Entertainment" };
            for (String sec : sections) {
                TextView sh = new TextView(this);
                sh.setText(sec); sh.setTextColor(ink1); sh.setTextSize(17.5f); sh.setTypeface(null, android.graphics.Typeface.BOLD);
                sh.setPadding(0, dpToPx(6), 0, dpToPx(10));
                body.addView(sh);

                int shown = 0;
                for (final String[] v : vids) {
                    if (!sec.equals(v[3])) continue;
                    if (shown == 1) {
                        FrameLayout adSlot = new FrameLayout(this);
                        adSlot.setVisibility(View.GONE);
                        android.widget.LinearLayout.LayoutParams aLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        aLp.topMargin = dpToPx(4); aLp.bottomMargin = dpToPx(14);
                        body.addView(adSlot, aLp);
                        loadInlineAdMobNativeCard(adSlot, isDark);
                    }
                    android.widget.LinearLayout item = new android.widget.LinearLayout(this);
                    item.setOrientation(android.widget.LinearLayout.VERTICAL);

                    FrameLayout thumb = new FrameLayout(this);
                    thumb.setBackground(makeRoundBg(cardBg, 18, 0, 0));
                    if (Build.VERSION.SDK_INT >= 21) {
                        thumb.setOutlineProvider(new ViewOutlineProvider() {
                            @Override public void getOutline(View view, Outline outline) {
                                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(18));
                            }
                        });
                        thumb.setClipToOutline(true);
                    }
                    android.widget.ImageView iv = new android.widget.ImageView(this);
                    iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                    thumb.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    if (v[1] != null && !v[1].isEmpty()) loadImageAsync(v[1], iv);
                    item.addView(thumb, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(198)));

                    TextView vt = new TextView(this);
                    vt.setText(v[0]); vt.setTextColor(ink1); vt.setTextSize(14f); vt.setTypeface(null, android.graphics.Typeface.BOLD);
                    vt.setMaxLines(2); vt.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    vt.setPadding(dpToPx(2), dpToPx(8), dpToPx(2), dpToPx(2));
                    item.addView(vt);

                    TextView vm = new TextView(this);
                    vm.setText("YouTube · " + sec); vm.setTextColor(ink2); vm.setTextSize(11.5f);
                    vm.setPadding(dpToPx(2), 0, dpToPx(2), dpToPx(14));
                    item.addView(vm);

                    item.setOnClickListener(view -> { dlg.dismiss(); emitToolbarAction("navigate", v[2]); });
                    body.addView(item);
                    shown++;
                }

                TextView moreBtn = new TextView(this);
                moreBtn.setText("More ⌄");
                moreBtn.setTextColor(Color.parseColor("#2DD4BF")); moreBtn.setTextSize(13f); moreBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                moreBtn.setGravity(android.view.Gravity.CENTER);
                moreBtn.setBackground(makeRoundBg(Color.TRANSPARENT, 99, isDark ? Color.argb(64, 255, 255, 255) : Color.argb(48, 15, 23, 42), 1));
                moreBtn.setPadding(dpToPx(24), dpToPx(8), dpToPx(24), dpToPx(8));
                final String moreUrl = "Songs".equals(sec) ? "https://m.youtube.com/results?search_query=latest+hindi+punjabi+songs" : "https://m.youtube.com/feed/trending";
                moreBtn.setOnClickListener(view -> { dlg.dismiss(); emitToolbarAction("navigate", moreUrl); });
                android.widget.LinearLayout.LayoutParams mLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mLp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
                mLp.bottomMargin = dpToPx(16);
                body.addView(moreBtn, mLp);
            }

            sv.addView(body);
            root.addView(sv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            dlg.setContentView(root);
            android.view.Window win = dlg.getWindow();
            if (win != null) {
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(bgCol));
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 1. Native Your Day Customize Sheet (iOS Liquid Glass 22dp Cards) */
    private void openNativeYourDayDialog(String json) {
        try {
            org.json.JSONObject st = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            final boolean isDark = st.optBoolean("dark", nativeToolbarDark);
            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createBaseNativeSheet(isDark, "Your Day Cards", null, 0, null, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            String[][] defs = new String[][]{
                {"yd_fest",    "Today Festival",       "Indian festivals & special days"},
                {"yd_market",  "Live Market",          "NIFTY 50, SENSEX & US indices"},
                {"yd_timewx",  "Local Time + Weather", "Live clock, date & temperature"},
                {"yd_cricket", "Live Cricket",         "Live match scores & commentary"},
                {"yd_thisday", "This Day",             "Today in world history"},
                {"yd_metal",   "Silver & Gold",        "Live 24K Gold & Silver India rate"}
            };
            View[] cardViews = new View[]{ nhFestCard, nhMktCard, nhTimeCard, nhCricCard, nhThisDayCard, nhGoldCard };

            body.addView(makeSectionHdr(isDark, "HOME SECTIONS"));
            android.content.SharedPreferences secSp = getSharedPreferences("smart_native_prefs", MODE_PRIVATE);
            String[][] secDefs = new String[][]{
                {"sec_yd", "Your Day", "Weather, Cricket, Market, Festival & Gold"},
                {"sec_tr", "Trending", "Photo Gallery, Free Games, Shorts & Movies"},
                {"sec_rd", "Read",     "Top News Headlines & Stories"},
                {"sec_wt", "Watch",    "Trending Videos Carousel"}
            };
            for (final String[] sd : secDefs) {
                boolean sOn = secSp.getBoolean(sd[0], true);
                addSpacedRow(body, makeNativeSwitchRow(isDark, sd[1], sd[2], sOn, isOn -> {
                    secSp.edit().putBoolean(sd[0], isOn).apply();
                    applyHomeSectionVisibility();
                }));
            }

            body.addView(makeSectionHdr(isDark, "YOUR DAY CARDS"));
            for (int i = 0; i < defs.length; i++) {
                final String k = defs[i][0];
                final View cv = cardViews[i];
                boolean on = st.optBoolean(k, true);
                addSpacedRow(body, makeNativeSwitchRow(isDark, defs[i][1], defs[i][2], on, isOn -> {
                    if (cv != null) cv.setVisibility(isOn ? View.VISIBLE : View.GONE);
                    emitSheetAction("toggleYourDayCard", k + ":" + (isOn ? "1" : "0"));
                }));
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 2. Native Secure DNS Sheet (Exact iOS Liquid Glass Screenshot Match!) */
    private void openNativeDnsDialog(String json) {
        try {
            org.json.JSONObject st = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            final boolean isDark = st.optBoolean("dark", nativeToolbarDark);
            final String curDns  = st.optString("dns", "off");
            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Secure DNS", null, 0, null, "Done", false, 0.78f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            String[][] providers = new String[][]{
                {"off",        "×",   "#7B8794", "Current Service Provider",      "Use default network DNS",          ""},
                {"google",     "8.8", "#2563EB", "Google (Public DNS)",           "dns.google · Fast & reliable",     "https://dns.google/dns-query"},
                {"cloudflare", "1.1", "#EA580C", "Cloudflare (1.1.1.1)",          "1.1.1.1 · Fast & private DoH",     "https://cloudflare-dns.com/dns-query"},
                {"clean",      "CB",  "#059669", "CleanBrowsing (Family Filter)", "doh.cleanbrowsing.org · Family safe","https://doh.cleanbrowsing.org/doh/family-filter/"},
                {"opendns",    "OD",  "#D97706", "OpenDNS",                       "doh.opendns.com · Cisco OpenDNS DoH","https://doh.opendns.com/dns-query"},
                {"adguard",    "AG",  "#10B981", "AdGuard DNS (Ad-Blocking)",     "dns.adguard-dns.com · Blocks ads", "https://dns.adguard-dns.com/dns-query"}
            };
            String curTitle = "Off (System Default)";
            boolean isEncrypted = !"off".equals(curDns);
            for (String[] pr : providers) if (pr[0].equals(curDns) && isEncrypted) curTitle = pr[3];

            // Soft pale-blue Hero Banner
            android.widget.LinearLayout hero = new android.widget.LinearLayout(this);
            hero.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            hero.setGravity(android.view.Gravity.CENTER_VERTICAL);
            int heroTop  = isDark ? Color.argb(242, 24, 42, 72) : Color.argb(250, 236, 248, 255);
            int heroBot  = isDark ? Color.argb(245, 16, 29, 52) : Color.argb(246, 219, 239, 254);
            int heroStrk = isDark ? Color.argb(85, 56, 189, 248) : Color.argb(220, 147, 197, 253);
            hero.setBackground(makeLiquidGlassSurface(heroTop, heroBot, 22, heroStrk, 1, isDark ? Color.argb(46, 255, 255, 255) : Color.argb(190, 255, 255, 255)));
            hero.setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14));
            applyLiquidElevation(hero, 6, Color.argb(isDark ? 110 : 58, 10, 132, 255));

            FrameLayout hIco = makeGradientIconBox("globe", "#22A2FF", "#0A84FF", 42, 21, 13, Color.argb(85, 10, 132, 255));
            android.widget.LinearLayout.LayoutParams hIcoLp = new android.widget.LinearLayout.LayoutParams(dpToPx(42), dpToPx(42));
            hIcoLp.rightMargin = dpToPx(12);
            hero.addView(hIco, hIcoLp);

            android.widget.LinearLayout hCol = new android.widget.LinearLayout(this);
            hCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView hState = new TextView(this);
            hState.setText(isEncrypted ? "● Encrypted DoH Active" : "● Standard Network");
            hState.setTextColor(isEncrypted ? Color.parseColor("#10B981") : ink2);
            hState.setTextSize(11.5f); hState.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView hTitle = new TextView(this);
            hTitle.setText(curTitle); hTitle.setTextColor(ink1); hTitle.setTextSize(15.5f); hTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            hCol.addView(hState); hCol.addView(hTitle);
            hero.addView(hCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView proto = new TextView(this);
            proto.setText(isEncrypted ? "DoH" : "STD");
            proto.setTextColor(Color.parseColor("#0284C7"));
            proto.setTextSize(11.5f); proto.setTypeface(null, android.graphics.Typeface.BOLD);
            proto.setBackground(makeRoundBg(isDark ? Color.argb(46, 14, 165, 233) : Color.parseColor("#D6F0FD"), 99, 0, 0));
            proto.setPadding(dpToPx(11), dpToPx(5), dpToPx(11), dpToPx(5));
            hero.addView(proto);
            addSpacedRow(body, hero);

            body.addView(makeSectionHdr(isDark, "CHOOSE DNS PROVIDER (CHROME PRESETS)"));
            for (final String[] pr : providers) {
                final String key = pr[0];
                boolean act = key.equals(curDns);
                android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setBackground(act ? makeLiquidGlassCardSelected(isDark, 20, Color.parseColor("#0A84FF")) : makeLiquidGlassCard(isDark, 20));
                row.setPadding(dpToPx(13), dpToPx(12), dpToPx(13), dpToPx(12));
                applyLiquidElevation(row, act ? 6 : 4, act ? Color.argb(isDark ? 115 : 64, 10, 132, 255) : softShadow);

                TextView badge = new TextView(this);
                badge.setText(pr[1]); badge.setTextColor(Color.WHITE); badge.setTextSize(13f);
                badge.setTypeface(null, android.graphics.Typeface.BOLD); badge.setGravity(android.view.Gravity.CENTER);
                badge.setBackground(makeRoundBg(Color.parseColor(pr[2]), 12, 0, 0));
                android.widget.LinearLayout.LayoutParams bLp = new android.widget.LinearLayout.LayoutParams(dpToPx(38), dpToPx(38));
                bLp.rightMargin = dpToPx(12);
                row.addView(badge, bLp);

                android.widget.LinearLayout col = new android.widget.LinearLayout(this);
                col.setOrientation(android.widget.LinearLayout.VERTICAL);
                TextView t1 = new TextView(this); t1.setText(pr[3]); t1.setTextColor(ink1); t1.setTextSize(13.8f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
                TextView t2 = new TextView(this); t2.setText(pr[4]); t2.setTextColor(ink2); t2.setTextSize(11.2f);
                col.addView(t1); col.addView(t2);
                row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (act) {
                    TextView chk = new TextView(this);
                    chk.setText("✓"); chk.setTextColor(Color.parseColor("#0A84FF")); chk.setTextSize(12.5f);
                    chk.setTypeface(null, android.graphics.Typeface.BOLD); chk.setGravity(android.view.Gravity.CENTER);
                    chk.setBackground(makeRoundBg(Color.argb(38, 10, 132, 255), 99, 0, 0));
                    row.addView(chk, new android.widget.LinearLayout.LayoutParams(dpToPx(26), dpToPx(26)));
                }
                row.setOnClickListener(v -> {
                    dlg.dismiss();
                    new LumenBridge().setAppDns(pr[5], pr[3]);
                    emitSheetAction("setDnsMode", key);
                });
                addSpacedRow(body, row);
            }

            // Customised DoH URL Card
            android.widget.LinearLayout custCard = new android.widget.LinearLayout(this);
            custCard.setOrientation(android.widget.LinearLayout.VERTICAL);
            custCard.setBackground(makeRoundBg(cardBg, 22, cardStroke, 1));
            custCard.setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14));
            applyLiquidElevation(custCard, 3, softShadow);

            TextView custHdr = new TextView(this);
            custHdr.setText("CUSTOMISED DOH URL");
            custHdr.setTextColor(ink2); custHdr.setTextSize(11f); custHdr.setTypeface(null, android.graphics.Typeface.BOLD);
            if (Build.VERSION.SDK_INT >= 21) custHdr.setLetterSpacing(0.06f);
            custHdr.setPadding(dpToPx(2), 0, 0, dpToPx(8));
            custCard.addView(custHdr);

            final android.widget.EditText dnsInput = new android.widget.EditText(this);
            dnsInput.setHint("e.g. https://doh.opendns.com/dns-query");
            dnsInput.setTextColor(ink1); dnsInput.setHintTextColor(ink2);
            dnsInput.setTextSize(13.2f); dnsInput.setSingleLine(true);
            dnsInput.setBackground(makeRoundBg(isDark ? Color.parseColor("#131824") : Color.parseColor("#F8FAFC"), 14, isDark ? Color.argb(28, 255, 255, 255) : Color.parseColor("#CBD5E1"), 1));
            dnsInput.setPadding(dpToPx(13), dpToPx(11), dpToPx(13), dpToPx(11));
            android.widget.LinearLayout.LayoutParams diLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            diLp.bottomMargin = dpToPx(11);
            custCard.addView(dnsInput, diLp);

            android.widget.LinearLayout btnRow = new android.widget.LinearLayout(this);
            btnRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);

            TextView useBtn = new TextView(this);
            useBtn.setText("Use Custom DNS"); useBtn.setTextColor(Color.WHITE); useBtn.setTextSize(13f);
            useBtn.setTypeface(null, android.graphics.Typeface.BOLD); useBtn.setGravity(android.view.Gravity.CENTER);
            android.graphics.drawable.GradientDrawable useBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[]{ Color.parseColor("#1DA1FF"), Color.parseColor("#0A7BFF") });
            useBg.setCornerRadius(dpToPx(99));
            useBtn.setBackground(useBg);
            applyLiquidElevation(useBtn, 4, Color.argb(85, 10, 132, 255));
            useBtn.setPadding(dpToPx(12), dpToPx(11), dpToPx(12), dpToPx(11));
            useBtn.setOnClickListener(v -> {
                String u = dnsInput.getText().toString().trim();
                if (u.startsWith("https://")) {
                    new LumenBridge().setAppDns(u, "Custom DoH");
                    emitSheetAction("setDnsMode", "custom");
                    dlg.dismiss();
                } else {
                    android.widget.Toast.makeText(MainActivity.this, "Enter a valid https:// DoH URL", android.widget.Toast.LENGTH_SHORT).show();
                }
            });
            btnRow.addView(useBtn, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.35f));

            btnRow.addView(new View(this), new android.widget.LinearLayout.LayoutParams(dpToPx(9), 1));

            TextView sysBtn = new TextView(this);
            sysBtn.setText("System DNS ↗"); sysBtn.setTextColor(Color.parseColor("#007AFF")); sysBtn.setTextSize(12.8f);
            sysBtn.setTypeface(null, android.graphics.Typeface.BOLD); sysBtn.setGravity(android.view.Gravity.CENTER);
            sysBtn.setBackground(makeRoundBg(isDark ? Color.parseColor("#252E42") : Color.parseColor("#E8ECF2"), 99, 0, 0));
            sysBtn.setPadding(dpToPx(10), dpToPx(11), dpToPx(10), dpToPx(11));
            sysBtn.setOnClickListener(v -> {
                try { startActivity(new Intent(android.provider.Settings.ACTION_WIRELESS_SETTINGS)); }
                catch (Throwable ignored) {}
            });
            btnRow.addView(sysBtn, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));
            custCard.addView(btnRow);

            TextView note = new TextView(this);
            note.setText("Applies only to Smart Browser (other phone apps stay unaffected). Android displays the key icon while encrypted DNS is active and turns off automatically when you close Smart Browser.");
            note.setTextColor(ink2); note.setTextSize(11.2f); note.setPadding(0, dpToPx(11), 0, 0);
            custCard.addView(note);
            addSpacedRow(body, custCard);

            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 2b. Native Site Info & Security Sheet (Exact google.com Screenshot Match!) */
    private void openNativeSiteInfoDialog() {
        try {
            if (activeNativeSheetDialog != null && activeNativeSheetDialog.isShowing()) {
                try { activeNativeSheetDialog.dismiss(); } catch (Throwable ignored) {}
            }
            final boolean isDark  = nativeToolbarDark;
            final int sheetBg     = isDark ? Color.parseColor("#131824") : Color.parseColor("#F4F6FB");
            final int sheetBorder = isDark ? Color.argb(46, 255, 255, 255) : Color.argb(245, 255, 255, 255);
            final int cardBg      = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke  = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1        = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2        = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int pillBg      = isDark ? Color.parseColor("#252E42") : Color.parseColor("#E6EAF0");
            final int softShadow  = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(34, 15, 23, 42);

            String url = nativeCurrentPageUrl;
            if ((url == null || url.isEmpty()) && activeContentWebView != null) {
                try { url = activeContentWebView.getUrl(); } catch (Throwable ignored) {}
            }
            if (url == null) url = "";
            final boolean isHttps = url.startsWith("https://");
            String host = "Start Page";
            try {
                if (url.startsWith("http")) {
                    String h = android.net.Uri.parse(url).getHost();
                    if (h != null && !h.isEmpty()) host = h.replaceFirst("^www\\.", "");
                }
            } catch (Throwable ignored) {}
            final String fHost = host;

            final android.app.Dialog dlg = new android.app.Dialog(this);
            dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            dlg.setCancelable(true);
            dlg.setCanceledOnTouchOutside(true);

            android.widget.LinearLayout sheet = new android.widget.LinearLayout(this);
            sheet.setOrientation(android.widget.LinearLayout.VERTICAL);
            sheet.setClipChildren(false);
            sheet.setClipToPadding(false);
            sheet.setBackground(makeLiquidSheetSurface(isDark, 32));
            sheet.setPadding(dpToPx(16), dpToPx(10), dpToPx(16), dpToPx(16));
            applyLiquidElevation(sheet, 14, isDark ? Color.argb(120, 0, 0, 0) : Color.argb(46, 15, 23, 42));

            View grabber = new View(this);
            grabber.setBackground(makeRoundBg(isDark ? Color.argb(72, 255, 255, 255) : Color.parseColor("#C7CCD6"), 99, 0, 0));
            android.widget.LinearLayout.LayoutParams glp = new android.widget.LinearLayout.LayoutParams(dpToPx(40), dpToPx(4));
            glp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
            glp.bottomMargin = dpToPx(10);
            sheet.addView(grabber, glp);

            // Centered Favicon + Domain Header + right Done pill
            FrameLayout headWrap = new FrameLayout(this);
            headWrap.setPadding(0, dpToPx(2), 0, dpToPx(14));

            android.widget.LinearLayout centerDomain = new android.widget.LinearLayout(this);
            centerDomain.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            centerDomain.setGravity(android.view.Gravity.CENTER);
            if (fHost.contains("google")) {
                NativeBrandLogoView gLogo = new NativeBrandLogoView(this, "google_g");
                android.widget.LinearLayout.LayoutParams gLp = new android.widget.LinearLayout.LayoutParams(dpToPx(20), dpToPx(20));
                gLp.rightMargin = dpToPx(7);
                centerDomain.addView(gLogo, gLp);
            } else {
                NativeLineIconView gl = new NativeLineIconView(this, "globe", Color.parseColor("#0A84FF"), 1.9f);
                android.widget.LinearLayout.LayoutParams gLp = new android.widget.LinearLayout.LayoutParams(dpToPx(19), dpToPx(19));
                gLp.rightMargin = dpToPx(7);
                centerDomain.addView(gl, gLp);
            }
            TextView domTv = new TextView(this);
            domTv.setText(fHost); domTv.setTextColor(ink1); domTv.setTextSize(17f); domTv.setTypeface(null, android.graphics.Typeface.BOLD);
            centerDomain.addView(domTv);
            FrameLayout.LayoutParams cdLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cdLp.gravity = android.view.Gravity.CENTER;
            headWrap.addView(centerDomain, cdLp);

            TextView doneBtn = new TextView(this);
            doneBtn.setText("Done");
            doneBtn.setTextColor(isDark ? Color.parseColor("#93C5FD") : Color.parseColor("#007AFF"));
            doneBtn.setTextSize(13.5f); doneBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            doneBtn.setBackground(makeRoundBg(pillBg, 99, 0, 0));
            doneBtn.setPadding(dpToPx(16), dpToPx(7), dpToPx(16), dpToPx(7));
            doneBtn.setOnClickListener(v -> dlg.dismiss());
            FrameLayout.LayoutParams dnLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dnLp.gravity = android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL;
            headWrap.addView(doneBtn, dnLp);
            sheet.addView(headWrap);

            View hdrDiv = new View(this);
            hdrDiv.setBackgroundColor(isDark ? Color.argb(26, 255, 255, 255) : Color.argb(20, 15, 23, 42));
            android.widget.LinearLayout.LayoutParams hdLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            hdLp.bottomMargin = dpToPx(14);
            sheet.addView(hdrDiv, hdLp);

            android.widget.LinearLayout body = new android.widget.LinearLayout(this);
            body.setOrientation(android.widget.LinearLayout.VERTICAL);

            final boolean isStartPg = nativeToolbarOnHome || "Start Page".equals(fHost);
            final String connColor = (isStartPg || isHttps) ? "#16A34A" : "#EF4444";
            final String connTitle = isStartPg ? "Start Page · Local & Private" : (isHttps ? "Connection is secure" : "Connection is not secure");
            final String connSub   = isStartPg ? "Built-in offline screen · Zero external tracking" : (isHttps ? "HTTPS verified · Tap for certificate details" : "Unencrypted HTTP connection · Tap for details");
            final String fUrl      = url;

            addSpacedRow(body, makeSiteInfoRow(isDark, "lock", connColor,
                connTitle, connSub, cardBg, cardStroke, ink1, ink2,
                v -> { dlg.dismiss(); openNativeSslDialog(fHost, fUrl, isStartPg, isHttps); }));

            boolean allow3p = "allow".equals(sitePerms.optString("cookies", "block"));
            addSpacedRow(body, makeSiteInfoRow(isDark, "cookie", "#1E293B",
                "Cookies and site data",
                allow3p ? "Third-party cookies allowed · Tap to manage" : "Third-party cookies blocked · Tap to manage",
                cardBg, cardStroke, ink1, ink2,
                v -> { dlg.dismiss(); openNativeCookiesDialog(fHost, fUrl); }));

            String nowStr = new java.text.SimpleDateFormat("d MMM · h:mm a", java.util.Locale.US).format(new java.util.Date()).toLowerCase(java.util.Locale.US);
            addSpacedRow(body, makeSiteInfoRow(isDark, "clock", "#1E293B",
                "Last visited today",
                nowStr + " · Tap to open History",
                cardBg, cardStroke, ink1, ink2,
                v -> { dlg.dismiss(); emitSheetAction("openHistory", ""); }));

            addSpacedRow(body, makeSiteInfoRow(isDark, "shield", "#1E293B",
                "Site & App permissions",
                "Location, Camera, Mic, JS, Pop-ups & App access",
                cardBg, cardStroke, ink1, ink2,
                v -> { dlg.dismiss(); openNativeSitePermissionsDialog(); }));

            sheet.addView(body);
            dlg.setContentView(wrapFloatingSheet(sheet));
            android.view.Window win = dlg.getWindow();
            if (win != null) {
                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
                win.setGravity(android.view.Gravity.BOTTOM);
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                win.setDimAmount(0.42f);
                win.getAttributes().windowAnimations = android.R.style.Animation_InputMethod;
            }
            activeNativeSheetDialog = dlg;
            dlg.show();
        } catch (Throwable ignored) {}
    }

    private android.widget.LinearLayout makeSiteInfoRow(boolean isDark, String iconKind, String iconHex, String title, String sub, int cardBg, int cardStroke, int ink1, int ink2, View.OnClickListener onClick) {
        final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);
        android.widget.LinearLayout row = new android.widget.LinearLayout(this);
        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setBackground(makeLiquidGlassCard(isDark, 22));
        row.setPadding(dpToPx(14), dpToPx(14), dpToPx(16), dpToPx(14));
        applyLiquidElevation(row, 4, isDark ? Color.argb(95, 0, 0, 0) : Color.argb(34, 15, 23, 42));

        int tint = (isDark && "#1E293B".equals(iconHex)) ? Color.parseColor("#CBD5E1") : Color.parseColor(iconHex);
        FrameLayout ico = makeIconBox(iconKind, tint, Color.TRANSPARENT, 34, 20, 10);
        android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(34));
        ilp.rightMargin = dpToPx(12);
        row.addView(ico, ilp);

        android.widget.LinearLayout col = new android.widget.LinearLayout(this);
        col.setOrientation(android.widget.LinearLayout.VERTICAL);
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(ink1); t1.setTextSize(14f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(ink2); t2.setTextSize(11.6f);
        t2.setSingleLine(true); t2.setEllipsize(android.text.TextUtils.TruncateAt.END); t2.setPadding(0, dpToPx(1), 0, 0);
        col.addView(t1); col.addView(t2);
        row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arr = new TextView(this);
        arr.setText("›"); arr.setTextColor(ink2); arr.setTextSize(19f);
        row.addView(arr);
        row.setOnClickListener(onClick);
        return row;
    }

    /** 2b-i. Native SSL / Connection Security Sheet */
    private void openNativeSslDialog(String host, String url, boolean isStartPg, boolean isHttps) {
        try {
            final boolean isDark = nativeToolbarDark;
            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Connection Security", null, 0, null, "Done", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            android.widget.LinearLayout card = new android.widget.LinearLayout(this);
            card.setOrientation(android.widget.LinearLayout.VERTICAL);
            card.setBackground(makeLiquidGlassCard(isDark, 22));
            card.setPadding(dpToPx(16), dpToPx(15), dpToPx(16), dpToPx(15));
            applyLiquidElevation(card, 5, softShadow);

            TextView t1 = new TextView(this);
            t1.setText(isStartPg ? "Local Start Page (Private)" : (isHttps ? "Encrypted HTTPS Connection" : "Unencrypted HTTP Connection"));
            t1.setTextColor((isStartPg || isHttps) ? Color.parseColor("#16A34A") : Color.parseColor("#EF4444"));
            t1.setTextSize(15f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
            card.addView(t1);

            StringBuilder info = new StringBuilder();
            if (isStartPg) {
                info.append("Host: Start Page (On-Device)\n");
                info.append("Status: 100% Native local page\n");
                info.append("Tracking: Blocked by Ad Shield");
            } else if (isHttps && cachedSslJson != null && !cachedSslJson.isEmpty()) {
                try {
                    org.json.JSONObject c = new org.json.JSONObject(cachedSslJson);
                    info.append("Domain: ").append(host).append("\n");
                    if (!c.optString("issuer").isEmpty()) info.append("Issued By: ").append(c.optString("issuer")).append("\n");
                    if (!c.optString("validFrom").isEmpty()) info.append("Valid From: ").append(c.optString("validFrom")).append("\n");
                    if (!c.optString("validUntil").isEmpty()) info.append("Valid Until: ").append(c.optString("validUntil")).append("\n");
                    if (!c.optString("sha256").isEmpty()) info.append("SHA-256: ").append(c.optString("sha256").substring(0, Math.min(35, c.optString("sha256").length()))).append("…");
                } catch (Throwable ignored) {
                    info.append("Domain: ").append(host).append("\nTLS/HTTPS certificate active.");
                }
            } else {
                info.append("Domain: ").append(host).append("\n");
                info.append(isHttps ? "TLS/HTTPS connection is active." : "This page does not use HTTPS encryption. Avoid entering passwords or payment info.");
            }
            TextView t2 = new TextView(this);
            t2.setText(info.toString());
            t2.setTextColor(ink2); t2.setTextSize(12.2f);
            t2.setPadding(0, dpToPx(8), 0, 0);
            card.addView(t2);
            addSpacedRow(body, card);

            if (!isStartPg && !isHttps && url != null && url.startsWith("http://")) {
                TextView upBtn = new TextView(this);
                upBtn.setText("Try Loading Over HTTPS");
                upBtn.setTextColor(Color.WHITE); upBtn.setTextSize(13.5f); upBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                upBtn.setGravity(android.view.Gravity.CENTER);
                upBtn.setBackground(makeLiquidAccentPill(Color.parseColor("#38BDF8"), Color.parseColor("#0A84FF"), 99));
                applyLiquidElevation(upBtn, 5, Color.argb(85, 10, 132, 255));
                upBtn.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
                final String httpsUrl = "https://" + url.substring(7);
                upBtn.setOnClickListener(v -> { dlg.dismiss(); emitToolbarAction("navigate", httpsUrl); });
                addSpacedRow(body, upBtn);
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 2b-ii. Native Cookies & Site Data Manager Sheet */
    private void openNativeCookiesDialog(String host, String url) {
        try {
            final boolean isDark = nativeToolbarDark;
            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Cookies & Site Data", null, 0, null, "Done", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            boolean block3p = !"allow".equals(sitePerms.optString("cookies", "block"));
            addSpacedRow(body, makeNativeSwitchRow(isDark, "Block Third-Party Cookies", "Stops cross-site ad & tracker cookies", block3p, on -> {
                try { sitePerms.put("cookies", on ? "block" : "allow"); } catch (Throwable ignored) {}
                if (activeContentWebView != null) applySettingsToWebView(activeContentWebView);
                emitSheetAction("setSitePerm", "cookies:" + (on ? "block" : "allow"));
            }));

            int cookieCount = 0;
            try {
                if (url != null && url.startsWith("http")) {
                    String ck = CookieManager.getInstance().getCookie(url);
                    if (ck != null && !ck.trim().isEmpty()) cookieCount = ck.split(";").length;
                }
            } catch (Throwable ignored) {}

            android.widget.LinearLayout infoCard = new android.widget.LinearLayout(this);
            infoCard.setOrientation(android.widget.LinearLayout.VERTICAL);
            infoCard.setBackground(makeLiquidGlassCard(isDark, 22));
            infoCard.setPadding(dpToPx(15), dpToPx(13), dpToPx(15), dpToPx(13));
            applyLiquidElevation(infoCard, 5, softShadow);
            TextView c1 = new TextView(this);
            c1.setText(host); c1.setTextColor(ink1); c1.setTextSize(14f); c1.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView c2 = new TextView(this);
            c2.setText(cookieCount > 0 ? (cookieCount + " cookies stored for this site") : "No active cookies stored for this page");
            c2.setTextColor(ink2); c2.setTextSize(12f); c2.setPadding(0, dpToPx(3), 0, 0);
            infoCard.addView(c1); infoCard.addView(c2);
            addSpacedRow(body, infoCard);

            TextView clrBtn = new TextView(this);
            clrBtn.setText("Clear Cookies & Site Storage");
            clrBtn.setTextColor(Color.WHITE); clrBtn.setTextSize(13.8f); clrBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            clrBtn.setGravity(android.view.Gravity.CENTER);
            clrBtn.setBackground(makeLiquidAccentPill(Color.parseColor("#F43F5E"), Color.parseColor("#DC2626"), 99));
            applyLiquidElevation(clrBtn, 6, Color.argb(100, 239, 68, 68));
            clrBtn.setPadding(dpToPx(14), dpToPx(13), dpToPx(14), dpToPx(13));
            clrBtn.setOnClickListener(v -> {
                try {
                    CookieManager.getInstance().removeAllCookies(null);
                    CookieManager.getInstance().flush();
                    WebStorage.getInstance().deleteAllData();
                } catch (Throwable ignored) {}
                android.widget.Toast.makeText(MainActivity.this, "Cookies & site data cleared", android.widget.Toast.LENGTH_SHORT).show();
                dlg.dismiss();
            });
            addSpacedRow(body, clrBtn);
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 2b-iii. 100% Native Site Settings & Android App Permissions Sheet */
    private void openNativeSitePermissionsDialog() {
        try {
            final boolean isDark = nativeToolbarDark;
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Site & App Permissions", null, 0, null, "Done", false, 0.78f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            // SECTION 1: SITE PERMISSIONS (Live WebView Controls)
            body.addView(makeSectionHdr(isDark, "SITE SETTINGS (WEBVIEW)"));
            android.widget.LinearLayout siteGrp = makeGroupedCardContainer(isDark);

            boolean jsOn      = !"block".equals(sitePerms.optString("javascript", "allow"));
            boolean popBlock  = !"allow".equals(sitePerms.optString("popups", "block"));
            boolean ckBlock   = !"allow".equals(sitePerms.optString("cookies", "block"));
            boolean autoAllow = !"block".equals(sitePerms.optString("autoplay", "allow"));

            siteGrp.addView(makeGroupedIconSwitchRow(isDark, "bolt", "#0A84FF", "#006EE6", "JavaScript", "Allow websites to run scripts", jsOn, on -> {
                try { sitePerms.put("javascript", on ? "allow" : "block"); } catch (Throwable ignored) {}
                if (activeContentWebView != null) applySettingsToWebView(activeContentWebView);
                emitSheetAction("setSitePerm", "javascript:" + (on ? "allow" : "block"));
            }));
            siteGrp.addView(makeGroupedDivider(isDark));
            siteGrp.addView(makeGroupedIconSwitchRow(isDark, "shield", "#22C55E", "#10B981", "Block Pop-ups & Redirects", "Stop unwanted new tabs & ads", popBlock, on -> {
                try { sitePerms.put("popups", on ? "block" : "allow"); } catch (Throwable ignored) {}
                if (activeContentWebView != null) applySettingsToWebView(activeContentWebView);
                emitSheetAction("setSitePerm", "popups:" + (on ? "block" : "allow"));
            }));
            siteGrp.addView(makeGroupedDivider(isDark));
            siteGrp.addView(makeGroupedIconSwitchRow(isDark, "cookie", "#F59E0B", "#D97706", "Block Third-Party Cookies", "Prevent cross-site tracking", ckBlock, on -> {
                try { sitePerms.put("cookies", on ? "block" : "allow"); } catch (Throwable ignored) {}
                if (activeContentWebView != null) applySettingsToWebView(activeContentWebView);
                emitSheetAction("setSitePerm", "cookies:" + (on ? "block" : "allow"));
            }));
            siteGrp.addView(makeGroupedDivider(isDark));
            siteGrp.addView(makeGroupedIconSwitchRow(isDark, "music", "#EC4899", "#DB2777", "Media Autoplay", "Allow videos & audio to play automatically", autoAllow, on -> {
                try { sitePerms.put("autoplay", on ? "allow" : "block"); } catch (Throwable ignored) {}
                if (activeContentWebView != null) applySettingsToWebView(activeContentWebView);
                emitSheetAction("setSitePerm", "autoplay:" + (on ? "allow" : "block"));
            }));
            addSpacedRow(body, siteGrp);

            // SECTION 2: ASK / ALLOW / BLOCK SITE ACCESS
            body.addView(makeSectionHdr(isDark, "SITE HARDWARE ACCESS"));
            android.widget.LinearLayout hwGrp = makeGroupedCardContainer(isDark);
            String[][] hwItems = new String[][]{
                {"location",      "Location",      "Allow sites to check GPS location"},
                {"camera",        "Camera",        "Allow sites to use phone camera"},
                {"microphone",    "Microphone",    "Allow voice search & site mic"},
                {"notifications", "Notifications", "Allow websites to send alerts"}
            };
            for (int i = 0; i < hwItems.length; i++) {
                final String pKey = hwItems[i][0];
                String curVal = sitePerms.optString(pKey, "ask");
                android.widget.LinearLayout r = new android.widget.LinearLayout(this);
                r.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                r.setGravity(android.view.Gravity.CENTER_VERTICAL);
                r.setPadding(dpToPx(14), dpToPx(11), dpToPx(10), dpToPx(11));

                android.widget.LinearLayout tc = new android.widget.LinearLayout(this);
                tc.setOrientation(android.widget.LinearLayout.VERTICAL);
                TextView t1 = new TextView(this); t1.setText(hwItems[i][1]); t1.setTextColor(ink1); t1.setTextSize(13.5f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
                TextView t2 = new TextView(this); t2.setText(hwItems[i][2]); t2.setTextColor(ink2); t2.setTextSize(10.8f); t2.setSingleLine(true); t2.setEllipsize(android.text.TextUtils.TruncateAt.END);
                tc.addView(t1); tc.addView(t2);
                r.addView(tc, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                android.widget.LinearLayout seg = makeNativeSegPicker(isDark,
                    new String[]{"Ask", "Allow", "Block"},
                    new String[]{"ask", "allow", "block"}, curVal, val -> {
                        try { sitePerms.put(pKey, val); } catch (Throwable ignored) {}
                        if (activeContentWebView != null) {
                            applySettingsToWebView(activeContentWebView);
                            if ("notifications".equals(pKey)) injectNotificationPermission(activeContentWebView);
                        }
                        emitSheetAction("setSitePerm", pKey + ":" + val);
                    });
                r.addView(seg, new android.widget.LinearLayout.LayoutParams(dpToPx(168), ViewGroup.LayoutParams.WRAP_CONTENT));
                hwGrp.addView(r);
                if (i < hwItems.length - 1) hwGrp.addView(makeGroupedDivider(isDark));
            }
            addSpacedRow(body, hwGrp);

            // SECTION 3: ANDROID APP PERMISSIONS (Live System Check + Request!)
            body.addView(makeSectionHdr(isDark, "ANDROID APP PERMISSIONS"));
            android.widget.LinearLayout appGrp = makeGroupedCardContainer(isDark);

            boolean locGr = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                         || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            boolean camGr = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
            boolean micGr = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
            boolean ntfGr = Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;

            Object[][] appPerms = new Object[][]{
                {"Location",      locGr, new String[]{ Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION }, 2101},
                {"Camera",        camGr, new String[]{ Manifest.permission.CAMERA }, 2102},
                {"Microphone",    micGr, new String[]{ Manifest.permission.RECORD_AUDIO }, 2103},
                {"Notifications", ntfGr, Build.VERSION.SDK_INT >= 33 ? new String[]{ Manifest.permission.POST_NOTIFICATIONS } : new String[0], 2104}
            };
            for (int i = 0; i < appPerms.length; i++) {
                final String pName = (String) appPerms[i][0];
                final boolean granted = (Boolean) appPerms[i][1];
                final String[] pArr = (String[]) appPerms[i][2];
                final int reqCode = (Integer) appPerms[i][3];

                android.widget.LinearLayout r = new android.widget.LinearLayout(this);
                r.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                r.setGravity(android.view.Gravity.CENTER_VERTICAL);
                r.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));

                TextView t1 = new TextView(this);
                t1.setText(pName); t1.setTextColor(ink1); t1.setTextSize(13.8f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
                r.addView(t1, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView stPill = new TextView(this);
                stPill.setText(granted ? "Granted" : "Allow");
                stPill.setTextColor(granted ? Color.parseColor("#16A34A") : Color.parseColor("#0A84FF"));
                stPill.setTextSize(12f); stPill.setTypeface(null, android.graphics.Typeface.BOLD);
                stPill.setBackground(makeRoundBg(granted
                    ? (isDark ? Color.argb(46, 22, 163, 74) : Color.parseColor("#DCFCE7"))
                    : (isDark ? Color.argb(46, 10, 132, 255) : Color.parseColor("#E0F0FF")), 99, 0, 0));
                stPill.setPadding(dpToPx(13), dpToPx(5), dpToPx(13), dpToPx(5));
                r.addView(stPill);

                r.setOnClickListener(v -> {
                    if (!granted && pArr.length > 0) {
                        dlg.dismiss();
                        requestPermissions(pArr, reqCode);
                    } else {
                        try {
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()));
                            startActivity(intent);
                        } catch (Throwable ignored) {}
                    }
                });
                appGrp.addView(r);
                if (i < appPerms.length - 1) appGrp.addView(makeGroupedDivider(isDark));
            }
            addSpacedRow(body, appGrp);

            TextView sysAppBtn = new TextView(this);
            sysAppBtn.setText("Open Android App Permissions ↗");
            sysAppBtn.setTextColor(Color.parseColor("#0A84FF")); sysAppBtn.setTextSize(13f); sysAppBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            sysAppBtn.setGravity(android.view.Gravity.CENTER);
            sysAppBtn.setBackground(makeRoundBg(isDark ? Color.parseColor("#252E42") : Color.parseColor("#E8ECF2"), 99, 0, 0));
            sysAppBtn.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
            sysAppBtn.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
                } catch (Throwable ignored) {}
            });
            addSpacedRow(body, sysAppBtn);

            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 2c. Native Search Engine Picker Sheet (Exact Screenshot Match w/ Brand Logos + Add Custom Search Engine!) */
    private void openNativeSearchEngineDialog() {
        try {
            final boolean isDark = nativeToolbarDark;
            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Search engine", null, 0, null, "Done", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            String[][] engines = new String[][]{
                {"google", "google_g", "Google",     "Default · Most popular"},
                {"ddg",    "ddg",      "DuckDuckGo", "Private by default"},
                {"bing",   "bing",     "Bing",       "Microsoft Rewards"},
                {"brave",  "brave",    "Brave",      "No tracking, ever"},
                {"ecosia", "ecosia",   "Ecosia",     "Plants trees"}
            };

            for (final String[] eng : engines) {
                boolean act = eng[0].equals(nativeSearchEngine);
                android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setBackground(act ? makeLiquidGlassCardSelected(isDark, 20, Color.parseColor("#0A84FF")) : makeLiquidGlassCard(isDark, 20));
                row.setPadding(dpToPx(13), dpToPx(12), dpToPx(14), dpToPx(12));
                applyLiquidElevation(row, act ? 6 : 4, act ? Color.argb(isDark ? 110 : 62, 10, 132, 255) : softShadow);

                FrameLayout logoBox = new FrameLayout(this);
                logoBox.setBackground(makeRoundBg(isDark ? Color.parseColor("#131824") : Color.WHITE, 12, isDark ? Color.argb(24, 255, 255, 255) : Color.argb(14, 15, 23, 42), 1));
                applyLiquidElevation(logoBox, 1, softShadow);
                NativeBrandLogoView gl = new NativeBrandLogoView(this, eng[1]);
                FrameLayout.LayoutParams glp = new FrameLayout.LayoutParams(dpToPx(24), dpToPx(24));
                glp.gravity = android.view.Gravity.CENTER;
                logoBox.addView(gl, glp);
                android.widget.LinearLayout.LayoutParams bLp = new android.widget.LinearLayout.LayoutParams(dpToPx(40), dpToPx(40));
                bLp.rightMargin = dpToPx(12);
                row.addView(logoBox, bLp);

                android.widget.LinearLayout col = new android.widget.LinearLayout(this);
                col.setOrientation(android.widget.LinearLayout.VERTICAL);
                TextView t1 = new TextView(this); t1.setText(eng[2]); t1.setTextColor(ink1); t1.setTextSize(14.2f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
                TextView t2 = new TextView(this); t2.setText(eng[3]); t2.setTextColor(ink2); t2.setTextSize(11.6f); t2.setPadding(0, dpToPx(1), 0, 0);
                col.addView(t1); col.addView(t2);
                row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (act) {
                    TextView chk = new TextView(this);
                    chk.setText("✓"); chk.setTextColor(Color.parseColor("#0A84FF")); chk.setTextSize(12.5f);
                    chk.setTypeface(null, android.graphics.Typeface.BOLD); chk.setGravity(android.view.Gravity.CENTER);
                    chk.setBackground(makeRoundBg(Color.argb(38, 10, 132, 255), 99, 0, 0));
                    row.addView(chk, new android.widget.LinearLayout.LayoutParams(dpToPx(26), dpToPx(26)));
                }
                row.setOnClickListener(v -> {
                    nativeSearchEngine = eng[0];
                    emitSheetAction("setEngine", eng[0]);
                    dlg.dismiss();
                });
                addSpacedRow(body, row);
            }

            // Add Custom Search Engine card row (matches screenshot!)
            android.widget.LinearLayout addRow = new android.widget.LinearLayout(this);
            addRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            addRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            addRow.setBackground(makeLiquidGlassCard(isDark, 20));
            addRow.setPadding(dpToPx(13), dpToPx(12), dpToPx(14), dpToPx(12));
            applyLiquidElevation(addRow, 4, softShadow);

            FrameLayout pBox = makeIconBox("plus", Color.parseColor("#0A84FF"), isDark ? Color.parseColor("#252E42") : Color.parseColor("#ECEFF4"), 40, 18, 12);
            android.widget.LinearLayout.LayoutParams pLp = new android.widget.LinearLayout.LayoutParams(dpToPx(40), dpToPx(40));
            pLp.rightMargin = dpToPx(12);
            addRow.addView(pBox, pLp);

            android.widget.LinearLayout addCol = new android.widget.LinearLayout(this);
            addCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView at1 = new TextView(this); at1.setText("Add Custom Search Engine"); at1.setTextColor(ink1); at1.setTextSize(14f); at1.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView at2 = new TextView(this); at2.setText("Add your own search URL with %s"); at2.setTextColor(ink2); at2.setTextSize(11.5f); at2.setPadding(0, dpToPx(1), 0, 0);
            addCol.addView(at1); addCol.addView(at2);
            addRow.addView(addCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView aArr = new TextView(this);
            aArr.setText("›"); aArr.setTextColor(ink2); aArr.setTextSize(19f);
            addRow.addView(aArr);
            addRow.setOnClickListener(v -> {
                dlg.dismiss();
                openNativeCustomSearchDialog();
            });
            addSpacedRow(body, addRow);

            dlg.show();
        } catch (Throwable ignored) {}
    }

    private void openNativeCustomSearchDialog() {
        try {
            final boolean isDark = nativeToolbarDark;
            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.parseColor("#CBD5E1");
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Custom Search Engine", null, 0, null, "Cancel", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            final android.widget.EditText urlInput = new android.widget.EditText(this);
            urlInput.setHint("https://example.com/search?q=%s");
            urlInput.setTextColor(ink1); urlInput.setHintTextColor(ink2); urlInput.setTextSize(13.5f); urlInput.setSingleLine(true);
            urlInput.setBackground(makeLiquidGlassCard(isDark, 18));
            urlInput.setPadding(dpToPx(14), dpToPx(13), dpToPx(14), dpToPx(13));
            addSpacedRow(body, urlInput);

            TextView saveBtn = new TextView(this);
            saveBtn.setText("Save Custom Engine"); saveBtn.setTextColor(Color.WHITE); saveBtn.setTextSize(14f);
            saveBtn.setTypeface(null, android.graphics.Typeface.BOLD); saveBtn.setGravity(android.view.Gravity.CENTER);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[]{ Color.parseColor("#1DA1FF"), Color.parseColor("#0A7BFF") });
            bg.setCornerRadius(dpToPx(99));
            saveBtn.setBackground(bg);
            saveBtn.setPadding(dpToPx(14), dpToPx(13), dpToPx(14), dpToPx(13));
            saveBtn.setOnClickListener(v -> {
                String u = urlInput.getText().toString().trim();
                if (u.startsWith("https://") && u.contains("%s")) {
                    hideSoftKeyboard(urlInput);
                    try {
                        String host = Uri.parse(u).getHost();
                        if (host != null) {
                            host = host.replaceFirst("^www\\.", "");
                            int dot = host.indexOf('.');
                            String cname = dot > 0 ? host.substring(0, dot) : host;
                            if (!cname.isEmpty()) {
                                cname = cname.substring(0, 1).toUpperCase(java.util.Locale.US) + cname.substring(1);
                                getSharedPreferences("smart_native_prefs", MODE_PRIVATE).edit().putString("custom_engine_name", cname).apply();
                            }
                        }
                    } catch (Throwable ignored) {}
                    emitSheetAction("addCustomEngine", u);
                    dlg.dismiss();
                } else {
                    android.widget.Toast.makeText(MainActivity.this, "Enter https:// URL containing %s", android.widget.Toast.LENGTH_SHORT).show();
                }
            });
            addSpacedRow(body, saveBtn);
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 3. Native Privacy PIN Lock Sheet (iOS Liquid Glass) */
    private void openNativePinDialog(String json) {
        try {
            org.json.JSONObject st = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            final boolean isDark = st.optBoolean("dark", nativeToolbarDark);
            final boolean hasPin = st.optBoolean("hasPin", false);
            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.parseColor("#CBD5E1");
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Privacy PIN Lock", null, 0, null, "Done", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            TextView sub = new TextView(this);
            sub.setText(hasPin ? "PIN Lock is currently ON. Enter a new 4-digit PIN to change it, or disable it below." : "Set a 4-digit PIN to lock Smart Browser on launch.");
            sub.setTextColor(ink2); sub.setTextSize(12.5f);
            sub.setPadding(dpToPx(4), 0, dpToPx(4), dpToPx(12));
            body.addView(sub);

            final android.widget.EditText pinInput = new android.widget.EditText(this);
            pinInput.setHint("Enter 4-digit PIN");
            pinInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            pinInput.setFilters(new android.text.InputFilter[]{ new android.text.InputFilter.LengthFilter(4) });
            pinInput.setTextColor(ink1); pinInput.setHintTextColor(ink2);
            pinInput.setTextSize(16f); pinInput.setGravity(android.view.Gravity.CENTER);
            pinInput.setBackground(makeLiquidGlassCard(isDark, 18));
            pinInput.setPadding(dpToPx(14), dpToPx(13), dpToPx(14), dpToPx(13));
            addSpacedRow(body, pinInput);

            TextView saveBtn = new TextView(this);
            saveBtn.setText(hasPin ? "Update 4-Digit PIN" : "Enable 4-Digit PIN");
            saveBtn.setTextColor(Color.WHITE); saveBtn.setTextSize(14f); saveBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            saveBtn.setGravity(android.view.Gravity.CENTER);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[]{ Color.parseColor("#1DA1FF"), Color.parseColor("#0A7BFF") });
            bg.setCornerRadius(dpToPx(99));
            saveBtn.setBackground(bg);
            applyLiquidElevation(saveBtn, 4, Color.argb(85, 10, 132, 255));
            saveBtn.setPadding(dpToPx(14), dpToPx(13), dpToPx(14), dpToPx(13));
            saveBtn.setOnClickListener(v -> {
                String code = pinInput.getText().toString().trim();
                if (code.length() == 4) {
                    hideSoftKeyboard(pinInput);
                    dlg.dismiss();
                    emitSheetAction("savePin", code);
                } else {
                    android.widget.Toast.makeText(MainActivity.this, "Please enter a 4-digit PIN", android.widget.Toast.LENGTH_SHORT).show();
                }
            });
            addSpacedRow(body, saveBtn);

            if (hasPin) {
                TextView disBtn = new TextView(this);
                disBtn.setText("Remove PIN Lock");
                disBtn.setTextColor(Color.parseColor("#EF4444")); disBtn.setTextSize(13.5f); disBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                disBtn.setGravity(android.view.Gravity.CENTER);
                disBtn.setBackground(makeRoundBg(isDark ? Color.argb(42, 239, 68, 68) : Color.parseColor("#FFF1F2"), 99,
                    isDark ? Color.argb(72, 239, 68, 68) : Color.parseColor("#FECDD3"), 1));
                disBtn.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
                disBtn.setOnClickListener(v -> { dlg.dismiss(); emitSheetAction("removePin", ""); });
                addSpacedRow(body, disBtn);
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 4. Native Delete Browsing Data Sheet (Exact Screenshot Match: Cancel pill + 5 Red Checkboxes + Glossy Red CTA!) */
    private void openNativeClearDataDialog(String json) {
        try {
            org.json.JSONObject st = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            final boolean isDark = st.optBoolean("dark", nativeToolbarDark);
            final String histCnt = st.optString("hist", "0") + " items";
            final String dlCnt   = st.optString("dl", "0") + " items";
            final String tabCnt  = st.optString("tabs", "2") + " tabs";
            final String bmCnt   = st.optString("bm", "4") + " saved";
            final boolean[] opts = new boolean[]{ true, true, true, false, false };

            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Delete Browsing Data", null, 0, null, "Cancel", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            String[][] rows = new String[][]{
                {"Browsing History",        histCnt},
                {"Cached Pages & Cookies",  "Site data & ad stats cache"},
                {"Downloads List",          dlCnt},
                {"Open Regular Tabs",       tabCnt},
                {"Saved Bookmarks",         bmCnt}
            };

            for (int i = 0; i < rows.length; i++) {
                final int idx = i;
                android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setBackground(makeLiquidGlassCard(isDark, 20));
                row.setPadding(dpToPx(15), dpToPx(13), dpToPx(15), dpToPx(13));
                applyLiquidElevation(row, 4, softShadow);

                final TextView chk = new TextView(this);
                chk.setTextSize(12.5f); chk.setTypeface(null, android.graphics.Typeface.BOLD);
                chk.setGravity(android.view.Gravity.CENTER);
                Runnable syncChk = () -> {
                    if (opts[idx]) {
                        chk.setText("✓");
                        chk.setTextColor(Color.WHITE);
                        chk.setBackground(makeRoundBg(Color.parseColor("#EF4444"), 6, 0, 0));
                    } else {
                        chk.setText("");
                        chk.setBackground(makeRoundBg(Color.TRANSPARENT, 6, isDark ? Color.parseColor("#475569") : Color.parseColor("#94A3B8"), 1));
                    }
                };
                syncChk.run();
                android.widget.LinearLayout.LayoutParams cLp = new android.widget.LinearLayout.LayoutParams(dpToPx(22), dpToPx(22));
                cLp.rightMargin = dpToPx(14);
                row.addView(chk, cLp);

                android.widget.LinearLayout col = new android.widget.LinearLayout(this);
                col.setOrientation(android.widget.LinearLayout.VERTICAL);
                TextView t1 = new TextView(this); t1.setText(rows[i][0]); t1.setTextColor(ink1); t1.setTextSize(14f); t1.setTypeface(null, android.graphics.Typeface.BOLD);
                TextView t2 = new TextView(this); t2.setText(rows[i][1]); t2.setTextColor(ink2); t2.setTextSize(11.5f); t2.setPadding(0, dpToPx(1), 0, 0);
                col.addView(t1); col.addView(t2);
                row.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                row.setOnClickListener(v -> {
                    opts[idx] = !opts[idx];
                    syncChk.run();
                });
                addSpacedRow(body, row);
            }

            TextView clrBtn = new TextView(this);
            clrBtn.setText("Delete Selected Data");
            clrBtn.setTextColor(Color.WHITE); clrBtn.setTextSize(14.5f); clrBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            clrBtn.setGravity(android.view.Gravity.CENTER);
            android.graphics.drawable.GradientDrawable redGrad = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[]{ Color.parseColor("#F43F5E"), Color.parseColor("#DC2626") });
            redGrad.setCornerRadius(dpToPx(99));
            clrBtn.setBackground(redGrad);
            applyLiquidElevation(clrBtn, 6, Color.argb(105, 239, 68, 68));
            clrBtn.setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14));
            clrBtn.setOnClickListener(v -> {
                if (opts[1] && activeContentWebView != null) {
                    try { activeContentWebView.clearCache(true); } catch (Throwable ignored) {}
                    try { android.webkit.CookieManager.getInstance().removeAllCookies(null); } catch (Throwable ignored) {}
                }
                dlg.dismiss();
                String flags = (opts[0]?"1":"0") + "," + (opts[1]?"1":"0") + "," + (opts[2]?"1":"0") + "," + (opts[3]?"1":"0") + "," + (opts[4]?"1":"0");
                emitSheetAction("execClearData", flags);
                android.widget.Toast.makeText(MainActivity.this, "Selected browsing data deleted", android.widget.Toast.LENGTH_SHORT).show();
            });
            android.widget.LinearLayout.LayoutParams clp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = dpToPx(6);
            body.addView(clrBtn, clp);

            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 4b. NEW 100% Native Share Sheet (Exact Screenshot Match: Page Card + Copy Link / Bookmark / Pin Home / Share App!) */
    private void openNativeShareDialog(String json) {
        try {
            org.json.JSONObject st = new org.json.JSONObject(json != null && !json.isEmpty() ? json : "{}");
            final boolean isDark = st.optBoolean("dark", nativeToolbarDark);
            String url = st.optString("url", nativeCurrentPageUrl);
            if ((url == null || url.isEmpty()) && activeContentWebView != null) {
                try { url = activeContentWebView.getUrl(); } catch (Throwable ignored) {}
            }
            if (url == null || url.isEmpty() || nativeToolbarOnHome) url = "browser://home";
            String title = st.optString("title", "");
            if (title.isEmpty()) {
                if ("browser://home".equals(url)) title = "Start Page";
                else if (activeContentWebView != null && activeContentWebView.getTitle() != null && !activeContentWebView.getTitle().isEmpty()) title = activeContentWebView.getTitle();
                else title = "Smart Browser";
            }
            final String fUrl = url;
            final String fTitle = title;

            final int cardBg     = isDark ? Color.parseColor("#18181B") : Color.parseColor("#FCFDFF");
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(242, 255, 255, 255);
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
            final int tileBg     = isDark ? Color.parseColor("#252E42") : Color.parseColor("#ECEFF3");
            final int softShadow = isDark ? Color.argb(80, 0, 0, 0) : Color.argb(30, 15, 23, 42);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Share", null, 0, null, "Done", false, 0f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            // Page preview card
            android.widget.LinearLayout pgCard = new android.widget.LinearLayout(this);
            pgCard.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            pgCard.setGravity(android.view.Gravity.CENTER_VERTICAL);
            pgCard.setBackground(makeLiquidGlassCard(isDark, 22));
            pgCard.setPadding(dpToPx(15), dpToPx(14), dpToPx(15), dpToPx(14));
            applyLiquidElevation(pgCard, 5, softShadow);

            TextView mono = new TextView(this);
            mono.setText(fTitle.length() > 0 ? fTitle.substring(0, 1).toUpperCase(java.util.Locale.US) : "S");
            mono.setTextColor(Color.parseColor("#0A84FF"));
            mono.setTextSize(15f); mono.setTypeface(null, android.graphics.Typeface.BOLD);
            mono.setGravity(android.view.Gravity.CENTER);
            android.widget.LinearLayout.LayoutParams mLp = new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(34));
            mLp.rightMargin = dpToPx(12);
            pgCard.addView(mono, mLp);

            android.widget.LinearLayout pgCol = new android.widget.LinearLayout(this);
            pgCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView pt1 = new TextView(this); pt1.setText(fTitle); pt1.setTextColor(ink1); pt1.setTextSize(14.5f); pt1.setTypeface(null, android.graphics.Typeface.BOLD); pt1.setSingleLine(true); pt1.setEllipsize(android.text.TextUtils.TruncateAt.END);
            TextView pt2 = new TextView(this); pt2.setText(fUrl); pt2.setTextColor(ink2); pt2.setTextSize(11.8f); pt2.setSingleLine(true); pt2.setEllipsize(android.text.TextUtils.TruncateAt.END); pt2.setPadding(0, dpToPx(1), 0, 0);
            pgCol.addView(pt1); pgCol.addView(pt2);
            pgCard.addView(pgCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            android.widget.LinearLayout.LayoutParams pcLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pcLp.bottomMargin = dpToPx(16);
            body.addView(pgCard, pcLp);

            // 4-Column Quick Share Action Tiles
            android.widget.LinearLayout actRow = new android.widget.LinearLayout(this);
            actRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            String[][] acts = new String[][]{
                {"copy",        "Copy Link", "copy"},
                {"bookmark",    "Bookmark",  "bookmark"},
                {"plus",        "Pin Home",  "pin"},
                {"share_nodes", "Share App", "system"}
            };
            for (int i = 0; i < acts.length; i++) {
                final String kind = acts[i][2];
                android.widget.LinearLayout col = new android.widget.LinearLayout(this);
                col.setOrientation(android.widget.LinearLayout.VERTICAL);
                col.setGravity(android.view.Gravity.CENTER_HORIZONTAL);

                FrameLayout box = makeIconBox(acts[i][0], ink1, tileBg, 54, 21, 16);
                box.setBackground(makeLiquidGlassCard(isDark, 18));
                applyLiquidElevation(box, 4, softShadow);
                col.addView(box);

                TextView lbl = new TextView(this);
                lbl.setText(acts[i][1]); lbl.setTextColor(ink1); lbl.setTextSize(11.8f);
                lbl.setTypeface(null, android.graphics.Typeface.BOLD); lbl.setGravity(android.view.Gravity.CENTER);
                lbl.setPadding(0, dpToPx(8), 0, dpToPx(4));
                col.addView(lbl);

                col.setOnClickListener(v -> {
                    dlg.dismiss();
                    if ("copy".equals(kind)) {
                        try {
                            android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                            if (cm != null) cm.setPrimaryClip(android.content.ClipData.newPlainText("URL", fUrl));
                            android.widget.Toast.makeText(MainActivity.this, "Link copied", android.widget.Toast.LENGTH_SHORT).show();
                        } catch (Throwable ignored) {}
                    } else if ("bookmark".equals(kind)) {
                        emitSheetAction("bookmarkCurrent", fUrl);
                    } else if ("pin".equals(kind)) {
                        emitSheetAction("pinCurrent", fUrl);
                    } else {
                        try {
                            Intent send = new Intent(Intent.ACTION_SEND);
                            send.setType("text/plain");
                            send.putExtra(Intent.EXTRA_SUBJECT, fTitle);
                            send.putExtra(Intent.EXTRA_TEXT, fTitle + " — " + fUrl);
                            startActivity(Intent.createChooser(send, "Share link"));
                        } catch (Throwable ignored) {}
                    }
                });
                actRow.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            body.addView(actRow);

            dlg.show();
        } catch (Throwable ignored) {}
    }

    /** 5. Native Floating "Find in Page" Bar (100% Native Android, directly drives WebView.findAllAsync) */
    private void openNativeFindBar() {
        if (rootLayout == null) return;
        if (nativeFindBar == null) {
            nativeFindBar = new android.widget.LinearLayout(this);
            nativeFindBar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            nativeFindBar.setGravity(android.view.Gravity.CENTER_VERTICAL);
            nativeFindBar.setPadding(dpToPx(10), dpToPx(4), dpToPx(8), dpToPx(4));

            nativeFindInput = new android.widget.EditText(this);
            nativeFindInput.setHint("Find in page…");
            nativeFindInput.setSingleLine(true);
            nativeFindInput.setBackground(null);
            nativeFindInput.setTextSize(14f);
            nativeFindInput.setPadding(dpToPx(6), dpToPx(8), dpToPx(6), dpToPx(8));
            nativeFindInput.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                    if (activeContentWebView != null) {
                        String q = s.toString();
                        if (q.isEmpty()) {
                            activeContentWebView.clearMatches();
                            if (nativeFindCountTv != null) nativeFindCountTv.setText("0/0");
                        } else {
                            activeContentWebView.findAllAsync(q);
                        }
                    }
                }
                @Override public void afterTextChanged(android.text.Editable s) {}
            });
            nativeFindBar.addView(nativeFindInput, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            nativeFindCountTv = new TextView(this);
            nativeFindCountTv.setText("0/0");
            nativeFindCountTv.setTextSize(12f);
            nativeFindCountTv.setPadding(dpToPx(6), 0, dpToPx(6), 0);
            nativeFindBar.addView(nativeFindCountTv);

            TextView prevBtn = new TextView(this);
            prevBtn.setText("↑"); prevBtn.setTextSize(16f); prevBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            prevBtn.setGravity(android.view.Gravity.CENTER);
            prevBtn.setOnClickListener(v -> { if (activeContentWebView != null) activeContentWebView.findNext(false); });
            nativeFindBar.addView(prevBtn, new android.widget.LinearLayout.LayoutParams(dpToPx(32), dpToPx(32)));

            TextView nextBtn = new TextView(this);
            nextBtn.setText("↓"); nextBtn.setTextSize(16f); nextBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            nextBtn.setGravity(android.view.Gravity.CENTER);
            nextBtn.setOnClickListener(v -> { if (activeContentWebView != null) activeContentWebView.findNext(true); });
            nativeFindBar.addView(nextBtn, new android.widget.LinearLayout.LayoutParams(dpToPx(32), dpToPx(32)));

            FrameLayout clsBtn = makeIconBox("close", Color.parseColor("#64748B"), Color.TRANSPARENT, 32, 15, 99);
            clsBtn.setOnClickListener(v -> {
                if (activeContentWebView != null) activeContentWebView.clearMatches();
                hideSoftKeyboard(nativeFindInput);
                nativeFindBar.setVisibility(View.GONE);
            });
            nativeFindBar.addView(clsBtn);

            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(48));
            flp.gravity = android.view.Gravity.TOP;
            flp.leftMargin = dpToPx(12); flp.rightMargin = dpToPx(12);
            flp.topMargin = statusInsetPx + dpToPx(10);
            rootLayout.addView(nativeFindBar, flp);
        }
        boolean dark = nativeToolbarDark;
        int bgC = dark ? Color.parseColor("#18181B") : Color.WHITE;
        int ink1 = dark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
        int ink2 = dark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");
        nativeFindBar.setBackground(makeLiquidGlassCard(dark, 20));
        applyLiquidElevation(nativeFindBar, 8, dark ? Color.argb(110, 0, 0, 0) : Color.argb(38, 15, 23, 42));
        if (Build.VERSION.SDK_INT >= 21) nativeFindBar.setElevation(dpToPx(8));
        nativeFindInput.setTextColor(ink1); nativeFindInput.setHintTextColor(ink2);
        nativeFindCountTv.setTextColor(ink2);
        nativeFindInput.setText("");
        nativeFindCountTv.setText("0/0");
        nativeFindBar.setVisibility(View.VISIBLE);
        bringToFrontIfNeeded(nativeFindBar);
        nativeFindInput.requestFocus();
    }

    private double fetchYahooPrice(String sym) {
        try {
            String txt = httpGetText("https://query1.finance.yahoo.com/v8/finance/chart/" + sym + "?interval=1d&range=1d", 4500);
            Matcher m = Pattern.compile("\"regularMarketPrice\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)").matcher(txt);
            if (m.find()) return Double.parseDouble(m.group(1));
        } catch (Throwable ignored) {}
        return 0;
    }

    private String httpGetText(String urlStr, int timeoutMs) throws Exception {
        java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(urlStr).openConnection();
        conn.setInstanceFollowRedirects(true);
        conn.setConnectTimeout(timeoutMs);
        conn.setReadTimeout(timeoutMs);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36");
        conn.setRequestProperty("Accept", "application/rss+xml, application/xml, text/xml, text/html, */*");
        conn.setRequestProperty("Accept-Encoding", "gzip");
        try {
            java.io.InputStream raw = conn.getInputStream();
            java.io.InputStream is = "gzip".equalsIgnoreCase(conn.getContentEncoding())
                ? new java.util.zip.GZIPInputStream(raw) : raw;
            try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(is, "UTF-8"))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
                return sb.toString();
            }
        } finally {
            conn.disconnect();
        }
    }

    private String jsonEsc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }


    // =========================================================================
    // v85: 100% PURE NATIVE BROWSER ENGINE (ZERO HIDDEN WEBVIEW)
    // =========================================================================

    private void bootstrapPureNativeState() {
        if (smartState == null) smartState = new SmartState(this);
        boolean sysDark = nativeBridge.isSystemDarkMode();
        boolean dark = smartState.isDarkEffective(sysDark);
        nativeToolbarDark = dark;

        // Apply persisted engine settings immediately
        nativeBridge.setAppTheme(smartState.theme);
        nativeBridge.setAdBlock(smartState.adBlock);
        nativeBridge.setBgPlay(smartState.bgPlay);
        nativeBridge.setDesktopMode(smartState.desktopMode);
        nativeBridge.setForceDark(smartState.forceDark);
        nativeBridge.setZoom(smartState.zoomPercent, smartState.forceZoom);
        nativeBridge.setFloatBallMode(smartState.floatBallMode);
        nativeBridge.setSitePermissions(smartState.sitePerms.toString());

        // Restore active tab or Home screen
        renderActiveTabNative();
        // Trigger live Native Home data fetches immediately
        nativeBridge.fetchYourDayAutoData();
        nativeBridge.fetchTrendingGallery();
    }

    private boolean isCurrentDark() {
        if (smartState == null) return nativeToolbarDark;
        return smartState.isDarkEffective(nativeBridge.isSystemDarkMode());
    }

    private void applyThemeNative(boolean dark) {
        nativeToolbarDark = dark;
        nativeBridge.setAppTheme(smartState != null ? smartState.theme : (dark ? "dark" : "light"));
        syncAllWebViewsColorScheme();
        styleNativeHomeScreen();
        styleNativeToolbar();
        syncNativeUiNow();
    }

    private void syncNativeUiNow() {
        if (smartState == null) return;
        boolean dark = isCurrentDark();
        nativeToolbarDark = dark;
        if (nhShieldCntTv != null) {
            nhShieldCntTv.setText(String.valueOf(smartState.blockedCount));
        }
        applyNativeToolbarState(smartState.toToolbarJson(dark));
    }

    private void renderActiveTabNative() {
        if (smartState == null) return;
        SmartState.TabItem cur = smartState.getActiveTab();
        nativeBridge.setIncognito(smartState.activeIncognito);
        if (cur.onHome || cur.url == null || cur.url.isEmpty()) {
            nativeBridge.showHome();
        } else {
            nativeBridge.loadUrl(cur.url, smartState.getActiveTabKey());
        }
        syncNativeUiNow();
    }

    private void goHomeNative() {
        if (smartState == null) return;
        clearSearchBarFocus();
        SmartState.TabItem cur = smartState.getActiveTab();
        cur.onHome = true;
        cur.url = "";
        cur.title = smartState.activeIncognito ? "Private Tab" : "Start Page";
        if (!smartState.activeIncognito) smartState.saveTabs();
        nativeBridge.showHome();
        syncNativeUiNow();
    }

    private void navigateNative(String rawInput) {
        if (smartState == null || rawInput == null || rawInput.trim().isEmpty()) return;
        String finalUrl = smartState.buildSearchUrl(rawInput);
        SmartState.TabItem cur = smartState.getActiveTab();
        cur.onHome = false;
        cur.url = finalUrl;
        cur.title = smartState.extractHost(finalUrl);
        if (!smartState.activeIncognito) smartState.saveTabs();
        nativeBridge.setIncognito(smartState.activeIncognito);
        nativeBridge.loadUrl(finalUrl, smartState.getActiveTabKey());
        syncNativeUiNow();
    }

    private void onNativeNavStateDirect(String url, String title, boolean canBack, boolean canFwd) {
        if (smartState == null || onHomeScreen) return;
        if (url != null && !url.isEmpty() && !url.startsWith("about:")) {
            SmartState.TabItem cur = smartState.getActiveTab();
            cur.onHome = false;
            cur.url = url;
            if (title != null && !title.trim().isEmpty()) cur.title = title.trim();
            if (!smartState.activeIncognito) smartState.saveTabs();
            syncNativeUiNow();
        }
    }

    private void onNativePageFinishedDirect(String url, String title) {
        if (smartState == null || onHomeScreen) return;
        if (url != null && !url.isEmpty() && !url.startsWith("about:")) {
            SmartState.TabItem cur = smartState.getActiveTab();
            cur.onHome = false;
            cur.url = url;
            if (title != null && !title.trim().isEmpty()) cur.title = title.trim();
            if (!smartState.activeIncognito) {
                smartState.saveTabs();
                smartState.recordHistory(url, title);
            }
            syncNativeUiNow();
        }
    }

    private void handleNativeToolbarAction(String action, String arg) {
        if (smartState == null || action == null) return;
        boolean dark = isCurrentDark();
        switch (action) {
            case "navigate":
                navigateNative(arg);
                break;
            case "back":
                nativeBridge.goBack();
                break;
            case "forward":
                nativeBridge.goForward();
                break;
            case "reload":
                nativeBridge.reload();
                break;
            case "home":
                goHomeNative();
                break;
            case "share":
                openNativeShareDialog(smartState.toShareJson(dark));
                break;
            case "newTab":
                smartState.createTab(smartState.activeIncognito);
                renderActiveTabNative();
                break;
            case "nextTab":
            case "prevTab": {
                java.util.List<SmartState.TabItem> arr = smartState.activeIncognito ? smartState.incTabs : smartState.normalTabs;
                if (arr.size() > 1) {
                    String curId = smartState.activeIncognito ? smartState.activeIncTabId : smartState.activeNormalTabId;
                    int idx = 0;
                    for (int i = 0; i < arr.size(); i++) {
                        if (arr.get(i).id.equals(curId)) { idx = i; break; }
                    }
                    int nextIdx = (idx + ("nextTab".equals(action) ? 1 : -1) + arr.size()) % arr.size();
                    String tid = arr.get(nextIdx).id;
                    if (smartState.activeIncognito) smartState.activeIncTabId = tid;
                    else { smartState.activeNormalTabId = tid; smartState.saveTabs(); }
                    renderActiveTabNative();
                }
                break;
            }
            case "reopenClosedTab":
                if (!smartState.closedTabs.isEmpty()) {
                    SmartState.LinkItem last = smartState.closedTabs.remove(smartState.closedTabs.size() - 1);
                    smartState.createTab(false);
                    if (last.url != null && !last.url.isEmpty()) navigateNative(last.url);
                    else renderActiveTabNative();
                    Toast.makeText(this, "Reopened: " + (last.title.isEmpty() ? last.url : last.title), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "No recently closed tabs", Toast.LENGTH_SHORT).show();
                }
                break;
            case "tabs":
                openNativeTabsDialog(smartState.toTabsJson(dark));
                break;
            case "menu": {
                int dlCount = SmartDownloadManager.getInstance(this).getAllItems().size();
                openNativeMenuDialog(smartState.toMenuJson(dark, dlCount));
                break;
            }
            case "toggleTopBar":
                smartState.topSearchBar = !smartState.topSearchBar;
                smartState.saveSettings();
                syncNativeUiNow();
                Toast.makeText(this, smartState.topSearchBar ? "Compact Top Search Bar ON" : "Main Bottom Dock ON", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void handleNativeMenuAction(String action, int val) {
        if (smartState == null || action == null) return;
        boolean dark = isCurrentDark();
        int dlCount = SmartDownloadManager.getInstance(this).getAllItems().size();
        switch (action) {
            case "mNewTab":
                smartState.createTab(false);
                renderActiveTabNative();
                break;
            case "mIncognito":
                smartState.createTab(true);
                renderActiveTabNative();
                break;
            case "mSaved":
            case "mBookmarks":
                openNativeBookmarksDialog(smartState.toBookmarksJson(dark));
                break;
            case "mHistory":
                openNativeHistoryDialog(smartState.toHistoryJson(dark));
                break;
            case "mDownloads":
                openNativeDownloadsDialog(smartState.toSimpleDarkJson(dark));
                break;
            case "mFloatBall":
                smartState.floatBallMode = !smartState.floatBallMode;
                smartState.saveSettings();
                nativeBridge.setFloatBallMode(smartState.floatBallMode);
                Toast.makeText(this, smartState.floatBallMode ? "Floating Ball ON" : "Floating Ball OFF", Toast.LENGTH_SHORT).show();
                break;
            case "mAdBlock":
            case "adSwitch2":
                smartState.adBlock = !smartState.adBlock;
                smartState.saveSettings();
                nativeBridge.setAdBlock(smartState.adBlock);
                Toast.makeText(this, smartState.adBlock ? "Ad Shield ON" : "Ad Shield OFF", Toast.LENGTH_SHORT).show();
                break;
            case "mDesktopSite":
                smartState.desktopMode = !smartState.desktopMode;
                smartState.saveSettings();
                nativeBridge.setDesktopMode(smartState.desktopMode);
                Toast.makeText(this, smartState.desktopMode ? "Desktop Site ON" : "Mobile Site ON", Toast.LENGTH_SHORT).show();
                break;
            case "mReader":
                smartState.readerEnabled = !smartState.readerEnabled;
                nativeBridge.setReaderModeTheme(smartState.readerEnabled, smartState.readerFontSize, dark ? "dark" : "light");
                Toast.makeText(this, smartState.readerEnabled ? "Reader Mode ON" : "Reader Mode OFF", Toast.LENGTH_SHORT).show();
                break;
            case "mForceDark":
                smartState.forceDark = !smartState.forceDark;
                smartState.saveSettings();
                nativeBridge.setForceDark(smartState.forceDark);
                Toast.makeText(this, smartState.forceDark ? "Force Dark ON" : "Force Dark OFF", Toast.LENGTH_SHORT).show();
                break;
            case "mZapper":
                if (onHomeScreen || activeContentWebView == null) {
                    Toast.makeText(this, "Open a webpage first to use Zapper Mode", Toast.LENGTH_SHORT).show();
                } else {
                    smartState.zapperEnabled = !smartState.zapperEnabled;
                    nativeBridge.setZapper(smartState.zapperEnabled);
                    showNativeZapperBar(smartState.zapperEnabled);
                    Toast.makeText(this, smartState.zapperEnabled ? "Zapper Mode ON · Tap any element to hide" : "Zapper Mode OFF", Toast.LENGTH_SHORT).show();
                }
                break;
            case "mPasswords":
                openNativePasswordManagerDialog(dark);
                break;
            case "mCustomise":
                openNativeCustomisationDialog(dark, smartState.topSearchBar, smartState.floatBallMode, smartState.showMenuZoom);
                break;
            case "mFind":
                openNativeFindBar();
                break;
            case "mShare":
                openNativeShareDialog(smartState.toShareJson(dark));
                break;
            case "mClearData":
                openNativeClearDataDialog(smartState.toClearDataJson(dark, dlCount));
                break;
            case "mSettings":
                openNativeSettingsDialog(smartState.toSettingsJson(dark));
                break;
            case "mWallpaper":
                openNativeWallpaperDialog(smartState.toWallpaperJson(dark));
                break;
            case "setZoom":
                smartState.zoomPercent = Math.max(50, Math.min(200, val));
                smartState.saveSettings();
                nativeBridge.setZoom(smartState.zoomPercent, smartState.forceZoom);
                break;
        }
    }

    private void handleNativeTabsAction(String action, String arg) {
        if (smartState == null || action == null) return;
        switch (action) {
            case "newNorm":
                smartState.createTab(false);
                renderActiveTabNative();
                break;
            case "newInc":
                smartState.createTab(true);
                renderActiveTabNative();
                break;
            case "selectNorm":
                smartState.activeIncognito = false;
                if (smartState.findTab(smartState.normalTabs, arg) != null) {
                    smartState.activeNormalTabId = arg;
                    smartState.saveTabs();
                }
                renderActiveTabNative();
                break;
            case "selectInc":
                if (smartState.findTab(smartState.incTabs, arg) != null) {
                    smartState.activeIncognito = true;
                    smartState.activeIncTabId = arg;
                }
                renderActiveTabNative();
                break;
            case "closeNorm": {
                SmartState.TabItem rem = smartState.findTab(smartState.normalTabs, arg);
                if (rem != null) {
                    if (!rem.onHome && rem.url != null && !rem.url.isEmpty()) {
                        smartState.closedTabs.add(new SmartState.LinkItem(rem.title, rem.url, System.currentTimeMillis()));
                        while (smartState.closedTabs.size() > 15) smartState.closedTabs.remove(0);
                    }
                    smartState.normalTabs.remove(rem);
                    nativeBridge.destroyTab("reg_" + rem.id);
                    if (smartState.normalTabs.isEmpty()) {
                        smartState.createTab(false);
                    } else if (rem.id.equals(smartState.activeNormalTabId)) {
                        smartState.activeNormalTabId = smartState.normalTabs.get(0).id;
                    }
                    smartState.saveTabs();
                    renderActiveTabNative();
                }
                break;
            }
            case "closeInc": {
                SmartState.TabItem rem = smartState.findTab(smartState.incTabs, arg);
                if (rem != null) {
                    smartState.incTabs.remove(rem);
                    nativeBridge.destroyTab("inc_" + rem.id);
                    if (smartState.incTabs.isEmpty()) {
                        smartState.activeIncognito = false;
                    } else if (rem.id.equals(smartState.activeIncTabId)) {
                        smartState.activeIncTabId = smartState.incTabs.get(0).id;
                    }
                    renderActiveTabNative();
                }
                break;
            }
            case "closeAllNorm":
                for (SmartState.TabItem t : new java.util.ArrayList<>(smartState.normalTabs)) {
                    nativeBridge.destroyTab("reg_" + t.id);
                }
                smartState.normalTabs.clear();
                smartState.createTab(false);
                renderActiveTabNative();
                break;
            case "closeAllInc":
                for (SmartState.TabItem t : new java.util.ArrayList<>(smartState.incTabs)) {
                    nativeBridge.destroyTab("inc_" + t.id);
                }
                smartState.incTabs.clear();
                smartState.activeIncognito = false;
                renderActiveTabNative();
                break;
        }
    }

    private void handleNativeSheetAction(String action, String arg) {
        if (smartState == null || action == null) return;
        boolean dark = isCurrentDark();
        int dlCount = SmartDownloadManager.getInstance(this).getAllItems().size();
        switch (action) {
            case "openUrl":
                if (arg != null && !arg.isEmpty()) navigateNative(arg);
                break;
            case "delBookmark":
                smartState.removeBookmark(arg);
                openNativeBookmarksDialog(smartState.toBookmarksJson(dark));
                break;
            case "bookmarkCurrent": {
                SmartState.TabItem cur = smartState.getActiveTab();
                String u = (arg != null && !arg.isEmpty()) ? arg : cur.url;
                boolean added = smartState.addBookmark(u, cur.title);
                Toast.makeText(this, added ? "Bookmarked!" : "Already in Bookmarks", Toast.LENGTH_SHORT).show();
                break;
            }
            case "pinCurrent": {
                SmartState.TabItem cur = smartState.getActiveTab();
                String u = (arg != null && !arg.isEmpty()) ? arg : cur.url;
                smartState.addBookmark(u, cur.title);
                Toast.makeText(this, "Pinned to Quick Pages & Bookmarks", Toast.LENGTH_SHORT).show();
                break;
            }
            case "clearHistory":
                smartState.history.clear();
                smartState.saveHistory();
                Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
                break;
            case "openHistory":
                openNativeHistoryDialog(smartState.toHistoryJson(dark));
                break;
            case "setDontSaveHistory":
                smartState.dontSaveHistory = "1".equals(arg);
                smartState.saveSettings();
                Toast.makeText(this, smartState.dontSaveHistory ? "History saving paused" : "History saving enabled", Toast.LENGTH_SHORT).show();
                break;
            case "openWallpaper":
                openNativeWallpaperDialog(smartState.toWallpaperJson(dark));
                break;
            case "selectWallpaper":
                if (arg != null && !arg.isEmpty()) {
                    smartState.wallpaper = arg;
                    smartState.saveSettings();
                    styleNativeHomeScreen();
                }
                break;
            case "setWpAuto":
                if (arg != null && !arg.isEmpty()) {
                    smartState.wpAuto = arg;
                    smartState.saveSettings();
                    Toast.makeText(this, "Auto wallpaper: " + arg, Toast.LENGTH_SHORT).show();
                }
                break;
            case "setThemeMode":
                if (arg != null && !arg.isEmpty()) {
                    smartState.theme = arg;
                    smartState.saveSettings();
                    applyThemeNative(isCurrentDark());
                }
                break;
            case "setUiStyle":
                if (arg != null && !arg.isEmpty()) {
                    smartState.uiStyle = arg;
                    smartState.saveSettings();
                    applyThemeNative(isCurrentDark());
                }
                break;
            case "setHomeLayout":
                if (arg != null && !arg.isEmpty()) {
                    smartState.homeLayout = arg;
                    smartState.saveSettings();
                    applyHomeLayoutVisibility();
                    styleNativeHomeScreen();
                }
                break;
            case "setHomeCardStyle":
                if (arg != null && !arg.isEmpty()) {
                    smartState.homeCardStyle = arg;
                    smartState.saveSettings();
                    styleNativeHomeScreen();
                }
                break;
            case "setEngine":
                if (arg != null && !arg.isEmpty()) {
                    smartState.engine = arg;
                    smartState.saveSettings();
                    styleNativeToolbar();
                    Toast.makeText(this, "Search engine: " + arg.toUpperCase(), Toast.LENGTH_SHORT).show();
                }
                break;
            case "addCustomEngine":
                if (arg != null && !arg.isEmpty()) {
                    smartState.customEngineUrl = arg;
                    smartState.engine = "custom";
                    smartState.saveSettings();
                    styleNativeToolbar();
                    Toast.makeText(this, "Custom Search Engine saved", Toast.LENGTH_SHORT).show();
                }
                break;
            case "setTopBar":
                smartState.topSearchBar = "1".equals(arg);
                smartState.saveSettings();
                syncNativeUiNow();
                break;
            case "setFloatBall":
                smartState.floatBallMode = "1".equals(arg);
                smartState.saveSettings();
                nativeBridge.setFloatBallMode(smartState.floatBallMode);
                break;
            case "setBgMedia":
                smartState.bgPlay = "1".equals(arg);
                smartState.saveSettings();
                nativeBridge.setBgPlay(smartState.bgPlay);
                break;
            case "setAdBlock":
                smartState.adBlock = "1".equals(arg);
                smartState.saveSettings();
                nativeBridge.setAdBlock(smartState.adBlock);
                break;
            case "setForceZoom":
                smartState.forceZoom = "1".equals(arg);
                smartState.saveSettings();
                nativeBridge.setZoom(smartState.zoomPercent, smartState.forceZoom);
                break;
            case "setShowMenuZoom":
                smartState.showMenuZoom = "1".equals(arg);
                smartState.saveSettings();
                break;
            case "setSitePerm":
                if (arg != null && arg.contains(":")) {
                    int idx = arg.indexOf(':');
                    String pk = arg.substring(0, idx);
                    String pv = arg.substring(idx + 1);
                    try { smartState.sitePerms.put(pk, pv); } catch (Throwable ignored) {}
                    smartState.saveSettings();
                    nativeBridge.setSitePermissions(smartState.sitePerms.toString());
                }
                break;
            case "openYourDay":
                openNativeYourDayDialog(smartState.toSimpleDarkJson(dark));
                break;
            case "toggleYourDayCard":
                if (arg != null && arg.contains(":")) {
                    int idx = arg.indexOf(':');
                    String ck = arg.substring(0, idx);
                    boolean on = "1".equals(arg.substring(idx + 1));
                    getSharedPreferences("smart_your_day_prefs", MODE_PRIVATE).edit().putBoolean("card_" + ck, on).apply();
                }
                break;
            case "openDns":
                openNativeDnsDialog(smartState.toDnsJson(dark));
                break;
            case "setDnsMode":
                smartState.dnsMode = (arg != null && !arg.isEmpty()) ? arg : "off";
                smartState.saveSettings();
                break;
            case "openPin":
                openNativePinDialog(smartState.toPinJson(dark));
                break;
            case "savePin":
                smartState.pinCode = arg == null ? "" : arg;
                smartState.saveSettings();
                Toast.makeText(this, "Privacy PIN saved", Toast.LENGTH_SHORT).show();
                break;
            case "removePin":
                smartState.pinCode = "";
                smartState.saveSettings();
                Toast.makeText(this, "Privacy PIN removed", Toast.LENGTH_SHORT).show();
                break;
            case "openClearData":
                openNativeClearDataDialog(smartState.toClearDataJson(dark, dlCount));
                break;
            case "execClearData":
                if (arg != null) {
                    String[] parts = arg.split(",");
                    boolean clrHist = parts.length > 0 && "1".equals(parts[0]);
                    boolean clrCache = parts.length > 1 && "1".equals(parts[1]);
                    boolean clrDl = parts.length > 2 && "1".equals(parts[2]);
                    boolean clrTabs = parts.length > 3 && "1".equals(parts[3]);
                    boolean clrBm = parts.length > 4 && "1".equals(parts[4]);
                    if (clrHist) { smartState.history.clear(); smartState.saveHistory(); }
                    if (clrCache) { nativeBridge.clearBrowsingData(true, true); smartState.blockedCount = 0; smartState.saveSettings(); }
                    if (clrDl) { SmartDownloadManager.getInstance(this).clearAll(); }
                    if (clrTabs) { handleNativeTabsAction("closeAllNorm", ""); }
                    if (clrBm) { smartState.bookmarks.clear(); smartState.saveBookmarks(); }
                    syncNativeUiNow();
                }
                break;
            case "importBookmarksJson":
                if (arg != null && !arg.isEmpty()) {
                    try {
                        org.json.JSONArray list = new org.json.JSONArray(arg);
                        int added = 0;
                        for (int i = 0; i < list.length(); i++) {
                            JSONObject b = list.optJSONObject(i);
                            if (b != null && smartState.addBookmark(b.optString("url", ""), b.optString("title", ""))) {
                                added++;
                            }
                        }
                        Toast.makeText(this, "Imported " + added + " bookmarks", Toast.LENGTH_SHORT).show();
                    } catch (Throwable ignored) {}
                }
                break;
        }
    }

    private void showNativeContextMenuDialog(String type, String src, String href, String linkText) {
        try {
            boolean isDark = isCurrentDark();
            String targetUrl = !href.isEmpty() ? href : src;
            if (targetUrl.isEmpty()) return;
            String title = !linkText.isEmpty() ? linkText : (smartState != null ? smartState.extractHost(targetUrl) : targetUrl);
            android.widget.LinearLayout[] holder = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createBaseNativeSheet(isDark, title.length() > 32 ? title.substring(0, 32) + "…" : title, "Close", Color.parseColor("#3B82F6"), null, holder);
            android.widget.LinearLayout body = holder[0];
            int ink1 = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");

            Runnable addOpt = null;
            String[][] opts = "image".equals(type) ? new String[][]{
                {"Open Image in New Tab", "newtab"},
                {"Download Image", "download"},
                {"Copy Image URL", "copy"},
                {"Share Image Link", "share"}
            } : new String[][]{
                {"Open in New Tab", "newtab"},
                {"Open in Incognito Tab", "inc"},
                {"Copy Link Address", "copy"},
                {"Share Link", "share"}
            };
            for (String[] op : opts) {
                final String act = op[1];
                TextView tv = new TextView(this);
                tv.setText(op[0]);
                tv.setTextColor(ink1);
                tv.setTextSize(14.5f);
                tv.setTypeface(null, android.graphics.Typeface.BOLD);
                tv.setBackground(makeLiquidGlassCard(isDark, 16));
                tv.setPadding(dpToPx(16), dpToPx(13), dpToPx(16), dpToPx(13));
                tv.setOnClickListener(v -> {
                    dlg.dismiss();
                    if ("newtab".equals(act)) {
                        smartState.createTab(false);
                        navigateNative(targetUrl);
                    } else if ("inc".equals(act)) {
                        smartState.createTab(true);
                        navigateNative(targetUrl);
                    } else if ("download".equals(act)) {
                        nativeBridge.downloadUrl(src.isEmpty() ? targetUrl : src, "");
                    } else if ("copy".equals(act)) {
                        nativeBridge.copyText(targetUrl);
                    } else if ("share".equals(act)) {
                        nativeBridge.shareText(title, targetUrl);
                    }
                });
                addSpacedRow(body, tv);
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    public class LumenBridge {
        @JavascriptInterface
        public void loadUrl(String url, String tabKey) {
            runOnUiThread(() -> {
                boolean wasHome = onHomeScreen;
                onHomeScreen = false;
                updateContentHostMargins();
                // v85: pure native content host
                switchActiveWebView(tabKey);
                contentHost.setVisibility(View.VISIBLE);
                String curUrl = activeContentWebView.getUrl();
                boolean willNavigate = (url != null && !url.isEmpty() && !url.equals(curUrl));
                if (willNavigate) {
                    hasActiveAudibleMedia = false;
                    if (wasHome) {
                        clearHistoryPending.add(activeContentWebView);
                        try { activeContentWebView.clearHistory(); } catch (Throwable ignored) {}
                    }
                    if (wasHome || (curUrl != null && !curUrl.isEmpty())) {
                        showLoadingCover(true);
                    }
                    updateLoadingBar(10);
                    activeContentWebView.loadUrl(url);
                } else {
                    showLoadingCover(false);
                }
                updateUiOverlayBounds(false);
            });
        }

        @JavascriptInterface
        public void loadUrl(String url) {
            loadUrl(url, activeTabKey);
        }

        @JavascriptInterface
        public void destroyTab(String tabKey) {
            runOnUiThread(() -> {
                WebView removed = tabWebViews.remove(tabKey);
                if (removed != null) {
                    clearHistoryPending.remove(removed);
                    if (removed == activeContentWebView) activeContentWebView = null;
                    destroyWebViewSafely(removed);
                }
            });
        }

        @JavascriptInterface
        public void resetTabHistory(String tabKey) {
            runOnUiThread(() -> {
                WebView wv = tabWebViews.get(tabKey);
                if (wv != null) {
                    clearHistoryPending.add(wv);
                    try { wv.clearHistory(); } catch (Throwable ignored) {}
                }
            });
        }

        @JavascriptInterface
        public void fetchSearchSuggestions(final String query, final String engineId) {
            if (!isNetworkOnline || query == null || query.trim().length() < 2) return;
            final String q = query.trim();
            final int mySeq = suggestionSeq.incrementAndGet();
            final ExecutorService exec = suggestionExecutor;
            if (exec == null || exec.isShutdown()) return;
            exec.execute(() -> {
                if (mySeq != suggestionSeq.get() || isFinishing() || isDestroyed()) return;
                java.net.HttpURLConnection conn = null;
                try {
                    String enc = java.net.URLEncoder.encode(q, "UTF-8");
                    String apiUrl = ("duckduckgo".equals(engineId) || "ddg".equals(engineId))
                        ? "https://ac.duckduckgo.com/ac/?q=" + enc + "&type=list"
                        : "https://suggestqueries.google.com/complete/search?client=firefox&q=" + enc;
                    conn = (java.net.HttpURLConnection) new java.net.URL(apiUrl).openConnection();
                    conn.setConnectTimeout(2200);
                    conn.setReadTimeout(2200);
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                    if (conn.getResponseCode() == 200) {
                        StringBuilder sb = new StringBuilder();
                        try (java.io.BufferedReader br = new java.io.BufferedReader(
                                new java.io.InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                            String line;
                            while ((line = br.readLine()) != null) sb.append(line);
                        }
                        if (mySeq != suggestionSeq.get()) return;
                        org.json.JSONArray root = new org.json.JSONArray(sb.toString());
                        org.json.JSONArray sugArr = root.optJSONArray(1);
                        if (sugArr != null) {
                            org.json.JSONArray out = new org.json.JSONArray();
                            int max = Math.min(6, sugArr.length());
                            for (int i = 0; i < max; i++) {
                                String item = sugArr.optString(i, "").trim();
                                if (!item.isEmpty()) out.put(item);
                            }
                            final String outJson = out.toString();
                            evalUiJs(
                                "window.onNativeSearchSuggestions && window.onNativeSearchSuggestions("
                                    + JSONObject.quote(q) + "," + outJson + ")"
                            );
                        }
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                }
            });
        }

        @JavascriptInterface
        public void captureActiveTabThumb() {
            runOnUiThread(() -> {
                if (!onHomeScreen && activeContentWebView != null && activeTabKey != null) {
                    captureTabThumbnail(activeContentWebView, activeTabKey);
                }
            });
        }

        @JavascriptInterface
        public void showHome() {
            runOnUiThread(() -> {
                onHomeScreen = true;
                updateContentHostMargins();
                hasActiveAudibleMedia = false;
                showLoadingCover(false);
                updateLoadingBar(0);
                // v85: pure native home background
                contentHost.setVisibility(View.GONE);
                updateUiOverlayBounds(true);
            });
        }

        @JavascriptInterface
        public boolean isSystemDarkMode() {
            return isSystemDarkModeInternal();
        }

        @JavascriptInterface
        public void setMediaPlayingState(boolean playing) {
            hasActiveAudibleMedia = playing;
        }

        @JavascriptInterface
        public void setAppTheme(String theme) {
            final boolean isDark = "dark".equals(theme) || ("auto".equals(theme) && isSystemDarkModeInternal());
            getSharedPreferences("lumen_prefs", MODE_PRIVATE)
                .edit()
                .putString("theme", theme != null ? theme : (isDark ? "dark" : "light"))
                .apply();
            currentDarkUi = isDark;
            runOnUiThread(() -> {
                bootBgColor = Color.parseColor(isDark ? "#0D111C" : "#EEF2FB");
                if (rootLayout != null) rootLayout.setBackgroundColor(bootBgColor);
                // v85: pure native theme background
                styleNativeFloatBall();
            });
        }

        @JavascriptInterface
        public void setOverlayFullscreen(boolean fullscreen) {
            runOnUiThread(() -> {
                // v53: JS often repeats the same mode while sheets open/close; skip the redundant relayout
                if (lastOverlayFullscreen == fullscreen) return;
                updateUiOverlayBounds(fullscreen);
            });
        }

        @JavascriptInterface
        public void setFloatBallMode(boolean active) {
            runOnUiThread(() -> {
                floatModeActive = active;
                updateUiWebViewBounds();
                if (active && nativeFloatBall != null && !lastOverlayFullscreen && !onHomeScreen) {
                    resetNativeFloatFade();
                }
            });
        }

        @JavascriptInterface
        public void setTopBarHidden(boolean hidden) {
            if (topBarHidden == hidden) return;
            topBarHidden = hidden;
            ignoreScrollUntilMs = System.currentTimeMillis() + 450L;
            if (topBarHeightDp > 0) {
                runOnUiThread(MainActivity.this::updateContentHostMargins);
            }
        }

        @JavascriptInterface
        public void setTopBarHeightDp(int heightDp) {
            runOnUiThread(() -> {
                int clamped = Math.max(0, Math.min(120, heightDp));
                if (topBarHeightDp != clamped) {
                    topBarHeightDp = clamped;
                    updateContentHostMargins();
                }
            });
        }

        @JavascriptInterface
        public void setDockHeightDp(int heightDp) {
            runOnUiThread(() -> {
                int clamped = Math.max(90, Math.min(260, heightDp));
                if (dockHeightDp != clamped) {
                    dockHeightDp = clamped;
                    updateContentHostMargins();
                }
            });
        }

        @JavascriptInterface
        public void goBack() {
            runOnUiThread(() -> {
                if (activeContentWebView != null && activeContentWebView.canGoBack()) {
                    activeContentWebView.goBack();
                } else {
                    goHomeNative();
                }
            });
        }

        @JavascriptInterface
        public void goForward() {
            runOnUiThread(() -> {
                if (activeContentWebView != null && activeContentWebView.canGoForward()) {
                    activeContentWebView.goForward();
                }
            });
        }

        @JavascriptInterface
        public boolean canGoBack() {
            return cachedCanGoBack;
        }

        @JavascriptInterface
        public void reload() {
            runOnUiThread(() -> {
                if (activeContentWebView != null) activeContentWebView.reload();
            });
        }

        @JavascriptInterface
        public void setAdBlock(boolean on) {
            adBlockEnabled = on;
        }

        @JavascriptInterface
        public void setAdBlockConfig(boolean adOn, boolean trackersOn, boolean popupsOn) {
            adBlockEnabled = adOn;
            blockTrackers = trackersOn;
            blockPopups = popupsOn;
            runOnUiThread(() -> {
                if (activeContentWebView != null) {
                    activeContentWebView.evaluateJavascript(AdBlockEngine.getCookiePopupHideJs(popupsOn), null);
                }
            });
        }

        @JavascriptInterface
        public void setZoom(int percent, boolean forceZoom) {
            pageZoomPercent = Math.max(50, Math.min(200, percent));
            forceZoomEnabled = forceZoom;
            runOnUiThread(() -> {
                if (activeContentWebView != null) {
                    WebSettings s = activeContentWebView.getSettings();
                    s.setTextZoom(pageZoomPercent);
                    s.setSupportZoom(true);
                    s.setBuiltInZoomControls(true);
                    if (forceZoomEnabled) injectForceZoom(activeContentWebView);
                }
            });
        }

        @JavascriptInterface
        public void setDesktopMode(boolean enabled) {
            if (desktopMode == enabled) return;
            desktopMode = enabled;
            runOnUiThread(() -> {
                if (activeContentWebView != null) {
                    activeContentWebView.getSettings().setUserAgentString(enabled ? DESKTOP_UA : mobileUa);
                    if (!onHomeScreen) activeContentWebView.reload();
                }
            });
        }

        @JavascriptInterface
        public void setForceDark(boolean enabled) {
            forceDarkEnabled = enabled;
            runOnUiThread(() -> injectForceDark(activeContentWebView, enabled));
        }

        @JavascriptInterface
        public void setZapper(boolean enabled) {
            zapperEnabled = enabled;
            runOnUiThread(() -> injectZapper(activeContentWebView, enabled));
        }

        @JavascriptInterface
        public void undoZapper() {
            runOnUiThread(() -> undoNativeZapper(activeContentWebView));
        }

        @JavascriptInterface
        public void resetZapper() {
            runOnUiThread(() -> resetNativeZapper(activeContentWebView));
        }

        @JavascriptInterface
        public void setReaderMode(boolean enabled, int fontSize, boolean sepia) {
            readerEnabled = enabled;
            readerFontSize = fontSize;
            readerSepia = sepia;
            readerTheme = sepia ? "sepia" : "light";
            runOnUiThread(() -> injectReaderMode(activeContentWebView, enabled, fontSize, readerTheme));
        }

        @JavascriptInterface
        public void setReaderModeTheme(boolean enabled, int fontSize, String theme) {
            readerEnabled = enabled;
            readerFontSize = fontSize;
            readerTheme = (theme != null && !theme.isEmpty()) ? theme : "light";
            readerSepia = "sepia".equals(readerTheme);
            runOnUiThread(() -> injectReaderMode(activeContentWebView, enabled, fontSize, readerTheme));
        }

        @JavascriptInterface
        public void findInPage(String query) {
            runOnUiThread(() -> {
                if (activeContentWebView == null) return;
                if (query == null || query.trim().isEmpty()) {
                    activeContentWebView.clearMatches();
                } else {
                    activeContentWebView.findAllAsync(query.trim());
                }
            });
        }

        @JavascriptInterface
        public void findNext(boolean forward) {
            runOnUiThread(() -> {
                if (activeContentWebView != null) activeContentWebView.findNext(forward);
            });
        }

        @JavascriptInterface
        public void clearFind() {
            runOnUiThread(() -> {
                if (activeContentWebView != null) activeContentWebView.clearMatches();
            });
        }

        @JavascriptInterface
        public void setBgPlay(boolean enabled) {
            bgPlayEnabled = enabled;
            if (!enabled) {
                runOnUiThread(() -> stopBgService());
            }
        }

        @JavascriptInterface
        public void setIncognito(boolean enabled) {
            final boolean exitingIncognito = wasIncognito && !enabled;
            incognitoMode = enabled;
            wasIncognito = enabled;
            runOnUiThread(() -> {
                // Keep regular tab cookies working; disable caching & wipe incognito WebViews on exit
                if (activeContentWebView != null) {
                    activeContentWebView.getSettings().setCacheMode(
                        enabled ? WebSettings.LOAD_NO_CACHE : WebSettings.LOAD_DEFAULT
                    );
                }
                // ONLY wipe incognito session data when exiting incognito mode — NEVER wipe regular logins!
                if (exitingIncognito) {
                    List<String> incKeys = new ArrayList<>();
                    for (String k : tabWebViews.keySet()) {
                        if (k.startsWith("inc_")) incKeys.add(k);
                    }
                    for (String k : incKeys) {
                        WebView wv = tabWebViews.remove(k);
                        if (wv != null) {
                            clearHistoryPending.remove(wv);
                            try {
                                wv.clearCache(true);
                                wv.clearHistory();
                            } catch (Throwable ignored) {}
                            destroyWebViewSafely(wv);
                        }
                    }
                }
            });
        }

        @JavascriptInterface
        public void clearBrowsingData(boolean clearCache, boolean clearCookies) {
            runOnUiThread(() -> {
                if (clearCookies) {
                    CookieManager.getInstance().removeAllCookies(null);
                    CookieManager.getInstance().flush();
                    WebStorage.getInstance().deleteAllData();
                }
                if (clearCache) {
                    for (WebView wv : tabWebViews.values()) {
                        wv.clearCache(true);
                    }
                }
            });
        }

        @JavascriptInterface
        public void clearSiteData(String url) {
            runOnUiThread(() -> {
                try {
                    if (url != null && !url.isEmpty()) {
                        WebStorage.getInstance().deleteOrigin(url);
                    }
                    CookieManager.getInstance().flush();
                } catch (Exception ignored) {}
            });
        }

        @JavascriptInterface
        public void setSitePermissions(String jsonStr) {
            try {
                sitePerms = new JSONObject(jsonStr);
                runOnUiThread(() -> applySettingsToWebView(activeContentWebView));
            } catch (Exception ignored) {}
        }

        @JavascriptInterface
        public String getSslInfo() {
            return cachedSslJson;
        }

        @JavascriptInterface
        public void querySiteStorageBytes(final String url) {
            runOnUiThread(() -> {
                long cookieBytes = 0;
                String host = "";
                String origin = "";
                try {
                    Uri u = Uri.parse(url);
                    host = u.getHost() != null ? u.getHost().replaceFirst("^www\\.", "") : "";
                    origin = u.getScheme() + "://" + u.getAuthority() + "/";
                    String ck = CookieManager.getInstance().getCookie(url);
                    if (ck != null) cookieBytes = ck.getBytes(StandardCharsets.UTF_8).length;
                } catch (Exception ignored) {}
                final long fCookieBytes = cookieBytes;
                final String fHost = host;
                // v85: native storage query handled in Site Settings
            });
        }

        @JavascriptInterface
        public void requestWebNotificationPermission(final String host) {
            runOnUiThread(() -> {
                new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Notifications")
                    .setMessage("Allow " + (host != null && !host.isEmpty() ? host : "this site") + " to show notifications?")
                    .setPositiveButton("Allow", (d, w) -> {
                        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 905);
                        }
                        if (activeContentWebView != null) {
                            activeContentWebView.evaluateJavascript("window.__lumenNotifResolve && window.__lumenNotifResolve('granted');", null);
                        }
                        // v85: handled natively
                    })
                    .setNegativeButton("Block", (d, w) -> {
                        if (activeContentWebView != null) {
                            activeContentWebView.evaluateJavascript("window.__lumenNotifResolve && window.__lumenNotifResolve('denied');", null);
                        }
                        // v85: handled natively
                    })
                    .setOnCancelListener(d -> {
                        if (activeContentWebView != null) {
                            activeContentWebView.evaluateJavascript("window.__lumenNotifResolve && window.__lumenNotifResolve('default');", null);
                        }
                    })
                    .show();
            });
        }

        @JavascriptInterface
        public void showWebNotification(final String title, final String body, final String host) {
            runOnUiThread(() -> {
                try {
                    android.app.NotificationManager nm = (android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                    if (nm == null) return;
                    if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                    String chId = "lumen_web_notifs";
                    if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(chId) == null) {
                        android.app.NotificationChannel ch = new android.app.NotificationChannel(
                            chId, "Website Notifications", android.app.NotificationManager.IMPORTANCE_DEFAULT);
                        nm.createNotificationChannel(ch);
                    }
                    Intent tap = new Intent(MainActivity.this, MainActivity.class);
                    tap.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    android.app.PendingIntent pi = android.app.PendingIntent.getActivity(
                        MainActivity.this, 102, tap,
                        android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
                    android.app.Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                        ? new android.app.Notification.Builder(MainActivity.this, chId)
                        : new android.app.Notification.Builder(MainActivity.this);
                    String sub = (host != null && !host.isEmpty()) ? host : "Smart Browser";
                    nb.setSmallIcon(android.R.drawable.ic_dialog_info)
                      .setContentTitle(title != null && !title.isEmpty() ? title : sub)
                      .setContentText(body != null && !body.isEmpty() ? body : sub)
                      .setSubText(sub)
                      .setContentIntent(pi)
                      .setAutoCancel(true);
                    nm.notify((int) (System.currentTimeMillis() & 0x7FFF), nb.build());
                } catch (Exception ignored) {}
            });
        }

        @JavascriptInterface
        public void startVoiceSearch() {
            runOnUiThread(() -> {
                try {
                    Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                    i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                    i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search in Smart Browser");
                    startActivityForResult(i, REQ_VOICE_SEARCH);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Voice search unavailable on this device", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void shareText(String title, String url) {
            runOnUiThread(() -> {
                try {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_SUBJECT, title != null ? title : "");
                    send.putExtra(Intent.EXTRA_TEXT, url != null ? url : "");
                    startActivity(Intent.createChooser(send, "Share link"));
                } catch (Exception ignored) {}
            });
        }

        @JavascriptInterface
        public void openExternalUrl(String url) {
            runOnUiThread(() -> {
                try {
                    if (url != null && !url.isEmpty()) {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Cannot open external app", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void downloadUrl(String url, String fileName) {
            runOnUiThread(() -> {
                String safeName = (fileName != null && !fileName.isEmpty()) ? fileName : "download.jpg";
                enqueueDownload(url, mobileUa, "image/jpeg", safeName, "HD Image");
            });
        }

        @JavascriptInterface
        public void saveCurrentPageOffline(String baseName) {
            runOnUiThread(() -> {
                if (activeContentWebView == null || onHomeScreen) return;
                try {
                    File cacheDir = getCacheDir();
                    String safe = (baseName != null && !baseName.isEmpty() ? baseName : "saved-page")
                        .replaceAll("[^a-zA-Z0-9_-]", "-") + ".mht";
                    File tmpOut = new File(cacheDir, safe);
                    activeContentWebView.saveWebArchive(tmpOut.getAbsolutePath(), false, savedPath -> {
                        if (savedPath == null) {
                            Toast.makeText(MainActivity.this, "Could not save page", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        try {
                            File srcFile = new File(savedPath);
                            long kb = Math.max(1, srcFile.length() / 1024);
                            String refUri = "file:" + srcFile.getAbsolutePath();
                            if (Build.VERSION.SDK_INT >= 29) {
                                ContentValues cv = new ContentValues();
                                cv.put(MediaStore.Downloads.DISPLAY_NAME, safe);
                                cv.put(MediaStore.Downloads.MIME_TYPE, "multipart/related");
                                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                                Uri pubUri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                                if (pubUri != null) {
                                    try (FileInputStream in = new FileInputStream(srcFile);
                                         OutputStream out = getContentResolver().openOutputStream(pubUri)) {
                                        if (out != null) {
                                            byte[] buf = new byte[8192];
                                            int n;
                                            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                                        }
                                    }
                                    refUri = "uri:" + pubUri.toString();
                                }
                            } else {
                                File pubDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                if (pubDir != null) {
                                    pubDir.mkdirs();
                                    File dst = new File(pubDir, safe);
                                    try (FileInputStream in = new FileInputStream(srcFile);
                                         OutputStream out = new java.io.FileOutputStream(dst)) {
                                        byte[] buf = new byte[8192];
                                        int n;
                                        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                                    }
                                    refUri = "file:" + dst.getAbsolutePath();
                                }
                            }
                            // v85: already registered in SmartDownloadManager
                            Toast.makeText(MainActivity.this, "Saved to Downloads: " + safe, Toast.LENGTH_SHORT).show();
                        } catch (Exception ex) {
                            Toast.makeText(MainActivity.this, "Saved offline: " + safe, Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Could not save page", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void openDownload(String ref, String mimeType) {
            runOnUiThread(() -> {
                try {
                    Uri targetUri = null;
                    if (ref != null && ref.startsWith("dm:")) {
                        long id = Long.parseLong(ref.substring(3));
                        DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                        if (dm != null) targetUri = dm.getUriForDownloadedFile(id);
                    } else if (ref != null && ref.startsWith("uri:")) {
                        targetUri = Uri.parse(ref.substring(4));
                    } else if (ref != null && ref.startsWith("file:")) {
                        String p = ref.substring(5);
                        if (p.endsWith(".mht") && activeContentWebView != null) {
                            onHomeScreen = false;
                            activeContentWebView.loadUrl("file://" + p);
                            updateUiOverlayBounds(false);
                            return;
                        }
                    }
                    if (targetUri != null) {
                        Intent view = new Intent(Intent.ACTION_VIEW);
                        String type = (mimeType != null && !mimeType.isEmpty() && !"*/*".equals(mimeType)) ? mimeType : "*/*";
                        view.setDataAndType(targetUri, type);
                        view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(Intent.createChooser(view, "Open file with"));
                        return;
                    }
                } catch (Exception ignored) {}
                openDownloadsFolder();
            });
        }

        @JavascriptInterface
        public void copyText(String text) {
            runOnUiThread(() -> {
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null && text != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Smart Browser", text));
                    }
                } catch (Exception ignored) {}
            });
        }

        @JavascriptInterface
        public void controlLiveMedia(String action) {
            runOnUiThread(() -> {
                if (activeContentWebView == null || onHomeScreen) return;
                String js;
                if ("playpause".equals(action)) {
                    js = "(function(){var m=document.querySelector('video,audio');if(m){if(m.paused)m.play();else m.pause();}})();";
                } else if ("next".equals(action)) {
                    js = "(function(){var b=document.querySelector('.ytp-next-button,[aria-label*=\"Next\" i]');if(b){b.click();return;}var m=document.querySelector('video,audio');if(m&&isFinite(m.currentTime))m.currentTime+=15;})();";
                } else if ("prev".equals(action)) {
                    js = "(function(){var b=document.querySelector('.ytp-prev-button,[aria-label*=\"Previous\" i]');if(b){b.click();return;}var m=document.querySelector('video,audio');if(m&&isFinite(m.currentTime))m.currentTime=Math.max(0,m.currentTime-15);})();";
                } else {
                    js = "(function(){document.querySelectorAll('video,audio').forEach(function(m){try{m.pause();}catch(e){}});})();";
                }
                activeContentWebView.evaluateJavascript(js, null);
            });
        }

        @JavascriptInterface
        public void openDownloadsFolder() {
            runOnUiThread(() -> {
                try {
                    startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Downloads folder unavailable", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void setSystemBarDarkIcons(boolean darkIcons) {
            runOnUiThread(() -> setSystemBarIconsDark(darkIcons));
        }

        @JavascriptInterface
        public void setAppDns(String dohUrl, String name) {
            runOnUiThread(() -> {
                if (dohUrl == null || dohUrl.trim().isEmpty() || !dohUrl.startsWith("https://")) {
                    pendingDohUrl = "";
                    pendingDnsName = "";
                    stopDnsVpnService();
                    return;
                }
                pendingDohUrl = dohUrl.trim();
                pendingDnsName = (name != null && !name.isEmpty()) ? name : "Custom DoH";
                Intent prep = VpnService.prepare(MainActivity.this);
                if (prep != null) {
                    startActivityForResult(prep, REQ_VPN_DNS);
                } else {
                    launchDnsVpnService(pendingDohUrl, pendingDnsName);
                }
            });
        }

        @JavascriptInterface
        public void openSystemDnsSettings() {
            runOnUiThread(() -> {
                try {
                    startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
                } catch (Exception e) {
                    try {
                        startActivity(new Intent(Settings.ACTION_SETTINGS));
                    } catch (Exception ignored) {}
                }
            });
        }

        @JavascriptInterface
        public void syncNativeAdSlot(String style, boolean isDark, boolean visible, float left, float top, float width, float height, float clipBottomDp) {
            if (nativeHomeAdSlot != null && smartNativeAdView != null && smartNativeAdView.getParent() == nativeHomeAdSlot) return;
            runOnUiThread(() -> {
                if (smartNativeAdView == null || !smartAdLoaded) return;
                if (smartAdLastDark != isDark) applySmartAdTheme(isDark);
                if (!visible || width < 60f || height < 60f) {
                    if (smartNativeAdView.getVisibility() != View.GONE) {
                        smartNativeAdView.setVisibility(View.GONE);
                    }
                    return;
                }
                float d = getResources().getDisplayMetrics().density;
                int pxW = Math.round(width * d);
                int pxH = Math.round(height * d);
                float pxL = left * d;
                float pxT = top * d;
                float pxDockTop = clipBottomDp > 0f ? (clipBottomDp * d) : (rootLayout != null ? rootLayout.getHeight() : 9999f);

                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) smartNativeAdView.getLayoutParams();
                if (lp.width != pxW || lp.height != pxH) {
                    lp.width = pxW;
                    lp.height = pxH;
                    lp.leftMargin = 0;
                    lp.topMargin = 0;
                    lp.gravity = Gravity.TOP | Gravity.START;
                    smartNativeAdView.setLayoutParams(lp);
                }
                // Sub-pixel GPU translation (eliminates 3px integer staircase jitter!)
                smartNativeAdView.setTranslationX(pxL);
                smartNativeAdView.setTranslationY(pxT);

                int cTop = Math.max(0, (int) Math.floor(-pxT));
                int cBot = Math.min(pxH, (int) Math.ceil(pxDockTop - pxT));
                if (cBot <= cTop + 4) {
                    if (smartNativeAdView.getVisibility() != View.GONE) {
                        smartNativeAdView.setVisibility(View.GONE);
                    }
                    return;
                }
                if (cTop > 0 || cBot < pxH) {
                    smartAdClipRect.set(0, cTop, pxW, cBot);
                    smartNativeAdView.setClipBounds(smartAdClipRect);
                } else if (smartNativeAdView.getClipBounds() != null) {
                    smartNativeAdView.setClipBounds(null);
                }
                if (smartNativeAdView.getVisibility() != View.VISIBLE) {
                    smartNativeAdView.setVisibility(View.VISIBLE);
                    smartNativeAdView.bringToFront();
                }
            });
        }

        @JavascriptInterface
        public void fetchMarketQuotes() {
            if (suggestionExecutor == null) return;
            suggestionExecutor.execute(() -> {
                String[][] syms = {
                    {"in_main", "^NSEI", "NIFTY 50"},
                    {"in_sub",  "^BSESN", "SENSEX"},
                    {"us_main", "^GSPC", "S&P 500"},
                    {"us_sub",  "^IXIC", "NASDAQ"}
                };
                StringBuilder json = new StringBuilder("{");
                boolean first = true;
                for (String[] item : syms) {
                    try {
                        String u = "https://query1.finance.yahoo.com/v8/finance/chart/" + java.net.URLEncoder.encode(item[1], "UTF-8") + "?interval=1d&range=2d";
                        String body = httpGetText(u, 6000);
                        Matcher mp = Pattern.compile("\"regularMarketPrice\":([0-9.]+)").matcher(body);
                        Matcher mc = Pattern.compile("\"chartPreviousClose\":([0-9.]+)").matcher(body);
                        if (mp.find()) {
                            double price = Double.parseDouble(mp.group(1));
                            double prev = mc.find() ? Double.parseDouble(mc.group(1)) : price;
                            double pct = prev > 0 ? ((price - prev) / prev) * 100.0 : 0.0;
                            if (!first) json.append(",");
                            first = false;
                            json.append("\"").append(item[0]).append("\":{")
                                .append("\"name\":\"").append(item[2]).append("\",")
                                .append("\"price\":").append(String.format(java.util.Locale.US, "%.2f", price)).append(",")
                                .append("\"pct\":").append(String.format(java.util.Locale.US, "%.2f", pct))
                                .append("}");
                        }
                    } catch (Throwable ignored) {}
                }
                json.append("}");
                final String payload = json.toString();
                runOnUiThread(() -> {
                    // v85: market data updated natively
                });
            });
        }

        @JavascriptInterface
        public void fetchNewsRss(String catKey, String queryCsv) {
            if (suggestionExecutor == null) return;
            suggestionExecutor.execute(() -> {
                try {
                    String rssUrl;
                    if ("tech".equals(catKey)) {
                        rssUrl = "https://news.google.com/rss/headlines/section/topic/TECHNOLOGY?hl=en-IN&gl=IN&ceid=IN:en";
                    } else if ("finance".equals(catKey)) {
                        rssUrl = "https://news.google.com/rss/headlines/section/topic/BUSINESS?hl=en-IN&gl=IN&ceid=IN:en";
                    } else if ("world".equals(catKey)) {
                        rssUrl = "https://news.google.com/rss/headlines/section/topic/WORLD?hl=en-IN&gl=IN&ceid=IN:en";
                    } else if ("science".equals(catKey)) {
                        rssUrl = "https://news.google.com/rss/headlines/section/topic/SCIENCE?hl=en-IN&gl=IN&ceid=IN:en";
                    } else if (queryCsv != null && !queryCsv.trim().isEmpty()) {
                        String q = queryCsv.replace(",", " OR ");
                        rssUrl = "https://news.google.com/rss/search?q=" + java.net.URLEncoder.encode(q, "UTF-8") + "&hl=en-IN&gl=IN&ceid=IN:en";
                    } else {
                        rssUrl = "https://news.google.com/rss?hl=en-IN&gl=IN&ceid=IN:en";
                    }
                    String xml = httpGetText(rssUrl, 7000);
                    Matcher itemM = Pattern.compile("<item>(.*?)</item>", Pattern.DOTALL).matcher(xml);
                    StringBuilder arr = new StringBuilder("[");
                    int count = 0;
                    while (itemM.find() && count < 6) {
                        String block = itemM.group(1);
                        Matcher tm = Pattern.compile("<title>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</title>", Pattern.DOTALL).matcher(block);
                        Matcher lm = Pattern.compile("<link>(.*?)</link>", Pattern.DOTALL).matcher(block);
                        Matcher sm = Pattern.compile("<source[^>]*>(.*?)</source>", Pattern.DOTALL).matcher(block);
                        String title = tm.find() ? tm.group(1).trim() : "";
                        String link = lm.find() ? lm.group(1).trim() : "";
                        String src = sm.find() ? sm.group(1).trim() : "News";
                        int dashIdx = title.lastIndexOf(" - ");
                        if (dashIdx > 18) {
                            if ("News".equals(src)) src = title.substring(dashIdx + 3).trim();
                            title = title.substring(0, dashIdx).trim();
                        }
                        if (title.isEmpty()) continue;
                        if (count > 0) arr.append(",");
                        arr.append("{\"title\":\"").append(jsonEsc(title))
                           .append("\",\"url\":\"").append(jsonEsc(link))
                           .append("\",\"src\":\"").append(jsonEsc(src)).append("\"}");
                        count++;
                    }
                    arr.append("]");
                    final String outArr = arr.toString();
                    final String safeCat = jsonEsc(catKey);
                    runOnUiThread(() -> {
                        // v85: news data updated natively
                    });
                } catch (Throwable ignored) {}
            });
        }

        @JavascriptInterface
        public void showInterstitialAndOpen(String targetUrl) {
            runOnUiThread(() -> {
                final String safeUrl = targetUrl != null ? targetUrl : "";
                Runnable openTarget = () -> {
                    if (!safeUrl.isEmpty()) {
                        navigateNative(safeUrl);
                    }
                };
                if (smartInterstitialAd != null) {
                    InterstitialAd ad = smartInterstitialAd;
                    smartInterstitialAd = null;
                    ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdDismissedFullScreenContent() {
                            loadSmartInterstitialAd();
                            openTarget.run();
                        }
                        @Override
                        public void onAdFailedToShowFullScreenContent(AdError adError) {
                            loadSmartInterstitialAd();
                            openTarget.run();
                        }
                    });
                    ad.show(MainActivity.this);
                } else {
                    loadSmartInterstitialAd();
                    openTarget.run();
                }
            });
        }

        @JavascriptInterface
        public void showNativeMenu(String stateJson) {
            runOnUiThread(() -> MainActivity.this.openNativeMenuDialog(stateJson));
        }

        @JavascriptInterface
        public void showNativeTabs(String tabsJson) {
            runOnUiThread(() -> MainActivity.this.openNativeTabsDialog(tabsJson));
        }

        @JavascriptInterface
        public void showNativeBookmarks(String json) {
            runOnUiThread(() -> MainActivity.this.openNativeBookmarksDialog(json));
        }

        @JavascriptInterface
        public void showNativeHistory(String json) {
            runOnUiThread(() -> MainActivity.this.openNativeHistoryDialog(json));
        }

        @JavascriptInterface
        public void showNativeDownloads(String json) {
            runOnUiThread(() -> MainActivity.this.openNativeDownloadsDialog(json));
        }

        @JavascriptInterface
        public void showNativeWallpaper(String json) {
            runOnUiThread(() -> MainActivity.this.openNativeWallpaperDialog(json));
        }

        @JavascriptInterface
        public void showNativeSettings(String json) {
            runOnUiThread(() -> MainActivity.this.openNativeSettingsDialog(json));
        }

        @JavascriptInterface
        public void syncNativeToolbar(String json) {
            runOnUiThread(() -> MainActivity.this.applyNativeToolbarState(json));
        }

        @JavascriptInterface
        public void showNativeYourDay(String json) {
            runOnUiThread(() -> MainActivity.this.openNativeYourDayDialog(json));
        }

        @JavascriptInterface
        public void showNativeDns(String json) {
            runOnUiThread(() -> MainActivity.this.openNativeDnsDialog(json));
        }

        @JavascriptInterface
        public void showNativePin(String json) {
            runOnUiThread(() -> MainActivity.this.openNativePinDialog(json));
        }

        @JavascriptInterface
        public void showNativeClearData(String json) {
            runOnUiThread(() -> MainActivity.this.openNativeClearDataDialog(json));
        }

        @JavascriptInterface
        public void showNativeFindBar() {
            runOnUiThread(() -> MainActivity.this.openNativeFindBar());
        }

        @JavascriptInterface
        public void showNativeShare(String json) {
            runOnUiThread(() -> MainActivity.this.openNativeShareDialog(json));
        }

        @JavascriptInterface
        public void fetchYourDayAutoData() {
            if (suggestionExecutor == null) return;
            suggestionExecutor.execute(() -> {
                String cricketTitle = "";
                String cricketSub = "Sportskeeda · Live Score";
                String cricketUrl = "https://www.sportskeeda.com/cricket";
                                StringBuilder cArr = new StringBuilder("[");
                int cCnt = 0;

                // 1. Primary: Live International & Featured Matches JSON API (exact format: "1st Test · NZ vs AUS", "Upcoming", "Wed, Dec 9", "7:50 AM", "Venue: Perth Stadium")
                try {
                    java.util.ArrayList<String[]> intlLive = new java.util.ArrayList<>();
                    java.util.ArrayList<String[]> intlUp   = new java.util.ArrayList<>();
                    java.util.ArrayList<String[]> intlPost = new java.util.ArrayList<>();
                    java.util.ArrayList<String[]> otherMs  = new java.util.ArrayList<>();
                    String[] endpoints = new String[]{
                        "https://hs-consumer-api.espncricinfo.com/v1/pages/matches/current?lang=en&latest=true",
                        "https://hs-consumer-api.espncricinfo.com/v1/pages/matches/upcoming?lang=en"
                    };
                    java.util.HashSet<String> seenIds = new java.util.HashSet<>();
                    java.text.SimpleDateFormat iso1 = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US);
                    iso1.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                    java.text.SimpleDateFormat iso2 = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US);
                    iso2.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                    java.text.SimpleDateFormat outDate = new java.text.SimpleDateFormat("EEE, MMM d", java.util.Locale.US);
                    java.text.SimpleDateFormat outTime = new java.text.SimpleDateFormat("h:mm a", java.util.Locale.US);
                    outDate.setTimeZone(java.util.TimeZone.getDefault());
                    outTime.setTimeZone(java.util.TimeZone.getDefault());

                    for (String ep : endpoints) {
                        if (intlLive.size() + intlUp.size() >= 6) break;
                        try {
                            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(ep).openConnection();
                            conn.setInstanceFollowRedirects(true);
                            conn.setConnectTimeout(5500);
                            conn.setReadTimeout(6000);
                            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36");
                            conn.setRequestProperty("Accept", "application/json, text/plain, */*");
                            conn.setRequestProperty("Origin", "https://www.espncricinfo.com");
                            conn.setRequestProperty("Referer", "https://www.espncricinfo.com/");
                            conn.setRequestProperty("Accept-Encoding", "gzip");
                            String body = "";
                            try {
                                java.io.InputStream raw = conn.getInputStream();
                                java.io.InputStream is = "gzip".equalsIgnoreCase(conn.getContentEncoding())
                                    ? new java.util.zip.GZIPInputStream(raw) : raw;
                                try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(is, "UTF-8"))) {
                                    StringBuilder sb = new StringBuilder();
                                    String line;
                                    while ((line = br.readLine()) != null) sb.append(line);
                                    body = sb.toString();
                                }
                            } finally {
                                conn.disconnect();
                            }
                            if (body.length() < 100) continue;
                            org.json.JSONObject root = new org.json.JSONObject(body);
                            org.json.JSONArray matches = root.optJSONArray("matches");
                            if (matches == null && root.has("content")) {
                                org.json.JSONObject content = root.optJSONObject("content");
                                if (content != null) matches = content.optJSONArray("matches");
                            }
                            if (matches == null) continue;
                            for (int i = 0; i < matches.length(); i++) {
                                org.json.JSONObject mo = matches.optJSONObject(i);
                                if (mo == null) continue;
                                String mid = mo.optString("objectId", mo.optString("id", ""));
                                if (!mid.isEmpty() && !seenIds.add(mid)) continue;
                                org.json.JSONArray teams = mo.optJSONArray("teams");
                                if (teams == null || teams.length() < 2) continue;
                                org.json.JSONObject tm0Wrap = teams.optJSONObject(0);
                                org.json.JSONObject tm1Wrap = teams.optJSONObject(1);
                                if (tm0Wrap == null || tm1Wrap == null) continue;
                                org.json.JSONObject tm0 = tm0Wrap.optJSONObject("team");
                                org.json.JSONObject tm1 = tm1Wrap.optJSONObject("team");
                                if (tm0 == null || tm1 == null) continue;

                                String t1 = tm0.optString("abbreviation", "");
                                if (t1.isEmpty()) t1 = shortTeamLabel(tm0.optString("longName", tm0.optString("name", "TBA")));
                                String t2 = tm1.optString("abbreviation", "");
                                if (t2.isEmpty()) t2 = shortTeamLabel(tm1.optString("longName", tm1.optString("name", "TBA")));
                                if ("TBA".equalsIgnoreCase(t1) || "TBA".equalsIgnoreCase(t2)) continue;

                                boolean isIntl = (tm0.optBoolean("isCountry", false) && tm1.optBoolean("isCountry", false))
                                    || (isInternationalCricketTeam(t1) && isInternationalCricketTeam(t2))
                                    || mo.optInt("internationalNumber", 0) > 0;

                                String state = mo.optString("state", "").toUpperCase(java.util.Locale.US);
                                String pill = "LIVE".equals(state) ? "Live" : ("PRE".equals(state) ? "Upcoming" : "Result");

                                String mTitle = mo.optString("title", "").trim();
                                String hdr = (!mTitle.isEmpty() ? (mTitle + " · ") : "") + t2 + " vs " + t1;
                                if ("LIVE".equals(state) || "POST".equals(state)) {
                                    hdr = (!mTitle.isEmpty() ? (mTitle + " · ") : "") + t1 + " vs " + t2;
                                }

                                org.json.JSONObject gObj = mo.optJSONObject("ground");
                                String venueName = gObj != null ? gObj.optString("smallName", gObj.optString("name", "")).trim() : "";
                                if (venueName.contains(",")) venueName = venueName.substring(0, venueName.indexOf(',')).trim();

                                String s1 = "";
                                String s2 = "";
                                String botInfo = "";
                                if ("Upcoming".equals(pill)) {
                                    String stIso = mo.optString("startTime", "").trim();
                                    java.util.Date dt = null;
                                    if (!stIso.isEmpty()) {
                                        try { dt = iso1.parse(stIso); } catch (Throwable ignored) {}
                                        if (dt == null) { try { dt = iso2.parse(stIso); } catch (Throwable ignored) {} }
                                    }
                                    s1 = dt != null ? outDate.format(dt) : mo.optString("status", "Upcoming");
                                    s2 = dt != null ? outTime.format(dt) : "TBA";
                                    botInfo = !venueName.isEmpty() ? ("Venue: " + venueName) : mo.optString("statusText", "Upcoming Match");
                                } else {
                                    String sc1 = tm0Wrap.optString("score", "").trim();
                                    String si1 = tm0Wrap.optString("scoreInfo", "").trim();
                                    String sc2 = tm1Wrap.optString("score", "").trim();
                                    String si2 = tm1Wrap.optString("scoreInfo", "").trim();
                                    s1 = sc1.isEmpty() ? "Yet to bat" : (si1.isEmpty() || sc1.length() > 10 ? sc1 : (sc1 + " " + si1.replace(" ov", "")));
                                    s2 = sc2.isEmpty() ? "Yet to bat" : (si2.isEmpty() || sc2.length() > 10 ? sc2 : (sc2 + " " + si2.replace(" ov", "")));
                                    botInfo = mo.optString("statusText", "").trim();
                                    if (botInfo.isEmpty() && !venueName.isEmpty()) botInfo = "Venue: " + venueName;
                                }

                                String[] item = new String[]{
                                    t1, s1, t2, s2, botInfo,
                                    "https://www.sportskeeda.com/cricket",
                                    hdr, pill,
                                    getCricketTeamFlagUrl(t1), getCricketTeamFlagUrl(t2)
                                };
                                if (isIntl) {
                                    if ("Live".equals(pill)) intlLive.add(item);
                                    else if ("Upcoming".equals(pill)) intlUp.add(item);
                                    else intlPost.add(item);
                                } else {
                                    otherMs.add(item);
                                }
                            }
                        } catch (Throwable ignored) {}
                    }

                    java.util.ArrayList<String[]> ordered = new java.util.ArrayList<>();
                    ordered.addAll(intlLive);
                    ordered.addAll(intlUp);
                    ordered.addAll(intlPost);
                    if (ordered.size() < 4) ordered.addAll(otherMs);

                    for (int oi = 0; oi < ordered.size() && cCnt < 8; oi++) {
                        String[] it = ordered.get(oi);
                        if (cCnt == 0) cricketTitle = it[6];
                        if (cCnt > 0) cArr.append(",");
                        cArr.append("{\"t1\":\"").append(jsonEsc(it[0]))
                            .append("\",\"s1\":\"").append(jsonEsc(it[1]))
                            .append("\",\"t2\":\"").append(jsonEsc(it[2]))
                            .append("\",\"s2\":\"").append(jsonEsc(it[3]))
                            .append("\",\"st\":\"").append(jsonEsc(it[4]))
                            .append("\",\"url\":\"").append(jsonEsc(it[5]))
                            .append("\",\"hdr\":\"").append(jsonEsc(it[6]))
                            .append("\",\"pill\":\"").append(jsonEsc(it[7]))
                            .append("\",\"l1\":\"").append(jsonEsc(it[8]))
                            .append("\",\"l2\":\"").append(jsonEsc(it[9])).append("\"}");
                        cCnt++;
                    }
                } catch (Throwable ignored) {}

                // 2. Secondary: Scrape LIVE Featured Match Cards directly from https://www.sportskeeda.com/cricket HTML
                if (cCnt == 0) {
                    try {
                        String skHtml = httpGetText("https://www.sportskeeda.com/cricket", 6000);
                        if (skHtml != null && skHtml.length() > 1000) {
                            Matcher cardM = Pattern.compile("<a[^>]+href=[\"']((?:https?://www\\.sportskeeda\\.com)?/live-cricket-score/[^\"']+)[\"'][^>]*>(.*?)</a>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE).matcher(skHtml);
                            java.util.HashSet<String> seenHref = new java.util.HashSet<>();
                            while (cardM.find() && cCnt < 8) {
                                String href = cardM.group(1).trim();
                                String inner = cardM.group(2);
                                if (inner == null || inner.length() < 40 || !seenHref.add(href)) continue;
                                String mUrl = href.startsWith("http") ? href : ("https://www.sportskeeda.com" + href);

                                java.util.ArrayList<String> imgs = new java.util.ArrayList<>();
                                Matcher imgM = Pattern.compile("(?:data-src|src)=[\"'](https?://[^\"']+\\.(?:png|jpg|jpeg|webp|svg)[^\"']*)[\"']", Pattern.CASE_INSENSITIVE).matcher(inner);
                                while (imgM.find() && imgs.size() < 2) {
                                    String u = imgM.group(1).trim();
                                    if (!u.contains("pixel") && !u.contains("spacer")) imgs.add(u);
                                }

                                String stripped = inner.replaceAll("(?s)<script.*?</script>", " ")
                                    .replaceAll("(?s)<style.*?</style>", " ")
                                    .replaceAll("<[^>]+>", "\n");
                                try {
                                    stripped = android.text.Html.fromHtml(stripped, android.text.Html.FROM_HTML_MODE_LEGACY).toString();
                                } catch (Throwable ignored) {}
                                java.util.ArrayList<String> toks = new java.util.ArrayList<>();
                                for (String ln : stripped.split("\\r?\\n")) {
                                    String t = ln.replace('\u00A0', ' ').trim();
                                    if (!t.isEmpty() && !t.equals("•") && !t.equals("·")) toks.add(t);
                                }
                                if (toks.size() < 4) continue;

                                String pill = "Upcoming";
                                int pillIdx = -1;
                                for (int ti = 0; ti < toks.size(); ti++) {
                                    String tk = toks.get(ti);
                                    if ("Upcoming".equalsIgnoreCase(tk) || "Live".equalsIgnoreCase(tk) || "Result".equalsIgnoreCase(tk) || "Stumps".equalsIgnoreCase(tk)) {
                                        pill = tk;
                                        pillIdx = ti;
                                        break;
                                    }
                                }

                                StringBuilder hdrSb = new StringBuilder();
                                int hdrEnd = (pillIdx > 0 && pillIdx <= 3) ? pillIdx : Math.min(2, toks.size());
                                for (int hi = 0; hi < hdrEnd; hi++) {
                                    if (hdrSb.length() > 0) hdrSb.append(" · ");
                                    hdrSb.append(toks.get(hi));
                                }
                                String hdr = hdrSb.length() > 0 ? hdrSb.toString() : "Cricket · Featured";

                                String botInfo = toks.get(toks.size() - 1);
                                int bodyStart = (pillIdx >= 0) ? (pillIdx + 1) : hdrEnd;
                                int bodyEnd   = toks.size() - 1;

                                java.util.ArrayList<String> midToks = new java.util.ArrayList<>();
                                for (int mi = bodyStart; mi < bodyEnd; mi++) midToks.add(toks.get(mi));
                                if (midToks.size() < 2) continue;

                                String t1 = midToks.get(0);
                                String s1 = "";
                                String t2 = "";
                                String s2 = "";
                                if (midToks.size() >= 4) {
                                    boolean tok1IsScoreOrDate = midToks.get(1).matches(".*(\\d|Yet to bat|AM|PM|Mon|Tue|Wed|Thu|Fri|Sat|Sun).*");
                                    if (tok1IsScoreOrDate) {
                                        s1 = midToks.get(1);
                                        t2 = midToks.get(2);
                                        s2 = midToks.get(3);
                                    } else {
                                        t2 = midToks.get(1);
                                        s1 = midToks.get(2);
                                        s2 = midToks.get(3);
                                    }
                                } else if (midToks.size() == 3) {
                                    t2 = midToks.get(1);
                                    s1 = midToks.get(2);
                                } else {
                                    t2 = midToks.get(1);
                                }

                                String l1 = !getCricketTeamFlagUrl(t1).isEmpty() ? getCricketTeamFlagUrl(t1) : (imgs.size() > 0 ? imgs.get(0) : "");
                                String l2 = !getCricketTeamFlagUrl(t2).isEmpty() ? getCricketTeamFlagUrl(t2) : (imgs.size() > 1 ? imgs.get(1) : "");
                                if (cCnt > 0) cArr.append(",");
                                cArr.append("{\"t1\":\"").append(jsonEsc(t1))
                                    .append("\",\"s1\":\"").append(jsonEsc(s1))
                                    .append("\",\"t2\":\"").append(jsonEsc(t2))
                                    .append("\",\"s2\":\"").append(jsonEsc(s2))
                                    .append("\",\"st\":\"").append(jsonEsc(botInfo))
                                    .append("\",\"url\":\"").append(jsonEsc(mUrl))
                                    .append("\",\"hdr\":\"").append(jsonEsc(hdr))
                                    .append("\",\"pill\":\"").append(jsonEsc(pill))
                                    .append("\",\"l1\":\"").append(jsonEsc(l1))
                                    .append("\",\"l2\":\"").append(jsonEsc(l2)).append("\"}");
                                cCnt++;
                            }
                        }
                    } catch (Throwable ignored) {}
                }

                // 3. Fallback: ESPNcricinfo Live RSS (prioritizing International matches over domestic)
                if (cCnt == 0) {
                    try {
                        String rss = httpGetText("https://static.cricinfo.com/rss/livescores.xml", 5500);
                        Matcher im = Pattern.compile("<item>.*?<title>(?:<!\\[CDATA\\[)?([^<\\]]+)(?:\\]\\]>)?\\s*</title>.*?<link>([^<]+)</link>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE).matcher(rss);
                        java.util.ArrayList<String[]> intlRss = new java.util.ArrayList<>();
                        java.util.ArrayList<String[]> domRss  = new java.util.ArrayList<>();
                        while (im.find()) {
                            String raw = im.group(1).replace("&amp;", "&").replace("&#39;", "'").replace("*", "").trim();
                            String[] parts = raw.split("\\s+v\\s+", 2);
                            String p1 = parts.length > 0 ? parts[0].trim() : raw;
                            String p2 = parts.length > 1 ? parts[1].trim() : "";
                            String[] t1s = splitTeamAndScore(p1);
                            String[] t2s = splitTeamAndScore(p2);
                            String short1 = shortTeamLabel(t1s[0]);
                            String short2 = shortTeamLabel(t2s[0]);
                            String[] entry = new String[]{ short1, t1s[1], short2, t2s[1], raw };
                            if (isInternationalCricketTeam(short1) && isInternationalCricketTeam(short2)) intlRss.add(entry);
                            else domRss.add(entry);
                        }
                        java.util.ArrayList<String[]> combined = new java.util.ArrayList<>();
                        combined.addAll(intlRss);
                        if (combined.size() < 4) combined.addAll(domRss);
                        for (int ri = 0; ri < combined.size() && cCnt < 8; ri++) {
                            String[] e = combined.get(ri);
                            if (cCnt == 0) cricketTitle = e[4];
                            if (cCnt > 0) cArr.append(",");
                            cArr.append("{\"t1\":\"").append(jsonEsc(e[0]))
                                .append("\",\"s1\":\"").append(jsonEsc(e[1]))
                                .append("\",\"t2\":\"").append(jsonEsc(e[2]))
                                .append("\",\"s2\":\"").append(jsonEsc(e[3]))
                                .append("\",\"st\":\"Live Scorecard · Tap for details\"")
                                .append(",\"url\":\"https://www.sportskeeda.com/cricket\"")
                                .append(",\"hdr\":\"").append(jsonEsc(e[0] + " vs " + e[2]))
                                .append("\",\"pill\":\"Live\",\"l1\":\"").append(jsonEsc(getCricketTeamFlagUrl(e[0]))).append("\",\"l2\":\"").append(jsonEsc(getCricketTeamFlagUrl(e[2]))).append("\"}");
                            cCnt++;
                        }
                    } catch (Throwable ignored) {}
                }
                cArr.append("]");

                String[] cProf = getActiveCountryProfile();
                String cc = cProf[0];
                boolean isIndia = "IN".equals(cc);
                java.util.Calendar cal = java.util.Calendar.getInstance();
                int month1 = cal.get(java.util.Calendar.MONTH) + 1;
                int day1   = cal.get(java.util.Calendar.DAY_OF_MONTH);
                String festTitle = "";
                String festSub   = "";
                if (isIndia) {
                    String[] indFest = getIndianFestivalToday(month1, day1);
                    festTitle = indFest[0];
                    festSub   = indFest[1];
                } else {
                    festTitle = "International Day";
                    festSub   = cProf[1] + " \u00B7 Holidays & Observances";
                    if (!"GLOBAL".equals(cc)) {
                        try {
                            int yr = cal.get(java.util.Calendar.YEAR);
                            String holJson = httpGetText("https://date.nager.at/api/v3/PublicHolidays/" + yr + "/" + cc, 4000);
                            if (holJson != null && holJson.startsWith("[")) {
                                String todayIso = String.format(java.util.Locale.US, "%04d-%02d-%02d", yr, month1, day1);
                                org.json.JSONArray ha = new org.json.JSONArray(holJson);
                                for (int hi = 0; hi < ha.length(); hi++) {
                                    org.json.JSONObject ho = ha.optJSONObject(hi);
                                    if (ho != null && todayIso.equals(ho.optString("date", ""))) {
                                        festTitle = ho.optString("name", festTitle);
                                        festSub   = cProf[1] + " \u00B7 Public Holiday";
                                        break;
                                    }
                                }
                                if ("International Day".equals(festTitle)) {
                                    for (int hi = 0; hi < ha.length(); hi++) {
                                        org.json.JSONObject ho = ha.optJSONObject(hi);
                                        if (ho != null && ho.optString("date", "").compareTo(todayIso) >= 0) {
                                            festTitle = ho.optString("name", festTitle);
                                            festSub   = "Next (" + ho.optString("date", "") + ") \u00B7 " + cProf[1];
                                            break;
                                        }
                                    }
                                }
                            }
                        } catch (Throwable ignored) {}
                    }
                    if ("International Day".equals(festTitle)) {
                        festTitle = new java.text.SimpleDateFormat("MMMM d", java.util.Locale.US).format(new java.util.Date()) + " Observances";
                        festSub   = "Global Calendar \u00B7 Special Days";
                    }
                }

                // On This Day: Hindi for India, English for Global & other countries
                String thisDayYear = "";
                String thisDayText = "";
                if (isIndia) {
                    thisDayYear = String.valueOf(day1) + " " + getHindiMonthName(month1);
                    thisDayText = "\u0906\u091C \u0915\u0947 \u0926\u093F\u0928 \u0915\u0940 \u092A\u094D\u0930\u092E\u0941\u0916 \u0910\u0924\u093F\u0939\u093E\u0938\u093F\u0915 \u0918\u091F\u0928\u093E\u090F\u0901";
                    try {
                        String pageTitle = java.net.URLEncoder.encode(day1 + "_" + getHindiMonthName(month1), "UTF-8");
                        String hiApi = "https://hi.wikipedia.org/w/api.php?action=parse&page=" + pageTitle + "&prop=wikitext&section=1&format=json";
                        String hiJson = httpGetText(hiApi, 5000);
                        Matcher wm = Pattern.compile("\\*\\s*\\[?\\[?(\\d{4})\\]?\\]?\\s*[-\u2013:]\\s*([^\\\\n]{12,140})").matcher(hiJson);
                        if (wm.find()) {
                            thisDayYear = wm.group(1).trim();
                            String cleaned = wm.group(2)
                                .replaceAll("\\[\\[[^|\\]]+\\|([^\\]]+)\\]\\]", "$1")
                                .replaceAll("\\[\\[([^\\]]+)\\]\\]", "$1")
                                .replaceAll("''+", "")
                                .replace("\\\"", "\"").trim();
                            if (cleaned.length() > 54) cleaned = cleaned.substring(0, 52).trim() + "\u2026";
                            if (cleaned.length() >= 8) thisDayText = cleaned;
                        }
                    } catch (Throwable ignored) {}
                } else {
                    thisDayYear = new java.text.SimpleDateFormat("d MMM", java.util.Locale.US).format(new java.util.Date());
                    thisDayText = "Notable events on this day in history";
                    try {
                        String mmStr = String.format(java.util.Locale.US, "%02d", month1);
                        String ddStr = String.format(java.util.Locale.US, "%02d", day1);
                        String enJson = httpGetText("https://en.wikipedia.org/api/rest_v1/feed/onthisday/events/" + mmStr + "/" + ddStr, 5000);
                        if (enJson != null && enJson.contains("\"events\"")) {
                            org.json.JSONArray evs = new org.json.JSONObject(enJson).optJSONArray("events");
                            if (evs != null && evs.length() > 0) {
                                org.json.JSONObject ev0 = evs.optJSONObject(0);
                                if (ev0 != null) {
                                    int y0 = ev0.optInt("year", 0);
                                    String t0 = ev0.optString("text", "").trim();
                                    if (y0 > 0) thisDayYear = String.valueOf(y0);
                                    if (t0.length() > 56) t0 = t0.substring(0, 54).trim() + "\u2026";
                                    if (!t0.isEmpty()) thisDayText = t0;
                                }
                            }
                        }
                    } catch (Throwable ignored) {}
                }

                // Silver & Gold in Country Currency (Dollars for Global & US!)
                double goldUsdOz = fetchYahooPrice("GC=F");
                double silverUsdOz = fetchYahooPrice("SI=F");
                String gold10g = "";
                String silver1kg = "";
                if (isIndia) {
                    double usdInr = fetchYahooPrice("INR=X");
                    if (usdInr <= 0) usdInr = 84.5;
                    if (goldUsdOz > 0) gold10g = "24K Gold \u00B7 \u20B9" + String.format(java.util.Locale.US, "%,d", Math.round((goldUsdOz / 31.1035) * 10.0 * usdInr * 1.09)) + "/10g";
                    if (silverUsdOz > 0) silver1kg = "Silver \u00B7 \u20B9" + String.format(java.util.Locale.US, "%,d", Math.round((silverUsdOz / 31.1035) * 1000.0 * usdInr * 1.09)) + "/kg";
                } else if ("GLOBAL".equals(cc) || "US".equals(cc)) {
                    if (goldUsdOz > 0) gold10g = "Gold \u00B7 $" + String.format(java.util.Locale.US, "%,.0f", goldUsdOz) + "/oz";
                    if (silverUsdOz > 0) silver1kg = "Silver \u00B7 $" + String.format(java.util.Locale.US, "%,.2f", silverUsdOz) + "/oz";
                } else {
                    String curSym = "$";
                    String fxPair = "";
                    if ("GB".equals(cc)) { curSym = "\u00A3"; fxPair = "GBP=X"; }
                    else if ("AU".equals(cc)) { curSym = "A$"; fxPair = "AUD=X"; }
                    else if ("CA".equals(cc)) { curSym = "C$"; fxPair = "CAD=X"; }
                    else if ("AE".equals(cc)) { curSym = "AED "; fxPair = "AED=X"; }
                    else if ("SG".equals(cc)) { curSym = "S$"; fxPair = "SGD=X"; }
                    else if ("PK".equals(cc)) { curSym = "Rs "; fxPair = "PKR=X"; }
                    else if ("BD".equals(cc)) { curSym = "\u09F3"; fxPair = "BDT=X"; }
                    else if ("NP".equals(cc)) { curSym = "NPR "; fxPair = "NPR=X"; }
                    else if ("LK".equals(cc)) { curSym = "LKR "; fxPair = "LKR=X"; }
                    double fx = !fxPair.isEmpty() ? fetchYahooPrice(fxPair) : 1.0;
                    if (fx <= 0) fx = 1.0;
                    if (goldUsdOz > 0) gold10g = "Gold \u00B7 " + curSym + String.format(java.util.Locale.US, "%,.0f", goldUsdOz * fx) + "/oz";
                    if (silverUsdOz > 0) silver1kg = "Silver \u00B7 " + curSym + String.format(java.util.Locale.US, "%,.2f", silverUsdOz * fx) + "/oz";
                }

                final String outJson = "{"
                    + "\"cricketTitle\":\"" + jsonEsc(cricketTitle) + "\","
                    + "\"cricketSub\":\"" + jsonEsc(cricketSub) + "\","
                    + "\"cricketUrl\":\"" + jsonEsc(cricketUrl) + "\","
                    + "\"cricketMatches\":" + cArr.toString() + ","
                    + "\"festTitle\":\"" + jsonEsc(festTitle) + "\","
                    + "\"festSub\":\"" + jsonEsc(festSub) + "\","
                    + "\"thisDayYear\":\"" + jsonEsc(thisDayYear) + "\","
                    + "\"thisDayText\":\"" + jsonEsc(thisDayText) + "\","
                    + "\"gold10g\":\"" + jsonEsc(gold10g) + "\","
                    + "\"silver1kg\":\"" + jsonEsc(silver1kg) + "\""
                    + "}";
                try {
                    getSharedPreferences("smart_native_cache", MODE_PRIVATE).edit().putString("yourday_json", outJson).apply();
                } catch (Throwable ignored) {}
                runOnUiThread(() -> {
                    updateNativeHomeYourDay(outJson);
                    // v85: Native Home Your Day already updated above
                    markCountryTaskDone();
                });
            });
        }



        @JavascriptInterface
        public void fetchTrendingGallery() {
            if (suggestionExecutor == null) return;
            suggestionExecutor.execute(() -> {
                // 1. Fetch Country/Global-Aware Photo Galleries (MovieTalkies for South Asia, International Entertainment for Global/Other)
                StringBuilder galArr = new StringBuilder("[");
                int galCount = 0;
                String[] cProfGal = getActiveCountryProfile();
                boolean southAsiaGal = "IN".equals(cProfGal[0]) || "PK".equals(cProfGal[0]) || "BD".equals(cProfGal[0]) || "NP".equals(cProfGal[0]) || "LK".equals(cProfGal[0]);
                try {
                    if (southAsiaGal) {
                        String listHtml = httpGetText("https://www.movietalkies.com/photo-gallery", 6500);
                        Matcher lm = Pattern.compile("href=[\"']((?:https?://(?:www\\.)?movietalkies\\.com)?/photo-gallery/[a-z0-9-]+-\\d+)[\"']", Pattern.CASE_INSENSITIVE).matcher(listHtml);
                        java.util.LinkedHashSet<String> urls = new java.util.LinkedHashSet<>();
                        while (lm.find() && urls.size() < 6) {
                            String u = lm.group(1).trim();
                            if (u.startsWith("/")) u = "https://www.movietalkies.com" + u;
                            urls.add(u);
                        }
                        java.util.HashSet<String> seenImgs = new java.util.HashSet<>();
                        for (String gu : urls) {
                            try {
                                String pageHtml = httpGetText(gu, 5000);
                                String img = extractSingleGalleryPhoto(pageHtml);
                                if (!img.isEmpty() && seenImgs.add(img)) {
                                    if (galCount > 0) galArr.append(",");
                                    galArr.append("{\"url\":\"").append(jsonEsc(gu)).append("\",\"img\":\"").append(jsonEsc(img)).append("\"}");
                                    galCount++;
                                }
                            } catch (Throwable ignored) {}
                        }
                    } else {
                        java.util.ArrayList<String[]> entItems = parseRssWithPhotos("https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml", "Entertainment", 6);
                        for (String[] ei : entItems) {
                            if (ei.length > 3 && !ei[3].isEmpty()) {
                                if (galCount > 0) galArr.append(",");
                                galArr.append("{\"url\":\"").append(jsonEsc(ei[2])).append("\",\"img\":\"").append(jsonEsc(ei[3])).append("\"}");
                                galCount++;
                            }
                        }
                    }
                } catch (Throwable ignored) {}
                galArr.append("]");

                // 2. Fetch live YouTube RSS thumbnails per active country
                String[] cProf = getActiveCountryProfile();
                StringBuilder plArr = fetchYtFeedThumbs("https://www.youtube.com/feeds/videos.xml?channel_id=" + cProf[14], 5, false);
                StringBuilder mvArr = fetchYtFeedThumbs("https://www.youtube.com/feeds/videos.xml?channel_id=" + cProf[15], 5, false);
                if (mvArr.length() <= 2) {
                    mvArr = fetchYtFeedThumbs("https://www.youtube.com/feeds/videos.xml?channel_id=UCP6uH_XlsxrXwZQ4DlqbqPg", 5, false);
                }

                // 3. Shorts: Curated glamorous Bollywood actress red-carpet Shorts first + live Shorts-only UUSH RSS feed (thumbnail ALWAYS matches exact Short URL!)
                StringBuilder shArr = buildMatchedShortsArray();

                // 4. Pinterest: Live Pin photos from in.pinterest.com/ideas/ & public Pinterest RSS feeds
                StringBuilder pinArr = fetchPinterestThumbs(6);

                final String outJson = "{\"galleries\":" + galArr.toString()
                    + ",\"playlists\":" + plArr.toString()
                    + ",\"movies\":" + mvArr.toString()
                    + ",\"shorts\":" + shArr.toString()
                    + ",\"pinterest\":" + pinArr.toString() + "}";
                final boolean hasLiveTrending = (galCount > 0 || plArr.length() > 4);
                runOnUiThread(() -> {
                    try {
                        if (hasLiveTrending) {
                            getSharedPreferences("smart_native_cache", MODE_PRIVATE).edit().putString("trending_json", outJson).apply();
                        }
                    } catch (Throwable ignored) {}
                    updateNativeHomeTrending(outJson);
                    markCountryTaskDone();
                });
            });
        }

        /** Picks a clean SINGLE portrait gallery photo (1/5, 2/5, 3/5) instead of MovieTalkies's 3-panel collage og:image! */
        private String extractSingleGalleryPhoto(String html) {
            if (html == null || html.isEmpty()) return "";
            String ogImg = extractMetaImage(html);
            // Look for individual MovieTalkies gallery slide photos (wp-content/uploads or media/images) skipping og:image collage
            Matcher im = Pattern.compile("(?:data-src|data-lazy-src|src)=[\"'](https?://[^\"']+\\.(?:jpg|jpeg|webp|png)(?:\\?[^\"']*)?)[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
            java.util.ArrayList<String> cands = new java.util.ArrayList<>();
            while (im.find() && cands.size() < 8) {
                String u = im.group(1).trim();
                String low = u.toLowerCase(java.util.Locale.US);
                if (u.equals(ogImg)) continue;
                if (low.contains("logo") || low.contains("icon") || low.contains("avatar") || low.contains("favicon")
                    || low.contains("placeholder") || low.contains("pixel") || low.contains("ads") || low.contains("banner")
                    || low.contains("150x150") || low.contains("100x100") || low.contains("collage")) continue;
                if (low.contains("movietalkies") || low.contains("cloudfront") || low.contains("akamaized") || low.contains("uploads") || low.contains("gallery")) {
                    if (!cands.contains(u)) cands.add(u);
                }
            }
            if (!cands.isEmpty()) {
                // Prefer the 2nd or 3rd slide if available (like JioSphere's close-up portrait!)
                return cands.get(Math.min(1, cands.size() - 1));
            }
            return ogImg;
        }

        private String extractMetaImage(String html) {
            if (html == null || html.isEmpty()) return "";
            Matcher m1 = Pattern.compile("<meta[^>]+property=[\"']og:image[\"'][^>]+content=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
            if (m1.find()) return m1.group(1).trim();
            Matcher m2 = Pattern.compile("<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+property=[\"']og:image[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
            if (m2.find()) return m2.group(1).trim();
            Matcher m3 = Pattern.compile("<meta[^>]+name=[\"']twitter:image[\"'][^>]+content=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
            if (m3.find()) return m3.group(1).trim();
            return "";
        }

        private StringBuilder buildMatchedShortsArray() {
            // Round-robin live Shorts from user's favorite channels + Bollywood Glamour & News Shorts
            String[] cProf = getActiveCountryProfile();
            String[] creatorFeeds = "IN".equals(cProf[0]) ? new String[]{
                "https://www.youtube.com/feeds/videos.xml?playlist_id=UUSHbFfulMFypw9oJ4PqAH2USw", // Anu Rangili (@AnuRangili)
                "https://www.youtube.com/feeds/videos.xml?playlist_id=UUSHOQmJtNxOWUMQ5f8U8NOAyA", // Nora Fatehi (@NoraFatehi)
                "https://www.youtube.com/feeds/videos.xml?playlist_id=UUSHnytMcs0G0vBi71YH3HCM5g", // Uorfi (@TheUorfi)
                "https://www.youtube.com/feeds/videos.xml?playlist_id=UUSH9rOGbnTmlFcxFp17zyGysQ"  // Shetty Brothers (@SHETTYBROTHERS)
            } : new String[]{
                "https://www.youtube.com/feeds/videos.xml?playlist_id=" + cProf[16],
                "https://www.youtube.com/feeds/videos.xml?playlist_id=" + cProf[17]
            };
            java.util.ArrayList<java.util.ArrayList<String>> buckets = new java.util.ArrayList<>();
            for (String feed : creatorFeeds) {
                java.util.ArrayList<String> list = new java.util.ArrayList<>();
                try {
                    String xml = httpGetText(feed, 4500);
                    Matcher vm = Pattern.compile("<yt:videoId>([^<]+)</yt:videoId>", Pattern.CASE_INSENSITIVE).matcher(xml);
                    while (vm.find() && list.size() < 3) {
                        String vid = vm.group(1).trim();
                        if (!vid.isEmpty() && !list.contains(vid)) list.add(vid);
                    }
                } catch (Throwable ignored) {}
                if (!list.isEmpty()) buckets.add(list);
            }
            // Also include Bollywood Glamour & News Shorts feeds
            java.util.ArrayList<String> extraVids = new java.util.ArrayList<>();
            String[] extraFeeds = new String[]{
                "https://www.youtube.com/feeds/videos.xml?playlist_id=UUSHFFbwnve3yF62-tVXkTyHqg",
                "https://www.youtube.com/feeds/videos.xml?playlist_id=UUSH-HEBjd4vEvhDfPMzvt76Eg"
            };
            for (String feed : extraFeeds) {
                try {
                    String xml = httpGetText(feed, 4000);
                    Matcher vm = Pattern.compile("<yt:videoId>([^<]+)</yt:videoId>", Pattern.CASE_INSENSITIVE).matcher(xml);
                    int got = 0;
                    while (vm.find() && got < 2) {
                        String vid = vm.group(1).trim();
                        if (!vid.isEmpty() && !extraVids.contains(vid)) { extraVids.add(vid); got++; }
                    }
                } catch (Throwable ignored) {}
            }
            if (!extraVids.isEmpty()) buckets.add(extraVids);

            java.util.LinkedHashSet<String> vids = new java.util.LinkedHashSet<>();
            for (int r = 0; r < 4 && vids.size() < 16; r++) {
                for (java.util.ArrayList<String> b : buckets) {
                    if (r < b.size() && vids.size() < 16) vids.add(b.get(r));
                }
            }
            // Curated fallback IDs if network is offline
            String[] curatedGlam = new String[]{ "cJ5RycDGAJY", "5X60xmwKCRs", "scnX6ha3sVU", "YYm1RWm7mPg", "jYXZPpvEaa4" };
            for (String cid : curatedGlam) {
                if (vids.size() < 16) vids.add(cid);
            }
            StringBuilder arr = new StringBuilder("[");
            int cnt = 0;
            for (String vid : vids) {
                String thumb = "https://i.ytimg.com/vi/" + vid + "/oardefault.jpg";
                String link  = "https://m.youtube.com/shorts/" + vid;
                if (cnt > 0) arr.append(",");
                arr.append("{\"url\":\"").append(jsonEsc(link)).append("\",\"img\":\"").append(jsonEsc(thumb)).append("\"}");
                cnt++;
            }
            arr.append("]");
            return arr;
        }

        private StringBuilder fetchPinterestThumbs(int maxItems) {
            java.util.LinkedHashSet<String> imgs = new java.util.LinkedHashSet<>();
            String[] pinSources = new String[]{
                "https://in.pinterest.com/ideas/",
                "https://www.pinterest.com/pinterest/feed.rss",
                "https://www.pinterest.com/voguerunway/feed.rss"
            };
            Pattern pinPat = Pattern.compile("https://i\\.pinimg\\.com/(?:474x|564x|736x|236x)/[a-zA-Z0-9/_-]+\\.(?:jpg|jpeg|webp|png)", Pattern.CASE_INSENSITIVE);
            for (String src : pinSources) {
                if (imgs.size() >= maxItems) break;
                try {
                    String body = httpGetText(src, 5500);
                    Matcher pm = pinPat.matcher(body);
                    while (pm.find() && imgs.size() < maxItems) {
                        String u = pm.group(0).replace("/236x/", "/736x/").replace("/474x/", "/736x/");
                        imgs.add(u);
                    }
                } catch (Throwable ignored) {}
            }
            StringBuilder arr = new StringBuilder("[");
            int cnt = 0;
            for (String img : imgs) {
                if (cnt > 0) arr.append(",");
                arr.append("{\"url\":\"https://in.pinterest.com/ideas/\",\"img\":\"").append(jsonEsc(img)).append("\"}");
                cnt++;
            }
            arr.append("]");
            return arr;
        }

        private StringBuilder fetchYtFeedThumbs(String feedUrl, int maxItems, boolean asShorts) {
            StringBuilder arr = new StringBuilder("[");
            int cnt = 0;
            try {
                String xml = httpGetText(feedUrl, 5500);
                Matcher em = Pattern.compile("<entry>(.*?)</entry>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE).matcher(xml);
                while (em.find() && cnt < maxItems) {
                    String entry = em.group(1);
                    Matcher vm = Pattern.compile("<yt:videoId>([^<]+)</yt:videoId>", Pattern.CASE_INSENSITIVE).matcher(entry);
                    if (!vm.find()) continue;
                    String vid = vm.group(1).trim();
                    if (vid.isEmpty()) continue;
                    Matcher tm = Pattern.compile("<title>([^<]+)</title>", Pattern.CASE_INSENSITIVE).matcher(entry);
                    String title = tm.find() ? tm.group(1).replace("&amp;", "&").replace("&#39;", "'").replace("&quot;", "\"").trim() : "Watch on YouTube";
                    String thumb = "https://i.ytimg.com/vi/" + vid + "/maxresdefault.jpg";
                    String link = (asShorts ? "https://m.youtube.com/shorts/" : "https://m.youtube.com/watch?v=") + vid;
                    if (cnt > 0) arr.append(",");
                    arr.append("{\"url\":\"").append(jsonEsc(link)).append("\",\"img\":\"").append(jsonEsc(thumb)).append("\",\"title\":\"").append(jsonEsc(title)).append("\"}");
                    cnt++;
                }
            } catch (Throwable ignored) {}
            arr.append("]");
            return arr;
        }
    }

    // =========================================================================
    // SMART BROWSER v86: CHROME HOME, ZAPPER BAR, PRESS & HOLD, PASSWORD MANAGER
    // =========================================================================

    private void applyHomeLayoutVisibility() {
        boolean chrome = isChromeHomeLayout();
        if (nhChromeSection != null) nhChromeSection.setVisibility(chrome ? View.VISIBLE : View.GONE);
        if (nhSmartHeaderPill != null) nhSmartHeaderPill.setVisibility(chrome ? View.GONE : View.VISIBLE);
        if (nhSmartQpCard != null) nhSmartQpCard.setVisibility(chrome ? View.GONE : View.VISIBLE);
        if (nhSmartPillHsv != null) nhSmartPillHsv.setVisibility(chrome ? View.GONE : View.VISIBLE);
        if (chrome) {
            updateChromeHomeLogoText();
            rebuildChromeQuickShortcutsRow();
        }
    }

    private void updateChromeHomeLogoText() {
        if (nhChromeLogoTv == null) return;
        String eng = smartState != null && smartState.engine != null ? smartState.engine.toLowerCase(java.util.Locale.US) : "google";
        boolean dark = nativeWpEffectiveDark;
        if ("google".equals(eng)) {
            android.text.SpannableString ss = new android.text.SpannableString("Google");
            int[] cols = dark
                ? new int[]{ Color.parseColor("#8AB4F8"), Color.parseColor("#F28B82"), Color.parseColor("#FDD663"), Color.parseColor("#8AB4F8"), Color.parseColor("#81C995"), Color.parseColor("#F28B82") }
                : new int[]{ Color.parseColor("#4285F4"), Color.parseColor("#EA4335"), Color.parseColor("#FBBC05"), Color.parseColor("#4285F4"), Color.parseColor("#34A853"), Color.parseColor("#EA4335") };
            for (int i = 0; i < cols.length && i < ss.length(); i++) {
                ss.setSpan(new android.text.style.ForegroundColorSpan(cols[i]), i, i + 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            nhChromeLogoTv.setText(ss);
        } else {
            String label = "bing".equals(eng) ? "Bing"
                : ("ddg".equals(eng) || "duckduckgo".equals(eng)) ? "DuckDuckGo"
                : "brave".equals(eng) ? "Brave"
                : "yahoo".equals(eng) ? "Yahoo"
                : "ecosia".equals(eng) ? "Ecosia"
                : "Smart Search";
            nhChromeLogoTv.setText(label);
            nhChromeLogoTv.setTextColor(dark ? Color.parseColor("#E3E3E3") : Color.parseColor("#1F1F1F"));
        }
    }

    private android.widget.LinearLayout buildChromeHomeSection() {
        android.widget.LinearLayout root = new android.widget.LinearLayout(this);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        root.setVisibility(isChromeHomeLayout() ? View.VISIBLE : View.GONE);

        // Top minimal utility row (Shield badge + Theme toggle)
        android.widget.LinearLayout topUtil = new android.widget.LinearLayout(this);
        topUtil.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        topUtil.setGravity(android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL);
        FrameLayout cThemeBtn = makeIconBox("contrast_half", Color.parseColor("#5F6368"), Color.TRANSPARENT, 36, 17, 99);
        cThemeBtn.setTag("nhChromeCircle");
        if (cThemeBtn.getChildCount() > 0) cThemeBtn.getChildAt(0).setTag("nhIconInk");
        cThemeBtn.setOnClickListener(v -> {
            String nextMode = nativeToolbarDark ? "light" : "dark";
            emitSheetAction("setThemeMode", nextMode);
        });
        topUtil.addView(cThemeBtn, new android.widget.LinearLayout.LayoutParams(dpToPx(36), dpToPx(36)));
        android.widget.LinearLayout.LayoutParams tuLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tuLp.bottomMargin = dpToPx(18);
        root.addView(topUtil, tuLp);

        // Centered Chrome-style Search Engine Logo
        nhChromeLogoTv = new TextView(this);
        nhChromeLogoTv.setTextSize(38f);
        nhChromeLogoTv.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));
        nhChromeLogoTv.setGravity(android.view.Gravity.CENTER);
        if (Build.VERSION.SDK_INT >= 21) nhChromeLogoTv.setLetterSpacing(-0.03f);
        updateChromeHomeLogoText();
        nhChromeLogoTv.setOnClickListener(v -> openNativeSearchEngineDialog());
        android.widget.LinearLayout.LayoutParams logoLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        logoLp.bottomMargin = dpToPx(20);
        root.addView(nhChromeLogoTv, logoLp);

        // Rounded Pill Search Bar (Search icon + prompt + Voice mic)
        android.widget.LinearLayout searchPill = new android.widget.LinearLayout(this);
        searchPill.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        searchPill.setGravity(android.view.Gravity.CENTER_VERTICAL);
        searchPill.setTag("nhChromeSearchBar");
        searchPill.setPadding(dpToPx(16), dpToPx(13), dpToPx(12), dpToPx(13));
        if (Build.VERSION.SDK_INT >= 21) searchPill.setElevation(dpToPx(2));

        NativeLineIconView sIco = new NativeLineIconView(this, "search", Color.parseColor("#5F6368"), 1.8f);
        sIco.setTag("nhIconInk2");
        android.widget.LinearLayout.LayoutParams siLp = new android.widget.LinearLayout.LayoutParams(dpToPx(19), dpToPx(19));
        siLp.rightMargin = dpToPx(12);
        searchPill.addView(sIco, siLp);

        TextView sHint = new TextView(this);
        sHint.setText("Search or type URL");
        sHint.setTextSize(15f);
        sHint.setTag("nhInk2");
        searchPill.addView(sHint, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout micBtn = makeIconBox("mic", Color.parseColor("#5F6368"), Color.TRANSPARENT, 34, 18, 99);
        if (micBtn.getChildCount() > 0) micBtn.getChildAt(0).setTag("nhIconInk");
        micBtn.setOnClickListener(v -> new LumenBridge().startVoiceSearch());
        searchPill.addView(micBtn, new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(34)));

        searchPill.setOnClickListener(v -> {
            if (nativeDockInput != null) {
                nativeDockInput.requestFocus();
                android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(nativeDockInput, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            }
        });
        android.widget.LinearLayout.LayoutParams spLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spLp.bottomMargin = dpToPx(14);
        root.addView(searchPill, spLp);

        // Quick Action Row right below Search Bar (AI Assistant & Incognito)
        android.widget.LinearLayout qaRow = new android.widget.LinearLayout(this);
        qaRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        qaRow.setGravity(android.view.Gravity.CENTER);
        String[][] qaDefs = new String[][]{
            {"sparkle",       "#8B5CF6", "AI Assistant", "ai"},
            {"incognito_hat", "#6366F1", "Incognito",    "inc"}
        };
        for (int i = 0; i < qaDefs.length; i++) {
            final String qAct = qaDefs[i][3];
            android.widget.LinearLayout btn = new android.widget.LinearLayout(this);
            btn.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            btn.setGravity(android.view.Gravity.CENTER);
            btn.setTag("nhPill");
            btn.setPadding(dpToPx(16), dpToPx(9), dpToPx(16), dpToPx(9));
            NativeLineIconView qi = new NativeLineIconView(this, qaDefs[i][0], Color.parseColor(qaDefs[i][1]), 1.7f);
            android.widget.LinearLayout.LayoutParams qiLp = new android.widget.LinearLayout.LayoutParams(dpToPx(16), dpToPx(16));
            qiLp.rightMargin = dpToPx(7);
            btn.addView(qi, qiLp);
            TextView qt = new TextView(this);
            qt.setText(qaDefs[i][2]);
            qt.setTextSize(12.8f);
            qt.setTypeface(null, android.graphics.Typeface.BOLD);
            qt.setTag("nhInk1");
            btn.addView(qt);
            btn.setOnClickListener(v -> {
                if ("ai".equals(qAct)) openNativeAiChatDialog();
                else emitMenuAction("mIncognito", 0);
            });
            android.widget.LinearLayout.LayoutParams bLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) bLp.leftMargin = dpToPx(10);
            qaRow.addView(btn, bLp);
        }
        android.widget.LinearLayout.LayoutParams qaLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qaLp.bottomMargin = dpToPx(18);
        root.addView(qaRow, qaLp);

        // Clean 1-Row Circular Quick Shortcuts
        android.widget.HorizontalScrollView scHsv = new android.widget.HorizontalScrollView(this);
        scHsv.setHorizontalScrollBarEnabled(false);
        nhChromeQpRow = new android.widget.LinearLayout(this);
        nhChromeQpRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        nhChromeQpRow.setPadding(dpToPx(2), dpToPx(2), dpToPx(2), dpToPx(4));
        scHsv.addView(nhChromeQpRow);
        root.addView(scHsv, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        rebuildChromeQuickShortcutsRow();

        return root;
    }

    private void rebuildChromeQuickShortcutsRow() {
        if (nhChromeQpRow == null) return;
        nhChromeQpRow.removeAllViews();
        boolean dark = nativeWpEffectiveDark;
        int ink1 = isAndroidUiStyle()
            ? (dark ? Color.parseColor("#E3E3E3") : Color.parseColor("#1F1F1F"))
            : (dark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A"));
        java.util.ArrayList<String[]> qPages = getUserQuickPages();
        int maxShow = Math.min(qPages.size(), 8);
        for (int i = 0; i < maxShow; i++) {
            final String brandKey = qPages.get(i)[0];
            final String label = qPages.get(i)[1];
            final String url = qPages.get(i)[2];
            android.widget.LinearLayout item = new android.widget.LinearLayout(this);
            item.setOrientation(android.widget.LinearLayout.VERTICAL);
            item.setGravity(android.view.Gravity.CENTER_HORIZONTAL);

            FrameLayout circle = new FrameLayout(this);
            circle.setTag("nhChromeCircle");
            circle.setBackground(makeRoundBg(nativeWpPillBgColor, 99, nativeWpBorderColor, 1));
            if (brandKey != null && !brandKey.isEmpty()) {
                NativeBrandLogoView logo = new NativeBrandLogoView(this, brandKey);
                FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(dpToPx(26), dpToPx(26));
                llp.gravity = android.view.Gravity.CENTER;
                circle.addView(logo, llp);
            } else {
                TextView mono = new TextView(this);
                mono.setText(label.length() > 0 ? label.substring(0, 1).toUpperCase(java.util.Locale.US) : "W");
                mono.setTextColor(nativeWpAccentColor); mono.setTextSize(17f); mono.setTypeface(null, android.graphics.Typeface.BOLD);
                mono.setGravity(android.view.Gravity.CENTER);
                circle.addView(mono, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                android.widget.ImageView favIv = new android.widget.ImageView(this);
                favIv.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                favIv.setVisibility(View.GONE);
                FrameLayout.LayoutParams fLp = new FrameLayout.LayoutParams(dpToPx(26), dpToPx(26));
                fLp.gravity = android.view.Gravity.CENTER;
                circle.addView(favIv, fLp);
                try {
                    String host = Uri.parse(url).getHost();
                    if (host != null && !host.isEmpty()) {
                        loadImageAsync("https://www.google.com/s2/favicons?domain=" + host + "&sz=128", favIv);
                    }
                } catch (Throwable ignored) {}
            }
            item.addView(circle, new android.widget.LinearLayout.LayoutParams(dpToPx(50), dpToPx(50)));

            TextView lbl = new TextView(this);
            lbl.setText(label);
            lbl.setTextSize(11.2f);
            lbl.setTextColor(ink1);
            lbl.setTag("nhInk1");
            lbl.setGravity(android.view.Gravity.CENTER);
            lbl.setSingleLine(true);
            lbl.setEllipsize(android.text.TextUtils.TruncateAt.END);
            lbl.setPadding(0, dpToPx(6), 0, 0);
            item.addView(lbl);

            item.setOnClickListener(v -> emitToolbarAction("navigate", url));
            item.setOnLongClickListener(v -> { showQuickPageLongPressMenu(label, url); return true; });
            android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(66), ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) ilp.leftMargin = dpToPx(8);
            nhChromeQpRow.addView(item, ilp);
        }

        // '+' Add shortcut circle
        android.widget.LinearLayout addItem = new android.widget.LinearLayout(this);
        addItem.setOrientation(android.widget.LinearLayout.VERTICAL);
        addItem.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        FrameLayout addCir = makeIconBox("plus", ink1, nativeWpPillBgColor, 50, 20, 99);
        addCir.setTag("nhChromeCircle");
        if (addCir.getChildCount() > 0) addCir.getChildAt(0).setTag("nhIconInk");
        addItem.addView(addCir, new android.widget.LinearLayout.LayoutParams(dpToPx(50), dpToPx(50)));
        TextView addLbl = new TextView(this);
        addLbl.setText("Add"); addLbl.setTextSize(11.2f); addLbl.setTextColor(ink1); addLbl.setTag("nhInk1");
        addLbl.setGravity(android.view.Gravity.CENTER); addLbl.setPadding(0, dpToPx(6), 0, 0);
        addItem.addView(addLbl);
        addItem.setOnClickListener(v -> openAddQuickPageDialog(null));
        android.widget.LinearLayout.LayoutParams aLp = new android.widget.LinearLayout.LayoutParams(dpToPx(66), ViewGroup.LayoutParams.WRAP_CONTENT);
        aLp.leftMargin = dpToPx(8);
        nhChromeQpRow.addView(addItem, aLp);
    }

    /** Press & Hold popup for Home Quick Shortcuts */
    private void showQuickPageLongPressMenu(final String label, final String url) {
        try {
            String[] opts = new String[]{ "Open in New Tab", "Open in Incognito Tab", "Copy URL", "Add New Shortcut" };
            new android.app.AlertDialog.Builder(this)
                .setTitle(label != null && !label.isEmpty() ? label : url)
                .setItems(opts, (d, which) -> {
                    if (which == 0) {
                        smartState.createTab(false);
                        navigateNative(url);
                    } else if (which == 1) {
                        smartState.createTab(true);
                        navigateNative(url);
                    } else if (which == 2) {
                        android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(android.content.ClipData.newPlainText("url", url));
                        Toast.makeText(this, "Link copied", Toast.LENGTH_SHORT).show();
                    } else if (which == 3) {
                        openAddQuickPageDialog(null);
                    }
                })
                .show();
        } catch (Throwable ignored) {}
    }

    /** Press & Hold popup for Tabs button */
    private void showTabsQuickLongPressMenu() {
        try {
            String[] opts = new String[]{ "New Tab", "New Incognito Tab", "Reopen Closed Tab", "Close Current Tab" };
            new android.app.AlertDialog.Builder(this)
                .setTitle("Quick Tab Actions")
                .setItems(opts, (d, which) -> {
                    if (which == 0) emitMenuAction("mNewTab", 0);
                    else if (which == 1) emitMenuAction("mIncognito", 0);
                    else if (which == 2) emitToolbarAction("reopenClosedTab", "");
                    else if (which == 3 && smartState != null) {
                        SmartState.TabItem cur = smartState.getActiveTab();
                        handleNativeTabsAction(smartState.activeIncognito ? "closeInc" : "closeNorm", cur.id);
                    }
                })
                .show();
        } catch (Throwable ignored) {}
    }

    /** Floating Native Zapper Mode Control Bar (Undo / Reset / Done) */
    private void showNativeZapperBar(boolean show) {
        if (rootLayout == null) return;
        if (!show) {
            if (nativeZapperBar != null) nativeZapperBar.setVisibility(View.GONE);
            return;
        }
        if (nativeZapperBar == null) {
            nativeZapperBar = new android.widget.LinearLayout(this);
            nativeZapperBar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            nativeZapperBar.setGravity(android.view.Gravity.CENTER_VERTICAL);
            nativeZapperBar.setBackground(makeRoundBg(Color.parseColor("#1F1F1F"), 99, Color.parseColor("#F59E0B"), 2));
            nativeZapperBar.setPadding(dpToPx(14), dpToPx(9), dpToPx(10), dpToPx(9));
            if (Build.VERSION.SDK_INT >= 21) nativeZapperBar.setElevation(dpToPx(10));

            NativeLineIconView zIco = new NativeLineIconView(this, "bolt", Color.parseColor("#F59E0B"), 1.8f);
            android.widget.LinearLayout.LayoutParams ziLp = new android.widget.LinearLayout.LayoutParams(dpToPx(18), dpToPx(18));
            ziLp.rightMargin = dpToPx(8);
            nativeZapperBar.addView(zIco, ziLp);

            TextView zTxt = new TextView(this);
            zTxt.setText("Zapper · Tap to hide");
            zTxt.setTextColor(Color.WHITE);
            zTxt.setTextSize(12.2f);
            zTxt.setTypeface(null, android.graphics.Typeface.BOLD);
            nativeZapperBar.addView(zTxt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView undoBtn = new TextView(this);
            undoBtn.setText("Undo");
            undoBtn.setTextColor(Color.parseColor("#FDE68A"));
            undoBtn.setTextSize(12f); undoBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            undoBtn.setPadding(dpToPx(10), dpToPx(5), dpToPx(10), dpToPx(5));
            undoBtn.setOnClickListener(v -> nativeBridge.undoZapper());
            nativeZapperBar.addView(undoBtn);

            TextView resetBtn = new TextView(this);
            resetBtn.setText("Reset");
            resetBtn.setTextColor(Color.parseColor("#CBD5E1"));
            resetBtn.setTextSize(12f); resetBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            resetBtn.setPadding(dpToPx(8), dpToPx(5), dpToPx(10), dpToPx(5));
            resetBtn.setOnClickListener(v -> nativeBridge.resetZapper());
            nativeZapperBar.addView(resetBtn);

            TextView doneBtn = new TextView(this);
            doneBtn.setText("Done");
            doneBtn.setTextColor(Color.BLACK);
            doneBtn.setTextSize(12f); doneBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            doneBtn.setBackground(makeRoundBg(Color.parseColor("#F59E0B"), 99, 0, 0));
            doneBtn.setPadding(dpToPx(12), dpToPx(5), dpToPx(12), dpToPx(5));
            doneBtn.setOnClickListener(v -> {
                if (smartState != null) smartState.zapperEnabled = false;
                nativeBridge.setZapper(false);
                showNativeZapperBar(false);
            });
            nativeZapperBar.addView(doneBtn);

            FrameLayout.LayoutParams zLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            zLp.gravity = android.view.Gravity.TOP;
            zLp.topMargin = (statusInsetPx > 0 ? statusInsetPx : dpToPx(34)) + dpToPx(64);
            zLp.leftMargin = dpToPx(14);
            zLp.rightMargin = dpToPx(14);
            rootLayout.addView(nativeZapperBar, zLp);
        }
        nativeZapperBar.setVisibility(View.VISIBLE);
        nativeZapperBar.bringToFront();
    }

    /** Inject Password Manager form capture hook on non-incognito webpages */
    private void injectPasswordManagerHook(WebView wv, String url) {
        if (wv == null || smartState == null || smartState.activeIncognito) return;
        if (url == null || (!url.startsWith("http://") && !url.startsWith("https://"))) return;
        String js =
            "(function(){try{" +
            "if(window.__smartPwHooked)return;window.__smartPwHooked=1;" +
            "function capture(form){" +
            "  var root=form||document;" +
            "  var pw=root.querySelector('input[type=\"password\"]');" +
            "  if(!pw||!pw.value||pw.value.length<2)return;" +
            "  var u=root.querySelector('input[type=\"email\"],input[name*=\"user\" i],input[name*=\"mail\" i],input[name*=\"login\" i],input[type=\"text\"]');" +
            "  var uv=u&&u.value?u.value.trim():'';" +
            "  if(window.SmartErr&&window.SmartErr.onCredentialsCaptured){" +
            "    window.SmartErr.onCredentialsCaptured(location.hostname||'',uv,pw.value);" +
            "  }" +
            "}" +
            "document.addEventListener('submit',function(e){capture(e.target);},true);" +
            "document.addEventListener('click',function(e){" +
            "  var b=e.target&&e.target.closest?e.target.closest('button,[type=\"submit\"]'):null;" +
            "  if(b)capture(b.form||document);" +
            "},true);" +
            "}catch(e){}})();";
        wv.evaluateJavascript(js, null);
    }

    private void handleCapturedCredentials(final String host, final String user, final String pass) {
        if (smartState == null || smartState.activeIncognito) return;
        String cleanHost = smartState.normalizeHost(host);
        if (cleanHost.isEmpty() || pass == null || pass.isEmpty()) return;
        // Skip if already saved with exact same credentials
        for (SmartState.PasswordItem p : smartState.passwords) {
            if (cleanHost.equalsIgnoreCase(p.host) && (user == null ? "" : user).equalsIgnoreCase(p.username) && pass.equals(p.password)) {
                return;
            }
        }
        String key = cleanHost + "|" + user + "|" + pass.hashCode();
        if (key.equals(lastPwPromptKey)) return;
        lastPwPromptKey = key;
        try {
            new android.app.AlertDialog.Builder(this)
                .setTitle("Save Password?")
                .setMessage("Save login for " + cleanHost + (user != null && !user.isEmpty() ? ("\nAccount: " + user) : "") + " in Smart Browser Password Manager?")
                .setPositiveButton("Save", (d, w) -> {
                    smartState.saveOrUpdatePassword(cleanHost, user, pass);
                    Toast.makeText(this, "Password saved for " + cleanHost, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Not Now", null)
                .show();
        } catch (Throwable ignored) {}
    }

    private void fillCredentialsIntoWebView(WebView wv, String username, String password) {
        if (wv == null) return;
        String uEsc = (username == null ? "" : username).replace("\\", "\\\\").replace("'", "\\'");
        String pEsc = (password == null ? "" : password).replace("\\", "\\\\").replace("'", "\\'");
        String js =
            "(function(){try{" +
            "function setVal(el,v){if(!el)return;var s=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;if(s)s.call(el,v);else el.value=v;el.dispatchEvent(new Event('input',{bubbles:true}));el.dispatchEvent(new Event('change',{bubbles:true}));}" +
            "var pw=document.querySelector('input[type=\"password\"]');" +
            "var u=document.querySelector('input[type=\"email\"],input[name*=\"user\" i],input[name*=\"mail\" i],input[name*=\"login\" i],input[type=\"text\"]');" +
            "if(u&&'" + uEsc + "')setVal(u,'" + uEsc + "');" +
            "if(pw)setVal(pw,'" + pEsc + "');" +
            "}catch(e){}})();";
        wv.evaluateJavascript(js, null);
    }

    /** Full Native Password Manager Sheet */
    private void openNativePasswordManagerDialog(final boolean isDark) {
        try {
            final boolean androidUi = isAndroidUiStyle();
            final int ink1 = androidUi
                ? (isDark ? Color.parseColor("#E3E3E3") : Color.parseColor("#1F1F1F"))
                : (isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A"));
            final int ink2 = androidUi
                ? (isDark ? Color.parseColor("#9AA0A6") : Color.parseColor("#5F6368"))
                : (isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#475569"));
            final int acc = getActiveAccentColor(isDark);

            android.widget.LinearLayout[] bodyRef = new android.widget.LinearLayout[1];
            final android.app.Dialog dlg = createLiquidNativeSheet(isDark, "Password Manager", null, 0, null, "Done", false, 0.80f, bodyRef);
            android.widget.LinearLayout body = bodyRef[0];

            // Top row: Search + Add Button
            android.widget.LinearLayout topBar = new android.widget.LinearLayout(this);
            topBar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            topBar.setGravity(android.view.Gravity.CENTER_VERTICAL);

            final android.widget.EditText searchEt = new android.widget.EditText(this);
            searchEt.setHint("Search saved sites or usernames...");
            searchEt.setHintTextColor(ink2);
            searchEt.setTextColor(ink1);
            searchEt.setTextSize(13.5f);
            searchEt.setSingleLine(true);
            searchEt.setBackground(makeLiquidGlassCard(isDark, 14));
            searchEt.setPadding(dpToPx(13), dpToPx(10), dpToPx(13), dpToPx(10));
            topBar.addView(searchEt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView addBtn = new TextView(this);
            addBtn.setText("+ Add");
            addBtn.setTextColor(Color.WHITE);
            addBtn.setTextSize(12.8f);
            addBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            addBtn.setBackground(makeLiquidAccentPill(acc, acc, 99));
            addBtn.setPadding(dpToPx(14), dpToPx(10), dpToPx(14), dpToPx(10));
            addBtn.setOnClickListener(v -> {
                dlg.dismiss();
                String curHost = "";
                if (!onHomeScreen && activeContentWebView != null && activeContentWebView.getUrl() != null) {
                    curHost = smartState.extractHost(activeContentWebView.getUrl());
                }
                showAddPasswordDialog(isDark, curHost);
            });
            android.widget.LinearLayout.LayoutParams abLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            abLp.leftMargin = dpToPx(8);
            topBar.addView(addBtn, abLp);
            addSpacedRow(body, topBar);

            final android.widget.LinearLayout listWrap = new android.widget.LinearLayout(this);
            listWrap.setOrientation(android.widget.LinearLayout.VERTICAL);
            addSpacedRow(body, listWrap);

            final java.util.function.Consumer<String> renderList = (query) -> {
                listWrap.removeAllViews();
                String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.US);
                java.util.List<SmartState.PasswordItem> items = smartState != null ? smartState.passwords : new java.util.ArrayList<>();
                int shown = 0;
                for (final SmartState.PasswordItem item : items) {
                    if (!q.isEmpty() && !item.host.toLowerCase(java.util.Locale.US).contains(q) && !item.username.toLowerCase(java.util.Locale.US).contains(q)) {
                        continue;
                    }
                    shown++;
                    android.widget.LinearLayout card = new android.widget.LinearLayout(this);
                    card.setOrientation(android.widget.LinearLayout.VERTICAL);
                    card.setBackground(makeLiquidGlassCard(isDark, 16));
                    card.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));

                    TextView hostTv = new TextView(this);
                    hostTv.setText(item.host);
                    hostTv.setTextColor(ink1); hostTv.setTextSize(14f); hostTv.setTypeface(null, android.graphics.Typeface.BOLD);
                    card.addView(hostTv);

                    TextView userTv = new TextView(this);
                    userTv.setText(item.username.isEmpty() ? "(No username)" : item.username);
                    userTv.setTextColor(ink2); userTv.setTextSize(12.2f);
                    userTv.setPadding(0, dpToPx(2), 0, dpToPx(6));
                    card.addView(userTv);

                    final boolean[] revealed = new boolean[]{ false };
                    final TextView passTv = new TextView(this);
                    passTv.setText("••••••••••");
                    passTv.setTextColor(ink1); passTv.setTextSize(13f);
                    passTv.setTypeface(android.graphics.Typeface.MONOSPACE);
                    passTv.setPadding(0, 0, 0, dpToPx(8));
                    card.addView(passTv);

                    android.widget.LinearLayout actRow = new android.widget.LinearLayout(this);
                    actRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);

                    final TextView eyeBtn = new TextView(this);
                    eyeBtn.setText("Show");
                    eyeBtn.setTextColor(acc); eyeBtn.setTextSize(11.8f); eyeBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                    eyeBtn.setPadding(dpToPx(10), dpToPx(5), dpToPx(10), dpToPx(5));
                    eyeBtn.setBackground(makeRoundBg(Color.argb(isDark ? 34 : 20, Color.red(acc), Color.green(acc), Color.blue(acc)), 99, 0, 0));
                    eyeBtn.setOnClickListener(v -> {
                        revealed[0] = !revealed[0];
                        passTv.setText(revealed[0] ? item.password : "••••••••••");
                        eyeBtn.setText(revealed[0] ? "Hide" : "Show");
                    });
                    actRow.addView(eyeBtn);

                    TextView copyBtn = new TextView(this);
                    copyBtn.setText("Copy");
                    copyBtn.setTextColor(ink1); copyBtn.setTextSize(11.8f); copyBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                    copyBtn.setPadding(dpToPx(10), dpToPx(5), dpToPx(10), dpToPx(5));
                    copyBtn.setBackground(makeRoundBg(isDark ? Color.argb(30, 255, 255, 255) : Color.parseColor("#E8ECF2"), 99, 0, 0));
                    copyBtn.setOnClickListener(v -> {
                        android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(android.content.ClipData.newPlainText("password", item.password));
                        Toast.makeText(this, "Password copied", Toast.LENGTH_SHORT).show();
                    });
                    android.widget.LinearLayout.LayoutParams cLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    cLp.leftMargin = dpToPx(6);
                    actRow.addView(copyBtn, cLp);

                    if (!onHomeScreen && activeContentWebView != null) {
                        TextView fillBtn = new TextView(this);
                        fillBtn.setText("Auto-Fill");
                        fillBtn.setTextColor(Color.WHITE); fillBtn.setTextSize(11.8f); fillBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                        fillBtn.setPadding(dpToPx(10), dpToPx(5), dpToPx(10), dpToPx(5));
                        fillBtn.setBackground(makeRoundBg(Color.parseColor("#10B981"), 99, 0, 0));
                        fillBtn.setOnClickListener(v -> {
                            fillCredentialsIntoWebView(activeContentWebView, item.username, item.password);
                            dlg.dismiss();
                            Toast.makeText(this, "Auto-filled login for " + item.host, Toast.LENGTH_SHORT).show();
                        });
                        android.widget.LinearLayout.LayoutParams fLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        fLp.leftMargin = dpToPx(6);
                        actRow.addView(fillBtn, fLp);
                    }

                    TextView delBtn = new TextView(this);
                    delBtn.setText("Delete");
                    delBtn.setTextColor(Color.parseColor("#EF4444")); delBtn.setTextSize(11.8f); delBtn.setTypeface(null, android.graphics.Typeface.BOLD);
                    delBtn.setPadding(dpToPx(10), dpToPx(5), dpToPx(10), dpToPx(5));
                    delBtn.setOnClickListener(v -> {
                        smartState.deletePassword(item.id);
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                        dlg.dismiss();
                        openNativePasswordManagerDialog(isDark);
                    });
                    android.widget.LinearLayout.LayoutParams dLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    dLp.leftMargin = dpToPx(6);
                    actRow.addView(delBtn, dLp);

                    card.addView(actRow);
                    android.widget.LinearLayout.LayoutParams cardLp = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    cardLp.bottomMargin = dpToPx(9);
                    listWrap.addView(card, cardLp);
                }
                if (shown == 0) {
                    TextView empty = new TextView(this);
                    empty.setText(q.isEmpty() ? "No saved passwords yet.\nLog in on any site or tap '+ Add' to save." : "No matching logins found.");
                    empty.setTextColor(ink2); empty.setTextSize(13f);
                    empty.setGravity(android.view.Gravity.CENTER);
                    empty.setPadding(dpToPx(16), dpToPx(28), dpToPx(16), dpToPx(28));
                    listWrap.addView(empty);
                }
            };

            renderList.accept("");
            searchEt.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    renderList.accept(s != null ? s.toString() : "");
                }
                @Override public void afterTextChanged(android.text.Editable s) {}
            });

            dlg.show();
        } catch (Throwable ignored) {}
    }

    private void showAddPasswordDialog(final boolean isDark, final String prefillHost) {
        try {
            android.widget.LinearLayout box = new android.widget.LinearLayout(this);
            box.setOrientation(android.widget.LinearLayout.VERTICAL);
            box.setPadding(dpToPx(20), dpToPx(12), dpToPx(20), dpToPx(4));

            final android.widget.EditText hostEt = new android.widget.EditText(this);
            hostEt.setHint("Website (e.g. github.com)");
            if (prefillHost != null && !prefillHost.isEmpty()) hostEt.setText(prefillHost);
            hostEt.setSingleLine(true);

            final android.widget.EditText userEt = new android.widget.EditText(this);
            userEt.setHint("Username or Email");
            userEt.setSingleLine(true);

            final android.widget.EditText passEt = new android.widget.EditText(this);
            passEt.setHint("Password");
            passEt.setSingleLine(true);
            passEt.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

            box.addView(hostEt);
            box.addView(userEt);
            box.addView(passEt);

            new android.app.AlertDialog.Builder(this)
                .setTitle("Add Saved Password")
                .setView(box)
                .setPositiveButton("Save", (d, w) -> {
                    String h = hostEt.getText().toString().trim();
                    String u = userEt.getText().toString().trim();
                    String p = passEt.getText().toString();
                    if (smartState != null && smartState.saveOrUpdatePassword(h, u, p)) {
                        Toast.makeText(this, "Password saved!", Toast.LENGTH_SHORT).show();
                        openNativePasswordManagerDialog(isDark);
                    } else {
                        Toast.makeText(this, "Enter website and password", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
        } catch (Throwable ignored) {}
    }

}
