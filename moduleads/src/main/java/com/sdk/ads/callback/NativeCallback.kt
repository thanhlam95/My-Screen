package com.sdk.ads.callback

import com.google.android.gms.ads.nativead.NativeAd

open class NativeCallback : AdsCallback() {
    open fun onNativeLoaded(nativeAd : NativeAd) {}
}
