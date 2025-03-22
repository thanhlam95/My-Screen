package com.sdk.ads.callback

import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.sdk.ads.callback.AdsCallback
import com.sdk.ads.model.MyInterstitial

open class InterstitialCallback : AdsCallback() {

    open fun onAdClose() {}
    open fun onAdShowedFullScreenContent() {}
    open fun onInterstitialLoad(interstitialAd: MyInterstitial) {}
    open fun onAdFailedToShowFullScreenContent(adError: AdError) {

    }
}
