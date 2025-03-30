package com.ads.control.admob;


import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;

import com.ads.control.ads.AperoAd;
import com.ads.control.event.FirebaseAnalyticsUtil;
import com.ads.control.listener.UMPResultListener;
import com.google.android.ump.ConsentDebugSettings;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by lamlt on 01/11/2023.
 */
public class AdsConsentManager {
    private static String TAG = "AdsConsentManager";
    private ConsentInformation consentInformation;
    private Activity activity;

    private final AtomicBoolean isCallbackUMPSuccess = new AtomicBoolean(false);


    public AdsConsentManager(Activity activity) {
        this.activity = activity;
    }

    public void requestUMP(UMPResultListener umpResultListener) {
        requestUMP(false, "", false, umpResultListener);
    }

    public void requestUMP(Boolean enableDebug, String testDevice, Boolean resetData, UMPResultListener umpResultListener) {

        ConsentRequestParameters.Builder builder = new ConsentRequestParameters.Builder();
        if (enableDebug) {
            ConsentDebugSettings debugSettings = new ConsentDebugSettings.Builder(activity)
                    .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                    .addTestDeviceHashedId(testDevice)
                    .build();
            builder.setConsentDebugSettings(debugSettings);
        }
        ConsentRequestParameters params = builder
                .setTagForUnderAgeOfConsent(false)
                .build();

        consentInformation = UserMessagingPlatform.getConsentInformation(activity);
        if (resetData)
            consentInformation.reset();
        consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                () -> {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                            activity,
                            loadAndShowError -> {
                                if (loadAndShowError != null) {
                                    // Consent gathering failed.
                                    Log.w(TAG, String.format("%s: %s",
                                            loadAndShowError.getErrorCode(),
                                            loadAndShowError.getMessage()));
                                    Bundle bundle = new Bundle();
                                    bundle.putInt("error_code", loadAndShowError.getErrorCode());
                                    bundle.putString("error_msg", loadAndShowError.getMessage());
                                    FirebaseAnalyticsUtil.logEventTracking(activity, "ump_consent_failed", bundle);
                                }
                                Bundle bundle = new Bundle();
                                bundle.putBoolean("consent", getConsentResult(activity));
                                FirebaseAnalyticsUtil.logEventTracking(activity, "ump_consent_result", bundle);
                                if (!isCallbackUMPSuccess.getAndSet(true)) {
                                    umpResultListener.onCheckUMPSuccess(getConsentResult(activity));
                                    AperoAd.getInstance().initAdsNetwork();
                                }
                            }
                    );
                },
                requestConsentError -> {
                    // Consent gathering failed.
                    Log.w(TAG, String.format("%s: %s",
                            requestConsentError.getErrorCode(),
                            requestConsentError.getMessage()));
                    Bundle bundle = new Bundle();
                    bundle.putInt("error_code", requestConsentError.getErrorCode());
                    bundle.putString("error_msg", requestConsentError.getMessage());
//                    FirebaseAnalyticsUtil.logEventTracking(activity, "ump_request_failed", bundle);
                    if (!isCallbackUMPSuccess.getAndSet(true)) {
                        umpResultListener.onCheckUMPSuccess(getConsentResult(activity));
                        AperoAd.getInstance().initAdsNetwork();
                    }
                });
        if (consentInformation.canRequestAds()) {
            if (!isCallbackUMPSuccess.getAndSet(true)) {
                umpResultListener.onCheckUMPSuccess(getConsentResult(activity));
                AperoAd.getInstance().initAdsNetwork();
            }
        }
    }

    public void showPrivacyOption(Activity activity, UMPResultListener umpResultListener) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity, formError -> {
            if (formError != null) {
                // Consent gathering failed.
                Log.w(TAG, String.format("%s: %s",
                        formError.getErrorCode(),
                        formError.getMessage()));
                FirebaseAnalyticsUtil.logEventTracking(activity, "ump_consent_failed", new Bundle());
            }
            if (getConsentResult(activity)) {
                AperoAd.getInstance().initAdsNetwork();
            }
            Bundle bundle = new Bundle();
            bundle.putBoolean("consent", getConsentResult(activity));
            FirebaseAnalyticsUtil.logEventTracking(activity, "ump_consent_result", bundle);
            umpResultListener.onCheckUMPSuccess(getConsentResult(activity));
        });
    }



/*    public boolean canRequestAds() {
        if (consentInformation == null)
            return true;
        return consentInformation.canRequestAds();
    }*/

    /**
     * @param context
     * @return
     */
    public static boolean getConsentResult(Context context) {
//        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences sharedPref =  context.getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE);

        String purposeConsents = sharedPref.getString("IABTCF_PurposeConsents", "");
        Log.d(TAG, "consentResult: " + purposeConsents);
        // Purposes are zero-indexed. Index 0 contains information about Purpose 1.
        if (!purposeConsents.isEmpty()) {
            String purposeOneString = String.valueOf(purposeConsents.charAt(0));
            boolean hasConsentForPurposeOne = purposeOneString.equals("1");
            return hasConsentForPurposeOne;
        }
        return true;
    }
}
