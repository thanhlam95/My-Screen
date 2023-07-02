package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Transition(
    var programKey: Long ,
    var duration: Float ,
    var name: String
): Parcelable