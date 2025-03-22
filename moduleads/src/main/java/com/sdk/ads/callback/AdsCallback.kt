package com.sdk.ads.callback

import com.google.android.gms.ads.LoadAdError

open class AdsCallback {
    open fun onAdImpression(){}
    open fun onAdClicked(){}
    open fun onAdLoadFail(error: LoadAdError){}
}
