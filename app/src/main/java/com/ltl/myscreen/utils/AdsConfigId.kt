package com.ltl.myscreen.utils

import com.ltl.myscreen.BuildConfig
import com.sdk.ads.model.AdUnitInterstitial
import com.sdk.ads.model.AdUnitNative

object AdsConfigId {
    object interstitialSplash : AdUnitInterstitial(BuildConfig.ads_inter_splash, BuildConfig.ads_inter_splash)
    object nativeLanguage2 : AdUnitNative(BuildConfig.ads_native_Language, BuildConfig.ads_native_Language)
    object nativeLanguage : AdUnitNative(BuildConfig.ads_native_Language, BuildConfig.ads_native_Language)
}
