package com.ads.control.helper.banner.params

import android.view.ViewGroup

/**
 *Created by KO Huyn on 10/24/2023
 */
sealed class AdBannerState {
    object None : AdBannerState()
    object Fail : AdBannerState()
    object Loading : AdBannerState()
    object Cancel : AdBannerState()
    data class Loaded(val adBanner: ViewGroup) : AdBannerState()
}
