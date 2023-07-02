package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Created by lamlt on 08/12/2022.
 */
@Parcelize
class ImageTemplate(
    var ID: String?,
    var timeStart: Double = 0.0,
    var duration: Double= 0.0,
    var frame: Frame?,
    var type: Int = 0,
    var pathOrigin: String?,
    var layerIndex: Int = 0,
    var needTemplateSource: Boolean
) : Parcelable {
}