package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MainVideos(
    var timeLineStart: Float,
    var type: Int,
    var volume: Float,
    var timeLineDuration: Float,
    var isMute: Boolean,
    var frame: Frame?,
    var layerIndex: Int,
    var transition: Transition?,
    var pathOrigin: String,
    var originDuration: Float,
    var title: String,
    var ID: String,
    var rightTrim: Float,
    var leftTrim: Float,
    var needTemplateSource: Boolean,
    //phase 2
    var speed: Float = 0f,
    var animations: ArrayList<Animation>? = null,
    var keyFrames: ArrayList<KeyFrame>? = null,
    var isReverse: Boolean = false
) : Parcelable