package com.apero.common.utils

object ConfigKey {
    const val TIME_OUT_MS: Long = 20000

    object TypeMusic {
        const val TYPE_LOCAL = 0
        const val TYPE_EXTRACT = 1
        const val TYPE_FAVORITE = 2
    }

    object RenderId {
        const val RATIO_ORIGIN = 0
        const val RATIO_16_9 = 1
        const val RATIO_1_1 = 2
        const val RATIO_4_5 = 3
        const val RATIO_9_16 = 4
    }

    object TextureValue {
        const val ORIGIN_TEXTURE = 0
        const val FROM_TEXTURE = 1
        const val TO_TEXTURE = 2
        const val DISPLACEMENT_TEXTURE = 3
        const val GIF_TEXTURE = 4
    }
}