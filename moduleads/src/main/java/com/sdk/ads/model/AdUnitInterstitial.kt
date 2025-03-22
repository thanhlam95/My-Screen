package com.sdk.ads.model

import com.google.android.gms.ads.interstitial.InterstitialAd

open class AdUnitInterstitial(idDefault: String, idHigh: String) : AdUnitBase(idDefault, idHigh) {
    private var adInterstitial: InterstitialAd? = null

    fun loadInter(){

    }
}
