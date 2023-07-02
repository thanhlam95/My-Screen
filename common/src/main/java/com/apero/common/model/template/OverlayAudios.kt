package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class OverlayAudios(
    var originDuration: Float,
    var leftTrim: Float,
    var layerIndex: Int,
    var frame: Frame?,
    var timeLineDuration: Float,
    var volume: Float,
    var title: String,
    var timeLineStart: Float,
    var ID: String,
    var pathOrigin: String,
    var needTemplateSource: Boolean,
    var isMute: Boolean,
    var type: Int,
    var rightTrim: Float
) : Parcelable