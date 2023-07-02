package com.apero.common.model.audio

import android.net.Uri

class LocalAudioModel(
    val id: String,
    val audioName: String,
    val author: String,
    val duration: Long,
    val imageUri: Uri,
    var path: String,
    var volume: Int
) {
    private constructor(builder: Builder) : this(
        builder.id,
        builder.audioName,
        builder.author,
        builder.duration,
        builder.imageUri,
        builder.path,
        builder.volume
    )

    class Builder {
        var id: String = ""
            private set
        var audioName: String = ""
            private set
        var author: String = ""
            private set
        var duration: Long = 0L
            private set
        var imageUri: Uri = Uri.parse("")
            private set
        var path: String = ""
            private set
        var volume: Int = 50
            private set

        fun id(_id: String) = apply { id = _id }
        fun audioName(_audioName: String) = apply { audioName = _audioName }
        fun artist(_author: String) = apply { author = _author }
        fun duration(_duration: Long) = apply { duration = _duration }
        fun imageUri(_imageUri: Uri) = apply { imageUri = _imageUri }
        fun path(_path: String) = apply { path = _path }
        fun volume(_volume: Int) = apply { volume = _volume }

        fun build() = LocalAudioModel(this)
    }
}
