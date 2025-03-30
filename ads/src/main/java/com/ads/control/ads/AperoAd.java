package com.ads.control.ads;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringDef;
import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.RecyclerView;

import com.adjust.sdk.Adjust;
import com.adjust.sdk.AdjustAttribution;
import com.adjust.sdk.AdjustConfig;
import com.adjust.sdk.AdjustEventFailure;
import com.adjust.sdk.AdjustEventSuccess;
import com.adjust.sdk.AdjustSessionFailure;
import com.adjust.sdk.AdjustSessionSuccess;
import com.adjust.sdk.LogLevel;
import com.adjust.sdk.OnAttributionChangedListener;
import com.adjust.sdk.OnEventTrackingFailedListener;
import com.adjust.sdk.OnEventTrackingSucceededListener;
import com.adjust.sdk.OnSessionTrackingFailedListener;
import com.adjust.sdk.OnSessionTrackingSucceededListener;
import com.ads.control.R;
import com.ads.control.admob.Admob;
import com.ads.control.admob.AdsConsentManager;
import com.ads.control.admob.AppOpenManager;
import com.ads.control.ads.nativeAds.AperoAdAdapter;
import com.ads.control.ads.nativeAds.AperoAdPlacer;
import com.ads.control.ads.wrapper.ApAdError;
import com.ads.control.ads.wrapper.ApAdValue;
import com.ads.control.ads.wrapper.ApInterstitialAd;
import com.ads.control.ads.wrapper.ApInterstitialPriorityAd;
import com.ads.control.ads.wrapper.ApNativeAd;
import com.ads.control.ads.wrapper.ApRewardAd;
import com.ads.control.ads.wrapper.ApRewardItem;
import com.ads.control.applovin.AppLovin;
import com.ads.control.applovin.AppLovinCallback;
import com.ads.control.applovin.AppOpenMax;
import com.ads.control.billing.AppPurchase;
import com.ads.control.broadcast.FacebookBroadcastReceiver;
import com.ads.control.config.AperoAdConfig;
import com.ads.control.event.AperoLogEventManager;
import com.ads.control.event.FirebaseAnalyticsUtil;
import com.ads.control.funtion.AdCallback;
import com.ads.control.funtion.RewardCallback;
import com.ads.control.listener.UMPResultListener;
import com.ads.control.util.AppUtil;
import com.ads.control.util.SharePreferenceUtils;
import com.applovin.mediation.MaxAd;
import com.applovin.mediation.MaxAdListener;
import com.applovin.mediation.MaxError;
import com.applovin.mediation.MaxReward;
import com.applovin.mediation.ads.MaxInterstitialAd;
import com.applovin.mediation.ads.MaxRewardedAd;
import com.applovin.mediation.nativeAds.MaxNativeAdView;
import com.applovin.mediation.nativeAds.adPlacer.MaxAdPlacer;
import com.applovin.mediation.nativeAds.adPlacer.MaxRecyclerAdapter;
import com.facebook.FacebookSdk;
import com.facebook.appevents.AppEventsLogger;
import com.facebook.appevents.FlushResult;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd;
import com.google.android.ump.ConsentDebugSettings;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicBoolean;

public class AperoAd {
    public static final String TAG_ADJUST = "AperoAdjust";
    public static final String TAG = "AperoAd";
    private static volatile AperoAd INSTANCE;
    private AperoAdConfig adConfig;
    private AperoInitCallback initCallback;
    private Boolean initAdSuccess = false;
    private FacebookBroadcastReceiver myBroadcastReceiver;
    private StringBuilder messages = new StringBuilder("");

    private Boolean enableDebugMediation = false;
    private Application application;



    private final AtomicBoolean isMobileAdsInitializeCalled = new AtomicBoolean(false);

    public static synchronized AperoAd getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new AperoAd();
        }
        return INSTANCE;
    }

    /**
     * Set count click to show ads interstitial when call showInterstitialAdByTimes()
     *
     * @param countClickToShowAds - default = 3
     */
    public void setCountClickToShowAds(int countClickToShowAds) {
        Admob.getInstance().setNumToShowAds(countClickToShowAds);
        AppLovin.getInstance().setNumShowAds(countClickToShowAds);
    }

    /**
     * Set count click to show ads interstitial when call showInterstitialAdByTimes()
     *
     * @param countClickToShowAds Default value = 3
     * @param currentClicked      Default value = 0
     */
    public void setCountClickToShowAds(int countClickToShowAds, int currentClicked) {
        Admob.getInstance().setNumToShowAds(countClickToShowAds, currentClicked);
        AppLovin.getInstance().setNumToShowAds(countClickToShowAds, currentClicked);
    }


    /**
     * @param context
     * @param adConfig AperoAdConfig object used for SDK initialisation
     */
    public void init(Application context, AperoAdConfig adConfig) {
        init(context, adConfig, false);
    }

    /**
     * @param context
     * @param adConfig             AperoAdConfig object used for SDK initialisation
     * @param enableDebugMediation set show Mediation Debugger - use only for Max Mediation
     */
    public void init(Application context, AperoAdConfig adConfig, Boolean enableDebugMediation) {
        if (adConfig == null) {
            throw new RuntimeException("cant not set AperoAdConfig null");
        }
        this.application = context;
        this.adConfig = adConfig;
        AppUtil.VARIANT_DEV = adConfig.isVariantDev();
        this.enableDebugMediation = enableDebugMediation;
        Log.i(TAG, "Config variant dev: " + AppUtil.VARIANT_DEV);
        Log.i(TAG, "init adjust");
        if (adConfig.getAdjustConfig()!=null)
        setupAdjust(adConfig.isVariantDev(), adConfig.getAdjustConfig().getAdjustToken());




        FacebookSdk.sdkInitialize(context);

        FacebookBroadcastReceiver.FacebookBroadcastReceiverCallback facebookBroadcastReceiverCallback = (result) -> {
            if (result == FlushResult.SUCCESS) {
                messages.append(context.getString(R.string.init_fb_success)).append("\n\n");
            } else {
                messages.append(context.getString(R.string.init_fb_fail)).append("\n\n");
            }
            messages.append(context.getString(R.string.fb_ctoken))
                    .append(FacebookSdk.getClientToken()).append("\n\n");
            messages.append(context.getString(R.string.fb_appid))
                    .append(FacebookSdk.getApplicationId()).append("\n\n");
            AppUtil.messageInit.postValue(String.valueOf(messages));
            LocalBroadcastManager.getInstance(context).unregisterReceiver(myBroadcastReceiver);
        };
        myBroadcastReceiver = new FacebookBroadcastReceiver();
        myBroadcastReceiver.setFacebookBroadcastReceiver(facebookBroadcastReceiverCallback);
        LocalBroadcastManager.getInstance(context).registerReceiver(myBroadcastReceiver,
                new IntentFilter(AppEventsLogger.ACTION_APP_EVENTS_FLUSHED));

    }

/*

    public void requestUMPAndInitAds(Activity activity, Boolean enableDebug, String testDevice, Boolean resetData, UMPResultListener umpResultListener){
        if (adsConsentManager!=null){
            adsConsentManager.requestUMP(activity, enableDebug,testDevice,resetData,new UMPResultListener(){
                @Override
                public void onCheckUMPSuccess(boolean canRequestAds) {
                    initAdsNetwork();
                    umpResultListener.onCheckUMPSuccess(canRequestAds);
                }
            });
        }else {
            initAdsNetwork();
            umpResultListener.onCheckUMPSuccess(true);
        }
    }
*/

    public void initAdsNetwork() {
        if (isMobileAdsInitializeCalled.getAndSet(true)) {
            return;
        }
        Log.d(TAG, "initAdsNetwork");
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().init(application, new AppLovinCallback() {
                    @Override
                    public void initAppLovinSuccess() {
                        super.initAppLovinSuccess();
                        initAdSuccess = true;
                        if (initCallback != null)
                            initCallback.initAdSuccess();
                        if (adConfig.isEnableAdResume()) {
                            AppOpenMax.getInstance().init(adConfig.getApplication(), adConfig.getIdAdResume());
                        }
                    }
                }, this.enableDebugMediation);
                break;
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().init(application, adConfig.getListDeviceTest());
                if (adConfig.isEnableAdResume()) {
                    AppOpenManager.getInstance().init(adConfig.getApplication(), adConfig.getIdAdResume());
                    if (adConfig.getIdAdResumeHigh() != null && !adConfig.getIdAdResumeHigh().isEmpty()) {
                        AppOpenManager.getInstance().setAppResumeAdHighId(adConfig.getIdAdResumeHigh());
                    }
                    if (adConfig.getIdAdResumeMedium() != null && !adConfig.getIdAdResumeMedium().isEmpty()) {
                        AppOpenManager.getInstance().setAppResumeAdMediumId(adConfig.getIdAdResumeMedium());
                    }
                }

                initAdSuccess = true;
                if (initCallback != null)
                    initCallback.initAdSuccess();
                break;
        }
    }

    public int getMediationProvider() {
        return adConfig.getMediationProvider();
    }

    public void setInitCallback(AperoInitCallback initCallback) {
        this.initCallback = initCallback;
        if (initAdSuccess)
            initCallback.initAdSuccess();
    }

    private void setupAdjust(Boolean buildDebug, String adjustToken) {

        String environment = buildDebug ? AdjustConfig.ENVIRONMENT_SANDBOX : AdjustConfig.ENVIRONMENT_PRODUCTION;
        Log.i("Application", "setupAdjust: " + environment);
        AdjustConfig config = new AdjustConfig(adConfig.getApplication(), adjustToken, environment);

        // Change the log level.
        config.setLogLevel(LogLevel.VERBOSE);
        config.setPreinstallTrackingEnabled(true);
        config.setOnAttributionChangedListener(new OnAttributionChangedListener() {
            @Override
            public void onAttributionChanged(AdjustAttribution attribution) {
                Log.d(TAG_ADJUST, "Attribution callback called!");
                Log.d(TAG_ADJUST, "Attribution: " + attribution.toString());
            }
        });

        // Set event success tracking delegate.
        config.setOnEventTrackingSucceededListener(new OnEventTrackingSucceededListener() {
            @Override
            public void onFinishedEventTrackingSucceeded(AdjustEventSuccess eventSuccessResponseData) {
                Log.d(TAG_ADJUST, "Event success callback called!");
                Log.d(TAG_ADJUST, "Event success data: " + eventSuccessResponseData.toString());
                messages.append(eventSuccessResponseData.toString()).append("\n\n");
                AppUtil.messageInit.postValue(String.valueOf(messages));
            }

        });
        // Set event failure tracking delegate.
        config.setOnEventTrackingFailedListener(new OnEventTrackingFailedListener() {
            @Override
            public void onFinishedEventTrackingFailed(AdjustEventFailure eventFailureResponseData) {
                Log.d(TAG_ADJUST, "Event failure callback called!");
                Log.d(TAG_ADJUST, "Event failure data: " + eventFailureResponseData.toString());
            }
        });

        // Set session success tracking delegate.
        config.setOnSessionTrackingSucceededListener(new OnSessionTrackingSucceededListener() {
            @Override
            public void onFinishedSessionTrackingSucceeded(AdjustSessionSuccess sessionSuccessResponseData) {
                Log.d(TAG_ADJUST, "Session success callback called!");
                Log.d(TAG_ADJUST, "Session success data: " + sessionSuccessResponseData.toString());
            }
        });

        // Set session failure tracking delegate.
        config.setOnSessionTrackingFailedListener(new OnSessionTrackingFailedListener() {
            @Override
            public void onFinishedSessionTrackingFailed(AdjustSessionFailure sessionFailureResponseData) {
                Log.d(TAG_ADJUST, "Session failure callback called!");
                Log.d(TAG_ADJUST, "Session failure data: " + sessionFailureResponseData.toString());
            }
        });


        config.setSendInBackground(true);
        Adjust.onCreate(config);
        adConfig.getApplication().registerActivityLifecycleCallbacks(new AdjustLifecycleCallbacks());

        if (config.isValid()) {
            messages.append(config.context.getString(R.string.init_adjust_success)).append("\n\n");
        } else {
            messages.append(config.context.getString(R.string.init_adjust_fail)).append("\n\n");
        }
        messages.append(config.context.getString(R.string.adjust_token))
                .append(adjustToken).append("\n\n");
        messages.append(config.context.getString(R.string.adjust_env))
                .append(environment).append("\n\n");
    }

    private static final class AdjustLifecycleCallbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            Adjust.onResume();
        }

        @Override
        public void onActivityPaused(Activity activity) {
            Adjust.onPause();
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }
    }

    public AperoAdConfig getAdConfig() {
        return adConfig;
    }

    public void loadBanner(final Activity mActivity, String id) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadBanner(mActivity, id);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadBanner(mActivity, id);
        }
    }

    public void loadBanner(final Activity mActivity, String id, final AperoAdCallback adCallback) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadBanner(mActivity, id, new AdCallback() {
                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        adCallback.onAdLoaded();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adCallback.onAdClicked();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        adCallback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        adCallback.onAdImpression();
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadBanner(mActivity, id, new AdCallback() {
                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        adCallback.onAdLoaded();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adCallback.onAdClicked();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        adCallback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        adCallback.onAdImpression();
                    }
                });
        }
    }

    public void loadCollapsibleBanner(final Activity activity, String id, String gravity, AdCallback adCallback) {
        Admob.getInstance().loadCollapsibleBanner(activity, id, gravity, adCallback);
    }

    public void loadBannerFragment(final Activity mActivity, String id, final View rootView) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadBannerFragment(mActivity, id, rootView);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadBannerFragment(mActivity, id, rootView);
        }
    }

    public void loadBannerFragment(final Activity mActivity, String id, final View rootView, final AdCallback adCallback) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadBannerFragment(mActivity, id, rootView, adCallback);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadBannerFragment(mActivity, id, rootView, adCallback);
        }
    }

    public void requestLoadBanner(final Activity activity, @NotNull String idBannerAd, final AdCallback adCallback) {
        if (adConfig.getMediationProvider() == AperoAdConfig.PROVIDER_ADMOB) {
            Admob.getInstance().requestLoadBanner(activity, idBannerAd, adCallback, false, Admob.BANNER_INLINE_LARGE_STYLE);
        } else {
            AppLovin.getInstance().requestLoadBanner(activity, idBannerAd, adCallback);
        }
    }

    public void populateUnifiedBannerAdView(final Activity mActivity, final AdView adView, final FrameLayout adContainer) {
        if (adConfig.getMediationProvider() == AperoAdConfig.PROVIDER_ADMOB) {
            Admob.getInstance().populateUnifiedBannerAdView(mActivity, adView, adContainer);
        } else {
            /*no op*/
        }
    }

    public void loadCollapsibleBannerFragment(final Activity mActivity, String id, final View rootView, String gravity, AdCallback adCallback) {
        Admob.getInstance().loadCollapsibleBannerFragment(mActivity, id, rootView, gravity, adCallback);
    }

//    public void loadBanner(final Activity mActivity, String id, final AperoAdCallback callback) {
//        switch (adConfig.getMediationProvider()) {
//            case AperoAdConfig.PROVIDER_ADMOB:
//                Admob.getInstance().loadBanner(mActivity, id , new AdCallback(){
//                    @Override
//                    public void onAdClicked() {
//                        super.onAdClicked();
//                        callback.onAdClicked();
//                    }
//                });
//                break;
//            case AperoAdConfig.PROVIDER_MAX:
//                AppLovin.getInstance().loadBanner(mActivity, id, new AppLovinCallback(){
//
//                });
//        }
//    }

    public void loadSplashInterstitialAds(final Context context, String id, long timeOut, long timeDelay, AperoAdCallback adListener) {
        loadSplashInterstitialAds(context, id, timeOut, timeDelay, true, adListener);
    }

    public void loadSplashInterPriority3SameTime(final Context context,
                                                 String idAdsPriority,
                                                 String idAdsMedium,
                                                 String idAdsNormal,
                                                 long timeOut,
                                                 long timeDelay,
                                                 boolean showSplashIfReady,
                                                 AperoAdCallback adListener) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadInterSplashPriority3SameTime(context, idAdsPriority, idAdsMedium, idAdsNormal, timeOut, timeDelay, adListener);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadSplashInterstitialAds(context, idAdsNormal, timeOut, timeDelay, new AppLovinCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        adListener.onAdFailedToLoad(new ApAdError(i));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        adListener.onAdLoaded();
                    }

                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        adListener.onAdSplashReady();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (adListener != null) {
                            adListener.onAdClicked();
                        }
                    }
                });
        }
    }

    public void loadSplashInterPriority3Alternate(final Context context,
                                                  String idAdsPriority,
                                                  String idAdsMedium,
                                                  String idAdsNormal,
                                                  long timeOut, long timeDelay,
                                                  AperoAdCallback adListener) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadInterSplashPriority3Alternate(context, idAdsPriority, idAdsMedium, idAdsNormal, timeOut, timeDelay, adListener);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadSplashInterstitialAds(context, idAdsNormal, timeOut, timeDelay, new AppLovinCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        adListener.onAdFailedToLoad(new ApAdError(i));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        adListener.onAdLoaded();
                    }

                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        adListener.onAdSplashReady();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (adListener != null) {
                            adListener.onAdClicked();
                        }
                    }
                });
        }
    }

    public void onShowSplashPriority3(AppCompatActivity activity, AperoAdCallback adListener) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().onShowSplashPriority3(activity, new AperoAdCallback() {
                    @Override
                    public void onAdPriorityMediumFailedToShow(@Nullable ApAdError adError) {
                        super.onAdPriorityMediumFailedToShow(adError);
                        Log.e(TAG, "onAdPriorityMediumFailedToShow1: ");
                    }

                    @Override
                    public void onAdPriorityFailedToShow(@Nullable ApAdError adError) {
                        super.onAdPriorityFailedToShow(adError);
                        Log.e(TAG, "onAdPriorityFailedToShow: ");
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable ApAdError adError) {
                        super.onAdFailedToShow(adError);
                        Log.e(TAG, "onAdFailedToShow: ");
                    }

                    @Override
                    public void onNextAction() {
                        super.onNextAction();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adListener.onAdClicked();
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().onShowSplash(activity, new AppLovinCallback() {
                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                    }

                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adListener.onAdClicked();
                    }
                });

        }
    }


    public void onCheckShowSplashPriority3WhenFail(AppCompatActivity activity, AperoAdCallback callback,
                                                   int timeDelay) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().onCheckShowSplashPriority3WhenFail(activity, new AperoAdCallback() {
                    @Override
                    public void onNextAction() {
                        super.onAdClosed();
                        callback.onNextAction();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        callback.onAdClicked();
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        callback.onAdImpression();
                    }

                    @Override
                    public void onAdPriorityFailedToShow(@Nullable ApAdError adError) {
                        super.onAdPriorityFailedToShow(adError);
                        callback.onAdPriorityFailedToShow(adError);
                    }

                    @Override
                    public void onAdPriorityMediumFailedToShow(@Nullable ApAdError adError) {
                        super.onAdPriorityMediumFailedToShow(adError);
                        callback.onAdPriorityMediumFailedToShow(adError);
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable ApAdError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(adError);
                    }
                }, timeDelay);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().onCheckShowSplashWhenFail(activity, new AppLovinCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        callback.onNextAction();
                    }


                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        callback.onAdLoaded();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(new ApAdError(adError));
                    }
                }, timeDelay);
        }
    }

    public void loadSplashInterstitialAds(final Context context, String id, long timeOut, long timeDelay, boolean showSplashIfReady, AperoAdCallback adListener) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadSplashInterstitialAds(context, id, timeOut, timeDelay, showSplashIfReady, new AdCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                    }

                    @Override
                    public void onNextAction() {
                        super.onNextAction();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        adListener.onAdFailedToLoad(new ApAdError(i));

                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));

                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        adListener.onAdLoaded();
                    }

                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        adListener.onAdSplashReady();
                    }


                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (adListener != null) {
                            adListener.onAdClicked();
                        }
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadSplashInterstitialAds(context, id, timeOut, timeDelay, showSplashIfReady, new AppLovinCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        adListener.onAdFailedToLoad(new ApAdError(i));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        adListener.onAdLoaded();
                    }

                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        adListener.onAdSplashReady();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (adListener != null) {
                            adListener.onAdClicked();
                        }
                    }
                });
        }
    }

    public void loadSplashInterPrioritySameTime(final Context context, String idAdsPriority, String idAdsNormal, long timeOut, long timeDelay, boolean showSplashIfReady, AperoAdCallback adListener) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadInterSplashPrioritySameTime(context, idAdsPriority, idAdsNormal, timeOut, timeDelay, showSplashIfReady, adListener);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadSplashInterstitialAds(context, idAdsNormal, timeOut, timeDelay, showSplashIfReady, new AppLovinCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        adListener.onAdFailedToLoad(new ApAdError(i));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        adListener.onAdLoaded();
                    }

                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        adListener.onAdSplashReady();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (adListener != null) {
                            adListener.onAdClicked();
                        }
                    }
                });
        }
    }

    public void loadSplashInterPriorityAlternate(final Context context, String idAdsPriority, String idAdsNormal, long timeOut, long timeDelay, boolean showSplashIfReady, AperoAdCallback adListener) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadInterSplashPriorityAlternate(context, idAdsPriority, idAdsNormal, timeOut, timeDelay, showSplashIfReady, adListener);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadSplashInterstitialAds(context, idAdsNormal, timeOut, timeDelay, showSplashIfReady, new AppLovinCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        adListener.onAdFailedToLoad(new ApAdError(i));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        adListener.onAdLoaded();
                    }

                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        adListener.onAdSplashReady();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (adListener != null) {
                            adListener.onAdClicked();
                        }
                    }
                });
        }
    }

    private boolean isFinishLoadNativeAdPriority = false;
    private boolean isFinishLoadNativeAdMedium = false;
    private boolean isFinishLoadNativeAdNormal = false;
    private ApNativeAd apNativeAdNormal = null;
    private ApNativeAd apNativeAdMedium = null;

    public void loadNativePrioritySameTime(final Activity activity, String idAdPriority, String idAdNormal, int layoutCustomNative, AperoAdCallback adCallback) {
        isFinishLoadNativeAdPriority = false;
        isFinishLoadNativeAdNormal = false;
        apNativeAdNormal = null;
        loadNativeAdResultCallback(activity, idAdPriority, layoutCustomNative, new AperoAdCallback() {
                    @Override
                    public void onNativeAdLoaded(@NonNull ApNativeAd nativeAd) {
                        super.onNativeAdLoaded(nativeAd);
                        Log.d(TAG, "onNativeAdLoaded: loadAdNativeLanguageSametime priority");
                        adCallback.onNativeAdLoaded(nativeAd);
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable ApAdError adError) {
                        super.onAdFailedToLoad(adError);
                        Log.e(TAG, "onAdFailedToLoad: loadAdNativeLanguageSametime priority - " + adError.getMessage());
                        if (isFinishLoadNativeAdNormal) {
                            if (apNativeAdNormal != null) {
                                adCallback.onNativeAdLoaded(apNativeAdNormal);
                            } else {
                                adCallback.onAdFailedToLoad(adError);
                            }
                        } else {
                            isFinishLoadNativeAdPriority = true;
                        }
                    }
                }
        );
        loadNativeAdResultCallback(activity, idAdNormal, layoutCustomNative, new AperoAdCallback() {
                    @Override
                    public void onNativeAdLoaded(@NonNull ApNativeAd nativeAd) {
                        super.onNativeAdLoaded(nativeAd);
                        Log.d(TAG, "onNativeAdLoaded: loadAdNativeLanguageSametime normal");
                        if (isFinishLoadNativeAdPriority) {
                            adCallback.onNativeAdLoaded(nativeAd);
                        } else {
                            isFinishLoadNativeAdNormal = true;
                            apNativeAdNormal = nativeAd;
                        }
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable ApAdError adError) {
                        super.onAdFailedToLoad(adError);
                        Log.e(TAG, "onAdFailedToLoad: loadAdNativeLanguageSametime normal - " + adError.getMessage());
                        if (isFinishLoadNativeAdPriority) {
                            adCallback.onAdFailedToLoad(adError);
                        } else {
                            isFinishLoadNativeAdNormal = true;
                            apNativeAdNormal = null;
                        }
                    }
                }
        );
    }

    public void loadNativePriorityAlternate(final Activity activity, String idAdPriority, String idAdNormal, int layoutCustomNative, AperoAdCallback adCallback) {
        loadNativeAdResultCallback(
                activity,
                idAdPriority,
                layoutCustomNative,
                new AperoAdCallback() {
                    @Override
                    public void onNativeAdLoaded(@NonNull ApNativeAd nativeAd) {
                        super.onNativeAdLoaded(nativeAd);
                        Log.d(TAG, "onNativeAdLoaded: loadAdNativeLanguageAlternate priority");
                        adCallback.onNativeAdLoaded(nativeAd);
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable ApAdError adError) {
                        super.onAdFailedToLoad(adError);
                        Log.e(TAG, "onAdFailedToLoad: loadAdNativeLanguageAlternate priority - " + adError.getMessage());
                        loadNativeAdResultCallback(
                                activity,
                                idAdNormal,
                                layoutCustomNative,
                                new AperoAdCallback() {
                                    @Override
                                    public void onNativeAdLoaded(@NonNull ApNativeAd nativeAd) {
                                        super.onNativeAdLoaded(nativeAd);
                                        Log.d(TAG, "onNativeAdLoaded: loadAdNativeLanguageAlternate normal");
                                        adCallback.onNativeAdLoaded(nativeAd);
                                    }

                                    @Override
                                    public void onAdFailedToLoad(@Nullable ApAdError adError) {
                                        super.onAdFailedToLoad(adError);
                                        Log.e(TAG, "onAdFailedToLoad: loadAdNativeLanguageAlternate normal - " + adError.getMessage());
                                        adCallback.onAdFailedToLoad(adError);
                                    }
                                }
                        );
                    }
                }
        );
    }

    public void loadNative3SameTime(final Activity activity, String idAdPriority, String idAdMedium, String idAdNormal, int layoutCustomNative, AperoAdCallback adCallback) {
        isFinishLoadNativeAdPriority = false;
        isFinishLoadNativeAdMedium = false;
        isFinishLoadNativeAdNormal = false;

        apNativeAdMedium = null;
        apNativeAdNormal = null;
        loadNativeAdResultCallback(activity, idAdPriority, layoutCustomNative, new AperoAdCallback() {
                    @Override
                    public void onNativeAdLoaded(@NonNull ApNativeAd nativeAd) {
                        super.onNativeAdLoaded(nativeAd);
                        Log.d(TAG, "onNativeAdLoaded: loadAdNative3Sametime priority");
                        adCallback.onNativeAdLoaded(nativeAd);
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adCallback.onAdClicked();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable ApAdError adError) {
                        super.onAdFailedToLoad(adError);
                        Log.e(TAG, "onAdFailedToLoad: loadAdNative3Sametime priority - " + adError.getMessage());
                        if (isFinishLoadNativeAdMedium) {
                            if (apNativeAdMedium != null) {
                                adCallback.onNativeAdLoaded(apNativeAdMedium);
                            } else {
                                if (isFinishLoadNativeAdNormal) {
                                    if (apNativeAdNormal != null) {
                                        adCallback.onNativeAdLoaded(apNativeAdNormal);
                                    } else {
                                        adCallback.onAdFailedToLoad(adError);
                                    }
                                } else {
                                    isFinishLoadNativeAdPriority = true;
                                }
                            }
                        } else {
                            isFinishLoadNativeAdPriority = true;
                        }
                    }
                }
        );
        loadNativeAdResultCallback(activity, idAdMedium, layoutCustomNative, new AperoAdCallback() {
                    @Override
                    public void onNativeAdLoaded(@NonNull ApNativeAd nativeAd) {
                        super.onNativeAdLoaded(nativeAd);
                        Log.d(TAG, "onNativeAdLoaded: loadAdNative3Sametime medium");
                        if (isFinishLoadNativeAdPriority) {
                            adCallback.onNativeAdLoaded(nativeAd);
                        } else {
                            apNativeAdMedium = nativeAd;
                            isFinishLoadNativeAdMedium = true;
                        }
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adCallback.onAdClicked();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable ApAdError adError) {
                        super.onAdFailedToLoad(adError);
                        Log.e(TAG, "onAdFailedToLoad: loadAdNative3Sametime medium - " + adError.getMessage());
                        if (isFinishLoadNativeAdPriority && isFinishLoadNativeAdNormal) {
                            if (apNativeAdNormal != null) {
                                adCallback.onNativeAdLoaded(apNativeAdNormal);
                            } else {
                                adCallback.onAdFailedToLoad(adError);
                            }
                        } else {
                            apNativeAdMedium = null;
                            isFinishLoadNativeAdMedium = true;
                        }
                    }
                }
        );
        loadNativeAdResultCallback(activity, idAdNormal, layoutCustomNative, new AperoAdCallback() {
                    @Override
                    public void onNativeAdLoaded(@NonNull ApNativeAd nativeAd) {
                        super.onNativeAdLoaded(nativeAd);
                        Log.d(TAG, "onNativeAdLoaded: loadAdNative3Sametime normal");
                        if (isFinishLoadNativeAdPriority && isFinishLoadNativeAdMedium && apNativeAdMedium == null) {
                            adCallback.onNativeAdLoaded(nativeAd);
                        } else {
                            apNativeAdNormal = nativeAd;
                            isFinishLoadNativeAdNormal = true;
                        }
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adCallback.onAdClicked();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable ApAdError adError) {
                        super.onAdFailedToLoad(adError);
                        Log.e(TAG, "onAdFailedToLoad: loadAdNative3Sametime normal - " + adError.getMessage());
                        if (isFinishLoadNativeAdPriority && isFinishLoadNativeAdMedium && apNativeAdMedium == null) {
                            adCallback.onAdFailedToLoad(adError);
                        } else {
                            apNativeAdNormal = null;
                            isFinishLoadNativeAdNormal = true;
                        }
                    }
                }
        );
    }

    public void loadNative3Alternate(final Activity activity, String idAdPriority, String idAdMedium, String idAdNormal, int layoutCustomNative, AperoAdCallback adCallback) {
        loadNativeAdResultCallback(
                activity,
                idAdPriority,
                layoutCustomNative,
                new AperoAdCallback() {
                    @Override
                    public void onNativeAdLoaded(@NonNull ApNativeAd nativeAd) {
                        super.onNativeAdLoaded(nativeAd);
                        Log.d(TAG, "onNativeAdLoaded: loadAdNative3Alternate priority");
                        adCallback.onNativeAdLoaded(nativeAd);
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adCallback.onAdClicked();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable ApAdError adError) {
                        super.onAdFailedToLoad(adError);
                        Log.e(TAG, "onAdFailedToLoad: loadAdNative3Alternate priority - " + adError.getMessage());
                        loadNativeAdResultCallback(
                                activity,
                                idAdMedium,
                                layoutCustomNative,
                                new AperoAdCallback() {
                                    @Override
                                    public void onNativeAdLoaded(@NonNull ApNativeAd nativeAd) {
                                        super.onNativeAdLoaded(nativeAd);
                                        Log.d(TAG, "onNativeAdLoaded: loadAdNative3Alternate medium");
                                        adCallback.onNativeAdLoaded(nativeAd);
                                    }

                                    @Override
                                    public void onAdClicked() {
                                        super.onAdClicked();
                                        adCallback.onAdClicked();
                                    }

                                    @Override
                                    public void onAdFailedToLoad(@Nullable ApAdError adError) {
                                        super.onAdFailedToLoad(adError);
                                        Log.e(TAG, "onAdFailedToLoad: loadAdNative3Alternate medium - " + adError.getMessage());
                                        loadNativeAdResultCallback(
                                                activity,
                                                idAdNormal,
                                                layoutCustomNative,
                                                new AperoAdCallback() {
                                                    @Override
                                                    public void onNativeAdLoaded(@NonNull ApNativeAd nativeAd) {
                                                        super.onNativeAdLoaded(nativeAd);
                                                        Log.d(TAG, "onNativeAdLoaded: loadAdNative3Alternate normal");
                                                        adCallback.onNativeAdLoaded(nativeAd);
                                                    }

                                                    @Override
                                                    public void onAdClicked() {
                                                        super.onAdClicked();
                                                        adCallback.onAdClicked();
                                                    }

                                                    @Override
                                                    public void onAdFailedToLoad(@Nullable ApAdError adError) {
                                                        super.onAdFailedToLoad(adError);
                                                        Log.e(TAG, "onAdFailedToLoad: loadAdNative3Alternate normal - " + adError.getMessage());
                                                        adCallback.onAdFailedToLoad(adError);
                                                    }
                                                }
                                        );
                                    }
                                }
                        );
                    }
                }
        );
    }

    private boolean isFinishLoadAdAppOpenHigh = false;
    private boolean isFinishLoadAdAppOpenMedium = false;
    private boolean isFinishLoadAdAppOpenNormal = false;
    private boolean isShowedAdAppOpen = false;

    public void loadAppOpenSplash3SameTime(final Context context, String normalAdId, long timeOut, long timeDelay, boolean showSplashIfReady, AperoAdCallback adListener) {
        if (adConfig.getMediationProvider() == AperoAdConfig.PROVIDER_ADMOB) {
            isFinishLoadAdAppOpenHigh = false;
            isFinishLoadAdAppOpenMedium = false;
            isFinishLoadAdAppOpenNormal = false;
            isShowedAdAppOpen = false;
            AppOpenManager.getInstance().loadAdAppOpen3High(context, timeDelay, timeOut, false, new AperoAdCallback() {
                @Override
                public void onAdSplashPriorityReady() {
                    super.onAdSplashPriorityReady();
                    Log.e(TAG, "onAdSplashPriorityReady:");
                    isFinishLoadAdAppOpenHigh = true;
                    if (showSplashIfReady) {
                        showAppOpenSplash3SameTime(context, adListener);
                    } else {
                        adListener.onAdSplashPriorityReady();
                        adListener.onAppOpenAdHighLoad(AppOpenManager.getInstance().getAdAppOpen3High());
                    }
                }

                @Override
                public void onNextAction() {
                    super.onNextAction();
                    isFinishLoadAdAppOpenHigh = true;
                }

                @Override
                public void onAdPriorityFailedToLoad(@Nullable ApAdError adError) {
                    super.onAdPriorityFailedToLoad(adError);
                    Log.e(TAG, "onAdPriorityFailedToLoad:");
                    adListener.onAdPriorityFailedToLoad(adError);
                    isFinishLoadAdAppOpenHigh = true;
                    checkAllAdAppOpen3LoadFail(adListener);
                }

            });
            AppOpenManager.getInstance().loadAdAppOpen3Medium(context, timeDelay, timeOut, false, new AperoAdCallback() {
                @Override
                public void onAdSplashPriorityMediumReady() {
                    super.onAdSplashPriorityMediumReady();
                    Log.e(TAG, "onAdSplashPriorityMediumReady: ");
                    isFinishLoadAdAppOpenMedium = true;
                    if (showSplashIfReady) {
                        showAppOpenSplash3SameTime(context, adListener);

                    } else {
                        adListener.onAdSplashPriorityMediumReady();
                        adListener.onAppOpenAdMediumLoad(AppOpenManager.getInstance().getAdAppOpen3Medium());
                    }
                }

                @Override
                public void onNextAction() {
                    super.onNextAction();
                    isFinishLoadAdAppOpenMedium = true;
                }

                @Override
                public void onAdPriorityMediumFailedToLoad(@Nullable ApAdError adError) {
                    super.onAdPriorityMediumFailedToLoad(adError);
                    Log.e(TAG, "onAdPriorityMediumFailedToLoad: ");
                    adListener.onAdPriorityMediumFailedToLoad(adError);
                    isFinishLoadAdAppOpenMedium = true;
                    checkAllAdAppOpen3LoadFail(adListener);
                }
            });
            Admob.getInstance().loadSplashInterstitialAds(context, normalAdId, timeOut, timeDelay, false, new AdCallback() {
                @Override
                public void onAdSplashReady() {
                    super.onAdSplashReady();
                    isFinishLoadAdAppOpenNormal = true;
                    Log.e(TAG, "onAdSplashReady: ");
                    if (showSplashIfReady) {
                        showAppOpenSplash3SameTime(context, adListener);
                    } else {
                        adListener.onAdSplashReady();
                        adListener.onInterstitialLoad(new ApInterstitialAd(Admob.getInstance().getmInterstitialSplash()));
                    }

                }

                @Override
                public void onNextAction() {
                    super.onNextAction();
                    isFinishLoadAdAppOpenNormal = true;
                }

                @Override
                public void onAdFailedToLoad(@Nullable LoadAdError i) {
                    super.onAdFailedToLoad(i);
                    isFinishLoadAdAppOpenNormal = true;
                    Log.e(TAG, "onAdFailedToLoad: ");
                    adListener.onAdFailedToLoad(new ApAdError(i));
                    checkAllAdAppOpen3LoadFail(adListener);
                }
            });
        }
    }

    private void showAppOpenSplash3SameTime(Context context, AperoAdCallback adListener) {
        if (isShowedAdAppOpen) return;
        if (isFinishLoadAdAppOpenHigh
                && AppOpenManager.getInstance().getAdAppOpen3High() != null) {
            isShowedAdAppOpen = true;
            AppOpenManager.getInstance().showAdAppOpen3High(context, setAppOpen3ShowCallBack(adListener));
            Log.e(TAG, "showAppOpenSplash3SameTime: ad Priority");
        } else if (isFinishLoadAdAppOpenHigh
                && isFinishLoadAdAppOpenMedium
                && AppOpenManager.getInstance().getAdAppOpen3Medium() != null) {
            isShowedAdAppOpen = true;
            AppOpenManager.getInstance().showAdAppOpen3Medium(context, setAppOpen3ShowCallBack(adListener));
            Log.e(TAG, "showAppOpenSplash3SameTime: ad Priority Medium");
        } else if (isFinishLoadAdAppOpenHigh
                && isFinishLoadAdAppOpenMedium
                && isFinishLoadAdAppOpenNormal
                && Admob.getInstance().getmInterstitialSplash() != null) {
            isShowedAdAppOpen = true;
            Log.e(TAG, "showAppOpenSplash3SameTime: ad normal");
            Admob.getInstance().onShowSplash((AppCompatActivity) context, new AdCallback() {
                @Override
                public void onAdFailedToShow(@Nullable AdError adError) {
                    super.onAdFailedToShow(adError);
                    Log.e(TAG, "onAdFailedToShow: ");
                    adListener.onAdFailedToShow(new ApAdError(adError));
                    isShowedAdAppOpen = false;
                }

                @Override
                public void onInterstitialShow() {
                    super.onInterstitialShow();
                    adListener.onInterstitialShow();
                }

                @Override
                public void onNextAction() {
                    super.onNextAction();
                    adListener.onNextAction();
                }

                @Override
                public void onAdClosed() {
                    super.onAdClosed();
                    adListener.onAdClosed();
                }

                @Override
                public void onAdImpression() {
                    super.onAdImpression();
                    adListener.onAdImpression();
                }

                @Override
                public void onAdClicked() {
                    super.onAdClicked();
                    adListener.onAdClicked();
                }
            });
        }
    }

    private void checkAllAdAppOpen3LoadFail(AperoAdCallback adListener) {
        if (isFinishLoadAdAppOpenHigh
                && AppOpenManager.getInstance().getAdAppOpen3High() == null
                && isFinishLoadAdAppOpenMedium
                && AppOpenManager.getInstance().getAdAppOpen3Medium() == null
                && isFinishLoadAdAppOpenNormal
                && Admob.getInstance().getmInterstitialSplash() == null) {
            adListener.onNextAction();
        }
    }

    public void onCheckShowedAppOpen3WhenFail(Context context, int timeDelay, boolean showSplashIfReady, AperoAdCallback adListener) {
        new Handler(context.getMainLooper()).postDelayed(() -> {
            if (!isShowedAdAppOpen
                    && showSplashIfReady) {
                showAppOpenSplash3SameTime(context, adListener);
                checkAllAdAppOpen3LoadFail(adListener);
            } else {
                adListener.onNextAction();
            }
        }, timeDelay);
    }

    private AperoAdCallback setAppOpen3ShowCallBack(AperoAdCallback adListener) {
        return new AperoAdCallback() {
            @Override
            public void onNextAction() {
                super.onNextAction();
                adListener.onNextAction();
            }

            @Override
            public void onAdClosed() {
                super.onAdClosed();
                adListener.onAdClosed();
            }

            @Override
            public void onAdPriorityFailedToShow(@Nullable ApAdError adError) {
                super.onAdPriorityFailedToShow(adError);
                Log.e(TAG, "onAdPriorityFailedToShow: ");
                adListener.onAdPriorityFailedToShow(adError);
                isShowedAdAppOpen = false;
            }

            @Override
            public void onAdPriorityMediumFailedToShow(@Nullable ApAdError adError) {
                super.onAdPriorityMediumFailedToShow(adError);
                Log.e(TAG, "onAdPriorityMediumFailedToShow: ");
                adListener.onAdPriorityMediumFailedToShow(adError);
                isShowedAdAppOpen = false;
            }

            @Override
            public void onAdImpression() {
                super.onAdImpression();
                adListener.onAdImpression();
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                adListener.onAdClicked();
            }
        };
    }

    private boolean isFinishedLoadInter = false;
    private boolean isShowInter = false;

    public void loadAppOpenSplashSameTime(
            final Context context,
            String interId,
            long timeOut,
            long timeDelay,
            boolean showSplashIfReady,
            AperoAdCallback adListener
    ) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                isFinishedLoadInter = false;
                isShowInter = false;
                Admob.getInstance().loadSplashInterstitialAds(context, interId, timeOut, timeDelay, false, new AdCallback() {
                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        isFinishedLoadInter = true;
                        if (isShowInter) {
                            if (showSplashIfReady) {
                                Admob.getInstance().onShowSplash((AppCompatActivity) context, new AdCallback() {
                                    @Override
                                    public void onAdFailedToShow(@Nullable AdError adError) {
                                        super.onAdFailedToShow(adError);
                                        adListener.onAdFailedToShow(new ApAdError(adError));
                                    }

                                    @Override
                                    public void onNextAction() {
                                        super.onNextAction();
                                        adListener.onNextAction();
                                    }

                                    @Override
                                    public void onAdClosed() {
                                        super.onAdClosed();
                                        adListener.onAdClosed();
                                    }

                                    @Override
                                    public void onAdImpression() {
                                        super.onAdImpression();
                                        adListener.onAdImpression();
                                    }

                                    @Override
                                    public void onAdClicked() {
                                        super.onAdClicked();
                                        adListener.onAdClicked();
                                    }
                                });
                            } else {
                                adListener.onInterstitialLoad(new ApInterstitialAd(Admob.getInstance().getmInterstitialSplash()));
                            }
                        }
                    }

                    @Override
                    public void onNextAction() {
                        super.onNextAction();
                        isFinishedLoadInter = true;
                        if (isShowInter) {
                            adListener.onNextAction();
                        }
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        isFinishedLoadInter = true;
                        if (isShowInter) {
                            adListener.onAdFailedToLoad(new ApAdError(i));
                        }
                    }
                });
                AppOpenManager.getInstance().loadOpenAppAdSplash(context, timeDelay, timeOut, showSplashIfReady, new AdCallback() {
                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        if (isFinishedLoadInter) {
                            if (Admob.getInstance().getmInterstitialSplash() != null) {
                                if (showSplashIfReady) {
                                    Admob.getInstance().onShowSplash((AppCompatActivity) context, new AdCallback() {
                                        @Override
                                        public void onAdFailedToShow(@Nullable AdError adError) {
                                            super.onAdFailedToShow(adError);
                                            adListener.onAdFailedToShow(new ApAdError(adError));
                                        }

                                        @Override
                                        public void onNextAction() {
                                            super.onNextAction();
                                            adListener.onNextAction();
                                        }

                                        @Override
                                        public void onAdClosed() {
                                            super.onAdClosed();
                                            adListener.onAdClosed();
                                        }

                                        @Override
                                        public void onAdImpression() {
                                            super.onAdImpression();
                                            adListener.onAdImpression();
                                        }

                                        @Override
                                        public void onAdClicked() {
                                            super.onAdClicked();
                                            adListener.onAdClicked();
                                        }
                                    });
                                } else {
                                    adListener.onInterstitialLoad(new ApInterstitialAd(Admob.getInstance().getmInterstitialSplash()));
                                }
                            } else {
                                adListener.onAdFailedToLoad(new ApAdError(i));
                            }
                        } else {
                            isShowInter = true;
                        }
                    }

                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        adListener.onAdSplashReady();
                    }

                    @Override
                    public void onNextAction() {
                        super.onNextAction();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adListener.onAdClicked();
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        adListener.onAdImpression();
                    }

                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadSplashInterstitialAds(context, interId, timeOut, timeDelay, showSplashIfReady, new AppLovinCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        adListener.onAdFailedToLoad(new ApAdError(i));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        adListener.onAdLoaded();
                    }

                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        adListener.onAdSplashReady();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (adListener != null) {
                            adListener.onAdClicked();
                        }
                    }
                });
        }
    }

    public void loadAppOpenSplashAlternate(
            final Context context,
            String interId,
            long timeOut,
            long timeDelay,
            boolean showSplashIfReady,
            AperoAdCallback adListener
    ) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                AppOpenManager.getInstance().loadOpenAppAdSplash(context, timeDelay, timeOut, showSplashIfReady, new AdCallback() {
                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        adListener.onAdSplashReady();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        Admob.getInstance().loadSplashInterstitialAds(context, interId, timeOut, timeDelay, false, new AdCallback() {
                            @Override
                            public void onAdSplashReady() {
                                super.onAdSplashReady();
                                if (showSplashIfReady) {
                                    Admob.getInstance().onShowSplash((AppCompatActivity) context, new AdCallback() {
                                        @Override
                                        public void onAdClosed() {
                                            super.onAdClosed();
                                            adListener.onAdClosed();
                                        }

                                        @Override
                                        public void onAdFailedToShow(@Nullable AdError adError) {
                                            super.onAdFailedToShow(adError);
                                            adListener.onAdFailedToShow(new ApAdError(adError));
                                        }

                                        @Override
                                        public void onAdImpression() {
                                            super.onAdImpression();
                                            adListener.onAdImpression();
                                        }

                                        @Override
                                        public void onAdClicked() {
                                            super.onAdClicked();
                                            adListener.onAdClicked();
                                        }

                                        @Override
                                        public void onNextAction() {
                                            super.onNextAction();
                                            adListener.onNextAction();
                                        }
                                    });
                                } else {
                                    adListener.onInterstitialLoad(new ApInterstitialAd(Admob.getInstance().getmInterstitialSplash()));
                                }
                            }

                            @Override
                            public void onNextAction() {
                                super.onNextAction();
                                adListener.onAdFailedToLoad(null);
                            }
                        });
                    }

                    @Override
                    public void onNextAction() {
                        super.onNextAction();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        adListener.onAdImpression();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adListener.onAdClicked();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadSplashInterstitialAds(context, interId, timeOut, timeDelay, showSplashIfReady, new AppLovinCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        adListener.onAdFailedToLoad(new ApAdError(i));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        adListener.onAdLoaded();
                    }

                    @Override
                    public void onAdSplashReady() {
                        super.onAdSplashReady();
                        adListener.onAdSplashReady();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (adListener != null) {
                            adListener.onAdClicked();
                        }
                    }
                });
        }
    }


    public void onShowSplash(AppCompatActivity activity, AperoAdCallback adListener) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().onShowSplash(activity, new AdCallback() {
                            @Override
                            public void onAdFailedToShow(@Nullable AdError adError) {
                                super.onAdFailedToShow(adError);
                                adListener.onAdFailedToShow(new ApAdError(adError));
                            }

                            @Override
                            public void onAdClosed() {
                                super.onAdClosed();
                                adListener.onAdClosed();
                            }

                            @Override
                            public void onNextAction() {
                                super.onNextAction();
                                adListener.onNextAction();
                            }

                            @Override
                            public void onAdImpression() {
                                super.onAdImpression();
                                adListener.onAdImpression();
                            }

                            @Override
                            public void onAdClicked() {
                                super.onAdClicked();
                                adListener.onAdClicked();
                            }
                        }
                );
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().onShowSplash(activity, new AppLovinCallback() {
                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                    }

                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                        adListener.onNextAction();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        adListener.onAdClicked();
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        adListener.onAdImpression();
                    }
                });

        }
    }

    public void onShowSplashPriority(AppCompatActivity activity, AperoAdCallback adListener) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().onShowSplashPriority(activity, new AdCallback() {
                            @Override
                            public void onAdFailedToShow(@Nullable AdError adError) {
                                super.onAdFailedToShow(adError);
                                adListener.onAdFailedToShow(new ApAdError(adError));
                            }

                            @Override
                            public void onAdClosed() {
                                super.onAdClosed();
                                adListener.onAdClosed();
                            }

                            @Override
                            public void onNextAction() {
                                super.onNextAction();
                                adListener.onNextAction();
                            }


                            @Override
                            public void onAdImpression() {
                                super.onAdImpression();
                                adListener.onAdImpression();
                            }

                            @Override
                            public void onAdClicked() {
                                super.onAdClicked();
                                adListener.onAdClicked();
                            }
                        }
                );
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().onShowSplash(activity, new AppLovinCallback() {
                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                    }

                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        adListener.onAdClosed();
                        adListener.onNextAction();
                    }

                });

        }
    }

    /**
     * Called  on Resume - SplashActivity
     * It call reshow ad splash when ad splash show fail in background
     *
     * @param activity
     * @param callback
     * @param timeDelay time delay before call show ad splash (ms)
     */
    public void onCheckShowSplashWhenFail(AppCompatActivity activity, AperoAdCallback callback,
                                          int timeDelay) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().onCheckShowSplashWhenFail(activity, new AdCallback() {
                    @Override
                    public void onNextAction() {
                        super.onAdClosed();
                        callback.onNextAction();
                    }


                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        callback.onAdLoaded();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(new ApAdError(adError));
                    }

                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        callback.onAdClosed();
                    }
                }, timeDelay);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().onCheckShowSplashWhenFail(activity, new AppLovinCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        callback.onNextAction();
                    }


                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        callback.onAdLoaded();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(new ApAdError(adError));
                    }
                }, timeDelay);
        }
    }

    public void onCheckShowSplashPriorityWhenFail(AppCompatActivity activity, AperoAdCallback callback,
                                                  int timeDelay) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().onCheckShowSplashPriorityWhenFail(activity, new AdCallback() {
                    @Override
                    public void onNextAction() {
                        super.onAdClosed();
                        callback.onNextAction();
                    }


                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        callback.onAdLoaded();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(new ApAdError(adError));
                    }
                }, timeDelay);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().onCheckShowSplashWhenFail(activity, new AppLovinCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        callback.onNextAction();
                    }


                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        callback.onAdLoaded();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(new ApAdError(adError));
                    }
                }, timeDelay);
        }
    }

    public void loadPriorityInterstitialAds(Context context,
                                            ApInterstitialPriorityAd apInterstitialPriorityAd,
                                            AperoAdCallback aperoAdCallback) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB: {
                loadPriorityInterstitialAdsFromAdmob(context, apInterstitialPriorityAd, aperoAdCallback);
                return;
            }
            case AperoAdConfig.PROVIDER_MAX: {
                loadPriorityInterstitialAdsFromMax(context, apInterstitialPriorityAd, aperoAdCallback);
                return;
            }
            default:
                break;
        }

    }

    private int highPriorityErrorLoadCount = 1;
    private int mediumPriorityErrorLoadCount = 1;
    private int normalPriorityErrorLoadCount = 1;

    private void loadPriorityInterstitialAdsFromAdmob(Context context,
                                                      ApInterstitialPriorityAd apInterstitialPriorityAd,
                                                      AperoAdCallback aperoAdCallback) {
        highPriorityErrorLoadCount = 1;
        mediumPriorityErrorLoadCount = 1;
        normalPriorityErrorLoadCount = 1;
        if (!apInterstitialPriorityAd.getHighPriorityId().isEmpty()
                && !apInterstitialPriorityAd.getHighPriorityInterstitialAd().isReady()
        ) {
            loadAdsInterHighPriority(context, apInterstitialPriorityAd, aperoAdCallback);
        }
        if (!apInterstitialPriorityAd.getMediumPriorityId().isEmpty()
                && !apInterstitialPriorityAd.getMediumPriorityInterstitialAd().isReady()
        ) {
            loadInterMediumPriority(context, apInterstitialPriorityAd, aperoAdCallback);
        }

        if (!apInterstitialPriorityAd.getNormalPriorityId().isEmpty()
                && !apInterstitialPriorityAd.getNormalPriorityInterstitialAd().isReady()
        ) {
            loadInterNormalPriority(context, apInterstitialPriorityAd, aperoAdCallback);
        }
    }

    private void loadInterNormalPriority(Context context, ApInterstitialPriorityAd apInterstitialPriorityAd, AperoAdCallback aperoAdCallback) {
        Admob.getInstance().getInterstitialAds(context, apInterstitialPriorityAd.getNormalPriorityId(), new AdCallback() {
            @Override
            public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                super.onInterstitialLoad(interstitialAd);
                Log.d(TAG, "onInterstitialLoad idAdsNormalPriority");
                apInterstitialPriorityAd.getNormalPriorityInterstitialAd().setInterstitialAd(interstitialAd);
                aperoAdCallback.onInterstitialLoad(apInterstitialPriorityAd.getNormalPriorityInterstitialAd());
            }

            @Override
            public void onAdFailedToLoad(@Nullable LoadAdError i) {
                super.onAdFailedToLoad(i);
                Log.e(TAG, "onAdFailedToLoad: idAdsNormalPriority: " + i);
                if (normalPriorityErrorLoadCount < adConfig.getNumberOfTimesReloadAds()) {
                    normalPriorityErrorLoadCount++;
                    loadInterNormalPriority(context, apInterstitialPriorityAd, aperoAdCallback);
                } else {
                    aperoAdCallback.onAdFailedToLoad(new ApAdError(i));
                }
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                aperoAdCallback.onAdClicked();
            }

            @Override
            public void onAdImpression() {
                super.onAdImpression();
                aperoAdCallback.onAdImpression();
            }
        });
    }

    private void loadInterMediumPriority(Context context, ApInterstitialPriorityAd apInterstitialPriorityAd, AperoAdCallback aperoAdCallback) {
        Admob.getInstance().getInterstitialAds(context, apInterstitialPriorityAd.getMediumPriorityId(), new AdCallback() {
            @Override
            public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                super.onInterstitialLoad(interstitialAd);
                Log.d(TAG, "onInterstitialLoad idAdsMediumPriority");
                apInterstitialPriorityAd.getMediumPriorityInterstitialAd().setInterstitialAd(interstitialAd);
                aperoAdCallback.onInterPriorityMediumLoaded(apInterstitialPriorityAd.getMediumPriorityInterstitialAd());
            }

            @Override
            public void onAdFailedToLoad(@Nullable LoadAdError i) {
                super.onAdFailedToLoad(i);
                Log.e(TAG, "onAdFailedToLoad: idAdsMediumPriority : " + i);
                if (mediumPriorityErrorLoadCount < adConfig.getNumberOfTimesReloadAds()) {
                    mediumPriorityErrorLoadCount++;
                    loadInterMediumPriority(context, apInterstitialPriorityAd, aperoAdCallback);
                } else {
                    aperoAdCallback.onAdPriorityMediumFailedToLoad(new ApAdError(i));
                }

            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                aperoAdCallback.onAdClicked();
            }

            @Override
            public void onAdImpression() {
                super.onAdImpression();
                aperoAdCallback.onAdImpression();
            }
        });
    }

    private void loadAdsInterHighPriority(Context context, ApInterstitialPriorityAd apInterstitialPriorityAd, AperoAdCallback aperoAdCallback) {
        Admob.getInstance().getInterstitialAds(context, apInterstitialPriorityAd.getHighPriorityId(), new AdCallback() {
            @Override
            public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                super.onInterstitialLoad(interstitialAd);
                Log.d(TAG, "onInterstitialLoad idAdsHighPriority");
                apInterstitialPriorityAd.getHighPriorityInterstitialAd().setInterstitialAd(interstitialAd);
                aperoAdCallback.onInterPriorityLoaded(apInterstitialPriorityAd.getHighPriorityInterstitialAd());
            }

            @Override
            public void onAdFailedToLoad(@Nullable LoadAdError i) {
                super.onAdFailedToLoad(i);
                Log.e(TAG, "onAdFailedToLoad: idAdsHighPriority :  " + i);
                if (highPriorityErrorLoadCount < adConfig.getNumberOfTimesReloadAds()) {
                    highPriorityErrorLoadCount++;
                    loadAdsInterHighPriority(context, apInterstitialPriorityAd, aperoAdCallback);
                } else {
                    aperoAdCallback.onAdPriorityFailedToLoad(new ApAdError(i));
                }
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                aperoAdCallback.onAdClicked();
            }

            @Override
            public void onAdImpression() {
                super.onAdImpression();
                aperoAdCallback.onAdImpression();
            }
        });
    }

    private void loadPriorityInterstitialAdsFromMax(Context context,
                                                    ApInterstitialPriorityAd apInterstitialPriorityAd,
                                                    AperoAdCallback aperoAdCallback) {
        ApInterstitialAd apInterstitialAd = new ApInterstitialAd();
        MaxInterstitialAd maxInterstitialAd = AppLovin.getInstance().getInterstitialAds(context, apInterstitialPriorityAd.getHighPriorityId());
        maxInterstitialAd.setListener(new MaxAdListener() {
            @Override
            public void onAdLoaded(MaxAd ad) {
                Log.d(TAG, "Max onInterstitialLoad: ");
                apInterstitialAd.setMaxInterstitialAd(maxInterstitialAd);
                aperoAdCallback.onInterstitialLoad(apInterstitialAd);
            }

            @Override
            public void onAdDisplayed(MaxAd ad) {
            }

            @Override
            public void onAdHidden(MaxAd ad) {
                aperoAdCallback.onAdClosed();
            }

            @Override
            public void onAdClicked(MaxAd ad) {
                aperoAdCallback.onAdClicked();
            }

            @Override
            public void onAdLoadFailed(String adUnitId, MaxError error) {
                aperoAdCallback.onAdFailedToLoad(new ApAdError(error));
            }

            @Override
            public void onAdDisplayFailed(MaxAd ad, MaxError error) {
                aperoAdCallback.onAdFailedToShow(new ApAdError(error));
            }
        });
        apInterstitialAd.setMaxInterstitialAd(maxInterstitialAd);
    }

    /**
     * display priority: priority -> medium -> normal
     *
     * @param context
     * @param apInterstitialPriorityAd
     * @param isReloadAds              true: reload the ad on successful display , false : Do nothing
     * @param aperoAdCallback
     */
    public void forceShowInterstitialPriority(Context context,
                                              ApInterstitialPriorityAd apInterstitialPriorityAd,
                                              AperoAdCallback aperoAdCallback,
                                              boolean isReloadAds) {
        ApInterstitialAd interstitialAd;
        if (apInterstitialPriorityAd.getHighPriorityInterstitialAd() != null
                && apInterstitialPriorityAd.getHighPriorityInterstitialAd().isReady()) {
            Log.d(TAG, "forceShowInterstitialPriority: interstitialAdHighPriority");
            interstitialAd = apInterstitialPriorityAd.getHighPriorityInterstitialAd();
        } else if (apInterstitialPriorityAd.getMediumPriorityInterstitialAd() != null
                && apInterstitialPriorityAd.getMediumPriorityInterstitialAd().isReady()) {
            Log.d(TAG, "forceShowInterstitialPriority: interstitialAdMediumPriority");
            interstitialAd = apInterstitialPriorityAd.getMediumPriorityInterstitialAd();
        } else if (apInterstitialPriorityAd.getNormalPriorityInterstitialAd() != null
                && apInterstitialPriorityAd.getNormalPriorityInterstitialAd().isReady()) {
            Log.d(TAG, "forceShowInterstitialPriority: interstitialAdNormalPriority");
            interstitialAd = apInterstitialPriorityAd.getNormalPriorityInterstitialAd();
        } else {
            aperoAdCallback.onNextAction();
            if (isReloadAds) {
                loadPriorityInterstitialAds(context, apInterstitialPriorityAd, new AperoAdCallback());
            }
            return;
        }

        forceShowInterstitial(context,
                interstitialAd,
                new AperoAdCallback() {
                    @Override
                    public void onNextAction() {
                        super.onNextAction();
                        aperoAdCallback.onNextAction();
                    }

                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        interstitialAd.setInterstitialAd(null);
                        aperoAdCallback.onAdClosed();
                        if (isReloadAds) {
                            loadPriorityInterstitialAds(context, apInterstitialPriorityAd, new AperoAdCallback());
                        }
                    }

                    @Override
                    public void onInterstitialShow() {
                        super.onInterstitialShow();
                        aperoAdCallback.onInterstitialShow();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        aperoAdCallback.onAdClicked();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable ApAdError adError) {
                        super.onAdFailedToShow(adError);
                        aperoAdCallback.onAdFailedToShow(adError);
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        aperoAdCallback.onAdImpression();
                    }
                },
                false
        );
    }

    /**
     * Result a ApInterstitialAd in onInterstitialLoad
     *
     * @param context
     * @param id         admob or max mediation
     * @param adListener
     */
    public ApInterstitialAd getInterstitialAds(Context context, String id, AperoAdCallback adListener) {
        ApInterstitialAd apInterstitialAd = new ApInterstitialAd();
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().getInterstitialAds(context, id, new AdCallback() {
                    @Override
                    public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                        super.onInterstitialLoad(interstitialAd);
                        Log.d(TAG, "Admob onInterstitialLoad");
                        apInterstitialAd.setInterstitialAd(interstitialAd);
                        adListener.onInterstitialLoad(apInterstitialAd);
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        adListener.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        adListener.onAdFailedToShow(new ApAdError(adError));
                    }

                });
                return apInterstitialAd;

            case AperoAdConfig.PROVIDER_MAX:
                MaxInterstitialAd maxInterstitialAd = AppLovin.getInstance().getInterstitialAds(context, id);
                maxInterstitialAd.setListener(new MaxAdListener() {

                    @Override
                    public void onAdLoaded(MaxAd ad) {
                        Log.d(TAG, "Max onInterstitialLoad: ");
                        apInterstitialAd.setMaxInterstitialAd(maxInterstitialAd);
                        adListener.onInterstitialLoad(apInterstitialAd);
                    }

                    @Override
                    public void onAdDisplayed(MaxAd ad) {

                    }

                    @Override
                    public void onAdHidden(MaxAd ad) {
                        adListener.onAdClosed();
                    }

                    @Override
                    public void onAdClicked(MaxAd ad) {
                        adListener.onAdClicked();
                    }

                    @Override
                    public void onAdLoadFailed(String adUnitId, MaxError error) {
                        adListener.onAdFailedToLoad(new ApAdError(error));
                    }

                    @Override
                    public void onAdDisplayFailed(MaxAd ad, MaxError error) {
                        adListener.onAdFailedToShow(new ApAdError(error));
                    }
                });
                apInterstitialAd.setMaxInterstitialAd(maxInterstitialAd);
                return apInterstitialAd;
            default:
                return apInterstitialAd;
        }
    }

    /**
     * Result a ApInterstitialAd in onInterstitialLoad
     *
     * @param context
     * @param id      admob or max mediation
     */
    public ApInterstitialAd getInterstitialAds(Context context, String id) {
        ApInterstitialAd apInterstitialAd = new ApInterstitialAd();
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().getInterstitialAds(context, id, new AdCallback() {
                    @Override
                    public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                        super.onInterstitialLoad(interstitialAd);
                        Log.d(TAG, "Admob onInterstitialLoad: ");
                        apInterstitialAd.setInterstitialAd(interstitialAd);
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                    }

                });
                return apInterstitialAd;

            case AperoAdConfig.PROVIDER_MAX:
                MaxInterstitialAd maxInterstitialAd = AppLovin.getInstance().getInterstitialAds(context, id);
                maxInterstitialAd.setListener(new MaxAdListener() {

                    @Override
                    public void onAdLoaded(MaxAd ad) {
                        Log.d(TAG, "Max onInterstitialLoad: ");
                        apInterstitialAd.setMaxInterstitialAd(maxInterstitialAd);
                    }

                    @Override
                    public void onAdDisplayed(MaxAd ad) {

                    }

                    @Override
                    public void onAdHidden(MaxAd ad) {
                    }

                    @Override
                    public void onAdClicked(MaxAd ad) {
                    }

                    @Override
                    public void onAdLoadFailed(String adUnitId, MaxError error) {
                    }

                    @Override
                    public void onAdDisplayFailed(MaxAd ad, MaxError error) {
                    }
                });
                apInterstitialAd.setMaxInterstitialAd(maxInterstitialAd);
                return apInterstitialAd;
            default:
                return apInterstitialAd;
        }
    }

    /**
     * Called force show ApInterstitialAd when ready
     *
     * @param context
     * @param mInterstitialAd
     * @param callback
     */
    public void forceShowInterstitial(Context context, ApInterstitialAd mInterstitialAd,
                                      final AperoAdCallback callback) {
        forceShowInterstitial(context, mInterstitialAd, callback, false);
    }

    /**
     * Called force show ApInterstitialAd when ready
     *
     * @param context
     * @param mInterstitialAd
     * @param callback
     * @param shouldReloadAds auto reload ad when ad close
     */
    public void forceShowInterstitial(@NonNull Context context, ApInterstitialAd mInterstitialAd,
                                      @NonNull final AperoAdCallback callback, boolean shouldReloadAds) {
        if (System.currentTimeMillis() - SharePreferenceUtils.getLastImpressionInterstitialTime(context)
                < AperoAd.getInstance().adConfig.getIntervalInterstitialAd() * 1000L
        ) {
            Log.i(TAG, "forceShowInterstitial: ignore by interval impression interstitial time");
            callback.onNextAction();
            return;
        }
        if (mInterstitialAd == null || mInterstitialAd.isNotReady()) {
            Log.e(TAG, "forceShowInterstitial: ApInterstitialAd is not ready");
            callback.onNextAction();
            return;
        }
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                AdCallback adCallback = new AdCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        Log.d(TAG, "onAdClosed: ");
                        callback.onAdClosed();
                        if (shouldReloadAds) {
                            Admob.getInstance().getInterstitialAds(context, mInterstitialAd.getInterstitialAd().getAdUnitId(), new AdCallback() {
                                @Override
                                public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                                    super.onInterstitialLoad(interstitialAd);
                                    Log.d(TAG, "Admob shouldReloadAds success");
                                    mInterstitialAd.setInterstitialAd(interstitialAd);
                                    callback.onInterstitialLoad(mInterstitialAd);
                                }

                                @Override
                                public void onAdFailedToLoad(@Nullable LoadAdError i) {
                                    super.onAdFailedToLoad(i);
                                    mInterstitialAd.setInterstitialAd(null);
                                    callback.onAdFailedToLoad(new ApAdError(i));
                                }

                                @Override
                                public void onAdFailedToShow(@Nullable AdError adError) {
                                    super.onAdFailedToShow(adError);
                                    callback.onAdFailedToShow(new ApAdError(adError));
                                }

                            });
                        } else {
                            mInterstitialAd.setInterstitialAd(null);
                        }
                    }

                    @Override
                    public void onNextAction() {
                        super.onNextAction();
                        Log.d(TAG, "onNextAction: ");
                        callback.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        Log.d(TAG, "onAdFailedToShow: ");
                        callback.onAdFailedToShow(new ApAdError(adError));
                        if (shouldReloadAds) {
                            Admob.getInstance().getInterstitialAds(context, mInterstitialAd.getInterstitialAd().getAdUnitId(), new AdCallback() {
                                @Override
                                public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                                    super.onInterstitialLoad(interstitialAd);
                                    Log.d(TAG, "Admob shouldReloadAds success");
                                    mInterstitialAd.setInterstitialAd(interstitialAd);
                                    callback.onInterstitialLoad(mInterstitialAd);
                                }

                                @Override
                                public void onAdFailedToLoad(@Nullable LoadAdError i) {
                                    super.onAdFailedToLoad(i);
                                    callback.onAdFailedToLoad(new ApAdError(i));
                                }

                                @Override
                                public void onAdFailedToShow(@Nullable AdError adError) {
                                    super.onAdFailedToShow(adError);
                                    callback.onAdFailedToShow(new ApAdError(adError));
                                }

                            });
                        } else {
                            mInterstitialAd.setInterstitialAd(null);
                        }
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        callback.onAdClicked();
                    }

                    @Override
                    public void onInterstitialShow() {
                        super.onInterstitialShow();
                        callback.onInterstitialShow();
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        callback.onAdImpression();
                    }
                };
                Admob.getInstance().forceShowInterstitial(context, mInterstitialAd.getInterstitialAd(), adCallback);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().forceShowInterstitial(context, mInterstitialAd.getMaxInterstitialAd(), new AdCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        callback.onAdClosed();
                        callback.onNextAction();
                        if (shouldReloadAds)
                            mInterstitialAd.getMaxInterstitialAd().loadAd();

                    }

                    @Override
                    public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                        super.onInterstitialLoad(interstitialAd);
                        Log.d(TAG, "Max inter onAdLoaded:");
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(new ApAdError(adError));
                        if (shouldReloadAds)
                            mInterstitialAd.getMaxInterstitialAd().loadAd();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        callback.onAdClicked();
                    }

                    @Override
                    public void onInterstitialShow() {
                        super.onInterstitialShow();
                        callback.onInterstitialShow();
                    }
                }, false);
        }
    }

    /**
     * Called force show ApInterstitialAd when reach the number of clicks show ads
     *
     * @param context
     * @param mInterstitialAd
     * @param callback
     * @param shouldReloadAds auto reload ad when ad close
     */
    public void showInterstitialAdByTimes(Context context, ApInterstitialAd mInterstitialAd,
                                          final AperoAdCallback callback, boolean shouldReloadAds) {
        if (mInterstitialAd.isNotReady()) {
            Log.e(TAG, "forceShowInterstitial: ApInterstitialAd is not ready");
            callback.onAdFailedToShow(new ApAdError("ApInterstitialAd is not ready"));
            return;
        }
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                AdCallback adCallback = new AdCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        Log.d(TAG, "onAdClosed: ");
                        callback.onAdClosed();
                        if (shouldReloadAds) {
                            Admob.getInstance().getInterstitialAds(context, mInterstitialAd.getInterstitialAd().getAdUnitId(), new AdCallback() {
                                @Override
                                public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                                    super.onInterstitialLoad(interstitialAd);
                                    Log.d(TAG, "Admob shouldReloadAds success");
                                    mInterstitialAd.setInterstitialAd(interstitialAd);
                                    callback.onInterstitialLoad(mInterstitialAd);
                                }

                                @Override
                                public void onAdFailedToLoad(@Nullable LoadAdError i) {
                                    super.onAdFailedToLoad(i);
                                    mInterstitialAd.setInterstitialAd(null);
                                    callback.onAdFailedToLoad(new ApAdError(i));
                                }

                                @Override
                                public void onAdFailedToShow(@Nullable AdError adError) {
                                    super.onAdFailedToShow(adError);
                                    callback.onAdFailedToShow(new ApAdError(adError));
                                }

                            });
                        } else {
                            mInterstitialAd.setInterstitialAd(null);
                        }
                    }

                    @Override
                    public void onNextAction() {
                        super.onNextAction();
                        Log.d(TAG, "onNextAction: ");
                        callback.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        Log.d(TAG, "onAdFailedToShow: ");
                        callback.onAdFailedToShow(new ApAdError(adError));
                        if (shouldReloadAds) {
                            Admob.getInstance().getInterstitialAds(context, mInterstitialAd.getInterstitialAd().getAdUnitId(), new AdCallback() {
                                @Override
                                public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                                    super.onInterstitialLoad(interstitialAd);
                                    Log.d(TAG, "Admob shouldReloadAds success");
                                    mInterstitialAd.setInterstitialAd(interstitialAd);
                                    callback.onInterstitialLoad(mInterstitialAd);
                                }

                                @Override
                                public void onAdFailedToLoad(@Nullable LoadAdError i) {
                                    super.onAdFailedToLoad(i);
                                    callback.onAdFailedToLoad(new ApAdError(i));
                                }

                                @Override
                                public void onAdFailedToShow(@Nullable AdError adError) {
                                    super.onAdFailedToShow(adError);
                                    callback.onAdFailedToShow(new ApAdError(adError));
                                }

                            });
                        } else {
                            mInterstitialAd.setInterstitialAd(null);
                        }
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (callback != null) {
                            callback.onAdClicked();
                        }
                    }

                    @Override
                    public void onInterstitialShow() {
                        super.onInterstitialShow();
                        if (callback != null) {
                            callback.onInterstitialShow();
                        }
                    }
                };
                Admob.getInstance().showInterstitialAdByTimes(context, mInterstitialAd.getInterstitialAd(), adCallback);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().showInterstitialAdByTimes(context, mInterstitialAd.getMaxInterstitialAd(), new AdCallback() {
                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        callback.onAdClosed();
                        callback.onNextAction();
                        if (shouldReloadAds)
                            mInterstitialAd.getMaxInterstitialAd().loadAd();

                    }

                    @Override
                    public void onInterstitialLoad(@Nullable InterstitialAd interstitialAd) {
                        super.onInterstitialLoad(interstitialAd);
                        Log.d(TAG, "Max inter onAdLoaded:");
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(new ApAdError(adError));
                        if (shouldReloadAds)
                            mInterstitialAd.getMaxInterstitialAd().loadAd();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (callback != null) {
                            callback.onAdClicked();
                        }
                    }

                    @Override
                    public void onInterstitialShow() {
                        super.onInterstitialShow();
                        if (callback != null) {
                            callback.onInterstitialShow();
                        }
                    }
                }, false);
        }
    }

    /**
     * Load native ad and auto populate ad to view in activity
     *
     * @param activity
     * @param id
     * @param layoutCustomNative
     */
    public void loadNativeAd(final Activity activity, String id,
                             int layoutCustomNative) {
        FrameLayout adPlaceHolder = activity.findViewById(R.id.fl_adplaceholder);
        ShimmerFrameLayout containerShimmerLoading = activity.findViewById(R.id.shimmer_container_native);

        if (AppPurchase.getInstance().isPurchased()) {
            if (containerShimmerLoading != null) {
                containerShimmerLoading.stopShimmer();
                containerShimmerLoading.setVisibility(View.GONE);
            }
            return;
        }
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadNativeAd(((Context) activity), id, new AdCallback() {
                    @Override
                    public void onUnifiedNativeAdLoaded(@NonNull NativeAd unifiedNativeAd) {
                        super.onUnifiedNativeAdLoaded(unifiedNativeAd);
                        populateNativeAdView(activity, new ApNativeAd(layoutCustomNative, unifiedNativeAd), adPlaceHolder, containerShimmerLoading);
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        Log.e(TAG, "onAdFailedToLoad : NativeAd");
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadNativeAd(activity, id, layoutCustomNative, new AppLovinCallback() {
                    @Override
                    public void onUnifiedNativeAdLoaded(MaxNativeAdView unifiedNativeAd) {
                        super.onUnifiedNativeAdLoaded(unifiedNativeAd);
                        populateNativeAdView(activity, new ApNativeAd(layoutCustomNative, unifiedNativeAd), adPlaceHolder, containerShimmerLoading);
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        Log.e(TAG, "onAdFailedToLoad : NativeAd");
                    }
                });
                break;
        }
    }

    /**
     * Load native ad and auto populate ad to adPlaceHolder and hide containerShimmerLoading
     *
     * @param activity
     * @param id
     * @param layoutCustomNative
     * @param adPlaceHolder
     * @param containerShimmerLoading
     */
    public void loadNativeAd(final Activity activity, String id,
                             int layoutCustomNative, FrameLayout adPlaceHolder, ShimmerFrameLayout
                                     containerShimmerLoading) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadNativeAd(((Context) activity), id, new AdCallback() {
                    @Override
                    public void onUnifiedNativeAdLoaded(@NonNull NativeAd unifiedNativeAd) {
                        super.onUnifiedNativeAdLoaded(unifiedNativeAd);
                        populateNativeAdView(activity, new ApNativeAd(layoutCustomNative, unifiedNativeAd), adPlaceHolder, containerShimmerLoading);
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        Log.e(TAG, "onAdFailedToLoad : NativeAd");
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadNativeAd(activity, id, layoutCustomNative, new AppLovinCallback() {
                    @Override
                    public void onUnifiedNativeAdLoaded(MaxNativeAdView unifiedNativeAd) {
                        super.onUnifiedNativeAdLoaded(unifiedNativeAd);
                        populateNativeAdView(activity, new ApNativeAd(layoutCustomNative, unifiedNativeAd), adPlaceHolder, containerShimmerLoading);
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        Log.e(TAG, "onAdFailedToLoad : NativeAd");
                    }
                });
                break;
        }
    }

    /**
     * Load native ad and auto populate ad to adPlaceHolder and hide containerShimmerLoading
     *
     * @param activity
     * @param id
     * @param layoutCustomNative
     * @param adPlaceHolder
     * @param containerShimmerLoading
     */
    public void loadNativeAd(final Activity activity, String id,
                             int layoutCustomNative, FrameLayout adPlaceHolder, ShimmerFrameLayout
                                     containerShimmerLoading, AperoAdCallback callback) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadNativeAd(((Context) activity), id, new AdCallback() {
                    @Override
                    public void onUnifiedNativeAdLoaded(@NonNull NativeAd unifiedNativeAd) {
                        super.onUnifiedNativeAdLoaded(unifiedNativeAd);
                        callback.onNativeAdLoaded(new ApNativeAd(layoutCustomNative, unifiedNativeAd));
                        populateNativeAdView(activity, new ApNativeAd(layoutCustomNative, unifiedNativeAd), adPlaceHolder, containerShimmerLoading);
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        callback.onAdImpression();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(new ApAdError(adError));
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        callback.onAdClicked();
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadNativeAd(activity, id, layoutCustomNative, new AppLovinCallback() {
                    @Override
                    public void onUnifiedNativeAdLoaded(MaxNativeAdView unifiedNativeAd) {
                        super.onUnifiedNativeAdLoaded(unifiedNativeAd);
                        callback.onNativeAdLoaded(new ApNativeAd(layoutCustomNative, unifiedNativeAd));
                        populateNativeAdView(activity, new ApNativeAd(layoutCustomNative, unifiedNativeAd), adPlaceHolder, containerShimmerLoading);
                        callback.onAdImpression();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        callback.onAdClicked();
                    }
                });
                break;
        }
    }

    /**
     * Result a ApNativeAd in onUnifiedNativeAdLoaded when native ad loaded
     *
     * @param activity
     * @param id
     * @param layoutCustomNative
     * @param callback
     */
    public void loadNativeAdResultCallback(final Activity activity, String id,
                                           int layoutCustomNative, AperoAdCallback callback) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadNativeAd(((Context) activity), id, new AdCallback() {
                    @Override
                    public void onUnifiedNativeAdLoaded(@NonNull NativeAd unifiedNativeAd) {
                        super.onUnifiedNativeAdLoaded(unifiedNativeAd);
                        callback.onNativeAdLoaded(new ApNativeAd(layoutCustomNative, unifiedNativeAd));
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(new ApAdError(adError));
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        callback.onAdClicked();
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        callback.onAdImpression();
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadNativeAd(activity, id, layoutCustomNative, new AppLovinCallback() {
                    @Override
                    public void onUnifiedNativeAdLoaded(MaxNativeAdView unifiedNativeAd) {
                        super.onUnifiedNativeAdLoaded(unifiedNativeAd);
                        callback.onNativeAdLoaded(new ApNativeAd(layoutCustomNative, unifiedNativeAd));
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        callback.onAdClicked();
                    }
                });
                break;
        }
    }

    /**
     * This method sends a request for multiple ads (up to five)
     * Result ApNativeAd in onNativeAdLoaded when native ad loaded
     * Only apply for provider admob
     * @param activity
     * @param id
     * @param layoutCustomNative
     * @param callback
     */
    public void loadNativeAdResultCallback(final Activity activity, String id,
                                           int layoutCustomNative, AperoAdCallback callback,int maxNumberOfAds) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().loadNativeAd(((Context) activity), id, new AdCallback() {
                    @Override
                    public void onUnifiedNativeAdLoaded(@NonNull NativeAd unifiedNativeAd) {
                        super.onUnifiedNativeAdLoaded(unifiedNativeAd);
                        callback.onNativeAdLoaded(new ApNativeAd(layoutCustomNative, unifiedNativeAd));
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable AdError adError) {
                        super.onAdFailedToShow(adError);
                        callback.onAdFailedToShow(new ApAdError(adError));
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        callback.onAdClicked();
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        callback.onAdImpression();
                    }
                },maxNumberOfAds);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().loadNativeAd(activity, id, layoutCustomNative, new AppLovinCallback() {
                    @Override
                    public void onUnifiedNativeAdLoaded(MaxNativeAdView unifiedNativeAd) {
                        super.onUnifiedNativeAdLoaded(unifiedNativeAd);
                        callback.onNativeAdLoaded(new ApNativeAd(layoutCustomNative, unifiedNativeAd));
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError i) {
                        super.onAdFailedToLoad(i);
                        callback.onAdFailedToLoad(new ApAdError(i));
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        callback.onAdClicked();
                    }
                });
                break;
        }
    }

    /**
     * Populate Unified Native Ad to View
     *
     * @param activity
     * @param apNativeAd
     * @param adPlaceHolder
     * @param containerShimmerLoading
     */
    public void populateNativeAdView(Activity activity, ApNativeAd apNativeAd, FrameLayout
            adPlaceHolder, ShimmerFrameLayout containerShimmerLoading) {
        if (apNativeAd.getAdmobNativeAd() == null && apNativeAd.getNativeView() == null) {
            containerShimmerLoading.setVisibility(View.GONE);
            Log.e(TAG, "populateNativeAdView failed : native is not loaded ");
            return;
        }
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                @SuppressLint("InflateParams") NativeAdView adView = (NativeAdView) LayoutInflater.from(activity).inflate(apNativeAd.getLayoutCustomNative(), null);
                containerShimmerLoading.stopShimmer();
                containerShimmerLoading.setVisibility(View.GONE);
                adPlaceHolder.setVisibility(View.VISIBLE);
                Admob.getInstance().populateUnifiedNativeAdView(apNativeAd.getAdmobNativeAd(), adView);
                adPlaceHolder.removeAllViews();
                adPlaceHolder.addView(adView);
                break;
            case AperoAdConfig.PROVIDER_MAX:
                containerShimmerLoading.stopShimmer();
                containerShimmerLoading.setVisibility(View.GONE);
                adPlaceHolder.setVisibility(View.VISIBLE);
                adPlaceHolder.removeAllViews();
                if (apNativeAd.getNativeView().getParent() != null) {
                    ((ViewGroup) apNativeAd.getNativeView().getParent()).removeAllViews();
                }
                adPlaceHolder.addView(apNativeAd.getNativeView());
        }
    }


    public ApRewardAd getRewardAd(Activity activity, String id) {
        ApRewardAd apRewardAd = new ApRewardAd();
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().initRewardAds(activity, id, new AdCallback() {

                    @Override
                    public void onRewardAdLoaded(RewardedAd rewardedAd) {
                        super.onRewardAdLoaded(rewardedAd);
                        Log.i(TAG, "getRewardAd AdLoaded: ");
                        apRewardAd.setAdmobReward(rewardedAd);
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                MaxRewardedAd maxRewardedAd = AppLovin.getInstance().getRewardAd(activity, id, new AppLovinCallback() {
                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                    }
                });
                apRewardAd.setMaxReward(maxRewardedAd);
        }
        return apRewardAd;
    }

    public ApRewardAd getRewardAdInterstitial(Activity activity, String id) {
        ApRewardAd apRewardAd = new ApRewardAd();
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().getRewardInterstitial(activity, id, new AdCallback() {

                    @Override
                    public void onRewardAdLoaded(RewardedInterstitialAd rewardedAd) {
                        super.onRewardAdLoaded(rewardedAd);
                        Log.i(TAG, "getRewardAdInterstitial AdLoaded: ");
                        apRewardAd.setAdmobReward(rewardedAd);
                    }
                });
                break;
            case AperoAdConfig.PROVIDER_MAX:
                MaxRewardedAd maxRewardedAd = AppLovin.getInstance().getRewardAd(activity, id, new AppLovinCallback() {
                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                    }
                });
                apRewardAd.setMaxReward(maxRewardedAd);
        }
        return apRewardAd;
    }

    public ApRewardAd getRewardAd(Activity activity, String id, AperoAdCallback callback) {
        ApRewardAd apRewardAd = new ApRewardAd();
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().initRewardAds(activity, id, new AdCallback() {
                    @Override
                    public void onRewardAdLoaded(RewardedAd rewardedAd) {
                        super.onRewardAdLoaded(rewardedAd);
                        apRewardAd.setAdmobReward(rewardedAd);
                        callback.onAdLoaded();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable LoadAdError error) {
                        super.onAdFailedToLoad(error);
                        callback.onAdFailedToLoad(new ApAdError(error));
                    }
                });
                return apRewardAd;
            case AperoAdConfig.PROVIDER_MAX:
                MaxRewardedAd maxRewardedAd = AppLovin.getInstance().getRewardAd(activity, id, new AppLovinCallback() {
                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        callback.onAdLoaded();
                    }

                    @Override
                    public void onAdFailedToLoad(@Nullable MaxError error) {
                        super.onAdFailedToLoad(error);
                        callback.onAdFailedToLoad(new ApAdError(error));
                    }
                });
                apRewardAd.setMaxReward(maxRewardedAd);
                return apRewardAd;
        }
        return apRewardAd;
    }

    public ApRewardAd getRewardInterstitialAd(Activity activity, String id, AperoAdCallback callback) {
        ApRewardAd apRewardAd = new ApRewardAd();
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                Admob.getInstance().getRewardInterstitial(activity, id, new AdCallback() {
                    @Override
                    public void onRewardAdLoaded(RewardedInterstitialAd rewardedAd) {
                        super.onRewardAdLoaded(rewardedAd);
                        apRewardAd.setAdmobReward(rewardedAd);
                        callback.onAdLoaded();
                    }
                });
                return apRewardAd;
            case AperoAdConfig.PROVIDER_MAX:
                MaxRewardedAd maxRewardedAd = AppLovin.getInstance().getRewardAd(activity, id, new AppLovinCallback() {
                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        callback.onAdLoaded();
                    }
                });
                apRewardAd.setMaxReward(maxRewardedAd);
                return apRewardAd;
        }
        return apRewardAd;
    }

    public void forceShowRewardAd(Activity activity, ApRewardAd apRewardAd, AperoAdCallback
            callback) {
        if (!apRewardAd.isReady()) {
            Log.e(TAG, "forceShowRewardAd fail: reward ad not ready");
            callback.onNextAction();
            return;
        }
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_ADMOB:
                if (apRewardAd.isRewardInterstitial()) {
                    Admob.getInstance().showRewardInterstitial(activity, apRewardAd.getAdmobRewardInter(), new RewardCallback() {

                        @Override
                        public void onUserEarnedReward(RewardItem var1) {
                            callback.onUserEarnedReward(new ApRewardItem(var1));
                        }

                        @Override
                        public void onRewardedAdClosed() {
                            apRewardAd.clean();
                            callback.onNextAction();
                        }

                        @Override
                        public void onRewardedAdFailedToShow(int codeError) {
                            apRewardAd.clean();
                            callback.onAdFailedToShow(new ApAdError(new AdError(codeError, "note msg", "Reward")));
                        }

                        @Override
                        public void onAdClicked() {
                            if (callback != null) {
                                callback.onAdClicked();
                            }
                        }

                        @Override
                        public void onAdImpression() {
                            if (callback != null) {
                                callback.onAdImpression();
                            }
                        }
                    });
                } else {
                    Admob.getInstance().showRewardAds(activity, apRewardAd.getAdmobReward(), new RewardCallback() {

                        @Override
                        public void onUserEarnedReward(RewardItem var1) {
                            callback.onUserEarnedReward(new ApRewardItem(var1));
                        }

                        @Override
                        public void onRewardedAdClosed() {
                            apRewardAd.clean();
                            callback.onNextAction();
                        }

                        @Override
                        public void onRewardedAdFailedToShow(int codeError) {
                            apRewardAd.clean();
                            callback.onAdFailedToShow(new ApAdError(new AdError(codeError, "note msg", "Reward")));
                        }

                        @Override
                        public void onAdClicked() {
                            if (callback != null) {
                                callback.onAdClicked();
                            }
                        }

                        @Override
                        public void onAdImpression() {
                            if (callback != null) {
                                callback.onAdImpression();
                            }
                        }
                    });
                }
                break;
            case AperoAdConfig.PROVIDER_MAX:
                AppLovin.getInstance().showRewardAd(activity, apRewardAd.getMaxReward(), new AppLovinCallback() {
                    @Override
                    public void onUserRewarded(MaxReward reward) {
                        super.onUserRewarded(reward);
                        callback.onUserEarnedReward(new ApRewardItem(reward));
                    }

                    @Override
                    public void onAdClosed() {
                        super.onAdClosed();
                        apRewardAd.clean();
                        callback.onNextAction();
                    }

                    @Override
                    public void onAdFailedToShow(@Nullable MaxError adError) {
                        super.onAdFailedToShow(adError);
                        apRewardAd.clean();
                        callback.onAdFailedToShow(new ApAdError(adError));
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        if (callback != null) {
                            callback.onAdClicked();
                        }
                    }
                });
        }
    }

    /**
     * Result a AperoAdAdapter with ad native repeating interval
     *
     * @param activity
     * @param id
     * @param layoutCustomNative
     * @param layoutAdPlaceHolder
     * @param originalAdapter
     * @param listener
     * @param repeatingInterval
     * @return
     */
    public AperoAdAdapter getNativeRepeatAdapter(Activity activity, String id, int layoutCustomNative, int layoutAdPlaceHolder, RecyclerView.Adapter originalAdapter,
                                                 AperoAdPlacer.Listener listener, int repeatingInterval) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_MAX:
                MaxAdPlacer.Listener maxListener = new MaxAdPlacer.Listener() {
                    @Override
                    public void onAdLoaded(int i) {
                        listener.onAdLoaded(i);
                        listener.onAdImpression();
                    }

                    @Override
                    public void onAdRemoved(int i) {
                        listener.onAdRemoved(i);
                    }

                    @Override
                    public void onAdClicked(MaxAd maxAd) {
                        AperoLogEventManager.logClickAdsEvent(activity, maxAd.getAdUnitId());
                        listener.onAdClicked();
                    }

                    @Override
                    public void onAdRevenuePaid(MaxAd maxAd) {
                        listener.onAdRevenuePaid(new ApAdValue(maxAd));
                    }
                };
                MaxRecyclerAdapter adAdapter = AppLovin.getInstance().getNativeRepeatAdapter(activity, id, layoutCustomNative,
                        originalAdapter, maxListener, repeatingInterval);

                return new AperoAdAdapter(adAdapter);
            default:
                return new AperoAdAdapter(Admob.getInstance().getNativeRepeatAdapter(activity, id, layoutCustomNative, layoutAdPlaceHolder,
                        originalAdapter, listener, repeatingInterval));
        }

    }

    /**
     * Result a AperoAdAdapter with ad native fixed in position
     *
     * @param activity
     * @param id
     * @param layoutCustomNative
     * @param layoutAdPlaceHolder
     * @param originalAdapter
     * @param listener
     * @param position
     * @return
     */
    public AperoAdAdapter getNativeFixedPositionAdapter(Activity activity, String id, int layoutCustomNative, int layoutAdPlaceHolder, RecyclerView.Adapter originalAdapter,
                                                        AperoAdPlacer.Listener listener, int position) {
        switch (adConfig.getMediationProvider()) {
            case AperoAdConfig.PROVIDER_MAX:
                MaxAdPlacer.Listener maxListener = new MaxAdPlacer.Listener() {
                    @Override
                    public void onAdLoaded(int i) {
                        listener.onAdLoaded(i);
                        listener.onAdImpression();
                    }

                    @Override
                    public void onAdRemoved(int i) {
                        listener.onAdRemoved(i);
                    }

                    @Override
                    public void onAdClicked(MaxAd maxAd) {
                        AperoLogEventManager.logClickAdsEvent(activity, maxAd.getAdUnitId());
                        listener.onAdClicked();
                    }

                    @Override
                    public void onAdRevenuePaid(MaxAd maxAd) {
                        listener.onAdRevenuePaid(new ApAdValue(maxAd));
                    }
                };
                MaxRecyclerAdapter adAdapter = AppLovin.getInstance().getNativeFixedPositionAdapter(activity, id, layoutCustomNative,
                        originalAdapter, maxListener, position);
                adAdapter.loadAds();
                return new AperoAdAdapter(adAdapter);
            default:
                return new AperoAdAdapter(Admob.getInstance().getNativeFixedPositionAdapter(activity, id, layoutCustomNative, layoutAdPlaceHolder,
                        originalAdapter, listener, position));
        }
    }

    public void loadBannerPriority(final Activity mActivity, String idPriority, String idMedium, String idNormal, final View rootView, String requestType, boolean firstRequest, AperoAdCallback aperoAdCallback) {
        Admob.getInstance().loadBannerPriority(mActivity, idPriority, idMedium, idNormal, rootView, requestType, firstRequest, new AdCallback() {
            @Override
            public void onAdFailedToLoad(@Nullable LoadAdError i) {
                super.onAdFailedToLoad(i);
                if (aperoAdCallback != null) {
                    aperoAdCallback.onAdFailedToLoad(new ApAdError(i));
                }
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                if (aperoAdCallback != null) {
                    aperoAdCallback.onAdLoaded();
                }
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                if (aperoAdCallback != null) {
                    aperoAdCallback.onAdClicked();
                }
            }

            @Override
            public void onAdImpression() {
                super.onAdImpression();
                if (aperoAdCallback != null) {
                    aperoAdCallback.onAdImpression();
                }
            }
        });
    }

    @StringDef({REQUEST_TYPE.SAME_TIME, REQUEST_TYPE.ALTERNATE, REQUEST_TYPE.OLD})
    public @interface REQUEST_TYPE {
        String SAME_TIME = "sametime";
        String ALTERNATE = "alternate";
        String OLD = "old";
    }
}
