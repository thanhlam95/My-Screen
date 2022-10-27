package com.ltl.myscreen.model

import android.graphics.Bitmap
import java.io.File
import java.util.*

data class Video(
    var idVideo: Long = 0,
    var fileName: String? = null,
    var path: String? = null,
    var file: File? = null,
    var thumbnail: Bitmap? = null,
    var lastModified: Long? = null,
    var duration: Long = 0,
    var isSection: Boolean = false,
    var originalSize: Float = 0f,
    var compressSize: Float = 0f
) {
    constructor(file: File) : this() {
        this.file = file
        this.fileName = file.nameWithoutExtension
    }

    constructor(
        idVideo: Long,
        fileName: String?,
        file: File,
        thumbnail: Bitmap?,
        lastModified: Long?,
        duration: Long,
        originalSize: Float
    ) : this() {
        this.idVideo = idVideo
        this.fileName = fileName
        this.file = file
        this.thumbnail = thumbnail
        this.lastModified = lastModified
        this.duration = duration
        this.originalSize = originalSize
    }
}
