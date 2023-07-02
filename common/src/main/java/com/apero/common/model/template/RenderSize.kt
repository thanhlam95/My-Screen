package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class RenderSize(
    var height: Float,
    var typeId: Int,
    var width: Float
): Parcelable