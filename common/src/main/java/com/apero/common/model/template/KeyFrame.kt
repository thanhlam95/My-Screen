package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Created by lamlt on 08/12/2022.
 */
@Parcelize
class KeyFrame(
    var ID:String,
    var time:Double,
    var originX:Float,
    var originY:Float,
    var rotaion:Float,
    var scale:Float,
    var opacity:Float,
    var cropdirection:Int // 0:None - 1:Top - 2:Bottom - 3:Left - 4:Right
):Parcelable {
}