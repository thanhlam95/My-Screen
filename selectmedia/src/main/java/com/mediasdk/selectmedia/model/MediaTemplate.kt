package com.mediasdk.selectmedia.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MediaTemplate(var duration: Long, val path:String, var isVideoDefault:Boolean, var type:Int) : Parcelable {
}