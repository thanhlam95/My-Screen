package com.sdk.ads.model

import com.google.android.gms.ads.interstitial.InterstitialAd

class MyInterstitial(var interstitialAd: InterstitialAd?) {


    constructor() : this(null){

    }
    var ready: Boolean = true



    fun isReady(): Boolean {
/*        if (interstitialAd == null)
            return false
        return ready*/
        return  interstitialAd!=null
    }
}
