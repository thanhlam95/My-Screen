package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Frame (
     var originX      : Float,
     var translationY : Float,
     var height       : Float,
     var translationX : Float,
     var opacity      : Float,
     var scale        : Float,
     var rotate       : Float,
     var originY      : Float,
     var width        : Float
): Parcelable