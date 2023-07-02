package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Created by lamlt on 08/12/2022.
 */
@Parcelize
data class Animation(
    var ID:String?,
    var type:Int,
    var duration: Double,
    var timeStart:Double,
    var programKey:Int
): Parcelable {
}