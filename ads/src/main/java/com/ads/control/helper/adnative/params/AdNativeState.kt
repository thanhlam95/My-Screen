package com.ads.control.helper.adnative.params

import com.ads.control.ads.wrapper.ApNativeAd

/**
 * Created by KO Huyn on 09/10/2023.
 */
sealed class AdNativeState {
    object None : AdNativeState()
    object Fail : AdNativeState()
    object Loading : AdNativeState()
    object Cancel : AdNativeState()
    data class Loaded(val adNative: ApNativeAd) : AdNativeState()
}