package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Filters(
    var name: String? = null,
    var start: Double? = null,
    var layerIndex: Int? = null,
    var programKey: Long? = null,
    var lutPath: String? = null,
    var duration: Double? = null
): Parcelable