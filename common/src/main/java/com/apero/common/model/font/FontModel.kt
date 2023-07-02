package com.apero.common.model.font

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class FontModel {
    @SerializedName("fonts")
    @Expose
    var listFont: MutableList<FontResponse>? = null
}