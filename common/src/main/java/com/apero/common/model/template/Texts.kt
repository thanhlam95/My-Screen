package com.apero.common.model.template
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
@Parcelize
data class Texts(
    var timeStart: Double,
    var frame: Frame ,
    var textAlign: Int,
    var textFont: String,
    var content: String,
    var duration: Double,
    var layerIndex: Int,
    var textColor: String,
    var animations: ArrayList<Animation>? = null
):Parcelable