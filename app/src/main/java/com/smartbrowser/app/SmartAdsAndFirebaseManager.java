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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Modular AdMob (Test Ads enabled) & UMP Privacy Consent Manager.
 * Firebase has been removed cleanly.
 */
public final class SmartAdsAndFirebaseManager {
    public static final boolean FORCE_TEST_ADS = true;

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
        // Firebase removed cleanly; keep method signature for compatibility.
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
                    if (!isPrivacyOptionsRequired()) {
                        startMobileAdsIfAllowed(act, bgExecutor, mainHandler, cb);
                    }
                }
            );
            if (umpConsentInformation.canRequestAds()) {
                startMobileAdsIfAllowed(act, bgExecutor, mainHandler, cb);
            } else if (mainHandler != null) {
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
