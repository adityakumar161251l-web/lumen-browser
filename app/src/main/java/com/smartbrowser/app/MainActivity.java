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
    private WebView uiWebView;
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
        if (isFinishing() || isDestroyed() || uiWebView == null) return;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            try { uiWebView.evaluateJavascript(js, null); } catch (Throwable ignored) {}
        } else {
            mainHandler.post(() -> {
                if (!isFinishing() && !isDestroyed() && uiWebView != null) {
                    try { uiWebView.evaluateJavascript(js, null); } catch (Throwable ignored) {}
                }
            });
        }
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
    private volatile String activePageTitle = "Lumen Browser";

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
        if (uiWebView != null) {
            uiWebView.evaluateJavascript(js, null);
        }
    }

    private boolean lastOverlayFullscreen = true;

    private void updateContentHostMargins() {
        if (contentHost == null) return;
        FrameLayout.LayoutParams clp = (FrameLayout.LayoutParams) contentHost.getLayoutParams();
        boolean operaDocked = !onHomeScreen && topBarHeightDp > 0 && !floatModeActive && !topBarHidden;
        clp.topMargin = operaDocked ? (statusInsetPx + dp(52)) : statusInsetPx;
        if (imeInsetPx > 0) {
            clp.bottomMargin = imeInsetPx;
        } else if (operaDocked) {
            clp.bottomMargin = dp(54) + navInsetPx;
        } else {
            clp.bottomMargin = 0;
        }
        contentHost.setLayoutParams(clp);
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
        if (uiWebView == null || contentHost == null) return;
        FrameLayout.LayoutParams ulp = (FrameLayout.LayoutParams) uiWebView.getLayoutParams();
        boolean splitTop = !onHomeScreen && topBarHeightDp > 0 && !floatModeActive;

        if (ulp.height != ViewGroup.LayoutParams.MATCH_PARENT || ulp.gravity != android.view.Gravity.TOP) {
            ulp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            ulp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            ulp.gravity = android.view.Gravity.TOP;
            uiWebView.setLayoutParams(ulp);
        }
        if (!lastOverlayFullscreen && !onHomeScreen && floatModeActive) {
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
            bringToFrontIfNeeded(uiWebView);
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

        // Hold first frame briefly until UI WebView commits its first paint so Launcher
        // zooms directly into Lumen UI with zero black-screen flash (300ms fail-safe cap).
        uiFirstFrameReady = false;
        preDrawGate = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (uiFirstFrameReady) {
                    if (rootLayout != null && rootLayout.getViewTreeObserver().isAlive()) {
                        rootLayout.getViewTreeObserver().removeOnPreDrawListener(this);
                    }
                    preDrawGate = null;
                    return true;
                }
                return false;
            }
        };
        rootLayout.getViewTreeObserver().addOnPreDrawListener(preDrawGate);
        mainHandler.postDelayed(() -> {
            if (!uiFirstFrameReady && !isFinishing() && !isDestroyed()) {
                uiFirstFrameReady = true;
                if (rootLayout != null) rootLayout.invalidate();
            }
        }, 300);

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

        // 2. Lumen Liquid Glass UI WebView (opaque matching theme during Home/boot -> zero black flash)
        uiWebView = new WebView(this) {
            @Override
            public boolean dispatchTouchEvent(android.view.MotionEvent ev) {
                if (!lastOverlayFullscreen && !onHomeScreen
                    && !floatModeActive
                    && ev.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                    float y = ev.getY();
                    boolean inBottomDock;
                    if (imeInsetPx > 0) {
                        int dockBottom = getHeight() - imeInsetPx;
                        int dockTop = dockBottom - dp(dockHeightDp) - dp(4);
                        inBottomDock = (y >= dockTop && y <= dockBottom);
                    } else if (topBarHidden) {
                        inBottomDock = false;
                    } else {
                        int effDockH = (topBarHeightDp > 0) ? 56 : dockHeightDp;
                        inBottomDock = y >= (getHeight() - dp(effDockH) - navInsetPx - dp(6));
                    }
                    boolean inTopOmni = (topBarHeightDp > 0) && !topBarHidden && (y <= statusInsetPx + dp(56));
                    if (!inBottomDock && !inTopOmni) {
                        return false;
                    }
                }
                return super.dispatchTouchEvent(ev);
            }
        };
        uiWebView.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        uiWebView.setBackgroundColor(bootBgColor);
        configureUiWebView();
        rootLayout.addView(uiWebView);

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
        uiWebView.loadUrl("file:///android_asset/www/index.html");
        handleIncomingIntent(getIntent(), true);

        // Defer notification permission prompt slightly so it never interrupts the launch zoom-in animation
        if (Build.VERSION.SDK_INT >= 33) {
            mainHandler.postDelayed(() -> {
                if (!isFinishing() && !isDestroyed()
                    && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{ Manifest.permission.POST_NOTIFICATIONS }, 2099);
                }
            }, 1400);
        }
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
        if (intent != null && intent.getData() != null) {
            final String url = intent.getDataString();
            if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                Runnable r = () -> uiWebView.evaluateJavascript(
                    "window.navigateTo && window.navigateTo(" + JSONObject.quote(url) + ")", null
                );
                if (delayed) uiWebView.postDelayed(r, 850);
                else uiWebView.post(r);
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
        if (uiWebView != null) {
            uiWebView.evaluateJavascript(
                "window.onNativeSystemThemeChanged && window.onNativeSystemThemeChanged(" + sysDark + ")", null
            );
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

    private void updateLoadingBar(int progress) { /* Bottom omnibox handles loading animation */ }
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
                            lastOverlayFullscreen = true;
                            updateUiWebViewBounds();
                            uiWebView.evaluateJavascript(
                                "window.openMenuFromFloatBall && window.openMenuFromFloatBall()", null
                            );
                        }
                        return true;
                }
                return false;
            }
        });
        rootLayout.addView(nativeFloatBall);
    }

    @Override
    protected void onPause() {
        super.onPause();
        backgroundedAtMs = System.currentTimeMillis();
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

        if (bgPlayEnabled && !onHomeScreen && activeContentWebView != null && (hasActiveAudibleMedia || isMediaSite)) {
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
        for (WebView wv : tabWebViews.values()) {
            wv.onResume();
        }
        if (backgroundedAtMs > 0 && (System.currentTimeMillis() - backgroundedAtMs) > 5000) {
            uiWebView.evaluateJavascript("window.onNativeAppResume && window.onNativeAppResume()", null);
        }
    }

    @Override
    protected void onDestroy() {
        if (currentInstanceRef != null && currentInstanceRef.get() == this) {
            currentInstanceRef.clear();
            currentInstanceRef = null;
        }
        mainHandler.removeCallbacksAndMessages(null);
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
        if (uiWebView != null) {
            try { uiWebView.removeJavascriptInterface("LumenNative"); } catch (Throwable ignored) {}
            destroyWebViewSafely(uiWebView);
            uiWebView = null;
        }
        super.onDestroy();
    }

    private void startBgService(String title) {
        try {
            Intent i = new Intent(this, BgMediaService.class);
            i.setAction(BgMediaService.ACTION_START);
            i.putExtra(BgMediaService.EXTRA_TITLE, title != null && !title.isEmpty() ? title : "Lumen Browser");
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

    private void handleBackAction() {
        if (customFullscreenView != null) {
            exitFullscreenVideo();
            return;
        }
        uiWebView.evaluateJavascript("window.closeAnyNativeOverlay ? window.closeAnyNativeOverlay() : false", value -> {
            if ("true".equals(value)) {
                return;
            }
            if (!onHomeScreen && activeContentWebView != null) {
                if (activeContentWebView.canGoBack()) {
                    activeContentWebView.goBack();
                } else {
                    uiWebView.evaluateJavascript("window.goHomeFromNative && window.goHomeFromNative()", null);
                }
                return;
            }
            // Use moveTaskToBack(true) instead of finish() so Android plays the exact
            // native Launcher zoom-out animation and preserves the warm Activity/WebView
            // snapshot for instant zoom-in launch (zero icon splash, zero black flash).
            moveTaskToBack(true);
        });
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
    private void configureUiWebView() {
        WebSettings s = uiWebView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setGeolocationEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        uiWebView.addJavascriptInterface(new LumenBridge(), "LumenNative");
        uiWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageCommitVisible(WebView view, String url) {
                super.onPageCommitVisible(view, url);
                pushSafeInsetsToWeb();
                uiFirstFrameReady = true;
                if (rootLayout != null) rootLayout.invalidate();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                pushSafeInsetsToWeb();
                uiFirstFrameReady = true;
                if (rootLayout != null) rootLayout.invalidate();
            }
        });
        uiWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                // Used by Weather GPS button inside Lumen UI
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
            }
        });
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
        String desiredUa = desktopMode ? DESKTOP_UA : mobileUa;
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

        uiWebView.evaluateJavascript(
            "window.onNativeNavState && window.onNativeNavState(" +
                JSONObject.quote(url == null ? "" : url) + "," +
                JSONObject.quote(title == null ? "" : title) + "," +
                cachedCanGoBack + "," + canFwd + ")", null
        );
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
        if (Build.VERSION.SDK_INT >= 33) {
            try { s.setAlgorithmicDarkeningAllowed(forceDarkEnabled); } catch (Throwable ignored) {}
        } else if (Build.VERSION.SDK_INT >= 29) {
            try { s.setForceDark(forceDarkEnabled ? WebSettings.FORCE_DARK_ON : WebSettings.FORCE_DARK_OFF); } catch (Throwable ignored) {}
        }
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
                    uiWebView.evaluateJavascript("window.onNativeWebScroll && window.onNativeWebScroll('down')", null);
                } else if (topBarHidden && (dy < -dp(14) || scrollY <= dp(6))) {
                    ignoreScrollUntilMs = now + 450L;
                    uiWebView.evaluateJavascript("window.onNativeWebScroll && window.onNativeWebScroll('up')", null);
                }
            }
        });

        wv.setFindListener((activeMatchOrdinal, numberOfMatches, isDoneCounting) -> {
            if (wv == activeContentWebView && isDoneCounting) {
                int current = numberOfMatches > 0 ? (activeMatchOrdinal + 1) : 0;
                uiWebView.evaluateJavascript(
                    "window.onNativeFindResult && window.onNativeFindResult(" + current + "," + numberOfMatches + ")", null
                );
            }
        });

        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (request == null || request.getUrl() == null) return false;
                Uri uri = request.getUrl();
                String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase() : "";
                if ("http".equals(scheme) || "https".equals(scheme) || "about".equals(scheme)) {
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
                if (adBlockEnabled && request != null && request.getUrl() != null) {
                    String url = request.getUrl().toString();
                    AdBlockEngine.BlockType type = AdBlockEngine.classify(url, true, blockTrackers);
                    if (type != AdBlockEngine.BlockType.NONE) {
                        final String host = request.getUrl().getHost();
                        final String typeStr = type == AdBlockEngine.BlockType.TRACKER ? "tracker" : "ad";
                        runOnUiThread(() -> uiWebView.evaluateJavascript(
                            "window.onNativeAdBlocked && window.onNativeAdBlocked(" +
                                JSONObject.quote(host == null ? "" : host) + "," +
                                JSONObject.quote(typeStr) + ")", null));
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
                    uiWebView.evaluateJavascript(
                        "window.onNativeLoadProgress && window.onNativeLoadProgress(12)", null);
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
                        if (shortsSwipeCount % 4 == 0) {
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
                    uiWebView.evaluateJavascript(
                        "window.onNativePageFinished && window.onNativePageFinished(" +
                            JSONObject.quote(url == null ? "" : url) + "," +
                            JSONObject.quote(title == null ? "" : title) + ")", null);
                }
                if (forceDarkEnabled) injectForceDark(view, true);
                if (zapperEnabled) injectZapper(view, true);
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
                    uiWebView.evaluateJavascript(
                        "window.onNativeLoadProgress && window.onNativeLoadProgress(100)", null);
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
                final String bg = currentDarkUi ? "#0D111C" : "#EEF2FB";
                final String card = currentDarkUi ? "rgba(26,33,52,0.92)" : "rgba(255,255,255,0.94)";
                final String fg = currentDarkUi ? "#F1F5F9" : "#0F172A";
                final String muted = currentDarkUi ? "#94A3B8" : "#64748B";
                final String safeUrl = failingUrl.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
                final String safeDesc = desc.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                String html = "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
                    + "<style>body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;padding:24px;box-sizing:border-box;"
                    + "font-family:-apple-system,system-ui,sans-serif;background:" + bg + ";color:" + fg + ";}"
                    + ".card{max-width:340px;width:100%;padding:26px 22px;border-radius:24px;background:" + card + ";"
                    + "box-shadow:0 18px 42px rgba(15,23,42,.12);text-align:center;}"
                    + ".ico{width:54px;height:54px;margin:0 auto 14px;border-radius:16px;background:rgba(10,132,255,.14);color:#0A84FF;"
                    + "display:grid;place-items:center;font-size:24px;font-weight:700;}"
                    + "h2{margin:0 0 8px;font-size:19px;}p{margin:0 0 6px;font-size:13.5px;color:" + muted + ";line-height:1.5;word-break:break-word;}"
                    + ".url{font-size:11.5px;opacity:.75;margin-bottom:18px;}"
                    + ".row{display:flex;gap:10px;justify-content:center;}"
                    + "button{border:0;border-radius:14px;padding:11px 18px;font-size:14px;font-weight:650;cursor:pointer;}"
                    + ".pri{background:#0A84FF;color:#fff;flex:1;}"
                    + ".sec{background:rgba(127,127,127,.14);color:" + fg + ";}</style></head><body>"
                    + "<div class='card'><div class='ico'>⚡</div><h2>You're Offline</h2>"
                    + "<p>" + safeDesc + "</p><p class='url'>" + safeUrl + "</p>"
                    + "<div class='row'><button class='pri' onclick='location.reload()'>Retry</button></div></div></body></html>";
                try {
                    view.loadDataWithBaseURL(failingUrl, html, "text/html", "utf-8", failingUrl);
                } catch (Throwable ignored) {}
            }

            @Override
            public boolean onRenderProcessGone(WebView view, android.webkit.RenderProcessGoneDetail detail) {
                if (view != null) {
                    tabWebViews.values().remove(view);
                    destroyWebViewSafely(view);
                    if (view == activeContentWebView) {
                        activeContentWebView = null;
                        uiWebView.evaluateJavascript(
                            "window.onNativeRenderCrash && window.onNativeRenderCrash()", null);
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
                    uiWebView.evaluateJavascript(
                        "window.onNativeLoadProgress && window.onNativeLoadProgress(" + newProgress + ")", null);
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
                        uiWebView.evaluateJavascript(
                            "window.onNativeContextMenu && window.onNativeContextMenu(" +
                                JSONObject.quote(menuType) + "," +
                                JSONObject.quote(src == null ? "" : src) + "," +
                                JSONObject.quote(href == null ? "" : href) + "," +
                                JSONObject.quote(title == null ? "" : title) + ")", null
                        );
                    }
                };
                wv.requestFocusNodeHref(h.obtainMessage());
                return true;
            }
            return false;
        });

        wv.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            String fileName = URLUtil.guessFileName(url, contentDisposition, mimeType);
            String sizeLabel = contentLength > 0
                ? String.format("%.1f MB", contentLength / (1024.0 * 1024.0))
                : "Downloaded";
            enqueueDownload(url, userAgent, mimeType, fileName, sizeLabel);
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
        } else if (requestCode == REQ_VOICE_SEARCH) {
            if (resultCode == RESULT_OK && data != null) {
                ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (matches != null && !matches.isEmpty()) {
                    final String spoken = matches.get(0);
                    uiWebView.evaluateJavascript(
                        "window.onNativeVoiceResult && window.onNativeVoiceResult(" + JSONObject.quote(spoken) + ")", null
                    );
                }
            }
        }
    }

    private void enqueueDownload(String url, String userAgent, String mimeType, String fileName, String sizeLabel) {
        try {
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            if (mimeType != null && !mimeType.isEmpty()) req.setMimeType(mimeType);
            if (userAgent != null && !userAgent.isEmpty()) req.addRequestHeader("User-Agent", userAgent);
            String cookies = CookieManager.getInstance().getCookie(url);
            if (cookies != null && !cookies.isEmpty()) req.addRequestHeader("Cookie", cookies);
            req.setTitle(fileName);
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            long dlId = -1;
            if (dm != null) dlId = dm.enqueue(req);
            String ref = dlId >= 0 ? ("dm:" + dlId) : "";
            String safeMime = mimeType != null ? mimeType : "*/*";
            Toast.makeText(this, "Downloading " + fileName, Toast.LENGTH_SHORT).show();
            uiWebView.evaluateJavascript(
                "window.onNativeDownloadStarted && window.onNativeDownloadStarted(" +
                    JSONObject.quote(fileName) + "," + JSONObject.quote(sizeLabel) + "," +
                    JSONObject.quote(ref) + "," + JSONObject.quote(safeMime) + ")", null
            );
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

    private void injectForceDark(WebView wv, boolean on) {
        if (wv == null) return;
        if (Build.VERSION.SDK_INT >= 33) {
            try { wv.getSettings().setAlgorithmicDarkeningAllowed(on); } catch (Throwable ignored) {}
        } else if (Build.VERSION.SDK_INT >= 29) {
            try { wv.getSettings().setForceDark(on ? WebSettings.FORCE_DARK_ON : WebSettings.FORCE_DARK_OFF); } catch (Throwable ignored) {}
        }
        String js = on
            ? "(function(){var s=document.getElementById('lumen_dark');if(!s){s=document.createElement('style');s.id='lumen_dark';s.textContent='html{filter:invert(1) hue-rotate(180deg)!important;background:#000!important}img,video,picture,svg,iframe{filter:invert(1) hue-rotate(180deg)!important}';(document.head||document.documentElement).appendChild(s);}})();"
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
        private final int touchSlop;
        private float downRawX, downRawY;
        private boolean draggingScroll = false;
        private MotionEvent savedDown = null;

        TouchPassAdContainer(android.content.Context ctx) {
            super(ctx);
            touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
        }

        private MotionEvent toWebViewEvent(MotionEvent src, int action) {
            int[] wvLoc = new int[2];
            if (uiWebView != null) uiWebView.getLocationOnScreen(wvLoc);
            MotionEvent copy = MotionEvent.obtain(src);
            copy.setAction(action);
            copy.setLocation(src.getRawX() - wvLoc[0], src.getRawY() - wvLoc[1]);
            return copy;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downRawX = ev.getRawX();
                downRawY = ev.getRawY();
                draggingScroll = false;
                if (savedDown != null) { savedDown.recycle(); savedDown = null; }
                savedDown = MotionEvent.obtain(ev);
                return super.dispatchTouchEvent(ev);
            }
            if (action == MotionEvent.ACTION_MOVE) {
                if (!draggingScroll) {
                    float dy = Math.abs(ev.getRawY() - downRawY);
                    float dx = Math.abs(ev.getRawX() - downRawX);
                    if (dy > touchSlop && dy > dx && uiWebView != null) {
                        draggingScroll = true;
                        // Cancel AdMob click state cleanly
                        MotionEvent cancelEv = MotionEvent.obtain(ev);
                        cancelEv.setAction(MotionEvent.ACTION_CANCEL);
                        super.dispatchTouchEvent(cancelEv);
                        cancelEv.recycle();
                        // Hand over initial DOWN + current MOVE to uiWebView for smooth scroll
                        if (savedDown != null) {
                            MotionEvent wvDown = toWebViewEvent(savedDown, MotionEvent.ACTION_DOWN);
                            uiWebView.dispatchTouchEvent(wvDown);
                            wvDown.recycle();
                        }
                        MotionEvent wvMove = toWebViewEvent(ev, MotionEvent.ACTION_MOVE);
                        uiWebView.dispatchTouchEvent(wvMove);
                        wvMove.recycle();
                        return true;
                    }
                    return super.dispatchTouchEvent(ev);
                } else {
                    if (uiWebView != null) {
                        MotionEvent wvMove = toWebViewEvent(ev, MotionEvent.ACTION_MOVE);
                        uiWebView.dispatchTouchEvent(wvMove);
                        wvMove.recycle();
                    }
                    return true;
                }
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (draggingScroll) {
                    if (uiWebView != null) {
                        MotionEvent wvEnd = toWebViewEvent(ev, action);
                        uiWebView.dispatchTouchEvent(wvEnd);
                        wvEnd.recycle();
                    }
                    draggingScroll = false;
                    if (savedDown != null) { savedDown.recycle(); savedDown = null; }
                    return true;
                }
                if (savedDown != null) { savedDown.recycle(); savedDown = null; }
            }
            return super.dispatchTouchEvent(ev);
        }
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
            cta.setAllCaps(false);
            cta.setText(ad.getCallToAction() != null ? ad.getCallToAction() : "Explore");
            cta.setTextSize(12f);
            cta.setTypeface(Typeface.DEFAULT_BOLD);
            cta.setTextColor(Color.WHITE);
            cta.setMinHeight(0);
            cta.setMinimumHeight(0);
            cta.setMinWidth(0);
            cta.setMinimumWidth(0);
            cta.setPadding(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8));
            GradientDrawable ctaBg = new GradientDrawable();
            ctaBg.setColor(Color.parseColor("#4C4ACA"));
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

            rootLayout.addView(container, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, dpToPx(256)));

            int mediaDp = Math.max(165, Math.min(220, Math.round(350f / smartMediaAspectRatio)));
            int totalDp = mediaDp + 66;
            if (uiWebView != null) {
                uiWebView.evaluateJavascript(
                    "if(window.onNativeAdReady) window.onNativeAdReady(true," + totalDp + ");", null);
            }
        } catch (Throwable ignored) {}
    }

    private void applySmartAdTheme(boolean isDark) {
        smartAdLastDark = isDark;
        if (smartAdFooter == null || smartAdHeadline == null || smartAdBody == null) return;
        if (isDark) {
            smartAdFooter.setBackgroundColor(Color.argb(232, 22, 29, 46));
            smartAdHeadline.setTextColor(Color.parseColor("#F3F5FA"));
            smartAdBody.setTextColor(Color.parseColor("#A8B2C7"));
        } else {
            smartAdFooter.setBackgroundColor(Color.argb(242, 255, 255, 255));
            smartAdHeadline.setTextColor(Color.parseColor("#0F172A"));
            smartAdBody.setTextColor(Color.parseColor("#475569"));
        }
        if (smartNativeAdView != null) {
            GradientDrawable frameBg = new GradientDrawable();
            frameBg.setColor(isDark ? Color.argb(72, 255, 255, 255) : Color.WHITE);
            frameBg.setCornerRadius(dpToPx(12));
            smartNativeAdView.setBackground(frameBg);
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
        if (uiWebView != null) {
            uiWebView.evaluateJavascript("if(window.onNativeMenuAction) window.onNativeMenuAction('" + action + "'," + val + ");", null);
        }
    }

    private void emitTabsAction(String action, String arg) {
        if (uiWebView != null) {
            uiWebView.evaluateJavascript("if(window.onNativeTabsAction) window.onNativeTabsAction('" + action + "','" + jsonEsc(arg) + "');", null);
        }
    }

    private void openNativeMenuDialog(String stateJson) {
        try {
            if (activeNativeMenuDialog != null && activeNativeMenuDialog.isShowing()) {
                activeNativeMenuDialog.dismiss();
            }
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

            final int sheetBg     = isDark ? Color.parseColor("#131824") : Color.parseColor("#F5F7FC");
            final int cardBg      = isDark ? Color.parseColor("#1C2333") : Color.WHITE;
            final int cardStroke  = isDark ? Color.argb(26, 255, 255, 255) : Color.argb(18, 15, 23, 42);
            final int activeBg    = isDark ? Color.parseColor("#243054") : Color.parseColor("#EEF2FF");
            final int activeStrk  = isDark ? Color.parseColor("#818CF8") : Color.parseColor("#4C4ACA");
            final int ink1        = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2        = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");
            final int pillBg      = isDark ? Color.parseColor("#252E42") : Color.parseColor("#EBF0F7");
            final int toolIcoCol  = isDark ? Color.parseColor("#CBD5E1") : Color.parseColor("#334155");

            final android.app.Dialog dlg = new android.app.Dialog(this);
            dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            dlg.setCancelable(true);
            dlg.setCanceledOnTouchOutside(true);

            // Flush bottom sheet touching bottom edge cleanly (zero dock peek underneath!)
            android.widget.LinearLayout sheet = new android.widget.LinearLayout(this);
            sheet.setOrientation(android.widget.LinearLayout.VERTICAL);
            sheet.setBackground(makeTopRoundBg(sheetBg, 26, isDark ? Color.argb(38, 255, 255, 255) : Color.argb(200, 255, 255, 255)));
            sheet.setPadding(dpToPx(14), dpToPx(9), dpToPx(14), Math.max(dpToPx(14), navInsetPx + dpToPx(10)));

            // Grabber pill
            View grabber = new View(this);
            grabber.setBackground(makeRoundBg(isDark ? Color.argb(65, 255, 255, 255) : Color.argb(42, 15, 23, 42), 99, 0, 0));
            android.widget.LinearLayout.LayoutParams glp = new android.widget.LinearLayout.LayoutParams(dpToPx(36), dpToPx(4));
            glp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
            glp.bottomMargin = dpToPx(8);
            sheet.addView(grabber, glp);

            // Header: Menu + Done
            android.widget.LinearLayout head = new android.widget.LinearLayout(this);
            head.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            head.setGravity(android.view.Gravity.CENTER_VERTICAL);
            head.setPadding(dpToPx(4), 0, dpToPx(2), dpToPx(10));

            TextView titleTv = new TextView(this);
            titleTv.setText("Menu");
            titleTv.setTextColor(ink1);
            titleTv.setTextSize(18);
            titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
            head.addView(titleTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView doneBtn = new TextView(this);
            doneBtn.setText("Done");
            doneBtn.setTextColor(isDark ? Color.parseColor("#93C5FD") : Color.parseColor("#007AFF"));
            doneBtn.setTextSize(13f);
            doneBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            doneBtn.setBackground(makeRoundBg(pillBg, 99, 0, 0));
            doneBtn.setPadding(dpToPx(14), dpToPx(5), dpToPx(14), dpToPx(5));
            doneBtn.setOnClickListener(v -> dlg.dismiss());
            head.addView(doneBtn);
            sheet.addView(head);

            android.widget.ScrollView sv = new android.widget.ScrollView(this);
            sv.setVerticalScrollBarEnabled(false);
            android.widget.LinearLayout body = new android.widget.LinearLayout(this);
            body.setOrientation(android.widget.LinearLayout.VERTICAL);

            // Row 1: Hero Duo (New Tab + Incognito) with crisp vector icons
            android.widget.LinearLayout heroRow = new android.widget.LinearLayout(this);
            heroRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            android.widget.LinearLayout.LayoutParams heroRowLp = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            heroRowLp.bottomMargin = dpToPx(9);

            heroRow.addView(makeNativeHeroCard("plus", "New Tab", "Fresh start page",
                Color.parseColor("#0A84FF"), Color.parseColor("#2563EB"), v -> { dlg.dismiss(); emitMenuAction("mNewTab", 0); }),
                new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            heroRow.addView(new View(this), new android.widget.LinearLayout.LayoutParams(dpToPx(8), 1));
            heroRow.addView(makeNativeHeroCard("shield", incOn ? "Exit Incognito" : "Incognito", "Zero local trace",
                Color.parseColor("#7C3AED"), Color.parseColor("#5B21B6"), v -> { dlg.dismiss(); emitMenuAction("mIncognito", 0); }),
                new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            body.addView(heroRow, heroRowLp);

            // Row 2: 4-Col Library Row (100% centered icon + label + count, crisp vector icons!)
            android.widget.LinearLayout libRow = new android.widget.LinearLayout(this);
            libRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            android.widget.LinearLayout.LayoutParams libRowLp = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            libRowLp.bottomMargin = dpToPx(9);

            String[][] libDefs = new String[][]{
                {"bookmark", "Bookmarks", bmCnt, "#F59E0B", "mSaved"},
                {"clock",    "History",   histCnt, "#8B5CF6", "mHistory"},
                {"download", "Downloads", dlCnt, "#10B981", "mDownloads"},
                {"compass",  "Floating",  fltOn ? "On" : "Off", "#0EA5E9", "mFloatBall"}
            };
            for (int i = 0; i < libDefs.length; i++) {
                final String act = libDefs[i][4];
                boolean isFltActive = (i == 3 && fltOn);
                android.widget.LinearLayout tile = new android.widget.LinearLayout(this);
                tile.setOrientation(android.widget.LinearLayout.VERTICAL);
                tile.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
                tile.setBackground(makeRoundBg(isFltActive ? activeBg : cardBg, 15, isFltActive ? activeStrk : cardStroke, 1));
                tile.setPadding(dpToPx(4), dpToPx(9), dpToPx(4), dpToPx(8));

                int tint = Color.parseColor(libDefs[i][3]);
                int bgTint = Color.argb(isDark ? 48 : 34, Color.red(tint), Color.green(tint), Color.blue(tint));
                FrameLayout icoBox = makeIconBox(libDefs[i][0], tint, bgTint, 34, 18, 11);
                tile.addView(icoBox);

                TextView lb = new TextView(this);
                lb.setText(libDefs[i][1]);
                lb.setTextColor(ink1);
                lb.setTextSize(11);
                lb.setTypeface(null, android.graphics.Typeface.BOLD);
                lb.setGravity(android.view.Gravity.CENTER);
                lb.setSingleLine(true);
                lb.setPadding(0, dpToPx(5), 0, 0);
                tile.addView(lb, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                TextView cnt = new TextView(this);
                cnt.setText(libDefs[i][2]);
                cnt.setTextColor(ink2);
                cnt.setTextSize(10.5f);
                cnt.setGravity(android.view.Gravity.CENTER);
                tile.addView(cnt, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                tile.setOnClickListener(v -> { dlg.dismiss(); emitMenuAction(act, 0); });
                android.widget.LinearLayout.LayoutParams tlp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (i > 0) tlp.leftMargin = dpToPx(7);
                libRow.addView(tile, tlp);
            }
            body.addView(libRow, libRowLp);

            // Row 3: 2x3 Power Tools Grid (crisp single-color vector line icons!)
            Object[][] tools = new Object[][]{
                {"search",  "Find in Page", "Highlight text",     false, "mFind"},
                {"book",    "Reader Mode",  "Clean view",         rdrOn, "mReader"},
                {"monitor", "Desktop Site", "PC layout",          dskOn, "mDesktopSite"},
                {"moon",    "AMOLED Dark",  "Force dark web",     fdkOn, "mForceDark"},
                {"bolt",    "Ad Zapper",    "Hide clutter",       zapOn, "mZapper"},
                {"image",   "Wallpaper",    "Day/Night & themes", false, "mWallpaper"}
            };
            for (int r = 0; r < 3; r++) {
                android.widget.LinearLayout tr = new android.widget.LinearLayout(this);
                tr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                android.widget.LinearLayout.LayoutParams trLp = new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                trLp.bottomMargin = dpToPx(7);

                for (int c = 0; c < 2; c++) {
                    Object[] td = tools[r * 2 + c];
                    final String act = (String) td[4];
                    boolean isOn = (Boolean) td[3];
                    android.widget.LinearLayout tc = new android.widget.LinearLayout(this);
                    tc.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                    tc.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    tc.setBackground(makeRoundBg(isOn ? activeBg : cardBg, 14, isOn ? activeStrk : cardStroke, 1));
                    tc.setPadding(dpToPx(9), dpToPx(8), dpToPx(9), dpToPx(8));

                    FrameLayout tIco = makeIconBox((String) td[0], isOn ? activeStrk : toolIcoCol, pillBg, 32, 17, 10);
                    android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(32), dpToPx(32));
                    ilp.rightMargin = dpToPx(9);
                    tc.addView(tIco, ilp);

                    android.widget.LinearLayout txtCol = new android.widget.LinearLayout(this);
                    txtCol.setOrientation(android.widget.LinearLayout.VERTICAL);
                    TextView t1 = new TextView(this);
                    t1.setText((String) td[1]);
                    t1.setTextColor(ink1);
                    t1.setTextSize(12.2f);
                    t1.setTypeface(null, android.graphics.Typeface.BOLD);
                    t1.setSingleLine(true);
                    txtCol.addView(t1);
                    TextView t2 = new TextView(this);
                    t2.setText((String) td[2]);
                    t2.setTextColor(ink2);
                    t2.setTextSize(10.2f);
                    t2.setSingleLine(true);
                    txtCol.addView(t2);
                    tc.addView(txtCol, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                    tc.setOnClickListener(v -> { dlg.dismiss(); emitMenuAction(act, 0); });
                    android.widget.LinearLayout.LayoutParams clp = new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (c == 1) clp.leftMargin = dpToPx(8);
                    tr.addView(tc, clp);
                }
                body.addView(tr, trLp);
            }

            // Row 4: Compact Zoom Bar
            android.widget.LinearLayout zoomRow = new android.widget.LinearLayout(this);
            zoomRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            zoomRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            zoomRow.setBackground(makeRoundBg(cardBg, 14, cardStroke, 1));
            zoomRow.setPadding(dpToPx(11), dpToPx(6), dpToPx(9), dpToPx(6));
            android.widget.LinearLayout.LayoutParams zLp = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            zLp.bottomMargin = dpToPx(8);

            TextView zLbl = new TextView(this);
            zLbl.setText("Zoom");
            zLbl.setTextColor(ink1);
            zLbl.setTextSize(12.2f);
            zLbl.setTypeface(null, android.graphics.Typeface.BOLD);
            zoomRow.addView(zLbl);

            TextView zDec = new TextView(this);
            zDec.setText("−");
            zDec.setTextColor(ink1);
            zDec.setTextSize(15);
            zDec.setTypeface(null, android.graphics.Typeface.BOLD);
            zDec.setGravity(android.view.Gravity.CENTER);
            zDec.setBackground(makeRoundBg(pillBg, 99, 0, 0));
            android.widget.LinearLayout.LayoutParams btnLp1 = new android.widget.LinearLayout.LayoutParams(dpToPx(26), dpToPx(26));
            btnLp1.leftMargin = dpToPx(10);
            zoomRow.addView(zDec, btnLp1);

            final android.widget.SeekBar zSeek = new android.widget.SeekBar(this);
            zSeek.setMax(30);
            zSeek.setProgress((zoomVal[0] - 50) / 5);
            if (Build.VERSION.SDK_INT >= 21) {
                zSeek.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#0A84FF")));
                zSeek.setThumbTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#0A84FF")));
            }
            zoomRow.addView(zSeek, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView zInc = new TextView(this);
            zInc.setText("+");
            zInc.setTextColor(ink1);
            zInc.setTextSize(15);
            zInc.setTypeface(null, android.graphics.Typeface.BOLD);
            zInc.setGravity(android.view.Gravity.CENTER);
            zInc.setBackground(makeRoundBg(pillBg, 99, 0, 0));
            android.widget.LinearLayout.LayoutParams btnLp2 = new android.widget.LinearLayout.LayoutParams(dpToPx(26), dpToPx(26));
            btnLp2.rightMargin = dpToPx(7);
            zoomRow.addView(zInc, btnLp2);

            final TextView zPct = new TextView(this);
            zPct.setText(zoomVal[0] + "%");
            zPct.setTextColor(isDark ? Color.parseColor("#93C5FD") : Color.parseColor("#007AFF"));
            zPct.setTextSize(11.5f);
            zPct.setTypeface(null, android.graphics.Typeface.BOLD);
            zPct.setBackground(makeRoundBg(pillBg, 9, 0, 0));
            zPct.setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4));
            zoomRow.addView(zPct);

            Runnable pushZoom = () -> {
                zPct.setText(zoomVal[0] + "%");
                zSeek.setProgress((zoomVal[0] - 50) / 5);
                emitMenuAction("setZoom", zoomVal[0]);
            };
            zDec.setOnClickListener(v -> { zoomVal[0] = Math.max(50, zoomVal[0] - 10); pushZoom.run(); });
            zInc.setOnClickListener(v -> { zoomVal[0] = Math.min(200, zoomVal[0] + 10); pushZoom.run(); });
            zPct.setOnClickListener(v -> { zoomVal[0] = 100; pushZoom.run(); });
            zSeek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(android.widget.SeekBar sb, int prog, boolean fromUser) {
                    if (fromUser) {
                        zoomVal[0] = 50 + prog * 5;
                        zPct.setText(zoomVal[0] + "%");
                        emitMenuAction("setZoom", zoomVal[0]);
                    }
                }
                @Override public void onStartTrackingTouch(android.widget.SeekBar sb) {}
                @Override public void onStopTrackingTouch(android.widget.SeekBar sb) {}
            });
            body.addView(zoomRow, zLp);

            // Row 5: Ad Shield Card with crisp vector shield + real iOS pill switch
            android.widget.LinearLayout shRow = new android.widget.LinearLayout(this);
            shRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            shRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            shRow.setBackground(makeRoundBg(cardBg, 15, cardStroke, 1));
            shRow.setPadding(dpToPx(10), dpToPx(8), dpToPx(11), dpToPx(8));
            android.widget.LinearLayout.LayoutParams shLp = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            shLp.bottomMargin = dpToPx(9);

            FrameLayout shIco = makeIconBox("shield", Color.WHITE, Color.parseColor("#10B981"), 34, 18, 10);
            android.widget.LinearLayout.LayoutParams shIcoLp = new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(34));
            shIcoLp.rightMargin = dpToPx(10);
            shRow.addView(shIco, shIcoLp);

            android.widget.LinearLayout shTxt = new android.widget.LinearLayout(this);
            shTxt.setOrientation(android.widget.LinearLayout.VERTICAL);
            TextView shT1 = new TextView(this);
            shT1.setText("Ad Shield");
            shT1.setTextColor(ink1);
            shT1.setTextSize(13f);
            shT1.setTypeface(null, android.graphics.Typeface.BOLD);
            shTxt.addView(shT1);
            TextView shT2 = new TextView(this);
            shT2.setText("Block ads & trackers everywhere");
            shT2.setTextColor(ink2);
            shT2.setTextSize(10.5f);
            shTxt.addView(shT2);
            shRow.addView(shTxt, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            // iOS-style switch track + white circular thumb
            final FrameLayout iosTrack = new FrameLayout(this);
            final View iosThumb = new View(this);
            iosThumb.setBackground(makeRoundBg(Color.WHITE, 99, 0, 0));
            final FrameLayout.LayoutParams thumbLp = new FrameLayout.LayoutParams(dpToPx(22), dpToPx(22));
            thumbLp.gravity = android.view.Gravity.CENTER_VERTICAL;
            iosTrack.addView(iosThumb, thumbLp);
            Runnable syncShUi = () -> {
                iosTrack.setBackground(makeRoundBg(adOn[0] ? Color.parseColor("#22C55E") : (isDark ? Color.parseColor("#334155") : Color.parseColor("#CBD5E1")), 99, 0, 0));
                thumbLp.leftMargin = dpToPx(adOn[0] ? 22 : 3);
                iosThumb.setLayoutParams(thumbLp);
            };
            syncShUi.run();
            View.OnClickListener shClick = v -> {
                adOn[0] = !adOn[0];
                syncShUi.run();
                emitMenuAction("adSwitch2", 0);
            };
            iosTrack.setOnClickListener(shClick);
            shRow.setOnClickListener(shClick);
            shRow.addView(iosTrack, new android.widget.LinearLayout.LayoutParams(dpToPx(47), dpToPx(28)));
            body.addView(shRow, shLp);

            // Row 6: Footer Duo (Clear Data + All Settings) with crisp vector icons
            android.widget.LinearLayout footRow = new android.widget.LinearLayout(this);
            footRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);

            footRow.addView(makeFooterPill("trash", "Clear Data", Color.parseColor("#EF4444"),
                isDark ? Color.argb(42, 239, 68, 68) : Color.parseColor("#FEE2E2"), 0,
                v -> { dlg.dismiss(); emitMenuAction("mClearData", 0); }),
                new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            footRow.addView(new View(this), new android.widget.LinearLayout.LayoutParams(dpToPx(8), 1));
            footRow.addView(makeFooterPill("gear", "All Settings", ink1, pillBg, cardStroke,
                v -> { dlg.dismiss(); emitMenuAction("mSettings", 0); }),
                new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            body.addView(footRow);
            sv.addView(body);
            sheet.addView(sv);

            dlg.setContentView(sheet);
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

    private android.widget.LinearLayout makeFooterPill(String iconKind, String label, int fgColor, int bgColor, int strokeColor, View.OnClickListener onClick) {
        android.widget.LinearLayout pill = new android.widget.LinearLayout(this);
        pill.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        pill.setGravity(android.view.Gravity.CENTER);
        pill.setBackground(makeRoundBg(bgColor, 14, strokeColor, strokeColor != 0 ? 1 : 0));
        pill.setPadding(dpToPx(10), dpToPx(11), dpToPx(10), dpToPx(11));

        NativeLineIconView iv = new NativeLineIconView(this, iconKind, fgColor, 1.9f);
        android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(16), dpToPx(16));
        ilp.rightMargin = dpToPx(7);
        pill.addView(iv, ilp);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(fgColor);
        tv.setTextSize(12.8f);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        pill.addView(tv);

        pill.setOnClickListener(onClick);
        return pill;
    }

    private android.widget.LinearLayout makeNativeHeroCard(String iconKind, String title, String sub, int c1, int c2, View.OnClickListener onClick) {
        android.widget.LinearLayout card = new android.widget.LinearLayout(this);
        card.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        card.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{ c1, c2 });
        bg.setCornerRadius(dpToPx(17));
        card.setBackground(bg);
        card.setPadding(dpToPx(11), dpToPx(11), dpToPx(11), dpToPx(11));

        FrameLayout ico = makeIconBox(iconKind, Color.WHITE, Color.argb(56, 255, 255, 255), 34, 18, 11);
        android.widget.LinearLayout.LayoutParams ilp = new android.widget.LinearLayout.LayoutParams(dpToPx(34), dpToPx(34));
        ilp.rightMargin = dpToPx(9);
        card.addView(ico, ilp);

        android.widget.LinearLayout col = new android.widget.LinearLayout(this);
        col.setOrientation(android.widget.LinearLayout.VERTICAL);
        TextView t1 = new TextView(this);
        t1.setText(title);
        t1.setTextColor(Color.WHITE);
        t1.setTextSize(13.2f);
        t1.setTypeface(null, android.graphics.Typeface.BOLD);
        t1.setSingleLine(true);
        col.addView(t1);
        TextView t2 = new TextView(this);
        t2.setText(sub);
        t2.setTextColor(Color.argb(215, 255, 255, 255));
        t2.setTextSize(10.3f);
        t2.setSingleLine(true);
        col.addView(t2);
        card.addView(col, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        card.setOnClickListener(onClick);
        return card;
    }

    /** 100% Native Android Tabs Switcher Dialog (120Hz, opens over AdMob without hiding the Ad!) */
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

            final int sheetBg    = isDark ? Color.parseColor("#131824") : Color.parseColor("#F5F7FC");
            final int cardBg     = isDark ? Color.parseColor("#1C2333") : Color.WHITE;
            final int cardStroke = isDark ? Color.argb(28, 255, 255, 255) : Color.argb(20, 15, 23, 42);
            final int activeStrk = Color.parseColor("#4C4ACA");
            final int ink1       = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
            final int ink2       = isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");
            final int pillBg     = isDark ? Color.parseColor("#252E42") : Color.parseColor("#EBF0F7");

            final android.app.Dialog dlg = new android.app.Dialog(this);
            dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            dlg.setCancelable(true);
            dlg.setCanceledOnTouchOutside(true);

            android.widget.LinearLayout sheet = new android.widget.LinearLayout(this);
            sheet.setOrientation(android.widget.LinearLayout.VERTICAL);
            sheet.setBackground(makeTopRoundBg(sheetBg, 26, isDark ? Color.argb(38, 255, 255, 255) : Color.argb(200, 255, 255, 255)));
            sheet.setPadding(dpToPx(14), dpToPx(9), dpToPx(14), Math.max(dpToPx(14), navInsetPx + dpToPx(10)));

            View grabber = new View(this);
            grabber.setBackground(makeRoundBg(isDark ? Color.argb(65, 255, 255, 255) : Color.argb(42, 15, 23, 42), 99, 0, 0));
            android.widget.LinearLayout.LayoutParams glp = new android.widget.LinearLayout.LayoutParams(dpToPx(36), dpToPx(4));
            glp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
            glp.bottomMargin = dpToPx(10);
            sheet.addView(grabber, glp);

            // Header: Normal / Incognito tabs switcher + Close All + Done
            android.widget.LinearLayout head = new android.widget.LinearLayout(this);
            head.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            head.setGravity(android.view.Gravity.CENTER_VERTICAL);
            head.setPadding(0, 0, 0, dpToPx(10));

            android.widget.LinearLayout seg = new android.widget.LinearLayout(this);
            seg.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            seg.setBackground(makeRoundBg(pillBg, 99, 0, 0));
            seg.setPadding(dpToPx(3), dpToPx(3), dpToPx(3), dpToPx(3));

            final TextView segNorm = new TextView(this);
            segNorm.setText("Tabs (" + (normalTabs != null ? normalTabs.length() : 0) + ")");
            segNorm.setTextSize(12);
            segNorm.setTypeface(null, android.graphics.Typeface.BOLD);
            segNorm.setPadding(dpToPx(12), dpToPx(6), dpToPx(12), dpToPx(6));

            final TextView segInc = new TextView(this);
            segInc.setText("Incognito (" + (incTabs != null ? incTabs.length() : 0) + ")");
            segInc.setTextSize(12);
            segInc.setTypeface(null, android.graphics.Typeface.BOLD);
            segInc.setPadding(dpToPx(12), dpToPx(6), dpToPx(12), dpToPx(6));
            seg.addView(segNorm);
            seg.addView(segInc);
            head.addView(seg);

            head.addView(new View(this), new android.widget.LinearLayout.LayoutParams(0, 1, 1f));

            TextView doneBtn = new TextView(this);
            doneBtn.setText("Done");
            doneBtn.setTextColor(isDark ? Color.parseColor("#93C5FD") : Color.parseColor("#007AFF"));
            doneBtn.setTextSize(13);
            doneBtn.setTypeface(null, android.graphics.Typeface.BOLD);
            doneBtn.setBackground(makeRoundBg(pillBg, 99, 0, 0));
            doneBtn.setPadding(dpToPx(13), dpToPx(6), dpToPx(13), dpToPx(6));
            doneBtn.setOnClickListener(v -> dlg.dismiss());
            head.addView(doneBtn);
            sheet.addView(head);

            // Scrollable 2-col Tab Cards container
            android.widget.ScrollView sv = new android.widget.ScrollView(this);
            sv.setVerticalScrollBarEnabled(false);
            final android.widget.LinearLayout gridHost = new android.widget.LinearLayout(this);
            gridHost.setOrientation(android.widget.LinearLayout.VERTICAL);
            sv.addView(gridHost);
            android.widget.LinearLayout.LayoutParams svLp = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(310));
            svLp.bottomMargin = dpToPx(10);
            sheet.addView(sv, svLp);

            Runnable renderTabsList = () -> {
                segNorm.setBackground(!showInc[0] ? makeRoundBg(cardBg, 99, 0, 0) : null);
                segNorm.setTextColor(!showInc[0] ? ink1 : ink2);
                segInc.setBackground(showInc[0] ? makeRoundBg(Color.parseColor("#7C3AED"), 99, 0, 0) : null);
                segInc.setTextColor(showInc[0] ? Color.WHITE : ink2);

                gridHost.removeAllViews();
                org.json.JSONArray arr = showInc[0] ? incTabs : normalTabs;
                int count = arr != null ? arr.length() : 0;
                if (count == 0) {
                    TextView emp = new TextView(this);
                    emp.setText(showInc[0] ? "No Incognito tabs open.\nTap + New Tab below." : "No open tabs.");
                    emp.setTextColor(ink2);
                    emp.setTextSize(13.5f);
                    emp.setGravity(android.view.Gravity.CENTER);
                    emp.setPadding(dpToPx(20), dpToPx(70), dpToPx(20), dpToPx(70));
                    gridHost.addView(emp);
                    return;
                }
                for (int i = 0; i < count; i += 2) {
                    android.widget.LinearLayout row = new android.widget.LinearLayout(this);
                    row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                    android.widget.LinearLayout.LayoutParams rlp = new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rlp.bottomMargin = dpToPx(9);

                    for (int c = 0; c < 2; c++) {
                        int idx = i + c;
                        if (idx >= count) {
                            row.addView(new View(this), new android.widget.LinearLayout.LayoutParams(0, 1, 1f));
                            continue;
                        }
                        org.json.JSONObject t = arr.optJSONObject(idx);
                        if (t == null) continue;
                        final String tid   = t.optString("id", "");
                        final String title = t.optString("title", "Start Page");
                        final String host  = t.optString("host", "Home");
                        final boolean act  = t.optBoolean("active", false);

                        android.widget.LinearLayout card = new android.widget.LinearLayout(this);
                        card.setOrientation(android.widget.LinearLayout.VERTICAL);
                        card.setBackground(makeRoundBg(cardBg, 16, act ? activeStrk : cardStroke, act ? 2 : 1));
                        card.setPadding(dpToPx(11), dpToPx(10), dpToPx(10), dpToPx(11));

                        // Top row: globe icon + host + close X
                        android.widget.LinearLayout top = new android.widget.LinearLayout(this);
                        top.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                        top.setGravity(android.view.Gravity.CENTER_VERTICAL);

                        FrameLayout gIco = makeIconBox("globe", act ? activeStrk : ink2, pillBg, 24, 14, 7);
                        android.widget.LinearLayout.LayoutParams glp2 = new android.widget.LinearLayout.LayoutParams(dpToPx(24), dpToPx(24));
                        glp2.rightMargin = dpToPx(7);
                        top.addView(gIco, glp2);

                        TextView hostTv = new TextView(this);
                        hostTv.setText(host);
                        hostTv.setTextColor(ink2);
                        hostTv.setTextSize(10.8f);
                        hostTv.setSingleLine(true);
                        hostTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                        top.addView(hostTv, new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                        FrameLayout xBtn = makeIconBox("close", ink2, pillBg, 24, 13, 99);
                        xBtn.setOnClickListener(v -> {
                            dlg.dismiss();
                            emitTabsAction(showInc[0] ? "closeInc" : "closeNorm", tid);
                        });
                        top.addView(xBtn);
                        card.addView(top);

                        TextView titleT = new TextView(this);
                        titleT.setText(title);
                        titleT.setTextColor(ink1);
                        titleT.setTextSize(13f);
                        titleT.setTypeface(null, android.graphics.Typeface.BOLD);
                        titleT.setMaxLines(2);
                        titleT.setEllipsize(android.text.TextUtils.TruncateAt.END);
                        titleT.setPadding(0, dpToPx(10), 0, dpToPx(4));
                        card.addView(titleT);

                        card.setOnClickListener(v -> {
                            dlg.dismiss();
                            emitTabsAction(showInc[0] ? "selectInc" : "selectNorm", tid);
                        });
                        android.widget.LinearLayout.LayoutParams clp = new android.widget.LinearLayout.LayoutParams(0, dpToPx(98), 1f);
                        if (c == 1) clp.leftMargin = dpToPx(9);
                        row.addView(card, clp);
                    }
                    gridHost.addView(row, rlp);
                }
            };
            renderTabsList.run();
            segNorm.setOnClickListener(v -> { showInc[0] = false; renderTabsList.run(); });
            segInc.setOnClickListener(v -> { showInc[0] = true; renderTabsList.run(); });

            // Bottom Action Row: Close All + + New Tab
            android.widget.LinearLayout bot = new android.widget.LinearLayout(this);
            bot.setOrientation(android.widget.LinearLayout.HORIZONTAL);

            bot.addView(makeFooterPill("trash", "Close All", Color.parseColor("#EF4444"),
                isDark ? Color.argb(42, 239, 68, 68) : Color.parseColor("#FEE2E2"), 0,
                v -> { dlg.dismiss(); emitTabsAction(showInc[0] ? "closeAllInc" : "closeAllNorm", ""); }),
                new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            bot.addView(new View(this), new android.widget.LinearLayout.LayoutParams(dpToPx(9), 1));
            bot.addView(makeFooterPill("plus", "New Tab", Color.WHITE, Color.parseColor("#4C4ACA"), 0,
                v -> { dlg.dismiss(); emitTabsAction(showInc[0] ? "newInc" : "newNorm", ""); }),
                new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f));
            sheet.addView(bot);

            dlg.setContentView(sheet);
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

    private String httpGetText(String urlStr, int timeoutMs) throws Exception {
        java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(urlStr).openConnection();
        conn.setConnectTimeout(timeoutMs);
        conn.setReadTimeout(timeoutMs);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36");
        try (java.io.BufferedReader br = new java.io.BufferedReader(
                new java.io.InputStreamReader(conn.getInputStream(), "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    private String jsonEsc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }

    public class LumenBridge {
        @JavascriptInterface
        public void loadUrl(String url, String tabKey) {
            runOnUiThread(() -> {
                boolean wasHome = onHomeScreen;
                onHomeScreen = false;
                updateContentHostMargins();
                if (uiWebView != null) uiWebView.setBackgroundColor(Color.TRANSPARENT);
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
                if (uiWebView != null) uiWebView.setBackgroundColor(bootBgColor);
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
                if (onHomeScreen && uiWebView != null) uiWebView.setBackgroundColor(bootBgColor);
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
                    uiWebView.evaluateJavascript("window.goHomeFromNative && window.goHomeFromNative()", null);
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
                if (origin.isEmpty()) {
                    uiWebView.evaluateJavascript("window.onNativeSiteStorageBytes && window.onNativeSiteStorageBytes(" + JSONObject.quote(fHost) + "," + fCookieBytes + ")", null);
                    return;
                }
                try {
                    WebStorage.getInstance().getUsageForOrigin(origin, usage -> {
                        long total = Math.max(0L, usage) + fCookieBytes;
                        uiWebView.evaluateJavascript(
                            "window.onNativeSiteStorageBytes && window.onNativeSiteStorageBytes(" + JSONObject.quote(fHost) + "," + total + ")", null
                        );
                    });
                } catch (Exception e) {
                    uiWebView.evaluateJavascript("window.onNativeSiteStorageBytes && window.onNativeSiteStorageBytes(" + JSONObject.quote(fHost) + "," + fCookieBytes + ")", null);
                }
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
                        uiWebView.evaluateJavascript("window.onNativeNotifPermChoice && window.onNativeNotifPermChoice(" + JSONObject.quote(host == null ? "" : host) + ",'allow')", null);
                    })
                    .setNegativeButton("Block", (d, w) -> {
                        if (activeContentWebView != null) {
                            activeContentWebView.evaluateJavascript("window.__lumenNotifResolve && window.__lumenNotifResolve('denied');", null);
                        }
                        uiWebView.evaluateJavascript("window.onNativeNotifPermChoice && window.onNativeNotifPermChoice(" + JSONObject.quote(host == null ? "" : host) + ",'block')", null);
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
                    String sub = (host != null && !host.isEmpty()) ? host : "Lumen Browser";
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
                    i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search in Lumen");
                    startActivityForResult(i, REQ_VOICE_SEARCH);
                } catch (Exception e) {
                    uiWebView.evaluateJavascript(
                        "window.onNativeVoiceUnavailable && window.onNativeVoiceUnavailable()", null
                    );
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
                            final String finalRef = refUri;
                            uiWebView.evaluateJavascript(
                                "window.onNativeDownloadStarted && window.onNativeDownloadStarted(" +
                                    JSONObject.quote(safe) + "," + JSONObject.quote(kb + " KB") + "," +
                                    JSONObject.quote(finalRef) + "," + JSONObject.quote("multipart/related") + ")", null
                            );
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
                        cm.setPrimaryClip(ClipData.newPlainText("Lumen", text));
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
                    if (uiWebView != null && payload.length() > 4) {
                        uiWebView.evaluateJavascript("if(window.onNativeMarketData) window.onNativeMarketData(" + payload + ");", null);
                    }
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
                        if (uiWebView != null && outArr.length() > 4) {
                            uiWebView.evaluateJavascript("if(window.onNativeNewsData) window.onNativeNewsData(\"" + safeCat + "\"," + outArr + ");", null);
                        }
                    });
                } catch (Throwable ignored) {}
            });
        }

        @JavascriptInterface
        public void showInterstitialAndOpen(String targetUrl) {
            runOnUiThread(() -> {
                final String safeUrl = targetUrl != null ? targetUrl : "";
                Runnable openTarget = () -> {
                    if (uiWebView != null && !safeUrl.isEmpty()) {
                        uiWebView.evaluateJavascript("if(window.openTrendingTarget) window.openTrendingTarget(" + JSONObject.quote(safeUrl) + ");", null);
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
        public void fetchYourDayAutoData() {
            if (suggestionExecutor == null) return;
            suggestionExecutor.execute(() -> {
                String cricketTitle = "";
                String cricketSub = "Tap for live scores & schedule";
                String cricketUrl = "https://m.cricbuzz.com/";
                try {
                    String rss = httpGetText("https://static.cricinfo.com/rss/livescores.xml", 5500);
                    Matcher im = Pattern.compile("<item>.*?<title>(?:<!\\[CDATA\\[)?([^<\\]]+)(?:\\]\\]>)?\\s*</title>.*?<link>([^<]+)</link>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE).matcher(rss);
                    if (im.find()) {
                        cricketTitle = im.group(1).replace("&amp;", "&").replace("&#39;", "'").trim();
                        String l = im.group(2).trim();
                        if (l.startsWith("http")) cricketUrl = l;
                        cricketSub = "ESPNcricinfo · Live Score";
                    }
                } catch (Throwable ignored) {}

                java.util.Calendar cal = java.util.Calendar.getInstance();
                String mm = String.format(java.util.Locale.US, "%02d", cal.get(java.util.Calendar.MONTH) + 1);
                String dd = String.format(java.util.Locale.US, "%02d", cal.get(java.util.Calendar.DAY_OF_MONTH));

                String festTitle = "";
                try {
                    String hJson = httpGetText("https://en.wikipedia.org/api/rest_v1/feed/onthisday/holidays/" + mm + "/" + dd, 5000);
                    Matcher hm = Pattern.compile("\"text\"\\s*:\\s*\"([^\"]{4,90})\"").matcher(hJson);
                    if (hm.find()) {
                        festTitle = hm.group(1).replace("\\\"", "\"").trim();
                    }
                } catch (Throwable ignored) {}

                String thisDayYear = "";
                String thisDayText = "";
                try {
                    String tJson = httpGetText("https://en.wikipedia.org/api/rest_v1/feed/onthisday/selected/" + mm + "/" + dd, 5000);
                    Matcher ym = Pattern.compile("\"text\"\\s*:\\s*\"([^\"]{10,160})\".*?\"year\"\\s*:\\s*(-?\\d+)", Pattern.DOTALL).matcher(tJson);
                    if (ym.find()) {
                        thisDayText = ym.group(1).replace("\\\"", "\"").trim();
                        thisDayYear = ym.group(2).trim();
                    }
                } catch (Throwable ignored) {}

                double goldUsdOz = fetchYahooPrice("GC=F");
                double silverUsdOz = fetchYahooPrice("SI=F");
                double usdInr = fetchYahooPrice("INR=X");
                if (usdInr <= 0) usdInr = 84.5;
                String gold10g = "";
                String silver1kg = "";
                if (goldUsdOz > 0) {
                    // 1 troy oz = 31.1035g; ~1.09x factor for India customs + GST estimate
                    long gInr = Math.round((goldUsdOz / 31.1035) * 10.0 * usdInr * 1.09);
                    gold10g = String.format(java.util.Locale.US, "%,d", gInr);
                }
                if (silverUsdOz > 0) {
                    long sInr = Math.round((silverUsdOz / 31.1035) * 1000.0 * usdInr * 1.09);
                    silver1kg = String.format(java.util.Locale.US, "%,d", sInr);
                }

                final String outJson = "{"
                    + "\"cricketTitle\":\"" + jsonEsc(cricketTitle) + "\","
                    + "\"cricketSub\":\"" + jsonEsc(cricketSub) + "\","
                    + "\"cricketUrl\":\"" + jsonEsc(cricketUrl) + "\","
                    + "\"festTitle\":\"" + jsonEsc(festTitle) + "\","
                    + "\"thisDayYear\":\"" + jsonEsc(thisDayYear) + "\","
                    + "\"thisDayText\":\"" + jsonEsc(thisDayText) + "\","
                    + "\"gold10g\":\"" + jsonEsc(gold10g) + "\","
                    + "\"silver1kg\":\"" + jsonEsc(silver1kg) + "\""
                    + "}";
                runOnUiThread(() -> {
                    if (uiWebView != null) {
                        uiWebView.evaluateJavascript("if(window.onNativeYourDayAuto) window.onNativeYourDayAuto(" + outJson + ");", null);
                    }
                });
            });
        }

        private double fetchYahooPrice(String sym) {
            try {
                String txt = httpGetText("https://query1.finance.yahoo.com/v8/finance/chart/" + sym + "?interval=1d&range=1d", 4500);
                Matcher m = Pattern.compile("\"regularMarketPrice\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)").matcher(txt);
                if (m.find()) return Double.parseDouble(m.group(1));
            } catch (Throwable ignored) {}
            return 0;
        }

        @JavascriptInterface
        public void fetchTrendingGallery() {
            if (suggestionExecutor == null) return;
            suggestionExecutor.execute(() -> {
                // 1. Fetch up to 6 distinct latest Photo Galleries from MovieTalkies (supports relative + absolute hrefs)
                StringBuilder galArr = new StringBuilder("[");
                int galCount = 0;
                try {
                    String listHtml = httpGetText("https://www.movietalkies.com/photo-gallery", 6500);
                    Matcher lm = Pattern.compile("href=[\"']((?:https?://(?:www\\.)?movietalkies\\.com)?/photo-gallery/[a-z0-9-]+-\\d+)[\"']", Pattern.CASE_INSENSITIVE).matcher(listHtml);
                    java.util.LinkedHashSet<String> urls = new java.util.LinkedHashSet<>();
                    while (lm.find() && urls.size() < 6) {
                        String u = lm.group(1).trim();
                        if (u.startsWith("/")) u = "https://www.movietalkies.com" + u;
                        urls.add(u);
                    }
                    if (urls.isEmpty()) {
                        urls.add("https://www.movietalkies.com/photo-gallery/jonita-gandhi-black-embellished-dress-quietly-bold-12860255");
                    }
                    java.util.HashSet<String> seenImgs = new java.util.HashSet<>();
                    for (String gu : urls) {
                        try {
                            String pageHtml = httpGetText(gu, 5000);
                            String img = extractMetaImage(pageHtml);
                            if (!img.isEmpty() && seenImgs.add(img)) {
                                if (galCount > 0) galArr.append(",");
                                galArr.append("{\"url\":\"").append(jsonEsc(gu)).append("\",\"img\":\"").append(jsonEsc(img)).append("\"}");
                                galCount++;
                            }
                        } catch (Throwable ignored) {}
                    }
                } catch (Throwable ignored) {}
                galArr.append("]");

                // 2. Fetch live YouTube RSS thumbnails (mqdefault.jpg = pure 16:9, zero black bars!)
                StringBuilder plArr = fetchYtFeedThumbs("https://www.youtube.com/feeds/videos.xml?channel_id=UCq-Fj5jknLsUf-MWSy4_brA", 5, false);
                StringBuilder mvArr = fetchYtFeedThumbs("https://www.youtube.com/feeds/videos.xml?channel_id=UC07J2Vs5OYLgLIQVPB2vwhQ", 5, false);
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
                runOnUiThread(() -> {
                    if (uiWebView != null) {
                        uiWebView.evaluateJavascript("if(window.onNativeGalleryData) window.onNativeGalleryData(" + outJson + ");", null);
                    }
                });
            });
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
            java.util.LinkedHashSet<String> vids = new java.util.LinkedHashSet<>();
            // Verified PG-13 Bollywood actress red-carpet / glamour Shorts first for high engagement & exact thumb-to-video match
            vids.add("5X60xmwKCRs");
            vids.add("scnX6ha3sVU");
            vids.add("YYm1RWm7mPg");
            vids.add("jYXZPpvEaa4");
            vids.add("n403JXX7RXQ");
            // Append live Shorts from YouTube Shorts-only UUSH RSS playlists (Zoom News glamour & Zee Music Shorts)
            String[] shortFeeds = new String[]{
                "https://www.youtube.com/feeds/videos.xml?playlist_id=UUSH-HEBjd4vEvhDfPMzvt76Eg",
                "https://www.youtube.com/feeds/videos.xml?playlist_id=UUSHFFbwnve3yF62-tVXkTyHqg"
            };
            for (String feed : shortFeeds) {
                if (vids.size() >= 10) break;
                try {
                    String xml = httpGetText(feed, 5000);
                    Matcher vm = Pattern.compile("<yt:videoId>([^<]+)</yt:videoId>", Pattern.CASE_INSENSITIVE).matcher(xml);
                    while (vm.find() && vids.size() < 10) {
                        String vid = vm.group(1).trim();
                        if (!vid.isEmpty()) vids.add(vid);
                    }
                } catch (Throwable ignored) {}
            }
            StringBuilder arr = new StringBuilder("[");
            int cnt = 0;
            for (String vid : vids) {
                String thumb = "https://i.ytimg.com/vi/" + vid + "/mqdefault.jpg";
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
                        String u = pm.group(0).replace("/236x/", "/474x/");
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
                Matcher vm = Pattern.compile("<yt:videoId>([^<]+)</yt:videoId>", Pattern.CASE_INSENSITIVE).matcher(xml);
                while (vm.find() && cnt < maxItems) {
                    String vid = vm.group(1).trim();
                    if (vid.isEmpty()) continue;
                    String thumb = "https://i.ytimg.com/vi/" + vid + "/mqdefault.jpg";
                    String link = (asShorts ? "https://m.youtube.com/shorts/" : "https://m.youtube.com/watch?v=") + vid;
                    if (cnt > 0) arr.append(",");
                    arr.append("{\"url\":\"").append(jsonEsc(link)).append("\",\"img\":\"").append(jsonEsc(thumb)).append("\"}");
                    cnt++;
                }
            } catch (Throwable ignored) {}
            arr.append("]");
            return arr;
        }
    }
}
