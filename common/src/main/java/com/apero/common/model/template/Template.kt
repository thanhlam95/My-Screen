package com.apero.common.model.template

import android.os.Parcelable
import com.google.gson.GsonBuilder
import kotlinx.parcelize.Parcelize
@Parcelize
class Template (
    var thumbnail: String,
    var ID: String,
    var create: String,
    var timeline: Timeline,
    var updated: String,
    var videoPreview: String,
    var name: String
): Parcelable{

    companion object{
        fun fromJson(data:String):Template{
            val gson = GsonBuilder().create()
            return gson.fromJson<Template>(data,Template::class.java)
        }
    }

}