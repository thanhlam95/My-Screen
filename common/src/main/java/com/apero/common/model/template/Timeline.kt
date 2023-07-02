package com.apero.common.model.template

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Timeline(
    var mainAudios: ArrayList<MainVideos> = arrayListOf(),
    var filters: ArrayList<Filters> = arrayListOf(),
    var mainVideos: ArrayList<MainVideos> = arrayListOf(),
    var images: ArrayList<ImageTemplate> = arrayListOf(),
    var quality: String? = null,
    var duration: Double? = null,
    var texts: ArrayList<Texts> = arrayListOf(),
    var effects: ArrayList<Effects> = arrayListOf(),
    var overlayAudios: ArrayList<OverlayAudios> = arrayListOf(),
    var renderSize: RenderSize?,
    var overlayVideos: ArrayList<MainVideos>? = arrayListOf(),
    var size: Long,
    var backgroundColor: String?,
): Parcelable