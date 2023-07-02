package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
@Parcelize
class ItemTemplateResponse (
    var thumbnail: String,
    var ID: String,
    var videoPreview: String,
    var name: String,
    var zip: String,
    var videoCount: Int,
    var videoUsage: Int = 0,
    var duration: Float,
    var timeline: Timeline?,
    var templateVipType: Int
) : Parcelable {

    // Name zip file
    fun getNameZipFile():String{
        return zip.split("/").last()
    }

    // Name folder zip after unzip
    fun getNameZipFolder():String{
        val nameZip = getNameZipFile()
        return ID
    }

    companion object {
        const val TEMPLATE_FREE = 0
        const val TEMPLATE_REWARD = 1
        const val TEMPLATE_SUB = 2
    }
}