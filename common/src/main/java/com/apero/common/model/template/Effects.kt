package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Effects(
    var name: String? = null,
    var program: String? = null,
    var programKey: Long? = null,
    var start: Double? = null,
    var duration: Double? = null,
    var layerIndex: Int? = null,
    var pathOrigin: String,
    var type: Int,
) : Parcelable