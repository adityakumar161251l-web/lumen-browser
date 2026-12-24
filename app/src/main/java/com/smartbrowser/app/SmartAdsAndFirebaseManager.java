package com.smartbrowser.app;

import android.app.Activity;
import android.os.Handler;
import android.util.Log;
import android.widget.Toast;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Modular AdMob, UMP Privacy Consent (v4.0.0) & Firebase Suite Manager (v1.0.85).
 * Includes safe non-EEA fallback so AdMob initializes reliably after a phone factory reset.
 */
public final class SmartAdsAndFirebaseManager {
    // v1.0.98: Test Ads enabled per user request for safe testing (flip to false before store release)
    public static final boolean FORCE_TEST_ADS = false;

    public static final String NATIVE_UNIT_ID = (FORCE_TEST_ADS || BuildConfig.DEBUG)
        ? "ca-app-pub-3940256099942544/2247696110"
        : "ca-app-pub-5893817975557872/5182633666";

    public static final String INTERSTITIAL_UNIT_ID = (FORCE_TEST_ADS || BuildConfig.DEBUG)
        ? "ca-app-pub-3940256099942544/1033173712"
        : "ca-app-pub-5893817975557872/3510459342";

    public interface Callbacks {
        void onRemoteAdsChanged(boolean enabled);
        void onForceUpdatePrompt(String title, String message, String updateUrl);
        void onLoadNativeAd();
        void onLoadInterstitialAd();
    }

    public FirebaseAnalytics firebaseAnalytics = null;
    public FirebaseRemoteConfig firebaseRemoteConfig = null;
    public volatile boolean remoteAdsEnabled = true;
    private ConsentInformation umpConsentInformation = null;
    private final AtomicBoolean mobileAdsInitialized = new AtomicBoolean(false);

    public boolean isPrivacyOptionsRequired() {
        try {
            return umpConsentInformation != null
                && umpConsentInformation.getPrivacyOptionsRequirementStatus()
                    == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public void showPrivacyOptionsForm(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        try {
            UserMessagingPlatform.showPrivacyOptionsForm(act, formError -> {
                if (formError != null) {
                    Toast.makeText(act, "Could not open privacy options", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Throwable ignored) {}
    }

    public void initFirebaseSuite(final Activity act, final Callbacks cb) {
        if (act == null) return;
        try {
            firebaseAnalytics = FirebaseAnalytics.getInstance(act);
        } catch (Throwable ignored) {}
        try {
            FirebaseCrashlytics cr = FirebaseCrashlytics.getInstance();
            cr.setCrashlyticsCollectionEnabled(true);
            cr.setCustomKey("app_version", BuildConfig.VERSION_NAME);
        } catch (Throwable ignored) {}
        try {
            FirebaseMessaging.getInstance().subscribeToTopic("all_users");
        } catch (Throwable ignored) {}
        try {
            firebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
            FirebaseRemoteConfigSettings cfgSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600L)
                .build();
            firebaseRemoteConfig.setConfigSettingsAsync(cfgSettings);
            HashMap<String, Object> defaults = new HashMap<>();
            defaults.put("ads_enabled", true);
            defaults.put("min_version_code", 0L);
            defaults.put("update_title", "Update Available");
            defaults.put("update_message", "");
            defaults.put("update_url", "");
            firebaseRemoteConfig.setDefaultsAsync(defaults);
            firebaseRemoteConfig.fetchAndActivate().addOnCompleteListener(act, task -> {
                try {
                    boolean adsOn = firebaseRemoteConfig.getBoolean("ads_enabled");
                    remoteAdsEnabled = adsOn;
                    if (cb != null) cb.onRemoteAdsChanged(adsOn);
                    long minVer = firebaseRemoteConfig.getLong("min_version_code");
                    String updMsg = firebaseRemoteConfig.getString("update_message");
                    String updUrl = firebaseRemoteConfig.getString("update_url");
                    String updTitle = firebaseRemoteConfig.getString("update_title");
                    if (minVer > (long) BuildConfig.VERSION_CODE && updMsg != null && !updMsg.trim().isEmpty()) {
                        String ft = (updTitle != null && !updTitle.trim().isEmpty()) ? updTitle.trim() : "Update Available";
                        String fm = updMsg.trim();
                        String fu = updUrl != null ? updUrl.trim() : "";
                        if (cb != null) cb.onForceUpdatePrompt(ft, fm, fu);
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    public void startMobileAdsIfAllowed(
            final Activity act,
            final ExecutorService bgExecutor,
            final Handler mainHandler,
            final Callbacks cb) {
        if (act == null || !remoteAdsEnabled || act.isFinishing() || act.isDestroyed()) return;
        if (!mobileAdsInitialized.compareAndSet(false, true)) return;
        if (bgExecutor == null) return;
        bgExecutor.execute(() -> {
            try {
                RequestConfiguration reqCfg = new RequestConfiguration.Builder()
                    .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_T)
                    .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_FALSE)
                    .build();
                MobileAds.setRequestConfiguration(reqCfg);
                MobileAds.initialize(act, status -> {
                    if (remoteAdsEnabled && !act.isFinishing() && !act.isDestroyed() && mainHandler != null && cb != null) {
                        mainHandler.postDelayed(() -> {
                            if (remoteAdsEnabled && !act.isFinishing() && !act.isDestroyed()) {
                                cb.onLoadNativeAd();
                            }
                        }, 450L);
                        mainHandler.postDelayed(() -> {
                            if (remoteAdsEnabled && !act.isFinishing() && !act.isDestroyed()) {
                                cb.onLoadInterstitialAd();
                            }
                        }, 1600L);
                    }
                });
            } catch (Throwable ignored) {}
        });
    }

    public void initConsentAndAds(
            final Activity act,
            final ExecutorService bgExecutor,
            final Handler mainHandler,
            final Callbacks cb) {
        initFirebaseSuite(act, cb);
        if (act == null) return;
        try {
            ConsentRequestParameters params = new ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
                .build();
            umpConsentInformation = UserMessagingPlatform.getConsentInformation(act);
            umpConsentInformation.requestConsentInfoUpdate(
                act,
                params,
                () -> {
                    if (act.isFinishing() || act.isDestroyed()) return;
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                        act,
                        formError -> {
                            boolean canReq = umpConsentInformation != null && umpConsentInformation.canRequestAds();
                            if (canReq || (formError != null && !isPrivacyOptionsRequired())) {
                                startMobileAdsIfAllowed(act, bgExecutor, mainHandler, cb);
                            }
                        }
                    );
                },
                requestConsentError -> {
                    Log.w("SmartUMP", "Consent update error: " + (requestConsentError != null ? requestConsentError.getMessage() : "unknown"));
                    // Non-EEA / reset-device safe fallback so AdMob never stays permanently dead
                    if (!isPrivacyOptionsRequired()) {
                        startMobileAdsIfAllowed(act, bgExecutor, mainHandler, cb);
                    }
                }
            );
            if (umpConsentInformation.canRequestAds()) {
                startMobileAdsIfAllowed(act, bgExecutor, mainHandler, cb);
            } else if (mainHandler != null) {
                // Safety timeout fallback if UMP callback stalls on a freshly reset device (non-EEA only)
                mainHandler.postDelayed(() -> {
                    if (!mobileAdsInitialized.get() && !isPrivacyOptionsRequired() && !act.isFinishing() && !act.isDestroyed()) {
                        startMobileAdsIfAllowed(act, bgExecutor, mainHandler, cb);
                    }
                }, 4000L);
            }
        } catch (Throwable t) {
            Log.w("SmartUMP", "UMP init fallback", t);
            startMobileAdsIfAllowed(act, bgExecutor, mainHandler, cb);
        }
    }
}
