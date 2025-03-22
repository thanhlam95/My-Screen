package com.ads.control.helper.adnative.preload

import androidx.annotation.IntRange

/**
 *Created by KO Huyn on 11/26/2023
 */
data class NativeAdPreloadClientOption(
    val preloadAfterShow: Boolean = false,
    @IntRange(from = 1, to = 10)
    val preloadBuffer: Int = 1
) {
    class Builder {
        private var client = NativeAdPreloadClientOption()
        fun setPreloadAfterShow(preloadAfterShow: Boolean) = apply {
            client = client.copy(preloadAfterShow = preloadAfterShow)
        }

        fun setPreloadBuffer(@IntRange(from = 1, to = 10) preloadBuffer: Int) = apply {
            client = client.copy(preloadBuffer = preloadBuffer)
        }

        fun build(): NativeAdPreloadClientOption {
            return client
        }
    }

    companion object {
        @JvmStatic
        fun builder(): Builder {
            return Builder()
        }
    }
}
